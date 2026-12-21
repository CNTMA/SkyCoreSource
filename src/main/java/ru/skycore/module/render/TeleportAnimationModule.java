package ru.skycore.module.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;

public final class TeleportAnimationModule extends Module {
   public static final TeleportAnimationModule INSTANCE = new TeleportAnimationModule();
   private LocalPlayer animationPlayer;
   private LocalPlayer pendingPlayer;
   private long chorusUsedAt;
   private final BooleanSetting arc;
   private static final long PEARL_WINDOW_NS = 20000000000L;
   private Vec3 start;
   private static final double MAX_TRAVEL_SQR = 65536.0;
   private ClientLevel pendingLevel;
   private long pearlUsedAt;
   private static final long CHORUS_WINDOW_NS = 6000000000L;
   private final DoubleSetting duration = this.add(new DoubleSetting("Длительность (мс)", 650.0, 250.0, 1400.0, 50.0));
   private long startedAt;
   private Vec3 destination;
   private ClientLevel animationLevel;
   private static final double MIN_TRAVEL_SQR = 0.5625;
   private long durationNs;

   @Override
   public void onEnable() {
      this.reset();
   }

   private void ensurePendingOwner(Minecraft var1) {
      if (this.pendingLevel != var1.level || this.pendingPlayer != var1.player) {
         this.pearlUsedAt = 0L;
         this.chorusUsedAt = 0L;
         this.pendingLevel = var1.level;
         this.pendingPlayer = var1.player;
      }
   }

