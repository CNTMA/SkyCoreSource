package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

public class RecoveredSiClass {
   private final float maxBend;
   public float gravity;
   public int numIterations;
   public boolean sneaking;
   public List<RecoveredSiClass.Stick> sticks;
   public RecoveredShClass gravityDirection;
   public List<RecoveredSiClass.Point> points = new ArrayList<>();

   public float getGravity() {
      return this.gravity;
   }

   public boolean empty() {
      return this.sticks.isEmpty();
   }

   private void preventSelfClipping() {
      int var1 = 0;

      byte var2;
      do {
         var2 = 0;

         for (int var3 = 0; var3 < this.points.size(); var3++) {
            for (int var4 = var3 + 1; var4 < this.points.size(); var4++) {
               RecoveredSiClass.Point var5 = this.points.get(var3);
               RecoveredSiClass.Point var6 = this.points.get(var4);
               RecoveredShClass var7 = var5.position.clone().subtract(var6.position);
               if (var7.sqrMagnitude() < 0.99) {
                  var2 = 1;
                  var1++;
                  var7.normalize();
                  RecoveredShClass var8 = var5.position.clone().add(var6.position).div(2.0F);
                  if (!var5.locked) {
                     var5.position = var8.clone().add(var7.clone().mul(0.5F));
                  }

                  if (!var6.locked) {
                     var6.position = var8.clone().subtract(var7.clone().mul(0.5F));
                  }
               }
            }
         }
      } while (var2 != 0 && var1 < 32);
   }

   public void setSneaking(boolean var1) {
      this.sneaking = var1;
   }

   public boolean isSneaking() {
      return this.sneaking;
   }

   public RecoveredSiClass() {
      this.sticks = new ArrayList<>();
      this.gravityDirection = new RecoveredShClass(0.0F, -1.0F, 0.0F);
      this.gravity = RecoveredSdClass.config.gravity;
      this.numIterations = 30;
      this.maxBend = 20.0F;
      this.sneaking = false;
   }

   public void applyMovement(RecoveredShClass var1) {
      this.points.get(0).prevPosition.copy(this.points.get(0).position);
      this.points.get(0).position.add(var1);
   }

   private void limitLength() {
      for (int var1 = 0; var1 < this.sticks.size(); var1++) {
         RecoveredSiClass.Stick var2 = this.sticks.get(var1);
         RecoveredShClass var3 = var2.pointA.position.clone().subtract(var2.pointB.position).normalize();
         if (!var2.pointB.locked) {
            var2.pointB.position = var2.pointA.position.clone().subtract(var3.mul(var2.length));
         }
      }
   }

   public void simulate() {
      this.applyGravity();
      this.preventClipping();
      this.preventSelfClipping();
      this.applyMotion();
      this.preventSelfClipping();
      this.preventHardBends();
      this.limitLength();
   }

