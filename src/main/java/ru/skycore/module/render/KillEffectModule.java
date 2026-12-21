package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredOxClass;
import ru.skycore.recovered.RecoveredPgClass;
import ru.skycore.recovered.RecoveredPmClass;

public final class KillEffectModule extends Module {
   private static final int GATHER = 34;
   private final List<KillEffectModule.Burst> bursts;
   private final Set<Entity> hidden;
   private final Map<LivingEntity, Integer> hits;
   public static final KillEffectModule INSTANCE = new KillEffectModule();
   private static final int HOLD = 16;
   private static final SoundEvent GATHER_SOUND = SoundEvent.createVariableRangeEvent(Identifier.parse("skycore:kill_effect.gather"));
   private final Random random;
   private static final SoundEvent RELEASE_SOUND = SoundEvent.createVariableRangeEvent(Identifier.parse("skycore:kill_effect.release"));
   private final List<RecoveredPgClass.Sprite> sprites;
   private static final int RELEASE = 50;
   private static final int START_DELAY = 6;
   private final Map<LivingEntity, EntityRenderState> poses = new WeakHashMap<>();
   private final RecoveredPgClass renderer;

   public void remember(Entity var1, EntityRenderState var2) {
      if (this.isEnabled() && var1 instanceof LivingEntity var3 && var3.isAlive()) {
         this.poses.put(var3, var2);
      }
   }

   private void start(LivingEntity var1) {
      if (!this.hidden.contains(var1)) {
         Minecraft var2 = Minecraft.getInstance();
         EntityRenderState var3 = this.poses.remove(var1);
         if (var3 == null) {
            var3 = var2.getEntityRenderDispatcher().extractEntity(var1, var2.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            if (var3 instanceof LivingEntityRenderState var4) {
               var4.deathTime = 0.0F;
            }
         }

         List<Vec3> var21 = RecoveredOxClass.sample(var3, this.random);
         if (!var21.isEmpty()) {
            Vec3 var5 = new Vec3(var3.x, var3.y, var3.z);
            Vec3 var6 = var5.add(0.0, var3.boundingBoxHeight * 0.5, 0.0);
            KillEffectModule.Burst var7 = new KillEffectModule.Burst(var6);

            for (Object recoveredElement77 : var21) {
               Vec3 var9 = (Vec3)recoveredElement77;
               Vec3 var10 = var5.add(var9);
               Vec3 var11 = var10.subtract(var6);
               double var12 = Math.atan2(var11.z, var11.x) + this.random.nextGaussian() * 0.35;
               double var14 = 0.1 + this.random.nextDouble() * 0.19;
               Vec3 var16 = new Vec3(Math.cos(var12) * var14, 0.05 + this.random.nextDouble() * 0.15, Math.sin(var12) * var14);
               Vec3 var17 = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(0.34);
               var7.dots
                  .add(
                     new KillEffectModule.Dot(
                        var10,
                        var17,
                        var16,
                        var12,
                        this.random.nextDouble() * 2.0 * Math.PI,
                        0.09 + this.random.nextDouble() * 0.07,
                        0.035F + this.random.nextFloat() * 0.023F,
                        RecoveredPmClass.lerp(-8867841, -2228225, this.random.nextFloat())
                     )
                  );
            }

            Collections.shuffle(var7.dots, this.random);

            for (int var22 = 0; var22 < var7.dots.size(); var22++) {
               var7.dots.get(var22).fadeDelay = 14.0 + 32.0 * var22 / var7.dots.size();
            }

            if (this.bursts.size() == 10) {
               this.bursts.removeFirst();
            }

            this.bursts.add(var7);
            this.hidden.add(var1);
         }
      }
   }

   public void damage(ClientboundDamageEventPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.level != null && var2.player != null && var2.level.getEntity(var1.entityId()) instanceof LivingEntity var3) {
         if (var1.getSource(var2.level).getEntity() == var2.player && var3 != var2.player) {
            this.hits.put(var3, var3.tickCount);
         } else {
            this.hits.remove(var3);
         }
      }
   }

   public boolean hides(Entity var1) {
      return this.isEnabled() && this.hidden.contains(var1) && !var1.isAlive();
   }

   private static double smooth(double var0) {
      var0 = Math.clamp(var0, 0.0, 1.0);
      return var0 * var0 * (3.0 - 2.0 * var0);
   }

   public void render(float var1) {
      if (this.isEnabled() && !this.bursts.isEmpty()) {
         this.sprites.clear();

         for (KillEffectModule.Burst var3 : this.bursts) {
            if (var3.age >= 0) {
               double var4 = Math.max(0.0F, var3.age - 1 + var1);
               double var6 = 1.0 - smooth(var4 / 34.0);

               for (KillEffectModule.Dot var9 : var3.dots) {
                  Vec3 var10;
                  if (var3.age <= 50) {
                     var10 = var9.home.add(var9.offset.scale(var6));
                  } else {
                     var10 = var9.previous.lerp(var9.position, var1);
                  }

                  double var11 = var9.landed < 0 ? 1.0 : 1.0 - smooth((var4 - var9.landed - var9.fadeDelay) / 14.0);
                  float var13 = (float)((1.0 - 0.8 * var6) * var11);
                  this.sprites.add(new RecoveredPgClass.Sprite(var10, var9.size, RecoveredPmClass.multiplyAlpha(var9.color, var13)));
               }
            }
         }

         this.renderer.render(this.sprites, 1.35F, false);
      }
   }

