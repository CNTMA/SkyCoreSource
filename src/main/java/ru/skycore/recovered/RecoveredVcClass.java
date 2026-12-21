package ru.skycore.recovered;

import ru.skycore.setting.ActionSetting;

public final class RecoveredVcClass extends RecoveredUyClass {
   private static final float COMPACT_HEIGHT = 16.0F;
   private static final int BUTTON_FILL = 117440511;
   private final ActionSetting button;
   private static final int BUTTON_OUTLINE = 352321535;
   private static final int BUTTON_FILL_ENABLED = 218103807;
   private static final float BUTTON_HEIGHT = 23.0F;

   public RecoveredVcClass(ActionSetting var1) {
      super(var1);
      this.button = var1;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float smoothstep(float var0) {
      float var1 = clamp(var0, 0.0F, 1.0F);
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   private void renderLabeled(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = smoothstep(clamp(var6, 0.0F, 1.0F));
      float var10 = (1.0F - var9) * 3.0F * var5;
      var1.text(var2, var3 + var10, 11.0F, var1.localize(this.button.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      String var11 = var1.localize(this.button.getActionLabel());
      float var12 = RecoveredMzClass.forWeight(500).getWidth(var11, 10.0F * var5);
      float var13 = Math.max(40.0F * var5, var12 + 10.0F * var5);
      float var14 = 0.9F + 0.1F * var9;
      float var15 = var13 * var14;
      float var16 = var2 + var4 - var15;
      float var17 = var3 - var5 + var10;
      float var18 = 16.0F * var5;
      RecoveredMfClass.rect(var16, var17, var15, var18)
         .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(117440511, 218103807, var8), var6))
         .border(Math.max(0.5F, var5), RecoveredUxClass.alpha(352321535, var6))
         .radius(4.0F * var5)
         .draw();
      float var19 = RecoveredMzClass.forWeight(500).getWidth(var11, 10.0F * var5);
      var1.text(var16 + (var15 - var19) * 0.5F, var3 + var5 + var10, 10.0F, var11, RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      var1.addHit(RecoveredUoClass.BUTTON, this.button, null, var16, var17 - 2.0F * var5, var15, 20.0F * var5, var7);
   }

   @Override
   public float rawHeight() {
      return this.button.hasSeparateLabel() ? 16.0F : 23.0F;
   }

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      if (this.button.hasSeparateLabel()) {
         this.renderLabeled(var1, var2, var3, var4, var5, var6, var7, var8);
      } else {
         float var9 = 23.0F * var5;
         float var10 = var3 - 3.0F * var5;
         RecoveredMfClass.rect(var2, var10, var4, var9)
            .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(117440511, 218103807, var8), var6))
            .border(Math.max(1.0F, var5), RecoveredUxClass.alpha(352321535, var6))
            .radius(6.0F * var5)
            .draw();
         float var11 = RecoveredMzClass.forWeight(500).getWidth(var1.localize(this.button.getName()), 11.0F * var5);
         var1.text(
            var2 + (var4 - var11) * 0.5F,
            var10 + (var9 - 11.0F * var5) * 0.5F + var5 - 1.0F,
            11.0F,
            var1.localize(this.button.getName()),
            RecoveredUxClass.mixColor(-1191182337, -1, var8),
            500,
            var5,
            var6
         );
         var1.addHit(RecoveredUoClass.BUTTON, this.button, null, var2, var10, var4, var9, var7);
      }
   }
}
