package ru.skycore.module.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredTbClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetting;

public final class FTHelperModule extends Module {
   private final BooleanSetting windChargeAutoJump;
   private final ModeSetting windChargeMode;
   private int aimDownTicks;
   private final List<FTHelperModule.ActionBind> actions;
   private FTHelperModule.ActionBind pending;
   private final KeybindSetting openShulker;
   public static final FTHelperModule INSTANCE = new FTHelperModule();
   private final ModeSetting serverMode = this.add(new ModeSetting("Server Mode", "FT", "FT", "Others"));
   private final ModeSetting buffThrowMode;

   private void onKey(KeyInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(var1.key().key());
      }
   }

   private void queue(FTHelperModule.ActionBind var1) {
      if (this.pending == null) {
         this.pending = var1;
         this.aimDownTicks = 0;
      }
   }

   private void useSlotWithPitch(LocalPlayer var1, int var2, float var3) {
      if (var1.connection != null) {
         int var4 = var1.getInventory().getSelectedSlot();
         if (var2 < 9) {
            RecoveredQxClass.switchToHotbarSlot(var2);
            var1.connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, var1.getYRot(), var3));
            RecoveredQxClass.switchToHotbarSlot(var4);
         } else {
            int var5 = RecoveredQxClass.toMenuSlot(var2);
            RecoveredQxClass.clickSlotId(var5, var4, ContainerInput.SWAP, false);
            RecoveredQxClass.syncCurrentPlayItem();
            var1.connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, var1.getYRot(), var3));
            RecoveredQxClass.clickSlotId(var5, var4, ContainerInput.SWAP, false);
            RecoveredQxClass.syncCurrentPlayItem();
         }
      }
   }

   private void register(String var1, String var2, boolean var3, boolean var4, boolean var5, String[] var6, String[] var7) {
      KeybindSetting var8 = this.add(new KeybindSetting(var2, -1));
      this.actions.add(new FTHelperModule.ActionBind(var1, var2, var3, var4, var5, var6, var7, var8));
   }

   private void handleBind(int var1) {
      if (var1 != -1) {
         if (var1 == this.openShulker.get()) {
            this.openShulkerNow();
         } else {
            for (FTHelperModule.ActionBind var3 : this.actions) {
               if (var3.bind.get() != -1 && var3.bind.get() == var1) {
                  this.queue(var3);
                  return;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.clearPending();
   }

   private void useWindCharge(LocalPlayer var1) {
      int var2 = RecoveredQxClass.getSlot(Items.WIND_CHARGE);
      if (var2 < 0) {
         if (var1.getOffhandItem().isEmpty() || !var1.getOffhandItem().is(Items.WIND_CHARGE)) {
            RecoveredQqClass.displayWarning(RecoveredUuClass.text("Wind Charge not found"));
         } else if (this.windChargeMode.is("Under self")) {
            this.useHandWithPitch(var1, InteractionHand.OFF_HAND, 90.0F);
         } else {
            RecoveredQxClass.useItem(InteractionHand.OFF_HAND);
         }
      } else {
         if (this.windChargeMode.is("Under self") && this.windChargeAutoJump.get() && Minecraft.getInstance().options != null) {
            Minecraft.getInstance().options.keyJump.setDown(true);
         }

         if (this.windChargeMode.is("Under self")) {
            this.useSlotWithPitch(var1, var2, 90.0F);
         } else {
            RecoveredQxClass.inventorySwapClickSlot(var2);
         }
      }
   }

   private void useHandWithPitch(LocalPlayer var1, InteractionHand var2, float var3) {
      if (var1.connection != null) {
         var1.connection.send(new ServerboundUseItemPacket(var2, 0, var1.getYRot(), var3));
      }
   }

   private boolean matchesStack(ItemStack var1, String[] var2, FTHelperModule.ActionBind var3) {
      if (var1 != null && !var1.isEmpty()) {
         if (var3.matchByItem) {
            return var1.is(Items.WIND_CHARGE);
         }

         String var4 = var1.getHoverName().getString().toLowerCase(Locale.ROOT);

         for (String var8 : var2) {
            if (var8 != null && !var8.isEmpty() && var4.contains(var8.toLowerCase(Locale.ROOT))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void clearPending() {
      this.pending = null;
      this.aimDownTicks = 0;
   }

   @Override
   public void onTick() {
      if (this.isEnabled() && this.pending != null) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 == null || var1.connection == null) {
            this.clearPending();
         } else if (this.shouldAimDown(this.pending) && this.aimDownTicks < 3) {
            this.aimPitchDown(var1);
            this.aimDownTicks++;
         } else {
            FTHelperModule.ActionBind var2 = this.pending;
            this.clearPending();
            if (var2.matchByItem) {
               this.useWindCharge(var1);
            } else {
               this.useByName(var2);
            }
         }
      }
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   private void onMouse(MouseInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         this.handleBind(1000 + var1.button().button());
      }
   }

   private void aimPitchDown(LocalPlayer var1) {
      float var2 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreeYaw() : var1.getYRot();
      if (!RecoveredTbClass.isActive()) {
         RecoveredTbClass.setFreeYaw(var2);
         RecoveredTbClass.setFreePitch(var1.getXRot());
         RecoveredTbClass.setActive(true);
      }

      RecoveredTeClass.updateExact(new RecoveredTdClass(var1.getYRot(), 90.0F), 12, 2);
   }

   private FTHelperModule() {
      super("FT Helper", "FunTime item binds (no HUD)", Category.MISC);
      this.windChargeMode = this.add(new ModeSetting("Wind Charge", "Under self", "Under self", "Crosshair"));
      this.windChargeAutoJump = this.add(new BooleanSetting("Auto Jump", false));
      this.buffThrowMode = this.add(new ModeSetting("Buff throw", "Crosshair", "Crosshair", "Under self"));
      this.openShulker = this.add(new KeybindSetting("Open Shulker", -1));
      this.actions = new ArrayList<>();
      this.windChargeAutoJump.visibleWhen(() -> this.windChargeMode.is("Under self"));
      this.register("GodsAura", "Gods Aura", false, false, false, new String[]{"божья аура"}, new String[]{"божья аура", "god's aura", "gods aura"});
      this.register("Trap", "Trap", false, false, false, new String[]{"трапка"}, new String[]{"трапка", "trap"});
      this.register("Plast", "Plast", false, false, false, new String[]{"пласт"}, new String[]{"пласт", "plast"});
      this.register("Disorientation", "Disorientation", false, false, false, new String[]{"дезориентация"}, new String[]{"дезориентация", "disorientation"});
      this.register("VisibleDust", "Visible Dust", false, false, false, new String[]{"явная пыль"}, new String[]{"явная пыль", "visible dust"});
      this.register("FreezeBall", "Freeze Ball", false, false, false, new String[]{"снежок заморозки"}, new String[]{"снежок заморозки", "freeze ball"});
      this.register("FieryTornado", "Fiery Tornado", false, false, false, new String[]{"огненный смерч"}, new String[]{"огненный смерч", "fiery tornado"});
      this.register("WindCharge", "Wind Charge", false, false, true, new String[]{"wind charge", "заряд ветра"}, new String[]{"wind charge", "заряд ветра"});
      this.register("PotionAssassin", "Assassin Potion", true, false, false, new String[]{"зелье ассасина"}, new String[]{"зелье ассасина"});
      this.register("PotionHolyWater", "Holy Water", true, false, false, new String[]{"святая вода"}, new String[]{"святая вода"});
      this.register("PotionRage", "Rage Potion", true, false, false, new String[]{"зелье гнева"}, new String[]{"зелье гнева"});
      this.register("PotionPaladin", "Paladin Potion", true, false, false, new String[]{"зелье палладина"}, new String[]{"зелье палладина"});
      this.register("PotionPopper", "Popper", true, true, false, new String[]{"хлопушка"}, new String[]{"хлопушка"});
      this.register("PotionRadiation", "Radiation Potion", true, true, false, new String[]{"зелье радиации"}, new String[]{"зелье радиации"});
      this.register("PotionDrowsiness", "Drowsiness Potion", true, true, false, new String[]{"зелье снотворного"}, new String[]{"зелье снотворного"});
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
   }

   private void useByName(FTHelperModule.ActionBind var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null) {
         String[] var3 = this.serverMode.is("FT") ? var1.ftTags : var1.otherTags;
         if (var2.getOffhandItem().isEmpty() || !this.matchesStack(var2.getOffhandItem(), var3, var1)) {
            int var4 = -1;

            for (int var5 = 0; var5 < 36; var5++) {
               if (this.matchesStack(var2.getInventory().getItem(var5), var3, var1)) {
                  var4 = var5;
                  break;
               }
            }

            if (var4 < 0) {
               RecoveredQqClass.displayWarning(RecoveredUuClass.format("%s not found", var1.label));
            } else if (this.shouldAimDown(var1)) {
               this.useSlotWithPitch(var2, var4, 90.0F);
            } else {
               RecoveredQxClass.inventorySwapClickSlot(var4);
            }
         } else if (this.shouldAimDown(var1)) {
            this.useHandWithPitch(var2, InteractionHand.OFF_HAND, 90.0F);
         } else {
            RecoveredQxClass.useItem(InteractionHand.OFF_HAND);
         }
      }
   }

   private boolean shouldAimDown(FTHelperModule.ActionBind var1) {
      if (var1.matchByItem) {
         return this.windChargeMode.is("Under self");
      } else {
         return var1.splash && !var1.debuff ? this.buffThrowMode.is("Under self") : false;
      }
   }

   private void openShulkerNow() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && Minecraft.getInstance().gameMode != null) {
         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = var1.getInventory().getItem(var2);
            if (!var3.isEmpty() && var3.getItem() instanceof BlockItem var4 && var4.getBlock() instanceof ShulkerBoxBlock) {
               RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(var2), 1, ContainerInput.PICKUP, false);
               return;
            }
         }

         RecoveredQqClass.displayWarning(RecoveredUuClass.text("No shulker in inventory"));
      }
   }

   public record ActionBind(
      String id, String label, boolean splash, boolean debuff, boolean matchByItem, String[] ftTags, String[] otherTags, KeybindSetting bind
   ) {
      public ActionBind {
      }
   }
}
