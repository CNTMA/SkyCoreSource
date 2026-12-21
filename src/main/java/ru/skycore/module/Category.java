package ru.skycore.module;

public enum Category {
   PLAYER("Player"),
   COMBAT("Combat"),
   MISC("Misc"),
   MOVEMENT("Movement"),
   RENDER("Render");

   private final String displayName;

   public String displayName() {
      return this.displayName;
   }

   Category(String nullxx) {
      this.displayName = nullxx;
   }
}
