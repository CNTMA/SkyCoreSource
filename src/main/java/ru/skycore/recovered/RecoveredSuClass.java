package ru.skycore.recovered;

import java.util.ArrayDeque;
import java.util.Deque;

public final class RecoveredSuClass {
   private boolean executeBeforeMovement;
   private int stopTicks;
   private final Deque<Runnable> endTick;
   private Runnable current;
   private final Deque<Runnable> actions = new ArrayDeque<>();

   public void clear() {
      this.actions.clear();
      this.endTick.clear();
      this.current = null;
      this.stopTicks = 0;
      this.executeBeforeMovement = false;
   }

   public void drainWithoutStop() {
      this.tickEnd();
      if (this.current != null) {
         Runnable var1 = this.current;
         this.current = null;
         var1.run();
      }

      Runnable var5;
      while ((var5 = this.actions.pollFirst()) != null) {
         var5.run();
      }

      this.clear();
   }

   public boolean isStopping() {
      return this.stopTicks > 0;
   }

   private void execute() {
      this.endTick.addLast(this.current);
      this.current = null;
   }

   public void beforeMovement() {
      if (this.executeBeforeMovement) {
         this.executeBeforeMovement = false;
         this.execute();
      }
   }

   public void tickEnd() {
      Runnable var1;
      while ((var1 = this.endTick.pollFirst()) != null) {
         var1.run();
      }
   }

   public void cancelAction(Runnable var1) {
      if (var1 != null) {
         this.actions.removeIf(var1xx -> var1xx == var1);
         this.endTick.removeIf(var1xx -> var1xx == var1);
         if (this.current == var1) {
            this.current = null;
            this.executeBeforeMovement = false;
         }

         if (this.current == null && this.actions.isEmpty() && this.endTick.isEmpty()) {
            this.stopTicks = 0;
            this.executeBeforeMovement = false;
         }
      }
   }

   public void submit(Runnable var1) {
      this.actions.addLast(var1);
   }

   public void submitUrgent(Runnable var1) {
      if (this.current != null && !this.executeBeforeMovement) {
         this.actions.addFirst(this.current);
         this.current = var1;
      } else {
         this.actions.addFirst(var1);
      }
   }

   public boolean isBusy() {
      return this.current != null || !this.actions.isEmpty() || !this.endTick.isEmpty();
   }

   public void tickStart() {
      int var1 = this.stopTicks > 0 ? 1 : 0;
      if (var1 != 0) {
         this.stopTicks--;
      }

      if (this.executeBeforeMovement) {
         this.executeBeforeMovement = false;
         this.execute();
      } else {
         if (this.current == null) {
            this.current = this.actions.pollFirst();
         }

         if (this.current != null) {
            if (var1 == 0) {
               this.stopTicks = 2;
            } else {
               this.stopTicks = Math.max(this.stopTicks, 2);
               this.executeBeforeMovement = true;
            }
         }
      }
   }

   public RecoveredSuClass() {
      this.endTick = new ArrayDeque<>();
   }
}
