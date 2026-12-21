package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.skycore.client.SkycoreClient;

public final class RecoveredPvClass {
   private BlockPos mining;
   private final Map<BlockPos, RecoveredPvClass.Pending> placements;
   private final RecoveredEcClass timeline = new RecoveredEcClass();
   private final Map<Integer, RecoveredPvClass.Tracked> attacked;
   private final List<RecoveredPvClass.Effect> effects = new ArrayList<>();
   private Object world;
   private long miningAt;

   private static void block(Vec3 var0, double var1, int var3) {
      RecoveredQlClass.addFilledBox(new AABB(var0.x - var1, var0.y - var1, var0.z - var1, var0.x + var1, var0.y + var1, var0.z + var1), var3);
   }

   private static void crystal(Vec3 var0, float var1, int var2, boolean var3) {
      for (int var4 = 0; var4 < 3; var4++) {
         float var5 = 0.4F - var4 * 0.1F;
         Quaternionf var6 = new Quaternionf().rotateY(var1 * 1.8F + var4 * 0.6F).rotateZ(0.785398F).rotateX(0.61548F);
         Vec3[] var7 = new Vec3[8];

         for (int var8 = 0; var8 < 8; var8++) {
            Vector3f var9 = new Vector3f((var8 & 1) == 0 ? -var5 : var5, (var8 & 2) == 0 ? -var5 : var5, (var8 & 4) == 0 ? -var5 : var5).rotate(var6);
            var7[var8] = var0.add(var9.x, var9.y, var9.z);
         }

         int[][] var17 = new int[][]{{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

         for (int[] var12 : var17) {
            if (!var3) {
               int var13 = (int)((var2 >>> 24) * 0.32) << 24 | var2 & 16777215;
               RecoveredQlClass.addSurface(var7[var12[0]], var7[var12[1]], var7[var12[2]], var7[var12[3]], var13);
            }
         }

         if (var3) {
            for (int var19 = 0; var19 < 8; var19++) {
               for (byte var20 = 1; var20 <= 4; var20 = (byte)(var20 * 2)) {
                  int var21 = var19 ^ var20;
                  if (var19 < var21) {
                     Vec3 var22 = var7[var19];
                     Vec3 var23 = var7[var21];
                     int var14 = var2 >>> 24;

                     for (int var15 = 4; var15 >= 1; var15--) {
                        int var16 = (int)(var14 * 0.09 / var15) << 24 | var2 & 16777215;
                        RecoveredQlClass.addBeam(var22, var23, 0.018 + var15 * 0.01, var16);
                     }

                     RecoveredQlClass.addBeam(var22, var23, 0.009, (int)(var14 * 0.65) << 24 | var2 & 16777215);
                     RecoveredQlClass.addScreenSpaceLine(var22, var23, var14 << 24 | 16773631);
                  }
               }
            }
         }
      }
   }

   public void clear() {
      this.effects.clear();
      this.attacked.clear();
      this.placements.clear();
      this.timeline.reset();
      this.mining = null;
      this.world = null;
   }

   public void place(BlockPos var1, boolean var2) {
      this.placements.putIfAbsent(var1.immutable(), new RecoveredPvClass.Pending(var2, System.currentTimeMillis()));
   }

   public void render() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null) {
         this.clear();
      } else {
         if (this.world != null && this.world != var1.level) {
            this.clear();
         }

         this.world = var1.level;
         long var2 = System.currentTimeMillis();
         this.placements
            .entrySet()
            .removeIf(
               var4 -> {
                  BlockPos var5x = var4.getKey();
                  RecoveredPvClass.Pending var6x = var4.getValue();
                  int var7 = var6x.crystal
                     ? (!var1.level.getEntitiesOfClass(EndCrystal.class, new AABB(var5x), var0 -> var0.isAlive()).isEmpty() ? 1 : 0)
                     : (var1.level.getBlockState(var5x).is(Blocks.OBSIDIAN) ? 1 : 0);
                  if (var7 != 0) {
                     this.add(Vec3.atCenterOf(var5x), var6x.crystal ? 0 : 1);
                  }

                  return var7 != 0 || var2 - var6x.at > 1500L;
               }
            );
         this.attacked.entrySet().removeIf(var4 -> {
            RecoveredPvClass.Tracked var5x = var4.getValue();
            if (var1.level.getEntity(var4.getKey()) == null) {
               if (this.effects.size() < 32) {
                  this.effects.add(new RecoveredPvClass.Effect(var5x.pos, 0, 0, this.timeline.explosionStart(var2), true));
               }

               return true;
            } else {
               return var2 - var5x.at > 2000L;
            }
         });
         this.effects.removeIf(var2xx -> var2 - var2xx.at >= 650L);
         RecoveredQlClass.beginFrame();

         for (RecoveredPvClass.Effect var5 : this.effects) {
            long var6 = var2 - var5.at;
            if (var6 >= 0L) {
               double var8 = var6 / 650.0;
               double var10 = var5.explosion ? RecoveredEcClass.rise(var6) : (var5.level + 1) * RecoveredEcClass.rise(var6) / 3.0;
               Vec3 var12 = var5.pos.add(0.0, var10, 0.0);
               int var13 = var5.kind == 0 ? SkycoreClient.themes().accent() & 16777215 : (var5.kind == 1 ? 2981375 : 16725815);
               int var14 = (int)(220.0 * (1.0 - Math.pow(var8, 3.0)));
               int var15 = var14 << 24 | var13;
               if (var5.kind == 0) {
                  crystal(var12, (float)var6 / 1000.0F, var15, false);
               } else {
                  double var16 = 0.42 * Math.min(1.0, 0.3 + var8 * 6.0);
                  block(var12, var16, var15);
               }
            }
         }

         RecoveredQlClass.endCrystalFrame();
         RecoveredQlClass.beginFrame();

         for (RecoveredPvClass.Effect var21 : this.effects) {
            long var22 = var2 - var21.at;
            if (var22 >= 0L && var21.kind == 0) {
               double var23 = var22 / 650.0;
               double var24 = var21.explosion ? RecoveredEcClass.rise(var22) : (var21.level + 1) * RecoveredEcClass.rise(var22) / 3.0;
               int var25 = (int)(255.0 * (1.0 - Math.pow(var23, 3.0)));
               crystal(var21.pos.add(0.0, var24, 0.0), (float)var22 / 1000.0F, var25 << 24 | SkycoreClient.themes().accent() & 16777215, true);
            }
         }

         RecoveredQlClass.endCrystalGlowFrame();
      }
   }

