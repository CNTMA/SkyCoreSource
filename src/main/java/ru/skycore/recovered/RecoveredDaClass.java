package ru.skycore.recovered;

public final class RecoveredDaClass {
   private Object correctionOwner;
   private float pitch;
   public static final int CRYSTAL_AURA_PRIORITY = 3000;
   private float yaw;
   private int ownerPriority = Integer.MIN_VALUE;
   private int correctionPriority = Integer.MIN_VALUE;
   private static final RecoveredDaClass INSTANCE = new RecoveredDaClass();
   private Object owner;
   private boolean freeCorrection;

   public float getPitch() {
      return this.pitch;
   }

   public boolean shouldSyncMotion() {
      return this.owner != null;
   }

   public static RecoveredDaClass get() {
      return INSTANCE;
   }

   public void requestCorrection(Object var1, int var2, boolean var3) {
      if (var1 != null && (this.correctionOwner == var1 || this.correctionOwner == null || var2 >= this.correctionPriority)) {
         this.correctionOwner = var1;
         this.correctionPriority = var2;
         this.freeCorrection = var3;
      }
   }

   public void release(Object var1) {
      if (var1 != null) {
         if (this.owner == var1) {
            this.owner = null;
            this.ownerPriority = Integer.MIN_VALUE;
         }

         this.clearCorrection(var1);
      }
   }

   public float getYaw() {
      return this.yaw;
   }

   public boolean isOwnedBy(Object var1) {
      return var1 != null && this.owner == var1;
   }

   public boolean isTakenByHigherPriority(int var1) {
      return this.owner != null && this.ownerPriority > var1;
   }

   public void set(Object var1, int var2, float var3, float var4) {
      if (var1 != null && (this.owner == var1 || this.owner == null || var2 >= this.ownerPriority)) {
         this.owner = var1;
         this.ownerPriority = var2;
         this.yaw = var3;
         this.pitch = var4;
      }
   }

   public void clearCorrection(Object var1) {
      if (var1 != null && this.correctionOwner == var1) {
         this.correctionOwner = null;
         this.correctionPriority = Integer.MIN_VALUE;
         this.freeCorrection = false;
      }
   }

   private RecoveredDaClass() {
   }

   public boolean shouldCorrectMovement(Object var1) {
      return var1 != null && this.correctionOwner == var1 && this.freeCorrection;
   }
}
