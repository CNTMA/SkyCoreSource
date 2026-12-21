package ru.skycore.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.KeyMappingMixin_o;
import ru.skycore.mixin.LivingEntityMixin_p;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQwClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRfClass;
import ru.skycore.recovered.RecoveredRkClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredXsClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;

public final class ElytraHelperModule extends Module {
   private final BooleanSetting autoFly;
   private boolean autoTakeoffArmed;
   private boolean autoBagRocketRequested;
   public static final ElytraHelperModule INSTANCE = new ElytraHelperModule();
   private long autoBagRocketUsedAtNanos;
   private int movementStopTicks;
   private boolean wasOnGround;
   private final BooleanSetting notifications;
   private long autoBagRocketAttemptAt;
   private boolean fireworkRequested;
   private int autoBagRocketCount;
   private boolean swapRequested;
   private final BooleanSetting fireworkOffhand;
   private final KeybindSetting fireworkKey;
   private int autoBagRocketAttempts;
   private int autoTakeoffCycleTick;
   private int autoBagRocketDelay;
   private boolean autoTakeoff1171GlideSent;
   private final BooleanSetting equipChestplate;
   private final BooleanSetting fireworkOnTakeoff;
   private boolean autoTakeoffJumpActive;
   private boolean autoBagTakeoff;
   private final KeybindSetting keySwap = this.add(new KeybindSetting("Swap Key", -1));
   private boolean autoTakeoffFireworkPending;
   private boolean wasInElytraFlight;
   private int swapCooldownTicks;
   private Boolean forcedSwapToChestplate;

