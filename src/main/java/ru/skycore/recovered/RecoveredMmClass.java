package ru.skycore.recovered;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.mojang.math.Quadrant;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidFace.UVs;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.skycore.mixin.GuiGraphicsExtractorMixin_j;

public final class RecoveredMmClass {
   private final Map<Identifier, RecoveredMmClass.Metadata> metadata;
   private final Map<String, RecoveredMmClass.Mesh> meshes;
   private boolean indexed;
   private final Map<String, RecoveredMmClass.Asset> assets;
   private final Function<Identifier, JsonObject> jsonLoader;
   private final Minecraft mc = Minecraft.getInstance();
   private final RecoveredPqClass gpu;
   private final Map<String, RecoveredMmClass.AnimatedMesh> animatedMeshes;
   private final Map<Identifier, JsonObject> jsonResources;
   private static final float PX = 0.0625F;

   private static JsonObject readJson(Identifier var0) {
      Resource var1 = (Resource)Minecraft.getInstance().getResourceManager().getResource(var0).orElseThrow();

      try (InputStreamReader var2 = new InputStreamReader(var1.open(), StandardCharsets.UTF_8)) {
         return JsonParser.parseReader(var2).getAsJsonObject();
      } catch (IOException var10) {
         throw new IllegalStateException("Failed to read cosmetic resource: " + var0, var10);
      }
   }

   private static float[] rawMeshBounds(JsonArray var0) {
      float var1 = Float.POSITIVE_INFINITY;
      float var2 = Float.POSITIVE_INFINITY;
      float var3 = Float.POSITIVE_INFINITY;
      float var4 = Float.NEGATIVE_INFINITY;
      float var5 = Float.NEGATIVE_INFINITY;
      float var6 = Float.NEGATIVE_INFINITY;
      byte var7 = 0;

      for (JsonElement var9 : var0) {
         JsonArray var10 = var9.getAsJsonObject().getAsJsonArray("cubes");
         if (var10 != null) {
            for (JsonElement var12 : var10) {
               JsonObject var13 = var12.getAsJsonObject();
               JsonArray var14 = var13.getAsJsonArray("origin");
               JsonArray var15 = var13.getAsJsonArray("size");
               if (var14 != null && var15 != null && var14.size() >= 3 && var15.size() >= 3) {
                  float var16 = var13.has("inflate") ? var13.get("inflate").getAsFloat() : 0.0F;
                  float var17 = var14.get(0).getAsFloat();
                  float var18 = var14.get(1).getAsFloat();
                  float var19 = var14.get(2).getAsFloat();
                  float var20 = var15.get(0).getAsFloat();
                  float var21 = var15.get(1).getAsFloat();
                  float var22 = var15.get(2).getAsFloat();
                  float var23 = -(var17 + var20) - var16;
                  float var24 = -var17 + var16;
                  float var25 = var18 - var16;
                  float var26 = var18 + var21 + var16;
                  float var27 = var19 - var16;
                  float var28 = var19 + var22 + var16;
                  var1 = Math.min(var1, Math.min(var23, var24));
                  var4 = Math.max(var4, Math.max(var23, var24));
                  var2 = Math.min(var2, Math.min(var25, var26));
                  var5 = Math.max(var5, Math.max(var25, var26));
                  var3 = Math.min(var3, Math.min(var27, var28));
                  var6 = Math.max(var6, Math.max(var27, var28));
                  var7 = 1;
               }
            }
         }
      }

      return var7 == 0
         ? new float[]{0.0F, 0.0F, 0.0F, 0.0F}
         : new float[]{(var1 + var4) * 0.5F * 0.0625F, (var2 + var5) * 0.5F * 0.0625F, (var3 + var6) * 0.5F * 0.0625F, 1.0F};
   }

   private static RecoveredMmClass.Face faceUv(JsonObject var0, String var1, float var2, float var3) {
      if (var0.has(var1) && var0.get(var1).isJsonObject()) {
         JsonObject var4 = var0.getAsJsonObject(var1);
         JsonArray var5 = var4.getAsJsonArray("uv");
         JsonArray var6 = var4.getAsJsonArray("uv_size");
         if (var5 != null && var5.size() >= 2) {
            float var7 = var5.get(0).getAsFloat();
            float var8 = var5.get(1).getAsFloat();
            float var9 = var6 != null && var6.size() >= 2 ? var6.get(0).getAsFloat() : 1.0F;
            float var10 = var6 != null && var6.size() >= 2 ? var6.get(1).getAsFloat() : 1.0F;
            return rect(var7, var8, var9, var10, var2, var3);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static float number(JsonObject var0, String var1, float var2) {
      try {
         return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsFloat() : var2;
      } catch (Exception var7) {
         return var2;
      }
   }

   private RecoveredMmClass.Metadata metadata(RecoveredMmClass.Asset var1) {
      return this.metadata.computeIfAbsent(var1.metadataId, this::loadMetadata);
   }

   public RecoveredMmClass() {
      this(RecoveredMmClass::readJson);
   }

   private static Vector3f sampleAnimationTrack(JsonElement var0, double var1, Vector3f var3, boolean var4, double var5) {
      if (var0 == null || var0.isJsonNull()) {
         return new Vector3f(var3);
      }

      if (!var0.isJsonObject()) {
         return keyframeVector(var0, var3);
      }

      JsonObject var7 = var0.getAsJsonObject();
      if (!var7.has("vector") && !var7.has("pre") && !var7.has("post")) {
         ArrayList<Entry<Double, JsonElement>> var8 = new ArrayList<>();

         for (Entry var10 : var7.entrySet()) {
            try {
               var8.add(Map.entry(Double.parseDouble((String)var10.getKey()), (JsonElement)var10.getValue()));
            } catch (NumberFormatException var16) {
            }
         }

         if (var8.isEmpty()) {
            return new Vector3f(var3);
         }

         var8.sort(Comparator.comparingDouble(Entry::getKey));
         if (var8.size() == 1) {
            return keyframeVector(var8.get(0).getValue(), var3);
         }

         if (var4 && var5 > 0.0 && var1 >= 0.0) {
            double var20 = Math.min(0.12, var5 * 0.1);
            double var11 = var5 - var20;
            if (var20 > 0.0 && var1 > var11) {
               Vector3f var13 = sampleSortedFrames(var8, var11, var3);
               Vector3f var14 = sampleSortedFrames(var8, 0.0, var3);
               float var15 = smoothstep((float)((var1 - var11) / var20));
               return var13.lerp(var14, var15, new Vector3f());
            }
         }

         return sampleSortedFrames(var8, var1, var3);
      } else {
         return keyframeVector(var7, var3);
      }
   }

   private static RecoveredMmClass.Face rect(float var0, float var1, float var2, float var3, float var4, float var5) {
      return new RecoveredMmClass.Face(var0 / var4, var1 / var5, (var0 + var2) / var4, (var1 + var3) / var5, 0);
   }

   private static Vector3f keyframeVectorForStart(JsonElement var0, Vector3f var1) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var2 = var0.getAsJsonObject();
         if (var2.has("post")) {
            return keyframeVector(var2.get("post"), var1);
         }
      }

      return keyframeVector(var0, var1);
   }

   private static String str(JsonObject var0, String var1, String var2) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : var2;
   }

