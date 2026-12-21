package ru.skycore.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DragManager {
   private static final float SNAP_DISTANCE = 5.0F;
   private static final float FIXED_STEP = 0.008333334F;
   private float accumulator;
   private DraggableElement active;
   private final Map<String, DraggableElement> byId = new LinkedHashMap<>();
   private float guideY;
   private float guideX = Float.NaN;
   private static final float MAX_FRAME_DT = 0.05F;

   public DraggableElement get(String var1) {
      return this.byId.get(var1);
   }

   public DragManager() {
      this.guideY = Float.NaN;
   }

   public List<DraggableElement> all() {
      return List.copyOf(this.byId.values());
   }

   private DragManager.SnapResult findSnap(float var1, float var2, float var3, List<DraggableElement> var4, boolean var5) {
      float var6 = Math.max(0.0F, var3 - var2);
      float[] var7 = new float[]{0.0F, var2 * 0.5F, var2};
      float[] var8 = new float[]{0.0F, var3 * 0.5F, var3};
      DragManager.SnapResult var9 = new DragManager.SnapResult(var1, Float.NaN, 5.0F);

      for (float var13 : var8) {
         var9 = closestSnap(var9, var1, var7, var13, var6);
      }

      if (var4 != null) {
         for (DraggableElement var20 : var4) {
            if (var20 != this.active && !(var20.width() <= 0.0F) && !(var20.height() <= 0.0F)) {
               float var21 = var5 ? var20.x() : var20.y();
               float var22 = var5 ? var20.width() : var20.height();
               var9 = closestSnap(var9, var1, var7, var21, var6);
               var9 = closestSnap(var9, var1, var7, var21 + var22 * 0.5F, var6);
               var9 = closestSnap(var9, var1, var7, var21 + var22, var6);
            }
         }
      }

      return var9;
   }

   public void updateMotion(float var1, int var2, int var3) {
      float var4 = clamp(var1, 0.0F, 0.05F);
      this.accumulator += var4;

      for (DraggableElement var6 : this.byId.values()) {
         float var7 = Math.max(0.0F, var2 - var6.width());
         float var8 = Math.max(0.0F, var3 - var6.height());
         var6.setTarget(clamp(var6.targetX(), 0.0F, var7), clamp(var6.targetY(), 0.0F, var8));
      }

      while (this.accumulator >= 0.008333334F) {
         for (DraggableElement var13 : this.byId.values()) {
            var13.updateMotion(0.008333334F);
         }

         this.accumulator -= 0.008333334F;
      }
   }

   public float guideY() {
      return this.guideY;
   }

   public DraggableElement register(DraggableElement var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("draggable");
      } else {
         DraggableElement var2 = this.byId.putIfAbsent(var1.id(), var1);
         if (var2 != null) {
            throw new IllegalArgumentException("Duplicate draggable id: " + var1.id());
         } else {
            return var1;
         }
      }
   }

   public float guideX() {
      return this.guideX;
   }

   private static DragManager.SnapResult closestSnap(DragManager.SnapResult var0, float var1, float[] var2, float var3, float var4) {
      for (float var8 : var2) {
         float var9 = var3 - var8;
         float var10 = Math.abs(var9 - var1);
         if (var9 >= 0.0F && var9 <= var4 && var10 < var0.distance()) {
            var0 = new DragManager.SnapResult(var9, var3, var10);
         }
      }

      return var0;
   }

   public DraggableElement beginDrag(double var1, double var3, List<DraggableElement> var5) {
      if (this.active != null) {
         return this.active;
      }

      List<DraggableElement> var6 = var5 == null ? new ArrayList<>(this.byId.values()) : var5;

      for (int var7 = var6.size() - 1; var7 >= 0; var7--) {
         DraggableElement var8 = var6.get(var7);
         if (var8.movable() && var8.contains(var1, var3)) {
            var8.beginDrag(var1, var3);
            this.active = var8;
            return var8;
         }
      }

      return null;
   }

   public void dragTo(double var1, double var3, int var5, int var6, boolean var7, List<DraggableElement> var8) {
      if (this.active != null) {
         this.active.dragTo(var1, var3, var5, var6);
         this.guideX = Float.NaN;
         this.guideY = Float.NaN;
         if (var7) {
            float var9 = this.active.targetX();
            float var10 = this.active.targetY();
            if (this.active.axisLock() != DraggableElement.AxisLock.VERTICAL) {
               DragManager.SnapResult var11 = this.findSnap(var9, this.active.width(), var5, var8, true);
               var9 = var11.position();
               this.guideX = var11.guide();
            }

            if (this.active.axisLock() != DraggableElement.AxisLock.HORIZONTAL) {
               DragManager.SnapResult var15 = this.findSnap(var10, this.active.height(), var6, var8, false);
               var10 = var15.position();
               this.guideY = var15.guide();
            }

            this.active.setTarget(var9, var10);
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public void dragTo(double var1, double var3, int var5, int var6) {
      this.dragTo(var1, var3, var5, var6, false, null);
   }

   public DraggableElement endDrag() {
      DraggableElement var1 = this.active;
      if (var1 != null) {
         var1.endDrag();
         this.active = null;
      }

      this.guideX = Float.NaN;
      this.guideY = Float.NaN;
      return var1;
   }

   public DraggableElement active() {
      return this.active;
   }

   public record SnapResult(float position, float guide, float distance) {
      public SnapResult {
      }
   }
}
