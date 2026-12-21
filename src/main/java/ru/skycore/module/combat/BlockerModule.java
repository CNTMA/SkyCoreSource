package ru.skycore.module.combat;

import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredCzClass;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEeClass;
import ru.skycore.recovered.RecoveredEgClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;

public final class BlockerModule extends Module implements RecoveredRaClass {
   private BlockPos mining;
   private int lastBuildTick;
   private List<BlockPos> shell = List.of();
   private boolean forceStop;
   private boolean placing;
   public static final BlockerModule INSTANCE = new BlockerModule();
   private static final double REACH = 6.0;
   private int oldSlot = -1;
   private ClientLevel world;
   private static final int ROTATION_PRIORITY = 40;

   private void rememberSlot() {
      if (this.oldSlot == -1) {
         this.oldSlot = mc.player.getInventory().getSelectedSlot();
      }
   }

   public boolean isBuilding() {
      if (!this.isEnabled() || mc.player == null || mc.level == null || mc.gameMode == null || this.world != mc.level || this.shell.isEmpty()) {
         return false;
      } else if (!this.placing && this.lastBuildTick != mc.player.tickCount) {
         return !RecoveredEeClass.INSTANCE.method9() && RecoveredTeClass.canClaim(40) && RecoveredQxClass.findHotbarSlot(Items.OBSIDIAN, -1) != -1
            ? RecoveredCzClass.hasWork(this.shell, mc.level, mc.player.getEyePosition(), 6.0)
            : false;
      } else {
         return true;
      }
   }

   @Override
   public void onDisable() {
      this.stopMining();
      this.restoreSlot();
      RecoveredTeClass.INSTANCE.stopRotationIfPriority(40);
      this.shell = List.of();
      this.world = null;
      this.placing = false;
      this.lastBuildTick = -1;
   }

