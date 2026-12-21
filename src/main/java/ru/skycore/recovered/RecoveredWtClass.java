package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredWtClass {
   private RecoveredWtClass() {
   }

   public static Vec3 getNearestPoint(Entity var0, double var1) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var4 != null && var3.level != null && var0 != null) {
         Vec3 var5 = var4.getEyePosition(1.0F);
         double var6 = var1 * var1;
         AABB var8 = var0.getBoundingBox();
         Vec3 var9 = var8.getCenter();
         Vec3 var10 = null;
         double var11 = Double.POSITIVE_INFINITY;

         for (double var13 = var8.minX; var13 <= var8.maxX; var13 += 0.1) {
            for (double var15 = var8.minY; var15 <= var8.maxY; var15 += 0.1) {
               for (double var17 = var8.minZ; var17 <= var8.maxZ; var17 += 0.1) {
                  Vec3 var19 = new Vec3(var13, var15, var17);
                  if (!(var5.distanceToSqr(var19) > var6)) {
                     BlockHitResult var20 = var3.level.clip(new ClipContext(var5, var19, Block.COLLIDER, Fluid.NONE, var4));
                     if (var20.getType() == Type.MISS || var20.getType() != Type.BLOCK) {
                        double var21 = var9.distanceToSqr(var19);
                        if (var21 < var11) {
                           var11 = var21;
                           var10 = var19;
                        }
                     }
                  }
               }
            }
         }

         return var10 == null ? var8.getCenter() : var10;
      } else {
         return var0 != null ? var0.getBoundingBox().getCenter() : Vec3.ZERO;
      }
   }
}
