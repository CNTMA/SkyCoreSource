package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.misc.ElytraHelperModule;
import ru.skycore.recovered.RecoveredMpClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRkClass;

public final class BaggerModule extends Module {
   private long autoBagDeadlineNanos;
   public static final BaggerModule INSTANCE = new BaggerModule();
   private boolean autoBagEquipRequested;
   private long autoBagSpawnSentAtNanos;
   private long autoBagUnfreezeAtNanos;
   private boolean autoBagDirectionChosen;
   private long autoBagSpawnAtNanos;
   private long autoBagTakeoffAtNanos;
   private boolean rejectServer;
   private boolean autoBagTriggered;

   private void tickBagger() {
      if (this.rejectServer) {
         this.setEnabled(false);
      } else {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.level != null && var1.getConnection() != null) {
            this.tickAutoBag(var1, var1.player);
         } else {
            this.failAutoBag("");
         }
      }
   }

   public boolean shouldHideTeleportMessage(Component var1) {
      if (this.autoBagTriggered && var1 != null) {
         String var2 = var1.getString().strip();
         int var3 = !var2.contains("Вы были успешно телепортированы, приятной игры!") && !var2.contains("Ваши координаты:") ? 0 : 1;
         if (var3 != 0 && this.autoBagSpawnSentAtNanos != 0L && this.autoBagUnfreezeAtNanos == 0L) {
            this.autoBagUnfreezeAtNanos = System.nanoTime() + 500000000L;
         }

         return var3 != 0;
      } else {
         return false;
      }
   }

   private boolean chooseAutoBagDirection(Minecraft var1, LocalPlayer var2) {
      if (var1.level == null) {
         return false;
      }

      float var3 = var2.getYRot();
      Vec3 var4 = var2.getEyePosition();
      Vec3 var5 = var2.getBoundingBox().getCenter();

      for (float var9 : new float[]{0.0F, 45.0F, -45.0F, 90.0F, -90.0F, 135.0F, -135.0F, 180.0F}) {
         float var10 = Mth.wrapDegrees(var3 + var9);
         Vec3 var11 = Vec3.directionFromRotation(-55.0F, var10).scale(12.0);
         Vec3 var12 = Vec3.directionFromRotation(0.0F, var10 + 90.0F).scale(0.35);
         byte var13 = 1;

         for (Vec3 var17 : new Vec3[]{var4, var5, var5.add(var12), var5.subtract(var12)}) {
            BlockHitResult var18 = var1.level.clip(new ClipContext(var17, var17.add(var11), Block.COLLIDER, Fluid.NONE, var2));
            if (var18.getType() != Type.MISS) {
               var13 = 0;
               break;
            }
         }

         if (var13 != 0) {
            var2.setYRot(var10);
            return true;
         }
      }

      return false;
   }

   private BaggerModule() {
      super("Bagger", "Багает античит давая большие возможности", Category.MOVEMENT);
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> {
         if (this.isEnabled()) {
            this.tickBagger();
         }
      });
   }

   @Override
   public void onDisable() {
      this.rejectServer = false;
      if (this.autoBagTriggered) {
         this.resetAutoBag();
      }
   }

   private void failAutoBag(String var1) {
      this.setEnabled(false);
      RecoveredQqClass.displayInfo(var1);
   }

   private void resetAutoBag() {
      this.autoBagTriggered = false;
      this.autoBagSpawnAtNanos = 0L;
      this.autoBagSpawnSentAtNanos = 0L;
      this.autoBagUnfreezeAtNanos = 0L;
      this.autoBagDeadlineNanos = 0L;
      this.autoBagTakeoffAtNanos = 0L;
      this.autoBagEquipRequested = false;
      this.autoBagDirectionChosen = false;
      ElytraHelperModule.INSTANCE.endAutoBagTakeoff();
      RecoveredMpClass.end();
   }

   public void onPositionCorrection() {
      if (this.isAutoBagActive() && this.autoBagSpawnSentAtNanos != 0L && this.autoBagUnfreezeAtNanos == 0L) {
         this.autoBagUnfreezeAtNanos = System.nanoTime() + 500000000L;
      }
   }

   public boolean isAutoBagActive() {
      return this.isEnabled() && this.autoBagTriggered;
   }

   @Override
   public void onEnable() {
      this.rejectServer = !RecoveredRkClass.isConnectedToServer("reallyworld");
      if (this.rejectServer) {
         RecoveredQqClass.displayWarning("Bagger работает только на ReallyWorld.");
      }
   }

   private void tickAutoBag(Minecraft var1, LocalPlayer var2) {
      long var3 = System.nanoTime();
      if (!this.autoBagTriggered) {
         if (var1.gui.screen() == null) {
            int var12 = !var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA) && RecoveredQxClass.getSlot(Items.ELYTRA) == -1 ? 0 : 1;
            if (var12 != 0 && this.hasAutoBagRocket(var2)) {
               this.autoBagTriggered = true;
               this.autoBagDeadlineNanos = var3 + 15000000000L;
               RecoveredMpClass.begin();
               var1.getSoundManager().stop(SoundEvents.ELYTRA_FLYING.location(), null);
            } else {
               this.failAutoBag("AutoBag: нужны элитры и фейерверк.");
            }
         }
      } else if (this.autoBagSpawnSentAtNanos == 0L) {
         if (this.autoBagSpawnAtNanos != 0L) {
            if (var3 - this.autoBagSpawnAtNanos >= 0L) {
               this.autoBagSpawnSentAtNanos = var3;
               var2.connection.sendCommand("spawn");
            }
         } else if (!var2.isAlive() || var3 - this.autoBagDeadlineNanos >= 0L) {
            this.failAutoBag("");
         } else if (RecoveredMpClass.failed()) {
            this.failAutoBag("");
         } else if (this.autoBagTakeoffAtNanos == 0L) {
            if (RecoveredMpClass.ready()) {
               var2.connection.sendCommand("rtpdefault");
               this.autoBagTakeoffAtNanos = System.nanoTime() + 2000000000L;
            }
         } else if (var3 - this.autoBagTakeoffAtNanos >= 0L) {
            if (!var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
               int var11 = RecoveredQxClass.getSlot(Items.ELYTRA);
               if (var11 < 0) {
                  this.failAutoBag("");
               } else if (!this.autoBagEquipRequested && var2.containerMenu == var2.inventoryMenu) {
                  this.autoBagEquipRequested = true;
                  RecoveredQxClass.moveItemSwap(var11, 6);
               }
            } else {
               if (!this.autoBagDirectionChosen) {
                  if (!this.chooseAutoBagDirection(var1, var2)) {
                     this.failAutoBag("");
                     return;
                  }

                  this.autoBagDirectionChosen = true;
               }

               var2.setXRot(-55.0F);
               ElytraHelperModule var10 = ElytraHelperModule.INSTANCE;
               var10.beginAutoBagTakeoff();
               long var6 = var10.autoBagRocketUsedAtNanos();
               if (var6 != 0L) {
                  this.autoBagSpawnAtNanos = var6 + 1000000000L;
               }
            }
         }
      } else if (this.autoBagUnfreezeAtNanos != 0L && var3 - this.autoBagUnfreezeAtNanos >= 0L || var3 - this.autoBagSpawnSentAtNanos >= 3000000000L) {
         int var5 = this.autoBagUnfreezeAtNanos != 0L ? 1 : 0;
         this.setEnabled(false);
         RecoveredQqClass.displayInfo(var5 != 0 ? "GrimGlide работает в вверх, удачной игры!" : "");
      }
   }

   private boolean hasAutoBagRocket(LocalPlayer var1) {
      return var1.getMainHandItem().is(Items.FIREWORK_ROCKET)
         || var1.getOffhandItem().is(Items.FIREWORK_ROCKET)
         || RecoveredQxClass.getSlot(Items.FIREWORK_ROCKET) != -1;
   }
}
