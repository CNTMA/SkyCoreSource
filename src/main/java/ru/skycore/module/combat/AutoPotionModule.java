package ru.skycore.module.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBlClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.NumberSetting;

public final class AutoPotionModule extends Module {
   public static final AutoPotionModule INSTANCE = new AutoPotionModule();
   private RecoveredBlClass tickSubscription;
   private int cooldownTicks;
   private final BooleanSetting speed;
   private final NumberSetting healHealth;
   private final BooleanSetting strength = this.add(new BooleanSetting("Strength", true));
   private int busyTicks;
   private final BooleanSetting fireResistance;
   private final BooleanSetting healing;

   private void onUpdate(PlayerEventBj var1) {
      if (this.isEnabled()) {
         if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
         }

         if (this.busyTicks > 0) {
            this.busyTicks--;
         }

         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var1.player();
         if (var3 != null
            && var2.level != null
            && var2.gameMode != null
            && var2.gui.screen() == null
            && var3 == var2.player
            && var3.isAlive()
            && !var3.isSpectator()
            && var3.connection != null
            && this.cooldownTicks <= 0
            && this.busyTicks <= 0
            && !var3.isUsingItem()
            && !var2.options.keyUse.isDown()
            && var3.containerMenu == var3.inventoryMenu
            && var3.containerMenu.getCarried().isEmpty()
            && !SkycoreClient.modules().get(AutoTotemModule.class).map(AutoTotemModule::isBusy).orElse(false)) {
            List<Holder<MobEffect>> var4 = this.collectNeededEffects(var3);
            if (!var4.isEmpty() && this.throwBurst(var4)) {
               this.cooldownTicks = 15;
               this.busyTicks = 4;
            }
         }
      }
   }

   private boolean isSplashWithEffect(ItemStack var1, Holder<MobEffect> var2) {
      if (var1 != null && var1.is(Items.SPLASH_POTION)) {
         PotionContents var3 = (PotionContents)var1.get(DataComponents.POTION_CONTENTS);
         if (var3 == null) {
            return false;
         }

         for (MobEffectInstance var5 : var3.getAllEffects()) {
            if (var5.is(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      if (this.tickSubscription != null) {
         this.tickSubscription.close();
         this.tickSubscription = null;
      }

      this.cooldownTicks = 0;
      this.busyTicks = 0;
   }

   private AutoPotionModule() {
      super("Auto Potion", "Automatically throws splash potions", Category.COMBAT);
      this.speed = this.add(new BooleanSetting("Speed", true));
      this.fireResistance = this.add(new BooleanSetting("Fire Resistance", true));
      this.healing = this.add(new BooleanSetting("Healing", true));
      this.healHealth = this.add(new NumberSetting("Heal Health", 14.0, 1.0, 20.0, 0.5));
      this.healHealth.visibleWhen(this.healing::get);
   }

   private boolean throwBurst(List<Holder<MobEffect>> var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var3.connection != null && var2.gameMode != null && var3.containerMenu == var3.inventoryMenu) {
         int var4 = var3.getInventory().getSelectedSlot();
         float var5 = var3.getXRot();
         byte var6 = 0;

         try {
            var3.setXRot(90.0F);

            while (!var1.isEmpty()) {
               AutoPotionModule.PotionPick var7 = this.findPotion(var1.removeFirst());
               if (var7 != null && this.throwPotionInBurst(var7.slot(), var4)) {
                  var6 = 1;

                  for (MobEffectInstance var9 : var7.contents().getAllEffects()) {
                     var1.remove(var9.getEffect());
                  }
               }
            }

            return var6 != 0;
         } finally {
            var3.setXRot(var5);
            RecoveredQxClass.switchToHotbarSlot(var4);
            RecoveredQxClass.syncCurrentPlayItem();
         }
      } else {
         return false;
      }
   }

   private AutoPotionModule.PotionPick findPotion(Holder<MobEffect> var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return null;
      }

      for (int var3 = 0; var3 < 36; var3++) {
         ItemStack var4 = var2.getInventory().getItem(var3);
         if (this.isSplashWithEffect(var4, var1) && !var2.getCooldowns().isOnCooldown(var4)) {
            PotionContents var5 = (PotionContents)var4.get(DataComponents.POTION_CONTENTS);
            if (var5 != null) {
               return new AutoPotionModule.PotionPick(var3, var5);
            }
         }
      }

      return null;
   }

   private boolean throwPotionInBurst(int var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (!this.isEnabled() || var4 == null || var4.connection == null || var3.gameMode == null) {
         return false;
      }

      if (var1 >= 9) {
         int var5 = RecoveredQxClass.toMenuSlot(var1);
         RecoveredQxClass.clickSlotId(var5, var2, ContainerInput.SWAP, false);

         try {
            return var3.gameMode.useItem(var4, InteractionHand.MAIN_HAND).consumesAction();
         } finally {
            RecoveredQxClass.clickSlotId(var5, var2, ContainerInput.SWAP, false);
         }
      } else {
         RecoveredQxClass.switchToHotbarSlot(var1);
         return var3.gameMode.useItem(var4, InteractionHand.MAIN_HAND).consumesAction();
      }
   }

   private List<Holder<MobEffect>> collectNeededEffects(LocalPlayer var1) {
      ArrayList var2 = new ArrayList();
      if (this.healing.get() && var1.getHealth() <= this.healHealth.get()) {
         var2.add(MobEffects.INSTANT_HEALTH);
      }

      if (this.strength.get() && !var1.hasEffect(MobEffects.STRENGTH)) {
         var2.add(MobEffects.STRENGTH);
      }

      if (this.speed.get() && !var1.hasEffect(MobEffects.SPEED)) {
         var2.add(MobEffects.SPEED);
      }

      if (this.fireResistance.get() && !var1.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         var2.add(MobEffects.FIRE_RESISTANCE);
      }

      return var2;
   }

   @Override
   public void onEnable() {
      this.cooldownTicks = 0;
      this.busyTicks = 0;
      this.tickSubscription = SkycoreClient.events().subscribe(PlayerEventBj.class, this::onUpdate);
   }

   public record PotionPick(int slot, PotionContents contents) {
      public PotionPick {
      }
   }
}
