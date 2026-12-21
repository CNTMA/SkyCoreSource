package ru.skycore.recovered;

import ru.skycore.input.KeyInput;
import ru.skycore.setting.KeybindSetting;

public final class RecoveredVeClass extends RecoveredUyClass {
   private final KeybindSetting keybind;

   public RecoveredVeClass(KeybindSetting var1) {
      super(var1);
      this.keybind = var1;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   @Override
   public float rawHeight() {
      return 16.0F;
   }

   private static float smoothstep(float var0) {
      float var1 = clamp(var0, 0.0F, 1.0F);
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      int var9 = System.identityHashCode(this.keybind);
      float var10 = var1.motionNamed("bind:" + var9, var1.bindingSetting() == this.keybind ? 1.0F : 0.0F);
      float var11 = smoothstep(clamp(var8, 0.0F, 1.0F));
      float var12 = smoothstep(clamp(var6, 0.0F, 1.0F));
      float var13 = (1.0F - var12) * 3.0F * var5;
      var1.text(var2, var3 + var13, 11.0F, var1.localize(this.keybind.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var11), 500, var5, var6);
      String var14 = var1.localize(KeyInput.name(this.keybind.get()));
      String var15 = var1.bindingSetting() == this.keybind ? "..." : var14;
      float var16 = RecoveredMzClass.forWeight(500).getWidth(var14, 10.0F * var5);
      float var17 = Math.max(16.0F * var5, var16 + 8.0F * var5);
      float var18 = 0.9F + 0.1F * var12;
      float var19 = var17 * var18;
      float var20 = var2 + var4 - var19;
      float var21 = var3 - var5 + var13;
      int var22 = this.keybind.get() != -1 ? 1 : 0;
      int var23 = var22 != 0 ? 16777215 : 100663295;
      int var24 = var22 != 0 ? var1.accentColor() : 184549375;
      int var25 = var22 != 0 ? 352321535 : 234881023;
      int var26 = var22 != 0 ? RecoveredUxClass.alpha(var1.accentColor(), 0.18F) : 234881023;
      int var27 = -1191182337;
      int var28 = var22 != 0 ? -15855859 : -1191182337;
      int var29 = RecoveredUxClass.mixColor(var23, var24, var11);
      int var30 = RecoveredUxClass.mixColor(var25, var26, var11);
      int var31 = RecoveredUxClass.mixColor(var27, var28, var11);
      if (var10 > 0.02F) {
         var30 = RecoveredUxClass.mixColor(var30, var1.accentColor(), var10 * (0.18F + 0.32F * var11));
         var29 = RecoveredUxClass.mixColor(var29, var1.accentColor(), var10 * 0.08F);
      }

      RecoveredMfClass.rect(var20, var21, var19, 16.0F * var5)
         .color(RecoveredUxClass.alpha(var29, var6))
         .border(Math.max(0.5F, var5), RecoveredUxClass.alpha(var30, var6))
         .radius(4.0F * var5)
         .draw();
      float var32 = RecoveredMzClass.forWeight(500).getWidth(var15, 10.0F * var5);
      var1.text(var20 + (var19 - var32) * 0.5F, var3 + var5 + var13, 10.0F, var15, var31, 500, var5, var6);
      var1.addHit(RecoveredUoClass.KEYBIND, this.keybind, null, var20, var21 - 2.0F * var5, var19, 20.0F * var5, var7);
   }
}
