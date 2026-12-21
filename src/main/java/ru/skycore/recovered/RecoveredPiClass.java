package ru.skycore.recovered;

import net.minecraft.resources.Identifier;

public final class RecoveredPiClass {
   public static void draw(float var0, float var1, float var2, Identifier var3, float var4, int var5) {
      RecoveredMfClass.texture(var0, var1, var2, var2, var3).managed().uv(0.125F, 0.125F, 0.25F, 0.25F).radius(var4).color(var5).draw();
      RecoveredMfClass.texture(var0, var1, var2, var2, var3).managed().uv(0.625F, 0.125F, 0.75F, 0.25F).radius(var4).color(var5).draw();
   }

   private RecoveredPiClass() {
   }
}
