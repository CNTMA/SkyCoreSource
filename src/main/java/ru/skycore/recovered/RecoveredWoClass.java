package ru.skycore.recovered;

import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import ru.skycore.client.SkycoreClient;
import ru.skycore.config.MacroManager;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.input.KeyInput;
import ru.skycore.module.combat.ArrowSwapModule;
import ru.skycore.module.combat.AutoSwapModule;
import ru.skycore.module.combat.AutoTotemModule;
import ru.skycore.module.misc.AutoAcceptModule;
import ru.skycore.module.misc.ReallyWorldHelperModule;
import ru.skycore.module.player.ClickPearlModule;

public final class RecoveredWoClass {
   private final RecoveredSuClass queue = new RecoveredSuClass();
   public static final RecoveredWoClass INSTANCE = new RecoveredWoClass();

   private void onMouse(MouseInputEvent var1) {
      if (var1.pressed() && var1.client().gui.screen() == null) {
         int var2 = 1000 + var1.button().button();
         if (!KeyInput.isPrimaryMouseButton(var2)
            && !ClickPearlModule.INSTANCE.isBusy()
            && !ArrowSwapModule.INSTANCE.isBusy()
            && (!ClickPearlModule.INSTANCE.isEnabled() || var2 != ClickPearlModule.INSTANCE.clickKey.get())
            && (!ArrowSwapModule.INSTANCE.isEnabled() || ArrowSwapModule.INSTANCE.swapKey.get() == -1 || var2 != ArrowSwapModule.INSTANCE.swapKey.get())) {
            this.queueMacro(var2);
         }
      }
   }

   private void onKey(KeyInputEvent var1) {
      if (var1.pressed() && var1.client().gui.screen() == null && !(var1.client().gui.screen() instanceof ChatScreen)) {
         int var2 = var1.key().key();
         if (var2 != 0
            && var2 != 256
            && !ClickPearlModule.INSTANCE.isBusy()
            && !ArrowSwapModule.INSTANCE.isBusy()
            && (!ClickPearlModule.INSTANCE.isEnabled() || var2 != ClickPearlModule.INSTANCE.clickKey.get())
            && (!ArrowSwapModule.INSTANCE.isEnabled() || ArrowSwapModule.INSTANCE.swapKey.get() == -1 || var2 != ArrowSwapModule.INSTANCE.swapKey.get())) {
            this.queueMacro(var2);
         }
      }
   }

   public static void releaseScheduled(Runnable var0) {
      INSTANCE.queue.cancelAction(var0);
   }

   public static void init() {
   }

   public static void beforeMovement() {
      INSTANCE.queue.beforeMovement();
   }

   private void runCommand(String var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.getConnection() != null) {
         String var3 = var1 == null ? "" : var1.trim();
         if (!var3.isEmpty()) {
            String var4 = SkycoreClient.commands() != null ? SkycoreClient.commands().getPrefix() : ".";
            if (var4 != null && !var4.isEmpty() && var3.startsWith(var4)) {
               SkycoreClient.commands().tryExecute(var3);
            } else if (var3.startsWith("/")) {
               var2.player.connection.sendCommand(var3.substring(1).trim());
            } else {
               var2.player.connection.sendChat(var3);
            }
         }
      }
   }

   private void queueMacro(int var1) {
      ArrayList var2 = new ArrayList();

      for (MacroManager.Macro var4 : SkycoreClient.macros().getMacros()) {
         if (var4.keyCode() == var1) {
            String var5 = var4.text();
            if (var5 != null && !var5.isEmpty()) {
               var2.add(var5);
            }
         }
      }

      if (!var2.isEmpty()) {
         for (Object recoveredElement93 : var2) {
            String var10 = (String)recoveredElement93;
            if (RecoveredXsClass.needsSkycoreActionStop()) {
               this.queue.submit(() -> this.runCommand(var10));
            } else {
               this.runCommand(var10);
            }
         }
      }
   }

   public static void onClientTickStart() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player == null || var0.level == null) {
         cancel();
      } else if (!RecoveredXsClass.needsSkycoreActionStop()) {
         INSTANCE.queue.drainWithoutStop();
      } else {
         INSTANCE.queue.tickStart();
      }
   }

   private RecoveredWoClass() {
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
   }

   public static void scheduleUrgent(Runnable var0) {
      if (RecoveredXsClass.needsSkycoreActionStop()) {
         INSTANCE.queue.submitUrgent(var0);
      } else {
         var0.run();
      }
   }

   public static void schedule(Runnable var0) {
      if (RecoveredXsClass.needsSkycoreActionStop()) {
         INSTANCE.queue.submit(var0);
      } else {
         var0.run();
      }
   }

   public static boolean isBlockingSprint() {
      return needsSprintReset();
   }

   public static boolean needsSprintReset() {
      return RecoveredXsClass.needsSkycoreActionStop() && INSTANCE.queue.isStopping();
   }

   public static void onClientTickEnd() {
      INSTANCE.queue.tickEnd();
   }

   public static void cancel() {
      INSTANCE.queue.clear();
      ClickPearlModule.INSTANCE.cancelPendingAction();
      ArrowSwapModule.INSTANCE.cancelPendingAction();
      AutoSwapModule.INSTANCE.cancelPendingAction();
      ReallyWorldHelperModule.INSTANCE.cancelPendingAction();
      AutoAcceptModule.INSTANCE.cancelPendingAction();
      SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(AutoTotemModule::cancelPendingAction);
   }
}
