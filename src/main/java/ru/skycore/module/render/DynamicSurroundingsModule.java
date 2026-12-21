package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.ChannelMixin_z;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredXlClass;
import ru.skycore.recovered.RecoveredXmClass;
import ru.skycore.recovered.RecoveredXnClass;
import ru.skycore.recovered.RecoveredXoClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.StringSetting;

public final class DynamicSurroundingsModule extends Module {
   private float prevSky;
   private final BooleanSetting details;
   private final NumberSetting decayHF;
   private final NumberSetting ambienceVolume;
   private final NumberSetting reflectionsGainMultiplier;
   private final RecoveredXoClass visuals;
   private final StringSetting highBlocks;
   private final BooleanSetting obstruction;
   private Set<Identifier> ignored;
   private final NumberSetting reflectionsDelayMultiplier;
   private int soundTicks;
   private volatile RecoveredXlClass.ReverbValues reverbValues;
   private final NumberSetting reflectionsGainBase;
   private Set<Identifier> highObstruction;
   private Set<Identifier> lowReverb;
   private float prevDecay;
   private int scanTicks;
   private float liquidGain;
   private final BooleanSetting checkSky;
   private final BooleanSetting equipped;
   private final NumberSetting diffusion;
   private final BooleanSetting ambience = this.add(new BooleanSetting("Ambient Soundscapes", true));
   private final NumberSetting obstructionMax;
   private final NumberSetting gainHF;
   public static final DynamicSurroundingsModule INSTANCE = new DynamicSurroundingsModule();
   private final NumberSetting lateGainBase;
   private final NumberSetting gain;
   private final NumberSetting maxBlocks;
   private final StringSetting ignoredEvents;
   private final StringSetting heavyBlocks;
   private final NumberSetting obstructionStep;
   private final BooleanSetting rainSplashes;
   private final NumberSetting waterGain;
   private final NumberSetting reverbPercent;
   private final BooleanSetting footsteps;
   private ChannelAccess channels;
   private final RecoveredXnClass soundscape;
   private final NumberSetting density;
   private final BooleanSetting reverb;
   private final NumberSetting airAbsorptionHF;
   private final NumberSetting waterGainHF;
   private final NumberSetting lateGainMultiplier;
   private final NumberSetting lavaGainHF;
   private String previousIgnore;
   private Map<Identifier, Float> dimensionBase;
   private final BooleanSetting fireflies;
   private String previousHigh;
   private float prevRoom;
   private String previousLow;
   private float liquidGainHF;
   private final BooleanSetting defaultMaterials;
   private final NumberSetting lateDelayMultiplier;
   private final StringSetting dimensions;
   private final Map<SoundInstance, Float> obstructions;
   private final NumberSetting minDecay;
   private String previousHeavy;
   private final NumberSetting lavaGain;
   private String previousDimension;
   private final StringSetting lowBlocks;
   private final BooleanSetting liquid;
   private Set<Identifier> highReverb;

