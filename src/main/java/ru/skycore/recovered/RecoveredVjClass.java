package ru.skycore.recovered;

import ru.skycore.setting.StringSetting;

public final class RecoveredVjClass extends RecoveredUyClass {
   private final StringSetting string;

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = var1.motionNamed("string:" + System.identityHashCode(this.string), var1.editingString() == this.string ? 1.0F : 0.0F);
      var1.text(var2, var3, 11.0F, var1.localize(this.string.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      float var10 = var3 + 20.0F * var5;
      RecoveredMfClass.rect(var2, var10, var4, 28.0F * var5)
         .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(67108863, RecoveredUxClass.mixColor(704643071, 100663295, var8), var9), var6))
         .border(Math.max(0.5F, var5), RecoveredUxClass.alpha(234881023, var6))
         .radius(4.0F * var5)
         .draw();
      String var11 = var1.editingString() == this.string ? var1.stringBuffer() : this.string.get();
      var1.text(
         var2 + 10.0F * var5,
         var10 + 8.0F * var5,
         10.0F,
         var11.isEmpty() ? "..." : var11,
         var11.isEmpty() ? var1.tertiaryColor() : RecoveredUxClass.mixColor(var1.secondaryColor(), var1.primaryColor(), var8),
         500,
         var5,
         var6
      );
      var1.addHit(RecoveredUoClass.STRING, this.string, null, var2, var10, var4, 28.0F * var5, var7);
   }

   public RecoveredVjClass(StringSetting var1) {
      super(var1);
      this.string = var1;
   }

   @Override
   public float rawHeight() {
      return 50.0F;
   }
}
