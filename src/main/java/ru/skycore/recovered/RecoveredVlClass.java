package ru.skycore.recovered;

public enum RecoveredVlClass {
   COSMETIC_PREVIEW_EQUIP,
   MULTI,
   PICKER_ALPHA,
   COSMETIC_PREVIEW_CLOSE,
   WINDOW,
   MODULE_BIND,
   MODE,
   PICKER_SV,
   COLOR,
   CATEGORY,
   SEARCH,
   NUMBER,
   PICKER_HEX,
   COSMETIC_PREVIEW_ROTATE,
   THEME_SLOT,
   THEME_NAME,
   PICKER,
   BOOLEAN,
   STRING,
   KEYBIND,
   MODULE,
   COSMETIC,
   COSMETIC_NAV,
   PICKER_HUE,
   BUTTON,
   THEME_ADD,
   THEME,
   LOGO,
   HEADER;

   RecoveredVlClass() {
   }

   public boolean isPicker() {
      return this == PICKER || this == PICKER_SV || this == PICKER_HUE || this == PICKER_ALPHA || this == PICKER_HEX;
   }
}