   private BlockerModule() {
      super("Blocker", "Застраивает низ и стороны у ног обсидианом, заменяя мешающие блоки", Category.COMBAT);
      this.lastBuildTick = -1;
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.update());
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      });
   }

   private void update() {
      if (this.isEnabled()) {
         if (mc.player == null || mc.level == null || mc.gameMode == null || this.world != mc.level) {
            this.setEnabled(false);
         } else if (!this.shell.isEmpty()) {
            if (RecoveredEeClass.INSTANCE.method9() || !RecoveredTeClass.canClaim(40)) {
               this.stopMining();
               this.restoreSlot();
            } else if (this.isComplete()) {
               this.idle();
            } else {
               int var1 = RecoveredQxClass.findHotbarSlot(Items.OBSIDIAN, -1);
               if (var1 == -1) {
                  this.idle();
               } else {
                  if (this.mining != null) {
                     BlockPos var2 = this.mining;
                     BlockState var3 = mc.level.getBlockState(var2);
                     if (!RecoveredCzClass.protectedBlock(var3) && !var3.canBeReplaced()) {
                        if (RecoveredCzClass.mineable(var3, mc.level, var2)) {
                           this.mine(var2, var3);
                           return;
                        }

                        this.stopMining();
                        this.restoreSlot();
                     } else {
                        this.stopMining();
                        this.restoreSlot();
                        if (var3.canBeReplaced() && this.place(var2, var1)) {
                           return;
                        }
                     }
                  }

                  for (BlockPos var9 : this.shell) {
                     BlockState var4 = mc.level.getBlockState(var9);
                     if (!RecoveredCzClass.protectedBlock(var4)) {
                        if (!var4.canBeReplaced()) {
                           if (RecoveredCzClass.mineable(var4, mc.level, var9)) {
                              this.mining = var9;
                              this.mine(var9, var4);
                              return;
                           }
                        } else if (this.place(var9, var1)) {
                           return;
                        }
                     }
                  }

                  if (this.isComplete()) {
                     this.idle();
                  }
               }
            }
         }
      }
   }

   private boolean aim(Vec3 var1) {
      if (!RecoveredTeClass.canClaim(40)) {
         return false;
      }

      RecoveredTdClass var2 = RecoveredTdClass.lookingAt(var1, mc.player.getEyePosition());
      float var3 = Math.abs(Mth.wrapDegrees(var2.getYaw() - RecoveredSsClass.getServerYaw()));
      float var4 = Math.abs(var2.getPitch() - RecoveredSsClass.getServerPitch());
      float var5 = var3 + var4;
      RecoveredTeClass.update(var2, var5 == 0.0F ? 0.0F : 180.0F * var3 / var5, var5 == 0.0F ? 0.0F : 180.0F * var4 / var5, 180.0F, 180.0F, 3, 40, false);
      return RecoveredTeClass.INSTANCE.isAimingAtPriority(40);
   }

   @Override
   public void onEnable() {
      this.world = mc.level;
      this.shell = mc.player == null ? List.of() : RecoveredCzClass.shell(mc.player.blockPosition());
      this.mining = null;
      this.oldSlot = -1;
      this.placing = false;
      this.lastBuildTick = -1;
   }

   private void restoreSlot() {
      if (this.oldSlot >= 0) {
         if (mc.player != null && mc.gameMode != null && this.world == mc.level && !RecoveredEaClass.select(this.oldSlot)) {
            RecoveredEaClass.restoreLater(this.oldSlot, mc.player.getInventory().getSelectedSlot());
         }

         this.oldSlot = -1;
      }
   }

   private boolean place(BlockPos var1, int var2) {
      if (!RecoveredEaClass.canInteract()) {
         return false;
      }

      BlockHitResult var3 = RecoveredCzClass.placementHit(mc.level, var1, mc.player.getEyePosition(), 6.0);
      if (var3 != null && this.aim(var3.getLocation())) {
         this.rememberSlot();
         if (!RecoveredEaClass.select(var2)) {
            return false;
         }

         this.placing = true;
         this.lastBuildTick = mc.player.tickCount;

         try {
            boolean var4 = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var3).consumesAction();
            if (var4) {
               mc.player.swing(InteractionHand.MAIN_HAND);
            }

            return var4;
         } finally {
            this.placing = false;
            this.restoreSlot();
         }
      } else {
         return false;
      }
   }

   private void stopMining() {
      if (this.mining != null
         && this.world == mc.level
         && mc.gameMode instanceof MultiPlayerGameModeMixin_u var1
         && var1.skycore$isDestroying()
         && this.mining.equals(var1.skycore$getDestroyBlockPos())) {
         this.forceStop = true;

         try {
            mc.gameMode.stopDestroyBlock();
         } finally {
            this.forceStop = false;
         }
      }

      this.mining = null;
   }

   private void mine(BlockPos var1, BlockState var2) {
      Vec3 var3 = Vec3.atCenterOf(var1);
      if (!(mc.player.getEyePosition().distanceToSqr(var3) > 36.0) && this.aim(var3)) {
         int var4 = RecoveredEgClass.method434(var2);
         if (var4 >= 0) {
            this.rememberSlot();
            if (!RecoveredEaClass.select(var4)) {
               return;
            }
         }

         BlockHitResult var5 = RecoveredCzClass.miningHit(var2, mc.level, var1, mc.player.getEyePosition(), 6.0);
         if (var5 != null) {
            ((MultiPlayerGameModeMixin_u)mc.gameMode).skycore$setDestroyDelay(0);
            this.lastBuildTick = mc.player.tickCount;
            if (mc.gameMode.continueDestroyBlock(var1, var5.getDirection())) {
               mc.player.swing(InteractionHand.MAIN_HAND);
            }

            if (mc.level.getBlockState(var1).canBeReplaced()) {
               this.stopMining();
               this.restoreSlot();
               int var6 = RecoveredQxClass.findHotbarSlot(Items.OBSIDIAN, -1);
               if (var6 >= 0) {
                  this.place(var1, var6);
               }
            }
         }
      } else {
         this.stopMining();
         this.restoreSlot();
      }
   }

   public boolean shouldKeepDestroy() {
      return this.isEnabled()
         && !this.forceStop
         && this.mining != null
         && this.world == mc.level
         && mc.gameMode instanceof MultiPlayerGameModeMixin_u var1
         && var1.skycore$isDestroying()
         && this.mining.equals(var1.skycore$getDestroyBlockPos());
   }

   private void idle() {
      this.stopMining();
      this.restoreSlot();
      RecoveredTeClass.INSTANCE.stopRotationIfPriority(40);
   }

   private boolean isComplete() {
      return this.shell.stream().allMatch(var0 -> RecoveredCzClass.protectedBlock(mc.level.getBlockState(var0)));
   }
}
