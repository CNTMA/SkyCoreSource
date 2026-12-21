package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredRfClass;

public final class SkyCoreElytraProbeModule extends Module {
   private int ticks;
   private int lastAttemptTick;
   private int corrections;
   private int attempts;
   private int glidingTicks;
   public static final SkyCoreElytraProbeModule INSTANCE = new SkyCoreElytraProbeModule();

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null
         && var2.input != null
         && var1.level != null
         && var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
         && !var2.isPassenger()
         && !var2.getAbilities().flying) {
         if (++this.ticks > 400) {
            this.logState(var2, "finished");
            this.setEnabled(false);
         } else {
            if (var2.isFallFlying()) {
               this.glidingTicks++;
            }

            if (this.ticks % 100 == 0) {
               this.logState(var2, "progress");
            }

            if (var2.input.getMoveVector().lengthSquared() != 0.0F) {
               var2.setSprinting(true);
               if (var2.onGround()) {
                  var2.jumpFromGround();
               } else if (!var2.isFallFlying() && var2.getDeltaMovement().y < 0.0 && this.ticks - this.lastAttemptTick >= 5) {
                  RecoveredRfClass.startFallFlying();
                  this.lastAttemptTick = this.ticks;
                  this.attempts++;
               }
            }
         }
      }
   }

   private SkyCoreElytraProbeModule() {
      super("SkyCoreElytraProbe", "Elytra sprint-jump regression probe", Category.MOVEMENT);
      SkycoreClient.events().subscribe(PacketEventBe.class, var1 -> {
         if (this.isEnabled() && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
            this.corrections++;
         }
      });
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.attempts = 0;
      this.corrections = 0;
      this.glidingTicks = 0;
      this.lastAttemptTick = -20;
   }

   public int getAttempts() {
      return this.attempts;
   }

   private void logState(LocalPlayer var1, String var2) {
      Object var10000 = null;
      String var10001 = "[SkyCoreElytraProbe] {} ticks={} glidingTicks={} startAttempts={} corrections={} bps={}";
      Object[] var10002 = new Object[]{
         var2, this.ticks, this.glidingTicks, this.attempts, this.corrections, var1.getDeltaMovement().horizontalDistance() * 20.0
      };
   }

   public int getCorrections() {
      return this.corrections;
   }
}
