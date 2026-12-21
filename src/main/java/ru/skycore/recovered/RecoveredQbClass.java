package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredQbClass {
   private final List<RecoveredQbClass.Particle> particles;
   private static final Identifier TEXTURE = Identifier.parse("skycore:icons/world_render/hex_orbiz.png");
   private static final Identifier STAR = Identifier.parse("skycore:icons/world_render/star.png");
   private final RecoveredQoClass renderer;
   private final List<RecoveredQbClass.Emitter> emitters = new ArrayList<>();
   private final List<RecoveredQoClass.Sprite> sprites;
   private static final Identifier GLOW = Identifier.parse("skycore:icons/world_render/glow.png");

   public RecoveredQbClass() {
      this.particles = new ArrayList<>();
      this.sprites = new ArrayList<>();
      this.renderer = new RecoveredQoClass();
   }

   public void tick(boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 && var2.level != null) {
         for (RecoveredQbClass.Particle var4 : this.particles) {
            var4.tick(var2);
         }

         this.particles.removeIf(var0 -> var0.age >= var0.life);
         ThreadLocalRandom var18 = ThreadLocalRandom.current();

         for (RecoveredQbClass.Emitter var5 : this.emitters) {
            Entity var6 = var5.owner;
            if (!var6.isRemoved() && var6.level() == var2.level) {
               for (int var7 = 0; var7 < 16; var7++) {
                  double var8 = var18.nextDouble() * 2.0 - 1.0;
                  double var10 = var18.nextDouble() * 2.0 - 1.0;
                  double var12 = var18.nextDouble() * 2.0 - 1.0;
                  if (!(var8 * var8 + var10 * var10 + var12 * var12 > 1.0) && this.particles.size() < 16384) {
                     Vec3 var14 = new Vec3(var6.getX(var8 / 4.0), var6.getY(0.5 + var10 / 4.0), var6.getZ(var12 / 4.0));
                     this.particles.add(new RecoveredQbClass.Particle(var14, new Vec3(var8, var10 + 0.2, var12), var18));
                  }
               }

               var5.age++;
            } else {
               var5.age = 30;
            }
         }

         this.emitters.removeIf(var0 -> var0.age >= 30);
      } else {
         this.clear();
      }
   }

   public void clear() {
      this.emitters.clear();
      this.particles.clear();
      this.sprites.clear();
   }

   public void emit(Entity var1) {
      this.emitters.add(new RecoveredQbClass.Emitter(var1));
   }

   public void render(boolean var1, boolean var2, float var3, float var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.level != null) {
         float var6 = var5.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         this.sprites.clear();
         Identifier var7 = var2 ? STAR : TEXTURE;

         for (RecoveredQbClass.Particle var9 : this.particles) {
            float var10 = Math.min(var9.life, var9.age + var6);
            float var11 = Math.clamp(Math.min(var10 / 3.0F, (var9.life - var10) / (var9.life / 2)), 0.0F, 1.0F);
            var11 = var11 * var11 * (3.0F - 2.0F * var11);
            Vec3 var12 = var9.previous.lerp(var9.position, var6);
            var12 = var12.add(0.0, var9.size * 0.5, 0.0);
            float var13 = var9.size * var3;
            this.sprites
               .add(new RecoveredQoClass.Sprite(var7, var12, var13, 0.0F, RecoveredPmClass.withAlpha(var9.color, Math.round(var11 * (var2 ? 255 : 170)))));
            if (var1) {
               this.sprites
                  .add(new RecoveredQoClass.Sprite(GLOW, var12, var13 * 1.5F * var4, 0.0F, RecoveredPmClass.withAlpha(var9.color, Math.round(var11 * 24.0F))));
               this.sprites
                  .add(new RecoveredQoClass.Sprite(GLOW, var12, var13 * 2.5F * var4, 0.0F, RecoveredPmClass.withAlpha(var9.color, Math.round(var11 * 12.0F))));
            }
         }

         this.renderer.renderHexTotem(this.sprites);
      }
   }

   public static final class Emitter {
      public int age;
      public final Entity owner;

      public Emitter(Entity var1) {
         this.owner = var1;
      }
   }

   public static final class Particle {
      public Vec3 velocity;
      public boolean stopped;
      public Vec3 previous;
      public final int color;
      public Vec3 position;
      public int age;
      public final float size;
      public final int life;

      public Particle(Vec3 var1, Vec3 var2, ThreadLocalRandom var3) {
         this.position = this.previous = var1;
         this.velocity = var2;
         this.life = 80 + var3.nextInt(40);
         this.size = var3.nextFloat(0.2F, 0.25F);
         int var4 = var3.nextInt(4) == 0 ? 1 : 0;
         float var5 = (var4 != 0 ? 0.6F : 0.1F) + var3.nextFloat() * 0.2F;
         float var6 = (var4 != 0 ? 0.6F : 0.4F) + var3.nextFloat() * 0.3F;
         float var7 = var3.nextFloat() * 0.2F;
         this.color = 0xFF000000 | (int)(var5 * 255.0F) << 16 | (int)(var6 * 255.0F) << 8 | (int)(var7 * 255.0F);
      }

      public void tick(Minecraft var1) {
         this.previous = this.position;
         this.age++;
         if (!this.stopped) {
            Vec3 var2 = this.velocity.add(0.0, -0.008999999761581421, 0.0);
            AABB var3 = new AABB(
               this.position.x - this.size / 2.0F,
               this.position.y,
               this.position.z - this.size / 2.0F,
               this.position.x + this.size / 2.0F,
               this.position.y + this.size,
               this.position.z + this.size / 2.0F
            );
            Vec3 var4 = Entity.collideBoundingBox((Entity)null, var2, var3, var1.level, List.of());
            this.position = this.position.add(var4);
            int var5 = var2.y < 0.0 && var2.y != var4.y ? 1 : 0;
            this.velocity = new Vec3(var2.x == var4.x ? var2.x : 0.0, var2.y == var4.y ? var2.y : 0.0, var2.z == var4.z ? var2.z : 0.0).scale(0.75);
            if (var5 != 0) {
               this.velocity = this.velocity.multiply(0.7, 1.0, 0.7);
               this.stopped = this.velocity.lengthSqr() <= 2.25E-4;
            }
         }
      }
   }
}
