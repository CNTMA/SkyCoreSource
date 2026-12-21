package ru.skycore.recovered;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class RecoveredXnClass {
   private boolean wet;
   private Object world;
   private int ticks;
   private boolean cave;
   private boolean night;
   private final ArrayDeque<RecoveredXnClass.Accent> queuedAccents;
   private String lastItem;
   private boolean outside;
   private String lastBiome;
   private final Random rng = new Random();
   private final Map<String, RecoveredXnClass.AmbienceLoop> loops = new HashMap<>();

   private void checkHeldItem(Minecraft var1) {
      ItemStack var2 = var1.player.getMainHandItem();
      String var3 = var2.isEmpty() ? "" : var2.getItem().toString();
      if (!var3.equals(this.lastItem)) {
         this.lastItem = var3;
         if (!var3.isEmpty() && this.ticks >= 10) {
            String var4 = var3.contains("sword")
               ? "item.sword.equip"
               : (
                  !var3.contains("axe") && !var3.contains("mace")
                     ? (
                        var3.contains("bow")
                           ? "item.bow.equip"
                           : (var3.contains("shield") ? "item.shield.equip" : (var3.contains("potion") ? "item.potion.equip" : "item.tool.equip"))
                     )
                     : "item.blunt.equip"
               );
            play(var1, var4, var1.player.position(), 0.22F, SoundSource.PLAYERS);
         }
      }
   }

   public void tick(Minecraft var1, boolean var2, float var3, boolean var4, boolean var5, boolean var6) {
      if (var1.level != null && var1.player != null) {
         if (this.world != var1.level) {
            this.stopAll(var1);
            this.world = var1.level;
         }

         this.ticks++;
         if (!var5) {
            this.queuedAccents.clear();
         }

         int var7 = 3;

         while (var5 && var7-- > 0 && !this.queuedAccents.isEmpty()) {
            RecoveredXnClass.Accent var8 = this.queuedAccents.pollFirst();
            play(var1, var8.event(), var8.origin(), var8.gain(), var8.category());
         }

         if (this.ticks % 10 == 1) {
            RecoveredXnClass.Environment var17 = inspect(var1);
            this.lastBiome = var17.biome();
            this.outside = var17.outside();
            this.night = var17.night();
            this.wet = var17.underwater();
            this.cave = var17.cave();
            Map<String, Float> var9 = var2 && var3 > 0.001F ? select(var17, var3) : Map.of();

            for (Entry var11 : this.loops.entrySet()) {
               ((RecoveredXnClass.AmbienceLoop)var11.getValue()).target(var9.getOrDefault(var11.getKey(), 0.0F));
            }

            for (Object recoveredElement92 : var9.entrySet()) {
               Entry var19 = (Entry)recoveredElement92;
               if (!((Float)var19.getValue() < 0.01F)) {
                  RecoveredXnClass.AmbienceLoop var12 = this.loops.get(var19.getKey());
                  if (var12 != null && !var12.isStopped()) {
                     var12.target((Float)var19.getValue());
                  } else {
                     RecoveredXnClass.AmbienceLoop var13 = new RecoveredXnClass.AmbienceLoop((String)var19.getKey(), (Float)var19.getValue());
                     this.loops.put((String)var19.getKey(), var13);
                     var1.getSoundManager().play(var13);
                  }
               }
            }

            this.clearFinished(var1);
         }

         if (var4 && this.ticks % 30 == 0) {
            this.details(var1, var3);
         }

         if (var6 && this.ticks % 2 == 0) {
            this.checkHeldItem(var1);
         }
      } else {
         this.stopAll(var1);
      }
   }

   public void onVanillaSound(SoundInstance var1, boolean var2) {
      if (var2 && var1.getIdentifier().getNamespace().equals("minecraft")) {
         String var3 = var1.getIdentifier().getPath();

         String var4 = switch (var3) {
            case "block.grass.step" -> "footsteps.grass";
            case "block.gravel.step" -> "footsteps.gravel";
            case "block.sand.step" -> "footsteps.sand";
            case "block.dirt.step" -> "footsteps.dirt";
            case "block.stone.step" -> "footsteps.stone";
            case "block.snow.step" -> "footsteps.snow";
            case "block.glass.step" -> "footsteps.wood";
            case "block.wood.step" -> "footsteps.wood";
            case "block.metal.step" -> "footsteps.metalbox";
            case "block.wool.step" -> "footsteps.rug";
            default -> null;
         };
         if (var4 != null && this.queuedAccents.size() < 12 && !(this.rng.nextFloat() >= 0.7F)) {
            Minecraft var9 = Minecraft.getInstance();
            if (var9.level != null && var9.player != null) {
               Vec3 var10 = new Vec3(var1.getX(), var1.getY(), var1.getZ());
               if (!(var10.distanceToSqr(var9.player.position()) > 144.0)) {
                  BlockPos var7 = BlockPos.containing(var10.x, var10.y - 0.12, var10.z);
                  if (var9.level.hasChunkAt(var7)) {
                     String var8 = BuiltInRegistries.BLOCK.getKey(var9.level.getBlockState(var7).getBlock()).getPath();
                     if (var3.equals("block.grass.step")) {
                        if (var8.contains("leaves") || var8.equals("hay_block")) {
                           var4 = "footsteps.leaves_through";
                        } else if (var8.equals("dirt_path")) {
                           var4 = "footsteps.dirt";
                        }
                     } else if (!var3.equals("block.glass.step") || !var8.contains("ice") && !var8.equals("frosted_ice")) {
                        if (var3.equals("block.wood.step")) {
                           if (var8.contains("_log") || var8.contains("_stem") || var8.contains("_wood")) {
                              var4 = "footsteps.log";
                           } else if (var8.contains("fence") || var8.contains("gate")) {
                              var4 = "footsteps.bluntwood";
                           } else if (var8.contains("mushroom") || var8.contains("beehive")) {
                              var4 = "footsteps.organic";
                           }
                        } else if (var3.equals("block.stone.step") && var8.contains("cauldron")) {
                           var4 = "footsteps.metalbox";
                        } else if (var3.equals("block.metal.step") && var8.equals("iron_bars")) {
                           var4 = "footsteps.metalbar";
                        }
                     } else {
                        var4 = "footsteps.muffledice";
                     }
                  }

                  this.queuedAccents.addLast(new RecoveredXnClass.Accent(var4, var10, 0.19F + this.rng.nextFloat() * 0.09F, SoundSource.PLAYERS));
               }
            }
         }
      }
   }

   public boolean fireflyConditions() {
      return this.outside
         && this.night
         && !this.wet
         && !this.cave
         && (this.lastBiome.contains("forest") || this.lastBiome.contains("swamp") || this.lastBiome.contains("plains") || this.lastBiome.contains("jungle"));
   }

   public RecoveredXnClass() {
      this.queuedAccents = new ArrayDeque<>();
      this.lastBiome = "";
      this.lastItem = "";
   }

   private static Map<String, Float> select(RecoveredXnClass.Environment var0, float var1) {
      HashMap var2 = new HashMap();
      if (var0.dimension().contains("nether")) {
         var2.put("dimension.nether", var1 * 0.43F);
         return var2;
      }

      if (var0.dimension().contains("end")) {
         var2.put("dimension.theend", var1 * 0.4F);
         return var2;
      }

      String var3 = var0.biome();
      if (var0.underwater()) {
         String var5 = var3.contains("deep_ocean")
            ? "biome.ocean.deep.under"
            : (var3.contains("ocean") ? "biome.ocean.under" : (var3.contains("river") ? "biome.river.under" : "biome.water.under"));
         var2.put(var5, var1 * 0.5F);
         return var2;
      }

      if (var0.cave()) {
         var2.put("biome.underground", var1 * 0.32F);
         return var2;
      }

      if (!var0.outside()) {
         return var2;
      }

      String var4;
      if (var3.contains("beach")) {
         var4 = "biome.beach";
      } else if (var3.contains("deep_ocean")) {
         var4 = "biome.ocean.deep";
      } else if (var3.contains("ocean")) {
         var4 = "biome.ocean";
      } else if (var3.contains("river")) {
         var4 = "biome.river";
      } else if (var3.contains("jungle") || var3.contains("bamboo")) {
         var4 = "biome.jungle";
      } else if (var3.contains("savanna")) {
         var4 = var0.night() ? "biome.savanna.night" : "biome.savanna.day";
      } else if (var3.contains("swamp") || var3.contains("mangrove")) {
         var4 = "biome.bog";
      } else if (var3.contains("old_growth") || var3.contains("taiga")) {
         var4 = "biome.forest.pine";
      } else if (var3.contains("dark_forest")) {
         var4 = "biome.forest.silent";
      } else if (var3.contains("forest") || var3.contains("grove")) {
         var4 = "biome.forest";
      } else if (!var3.contains("plains") && !var3.contains("meadow")) {
         var4 = null;
      } else {
         var4 = "biome.plains";
      }

      if (var4 != null && !var0.rainy()) {
         var2.put(var4, var1 * 0.42F);
      }

      if (var3.contains("frozen") || var3.contains("snow") || var3.contains("ice")) {
         var2.put("biome.wind.arctic", var1 * 0.28F);
      } else if (var3.contains("desert") || var3.contains("badlands")) {
         var2.put("biome.wind.desert", var1 * 0.28F);
      } else if (var3.contains("peak") || var3.contains("mountain") || var3.contains("slope")) {
         var2.put("biome.wind.mountains", var1 * 0.24F);
      } else if (var3.contains("windswept")) {
         var2.put("biome.wind.hills", var1 * 0.25F);
      } else if (var4 == null) {
         var2.put("biome.wind", var1 * 0.18F);
      } else if (var0.rainy()) {
         var2.put("biome.wind", var1 * 0.13F);
      }

      if (var0.night() && !var0.rainy() && !var3.contains("snow") && !var3.contains("frozen") && !var3.contains("desert") && !var3.contains("ocean")) {
         var2.put("biome.crickets", var1 * 0.24F);
      }

      return var2;
   }

   private void clearFinished(Minecraft var1) {
      Iterator<Entry<String, RecoveredXnClass.AmbienceLoop>> var2 = this.loops.entrySet().iterator();

      while (var2.hasNext()) {
         Entry var3 = var2.next();
         if (((RecoveredXnClass.AmbienceLoop)var3.getValue()).isStopped()) {
            var1.getSoundManager().stop((SoundInstance)var3.getValue());
            var2.remove();
         }
      }
   }

   public void stopAll(Minecraft var1) {
      for (RecoveredXnClass.AmbienceLoop var3 : this.loops.values()) {
         var1.getSoundManager().stop(var3);
      }

      this.loops.clear();
      this.queuedAccents.clear();
      this.world = null;
      this.lastItem = "";
      this.ticks = 0;
      this.outside = this.night = this.wet = this.cave = false;
      this.lastBiome = "";
   }

   private static RecoveredXnClass.Environment inspect(Minecraft var0) {
      BlockPos var1 = var0.player.blockPosition();
      String var2 = var0.level.getBiome(var1).unwrapKey().map(var0x -> var0x.identifier().getPath()).orElse("plains");
      String var3 = var0.level.dimension().identifier().getPath();
      BlockPos var4 = BlockPos.containing(var0.player.getEyePosition());
      int var5 = !var0.level.dimensionType().hasCeiling() && var0.level.getHeight(Types.MOTION_BLOCKING, var4.getX(), var4.getZ()) <= var4.getY() + 2 ? 1 : 0;
      long var6 = var0.level.getOverworldClockTime() % 24000L;
      int var8 = var6 > 13000L && var6 < 23000L ? 1 : 0;
      boolean var9 = var0.level.isRaining();
      boolean var10 = var0.level.getFluidState(var4).is(FluidTags.WATER);
      int var11 = var3.equals("overworld") && !var10 && var5 == 0 && var4.getY() < var0.level.getHeight(Types.MOTION_BLOCKING, var4.getX(), var4.getZ()) - 8
         ? 1
         : 0;
      return new RecoveredXnClass.Environment(var2, var3, var5 != 0, var8 != 0, var9, var10, var11 != 0);
   }

   private static void play(Minecraft var0, String var1, Vec3 var2, float var3, SoundSource var4) {
      if (!(var3 <= 0.001F)) {
         var0.getSoundManager()
            .play(
               new SimpleSoundInstance(
                  Identifier.parse("dsurround:" + var1),
                  var4,
                  Math.min(0.8F, var3),
                  1.0F,
                  RandomSource.create(),
                  false,
                  0,
                  Attenuation.LINEAR,
                  var2.x,
                  var2.y,
                  var2.z,
                  false
               )
            );
      }
   }

   private void details(Minecraft var1, float var2) {
      String var3 = null;
      if (this.wet) {
         if (this.rng.nextInt(5) == 0) {
            var3 = "whale";
         }
      } else if (this.cave) {
         if (this.rng.nextInt(3) == 0) {
            var3 = this.rng.nextBoolean() ? "waterdrops" : "rockfall";
         }
      } else if (this.outside && !var1.level.isRaining()) {
         if (this.night) {
            if (this.rng.nextInt(6) == 0) {
               var3 = this.lastBiome.contains("forest") ? "owl" : "coyote";
            }
         } else if (!this.lastBiome.contains("beach") && !this.lastBiome.contains("ocean")) {
            if (!this.lastBiome.contains("forest") && !this.lastBiome.contains("taiga") && !this.lastBiome.contains("jungle")) {
               if ((this.lastBiome.contains("plains") || this.lastBiome.contains("savanna")) && this.rng.nextInt(7) == 0) {
                  var3 = "bird";
               }
            } else if (this.rng.nextInt(4) == 0) {
               var3 = this.rng.nextBoolean() ? "bird" : "woodpecker";
            }
         } else if (this.rng.nextInt(4) == 0) {
            var3 = "seagulls";
         }
      }

      if (var3 != null) {
         Vec3 var4 = var1.player.position();
         double var5 = this.rng.nextDouble() * Math.PI * 2.0;
         double var7 = 4.0 + this.rng.nextDouble() * 9.0;
         Vec3 var9 = var4.add(Math.cos(var5) * var7, 0.5 + this.rng.nextDouble() * 2.0, Math.sin(var5) * var7);
         play(var1, var3, var9, var2 * (0.18F + this.rng.nextFloat() * 0.22F), SoundSource.AMBIENT);
      }
   }

   public record Accent(String event, Vec3 origin, float gain, SoundSource category) {
      public Accent {
      }
   }

   public static final class AmbienceLoop extends AbstractTickableSoundInstance {
      private float target;
      private boolean retiring;

      public void tick() {
         float var1 = this.target > this.volume ? 0.16F : 0.095F;
         this.volume = this.volume + (this.target - this.volume) * var1;
         if (this.retiring && this.volume < 0.007F) {
            this.stop();
         }
      }

      private AmbienceLoop(String var1, float var2) {
         super(SoundEvent.createVariableRangeEvent(Identifier.parse("dsurround:" + var1)), SoundSource.AMBIENT, RandomSource.create());
         this.looping = true;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
         this.volume = 0.005F;
         this.pitch = 1.0F;
         this.target = var2;
      }

      private void target(float var1) {
         this.target = Math.max(0.0F, var1);
         this.retiring = var1 <= 0.0F;
      }
   }

   public record Environment(String biome, String dimension, boolean outside, boolean night, boolean rainy, boolean underwater, boolean cave) {
      public Environment {
      }
   }
}
