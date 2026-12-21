package ru.skycore.module.combat;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.skycore.command.impl.FakeplayerCommand;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredWvClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;

public final class AntiBotModule extends Module {
   private final BooleanSetting cakeAirborneOnly;
   public static final AntiBotModule INSTANCE = new AntiBotModule();
   public static final List<Player> bots = new ArrayList<>();
   private static final EquipmentSlot[] ARMOR = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
   private final ModeSetting mode = this.add(new ModeSetting("Bypass", "ReallyWorld", "ReallyWorld", "Matrix", "CakeWorld"));
   private final RecoveredWvClass timer;

   private boolean isIronArmor(ItemStack var1) {
      return var1.is(Items.IRON_HELMET) || var1.is(Items.IRON_CHESTPLATE) || var1.is(Items.IRON_LEGGINGS) || var1.is(Items.IRON_BOOTS);
   }

   private AntiBotModule() {
      super("Anti Bot", "Filters out bots", Category.COMBAT);
      this.cakeAirborneOnly = this.add(new BooleanSetting("Airborne Only", true));
      this.timer = new RecoveredWvClass();
      this.cakeAirborneOnly.visibleWhen(() -> this.mode.is("CakeWorld"));
   }

   @Override
   public void onEnable() {
      bots.clear();
   }

   private boolean isNaked(Player var1) {
      return var1.getArmorValue() == 0;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         if (this.timer.finished(10000L) && !bots.isEmpty()) {
            bots.clear();
            this.timer.reset();
         }

         for (Player var4 : var1.level.players()) {
            if (var4 != null && var4 != var2) {
               byte var5 = 0;
               if (this.mode.is("ReallyWorld")) {
                  var5 = (byte)(this.reallyWorldCheck(var4) ? 1 : 0);
               } else if (this.mode.is("Matrix")) {
                  String var6 = var4.getName().getString();
                  UUID var7 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var6).getBytes(StandardCharsets.UTF_8));
                  var5 = (byte)(!var4.getUUID().equals(var7) ? 1 : 0);
               } else if (this.mode.is("CakeWorld")) {
                  var5 = (byte)(this.cakeWorldCheck(var4) ? 1 : 0);
               }

               if (var5 != 0) {
                  if (!bots.contains(var4)) {
                     bots.add(var4);
                  }
               } else if (this.mode.is("ReallyWorld") || this.mode.is("CakeWorld")) {
                  bots.remove(var4);
               }
            }
         }
      }
   }

   private boolean isLeatherArmor(ItemStack var1) {
      return var1.is(Items.LEATHER_HELMET) || var1.is(Items.LEATHER_CHESTPLATE) || var1.is(Items.LEATHER_LEGGINGS) || var1.is(Items.LEATHER_BOOTS);
   }

   private boolean reallyWorldCheck(Player var1) {
      byte var2 = 0;

      for (int var3 = 0; var3 < 4; var3++) {
         ItemStack var4 = this.getArmor(var1, var3);
         if (!var4.isEmpty()) {
            boolean var5 = this.isLeatherArmor(var4);
            boolean var6 = this.isIronArmor(var4);
            if (var5 || var6) {
               var2 = 1;
            }
         }
      }

      byte var11 = 1;

      for (int var12 = 0; var12 < 4; var12++) {
         ItemStack var14 = this.getArmor(var1, var12);
         if (!var14.isEmpty() && var14.isEnchanted()) {
            var11 = 0;
            break;
         }
      }

      byte var13 = 1;

      for (int var15 = 0; var15 < 4; var15++) {
         ItemStack var17 = this.getArmor(var1, var15);
         if (!var17.isEmpty() && var17.isDamaged()) {
            var13 = 0;
            break;
         }
      }

      byte var16 = 1;

      for (int var18 = 0; var18 < 4; var18++) {
         ItemStack var7 = this.getArmor(var1, var18);
         if (!var7.isEmpty() && this.isLeatherArmor(var7) && var7.has(DataComponents.DYED_COLOR)) {
            var16 = 0;
            break;
         }
      }

      boolean var19 = var1.getOffhandItem().isEmpty();
      int var20 = var1.getFoodData().getFoodLevel() == 20 ? 1 : 0;
      return var2 != 0 && var11 != 0 && var13 != 0 && var16 != 0 && var19 && var20 != 0;
   }

   @Override
   public void onDisable() {
      bots.clear();
   }

   private boolean cakeWorldCheck(Player var1) {
      if (this.isNaked(var1) && this.isInvisible(var1)) {
         return !this.cakeAirborneOnly.get()
            ? true
            : !var1.onGround() && !var1.isInWater() && !var1.onClimbable() && !var1.isPassenger() && !var1.isFallFlying();
      } else {
         return false;
      }
   }

   public static boolean isBot(Player var0) {
      return var0 != null && !FakeplayerCommand.isFake(var0) ? INSTANCE.isEnabled() && bots.contains(var0) : false;
   }

   private ItemStack getArmor(Player var1, int var2) {
      return var1.getItemBySlot(ARMOR[var2]);
   }

   private boolean isInvisible(Player var1) {
      return var1.isInvisible() || var1.hasEffect(MobEffects.INVISIBILITY);
   }
}
