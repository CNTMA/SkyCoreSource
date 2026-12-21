package ru.skycore.recovered;

public class RecoveredSdClass {
   public static final String DEFAULT_CAPE_TEXTURE = "skycore:textures/cape.png";
   public static RecoveredSdClass INSTANCE;
   public static RecoveredSfClass config = new RecoveredSfClass();

   public RecoveredSdClass() {
   }

   public RecoveredSdClass start() {
      INSTANCE = this;
      config = new RecoveredSfClass();
      return this;
   }
}
