package ru.skycore.recovered;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredTlClass implements RecoveredTiClass {
   public RecoveredTlClass() {
   }

   private static Vec3 aimPoint(LivingEntity var0) {
      return var0.position().add(0.0, var0.getBbHeight() * 0.85, 0.0);
   }

   @Override
   public void reset() {
      if (RecoveredSsClass.isActive()) {
         RecoveredSsClass.disengage();
      }
   }

   @Override
   public void tick(LocalPlayer var1, LivingEntity var2, Vec3 var3, boolean var4) {
      if (var1 == null || var2 == null || !var2.isAlive()) {
         this.reset();
      } else if (!var4) {
         if (RecoveredSsClass.isActive()) {
            RecoveredSsClass.disengage();
         }
      } else {
         Vec3 var5 = aimPoint(var2);
         Vec3 var6 = var5.subtract(var1.getEyePosition());
         double var7 = Math.sqrt(var6.x * var6.x + var6.z * var6.z);
         float var9 = (float)Math.toDegrees(Math.atan2(var6.z, var6.x)) - 90.0F;
         float var10 = Mth.clamp((float)(-Math.toDegrees(Math.atan2(var6.y, var7))), -90.0F, 90.0F);
         RecoveredSsClass.setRotation(var9, var10);
      }
   }
}
