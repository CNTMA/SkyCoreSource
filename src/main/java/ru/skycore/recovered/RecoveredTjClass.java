package ru.skycore.recovered;

import java.util.LinkedList;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredTjClass implements RecoveredTiClass {
   private float remainderPitch;
   private final LinkedList<Vec3> targetPositionHistory = new LinkedList<>();
   private float remainderYaw;

   public RecoveredTjClass() {
   }

   private static float randomLerp(float var0, float var1) {
      return var0 + ThreadLocalRandom.current().nextFloat() * (var1 - var0);
   }

   private static float getGcdValue() {
      float var0 = ((Double)Minecraft.getInstance().options.sensitivity().get()).floatValue() * 0.6F + 0.2F;
      return var0 * var0 * var0 * 8.0F * 0.15F;
   }

   @Override
   public void tick(LocalPlayer var1, LivingEntity var2, Vec3 var3, boolean var4) {
      if (var2 != null && var2.isAlive()) {
         long var5 = System.currentTimeMillis();
         this.targetPositionHistory.addLast(var2.getDeltaMovement());

         while (this.targetPositionHistory.size() > 7) {
            this.targetPositionHistory.removeFirst();
         }

         Vec3 var7 = var2.position();
         if (!this.targetPositionHistory.isEmpty()) {
            int var8 = Math.min(2, this.targetPositionHistory.size() - 1);
            Vec3 var9 = this.targetPositionHistory.get(var8);
            var7 = var2.position().subtract(var9.scale(0.35));
         }

         double var48 = var5 / 450.0;
         float var10 = RecoveredSqClass.perlin1D(var48) * 0.1F;
         float var11 = RecoveredSqClass.perlin2D(var48, 10.0) * 0.06F;
         float var12 = RecoveredSqClass.perlin2D(var48, 20.0) * 0.06F;
         double var13 = var7.y + var2.getBbHeight() * (0.5F + var10);
         Vec3 var15 = new Vec3(var7.x + var11, var13, var7.z + var12).subtract(var1.getEyePosition(1.0F));
         double var16 = Math.hypot(var15.x, var15.z);
         float var18 = (float)Math.toDegrees(Math.atan2(-var15.x, var15.z));
         float var19 = (float)Mth.clamp(-Math.toDegrees(Math.atan2(var15.y, var16)), -90.0, 90.0);
         float var20 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var1.getYRot();
         float var21 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var1.getXRot();
         float var22 = Mth.wrapDegrees(var18 - var20);
         float var23 = var19 - var21;
         float var24 = (float)Math.hypot(var22, var23);
         float var25 = 35.0F;
         if (var24 < 5.0F) {
            var25 = randomLerp(12.0F, 18.0F);
         } else if (var24 > 25.0F) {
            var25 = randomLerp(38.0F, 48.0F);
         }

         float var26 = Mth.clamp(var22 * randomLerp(0.45F, 0.65F), -var25, var25);
         double var27 = var5 / 180.0;
         float var29 = 0.35F + RecoveredSqClass.perlin1D(var27) * 0.35F;
         float var30 = randomLerp(-0.12F, 0.12F) + RecoveredSqClass.perlin2D(var5 / 75.0, 5.0) * 0.2F;
         float var31 = var29 + var30;
         float var32 = (float)Math.sin(Math.toRadians(var22)) * (var26 * var31);
         float var33 = randomLerp(0.1F, 0.2F);
         float var34 = var23 * var33 + var32 * (0.15F + var30 * 0.5F);
         double var35 = var5 / 110.0;
         float var37 = randomLerp(-0.15F, 0.15F);
         float var38 = randomLerp(-0.08F, 0.08F);
         float var39 = RecoveredSqClass.perlin2D(var35, 1.0) * 0.4F + var37;
         float var40 = RecoveredSqClass.perlin2D(var35, 2.0) * 0.15F + var38;
         var26 += var39;
         var34 += var40;
         float var41 = getGcdValue();
         float var42 = var26 + this.remainderYaw;
         float var43 = var34 + this.remainderPitch;
         int var44 = Math.round(var42 / var41);
         int var45 = Math.round(var43 / var41);
         float var46 = var44 * var41;
         float var47 = var45 * var41;
         this.remainderYaw = var42 - var46;
         this.remainderPitch = var43 - var47;
         RecoveredSsClass.setRotation(var20 + var46, Mth.clamp(var21 + var47, -90.0F, 90.0F));
      } else {
         this.reset();
      }
   }

   @Override
   public void reset() {
      this.targetPositionHistory.clear();
      this.remainderYaw = 0.0F;
      this.remainderPitch = 0.0F;
   }
}
