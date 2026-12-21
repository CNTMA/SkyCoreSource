package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredHbClass {
   private LocalPlayer owner;
   private ClientLevel level;
   private static final Minecraft MC = Minecraft.getInstance();
   private int scissorsSlot;
   private int originalSlot = -1;
   private static final int RADIUS_SQR = 9;
   private BlockPos target;
   private boolean miningAction;
   private static final int RADIUS = 3;
   private boolean breaking;

   public boolean isMiningAction() {
      return this.miningAction;
   }

   private BlockPos findNearestWeb() {
      BlockPos var1 = this.owner.blockPosition();
      if (this.isCandidate(this.target, var1)) {
         return this.target;
      }

      BlockPos var2 = null;
      double var3 = Double.MAX_VALUE;
      Vec3 var5 = this.owner.getEyePosition();
      BlockPos var6 = var1.offset(-3, -3, -3);
      BlockPos var7 = var1.offset(3, 3, 3);

      for (BlockPos var9 : BlockPos.betweenClosed(var6, var7)) {
         if (this.isCandidate(var9, var1)) {
            double var10 = var5.distanceToSqr(Vec3.atCenterOf(var9));
            if (var10 < var3) {
               var2 = var9.immutable();
               var3 = var10;
            }
         }
      }

      return var2;
   }

   private boolean isWeb(BlockPos var1) {
      return var1 != null && this.level != null && this.level.getBlockState(var1).is(Blocks.COBWEB);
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

         if (this.scissorsSlot < 0
            || var1.getInventory().getItem(this.scissorsSlot).is(Items.SHEARS) && var1.getInventory().getSelectedSlot() == this.scissorsSlot) {
            if (MC.gameMode.isDestroying() && !this.ownsBreaking()) {
               this.clear();
            } else {
               BlockPos var2 = this.findNearestWeb();
               if (var2 == null) {
                  this.clear();
               } else {
                  if (!var2.equals(this.target)) {
                     this.stopBreaking();
                     this.target = var2;
                  }

                  int var3 = this.scissorsSlot >= 0 ? this.scissorsSlot : this.findScissors();
                  if (var3 < 0) {
                     this.clear();
                  } else {
                     if (this.scissorsSlot < 0) {
                        this.originalSlot = var1.getInventory().getSelectedSlot();
                        this.scissorsSlot = var3;
                        var1.getInventory().setSelectedSlot(var3);
                        ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$ensureHasSentCarriedItem();
                     }

                     this.miningAction = true;

                     try {
                        ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$setDestroyDelay(0);
                        boolean var4 = this.breaking
                           ? MC.gameMode.continueDestroyBlock(this.target, Direction.UP)
                           : MC.gameMode.startDestroyBlock(this.target, Direction.UP);
                        this.breaking = MC.gameMode.isDestroying()
                           && this.target.equals(((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$getDestroyBlockPos());
                        if (var4) {
                           var1.swing(InteractionHand.MAIN_HAND);
                        }

                        if (!this.breaking && !this.isWeb(this.target)) {
                           this.target = null;
                        }
                     } finally {
                        this.miningAction = false;
                     }
                  }
               }
            }
         } else {
            this.clear();
         }
      } else {
         this.clear();
      }
   }

   private void restoreScissorsSlot() {
      if (this.scissorsSlot >= 0 && this.owner == MC.player && this.owner.getInventory().getSelectedSlot() == this.scissorsSlot) {
         this.owner.getInventory().setSelectedSlot(this.originalSlot);
         if (MC.gameMode != null) {
            ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$ensureHasSentCarriedItem();
         }
      }

      this.originalSlot = -1;
      this.scissorsSlot = -1;
   }

   private boolean isCandidate(BlockPos var1, BlockPos var2) {
      if (var1 != null && this.isWeb(var1)) {
         int var3 = var1.getX() - var2.getX();
         int var4 = var1.getY() - var2.getY();
         int var5 = var1.getZ() - var2.getZ();
         return var3 * var3 + var4 * var4 + var5 * var5 <= 9 && this.owner.isWithinBlockInteractionRange(var1, 0.0);
      } else {
         return false;
      }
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

   public RecoveredHbClass() {
      this.scissorsSlot = -1;
   }

   private int findScissors() {
      int var1 = this.owner.getInventory().getSelectedSlot();
      if (this.owner.getInventory().getItem(var1).is(Items.SHEARS)) {
         return var1;
      }

      for (int var2 = 0; var2 < 9; var2++) {
         if (this.owner.getInventory().getItem(var2).is(Items.SHEARS)) {
            return var2;
         }
      }

      return -1;
   }

   public void clear() {
      this.stopBreaking();
      this.restoreScissorsSlot();
      this.owner = null;
      this.level = null;
      this.target = null;
      this.miningAction = false;
   }

   private void stopBreaking() {
      if (this.ownsBreaking()) {
         MC.gameMode.stopDestroyBlock();
      }

      this.breaking = false;
   }
}
