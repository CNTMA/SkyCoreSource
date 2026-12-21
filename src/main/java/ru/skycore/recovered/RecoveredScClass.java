package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import ru.skycore.module.movement.NoWebModule;

public final class RecoveredScClass {
   private static final int PART_COUNT = 16;
   private static final Identifier CAPE_TEXTURE = Identifier.parse("skycore:textures/cape.png");

   private static double getAngle(RecoveredShClass var0, RecoveredShClass var1) {
      RecoveredShClass var2 = var1.clone().subtract(var0);
      return Math.toDegrees(Math.atan2(var2.x, var2.y)) + 180.0;
   }

   private static void put(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
   ) {
      Vector3f var10 = var1.transformPosition(var2, var3, var4, new Vector3f());
      var0.add(new RecoveredScClass.Vert(var10.x, var10.y, var10.z, var5, var6, var7, var8, var9));
   }

   private static float getRotation(float var0, int var1, RecoveredSiClass var2) {
      if (var2 == null || var2.points == null || var2.points.isEmpty()) {
         return 0.0F;
      } else if (var1 == 15) {
         return getRotation(var0, var1 - 1, var2);
      } else {
         return var1 >= 0 && var1 + 1 < var2.points.size()
            ? (float)getAngle(var2.points.get(var1).getLerpedPos(var0), var2.points.get(var1 + 1).getLerpedPos(var0))
            : 0.0F;
      }
   }

