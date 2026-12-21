package ru.skycore.recovered;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredEvClass {
   public static boolean hitsBlock(Vec3 var0, float var1, float var2, double var3, BlockPos var5) {
      Vec3 var6 = var0.add(lookVector(var2, var1).scale(var3));
      AABB var7 = new AABB(var5);
      return var7.contains(var0) || var7.clip(var0, var6).isPresent();
   }

   public static AABB crystalBounds(Vec3 var0) {
      return new AABB(var0.x - 1.0, var0.y, var0.z - 1.0, var0.x + 1.0, var0.y + 2.0, var0.z + 1.0);
   }

   public static Vec3 crystalAim(Vec3 var0, Vec3 var1) {
      AABB var2 = crystalBounds(var1).deflate(0.001);
      return new Vec3(Mth.clamp(var0.x, var2.minX, var2.maxX), Mth.clamp(var0.y, var2.minY, var2.maxY), Mth.clamp(var0.z, var2.minZ, var2.maxZ));
   }

   private RecoveredEvClass() {
   }

   public static boolean hitsEntity(float var0, float var1, double var2, Entity var4) {
      LocalPlayer var5 = Minecraft.getInstance().player;
      return var5 != null
         && var4 != null
         && var4.isAlive()
         && intersectsEntityRay(var5.getEyePosition(), var0, var1, var2, var4 instanceof EndCrystal ? crystalBounds(var4.position()) : var4.getBoundingBox());
   }

   public static boolean hitsEntity(Vec3 var0, float var1, float var2, double var3, boolean var5, AABB var6) {
      ClientLevel var7 = Minecraft.getInstance().level;
      if (var7 == null) {
         return false;
      } else {
         Vec3 var8 = var0.add(lookVector(var2, var1).scale(var3));
         if (var6.contains(var0)) {
            return true;
         } else {
            Optional<Vec3> var9 = var6.clip(var0, var8);
            if (var9.isEmpty()) {
               return false;
            } else if (!var5) {
               return true;
            } else {
               BlockHitResult var10 = var7.clip(new ClipContext(var0, var9.get(), Block.COLLIDER, Fluid.NONE, Minecraft.getInstance().player));
               if (var10.getType() == Type.BLOCK) {
                  double var11 = var0.distanceTo(var10.getLocation());
                  double var13 = var0.distanceTo(var9.get());
                  return !(var11 < var13);
               } else {
                  return true;
               }
            }
         }
      }
   }

   public static boolean intersectsEntityRay(Vec3 var0, float var1, float var2, double var3, AABB var5) {
      if (var0 != null && var5 != null && Float.isFinite(var1) && Float.isFinite(var2) && Double.isFinite(var3) && !(var3 <= 0.0)) {
         Vec3 var6 = var0.add(lookVector(var2, var1).scale(var3));
         return var5.contains(var0) || var5.clip(var0, var6).isPresent() || var5.distanceToSqr(var6) <= 1.0E-12;
      } else {
         return false;
      }
   }

   public static Vec3 lookVector(float var0, float var1) {
      float var2 = -var1 * (float) (Math.PI / 180.0) - (float) Math.PI;
      float var3 = -var0 * (float) (Math.PI / 180.0);
      float var4 = (float)Math.cos(var2);
      float var5 = (float)Math.sin(var2);
      float var6 = -((float)Math.cos(var3));
      float var7 = (float)Math.sin(var3);
      return new Vec3(var5 * var6, var7, var4 * var6);
   }
}
