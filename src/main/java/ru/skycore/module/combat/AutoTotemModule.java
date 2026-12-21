package ru.skycore.module.combat;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredCfClass;
import ru.skycore.recovered.RecoveredQvClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.NumberSetting;

public final class AutoTotemModule extends Module {
   private int ballGraceTicks;
   private final BooleanSetting offhand;
   private final ModeSetSetting modes;
   private String lastDiagnostic;
   private final BooleanSetting mainhand;
   private int pendingRestoreSource;
   private static final int POP_HOLD_TICKS = 12;
   private int pendingRestoreButton;
   private int lastSwapTick;
   private static final double EXPLOSION_RANGE_SQ = 36.0;
   private final AutoTotemModule.HandState offhandState;
   private static final int CRYSTAL_HOLD_TICKS = 3;
   private int crystalHoldTicks;
   private final NumberSetting healthWithBall;
   private boolean emergencyPriority;
   private boolean swapping;
   private int stopTicks;
   private boolean lastOffhand;
   private ItemStack lastBall;
   private final NumberSetting fallDistance;
   private int popHoldTicks;
   private boolean stoppedInputBeforeRestore;
   private final BooleanSetting ignoreDragonid;
   private final NumberSetting health = this.add(new NumberSetting("Health", "", 4.0, 1.0, 20.0, 0.5, " hp"));
   private static final String DRAGONID_NAME = "Тотем Драконида";
   private final BooleanSetting restorePrevious;
   private final NumberSetting elytraHealth;
   private long nextDiagnostic;
   private final AutoTotemModule.HandState[] hotbarStates;
   private boolean lastMainhand;

   private boolean isUsableTotem(ItemStack var1) {
      return var1 != null && var1.is(Items.TOTEM_OF_UNDYING) && (!this.ignoreDragonid.get() || !this.isDragonidTotem(var1));
   }

   private boolean onlyDragonidTotemsRemain(LocalPlayer var1) {
      if (!this.ignoreDragonid.get()) {
         return false;
      }

      ItemStack var2 = var1.getOffhandItem();
      if (this.isUsableTotem(var2)) {
         return false;
      }

      byte var3 = (byte)(this.isDragonidTotem(var2) ? 1 : 0);

      for (int var4 = 9; var4 <= 44; var4++) {
         ItemStack var5 = var1.containerMenu.getSlot(var4).getItem();
         if (this.isUsableTotem(var5)) {
            return false;
         }

         if (this.isDragonidTotem(var5)) {
            var3 = 1;
         }
      }

      return var3 != 0;
   }

   public void cancelPendingAction() {
   }

   private void clearState() {
      this.popHoldTicks = 0;
      this.crystalHoldTicks = 0;
      this.ballGraceTicks = 0;
      this.lastBall = ItemStack.EMPTY;
      this.emergencyPriority = false;
      this.stopTicks = 0;
      this.lastSwapTick = Integer.MIN_VALUE;
      this.lastDiagnostic = "";
      this.nextDiagnostic = 0L;
      this.clearPendingRestore();
      this.clearHandStates();
   }

   @Override
   public void onDisable() {
      this.clearState();
   }

   private boolean swap(LocalPlayer var1, int var2, int var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (!this.swapping && var2 >= 9 && var2 <= 44 && var3 >= 0 && var3 <= 40 && this.lastSwapTick != var1.tickCount && this.readyToSwap(var2, var3)) {
         this.clearPendingRestore();
         this.lastSwapTick = var1.tickCount;
         this.stopTicks = 2;
         this.swapping = true;

         try {
            AbstractContainerMenu var5 = var1.containerMenu;
            int var6 = var3 == 40 ? 45 : 36 + var3;
            ItemStack var7 = var5.getSlot(var2).getItem().copy();
            RecoveredQvClass.runPrioritySwap(() -> var4.gameMode.handleContainerInput(var5.containerId, var2, var3, ContainerInput.SWAP, var1));
            int var8 = var1.containerMenu == var5 && ItemStack.matches(var5.getSlot(var6).getItem(), var7) ? 1 : 0;
            this.diagnostic(var8 != 0 ? "local swap applied" : "local swap not applied");
            return var8 != 0;
         } finally {
            this.swapping = false;
         }
      } else {
         return false;
      }
   }