   public boolean init(int var1) {
      if (this.points.size() != var1) {
         this.points.clear();
         this.sticks.clear();

         for (int var2 = 0; var2 < var1; var2++) {
            RecoveredSiClass.Point var3 = new RecoveredSiClass.Point();
            var3.position.y = -var2;
            var3.position.x = -var2;
            var3.locked = var2 == 0;
            this.points.add(var3);
            if (var2 > 0) {
               this.sticks.add(new RecoveredSiClass.Stick(this.points.get(var2 - 1), var3, 1.0F));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void setGravity(float var1) {
      this.gravity = var1;
   }

   private void preventHardBends() {
      for (int var1 = 1; var1 < this.points.size() - 2; var1++) {
         double var2 = this.getAngle(this.points.get(var1).position, this.points.get(var1 - 1).position, this.points.get(var1 + 1).position);
         if (var2 < -20.0) {
            RecoveredShClass var4 = this.getReplacement(this.points.get(var1).position, this.points.get(var1 - 1).position, -40.0);
            this.points.get(var1 + 1).position = var4;
         }

         if (var2 > 20.0) {
            RecoveredShClass var8 = this.getReplacement(this.points.get(var1).position, this.points.get(var1 - 1).position, 40.0);
            this.points.get(var1 + 1).position = var8;
         }
      }
   }

   private RecoveredShClass getReplacement(RecoveredShClass var1, RecoveredShClass var2, double var3) {
      RecoveredShClass var5 = var1.clone().subtract(var2);
      var5.rotateDegrees((float)var3).add(var1);
      return var5;
   }

   private double getAngle(RecoveredShClass var1, RecoveredShClass var2, RecoveredShClass var3) {
      float var4 = var2.x - var1.x;
      float var5 = var2.y - var1.y;
      float var6 = var2.x - var3.x;
      float var7 = var2.y - var3.y;
      float var8 = var4 * var6 + var5 * var7;
      float var9 = var4 * var7 - var5 * var6;
      double var10 = Mth.atan2(var9, var8);
      return var10 * 180.0 / Math.PI;
   }

   private void preventClipping() {
      RecoveredSiClass.Point var1 = this.points.get(0);

      for (int var2 = 1; var2 < this.points.size(); var2++) {
         RecoveredSiClass.Point var3 = this.points.get(var2);
         if (var3.position.x - var1.position.x > 0.0F) {
            var3.position.x = var1.position.x;
         }

         float var4 = (float)var2 / this.points.size() * ((float)var2 / this.points.size()) * 5.0F;
         float var5 = var1.position.z - var3.position.z;
         if (var5 > var4) {
            var3.position.z = var1.position.z - var4;
         }

         if (var5 < -var4) {
            var3.position.z = var1.position.z + var4;
         }
      }
   }

   private void applyGravity() {
      RecoveredShClass var1 = this.gravityDirection.clone().mul(this.gravity * 0.05F);
      RecoveredShClass var2 = new RecoveredShClass(0.0F, 0.0F, 0.0F);

      for (RecoveredSiClass.Point var4 : this.points) {
         if (!var4.locked) {
            var2.copy(var4.position);
            var4.position.add(var1);
            var4.prevPosition.copy(var2);
         }
      }
   }

   public List<RecoveredSiClass.Point> getPoints() {
      return this.points;
   }

   public void setGravityDirection(RecoveredShClass var1) {
      this.gravityDirection = var1;
   }

   private void applyMotion() {
      for (int var1 = 0; var1 < this.numIterations; var1++) {
         for (int var2 = this.sticks.size() - 1; var2 >= 0; var2--) {
            RecoveredSiClass.Stick var3 = this.sticks.get(var2);
            RecoveredShClass var4 = var3.pointA.position.clone().add(var3.pointB.position).div(2.0F);
            RecoveredShClass var5 = var3.pointA.position.clone().subtract(var3.pointB.position).normalize();
            if (!var3.pointA.locked) {
               var3.pointA.position = var4.clone().add(var5.clone().mul(var3.length / 2.0F));
            }

            if (!var3.pointB.locked) {
               var3.pointB.position = var4.clone().subtract(var5.clone().mul(var3.length / 2.0F));
            }
         }
      }
   }

   public static class Point {
      public boolean locked;
      public RecoveredShClass prevPosition;
      public RecoveredShClass position = new RecoveredShClass(0.0F, 0.0F, 0.0F);

      public float getLerpX(float var1) {
         return Mth.lerp(var1, this.prevPosition.x, this.position.x);
      }

      public Point() {
         this.prevPosition = new RecoveredShClass(0.0F, 0.0F, 0.0F);
      }

      public float getLerpZ(float var1) {
         return Mth.lerp(var1, this.prevPosition.z, this.position.z);
      }

      public RecoveredShClass getLerpedPos(float var1) {
         return new RecoveredShClass(this.getLerpX(var1), this.getLerpY(var1), this.getLerpZ(var1));
      }

      public float getLerpY(float var1) {
         return Mth.lerp(var1, this.prevPosition.y, this.position.y);
      }
   }

   public static class Stick {
      public RecoveredSiClass.Point pointB;
      public float length;
      public RecoveredSiClass.Point pointA;

      public Stick(RecoveredSiClass.Point var1, RecoveredSiClass.Point var2, float var3) {
         this.pointA = var1;
         this.pointB = var2;
         this.length = var3;
      }
   }
}
