package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ModeSetting;

public final class SkyCoreMovementProbeModule extends Module {
   private final ModeSetting mode = this.add(new ModeSetting("Probe", "Horizontal", "Horizontal", "Vertical"));
   public static final SkyCoreMovementProbeModule INSTANCE = new SkyCoreMovementProbeModule();
   private int ticks;

   public int getProbeTicks() {
      return this.ticks;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null) {
         this.setEnabled(false);
      } else if (!var2.getAbilities().flying && !var2.isPassenger() && !var2.isFallFlying()) {
         if (++this.ticks > 100) {
            this.setEnabled(false);
         } else {
            Vec3 var3 = var2.getDeltaMovement();
            if (this.mode.is("Vertical")) {
               if (!var2.onGround()) {
                  var2.setDeltaMovement(var3.add(0.0, 5.0E-4, 0.0));
               }
            } else {
               if (var2.input == null) {
                  return;
               }

               Vec2 var4 = var2.input.getMoveVector();
               if (var4.lengthSquared() <= 0.0F) {
                  return;
               }

               double var5 = Math.toRadians(var2.getYRot());
               double var7 = -Math.sin(var5) * var4.y + Math.cos(var5) * var4.x;
               double var9 = Math.cos(var5) * var4.y + Math.sin(var5) * var4.x;
               double var11 = Math.hypot(var7, var9);
               if (var11 > 0.0) {
                  var2.setDeltaMovement(var3.add(var7 / var11 * 5.0E-4, 0.0, var9 / var11 * 5.0E-4));
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
   }

   private SkyCoreMovementProbeModule() {
      super("SkyCoreMovementProbe", "Local-only Simulation movement regression probe", Category.MOVEMENT);
   }
}
