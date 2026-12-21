package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBi;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredGjClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredRiClass;
import ru.skycore.recovered.RecoveredSlClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.NumberSetting;

public final class ElytraMotionModule extends Module {
   private Packet<?> allowedPacket;
   private Vec3 savedDelta;
   private final BooleanSetting bypass;
   private final RecoveredGjClass hold;
   public static final ElytraMotionModule INSTANCE = new ElytraMotionModule();
   private boolean freezing;
   private final NumberSetting distance = this.add(new NumberSetting("Дистанция", "", 1.5, 1.0, 3.0, 0.1, " blocks"));
   private boolean improveFreezeLatch;

   private void onInput(MovementInputEvent var1) {
      if (this.isEnabled()) {
         if (this.isBypassFrozen()) {
            var1.clearMovement(false, false);
         } else if (this.improveFreezeLatch) {
            var1.clearMovement(false, true);
            var1.setJump(false);
         }
      }
   }

   private boolean inStoppingWindow(LocalPlayer var1, LivingEntity var2, Vec3 var3) {
      double var4 = this.distance.get();
      if (RecoveredSlClass.getStrictDistance(var2) <= var4) {
         return true;
      }

      Vec3 var6 = var2.position().subtract(var2.xo, var2.yo, var2.zo);
      Vec3 var7 = var1.getEyePosition().add(var3);
      Vec3 var8 = RecoveredSlClass.getClosestPoint(var7, var2.getBoundingBox().move(var6));
      return var7.distanceTo(var8) <= var4;
   }

   public void beforeServerCorrection(ClientboundPlayerPositionPacket var1) {
      if (this.isBypassFrozen()) {
         this.hold.correct(var1.change(), var1.relatives());
      }
   }

   public void restoreAfterServerCorrection(LocalPlayer var1) {
      if (this.isBypassFrozen() && var1 == Minecraft.getInstance().player) {
         this.freezeClientState(var1);
      }
   }

