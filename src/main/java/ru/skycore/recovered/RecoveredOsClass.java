package ru.skycore.recovered;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOsClass {
   private final RecoveredOrClass trail = new RecoveredOrClass();
   private final RecoveredPgClass renderer = new RecoveredPgClass();

   public RecoveredOsClass() {
   }

   public void render(LivingEntity var1, float var2, int var3, int var4, int var5, int var6, int var7) {
      int var8 = var1 != null && var1.isAlive() && !var1.isRemoved() ? 1 : 0;
      Vec3 var9 = var8 != 0 ? RecoveredPaClass.interpolatedPosition(var1, var2) : null;
      int var10 = RecoveredPmClass.lerp(var3, -1, 0.25F);
      List var11 = this.trail
         .update(var9, var8 != 0 ? var1.getBbWidth() : 0.0F, var8 != 0 ? var1.getBbHeight() : 0.0F, var4, var5, var6, var7, var10, RecoveredPeClass.nowMillis());
      this.renderer.render(var11, 1.15F, true, true);
   }

   public void reset() {
      this.trail.clear();
   }
}
