package ru.skycore.recovered;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredGwClass {
   private long nextHorizontalAttempt;
   private LocalPlayer owner;
   private static final long HORIZONTAL_INTERVAL = 500000000L;
   private BlockPos target;
   private boolean horizontalTarget;
   private static final int LOOKAHEAD_STEPS = 6;
   private ClientLevel level;
   private boolean breaking;
   private static final Minecraft MC = Minecraft.getInstance();
   private int originalSlot = -1;
   private int toolSlot = -1;
   private long nextVerticalAttempt;
   private final Map<BlockPos, Long> multiBreakRetry = new HashMap<>();
   private static final float FAST_BREAK_SPEED = 10.0F;
   private static final double VERTICAL_CPS = 5.4;
   private boolean miningAction;
   private static final long VERTICAL_INTERVAL = Math.round(1.8518518518518516E8);
   private static final long PREDICTIVE_INTERVAL = 120000000L;
   private static final double STEP_DISTANCE = 0.3;

   public RecoveredGwClass() {
   }

   public boolean hasPredictedWeb() {
      return this.target != null && this.owner == MC.player && this.level == MC.level && this.isWeb(this.target);
   }

   public boolean isMiningAction() {
      return this.miningAction;
   }

   private boolean breakAdditionalWebs(BlockPos var1, long var2) {
      if (this.owner.connection == null) {
         return false;
      }

      long var4 = System.nanoTime();
      this.multiBreakRetry.keySet().removeIf(var1x -> !this.isWeb(var1x));
      byte var6 = 0;

      for (BlockPos var8 : this.findObstructions()) {
         if (!var8.equals(var1) && var4 >= this.multiBreakRetry.getOrDefault(var8, 0L)) {
            BlockHitResult var9 = this.ray(this.owner.getEyePosition(), Vec3.atCenterOf(var8));
            if (hits(var9, var8)) {
               this.owner.connection.send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, var8, var9.getDirection()));
               this.owner.connection.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, var8, var9.getDirection()));
               this.multiBreakRetry.put(var8.immutable(), var4 + var2);
               var6 = 1;
            }
         }
      }

      return var6 != 0;
   }

   private void collectAlong(Set<BlockPos> var1, AABB var2, Vec3 var3, Vec3 var4, int var5) {
      double var6 = this.owner.blockInteractionRange() * this.owner.blockInteractionRange();

      for (int var8 = 0; var8 <= var5; var8++) {
         AABB var9 = var2.move(var4.scale(var8));

         for (BlockPos var11 : BlockPos.betweenClosed(
            BlockPos.containing(var9.minX, var9.minY, var9.minZ), BlockPos.containing(var9.maxX, var9.maxY, var9.maxZ)
         )) {
            if (this.isWeb(var11)) {
               Vec3 var12 = Vec3.atCenterOf(var11);
               if (!(var3.distanceToSqr(var12) >= var6) && hits(this.ray(var3, var12), var11)) {
                  var1.add(var11.immutable());
               }
            }
         }
      }
   }

   public boolean ownsBreaking() {
      return this.breaking
         && this.owner == MC.player
         && this.level == MC.level
         && MC.gameMode != null
         && MC.gameMode.isDestroying()
         && this.target.equals(((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$getDestroyBlockPos());
   }

   private boolean isWeb(BlockPos var1) {
      return var1 != null && this.level.getBlockState(var1).is(Blocks.COBWEB);
   }

   private BlockHitResult ray(Vec3 var1, Vec3 var2) {
      return this.level.clip(new ClipContext(var1, var2, Block.OUTLINE, Fluid.NONE, this.owner));
   }

   private RecoveredGwClass.MiningTarget findObstruction() {
      AABB var1 = this.owner.getBoundingBox().deflate(1.0E-5);
      Vec3 var2 = this.owner.getEyePosition();
      int var3 = (MC.options.keyUp.isDown() ? 1 : 0) - (MC.options.keyDown.isDown() ? 1 : 0);
      int var4 = (MC.options.keyLeft.isDown() ? 1 : 0) - (MC.options.keyRight.isDown() ? 1 : 0);
      double var5 = Math.toRadians(RecoveredSsClass.getFreeYaw());
      Vec3 var7 = new Vec3(var4 * Math.cos(var5) - var3 * Math.sin(var5), 0.0, var3 * Math.cos(var5) + var4 * Math.sin(var5)).normalize().scale(0.3);
      int var8 = var3 == 0 && var4 == 0 ? 0 : 1;
      int var9 = MC.options.keyJump.isDown() ? 1 : (MC.options.keyShift.isDown() ? -1 : 0);
      if (var9 == 0 && var8 == 0 && this.owner.getDeltaMovement().y < -1.0E-4) {
         var9 = -1;
      }

      if (var9 != 0) {
         RecoveredGwClass.MiningTarget var10 = this.findAlong(var1, var2, new Vec3(0.0, var9 * 0.3, 0.0), 6, false);
         if (var10 != null) {
            return var10;
         }
      }

      return this.findAlong(var1, var2, var7, var8 != 0 ? 6 : 0, var8 != 0);
   }

   public void tick(boolean var1) {
      LocalPlayer var2 = MC.player;
      if (var2 != null
         && MC.level != null
         && MC.gameMode != null
         && var2.isAlive()
         && !var2.isSpectator()
         && !var2.isUsingItem()
         && MC.gui.screen() == null
         && !MC.options.keyAttack.isDown()) {
         if (this.owner != var2 || this.level != MC.level) {
            this.clear();
            this.owner = var2;
            this.level = MC.level;
         }

         if (this.toolSlot >= 0 && var2.getInventory().getSelectedSlot() != this.toolSlot) {
            this.clear();
         } else if (MC.gameMode.isDestroying() && !this.ownsBreaking()) {
            this.clear();
         } else {
            RecoveredGwClass.MiningTarget var3 = this.findObstruction();
            if (var3 == null || !var3.pos().equals(this.target) || var3.horizontal() != this.horizontalTarget) {
               this.stopMining();
               this.target = var3 == null ? null : var3.pos();
               this.horizontalTarget = var3 != null && var3.horizontal();
            }

            if (this.target != null) {
               long var4 = var1 ? 120000000L : 500000000L;
               long var6 = var1 ? 120000000L : VERTICAL_INTERVAL;
               int var8 = this.toolSlot >= 0 ? this.toolSlot : this.findTool();
               if (var8 >= 0) {
                  Vec3 var9 = var2.getEyePosition();
                  Vec3 var10 = Vec3.atCenterOf(this.target);
                  BlockHitResult var11 = this.ray(var9, var10);
                  if (hits(var11, this.target)
                     && (this.breaking || System.nanoTime() >= (this.horizontalTarget ? this.nextHorizontalAttempt : this.nextVerticalAttempt))) {
                     Inventory var12 = var2.getInventory();
                     if (this.toolSlot < 0) {
                        this.originalSlot = var12.getSelectedSlot();
                        this.toolSlot = var8;
                        var12.setSelectedSlot(var8);
                        ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$ensureHasSentCarriedItem();
                     }

                     this.miningAction = true;

                     try {
                        if (!var1) {
                           ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$setDestroyDelay(0);
                        }

                        if (!this.breaking) {
                           long var13 = System.nanoTime();
                           if (!this.horizontalTarget) {
                              this.nextVerticalAttempt = this.nextVerticalAttempt != 0L && var13 - this.nextVerticalAttempt < var6
                                 ? this.nextVerticalAttempt + var6
                                 : var13 + var6;
                           }
                        }

                        int var18 = !this.breaking ? 1 : 0;
                        boolean var14 = this.breaking
                           ? MC.gameMode.continueDestroyBlock(this.target, var11.getDirection())
                           : MC.gameMode.startDestroyBlock(this.target, var11.getDirection());
                        if (!this.breaking && !var1) {
                           var14 |= this.breakAdditionalWebs(this.target, var4);
                        }

                        if (var18 != 0 && this.horizontalTarget) {
                           this.nextHorizontalAttempt = System.nanoTime() + var4;
                        }

                        if (var18 != 0
                           && !var1
                           && !this.horizontalTarget
                           && MC.gameMode.isDestroying()
                           && this.target.equals(((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$getDestroyBlockPos())) {
                           var14 |= MC.gameMode.continueDestroyBlock(this.target, var11.getDirection());
                        }

                        this.breaking = MC.gameMode.isDestroying()
                           && this.target.equals(((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$getDestroyBlockPos());
                        if (var14) {
                           var2.swing(InteractionHand.MAIN_HAND);
                        }

                        if (!this.breaking) {
                           this.stopMining();
                        }
                     } finally {
                        this.miningAction = false;
                     }
                  }
               }
            }
         }
      } else {
         this.clear();
      }
   }

   private static boolean hits(BlockHitResult var0, BlockPos var1) {
      return var0.getType() == Type.BLOCK && var0.getBlockPos().equals(var1);
   }

   private RecoveredGwClass.MiningTarget findAlong(AABB var1, Vec3 var2, Vec3 var3, int var4, boolean var5) {
      for (int var6 = 0; var6 <= var4; var6++) {
         AABB var7 = var1.move(var3.scale(var6));
         BlockPos var8 = null;
         double var9 = this.owner.blockInteractionRange() * this.owner.blockInteractionRange();

         for (BlockPos var12 : BlockPos.betweenClosed(
            BlockPos.containing(var7.minX, var7.minY, var7.minZ), BlockPos.containing(var7.maxX, var7.maxY, var7.maxZ)
         )) {
            if (this.isWeb(var12)) {
               Vec3 var13 = Vec3.atCenterOf(var12);
               double var14 = var2.distanceToSqr(var13);
               if (!(var14 >= var9) && hits(this.ray(var2, var13), var12)) {
                  if (var12.equals(this.target)) {
                     return new RecoveredGwClass.MiningTarget(this.target, var5);
                  }

                  var8 = var12.immutable();
                  var9 = var14;
               }
            }
         }

         if (var8 != null) {
            return new RecoveredGwClass.MiningTarget(var8, var5);
         }
      }

      return null;
   }

   private void stopMining() {
      if (this.ownsBreaking()) {
         MC.gameMode.stopDestroyBlock();
      }

      if (this.toolSlot >= 0 && this.owner == MC.player && this.owner.getInventory().getSelectedSlot() == this.toolSlot) {
         this.owner.getInventory().setSelectedSlot(this.originalSlot);
         if (MC.gameMode != null) {
            ((MultiPlayerGameModeMixin_u)MC.gameMode).skycore$ensureHasSentCarriedItem();
         }
      }

      this.toolSlot = this.originalSlot = -1;
      this.breaking = false;
   }

   public void accelerateBreaking() {
      if (this.miningAction && this.isWeb(this.target) && MC.gameMode != null) {
         MultiPlayerGameModeMixin_u var1 = (MultiPlayerGameModeMixin_u)MC.gameMode;
         var1.skycore$setDestroyDelay(0);
         float var2 = var1.skycore$getDestroyProgress();
         if (var2 > 0.0F && var2 < 1.0F) {
            var1.skycore$setDestroyProgress(Math.min(1.0F, var2 + 0.90000004F));
         }
      }
   }

   private int findTool() {
      Inventory var1 = this.owner.getInventory();
      int var2 = var1.getSelectedSlot();
      if (this.owner.isCreative()) {
         return var2;
      }

      BlockState var3 = this.level.getBlockState(this.target);
      float var4 = 1.0F;
      int var5 = var2;

      for (int var6 = 0; var6 < 9; var6++) {
         ItemStack var7 = var1.getItem(var6);
         if (!(var7.getDestroySpeed(var3) <= 1.0F)) {
            float var8 = RecoveredDrClass.destroySpeed(var7, var3);
            if (var3.requiresCorrectToolForDrops() && !var7.isCorrectToolForDrops(var3)) {
               var8 *= 0.3F;
            }

            if (var5 < 0 || var8 > var4 || var8 == var4 && var6 == var2) {
               var4 = var8;
               var5 = var6;
            }
         }
      }

      return var5;
   }

   private Set<BlockPos> findObstructions() {
      LinkedHashSet var1 = new LinkedHashSet();
      AABB var2 = this.owner.getBoundingBox().deflate(1.0E-5);
      Vec3 var3 = this.owner.getEyePosition();
      int var4 = (MC.options.keyUp.isDown() ? 1 : 0) - (MC.options.keyDown.isDown() ? 1 : 0);
      int var5 = (MC.options.keyLeft.isDown() ? 1 : 0) - (MC.options.keyRight.isDown() ? 1 : 0);
      double var6 = Math.toRadians(RecoveredSsClass.getFreeYaw());
      Vec3 var8 = new Vec3(var5 * Math.cos(var6) - var4 * Math.sin(var6), 0.0, var4 * Math.cos(var6) + var5 * Math.sin(var6)).normalize().scale(0.3);
      int var9 = var4 == 0 && var5 == 0 ? 0 : 1;
      int var10 = MC.options.keyJump.isDown() ? 1 : (MC.options.keyShift.isDown() ? -1 : 0);
      if (var10 == 0 && var9 == 0 && this.owner.getDeltaMovement().y < -1.0E-4) {
         var10 = -1;
      }

      if (var10 != 0) {
         this.collectAlong(var1, var2, var3, new Vec3(0.0, var10 * 0.3, 0.0), 6);
      }

      this.collectAlong(var1, var2, var3, var8, var9 != 0 ? 6 : 0);
      return var1;
   }

   public void clear() {
      this.stopMining();
      this.target = null;
      this.nextHorizontalAttempt = 0L;
      this.nextVerticalAttempt = 0L;
      this.horizontalTarget = false;
      this.multiBreakRetry.clear();
      this.owner = null;
      this.level = null;
   }

   public record MiningTarget(BlockPos pos, boolean horizontal) {
      public MiningTarget {
      }
   }
}