   private static void addFrontVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         float var10 = var3;
         var3 = var6;
         var6 = var10;
      }

      if (var4 < var7) {
         float var19 = var4;
         var4 = var7;
         var7 = var19;
         Matrix4f var11 = var1;
         var1 = var2;
         var2 = var11;
      }

      float var20 = 0.1875F;
      float var21 = 0.34375F;
      float var12 = 0.03125F;
      float var13 = 0.53125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var2, var3, var4, var5, var21, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var4, var5, var20, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var6, var7, var8, var20, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var3, var7, var8, var21, var12, 1.0F, 0.0F, 0.0F);
   }

   private static float easeOutSine(float var0) {
      return (float)Math.sin(var0 * Math.PI / 2.0);
   }

   private RecoveredScClass() {
   }

   public static void render(PoseStack var0, SubmitNodeCollector var1, AbstractClientPlayer var2, float var3, int var4) {
      Matrix4f var5 = new Matrix4f(var0.last().pose());
      Matrix4f var6 = new Matrix4f(var5).invert();
      ArrayList var7 = new ArrayList(384);
      Matrix4f var8 = null;

      for (int var9 = 0; var9 < 16; var9++) {
         modifyPoseStack(var0, var2, var3, var9);
         Matrix4f var10 = new Matrix4f(var0.last().pose());
         if (var8 == null) {
            var8 = new Matrix4f(var10);
         }

         Matrix4f var11 = new Matrix4f(var6).mul(var10);
         Matrix4f var12 = new Matrix4f(var6).mul(var8);
         if (var9 == 0) {
            addTopVertex(var7, var11, var12, 0.3F, 0.0F, 0.0F, -0.3F, 0.0F, -0.06F, var9);
         }

         if (var9 == 15) {
            addBottomVertex(var7, var11, var11, 0.3F, (var9 + 1) * 0.06F, 0.0F, -0.3F, (var9 + 1) * 0.06F, -0.06F, var9);
         }

         addLeftVertex(var7, var11, var12, -0.3F, (var9 + 1) * 0.06F, 0.0F, -0.3F, var9 * 0.06F, -0.06F, var9);
         addRightVertex(var7, var11, var12, 0.3F, (var9 + 1) * 0.06F, 0.0F, 0.3F, var9 * 0.06F, -0.06F, var9);
         addBackVertex(var7, var11, var12, 0.3F, (var9 + 1) * 0.06F, -0.06F, -0.3F, var9 * 0.06F, -0.06F, var9);
         addFrontVertex(var7, var12, var11, 0.3F, (var9 + 1) * 0.06F, 0.0F, -0.3F, var9 * 0.06F, 0.0F, var9);
         var8 = var10;
         var0.popPose();
      }

      var1.submitCustomGeometry(var0, RenderTypes.entityCutout(CAPE_TEXTURE), (var2x, var3x) -> {
         for (Object recoveredElement120 : var7) {
            RecoveredScClass.Vert var5x = (RecoveredScClass.Vert)recoveredElement120;
            write(var3x, var2x, var5x, var4);
         }
      });
   }

   private static void addBackVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         float var10 = var3;
         var3 = var6;
         var6 = var10;
      }

      if (var4 < var7) {
         float var19 = var4;
         var4 = var7;
         var7 = var19;
         Matrix4f var11 = var1;
         var1 = var2;
         var2 = var11;
      }

      float var20 = 0.015625F;
      float var21 = 0.171875F;
      float var12 = 0.03125F;
      float var13 = 0.53125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var2, var3, var7, var5, var21, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var5, var20, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var6, var4, var8, var20, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var3, var4, var8, var21, var13, 1.0F, 0.0F, 0.0F);
   }

   private static void addTopVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         float var10 = var3;
         var3 = var6;
         var6 = var10;
      }

      if (var4 < var7) {
         float var19 = var4;
         var4 = var7;
         var7 = var19;
      }

      float var20 = 0.015625F;
      float var11 = 0.171875F;
      float var12 = 0.0F;
      float var13 = 0.03125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var2, var3, var7, var5, var11, var13, 0.0F, 1.0F, 0.0F);
      put(var0, var2, var6, var7, var5, var20, var13, 0.0F, 1.0F, 0.0F);
      put(var0, var1, var6, var4, var8, var20, var12, 0.0F, 1.0F, 0.0F);
      put(var0, var1, var3, var4, var8, var11, var12, 0.0F, 1.0F, 0.0F);
   }

   private static void write(VertexConsumer var0, Pose var1, RecoveredScClass.Vert var2, int var3) {
      var0.addVertex(var1, var2.x, var2.y, var2.z)
         .setColor(1.0F, 1.0F, 1.0F, 1.0F)
         .setUv(var2.u, var2.v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(var3)
         .setNormal(var1, var2.nx, var2.ny, var2.nz);
   }

   private static void addBottomVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         float var10 = var3;
         var3 = var6;
         var6 = var10;
      }

      if (var4 < var7) {
         float var19 = var4;
         var4 = var7;
         var7 = var19;
      }

      float var20 = 0.171875F;
      float var11 = 0.328125F;
      float var12 = 0.0F;
      float var13 = 0.03125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var2, var3, var7, var8, var11, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var8, var20, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var6, var4, var5, var20, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var3, var4, var5, var11, var13, 1.0F, 0.0F, 0.0F);
   }

   private static float getNaturalWindSwing(int var0, boolean var1) {
      long var2 = System.currentTimeMillis() / (var1 ? 9 : 3) % 360L;
      float var4 = (var0 + 1) / 16.0F;
      return RecoveredSdClass.config.windMode == RecoveredSeClass.WAVES ? (float)(Math.sin(Math.toRadians(var4 * 360.0F - (float)var2)) * 3.0) : 0.0F;
   }

   private static void addRightVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         var6 = var3;
      }

      if (var4 < var7) {
         float var10 = var4;
         var4 = var7;
         var7 = var10;
      }

      float var19 = 0.171875F;
      float var11 = 0.1875F;
      float var12 = 0.03125F;
      float var13 = 0.53125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var1, var6, var4, var8, var19, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var6, var4, var5, var11, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var5, var11, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var8, var19, var12, 1.0F, 0.0F, 0.0F);
   }

   private static void addLeftVertex(
      List<RecoveredScClass.Vert> var0, Matrix4f var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      if (var3 < var6) {
         var6 = var3;
      }

      if (var4 < var7) {
         float var10 = var4;
         var4 = var7;
         var7 = var10;
      }

      float var19 = 0.0F;
      float var11 = 0.015625F;
      float var12 = 0.03125F;
      float var13 = 0.53125F;
      float var14 = var13 - var12;
      float var15 = var14 / 16.0F;
      var13 = var12 + var15 * (var9 + 1);
      var12 += var15 * var9;
      put(var0, var1, var6, var4, var5, var11, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var1, var6, var4, var8, var19, var13, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var8, var19, var12, 1.0F, 0.0F, 0.0F);
      put(var0, var2, var6, var7, var5, var11, var12, 1.0F, 0.0F, 0.0F);
   }

   private static void modifyPoseStackSimulation(PoseStack var0, AbstractClientPlayer var1, float var2, int var3) {
      RecoveredSiClass var4 = ((RecoveredRzClass)var1).getSimulation();
      if (var4 == null || var4.getPoints().isEmpty() || var4.getPoints().size() <= var3) {
         if (var4 != null && var4.getPoints().isEmpty()) {
            var4.init(16);
         }

         if (var4 == null || var4.getPoints().isEmpty() || var4.getPoints().size() <= var3) {
            modifyPoseStackVanilla(var0, var1, var2, var3);
            return;
         }
      }

      var0.pushPose();
      double var5 = var1.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? 0.125 : 0.15;
      var0.translate(0.0, 0.0, var5);
      RecoveredSiClass.Point var7 = var4.getPoints().get(0);
      float var8 = var4.getPoints().get(var3).getLerpX(var2) - var7.getLerpX(var2);
      if (var8 > 0.0F) {
         var8 = 0.0F;
      }

      float var9 = var7.getLerpY(var2) - var3 - var4.getPoints().get(var3).getLerpY(var2);
      float var10 = var7.getLerpZ(var2) - var4.getPoints().get(var3).getLerpZ(var2);
      float var11 = getRotation(var2, var3, var4);
      float var12 = 0.0F;
      if (NoWebModule.isVisuallyCrouching(var1)) {
         var12 += 25.0F;
         var0.translate(0.0, 0.15F, 0.0);
      }

      float var13 = getNaturalWindSwing(var3, var1.isUnderWater());
      var0.mulPose(Axis.XP.rotationDegrees(6.0F + var12 + var13));
      var0.mulPose(Axis.ZP.rotationDegrees(0.0F));
      var0.mulPose(Axis.YP.rotationDegrees(180.0F));
      var0.translate(-var10 / 16.0F, var9 / 16.0F, var8 / 16.0F);
      var0.translate(0.0, 0.03, -0.03);
      var0.translate(0.0, var3 * 1.0F / 16.0F, 0.0);
      var0.mulPose(Axis.XP.rotationDegrees(-var11));
      var0.translate(0.0, -var3 * 1.0F / 16.0F, 0.0);
      var0.translate(0.0, -0.03, 0.03);
   }

   private static void modifyPoseStackVanilla(PoseStack var0, AbstractClientPlayer var1, float var2, int var3) {
      var0.pushPose();
      var0.translate(0.0, 0.0, 0.125);
      ClientAvatarState var4 = var1.avatarState();
      double var5 = var4.getInterpolatedCloakX(var2) - Mth.lerp(var2, var1.xo, var1.getX());
      double var7 = var4.getInterpolatedCloakY(var2) - Mth.lerp(var2, var1.yo, var1.getY());
      double var9 = var4.getInterpolatedCloakZ(var2) - Mth.lerp(var2, var1.zo, var1.getZ());
      float var11 = var1.yBodyRotO + (var1.yBodyRot - var1.yBodyRotO);
      double var12 = Mth.sin(var11 * (float) (Math.PI / 180.0));
      double var14 = -Mth.cos(var11 * (float) (Math.PI / 180.0));
      float var16 = (float)var7 * 10.0F;
      var16 = Mth.clamp(var16, -6.0F, 32.0F);
      float var17 = (float)(var5 * var12 + var9 * var14) * easeOutSine(0.0625F * var3) * 100.0F;
      var17 = Mth.clamp(var17, 0.0F, 150.0F * easeOutSine(0.0625F * var3));
      float var18 = (float)(var5 * var14 - var9 * var12) * 100.0F;
      var18 = Mth.clamp(var18, -20.0F, 20.0F);
      double var19 = var1.getDeltaMovement().horizontalDistance();
      float var21 = (float)Math.min(var19 * 4.0, 1.0);
      var16 += Mth.sin((float)(System.currentTimeMillis() / 100.0) * 6.0F) * 32.0F * var21;
      if (NoWebModule.isVisuallyCrouching(var1)) {
         var16 += 25.0F;
         var0.translate(0.0, 0.15F, 0.0);
      }

      float var22 = getNaturalWindSwing(var3, var1.isUnderWater());
      var0.mulPose(Axis.XP.rotationDegrees(6.0F + var17 / 2.0F + var16 + var22));
      var0.mulPose(Axis.ZP.rotationDegrees(var18 / 2.0F));
      var0.mulPose(Axis.YP.rotationDegrees(180.0F - var18 / 2.0F));
   }

   private static void modifyPoseStack(PoseStack var0, AbstractClientPlayer var1, float var2, int var3) {
      if (RecoveredSdClass.config.capeMovement == RecoveredSaClass.BASIC_SIMULATION) {
         modifyPoseStackSimulation(var0, var1, var2, var3);
      } else {
         modifyPoseStackVanilla(var0, var1, var2, var3);
      }
   }

   public record Vert(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
      public Vert {
      }
   }
}