   private void clearAnimation() {
      this.start = null;
      this.destination = null;
      this.animationLevel = null;
      this.animationPlayer = null;
      this.startedAt = 0L;
      this.durationNs = 0L;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null
         || var1.player == null
         || this.pendingLevel != null && this.pendingLevel != var1.level
         || this.animationLevel != null && this.animationLevel != var1.level
         || FreeCameraModule.INSTANCE.isEnabled()) {
         this.reset();
      }
   }

   public void onTeleportApplied(Vec3 var1, Vec3 var2) {
      if (this.isEnabled() && AnimationModule.INSTANCE.teleportEnabled() && var1 != null && var2 != null) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null
            && var3.player != null
            && !FreeCameraModule.INSTANCE.isEnabled()
            && var3.level == this.pendingLevel
            && var3.player == this.pendingPlayer
            && var3.player.isAlive()) {
            double var4 = var1.distanceToSqr(var2);
            if (!(var4 < 0.5625) && !(var4 > 65536.0)) {
               long var6 = System.nanoTime();
               int var8 = this.pearlUsedAt != 0L && var6 >= this.pearlUsedAt && var6 - this.pearlUsedAt < 20000000000L ? 1 : 0;
               int var9 = this.chorusUsedAt != 0L && var6 >= this.chorusUsedAt && var6 - this.chorusUsedAt < 6000000000L ? 1 : 0;
               if (var8 != 0 || var9 != 0) {
                  this.pearlUsedAt = 0L;
                  this.chorusUsedAt = 0L;
                  Vec3 var10 = this.start != null && this.animationLevel == var3.level && this.animationPlayer == var3.player
                     ? this.interpolatedPosition(var6, this.destination)
                     : var1;
                  double var11 = var3.player.getEyeHeight();
                  if (this.hitsBlock(var10.add(0.0, var11, 0.0), var2.add(0.0, var11, 0.0))) {
                     this.clearAnimation();
                  } else {
                     this.start = var10;
                     this.destination = var2;
                     this.animationLevel = var3.level;
                     this.animationPlayer = var3.player;
                     this.startedAt = var6;
                     double var13 = var10.distanceTo(var2);
                     double var15 = Math.min(1700.0, this.duration.get() + Math.min(350.0, Math.sqrt(var13) * 38.0));
                     this.durationNs = (long)(var15 * 1000000.0);
                     if (this.arc.get()) {
                        Vec3 var17 = var10.add(0.0, var11, 0.0);

                        for (int var18 = 1; var18 <= 16; var18++) {
                           Vec3 var19 = this.interpolatedPosition(var6 + this.durationNs * var18 / 16L, var2).add(0.0, var11, 0.0);
                           if (this.hitsBlock(var17, var19)) {
                              this.clearAnimation();
                              return;
                           }

                           var17 = var19;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void onItemUse(Player var1, ItemStack var2) {
      if (this.isEnabled() && AnimationModule.INSTANCE.teleportEnabled() && var2 != null) {
         Minecraft var3 = Minecraft.getInstance();
         if (var1 == var3.player && var3.level != null) {
            long var4 = System.nanoTime();
            if (var2.is(Items.ENDER_PEARL)) {
               this.ensurePendingOwner(var3);
               this.pearlUsedAt = var4;
            } else if (var2.is(Items.CHORUS_FRUIT)) {
               this.ensurePendingOwner(var3);
               this.chorusUsedAt = var4;
            }
         }
      }
   }

   private Vec3 interpolatedPosition(long var1, Vec3 var3) {
      if (this.start != null && var3 != null && this.durationNs > 0L) {
         double var4 = Mth.clamp((double)(var1 - this.startedAt) / this.durationNs, 0.0, 1.0);
         double var6 = smootherStep(var4);
         Vec3 var8 = this.start.lerp(var3, var6);
         if (this.arc.get()) {
            double var9 = Math.min(0.48, Math.sqrt(this.start.distanceTo(var3)) * 0.075);
            var8 = var8.add(0.0, Math.sin(Math.PI * var4) * var9, 0.0);
         }

         return var8;
      } else {
         return var3;
      }
   }

   public Vec3 cameraPosition(Camera var1, float var2) {
      if (this.isEnabled() && AnimationModule.INSTANCE.teleportEnabled() && this.start != null && this.destination != null) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null
            && var3.level != null
            && var1.entity() == var3.player
            && var3.level == this.animationLevel
            && var3.player == this.animationPlayer
            && !FreeCameraModule.INSTANCE.isEnabled()) {
            long var4 = System.nanoTime();
            if (var4 - this.startedAt >= this.durationNs) {
               this.clearAnimation();
               return null;
            }

            Vec3 var6 = var3.player.getPosition(Mth.clamp(var2, 0.0F, 1.0F));
            Vec3 var7 = var6.distanceToSqr(this.destination) <= 64.0 ? var6 : this.destination;
            Vec3 var8 = this.interpolatedPosition(var4, var7);
            Vec3 var9 = var8.add(var1.position().subtract(var6));
            if (var3.options.getCameraType().isFirstPerson()) {
               return var9;
            }

            Vec3 var10 = var8.add(0.0, var3.player.getEyeHeight(), 0.0);
            BlockHitResult var11 = var3.level.clip(new ClipContext(var10, var9, Block.COLLIDER, Fluid.NONE, var3.player));
            if (var11.getType() == Type.BLOCK) {
               Vec3 var12 = var9.subtract(var10);
               double var13 = var12.length();
               if (var13 > 1.0E-4) {
                  double var15 = Math.max(0.0, var10.distanceTo(var11.getLocation()) - 0.12);
                  var9 = var10.add(var12.scale(var15 / var13));
               }
            }

            return var9;
         } else {
            this.clearAnimation();
            return null;
         }
      } else {
         return null;
      }
   }

   private void reset() {
      this.pearlUsedAt = 0L;
      this.chorusUsedAt = 0L;
      this.pendingLevel = null;
      this.pendingPlayer = null;
      this.clearAnimation();
   }

   public static double smootherStep(double var0) {
      var0 = Mth.clamp(var0, 0.0, 1.0);
      return var0 * var0 * var0 * (var0 * (var0 * 6.0 - 15.0) + 10.0);
   }

   private TeleportAnimationModule() {
      super("TeleportAnimation", "Плавный визуальный перенос при телепортации жемчугом и хорусом", Category.RENDER);
      this.arc = this.add(new BooleanSetting("Дуга", true));
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.reset());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private boolean hitsBlock(Vec3 var1, Vec3 var2) {
      Minecraft var3 = Minecraft.getInstance();
      return var3.level != null
         && var3.player != null
         && var3.level.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, var3.player)).getType() == Type.BLOCK;
   }
}
