package ru.skycore.recovered;

import ru.skycore.setting.Setting;

public abstract class RecoveredVrClass {
   public final Setting<?> setting;

   public abstract void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8);

   public boolean isVisible() {
      return this.setting.isVisible();
   }

   public abstract float rawHeight();

   public Setting<?> setting() {
      return this.setting;
   }

   public final float descriptiveHeight(float var1, float var2) {
      int var3 = this.descriptionLines(var1);
      float var4 = var3 <= 0 ? 14.0F : 16.0F + 12.0F * var3;
      return Math.max(var2, var4);
   }

   public RecoveredVrClass(Setting<?> var1) {
      this.setting = var1;
   }

   public final float height(float var1) {
      return this.rawHeight() * var1;
   }

   public final int descriptionLines(float var1) {
      String var2 = RecoveredUuClass.text(this.setting.getDescription());
      if (var2 != null && !var2.isBlank()) {
         String[] var3 = var2.trim().split("\\s+");
         int var4 = 1;
         StringBuilder var5 = new StringBuilder();

         for (String var9 : var3) {
            String var10 = var5.length() == 0 ? var9 : var5 + " " + var9;
            if (!(RecoveredMzClass.forWeight(400).getWidth(var10, 10.0F) <= var1) && var5.length() != 0) {
               if (var4 < 2) {
                  var4++;
                  var5.setLength(0);
                  var5.append(var9);
               }
            } else {
               if (var5.length() > 0) {
                  var5.append(' ');
               }

               var5.append(var9);
            }
         }

         return Math.min(var4, 2);
      } else {
         return 0;
      }
   }
}
