package ru.skycore.module.player;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class AutoPenisBuilderModule extends Module {
   private final BooleanSetting rotate;
   private final DoubleSetting delay;
   private final DoubleSetting distance;
   private BlockPos origin;
   private final ModeSetting facing = this.add(new ModeSetting("Facing", "Auto", "Auto", "North", "South", "East", "West"));
   public static final AutoPenisBuilderModule INSTANCE = new AutoPenisBuilderModule();
   private long next;
   private Direction direction;

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.gameMode != null && var1.gui.screen() == null) {
         if (this.origin == null) {
            this.direction = this.resolve(var1);
            this.origin = var1.player.blockPosition().relative(this.direction, this.distance.get().intValue());

            while (this.origin.getY() > var1.level.getMinY() && var1.level.getBlockState(this.origin.below()).canBeReplaced()) {
               this.origin = this.origin.below();
            }
         }

         List<BlockPos> var2 = List.of(
            this.origin,
            this.origin.relative(this.direction.getClockWise()),
            this.origin.relative(this.direction.getCounterClockWise()),
            this.origin.above(),
            this.origin.above(2)
         );
         BlockPos var3 = var2.stream().filter(var1xx -> var1.level.getBlockState(var1xx).canBeReplaced()).findFirst().orElse(null);
         if (var3 == null) {
            RecoveredQqClass.displayInfo(RecoveredUuClass.text("AutoPenisBuilder: done"));
            this.setEnabled(false);
         } else if (System.currentTimeMillis() >= this.next) {
            int var4 = this.findBlock(var1);
            if (var4 < 0) {
               RecoveredQqClass.displayWarning(RecoveredUuClass.text("AutoPenisBuilder: no blocks available"));
               this.setEnabled(false);
            } else {
               AutoPenisBuilderModule.Placement var5 = this.placement(var1, var3);
               if (var5 != null) {
                  if (this.rotate.get()) {
                     Vec3 var6 = var5.hit.getLocation().subtract(var1.player.getEyePosition());
                     float var7 = (float)Math.toDegrees(Math.atan2(var6.z, var6.x)) - 90.0F;
                     float var8 = (float)(-Math.toDegrees(Math.atan2(var6.y, Math.hypot(var6.x, var6.z))));
                     RecoveredTeClass.update(new RecoveredTdClass(var7, var8), 360.0F, 360.0F, 40.0F, 40.0F, 3, 50, false);
                  }

                  int var12 = var1.player.getInventory().getSelectedSlot();
                  var1.player.getInventory().setSelectedSlot(var4);
                  if (var1.gameMode.useItemOn(var1.player, InteractionHand.MAIN_HAND, var5.hit).consumesAction()) {
                     var1.player.swing(InteractionHand.MAIN_HAND);
                  }

                  var1.player.getInventory().setSelectedSlot(var12);
                  this.next = System.currentTimeMillis() + this.delay.get().longValue();
               }
            }
         }
      }
   }

   private AutoPenisBuilderModule.Placement placement(Minecraft var1, BlockPos var2) {
      for (Direction var6 : Direction.values()) {
         BlockPos var7 = var2.relative(var6.getOpposite());
         if (!var1.level.getBlockState(var7).isAir() && !var1.level.getBlockState(var7).canBeReplaced()) {
            Vec3 var8 = Vec3.atCenterOf(var7).add(Vec3.atLowerCornerOf(var6.getUnitVec3i()).scale(0.5));
            return new AutoPenisBuilderModule.Placement(new BlockHitResult(var8, var6, var7, false));
         }
      }

      return null;
   }

   private Direction resolve(Minecraft var1) {
      if (this.facing.is("North")) {
         return Direction.NORTH;
      } else if (this.facing.is("South")) {
         return Direction.SOUTH;
      } else if (this.facing.is("East")) {
         return Direction.EAST;
      } else {
         return this.facing.is("West") ? Direction.WEST : var1.player.getDirection();
      }
   }

   @Override
   public void onEnable() {
      this.origin = null;
      this.next = 0L;
   }

   private int findBlock(Minecraft var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (var1.player.getInventory().getItem(var2).getItem() instanceof BlockItem) {
            return var2;
         }
      }

      return -1;
   }

   private AutoPenisBuilderModule() {
      super("Auto Penis Builder", "Automatically builds a five-block shape", Category.PLAYER);
      this.rotate = this.add(new BooleanSetting("Rotation", true));
      this.distance = this.add(new DoubleSetting("Distance", 2.0, 1.0, 4.0, 1.0));
      this.delay = this.add(new DoubleSetting("Delay", 50.0, 0.0, 250.0, 10.0));
   }

   @Override
   public void onDisable() {
      this.origin = null;
      RecoveredTeClass.INSTANCE.stopRotation();
   }

   public record Placement(BlockHitResult hit) {
      public Placement {
      }
   }
}
