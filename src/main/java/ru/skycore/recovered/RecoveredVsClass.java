package ru.skycore.recovered;

import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.Setting;
import ru.skycore.setting.StringSetting;

public interface RecoveredVsClass {
   int surfaceColor();

   default void description(float var1, float var2, float var3, String var4, int var5, float var6, float var7) {
      if (var4 != null && !var4.isBlank()) {
         String[] var8 = var4.trim().split("\\s+");
         StringBuilder var9 = new StringBuilder();
         int var10 = 0;

         for (String var14 : var8) {
            String var15 = var9.length() == 0 ? var14 : var9 + " " + var14;
            if (!(RecoveredMzClass.forWeight(400).getWidth(var15, 10.0F * var6) <= var3) && var9.length() != 0) {
               this.text(var1, var2 + var10 * 12.0F * var6, 10.0F, var9.toString(), var5, 400, var6, var7);
               if (++var10 >= 2) {
                  return;
               }

               var9.setLength(0);
               var9.append(var14);
            } else {
               if (var9.length() > 0) {
                  var9.append(' ');
               }

               var9.append(var14);
            }
         }

         if (var10 < 2 && var9.length() > 0) {
            String var19 = var9.toString();

            while (RecoveredMzClass.forWeight(400).getWidth(var19, 10.0F * var6) > var3 && var19.length() > 3) {
               var19 = var19.substring(0, var19.length() - 2);
            }

            if (!var19.equals(var9.toString())) {
               var19 = var19 + "…";
            }

            this.text(var1, var2 + var10 * 12.0F * var6, 10.0F, var19, var5, 400, var6, var7);
         }
      }
   }

   int quaternaryColor();

   default int settingDescriptionColor(float var1) {
      return RecoveredVqClass.mixColor(this.tertiaryColor(), this.secondaryColor(), var1);
   }

   default int settingTrackColor(float var1) {
      return RecoveredVqClass.mixColor(this.fieldActiveColor(), this.trackColor(), var1);
   }

   KeybindSetting bindingSetting();

   default void clippedText(float var1, float var2, float var3, float var4, float var5, String var6, int var7, int var8, float var9, float var10) {
      RecoveredMfClass.pushScissor(var1, var2 - 2.0F * var9, Math.max(0.0F, var3), Math.max(0.0F, var4));

      try {
         this.text(var1, var2, var5, var6, var7, var8, var9, var10);
      } finally {
         RecoveredMfClass.popScissor();
      }
   }

   float motionNamed(String var1, float var2);

   void toggleDropdown(Setting<?> var1);

   void triggerPulse(Object var1);

   default void text(float var1, float var2, float var3, String var4, int var5, int var6, float var7, float var8) {
      RecoveredMfClass.text(var1, var2, var3 * var7, var4).font(RecoveredMzClass.forWeight(var6)).color(RecoveredVqClass.alpha(var5, var8)).draw();
   }

   default int settingFieldColor(float var1) {
      return RecoveredVqClass.mixColor(this.fieldColor(), this.fieldActiveColor(), var1);
   }

   int primaryColor();

   StringSetting editingString();

   void addHit(RecoveredUoClass var1, Object var2, String var3, float var4, float var5, float var6, float var7, Object var8);

   default int settingTitleColor(float var1) {
      return RecoveredVqClass.mixColor(this.secondaryColor(), this.primaryColor(), var1);
   }

   int fieldActiveColor();

   int trackColor();

   int tertiaryColor();

   boolean transparentStyle();

   boolean dropdownOpen(Setting<?> var1);

   int accentColor();

   float motion(Object var1, float var2);

   default void iconText(float var1, float var2, float var3, String var4, int var5, float var6, float var7) {
      RecoveredMfClass.text(var1, var2 - 5.5F * var6, var3 * var6, var4)
         .font(RecoveredMzClass.clickGuiIcons())
         .color(RecoveredVqClass.alpha(var5, var7))
         .draw();
   }

   String localize(String var1);

   float pulse(Object var1);

   int secondaryColor();

   int elevatedColor();

   default int settingSecondaryValueColor(float var1) {
      return RecoveredVqClass.mixColor(this.quaternaryColor(), this.secondaryColor(), var1);
   }

   int fieldColor();

   String stringBuffer();

   default int settingValueColor(float var1) {
      return RecoveredVqClass.mixColor(this.tertiaryColor(), this.primaryColor(), var1);
   }
}
