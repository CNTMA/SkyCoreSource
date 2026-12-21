package ru.skycore.module.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQoClass;

public final class ParticularModule extends Module {
   private final Map<UUID, ParticularModule.Motion> itemMotion;
   private final ParticularModule.Motion playerMotion;
   private final List<ParticularModule.Emitter> emitters;
   public static final ParticularModule INSTANCE = new ParticularModule();
   private final Random random;
   private final List<ParticularModule.Wave> waves;
   private final RecoveredQoClass renderer = new RecoveredQoClass();
   private ClientLevel level;

   private void clear() {
      this.waves.clear();
      this.emitters.clear();
      this.itemMotion.clear();
      this.playerMotion.reset();
   }

   public void renderWorld() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.isEnabled() && var1.level != null && var1.level == this.level && !this.waves.isEmpty()) {
         float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         ArrayList var3 = new ArrayList(this.waves.size() * 9);

         for (ParticularModule.Wave var5 : this.waves) {
            float var6 = (var5.age - 1 + var2) / 18.0F;
            int var7 = Math.min(9, 1 + var5.age * 8 / 18);
            float var8 = var5.width * (0.8F + 0.2F * var6);
            BlockPos var9 = BlockPos.containing(var5.pos);
            int var10 = this.level.hasChunkAt(var9) ? LightCoordsUtil.getLightCoords(this.level, var9) : 0;
            Vec3[] var11 = new Vec3[]{
               var5.pos.add(-var8, 0.0, -var8), var5.pos.add(-var8, 0.0, var8), var5.pos.add(var8, 0.0, var8), var5.pos.add(var8, 0.0, -var8)
            };

            for (int var12 = 0; var12 < 4; var12++) {
               Vec3 var13 = var11[var12];
               Vec3 var14 = var11[(var12 + 1) % 4];
               var3.add(
                  new RecoveredQoClass.WorldQuad(
                     texture("", var7), var13, var14, var14.add(0.0, var5.height, 0.0), var13.add(0.0, var5.height, 0.0), 0.125F, 0.875F, var5.color, var10
                  )
               );
               var3.add(
                  new RecoveredQoClass.WorldQuad(
                     texture("_foam", var7), var13, var14, var14.add(0.0, var5.height, 0.0), var13.add(0.0, var5.height, 0.0), 0.125F, 0.875F, -1, var10
                  )
               );
            }

            var3.add(new RecoveredQoClass.WorldQuad(texture("_ring", var7), var11[3], var11[0], var11[1], var11[2], 0.0F, 1.0F, -1, var10));
         }

         this.renderer.renderQuads(var3);
      }
   }

   private Vec3 surface(Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1);

      for (int var3 = 0; var3 < 4; var3++) {
         BlockPos var4 = var2.above(var3);
         FluidState var5 = this.level.getFluidState(var4);
         if (var5.getType() == Fluids.WATER && this.level.getFluidState(var4.above()).isEmpty()) {
            return new Vec3(var1.x, var4.getY() + var5.getHeight(this.level, var4), var1.z);
         }
      }

      return null;
   }

   private boolean isWater(Vec3 var1) {
      return this.level != null && this.level.getFluidState(BlockPos.containing(var1)).getType() == Fluids.WATER;
   }

   private void addWave(Vec3 var1, float var2, float var3) {
      int var4 = BiomeColors.getAverageWaterColor(this.level, BlockPos.containing(var1));
      this.waves.add(new ParticularModule.Wave(var1, var2, var3, 0xFF000000 | var4 & 16777215));
   }

   private ParticularModule() {
      super("Particular", "Брызги воды при прыжке", Category.RENDER);
      this.playerMotion = new ParticularModule.Motion();
      this.itemMotion = new HashMap<>();
      this.waves = new ArrayList<>();
      this.emitters = new ArrayList<>();
      this.random = new Random();
   }

   @Override
   public void onDisable() {
      this.clear();
      this.level = null;
      this.renderer.release();
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != this.level) {
         this.clear();
         this.level = var1.level;
      }

      if (this.level != null && var1.player != null) {
         this.waves.removeIf(var1x -> var1x.age++ >= 18 || !this.isWater(var1x.pos));
         Iterator<ParticularModule.Emitter> var2 = this.emitters.iterator();

         while (var2.hasNext()) {
            ParticularModule.Emitter var3 = var2.next();
            if (var3.age++ >= 24) {
               var2.remove();
            } else {
               if (var3.age == 8) {
                  this.addWave(var3.pos, var3.width * 0.66F, var3.height * 2.0F);
                  this.droplets(var3.pos, var3.width * 0.66F, 0.375F + var3.speed / 8.0F + var3.width / 6.0F, 0.05F);
               }

               if (!this.isWater(var3.pos)) {
                  var2.remove();
               }
            }
         }

         if (this.playerMotion.sample(var1.player.isInWater(), var1.player.getDeltaMovement().y)) {
            Vec3 var9 = this.surface(var1.player.position());
            if (var9 != null) {
               this.spawn(var9, var1.player.getBbWidth(), this.playerMotion.speed());
            }
         }

         for (ItemEntity var11 : this.level.getEntitiesOfClass(ItemEntity.class, var1.player.getBoundingBox().inflate(64.0))) {
            UUID var4 = var11.getUUID();
            ParticularModule.Motion var5 = this.itemMotion.computeIfAbsent(var4, var0 -> new ParticularModule.Motion());
            if (var5.sample(var11.isInWater(), var11.getDeltaMovement().y)) {
               this.spawn(var11.position(), var11.getBbWidth() * 2.0F, var5.speed());
            }
         }
      }
   }

   private void spawn(Vec3 var1, float var2, float var3) {
      var3 = Math.min(2.0F, var3);
      float var4 = var3 / 2.0F + var2 / 3.0F;
      this.addWave(var1, var2, var4);
      if (var3 > 0.5F) {
         this.emitters.add(new ParticularModule.Emitter(var1, var2, var4, var3));
         this.droplets(var1, var2, 0.1875F + var3 / 8.0F + var2 / 6.0F, 0.15F);
      }
   }

   private double triangular(double var1) {
      return (this.random.nextDouble() + this.random.nextDouble() - 1.0) * var1;
   }

   private void droplets(Vec3 var1, float var2, float var3, float var4) {
      ParticleEngine var5 = Minecraft.getInstance().particleEngine;

      for (int var6 = 0; var6 < var2 * 20.0F; var6++) {
         double var7 = this.triangular(var4);
         double var9 = this.triangular(var4);
         double var11 = var3 * (1.0 + this.triangular(0.25));
         Particle var13 = var5.createParticle(
            ParticleTypes.FALLING_WATER, var1.x + var7 / var4 * var2, var1.y + 0.0625, var1.z + var9 / var4 * var2, var7, var11, var9
         );
         if (var13 != null) {
            var13.scale(0.125F);
         }
      }
   }

   private static Identifier texture(String var0, int var1) {
      return Identifier.parse("skycore:textures/particle/particular/water_splash" + var0 + "_" + var1 + ".png");
   }

   public static final class Emitter {
      public final float width;
      public int age;
      public final float speed;
      public final float height;
      public final Vec3 pos;

      public Emitter(Vec3 var1, float var2, float var3, float var4) {
         this.pos = var1;
         this.width = var2;
         this.height = var3;
         this.speed = var4;
      }
   }

   public static final class Motion {
      public final ArrayDeque<Float> speeds = new ArrayDeque<>(4);
      public boolean wet;

      private Motion() {
      }

      public void reset() {
         this.speeds.clear();
         this.wet = false;
      }

      public boolean sample(boolean var1, double var2) {
         this.speeds.addLast(Math.abs((float)var2));
         if (this.speeds.size() > 4) {
            this.speeds.removeFirst();
         }

         int var4 = var1 && !this.wet ? 1 : 0;
         this.wet = var1;
         return var4 != 0;
      }

      public float speed() {
         return this.speeds.isEmpty() ? 0.0F : Collections.max(this.speeds);
      }
   }

   public static final class Wave {
      public int age;
      public final float height;
      public final int color;
      public final Vec3 pos;
      public final float width;

      public Wave(Vec3 var1, float var2, float var3, int var4) {
         this.pos = var1;
         this.width = var2;
         this.height = var3;
         this.color = var4;
      }
   }
}
