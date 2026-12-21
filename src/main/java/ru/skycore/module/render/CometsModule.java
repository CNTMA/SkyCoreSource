package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AntiBotModule;
import ru.skycore.recovered.RecoveredPaClass;
import ru.skycore.recovered.RecoveredQoClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class CometsModule extends Module {
   private static final double FLIGHT_STEP = 0.105;
   private final ModeSetSetting targets;
   private final Map<LivingEntity, double[]> headings;
   private final NumberSetting size = this.add(new NumberSetting("Size", "Comet and trail size", 1.8, 0.4, 4.0, 0.1, "x"));
   private final List<CometsModule.Fly> flies;
   private final ModeSetting palette;
   private Object previousLevel;
   private final RecoveredQoClass renderer;
   private double phase;
   private final List<LivingEntity> tracked;
   private static final int TRAIL_LENGTH = 17;
   private double previousPhase;
   private static final Identifier BLOOM = Identifier.parse("skycore:icons/world_render/bloom.png");
   private static final double TRAIL_STEP = 0.095;
   private final NumberSetting speed = this.add(new NumberSetting("Speed", "Flight speed", 1.5, 0.3, 4.0, 0.1, "x"));
   private final ColorSetting customColor;

   public CometsModule() {
      super("Comets", "Two glowing comets flying around the shoulders and chest", Category.RENDER);
      this.targets = this.add(new ModeSetSetting("Targets", List.of("Self", "Players", "Friends", "Naked", "Animals", "Mobs"), Set.of("Self")));
      this.palette = this.add(new ModeSetting("Color Mode", "Sync", "Sync", "Custom"));
      this.customColor = this.add(new ColorSetting("Custom Color", -10177025, false));
      this.renderer = new RecoveredQoClass();
      this.flies = new ArrayList<>();
      this.tracked = new ArrayList<>();
      this.headings = new IdentityHashMap<>();
      this.customColor.visibleWhen(() -> this.palette.is("Custom"));
   }

   private static Vec3 trajectory(Vec3 var0, double var1, double var3, double var5, int var7) {
      Vec3 var8 = new Vec3(Math.cos(var3), 0.0, Math.sin(var3));
      Vec3 var9 = new Vec3(-Math.sin(var3), 0.0, Math.cos(var3));
      double var10 = Math.cos(var5) * 0.53;
      double var12 = Math.sin(var5) * 0.57;
      double var14 = 0.16 * Math.sin(var5 * 2.0 + var7 * 0.65) + 0.09 * Math.cos(var5 + var7 * 0.4);
      return var0.add(0.0, var1 * 0.75 + var14, 0.0).add(var8.scale(var10)).add(var9.scale(var12));
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         if (var1.level != this.previousLevel) {
            this.reset();
            this.previousLevel = var1.level;
         }

         this.tracked.clear();
         if (this.targets.isSelected("Self")) {
            this.tracked.add(var1.player);
         }

         for (Entity var3 : var1.level.entitiesForRendering()) {
            if (this.tracked.size() >= 16) {
               break;
            }

            if (var3 != var1.player && this.accepts(var3, var1)) {
               this.tracked.add((LivingEntity)var3);
            }
         }

         this.headings.keySet().retainAll(this.tracked);

         for (LivingEntity var9 : this.tracked) {
            double[] var4 = this.headings.computeIfAbsent(var9, var1x -> new double[]{var9.getYRot(), var9.getYRot()});
            var4[0] = var4[1];
            var4[1] += Mth.wrapDegrees(var9.getYRot() - var4[1]) * 0.24;
         }

         if (this.flies.size() != 2) {
            this.flies.clear();
            this.flies.add(new CometsModule.Fly(0, 0.0));
            this.flies.add(new CometsModule.Fly(1, Math.PI));
         }

         this.previousPhase = this.phase;
         this.phase = this.phase + 0.105 * this.speed.get();
      } else {
         this.reset();
      }
   }

   private void reset() {
      this.flies.clear();
      this.tracked.clear();
      this.headings.clear();
      this.previousLevel = null;
      this.previousPhase = this.phase = 0.0;
   }

   private boolean accepts(Entity var1, Minecraft var2) {
      if (!(var1 instanceof LivingEntity var3 && var3.isAlive() && !var3.isInvulnerable() && !(var1 instanceof ArmorStand))) {
         return false;
      } else if (var1 == var2.player) {
         return this.targets.isSelected("Self");
      } else if (var2.player.distanceToSqr(var1) > 576.0) {
         return false;
      } else if (!(var1 instanceof Player var4)) {
         return !(var1 instanceof Animal) && !(var1 instanceof AmbientCreature)
            ? var1 instanceof Mob && this.targets.isSelected("Mobs")
            : this.targets.isSelected("Animals");
      } else if (AntiBotModule.isBot(var4)) {
         return false;
      } else if (RecoveredUeClass.INSTANCE.isFriend(var4.getGameProfile().name())) {
         return this.targets.isSelected("Friends");
      } else {
         return var4.getArmorValue() == 0 ? this.targets.isSelected("Naked") : this.targets.isSelected("Players");
      }
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void renderWorld() {
      if (this.isEnabled() && !this.tracked.isEmpty() && !this.flies.isEmpty()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.level == this.previousLevel) {
            float var2 = Mth.clamp(var1.getDeltaTracker().getGameTimeDeltaPartialTick(true), 0.0F, 1.0F);
            float var3 = this.size.get().floatValue();
            int var4 = this.palette.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
            long var5 = System.currentTimeMillis();
            double var7 = Mth.lerp(var2, this.previousPhase, this.phase);
            double var9 = 0.095 * this.speed.get();
            ArrayList var11 = new ArrayList(this.tracked.size() * 130);

            for (LivingEntity var13 : this.tracked) {
               if (var13.isAlive() && var13.level() == var1.level && (var13 != var1.player || !var1.options.getCameraType().isFirstPerson())) {
                  double[] var14 = this.headings.get(var13);
                  if (var14 != null) {
                     Vec3 var15 = RecoveredPaClass.interpolatedPosition(var13, var2);
                     double var16 = Math.toRadians(Mth.lerp(var2, var14[0], var14[1]));

                     for (CometsModule.Fly var19 : this.flies) {
                        double var20 = var7 + var19.phase;
                        Vec3 var22 = trajectory(var15, var13.getBbHeight(), var16, var20, var19.index);
                        double var23 = 0.9 + 0.1 * Math.sin(var5 / 210.0 + var19.phase);
                        Vec3 var25 = var22;

                        for (int var26 = 1; var26 <= 17; var26++) {
                           Vec3 var27 = trajectory(var15, var13.getBbHeight(), var16, var20 - var26 * var9, var19.index);

                           for (int var28 = 1; var28 <= 3; var28++) {
                              float var29 = (var26 - 1 + var28 / 3.0F) / 17.0F;
                              float var30 = (1.0F - var29) * (1.0F - var29);
                              var11.add(
                                 new RecoveredQoClass.Sprite(
                                    BLOOM,
                                    var25.lerp(var27, var28 / 3.0),
                                    var3 * (0.055F * (1.0F - var29) + 0.01F),
                                    0.0F,
                                    tint(var4, Math.round(175.0F * var30))
                                 )
                              );
                           }

                           var25 = var27;
                        }

                        var11.add(new RecoveredQoClass.Sprite(BLOOM, var22, 0.22F * var3, 0.0F, tint(var4, (int)(80.0 * var23))));
                        var11.add(new RecoveredQoClass.Sprite(BLOOM, var22, 0.105F * var3, 0.0F, tint(var4, (int)(185.0 * var23))));
                        var11.add(new RecoveredQoClass.Sprite(BLOOM, var22, 0.035F * var3, 0.0F, tint(-1, (int)(240.0 * var23))));
                     }
                  }
               }
            }

            this.renderer.render(var11, true);
         }
      }
   }

   private static int tint(int var0, int var1) {
      return var0 & 16777215 | Mth.clamp(var1, 0, 255) << 24;
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   public record Fly(int index, double phase) {
      public Fly {
      }
   }
}
