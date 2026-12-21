package ru.skycore.recovered;

import ru.skycore.setting.ModeSetting;

public final class RecoveredVgClass extends RecoveredUyClass {
   private final ModeSetting mode;

   @Override
   public float rawHeight() {
      return RecoveredVfClass.rawHeight(this.mode.getModes());
   }

   public RecoveredVgClass(ModeSetting var1) {
      super(var1);
      this.mode = var1;
   }

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      var1.text(var2, var3, 11.0F, var1.localize(this.mode.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      RecoveredVfClass.render(var1, this.mode, null, var2, var3 + 22.0F * var5, var4, var5, var6, var7, var8);
   }
}