   public void onSoundTick(Map<SoundInstance, ChannelHandle> var1, ChannelAccess var2) {
      this.channels = var2;
      if (this.isEnabled()) {
         this.obstructions.keySet().retainAll(var1.keySet());
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null && var3.player != null) {
            for (Entry var5 : var1.entrySet()) {
               if (var5.getValue() != null && !((ChannelHandle)var5.getValue()).isStopped()) {
                  SoundInstance var6 = (SoundInstance)var5.getKey();
                  if (!this.ignored.contains(var6.getIdentifier())
                     && this.obstruction.get()
                     && var6.getAttenuation() == Attenuation.LINEAR
                     && !var6.isRelative()) {
                     float var7 = this.obstructions.getOrDefault(var6, 0.0F);
                     float var8 = this.scanObstruction(var3, var6);
                     this.obstructions.put(var6, (var7 * 3.0F + var8) * 0.25F);
                  }

                  this.apply(var6, (ChannelHandle)var5.getValue());
               }
            }

            if (++this.soundTicks % 20 == 0) {
               var2.executeOnChannels(var0 -> {
                  HashSet var1x = new HashSet();
                  var0.forEach(var1xxx -> var1x.add(((ChannelMixin_z)var1xxx).skycore$getSource()));
                  RecoveredXlClass.prune(var1x);
               });
            }
         }
      }
   }

   private NumberSetting number(String var1, double var2, double var4, double var6, double var8) {
      return this.add(new NumberSetting(var1, "", var2, var4, var6, var8, ""));
   }

   private void scanReverb(Minecraft var1) {
      int var2 = this.maxBlocks.get().intValue();
      BlockPos var3 = BlockPos.containing(var1.player.getEyePosition());
      Random var4 = new Random();
      int var5 = 0;
      if (this.checkSky.get()) {
         if (hasSky(var1, var3)) {
            var5++;
         }

         for (Direction var9 : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            BlockPos var10 = var3.relative(var9, var4.nextInt(5) + 5);
            if (hasSky(var1, var10)) {
               var5++;
            }

            if (hasSky(var1, var10.above(5))) {
               var5++;
            }
         }

         if (var5 >= 5) {
            this.prevDecay = this.prevRoom = this.prevSky = 0.0F;
            this.reverbValues = RecoveredXlClass.ReverbValues.off();
            return;
         }
      }

      HashSet var24 = new HashSet();
      HashSet var25 = new HashSet();
      ArrayList var26 = new ArrayList();
      var26.add(var3);
      var25.add(var3);
      double var27 = 0.0;
      double var11 = 0.0;
      double var13 = 0.0;

      for (int var15 = 0; var15 < var2 && !var26.isEmpty(); var15++) {
         BlockPos var16 = (BlockPos)var26.remove(var4.nextInt(var26.size()));
         var25.remove(var16);
         var24.add(var16);

         for (Direction var20 : Direction.values()) {
            BlockPos var21 = var16.relative(var20);
            if (var1.level.hasChunkAt(var21)) {
               BlockState var22 = var1.level.getBlockState(var21);
               Identifier var23 = BuiltInRegistries.BLOCK.getKey(var22.getBlock());
               if (!var22.isSolidRender()) {
                  if (!var24.contains(var21) && var25.add(var21)) {
                     var26.add(var21);
                  }

                  if (var22.isAir() || !var22.getFluidState().isEmpty()) {
                     continue;
                  }
               }

               if (this.isLow(var22, var23)) {
                  var27++;
               } else if (this.isHigh(var22, var23)) {
                  var11++;
               } else {
                  var13++;
               }
            }
         }
      }

      float var28 = this.dimensionBase.getOrDefault(var1.level.dimension().identifier(), 0.0F);
      if (var27 + var11 + var13 > 0.0) {
         var28 += (float)((var11 - var27) / (var11 + var13 + var27));
      }

      var28 = clamp(var28, 0.0F, 1.0F);
      float var31 = (float)var24.size() / var2;
      float var33 = this.checkSky.get() ? 1.0F - var5 / 9.0F : 1.0F;
      var33 *= var33;
      var28 = this.prevDecay = (var28 + this.prevDecay) * 0.5F;
      var31 = this.prevRoom = (var31 + this.prevRoom) * 0.5F;
      var33 = this.prevSky = (var33 + this.prevSky) * 0.5F;
      float var36 = clamp((float)(this.reverbPercent.get() * 6.0 * var28 * var31 * var33), this.minDecay.get().floatValue(), 20.0F);
      float var37 = this.reverbPercent.get().floatValue();
      float var38 = clamp(var37 * (this.reflectionsGainBase.get().floatValue() + this.reflectionsGainMultiplier.get().floatValue() * var31), 0.0F, 3.16F);
      float var39 = clamp(this.reflectionsDelayMultiplier.get().floatValue() * var31, 0.0F, 0.3F);
      float var40 = clamp(var37 * (this.lateGainBase.get().floatValue() + this.lateGainMultiplier.get().floatValue() * var31), 0.0F, 10.0F);
      float var41 = clamp(this.lateDelayMultiplier.get().floatValue() * var31, 0.0F, 0.1F);
      this.reverbValues = new RecoveredXlClass.ReverbValues(
         true,
         this.density.get().floatValue(),
         this.diffusion.get().floatValue(),
         this.gain.get().floatValue(),
         this.gainHF.get().floatValue(),
         var36,
         this.decayHF.get().floatValue(),
         var38,
         var39,
         var40,
         var41,
         this.airAbsorptionHF.get().floatValue()
      );
   }

   private void apply(SoundInstance var1, ChannelHandle var2) {
      Minecraft var3 = Minecraft.getInstance();
      int var4 = this.isEnabled() && var3.level != null && var3.player != null && !this.ignored.contains(var1.getIdentifier()) ? 0 : 1;
      float var5 = var4 == 0 && this.liquid.get() ? this.liquidGain : 1.0F;
      float var6 = var4 == 0 && this.liquid.get() ? this.liquidGainHF : 1.0F;
      float var7 = var4 == 0 && this.obstruction.get() ? this.obstructions.getOrDefault(var1, 0.0F) : 0.0F;
      var5 *= 1.0F - var7;
      var6 *= 1.0F - (float)Math.sqrt(var7);
      int var8 = var4 == 0
            && this.reverb.get()
            && this.reverbPercent.get() > 0.0
            && this.reverbValues.enabled()
            && (this.reverbValues.reflectionsDelay() > 0.0F || this.reverbValues.lateDelay() > 0.0F)
         ? 1
         : 0;
      RecoveredXlClass.ReverbValues var9 = this.reverbValues;
      RecoveredXlClass.SourceValues var10 = new RecoveredXlClass.SourceValues(clamp(var5, 0.0F, 1.0F), clamp(var6, 0.0F, 1.0F), var8 != 0, var4 != 0);
      var2.execute(var2x -> RecoveredXlClass.apply(((ChannelMixin_z)var2x).skycore$getSource(), var10, var9));
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   @Override
   public void onEnable() {
      this.resetWorld();
      this.refreshLists();
   }

   private float scanObstruction(Minecraft var1, SoundInstance var2) {
      Vec3 var3 = new Vec3(var2.getX(), var2.getY(), var2.getZ());
      Vec3 var4 = var1.player.getEyePosition();
      if (Double.isFinite(var3.x) && Double.isFinite(var3.y) && Double.isFinite(var3.z)) {
         Vec3 var5 = var4.subtract(var3);
         double var6 = var5.length();
         if (!(var6 < 0.001) && !(var6 > 160.0)) {
            BlockPos var8 = BlockPos.containing(var3);
            BlockPos var9 = BlockPos.containing(var4);
            int var10 = var8.getX();
            int var11 = var8.getY();
            int var12 = var8.getZ();
            int var13 = (int)Math.signum(var5.x);
            int var14 = (int)Math.signum(var5.y);
            int var15 = (int)Math.signum(var5.z);
            double var16 = var13 == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / var5.x);
            double var18 = var14 == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / var5.y);
            double var20 = var15 == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / var5.z);
            double var22 = var13 == 0 ? Double.POSITIVE_INFINITY : ((var13 > 0 ? var10 + 1 : var10) - var3.x) / var5.x;
            double var24 = var14 == 0 ? Double.POSITIVE_INFINITY : ((var14 > 0 ? var11 + 1 : var11) - var3.y) / var5.y;
            double var26 = var15 == 0 ? Double.POSITIVE_INFINITY : ((var15 > 0 ? var12 + 1 : var12) - var3.z) / var5.z;
            double var28 = 0.0;

            for (int var30 = 0; var30 < 100 && (var10 != var9.getX() || var11 != var9.getY() || var12 != var9.getZ()); var30++) {
               double var31;
               if (var22 <= var24 && var22 <= var26) {
                  var31 = var22;
                  var10 += var13;
                  var22 += var16;
               } else if (var24 <= var26) {
                  var31 = var24;
                  var11 += var14;
                  var24 += var18;
               } else {
                  var31 = var26;
                  var12 += var15;
                  var26 += var20;
               }

               if (var31 >= 1.0) {
                  break;
               }

               double var33 = Math.min(1.0, Math.min(var22, Math.min(var24, var26)));
               BlockPos var35 = new BlockPos(var10, var11, var12);
               if (!var1.level.hasChunkAt(var35)) {
                  break;
               }

               BlockState var36 = var1.level.getBlockState(var35);
               if (var36.isCollisionShapeFullBlock(var1.level, var35)) {
                  Identifier var37 = BuiltInRegistries.BLOCK.getKey(var36.getBlock());
                  double var38 = this.highObstruction.contains(var37) ? 2.0 : 1.0;
                  var28 += this.obstructionStep.get() * var38 * Math.max(0.0, var33 - var31) * var6;
                  if (var28 >= this.obstructionMax.get()) {
                     return this.obstructionMax.get().floatValue();
                  }
               }
            }

            return (float)var28;
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public void onSoundStarted(SoundInstance var1, ChannelHandle var2) {
      if (this.isEnabled()) {
         this.soundscape.onVanillaSound(var1, this.footsteps.get());
         if (var2 != null) {
            this.apply(var1, var2);
         }
      }
   }

   private void detachAudio() {
      ChannelAccess var1 = this.channels;
      if (var1 != null) {
         var1.executeOnChannels(var0 -> {
            var0.forEach(var0x -> RecoveredXlClass.detach(((ChannelMixin_z)var0x).skycore$getSource()));
            RecoveredXlClass.release();
         });
      }
   }

   private static Set<Identifier> parseIds(String var0) {
      HashSet var1 = new HashSet();

      for (String var5 : var0.split("[,\\r\\n]+")) {
         Identifier var6 = Identifier.tryParse(var5.trim());
         if (var6 != null) {
            var1.add(var6);
         }
      }

      return Set.copyOf(var1);
   }

   private boolean isLow(BlockState var1, Identifier var2) {
      return this.lowReverb.contains(var2)
         ? true
         : this.defaultMaterials.get() && (var1.getBlock() instanceof FlowerPotBlock || RecoveredXmClass.LOW_REVERB.contains(var1.getSoundType()));
   }

   private void resetWorld() {
      this.soundscape.stopAll(Minecraft.getInstance());
      this.visuals.reset();
      this.scanTicks = 0;
      this.soundTicks = 0;
      this.obstructions.clear();
      this.liquidGain = this.liquidGainHF = 1.0F;
      this.prevDecay = this.prevRoom = this.prevSky = 0.0F;
      this.reverbValues = RecoveredXlClass.ReverbValues.off();
   }

   public void renderWorld() {
      if (this.isEnabled() && this.fireflies.get()) {
         this.visuals.renderWorld();
      }
   }

   private void refreshLists() {
      if (!this.ignoredEvents.get().equals(this.previousIgnore)) {
         this.previousIgnore = this.ignoredEvents.get();
         this.ignored = parseIds(this.previousIgnore);
      }

      if (!this.heavyBlocks.get().equals(this.previousHeavy)) {
         this.previousHeavy = this.heavyBlocks.get();
         this.highObstruction = parseIds(this.previousHeavy);
      }

      if (!this.lowBlocks.get().equals(this.previousLow)) {
         this.previousLow = this.lowBlocks.get();
         this.lowReverb = parseIds(this.previousLow);
      }

      if (!this.highBlocks.get().equals(this.previousHigh)) {
         this.previousHigh = this.highBlocks.get();
         this.highReverb = parseIds(this.previousHigh);
      }

      if (!this.dimensions.get().equals(this.previousDimension)) {
         this.previousDimension = this.dimensions.get();
         HashMap var1 = new HashMap();

         for (String var5 : this.previousDimension.split("[,\\r\\n]+")) {
            String[] var6 = var5.trim().split(";", 2);
            if (var6.length == 2) {
               try {
                  Identifier var7 = Identifier.tryParse(var6[0].trim());
                  if (var7 != null) {
                     var1.put(var7, clamp(Float.parseFloat(var6[1].trim()), -1.0F, 1.0F));
                  }
               } catch (NumberFormatException var8) {
               }
            }
         }

         this.dimensionBase = Map.copyOf(var1);
      }
   }

   private DynamicSurroundingsModule() {
      super("DynamicSurroundings", "Standalone Dynamic Surroundings audio, ambience and environment effects for 26.2", Category.RENDER);
      this.ambienceVolume = this.number("Ambience Volume", 0.75, 0.0, 1.0, 0.05);
      this.details = this.add(new BooleanSetting("Wildlife and Cave Sounds", true));
      this.footsteps = this.add(new BooleanSetting("Footstep Accents", true));
      this.equipped = this.add(new BooleanSetting("Equip Sounds", true));
      this.fireflies = this.add(new BooleanSetting("Fireflies", true));
      this.rainSplashes = this.add(new BooleanSetting("Rain Splashes", true));
      this.liquid = this.add(new BooleanSetting("Liquid Filter", true));
      this.waterGain = this.number("Water Volume", 0.8, 0.0, 1.0, 0.01);
      this.waterGainHF = this.number("Water High Frequencies", 0.3, 0.0, 1.0, 0.01);
      this.lavaGain = this.number("Lava Volume", 0.5, 0.0, 1.0, 0.01);
      this.lavaGainHF = this.number("Lava High Frequencies", 0.1, 0.0, 1.0, 0.01);
      this.reverb = this.add(new BooleanSetting("Reverb Filter", true));
      this.reverbPercent = this.number("Reverb Amount", 1.0, 0.0, 2.0, 0.01);
      this.maxBlocks = this.number("Reverb Scan Blocks", 1024.0, 64.0, 4096.0, 1.0);
      this.checkSky = this.add(new BooleanSetting("Check Sky Access", true));
      this.dimensions = this.add(new StringSetting("Dimension Reverb", "minecraft:the_nether;1.0", 2048));
      this.defaultMaterials = this.add(new BooleanSetting("Default Material Lists", true));
      this.lowBlocks = this.add(new StringSetting("Low Reverb Blocks", "", 8192));
      this.highBlocks = this.add(new StringSetting("High Reverb Blocks", "", 8192));
      this.density = this.number("Reverb Density", 0.2, 0.0, 1.0, 0.01);
      this.diffusion = this.number("Reverb Diffusion", 0.6, 0.0, 1.0, 0.01);
      this.gain = this.number("Reverb Gain", 0.15, 0.0, 1.0, 0.01);
      this.gainHF = this.number("Reverb High Frequencies", 0.8, 0.0, 1.0, 0.01);
      this.minDecay = this.number("Minimum Decay Time", 0.1, 0.1, 20.0, 0.01);
      this.decayHF = this.number("Decay High Frequency Ratio", 0.7, 0.1, 2.0, 0.01);
      this.airAbsorptionHF = this.number("Air Absorption High Frequencies", 0.99, 0.892, 1.0, 0.001);
      this.reflectionsGainBase = this.number("Reflections Gain Base", 0.05, 0.0, 3.16, 0.01);
      this.reflectionsGainMultiplier = this.number("Reflections Gain Multiplier", 0.05, 0.0, 3.16, 0.01);
      this.reflectionsDelayMultiplier = this.number("Reflections Delay Multiplier", 0.025, 0.0, 0.3, 0.001);
      this.lateGainBase = this.number("Late Reverb Gain Base", 1.26, 0.0, 10.0, 0.01);
      this.lateGainMultiplier = this.number("Late Reverb Gain Multiplier", 0.1, 0.0, 10.0, 0.01);
      this.lateDelayMultiplier = this.number("Late Reverb Delay Multiplier", 0.01, 0.0, 0.1, 0.001);
      this.obstruction = this.add(new BooleanSetting("Obstruction Filter", true));
      this.obstructionStep = this.number("Obstruction Per Block", 0.1, 0.0, 1.0, 0.01);
      this.obstructionMax = this.number("Maximum Obstruction", 0.98, 0.0, 0.98, 0.01);
      this.heavyBlocks = this.add(
         new StringSetting(
            "Heavy Obstruction Blocks",
            "minecraft:black_wool,minecraft:blue_wool,minecraft:brown_wool,minecraft:cyan_wool,minecraft:gray_wool,minecraft:green_wool,minecraft:light_blue_wool,minecraft:light_gray_wool,minecraft:lime_wool,minecraft:magenta_wool,minecraft:orange_wool,minecraft:pink_wool,minecraft:purple_wool,minecraft:red_wool,minecraft:white_wool,minecraft:yellow_wool,minecraft:sponge,minecraft:wet_sponge",
            4096
         )
      );
      this.ignoredEvents = this.add(
         new StringSetting(
            "Ignored Sound Events",
            "minecraft:music.creative,minecraft:music.credits,minecraft:music.dragon,minecraft:music.end,minecraft:music.game,minecraft:music.menu,minecraft:music.nether.basalt_deltas,minecraft:music.nether.nether_wastes,minecraft:music.nether.soul_sand_valley,minecraft:music.nether.crimson_forest,minecraft:music.nether.warped_forest,minecraft:music.under_water,minecraft:music.overworld.deep_dark,minecraft:music.overworld.dripstone_caves,minecraft:music.overworld.frozen_peaks,minecraft:music.overworld.grove,minecraft:music.overworld.jagged_peaks,minecraft:music.overworld.jungle_and_forest,minecraft:music.overworld.lush_caves,minecraft:music.overworld.meadow,minecraft:music.overworld.old_growth_taiga,minecraft:music.overworld.snowy_slopes,minecraft:music.overworld.stony_peaks,minecraft:music.overworld.swamp,minecraft:ui.button.click,minecraft:ui.toast.challenge_complete,minecraft:ui.toast.in,minecraft:ui.toast.out",
            4096
         )
      );
      this.soundscape = new RecoveredXnClass();
      this.visuals = new RecoveredXoClass();
      this.obstructions = new HashMap<>();
      this.ignored = Set.of();
      this.highObstruction = Set.of();
      this.lowReverb = Set.of();
      this.highReverb = Set.of();
      this.dimensionBase = Map.of();
      this.previousIgnore = "";
      this.previousHeavy = "";
      this.previousLow = "";
      this.previousHigh = "";
      this.previousDimension = "";
      this.liquidGain = 1.0F;
      this.liquidGainHF = 1.0F;
      this.reverbValues = RecoveredXlClass.ReverbValues.off();
      this.ambienceVolume.visibleWhen(this.ambience::get);

      for (NumberSetting var2 : List.of(this.waterGain, this.waterGainHF, this.lavaGain, this.lavaGainHF)) {
         var2.visibleWhen(this.liquid::get);
      }

      for (NumberSetting var5 : List.of(
         this.reverbPercent,
         this.maxBlocks,
         this.minDecay,
         this.density,
         this.diffusion,
         this.gain,
         this.gainHF,
         this.decayHF,
         this.airAbsorptionHF,
         this.reflectionsGainBase,
         this.reflectionsGainMultiplier,
         this.reflectionsDelayMultiplier,
         this.lateGainBase,
         this.lateGainMultiplier,
         this.lateDelayMultiplier
      )) {
         var5.visibleWhen(this.reverb::get);
      }

      for (NumberSetting var6 : List.of(this.obstructionStep, this.obstructionMax)) {
         var6.visibleWhen(this.obstruction::get);
      }

      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.resetWorld();
         if (this.isEnabled()) {
            this.detachAudio();
         }
      });
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      this.refreshLists();
      if (var1.level != null && var1.player != null && var1.isRunning()) {
         if (!this.liquid.get()) {
            this.liquidGain = this.liquidGainHF = 1.0F;
         } else {
            BlockPos var2 = BlockPos.containing(var1.player.getEyePosition());
            FluidState var3 = var1.level.getFluidState(var2);
            float var4 = var3.is(FluidTags.WATER) ? this.waterGain.get().floatValue() : (var3.is(FluidTags.LAVA) ? this.lavaGain.get().floatValue() : 1.0F);
            float var5 = var3.is(FluidTags.WATER) ? this.waterGainHF.get().floatValue() : (var3.is(FluidTags.LAVA) ? this.lavaGainHF.get().floatValue() : 1.0F);
            this.liquidGain = clamp((this.liquidGain + var4) * 0.5F, 0.0F, 1.0F);
            this.liquidGainHF = clamp((this.liquidGainHF + var5) * 0.5F, 0.0F, 1.0F);
         }

         if (!this.reverb.get()) {
            this.reverbValues = RecoveredXlClass.ReverbValues.off();
            this.scanTicks = 0;
         } else if (this.scanTicks++ == 20) {
            this.scanTicks = 0;
            this.scanReverb(var1);
         }

         if (!this.obstruction.get()) {
            this.obstructions.clear();
         }

         this.soundscape.tick(var1, this.ambience.get(), this.ambienceVolume.get().floatValue(), this.details.get(), this.footsteps.get(), this.equipped.get());
         this.visuals.tick(var1, this.fireflies.get(), this.rainSplashes.get());
      } else {
         this.resetWorld();
      }
   }

   private static boolean hasSky(Minecraft var0, BlockPos var1) {
      return !var0.level.dimensionType().hasCeiling()
         && var0.level.hasChunkAt(var1)
         && var0.level.getHeight(Types.MOTION_BLOCKING, var1.getX(), var1.getZ()) <= var1.getY();
   }

   @Override
   public void onDisable() {
      this.resetWorld();
      this.detachAudio();
   }

   private boolean isHigh(BlockState var1, Identifier var2) {
      return this.highReverb.contains(var2) || this.defaultMaterials.get() && RecoveredXmClass.HIGH_REVERB.contains(var1.getSoundType());
   }
}
