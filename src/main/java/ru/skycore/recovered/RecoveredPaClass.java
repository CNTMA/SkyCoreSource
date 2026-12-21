package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class RecoveredPaClass {
   public static Vec3 interpolatedPosition(Entity var0, float var1) {
      return new Vec3(Mth.lerp(var1, var0.xOld, var0.getX()), Mth.lerp(var1, var0.yOld, var0.getY()), Mth.lerp(var1, var0.zOld, var0.getZ()));
   }

   public static Matrix4f cameraViewPose(Camera var0) {
      return RecoveredPeClass.view(var0.getViewRotationMatrix(new Matrix4f()));
   }

   public static Matrix4f buildBillboardPose(Camera var0, Vec3 var1, double var2, float var4) {
      if (RecoveredPeClass.active()) {
         return RecoveredPeClass.billboard(var1, var2, var4);
      }

      Vec3 var5 = var0.position();
      PoseStack var6 = new PoseStack();
      var6.mulPose(Axis.XP.rotationDegrees(var0.xRot()));
      var6.mulPose(Axis.YP.rotationDegrees(var0.yRot() + 180.0F));
      var6.translate(var1.x - var5.x, var1.y - var5.y + var2, var1.z - var5.z);
      var6.mulPose(Axis.YP.rotationDegrees(-var0.yRot()));
      var6.mulPose(Axis.XP.rotationDegrees(var0.xRot()));
      if (var4 != 0.0F) {
         var6.mulPose(Axis.ZP.rotationDegrees(var4));
      }

      return new Matrix4f(var6.last().pose());
   }

   public static Vector4f toViewSpace(Vec3 var0, Vec3 var1, Matrix4f var2) {
      return new Vector4f((float)(var0.x - var1.x), (float)(var0.y - var1.y), (float)(var0.z - var1.z), 1.0F).mul(var2);
   }

   private RecoveredPaClass() {
   }
}
