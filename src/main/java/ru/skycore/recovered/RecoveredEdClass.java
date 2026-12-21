package ru.skycore.recovered;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.skycore.module.combat.AutoWebTrapModule;

public final class RecoveredEdClass {
   private static Map<RecoveredEiClass, Float> field353;
   private static double field356 = 0.5;
   private static double field357 = 0.5;
   private static double field358 = 0.5;
   private static double field359 = Double.MAX_VALUE;
   private static float field360 = -0.03F;
   private static int field352;
   private static double field326;
   private static float field361 = 0.03F;
   private static float field362 = -0.04F;
   private static float field363 = 0.04F;
   private static double field364 = 2.0;
   private static double field365 = 2.0;
   private static float field347;
   private static double field366 = 2.0;
   private static int field330;
   private static double field367 = 2.0;
   private static double field368 = 2.0;
   private static double field369 = 2.0;
   public static double field348;
   private static double field370 = 2.0;
   private static float field338;
   private static float field335;
   private static float field331;
   private static double field371 = Double.MAX_VALUE;
   private static float field372 = -1.0F;
   private static double field373 = 12.0;
   private static float field336;
   private static double field374 = 2.0;
   private static int field327;
   private static double field375 = 7.0;
   private static double field376 = 2.0;
   private static double field377 = 2.0;
   private static double field378 = 2.0;
   private static double field379 = 2.0;
   private static float field337;
   private static double field380 = 2.0;
   private static double field381 = 1.0E-4;
   private static CollisionContext field350;
   private static double field382 = 1.0E-8;
   private static double field383 = -1.0E-8;
   private static float field384 = 4.0F;
   private static float field385 = 0.2F;
   private static float field386 = 20.0F;
   private static float field332;
   private static float field339;
   private static float field387 = 25.0F;
   private static boolean field354;
   private static float field388 = 25.0F;
   private static int field343;
   private static float field346;
   private static int field389 = Integer.MIN_VALUE;
   private static float field390 = 0.2F;
   private static long field391 = 4294967295L;
   private static double field392 = 0.15;
   private static double field393 = 0.05;
   private static double field394 = 0.15;
   private static float field395 = -Float.MAX_VALUE;
   private static float field396 = -Float.MAX_VALUE;
   private static double field397 = 0.08;
   private static String field398 = "нетОпоры";
   private static String field399 = "местоЗанято";
   private static String field400 = "сущностьВКлетке";
   private static String field401 = "сущностьНаОпоре";
   private static String field402 = "потолокУронаНиже";
   private static double field403 = 1.0E-4;
   private static int field328;
   private static int field329;
   private static float field404 = -1.0F;
   private static double field355;
   private static String field405 = "малоУрона";
   private static String field406 = "малоУронаПоЖивому";
   private static int field341;
   private static int field340;
   private static String field407 = "нетГраниДляОбсидиана";
   private static double[] field345;
   private static float field408 = -1.0F;
   private static String field409 = "убьётМеня";
   private static String field410 = "многоУронаСебе";
   private static String field411 = "заденетДруга";
   private static double field412 = 0.5;
   private static double field413 = 0.5;
   private static double field414 = 0.5;
   private static float field334;
   private static double field415 = 3.0;
   private static float field416 = 3.0F;
   private static float field417 = 3.0F;
   private static float field418 = 4.0F;
   private static float field419 = 0.1F;
   private static Int2IntOpenHashMap field351;
   private static double field325;
   private static int field342;
   private static float field420 = 3.0F;
   private static float field333;
   private static EquipmentSlot[] field349;
   private static float field421 = 8.0F;
   private static String field422 = "-";
   private static String field423 = "t]";
   private static float field424 = -Float.MAX_VALUE;
   private static String field425 = "реач";
   private static String field426 = "малоУрона";
   private static String field427 = "убьётМеня";
   private static String field428 = "многоУронаСебе";
   private static String field429 = "заденетДруга";
   private static double field430 = 0.5;
   private static double field431 = 0.05;
   private static double field432 = 0.95;
   private static int[] field344;
   private static int field433 = Integer.MIN_VALUE;

   public static boolean fastMovingTarget(LivingEntity var0) {
      return var0 != null && (var0.isFallFlying() || var0.getDeltaMovement().horizontalDistanceSqr() >= 0.36);
   }

   public static void initialize() {
      field344 = candidateOffsets();
      field345 = new double[]{0.5, 0.05, 0.95};
      field349 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      field350 = CollisionContext.empty();
      field351 = new Int2IntOpenHashMap();
      field352 = Integer.MIN_VALUE;
      field351.defaultReturnValue(-1);
      field353 = new HashMap<>();
      field354 = false;
      new LinkedHashMap();
      new LinkedHashMap();
   }

   public static Vec3 crystalAim(BlockPos var0) {
      return Vec3.atCenterOf(var0).add(jitter(), jitter(), jitter());
   }

   public static RecoveredEoClass selectPlacementPlan(
      RecoveredEhClass var0, RecoveredEoClass var1, RecoveredEoClass var2, float var3, RecoveredEoClass var4, float var5, RecoveredEoClass var6
   ) {
      if (var0 != null && var0.preferReadyPlacement) {
         if (var1 != null && var1.chain().isEmpty() && !var1.obsidian()) {
            return var1;
         }

         if (var2 != null) {
            return var2;
         }

         if (var1 != null && var1.chain().isEmpty()) {
            return var1;
         }

         if (var4 != null) {
            return var4;
         }
      }

      if (var1 != null) {
         return var1;
      }

      if (var2 == null) {
         return var4 != null ? var4 : var6;
      }

      int var7 = var0 != null && var0.preferMaximumDamage && betterDirectCandidate(var4, var5, var2, var3, true, 0.25F) ? 1 : 0;
      return var7 != 0 ? var4 : var2;
   }

   private static boolean blockingEntity(Entity var0) {
      return var0.isAlive() && !var0.isSpectator();
   }

