package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredPcClass {
   private final Random random;
   private final List<RecoveredPgClass.Sprite> sprites;
   private static final int MAX_FRAGMENTS = 240;
   private final RecoveredPgClass renderer;
   private final List<RecoveredPcClass.Fragment> fragments = new ArrayList<>();

   private float randomRange(float var1, float var2) {
      return var1 + (var2 - var1) * this.random.nextFloat();
   }

   private void burst(
      List<RecoveredPgClass.Sprite> var1,
      LivingEntity var2,
      int var3,
      long var4,
      int var6,
      long var7,
      float var9,
      float var10,
      float var11,
      float var12,
      long var13,
      int var15,
      float var16
   ) {
      this.fragments.clear();
      Vec3 var17 = var2.position().add(0.0, var2.getBbHeight() * 0.5, 0.0);
      if (var1.isEmpty()) {
         this.spawnFallback(var2, var3, var17, var4);
      } else {
         int var18 = Math.max(1, (int)Math.ceil((double)var1.size() / var6));
         int var19 = (var1.size() + var18 - 1) / var18;
         int var20 = Math.max(1, Math.min(3, var6 / var19));

         for (int var21 = 0; var21 < var1.size() && this.fragments.size() < var6; var21 += var18) {
            RecoveredPgClass.Sprite var22 = var1.get(var21);

            for (int var23 = 0; var23 < var20 && this.fragments.size() < var6; var23++) {
               this.spawnFragment(
                  var22.position(),
                  var17,
                  Math.max(var9, var22.halfSize() * this.randomRange(var10, var11)),
                  var22.color(),
                  var4,
                  var7,
                  var12,
                  var13,
                  var15,
                  var16
               );
            }
         }
      }
   }

   public RecoveredPcClass() {
      this.sprites = new ArrayList<>();
      this.renderer = new RecoveredPgClass();
      this.random = new Random();
   }

   public void clear() {
      this.fragments.clear();
      this.sprites.clear();
   }

   private void spawnFragment(Vec3 var1, Vec3 var2, float var3, int var4, long var5, long var7, float var9, long var10, int var12, float var13) {
      Vec3 var14 = var1.subtract(var2);
      double var15 = Math.sqrt(var14.x * var14.x + var14.z * var14.z);
      double var17 = var15 > 1.0E-5 ? var14.x / var15 : 0.0;
      double var19 = var15 > 1.0E-5 ? var14.z / var15 : 0.0;
      float var21 = this.randomRange(0.35F, 1.15F) * var9;
      RecoveredPcClass.Fragment var22 = new RecoveredPcClass.Fragment();
      var22.x = var1.x + this.randomRange(-0.025F, 0.025F);
      var22.y = var1.y + this.randomRange(-0.025F, 0.025F);
      var22.z = var1.z + this.randomRange(-0.025F, 0.025F);
      var22.vx = var17 * var21 + this.randomRange(-0.24F, 0.24F);
      var22.vy = this.randomRange(0.28F, 1.05F) + Math.max(0.0, var14.y) * 0.04;
      var22.vz = var19 * var21 + this.randomRange(-0.24F, 0.24F);
      var22.halfSize = Math.min(0.18F, var3);
      var22.color = RecoveredPmClass.withAlpha(var4, 255);
      var22.bornAt = var5;
      var22.holdMillis = var7;
      var22.lifeMillis = var7 + var10 + this.random.nextInt(Math.max(1, var12));
      var22.alphaScale = var13;
      var22.phase = this.random.nextFloat() * (float) (Math.PI * 2);
      var22.twinkleRate = this.randomRange(4.0F, 8.0F);
      this.fragments.add(var22);
   }

   private void spawnFallback(LivingEntity var1, int var2, Vec3 var3, long var4) {
      AABB var6 = var1.getBoundingBox();

      for (int var7 = 0; var7 < 90; var7++) {
         Vec3 var8 = new Vec3(
            Mth.lerp(this.random.nextDouble(), var6.minX, var6.maxX),
            Mth.lerp(this.random.nextDouble(), var6.minY, var6.maxY),
            Mth.lerp(this.random.nextDouble(), var6.minZ, var6.maxZ)
         );
         this.spawnFragment(var8, var3, this.randomRange(0.025F, 0.07F), var2, var4, 0L, 1.0F, 1200L, 1200, 1.0F);
      }
   }

   public void render(float var1, long var2) {
      this.sprites.clear();
      Iterator<RecoveredPcClass.Fragment> var4 = this.fragments.iterator();

      while (var4.hasNext()) {
         RecoveredPcClass.Fragment var5 = var4.next();
         long var6 = var2 - var5.bornAt;
         if (var6 >= var5.lifeMillis) {
            var4.remove();
         } else {
            var5.phase = var5.phase + var5.twinkleRate * var1;
            if (var6 >= var5.holdMillis) {
               float var8 = (float)Math.exp(-1.65F * var1);
               var5.vx *= var8;
               var5.vz *= var8;
               var5.vy += 0.22F * var1;
               var5.vx = var5.vx + Math.cos(var5.phase) * 0.045F * var1;
               var5.vz = var5.vz + Math.sin(var5.phase * 0.87F) * 0.045F * var1;
               var5.x = var5.x + var5.vx * var1;
               var5.y = var5.y + var5.vy * var1;
               var5.z = var5.z + var5.vz * var1;
            }

            long var21 = Math.max(0L, var6 - var5.holdMillis);
            long var10 = Math.max(1L, var5.lifeMillis - var5.holdMillis);
            float var12 = Mth.clamp((float)var21 / (float)var10, 0.0F, 1.0F);
            float var13 = Mth.clamp((float)var6 / 90.0F, 0.0F, 1.0F);
            float var14 = (1.0F - var12) * (1.0F - var12);
            float var15 = 0.72F + 0.28F * (float)Math.sin(var5.phase);
            float var16 = var13 * var14 * var15 * var5.alphaScale;
            float var17 = var5.halfSize * (1.0F + var12 * 0.65F);
            this.sprites.add(new RecoveredPgClass.Sprite(new Vec3(var5.x, var5.y, var5.z), var17, RecoveredPmClass.multiplyAlpha(var5.color, var16)));
         }
      }

      this.renderer.render(this.sprites, 1.65F, true);
   }

   public void burst(List<RecoveredPgClass.Sprite> var1, LivingEntity var2, int var3, long var4) {
      this.burst(var1, var2, var3, var4, 240, 0L, 0.018F, 0.18F, 0.42F, 1.0F, 1200L, 1200, 1.0F);
   }

   public static final class Fragment {
      private float alphaScale;
      private float halfSize;
      private long lifeMillis;
      private double vx;
      private float twinkleRate;
      private long bornAt;
      private double vy;
      private int color;
      private double x;
      private long holdMillis;
      private float phase;
      private double z;
      private double vz;
      private double y;

      private Fragment() {
      }
   }
}
