package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class RecoveredXoClass {
   private static final int MAX_FIREFLIES = 25;
   private static final Identifier GLOW = Identifier.parse("skycore:icons/world_render/bloom.png");
   private int ticks;
   private final List<RecoveredXoClass.Firefly> flies = new ArrayList<>();
   private final RecoveredQoClass renderer;
   private Object world;
   private final Random random = new Random();

   public void tick(Minecraft var1, boolean var2, boolean var3) {
      if (var1.level != null && var1.player != null) {
         if (this.world != var1.level) {
            this.reset();
            this.world = var1.level;
         }

         this.ticks++;
         long var4 = System.nanoTime();
         this.flies.removeIf(var2x -> var4 - var2x.birth() >= var2x.lifetime());
         if (!var2) {
            this.flies.clear();
         }

         if (var1.level.dimension().identifier().getPath().equals("overworld")) {
            BlockPos var6 = var1.player.blockPosition();
            long var7 = var1.level.getOverworldClockTime() % 24000L;
            int var9 = var7 > 13000L && var7 < 23000L ? 1 : 0;
            String var10 = var1.level.getBiome(var6).unwrapKey().map(var0 -> var0.identifier().getPath()).orElse("");
            int var11 = !var10.contains("forest")
                  && !var10.contains("swamp")
                  && !var10.contains("jungle")
                  && !var10.contains("plains")
                  && !var10.contains("meadow")
                  && !var10.contains("grove")
               ? 0
               : 1;
            if (var2 && var9 != 0 && var11 != 0 && !var1.level.isRaining() && this.ticks % 5 == 0 && this.flies.size() < 25) {
               double var12 = var1.player.getX() + (this.random.nextDouble() - 0.5) * 13.0;
               double var14 = var1.player.getZ() + (this.random.nextDouble() - 0.5) * 13.0;
               int var16 = var1.level.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(var12), (int)Math.floor(var14));
               if (Math.abs(var16 - var1.player.getY()) < 5.0) {
                  this.flies
                     .add(
                        new RecoveredXoClass.Firefly(
                           new Vec3(var12, var16 + 0.4 + this.random.nextDouble() * 2.0, var14),
                           var4,
                           (long)((5.0 + this.random.nextDouble() * 4.0) * 1.0E9),
                           this.random.nextFloat() * 6.28318F
                        )
                     );
               }
            }

            if (var3 && var1.level.isRaining() && this.ticks % 3 == 0) {
               double var18 = var1.player.getX() + (this.random.nextDouble() - 0.5) * 14.0;
               double var19 = var1.player.getZ() + (this.random.nextDouble() - 0.5) * 14.0;
               BlockPos var20 = new BlockPos(
                  (int)Math.floor(var18), var1.level.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(var18), (int)Math.floor(var19)), (int)Math.floor(var19)
               );
               if (var1.level.hasChunkAt(var20) && !var1.level.dimensionType().hasCeiling()) {
                  var1.level.addParticle(ParticleTypes.SPLASH, var18, var20.getY() + 0.02, var19, 0.0, 0.015, 0.0);
               }
            }
         }
      } else {
         this.reset();
      }
   }

   public RecoveredXoClass() {
      this.renderer = new RecoveredQoClass();
   }

   public void renderWorld() {
      if (!this.flies.isEmpty()) {
         long var1 = System.nanoTime();
         ArrayList var3 = new ArrayList(this.flies.size() * 2);

         for (RecoveredXoClass.Firefly var5 : this.flies) {
            double var6 = (double)(var1 - var5.birth()) / var5.lifetime();
            if (!(var6 < 0.0) && !(var6 >= 1.0)) {
               double var8 = (var1 - var5.birth()) / 1.0E9;
               double var10 = 0.6 + 0.4 * Math.sin(var8 * 7.2 + var5.phase());
               double var12 = Math.min(1.0, Math.min(var6 * 6.0, (1.0 - var6) * 5.0));
               int var14 = Math.max(0, Math.min(180, (int)(var12 * var10 * 155.0)));
               Vec3 var15 = var5.start()
                  .add(
                     Math.sin(var8 * 0.84 + var5.phase()) * 0.22,
                     Math.sin(var8 * 0.63 + var5.phase() * 2.0) * 0.18,
                     Math.cos(var8 * 0.77 + var5.phase()) * 0.22
                  );
               var3.add(new RecoveredQoClass.Sprite(GLOW, var15, 0.115F, 0.0F, var14 << 24 | 16771454));
               var3.add(new RecoveredQoClass.Sprite(GLOW, var15, 0.039F, 0.0F, Math.min(255, var14 + 40) << 24 | 16775386));
            }
         }

         this.renderer.render(var3, true);
      }
   }

   public void reset() {
      this.flies.clear();
      this.world = null;
      this.ticks = 0;
   }

   public record Firefly(Vec3 start, long birth, long lifetime, float phase) {
      public Firefly {
      }
   }
}