   private ElytraMotionModule() {
      super("Elytra Motion", "Stops elytra movement near aura targets", Category.MOVEMENT);
      this.bypass = this.add(new BooleanSetting("Bypass Rw", false));
      this.hold = new RecoveredGjClass();
      this.savedDelta = Vec3.ZERO;
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onInput);
      SkycoreClient.events().subscribe(PlayerEventBi.class, var1 -> {
         if (this.isBypassFrozen()) {
            this.freezeClientState(var1.player());
         }
      });
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.clearState());
   }

   private void releaseBypass(boolean var1) {
      if (this.hold.active()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         boolean var4 = this.hold.matches(var3, var2.level, var2.getConnection());
         Vec3 var5 = this.hold.position();
         Vec3 var6 = this.hold.resumeVelocity();
         this.hold.clear();
         this.freezing = false;
         if (var1 && var4 && !AirStuckModule.INSTANCE.isFrozen()) {
            var3.setPos(var5.x, var5.y, var5.z);
            var3.xo = var5.x;
            var3.yo = var5.y;
            var3.zo = var5.z;
            var3.setDeltaMovement(var6);
            var3.setOnGround(var6.y <= 0.0 && !var2.level.noCollision(var3, var3.getBoundingBox().move(0.0, -0.05, 0.0)));
            this.sendAllowed(new ServerboundPlayerInputPacket(var3.input == null ? Input.EMPTY : var3.input.keyPresses));
            if (RecoveredRiClass.sprinting(var3) != var3.isSprinting()) {
               this.sendAllowed(new ServerboundPlayerCommandPacket(var3, var3.isSprinting() ? Action.START_SPRINTING : Action.STOP_SPRINTING));
            }
         }
      }
   }

   private void clearState() {
      this.hold.clear();
      this.freezing = false;
      this.improveFreezeLatch = false;
      this.savedDelta = Vec3.ZERO;
   }

   public boolean interceptOutgoing(Packet<?> var1) {
      return var1 != this.allowedPacket && this.isBypassFrozen() && RecoveredGjClass.suppresses(var1.getClass());
   }

   private LivingEntity auraTarget() {
      AttackAuraModule var1 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
      return var1 == null ? null : var1.currentTarget();
   }

   private void sendAllowed(Packet<?> var1) {
      Packet var2 = this.allowedPacket;
      this.allowedPacket = var1;

      try {
         RecoveredRcClass.sendSilentPacket(var1);
      } finally {
         this.allowedPacket = var2;
      }
   }

   private void setImproveFreezeActive(boolean var1) {
      if (this.improveFreezeLatch != var1) {
         this.improveFreezeLatch = var1;
         if (!var1) {
            this.savedDelta = Vec3.ZERO;
         }
      }
   }

   @Override
   public void onDisable() {
      try {
         this.setImproveFreezeActive(false);
         this.releaseBypass(true);
      } finally {
         this.clearState();
      }
   }

   public boolean isBypassFrozen() {
      Minecraft var1 = Minecraft.getInstance();
      return this.isEnabled() && this.bypass.get() && !AirStuckModule.INSTANCE.isFrozen() && this.hold.matches(var1.player, var1.level, var1.getConnection());
   }

   private void onPreTick(PlayerEventBj var1) {
      if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var1.player();
         if (this.hold.active()) {
            if (!this.hold.matches(var3, var2.level, var2.getConnection())) {
               this.hold.clear();
               this.freezing = false;
            } else if (this.bypass.get() && var3.isAlive() && var3.isFallFlying() && this.auraTarget() != null && !AirStuckModule.INSTANCE.isFrozen()) {
               this.freezeClientState(var3);
            } else {
               this.releaseBypass(!AirStuckModule.INSTANCE.isFrozen());
            }
         }

         if (var3 != null && !this.improveFreezeLatch && !this.hold.active()) {
            this.savedDelta = var3.getDeltaMovement();
         }
      }
   }

   @Override
   public void onEnable() {
      this.clearState();
   }

   private void freezeClientState(LocalPlayer var1) {
      if (this.isEnabled() && this.bypass.get()) {
         Minecraft var2 = Minecraft.getInstance();
         if (this.hold.matches(var1, var2.level, var2.getConnection())) {
            Vec3 var3 = this.hold.position();
            var1.setDeltaMovement(Vec3.ZERO);
            var1.setPos(var3.x, var3.y, var3.z);
            var1.xo = var3.x;
            var1.yo = var3.y;
            var1.zo = var3.z;
            var1.fallDistance = 0.0;
         }
      }
   }

   public boolean isFreezing() {
      return this.isEnabled() && this.freezing;
   }

   public Vec3 onMove(Vec3 var1) {
      if (!this.isEnabled()) {
         return var1;
      }

      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var2.level != null) {
         if (this.hold.active() && !this.hold.matches(var3, var2.level, var2.getConnection())) {
            this.hold.clear();
         }

         if (AirStuckModule.INSTANCE.isFrozen()) {
            this.setImproveFreezeActive(false);
            this.releaseBypass(false);
            this.freezing = false;
            return var1;
         }

         LivingEntity var4 = this.auraTarget();
         Vec3 var5 = this.hold.active() ? this.hold.savedVelocity() : var1;
         int var6 = var3.isAlive()
               && var3.isFallFlying()
               && var4 != null
               && ElytraTargetModule.INSTANCE.isMotionCompatible(var4)
               && this.inStoppingWindow(var3, var4, var5)
            ? 1
            : 0;
         if (var6 == 0) {
            this.setImproveFreezeActive(false);
            this.releaseBypass(true);
            this.freezing = false;
            return var1;
         }

         if (this.bypass.get() && var2.getConnection() != null) {
            this.setImproveFreezeActive(false);
            if (!this.hold.active()) {
               this.hold.begin(var3, var2.level, var2.getConnection(), var3.position(), var3.getDeltaMovement(), var3.getYRot(), var3.getXRot());
               this.sendAllowed(new ServerboundPlayerInputPacket(Input.EMPTY));
               if (RecoveredRiClass.sprinting(var3)) {
                  this.sendAllowed(new ServerboundPlayerCommandPacket(var3, Action.STOP_SPRINTING));
               }
            }

            this.freezeClientState(var3);
         } else {
            this.releaseBypass(true);
            this.setImproveFreezeActive(true);
         }

         this.freezing = true;
         return Vec3.ZERO;
      } else {
         this.clearState();
         return var1;
      }
   }
}
