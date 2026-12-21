package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import ru.skycore.mixin.LivingEntityRendererMixin_q;
import ru.skycore.mixin.ModelPartMixin_t;

public final class RecoveredQgClass {
   private static Vec3 transform(Vertex var0, Pose var1, Vec3 var2, float var3) {
      Vector3f var4 = var1.pose().transformPosition(var0.worldX(), var0.worldY(), var0.worldZ(), new Vector3f());
      return var2.add(var4.x * var3, var4.y * var3, var4.z * var3);
   }

   private static int gradientColor(Vec3 var0, Vec3 var1, float var2, int var3, int var4) {
      double var5 = var0.y - var1.y;
      double var7 = var0.x - var1.x;
      float var9 = (float)(0.5 + 0.5 * Math.sin(var2 * 1.5 + var5 * 2.7 + var7 * 0.65));
      return RecoveredPmClass.lerp(var3, var4, var9);
   }

   private RecoveredQgClass() {
   }

   private static void appendPart(ModelPart var0, PoseStack var1, Vec3 var2, int var3, int var4, float var5, float var6) {
      if (var0.visible) {
         ModelPartMixin_t var7 = (ModelPartMixin_t)(Object)var0;
         List<Cube> var8 = var7.skycore$getCubes();
         Map<String, ModelPart> var9 = var7.skycore$getChildren();
         if (!var8.isEmpty() || !var9.isEmpty()) {
            var1.pushPose();
            var0.translateAndRotate(var1);
            if (!var0.skipDraw) {
               Pose var10 = var1.last();

               for (Object recoveredElement50 : var8) {
                  Cube var12 = (Cube)recoveredElement50;
                  appendCube(var12, var10, var2, var3, var4, var5, var6);
               }
            }

            for (Object recoveredElement55 : var9.values()) {
               ModelPart var17 = (ModelPart)recoveredElement55;
               appendPart(var17, var1, var2, var3, var4, var5, var6);
            }

            var1.popPose();
         }
      }
   }

   private static void appendCube(Cube var0, Pose var1, Vec3 var2, int var3, int var4, float var5, float var6) {
      for (Polygon var10 : var0.polygons) {
         Vertex[] var11 = var10.vertices();
         if (var11.length >= 3) {
            Vec3 var12 = transform(var11[0], var1, var2, var6);
            int var13 = gradientColor(var12, var2, var5, var3, var4);

            for (int var14 = 1; var14 + 1 < var11.length; var14++) {
               Vec3 var15 = transform(var11[var14], var1, var2, var6);
               Vec3 var16 = transform(var11[var14 + 1], var1, var2, var6);
               RecoveredQlClass.addFacet(var12, var15, var16, var13, gradientColor(var15, var2, var5, var3, var4), gradientColor(var16, var2, var5, var3, var4));
            }
         }
      }
   }

   public static void addModel(LivingEntity var0, Vec3 var1, float var2, int var3, int var4, float var5) {
      if (var0 != null && var1 != null) {
         Minecraft var6 = Minecraft.getInstance();
         EntityRenderer var7 = var6.getEntityRenderDispatcher().getRenderer(var0);
         if (var7 instanceof LivingEntityRenderer var8 && var7.createRenderState(var0, var2) instanceof LivingEntityRenderState var10) {
            EntityModel var11 = var8.getModel();
            var11.setupAnim(var10);
            PoseStack var12 = new PoseStack();
            if (var10.hasPose(net.minecraft.world.entity.Pose.SLEEPING) && var10.bedOrientation != null) {
               float var13 = var10.eyeHeight - 0.1F;
               var12.translate(-var10.bedOrientation.getStepX() * var13, 0.0F, -var10.bedOrientation.getStepZ() * var13);
            }

            float var20 = var10.scale;
            var12.scale(var20, var20, var20);
            LivingEntityRendererMixin_q var14 = (LivingEntityRendererMixin_q)var8;
            var14.skycore$invokeSetupRotations(var10, var12, var10.bodyRot, var20);
            var12.scale(-1.0F, -1.0F, 1.0F);
            var14.skycore$invokeScale(var10, var12);
            var12.translate(0.0F, -1.501F, 0.0F);
            int var15 = RecoveredPmClass.withAlpha(var3, 34);
            int var16 = RecoveredPmClass.withAlpha(var3, 76);
            appendPart(var11.root(), var12, var1, var15, var15, var5, 1.085F);
            appendPart(var11.root(), var12, var1, var16, var16, var5, 1.042F);
            appendPart(var11.root(), var12, var1, var3, var4, var5, 1.0F);
         }
      }
   }
}
