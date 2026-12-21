package ru.skycore.recovered;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class RecoveredNmClass {
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder().withSampler("PetSampler").build();
   private final Map<RecoveredNnClass, RecoveredNmClass.PetMesh> cache;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/pet_mesh"))
      .withVertexShader(Identifier.parse("skycore:core/pet_mesh"))
      .withFragmentShader(Identifier.parse("skycore:core/pet_mesh"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private final RecoveredPqClass gpu;
   private static final RenderPipeline DRAGON_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/pet_mesh_dragon"))
      .withVertexShader(Identifier.parse("skycore:core/pet_mesh"))
      .withFragmentShader(Identifier.parse("skycore:core/pet_mesh"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .build();
   private final Map<String, RecoveredNmClass.PetMesh> sceneMeshes = new HashMap<>();
   private static final float[] ZERO3 = new float[]{0.0F, 0.0F, 0.0F};
   private static final float[] IDENTITY4 = new float[]{0.0F, 0.0F, 0.0F, 1.0F};

   private void emitNode(RecoveredNmClass.FrameContext var1, int var2, Matrix4f var3) {
      if (var2 >= 0 && var2 < var1.mesh.nodes.size()) {
         RecoveredNmClass.PetNode var4 = var1.mesh.nodes.get(var2);
         Matrix4f var5 = new Matrix4f(var3)
            .translate(var4.translation[0], var4.translation[1], var4.translation[2])
            .rotate(new Quaternionf(var4.rotation[0], var4.rotation[1], var4.rotation[2], var4.rotation[3]))
            .scale(var4.scale[0], var4.scale[1], var4.scale[2]);
         this.applyAnimation(var1, var4.name, var5);

         for (RecoveredNmClass.PetVertex var7 : var4.vertices) {
            Vector3f var8 = new Vector3f(var7.x, var7.y, var7.z);
            var5.transformPosition(var8);
            this.emitVertex(var1, var8, var7);
         }

         for (int var9 : var4.children) {
            this.emitNode(var1, var9, var5);
         }
      }
   }

   private static RecoveredNmClass.NodeTransform blend(RecoveredNmClass.NodeTransform var0, RecoveredNmClass.NodeTransform var1, float var2) {
      if (var0 == null && var1 == null) {
         return null;
      }

      RecoveredNmClass.NodeTransform var3 = var0 == null ? RecoveredNmClass.NodeTransform.IDENTITY : var0;
      RecoveredNmClass.NodeTransform var4 = var1 == null ? var3 : var1;
      float[] var5 = null;
      if (var3.translation != null || var4.translation != null) {
         float[] var6 = var3.translation == null ? ZERO3 : var3.translation;
         float[] var7 = var4.translation == null ? var6 : var4.translation;
         var5 = new float[]{var6[0] + (var7[0] - var6[0]) * var2, var6[1] + (var7[1] - var6[1]) * var2, var6[2] + (var7[2] - var6[2]) * var2};
      }

      float[] var13 = null;
      if (var3.rotation != null || var4.rotation != null) {
         float[] var14 = var3.rotation == null ? IDENTITY4 : var3.rotation;
         float[] var8 = var4.rotation == null ? var14 : var4.rotation;
         Quaternionf var9 = new Quaternionf(var14[0], var14[1], var14[2], var14[3]).slerp(new Quaternionf(var8[0], var8[1], var8[2], var8[3]), var2);
         var13 = new float[]{var9.x, var9.y, var9.z, var9.w};
      }

      return new RecoveredNmClass.NodeTransform(var5, var13);
   }

   private static List<RecoveredNmClass.PetVertex> boxVertices(float[] var0, float[] var1, int var2) {
      float var3 = var0[0] - var1[0];
      float var4 = var0[1] - var1[1];
      float var5 = var0[2] - var1[2];
      float var6 = var3 + var0[3];
      float var7 = var4 + var0[4];
      float var8 = var5 + var0[5];
      float[][] var9 = new float[][]{
         {var3, var4, var5, var3, var7, var5, var6, var7, var5, var6, var4, var5},
         {var6, var4, var8, var6, var7, var8, var3, var7, var8, var3, var4, var8},
         {var3, var4, var8, var3, var7, var8, var3, var7, var5, var3, var4, var5},
         {var6, var4, var5, var6, var7, var5, var6, var7, var8, var6, var4, var8},
         {var3, var7, var5, var3, var7, var8, var6, var7, var8, var6, var7, var5},
         {var3, var4, var8, var3, var4, var5, var6, var4, var5, var6, var4, var8}
      };
      float var10 = (var2 % 8 * 32 + 0.1F) / 256.0F;
      float var11 = (var2 % 8 * 32 + 31.9F) / 256.0F;
      float var12 = (var2 / 8 * 32 + 0.1F) / 64.0F;
      float var13 = (var2 / 8 * 32 + 31.9F) / 64.0F;
      float[][] var14 = new float[][]{{var10, var13}, {var10, var12}, {var11, var12}, {var11, var13}};
      int[] var15 = new int[]{0, 1, 2, 0, 2, 3};
      ArrayList var16 = new ArrayList(36);

      for (float[] var20 : var9) {
         for (int var24 : var15) {
            var16.add(new RecoveredNmClass.PetVertex(var20[var24 * 3], var20[var24 * 3 + 1], var20[var24 * 3 + 2], var14[var24][0], var14[var24][1]));
         }
      }

      return List.copyOf(var16);
   }

   private static int[] ints(JsonArray var0) {
      if (var0 == null) {
         return new int[0];
      }

      int[] var1 = new int[var0.size()];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = var0.get(var2).getAsInt();
      }

      return var1;
   }

   private RecoveredNmClass.PetMesh loadMesh(Identifier var1) {
      Minecraft var2 = Minecraft.getInstance();

      try (BufferedReader var3 = var2.getResourceManager().openAsReader(var1)) {
         JsonObject var4 = JsonParser.parseReader(var3).getAsJsonObject();
         JsonArray var5 = var4.getAsJsonObject("bounds").getAsJsonArray("min");
         JsonArray var6 = var4.getAsJsonObject("bounds").getAsJsonArray("max");
         float var7 = var5.get(1).getAsFloat();
         float var8 = (var5.get(0).getAsFloat() + var6.get(0).getAsFloat()) * 0.5F;
         float var9 = (var5.get(2).getAsFloat() + var6.get(2).getAsFloat()) * 0.5F;
         JsonArray var10 = var4.getAsJsonArray("nodes");
         ArrayList var11 = new ArrayList(var10.size());
         int var12 = 0;

         for (int var13 = 0; var13 < var10.size(); var13++) {
            JsonObject var14 = var10.get(var13).getAsJsonObject();
            String var15 = var14.has("name") ? var14.get("name").getAsString() : "";
            float[] var16 = floats(var14.getAsJsonArray("translation"), 3, new float[]{0.0F, 0.0F, 0.0F});
            float[] var17 = floats(var14.getAsJsonArray("rotation"), 4, new float[]{0.0F, 0.0F, 0.0F, 1.0F});
            float[] var18 = floats(var14.getAsJsonArray("scale"), 3, new float[]{1.0F, 1.0F, 1.0F});
            int[] var19 = ints(var14.getAsJsonArray("children"));
            ArrayList var20 = new ArrayList();
            JsonArray var21 = var14.getAsJsonArray("triangles");
            if (var21 != null) {
               for (int var22 = 0; var22 < var21.size(); var22++) {
                  JsonArray var23 = var21.get(var22).getAsJsonArray();

                  for (int var24 = 0; var24 < var23.size(); var24++) {
                     JsonArray var25 = var23.get(var24).getAsJsonArray();
                     var20.add(
                        new RecoveredNmClass.PetVertex(
                           var25.get(0).getAsFloat(),
                           var25.get(1).getAsFloat(),
                           var25.get(2).getAsFloat(),
                           var25.get(3).getAsFloat(),
                           var25.get(4).getAsFloat()
                        )
                     );
                  }
               }
            }

            var12 += var20.size();
            var11.add(new RecoveredNmClass.PetNode(var15, var16, var17, var18, var19, List.copyOf(var20)));
         }

         int[] var30 = ints(var4.getAsJsonArray("rootNodes"));
         List<RecoveredNmClass.ModelAnimation> var31 = readAnimations(var4.getAsJsonArray("animations"));
         return new RecoveredNmClass.PetMesh(List.copyOf(var11), var30, var8, var9, var7, var12, var31);
      } catch (Exception var29) {
         return RecoveredNmClass.PetMesh.empty();
      }
   }

   private RecoveredNmClass.PetMesh loadBoxModel(Identifier var1, String var2) {
      Minecraft var3 = Minecraft.getInstance();

      try (BufferedReader var4 = var3.getResourceManager().openAsReader(var1)) {
         JsonArray var5 = JsonParser.parseReader(var4).getAsJsonObject().getAsJsonArray(var2);
         ArrayList var6 = new ArrayList(var5.size());
         float var7 = Float.POSITIVE_INFINITY;
         float var8 = Float.POSITIVE_INFINITY;
         float var9 = Float.POSITIVE_INFINITY;
         float var10 = Float.NEGATIVE_INFINITY;
         float var11 = Float.NEGATIVE_INFINITY;
         int var12 = 0;

         for (int var13 = 0; var13 < var5.size(); var13++) {
            JsonObject var14 = var5.get(var13).getAsJsonObject();
            float[] var15 = floats(var14.getAsJsonArray("box"));
            float[] var16 = floats(var14.getAsJsonArray("pivot"), 3, new float[]{0.0F, 0.0F, 0.0F});
            float var17 = var14.has("phase") ? var14.get("phase").getAsFloat() : 1.0F;
            int var18 = var14.get("tile").getAsInt();
            String var19 = var14.get("group").getAsString();
            String var20 = "leg".equals(var19) ? (var17 >= 0.0F ? "leg_positive" : "leg_negative") : var19;
            List<RecoveredNmClass.PetVertex> var21 = boxVertices(var15, var16, var18);
            var12 += var21.size();
            var6.add(new RecoveredNmClass.PetNode(var20, var16, new float[]{0.0F, 0.0F, 0.0F, 1.0F}, new float[]{1.0F, 1.0F, 1.0F}, new int[0], var21));
            var7 = Math.min(var7, var15[0]);
            var8 = Math.min(var8, var15[1]);
            var9 = Math.min(var9, var15[2]);
            var10 = Math.max(var10, var15[0] + var15[3]);
            var11 = Math.max(var11, var15[2] + var15[5]);
         }

         int[] var27 = new int[var6.size()];
         int var28 = 0;

         while (var28 < var27.length) {
            var27[var28] = var28++;
         }

         return new RecoveredNmClass.PetMesh(List.copyOf(var6), var27, (var7 + var10) * 0.5F, (var9 + var11) * 0.5F, var8, var12, List.of());
      } catch (Exception var26) {
         return RecoveredNmClass.PetMesh.empty();
      }
   }

   private static List<RecoveredNmClass.ModelAnimation> readAnimations(JsonArray var0) {
      if (var0 == null) {
         return List.of();
      }

      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         JsonObject var3 = var0.get(var2).getAsJsonObject();
         String var4 = var3.has("name") ? var3.get("name").getAsString() : "";
         float var5 = var3.has("duration") ? var3.get("duration").getAsFloat() : 0.0F;
         ArrayList var6 = new ArrayList();
         JsonArray var7 = var3.getAsJsonArray("channels");
         if (var7 != null) {
            for (int var8 = 0; var8 < var7.size(); var8++) {
               JsonObject var9 = var7.get(var8).getAsJsonObject();
               String var10 = var9.has("node") ? var9.get("node").getAsString() : "";
               String var11 = var9.has("path") ? var9.get("path").getAsString() : "";
               float[] var12 = floats(var9.getAsJsonArray("times"));
               float[][] var13 = matrix(var9.getAsJsonArray("values"));
               var6.add(new RecoveredNmClass.AnimationChannel(var10, var11, var12, var13));
            }
         }

         var1.add(new RecoveredNmClass.ModelAnimation(var4, var5, List.copyOf(var6)));
      }

      return List.copyOf(var1);
   }

   public void renderPhotoFace(String var1, Vec3 var2, float var3, RecoveredNmClass.ScenePose var4) {
      RecoveredNmClass.PetMesh var5 = this.sceneMeshes
         .computeIfAbsent("face_" + var1, var1x -> this.loadMesh(Identifier.parse("skycore:models/pet/duplishe_" + var1x + ".json")));
      this.renderMesh(RecoveredNnClass.PENGUIN, var5, Identifier.parse("skycore:textures/pet/duplishe_" + var1 + ".jpg"), var2, var3, 0.0F, 0.0F, var4);
   }

   private static float legacyBaseY(RecoveredNnClass var0) {
      return var0 == RecoveredNnClass.DRAGON ? 0.8F : 1.2F;
   }

   private static void applyFallbackRigAnimation(RecoveredNnClass var0, Matrix4f var1, String var2, float var3, float var4) {
      float var5 = (float)Math.sin(var4 * 8.0F) * 34.0F * var3;
      float var6 = (float)Math.sin(var4 * 1.6F);
      if (var0 == RecoveredNnClass.RAT) {
         switch (var2) {
            case "head":
               var1.rotateY((float)Math.toRadians(var6 * 3.5F));
               break;
            case "leg_positive":
               var1.rotateX((float)Math.toRadians(var5 * 0.7F));
               break;
            case "leg_negative":
               var1.rotateX((float)Math.toRadians(-var5 * 0.7F));
         }
      } else if (var0 == RecoveredNnClass.MINUN) {
         switch (var2) {
            case "Head":
               var1.rotateY((float)Math.toRadians(var6 * 4.0F));
               var1.rotateX((float)Math.toRadians(var6 * 1.5F));
               break;
            case "Leg0":
               var1.rotateX((float)Math.toRadians(var5));
               break;
            case "Leg1":
               var1.rotateX((float)Math.toRadians(-var5));
               break;
            case "Arm0":
               var1.rotateZ((float)Math.toRadians(-8.0));
               var1.rotateX((float)Math.toRadians(-var5 * 0.55F));
               break;
            case "Arm1":
               var1.rotateZ((float)Math.toRadians(8.0));
               var1.rotateX((float)Math.toRadians(var5 * 0.55F));
               break;
            case "Tail":
               var1.rotateY((float)Math.toRadians(Math.sin(var4 * 2.6F) * 13.0));
               break;
            case "Ear0":
               var1.rotateZ((float)Math.toRadians(var6 * 2.0F));
               break;
            case "Ear":
               var1.rotateZ((float)Math.toRadians(-var6 * 2.0F));
         }
      } else if (var0 == RecoveredNnClass.PENGUIN) {
         switch (var2) {
            case "head":
               var1.rotateY((float)Math.toRadians(var6 * 3.5F));
               break;
            case "left_leg":
               var1.rotateX((float)Math.toRadians(var5 * 0.65F));
               break;
            case "right_leg":
               var1.rotateX((float)Math.toRadians(-var5 * 0.65F));
               break;
            case "left_arm":
               var1.rotateX((float)Math.toRadians(var5 * 0.2F));
               break;
            case "right_arm":
               var1.rotateX((float)Math.toRadians(-var5 * 0.2F));
               break;
            case "tail":
            case "tail2":
               var1.rotateY((float)Math.toRadians(var6 * 3.0F));
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private void emitVertex(RecoveredNmClass.FrameContext var1, Vector3f var2, RecoveredNmClass.PetVertex var3) {
      float var4;
      float var5;
      float var6;
      if (var1.type.legacyRig()) {
         var4 = var2.x;
         var5 = legacyBaseY(var1.type) - var2.y;
         var6 = -var2.z;
      } else {
         var4 = (var2.x - var1.mesh.centerX) * var1.type.modelScale();
         var5 = (var2.y - var1.mesh.minY) * var1.type.modelScale();
         var6 = (var2.z - var1.mesh.centerZ) * var1.type.modelScale();
      }

      var4 *= var1.pose.scale;
      var5 *= var1.pose.scale * var1.pose.height;
      var6 *= var1.pose.scale;
      float var7 = (float)Math.cos(var1.pose.roll);
      float var8 = (float)Math.sin(var1.pose.roll);
      float var9 = var4 * var7 - var5 * var8;
      var5 = var4 * var8 + var5 * var7;
      var4 = var9;
      float var10 = var1.yaw + (var1.type == RecoveredNnClass.DRAGON ? 180.0F : 0.0F);
      float var11 = (float)Math.toRadians(180.0F - var10);
      float var12 = (float)Math.sin(var11);
      float var13 = (float)Math.cos(var11);
      float var14 = var4 * var13 + var6 * var12;
      float var15 = -var4 * var12 + var6 * var13;
      Vec3 var16 = new Vec3(var1.position.x + var14, var1.position.y + var5, var1.position.z + var15);
      Vector4f var17 = RecoveredPaClass.toViewSpace(var16, var1.cameraPosition, var1.view);
      var1.builder.addVertex(var17.x, var17.y, var17.z).setUv(var3.u, var3.v).setColor(var1.pose.color);
   }

   public RecoveredNmClass() {
      this.cache = new EnumMap<>(RecoveredNnClass.class);
      this.gpu = new RecoveredPqClass("Skycore Pet Mesh Vertices");
   }

   public void render(RecoveredNnClass var1, RecoveredNoClass var2, float var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.level != null && var4.player != null && var4.gameRenderer != null) {
         Vec3 var5 = var2.interpolatedPosition(var3);
         Camera var6 = var4.gameRenderer.mainCamera();
         if (var5 != null && var6 != null && var6.isInitialized()) {
            RecoveredNmClass.PetMesh var7 = this.cache.computeIfAbsent(var1, this::loadMesh);
            if (var7.vertexCount > 0) {
               float var8 = clamp(var2.movementAmount(), 0.0F, 1.0F);
               double var9 = System.nanoTime() / 1.0E9;
               double var11 = var1.flying() ? Math.sin(var9 * 2.25) * 0.055 : Math.abs(Math.sin(var9 * 8.0)) * 0.018 * var8 - var2.landingAmount() * 0.045;
               Vec3 var13 = var5.add(0.0, var11, 0.0);
               float var14 = var2.interpolatedYaw(var3);
               this.renderMesh(var1, var7, var1.texture(), var13, var14, var8, (float)var9, RecoveredNmClass.ScenePose.NORMAL);
            }
         }
      }
   }

   private static float[] floats(JsonArray var0) {
      if (var0 == null) {
         return new float[0];
      }

      float[] var1 = new float[var0.size()];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = var0.get(var2).getAsFloat();
      }

      return var1;
   }

   public void renderScene(RecoveredNnClass var1, Vec3 var2, float var3, float var4, RecoveredNmClass.ScenePose var5) {
      this.renderMesh(var1, this.cache.computeIfAbsent(var1, this::loadMesh), var1.texture(), var2, var3, 0.0F, var4, var5);
   }

   private void applyAnimation(RecoveredNmClass.FrameContext var1, String var2, Matrix4f var3) {
      if (var1.type == RecoveredNnClass.DRAGON) {
         applyDragonAnimation(var3, var2, var1.movement, var1.seconds);
      } else if (var1.type == RecoveredNnClass.DOG) {
         applyDogAnimation(var3, var2, var1.movement, var1.seconds);
      } else {
         RecoveredNmClass.NodeTransform var4 = var1.mesh.sample(var2, var1.seconds, var1.movement);
         if (var4 != null) {
            if (var4.translation != null) {
               var3.translate(var4.translation[0], var4.translation[1], var4.translation[2]);
            }

            if (var4.rotation != null) {
               var3.rotate(new Quaternionf(var4.rotation[0], var4.rotation[1], var4.rotation[2], var4.rotation[3]));
            }

            if (var1.type != RecoveredNnClass.PENGUIN) {
               return;
            }
         }

         applyFallbackRigAnimation(var1.type, var3, var2, var1.movement, var1.seconds);
      }
   }

   public void renderProp(String var1, Vec3 var2, float var3, RecoveredNmClass.ScenePose var4) {
      RecoveredNmClass.PetMesh var5 = this.sceneMeshes
         .computeIfAbsent(var1, var1x -> this.loadMesh(Identifier.parse("skycore:models/pet/duplishe_" + var1x + ".json")));
      this.renderMesh(RecoveredNnClass.PENGUIN, var5, Identifier.parse("skycore:textures/pet/duplishe_white.png"), var2, var3, 0.0F, 0.0F, var4);
   }

   private static float[] floats(JsonArray var0, int var1, float[] var2) {
      if (var0 != null && var0.size() >= var1) {
         float[] var3 = new float[var1];

         for (int var4 = 0; var4 < var1; var4++) {
            var3[var4] = var0.get(var4).getAsFloat();
         }

         return var3;
      } else {
         return var2;
      }
   }

   private void renderMesh(
      RecoveredNnClass var1, RecoveredNmClass.PetMesh var2, Identifier var3, Vec3 var4, float var5, float var6, float var7, RecoveredNmClass.ScenePose var8
   ) {
      Minecraft var9 = Minecraft.getInstance();
      if (var9.level != null && var9.player != null && var2.vertexCount > 0) {
         Camera var10 = var9.gameRenderer.mainCamera();
         if (var10 != null && var10.isInitialized()) {
            ByteBufferBuilder var11 = ByteBufferBuilder.exactlySized(var2.vertexCount * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize());

            label219: {
               label239: {
                  try {
                     MeshData var37;
                     label221: {
                        label222: {
                           BufferBuilder var12 = new BufferBuilder(var11, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
                           RecoveredNmClass.FrameContext var13 = new RecoveredNmClass.FrameContext(var1, var2, var12, var4, var10, var5, var6, var7, var8);
                           Matrix4f var14 = new Matrix4f();

                           for (int var18 : var2.roots) {
                              this.emitNode(var13, var18, var14);
                           }

                           var37 = var12.buildOrThrow();

                           try {
                              RenderTarget var38 = var9.gameRenderer.mainRenderTarget();
                              GpuTextureView var39 = var38 != null ? var38.getColorTextureView() : null;
                              if (var39 == null) {
                                 break label222;
                              }

                              AbstractTexture var40 = var9.getTextureManager().getTexture(var3);
                              GpuTextureView var19 = var40 == null ? null : var40.getTextureView();
                              if (var19 != null) {
                                 int var20 = var37.vertexBuffer().remaining();
                                 GpuBuffer var21 = this.gpu.upload(var37);
                                 GpuSampler var22 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                                 GpuTextureView var23 = var38.getDepthTextureView();
                                 RenderPass var24 = var23 != null
                                    ? RenderSystem.getDevice()
                                       .createCommandEncoder()
                                       .createRenderPass(() -> "Skycore Pet Mesh Pass", var39, Optional.empty(), var23, OptionalDouble.empty())
                                    : RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Skycore Pet Mesh Pass", var39, Optional.empty());

                                 try {
                                    var24.setPipeline(var1 == RecoveredNnClass.DRAGON ? DRAGON_PIPELINE : PIPELINE);
                                    var24.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                                    var24.bindTexture("PetSampler", var19, var22);
                                    var24.setVertexBuffer(0, var21.slice(0L, var20));
                                    var24.draw(var2.vertexCount, 1, 0, 0);
                                    break label221;
                                 } finally {
                                    var24.close();
                                 }
                              }
                           } catch (Throwable var34) {
                              if (var37 != null) {
                                 try {
                                    var37.close();
                                 } catch (Throwable var32) {
                                    var34.addSuppressed(var32);
                                 }
                              }

                              throw var34;
                           }

                           if (var37 != null) {
                              var37.close();
                           }
                           break label239;
                        }

                        if (var37 != null) {
                           var37.close();
                        }
                        break label219;
                     }

                     if (var37 != null) {
                        var37.close();
                     }
                  } catch (Throwable var35) {
                     if (var11 != null) {
                        try {
                           var11.close();
                        } catch (Throwable var31) {
                           var35.addSuppressed(var31);
                        }
                     }

                     throw var35;
                  }

                  if (var11 != null) {
                     var11.close();
                  }

                  return;
               }

               if (var11 != null) {
                  var11.close();
               }

               return;
            }

            if (var11 != null) {
               var11.close();
            }

            return;
         }
      }
   }

   public static RenderPipeline pipeline() {
      return PIPELINE;
   }

   private RecoveredNmClass.PetMesh loadMesh(RecoveredNnClass var1) {
      return var1 == RecoveredNnClass.RAT ? this.loadBoxModel(var1.mesh(), "rat") : this.loadMesh(var1.mesh());
   }

   public static List<RenderPipeline> pipelines() {
      return List.of(PIPELINE, DRAGON_PIPELINE);
   }

   private static float smoothstep(float var0) {
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private static void applyDragonAnimation(Matrix4f var0, String var1, float var2, float var3) {
      float var4 = var3 * 1.0F;
      float var5 = (float)Math.sin(var3 * (var2 > 0.08F ? 3.2F : 1.2F));
      float var6 = (float)Math.sin(var3 * (var2 > 0.08F ? 5.5F : 1.15F));
      float var7 = (float)Math.sin(var3 * 2.1F);
      switch (var1) {
         case "head":
            var0.rotateX((float)Math.toRadians(27.5 + Math.sin(var4 * 0.6F) * 5.0));
            var0.rotateY((float)Math.toRadians(Math.sin(var4 * 0.8F) * 5.0));
            break;
         case "neck":
            var0.rotateX((float)Math.toRadians(12.5));
            break;
         case "torso":
            var0.rotateX((float)Math.toRadians(-30.0));
            var0.rotateZ((float)Math.toRadians(Math.sin(var4 * 0.4F) * 4.0));
            break;
         case "waist":
            var0.rotateX((float)Math.toRadians(-20.0));
            break;
         case "segment_1":
            var0.rotateX((float)Math.toRadians(-15.0));
            var0.rotateY(var5 * 0.6F);
            break;
         case "segment_2":
            var0.rotateX((float)Math.toRadians(-10.0));
            var0.rotateY(var5 * 0.44F);
            break;
         case "segment_3":
            var0.rotateX((float)Math.toRadians(-7.5));
            var0.rotateY(var5 * 0.3F);
            break;
         case "segment_4":
            var0.rotateX((float)Math.toRadians(-5.0));
            var0.rotateY(var5 * 0.18F);
            break;
         case "left_wing":
            var0.rotateX((float)Math.toRadians(5.0F + var6 * 7.0F));
            var0.rotateY((float)Math.toRadians(-15.0F + var6 * 4.0F));
            var0.rotateZ((float)Math.toRadians(45.0F + var6 * (var2 > 0.08F ? 55.0F : 22.0F)));
            break;
         case "right_wing":
            var0.rotateX((float)Math.toRadians(5.0F + var6 * 7.0F));
            var0.rotateY((float)Math.toRadians(15.0F - var6 * 4.0F));
            var0.rotateZ((float)Math.toRadians(-45.0F - var6 * (var2 > 0.08F ? 55.0F : 22.0F)));
            break;
         case "left_rearleg":
            var0.rotateX((float)Math.toRadians(25.0F + var7 * 5.0F));
            break;
         case "right_rearleg":
            var0.rotateX((float)Math.toRadians(25.0F - var7 * 5.0F));
            break;
         case "left_forearm":
            var0.rotateX((float)Math.toRadians(20.0F + var7 * 7.0F));
            break;
         case "right_forearm":
            var0.rotateX((float)Math.toRadians(20.0F - var7 * 7.0F));
            break;
         case "jaw":
            var0.rotateX((float)Math.toRadians(7.5 + Math.sin(var3 * 2.2F) * 2.0));
      }
   }

   private static float[][] matrix(JsonArray var0) {
      if (var0 == null) {
         return new float[0][];
      }

      float[][] var1 = new float[var0.size()][];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = floats(var0.get(var2).getAsJsonArray());
      }

      return var1;
   }

   private static void applyDogAnimation(Matrix4f var0, String var1, float var2, float var3) {
      float var4 = (float)Math.sin(var3 * 8.5F) * 42.0F * var2;
      float var5 = (float)Math.sin(var3 * 1.35F);
      switch (var1) {
         case "head":
            var0.rotateY((float)Math.toRadians(var5 * 4.0F));
            var0.rotateX((float)Math.toRadians(var5 * 1.8F));
            break;
         case "frontLeftLeg":
         case "rightBackLeg":
            var0.rotateX((float)Math.toRadians(var4));
            break;
         case "frontRightLeg":
         case "leftBackLeg":
            var0.rotateX((float)Math.toRadians(-var4));
            break;
         case "tail":
            var0.rotateZ((float)Math.toRadians(Math.sin(var3 * 4.5F) * 18.0));
      }
   }

   public record AnimationChannel(String node, String path, float[] times, float[][] values) {
      public AnimationChannel {
      }

      private float[] sample(float var1) {
         if (this.values.length == 0) {
            return null;
         }

         if (this.values.length != 1 && this.times.length >= 2) {
            int var2 = 1;

            while (var2 < this.times.length && var1 > this.times[var2]) {
               var2++;
            }

            if (var2 >= this.times.length) {
               var2 = this.times.length - 1;
            }

            int var3 = Math.max(0, var2 - 1);
            float var4 = this.times[var2] - this.times[var3];
            float var5 = var4 <= 1.0E-5F ? 0.0F : RecoveredNmClass.clamp((var1 - this.times[var3]) / var4, 0.0F, 1.0F);
            float[] var6 = this.values[Math.min(var3, this.values.length - 1)];
            float[] var7 = this.values[Math.min(var2, this.values.length - 1)];
            if ("rotation".equalsIgnoreCase(this.path) && var6.length >= 4 && var7.length >= 4) {
               Quaternionf var14 = new Quaternionf(var6[0], var6[1], var6[2], var6[3]).slerp(new Quaternionf(var7[0], var7[1], var7[2], var7[3]), var5);
               return new float[]{var14.x, var14.y, var14.z, var14.w};
            }

            int var8 = Math.min(var6.length, var7.length);
            float[] var9 = new float[var8];

            for (int var10 = 0; var10 < var8; var10++) {
               var9[var10] = var6[var10] + (var7[var10] - var6[var10]) * var5;
            }

            return var9;
         } else {
            return (float[])this.values[0].clone();
         }
      }
   }

   public record FrameContext(
      RecoveredNnClass type,
      RecoveredNmClass.PetMesh mesh,
      BufferBuilder builder,
      Vec3 position,
      Camera camera,
      float yaw,
      float movement,
      float seconds,
      RecoveredNmClass.ScenePose pose,
      Vec3 cameraPosition,
      Matrix4f view
   ) {
      private FrameContext(
         RecoveredNnClass var1,
         RecoveredNmClass.PetMesh var2,
         BufferBuilder var3,
         Vec3 var4,
         Camera var5,
         float var6,
         float var7,
         float var8,
         RecoveredNmClass.ScenePose var9
      ) {
         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var5.position(), RecoveredPaClass.cameraViewPose(var5));
      }

      public FrameContext {
      }
   }

   public record ModelAnimation(String name, float duration, List<RecoveredNmClass.AnimationChannel> channels) {
      public ModelAnimation {
      }

      private RecoveredNmClass.NodeTransform sample(String var1, float var2) {
         float var3 = this.duration > 1.0E-4F ? var2 % this.duration : 0.0F;
         float[] var4 = null;
         float[] var5 = null;

         for (RecoveredNmClass.AnimationChannel var7 : this.channels) {
            if (var7.node.equals(var1)) {
               float[] var8 = var7.sample(var3);
               if ("translation".equalsIgnoreCase(var7.path)) {
                  var4 = var8;
               } else if ("rotation".equalsIgnoreCase(var7.path)) {
                  var5 = var8;
               }
            }
         }

         return var4 == null && var5 == null ? null : new RecoveredNmClass.NodeTransform(var4, var5);
      }
   }

   public record NodeTransform(float[] translation, float[] rotation) {
      private static final RecoveredNmClass.NodeTransform IDENTITY = new RecoveredNmClass.NodeTransform(null, null);

      public NodeTransform {
      }
   }

   public static final class PetMesh {
      private final float centerZ;
      private final float minY;
      private final RecoveredNmClass.ModelAnimation idle;
      private final RecoveredNmClass.ModelAnimation pose;
      private final float centerX;
      private final int[] roots;
      private final List<RecoveredNmClass.PetNode> nodes;
      private final int vertexCount;
      private final RecoveredNmClass.ModelAnimation walk;

      private PetMesh(List<RecoveredNmClass.PetNode> var1, int[] var2, float var3, float var4, float var5, int var6, List<RecoveredNmClass.ModelAnimation> var7) {
         this.nodes = var1;
         this.roots = var2;
         this.centerX = var3;
         this.centerZ = var4;
         this.minY = var5;
         this.vertexCount = var6;
         RecoveredNmClass.ModelAnimation var8 = null;
         RecoveredNmClass.ModelAnimation var9 = null;
         RecoveredNmClass.ModelAnimation var10 = null;

         for (RecoveredNmClass.ModelAnimation var12 : var7) {
            if ("idle".equalsIgnoreCase(var12.name)) {
               var8 = var12;
            } else if (!"walk".equalsIgnoreCase(var12.name) && !"walking".equalsIgnoreCase(var12.name) && !"running".equalsIgnoreCase(var12.name)) {
               if (var12.name.toLowerCase().contains("pose")) {
                  var10 = var12;
               }
            } else {
               var9 = var12;
            }
         }

         this.idle = var8;
         this.walk = var9;
         this.pose = var10;
      }

      private static RecoveredNmClass.PetMesh empty() {
         return new RecoveredNmClass.PetMesh(List.of(), new int[0], 0.0F, 0.0F, 0.0F, 0, List.of());
      }

      private RecoveredNmClass.NodeTransform sample(String var1, float var2, float var3) {
         RecoveredNmClass.NodeTransform var4 = this.idle == null ? null : this.idle.sample(var1, var2);
         RecoveredNmClass.NodeTransform var5 = this.walk == null ? null : this.walk.sample(var1, var2);
         RecoveredNmClass.NodeTransform var6 = RecoveredNmClass.blend(var4, var5, RecoveredNmClass.smoothstep(RecoveredNmClass.clamp(var3 * 1.35F, 0.0F, 1.0F)));
         return var6 == null && this.pose != null ? this.pose.sample(var1, 0.0F) : var6;
      }
   }

   public record PetNode(String name, float[] translation, float[] rotation, float[] scale, int[] children, List<RecoveredNmClass.PetVertex> vertices) {
      public PetNode {
      }
   }

   public record PetVertex(float x, float y, float z, float u, float v) {
      public PetVertex {
      }
   }

   public record ScenePose(float scale, float height, float roll, int color) {
      public static final RecoveredNmClass.ScenePose NORMAL = new RecoveredNmClass.ScenePose(1.0F, 1.0F, 0.0F, -1);

      public ScenePose {
      }
   }
}