   public void onInventoryUpdated() {
      if (this.isEnabled()) {
      }
   }

   private boolean hasMatchingItem(LocalPlayer var1, ItemStack var2) {
      for (int var3 = 9; var3 <= 44; var3++) {
         if (ItemStack.isSameItemSameComponents(var1.containerMenu.getSlot(var3).getItem(), var2)) {
            return true;
         }
      }

      return false;
   }

   private boolean isEnchantedBall(ItemStack var1) {
      return var1 != null && var1.is(Items.PLAYER_HEAD) && var1.isEnchanted();
   }

   private void refresh(boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (!this.swapping && var3 != null && var2.level != null && var2.gameMode != null && !var3.isCreative() && !var3.isSpectator()) {
         if (var3.containerMenu == var3.inventoryMenu && var3.containerMenu.slots.size() >= 46) {
            this.normalizeHandSelection();
            int var4 = this.popHoldTicks <= 0 && this.crystalHoldTicks <= 0 && !this.isDangerous(var3) ? 0 : 1;
            this.emergencyPriority = var4 != 0;
            if (var4 != 0 || !SkycoreClient.modules().get(AntiTotemModule.class).map(AntiTotemModule::isExecuting).orElse(false)) {
               if (var4 != 0) {
                  RecoveredQvClass.prepareEmergencySwap();
               }

               if (!var3.containerMenu.getCarried().isEmpty()) {
                  this.diagnostic("cursor contains an item");
               } else {
                  if (var4 != 0) {
                     if (this.offhand.get()) {
                        this.equip(var3, InteractionHand.OFF_HAND, 45, 40, this.offhandState, var1);
                     } else if (this.mainhand.get()) {
                        int var5 = var3.getInventory().getSelectedSlot();
                        this.equip(var3, InteractionHand.MAIN_HAND, 36 + var5, var5, this.hotbarStates[var5], var1);
                     }
                  } else if (this.restorePrevious.get()) {
                     this.restoreAll(var3);
                  } else {
                     this.clearHandStates();
                  }

                  this.equipBallIfOnlyDragonids(var3);
               }
            }
         } else {
            this.diagnostic("waiting for player inventory menu");
         }
      }
   }

   public boolean hasEmergencyPriority() {
      return RecoveredCfClass.emergency(
         this.isEnabled() && (this.offhand.get() || this.mainhand.get()), this.swapping, this.emergencyPriority, this.popHoldTicks, this.crystalHoldTicks
      );
   }

   private void equipBallIfOnlyDragonids(LocalPlayer var1) {
      if (this.offhand.get()) {
         ItemStack var2 = var1.getOffhandItem();
         if ((var2.isEmpty() || this.isDragonidTotem(var2))
            && (!var1.isUsingItem() || var1.getUsedItemHand() != InteractionHand.OFF_HAND)
            && this.onlyDragonidTotemsRemain(var1)) {
            for (int var3 = 9; var3 <= 44; var3++) {
               if (this.isEnchantedBall(var1.containerMenu.getSlot(var3).getItem())) {
                  AutoSwapModule.INSTANCE.cancelPendingAction();
                  this.swap(var1, var3, 40);
                  return;
               }
            }
         }
      }
   }

   private boolean isDragonidTotem(ItemStack var1) {
      return var1 != null && var1.is(Items.TOTEM_OF_UNDYING) && var1.getHoverName().getString().contains("Тотем Драконида");
   }

   private void restoreAll(LocalPlayer var1) {
      this.restore(var1, 45, 40, this.offhandState);

      for (int var2 = 0; var2 < this.hotbarStates.length; var2++) {
         this.restore(var1, 36 + var2, var2, this.hotbarStates[var2]);
      }
   }

