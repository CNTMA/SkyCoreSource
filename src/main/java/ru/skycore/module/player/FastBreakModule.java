package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.skycore.mixin.MinecraftMixin_s;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.recovered.RecoveredEeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;

public final class FastBreakModule extends Module {
   private final BooleanSetting fastCobweb;
   private final DoubleSetting speed = this.add(new DoubleSetting("Speed", 1.5, 1.0, 50.0, 0.1));
   public static final FastBreakModule INSTANCE = new FastBreakModule();
   private final BooleanSetting skipObsidian;

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.gameMode != null
         && var1.level != null
         && var1.player != null
         && !NoWebModule.INSTANCE.ownsAutomatedBreaking()
         && !RecoveredEeClass.INSTANCE.method9()) {
         MultiPlayerGameModeMixin_u var2 = (MultiPlayerGameModeMixin_u)var1.gameMode;
         var2.skycore$setDestroyDelay(0);
         ((MinecraftMixin_s)var1).skycore$setMissTime(0);
         if (var2.skycore$isDestroying()) {
            BlockPos var3 = var2.skycore$getDestroyBlockPos();
            if (var3 != null) {
               BlockState var4 = var1.level.getBlockState(var3);
               if (!this.skips(var4)) {
                  float var5 = var2.skycore$getDestroyProgress();
                  if (this.fastCobweb.get() && var4.is(Blocks.COBWEB) && !var1.player.getMainHandItem().is(ItemTags.SWORDS)) {
                     var2.skycore$setDestroyProgress(1.0F);
                  } else if (var5 > 0.0F && var5 < 1.0F && this.speed.get() > 1.0) {
                     var2.skycore$setDestroyProgress(Math.min(1.0F, var5 + (this.speed.get().floatValue() - 1.0F) * 0.1F));
                  }
               }
            }
         }
      }
   }

   private boolean finishAtMaxSpeed(MultiPlayerGameMode var1, BlockPos var2, Direction var3) {
      MultiPlayerGameModeMixin_u var4 = (MultiPlayerGameModeMixin_u)var1;
      if (var4.skycore$isDestroying() && var4.skycore$sameDestroyTarget(var2)) {
         float var5 = var4.skycore$getDestroyProgress();
         var4.skycore$setDestroyDelay(0);
         var4.skycore$setDestroyProgress(1.0F);
         if (var1.continueDestroyBlock(var2, var3)) {
            return true;
         }

         var4.skycore$setDestroyProgress(var5);
         return false;
      } else {
         return false;
      }
   }

   private boolean canBreak(Minecraft var1, BlockPos var2) {
      BlockState var3 = var1.level.getBlockState(var2);
      return !var3.isAir() && !this.skips(var3) && var3.getDestroyProgress(var1.player, var1.level, var2) > 0.0F;
   }

   public boolean mineAtMaxSpeed(Minecraft var1, BlockPos var2, Direction var3) {
      return !RecoveredEeClass.INSTANCE.method9() && this.canBreak(var1, var2) && var1.gameMode.startDestroyBlock(var2, var3)
         ? var1.level.getBlockState(var2).isAir() || this.finishAtMaxSpeed(var1.gameMode, var2, var3)
         : false;
   }

   private FastBreakModule() {
      super("Fast Break", "Breaks blocks faster", Category.PLAYER);
      this.fastCobweb = this.add(new BooleanSetting("Fast Cobweb (Hand)", true));
      this.skipObsidian = this.add(new BooleanSetting("Skip Obsidian", false));
   }

   private boolean skips(BlockState var1) {
      return this.skipObsidian.get() && var1.is(Blocks.OBSIDIAN);
   }

   public void finishClick(MultiPlayerGameMode var1, BlockPos var2, Direction var3) {
      if (this.isEnabled() && !(this.speed.get() < this.speed.getMax()) && !RecoveredEeClass.INSTANCE.method9() && this.canBreak(Minecraft.getInstance(), var2)
         )
       {
         this.finishAtMaxSpeed(var1, var2, var3);
      }
   }
}
