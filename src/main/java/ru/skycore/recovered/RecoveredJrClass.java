package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredJrClass {
   private LocalPlayer lastPlayer;
   public static final RecoveredJrClass INSTANCE = new RecoveredJrClass();
   private static final int MAX_MISSING_TICKS = 140;
   private final Map<UUID, RecoveredJrClass.Flight> flights = new LinkedHashMap<>();
   private static final double AIR_DRAG = 0.99;
   private static final double GRAVITY = 0.03;
   private List<RecoveredJrClass.Forecast> cached;
   private ClientLevel world;
   private static final double WATER_DRAG = 0.8;
   private static final int MAX_SIM_TICKS = 300;
   private int updatedTick = Integer.MIN_VALUE;
   private static final int MAX_FLIGHTS = 48;

   public void update(Minecraft var1) {
      if (var1 != null && var1.level != null && var1.player != null) {
         if (this.world != var1.level || this.lastPlayer != var1.player || var1.player.tickCount < this.updatedTick) {
            this.clear();
            this.world = var1.level;
            this.lastPlayer = var1.player;
         }

         int var2 = var1.player.tickCount;
         if (this.updatedTick != var2) {
            this.updatedTick = var2;

            for (Entity var4 : var1.level.entitiesForRendering()) {
               if (var4 instanceof ThrownEnderpearl var5 && var5.isAlive()) {
                  RecoveredJrClass.Flight var6 = this.flights.get(var5.getUUID());
                  if (var6 == null) {
                     if (this.flights.size() >= 48) {
                        Iterator<UUID> var7 = this.flights.keySet().iterator();
                        if (var7.hasNext()) {
                           this.flights.remove(var7.next());
                        }
                     }

                     this.flights.put(var5.getUUID(), new RecoveredJrClass.Flight(var5, var2));
                  } else {
                     var6.observe(var5, var2);
                  }
               }
            }

            ArrayList var11 = new ArrayList(this.flights.size());
            Iterator<RecoveredJrClass.Flight> var12 = this.flights.values().iterator();

            while (var12.hasNext()) {
               RecoveredJrClass.Flight var13 = var12.next();
               int var14 = Math.max(0, var2 - var13.lastSeenTick);
               int var15 = var14 > 0 ? 1 : 0;
               if (var15 != 0 && (var14 > 140 || var13.lastEntity != null && var13.lastEntity.getRemovalReason() == RemovalReason.KILLED)) {
                  var12.remove();
               } else {
                  if (var15 != 0) {
                     byte var8 = 0;

                     for (int var9 = var13.projectedTick; var9 < var2 && var9 - var13.projectedTick < 300; var9++) {
                        RecoveredJrClass.Step var10 = move(var1.level, var1.player, var13.pos, var13.motion, var13.inWater, var13.noGravity);
                        var13.unknownBehind = var13.unknownBehind | var10.uncertain;
                        if (var10.collided || var10.belowWorld) {
                           var8 = 1;
                           break;
                        }

                        var13.pos = var10.position;
                        var13.motion = var10.motion;
                        var13.inWater = var10.water;
                     }

                     var13.projectedTick = var2;
                     var13.lastEntity = null;
                     if (var8 != 0) {
                        var12.remove();
                        continue;
                     }
                  }

                  RecoveredJrClass.Forecast var16 = this.predict(var1.level, var1.player, var13, var15 != 0);
                  if (var15 != 0 && (var16.remainingTicks <= 0 || var13.pos.y < var1.level.getMinY() - 5)) {
                     var12.remove();
                  } else {
                     var13.forecast = var16;
                     var11.add(var16);
                  }
               }
            }

            this.cached = List.copyOf(var11);
         }
      } else {
         this.clear();
      }
   }

   public RecoveredJrClass.Forecast forecast(UUID var1) {
      if (var1 == null) {
         return null;
      }

      RecoveredJrClass.Flight var2 = this.flights.get(var1);
      return var2 == null ? null : var2.forecast;
   }

   private static boolean loadedSegment(ClientLevel var0, Vec3 var1, Vec3 var2) {
      if (Double.isFinite(var1.x) && Double.isFinite(var1.z) && Double.isFinite(var2.x) && Double.isFinite(var2.z)) {
         int var3 = BlockPos.containing(var1).getX() >> 4;
         int var4 = BlockPos.containing(var1).getZ() >> 4;
         int var5 = BlockPos.containing(var2).getX() >> 4;
         int var6 = BlockPos.containing(var2).getZ() >> 4;
         double var7 = var2.x - var1.x;
         double var9 = var2.z - var1.z;
         int var11 = Double.compare(var7, 0.0);
         int var12 = Double.compare(var9, 0.0);
         double var13 = var11 == 0 ? Double.POSITIVE_INFINITY : ((var11 > 0 ? (var3 + 1) * 16.0 : var3 * 16.0) - var1.x) / var7;
         double var15 = var12 == 0 ? Double.POSITIVE_INFINITY : ((var12 > 0 ? (var4 + 1) * 16.0 : var4 * 16.0) - var1.z) / var9;
         double var17 = var11 == 0 ? Double.POSITIVE_INFINITY : 16.0 / Math.abs(var7);
         double var19 = var12 == 0 ? Double.POSITIVE_INFINITY : 16.0 / Math.abs(var9);

         for (int var21 = 0; var21 < 256; var21++) {
            if (!var0.hasChunk(var3, var4)) {
               return false;
            }

            if (var3 == var5 && var4 == var6) {
               return true;
            }

            if (var3 == var5) {
               var4 += var12;
               var15 += var19;
            } else if (var4 == var6) {
               var3 += var11;
               var13 += var17;
            } else if (var13 < var15) {
               var3 += var11;
               var13 += var17;
            } else if (var15 < var13) {
               var4 += var12;
               var15 += var19;
            } else {
               if (!var0.hasChunk(var3 + var11, var4) || !var0.hasChunk(var3, var4 + var12)) {
                  return false;
               }

               var3 += var11;
               var4 += var12;
               var13 += var17;
               var15 += var19;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private RecoveredJrClass() {
      this.cached = List.of();
   }

   private static boolean loaded(ClientLevel var0, Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1);
      return var0.hasChunk(var2.getX() >> 4, var2.getZ() >> 4);
   }

   public void clear() {
      this.flights.clear();
      this.cached = List.of();
      this.world = null;
      this.lastPlayer = null;
      this.updatedTick = Integer.MIN_VALUE;
   }

   public List<RecoveredJrClass.Forecast> forecasts() {
      return this.cached;
   }

   private static RecoveredJrClass.Step move(ClientLevel var0, Entity var1, Vec3 var2, Vec3 var3, boolean var4, boolean var5) {
      Vec3 var6 = var2.add(var3);
      boolean var7 = loadedSegment(var0, var2, var6);
      if (var7) {
         BlockHitResult var8 = var0.clip(new ClipContext(var2, var6, Block.COLLIDER, Fluid.NONE, var1));
         if (var8.getType() == Type.BLOCK) {
            return new RecoveredJrClass.Step(var8.getLocation(), var3, var4, false, true, false);
         }
      }

      if (var6.y < var0.getMinY() - 5) {
         return new RecoveredJrClass.Step(var6, var3, var4, !var7, false, true);
      }

      boolean var13 = var7 ? var0.getFluidState(BlockPos.containing(var6)).is(FluidTags.WATER) : var4;
      Vec3 var9 = afterForces(var3, var13, var5);
      return new RecoveredJrClass.Step(var6, var9, var13, !var7, false, false);
   }

   public static Vec3 afterForces(Vec3 var0, boolean var1, boolean var2) {
      Vec3 var3 = var0.scale(var1 ? 0.8 : 0.99);
      return var2 ? var3 : var3.add(0.0, -0.03, 0.0);
   }

   private RecoveredJrClass.Forecast predict(ClientLevel var1, Entity var2, RecoveredJrClass.Flight var3, boolean var4) {
      Vec3 var5 = var3.pos;
      Vec3 var6 = var3.motion;
      boolean var7 = var3.inWater;
      boolean var8 = var3.unknownBehind;
      ArrayList var9 = new ArrayList(Math.min(300, 140));
      int var10 = 0;
      byte var11 = 0;

      while (var10 < 300) {
         RecoveredJrClass.Step var12 = move(var1, var2, var5, var6, var7, var3.noGravity);
         var10++;
         var8 |= var12.uncertain;
         var9.add(new RecoveredJrClass.Segment(var5, var12.position, var8 || var4));
         var5 = var12.position;
         var6 = var12.motion;
         var7 = var12.water;
         if (var12.collided || var12.belowWorld) {
            var11 = (byte)(var12.collided ? 1 : 0);
            break;
         }
      }

      int var16 = !var4 && !var8 && var11 != 0 ? 0 : 1;
      return new RecoveredJrClass.Forecast(var3.uuid, var3.entityId, var5, var10, var4, var16 != 0, var8, var11 != 0, List.copyOf(var9));
   }

   public static final class Flight {
      public final UUID uuid;
      public Vec3 pos;
      public boolean unknownBehind;
      public boolean inWater;
      public RecoveredJrClass.Forecast forecast;
      public Vec3 motion;
      public Entity lastEntity;
      public boolean noGravity;
      public int lastSeenTick;
      public int projectedTick;
      public int entityId;

      public Flight(ThrownEnderpearl var1, int var2) {
         this.uuid = var1.getUUID();
         this.observe(var1, var2);
      }

      public void observe(ThrownEnderpearl var1, int var2) {
         this.entityId = var1.getId();
         this.lastSeenTick = this.projectedTick = var2;
         this.pos = var1.position();
         this.motion = var1.getDeltaMovement();
         this.inWater = var1.isInWater();
         this.noGravity = var1.isNoGravity();
         this.unknownBehind = false;
         this.lastEntity = var1;
      }
   }

   public record Forecast(
      UUID uuid,
      int entityId,
      Vec3 landing,
      int remainingTicks,
      boolean missing,
      boolean uncertain,
      boolean unknownTerrain,
      boolean blockImpact,
      List<RecoveredJrClass.Segment> segments
   ) {
      public Forecast {
      }
   }

   public record Segment(Vec3 from, Vec3 to, boolean uncertain) {
      public Segment {
      }
   }

   public record Step(Vec3 position, Vec3 motion, boolean water, boolean uncertain, boolean collided, boolean belowWorld) {
      public Step {
      }
   }
}
