package ru.skycore.ui;

public final class DraggableElement {
   private boolean movable = true;
   private float width;
   private float height;
   private float dragOffsetY;
   private final String id;
   private float x;
   private float targetY;
   private float y;
   private float targetX;
   private float velocityX;
   private final float defaultNormalizedY;
   private boolean dragging;
   private DraggableElement.AxisLock axisLock = DraggableElement.AxisLock.NONE;
   private boolean settling;
   private final float defaultNormalizedX;
   private float dragOffsetX;
   private float velocityY;

   private static float clamp01(float var0) {
      return clamp(var0, 0.0F, 1.0F);
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public void setBounds(float var1, float var2) {
      this.width = Math.max(0.0F, var1);
      this.height = Math.max(0.0F, var2);
   }

   public void updateMotion(float var1) {
      if (!this.dragging && !this.settling) {
         float var10 = Math.max(var1, 0.0F);
         float var3 = this.dragging ? 360.0F : 105.0F;
         float var4 = this.dragging ? 20.0F : 13.0F;
         float var5 = (this.targetX - this.x) * var3 - this.velocityX * var4;
         float var6 = (this.targetY - this.y) * var3 - this.velocityY * var4;
         this.velocityX += var5 * var10;
         this.velocityY += var6 * var10;
         this.x = this.x + this.velocityX * var10;
         this.y = this.y + this.velocityY * var10;
         if (Math.abs(this.targetX - this.x) < 0.01F && Math.abs(this.velocityX) < 0.02F) {
            this.x = this.targetX;
            this.velocityX = 0.0F;
         }

         if (Math.abs(this.targetY - this.y) < 0.01F && Math.abs(this.velocityY) < 0.02F) {
            this.y = this.targetY;
            this.velocityY = 0.0F;
         }
      } else {
         float var2 = 1.0F - (float)Math.exp(-32.0F * Math.max(var1, 0.0F));
         this.x = this.x + (this.targetX - this.x) * var2;
         this.y = this.y + (this.targetY - this.y) * var2;
         this.velocityX = 0.0F;
         this.velocityY = 0.0F;
         if (!this.dragging && Math.abs(this.targetX - this.x) < 0.01F && Math.abs(this.targetY - this.y) < 0.01F) {
            this.x = this.targetX;
            this.y = this.targetY;
            this.settling = false;
         }
      }
   }

   public DraggableElement lockAxis(DraggableElement.AxisLock var1) {
      this.axisLock = var1 == null ? DraggableElement.AxisLock.NONE : var1;
      return this;
   }

   public String id() {
      return this.id;
   }

   public void setTarget(float var1, float var2) {
      this.targetX = var1;
      this.targetY = var2;
   }

   public float normalizedTargetX(int var1) {
      float var2 = Math.max(1.0F, var1 - this.width);
      return clamp01(this.targetX / var2);
   }

   public boolean movable() {
      return this.movable;
   }

   public boolean dragging() {
      return this.dragging;
   }

   public DraggableElement.AxisLock axisLock() {
      return this.axisLock;
   }

   public void snapX(float var1) {
      this.x = var1;
      this.targetX = var1;
      this.velocityX = 0.0F;
   }

   public float normalizedTargetY(int var1) {
      float var2 = Math.max(1.0F, var1 - this.height);
      return clamp01(this.targetY / var2);
   }

   public float defaultNormalizedX() {
      return this.defaultNormalizedX;
   }

   public float targetX() {
      return this.targetX;
   }

   public DraggableElement movable(boolean var1) {
      this.movable = var1;
      return this;
   }

   public float y() {
      return this.y;
   }

   public void beginDrag(double var1, double var3) {
      this.dragging = true;
      this.settling = false;
      this.dragOffsetX = (float)var1 - this.x;
      this.dragOffsetY = (float)var3 - this.y;
      this.targetX = this.x;
      this.targetY = this.y;
   }

   public boolean contains(double var1, double var3) {
      return var1 >= this.x && var3 >= this.y && var1 <= this.x + this.width && var3 <= this.y + this.height;
   }

   public DraggableElement(String var1, float var2, float var3) {
      this.id = var1;
      this.defaultNormalizedX = clamp01(var2);
      this.defaultNormalizedY = clamp01(var3);
   }

   public float width() {
      return this.width;
   }

   public void dragTo(double var1, double var3, int var5, int var6) {
      float var7 = Math.max(0.0F, var5 - this.width);
      float var8 = Math.max(0.0F, var6 - this.height);
      float var9 = clamp((float)var1 - this.dragOffsetX, 0.0F, var7);
      float var10 = clamp((float)var3 - this.dragOffsetY, 0.0F, var8);
      if (this.axisLock == DraggableElement.AxisLock.VERTICAL) {
         var9 = this.targetX;
      } else if (this.axisLock == DraggableElement.AxisLock.HORIZONTAL) {
         var10 = this.targetY;
      }

      this.targetX = var9;
      this.targetY = var10;
   }

   public float targetY() {
      return this.targetY;
   }

   public float defaultNormalizedY() {
      return this.defaultNormalizedY;
   }

   public float x() {
      return this.x;
   }

   public float height() {
      return this.height;
   }

   public void setPosition(float var1, float var2) {
      this.x = var1;
      this.y = var2;
      this.targetX = var1;
      this.targetY = var2;
      this.velocityX = 0.0F;
      this.velocityY = 0.0F;
      this.settling = false;
   }

   public void endDrag() {
      this.dragging = false;
      this.settling = true;
   }

   public enum AxisLock {
      NONE,
      HORIZONTAL,
      VERTICAL;

      AxisLock() {
      }
   }
}
