package ru.skycore.module.movement;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBi;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredRtClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class AirStuckModule extends Module {
   public static final String NORMAL = "Обычный";
   public static final String REALLY_WORLD = "ReallyWorld";
   private final ModeSetting mode = this.add(new ModeSetting("Режим", "Обычный", "Обычный", "ReallyWorld"));
   private final BooleanSetting extraDistance;
   public static final AirStuckModule INSTANCE = new AirStuckModule();
   private final RecoveredRtClass runtime;
   private final BooleanSetting swapChestplate = this.add(new BooleanSetting("Свап нагрудника", false));
   private final DoubleSetting attackDistance;
   private final BooleanSetting catchMoment = this.add(new BooleanSetting("Ловить момент", true));

   private boolean isNetworkMode() {
      return this.mode.is("ReallyWorld");
   }

   public Vec3 onMove(LocalPlayer var1, Vec3 var2) {
      return this.isFrozen() ? this.runtime.move(var1, var2) : var2;
   }

   @Override
   public void onDisable() {
      this.runtime.disable();
   }

   @Override
   public void onEnable() {
      this.runtime.enable();
   }

   public Vec3 frozenCameraPosition() {
      return this.runtime.cameraPosition();
   }

   public double extraAttackDistance() {
      return this.attackDistance.get();
   }

   public boolean isFrozen() {
      return this.isEnabled() && this.runtime.frozen();
   }

   public boolean interceptOutgoing(Packet<?> var1) {
      return this.runtime.intercept(var1);
   }

   public boolean usesExtraAttackDistance() {
      return this.extraDistance.get() && this.isFrozen();
   }

   public boolean shouldSuppressVanillaPosition() {
      return this.isFrozen() && this.runtime.suppressVanillaPosition();
   }

   public void restoreAfterServerCorrection(LocalPlayer var1) {
      this.runtime.afterCorrection(var1);
   }

   public boolean isPausingSwap() {
      return this.runtime.pausingSwap();
   }

   public Vec3 frozenPosition() {
      return this.runtime.frozenPosition();
   }

   private AirStuckModule() {
      super("AirStuck", "Замораживает модель игрока в воздухе", Category.MOVEMENT);
      this.extraDistance = this.add(new BooleanSetting("Доп. дистанция", false));
      this.attackDistance = this.add(new DoubleSetting("Дистанция атаки", 3.0, 3.0, 6.0, 0.1));
      this.runtime = new RecoveredRtClass(this::isEnabled, this::isNetworkMode, this.catchMoment::get, this.swapChestplate::get);
      this.attackDistance.visibleWhen(this.extraDistance::get);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> {
         if (this.isEnabled()) {
            this.runtime.preTick(var1.player());
         }
      });
      SkycoreClient.events().subscribe(PlayerEventBi.class, var1 -> {
         if (this.isEnabled()) {
            this.runtime.postTick(var1.player());
         }
      });
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.runtime.worldChanged(Minecraft.getInstance());
         if (this.catchMoment.get() && this.isEnabled()) {
            this.setEnabled(false);
         }
      });
      ClientTickEvents.START_CLIENT_TICK.register(this.runtime::clientTickWhileDisabled);
   }

   public void beforeServerCorrection(ClientboundPlayerPositionPacket var1) {
      this.runtime.beforeCorrection(var1);
   }
}
