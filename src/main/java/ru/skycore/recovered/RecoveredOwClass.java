package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class RecoveredOwClass {
   private static final int HURT_COLOR = -44459;
   private static final float HURT_TICKS = 10.0F;

   private RecoveredOwClass() {
   }

   public static float scale(Entity var0, float var1) {
      return 1.0F + easedFactor(var0) * Math.max(0.0F, var1);
   }

   public static int blend(int var0, float var1, float var2) {
      float var3 = Mth.clamp(var1, 0.0F, 1.0F);
      int var4 = RecoveredPmClass.multiplyAlpha(var0, var2);
      if (var3 <= 0.0F) {
         return var4;
      }

      int var5 = RecoveredPmClass.multiplyAlpha(-44459, var2);
      return RecoveredPmClass.lerp(var4, var5, var3);
   }

   public static float factor(Entity var0) {
      return var0 instanceof LivingEntity var1 && var1.hurtTime > 0 ? Mth.clamp(var1.hurtTime / 10.0F, 0.0F, 1.0F) : 0.0F;
   }

   public static int blend(int var0, Entity var1, float var2) {
      return blend(var0, easedFactor(var1), var2);
   }

   public static float easedFactor(Entity var0) {
      float var1 = factor(var0);
      return 1.0F - (1.0F - var1) * (1.0F - var1);
   }
}
