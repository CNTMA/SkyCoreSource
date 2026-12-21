package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRfClass;

public final class ElytraFlyModule extends Module {
   private boolean initialCaptured;
   private boolean startedWithElytra;
   public static final ElytraFlyModule INSTANCE = new ElytraFlyModule();

   private void tickSwap() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         LocalPlayer var2 = var1.player;
         if (var2 != null && var1.level != null && var1.gameMode != null && var2.connection != null && var2.containerMenu == var2.inventoryMenu) {
            if (!this.initialCaptured) {
               this.startedWithElytra = var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
               this.initialCaptured = true;
            }

            if (var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
               int var7 = RecoveredQxClass.getChestPlateSlot();
               if (var7 != -1) {
                  RecoveredQxClass.moveItemSwap(var7, 6);
               }
            } else {
               int var3 = RecoveredQxClass.getSlot(Items.ELYTRA);
               if (var3 != -1) {
                  RecoveredQxClass.moveItemSwap(var3, 6);
                  if (!var2.onGround() && !var2.isInWater() && !var2.isInLava()) {
                     RecoveredRfClass.startFallFlying();
                  }
               }
            }
         }
      }
   }

   private ElytraFlyModule() {
      super("ElytraFly", "ФЛАЙ", Category.MOVEMENT);
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> this.tickSwap());
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (this.initialCaptured && var2 != null && var1.gameMode != null && var2.containerMenu == var2.inventoryMenu) {
         boolean var3 = var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
         if (this.startedWithElytra && !var3) {
            int var8 = RecoveredQxClass.getSlot(Items.ELYTRA);
            if (var8 != -1) {
               RecoveredQxClass.moveItemSwap(var8, 6);
            }
         } else if (!this.startedWithElytra && var3) {
            int var4 = RecoveredQxClass.getChestPlateSlot();
            if (var4 != -1) {
               RecoveredQxClass.moveItemSwap(var4, 6);
            }
         }
      }

      this.initialCaptured = false;
      GrimGlideModule.INSTANCE.onElytraFlyToggle();
   }

   @Override
   public void onEnable() {
      this.initialCaptured = false;
      GrimGlideModule.INSTANCE.onElytraFlyToggle();
   }
}
