package ru.skycore.setting;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ModeSetSetting extends Setting<Set<String>> {
   private final List<String> modes;

   private static Set<String> sanitize(List<String> var0, Set<String> var1) {
      if (var0 == null) {
         return Set.of();
      }

      List<String> var2 = List.copyOf(var0);
      LinkedHashSet var3 = new LinkedHashSet();
      if (var1 != null) {
         for (Object recoveredElement18 : var2) {
            String var5 = (String)recoveredElement18;
            if (containsIgnoreCase(var1, var5)) {
               var3.add(var5);
            }
         }
      }

      return Set.copyOf(var3);
   }

   public List<String> getModes() {
      return this.modes;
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

      return null;
   }

   public void toggle(String var1) {
      String var2 = this.find(var1);
      if (var2 != null) {
         LinkedHashSet<String> var3 = new LinkedHashSet<>(this.get());
         if (this.isSelected(var2)) {
            var3.removeIf(var1x -> var1x.equalsIgnoreCase(var2));
         } else {
            var3.add(var2);
         }

         this.set(var3);
      }
   }

   public void set(Set<String> var1) {
      LinkedHashSet var2 = new LinkedHashSet();
      if (var1 != null) {
         for (String var4 : this.modes) {
            if (containsIgnoreCase(var1, var4)) {
               var2.add(var4);
            }
         }
      }

      super.set(Set.copyOf(var2));
   }

   public boolean isSelected(String var1) {
      if (var1 == null) {
         return false;
      }

      for (String var3 : this.get()) {
         if (var3.equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }

   private static boolean containsIgnoreCase(Set<String> var0, String var1) {
      for (String var3 : var0) {
         if (var3 != null && var3.equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }

   public ModeSetSetting(String var1, List<String> var2, Set<String> var3) {
      super(var1, sanitize(var2, var3));
      if (var2 == null) {
         throw new IllegalArgumentException("Mode list cannot be null");
      }

      this.modes = List.copyOf(var2);
      this.set(var3);
   }
}
