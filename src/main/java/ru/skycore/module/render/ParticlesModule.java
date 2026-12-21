package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.AbstractArrowMixin_a;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.recovered.RecoveredQbClass;
import ru.skycore.recovered.RecoveredQoClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.Setting;

public final class ParticlesModule extends Module {
   private final List<ParticlesModule.Particle> attackParticles;
   public static final ParticlesModule INSTANCE = new ParticlesModule();
   private final NumberSetting idleCount;
   private final NumberSetting attackCount;
   private final NumberSetting moveCount;
   private long lastFrameNanos;
   private double lastPlayerX;
   private double lastPlayerZ;
   private final RecoveredQoClass renderer;
   private boolean positionInitialized;
   private static final int MAX_ATTACK = 70;
   private final BooleanSetting glow;
   private final ModeSetting colorMode;
   private static final int MAX_TOTAL = 480;
   private final RecoveredQbClass hexTotem;
   private final NumberSetting speed;
   private static final int MAX_TRAIL = 320;
   private final List<RecoveredQoClass.Sprite> spriteBuffer;
   private final BooleanSetting rotation;
   private final BooleanSetting totemGlow;
   private final ModeSetting particleType;
   private final NumberSetting totemGlowSize;
   private final ModeSetSetting events = this.add(
      new ModeSetSetting("Spawn On", List.of("Attack", "Throw", "Totem", "Move", "Idle"), Set.of("Attack", "Throw", "Totem", "Idle"))
   );
   private static final long THROW_TRAIL_LIFE_MS = 900L;
   private final NumberSetting size;
   private final BooleanSetting firstPerson;
   private static final double BASE_VELOCITY = 0.05;
   private double lastPlayerY;
   private final NumberSetting idleRange;
   private final NumberSetting throwCount;
   private final List<ParticlesModule.Particle> trailParticles;
   private static final int MAX_WORLD = 90;
   private final ModeSetting totemIcon;
   private final List<ParticlesModule.Particle> worldParticles;
   private final ColorSetting customColor;
   private final NumberSetting totemSize;

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         if (this.events.isSelected("Idle")) {
            this.spawnIdleParticles(var1.player);
         }

         if (this.events.isSelected("Move")) {
            this.spawnMoveParticles(var1.player);
         }

         if (this.events.isSelected("Throw")) {
            this.spawnThrowParticles(var1.player);
         }

