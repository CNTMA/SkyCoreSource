package ru.skycore.module.combat;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.Vec2;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredSpClass;
import ru.skycore.recovered.RecoveredSrClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetting;

public final class AutoSwapModule extends Module {
   private final ModeSetting handFirst;
   private long lastSwapAt;
   private AutoSwapModule.Pending pending;
   private boolean hotbarSwapPending;
   private int storedAxeSlot;
   private int movementStopTicks;
   private final BooleanSetting notifications;
   public static final AutoSwapModule INSTANCE = new AutoSwapModule();
   private long attackSpeedChangedAt;
   private final BooleanSetting attackSpeedSwap;
   private boolean hadAttackSpeedRecently;
   private final ModeSetting handSecond;
   private boolean lastAttackSpeedResult;
   private boolean shiftWasDown;
   private long actionGeneration;
   private ItemStack lastOffhandStack;
   private final KeybindSetting swapKeyHead;
   private final ModeSetting headSecond;
   private final BooleanSetting headMode;
   private final ModeSetting headFirst;
   private final BooleanSetting handMode = this.add(new BooleanSetting("Рука", true));
   private AutoSwapModule.TemporarySneakSwap temporarySneakSwap;
   private final KeybindSetting swapKey;
   private static final int STOP_TICKS = 1;
   private int temporarySneakTicks;

   private void scheduleHotbarSwap(int var1) {
      this.hotbarSwapPending = true;
      long var2 = ++this.actionGeneration;
      RecoveredWoClass.schedule(
         () -> {
            if (var2 == this.actionGeneration) {
               this.hotbarSwapPending = false;
               if (this.isEnabled()
                  && this.attackSpeedSwap.get()
                  && !this.emergencyTotemActive()
                  && Minecraft.getInstance().player != null
                  && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()
                  && !RecoveredSrClass.isServerScreen()) {
                  RecoveredQxClass.switchToHotbarSlot(var1);
                  this.lastSwapAt = System.currentTimeMillis();
               }
            }
         }
      );
   }

   private void finishSwap(ItemStack var1) {
      this.lastSwapAt = System.currentTimeMillis();
      if (this.notifications.get() && !var1.isEmpty()) {
         RecoveredQqClass.displayInfo(RecoveredUuClass.format("Swapped to %s", var1.getHoverName().getString()));
      }
   }

   private void beginPending(AutoSwapModule.Pending var1) {
      this.actionGeneration++;
      this.pending = var1;
      this.movementStopTicks = 1;
   }

   @Native
   private void handleAttackSpeedLogic() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      ItemStack var2 = var1.getOffhandItem();
      if (!ItemStack.isSameItemSameComponents(var2, this.lastOffhandStack)) {
         this.lastAttackSpeedResult = this.hasAttackSpeedDescription(var2);
         this.lastOffhandStack = var2.copy();
      }

      long var3 = System.currentTimeMillis();
      if (this.lastAttackSpeedResult) {
         this.hadAttackSpeedRecently = true;
         this.attackSpeedChangedAt = var3;
      } else if (var3 - this.attackSpeedChangedAt >= 500L) {
         this.hadAttackSpeedRecently = false;
      }

