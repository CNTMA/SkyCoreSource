package ru.skycore.recovered;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.List;

public final class RecoveredMvClass {
   private final float[] u1;
   private final int[] codes;
   private final float[] v0;
   private final Int2IntMap indices = new Int2IntOpenHashMap();
   private final float[] bearingY;
   private final float[] v1;
   private final float[] advance;
   private final float[] width;
   private final float[] u0;
   private final float[] height;

   public float v0(int var1) {
      return this.v0[var1];
   }

   public float advance(int var1) {
      return this.advance[var1];
   }

   public float u0(int var1) {
      return this.u0[var1];
   }

   public float v1(int var1) {
      return this.v1[var1];
   }

   public float u1(int var1) {
      return this.u1[var1];
   }

   public int index(int var1) {
      return this.indices.get(var1);
   }

   public float height(int var1) {
      return this.height[var1];
   }

   public RecoveredMvClass(RecoveredMxClass var1) {
      RecoveredMwClass var2 = var1.atlas();
      List<RecoveredNbClass> var3 = var1.glyphs();
      int var4 = var3.size();
      this.codes = new int[var4];
      this.u0 = new float[var4];
      this.v0 = new float[var4];
      this.u1 = new float[var4];
      this.v1 = new float[var4];
      this.advance = new float[var4];
      this.bearingY = new float[var4];
      this.width = new float[var4];
      this.height = new float[var4];
      this.indices.defaultReturnValue(-1);

      for (int var5 = 0; var5 < var4; var5++) {
         RecoveredNbClass var6 = var3.get(var5);
         int var7 = var6.unicode();
         this.codes[var5] = var7;
         this.indices.put(var7, var5);
         this.advance[var5] = var6.advance();
         RecoveredNaClass var8 = var6.atlasBounds();
         if (var8 != null) {
            this.u0[var5] = var8.left() / var2.width();
            this.u1[var5] = var8.right() / var2.width();
            this.v0[var5] = 1.0F - var8.top() / var2.height();
            this.v1[var5] = 1.0F - var8.bottom() / var2.height();
         }

         RecoveredNaClass var9 = var6.planeBounds();
         if (var9 != null) {
            this.bearingY[var5] = var9.top();
            this.width[var5] = var9.right() - var9.left();
            this.height[var5] = var9.top() - var9.bottom();
         }
      }
   }

   public int[] codes() {
      return this.codes;
   }

   public float width(int var1) {
      return this.width[var1];
   }

   public float bearingY(int var1) {
      return this.bearingY[var1];
   }
}
