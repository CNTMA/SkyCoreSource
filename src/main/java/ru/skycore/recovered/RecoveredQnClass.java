package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class RecoveredQnClass {
   private static boolean levelProjectionCaptured;
   private static final Matrix4f LEVEL_PROJECTION = new Matrix4f();

   public static void captureLevelProjection(Matrix4fc var0) {
      LEVEL_PROJECTION.set(var0);
      levelProjectionCaptured = true;
   }

   private RecoveredQnClass() {
   }

   public static Vec3 interpolatedPosition(Entity var0, float var1) {
      return new Vec3(Mth.lerp(var1, var0.xOld, var0.getX()), Mth.lerp(var1, var0.yOld, var0.getY()), Mth.lerp(var1, var0.zOld, var0.getZ()));
   }

   public static RecoveredQnClass.ScreenPoint projectToScreen(Minecraft var0, Vec3 var1) {
      if (var1 != null && var0.getWindow() != null && var0.gameRenderer != null && levelProjectionCaptured) {
         CameraRenderState var2 = var0.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
         if (!var2.initialized) {
            return null;
         }

         int var3 = var0.getWindow().getGuiScaledWidth();
         int var4 = var0.getWindow().getGuiScaledHeight();
         if (var3 > 0 && var4 > 0) {
            Vector4f var5 = new Vector4f((float)(var1.x - var2.pos.x()), (float)(var1.y - var2.pos.y()), (float)(var1.z - var2.pos.z()), 1.0F);
            var2.viewRotationMatrix.transform(var5);
            LEVEL_PROJECTION.transform(var5);
            if (var5.w <= 1.0E-4F) {
               return null;
            } else {
               float var6 = var5.x / var5.w;
               float var7 = var5.y / var5.w;
               if (!(Math.abs(var6) > 2.0F) && !(Math.abs(var7) > 2.0F)) {
                  float var8 = (var6 + 1.0F) * 0.5F * var3;
                  float var9 = (1.0F - var7) * 0.5F * var4;
                  return new RecoveredQnClass.ScreenPoint(var8, var9);
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static Matrix4f levelProjectionCopy() {
      return levelProjectionCaptured ? new Matrix4f(LEVEL_PROJECTION) : null;
   }

   public record ScreenPoint(float x, float y) {
      public ScreenPoint {
      }
   }
}
