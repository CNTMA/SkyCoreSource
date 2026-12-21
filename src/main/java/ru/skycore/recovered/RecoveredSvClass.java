package ru.skycore.recovered;

public final class RecoveredSvClass {
   private boolean waitingForSprintSync;
   private boolean suppressSprint;
   private boolean attackedThisTick;

   public RecoveredSvClass() {
   }

   public void tick() {
      this.attackedThisTick = false;
      this.suppressSprint = false;
   }

   public boolean canAttack() {
      return !this.attackedThisTick && !this.waitingForSprintSync;
   }

   public void attacked() {
      this.attackedThisTick = true;
   }

   public boolean suppressSprint() {
      return this.suppressSprint;
   }

   public boolean prepareSprintReset(boolean var1, boolean var2, boolean var3) {
      this.suppressSprint = var1 && var2 && !this.attackedThisTick;
      if (this.suppressSprint && var3) {
         this.waitingForSprintSync = true;
         return true;
      } else {
         return false;
      }
   }

   public void sprintSynchronized() {
      this.waitingForSprintSync = false;
   }

   public void reset() {
      this.attackedThisTick = false;
      this.waitingForSprintSync = false;
      this.suppressSprint = false;
   }

   public boolean attackedThisTick() {
      return this.attackedThisTick;
   }
}
