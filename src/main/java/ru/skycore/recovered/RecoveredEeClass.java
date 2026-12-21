package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector2f;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.combat.CrystalAuraModule;

public enum RecoveredEeClass {
   INSTANCE;

   private int field15;
   private int field13 = -100;
   private int consecutiveAimFailures;
   private RecoveredEeClass.State field17;
   private Direction field12;
   private Object field10;
   private int field14 = -100;
   private static final int MAX_BREAK_ATTEMPTS = 3;
   private boolean holdStarted;
   private BlockPos field11;
   private float field16;
   private float bestProgress;
   private boolean forceStop;
   private int airSinceTick;
   private int breakAttempts;

   public boolean method6(Object var1, BlockPos var2) {
      if (Minecraft.getInstance().player == null || Minecraft.getInstance().level == null || var2 == null) {
         return false;
      }

      if (this.field10 != null && this.field10 != var1) {
         return false;
      }

      double var3 = CrystalAuraModule.INSTANCE.miningRange();
      if (RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var2) > var3 * var3) {
         return false;
      }

      if (!var2.equals(this.field11)) {
         this.abortHold();
         this.field11 = var2.immutable();
         this.field16 = 0.0F;
         this.bestProgress = 0.0F;
         this.field14 = Minecraft.getInstance().player.tickCount;
         this.field15 = Minecraft.getInstance().player.tickCount;
         this.airSinceTick = -100;
         this.breakAttempts = 0;
         this.consecutiveAimFailures = 0;
         this.field17 = RecoveredEeClass.State.IDLE;
         this.field12 = this.method20(this.field11);
         this.holdStarted = false;
      } else if (this.field12 == null) {
         this.field12 = this.method20(this.field11);
      }