   public RecoveredPvClass() {
      this.attacked = new HashMap<>();
      this.placements = new HashMap<>();
   }

   public void attack(EndCrystal var1) {
      this.attacked.putIfAbsent(var1.getId(), new RecoveredPvClass.Tracked(var1.position(), System.currentTimeMillis()));
   }

   private void add(Vec3 var1, int var2) {
      long var3 = System.currentTimeMillis();
      int var5 = this.timeline.placementLevel(var2, var3);
      this.effects.removeIf(var2xx -> !var2xx.explosion && var2xx.kind == var2 && var2xx.level == var5);
      this.effects.add(new RecoveredPvClass.Effect(var1, var2, var5, var3, false));
   }

   public void mine(BlockPos var1) {
      long var2 = System.currentTimeMillis();
      if (!var1.equals(this.mining) || var2 - this.miningAt >= 220L) {
         this.add(Vec3.atCenterOf(var1), 2);
         this.mining = var1.immutable();
         this.miningAt = var2;
      }
   }

   public record Effect(Vec3 pos, int kind, int level, long at, boolean explosion) {
      public Effect {
      }
   }

   public record Pending(boolean crystal, long at) {
      public Pending {
      }
   }

   public record Tracked(Vec3 pos, long at) {
      public Tracked {
      }
   }
}