      if (this.pending == null
         && !this.hotbarSwapPending
         && this.attackSpeedSwap.get()
         && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()
         && !RecoveredSrClass.isServerScreen()) {
         ItemStack var5 = var1.getMainHandItem();
         int var6 = this.findTaggedHotbarSlot(ItemTags.AXES);
         int var7 = this.findTaggedHotbarSlot(ItemTags.SWORDS);
         if (var5.is(ItemTags.SWORDS) && var2.is(Items.PLAYER_HEAD) && this.lastAttackSpeedResult && var6 >= 0) {
            this.scheduleHotbarSwap(var6);
            this.lastSwapAt = var3;
         } else if (!this.lastAttackSpeedResult && this.hadAttackSpeedRecently && var5.is(ItemTags.AXES) && var7 >= 0) {
            this.storedAxeSlot = var1.getInventory().getSelectedSlot();
            this.scheduleHotbarSwap(var7);
            this.lastSwapAt = var3;
         } else if (this.lastAttackSpeedResult && var5.is(ItemTags.SWORDS) && var6 >= 0 && this.storedAxeSlot >= 0) {
            this.scheduleHotbarSwap(var6);
            this.storedAxeSlot = -1;
            this.lastSwapAt = var3;
         }
      }
   }

   private void handleBind(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && !this.emergencyTotemActive()
         && var2.player != null
         && var2.level != null
         && var2.gui.screen() == null
         && this.pending == null
         && !this.hotbarSwapPending
         && this.temporarySneakSwap == null
         && System.currentTimeMillis() - this.lastSwapAt >= 300L) {
         if (this.handMode.get() && this.swapKey.get() != -1 && var1 == this.swapKey.get()) {
            this.beginPending(AutoSwapModule.Pending.HAND);
         } else if (this.headMode.get() && this.swapKeyHead.get() != -1 && var1 == this.swapKeyHead.get()) {
            this.beginPending(AutoSwapModule.Pending.HEAD);
         }
      }
   }

   private AutoSwapModule() {
      super("Auto Swap", "Swaps configured offhand and helmet items", Category.COMBAT);
      this.headMode = this.add(new BooleanSetting("Голова", false));
      this.swapKey = this.add(new KeybindSetting("Свап (рука)", -1));
      this.handFirst = this.add(new ModeSetting("Свапать с", "Щит", "Щит", "Геплы", "Тотем", "Шар"));
      this.handSecond = this.add(new ModeSetting("Свапать на", "Геплы", "Геплы", "Щит", "Тотем", "Шар"));
      this.swapKeyHead = this.add(new KeybindSetting("Свап (голова)", -1));
      this.headFirst = this.add(new ModeSetting("Свапать с (голова)", "Шар", "Шар", "Шлем"));
      this.headSecond = this.add(new ModeSetting("Свапать на (голова)", "Шлем", "Шлем", "Шар"));
      this.notifications = this.add(new BooleanSetting("Уведомления", true));
      this.attackSpeedSwap = this.add(new BooleanSetting("Свап топора на меч", true));
      this.lastOffhandStack = ItemStack.EMPTY;
      this.storedAxeSlot = -1;
      this.swapKey.visibleWhen(this.handMode::get);
      this.handFirst.visibleWhen(this.handMode::get);
      this.handSecond.visibleWhen(this.handMode::get);
      this.swapKeyHead.visibleWhen(this.headMode::get);
      this.headFirst.visibleWhen(this.headMode::get);
      this.headSecond.visibleWhen(this.headMode::get);
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onPlayerInput);
   }

   private void onMouse(MouseInputEvent var1) {
      if (var1.pressed()) {
         this.handleBind(1000 + var1.button().button());
      }
   }

   public boolean sneakWithNamedItem(String var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && var1 != null
         && !var1.isBlank()
         && var2.player != null
         && var2.level != null
         && var2.gui.screen() == null
         && this.pending == null
         && !this.hotbarSwapPending
         && this.temporarySneakSwap == null
         && this.findInventorySlotByExactName(var1) >= 0) {
         this.hotbarSwapPending = true;
         long var3 = ++this.actionGeneration;
         RecoveredWoClass.schedule(() -> {
            if (var3 == this.actionGeneration) {
               this.hotbarSwapPending = false;
               this.beginTemporarySneakSwap(var1);
            }
         });
         return true;
      } else {
         return false;
      }
   }

   @Native
   private void handleHandSwap() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && !RecoveredSrClass.isServerScreen()) {
         Item var2 = this.itemFor(this.handFirst.get());
         Item var3 = this.itemFor(this.handSecond.get());
         Item var4 = var1.getOffhandItem().is(var2) ? var3 : var2;
         int var5 = this.getInventorySlot(var4);
         if (var5 < 0) {
            this.warnMissing(var4);
         } else {
            int var6 = RecoveredQxClass.toMenuSlot(var5);
            Slot var7 = var1.containerMenu.getSlot(var6);
            ItemStack var8 = var7.getItem().copy();
            RecoveredSrClass.swapHand(var7, InteractionHand.OFF_HAND, false);
            this.finishSwap(var8);
         }
      }
   }

   private boolean emergencyTotemActive() {
      return SkycoreClient.modules().get(AutoTotemModule.class).map(AutoTotemModule::isBusy).orElse(false);
   }

   private int findInventorySlotByExactName(String var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return -1;
      }

      String var3 = var1.trim();

      for (int var4 = 0; var4 < 36; var4++) {
         ItemStack var5 = var2.getInventory().getItem(var4);
         if (!var5.isEmpty() && var5.getHoverName().getString().trim().equalsIgnoreCase(var3)) {
            return var4;
         }
      }

      return -1;
   }

   private boolean hasAttackSpeedDescription(ItemStack var1) {
      if (var1 != null && !var1.isEmpty()) {
         if (var1.getHoverName().getString().contains("Кобры")) {
            return true;
         }

         ItemLore var2 = (ItemLore)var1.get(DataComponents.LORE);
         if (var2 == null) {
            return false;
         }

         for (Component var4 : var2.lines()) {
            String var5 = var4.getString();
            if (var5.contains("Скорости Атаки") || var5.contains("Скорость атаки") || var5.contains("Attack Speed")) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private Item itemFor(String var1) {
      return switch (var1 == null ? "" : var1.toLowerCase(Locale.ROOT)) {
         case "щит" -> Items.SHIELD;
         case "геплы" -> Items.GOLDEN_APPLE;
         case "тотем" -> Items.TOTEM_OF_UNDYING;
         case "шар" -> Items.PLAYER_HEAD;
         case "шлем" -> Items.NETHERITE_HELMET;
         default -> Items.AIR;
      };
   }

   private void beginTemporarySneakSwap(String var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (this.isEnabled() && var3 != null && var2.level != null && !RecoveredSrClass.isServerScreen()) {
         int var4 = this.findInventorySlotByExactName(var1);
         if (var4 >= 0) {
            int var5 = var3.getInventory().getSelectedSlot();
            int var6 = var4 >= 9 ? 1 : 0;
            this.temporarySneakSwap = new AutoSwapModule.TemporarySneakSwap(var4, var5, var6 != 0);
            this.shiftWasDown = var2.options.keyShift.isDown();
            if (var6 != 0) {
               RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(var4), var5, ContainerInput.SWAP, false);
               RecoveredQxClass.syncCurrentPlayItem();
            } else if (var4 != var5) {
               RecoveredQxClass.switchToHotbarSlot(var4);
            }

            var2.options.keyShift.setDown(true);
            this.temporarySneakTicks = 2;
            this.lastSwapAt = System.currentTimeMillis();
         }
      }
   }

   private void onPlayerInput(MovementInputEvent var1) {
      if (this.isEnabled()) {
         if (this.pending != null) {
            Input var2 = var1.keyPresses();
            var1.setMoveVector(Vec2.ZERO);
            var1.setKeyPresses(new Input(false, false, false, false, false, false, var2.sprint()));
         }

         if (this.temporarySneakSwap != null && this.temporarySneakTicks > 0) {
            var1.setShift(true);
         }
      }
   }

   @Override
   public void onDisable() {
      this.cancelPendingAction();
      this.storedAxeSlot = -1;
      this.hadAttackSpeedRecently = false;
      this.lastAttackSpeedResult = false;
      this.lastOffhandStack = ItemStack.EMPTY;
   }

   @Native
   public void onTickNew() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null || var1.level == null || var1.gui.screen() instanceof ChatScreen) {
         this.cancelPendingAction();
      } else if (this.emergencyTotemActive()) {
         this.cancelPendingAction();
      } else if (this.temporarySneakSwap != null) {
         var1.options.keyShift.setDown(true);
         this.temporarySneakTicks--;
         if (this.temporarySneakTicks <= 0) {
            this.finishTemporarySneakSwap();
         }
      } else {
         if (this.movementStopTicks > 0) {
            this.movementStopTicks--;
         }

         if (this.pending != null && this.movementStopTicks == 0 && !RecoveredSpClass.hasPlayerMovement()) {
            long var2 = this.actionGeneration;
            this.movementStopTicks = -1;
            RecoveredWoClass.schedule(() -> {
               if (var2 == this.actionGeneration) {
                  this.flushPendingSwap();
               }
            });
         }

         this.handleAttackSpeedLogic();
      }
   }

   private void handleHelmetSwap() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && !RecoveredSrClass.isServerScreen()) {
         Item var2 = this.itemFor(this.headFirst.get());
         Item var3 = this.itemFor(this.headSecond.get());
         ItemStack var4 = var1.getItemBySlot(EquipmentSlot.HEAD);
         Item var5 = var4.is(var2) ? var3 : var2;
         int var6 = this.getInventorySlot(var5);
         if (var6 < 0) {
            this.warnMissing(var5);
         } else {
            ItemStack var7 = var1.getInventory().getItem(var6).copy();
            RecoveredQxClass.moveToArmor(var6, 5);
            this.finishSwap(var7);
         }
      }
   }

   @Override
   public void onTick() {
      this.onTickNew();
   }

   private void finishTemporarySneakSwap() {
      AutoSwapModule.TemporarySneakSwap var1 = this.temporarySneakSwap;
      if (var1 != null) {
         this.temporarySneakSwap = null;
         this.temporarySneakTicks = 0;
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null) {
            if (var1.inventorySwap()) {
               RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(var1.itemSlot()), var1.selectedSlot(), ContainerInput.SWAP, false);
               RecoveredQxClass.syncCurrentPlayItem();
            } else if (var1.itemSlot() != var1.selectedSlot()) {
               RecoveredQxClass.switchToHotbarSlot(var1.selectedSlot());
            }
         }

         var2.options.keyShift.setDown(this.shiftWasDown);
         this.lastSwapAt = System.currentTimeMillis();
      }
   }

   private void warnMissing(Item var1) {
      if (this.notifications.get() && var1 != null && var1 != Items.AIR) {
         RecoveredQqClass.displayWarning(RecoveredUuClass.format("Item not found: %s", var1.getDefaultInstance().getHoverName().getString()));
      }
   }

   private int getInventorySlot(Item var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && var1 != null && var1 != Items.AIR) {
         for (int var3 = 0; var3 < 36; var3++) {
            if (var2.getInventory().getItem(var3).is(var1)) {
               return var3;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private int findTaggedHotbarSlot(TagKey<Item> var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;

      for (int var3 = 0; var3 < 9; var3++) {
         if (var2.getInventory().getItem(var3).is(var1)) {
            return var3;
         }
      }

      return -1;
   }

   private void onKey(KeyInputEvent var1) {
      if (var1.pressed()) {
         this.handleBind(var1.key().key());
      }
   }

   public void cancelPendingAction() {
      this.actionGeneration++;
      this.pending = null;
      this.hotbarSwapPending = false;
      this.finishTemporarySneakSwap();
   }

   private void flushPendingSwap() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.isEnabled() && this.pending != null && var1.player != null && var1.level != null) {
         if (this.emergencyTotemActive()) {
            this.cancelPendingAction();
         } else {
            AutoSwapModule.Pending var2 = this.pending;
            this.pending = null;
            if (var2 == AutoSwapModule.Pending.HAND) {
               this.handleHandSwap();
            } else {
               this.handleHelmetSwap();
            }
         }
      }
   }

   private static int __adl_guard_f545076a8b1bc5f8() {
      return 2032299595;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/combat/AutoSwapModule", AutoSwapModule.class);
   }

   public enum Pending {
      HAND,
      HEAD;

      Pending() {
      }
   }

   public record TemporarySneakSwap(int itemSlot, int selectedSlot, boolean inventorySwap) {
      public TemporarySneakSwap {
      }
   }
}