   private static Matrix4f boneTransform(
      RecoveredMmClass.Bone var0, Map<String, RecoveredMmClass.Bone> var1, Map<String, Matrix4f> var2, Map<String, RecoveredMmClass.AnimationPose> var3
   ) {
      Matrix4f var4 = var2.get(var0.name);
      if (var4 != null) {
         return new Matrix4f(var4);
      }

      Matrix4f var5 = !var0.parent.isBlank() && var1.containsKey(var0.parent) ? boneTransform(var1.get(var0.parent), var1, var2, var3) : new Matrix4f();
      RecoveredMmClass.AnimationPose var6 = var3.getOrDefault(var0.name, RecoveredMmClass.AnimationPose.IDENTITY);
      if (var6.position.lengthSquared() > 0.0F) {
         var5.translate(-var6.position.x * 0.0625F, var6.position.y * 0.0625F, var6.position.z * 0.0625F);
      }

      float var7 = -var0.pivot.x * 0.0625F;
      float var8 = var0.pivot.y * 0.0625F;
      float var9 = var0.pivot.z * 0.0625F;
      var5.translate(var7, var8, var9);
      var5.rotateZYX(
         (float)Math.toRadians(var0.rotation.z + var6.rotation.z),
         (float)Math.toRadians(-(var0.rotation.y + var6.rotation.y)),
         (float)Math.toRadians(-(var0.rotation.x + var6.rotation.x))
      );
      if (var6.scale.x != 1.0F || var6.scale.y != 1.0F || var6.scale.z != 1.0F) {
         var5.scale(var6.scale.x, var6.scale.y, var6.scale.z);
      }

      var5.translate(-var7, -var8, -var9);
      var2.put(var0.name, new Matrix4f(var5));
      return var5;
   }

   private static RecoveredMmClass.PreviewVertex previewVertex(
      RecoveredMmClass.V var0, RecoveredMmClass.Mesh var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8
   ) {
      float var9 = (var0.x - var1.cx) / var1.span;
      float var10 = (var0.y - var1.cy) / var1.span;
      float var11 = (var0.z - var1.cz) / var1.span;
      float var12 = var9 * var5 + var11 * var6;
      float var13 = -var9 * var6 + var11 * var5;
      float var14 = var10 * var7 - var13 * var8;
      float var15 = var10 * var8 + var13 * var7;
      return new RecoveredMmClass.PreviewVertex(var2 + var12 * var4, var3 - var14 * var4, var0.u, var0.v, var15);
   }

