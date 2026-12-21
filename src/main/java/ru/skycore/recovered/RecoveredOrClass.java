package ru.skycore.recovered;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOrClass {
   private final List<RecoveredPgClass.Sprite> sprites;
   private static final int MAX_POINTS = 4096;
   private final ArrayDeque<RecoveredOrClass.GlowPoint> points = new ArrayDeque<>();

   public RecoveredOrClass() {
      this.sprites = new ArrayList<>();
   }

   public void clear() {
      this.points.clear();
      this.sprites.clear();
   }

   public List<RecoveredPgClass.Sprite> update(Vec3 var1, float var2, float var3, int var4, int var5, int var6, int var7, int var8, long var9) {
      this.points.removeIf(var2x -> var9 - var2x.createdAt() >= var2x.lifeTime());
      if (var1 != null && (!RecoveredPeClass.active() || this.points.isEmpty() || this.points.peekLast().createdAt() != var9)) {
         int var11 = Math.max(1, var6);
         int var12 = Math.max(1, var7);
         int var13 = Math.max(1, Math.min(5, var4));

         for (int var14 = 0; var14 < var13; var14++) {
            float var15 = (float)var14 / var13;
            float var16 = (float)((var9 + (int)(var11 * var15)) % var11) / var11 * 360.0F;
            float var17 = (float)((var9 + (int)(var12 * var15)) % var12) / var12;
            var17 = (var17 > 0.5F ? 1.0F - var17 : var17) * 2.0F;
            var17 = (float)Math.pow(var17, 2.0);
            double var18 = Math.toRadians(var15 * 360.0F + var16);
            Vec3 var20 = var1.add(-((float)Math.sin(var18)) * var2, var3 * var17, (float)Math.cos(var18) * var2);
            if (this.points.size() >= 4096) {
               this.points.removeFirst();
            }

            this.points.addLast(new RecoveredOrClass.GlowPoint(var20, var9, Math.max(50, var5), var8));
         }
      }

      this.sprites.clear();

      for (RecoveredOrClass.GlowPoint var25 : this.points) {
         float var26 = Math.clamp((float)(var9 - var25.createdAt()) / var25.lifeTime(), 0.0F, 1.0F);
         float var27 = (var26 > 0.5F ? 1.0F - var26 : var26) * 2.0F;
         this.sprites
            .add(new RecoveredPgClass.Sprite(var25.position(), 0.25F * (1.0F - var26), RecoveredPmClass.withAlpha(var25.color(), (int)(var27 * 255.0F))));
      }

      return this.sprites;
   }

   public record GlowPoint(Vec3 position, long createdAt, int lifeTime, int color) {
      public GlowPoint {
      }
   }
}