   private void onPacketSend(PacketEventBf var1) {
      if (this.isEnabled()) {
         InteractionHand var2 = null;
         if (var1.getPacket() instanceof ServerboundUseItemOnPacket var3) {
            var2 = var3.getHand();
         } else if (var1.getPacket() instanceof ServerboundUseItemPacket var4) {
            var2 = var4.getHand();
         }

         LocalPlayer var9 = Minecraft.getInstance().player;
         if (var2 == InteractionHand.OFF_HAND && var9 != null && this.isEnchantedBall(var9.getOffhandItem())) {
            this.lastBall = var9.getOffhandItem().copy();
            this.ballGraceTicks = 6;
         }
      }
   }

   private void clearPendingRestore() {
      this.pendingRestoreSource = -1;
      this.pendingRestoreButton = -1;
      this.stoppedInputBeforeRestore = false;
   }

   public void onEntityEvent(ClientboundEntityEventPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.player != null && var2.level != null && var1.getEventId() == 35 && var1.getEntity(var2.level) == var2.player) {
         this.popHoldTicks = 12;
      }
   }

   private boolean hasCrystalNearby(LocalPlayer var1) {
      for (Entity var3 : Minecraft.getInstance().level.entitiesForRendering()) {
         if (var3 instanceof EndCrystal var4 && var4.isAlive() && var1.getEyePosition().distanceToSqr(var4.getBoundingBox().getCenter()) <= 36.0) {
            return true;
         }
      }

      return false;
   }

   private void normalizeHandSelection() {
      byte var1 = (byte)(this.offhand.get() ? 1 : 0);
      byte var2 = (byte)(this.mainhand.get() ? 1 : 0);
      if (var1 != 0 && var2 != 0) {
         if (!this.lastMainhand) {
            this.offhand.set(false);
            var1 = 0;
         } else {
            this.mainhand.set(false);
            var2 = 0;
         }
      }

      this.lastOffhand = var1 != 0;
      this.lastMainhand = var2 != 0;
   }

   public void onCrystalSpawn(double var1, double var3, double var5) {
      Minecraft var7 = Minecraft.getInstance();
      if (this.isEnabled()
         && this.modes.isSelected("Crystals")
         && var7.player != null
         && var7.level != null
         && !(var7.player.getEyePosition().distanceToSqr(var1, var3, var5) > 36.0)
         && !this.ballProtects(var7.player)) {
         this.crystalHoldTicks = 3;
      }
   }

   private void diagnostic(String var1) {
      long var2 = System.currentTimeMillis();
      if (!var1.equals(this.lastDiagnostic) || var2 >= this.nextDiagnostic) {
         this.lastDiagnostic = var1;
         this.nextDiagnostic = var2 + 5000L;
      }
   }

   private boolean hasChargedAnchorNearby(LocalPlayer var1) {
      BlockPos var2 = var1.blockPosition();
      Vec3 var3 = var1.getEyePosition();

      for (int var4 = -6; var4 <= 6; var4++) {
         for (int var5 = -6; var5 <= 6; var5++) {
            for (int var6 = -6; var6 <= 6; var6++) {
               BlockPos var7 = var2.offset(var4, var5, var6);
               if (!(var3.distanceToSqr(Vec3.atCenterOf(var7)) > 36.0)) {
                  BlockState var8 = Minecraft.getInstance().level.getBlockState(var7);
                  if (var8.is(Blocks.RESPAWN_ANCHOR) && (Integer)var8.getValue(RespawnAnchorBlock.CHARGE) > 0) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean readyToSwap(int var1, int var2) {
      if (this.pendingRestoreSource == var1 && this.pendingRestoreButton == var2) {
         return this.stopTicks == 0;
      }

      this.pendingRestoreSource = var1;
      this.pendingRestoreButton = var2;
      this.stopTicks = 3;
      this.stoppedInputBeforeRestore = false;
      return false;
   }

   public boolean isBusy() {
      if (!this.isEnabled()) {
         return false;
      }

      LocalPlayer var1 = Minecraft.getInstance().player;
      return this.swapping || this.popHoldTicks > 0 || this.crystalHoldTicks > 0 || var1 != null && this.isDangerous(var1);
   }

   private boolean ballProtects(LocalPlayer var1) {
      int var2 = this.offhandState.equipped && this.isEnchantedBall(this.offhandState.previous) && this.hasMatchingItem(var1, this.offhandState.previous)
         ? 1
         : 0;
      int var3 = !this.isEnchantedBall(var1.getOffhandItem()) && (this.ballGraceTicks <= 0 || !this.isEnchantedBall(this.lastBall)) && var2 == 0 ? 0 : 1;
      return var3 != 0 && var1.getHealth() > this.healthWithBall.get().floatValue();
   }

   private boolean isDangerous(LocalPlayer var1) {
      if (var1.getHealth() <= this.health.get().floatValue()) {
         return true;
      } else if (this.modes.isSelected("Elytra")
         && var1.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
         && var1.getHealth() <= this.elytraHealth.get().floatValue()) {
         return true;
      } else if (this.modes.isSelected("Fall") && !var1.isFallFlying() && var1.fallDistance >= this.fallDistance.get().floatValue()) {
         return true;
      } else {
         return this.modes.isSelected("Crystals") && !this.ballProtects(var1) && this.hasCrystalNearby(var1)
            ? true
            : this.modes.isSelected("Anchor") && this.hasChargedAnchorNearby(var1);
      }
   }

   private int findPrevious(LocalPlayer var1, AutoTotemModule.HandState var2, int var3) {
      if (this.matches(var1, var2.sourceSlot, var2.previous, var3)) {
         return var2.sourceSlot;
      }

      if (var2.previous.isEmpty()) {
         return -1;
      }

      for (int var4 = 9; var4 <= 44; var4++) {
         if (this.matches(var1, var4, var2.previous, var3)) {
            return var4;
         }
      }

      return -1;
   }

   public AutoTotemModule() {
      super("Auto Totem", "Immediate crystal and pop protection with hand restoration", Category.COMBAT);
      this.offhand = this.add(new BooleanSetting("Offhand", true));
      this.mainhand = this.add(new BooleanSetting("Mainhand", false));
      this.restorePrevious = this.add(new BooleanSetting("Restore Previous", true));
      this.modes = this.add(new ModeSetSetting("Modes", List.of("Elytra", "Fall", "Crystals", "Anchor"), Set.of("Elytra", "Fall", "Crystals", "Anchor")));
      this.elytraHealth = this.add(new NumberSetting("Elytra Health", "", 10.0, 1.0, 20.0, 0.5, " hp"));
      this.fallDistance = this.add(new NumberSetting("Fall Distance", "", 20.0, 10.0, 50.0, 0.5, " blocks"));
      this.healthWithBall = this.add(new NumberSetting("Health with Ball", "", 10.0, 1.0, 20.0, 0.5, " hp"));
      this.ignoreDragonid = this.add(new BooleanSetting("Ignore Dragonid Totem", true));
      this.offhandState = new AutoTotemModule.HandState();
      this.hotbarStates = new AutoTotemModule.HandState[9];
      this.lastOffhand = true;
      this.lastBall = ItemStack.EMPTY;
      this.pendingRestoreSource = -1;
      this.pendingRestoreButton = -1;
      this.lastSwapTick = Integer.MIN_VALUE;
      this.lastDiagnostic = "";

      for (int var1 = 0; var1 < this.hotbarStates.length; var1++) {
         this.hotbarStates[var1] = new AutoTotemModule.HandState();
      }

      this.elytraHealth.visibleWhen(() -> this.modes.isSelected("Elytra"));
      this.fallDistance.visibleWhen(() -> this.modes.isSelected("Fall"));
      this.healthWithBall.visibleWhen(() -> this.modes.isSelected("Crystals"));
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacketSend);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMovementInput);
   }

   private void onMovementInput(MovementInputEvent var1) {
      if (this.isEnabled() && this.stopTicks > 0) {
         var1.setMoveVector(Vec2.ZERO);
         var1.setKeyPresses(Input.EMPTY);
         if (this.pendingRestoreSource >= 0) {
            this.stoppedInputBeforeRestore = true;
         }
      }
   }

   private void clearHandStates() {
      this.offhandState.clear();

      for (AutoTotemModule.HandState var4 : this.hotbarStates) {
         var4.clear();
      }
   }

   private int findTotem(LocalPlayer var1, int var2) {
      for (int var3 = 9; var3 <= 44; var3++) {
         if (var3 != var2 && this.isUsableTotem(var1.containerMenu.getSlot(var3).getItem())) {
            return var3;
         }
      }

      return -1;
   }

   private boolean matches(LocalPlayer var1, int var2, ItemStack var3, int var4) {
      return var2 >= 9 && var2 <= 44 && var2 != var4 && ItemStack.isSameItemSameComponents(var1.containerMenu.getSlot(var2).getItem(), var3);
   }

   @Override
   public void onEnable() {
      this.clearState();
   }

   private void equip(LocalPlayer var1, InteractionHand var2, int var3, int var4, AutoTotemModule.HandState var5, boolean var6) {
      ItemStack var7 = var1.containerMenu.getSlot(var3).getItem();
      if (this.isUsableTotem(var7)) {
         this.clearPendingRestore();
      } else {
         int var8 = this.findTotem(var1, var3);
         if (var8 < 0) {
            this.clearPendingRestore();
            this.diagnostic("no eligible totem in inventory; ignore Dragonid=" + this.ignoreDragonid.get());
         } else {
            AutoSwapModule.INSTANCE.cancelPendingAction();
            if (this.readyToSwap(var8, var4)) {
               if (RecoveredCfClass.releaseUsedHand(var1.isUsingItem(), var1.getUsedItemHand() == var2)) {
                  Minecraft.getInstance().gameMode.releaseUsingItem(var1);
               }

               if (this.swap(var1, var8, var4) && !var5.equipped) {
                  var5.equipped = true;
                  var5.previous = this.isUsableTotem(var7) ? ItemStack.EMPTY : var7.copy();
                  var5.sourceSlot = var8;
               }
            }
         }
      }
   }

   private void restore(LocalPlayer var1, int var2, int var3, AutoTotemModule.HandState var4) {
      if (var4.equipped
         && (
            !var1.isUsingItem()
               || (var2 != 45 || var1.getUsedItemHand() != InteractionHand.OFF_HAND)
                  && (var2 != 36 + var1.getInventory().getSelectedSlot() || var1.getUsedItemHand() != InteractionHand.MAIN_HAND)
         )) {
         ItemStack var5 = var1.containerMenu.getSlot(var2).getItem();
         if (ItemStack.isSameItemSameComponents(var5, var4.previous)) {
            var4.clear();
         } else if (!var5.isEmpty() && !this.isUsableTotem(var5)) {
            var4.clear();
         } else {
            int var6 = this.findPrevious(var1, var4, var2);
            if (var6 >= 0) {
               if (this.swap(var1, var6, var3)) {
                  var4.clear();
               }
            } else if (var4.previous.isEmpty() || !this.hasMatchingItem(var1, var4.previous)) {
               var4.clear();
            }
         }
      }
   }

   @Override
   public void onTick() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && Minecraft.getInstance().level != null) {
         if (this.stopTicks > 0) {
            this.stopTicks--;
         }

         this.normalizeHandSelection();
         if (this.popHoldTicks > 0) {
            this.popHoldTicks--;
         }

         if (this.crystalHoldTicks > 0) {
            this.crystalHoldTicks--;
         }

         if (this.ballGraceTicks > 0) {
            this.ballGraceTicks--;
         }

         if (this.isEnchantedBall(var1.getOffhandItem())) {
            this.lastBall = var1.getOffhandItem().copy();
            if (var1.isUsingItem() || Minecraft.getInstance().options.keyUse.isDown()) {
               this.ballGraceTicks = 4;
            }
         } else if (this.ballGraceTicks == 0) {
            this.lastBall = ItemStack.EMPTY;
         }

         this.refresh(false);
      } else {
         this.clearState();
      }
   }

   public static final class HandState {
      private ItemStack previous = ItemStack.EMPTY;
      private int sourceSlot = -1;
      private boolean equipped;

      private HandState() {
      }

      private void clear() {
         this.previous = ItemStack.EMPTY;
         this.sourceSlot = -1;
         this.equipped = false;
      }
   }
}