      this.field10 = var1;
      this.field13 = Minecraft.getInstance().player.tickCount;
      return true;
   }

   private static boolean method19(BlockState var0) {
      return !var0.isAir() && !(var0.getBlock() instanceof LiquidBlock);
   }

   public void method7(Object var1) {
      if (this.field10 == var1 && this.field11 != null && Minecraft.getInstance().player != null) {
         this.field13 = Minecraft.getInstance().player.tickCount;
      }
   }

   private static int method23(int var0, int var1) {
      int var2 = var0 - var1;
      return var2 < 0 ? Integer.MAX_VALUE : var2;
   }

   private void method16() {
      MultiPlayerGameModeMixin_u var1 = (MultiPlayerGameModeMixin_u)Minecraft.getInstance().gameMode;
      float var2 = this.liveHold() ? Mth.clamp(var1.skycore$getDestroyProgress(), 0.0F, 1.0F) : 0.0F;
      this.field16 = var2;
      if (var2 > this.bestProgress + 1.0E-6F) {
         this.bestProgress = var2;
         this.breakAttempts = 0;
         this.field14 = Minecraft.getInstance().player.tickCount;
      }
   }

   public void method8(Object var1) {
      if (this.field10 == null || this.field10 == var1) {
         this.abortHold();
         this.method22();
      }
   }

   public boolean shouldKeepDestroy() {
      return !this.forceStop && this.holdStarted && this.liveHold();
   }

   private void method22() {
      RecoveredEbClass.release(this);
      this.field10 = null;
      this.field11 = null;
      this.field12 = null;
      this.field13 = -100;
      this.field14 = -100;
      this.field15 = -100;
      this.airSinceTick = -100;
      this.breakAttempts = 0;
      this.consecutiveAimFailures = 0;
      this.field16 = 0.0F;
      this.bestProgress = 0.0F;
      this.holdStarted = false;
      this.field17 = RecoveredEeClass.State.IDLE;
   }

   public boolean method9() {
      return this.field11 != null;
   }

   public boolean isCommittedObsidianDig() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.field11 != null && this.holdStarted && var1.level != null && var1.gameMode != null && var1.level.getBlockState(this.field11).is(Blocks.OBSIDIAN)
         )
       {
         MultiPlayerGameModeMixin_u var2 = (MultiPlayerGameModeMixin_u)var1.gameMode;
         return var2.skycore$isDestroying() && this.field11.equals(var2.skycore$getDestroyBlockPos());
      } else {
         return false;
      }
   }

   RecoveredEeClass() {
      this.field15 = -100;
      this.airSinceTick = -100;
      this.field17 = RecoveredEeClass.State.IDLE;
   }

   public boolean method15() {
      return this.method15(false);
   }

   public float method11() {
      return this.field16;
   }

   private boolean sentRayHitsMiningBlock(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      float var3 = RecoveredEbClass.previousYaw();
      float var4 = RecoveredEbClass.previousPitch();
      if (var2.player != null && var2.level != null && this.field11 != null && Float.isFinite(var3) && Float.isFinite(var4)) {
         double var5 = CrystalAuraModule.INSTANCE.miningRange();
         Vec3 var7 = var1.add(Vec3.directionFromRotation(var4, var3).scale(var5));
         BlockHitResult var8 = var2.level.clip(new ClipContext(var1, var7, Block.COLLIDER, Fluid.NONE, var2.player));
         if (var8.getType() == Type.BLOCK && this.field11.equals(var8.getBlockPos())) {
            if (!this.holdStarted) {
               this.field12 = var8.getDirection();
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean method18() {
      double var1 = CrystalAuraModule.INSTANCE.miningRange();
      Vec3 var3 = Minecraft.getInstance().player.getEyePosition();
      return RecoveredEdClass.distanceSquared(var3, this.field11) <= var1 * var1;
   }

   public static boolean shouldAbandonAimWait(boolean var0, int var1) {
      return !var0 && var1 >= 7;
   }

   private Direction method20(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      Vec3 var3 = var2.player.getEyePosition();
      Direction var4 = null;
      double var5 = Double.POSITIVE_INFINITY;

      for (Direction var10 : Direction.values()) {
         Vec3 var11 = Vec3.atCenterOf(var1).add(var10.getStepX() * 0.5, var10.getStepY() * 0.5, var10.getStepZ() * 0.5);
         double var12 = var3.distanceToSqr(var11);
         if (!(var12 >= var5)) {
            Vec3 var14 = var3.add(var11.subtract(var3).scale(1.05));
            BlockHitResult var15 = var2.level.clip(new ClipContext(var3, var14, Block.COLLIDER, Fluid.NONE, var2.player));
            if (var15.getType() == Type.BLOCK && var1.equals(var15.getBlockPos())) {
               var4 = var10;
               var5 = var12;
            }
         }
      }

      if (var4 != null) {
         return var4;
      } else {
         Vec3 var19 = var3.subtract(Vec3.atCenterOf(var1));
         double var20 = Math.abs(var19.x);
         double var21 = Math.abs(var19.y);
         double var22 = Math.abs(var19.z);
         if (var21 >= var20 && var21 >= var22) {
            return var19.y > 0.0 ? Direction.UP : Direction.DOWN;
         } else if (var20 >= var22) {
            return var19.x > 0.0 ? Direction.EAST : Direction.WEST;
         } else {
            return var19.z > 0.0 ? Direction.SOUTH : Direction.NORTH;
         }
      }
   }

   public boolean method14() {
      if (Minecraft.getInstance().player != null && this.field11 != null) {
         float var1 = RecoveredEmClass.ticks(this.field11);
         int var2 = Math.max(40, Math.min(240, Mth.ceil(var1 * 2.5F)));
         return method23(Minecraft.getInstance().player.tickCount, this.field14) > var2;
      } else {
         return false;
      }
   }

   private boolean rotationReady() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && this.field11 != null && this.field12 != null) {
         Vec3 var2 = var1.player.getEyePosition();
         Vec3 var3 = Vec3.atCenterOf(this.field11).add(this.field12.getStepX() * 0.5, this.field12.getStepY() * 0.5, this.field12.getStepZ() * 0.5);
         Vector2f var4 = RecoveredEjClass.aim(var2, var3);
         boolean var5 = RecoveredEbClass.claimMining(this, var4);
         return !var5 && !RecoveredEbClass.claimedRecently(this, 0) ? false : RecoveredEbClass.hasSentRotation(var4) || this.sentRayHitsMiningBlock(var2);
      } else {
         return false;
      }
   }

   public RecoveredEeClass.State method13() {
      return this.field17;
   }

   private boolean liveHold() {
      Minecraft var1 = Minecraft.getInstance();
      return this.field11 != null
         && var1.gameMode instanceof MultiPlayerGameModeMixin_u var2
         && var2.skycore$isDestroying()
         && this.field11.equals(var2.skycore$getDestroyBlockPos());
   }

   private void abortHold() {
      this.holdStarted = false;
      if (this.field11 != null && Minecraft.getInstance().gameMode != null && Minecraft.getInstance().level != null && this.liveHold()) {
         this.forceStop = true;

         try {
            Minecraft.getInstance().gameMode.stopDestroyBlock();
         } finally {
            this.forceStop = false;
         }
      }
   }

   public boolean method15(boolean var1) {
      if (Minecraft.getInstance().player == null || Minecraft.getInstance().level == null || Minecraft.getInstance().gameMode == null) {
         this.method22();
         return false;
      }

      if (this.field11 != null && this.field17 != RecoveredEeClass.State.STUCK) {
         if (Minecraft.getInstance().level.getBlockState(this.field11).is(BlockTags.LEAVES)) {
            this.abortHold();
            this.method22();
            RecoveredEbClass.release(this);
            return false;
         }

         int var2 = method23(Minecraft.getInstance().player.tickCount, this.field13);
         if (var2 > 4 && this.field16 <= 0.0F && !this.holdStarted) {
            this.abortHold();
            this.method22();
            return false;
         }

         if (!method19(Minecraft.getInstance().level.getBlockState(this.field11))) {
            this.field17 = this.confirmedOpen() ? RecoveredEeClass.State.BROKEN : RecoveredEeClass.State.MINING;
            if (this.field17 == RecoveredEeClass.State.BROKEN) {
               this.holdStarted = false;
            }

            return true;
         } else {
            this.airSinceTick = -100;
            boolean var3 = this.liveHold();
            if (this.holdStarted && !var3) {
               this.field16 = 0.0F;
               this.consecutiveAimFailures = 0;
               this.field12 = null;
               RecoveredEbClass.release(this);
            }

            this.holdStarted = var3;
            if (!this.method18()) {
               this.field17 = RecoveredEeClass.State.STUCK;
               this.abortHold();
               this.method22();
               RecoveredFaClass.abandon();
               return false;
            }

            if (this.method14()) {
               this.abortHold();
               RecoveredEbClass.release(this);
               this.field17 = RecoveredEeClass.State.STUCK;
               return false;
            }

            if (!this.holdStarted) {
               int var4 = RecoveredEgClass.method434(Minecraft.getInstance().level.getBlockState(this.field11));
               if (var4 >= 0 && !RecoveredEaClass.select(var4)) {
                  this.field17 = RecoveredEeClass.State.AIMING;
                  return true;
               }

               this.field12 = this.method20(this.field11);
            }

            if (!this.rotationReady()) {
               this.field17 = RecoveredEeClass.State.AIMING;
               if (!this.method14() && !shouldAbandonAimWait(this.isCommittedObsidianDig(), ++this.consecutiveAimFailures)) {
                  return true;
               }

               this.abortHold();
               RecoveredEbClass.release(this);
               RecoveredFaClass.abandon();
               this.field17 = RecoveredEeClass.State.STUCK;
               return false;
            } else {
               if (this.method14()) {
                  this.abortHold();
                  RecoveredEbClass.release(this);
                  this.field17 = RecoveredEeClass.State.STUCK;
                  return false;
               }

               this.consecutiveAimFailures = 0;
               RecoveredDzClass.action();
               MultiPlayerGameModeMixin_u var8 = (MultiPlayerGameModeMixin_u)Minecraft.getInstance().gameMode;
               int var5 = this.field11.equals(var8.skycore$getDestroyBlockPos()) && var8.skycore$isDestroying() ? 1 : 0;
               this.holdStarted = var5 != 0;
               if (var5 == 0 && this.breakAttempts >= 3) {
                  this.field17 = RecoveredEeClass.State.STUCK;
                  return false;
               }

               if (var5 == 0) {
                  this.breakAttempts++;
               }

               if (var1) {
                  if (Minecraft.getInstance().gameMode.continueDestroyBlock(this.field11, this.field12)) {
                     CrystalAuraModule.INSTANCE.onMiningPerformed(this.field11);
                     Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
                  }
               } else if (var5 == 0) {
                  boolean var6 = Minecraft.getInstance().gameMode.startDestroyBlock(this.field11, this.field12);
                  int var7 = var8.skycore$isDestroying() && this.field11.equals(var8.skycore$getDestroyBlockPos()) ? 1 : 0;
                  if (!var6 && var7 == 0) {
                     this.holdStarted = false;
                     this.field17 = RecoveredEeClass.State.AIMING;
                     return true;
                  }

                  this.holdStarted = var7 != 0;
                  CrystalAuraModule.INSTANCE.onMiningPerformed(this.field11);
                  Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
               } else if (Minecraft.getInstance().gameMode.continueDestroyBlock(this.field11, this.field12)) {
                  CrystalAuraModule.INSTANCE.onMiningPerformed(this.field11);
                  Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
               }

               this.holdStarted = this.liveHold();
               this.method16();
               if (!method19(Minecraft.getInstance().level.getBlockState(this.field11))) {
                  this.field17 = this.confirmedOpen() ? RecoveredEeClass.State.BROKEN : RecoveredEeClass.State.MINING;
                  if (this.field17 == RecoveredEeClass.State.BROKEN) {
                     this.holdStarted = false;
                  }
               } else {
                  this.airSinceTick = -100;
                  this.field17 = RecoveredEeClass.State.MINING;
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   public int method12() {
      return Minecraft.getInstance().player != null && this.field11 != null ? method23(Minecraft.getInstance().player.tickCount, this.field15) : 0;
   }

   public BlockPos method10() {
      return this.field11;
   }

   private boolean confirmedOpen() {
      return !RecoveredEsClass.isPredictionPending(this.field11);
   }

   public enum State {
      AIMING,
      BROKEN,
      MINING,
      STUCK,
      IDLE;

      State() {
      }
   }
}
