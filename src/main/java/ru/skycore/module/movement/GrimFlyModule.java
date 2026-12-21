package ru.skycore.module.movement;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ModeSetting;

public final class GrimFlyModule extends Module {
   private static final float MAX = 1.0021F;
   public static final GrimFlyModule INSTANCE = new GrimFlyModule();
   private static final double Y_BOOST = 0.00600000075995922;
   private static final float MIN = 1.001F;
   private static final long INTERVAL = 30000000L;
   private long burst;
   private long last;
   private final ModeSetting mode = this.add(new ModeSetting("Режим", "Обычный", "Обычный", "Рывки"));
   private int ticks;

   @Override
   public void onDisable() {
      this.ticks = 0;
      blockEating();
   }

   private static void blockEating() {
      Minecraft var0 = Minecraft.getInstance();
      LocalPlayer var1 = var0.player;
      if (var1 != null) {
         if (var1.isUsingItem()) {
            ItemUseAnimation var2 = var1.getUseItem().getUseAnimation();
            if ((var2 == ItemUseAnimation.EAT || var2 == ItemUseAnimation.DRINK) && var0.gameMode != null) {
               var0.gameMode.releaseUsingItem(var1);
            }
         }

         var0.options.keyUse.setDown(false);
      }
   }

   private GrimFlyModule() {
      super("GrimFly", "Полёт на элитрах", Category.MOVEMENT);
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> this.update());
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.motion(var1.player()));
   }

   private boolean active(LocalPlayer var1) {
      return this.isEnabled() && var1 != null && var1.isFallFlying() && Minecraft.getInstance().level != null;
   }

   private void update() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (this.active(var1)) {
         blockEating();
         if (this.mode.is("Обычный")) {
            this.ticks++;
            Vec3 var2 = delta(var1);
            long var3 = System.nanoTime();
            if (var3 - this.last >= 30000000L) {
               var1.setPos(var1.getX() + var2.x, var1.getY(), var1.getZ() + var2.z);
               this.last = var3;
            }

            if (this.ticks % 30 == 0) {
               var1.setDeltaMovement(var2.x * random(), var1.getDeltaMovement().y + 0.00600000075995922, var2.z * random());
            }
         }
      }
   }

   private static float random() {
      return 1.001F + ThreadLocalRandom.current().nextFloat() * 0.0010999441F;
   }

   private static Vec3 delta(LocalPlayer var0) {
      double var1 = var0.tickCount % 2 == 0 ? 0.087 : 0.09;
      double var3 = Math.toRadians(var0.getYRot());
      return new Vec3(-Math.sin(var3) * var1, 0.0, Math.cos(var3) * var1);
   }

   private void motion(LocalPlayer var1) {
      if (this.active(var1) && this.mode.is("Рывки")) {
         this.ticks++;
         Vec3 var2 = delta(var1);
         float var3 = random();
         float var4 = random();
         var1.setDeltaMovement(var2.x * var3, var1.getDeltaMovement().y, var2.z * var4);
         long var5 = System.nanoTime();
         if (var5 - this.burst >= 30000000L) {
            var1.setPos(var1.getX() + var2.x, var1.getY(), var1.getZ() + var2.z);
            this.burst = var5;
         }

         var1.setDeltaMovement(var2.x * var3, var1.getDeltaMovement().y + 0.00600000075995922, var2.z * var4);
      }
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.last = this.burst = System.nanoTime();
   }
}
