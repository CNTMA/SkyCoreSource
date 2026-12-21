package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.mixin.LivingEntityMixin_x;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;

public final class GrimGlideModule extends Module {
   private final BooleanSetting setMaxSpeed;
   private boolean flag;
   private int flagTicks;
   private int positionCorrections;
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "Reallyworld 2", "Reallyworld 1", "Reallyworld 2", "Reallyworld 3"));
   private long disablerRevision;
   private String previousMode;
   private final GrimGlideModule.DisablerTickGate disablerTickGate;
   public static final GrimGlideModule INSTANCE = new GrimGlideModule();

   public boolean configureLocalStartTest(double var1, double var3) {
      this.mode.set("Reallyworld 2");
      return true;
   }

   public Vec3 flightVelocity(LocalPlayer var1, Vec3 var2) {
      if (var1 == Minecraft.getInstance().player && this.shouldUseVanillaGlideLook()) {
         boolean var3 = this.mode.is("Reallyworld 3");
         if (var3) {
            if (var1.onGround()) {
               return var2;
            }

            if (this.setMaxSpeed.get()) {
               return SuperFireworkModule.reallyWorldGlideVelocity(var1, var2);
            }
         }

         Vec3 var4 = var1.getDeltaMovement();
         Vec3 var5 = var1.getLookAngle();
         float var6 = var1.getXRot() * (float) (Math.PI / 180.0);
         double var7 = Math.sqrt(var5.x * var5.x + var5.z * var5.z);
         double var9 = var4.horizontalDistance();
         double var11 = var3 ? ((LivingEntityMixin_x)var1).skycore$getEffectiveGravity() : var1.getGravity();
         double var13 = var4.y <= 0.0 && var1.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(var11, 0.01) : var11;
         double var15 = Mth.square(Math.cos(var6));
         var4 = var4.add(0.0, var13 * (-1.0 + var15 * 0.75), 0.0);
         if (var4.y < 0.0 && var7 > 0.0) {
            double var17 = var4.y * -0.1 * var15;
            var4 = var4.add(var5.x * var17 / var7, var17, var5.z * var17 / var7);
         }

         if (var6 < 0.0F && var7 > 0.0) {
            double var22 = var9 * -Mth.sin(var6) * (var3 ? 0.04F : 0.04);
            var4 = var4.add(-var5.x * var22 / var7, var22 * 3.2, -var5.z * var22 / var7);
         }

         if (var7 > 0.0) {
            var4 = var4.add((var5.x / var7 * var9 - var4.x) * 0.1, 0.0, (var5.z / var7 * var9 - var4.z) * 0.1);
         }

         if (var3) {
            double var24 = Math.toRadians(var1.getYRot());
            Vec3 var25 = var4.multiply(0.99F, 0.98F, 0.99F).add(-Math.sin(var24) * 0.09F, 0.03F, Math.cos(var24) * 0.09F);
            return SuperFireworkModule.capReallyWorldGlideVelocity(var1, var25);
         }

         boolean var18 = this.mode.is("Reallyworld 1");
         Vec3 var23;
         if (this.flagTicks >= (var18 ? 1 : 0)) {
            double var19 = Math.toRadians(var1.getYRot());
            var23 = var4.multiply(0.99, 0.98F, 0.99).add(-Math.sin(var19) * (var18 ? 0.09 : 0.09999), 0.03, Math.cos(var19) * 0.09);
         } else {
            var23 = var4.multiply(var18 ? 0.3 : 0.6, 0.3, var18 ? 0.3 : 0.6);
         }

         return var23;
      } else {
         return var2;
      }
   }

   private void clear() {
      this.flagTicks = 0;
      this.flag = false;
      this.resetDisablerTiming();
      this.disablerTickGate.reset();
   }

   private boolean flightLogicEnabled() {
      return this.isEnabled() || ElytraFlyModule.INSTANCE.isEnabled();
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   public int getPositionCorrectionCount() {
      return this.positionCorrections;
   }

   private GrimGlideModule() {
      super("GrimGlide", "Ускоряет полёт на элитрах без фейерверков", Category.MOVEMENT);
      this.setMaxSpeed = this.add(new BooleanSetting("Выставлять максимальную скорость", false));
      this.disablerTickGate = new GrimGlideModule.DisablerTickGate();
      this.setMaxSpeed.visibleWhen(() -> this.mode.is("Reallyworld 3"));
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> this.onGameTick());
   }

   public void onElytraFlyToggle() {
      this.flagTicks = 0;
      this.flag = false;
      this.resetDisablerTiming();
      this.disablerTickGate.reset();
   }

   private void onGameTick() {
      if (this.isEnabled()) {
         if (!this.mode.get().equals(this.previousMode)) {
            this.previousMode = this.mode.get();
            this.flagTicks = 0;
            this.flag = false;
            this.resetDisablerTiming();
            this.disablerTickGate.reset();
         }

         if (this.flagTicks > (this.mode.is("Reallyworld 1") ? 0 : 1)) {
            this.flagTicks--;
         }
      }
   }

   @Override
   public void onEnable() {
      this.positionCorrections = 0;
      this.clear();
   }

   public Packet<?> outgoing(Packet<?> var1) {
      if (this.mode.is("Reallyworld 3")) {
         return var1;
      } else {
         Minecraft var2 = Minecraft.getInstance();
         if (this.flightLogicEnabled()
            && !BaggerModule.INSTANCE.isAutoBagActive()
            && var2.player != null
            && var2.level != null
            && var1 instanceof ServerboundMovePlayerPacket) {
            int var3 = var2.player.isFallFlying() && this.flagTicks == 0 && !this.flag ? 1 : 0;
            this.flag = false;
            return (Packet<?>)(var3 != 0 ? new StatusOnly(true, true) : var1);
         } else {
            return var1;
         }
      }
   }

   private void resetDisablerTiming() {
      this.disablerRevision++;
   }

   public Vec3 onGlidingVelocity(Vec3 var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      return var2 == null ? var1 : this.flightVelocity(var2, var1);
   }

   public boolean shouldUseVanillaGlideLook() {
      Minecraft var1 = Minecraft.getInstance();
      return this.flightLogicEnabled() && !BaggerModule.INSTANCE.isAutoBagActive() && var1.level != null && var1.player != null && var1.player.isFallFlying();
   }

   public boolean allowGameTick(long var1) {
      if (this.mode.is("Reallyworld 3")) {
         this.disablerTickGate.reset();
         return true;
      }

      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (this.shouldUseVanillaGlideLook() && var3.getConnection() != null && var4 != null && var4.isAlive() && !var3.isPaused()) {
         return this.disablerTickGate.allow(var3.level, var4, this.disablerRevision, var1, this.mode.is("Reallyworld 1") ? 100000000L : 90000000L);
      }

      this.disablerTickGate.reset();
      return true;
   }

   public void correction() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.flightLogicEnabled() && var1.player != null && var1.level != null && !BaggerModule.INSTANCE.isAutoBagActive()) {
         if (this.mode.is("Reallyworld 3")) {
            this.positionCorrections++;
         } else {
            this.flagTicks = 2;
            this.flag = true;
            this.positionCorrections++;
            this.resetDisablerTiming();
         }
      }
   }

   public static final class DisablerTickGate {
      private long lastNanos;
      private Object player;
      private long revision;
      private Object world;
      private boolean started;

      private DisablerTickGate() {
      }

      private void reset() {
         this.world = null;
         this.player = null;
         this.started = false;
      }

      private boolean allow(Object var1, Object var2, long var3, long var5, long var7) {
         if (this.started && this.world == var1 && this.player == var2 && this.revision == var3 && var5 >= this.lastNanos && var5 - this.lastNanos < var7) {
            return false;
         }

         this.world = var1;
         this.player = var2;
         this.revision = var3;
         this.lastNanos = var5;
         this.started = true;
         return true;
      }
   }
}
