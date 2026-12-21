package ru.skycore.module.misc;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Objective;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.setting.DoubleSetting;

public final class AutoJoinerModule extends Module {
   private static final int PAGE_SIZE = 32;
   public static final AutoJoinerModule INSTANCE = new AutoJoinerModule();
   private int waitTicks;
   private int initialMenuId;
   private int pendingPageClicks;
   private static final int STAGE_TIMEOUT = 40;
   private AutoJoinerModule.Stage stage;
   private int stageTicks;
   private final DoubleSetting grief = this.add(new DoubleSetting("Grief", 5.0, 1.0, 76.0, 1.0));
   private static final int GRIEF_CLICKS_PER_TICK = 5;
   private static final Pattern GRIEF_NUMBER = Pattern.compile("ГРИФ\\s*#?\\s*(\\d+)");
   private static final int SERVER_SELECTOR_SLOT = 22;

   private static AbstractContainerMenu selectorMenu(Minecraft var0) {
      AbstractContainerMenu var1 = var0.player.containerMenu;
      return var1 == var0.player.inventoryMenu ? null : var1;
   }

   private void selectGrief(Minecraft var1) {
      AbstractContainerMenu var2 = selectorMenu(var1);
      if (var2 != null && var2.containerId != this.initialMenuId) {
         int var3 = selectorSlotCount(var2);
         if (containsGriefEntries(var2, var3)) {
            if (this.pendingPageClicks > 0) {
               int var11 = findNextPageArrow(var2, var3);
               if (var11 != -1) {
                  this.click(var1, var2, var11);
                  this.pendingPageClicks--;
                  this.stageTicks = 0;
                  this.waitTicks = 0;
               }
            } else {
               String var4 = "ГРИФ #" + this.targetGrief() + " (1.21.11)";
               int var5 = -1;

               for (int var6 = 0; var6 < var3; var6++) {
                  ItemStack var7 = var2.getSlot(var6).getItem();
                  if (!var7.isEmpty()) {
                     if (var7.getHoverName().getString().equalsIgnoreCase(var4)) {
                        this.clickGrief(var1, var2, var6);
                        return;
                     }

                     if (var7.is(Items.PLAYER_HEAD) && var7.getCount() == this.targetGrief()) {
                        var5 = var6;
                     }
                  }
               }

               if (var5 != -1) {
                  this.clickGrief(var1, var2, var5);
               }
            }
         }
      }
   }

   private void closeSelector(Minecraft var1) {
      if (var1.player.containerMenu != var1.player.inventoryMenu) {
         var1.player.closeContainer();
      }
   }

   private static boolean containsGriefEntries(AbstractContainerMenu var0, int var1) {
      for (int var2 = 0; var2 < var1; var2++) {
         ItemStack var3 = var0.getSlot(var2).getItem();
         if (!var3.isEmpty() && (var3.is(Items.PLAYER_HEAD) || normalizedName(var3).contains("ГРИФ #"))) {
            return true;
         }
      }

      return false;
   }

   private void clickGrief(Minecraft var1, AbstractContainerMenu var2, int var3) {
      for (int var4 = 0; var4 < 5; var4++) {
         this.click(var1, var2, var3);
      }

      this.stageTicks = 0;
      this.waitTicks = 0;
   }

   private void openCompass(Minecraft var1) {
      if (var1.player.containerMenu == var1.player.inventoryMenu) {
         int var2 = -1;

         for (int var3 = 0; var3 < 9; var3++) {
            if (var1.player.getInventory().getItem(var3).is(Items.COMPASS)) {
               var2 = var3;
               break;
            }
         }

         if (var2 == -1) {
            RecoveredQqClass.displayError("Компас не найден в хотбаре");
            this.setEnabled(false);
         } else {
            var1.player.getInventory().setSelectedSlot(var2);
            var1.gameMode.useItem(var1.player, InteractionHand.MAIN_HAND);
            this.setStage(AutoJoinerModule.Stage.SELECT_DYNAMITE, 0);
         }
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.gameMode != null) {
         if (this.currentGrief(var1) == this.targetGrief()) {
            RecoveredQqClass.displayInfo("Выполнен вход на ГРИФ #" + this.targetGrief());
            this.setEnabled(false);
         } else if (this.waitTicks > 0) {
            this.waitTicks--;
         } else {
            if (++this.stageTicks > 40) {
               this.closeSelector(var1);
               this.restart();
            }

            switch (this.stage) {
               case SELECT_GRIEF:
                  this.openCompass(var1);
                  break;
               case OPEN_COMPASS:
                  this.selectDynamite(var1);
                  break;
               case SELECT_DYNAMITE:
                  this.selectGrief(var1);
            }
         }
      }
   }