   private static float exposure(Vec3 var0, AABB var1, AABB var2, List var3) {
      double var4 = 1.0 / ((var1.maxX - var1.minX) * 2.0 + 1.0);
      double var6 = 1.0 / ((var1.maxY - var1.minY) * 2.0 + 1.0);
      double var8 = 1.0 / ((var1.maxZ - var1.minZ) * 2.0 + 1.0);
      double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
      double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
      if (!(var4 < 0.0) && !(var6 < 0.0) && !(var8 < 0.0)) {
         int var14 = 0;
         int var15 = 0;

         for (double var16 = 0.0; var16 <= 1.0; var16 += var4) {
            for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
               for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
                  Vec3 var22 = new Vec3(
                     Mth.lerp(var16, var1.minX, var1.maxX) + var10, Mth.lerp(var18, var1.minY, var1.maxY), Mth.lerp(var20, var1.minZ, var1.maxZ) + var12
                  );
                  if (clearRay(var22, var0, var2, var3)) {
                     var14++;
                  }

                  var15++;
               }
            }
         }

         return var15 == 0 ? 0.0F : (float)var14 / var15;
      } else {
         return 0.0F;
      }
   }

   public static boolean hasFaceCover(Vec3 var0, BlockPos var1) {
      if (Minecraft.getInstance().level != null && var0 != null && var1 != null) {
         Vec3 var2 = blast(var1);
         ClipContext var3 = new ClipContext(var0, var2, Block.COLLIDER, Fluid.NONE, Minecraft.getInstance().player);
         BlockHitResult var4 = Minecraft.getInstance().level.clip(var3);
         if (var4 instanceof BlockHitResult var5 && var4.getType() == Type.BLOCK) {
            BlockPos var6 = var5.getBlockPos();
            return !var6.equals(var1) && !var6.equals(var1.above());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static float cycleInteractionRange(float var0, float var1) {
      return Math.max(0.0F, Math.min(var0, var1));
   }

   public static Vec3 feet(AABB var0) {
      return new Vec3((var0.minX + var0.maxX) / 2.0, var0.minY, (var0.minZ + var0.maxZ) / 2.0);
   }

   public static boolean supported(BlockPos var0) {
      return isSupport(Minecraft.getInstance().level.getBlockState(var0));
   }

   public static double distanceSquared(Vec3 var0, AABB var1) {
      return var0.distanceToSqr(Mth.clamp(var0.x, var1.minX, var1.maxX), Mth.clamp(var0.y, var1.minY, var1.maxY), Mth.clamp(var0.z, var1.minZ, var1.maxZ));
   }

   public static boolean betterDirectCandidate(RecoveredEoClass var0, float var1, RecoveredEoClass var2, float var3, boolean var4, float var5) {
      if (var0 == null) {
         return false;
      } else if (var2 == null) {
         return true;
      } else if (!var4) {
         return var1 > var3;
      } else {
         float var6 = var0.enemyDamage() - var2.enemyDamage();
         if (var6 > var5) {
            return true;
         } else {
            return var6 < -var5 ? false : var1 > var3;
         }
      }
   }

   public static boolean playerOccupiesCrystalColumn(BlockPos var0) {
      return var0 != null && Minecraft.getInstance().level != null
         ? !Minecraft.getInstance()
            .level
            .getEntitiesOfClass(Player.class, crystalColumn(var0), var0x -> var0x != Minecraft.getInstance().player && var0x.isAlive() && !var0x.isSpectator())
            .isEmpty()
         : false;
   }

   public static boolean keepBurrowDig(BlockPos var0, BlockPos var1, boolean var2) {
      return var2 && var0 != null && var0.equals(var1);
   }

   private static boolean occupiedExceptItemsAt(BlockPos var0) {
      return !Minecraft.getInstance()
         .level
         .getEntitiesOfClass(Entity.class, new AABB(var0), var0x -> !(var0x instanceof ItemEntity) && blockingEntity(var0x))
         .isEmpty();
   }

   public static RecoveredEoClass bestPlacement(
      List<RecoveredErClass> var0, Vec3 var1, float var2, float var3, float var4, float var5, boolean var6, float var7, List var8, RecoveredEhClass var9
   ) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && !var0.isEmpty()) {
         field353.clear();
         field354 = true;
         AABB var10 = Minecraft.getInstance().player.getBoundingBox();
         RecoveredEoClass var11 = null;
         RecoveredEoClass var12 = null;
         RecoveredEoClass var13 = null;
         RecoveredEoClass var14 = null;
         RecoveredEoClass var15 = null;
         float var16 = -Float.MAX_VALUE;
         float var17 = -Float.MAX_VALUE;
         float var18 = Float.MAX_VALUE;
         float var19 = -Float.MAX_VALUE;
         float var20 = -Float.MAX_VALUE;
         float var21 = var9 == null ? var2 : var9.supportRange;
         float var22 = var9 == null ? var2 : var9.digRange;
         double var23 = var2 * var2;
         double var25 = var21 * var21;
         double var27 = var22 * var22;
         double var29 = Math.max(var23, Math.max(var25, var27));
         double var31 = var3 * var3;
         int var33 = var9 != null && var9.enabled ? 1 : 0;
         int var34 = var33 != 0 ? var9.maxAttempts : 0;
         int var35 = 0;
         ArrayList var36 = new ArrayList(4);
         ArrayList var37 = new ArrayList(4);
         List var38 = placementBases(var1, (float)Math.sqrt(var29), var3)
            .stream()
            .filter(
               var1x -> (var9 == null || !var9.rejectedCrystalBases.contains(var1x))
                  && !RecoveredEsClass.isPredictionPending(var1x)
                  && !RecoveredEsClass.isPredictionPending(var1x.above())
                  && !playerOccupiesCrystalColumn(var1x)
            )
            .toList();
         HashMap<BlockPos, Boolean> var39 = new HashMap<>();
         BlockPos var40 = standingBlock(Minecraft.getInstance().player);

         for (RecoveredErClass var42 : var0) {
            BlockPos var43 = BlockPos.containing(var42.feet.x, var42.feet.y, var42.feet.z);
            int var44 = !var42.entity.onGround() && var42.entity.getDeltaMovement().y > 0.08 ? 1 : 0;
            boolean var45 = fastMovingTarget(var42.entity);
            AABB var46 = var42.entity.getBoundingBox();
            int var47 = standingBlock(var42.entity).getY();
            int var48 = var40.getY() == var47 ? 1 : 0;
            int var49 = var40.getY() > var47 ? 1 : 0;

            for (Object recoveredElement366 : var38) {
               BlockPos var51 = (BlockPos)recoveredElement366;
               int var52 = var51.getX() - var43.getX();
               int var53 = var51.getZ() - var43.getZ();
               if (var9 == null || var9.blacklist == null || !var9.blacklist.contains(var51) || isSupport(Minecraft.getInstance().level.getBlockState(var51))) {
                  double var54 = distanceSquared(var1, var51);
                  if (!(var54 > var29)) {
                     Vec3 var56 = blast(var51);
                     double var57 = blastDistanceSquared(var1, var56);
                     if (!(var57 > var31)) {
                        BlockState var59 = Minecraft.getInstance().level.getBlockState(var51);
                        BlockPos var60 = var51.above();
                        BlockState var61 = Minecraft.getInstance().level.getBlockState(var60);
                        byte var62 = 0;
                        byte var63;
                        if (isSupport(var59)) {
                           if (var54 > (double)crystalSupportRange(var59, var2, var21) * crystalSupportRange(var59, var2, var21)) {
                              continue;
                           }

                           var63 = 0;
                        } else if (var6 && var59.canBeReplaced() && var54 <= var25) {
                           var63 = 1;
                        } else {
                           if (!var6 || var54 > var25 || !mayDig(var51, var59, var1, var27, var9)) {
                              String var64 = "нетОпоры";
                              continue;
                           }

                           var63 = 1;
                           var62 = 1;
                        }

                        byte var92 = 0;
                        if (!var61.isAir()) {
                           if (!mayDig(var60, var61, var1, var27, var9)) {
                              String var95 = "местоЗанято";
                              continue;
                           }

                           var92 = 1;
                        }

                        if (var39.computeIfAbsent(var60, RecoveredEdClass::occupied)) {
                           String var94 = "сущностьВКлетке";
                        } else if (var63 != 0 && var62 == 0 && obsidianObstructed(var51)) {
                           String var93 = "сущностьНаОпоре";
                        } else {
                           var36.clear();
                           var37.clear();
                           if (var92 != 0) {
                              var36.add(var60);
                           }

                           if (var62 != 0) {
                              var36.add(var51);
                           }

                           float var65 = damage(var56, var42.entity, var42.box, 1.0F);
                           if (var65 < var5) {
                              String var96 = "потолокУронаНиже";
                           } else {
                              AABB var66 = var63 != 0 ? new AABB(var51).deflate(1.0E-4) : null;
                              int var67 = var63 == 0 && var36.isEmpty() ? 0 : 1;
                              float var68 = damage(var56, var42.entity, var42.box, planningExposure(var56, var42.box, var66, var36, var9));
                              if (var68 < var5 && var11 == null && var34 > 0 && var36.size() < var9.maxBlocks) {
                                 var34--;
                                 findDigChain(var56, var42.box, var66, var36, var37, var1, var27, var9, var9.maxBlocks - var36.size());
                                 if (!var37.isEmpty()) {
                                    var36.addAll(var37);
                                    var67 = 1;
                                    var68 = damage(var56, var42.entity, var42.box, planningExposure(var56, var42.box, var66, var36, var9));
                                 }
                              }

                              if (var68 < var5) {
                                 String var99 = "малоУрона";
                              } else {
                                 if (var67 != 0 && var42.box != var46 && !var45) {
                                    float var70 = damage(var56, var42.entity, var46, planningExposure(var56, var46, var66, var36, var9));
                                    var68 = Math.min(var68, var70);
                                    if (var68 < var5) {
                                       String var100 = "малоУронаПоЖивому";
                                       continue;
                                    }
                                 }

                                 if (var63 != 0 && placementFace(var51, var1, var21, var36) == null) {
                                    String var98 = "нетГраниДляОбсидиана";
                                 } else {
                                    var35++;
                                    float var97 = damage(
                                       var56, Minecraft.getInstance().player, var10, var67 != 0 ? exposure(var56, var10, var66, var36) : -1.0F
                                    );
                                    int var71 = var49 != 0 && !var36.isEmpty() ? 1 : 0;
                                    if (var71 != 0 ? !(var97 >= var7) && !(var68 < var5) : !RecoveredEfClass.rejected(var97, 0.0F, var68, var4, var7)) {
                                       float var101 = friendDamage(var56, var8);
                                       if (var71 == 0 && RecoveredEfClass.rejected(var97, var101, var68, var4, var7)) {
                                          String var103 = "заденетДруга";
                                       } else if (var71 != 0 && var101 >= var7) {
                                          String var102 = "заденетДруга";
                                       } else {
                                          double var73 = var51.getX() + 0.5 - var42.feet.x;
                                          double var75 = var51.getZ() + 0.5 - var42.feet.z;
                                          double var77 = Math.sqrt(var73 * var73 + var75 * var75);
                                          int var79 = var51.getY() + 1.0 > var42.box.minY + 0.5 && var44 == 0 ? 1 : 0;
                                          float var80 = (var7 - var97) * 25.0F + var68 - var101 * 2.0F - (float)(var77 * 1.5);
                                          if (var48 != 0 && var51.getY() == var47) {
                                             float var81 = planningExposure(var56, var42.box, null, List.of(), var9)
                                                - cachedExposure(var56, var10, Minecraft.getInstance().player);
                                             if (var81 > 0.15F || hasFaceCover(var1, var51)) {
                                                var80 += 35.0F + var81 * 40.0F;
                                             } else if (var67 == 0) {
                                                var80 -= 12.0F;
                                             }
                                          }

                                          if (var63 != 0) {
                                             var80 -= 3.0F;
                                          }

                                          if (var79 != 0) {
                                             var80 -= 3.0F;
                                          }

                                          if (var52 == 0 && var53 == 0) {
                                             var80 += 2.0F;
                                          }

                                          if (var9 != null && var51.equals(var9.stickyBase)) {
                                             var80 += 4.0F;
                                          }

                                          if (var9 != null && var9.preferredBase != null) {
                                             double var106 = Math.sqrt(var51.distSqr(var9.preferredBase));
                                             float var83 = Math.abs(var68 - var9.preferredDamage);
                                             var80 += Math.max(0.0F, 64.0F - (float)var106 * 16.0F - var83 * 7.0F);
                                          }

                                          if (var36.isEmpty()) {
                                             RecoveredEoClass var108 = new RecoveredEoClass(var51, var56, var63 != 0, List.of(), var68, var97);
                                             if (belongsToActiveCycle(var9, var108) && (var13 == null || var108.enemyDamage() > var13.enemyDamage())) {
                                                var13 = var108;
                                             }

                                             float var109 = var68 * 12.0F - var97 * 8.0F - var101 * 5.0F - (float)Math.sqrt(var54) * 3.0F - (float)var77 * 4.0F;
                                             int var110 = var9 != null && var51.equals(var9.stickyBase) ? 1 : 0;
                                             if (var110 != 0) {
                                                var109 += 10.0F;
                                             }

                                             BlockPos var84 = var43;
                                             int var85 = Math.abs(var51.getX() - var84.getX());
                                             int var86 = Math.abs(var51.getZ() - var84.getZ());
                                             int var87 = var51.getY() == var84.getY() && var85 + var86 == 1 ? 1 : 0;
                                             if (var87 != 0) {
                                                var109 += 12.0F;
                                             } else if (var51.getY() < var84.getY()) {
                                                var109 -= 12.0F * (var84.getY() - var51.getY());
                                             }

                                             if (var63 != 0) {
                                                int var88 = var9 != null && var9.preferMaximumDamage ? 1 : 0;
                                                if (betterDirectCandidate(
                                                   new RecoveredEoClass(var51, var56, true, List.of(), var68, var97), var109, var15, var20, var88 != 0, 0.01F
                                                )) {
                                                   var20 = var109;
                                                   var15 = new RecoveredEoClass(var51, var56, true, List.of(), var68, var97);
                                                }
                                             } else {
                                                var80 += 8.0F;
                                                int var111 = var9 != null && var9.preferMaximumDamage ? 1 : 0;
                                                int var89 = var14 != null && var9 != null && var14.base().equals(var9.stickyBase) ? 1 : 0;
                                                int var90;
                                                if (var111 == 0) {
                                                   var90 = var14 != null && !(var109 > var19) ? 0 : 1;
                                                } else if (var14 == null) {
                                                   var90 = 1;
                                                } else if (var110 != var89) {
                                                   var90 = var110 != 0
                                                      ? (var68 + 0.75F >= var14.enemyDamage() ? 1 : 0)
                                                      : (var68 > var14.enemyDamage() + 0.75F ? 1 : 0);
                                                } else {
                                                   var90 = var68 > var14.enemyDamage() + 0.01F
                                                         || Math.abs(var68 - var14.enemyDamage()) <= 0.01F && var109 > var19
                                                      ? 1
                                                      : 0;
                                                }

                                                if (var90 != 0) {
                                                   var19 = var109;
                                                   var14 = new RecoveredEoClass(var51, var56, false, List.of(), var68, var97);
                                                }
                                             }

                                             if (var80 > var16) {
                                                var16 = var80;
                                                var11 = new RecoveredEoClass(var51, var56, var63 != 0, List.of(), var68, var97);
                                             }
                                          } else {
                                             float var107 = digCost(var36, var9);
                                             var80 -= var107 * 0.1F;
                                             var80 -= 3.0F * (var36.size() - 1);
                                             if (var9.currentBlock != null && var36.contains(var9.currentBlock)) {
                                                var80 += 8.0F;
                                             }

                                             RecoveredEoClass var82 = new RecoveredEoClass(
                                                var51,
                                                var56,
                                                var63 != 0,
                                                orderedChain(var37, var92 != 0 ? var60 : null, var62 != 0 ? var51 : null),
                                                var68,
                                                var97
                                             );
                                             if (belongsToActiveCycle(var9, var82) && (var13 == null || var82.enemyDamage() > var13.enemyDamage())) {
                                                var13 = var82;
                                             }

                                             if (var107 < var18 - 0.25F || Math.abs(var107 - var18) <= 0.25F && var80 > var17) {
                                                var18 = var107;
                                                var17 = var80;
                                                var12 = var82;
                                             }
                                          }
                                       }
                                    } else {
                                       String var101 = "убьётМеня";
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         var11 = selectPlacementPlan(var9, var13, var14, var19, var15, var20, var12);
         field354 = false;
         return var11;
      } else {
         return null;
      }
   }

   private static float exposure(Vec3 var0, AABB var1) {
      return exposure(var0, var1, (AABB)null, List.of());
   }

   private static boolean protectedColumn(BlockPos var0) {
      BlockPos var1 = Minecraft.getInstance().player.blockPosition();
      if (var0.getX() == var1.getX() && var0.getZ() == var1.getZ()) {
         int var2 = var0.getY() - var1.getY();
         return var2 >= -1 && var2 <= 1;
      } else {
         return false;
      }
   }

   private static double jitter() {
      return RecoveredEtClass.random(-0.03F, 0.03F);
   }

   public static boolean belongsToActiveCycle(RecoveredEhClass var0, RecoveredEoClass var1) {
      return var0 != null
         && (var0.currentBlock != null || var0.preferReadyPlacement)
         && var0.stickyBase != null
         && var1 != null
         && var0.stickyBase.equals(var1.base());
   }

   public static BlockPos standingBlock(LivingEntity var0) {
      if (var0 == null) {
         return BlockPos.ZERO;
      }

      BlockPos var1 = BlockPos.containing(var0.getX(), var0.getY() - 0.2, var0.getZ());
      if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getBlockState(var1).isAir()) {
         var1 = var1.below();
      }

      return var1;
   }

   private static double sampleJitter() {
      return RecoveredEtClass.random(-0.04F, 0.04F);
   }

   private static float armor(LivingEntity var0, float var1) {
      float var2 = var0.getArmorValue();
      if (var2 <= 0.0F) {
         return var1;
      }

      float var3 = (float)var0.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
      float var4 = 2.0F + var3 / 4.0F;
      float var5 = Mth.clamp(var2 - var1 / var4, var2 * 0.2F, 20.0F);
      return var1 * (1.0F - var5 / 25.0F);
   }

   private static double exitAxis(double var0, double var2, double var4, double var6) {
      if (var2 > 1.0E-8) {
         double var8 = var6 / var2;
         if (var8 >= 0.0 && var8 < var0) {
            return var8;
         }
      } else if (var2 < -1.0E-8) {
         double var13 = var4 / var2;
         if (var13 >= 0.0 && var13 < var0) {
            return var13;
         }
      }

      return var0;
   }

   private static boolean clearRay(Vec3 var0, Vec3 var1, AABB var2, List var3) {
      if (var2 != null && var2.clip(var0, var1).isPresent()) {
         return false;
      }

      Vec3 var4 = var0;

      for (int var5 = 0; var5 <= var3.size(); var5++) {
         BlockPos var6 = RecoveredEuClass.INSTANCE.rayBlock(var4, var1, field350);
         if (var6 == null) {
            return true;
         }

         if (!var3.contains(var6)) {
            return false;
         }

         Vec3 var7 = afterVoxel(var4, var1, var6);
         if (var7 == null) {
            return true;
         }

         var4 = var7;
      }

      return false;
   }

   public static Vec3 breakAim(Entity var0, Vec3 var1, float var2) {
      if (var0 instanceof EndCrystal) {
         return RecoveredEvClass.crystalAim(var1, var0.position());
      }

      Vec3 var3 = var0.position().add(jitter(), 0.5 + jitter(), jitter());
      if (RecoveredEtClass.visible(var3)) {
         return var3;
      }

      AABB var4 = var0.getBoundingBox();
      double var5 = var2 * var2;
      Vec3 var7 = null;
      double var8 = Double.MAX_VALUE;

      for (double var13 : field345) {
         double var15 = Mth.lerp(var13 + sampleJitter(), var4.minX, var4.maxX);

         for (double var20 : field345) {
            double var22 = Mth.lerp(var20 + sampleJitter(), var4.minY, var4.maxY);

            for (double var27 : field345) {
               Vec3 var29 = new Vec3(var15, var22, Mth.lerp(var27 + sampleJitter(), var4.minZ, var4.maxZ));
               if (!(var1.distanceToSqr(var29) > var5)) {
                  double var30 = var29.distanceToSqr(var3);
                  if (!(var30 >= var8) && RecoveredEtClass.visible(var29)) {
                     var8 = var30;
                     var7 = var29;
                  }
               }
            }
         }
      }

      return var7 == null ? var3 : var7;
   }

   public static boolean isPlaceable(BlockPos var0, Vec3 var1, float var2) {
      BlockState var3 = Minecraft.getInstance().level.getBlockState(var0);
      if (!var3.canBeReplaced()) {
         return false;
      } else {
         return obsidianObstructed(var0) ? false : placementFace(var0, var1, var2) != null;
      }
   }

   public static float cachedExposure(Vec3 var0, AABB var1, Entity var2) {
      if (!field354) {
         return exposure(var0, var1);
      }

      RecoveredEiClass var3 = new RecoveredEiClass(var2.getId(), (long)Math.floor(var0.x / 1.0), (long)Math.floor(var0.y / 1.0), (long)Math.floor(var0.z / 1.0));
      Float var4 = field353.get(var3);
      if (var4 != null) {
         return var4;
      }

      float var5 = exposure(var0, var1);
      field353.put(var3, var5);
      return var5;
   }

   public static boolean occupiedExceptItems(BlockPos var0) {
      AABB var1 = new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1.0, var0.getY() + 2.0, var0.getZ() + 1.0);
      return !Minecraft.getInstance().level.getEntitiesOfClass(Entity.class, var1, var0x -> !(var0x instanceof ItemEntity) && blockingEntity(var0x)).isEmpty();
   }

   public static Vec3 blast(BlockPos var0) {
      return new Vec3(var0.getX() + 0.5, var0.getY() + 1.0, var0.getZ() + 0.5);
   }

   public static float damage(Vec3 var0, LivingEntity var1) {
      return var1 == null ? 0.0F : damage(var0, var1, var1.getBoundingBox());
   }

   public static double distanceSquared(Vec3 var0, BlockPos var1) {
      return distanceSquared(var0, new AABB(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1.0, var1.getY() + 1.0, var1.getZ() + 1.0));
   }

   public static RecoveredEnClass placementFace(BlockPos var0, Vec3 var1, float var2) {
      return placementFace(var0, var1, var2, (List)null);
   }

   public static Vec3 jitterFace(Vec3 var0, Direction var1) {
      Axis var2 = var1.getAxis();
      return new Vec3(var2 == Axis.X ? var0.x : var0.x + jitter(), var2 == Axis.Y ? var0.y : var0.y + jitter(), var2 == Axis.Z ? var0.z : var0.z + jitter());
   }

   public static List<BlockPos> orderedChain(List<BlockPos> var0, BlockPos var1, BlockPos var2) {
      if (var0.isEmpty() && var1 == null && var2 == null) {
         return List.of();
      }

      ArrayList var3 = new ArrayList(var0.size() + 2);
      var3.addAll(var0);
      if (var1 != null) {
         var3.add(var1);
      }

      if (var2 != null) {
         var3.add(var2);
      }

      return var3;
   }

   public static boolean breakable(BlockState var0) {
      if (var0.isAir()) {
         return false;
      } else {
         return var0.getBlock() instanceof LiquidBlock ? false : var0.getBlock().defaultDestroyTime() >= 0.0F;
      }
   }

   public static RecoveredDyClass bestBreak(List<? extends LivingEntity> var0, Vec3 var1, float var2, float var3, float var4, float var5, List var6) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
         RecoveredDyClass var7 = null;
         float var8 = -Float.MAX_VALUE;

         for (Entity var10 : Minecraft.getInstance().level.entitiesForRendering()) {
            if (var10 instanceof EndCrystal var11 && var11.isAlive() && !var11.isRemoved()) {
               double var12 = distanceSquared(var1, RecoveredEvClass.crystalBounds(var11.position()));
               if (var12 > var2 * var2) {
                  String var19 = "реач";
               } else {
                  Vec3 var14 = var11.position();
                  float var15 = 0.0F;

                  for (LivingEntity var17 : var0) {
                     var15 = Math.max(var15, damage(var14, var17));
                  }

                  if (var15 < var4) {
                     String var20 = "малоУрона";
                  } else {
                     float var24 = damage(var14, Minecraft.getInstance().player);
                     if (RecoveredEfClass.rejected(var24, 0.0F, var15, var3, var5)) {
                        String var22 = "убьётМеня";
                     } else {
                        float var26 = friendDamage(var14, var6);
                        if (RecoveredEfClass.rejected(var24, var26, var15, var3, var5)) {
                           String var27 = "заденетДруга";
                        } else {
                           float var27 = (var5 - var24) * 25.0F + var15 - var26 * 2.0F;
                           if (var27 > var8) {
                              var8 = var27;
                              var7 = new RecoveredDyClass(var11, var15, var24);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var7;
      } else {
         return null;
      }
   }

   public static float entityExposure(Vec3 var0, Entity var1) {
      return cachedExposure(var0, var1.getBoundingBox(), var1);
   }

   public static boolean retryOnNextTick(int var0) {
      return var0 >= 1;
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2, float var3, double var4) {
      if (var1 == null || var2 == null || Minecraft.getInstance().level == null) {
         return 0.0F;
      }

      if (var1.isDeadOrDying()) {
         return 0.0F;
      }

      Vec3 var6 = feet(var2);
      double var7 = var6.distanceTo(var0);
      if (var7 > var4) {
         return 0.0F;
      }

      double var9 = var3 >= 0.0F ? var3 : cachedExposure(var0, var2, var1);
      double var11 = (1.0 - var7 / var4) * var9;
      float var13 = (float)((var11 * var11 + var11) / 2.0 * 7.0 * var4 + 1.0);
      var13 = armor(var1, var13);
      var13 = enchantments(var1, var13);
      var13 = resistance(var1, var13);
      return Math.max(0.0F, var13);
   }

   public static BlockPos standingBlock(Vec3 var0) {
      BlockPos var1 = BlockPos.containing(var0.x, var0.y - 0.2, var0.z);
      if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getBlockState(var1).isAir()) {
         var1 = var1.below();
      }

      return var1;
   }

   public static float crystalSupportRange(boolean var0, float var1, float var2) {
      return var0 ? Math.max(var1, var2) : var1;
   }

   public static boolean sameTargetPosition(int var0, BlockPos var1, int var2, BlockPos var3) {
      return var1 != null && var3 != null && var0 == var2 && var1.equals(var3);
   }

   public static boolean onlyDroppedItemsAt(BlockPos var0) {
      if (var0 != null && Minecraft.getInstance().level != null) {
         AABB var1 = new AABB(var0);
         int var2 = !Minecraft.getInstance().level.getEntitiesOfClass(ItemEntity.class, var1, Entity::isAlive).isEmpty() ? 1 : 0;
         return var2 != 0 && !occupiedExceptItemsAt(var0);
      } else {
         return false;
      }
   }

   public static float crystalSupportRange(BlockState var0, float var1, float var2) {
      return crystalSupportRange(var0 != null && var0.is(Blocks.BEDROCK), var1, var2);
   }

   public static double blastDistanceSquared(Vec3 var0, Vec3 var1) {
      return distanceSquared(var0, new AABB(var1.x - 1.0, var1.y, var1.z - 1.0, var1.x + 1.0, var1.y + 2.0, var1.z + 1.0));
   }

   public static List<BlockPos> placementBases(Vec3 var0, float var1, float var2) {
      ArrayList<BlockPos> var3 = new ArrayList<>();
      double var4 = (double)var1 * var1;
      double var6 = (double)var2 * var2;
      BlockPos var8 = BlockPos.containing(var0.x - var1 - 1.0, var0.y - var1 - 1.0, var0.z - var1 - 1.0);
      BlockPos var9 = BlockPos.containing(var0.x + var1, var0.y + var1, var0.z + var1);

      for (BlockPos var11 : BlockPos.betweenClosed(var8, var9)) {
         if (distanceSquared(var0, var11) <= var4 && blastDistanceSquared(var0, blast(var11)) <= var6) {
            var3.add(var11.immutable());
         }
      }

      var3.sort(Comparator.comparingDouble(var1x -> distanceSquared(var0, var1x)));
      return var3;
   }

   public static AABB crystalColumn(BlockPos var0) {
      return new AABB(var0.getX(), var0.getY() + 1.0, var0.getZ(), var0.getX() + 1.0, var0.getY() + 3.0, var0.getZ() + 1.0);
   }

   public static float sampleExposure(Vec3 var0, AABB var1) {
      return exposure(var0, var1);
   }

   private static Vec3 closestFacePoint(BlockState var0, BlockPos var1, Direction var2, Vec3 var3) {
      VoxelShape var4 = var0.getCollisionShape(Minecraft.getInstance().level, var1);
      AABB var5 = var4.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : var4.bounds();
      double var6 = 0.001;
      double var8 = var1.getX() + var5.minX;
      double var10 = var1.getY() + var5.minY;
      double var12 = var1.getZ() + var5.minZ;
      double var14 = var1.getX() + var5.maxX;
      double var16 = var1.getY() + var5.maxY;
      double var18 = var1.getZ() + var5.maxZ;
      double var20 = Mth.clamp(var3.x, var8 + var6, var14 - var6);
      double var22 = Mth.clamp(var3.y, var10 + var6, var16 - var6);
      double var24 = Mth.clamp(var3.z, var12 + var6, var18 - var6);
      switch (var2) {
         case UP:
            var22 = var16;
            break;
         case DOWN:
            var22 = var10;
            break;
         case NORTH:
            var24 = var12;
            break;
         case SOUTH:
            var24 = var18;
            break;
         case WEST:
            var20 = var8;
            break;
         case EAST:
            var20 = var14;
      }

      return new Vec3(var20, var22, var24);
   }

   private static float enchantments(LivingEntity var0, float var1) {
      return var1 * (1.0F - protection(var0) / 25.0F);
   }

   private static void findDigChain(
      Vec3 var0, AABB var1, AABB var2, List<BlockPos> var3, List<BlockPos> var4, Vec3 var5, double var6, RecoveredEhClass var8, int var9
   ) {
      if (var9 > 0) {
         ArrayList var10 = null;
         float var11 = Float.MAX_VALUE;

         for (int var12 = 0; var12 < 9; var12++) {
            Vec3 var13 = digSample(var1, var12);
            if (var2 == null || !var2.clip(var13, var0).isPresent()) {
               ArrayList var14 = new ArrayList(3);
               byte var15 = 0;

               for (int var16 = 0; var16 < 3; var16++) {
                  BlockPos var17 = RecoveredEuClass.INSTANCE.rayBlock(var13, var0, field350);
                  if (var17 == null) {
                     break;
                  }

                  if (!var3.contains(var17) && !var4.contains(var17) && !var14.contains(var17)) {
                     if (!mayDig(var17, RecoveredEuClass.INSTANCE.getBlockState(var17), var5, var6, var8)) {
                        var15 = 1;
                        break;
                     }

                     var14.add(var17.immutable());
                     if (var14.size() > var9) {
                        var15 = 1;
                        break;
                     }
                  }

                  Vec3 var18 = afterVoxel(var13, var0, var17);
                  if (var18 == null) {
                     break;
                  }

                  var13 = var18;
               }

               if (var15 == 0 && !var14.isEmpty()) {
                  float var22 = digCost(var14, var8);
                  if (Float.isFinite(var22) && var22 < var11) {
                     var11 = var22;
                     var10 = var14;
                  }
               }
            }
         }

         if (var10 != null) {
            var4.addAll(var10);
         }
      }
   }

   private static float planningExposure(Vec3 var0, AABB var1, AABB var2, List var3, RecoveredEhClass var4) {
      if (var4 != null && var4.fastExposure) {
         int var5 = 0;

         for (int var6 = 0; var6 < 9; var6++) {
            if (clearRay(digSample(var1, var6), var0, var2, var3)) {
               var5++;
            }
         }

         return var5 / 9.0F;
      } else {
         return exposure(var0, var1, var2, var3);
      }
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2, float var3) {
      return damage(var0, var1, var2, var3, 12.0);
   }

   public static boolean occupied(BlockPos var0) {
      AABB var1 = new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1.0, var0.getY() + 2.0, var0.getZ() + 1.0);
      return !Minecraft.getInstance().level.getEntitiesOfClass(Entity.class, var1, RecoveredEdClass::blockingEntity).isEmpty();
   }

   public static boolean freeCell(BlockPos var0) {
      return Minecraft.getInstance().level.getBlockState(var0).isAir() && !occupied(var0);
   }

   private static int protection(LivingEntity var0) {
      int var1 = Minecraft.getInstance().player == null ? Integer.MIN_VALUE : Minecraft.getInstance().player.tickCount;
      if (var1 != field352) {
         field351.clear();
         field352 = var1;
      }

      int var2 = field351.get(var0.getId());
      if (var2 != -1) {
         return var2;
      }

      int var3 = 0;

      for (EquipmentSlot var7 : field349) {
         ItemStack var8 = var0.getItemBySlot(var7);
         if (!var8.isEmpty()) {
            var3 += RecoveredEtClass.enchantment(var8, Enchantments.PROTECTION);
            var3 += RecoveredEtClass.enchantment(var8, Enchantments.BLAST_PROTECTION) * 2;
         }
      }

      var3 = Mth.clamp(var3, 0, 20);
      field351.put(var0.getId(), var3);
      return var3;
   }

   public static float friendDamage(Vec3 var0, List<? extends LivingEntity> var1) {
      if (var1 != null && !var1.isEmpty()) {
         float var2 = 0.0F;

         for (LivingEntity var4 : var1) {
            if (var4 != null && var4 != Minecraft.getInstance().player) {
               var2 = Math.max(var2, damage(var0, var4, var4.getBoundingBox()));
            }
         }

         return var2;
      } else {
         return 0.0F;
      }
   }

   public static boolean footBaseRelevantToMovingTarget(BlockPos var0, BlockPos var1) {
      return var0 != null && var1 != null
         ? Math.abs(var0.getY() - var1.getY()) <= 1 && Math.abs(var0.getX() - var1.getX()) <= 1 && Math.abs(var0.getZ() - var1.getZ()) <= 1
         : false;
   }

   private static Vec3 digSample(AABB var0, int var1) {
      if (var1 >= 8) {
         return var0.getCenter();
      }

      double var2 = (var0.maxX - var0.minX) * 0.15;
      double var4 = (var0.maxY - var0.minY) * 0.05;
      double var6 = (var0.maxZ - var0.minZ) * 0.15;
      return new Vec3(
         (var1 & 1) == 0 ? var0.minX + var2 : var0.maxX - var2,
         (var1 & 2) == 0 ? var0.minY + var4 : var0.maxY - var4,
         (var1 & 4) == 0 ? var0.minZ + var6 : var0.maxZ - var6
      );
   }

   public static boolean mineable(BlockState var0) {
      if (var0.is(BlockTags.LEAVES)) {
         return false;
      } else {
         return var0.is(Blocks.COBWEB) && AutoWebTrapModule.INSTANCE.isEnabled() ? false : breakable(var0) && !var0.is(Blocks.SWEET_BERRY_BUSH);
      }
   }

   public static boolean isSupport(BlockState var0) {
      return var0.is(Blocks.OBSIDIAN) || var0.is(Blocks.BEDROCK);
   }

   public static float coverAdvantage(Vec3 var0, AABB var1, AABB var2) {
      return exposure(var0, var2) - exposure(var0, var1);
   }

   private static int[] candidateOffsets() {
      byte var0 = 7;
      byte var1 = 6;
      long[] var2 = new long[var0 * var0 * var1];
      int var3 = 0;

      for (int var4 = -3; var4 <= 3; var4++) {
         for (int var5 = -3; var5 <= 3; var5++) {
            for (int var6 = 1; var6 >= -4; var6--) {
               int var7 = (var4 * var4 + var5 * var5) * 64 + Math.abs(var6 + 1) * 8 + (1 - var6);
               int var8 = var4 + 8 << 16 | var6 + 8 << 8 | var5 + 8;
               var2[var3++] = (long)var7 << 32 | var8;
            }
         }
      }

      Arrays.sort(var2);
      int[] var12 = new int[var2.length * 3];

      for (int var13 = 0; var13 < var2.length; var13++) {
         int var14 = (int)(var2[var13] & 4294967295L);
         var12[var13 * 3] = (var14 >> 16 & 0xFF) - 8;
         var12[var13 * 3 + 1] = (var14 >> 8 & 0xFF) - 8;
         var12[var13 * 3 + 2] = (var14 & 0xFF) - 8;
      }

      return var12;
   }

   private static float resistance(LivingEntity var0, float var1) {
      MobEffectInstance var2 = var0.getEffect(MobEffects.RESISTANCE);
      if (var2 == null) {
         return var1;
      }

      float var3 = Mth.clamp((var2.getAmplifier() + 1) * 0.2F, 0.0F, 1.0F);
      return var1 * (1.0F - var3);
   }

   private static float digCost(List var0, RecoveredEhClass var1) {
      float var2 = 0.0F;

      for (int var3 = 0; var3 < var0.size(); var3++) {
         BlockPos var4 = (BlockPos)var0.get(var3);
         float var5 = digTicks(var4);
         if (var1 != null && var4.equals(var1.currentBlock)) {
            var5 *= 1.0F - Mth.clamp(var1.progress, 0.0F, 1.0F);
         }

         var2 += var5;
      }

      return var2;
   }

   private static Vec3 afterVoxel(Vec3 var0, Vec3 var1, BlockPos var2) {
      Vec3 var3 = var1.subtract(var0);
      double var4 = Double.POSITIVE_INFINITY;
      var4 = exitAxis(var4, var3.x, var2.getX() - var0.x, var2.getX() + 1.0 - var0.x);
      var4 = exitAxis(var4, var3.y, var2.getY() - var0.y, var2.getY() + 1.0 - var0.y);
      var4 = exitAxis(var4, var3.z, var2.getZ() - var0.z, var2.getZ() + 1.0 - var0.z);
      if (!Double.isFinite(var4)) {
         return null;
      }

      double var6 = var4 + 1.0E-4;
      return var6 >= 1.0 ? null : var0.add(var3.scale(var6));
   }

   public static float damageWithDig(Vec3 var0, LivingEntity var1, AABB var2, List<BlockPos> var3) {
      if (var1 != null && var2 != null) {
         return var3 != null && !var3.isEmpty() ? damage(var0, var1, var2, exposure(var0, var2, null, var3)) : damage(var0, var1, var2);
      } else {
         return 0.0F;
      }
   }

   public static float damageWithVirtualSupport(Vec3 var0, LivingEntity var1, AABB var2, BlockPos var3, List<BlockPos> var4) {
      if (var1 != null && var2 != null && var3 != null) {
         List<? extends Object> var5 = var4 == null ? List.of() : var4;
         AABB var6 = new AABB(var3).deflate(1.0E-4);
         return damage(var0, var1, var2, exposure(var0, var2, var6, var5));
      } else {
         return 0.0F;
      }
   }

   public static RecoveredEnClass placementFace(BlockPos var0, Vec3 var1, float var2, List var3) {
      RecoveredEnClass var4 = null;
      double var5 = Double.MAX_VALUE;

      for (Direction var10 : Direction.values()) {
         BlockPos var11 = var0.relative(var10.getOpposite());
         if (var3 == null || !var3.contains(var11)) {
            BlockState var12 = Minecraft.getInstance().level.getBlockState(var11);
            if (!var12.canBeReplaced() && var12.isFaceSturdy(Minecraft.getInstance().level, var11, var10)) {
               Vec3 var13 = closestFacePoint(var12, var11, var10, var1);
               Vec3 var14 = new Vec3(var10.getStepX(), var10.getStepY(), var10.getStepZ());
               if (var1.subtract(var13).dot(var14) > 0.0) {
                  double var15 = var1.distanceToSqr(var13);
                  if (!(var15 > var2 * var2) && var15 < var5) {
                     var5 = var15;
                     var4 = new RecoveredEnClass(var11, var10, var13);
                  }
               }
            }
         }
      }

      if (var4 == null) {
         BlockPos var20 = var0.below();
         if (var3 == null || !var3.contains(var20)) {
            BlockState var21 = Minecraft.getInstance().level.getBlockState(var20);
            if (!var21.canBeReplaced() && var21.isFaceSturdy(Minecraft.getInstance().level, var20, Direction.UP)) {
               Vec3 var22 = closestFacePoint(var21, var20, Direction.UP, var1);
               if (var1.distanceToSqr(var22) <= var2 * var2) {
                  var4 = new RecoveredEnClass(var20, Direction.UP, var22);
               }
            }
         }
      }

      return var4;
   }

   public static boolean mayDig(BlockPos var0, BlockState var1, Vec3 var2, double var3, RecoveredEhClass var5) {
      if (var5 == null || !var5.enabled) {
         return false;
      }

      if (!mineable(var1)) {
         return false;
      }

      if (protectedColumn(var0)) {
         return false;
      }

      if (var5.standBlock != null) {
         int var6 = Math.abs(var0.getX() - var5.standBlock.getX());
         int var7 = Math.abs(var0.getZ() - var5.standBlock.getZ());
         int var8 = var0.getY() - var5.standBlock.getY();
         if (var6 + var7 != 1 || var8 != 0 && var8 != 1) {
            return false;
         }
      } else if (var5.footY != Integer.MIN_VALUE && var0.getY() != var5.footY) {
         return false;
      }

      return var5.blacklist != null && var5.blacklist.contains(var0)
         ? false
         : distanceSquared(var2, var0) <= Math.min(var3, (double)var5.digRange * var5.digRange);
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2) {
      return damage(var0, var1, var2, -1.0F);
   }

   public static String describe(List var0) {
      if (var0.isEmpty()) {
         return "-";
      }

      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         BlockPos var3 = (BlockPos)var0.get(var2);
         if (var2 > 0) {
            var1.append('>');
         }

         var1.append(var3.toShortString()).append('[').append(Math.round(digTicks(var3))).append("t]");
      }

      return var1.toString();
   }

   public static boolean obsidianObstructed(BlockPos var0) {
      return !Minecraft.getInstance().level.isUnobstructed(Blocks.OBSIDIAN.defaultBlockState(), var0, CollisionContext.empty()) && !onlyDroppedItemsAt(var0);
   }

   private RecoveredEdClass() {
   }

   public static float digTicks(BlockPos var0) {
      return RecoveredEmClass.ticks(var0);
   }

   public static BlockPos openedDigBase(BlockPos var0, BlockPos var1, boolean var2) {
      if (var1 == null || !var0.equals(var1) && !var0.equals(var1.above())) {
         return var2 ? var0.below() : var0;
      } else {
         return var1;
      }
   }

   static {
      initialize();
   }
}