   private void requestSwap(Boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null) {
         this.forcedSwapToChestplate = var1;
         if (!this.isEnabled()) {
            this.executeSwap(this.forcedSwapToChestplate);
            this.forcedSwapToChestplate = null;
         } else {
            this.swapRequested = true;
         }
      }
   }

   private void useFirework() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var1.isFallFlying()) {
         if (this.isLegitFirework()) {
            RecoveredQxClass.inventorySwapClick(Items.FIREWORK_ROCKET);
         } else {
            this.useFireworkPacket();
         }
      }
   }

   @Override
   public void onDisable() {
      this.swapRequested = false;
      this.fireworkRequested = false;
      this.forcedSwapToChestplate = null;
      this.movementStopTicks = 0;
      this.swapCooldownTicks = 0;
      this.wasInElytraFlight = false;
      this.autoTakeoffArmed = false;
      this.autoTakeoffJumpActive = false;
      this.autoTakeoffFireworkPending = false;
      this.autoTakeoffCycleTick = 0;
      this.autoTakeoff1171GlideSent = false;
      Minecraft var1 = Minecraft.getInstance();
      if (var1.options != null && var1.getWindow() != null) {
         var1.options.keyJump.setDown(RecoveredQwClass.isDown(((KeyMappingMixin_o)var1.options.keyJump).skycore$getKey().getValue()));
      }

      super.onDisable();
   }

   public void swapToElytra() {
      this.requestSwap(false);
   }

   private void handleLandingSwap() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         if (!this.equipChestplate.get()) {
            this.wasOnGround = var1.onGround();
         } else {
            if (var1.onGround()
               && !this.wasOnGround
               && this.wasInElytraFlight
               && var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
               && this.swapCooldownTicks == 0) {
               int var2 = RecoveredQxClass.getChestPlateSlot();
               if (var2 != -1) {
                  ItemStack var3 = var1.getInventory().getItem(var2).copy();
                  RecoveredQxClass.moveToArmor(var2, 6);
                  if (this.notifications.get() && !var3.isEmpty()) {
                     RecoveredQqClass.displayInfo(RecoveredUuClass.text("Swapped to chestplate"));
                  }
               } else {
                  this.unequipElytraToInventory(var1);
               }

               this.wasInElytraFlight = false;
               this.swapCooldownTicks = 2;
            }

            this.wasOnGround = var1.onGround();
         }
      }
   }

   public void swapToChestplate() {
      this.requestSwap(true);
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   private void handleBind(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null) {
         if (var1 == this.keySwap.get() && this.keySwap.get() != -1) {
            int var4 = !var3.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA) && RecoveredQxClass.getSlot(Items.ELYTRA) == -1 ? 0 : 1;
            int var5 = RecoveredQxClass.getChestPlateSlot() != -1 ? 1 : 0;
            if ((var4 != 0 || var5 != 0) && this.swapCooldownTicks == 0) {
               this.movementStopTicks = 2;
               this.requestSwap(null);
            }
         }

         if (var1 == this.fireworkKey.get() && this.fireworkKey.get() != -1 && var3.isFallFlying()) {
            if (this.isLegitFirework()) {
               if (!this.fireworkRequested) {
                  this.movementStopTicks = 2;
                  this.fireworkRequested = true;
               }
            } else {
               this.useFirework();
            }
         }
      }
   }

   private void onMoveInput(MovementInputEvent var1) {
      if (this.autoBagTakeoff) {
         if (this.autoTakeoffJumpActive) {
            var1.setJump(true);
         }
      } else if (this.isEnabled()) {
         if (this.movementStopTicks > 0) {
            var1.setMoveVector(Vec2.ZERO);
            var1.setKeyPresses(Input.EMPTY);
            Minecraft var2 = Minecraft.getInstance();
            if (var2.options != null) {
               var2.options.keyJump.setDown(false);
               var2.options.keyShift.setDown(false);
            }
         } else if (this.autoTakeoffJumpActive) {
            var1.setJump(true);
         }
      }
   }

   public void endAutoBagTakeoff() {
      if (this.autoBagTakeoff) {
         this.autoBagTakeoff = false;
         this.autoBagRocketDelay = -1;
         this.autoBagRocketRequested = false;
         this.autoBagRocketAttemptAt = 0L;
         this.autoBagRocketAttempts = 0;
         this.autoBagRocketUsedAtNanos = 0L;
         this.autoTakeoffArmed = false;
         this.autoTakeoffJumpActive = false;
         this.autoTakeoffFireworkPending = false;
         this.autoTakeoffCycleTick = 0;
         this.autoTakeoff1171GlideSent = false;
         this.restoreJumpKey();
      }
   }

   private boolean isJumpKeyPressed() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.options == null) {
         return false;
      }

      if (var1.options.keyJump.isDown()) {
         return true;
      }

      if (var1.getWindow() == null) {
         return false;
      }

      int var2 = ((KeyMappingMixin_o)var1.options.keyJump).skycore$getKey().getValue();
      return var2 >= 0 && RecoveredQwClass.isDown(var2);
   }

   private void handleAutoTakeoffFirework() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (this.autoTakeoffFireworkPending && var1 != null && var1.isFallFlying()) {
         this.autoTakeoffFireworkPending = false;
         this.wasInElytraFlight = true;
         if (this.fireworkOnTakeoff.get() && RecoveredQxClass.getSlot(Items.FIREWORK_ROCKET) != -1) {
            if (this.isLegitFirework()) {
               if (!this.fireworkRequested) {
                  this.movementStopTicks = 2;
                  this.fireworkRequested = true;
               }
            } else {
               this.useFirework();
            }
         }
      }
   }

   public long autoBagRocketUsedAtNanos() {
      return this.autoBagRocketUsedAtNanos;
   }

   private boolean canStartGlide(ItemStack var1) {
      return var1.getMaxDamage() > 0 && var1.getDamageValue() < var1.getMaxDamage() - 1;
   }

   private void handlePendingFirework() {
      if (this.fireworkRequested && this.isLegitFirework()) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 == null || !var1.isFallFlying()) {
            this.fireworkRequested = false;
         } else if (this.movementStopTicks <= 0) {
            this.fireworkRequested = false;
            if (var1.isFallFlying()) {
               this.useFirework();
            }
         }
      } else if (!this.isLegitFirework()) {
         this.fireworkRequested = false;
      }
   }

   private void handleAutoTakeoff1171() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      this.autoTakeoffArmed = true;
      if (var2.onGround()) {
         this.autoTakeoff1171GlideSent = false;
         this.autoTakeoffJumpActive = false;
         if (this.autoBagTakeoff || !this.isJumpKeyPressed()) {
            ((LivingEntityMixin_p)var2).skycore$setNoJumpDelay(0);
            var2.jumpFromGround();
         }
      } else {
         this.autoTakeoffJumpActive = false;
         if (!this.autoTakeoff1171GlideSent && (this.autoBagTakeoff || this.isJumpKeyPressed())) {
            RecoveredRfClass.startFallFlying();
            this.autoTakeoff1171GlideSent = true;
         }
      }
   }

   private ElytraHelperModule() {
      super("Elytra Helper", "Quickly swaps elytra and uses fireworks", Category.MISC);
      this.fireworkKey = this.add(new KeybindSetting("Firework Key", -1));
      this.equipChestplate = this.add(new BooleanSetting("Unequip Elytra on Landing", false));
      this.autoFly = this.add(new BooleanSetting("Auto Takeoff", false));
      this.fireworkOnTakeoff = this.add(new BooleanSetting("Firework on Takeoff", false));
      this.fireworkOffhand = this.add(new BooleanSetting("Firework in Offhand", false));
      this.notifications = this.add(new BooleanSetting("Notifications", true));
      this.autoBagRocketDelay = -1;
      this.equipChestplate.visibleWhen(() -> this.keySwap.get() != -1);
      this.fireworkOnTakeoff.visibleWhen(this.autoFly::get);
      this.fireworkOffhand.visibleWhen(() -> !this.isLegitFirework());
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMoveInput);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onUpdate);
   }

   private void restoreJumpKey() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.options != null && var1.getWindow() != null) {
         var1.options.keyJump.setDown(RecoveredQwClass.isDown(((KeyMappingMixin_o)var1.options.keyJump).skycore$getKey().getValue()));
      }
   }

   private void onUpdate(PlayerEventBj var1) {
      if (this.autoBagTakeoff) {
         this.tickAutoBagTakeoff();
      } else if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null && var2.level != null) {
            if (this.swapCooldownTicks > 0) {
               this.swapCooldownTicks--;
            }

            if (this.movementStopTicks > 0) {
               this.movementStopTicks--;
            }

            this.handlePendingSwap();
            this.handlePendingFirework();
            if (var3.isFallFlying()) {
               if (this.autoTakeoffArmed) {
                  this.autoTakeoffFireworkPending = true;
                  this.autoTakeoffArmed = false;
               }

               this.wasInElytraFlight = true;
            }

            this.handleLandingSwap();
            this.handleAutoTakeoff();
            this.handleAutoTakeoffFirework();
         }
      }
   }

   public boolean shouldForceAutoTakeoffJump() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      return (this.autoBagTakeoff || this.isEnabled() && this.autoFly.get())
         && this.autoTakeoffArmed
         && this.autoTakeoffJumpActive
         && (this.autoBagTakeoff || this.movementStopTicks <= 0)
         && var2 != null
         && var1.level != null
         && !var2.isFallFlying()
         && !RecoveredXsClass.needsReallyWorld1171Takeoff();
   }

   private void handlePendingSwap() {
      if (this.swapRequested && this.swapCooldownTicks <= 0 && this.movementStopTicks <= 0) {
         this.swapRequested = false;
         Boolean var1 = this.forcedSwapToChestplate;
         this.forcedSwapToChestplate = null;
         this.executeSwap(var1);
         this.swapCooldownTicks = 2;
      }
   }

   public void beginAutoBagTakeoff() {
      if (!this.autoBagTakeoff) {
         this.autoBagTakeoff = true;
         this.autoBagRocketDelay = -1;
         this.autoBagRocketRequested = false;
         this.autoBagRocketAttemptAt = 0L;
         this.autoBagRocketAttempts = 0;
         this.autoBagRocketUsedAtNanos = 0L;
         this.autoTakeoffArmed = false;
         this.autoTakeoffJumpActive = false;
         this.autoTakeoffFireworkPending = false;
         this.autoTakeoffCycleTick = 0;
         this.autoTakeoff1171GlideSent = false;
         this.fireworkRequested = false;
      }
   }

   private void handleAutoTakeoff() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.options != null && (this.autoBagTakeoff || this.movementStopTicks <= 0)) {
         ItemStack var3 = var2.getItemBySlot(EquipmentSlot.CHEST);
         if ((this.autoFly.get() || this.autoBagTakeoff)
            && !var2.getAbilities().flying
            && !var2.isInWater()
            && !var2.isInLava()
            && !var2.isFallFlying()
            && var3.is(Items.ELYTRA)
            && this.canStartGlide(var3)) {
            if (RecoveredXsClass.needsReallyWorld1171Takeoff()) {
               this.handleAutoTakeoff1171();
            } else {
               this.autoTakeoffArmed = true;
               int var4 = this.autoTakeoffCycleTick;
               this.autoTakeoffJumpActive = var4 == 0 || var4 == 1;
               if (var4 == 0) {
                  var1.options.keyJump.setDown(true);
                  if (var2.onGround()) {
                     ((LivingEntityMixin_p)var2).skycore$setNoJumpDelay(0);
                     var2.jumpFromGround();
                  }
               } else if (var4 == 1) {
                  var1.options.keyJump.setDown(false);
                  var1.options.keyJump.setDown(true);
               } else {
                  var1.options.keyJump.setDown(false);
               }

               this.autoTakeoffCycleTick = (this.autoTakeoffCycleTick + 1) % 3;
            }
         } else {
            this.autoTakeoffArmed = false;
            this.autoTakeoffJumpActive = false;
            this.autoTakeoffCycleTick = 0;
            this.autoTakeoff1171GlideSent = false;
         }
      }
   }

   private void executeSwap(Boolean var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null) {
         boolean var3 = var1 != null ? var1 : var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
         int var4 = var3 ? RecoveredQxClass.getChestPlateSlot() : RecoveredQxClass.getSlot(Items.ELYTRA);
         if (var4 == -1) {
            if (var3) {
               this.unequipElytraToInventory(var2);
            }
         } else {
            ItemStack var5 = var2.getInventory().getItem(var4).copy();
            RecoveredQxClass.moveItemSwap(var4, 6);
            if (this.notifications.get() && !var5.isEmpty()) {
               RecoveredQqClass.displayInfo(var3 ? "Swapped to chestplate" : "Swapped to elytra");
            }
         }
      }
   }

   private void onKey(KeyInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(var1.key().key());
      }
   }

   private boolean isLegitFirework() {
      return RecoveredRkClass.isReallyWorld();
   }

   private void onMouse(MouseInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(1000 + var1.button().button());
      }
   }

   private void useFireworkPacket() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.gameMode != null && var2.connection != null) {
         if (var2.getMainHandItem().is(Items.FIREWORK_ROCKET)) {
            RecoveredQxClass.useItem(InteractionHand.MAIN_HAND);
         } else if (var2.getOffhandItem().is(Items.FIREWORK_ROCKET)) {
            RecoveredQxClass.useItem(InteractionHand.OFF_HAND);
         } else {
            int var3 = RecoveredQxClass.getSlot(Items.FIREWORK_ROCKET);
            if (var3 != -1) {
               int var4 = var2.getInventory().getSelectedSlot();
               if (this.fireworkOffhand.get()) {
                  int var5 = var3 < 9 ? var3 + 36 : var3;
                  RecoveredQxClass.clickSlotId(var5, 40, ContainerInput.SWAP, false);
                  RecoveredQxClass.useItem(InteractionHand.OFF_HAND);
                  RecoveredQxClass.clickSlotId(var5, 40, ContainerInput.SWAP, false);
                  RecoveredQxClass.closeInventoryQuietly();
               } else if (var3 < 9) {
                  if (var3 != var4) {
                     var2.connection.send(new ServerboundSetCarriedItemPacket(var3));
                     RecoveredQxClass.useItem(InteractionHand.MAIN_HAND);
                     var2.connection.send(new ServerboundSetCarriedItemPacket(var4));
                  } else {
                     RecoveredQxClass.useItem(InteractionHand.MAIN_HAND);
                  }
               } else {
                  int var9 = (var4 + 1) % 9;
                  RecoveredQxClass.clickSlotId(var3, var9, ContainerInput.SWAP, false);
                  var2.connection.send(new ServerboundSetCarriedItemPacket(var9));
                  RecoveredQxClass.useItem(InteractionHand.MAIN_HAND);
                  var2.connection.send(new ServerboundSetCarriedItemPacket(var4));
                  RecoveredQxClass.clickSlotId(var3, var9, ContainerInput.SWAP, false);
                  RecoveredQxClass.closeInventoryQuietly();
               }
            }
         }
      }
   }

   private int countAutoBagRockets(LocalPlayer var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 36; var3++) {
         ItemStack var4 = var1.getInventory().getItem(var3);
         if (var4.is(Items.FIREWORK_ROCKET)) {
            var2 += var4.getCount();
         }
      }

      ItemStack var8 = var1.getOffhandItem();
      if (var8.is(Items.FIREWORK_ROCKET)) {
         var2 += var8.getCount();
      }

      return var2;
   }

   private void tickAutoBagTakeoff() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var1.gameMode != null && var2.isAlive() && this.autoBagRocketUsedAtNanos == 0L) {
         if (this.autoBagRocketRequested) {
            if (this.countAutoBagRockets(var2) < this.autoBagRocketCount) {
               this.autoBagRocketUsedAtNanos = System.nanoTime();
               return;
            }

            if (System.nanoTime() - this.autoBagRocketAttemptAt < 500000000L || this.autoBagRocketAttempts >= 3) {
               return;
            }

            this.autoBagRocketRequested = false;
         }

         if (!var2.isFallFlying()) {
            this.autoBagRocketDelay = -1;
            this.handleAutoTakeoff();
         } else {
            if (this.autoTakeoffArmed || this.autoTakeoffJumpActive) {
               this.autoTakeoffArmed = false;
               this.autoTakeoffJumpActive = false;
               this.restoreJumpKey();
            }

            if (this.autoBagRocketDelay < 0) {
               this.autoBagRocketDelay = this.isLegitFirework() ? 2 : 0;
            }

            if (this.autoBagRocketDelay > 0) {
               this.autoBagRocketDelay--;
            } else {
               this.autoBagRocketCount = this.countAutoBagRockets(var2);
               if (this.autoBagRocketCount != 0 && var2.containerMenu == var2.inventoryMenu) {
                  this.autoBagRocketRequested = true;
                  this.autoBagRocketAttemptAt = System.nanoTime();
                  this.autoBagRocketAttempts++;
                  RecoveredQxClass.inventorySwapClick(Items.FIREWORK_ROCKET);
                  if (this.countAutoBagRockets(var2) < this.autoBagRocketCount) {
                     this.autoBagRocketUsedAtNanos = System.nanoTime();
                  }
               }
            }
         }
      }
   }

   private boolean unequipElytraToInventory(LocalPlayer var1) {
      if (var1 != null && var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
         int var2 = RecoveredQxClass.findEmptyInventorySlot();
         if (var2 == -1) {
            return false;
         }

         RecoveredQxClass.pickupItem(6, 0);
         RecoveredQxClass.pickupItem(var2, 0);
         return true;
      } else {
         return false;
      }
   }
}
