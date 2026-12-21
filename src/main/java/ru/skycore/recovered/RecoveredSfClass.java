package ru.skycore.recovered;

public class RecoveredSfClass {
   public RecoveredSbClass capeStyle;
   public int gravity;
   public int heightMultiplier;
   public RecoveredSaClass capeMovement;
   public int straveMultiplier;
   public RecoveredSeClass windMode = RecoveredSeClass.NONE;

   public RecoveredSfClass() {
      this.capeStyle = RecoveredSbClass.SMOOTH;
      this.capeMovement = RecoveredSaClass.BASIC_SIMULATION;
      this.gravity = 25;
      this.heightMultiplier = 6;
      this.straveMultiplier = 2;
   }
}
