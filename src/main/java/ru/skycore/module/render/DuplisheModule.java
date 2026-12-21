package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredNkClass;
import ru.skycore.recovered.RecoveredNmClass;
import ru.skycore.recovered.RecoveredNnClass;
import ru.skycore.recovered.RecoveredNpClass;
import ru.skycore.recovered.RecoveredPaClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.ui.recovered.RecoveredNlClass;

public final class DuplisheModule extends Module {
   private final RecoveredNpClass mamaRotation;
   private boolean watchingPlayer;
   private float bikeStarted;
   private final RecoveredNkClass defense;
   private Vec3 bikePosition;
   private final BooleanSetting prank = this.add(new BooleanSetting("Прикол", false));
   private int lastChirp;
   private float yaw;
   private LocalPlayer scenePlayer;
   private final RecoveredNmClass renderer;
   private Vec3 origin;
   private float bikeYaw;
   private ClientLevel world;
   private boolean crashed;
   private long started;
   private int lastFlap;
   private long lastRotationFrame;
   private final List<SoundInstance> chirps;

   private static float smooth(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   public void renderWorld() {
      if (this.ready()) {
         float var1 = this.seconds();
         float var2 = smooth(var1 / 3.0F);
         float var3 = smooth((var1 - 20.0F) / 8.0F);
         float var4 = smooth((var1 - 18.0F) / 4.0F);
         float var5 = smooth((var1 - 39.0F) / 4.0F);
         float var6 = 1.0F - 0.32F * var2 + 0.32F * var5;
         float var7 = this.defense.peckAmount(var1);
         Vec3 var8 = this.bikePosition != null ? this.bikePosition.add(0.0, 0.62, 0.0) : this.at(-var5 * 1.05, var3 * 0.12, 0.0);
         float var9 = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
         Vec3 var10 = RecoveredPaClass.interpolatedPosition(this.scenePlayer, var9);
         Vec3 var11 = var10.subtract(var8).multiply(1.0, 0.0, 1.0).normalize();
         Vec3 var12 = var10.subtract(this.origin);
         double var13 = this.watchingPlayer ? 1.85 : 1.6;
         this.watchingPlayer = var1 >= 37.0F
            && !this.scenePlayer.isSpectator()
            && var12.x * var12.x + var12.z * var12.z < var13 * var13
            && Math.abs(var12.y) <= (this.watchingPlayer ? 2.0 : 1.8);
         float var15 = (this.watchingPlayer || var7 > 0.0F) && var11.lengthSqr() > 0.001 ? (float)Math.toDegrees(Math.atan2(-var11.x, var11.z)) : this.yaw;
         long var16 = System.nanoTime();
         float var18 = this.mamaRotation.update(var15, (var16 - this.lastRotationFrame) / 1.0E9);
         this.lastRotationFrame = var16;
         if (this.bikePosition != null) {
            var18 = this.bikeYaw;
         }

         double var19 = Math.toRadians(var18);
         Vec3 var21 = new Vec3(-Math.sin(var19), 0.0, Math.cos(var19));
         this.renderer
            .renderScene(RecoveredNnClass.PENGUIN, var8.add(var21.scale(var7 * 0.22)), var18, var1, new RecoveredNmClass.ScenePose(1.0F, var6, 0.0F, -1));
         if (this.prank.get()) {
            this.renderer
               .renderPhotoFace("mama", var8.add(var21.scale(0.32)).add(0.0, 0.52 * var6, 0.0), var18, new RecoveredNmClass.ScenePose(0.72F, var6, 0.0F, -1));
            if (this.bikePosition != null) {
               this.renderer.renderProp("pitbike", this.bikePosition, this.bikeYaw, new RecoveredNmClass.ScenePose(1.0F, 1.0F, 0.0F, -13619144));
            }
         }

         float var22 = smooth((var1 - 3.0F) / 3.0F);
         double var23 = 1.35 * (1.0F - var22) + var4 * 1.2;
         double var25 = var22 * (1.0F - var4) * 1.05;
         double var27 = var1 > 3.0F && var1 < 6.0F ? Math.abs(Math.sin(var1 * 9.0F)) * 0.045 : 0.0;
         Vec3 var29 = this.at(var23, var27, var25);
         this.renderer.renderScene(RecoveredNnClass.ANGRY_BIRD, var29, this.yaw, var1, RecoveredNmClass.ScenePose.NORMAL);
         if (this.prank.get()) {
            double var30 = Math.toRadians(this.yaw);
            this.renderer
               .renderPhotoFace(
                  "red", var29.add(-Math.sin(var30) * 0.43, 0.38, Math.cos(var30) * 0.43), this.yaw, new RecoveredNmClass.ScenePose(0.62F, 1.0F, 0.0F, -1)
               );
         }

         float var40 = var1 >= 6.0F && var1 < 20.0F ? (float)Math.sin(var1 * Math.PI * 16.0) * 0.85F : 0.0F;

         for (int var34 : new int[]{-1, 1}) {
            this.renderer
               .renderProp(
                  "egg",
                  this.at(var23 + var34 * 0.38, var27 + 0.5, var25),
                  this.yaw,
                  new RecoveredNmClass.ScenePose(1.1F, 1.5F, var34 * (0.65F + var40), -4446935)
               );
         }

         if (var1 >= 6.0F && var1 < 21.0F) {
            float var41 = smooth(var1 - 6.0F) * (1.0F - smooth((var1 - 19.0F) / 2.0F));

            for (int var43 = 0; var43 < 5; var43++) {
               float var45 = ((var1 - 6.0F) * 0.32F + var43 * 0.2F) % 1.0F;
               float var47 = var41 * (float)Math.sin(var45 * Math.PI) * 0.38F;
               this.renderer
                  .renderProp(
                     "heart",
                     this.at(Math.sin(var43 * 2.4 + var1) * 0.7, 1.3 + var45 * 1.4, 0.4),
                     Minecraft.getInstance().gameRenderer.mainCamera().yRot(),
                     new RecoveredNmClass.ScenePose(var47, 1.0F, (float)Math.sin(var1 * 2.0F + var43) * 0.15F, var43 % 2 == 0 ? -44923 : -27462)
                  );
            }
         }

         if (var3 > 0.0F) {
            this.renderer.renderProp("nest", this.origin, this.yaw, new RecoveredNmClass.ScenePose(var3, 1.0F, 0.0F, -8826834));
         }

         for (int var42 = 0; var42 < 3; var42++) {
            float var44 = smooth((var1 - (29 + var42 * 3)) / 2.0F);
            if (!(var44 <= 0.0F)) {
               float var46 = smooth((var1 - (44 + var42 * 2)) / 1.2F);
               double var48 = (var42 - 1) * 0.32;
               double var36 = var42 == 1 ? 0.2 : -0.1;
               if (var46 < 1.0F) {
                  double var38 = var1 >= 42 + var42 * 2 ? Math.sin(var1 * 28.0F) * 0.05 : 0.0;
                  this.renderer
                     .renderProp(
                        "egg",
                        this.at(var48, 0.07 + (1.0F - var44) * 0.35, var36),
                        this.yaw,
                        new RecoveredNmClass.ScenePose(var44 * (1.0F - var46), 1.0F, (float)var38, -5436)
                     );
               }

               if (var46 > 0.0F) {
                  double var49 = Math.max(0.0, Math.sin(var1 * 9.0F + var42 * 2)) * 0.055;
                  this.renderer
                     .renderScene(
                        RecoveredNnClass.PENGUIN,
                        this.at(var48, 0.07 + var49, var36),
                        this.yaw + (float)Math.sin(var1 * 3.0F + var42) * 18.0F,
                        var1 + var42,
                        new RecoveredNmClass.ScenePose(0.27F * var46, 1.0F, 0.0F, -7000)
                     );
               }
            }
         }
      }
   }

   private void clear() {
      this.chirps.forEach(Minecraft.getInstance().getSoundManager()::stop);
      this.chirps.clear();
      this.bikeStarted = -1.0F;
      this.bikePosition = null;
      this.crashed = false;
      this.world = null;
      this.origin = null;
      this.started = 0L;
      this.lastChirp = -1;
      this.lastFlap = -1;
      this.scenePlayer = null;
      this.defense.clear();
      this.watchingPlayer = false;
      this.lastRotationFrame = 0L;
   }

   public DuplisheModule() {
      super("Duplishe", "A one-minute bird family scene with a twig nest and chicks", Category.RENDER);
      this.bikeStarted = -1.0F;
      this.renderer = new RecoveredNmClass();
      this.lastChirp = -1;
      this.lastFlap = -1;
      this.defense = new RecoveredNkClass();
      this.mamaRotation = new RecoveredNpClass();
      this.chirps = new ArrayList<>();
   }

   @Override
   public void onTick() {
      if (this.ready()) {
         float var1 = this.seconds();
         if (var1 >= 6.0F && var1 < 20.0F) {
            int var2 = (int)((var1 - 6.0F) * 8.0F);
            if (var2 != this.lastFlap) {
               this.lastFlap = var2;
               this.play(SoundEvents.PARROT_FLY, this.at(0.0, 0.6, 1.05), 1.0F, 1.7F);
            }
         }

         Vec3 var8 = this.scenePlayer.position().subtract(this.origin);
         int var3 = this.world
                  .clip(new ClipContext(this.origin.add(0.0, 0.7, 0.0), this.scenePlayer.getEyePosition(), Block.COLLIDER, Fluid.NONE, this.scenePlayer))
                  .getType()
               == Type.MISS
            ? 1
            : 0;
         if (!this.prank.get()) {
            this.bikeStarted = -1.0F;
            this.bikePosition = null;
            this.crashed = false;
         } else if (!this.scenePlayer.isSpectator()
            && var3 != 0
            && var1 >= 45.2F
            && this.bikeStarted < 0.0F
            && var8.x * var8.x + var8.z * var8.z < 2.56
            && Math.abs(var8.y) < 1.8) {
            this.bikeStarted = var1;
            this.bikePosition = this.at(-1.05, 0.0, 0.0);
            this.play(SoundEvents.IRON_GOLEM_ATTACK, this.bikePosition, 1.0F, 0.6F);
         }

         if (this.bikeStarted >= 0.0F && !this.crashed) {
            Vec3 var4 = this.scenePlayer.position();
            Vec3 var5 = var4.subtract(this.bikePosition).multiply(1.0, 0.0, 1.0);
            double var6 = var5.length();
            if (var6 > 0.001) {
               this.bikeYaw = (float)Math.toDegrees(Math.atan2(-var5.x, var5.z));
            }

            if (var1 - this.bikeStarted > 0.65F) {
               this.bikePosition = this.bikePosition.add(var5.normalize().scale(Math.min(var6, 0.32)));
               if (var6 < 0.65 && Math.abs(var4.y - this.bikePosition.y) < 1.8) {
                  this.crashed = true;
                  this.play(SoundEvents.PLAYER_HURT, var4, 1.0F, 0.7F);
                  Minecraft.getInstance().setScreenAndShow(new RecoveredNlClass(this));
               }
            }
         }

         if (this.bikeStarted < 0.0F && !this.scenePlayer.isSpectator() && var3 != 0 && this.defense.tryPeck(var1, var8.x * var8.x + var8.z * var8.z, var8.y)) {
            this.play(SoundEvents.PLAYER_HURT, this.scenePlayer.position(), 0.45F, 1.15F);
         }

         if (!(var1 < 44.0F)) {
            int var9 = (int)((var1 - 44.0F) / 0.65F);
            if (var9 != this.lastChirp) {
               this.lastChirp = var9;
               Vec3 var10 = this.at((var9 % 3 - 1) * 0.3, 0.3, 0.0);
               this.play((SoundEvent)SoundEvents.CHICKEN_AMBIENT_BABY.value(), var10, 0.35F, 1.15F + var9 % 3 * 0.1F);
            }
         }
      }
   }

   public boolean hasVisualDamage() {
      Minecraft var1 = Minecraft.getInstance();
      return this.isEnabled()
         && this.origin != null
         && var1.level == this.world
         && var1.player == this.scenePlayer
         && this.scenePlayer.isAlive()
         && this.seconds() < 60.0F;
   }

   @Override
   public void onEnable() {
      this.clear();
      this.start();
   }

   private Vec3 at(double var1, double var3, double var5) {
      double var7 = Math.toRadians(180.0F - this.yaw);
      return this.origin.add(var1 * Math.cos(var7) + var5 * Math.sin(var7), var3, -var1 * Math.sin(var7) + var5 * Math.cos(var7));
   }

   public int displayedHealth(int var1) {
      return this.hasVisualDamage() ? (this.crashed ? 0 : this.defense.displayedHealth(var1)) : var1;
   }

   private void start() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         this.world = var1.level;
         this.scenePlayer = var1.player;
         this.yaw = var1.player.getYRot() + 180.0F;
         this.mamaRotation.reset(this.yaw);
         this.lastRotationFrame = System.nanoTime();
         Vec3 var2 = var1.player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
         if (var2.lengthSqr() < 0.01) {
            var2 = new Vec3(0.0, 0.0, 1.0);
         }

         Vec3 var3 = var1.player.position().add(var2.scale(3.0));
         BlockHitResult var4 = this.world.clip(new ClipContext(var3.add(0.0, 2.0, 0.0), var3.add(0.0, -5.0, 0.0), Block.COLLIDER, Fluid.NONE, var1.player));
         this.origin = var4.getType() == Type.MISS ? var3 : var4.getLocation().add(0.0, 0.015, 0.0);
         this.started = System.nanoTime();
      }
   }

   private float seconds() {
      return (float)((System.nanoTime() - this.started) / 1.0E9);
   }

   private void play(SoundEvent var1, Vec3 var2, float var3, float var4) {
      SoundManager var5 = Minecraft.getInstance().getSoundManager();
      this.chirps.removeIf(var1x -> !var5.isActive(var1x));
      SimpleSoundInstance var6 = new SimpleSoundInstance(
         var1.location(),
         SoundSource.NEUTRAL,
         var3,
         var4,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         var1 == SoundEvents.PARROT_FLY ? Attenuation.NONE : Attenuation.LINEAR,
         var2.x,
         var2.y,
         var2.z,
         false
      );
      this.chirps.add(var6);
      var5.play(var6);
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   public float peckAmount() {
      return this.hasVisualDamage() ? this.defense.peckAmount(this.seconds()) : 0.0F;
   }

   private boolean ready() {
      if (!this.isEnabled()) {
         return false;
      }

      Minecraft var1 = Minecraft.getInstance();
      if (this.origin == null) {
         this.start();
      }

      if (this.origin == null) {
         return false;
      }

      if (var1.level == this.world && var1.player == this.scenePlayer && this.scenePlayer.isAlive() && !(this.seconds() >= 60.0F)) {
         return true;
      }

      this.setEnabled(false);
      return false;
   }
}