         this.hexTotem.tick(this.events.isSelected("Totem"));
         this.trim();
      } else {
         this.clear();
      }
   }

   public void onEntityEvent(ClientboundEntityEventPacket var1) {
      if (this.isEnabled() && this.events.isSelected("Totem") && var1.getEventId() == 35) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null) {
            Entity var3 = var1.getEntity(var2.level);
            if (var3 != null && var3 != var2.player) {
               this.hexTotem.emit(var3);
            }
         }
      }
   }

   public void render() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null) {
            long var2 = System.nanoTime();
            double var4 = this.lastFrameNanos == 0L ? 0.016666666666666666 : Math.min(0.05, (var2 - this.lastFrameNanos) / 1.0E9);
            this.lastFrameNanos = var2;
            this.updateList(this.attackParticles, var4, var2);
            this.updateList(this.worldParticles, var4, var2);
            this.updateList(this.trailParticles, var4, var2);
            this.updateIdleVisibility(var1.player, var4);
            this.attackParticles.removeIf(var2xx -> var2xx.expired(var2, 2500L));
            this.worldParticles.removeIf(var2xx -> var2xx.idleParticle ? var2xx.idleExpired(var2) : var2xx.expired(var2, 2000L));
            this.trailParticles.removeIf(var2xx -> var2xx.expired(var2, 2000L));
            Vec3 var6 = var1.gameRenderer.mainCamera().position();
            if (this.glow.get()) {
               this.spriteBuffer.clear();
               this.collect(this.spriteBuffer, var6, this.attackParticles, true);
               this.collect(this.spriteBuffer, var6, this.worldParticles, true);
               this.collect(this.spriteBuffer, var6, this.trailParticles, true);
               this.renderer.render(this.spriteBuffer, true);
            }

            this.spriteBuffer.clear();
            this.collect(this.spriteBuffer, var6, this.attackParticles, false);
            this.collect(this.spriteBuffer, var6, this.worldParticles, false);
            this.collect(this.spriteBuffer, var6, this.trailParticles, false);
            this.renderer.render(this.spriteBuffer, true);
            this.hexTotem.render(this.totemGlow.get(), this.totemIcon.is("Star"), this.totemSize.get().floatValue(), this.totemGlowSize.get().floatValue());
         } else {
            this.clear();
         }
      }
   }

   private void spawnProjectileTrail(Vec3 var1, Vec3 var2, int var3) {
      float var4 = 0.05F + this.size.get().floatValue() * 0.2F;
      this.trailParticles.add(new ParticlesModule.Particle(this.resolveTexture(), var1, var2, var3, var4, false, 0L, false, true));
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   private void spawnMoveParticles(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.hasPlayerMoved(var1) && (this.firstPerson.get() || !var2.options.getCameraType().isFirstPerson()) && this.trailParticles.size() < 320) {
         int var3 = Math.min(this.moveCount.get().intValue(), 320 - this.trailParticles.size());
         Vec3 var4 = var1.getDeltaMovement();

         for (int var5 = 0; var5 < var3; var5++) {
            Vec3 var6 = new Vec3(var1.getX() + random(-0.5, 0.5), var1.getY() + random(0.0, var1.getBbHeight()), var1.getZ() + random(-0.5, 0.5));
            Vec3 var7 = new Vec3(var4.x + random(-0.25, 0.25), random(-0.15, 0.15), var4.z + random(-0.25, 0.25));
            this.spawnMove(this.trailParticles, var6, var7, this.resolveColor(this.trailParticles.size()));
         }
      }
   }

   private void trim() {
      trimList(this.attackParticles, 70);
      trimList(this.worldParticles, 90);
      trimList(this.trailParticles, 320);

      while (this.totalCount() > 480) {
         if (!this.worldParticles.isEmpty()) {
            this.worldParticles.removeFirst();
         } else if (!this.trailParticles.isEmpty()) {
            this.trailParticles.removeFirst();
         } else {
            if (this.attackParticles.isEmpty()) {
               break;
            }

            this.attackParticles.removeFirst();
         }
      }
   }

   private static boolean solid(Vec3 var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null) {
         return false;
      }

      BlockPos var2 = BlockPos.containing(var0);
      return !var1.level.getBlockState(var2).getCollisionShape(var1.level, var2).isEmpty();
   }

   private boolean hasGeneralEvents() {
      return this.events.isSelected("Attack") || this.events.isSelected("Throw") || this.events.isSelected("Move") || this.events.isSelected("Idle");
   }

   private void spawn(List<ParticlesModule.Particle> var1, Vec3 var2, Vec3 var3, int var4, boolean var5, long var6) {
      if (this.totalCount() < 480) {
         float var8 = 0.05F + this.size.get().floatValue() * 0.2F;
         Identifier var9 = this.resolveTexture();
         var1.add(new ParticlesModule.Particle(var9, var2.add(0.0, var8, 0.0), var3.scale(0.05), var4, var8, var5, var6, false));
      }
   }

   private void spawnIdle(List<ParticlesModule.Particle> var1, Vec3 var2, Vec3 var3, int var4) {
      if (this.totalCount() < 480) {
         float var5 = 0.05F + this.size.get().floatValue() * 0.2F;
         var1.add(new ParticlesModule.Particle(this.resolveTexture(), var2.add(0.0, var5, 0.0), var3.scale(0.05), var4, var5, false, 0L, true));
      }
   }

   private boolean hasPlayerMoved(LocalPlayer var1) {
      if (!this.positionInitialized) {
         this.lastPlayerX = var1.getX();
         this.lastPlayerY = var1.getY();
         this.lastPlayerZ = var1.getZ();
         this.positionInitialized = true;
         return false;
      } else {
         int var2 = !(Math.abs(var1.getX() - this.lastPlayerX) > 0.001)
               && !(Math.abs(var1.getY() - this.lastPlayerY) > 0.001)
               && !(Math.abs(var1.getZ() - this.lastPlayerZ) > 0.001)
            ? 0
            : 1;
         this.lastPlayerX = var1.getX();
         this.lastPlayerY = var1.getY();
         this.lastPlayerZ = var1.getZ();
         return var2 != 0;
      }
   }

   private void clear() {
      this.attackParticles.clear();
      this.worldParticles.clear();
      this.trailParticles.clear();
      this.hexTotem.clear();
      this.spriteBuffer.clear();
      this.positionInitialized = false;
      this.lastFrameNanos = 0L;
   }

   private void collect(List<RecoveredQoClass.Sprite> var1, Vec3 var2, List<ParticlesModule.Particle> var3, boolean var4) {
      for (ParticlesModule.Particle var6 : var3) {
         if (!(var2.distanceToSqr(var6.position) < 0.25)) {
            float var7 = var6.alpha(System.nanoTime());
            if (!(var7 <= 0.01F)) {
               if (var4) {
                  int var8 = Math.max(0, Math.min(110, Math.round(var7 * 110.0F)));
                  var1.add(
                     new RecoveredQoClass.Sprite(
                        Identifier.parse("skycore:icons/world_render/glow.png"),
                        var6.position,
                        var6.size * (var6.projectileTrail ? 0.65F + var7 * 0.35F : 1.0F) * 2.0F,
                        var6.rotation,
                        RecoveredPmClass.withAlpha(var6.color, var8)
                     )
                  );
               } else {
                  var1.add(
                     new RecoveredQoClass.Sprite(
                        var6.texture,
                        var6.position,
                        var6.size * (var6.projectileTrail ? 0.65F + var7 * 0.35F : 1.0F),
                        var6.rotation,
                        RecoveredPmClass.withAlpha(var6.color, Math.round(var7 * 255.0F))
                     )
                  );
               }
            }
         }
      }
   }

   private void updateList(List<ParticlesModule.Particle> var1, double var2, long var4) {
      for (ParticlesModule.Particle var7 : var1) {
         var7.update(var2, var4, this.speed.get(), this.rotation.get());
      }
   }

   private Identifier resolveTexture() {
      String var1 = this.particleType.get();
      if ("Random".equalsIgnoreCase(var1)) {
         String[] var2 = new String[]{"Bloom", "Star", "Heart", "Dollar", "Snow", "Sparkle", "Pumpkin"};
         var1 = var2[ThreadLocalRandom.current().nextInt(var2.length)];
      }
      String var8 = switch (var1) {
         case "Bloom" -> "glow.png";
         case "Heart" -> "heart.png";
         case "Dollar" -> "dollar.png";
         case "Snow" -> "snowflake.png";
         case "Sparkle" -> "sparkle.png";
         case "Pumpkin" -> "pumpkin.png";
         default -> "star.png";
      };
      return Identifier.parse("skycore:icons/world_render/" + var8);
   }

   private void spawnIdleParticles(LocalPlayer var1) {
      Minecraft.getInstance();
      if (this.worldParticles.size() < 90) {
         int var3 = this.idleRange.get().intValue();
         int var4 = Math.min(this.idleCount.get().intValue(), 90 - this.worldParticles.size());

         for (int var5 = 0; var5 < var4; var5++) {
            double var6 = Math.max(2.0, var3 * 0.18);
            double var8 = random(0.0, 1.0);
            double var10 = Math.sqrt(var6 * var6 + var8 * ((double)var3 * var3 - var6 * var6));
            double var12 = random(0.0, Math.PI * 2);
            double var14 = var1.getX() + Math.cos(var12) * var10;
            double var16 = var1.getZ() + Math.sin(var12) * var10;
            double var18 = var1.getY() + random(0.25, 3.25);
            Vec3 var20 = new Vec3(var14, var18, var16);

            for (int var21 = 0; var21 < 4 && solid(var20); var21++) {
               var20 = var20.add(0.0, 1.0, 0.0);
            }

            if (!solid(var20)) {
               Vec3 var26 = var1.getDeltaMovement();
               Vec3 var22 = new Vec3(var26.x + random(-0.5, 0.5), random(-0.06, 0.06), var26.z + random(-0.5, 0.5));
               this.spawnIdle(this.worldParticles, var20, var22, this.resolveColor(this.worldParticles.size()));
            }
         }
      }
   }

   private void spawnMove(List<ParticlesModule.Particle> var1, Vec3 var2, Vec3 var3, int var4) {
      if (this.totalCount() < 480) {
         float var5 = 0.05F + this.size.get().floatValue() * 0.2F;
         var1.add(new ParticlesModule.Particle(this.resolveTexture(), var2.add(0.0, var5, 0.0), var3.scale(0.05), var4, var5, false, 0L, false, false, true));
      }
   }

   private int resolveColor(int var1) {
      int var2 = this.colorMode.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
      int var3 = var2 | 0xFF000000;
      return (var1 & 3) == 0 ? RecoveredPmClass.lerp(var3, -1, 0.2F) : var3;
   }

   private ParticlesModule() {
      super("Particles", "Particles on attacks, projectiles, totems, movement and in the world", Category.RENDER);
      this.particleType = this.add(new ModeSetting("Particle Type", "Bloom", "Bloom", "Star", "Heart", "Dollar", "Snow", "Sparkle", "Pumpkin", "Random"));
      this.speed = this.add(new NumberSetting("Speed", "", 1.5, 0.1, 3.0, 0.1, "x"));
      this.size = this.add(new NumberSetting("Size", "", 0.2, 0.05, 0.6, 0.01, ""));
      this.attackCount = this.add(new NumberSetting("Attack Count", 30.0, 5.0, 50.0, 1.0));
      this.moveCount = this.add(new NumberSetting("Move Count", 2.0, 1.0, 6.0, 1.0));
      this.firstPerson = this.add(new BooleanSetting("First Person", false));
      this.throwCount = this.add(new NumberSetting("Throw Count", 6.0, 1.0, 16.0, 1.0));
      this.idleCount = this.add(new NumberSetting("Idle Count", 5.0, 1.0, 25.0, 1.0));
      this.idleRange = this.add(new NumberSetting("Idle Range", "", 16.0, 4.0, 32.0, 1.0, "m"));
      this.rotation = this.add(new BooleanSetting("Rotation", false));
      this.glow = this.add(new BooleanSetting("Glow", true));
      this.totemGlow = this.add(new BooleanSetting("Totem Glow", false));
      this.totemGlowSize = this.add(new NumberSetting("Totem Glow Size", "", 1.0, 0.25, 3.0, 0.05, "x"));
      this.totemSize = this.add(new NumberSetting("Totem Size", "", 1.0, 0.25, 2.0, 0.05, "x"));
      this.totemIcon = this.add(new ModeSetting("Totem Icon", "Star", "Star", "Bloom"));
      this.colorMode = this.add(new ModeSetting("Color", "Sync", "Sync", "Custom"));
      this.customColor = this.add(new ColorSetting("Custom Color", -1, false));
      this.attackParticles = new ArrayList<>();
      this.worldParticles = new ArrayList<>();
      this.trailParticles = new ArrayList<>();
      this.hexTotem = new RecoveredQbClass();
      this.spriteBuffer = new ArrayList<>(480);
      this.renderer = new RecoveredQoClass();
      this.attackCount.visibleWhen(() -> this.events.isSelected("Attack"));
      this.totemGlow.visibleWhen(() -> this.events.isSelected("Totem"));
      this.totemGlowSize.visibleWhen(() -> this.events.isSelected("Totem") && this.totemGlow.get());
      this.totemSize.visibleWhen(() -> this.events.isSelected("Totem"));
      this.totemIcon.visibleWhen(() -> this.events.isSelected("Totem"));

      for (Setting var2 : List.of(this.particleType, this.speed, this.size, this.rotation, this.glow, this.colorMode)) {
         var2.visibleWhen(this::hasGeneralEvents);
      }

      this.moveCount.visibleWhen(() -> this.events.isSelected("Move"));
      this.firstPerson.visibleWhen(() -> this.events.isSelected("Move"));
      this.throwCount.visibleWhen(() -> this.events.isSelected("Throw"));
      this.idleCount.visibleWhen(() -> this.events.isSelected("Idle"));
      this.idleRange.visibleWhen(() -> this.events.isSelected("Idle"));
      this.customColor.visibleWhen(() -> this.hasGeneralEvents() && this.colorMode.is("Custom"));
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.clear());
   }

   public void onAttack(Entity var1) {
      if (this.isEnabled() && this.events.isSelected("Attack") && var1 != null && !var1.isRemoved()) {
         int var2 = Math.min(this.attackCount.get().intValue(), 70 - this.attackParticles.size());

         for (int var3 = 0; var3 < var2; var3++) {
            double var4 = random(0.0, Math.PI * 2);
            double var6 = random(2.8, 4.2);
            double var8 = random(0.75, 1.9);
            Vec3 var10 = new Vec3(
               var1.getX() + random(-0.28, 0.28), var1.getY() + random(var1.getBbHeight() * 0.35, var1.getBbHeight() * 0.95), var1.getZ() + random(-0.28, 0.28)
            );
            Vec3 var11 = new Vec3(Math.cos(var4) * var6, var8, Math.sin(var4) * var6);
            this.spawn(
               this.attackParticles, var10, var11, this.resolveColor(this.attackParticles.size()), true, ThreadLocalRandom.current().nextLong(500L, 601L)
            );
         }
      }
   }

   private static double random(double var0, double var2) {
      return ThreadLocalRandom.current().nextDouble(var0, var2);
   }

   private void spawnThrowParticles(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null) {
         double var3 = 4096.0;
         ArrayList var5 = new ArrayList();

         for (Entity var7 : var2.level.entitiesForRendering()) {
            boolean var8 = var7 instanceof ThrownEnderpearl;
            if ((var8 || var7 instanceof AbstractArrow)
               && !(var7 instanceof AbstractArrow var9 && ((AbstractArrowMixin_a)var9).skycore$isInGround())
               && (var8 || !(var7.position().distanceToSqr(var1.position()) > var3))
               && (var8 || var7.xo != var7.getX() || var7.yo != var7.getY() || var7.zo != var7.getZ())) {
               var5.add(var7);
            }
         }

         if (!var5.isEmpty()) {
            int var21 = Math.min(this.throwCount.get().intValue(), Math.max(1, 320 / (21 * var5.size())));

            for (Object recoveredElement432 : var5) {
               Entity var23 = (Entity)recoveredElement432;
               Vec3 var24 = new Vec3(var23.xo, var23.yo, var23.zo);
               Vec3 var10 = var23.position();
               Vec3 var11 = var10.subtract(var24);
               Vec3 var12 = var11.lengthSqr() > 1.0E-6 ? var11.normalize().scale(0.16) : Vec3.ZERO;

               for (int var13 = 0; var13 < var21 && this.trailParticles.size() < 320 && this.totalCount() < 480; var13++) {
                  double var14 = (var13 + random(0.0, 1.0)) / var21;
                  Vec3 var16 = var24.lerp(var10, var14).subtract(var12).add(0.0, var23.getBbHeight() * 0.5, 0.0);
                  Vec3 var17 = var11.scale(0.12).add(random(-0.02, 0.02), random(-0.02, 0.02), random(-0.02, 0.02));
                  this.spawnProjectileTrail(
                     var16.add(random(-0.08, 0.08), random(-0.08, 0.08), random(-0.08, 0.08)), var17, this.resolveColor(this.trailParticles.size())
                  );
               }
            }
         }
      }
   }

   public Identifier targetHudTexture() {
      return this.isEnabled() ? this.resolveTexture() : Identifier.parse("skycore:icons/world_render/star.png");
   }

   private int totalCount() {
      return this.attackParticles.size() + this.worldParticles.size() + this.trailParticles.size();
   }

   private void updateIdleVisibility(LocalPlayer var1, double var2) {
      float var4 = (float)Math.min(1.0, var2 * 4.5);
      long var5 = System.nanoTime();

      for (ParticlesModule.Particle var8 : this.worldParticles) {
         if (var8.idleParticle) {
            long var9 = (var5 - var8.bornNanos) / 1000000L;
            var8.visibleTarget = var9 < 6500L ? 1.0F : 0.0F;
            var8.visibilityAlpha = var8.visibilityAlpha + (var8.visibleTarget - var8.visibilityAlpha) * var4;
         }
      }
   }

   private static void trimList(List<ParticlesModule.Particle> var0, int var1) {
      while (var0.size() > var1) {
         var0.removeFirst();
      }
   }

   public static final class Particle {
      private final long bornNanos = System.nanoTime();
      private final Identifier texture;
      private Vec3 position;
      private Vec3 velocity;
      private final int color;
      private float rotate;
      private float visibilityAlpha;
      private final boolean attackPhysics;
      private final boolean projectileTrail;
      private final long bounceLifeMs;
      private final float size;
      private final boolean idleParticle;
      private final boolean moveParticle;
      private float rotation;
      private float visibleTarget = 1.0F;
      private long firstGroundNanos;

      private boolean expired(long var1, long var3) {
         if (this.projectileTrail) {
            return (var1 - this.bornNanos) / 1000000L >= 900L;
         } else {
            return this.attackPhysics && this.firstGroundNanos != 0L
               ? (var1 - this.firstGroundNanos) / 1000000L >= this.bounceLifeMs
               : (var1 - this.bornNanos) / 1000000L >= var3;
         }
      }

      private Particle(Identifier var1, Vec3 var2, Vec3 var3, int var4, float var5, boolean var6, long var7, boolean var9, boolean var10) {
         this(var1, var2, var3, var4, var5, var6, var7, var9, var10, false);
      }

      private boolean idleExpired(long var1) {
         long var3 = (var1 - this.bornNanos) / 1000000L;
         return this.visibleTarget <= 0.0F && this.visibilityAlpha <= 0.025F && var3 > 350L;
      }

      private void update(double var1, long var3, double var5, boolean var7) {
         if (var7) {
            this.rotation = this.rotate % 1000.0F / 2.5F;
            this.rotate += (float)(var1 * 60.0);
         } else {
            this.rotation = 0.0F;
         }

         double var8 = var1 * 60.0;
         if (!(var8 <= 0.0)) {
            if (this.attackPhysics) {
               this.updateAttackPhysics(var8, var3, var5);
            } else {
               this.updateFlyingPhysics(var8, var5);
            }
         }
      }

      private Particle(Identifier var1, Vec3 var2, Vec3 var3, int var4, float var5, boolean var6, long var7, boolean var9, boolean var10, boolean var11) {
         this.texture = var1;
         this.position = var2;
         this.velocity = var3;
         this.color = var4;
         this.size = var5;
         this.attackPhysics = var6;
         this.bounceLifeMs = var7;
         this.idleParticle = var9;
         this.projectileTrail = var10;
         this.moveParticle = var11;
         this.visibilityAlpha = var9 ? 0.0F : 1.0F;
         this.rotation = (float)ParticlesModule.random(0.0, 360.0);
      }

      private void updateAttackPhysics(double var1, long var3, double var5) {
         double var7 = Math.max(1.0, Math.ceil(var1 * var5));
         double var9 = var1 / var7;

         for (int var11 = 0; var11 < (int)var7; var11++) {
            this.velocity = this.velocity.add(0.0, -0.012 * var9, 0.0);
            Vec3 var12 = this.velocity.scale(var9 * var5);
            Vec3 var13 = this.position.add(var12.x, 0.0, 0.0);
            if (ParticlesModule.solid(var13)) {
               this.velocity = new Vec3(-this.velocity.x * 0.62, this.velocity.y, this.velocity.z);
            } else {
               this.position = var13;
            }

            Vec3 var14 = this.position.add(0.0, var12.y, 0.0);
            if (ParticlesModule.solid(var14)) {
               if (this.velocity.y < 0.0 && this.firstGroundNanos == 0L) {
                  this.firstGroundNanos = var3;
               }

               this.velocity = new Vec3(this.velocity.x * 0.78, -this.velocity.y * 0.58, this.velocity.z * 0.78);
               if (Math.abs(this.velocity.y) < 0.018) {
                  this.velocity = new Vec3(this.velocity.x, 0.0, this.velocity.z);
               }
            } else {
               this.position = var14;
            }

            Vec3 var15 = this.position.add(0.0, 0.0, var12.z);
            if (ParticlesModule.solid(var15)) {
               this.velocity = new Vec3(this.velocity.x, this.velocity.y, -this.velocity.z * 0.62);
            } else {
               this.position = var15;
            }

            this.velocity = new Vec3(this.velocity.x * 0.985, this.velocity.y, this.velocity.z * 0.985);
         }
      }

      private float alpha(long var1) {
         float var3 = (float)(var1 - this.bornNanos) / 1000000.0F;
         if (this.moveParticle) {
            float var14 = Math.min(1.0F, var3 / 200.0F);
            return var14 * var14 * (3.0F - 2.0F * var14);
         }

         if (this.projectileTrail) {
            float var13 = Math.min(1.0F, var3 / 90.0F);
            float var15 = Math.max(0.0F, Math.min(1.0F, (900.0F - var3) / 750.0F));
            var15 = var15 * var15 * (3.0F - 2.0F * var15);
            return var13 * var15;
         }

         if (this.idleParticle) {
            float var11 = Math.min(1.0F, var3 / 420.0F);
            var11 = 1.0F - (1.0F - var11) * (1.0F - var11);
            return var11 * this.visibilityAlpha;
         }

         if (this.attackPhysics) {
            float var4 = Math.min(1.0F, var3 / 180.0F);
            var4 = 1.0F - (1.0F - var4) * (1.0F - var4);
            if (this.firstGroundNanos != 0L) {
               float var5 = (float)(var1 - this.firstGroundNanos) / 1000000.0F;
               float var6 = Math.max(0.0F, 1.0F - var5 / Math.max(1.0F, (float)this.bounceLifeMs));
               return var4 * var6;
            } else {
               return var4;
            }
         } else {
            return var3 <= 1200.0F ? 1.0F : Math.max(0.0F, 1.0F - (var3 - 1200.0F) / 800.0F);
         }
      }

      private void updateFlyingPhysics(double var1, double var3) {
         Vec3 var5 = this.velocity.scale(var1 * var3);
         Vec3 var6 = this.position.add(0.0, 0.0, var5.z);
         if (ParticlesModule.solid(var6)) {
            this.velocity = new Vec3(this.velocity.x, this.velocity.y, -this.velocity.z);
         } else {
            this.position = var6;
         }

         Vec3 var7 = this.position.add(0.0, var5.y, 0.0);
         if (ParticlesModule.solid(var7)) {
            this.velocity = new Vec3(this.velocity.x, -this.velocity.y, this.velocity.z);
         } else {
            this.position = var7;
         }

         Vec3 var8 = this.position.add(var5.x, 0.0, 0.0);
         if (ParticlesModule.solid(var8)) {
            this.velocity = new Vec3(-this.velocity.x, this.velocity.y, this.velocity.z);
         } else {
            this.position = var8;
         }

         this.velocity = this.velocity.scale(Math.pow(0.999, var1));
      }

      private Particle(Identifier var1, Vec3 var2, Vec3 var3, int var4, float var5, boolean var6, long var7, boolean var9) {
         this(var1, var2, var3, var4, var5, var6, var7, var9, false, false);
      }
   }
}
