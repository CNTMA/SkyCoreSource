package ru.skycore.recovered;

public final class RecoveredNgClass {
   private final float bottom;
   private final float maxV;
   private final int code;
   private final float right;
   private final float minU;
   private final float minV;
   private final float advance;
   private final float top;
   private final float left;
   private final float maxU;
   private final boolean hasGeometry;

   public int code() {
      return this.code;
   }

   public float maxU() {
      return this.maxU;
   }

   public float minU() {
      return this.minU;
   }

   public float left() {
      return this.left;
   }

   public float right() {
      return this.right;
   }

   public RecoveredNgClass(RecoveredNbClass var1, float var2, float var3) {
      this.code = var1.unicode();
      this.advance = var1.advance();
      RecoveredNaClass var4 = var1.atlasBounds();
      RecoveredNaClass var5 = var1.planeBounds();
      this.hasGeometry = var4 != null && var5 != null;
      if (this.hasGeometry) {
         this.minU = var4.left() / var2;
         this.maxU = var4.right() / var2;
         this.minV = 1.0F - var4.top() / var3;
         this.maxV = 1.0F - var4.bottom() / var3;
         this.left = var5.left();
         this.bottom = var5.bottom();
         this.right = var5.right();
         this.top = var5.top();
      } else {
         this.minU = this.maxU = this.minV = this.maxV = this.left = this.bottom = this.right = this.top = 0.0F;
      }
   }

   public float height() {
      return this.top - this.bottom;
   }

   public boolean hasGeometry() {
      return this.hasGeometry;
   }

   public float bottom() {
      return this.bottom;
   }

   public float advance() {
      return this.advance;
   }

   public float maxV() {
      return this.maxV;
   }

   public float bearingY() {
      return this.top;
   }

   public float minV() {
      return this.minV;
   }

   public float top() {
      return this.top;
   }

   public float width() {
      return this.right - this.left;
   }
}
