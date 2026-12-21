package ru.skycore.recovered;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class RecoveredMhClass {
   private static DeltaTracker deltaTracker;
   private static boolean active;
   private static GuiGraphicsExtractor extractor;

   public static GuiGraphicsExtractor currentGuiGraphicsExtractor() {
      return extractor;
   }

   private RecoveredMhClass() {
   }

   public static void enter2D(GuiGraphicsExtractor var0, DeltaTracker var1) {
      active = true;
      extractor = var0;
      deltaTracker = var1;
   }

   public static boolean isIn2D() {
      return active;
   }

   public static DeltaTracker currentDeltaTracker() {
      return deltaTracker;
   }

   public static void exit2D() {
      active = false;
      extractor = null;
      deltaTracker = null;
   }
}
