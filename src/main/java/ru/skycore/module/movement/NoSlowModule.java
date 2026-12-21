package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemUseAnimation;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class NoSlowModule extends Module {
   private int recoveryTicks;
   private long lastSlowdownNanos;
   private int lastSlowdownTick = Integer.MIN_VALUE;
   private int usePhase;
   private boolean removeSlowdownThisTick;
   public static final NoSlowModule INSTANCE = new NoSlowModule();
   private int lastUseRemaining = Integer.MIN_VALUE;

   public boolean shouldRemoveSlowdown(LocalPlayer var1) {
      if (this.isEnabled() && var1 != null && var1.isUsingItem()) {
         ItemUseAnimation var2 = var1.getUseItem().getUseAnimation();
         if (var2 != ItemUseAnimation.EAT && var2 != ItemUseAnimation.DRINK && var2 != ItemUseAnimation.BLOCK) {
            if (var1.tickCount != this.lastSlowdownTick) {
               long var3 = System.nanoTime();
               int var5 = var1.getUseItemRemainingTicks();
               int var6 = this.lastSlowdownTick != Integer.MIN_VALUE && var1.tickCount - this.lastSlowdownTick <= 1 && var5 <= this.lastUseRemaining ? 0 : 1;
               if (var6 != 0) {
                  this.usePhase = 0;
                  this.recoveryTicks = Math.max(this.recoveryTicks, 1);
               } else {
                  this.usePhase++;
               }

               if (this.lastSlowdownNanos != 0L && var3 - this.lastSlowdownNanos > 75000000L) {
                  this.recoveryTicks = 2;
               }

               this.lastSlowdownNanos = var3;
               this.lastSlowdownTick = var1.tickCount;
               this.lastUseRemaining = var5;
               if (this.recoveryTicks > 0) {
                  this.recoveryTicks--;
                  this.removeSlowdownThisTick = false;
               } else {
                  this.removeSlowdownThisTick = (this.usePhase & 1) == 1;
               }
            }

            return this.removeSlowdownThisTick;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.lastSlowdownTick = Integer.MIN_VALUE;
      this.lastSlowdownNanos = 0L;
      this.recoveryTicks = 0;
      this.usePhase = 0;
      this.lastUseRemaining = Integer.MIN_VALUE;
      this.removeSlowdownThisTick = false;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.options != null && var1.player.isUsingItem() && var1.player.isSprinting()) {
         var1.player.setSprinting(false);
      }
   }

   private NoSlowModule() {
      super("NoSlow", "Уменьшает замедление при использовании предметов", Category.MOVEMENT);
   }
}
