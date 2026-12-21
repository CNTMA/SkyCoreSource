package ru.skycore.recovered;

public final class RecoveredWyClass {
   private volatile double fromX;
   private volatile boolean online;
   private volatile boolean hasPos;
   private volatile double fromY;
   private final String username;
   private volatile float hp = 20.0F;
   private static final double SNAP_EPS_SQ = 1.0E-4;
   private volatile double toX;
   private volatile double toZ;
   private static final long ANIM_MS = 1000L;
   private volatile double fromZ;
   private volatile long animStartMs;
   private volatile double toY;

   public String getUsername() {
      return this.username;
   }

   public float getHp() {
      return this.hp;
   }

   public RecoveredWyClass(String var1, double var2, double var4, double var6, float var8, boolean var9) {
      this.online = true;
      this.username = var1;
      this.applyNetwork(var2, var4, var6, var8, var9);
   }

   public void applyNetwork(double var1, double var3, double var5, float var7, boolean var8) {
      this.hp = var7;
      this.online = var8;
      if (!this.hasPos) {
         this.fromX = var1;
         this.fromY = var3;
         this.fromZ = var5;
         this.toX = var1;
         this.toY = var3;
         this.toZ = var5;
         this.animStartMs = 0L;
         this.hasPos = true;
      } else {
         double var9 = var1 - this.toX;
         double var11 = var3 - this.toY;
         double var13 = var5 - this.toZ;
         if (!(var9 * var9 + var11 * var11 + var13 * var13 < 1.0E-4)) {
            this.fromX = this.getX();
            this.fromY = this.getY();
            this.fromZ = this.getZ();
            this.toX = var1;
            this.toY = var3;
            this.toZ = var5;
            this.animStartMs = System.currentTimeMillis();
         }
      }
   }

   public boolean isOnline() {
      return this.online;
   }

   public double getY() {
      return this.sample(this.fromY, this.toY);
   }

   public double getX() {
      return this.sample(this.fromX, this.toX);
   }

   public double getZ() {
      return this.sample(this.fromZ, this.toZ);
   }

   public RecoveredWyClass(String var1) {
      this.online = true;
      this.username = var1;
   }

   private double sample(double var1, double var3) {
      if (!this.hasPos) {
         return var3;
      }

      long var5 = this.animStartMs;
      if (var5 <= 0L) {
         return var3;
      }

      double var7 = (System.currentTimeMillis() - var5) / 1000.0;
      if (var7 >= 1.0) {
         return var3;
      }

      if (var7 <= 0.0) {
         return var1;
      }

      double var9 = var7 * var7 * (3.0 - 2.0 * var7);
      return var1 + (var3 - var1) * var9;
   }
}
