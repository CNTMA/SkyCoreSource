package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredSlClass {
   public static Vec3 getClosestVec(Vec3 var0, Entity var1) {
      return var1 == null ? var0 : getClosestPoint(var0, var1.getBoundingBox());
   }

   private RecoveredSlClass() {
   }

   public static double getStrictDistance(Entity var0) {
      return getClosestVec(var0).length();
   }

   public static boolean isJumpBlockedByCeiling() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      Minecraft var1 = Minecraft.getInstance();
      if (var0 == null || var1.level == null) {
         return false;
      } else if (!var0.isInWater() && !var0.onClimbable() && !var0.getAbilities().flying) {
         double var2 = !var0.onGround() ? 1.5 : 2.5;
         AABB var4 = new AABB(var0.getX() - 0.3, var0.getY() + var0.getBbHeight(), var0.getZ() - 0.3, var0.getX() + 0.3, var0.getY() + var2, var0.getZ() + 0.3);
         int var5 = !var1.level.noCollision(var0, var4) ? 1 : 0;
         double var6 = var0.isCrouching() && var1.options.keyJump.isDown() ? var0.getBbHeight() + 0.05 : var0.getBbHeight() + 0.2;
         AABB var8 = new AABB(var0.getX() - 0.3, var0.getY() + var0.getBbHeight(), var0.getZ() - 0.3, var0.getX() + 0.3, var0.getY() + var6, var0.getZ() + 0.3);
         int var9 = !var1.level.noCollision(var0, var8) ? 1 : 0;
         return var0.onGround() && var5 != 0 && var9 != 0;
      } else {
         return false;
      }
   }

   public static Vec3 getClosestPoint(Vec3 var0, AABB var1) {
      return new Vec3(Mth.clamp(var0.x, var1.minX, var1.maxX), Mth.clamp(var0.y, var1.minY, var1.maxY), Mth.clamp(var0.z, var1.minZ, var1.maxZ));
   }

   public static Vec3 getClosestVec(Entity var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var0 != null) {
         Vec3 var2 = var1.getEyePosition(1.0F);
         return getClosestPoint(var2, var0.getBoundingBox()).subtract(var2);
      } else {
         return Vec3.ZERO;
      }
   }

   public static Vec3 getClosestVec(Vec3 var0, AABB var1) {
      return getClosestPoint(var0, var1);
   }

   public static boolean canSeeEntity(Entity var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      Minecraft var2 = Minecraft.getInstance();
      if (var1 != null && var0 != null && var2.level != null) {
         Vec3 var3 = var1.getEyePosition(1.0F);
         Vec3 var4 = var0.getEyePosition(1.0F);
         return var2.level.clip(new ClipContext(var3, var4, Block.COLLIDER, Fluid.NONE, var1)).getType() == Type.MISS;
      } else {
         return false;
      }
   }
}
