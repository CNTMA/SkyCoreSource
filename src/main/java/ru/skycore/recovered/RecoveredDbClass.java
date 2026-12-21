package ru.skycore.recovered;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class RecoveredDbClass implements RecoveredRaClass {
   public static EntityHitResult rayCastEntity(double var0, float var2, float var3, Predicate<Entity> var4) {
      if (mc.player != null && mc.level != null) {
         Vec3 var5 = mc.player.getEyePosition();
         Vec3 var6 = lookVector(var2, var3);
         Vec3 var7 = var5.add(var6.scale(var0));
         EntityHitResult var8 = null;
         double var9 = var0;

         for (Entity var12 : mc.level.entitiesForRendering()) {
            if (var4.test(var12) && !var12.isSpectator()) {
               AABB var13 = var12.getBoundingBox();
               Optional<Vec3> var14 = var13.clip(var5, var7);
               if (var14.isPresent()) {
                  double var15 = var5.distanceTo(var14.get());
                  if (var15 < var9) {
                     var9 = var15;
                     var8 = new EntityHitResult(var12, var14.get());
                  }
               }
            }
         }

         return var8;
      } else {
         return null;
      }
   }

   public static int getItemSlot(Class<?> var0, boolean var1) {
      if (mc.player == null) {
         return -1;
      }

      Inventory var2 = mc.player.getInventory();
      int var3 = var1 ? 0 : 9;
      int var4 = var1 ? 9 : 36;

      for (int var5 = var3; var5 < var4; var5++) {
         if (!var2.getItem(var5).isEmpty() && var0.isInstance(var2.getItem(var5).getItem())) {
            return var5;
         }
      }

      return -1;
   }

   private static Vec3 lookVector(float var0, float var1) {
      float var2 = (float)Math.toRadians(var0);
      float var3 = (float)Math.toRadians(var1);
      float var4 = Mth.cos(var3);
      return new Vec3(-Mth.sin(var2) * var4, -Mth.sin(var3), Mth.cos(var2) * var4);
   }

   public static BlockHitResult airHit(BlockPos var0) {
      if (var0 == null) {
         return null;
      }

      Vec3 var1 = Vec3.atCenterOf(var0);
      return new BlockHitResult(var1, Direction.UP, var0, false);
   }

   public static void moveToOffhand(Item var0) {
      int var1 = RecoveredQxClass.getSlot(var0);
      if (var1 != -1 && mc.player != null) {
         RecoveredQxClass.moveItem(var1, 45);
      }
   }

   public static float[] rotations(Vec3 var0) {
      if (mc.player == null) {
         return new float[]{0.0F, 0.0F};
      }

      double var1 = var0.x - mc.player.getX();
      double var3 = var0.y - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
      double var5 = var0.z - mc.player.getZ();
      double var7 = Math.sqrt(var1 * var1 + var5 * var5);
      float var9 = (float)Math.toDegrees(Math.atan2(var5, var1)) - 90.0F;
      float var10 = (float)(-Math.toDegrees(Math.atan2(var3, var7)));
      return new float[]{var9, var10};
   }

   private RecoveredDbClass() {
   }

   public static int getHotbarCrystalSlot() {
      return getItemSlot(Items.END_CRYSTAL.getClass(), true);
   }

   public static Entity getMouseOver(Entity var0, float var1, float var2, double var3) {
      if (var0 != null && mc.player != null && mc.level != null) {
         EntityHitResult var5 = rayCastEntity(var3, var1, var2, var1x -> var1x == var0);
         return var5 != null && var5.getEntity() == var0 ? var0 : null;
      } else {
         return null;
      }
   }

   public static boolean placeInAir(BlockHitResult var0, InteractionHand var1) {
      if (mc.player != null && mc.player.connection != null && var0 != null) {
         mc.player.connection.send(new ServerboundUseItemOnPacket(var1, var0, 0));
         mc.player.swing(var1);
         return true;
      } else {
         return false;
      }
   }
}