   private static Vector3f keyframeVectorForEnd(JsonElement var0, Vector3f var1) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var2 = var0.getAsJsonObject();
         if (var2.has("pre")) {
            return keyframeVector(var2.get("pre"), var1);
         }
      }

      return keyframeVector(var0, var1);
   }

   private static boolean hasEasing(JsonElement var0) {
      return var0 != null && var0.isJsonObject() && var0.getAsJsonObject().has("easing") && !var0.getAsJsonObject().get("easing").isJsonNull();
   }

   private static float applyEasing(JsonElement var0, float var1) {
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var2 = var0.getAsJsonObject();
         if (var2.has("easing") && !var2.get("easing").isJsonNull()) {
            String var3 = var2.get("easing").getAsString().toLowerCase(Locale.ROOT);

            return switch (var3) {
               case "easeinoutquad" -> var1 < 0.5F ? 2.0F * var1 * var1 : 1.0F - (float)Math.pow(-2.0F * var1 + 2.0F, 2.0) * 0.5F;
               case "easeinquad" -> var1 * var1;
               case "easeoutquad" -> 1.0F - (1.0F - var1) * (1.0F - var1);
               default -> var1;
            };
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   private JsonObject animationRoot(Identifier var1) {
      return this.resourceJson(var1);
   }

   private static Vector3f vec(JsonArray var0) {
      if (var0 == null) {
         return new Vector3f();
      }

      float var1 = var0.size() > 0 ? var0.get(0).getAsFloat() : 0.0F;
      float var2 = var0.size() > 1 ? var0.get(1).getAsFloat() : 0.0F;
      float var3 = var0.size() > 2 ? var0.get(2).getAsFloat() : 0.0F;
      return new Vector3f(var1, var2, var3);
   }

   private static RecoveredMmClass.Mesh normalize(List<RecoveredMmClass.V> var0, float[] var1) {
      if (var0.isEmpty()) {
         return RecoveredMmClass.Mesh.empty();
      }

      float var2 = Float.POSITIVE_INFINITY;
      float var3 = Float.POSITIVE_INFINITY;
      float var4 = Float.POSITIVE_INFINITY;
      float var5 = Float.NEGATIVE_INFINITY;
      float var6 = Float.NEGATIVE_INFINITY;
      float var7 = Float.NEGATIVE_INFINITY;

      for (RecoveredMmClass.V var9 : var0) {
         var2 = Math.min(var2, var9.x);
         var3 = Math.min(var3, var9.y);
         var4 = Math.min(var4, var9.z);
         var5 = Math.max(var5, var9.x);
         var6 = Math.max(var6, var9.y);
         var7 = Math.max(var7, var9.z);
      }

      float var19 = (var2 + var5) * 0.5F;
      float var20 = (var3 + var6) * 0.5F;
      float var10 = (var4 + var7) * 0.5F;
      float var11 = Math.max(var5 - var2, Math.max(var6 - var3, var7 - var4));
      float var12 = var1 != null && var1.length > 0 ? var1[0] : 0.0F;
      float var13 = var1 != null && var1.length > 1 ? var1[1] : 0.0F;
      float var14 = var1 != null && var1.length > 2 ? var1[2] : 0.0F;
      int var15 = Math.abs(var13) > 0.85F ? 1 : 0;
      return new RecoveredMmClass.Mesh(List.copyOf(var0), var19, var20, var10, Math.max(0.05F, var11), var12, var13, var14, var15 != 0);
   }

   private static float smoothstep(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private void submitAttachedId(PoseStack var1, SubmitNodeCollector var2, PlayerModel var3, int var4, String var5, String var6) {
      if (var5 != null && !var5.isBlank()) {
         RecoveredMmClass.Asset var7 = this.assets.get(var5.toLowerCase(Locale.ROOT));
         if (var7 != null) {
            RecoveredMmClass.Mesh var8 = this.animatedMesh(var7);
            if (!var8.vertices.isEmpty()) {
               var1.pushPose();
               RecoveredMmClass.Metadata var9 = this.metadata(var7);

               ModelPart var10 = switch (var9.attachment) {
                  case "head" -> var3.head;
                  case "left_arm" -> var3.leftArm;
                  case "right_arm" -> var3.rightArm;
                  case "left_leg" -> var3.leftLeg;
                  case "right_leg" -> var3.rightLeg;
                  default -> !"hats".equals(var6) && !"masks".equals(var6) ? var3.body : var3.head;
               };
               var10.translateAndRotate(var1);
               if ("cosmetica_block".equals(var9.format)) {
                  var1.scale(var9.scale, -var9.scale, -var9.scale);
                  var1.mulPose(Axis.YP.rotationDegrees(180.0F));
                  var1.translate(var9.x, var9.y, var9.z);
                  var1.translate(-0.5F, -0.25F, -0.5F);
                  submitMesh(var1, var2, var7, var8, var4);
                  var1.popPose();
               } else {
                  var1.mulPose(Axis.ZP.rotationDegrees(180.0F));
                  if ("hats".equals(var6)) {
                     var1.translate(0.0F, -0.125F, 0.0F);
                  }

                  float var18 = var9.scale;
                  var1.scale(var18, var18, var18);
                  float var19 = var9.x;
                  float var13 = var9.y;
                  float var14 = var9.z;
                  if (!var9.rawOffset) {
                     var19 += 0.5F;
                     var13 += 0.51F;
                     var14 += 0.5F;
                  }

                  boolean var15 = var8.playerSpaceMesh;
                  if (var9.rawOffset && var15 && ("hats".equals(var6) || "pets".equals(var6))) {
                     var19 -= var8.rawCx;
                     var13 -= var8.rawCy;
                     var14 -= var8.rawCz;
                  }

                  var1.translate(var19, var13, var14);
                  submitMesh(var1, var2, var7, var8, var4);
                  var1.popPose();
               }
            }
         }
      }
   }

   public void renderGuiPreview(String var1, float var2, float var3, float var4, float var5, boolean var6) {
      if (var1 != null && !var1.isBlank() && !(var4 <= 0.0F) && !(var5 <= 0.0F)) {
         this.ensureIndex();
         RecoveredMmClass.Asset var7 = this.assets.get(var1.toLowerCase(Locale.ROOT));
         if (var7 != null) {
            RecoveredMmClass.Mesh var8 = var6 ? this.animatedMesh(var7) : this.meshes.computeIfAbsent(var7.id, var2x -> this.loadMesh(var7));
            if (!var8.vertices.isEmpty()) {
               GuiGraphicsExtractor var9 = RecoveredMhClass.currentGuiGraphicsExtractor();
               if (var9 != null) {
                  ScreenRectangle var10 = RecoveredMfClass.activeScissor();
                  if (var10 == null || var10.width() > 0 && var10.height() > 0) {
                     RecoveredMmClass.Metadata var11 = this.metadata(var7);
                     float var12 = (float)Math.toRadians(var11.previewYaw);
                     float var13 = (float)Math.toRadians(var11.previewPitch);
                     float var14 = (float)Math.cos(var12);
                     float var15 = (float)Math.sin(var12);
                     float var16 = (float)Math.cos(var13);
                     float var17 = (float)Math.sin(var13);
                     float var18 = Math.max(0.25F, Math.min(2.0F, var11.previewScale));
                     float var19 = var4 * 0.78F * var18;
                     float var20 = var2 + var4 * 0.5F;
                     float var21 = var3 + var4 * (0.52F - var11.previewY);
                     ArrayList var22 = new ArrayList(var8.vertices.size() / 6);

                     for (byte var23 = 0; var23 + 5 < var8.vertices.size(); var23 = (byte)(var23 + 6)) {
                        RecoveredMmClass.PreviewVertex var24 = previewVertex(var8.vertices.get(var23), var8, var20, var21, var19, var14, var15, var16, var17);
                        RecoveredMmClass.PreviewVertex var25 = previewVertex(
                           var8.vertices.get(var23 + 1), var8, var20, var21, var19, var14, var15, var16, var17
                        );
                        RecoveredMmClass.PreviewVertex var26 = previewVertex(
                           var8.vertices.get(var23 + 2), var8, var20, var21, var19, var14, var15, var16, var17
                        );
                        RecoveredMmClass.PreviewVertex var27 = previewVertex(
                           var8.vertices.get(var23 + 5), var8, var20, var21, var19, var14, var15, var16, var17
                        );
                        var22.add(new RecoveredMmClass.PreviewFace(var24, var25, var26, var27, (var24.depth + var25.depth + var26.depth + var27.depth) * 0.25F));
                     }

                     var22.sort(Comparator.comparingDouble(RecoveredMmClass.PreviewFace::depth));
                     float[] var32 = new float[var22.size() * 24];
                     int var33 = 0;

                     for (Object recoveredElement465 : var22) {
                        RecoveredMmClass.PreviewFace var39 = (RecoveredMmClass.PreviewFace)recoveredElement465;
                        RecoveredMmClass.PreviewVertex[] var41 = new RecoveredMmClass.PreviewVertex[]{var39.a, var39.b, var39.c, var39.a, var39.c, var39.d};

                        for (RecoveredMmClass.PreviewVertex var31 : var41) {
                           var32[var33++] = var31.x;
                           var32[var33++] = var31.y;
                           var32[var33++] = var31.u;
                           var32[var33++] = var31.v;
                        }
                     }

                     int var38 = Math.max(0, Math.min(255, Math.round(var5 * 255.0F)));
                     int var40 = var38 << 24 | 16777215;
                     RecoveredMfClass.flush();
                     ((GuiGraphicsExtractorMixin_j)var9)
                        .getGuiRenderState()
                        .addGuiElement(new RecoveredNyClass(var9.pose(), var7.texture, var32, var40, var2, var3, var4, var4, var10));
                  }
               }
            }
         }
      }
   }

   private static void face(
      List<RecoveredMmClass.V> var0,
      Matrix4f var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      RecoveredMmClass.Face var14
   ) {
      if (var14 != null) {
         Vector3f var15 = transform(var1, var2, var3, var4);
         Vector3f var16 = transform(var1, var5, var6, var7);
         Vector3f var17 = transform(var1, var8, var9, var10);
         Vector3f var18 = transform(var1, var11, var12, var13);
         float[][] var19 = new float[][]{{var14.u1, var14.v2}, {var14.u2, var14.v2}, {var14.u2, var14.v1}, {var14.u1, var14.v1}};
         int var20 = Math.floorMod(var14.rotation / 90, 4);
         Vector3f[] var21 = new Vector3f[]{var15, var16, var17, var18};
         int[] var22 = new int[]{0, 1, 2, 0, 2, 3};

         for (int var26 : var22) {
            Vector3f var27 = var21[var26];
            float[] var28 = var19[Math.floorMod(var26 + var20, 4)];
            var0.add(new RecoveredMmClass.V(var27.x, var27.y, var27.z, var28[0], var28[1]));
         }
      }
   }

   private Map<String, RecoveredMmClass.AnimationPose> loadAnimationPose(Identifier var1, double var2) {
      HashMap var4 = new HashMap();

      try {
         JsonObject var5 = this.animationRoot(var1);
         JsonObject var6 = var5.getAsJsonObject("animations");
         if (var6 == null || var6.isEmpty()) {
            return var4;
         }

         JsonObject var7 = ((JsonElement)((Entry)var6.entrySet().iterator().next()).getValue()).getAsJsonObject();
         double var8 = var7.has("animation_length") && !var7.get("animation_length").isJsonNull()
            ? Math.max(0.001, var7.get("animation_length").getAsDouble())
            : 1.0;
         int var10 = var7.has("loop") && !var7.get("loop").getAsBoolean() ? 0 : 1;
         double var11 = var10 != 0 ? var2 % var8 : Math.min(var2, var8);
         JsonObject var13 = var7.getAsJsonObject("bones");
         if (var13 == null) {
            return var4;
         }

         for (Entry var15 : var13.entrySet()) {
            if (((JsonElement)var15.getValue()).isJsonObject()) {
               JsonObject var16 = ((JsonElement)var15.getValue()).getAsJsonObject();
               Vector3f var17 = sampleAnimationTrack(var16.get("rotation"), var11, new Vector3f(), var10 != 0, var8);
               Vector3f var18 = sampleAnimationTrack(var16.get("position"), var11, new Vector3f(), var10 != 0, var8);
               Vector3f var19 = sampleAnimationTrack(var16.get("scale"), var11, new Vector3f(1.0F, 1.0F, 1.0F), var10 != 0, var8);
               var4.put((String)var15.getKey(), new RecoveredMmClass.AnimationPose(var17, var18, var19));
            }
         }
      } catch (Exception var20) {
      }

      return var4;
   }

   private static boolean bool(JsonObject var0, String var1, boolean var2) {
      try {
         return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsBoolean() : var2;
      } catch (Exception var7) {
         return var2;
      }
   }

   public void renderPetWorld(String var1) {
      if (this.mc.player != null && this.mc.level != null && this.mc.gameRenderer != null && var1 != null && !var1.isBlank()) {
         this.ensureIndex();
         RecoveredMmClass.Asset var2 = this.assets.get(var1.toLowerCase(Locale.ROOT));
         if (var2 != null && "orbit".equalsIgnoreCase(this.metadata(var2).placement)) {
            float var3 = this.mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            this.renderId(var1, RecoveredPaClass.interpolatedPosition(this.mc.player, var3), this.mc.player.getYRot(), "pets");
         }
      }
   }

   public void renderSelected(String var1, String var2, String var3, String var4, String var5) {
      if (this.mc.player != null && this.mc.level != null && this.mc.gameRenderer != null) {
         this.ensureIndex();
         float var6 = this.mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         Vec3 var7 = RecoveredPaClass.interpolatedPosition(this.mc.player, var6);
         float var8 = this.mc.player.getYRot();
         this.renderId(var1, var7, var8, "wings");
         this.renderId(var2, var7, var8, "backpacks");
         this.renderId(var3, var7, var8, "hats");
         this.renderId(var4, var7, var8, "masks");
         this.renderId(var5, var7, var8, "pets");
      }
   }

   public void submitAttached(
      PoseStack var1,
      SubmitNodeCollector var2,
      PlayerModel var3,
      int var4,
      String var5,
      String var6,
      String var7,
      String var8,
      String var9,
      String var10,
      String var11,
      String var12,
      String var13
   ) {
      this.ensureIndex();
      this.submitAttachedId(var1, var2, var3, var4, var5, "wings");
      this.submitAttachedId(var1, var2, var3, var4, var6, "backpacks");
      this.submitAttachedId(var1, var2, var3, var4, var7, "hats");
      this.submitAttachedId(var1, var2, var3, var4, var8, "masks");
      this.submitAttachedId(var1, var2, var3, var4, var9, "pets");
      this.submitAttachedId(var1, var2, var3, var4, var10, "left_arm");
      this.submitAttachedId(var1, var2, var3, var4, var11, "right_arm");
      this.submitAttachedId(var1, var2, var3, var4, var12, "left_leg");
      this.submitAttachedId(var1, var2, var3, var4, var13, "right_leg");
   }

   public RecoveredMmClass(Function<Identifier, JsonObject> var1) {
      this.assets = new HashMap<>();
      this.meshes = new HashMap<>();
      this.animatedMeshes = new HashMap<>();
      this.jsonResources = new HashMap<>();
      this.metadata = new HashMap<>();
      this.gpu = new RecoveredPqClass("Skycore Source Cosmetics");
      this.jsonLoader = Objects.requireNonNull(var1);
   }

   private static Vec3 anchor(Vec3 var0, float var1, String var2) {
      double var3 = Math.toRadians(var1);
      double var5 = -Math.sin(var3);
      double var7 = Math.cos(var3);
      double var9 = Math.cos(var3);
      double var11 = Math.sin(var3);

      return switch (var2) {
         case "hats" -> var0.add(0.0, 1.73, 0.0);
         case "masks" -> var0.add(var5 * 0.1, 1.58, var7 * 0.1);
         case "backpacks" -> var0.add(-var5 * 0.24, 1.05, -var7 * 0.24);
         case "wings" -> var0.add(-var5 * 0.16, 1.08, -var7 * 0.16);
         case "pets" -> var0.add(var9 * 0.95 - var5 * 0.25, 0.42, var11 * 0.95 - var7 * 0.25);
         default -> var0.add(0.0, 1.0, 0.0);
      };
   }

   public void renderGuiPreview(String var1, float var2, float var3, float var4, float var5) {
      this.renderGuiPreview(var1, var2, var3, var4, var5, true);
   }

   private static void bakeBlockFace(JsonObject var0, Direction var1, Vector3f var2, Vector3f var3, Matrix4f var4, List<RecoveredMmClass.V> var5) {
      String var6 = var1.getSerializedName();
      if (var0.has(var6) && var0.get(var6).isJsonObject()) {
         JsonObject var7 = var0.getAsJsonObject(var6);
         JsonArray var8 = var7.getAsJsonArray("uv");
         if (var8 != null && var8.size() >= 4) {
            UVs var9 = new UVs(var8.get(0).getAsFloat(), var8.get(1).getAsFloat(), var8.get(2).getAsFloat(), var8.get(3).getAsFloat());

            Quadrant var10 = switch (Math.floorMod((int)number(var7, "rotation", 0.0F), 360)) {
               case 90 -> Quadrant.R90;
               case 180 -> Quadrant.R180;
               case 270 -> Quadrant.R270;
               default -> Quadrant.R0;
            };
            FaceInfo var11 = FaceInfo.fromFacing(var1);
            RecoveredMmClass.V[] var12 = new RecoveredMmClass.V[4];

            for (int var13 = 0; var13 < var12.length; var13++) {
               Vector3f var14 = var4.transformPosition(var11.getVertexInfo(var13).select(var2, var3));
               var12[var13] = new RecoveredMmClass.V(var14.x, var14.y, var14.z, CuboidFace.getU(var9, var10, var13), CuboidFace.getV(var9, var10, var13));
            }

            for (int var16 : new int[]{0, 1, 2, 0, 2, 3}) {
               var5.add(var12[var16]);
            }
         }
      }
   }

   private static RecoveredMmClass.Face[] cubeUvs(JsonObject var0, float var1, float var2, float var3, float var4, float var5) {
      RecoveredMmClass.Face[] var6 = new RecoveredMmClass.Face[6];
      if (var0.has("uv") && var0.get("uv").isJsonObject()) {
         JsonObject var13 = var0.getAsJsonObject("uv");
         var6[0] = faceUv(var13, "north", var1, var2);
         var6[1] = faceUv(var13, "south", var1, var2);
         var6[2] = faceUv(var13, "west", var1, var2);
         var6[3] = faceUv(var13, "east", var1, var2);
         var6[4] = faceUv(var13, "up", var1, var2);
         var6[5] = faceUv(var13, "down", var1, var2);
         return var6;
      }

      float var7 = 0.0F;
      float var8 = 0.0F;
      if (var0.has("uv") && var0.get("uv").isJsonArray()) {
         JsonArray var9 = var0.getAsJsonArray("uv");
         if (var9.size() >= 2) {
            var7 = var9.get(0).getAsFloat();
            var8 = var9.get(1).getAsFloat();
         }
      }

      var6[2] = rect(var7 + var5 + var3, var8 + var5, var5, var4, var1, var2);
      var6[3] = rect(var7, var8 + var5, var5, var4, var1, var2);
      var6[0] = rect(var7 + var5, var8 + var5, var3, var4, var1, var2);
      var6[1] = rect(var7 + var5 + var3 + var5, var8 + var5, var3, var4, var1, var2);
      var6[4] = rect(var7 + var5, var8, var3, var5, var1, var2);
      var6[5] = rect(var7 + var5 + var3, var8 + var5, var3, -var5, var1, var2);
      return var6;
   }

   private static void submitQuadVertex(VertexConsumer var0, Pose var1, RecoveredMmClass.V var2, int var3, float var4, float var5, float var6) {
      var0.addVertex(var1, var2.x, var2.y, var2.z)
         .setColor(1.0F, 1.0F, 1.0F, 1.0F)
         .setUv(var2.u, var2.v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(var3)
         .setNormal(var1, var4, var5, var6);
   }

   private void renderId(String var1, Vec3 var2, float var3, String var4) {
      if (var1 != null && !var1.isBlank()) {
         RecoveredMmClass.Asset var5 = this.assets.get(var1.toLowerCase(Locale.ROOT));
         if (var5 != null) {
            RecoveredMmClass.Mesh var6 = this.meshes.computeIfAbsent(var5.id, var2x -> this.loadMesh(var5));
            if (!var6.vertices.isEmpty()) {
               Camera var7 = this.mc.gameRenderer.mainCamera();
               if (var7 != null && var7.isInitialized()) {
                  Vec3 var8 = anchor(var2, var3, var4);

                  float var9 = switch (var4) {
                     case "wings" -> 1.75F;
                     case "backpacks" -> 0.95F;
                     case "hats" -> 0.72F;
                     case "masks" -> 0.58F;
                     case "pets" -> 0.9F;
                     default -> 0.8F;
                  };
                  float var42 = var9 / Math.max(0.05F, var6.span);
                  float var43 = (float)Math.toRadians(180.0F - var3);
                  float var12 = (float)Math.sin(var43);
                  float var13 = (float)Math.cos(var43);
                  Vec3 var14 = var7.position();
                  Matrix4f var15 = RecoveredPaClass.cameraViewPose(var7);
                  int var16 = var6.vertices.size();

                  try {
                     ByteBufferBuilder var17 = ByteBufferBuilder.exactlySized(var16 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize());

                     label291: {
                        label292: {
                           label312: {
                              try {
                                 MeshData var44;
                                 label294: {
                                    label295: {
                                       label296: {
                                          BufferBuilder var18 = new BufferBuilder(var17, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);

                                          for (RecoveredMmClass.V var20 : var6.vertices) {
                                             float var21 = (var20.x - var6.cx) * var42;
                                             float var22 = (var20.y - var6.cy) * var42;
                                             float var23 = (var20.z - var6.cz) * var42;
                                             float var24 = var21 * var13 + var23 * var12;
                                             float var25 = -var21 * var12 + var23 * var13;
                                             Vec3 var26 = new Vec3(var8.x + var24, var8.y + var22, var8.z + var25);
                                             Vector4f var27 = RecoveredPaClass.toViewSpace(var26, var14, var15);
                                             var18.addVertex(var27.x, var27.y, var27.z).setUv(var20.u, var20.v).setColor(-1);
                                          }

                                          var44 = var18.buildOrThrow();

                                          try {
                                             RenderTarget var45 = this.mc.gameRenderer.mainRenderTarget();
                                             if (var45 == null) {
                                                break label294;
                                             }

                                             GpuTextureView var46 = var45.getColorTextureView();
                                             if (var46 != null) {
                                                AbstractTexture var47 = this.mc.getTextureManager().getTexture(var5.texture);
                                                GpuTextureView var48 = var47 == null ? null : var47.getTextureView();
                                                if (var48 == null) {
                                                   break label296;
                                                }

                                                int var49 = var44.vertexBuffer().remaining();
                                                GpuBuffer var50 = this.gpu.upload(var44);
                                                GpuSampler var51 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                                                GpuTextureView var52 = var45.getDepthTextureView();
                                                RenderPass var28 = var52 != null
                                                   ? RenderSystem.getDevice()
                                                      .createCommandEncoder()
                                                      .createRenderPass(() -> "Skycore Source Cosmetic", var46, Optional.empty(), var52, OptionalDouble.empty())
                                                   : RenderSystem.getDevice()
                                                      .createCommandEncoder()
                                                      .createRenderPass(() -> "Skycore Source Cosmetic", var46, Optional.empty());

                                                try {
                                                   var28.setPipeline(RecoveredNmClass.pipeline());
                                                   var28.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                                                   var28.bindTexture("PetSampler", var48, var51);
                                                   var28.setVertexBuffer(0, var50.slice(0L, var49));
                                                   var28.draw(var16, 1, 0, 0);
                                                   break label295;
                                                } finally {
                                                   var28.close();
                                                }
                                             }
                                          } catch (Throwable var39) {
                                             if (var44 != null) {
                                                try {
                                                   var44.close();
                                                } catch (Throwable var37) {
                                                   var39.addSuppressed(var37);
                                                }
                                             }

                                             throw var39;
                                          }

                                          if (var44 != null) {
                                             var44.close();
                                          }
                                          break label312;
                                       }

                                       if (var44 != null) {
                                          var44.close();
                                       }
                                       break label292;
                                    }

                                    if (var44 != null) {
                                       var44.close();
                                    }
                                    break label291;
                                 }

                                 if (var44 != null) {
                                    var44.close();
                                 }
                              } catch (Throwable var40) {
                                 if (var17 != null) {
                                    try {
                                       var17.close();
                                    } catch (Throwable var36) {
                                       var40.addSuppressed(var36);
                                    }
                                 }

                                 throw var40;
                              }

                              if (var17 != null) {
                                 var17.close();
                              }

                              return;
                           }

                           if (var17 != null) {
                              var17.close();
                           }

                           return;
                        }

                        if (var17 != null) {
                           var17.close();
                        }

                        return;
                     }

                     if (var17 != null) {
                        var17.close();
                     }

                     return;
                  } catch (Throwable var41) {
                  }
               }
            }
         }
      }
   }

   private void ensureIndex() {
      if (!this.indexed) {
         this.indexed = true;
         this.indexCatalog(Identifier.parse("skycore:cosmetics_port/catalog.json"));
         this.indexCatalog(Identifier.parse("skycore:cosmetica_api/catalog.json"));
      }
   }

   private RecoveredMmClass.Mesh animatedMesh(RecoveredMmClass.Asset var1) {
      double var2 = System.nanoTime() * 1.0E-9;
      long var4 = (long)Math.floor(var2 * 120.0);
      RecoveredMmClass.AnimatedMesh var6 = this.animatedMeshes.get(var1.id);
      if (var6 != null && var6.frame == var4) {
         return var6.mesh;
      }

      Map<String, RecoveredMmClass.AnimationPose> var7 = this.loadAnimationPose(var1.animation, var2);
      RecoveredMmClass.Mesh var8 = var7.isEmpty() ? this.meshes.computeIfAbsent(var1.id, var2x -> this.loadMesh(var1)) : this.loadMesh(var1, var7);
      this.animatedMeshes.put(var1.id, new RecoveredMmClass.AnimatedMesh(var4, var8));
      return var8;
   }

   private static Vector3f keyframeVector(JsonElement var0, Vector3f var1) {
      if (var0 == null || var0.isJsonNull()) {
         return new Vector3f(var1);
      }

      if (var0.isJsonArray()) {
         return animationArray(var0.getAsJsonArray(), var1);
      }

      if (var0.isJsonPrimitive()) {
         try {
            float var8 = var0.getAsFloat();
            return new Vector3f(var8, var8, var8);
         } catch (Exception var7) {
            return new Vector3f(var1);
         }
      } else {
         JsonObject var2 = var0.getAsJsonObject();
         if (var2.has("vector")) {
            return keyframeVector(var2.get("vector"), var1);
         }

         if (var2.has("post")) {
            JsonElement var9 = var2.get("post");
            return var9.isJsonObject() && var9.getAsJsonObject().has("vector")
               ? keyframeVector(var9.getAsJsonObject().get("vector"), var1)
               : keyframeVector(var9, var1);
         }

         if (!var2.has("pre")) {
            return new Vector3f(var1);
         }

         JsonElement var3 = var2.get("pre");
         return var3.isJsonObject() && var3.getAsJsonObject().has("vector")
            ? keyframeVector(var3.getAsJsonObject().get("vector"), var1)
            : keyframeVector(var3, var1);
      }
   }

   private static void submitMesh(PoseStack var0, SubmitNodeCollector var1, RecoveredMmClass.Asset var2, RecoveredMmClass.Mesh var3, int var4) {
      var1.submitCustomGeometry(var0, RenderTypes.entityCutout(var2.texture), (var2x, var3xx) -> {
         for (byte var4x = 0; var4x + 5 < var3.vertices.size(); var4x = (byte)(var4x + 6)) {
            RecoveredMmClass.V var5 = var3.vertices.get(var4x);
            RecoveredMmClass.V var6 = var3.vertices.get(var4x + 1);
            RecoveredMmClass.V var7 = var3.vertices.get(var4x + 2);
            RecoveredMmClass.V var8 = var3.vertices.get(var4x + 5);
            float var9 = var6.x - var5.x;
            float var10 = var6.y - var5.y;
            float var11 = var6.z - var5.z;
            float var12 = var7.x - var5.x;
            float var13 = var7.y - var5.y;
            float var14 = var7.z - var5.z;
            float var15 = var10 * var14 - var11 * var13;
            float var16 = var11 * var12 - var9 * var14;
            float var17 = var9 * var13 - var10 * var12;
            float var18 = (float)Math.sqrt(var15 * var15 + var16 * var16 + var17 * var17);
            if (var18 > 1.0E-6F) {
               var15 /= var18;
               var16 /= var18;
               var17 /= var18;
            } else {
               var15 = 0.0F;
               var16 = 1.0F;
               var17 = 0.0F;
            }

            submitQuadVertex(var3xx, var2x, var5, var4, var15, var16, var17);
            submitQuadVertex(var3xx, var2x, var6, var4, var15, var16, var17);
            submitQuadVertex(var3xx, var2x, var7, var4, var15, var16, var17);
            submitQuadVertex(var3xx, var2x, var8, var4, var15, var16, var17);
         }
      });
   }

   public float previewSpan(String... var1) {
      this.ensureIndex();
      float var2 = 2.0F;
      if (var1 == null) {
         return var2;
      }

      for (String var6 : var1) {
         if (var6 != null && !var6.isBlank()) {
            RecoveredMmClass.Asset var7 = this.assets.get(var6.toLowerCase(Locale.ROOT));
            if (var7 != null) {
               RecoveredMmClass.Mesh var8 = this.meshes.computeIfAbsent(var7.id, var2x -> this.loadMesh(var7));
               if (!var8.vertices.isEmpty()) {
                  var2 = Math.max(var2, var8.span * Math.max(0.05F, Math.abs(this.metadata(var7).scale)));
               }
            }
         }
      }

      return var2;
   }

   private static Vector3f sampleSortedFrames(List<Entry<Double, JsonElement>> var0, double var1, Vector3f var3) {
      Entry var4 = var0.get(0);
      Entry var5 = var0.get(var0.size() - 1);
      if (var1 <= (Double)var4.getKey()) {
         return keyframeVector((JsonElement)var4.getValue(), var3);
      }

      if (var1 >= (Double)var5.getKey()) {
         return keyframeVector((JsonElement)var5.getValue(), var3);
      }

      for (int var6 = 1; var6 < var0.size(); var6++) {
         Entry var7 = var0.get(var6);
         if (var1 <= (Double)var7.getKey()) {
            var5 = var7;
            var4 = var0.get(var6 - 1);
            break;
         }
      }

      double var14 = Math.max(1.0E-9, (Double)var5.getKey() - (Double)var4.getKey());
      float var8 = (float)((var1 - (Double)var4.getKey()) / var14);
      var8 = hasEasing((JsonElement)var5.getValue()) ? applyEasing((JsonElement)var5.getValue(), var8) : (var14 >= 0.12 ? smoothstep(var8) : var8);
      Vector3f var9 = keyframeVectorForStart((JsonElement)var4.getValue(), var3);
      Vector3f var10 = keyframeVectorForEnd((JsonElement)var5.getValue(), var3);
      return var9.lerp(var10, var8, new Vector3f());
   }

   private static Vector3f transform(Matrix4f var0, float var1, float var2, float var3) {
      return var0.transformPosition(new Vector3f(var1, var2, var3));
   }

   private RecoveredMmClass.Mesh loadMesh(RecoveredMmClass.Asset var1) {
      return this.loadMesh(var1, Map.of());
   }

   private static RecoveredMmClass.Mesh loadBlockMesh(JsonObject var0) {
      ArrayList var1 = new ArrayList();
      float var2 = Float.POSITIVE_INFINITY;
      float var3 = Float.POSITIVE_INFINITY;
      float var4 = Float.POSITIVE_INFINITY;
      float var5 = Float.NEGATIVE_INFINITY;
      float var6 = Float.NEGATIVE_INFINITY;
      float var7 = Float.NEGATIVE_INFINITY;

      for (JsonElement var9 : var0.getAsJsonArray("elements")) {
         JsonObject var10 = var9.getAsJsonObject();
         Vector3f var11 = vec(var10.getAsJsonArray("from")).mul(0.0625F);
         Vector3f var12 = vec(var10.getAsJsonArray("to")).mul(0.0625F);
         var2 = Math.min(var2, Math.min(var11.x, var12.x));
         var3 = Math.min(var3, Math.min(var11.y, var12.y));
         var4 = Math.min(var4, Math.min(var11.z, var12.z));
         var5 = Math.max(var5, Math.max(var11.x, var12.x));
         var6 = Math.max(var6, Math.max(var11.y, var12.y));
         var7 = Math.max(var7, Math.max(var11.z, var12.z));
         Matrix4f var13 = new Matrix4f();
         JsonObject var14 = var10.getAsJsonObject("rotation");
         if (var14 != null) {
            Vector3f var15 = vec(var14.getAsJsonArray("origin")).mul(0.0625F);
            float var16 = number(var14, "angle", 0.0F);
            String var17 = str(var14, "axis", "y");
            var13.translate(var15);
            switch (var17) {
               case "x":
                  var13.rotateX((float)Math.toRadians(var16));
                  break;
               case "z":
                  var13.rotateZ((float)Math.toRadians(var16));
                  break;
               default:
                  var13.rotateY((float)Math.toRadians(var16));
            }

            var13.translate(-var15.x, -var15.y, -var15.z);
         }

         JsonObject var23 = var10.getAsJsonObject("faces");
         if (var23 != null) {
            for (Direction var27 : Direction.values()) {
               bakeBlockFace(var23, var27, var11, var12, var13, var1);
            }
         }
      }

      if (var1.isEmpty()) {
         return RecoveredMmClass.Mesh.empty();
      }

      float[] var22 = new float[]{(var2 + var5) * 0.5F, (var3 + var6) * 0.5F, (var4 + var7) * 0.5F, 1.0F};
      return normalize(var1, var22);
   }

   private void indexCatalog(Identifier var1) {
      try {
         JsonObject var2 = this.resourceJson(var1);

         for (JsonElement var4 : var2.getAsJsonArray("items")) {
            JsonObject var5 = var4.getAsJsonObject();
            String var6 = str(var5, "id", "");
            String var7 = str(var5, "category", "");
            String var8 = str(var5, "path", var7 + "/" + var6);
            if (!var6.isBlank() && !var8.isBlank()) {
               String var9 = var8.startsWith("cosmetica_api/") ? var8 : "cosmetics_port/" + var8;
               this.assets
                  .put(
                     var6.toLowerCase(Locale.ROOT),
                     new RecoveredMmClass.Asset(
                        var6,
                        var7,
                        Identifier.parse("skycore:" + var9 + "/geometry.json"),
                        Identifier.parse("skycore:" + var9 + "/animation.json"),
                        Identifier.parse("skycore:" + var9 + "/texture.png"),
                        Identifier.parse("skycore:" + var9 + "/meta.json")
                     )
                  );
            }
         }
      } catch (Exception var10) {
      }
   }

   private RecoveredMmClass.Metadata loadMetadata(Identifier var1) {
      try {
         JsonObject var2 = this.resourceJson(var1);
         return new RecoveredMmClass.Metadata(
            number(var2, "scale", 1.0F),
            number(var2, "x", 0.0F),
            number(var2, "y", 0.0F),
            number(var2, "z", 0.0F),
            number(var2, "preview_scale", 1.0F),
            number(var2, "preview_yaw", -38.0F),
            number(var2, "preview_pitch", 22.0F),
            number(var2, "preview_y", 0.0F),
            var2.has("raw_offset") && !var2.get("raw_offset").isJsonNull()
               ? var2.get("raw_offset").getAsBoolean()
               : var2.has("pack_id") || var2.has("pack_type"),
            str(var2, "placement", "orbit"),
            str(var2, "format", "bedrock"),
            str(var2, "attachment", "")
         );
      } catch (Exception var6) {
         return RecoveredMmClass.Metadata.DEFAULT;
      }
   }

   private static void bakeCube(JsonObject var0, Matrix4f var1, float var2, float var3, List<RecoveredMmClass.V> var4) {
      Vector3f var5 = vec(var0.getAsJsonArray("origin")).mul(0.0625F);
      Vector3f var6 = vec(var0.getAsJsonArray("size")).mul(0.0625F);
      float var7 = var0.has("inflate") ? var0.get("inflate").getAsFloat() * 0.0625F : 0.0F;
      float var8 = -(var5.x + var6.x) - var7;
      float var9 = var5.y - var7;
      float var10 = var5.z - var7;
      float var11 = -var5.x + var7;
      float var12 = var5.y + var6.y + var7;
      float var13 = var5.z + var6.z + var7;
      Vector3f var14 = var0.has("pivot") ? vec(var0.getAsJsonArray("pivot")).mul(0.0625F) : new Vector3f();
      var14.x = -var14.x;
      Vector3f var15 = var0.has("rotation") ? vec(var0.getAsJsonArray("rotation")) : new Vector3f();
      var15.x = -var15.x;
      var15.y = -var15.y;
      Matrix4f var16 = new Matrix4f(var1);
      if (var15.lengthSquared() > 0.0F) {
         var16.translate(var14);
         var16.rotateZYX((float)Math.toRadians(var15.z), (float)Math.toRadians(var15.y), (float)Math.toRadians(var15.x));
         var16.translate(-var14.x, -var14.y, -var14.z);
      }

      RecoveredMmClass.Face[] var17 = cubeUvs(var0, var2, var3, Math.abs(var6.x / 0.0625F), Math.abs(var6.y / 0.0625F), Math.abs(var6.z / 0.0625F));
      int var18 = Math.abs(var6.x) < 1.0E-7F ? 1 : 0;
      int var19 = Math.abs(var6.y) < 1.0E-7F ? 1 : 0;
      int var20 = Math.abs(var6.z) < 1.0E-7F ? 1 : 0;
      if (var18 == 0 && var19 == 0 && var20 == 0 || var20 != 0) {
         face(var4, var16, var8, var9, var10, var11, var9, var10, var11, var12, var10, var8, var12, var10, var17[0]);
         face(var4, var16, var11, var9, var13, var8, var9, var13, var8, var12, var13, var11, var12, var13, var17[1]);
      }

      if (var18 == 0 && var19 == 0 && var20 == 0 || var18 != 0) {
         face(var4, var16, var8, var9, var13, var8, var9, var10, var8, var12, var10, var8, var12, var13, var17[2]);
         face(var4, var16, var11, var9, var10, var11, var9, var13, var11, var12, var13, var11, var12, var10, var17[3]);
      }

      if (var18 == 0 && var19 == 0 && var20 == 0 || var19 != 0) {
         face(var4, var16, var8, var12, var10, var11, var12, var10, var11, var12, var13, var8, var12, var13, var17[4]);
         face(var4, var16, var8, var9, var13, var11, var9, var13, var11, var9, var10, var8, var9, var10, var17[5]);
      }
   }

   private static Vector3f animationArray(JsonArray var0, Vector3f var1) {
      try {
         if (var0.size() == 1) {
            float var2 = var0.get(0).getAsFloat();
            return new Vector3f(var2, var2, var2);
         }

         if (var0.size() >= 3) {
            return new Vector3f(var0.get(0).getAsFloat(), var0.get(1).getAsFloat(), var0.get(2).getAsFloat());
         }
      } catch (Exception var3) {
      }

      return new Vector3f(var1);
   }

   private RecoveredMmClass.Mesh loadMesh(RecoveredMmClass.Asset var1, Map<String, RecoveredMmClass.AnimationPose> var2) {
      try {
         JsonObject var3 = this.resourceJson(var1.geometry);
         if (var3.has("elements") && var3.get("elements").isJsonArray()) {
            return loadBlockMesh(var3);
         }

         JsonArray var4 = var3.getAsJsonArray("minecraft:geometry");
         if (var4 != null && !var4.isEmpty()) {
            JsonObject var5 = var4.get(0).getAsJsonObject();
            JsonObject var6 = var5.getAsJsonObject("description");
            float var7 = var6 != null && var6.has("texture_width") ? var6.get("texture_width").getAsFloat() : 64.0F;
            float var8 = var6 != null && var6.has("texture_height") ? var6.get("texture_height").getAsFloat() : 64.0F;
            LinkedHashMap var9 = new LinkedHashMap();
            JsonArray var10 = var5.getAsJsonArray("bones");
            if (var10 == null) {
               return RecoveredMmClass.Mesh.empty();
            }

            for (JsonElement var12 : var10) {
               JsonObject var13 = var12.getAsJsonObject();
               String var14 = str(var13, "name", UUID.randomUUID().toString());
               String var15 = str(var13, "parent", "");
               Vector3f var16 = vec(var13.getAsJsonArray("pivot"));
               Vector3f var17 = vec(var13.getAsJsonArray("rotation"));
               var9.put(var14, new RecoveredMmClass.Bone(var14, var15, var16, var17, var13.getAsJsonArray("cubes")));
            }

            float[] var23 = rawMeshBounds(var10);
            ArrayList var24 = new ArrayList();
            HashMap var25 = new HashMap();

            for (Object recoveredElement1158 : var9.values()) {
               RecoveredMmClass.Bone var27 = (RecoveredMmClass.Bone)recoveredElement1158;
               Matrix4f var28 = boneTransform(var27, var9, var25, var2);
               if (var27.cubes != null) {
                  for (JsonElement var18 : var27.cubes) {
                     bakeCube(var18.getAsJsonObject(), var28, var7, var8, var24);
                  }
               }
            }

            return normalize(var24, var23);
         } else {
            return RecoveredMmClass.Mesh.empty();
         }
      } catch (Exception var22) {
         return RecoveredMmClass.Mesh.empty();
      }
   }

   private JsonObject resourceJson(Identifier var1) {
      return this.jsonResources.computeIfAbsent(var1, var1x -> {
         try {
            return this.jsonLoader.apply(var1x);
         } catch (Exception var6) {
            return new JsonObject();
         }
      });
   }

   public record AnimatedMesh(long frame, RecoveredMmClass.Mesh mesh) {
      public AnimatedMesh {
      }
   }

   public record AnimationPose(Vector3f rotation, Vector3f position, Vector3f scale) {
      private static final RecoveredMmClass.AnimationPose IDENTITY = new RecoveredMmClass.AnimationPose(
         new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F)
      );

      public AnimationPose {
      }
   }

   public record Asset(String id, String category, Identifier geometry, Identifier animation, Identifier texture, Identifier metadataId) {
      public Asset {
      }
   }

   public record Bone(String name, String parent, Vector3f pivot, Vector3f rotation, JsonArray cubes) {
      public Bone {
      }
   }

   public record Face(float u1, float v1, float u2, float v2, int rotation) {
      public Face {
      }
   }

   public record Mesh(
      List<RecoveredMmClass.V> vertices, float cx, float cy, float cz, float span, float rawCx, float rawCy, float rawCz, boolean playerSpaceMesh
   ) {
      public Mesh {
      }

      public static RecoveredMmClass.Mesh empty() {
         return new RecoveredMmClass.Mesh(List.of(), 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, false);
      }
   }

   public record Metadata(
      float scale,
      float x,
      float y,
      float z,
      float previewScale,
      float previewYaw,
      float previewPitch,
      float previewY,
      boolean rawOffset,
      String placement,
      String format,
      String attachment
   ) {
      private static final RecoveredMmClass.Metadata DEFAULT = new RecoveredMmClass.Metadata(
         1.0F, 0.0F, 0.0F, 0.0F, 1.0F, -38.0F, 22.0F, 0.0F, false, "orbit", "bedrock", ""
      );

      public Metadata {
      }
   }

   public record PreviewFace(
      RecoveredMmClass.PreviewVertex a, RecoveredMmClass.PreviewVertex b, RecoveredMmClass.PreviewVertex c, RecoveredMmClass.PreviewVertex d, float depth
   ) {
      public PreviewFace {
      }
   }

   public record PreviewVertex(float x, float y, float u, float v, float depth) {
      public PreviewVertex {
      }
   }

   public record V(float x, float y, float z, float u, float v) {
      public V {
      }
   }
}
