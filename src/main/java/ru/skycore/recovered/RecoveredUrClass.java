package ru.skycore.recovered;

import java.util.Random;

public final class RecoveredUrClass {
   private static final int MAX_FLAKES = 128;
   private final float[] x = new float[128];
   private final float[] depth;
   private final float[] phase = new float[128];
   private double seconds;
   private long lastNanos;
   private final float[] sway;

   public RecoveredUrClass(long var1) {
      this.depth = new float[128];
      this.sway = new float[128];
      Random var3 = new Random(var1);

      for (int var4 = 0; var4 < 128; var4++) {
         this.x[var4] = var3.nextFloat();
         this.phase[var4] = var3.nextFloat();
         this.depth[var4] = 0.15F + var3.nextFloat() * 0.85F;
         this.sway[var4] = var3.nextFloat() * (float) (Math.PI * 2);
      }
   }

   public RecoveredUrClass.Flake flake(int var1, int var2, int var3) {
      float var4 = this.depth[var1];
      float var5 = Math.max(1, var2) + 48.0F;
      float var6 = Math.max(1, var3) + 48.0F;
      double var7 = this.seconds * (6.0 + var4 * 13.0) + Math.sin(this.seconds * (0.35 + var4 * 0.3) + this.sway[var1]) * (4.0 + var4 * 10.0);
      float var9 = wrap(this.x[var1] * var5 + var7, var5) - 24.0F;
      float var10 = wrap(this.phase[var1] * var6 + this.seconds * (12.0 + var4 * 34.0), var6) - 24.0F;
      float var11 = clamp(var3 / 720.0F, 0.65F, 1.6F);
      float var12 = (0.65F + var4 * 1.7F) * var11;
      float var13 = 0.88F + 0.12F * (float)Math.sin(this.seconds * 0.9 + this.sway[var1]);
      int var14 = Math.round((35.0F + var4 * 115.0F) * var13 * (float)Math.min(1.0, this.seconds / 0.8));
      return new RecoveredUrClass.Flake(var9, var10, var12, var14, var4 > 0.6F && var1 % 5 == 0);
   }

   public RecoveredUrClass() {
      this(System.nanoTime());
   }

   private static float wrap(double var0, float var2) {
      return (float)(var0 - Math.floor(var0 / var2) * var2);
   }

   public void update(long var1) {
      double var3 = this.lastNanos == 0L ? 0.0 : Math.max(0.0, Math.min(0.05, (var1 - this.lastNanos) * 1.0E-9));
      this.lastNanos = var1;
      this.seconds += var3;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public int count(int var1, int var2) {
      return Math.max(48, Math.min(128, (int)((long)var1 * var2 / 14000L) + 28));
   }

   public record Flake(float x, float y, float size, int alpha, boolean crystal) {
      public Flake {
      }
   }
}