   private KillEffectModule() {
      super("KillEffect", "Rebuilds defeated entities in glowing particles", Category.RENDER);
      this.hits = new WeakHashMap<>();
      this.hidden = Collections.newSetFromMap(new WeakHashMap<>());
      this.bursts = new ArrayList<>();
      this.sprites = new ArrayList<>();
      this.renderer = new RecoveredPgClass();
      this.random = new Random();
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.clear());
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   public void death(ClientboundEntityEventPacket var1) {
      ClientLevel var2 = Minecraft.getInstance().level;
      if (this.isEnabled() && var2 != null && var1.getEventId() == 3 && var1.getEntity(var2) instanceof LivingEntity var3 && this.hits.remove(var3) != null) {
         this.start(var3);
      }
   }

   private void clear() {
      this.poses.clear();
      this.hits.clear();
      this.hidden.clear();
      this.bursts.clear();
      this.sprites.clear();
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         Iterator<Entry<LivingEntity, Integer>> var2 = this.hits.entrySet().iterator();

         while (var2.hasNext()) {
            Entry var3 = var2.next();
            LivingEntity var4 = (LivingEntity)var3.getKey();
            if (var4.isDeadOrDying()) {
               this.start(var4);
               var2.remove();
            } else if (var4.isRemoved() || var4.tickCount - (Integer)var3.getValue() > 100) {
               var2.remove();
            }
         }

         this.hidden.removeIf(var0 -> var0.isRemoved() || var0.isAlive());

         for (KillEffectModule.Burst var10 : this.bursts) {
            var10.age++;
            if (var10.age == 0) {
               var1.level.playLocalSound(var10.center.x, var10.center.y, var10.center.z, GATHER_SOUND, SoundSource.PLAYERS, 0.75F, 1.0F, false);
            }

            if (var10.age == 50) {
               var1.level.playLocalSound(var10.center.x, var10.center.y, var10.center.z, RELEASE_SOUND, SoundSource.PLAYERS, 0.75F, 1.0F, false);

               for (KillEffectModule.Dot var5 : var10.dots) {
                  var5.position = var5.home;
                  var5.previous = var5.home;
               }
            }

            if (var10.age > 50) {
               var10.dots
                  .removeIf(
                     var2x -> {
                        var2x.previous = var2x.position;
                        if (var2x.landed >= 0) {
                           return var10.age - var2x.landed >= var2x.fadeDelay + 15.0;
                        }

                        if (var2x.velocity.y > 0.0) {
                           var2x.velocity = var2x.velocity.multiply(0.965, 1.0, 0.965).add(0.0, -0.023, 0.0);
                        } else {
                           double var3x = var2x.phase + (var10.age - 50) * var2x.frequency;
                           double var5x = 0.065 * Math.sin(var3x);
                           double var7 = -0.085 - 0.035 * Math.cos(var3x) * Math.cos(var3x);
                           Vec3 var9 = new Vec3(var2x.swayX * var5x, var7, var2x.swayZ * var5x);
                           var2x.velocity = var2x.velocity.lerp(var9, 0.18);
                        }

                        Vec3 var13 = var2x.position.add(var2x.velocity);
                        BlockHitResult var4x = var1.level.clip(new ClipContext(var2x.position, var13, Block.COLLIDER, Fluid.NONE, var1.player));
                        if (var4x.getType() == Type.BLOCK) {
                           Direction var14 = var4x.getDirection();
                           var2x.position = var4x.getLocation().add(var14.getStepX() * 0.012, var14.getStepY() * 0.012, var14.getStepZ() * 0.012);
                           if (var14.getStepY() > 0) {
                              var2x.landed = var10.age;
                           } else {
                              var2x.velocity = var2x.velocity
                                 .multiply(var14.getStepX() == 0 ? 1.0 : 0.0, var14.getStepY() == 0 ? 1.0 : 0.0, var14.getStepZ() == 0 ? 1.0 : 0.0);
                           }
                        } else {
                           var2x.position = var13;
                        }

                        return var2x.position.y < var1.level.getMinY() - 2;
                     }
                  );
            }
         }

         this.bursts.removeIf(var0 -> var0.dots.isEmpty());
      } else {
         this.clear();
      }
   }

   public static final class Burst {
      public int age;
      public final Vec3 center;
      public final List<KillEffectModule.Dot> dots = new ArrayList<>();

      public Burst(Vec3 var1) {
         this.age = -6;
         this.center = var1;
      }
   }

   public static final class Dot {
      public final double frequency;
      public final double swayZ;
      public final Vec3 home;
      public Vec3 previous;
      public double fadeDelay;
      public final double phase;
      public Vec3 position;
      public final int color;
      public Vec3 velocity;
      public final Vec3 offset;
      public final double swayX;
      public final float size;
      public int landed = -1;

      public Dot(Vec3 var1, Vec3 var2, Vec3 var3, double var4, double var6, double var8, float var10, int var11) {
         this.home = this.position = this.previous = var1;
         this.swayX = -Math.sin(var4);
         this.swayZ = Math.cos(var4);
         this.phase = var6;
         this.frequency = var8;
         this.offset = var2;
         this.velocity = var3;
         this.size = var10;
         this.color = var11;
      }
   }
}
