package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;

public final class ClickPearlModule extends Module {
   private boolean pearlScheduled;
   public static final ClickPearlModule INSTANCE = new ClickPearlModule();
   private int lastStopTick;
   public final BooleanSetting legit;
   public final KeybindSetting clickKey = this.add(new KeybindSetting("Throw key", 1002));
   private boolean pearlRequested;
   private int stoppedTicks;

   public void cancelPendingAction() {
      this.pearlScheduled = false;
      this.pearlRequested = false;
      this.stoppedTicks = 0;
      this.lastStopTick = Integer.MIN_VALUE;
   }

   public boolean isBusy() {
      return this.isEnabled() && this.pearlRequested;
   }

   private ClickPearlModule() {
      super("Click Pearl", "Throws an ender pearl on keybind", Category.PLAYER);
      this.legit = this.add(new BooleanSetting("Legit", false));
      this.lastStopTick = Integer.MIN_VALUE;
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onPlayerInput);
   }

   private void onKey(KeyInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null && var1.key().key() == this.clickKey.get()) {
         this.requestPearl();
      }
   }

   private void onMouse(MouseInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         int var2 = 1000 + var1.button().button();
         if (var2 == this.clickKey.get()) {
            this.requestPearl();
         }
      }
   }

   @Override
   public void onTick() {
      this.schedulePearlWhenReady();
   }

   private void onPlayerInput(MovementInputEvent var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && this.pearlRequested
         && this.needsConfiguredStop()
         && var2.player != null
         && var2.gui.screen() == null
         && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()) {
         int var3 = GuiMoveModule.INSTANCE.stopSwapTicks();
         if (var3 > 0) {
            var1.clearMovement(false, false);
            if (this.lastStopTick != var2.player.tickCount) {
               this.lastStopTick = var2.player.tickCount;
               this.stoppedTicks++;
            }
         }
      }
   }

   private void schedulePearlWhenReady() {
      if (this.pearlRequested && !this.pearlScheduled && this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player == null || var1.level == null) {
            this.cancelPendingAction();
         } else if (var1.gui.screen() == null
            && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()
            && (!this.needsConfiguredStop() || this.stoppedTicks >= GuiMoveModule.INSTANCE.stopSwapTicks())) {
            this.pearlScheduled = true;
            RecoveredWoClass.schedule(
               () -> {
                  this.pearlScheduled = false;
                  if (this.isEnabled()
                     && this.pearlRequested
                     && Minecraft.getInstance().gui.screen() == null
                     && !GuiMoveModule.INSTANCE.hasPendingInventoryActions()) {
                     LocalPlayer var1x = Minecraft.getInstance().player;
                     if (var1x != null && Minecraft.getInstance().gameMode != null) {
                        InteractionHand var2 = var1x.getOffhandItem().is(Items.ENDER_PEARL) && !var1x.getMainHandItem().is(Items.ENDER_PEARL)
                           ? InteractionHand.OFF_HAND
                           : InteractionHand.MAIN_HAND;
                        if (!var1x.getCooldowns().isOnCooldown(Items.ENDER_PEARL.getDefaultInstance())
                           && (var1x.getOffhandItem().is(Items.ENDER_PEARL) || RecoveredQxClass.getItemSlot(Items.ENDER_PEARL) != -1)) {
                           RecoveredQxClass.inventorySwapClick(Items.ENDER_PEARL);
                           var1x.swing(var2);
                        }
                     }

                     this.pearlRequested = false;
                  }
               }
            );
         }
      }
   }

   private void requestPearl() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null
         && var1.level != null
         && !this.pearlRequested
         && !var2.getCooldowns().isOnCooldown(Items.ENDER_PEARL.getDefaultInstance())
         && (var2.getOffhandItem().is(Items.ENDER_PEARL) || RecoveredQxClass.getItemSlot(Items.ENDER_PEARL) != -1)) {
         this.stoppedTicks = 0;
         this.lastStopTick = Integer.MIN_VALUE;
         this.pearlRequested = true;
         this.schedulePearlWhenReady();
      }
   }

   private boolean needsConfiguredStop() {
      GuiMoveModule var1 = GuiMoveModule.INSTANCE;
      return var1.isEnabled() && var1.usesLegitSwaps();
   }

   @Override
   public void onDisable() {
      this.cancelPendingAction();
   }
}
