package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredXvClass {
   private boolean miningAction;
   private static final Minecraft MC = Minecraft.getInstance();
   private LocalPlayer owner;
   private BlockPos target;
   private ClientLevel level;
   private boolean breaking;

   public RecoveredXvClass() {
   }

   public void clear() {
      this.stopMining();
      this.owner = null;
      this.level = null;
      this.target = null;
      this.miningAction = false;
   }

   public boolean ownsBreaking() {
      return this.breaking
         && this.target != null
         && this.owner == MC.player
         && this.level == MC.level
         && MC.gameMode != null
         && MC.gameMode.isDestroying()
         && this.target.equals(((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$getDestroyBlockPos());
   }

   public boolean isMiningAction() {
      return this.miningAction;
   }

   private void stopMining() {
      if (this.ownsBreaking()) {
         MC.gameMode.stopDestroyBlock();
      }

      this.breaking = false;
   }

   public void tick() {
      LocalPlayer var1 = MC.player;
      if (var1 != null
         && MC.level != null
         && MC.gameMode != null
         && var1.isAlive()
         && !var1.isSpectator()
         && !var1.isUsingItem()
         && MC.gui.screen() == null
         && !MC.options.keyAttack.isDown()) {
         if (this.owner != var1 || this.level != MC.level) {
            this.clear();
            this.owner = var1;
            this.level = MC.level;
         }

         if (MC.gameMode.isDestroying() && !this.ownsBreaking()) {
            this.clear();
         } else {
            BlockPos var2 = this.findWeb(var1.getBoundingBox().inflate(0.001));
            if (var2 == null || !var2.equals(this.target)) {
               this.stopMining();
               this.target = var2;
            }

            if (this.target != null && var1.isWithinBlockInteractionRange(this.target, 0.0)) {
               MultiPlayerGameModeMixin_u var3 = (MultiPlayerGameModeMixin_u)MC.gameMode;
               this.miningAction = true;

               try {
                  var3.skycore$setDestroyDelay(0);
                  boolean var4 = this.breaking
                     ? MC.gameMode.continueDestroyBlock(this.target, Direction.UP)
                     : MC.gameMode.startDestroyBlock(this.target, Direction.UP);
                  this.breaking = MC.gameMode.isDestroying() && this.target.equals(var3.skycore$getDestroyBlockPos());
                  if (var4) {
                     var1.swing(InteractionHand.MAIN_HAND);
                  }

                  if (!this.breaking) {
                     this.stopMining();
                  }
               } finally {
                  this.miningAction = false;
               }
            }
         }
      } else {
         this.clear();
      }
   }

   private BlockPos findWeb(AABB var1) {
      BlockPos var2 = null;
      double var3 = Double.MAX_VALUE;
      Vec3 var5 = this.owner.getEyePosition();

      for (BlockPos var7 : BlockPos.betweenClosed(var1)) {
         if (this.level.getBlockState(var7).is(Blocks.COBWEB)) {
            double var8 = var5.distanceToSqr(Vec3.atCenterOf(var7));
            if (var8 < var3) {
               var2 = var7.immutable();
               var3 = var8;
            }
         }
      }

      return var2;
   }

   public boolean deferDestroy(BlockPos var1) {
      return var1 != null && this.ownsBreaking() && var1.equals(this.target);
   }
}
