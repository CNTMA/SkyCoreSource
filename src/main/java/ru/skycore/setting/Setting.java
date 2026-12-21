package ru.skycore.setting;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public class Setting<T> {
   private final String description;
   private final T defaultValue;
   private T value;
   private final String name;
   private BooleanSupplier visibleWhen = () -> true;

   public String getName() {
      return this.name;
   }

   public T get() {
      return this.value;
   }

   public T getDefault() {
      return this.defaultValue;
   }

   public boolean isVisible() {
      return this.visibleWhen.getAsBoolean();
   }

   public Setting<T> visibleWhen(BooleanSupplier var1) {
      this.visibleWhen = var1 == null ? () -> true : var1;
      return this;
   }

   public void set(T var1) {
      this.value = var1;
   }

   public Setting(String var1, String var2, T var3) {
      this.name = Objects.requireNonNull(var1);
      this.description = var2 == null ? "" : var2;
      this.defaultValue = var3;
      this.value = var3;
   }

   public String getDescription() {
      if (!this.description.isBlank()) {
         return this.description;
      } else if (this instanceof BooleanSetting) {
         return "Toggle " + this.name + ".";
      } else if (this instanceof NumberSetting) {
         return "Adjust " + this.name + ".";
      } else if (this instanceof ModeSetting) {
         return "Choose " + this.name + ".";
      } else if (this instanceof ModeSetSetting) {
         return "Choose one or more " + this.name + " options.";
      } else if (this instanceof StringSetting) {
         return "Enter " + this.name + ".";
      } else if (this instanceof ColorSetting) {
         return "Choose " + this.name + ".";
      } else if (this instanceof KeybindSetting) {
         return "Press a key for " + this.name + ".";
      } else {
         return this instanceof ActionSetting ? "Run " + this.name + "." : "Configure this option.";
      }
   }

   public Setting(String var1, T var2) {
      this(var1, "", var2);
   }

   public void reset() {
      this.value = this.defaultValue;
   }
}
