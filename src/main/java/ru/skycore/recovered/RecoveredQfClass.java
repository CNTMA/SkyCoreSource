package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredQfClass implements AutoCloseable {
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder()
      .withSampler("DepthSampler")
      .withSampler("SkySampler")
      .withUniform("CustomSkyUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final BlendFunction ADD = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE);
   private static final RenderPipeline ALPHA_PIPELINE = pipeline("alpha", BlendFunction.TRANSLUCENT);
   private List<RecoveredQfClass.Layer> layers = List.of();
   private long nextRefresh;
   private static final int UNIFORM_SIZE = 96;
   private static final long REFRESH_NANOS = 2000000000L;
   private GpuBuffer uniforms;
   private final Set<Identifier> registeredTextures = new HashSet<>();
   private static final RenderPipeline ADD_PIPELINE = pipeline("add", ADD);
   private String loadedWorld = "";
   private static final RenderPipeline REPLACE_PIPELINE = pipeline("replace", null);
   public static final RecoveredQfClass INSTANCE = new RecoveredQfClass();

   public RecoveredQfClass() {
   }

   private void writeUniforms(Matrix4f var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = (float)Math.sqrt(var4 * var4 + var5 * var5 + var6 * var6);
      if (var7 < 1.0E-5F) {
         var4 = 0.0F;
         var5 = 0.0F;
         var6 = 1.0F;
         var7 = 1.0F;
      }

      MemoryStack var8 = MemoryStack.stackPush();

      try {
         ByteBuffer var9 = Std140Builder.onStack(var8, 96)
            .putMat4f(var1)
            .putVec4(var2, var3, RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F, 0.0F)
            .putVec4(var4 / var7, var5 / var7, var6 / var7, 0.0F)
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var9);
      } catch (Throwable var15) {
         if (var8 != null) {
            try {
               var8.close();
            } catch (Throwable var14) {
               var15.addSuppressed(var14);
            }
         }

         throw var15;
      }

      if (var8 != null) {
         var8.close();
      }
   }

   private static RenderPipeline pipeline(String var0, BlendFunction var1) {
      ColorTargetState var2 = var1 == null ? ColorTargetState.DEFAULT : new ColorTargetState(var1);
      return RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:pipeline/world/optifine_custom_sky_" + var0))
         .withVertexShader(Identifier.parse("skycore:post/blurs/kawase_common"))
         .withFragmentShader(Identifier.parse("skycore:world/sky/optifine_custom_sky"))
         .withBindGroupLayout(LAYOUT)
         .withColorTargetState(var2)
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(false)
         .build();
   }

   private static String fileName(Identifier var0) {
      int var1 = var0.getPath().lastIndexOf(47);
      return var0.getPath().substring(var1 + 1);
   }

   public void render(CameraRenderState var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null && var1 != null && var1.initialized) {
         String var3 = worldFolder(var2.level);
         long var4 = System.nanoTime();
         if (!var3.equals(this.loadedWorld) || var4 >= this.nextRefresh) {
            this.reloadLayers(var2, var3);
            this.nextRefresh = var4 + 2000000000L;
         }

         if (!this.layers.isEmpty()) {
            if (this.uniforms == null) {
               this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore OptiFine custom sky uniforms", 136, 96L);
            }

            RenderTarget var6 = var2.gameRenderer.mainRenderTarget();
            Matrix4f var7 = RecoveredQnClass.levelProjectionCopy();
            if (var6 != null && var6.getColorTextureView() != null && var6.getDepthTextureView() != null && var7 != null) {
               Matrix4f var8 = var7.mul(var1.viewRotationMatrix).invert();
               long var9 = Math.floorMod(var2.level.getOverworldClockTime(), 24000L);
               float var11 = (float)var9 / 24000.0F;

               for (RecoveredQfClass.Layer var13 : this.layers) {
                  float var14 = var13.brightness((int)var9);
                  var14 *= weatherBrightness(var2, var13.weather);
                  if (!(var14 <= 1.0E-4F)) {
                     float var15 = var13.rotate ? var11 * (float) (Math.PI * 2) * var13.speed : 0.0F;
                     this.writeUniforms(var8, var14, var15, var13.axisX, var13.axisY, var13.axisZ);
                     AbstractTexture var16 = var2.getTextureManager().getTexture(var13.texture);
                     RenderPass var17 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore OptiFine custom sky", var6.getColorTextureView(), Optional.empty());

                     try {
                        var17.setPipeline(var13.pipeline());
                        RenderSystem.bindDefaultUniforms(var17);
                        var17.setUniform("CustomSkyUniforms", this.uniforms);
                        var17.bindTexture("DepthSampler", var6.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                        var17.bindTexture("SkySampler", var16.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                        var17.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                        var17.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
                     } catch (Throwable var21) {
                        if (var17 != null) {
                           try {
                              var17.close();
                           } catch (Throwable var20) {
                              var21.addSuppressed(var20);
                           }
                        }

                        throw var21;
                     }

                     if (var17 != null) {
                        var17.close();
                     }
                  }
               }
            }
         }
      }
   }

   public static RenderPipeline[] pipelines() {
      return new RenderPipeline[]{ALPHA_PIPELINE, ADD_PIPELINE, REPLACE_PIPELINE};
   }

   private void reloadLayers(Minecraft var1, String var2) {
      this.loadedWorld = var2;
      ResourceManager var3 = var1.getResourceManager();
      String var4 = "optifine/sky/" + var2;
      String var5 = var4 + "/";
      Map var6 = var3.listResources(
         var4, var1x -> var1x.getPath().startsWith(var5) && var1x.getPath().endsWith(".properties") && fileName(var1x).startsWith("sky")
      );
      List var7 = var6.keySet().stream().sorted(Comparator.comparingInt(RecoveredQfClass::layerNumber)).toList();
      ArrayList var8 = new ArrayList();

      for (Object recoveredElement177 : var7) {
         Identifier var10 = (Identifier)recoveredElement177;

         try {
            Properties var11 = new Properties();

            try (BufferedReader var12 = ((Resource)var6.get(var10)).openAsReader()) {
               var11.load(var12);
            }

            Identifier var21 = resolveTexture(var10, var11.getProperty("source"));
            if (!var3.getResource(var21).isEmpty()) {
               if (this.registeredTextures.add(var21)) {
                  var1.getTextureManager().registerAndLoad(var21, new SimpleTexture(var21));
               }

               var8.add(RecoveredQfClass.Layer.parse(var11, var21));
            }
         } catch (IOException | RuntimeException var18) {
         }
      }

      this.layers = List.copyOf(var8);
   }

   private static float weatherBrightness(Minecraft var0, String var1) {
      boolean var2 = var0.level.isThundering();
      boolean var3 = var0.level.isRaining();
      if (var2) {
         return var1.contains("thunder") ? 1.0F : 0.0F;
      } else if (var3) {
         return var1.contains("rain") ? 1.0F : 0.0F;
      } else {
         return var1.contains("clear") ? 1.0F : 0.0F;
      }
   }

   private static int layerNumber(Identifier var0) {
      String var1 = fileName(var0);

      try {
         return Integer.parseInt(var1.substring(3, var1.length() - ".properties".length()));
      } catch (RuntimeException var6) {
         return Integer.MAX_VALUE;
      }
   }

   @Override
   public void close() {
      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   private static Identifier resolveTexture(Identifier var0, String var1) {
      String var2 = var0.getPath().substring(0, var0.getPath().length() - ".properties".length()) + ".png";
      if (var1 != null && !var1.isBlank()) {
         String var3 = var1.trim().replace('\\', '/');
         if (var3.contains(":")) {
            return Identifier.parse(var3);
         } else if (var3.startsWith("~/")) {
            return Identifier.withDefaultNamespace("optifine/" + var3.substring(2));
         } else if (var3.startsWith("./")) {
            int var4 = var0.getPath().lastIndexOf(47);
            return Identifier.fromNamespaceAndPath(var0.getNamespace(), var0.getPath().substring(0, var4 + 1) + var3.substring(2));
         } else {
            return Identifier.withDefaultNamespace(var3.startsWith("/") ? var3.substring(1) : var3);
         }
      } else {
         return Identifier.fromNamespaceAndPath(var0.getNamespace(), var2);
      }
   }

   private static String worldFolder(Level var0) {
      if (var0.dimension() == Level.END) {
         return "world1";
      } else {
         return var0.dimension() == Level.NETHER ? "world-1" : "world0";
      }
   }

   public record Layer(
      Identifier texture,
      String blend,
      boolean rotate,
      float speed,
      float axisX,
      float axisY,
      float axisZ,
      int startFadeIn,
      int endFadeIn,
      int startFadeOut,
      int endFadeOut,
      String weather
   ) {
      public Layer {
      }

      public float brightness(int var1) {
         if (this.startFadeIn < 0 || this.endFadeIn < 0 || this.startFadeOut < 0 || this.endFadeOut < 0) {
            return 1.0F;
         } else if (between(var1, this.startFadeIn, this.endFadeIn)) {
            return ratio(var1, this.startFadeIn, this.endFadeIn);
         } else if (between(var1, this.endFadeIn, this.startFadeOut)) {
            return 1.0F;
         } else {
            return between(var1, this.startFadeOut, this.endFadeOut) ? 1.0F - ratio(var1, this.startFadeOut, this.endFadeOut) : 0.0F;
         }
      }

      public static RecoveredQfClass.Layer parse(Properties var0, Identifier var1) {
         int var2 = parseTime(var0.getProperty("startFadeIn"));
         int var3 = parseTime(var0.getProperty("endFadeIn"));
         int var4 = parseTime(var0.getProperty("endFadeOut"));
         int var5 = parseTime(var0.getProperty("startFadeOut"));
         if (var2 >= 0 && var3 >= 0 && var4 >= 0 && var5 < 0) {
            var5 = normalize(var4 - normalize(var3 - var2));
         }

         float[] var6 = parseAxis(var0.getProperty("axis", "0 0 1"));
         return new RecoveredQfClass.Layer(
            var1,
            var0.getProperty("blend", "add").toLowerCase(Locale.ROOT),
            Boolean.parseBoolean(var0.getProperty("rotate", "true")),
            parseFloat(var0.getProperty("speed"), 1.0F),
            var6[0],
            var6[1],
            var6[2],
            var2,
            var3,
            var5,
            var4,
            var0.getProperty("weather", "clear").toLowerCase(Locale.ROOT)
         );
      }

      public RenderPipeline pipeline() {
         return switch (this.blend) {
            case "replace" -> RecoveredQfClass.REPLACE_PIPELINE;
            case "alpha" -> RecoveredQfClass.ALPHA_PIPELINE;
            default -> RecoveredQfClass.ADD_PIPELINE;
         };
      }

      private static float parseFloat(String var0, float var1) {
         try {
            return Float.parseFloat(var0);
         } catch (RuntimeException var6) {
            return var1;
         }
      }

      private static float ratio(int var0, int var1, int var2) {
         int var3 = normalize(var2 - var1);
         return var3 == 0 ? 1.0F : Math.clamp((float)normalize(var0 - var1) / var3, 0.0F, 1.0F);
      }

      private static int parseTime(String var0) {
         if (var0 == null) {
            return -1;
         }

         String[] var1 = var0.trim().split(":", 2);
         if (var1.length != 2) {
            return -1;
         }

         try {
            int var2 = Integer.parseInt(var1[0]);
            int var3 = Integer.parseInt(var1[1]);
            return var2 >= 0 && var2 <= 23 && var3 >= 0 && var3 <= 59 ? normalize((var2 - 6) * 1000 + Math.round(var3 / 60.0F * 1000.0F)) : -1;
         } catch (NumberFormatException var7) {
            return -1;
         }
      }

      private static boolean between(int var0, int var1, int var2) {
         return var1 <= var2 ? var0 >= var1 && var0 <= var2 : var0 >= var1 || var0 <= var2;
      }

      private static int normalize(int var0) {
         return Math.floorMod(var0, 24000);
      }

      private static float[] parseAxis(String var0) {
         String[] var1 = var0.trim().split("\\s+");
         if (var1.length != 3) {
            return new float[]{0.0F, 0.0F, 1.0F};
         }

         try {
            return new float[]{Float.parseFloat(var1[0]), Float.parseFloat(var1[1]), Float.parseFloat(var1[2])};
         } catch (NumberFormatException var6) {
            return new float[]{0.0F, 0.0F, 1.0F};
         }
      }
   }
}
