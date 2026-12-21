package ru.skycore.recovered;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2fc;

public abstract class RecoveredOjClass implements GuiElementRenderState {
   private final float m01;
   private final float m00;
   private final ScreenRectangle scissor;
   private final ScreenRectangle bounds;
   private final float m10;
   private final float m20;
   private final float m21;
   private final float m11;

   public final float transformY(float var1, float var2) {
      return this.m01 * var1 + this.m11 * var2 + this.m21;
   }

   public final float transformX(float var1, float var2) {
      return this.m00 * var1 + this.m10 * var2 + this.m20;
   }

   public final ScreenRectangle bounds() {
      return this.bounds;
   }

   public final ScreenRectangle scissorArea() {
      return this.scissor;
   }

   public RecoveredOjClass(Matrix3x2fc var1, ScreenRectangle var2, float var3, float var4, float var5, float var6) {
      this.m00 = var1.m00();
      this.m01 = var1.m01();
      this.m10 = var1.m10();
      this.m11 = var1.m11();
      this.m20 = var1.m20();
      this.m21 = var1.m21();
      this.scissor = var2;
      int var7 = (int)Math.floor(var3) - 1;
      int var8 = (int)Math.floor(var4) - 1;
      int var9 = (int)Math.ceil(var3 + var5) + 1;
      int var10 = (int)Math.ceil(var4 + var6) + 1;
      ScreenRectangle var11 = new ScreenRectangle(var7, var8, Math.max(1, var9 - var7), Math.max(1, var10 - var8)).transformMaxBounds(var1);
      this.bounds = var2 != null ? var2.intersection(var11) : var11;
   }
}
