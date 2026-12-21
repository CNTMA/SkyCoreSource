package ru.skycore.setting;

import java.util.Arrays;
import java.util.List;

public final class ModeSetting extends Setting<String> {
   private final List<String> modes;

   private boolean contains(String var1) {
      return this.find(var1) != null;
   }

   private String find(String var1) {
      if (var1 == null) {
         return null;
      }

      for (String var3 : this.modes) {
         if (var3.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      if (var1.equalsIgnoreCase("Siyanie") || var1.equalsIgnoreCase("Сияние")) {
         for (String var8 : this.modes) {
            if (var8.equalsIgnoreCase("Aurora")) {
               return var8;
            }
         }
      }

      return null;
   }

   public ModeSetting(String var1, String var2, String... var3) {
      super(var1, var2);
      if (var3 != null && var3.length != 0) {
         this.modes = List.copyOf(Arrays.asList(var3));
         if (this.modes.isEmpty()) {
            throw new IllegalArgumentException("Mode list cannot be empty");
         }

         if (!this.contains(var2)) {
            throw new IllegalArgumentException("Default mode is not declared: " + var2);
         }

         super.set(this.find(var2));
      } else {
         throw new IllegalArgumentException("Mode list cannot be empty");
      }
   }

   public List<String> getModes() {
      return this.modes;
   }

   public void set(String var1) {
      String var2 = this.find(var1);
      if (var2 != null) {
         super.set(var2);
      }
   }

   public void cycle(int var1) {
      if (var1 != 0) {
         int var2 = this.modes.indexOf(this.get());
         int var3 = Math.floorMod(var2 + Integer.signum(var1), this.modes.size());
         super.set(this.modes.get(var3));
      }
   }

   public boolean is(String var1) {
      return var1 != null && this.get().equalsIgnoreCase(var1);
   }
}