   private int currentGrief(Minecraft var1) {
      for (Objective var3 : var1.level.getScoreboard().getObjectives()) {
         int var4 = griefNumber(var3.getDisplayName().getString());
         if (var4 > 0) {
            return var4;
         }
      }

      return -1;
   }

   private void click(Minecraft var1, AbstractContainerMenu var2, int var3) {
      var1.gameMode.handleContainerInput(var2.containerId, var3, 0, ContainerInput.PICKUP, var1.player);
   }

   private static int findNextPageArrow(AbstractContainerMenu var0, int var1) {
      int var2 = -1;

      for (int var3 = 0; var3 < var1; var3++) {
         ItemStack var4 = var0.getSlot(var3).getItem();
         if (var4.is(Items.ARROW)) {
            var2 = var3;
            String var5 = normalizedName(var4);
            if (var5.contains("ДАЛЕЕ") || var5.contains("ВПЕРЕД") || var5.contains("СЛЕДУЮЩ")) {
               return var3;
            }
         }
      }

      return var2;
   }

   private void restart() {
      this.stage = AutoJoinerModule.Stage.OPEN_COMPASS;
      this.waitTicks = 0;
      this.stageTicks = 0;
      this.pendingPageClicks = 0;
      this.initialMenuId = -1;
   }

   private void setStage(AutoJoinerModule.Stage var1, int var2) {
      this.stage = var1;
      this.waitTicks = var2;
      this.stageTicks = 0;
   }

   private static String normalizedName(ItemStack var0) {
      return normalize(var0.getHoverName().getString());
   }

   private AutoJoinerModule() {
      super("Auto Joiner", "Автоматически заходит на выбранный гриф", Category.MISC);
      this.stage = AutoJoinerModule.Stage.OPEN_COMPASS;
      this.initialMenuId = -1;
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.toUpperCase(Locale.ROOT).replace('Ё', 'Е');
   }

   private static int selectorSlotCount(AbstractContainerMenu var0) {
      int var1 = var0.slots.size();
      return var1 > 36 ? var1 - 36 : var1;
   }

   @Override
   public void onDisable() {
      this.stage = AutoJoinerModule.Stage.OPEN_COMPASS;
      this.waitTicks = 0;
      this.stageTicks = 0;
      this.pendingPageClicks = 0;
      this.initialMenuId = -1;
   }

   @Override
   public void onEnable() {
      this.restart();
   }

   private void selectDynamite(Minecraft var1) {
      AbstractContainerMenu var2 = selectorMenu(var1);
      if (var2 != null && var2.slots.size() > 22) {
         int var3 = -1;
         int var4 = selectorSlotCount(var2);

         for (int var5 = 0; var5 < var4; var5++) {
            if (var2.getSlot(var5).getItem().is(Items.CRAFTING_TABLE)) {
               var3 = var5;
               break;
            }
         }

         if (var3 != -1) {
            this.initialMenuId = var2.containerId;
            this.click(var1, var2, var3);
            this.pendingPageClicks = Math.max(0, (this.targetGrief() - 1) / 32);
            this.setStage(AutoJoinerModule.Stage.SELECT_GRIEF, 2);
         }
      }
   }

   private static int griefNumber(String var0) {
      Matcher var1 = GRIEF_NUMBER.matcher(normalize(var0));
      if (!var1.find()) {
         return -1;
      }

      try {
         return Integer.parseInt(var1.group(1));
      } catch (NumberFormatException var6) {
         return -1;
      }
   }

   private int targetGrief() {
      return this.grief.get().intValue();
   }

   public enum Stage {
      SELECT_GRIEF,
      OPEN_COMPASS,
      SELECT_DYNAMITE;

      Stage() {
      }
   }
}
