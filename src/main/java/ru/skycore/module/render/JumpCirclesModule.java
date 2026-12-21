package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQcClass;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class JumpCirclesModule extends Module {
   private boolean wasGrounded;
   private final RecoveredQcClass renderer;
   private static final int MAX_CIRCLES = 8;
   private Object lastLevel;
   public static final JumpCirclesModule INSTANCE = new JumpCirclesModule();
   private final NumberSetting appearanceSpeed;
   private final List<RecoveredQcClass.Circle> circles;
   private final Random random;
   private final NumberSetting radius;
   private final NumberSetting distortion;
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "Current", "Current", "Circle"));
   private Vec3 lastGroundFeet;

   public void renderWorld() {
      if (this.isEnabled() && !this.circles.isEmpty()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.level == this.lastLevel && var1.player != null) {
            long var2 = System.nanoTime();
            double var4 = 1.25E9 / this.appearanceSpeed.get();
            ArrayList var6 = new ArrayList(this.circles.size());

            for (RecoveredQcClass.Circle var8 : this.circles) {
               float var9 = (float)Math.min(1.0, (var2 - var8.startedNanos()) / var4);
               if (!(var9 >= 1.0F) && !(var8.position().distanceToSqr(var1.player.position()) > 6400.0)) {
                  float var10 = smoother(Math.min(1.0F, var9 / 0.055F));
                  float var11 = 1.0F - smoother(Math.max(0.0F, Math.min(1.0F, (var9 - 0.58F) / 0.42F)));
                  float var12 = var10 * var11;
                  if (!(var12 < 0.003F)) {
                     var6.add(new RecoveredQcClass.Instance(var8, this.radius.get().floatValue(), var9, var12));
                  }
               }
            }

            if (!var6.isEmpty()) {
               this.renderer.render(var6, SkycoreClient.themes().accent(), this.distortion.get().floatValue(), this.mode.is("Circle"), var2);
            }
         } else {
            this.reset();
         }
      }
   }

   private static float smoother(float var0) {
      return var0 * var0 * var0 * (var0 * (var0 * 6.0F - 15.0F) + 10.0F);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null || var1.player == null) {
         this.reset();
      } else if (this.lastLevel != var1.level) {
         this.reset();
         this.lastLevel = var1.level;
         this.wasGrounded = var1.player.onGround();
         if (this.wasGrounded) {
            this.lastGroundFeet = var1.player.position();
         }
      } else {
         boolean var2 = var1.player.onGround();
         if (this.wasGrounded && !var2 && this.lastGroundFeet != null && var1.player.getDeltaMovement().y > 0.055) {
            if (this.circles.size() >= 8) {
               this.circles.remove(0);
            }

            this.circles.add(new RecoveredQcClass.Circle(this.lastGroundFeet.add(0.0, 0.022, 0.0), System.nanoTime(), this.random.nextFloat() * 1000.0F));
         }

         if (var2 && var1.player.getDeltaMovement().y <= 0.02) {
            this.lastGroundFeet = var1.player.position();
         }

         this.wasGrounded = var2;
         long var3 = System.nanoTime();
         double var5 = 1.25E9 / this.appearanceSpeed.get();
         this.circles.removeIf(var4 -> var3 - var4.startedNanos() >= var5);
      }
   }

   private void reset() {
      this.circles.clear();
      this.lastLevel = null;
      this.wasGrounded = false;
      this.lastGroundFeet = null;
   }

   @Override
   public void onDisable() {
      this.reset();
      this.renderer.release();
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      this.circles.clear();
      this.lastLevel = var1.level;
      this.wasGrounded = var1.player != null && var1.player.onGround();
      this.lastGroundFeet = this.wasGrounded ? var1.player.position() : null;
   }

   private JumpCirclesModule() {
      super("JumpCircles", "A hand-drawn theme-coloured jump ring with refracted ground", Category.RENDER);
      this.appearanceSpeed = this.add(new NumberSetting("Appearance Speed", "How fast jump circles unfold and fade", 1.0, 0.4, 3.0, 0.1, "x"));
      this.radius = this.add(new NumberSetting("Radius", "Maximum radius in blocks", 1.35, 0.5, 3.5, 0.05, " blocks"));
      this.distortion = this.add(new NumberSetting("Distortion Strength", "Refraction inside the hand-drawn circle", 0.45, 0.0, 1.0, 0.05, "x"));
      this.circles = new ArrayList<>();
      this.renderer = new RecoveredQcClass();
      this.random = new Random();
   }
}
