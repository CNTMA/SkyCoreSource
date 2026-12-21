package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;

public final class ScaffoldModule extends Module {
   private static final double REACH_SQR = 20.25;
   private int previousSlot = -1;
   public static final ScaffoldModule INSTANCE = new ScaffoldModule();

   @Override
   public void onDisable() {
      this.restoreSlot();
   }

   private void tick(PlayerEventBj var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (!this.isEnabled() || var2.player == null || var2.level == null || var2.gameMode == null) {
         this.restoreSlot();
      } else if (!var2.player.onGround() && !(var2.player.getDeltaMovement().y >= -0.08)) {
         int var3 = this.findBlockSlot();
         if (var3 < 0) {
            this.restoreSlot();
         } else {
            BlockPos var4 = BlockPos.containing(var2.player.getX(), var2.player.getY() - 0.6, var2.player.getZ());
            if (!var2.level.getBlockState(var4).canBeReplaced()) {
               this.restoreSlot();
            } else {
               BlockHitResult var5 = this.findFace(var4);
               if (var5 == null) {
                  this.restoreSlot();
               } else {
                  if (this.previousSlot < 0) {
                     this.previousSlot = var2.player.getInventory().getSelectedSlot();
                  }

                  var2.player.getInventory().setSelectedSlot(var3);
                  RecoveredTdClass var6 = RecoveredTdClass.lookingAt(var5.getLocation(), var2.player.getEyePosition());
                  RecoveredTeClass.update(var6, 360.0F, 360.0F, 360.0F, 360.0F, 2, 5, false);
                  var2.gameMode.useItemOn(var2.player, InteractionHand.MAIN_HAND, var5);
                  var2.player.swing(InteractionHand.MAIN_HAND);
               }
            }
         }
      } else {
         this.restoreSlot();
      }
   }

   private ScaffoldModule() {
      super("Scaffold", "Places a supporting block below the player while falling", Category.MOVEMENT);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::tick);
   }

   private void restoreSlot() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.previousSlot >= 0 && var1.player != null) {
         var1.player.getInventory().setSelectedSlot(this.previousSlot);
      }

      this.previousSlot = -1;
   }

   private BlockHitResult findFace(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      Vec3 var3 = var2.player.getEyePosition();
      BlockHitResult var4 = null;
      double var5 = 20.25;

      for (Direction var10 : Direction.values()) {
         BlockPos var11 = var1.relative(var10);
         if (!var2.level.getBlockState(var11).canBeReplaced()) {
            Direction var12 = var10.getOpposite();
            Vec3 var13 = Vec3.atCenterOf(var11).add(var12.getStepX() * 0.5, var12.getStepY() * 0.5, var12.getStepZ() * 0.5);
            double var14 = var3.distanceToSqr(var13);
            if (var14 < var5) {
               var5 = var14;
               var4 = new BlockHitResult(var13, var12, var11, false);
            }
         }
      }

      return var4;
   }

   private int findBlockSlot() {
      Minecraft var1 = Minecraft.getInstance();

      for (int var2 = 0; var2 < 9; var2++) {
         ItemStack var3 = var1.player.getInventory().getItem(var2);
         if (var3.getItem() instanceof BlockItem var4 && var4.getBlock().defaultBlockState().isSolid()) {
            return var2;
         }
      }

      return -1;
   }
}
