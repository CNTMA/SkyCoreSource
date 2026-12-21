package ru.skycore.recovered;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

public final class RecoveredCyClass {
   public static final int EXPLODED = -2;
   private int expected;
   public static final int GLOWSTONE_CLICKS_PER_TICK = 10;
   private int deadline;
   public static final int PLACED = -1;
   private BlockPos position;

   public RecoveredCyClass() {
   }

   public static RecoveredCyClass.Action nextAction(int var0, boolean var1, boolean var2, boolean var3) {
      if (var0 >= 4) {
         return RecoveredCyClass.Action.DETONATE;
      } else if (var0 > 0 && !var2 && var3) {
         return RecoveredCyClass.Action.DETONATE;
      } else if (var2) {
         return RecoveredCyClass.Action.CHARGE_OFFHAND;
      } else {
         return var1 ? RecoveredCyClass.Action.CHARGE_MAIN : RecoveredCyClass.Action.WAIT;
      }
   }

   public static int chargeBurst(IntSupplier var0, BooleanSupplier var1) {
      return chargeBurst(10, var0, var1);
   }

   public static int chargeBurst(int var0, int var1, IntSupplier var2, BooleanSupplier var3) {
      int var4 = 0;

      for (int var5 = Math.min(10, var0); var4 < var5; var4++) {
         int var6 = var2.getAsInt();
         if (var6 < 0 || var6 >= Math.clamp(var1, 1, 4) || !var3.getAsBoolean()) {
            break;
         }
      }

      return var4;
   }

   public static int actionBudget(boolean var0, int var1, boolean var2) {
      return var0 && var1 == 0 && !var2 ? 3 : 1;
   }

   public void begin(BlockPos var1, int var2, int var3, int var4) {
      this.position = var1.immutable();
      this.expected = var2;
      this.deadline = var3 + var4;
   }

   public static int chargeBurst(int var0, IntSupplier var1, BooleanSupplier var2) {
      return chargeBurst(var0, 4, var1, var2);
   }

   public BlockPos position() {
      return this.position;
   }

   public void reset() {
      this.position = null;
   }

   public RecoveredCyClass.Status poll(int var1, boolean var2, int var3) {
      if (this.position == null) {
         return RecoveredCyClass.Status.READY;
      } else {
         int var4 = this.expected == -2 ? (var1 < 0 ? 1 : 0) : (var1 >= 0 && (this.expected == -1 || var1 > this.expected) ? 1 : 0);
         if (var4 != 0 && !var2) {
            this.reset();
            return RecoveredCyClass.Status.READY;
         } else {
            return var3 < this.deadline ? RecoveredCyClass.Status.WAITING : RecoveredCyClass.Status.TIMED_OUT;
         }
      }
   }

   public enum Action {
      WAIT(InteractionHand.MAIN_HAND),
      CHARGE_MAIN(InteractionHand.MAIN_HAND),
      DETONATE(InteractionHand.MAIN_HAND),
      CHARGE_OFFHAND(InteractionHand.OFF_HAND);

      private final InteractionHand hand;

      public InteractionHand hand() {
         return this.hand;
      }

      Action(InteractionHand nullxx) {
         this.hand = nullxx;
      }
   }

   public enum Status {
      TIMED_OUT,
      READY,
      WAITING;

      Status() {
      }
   }
}
