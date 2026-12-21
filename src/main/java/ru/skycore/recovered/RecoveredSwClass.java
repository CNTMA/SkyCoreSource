package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class RecoveredSwClass<P> {
   private final List<P> interactions = new ArrayList<>();
   private final List<P> pongs = new ArrayList<>();
   private double y;
   private double z;
   private double x = Double.NaN;
   private boolean descending;
   private int smallMovementTick;

   public boolean endTick(Consumer<P> var1) {
      if (this.interactions.isEmpty() && this.pongs.isEmpty()) {
         return false;
      }

      this.flush(var1);
      return true;
   }

   public void flushPongs(Consumer<P> var1) {
      List<P> var2 = List.copyOf(this.pongs);
      this.pongs.clear();
      var2.forEach(var1);
   }

   public boolean pong(P var1, boolean var2, Consumer<P> var3) {
      if (var2) {
         this.pongs.add(var1);
         return true;
      } else {
         this.flushPongs(var3);
         return false;
      }
   }

   public void reset() {
      this.interactions.clear();
      this.pongs.clear();
      this.x = this.y = this.z = Double.NaN;
      this.descending = false;
      this.smallMovementTick = Integer.MIN_VALUE;
   }

   public RecoveredSwClass() {
      this.y = Double.NaN;
      this.z = Double.NaN;
      this.smallMovementTick = Integer.MIN_VALUE;
   }

   public boolean interaction(P var1, boolean var2, boolean var3) {
      if (this.interactions.isEmpty() && (var2 || !var3)) {
         return false;
      }

      this.interactions.add(var1);
      return true;
   }

   public void movement(boolean var1, double var2, double var4, double var6, int var8) {
      if (!var1) {
         this.descending = false;
      } else {
         if (Double.isNaN(this.y)) {
            this.descending = false;
         } else {
            this.descending = var4 < this.y - 1.0E-9;
            double var9 = var2 - this.x;
            double var11 = var4 - this.y;
            double var13 = var6 - this.z;
            if (var9 * var9 + var11 * var11 + var13 * var13 < 9.0E-4) {
               this.smallMovementTick = var8;
            }
         }

         this.x = var2;
         this.y = var4;
         this.z = var6;
      }
   }

   public void flush(Consumer<P> var1) {
      this.flushPongs(var1);
      List<P> var2 = List.copyOf(this.interactions);
      this.interactions.clear();
      var2.forEach(var1);
   }

   public boolean descending() {
      return this.descending;
   }

   public boolean recentSmallMovement(int var1) {
      return this.smallMovementTick != Integer.MIN_VALUE && var1 - this.smallMovementTick <= 2;
   }
}
