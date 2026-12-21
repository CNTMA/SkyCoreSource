package ru.skycore.command.impl;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.recovered.RecoveredAnClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class FakeplayerCommand extends Command {
   private static final String CRYSTAL_AURA_NAME = "CrystalAura";
   public static final FakeplayerCommand INSTANCE = new FakeplayerCommand();
   private Vec3 lastCrystalBoomPos;
   private static final Minecraft mc = Minecraft.getInstance();
   private static final AtomicInteger NEXT_ENTITY_ID = new AtomicInteger(1000000000);
   private final List<Player> fakePlayers = new ArrayList<>();
   private long lastCrystalBoomTick = -1L;
   private static final float CRYSTAL_EXPLOSION_POWER = 6.0F;

   public List<Player> getFakePlayers() {
      return this.fakePlayers;
   }

   private int listFakePlayers() {
      if (this.fakePlayers.isEmpty()) {
         CommandMessages.displayInfo(RecoveredUuClass.text("No fake players"));
         return 1;
      }

      StringBuilder var1 = new StringBuilder("Fake players:");

      for (Player var3 : this.fakePlayers) {
         String var4 = var3 instanceof FakeplayerCommand.FakePlayer var6 && var6.isCrystalAura()
            ? " [crystalaura]"
            : (var3 instanceof FakeplayerCommand.FakePlayer var5 && var5.isElytraTarget() ? " [elytratarget]" : "");
         var1.append("\n")
            .append(var3.getScoreboardName())
            .append(var4)
            .append(" x: ")
            .append(this.format(var3.getX()))
            .append(" y: ")
            .append(this.format(var3.getY()))
            .append(" z: ")
            .append(this.format(var3.getZ()));
      }

      CommandMessages.displayInfo(var1.toString());
      return 1;
   }

   private int addFakePlayer(String var1, FakeplayerCommand.FakeMode var2) {
      if (mc.level instanceof ClientLevel var3 && mc.player != null) {
         String var10 = var1 != null ? var1 : (var2 == FakeplayerCommand.FakeMode.CRYSTAL_AURA ? "CrystalAura" : "FakePlayer" + (this.fakePlayers.size() + 1));
         if (var2 == FakeplayerCommand.FakeMode.CRYSTAL_AURA) {
            this.removeFakePlayer("CrystalAura", true);
         }

         if (var2 == FakeplayerCommand.FakeMode.ELYTRA_TARGET) {
            this.removeFakePlayer("ElytraTarget", true);
         }

         FakeplayerCommand.FakePlayer var5 = new FakeplayerCommand.FakePlayer(var3, new GameProfile(UUID.randomUUID(), var10), var2);
         Vec3 var6 = this.resolveSpawnPos(var2);
         var5.setPos(var6.x, var6.y, var6.z);
         var5.setYRot(mc.player.getYRot());
         var5.setXRot(mc.player.getXRot());
         var5.setYHeadRot(mc.player.getYHeadRot());
         var5.yBodyRot = mc.player.yBodyRot;
         var5.setDeltaMovement(Vec3.ZERO);
         var5.setOnGround(true);
         var5.setId(NEXT_ENTITY_ID.getAndIncrement());
         var3.addEntity(var5);
         this.fakePlayers.add(var5);
         this.equipArmor(var5);
         if (var2 == FakeplayerCommand.FakeMode.ELYTRA_TARGET) {
            var5.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
            var5.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FIREWORK_ROCKET));
            var5.flightOrigin = var6;
            var5.setXRot(-10.0F);
            var5.setOnGround(false);
            var5.setNoGravity(true);
            var5.startFallFlying();
            var5.setPose(Pose.FALL_FLYING);
         }

         if (var2 == FakeplayerCommand.FakeMode.CRYSTAL_AURA) {
            CommandMessages.displayInfo(
               RecoveredUuClass.format(
                  "CrystalAura fake: %s — CrystalAura target; crystals pass through it x: %s y: %s z: %s",
                  var10,
                  this.format(var5.getX()),
                  this.format(var5.getY()),
                  this.format(var5.getZ())
               )
            );
         } else {
            CommandMessages.displayInfo(
               RecoveredUuClass.format("Spawned %s x: %s y: %s z: %s", var10, this.format(var5.getX()), this.format(var5.getY()), this.format(var5.getZ()))
            );
         }

         return 1;
      } else {
         CommandMessages.displayInfo(RecoveredUuClass.text("World or player unavailable"));
         return 0;
      }
   }

   private int removeFakePlayer(String var1, boolean var2) {
      if (mc.level == null) {
         return 0;
      }

      Iterator<Player> var3 = this.fakePlayers.iterator();

      while (var3.hasNext()) {
         Player var4 = var3.next();
         if (var4.getGameProfile().name().equalsIgnoreCase(var1)) {
            mc.level.removeEntity(var4.getId(), RemovalReason.KILLED);
            var3.remove();
            if (!var2) {
               CommandMessages.displayInfo(RecoveredUuClass.format("Removed %s", var1));
            }

            return 1;
         }
      }

      if (!var2 && !var1.equalsIgnoreCase("CrystalAura")) {
         CommandMessages.displayInfo(RecoveredUuClass.format("Player %s not found", var1));
      }

      return 0;
   }

   private void updateFakePlayer(Player var1) {
      if (!(var1 instanceof FakeplayerCommand.FakePlayer var2 && var2.isElytraTarget())) {
         var1.noPhysics = false;
         if (!(
            var1 instanceof FakeplayerCommand.FakePlayer var13 && var13.isCrystalAura() && (!var13.onGround() || var13.getDeltaMovement().lengthSqr() > 0.04)
         )) {
            Vec3 var14 = mc.player.getEyePosition().subtract(var1.getEyePosition());
            if (!(var14.lengthSqr() < 1.0E-4)) {
               float var3 = (float)(Math.toDegrees(Math.atan2(var14.z, var14.x)) - 90.0);
               float var4 = (float)(-Math.toDegrees(Math.asin(Mth.clamp(var14.y / var14.length(), -1.0, 1.0))));
               float var5 = Mth.wrapDegrees(var3 - var1.getYRot());
               float var6 = 90.0F + (ThreadLocalRandom.current().nextFloat() * 24.0F - 12.0F);
               float var7 = Mth.clamp(this.smoothRotate(var1, var5, true) - var1.getYRot(), -var6, var6);
               float var8 = Mth.clamp(this.smoothRotate(var1, var4 - var1.getXRot(), false) - var1.getXRot(), -var6, var6);
               var1.setYRot(var1.getYRot() + var7);
               var1.setXRot(var1.getXRot() + var8);
               var1.setYHeadRot(var1.getYRot());
               if (!(var1 instanceof FakeplayerCommand.FakePlayer var9 && var9.isCrystalAura())) {
                  var1.setSwimming(true);
               }
            }
         }
      }
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         ((LiteralArgumentBuilder)literal("add").executes(var1x -> this.addFakePlayer(null, FakeplayerCommand.FakeMode.NORMAL)))
            .then(
               arg("name", StringArgumentType.word())
                  .executes(var1x -> this.addFakePlayer(StringArgumentType.getString(var1x, "name"), FakeplayerCommand.FakeMode.NORMAL))
            )
      );
      var1.then(literal("crystalaura").executes(var1x -> this.addFakePlayer("CrystalAura", FakeplayerCommand.FakeMode.CRYSTAL_AURA)));
      var1.then(literal("elytratarget").executes(var1x -> this.addFakePlayer("ElytraTarget", FakeplayerCommand.FakeMode.ELYTRA_TARGET)));
      var1.then(literal("clear").executes(var1x -> this.clearFakePlayers()));
      var1.then(
         literal("remove")
            .then(
               arg("name", RecoveredAnClass.create(this.fakePlayers))
                  .executes(var1x -> this.removeFakePlayer((String)var1x.getArgument("name", String.class), false))
            )
      );
      var1.then(literal("list").executes(var1x -> this.listFakePlayers()));
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text("fakeplayer add [name] | crystalaura | elytratarget | remove <name> | clear | list"));
         return 1;
      });
   }

   private Vec3 resolveSpawnPos(FakeplayerCommand.FakeMode var1) {
      if (var1 == FakeplayerCommand.FakeMode.ELYTRA_TARGET && mc.player != null) {
         return new Vec3(mc.player.getX(), 90.0, mc.player.getZ());
      } else if (var1 == FakeplayerCommand.FakeMode.CRYSTAL_AURA && mc.player != null) {
         float var2 = mc.player.getYRot();
         double var3 = Math.toRadians(var2);
         double var5 = 2.5;
         return new Vec3(mc.player.getX() - Math.sin(var3) * var5, mc.player.getY(), mc.player.getZ() + Math.cos(var3) * var5);
      } else {
         return mc.player.position();
      }
   }

   public void onCrystalExploded(Vec3 var1) {
      if (!this.fakePlayers.isEmpty() && var1 != null) {
         if (!mc.isSameThread()) {
            Vec3 var2 = var1;
            mc.execute(() -> this.applyCrystalExplosion(var2));
         } else {
            this.applyCrystalExplosion(var1);
         }
      }
   }

   private void onTick(ClientTickEvent var1) {
      if (mc.player != null && mc.level != null) {
         this.fakePlayers.removeIf(Entity::isRemoved);

         for (Player var3 : this.fakePlayers) {
            if (var3.level() != mc.level) {
               mc.level.removeEntity(var3.getId(), RemovalReason.KILLED);
            } else {
               this.updateFakePlayer(var3);
            }
         }
      } else if (!this.fakePlayers.isEmpty()) {
         this.fakePlayers.clear();
      }
   }

   private void equipArmor(Player var1) {
      if (mc.level != null) {
         Reference var2 = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
         ItemStack var3 = new ItemStack(Items.NETHERITE_HELMET);
         ItemStack var4 = new ItemStack(Items.NETHERITE_CHESTPLATE);
         ItemStack var5 = new ItemStack(Items.NETHERITE_LEGGINGS);
         ItemStack var6 = new ItemStack(Items.NETHERITE_BOOTS);
         var3.enchant(var2, 1);
         var4.enchant(var2, 1);
         var5.enchant(var2, 1);
         var6.enchant(var2, 1);
         var1.setItemSlot(EquipmentSlot.HEAD, var3);
         var1.setItemSlot(EquipmentSlot.CHEST, var4);
         var1.setItemSlot(EquipmentSlot.LEGS, var5);
         var1.setItemSlot(EquipmentSlot.FEET, var6);
         ItemStack var7 = new ItemStack(Items.TOTEM_OF_UNDYING);
         var7.enchant(var2, 1);
         var1.setItemSlot(EquipmentSlot.OFFHAND, var7);
      }
   }

   private float smoothRotate(Player var1, float var2, boolean var3) {
      float var4 = var3 ? var1.getYRot() : var1.getXRot();
      float var5 = 0.8F + ThreadLocalRandom.current().nextFloat() * 0.2F;
      return Mth.lerp(var5, var4, var4 + var2);
   }

   private FakeplayerCommand() {
      super("fakeplayer");
      SkycoreClient.events().subscribe(ClientTickEvent.class, this::onTick);
   }

   private int clearFakePlayers() {
      if (mc.level == null) {
         return 0;
      }

      int var1 = this.fakePlayers.size();

      for (Player var3 : this.fakePlayers) {
         mc.level.removeEntity(var3.getId(), RemovalReason.KILLED);
      }

      this.fakePlayers.clear();
      CommandMessages.displayInfo(RecoveredUuClass.format("Fake players removed: %s", var1));
      return 1;
   }

   private void applyCrystalExplosion(Vec3 var1) {
      if (!this.fakePlayers.isEmpty() && mc.level != null) {
         long var2 = mc.level.getGameTime();
         if (var2 != this.lastCrystalBoomTick || this.lastCrystalBoomPos == null || !(this.lastCrystalBoomPos.distanceToSqr(var1) < 0.25)) {
            this.lastCrystalBoomTick = var2;
            this.lastCrystalBoomPos = var1;

            for (Player var5 : this.fakePlayers) {
               if (var5 instanceof FakeplayerCommand.FakePlayer var6 && !var6.isRemoved()) {
                  var6.damageFromCrystal(var1);
               }
            }
         }
      }
   }

   private String format(double var1) {
      return String.format(Locale.ROOT, "%.1f", var1);
   }

   public static boolean isFake(Entity var0) {
      return var0 instanceof FakeplayerCommand.FakePlayer;
   }

   public enum FakeMode {
      ELYTRA_TARGET,
      CRYSTAL_AURA,
      NORMAL;

      FakeMode() {
      }
   }

   public static final class FakePlayer extends RemotePlayer {
      private int crystalHurtCooldown;
      private float flightPitch = -10.0F;
      private final FakeplayerCommand.FakeMode mode;
      private float flightYaw;
      private Vec3 flightOrigin;
      private FireworkRocketEntity flightRocket;
      private int nextFlightTurn;
      private int flightTicks;

      public boolean isElytraTarget() {
         return this.mode == FakeplayerCommand.FakeMode.ELYTRA_TARGET;
      }

      public FakePlayer(ClientLevel var1, GameProfile var2) {
         this(var1, var2, FakeplayerCommand.FakeMode.NORMAL);
      }

      private boolean useTotem() {
         this.setHealth(5.0F);
         this.removeAllEffects();
         this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 4));
         this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
         this.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
         this.handleEntityEvent((byte)35);
         if (FakeplayerCommand.mc.player != null) {
            FakeplayerCommand.mc.player.playSound(SoundEvents.TOTEM_USE, 0.5F, this.getVoicePitch());
         }

         for (int var1 = 0; var1 < 30; var1++) {
            this.level()
               .addParticle(
                  ParticleTypes.TOTEM_OF_UNDYING,
                  this.getX(),
                  this.getY(0.5),
                  this.getZ(),
                  (this.getRandom().nextDouble() - 0.5) * 0.5,
                  this.getRandom().nextDouble() * 0.5,
                  (this.getRandom().nextDouble() - 0.5) * 0.5
               );
         }

         if (this.isCrystalAura()) {
            this.setOnGround(false);
            this.setNoGravity(false);
            this.setDeltaMovement(this.getDeltaMovement().x * 0.5, Math.min(this.getDeltaMovement().y, -0.45), this.getDeltaMovement().z * 0.5);
         }

         return true;
      }

      public ItemStack getItemInHand(InteractionHand var1) {
         return var1 == InteractionHand.OFF_HAND ? new ItemStack(Items.TOTEM_OF_UNDYING) : super.getItemInHand(var1);
      }

      public boolean hurtClient(DamageSource var1) {
         float var2 = this.calculateMeleeDamage(var1);
         if (var2 <= 0.0F) {
            return false;
         }

         this.applyLocalDamage(var2, var1, true);
         return true;
      }

      public boolean isCrystalAura() {
         return this.mode == FakeplayerCommand.FakeMode.CRYSTAL_AURA;
      }

      public void tick() {
         if (this.crystalHurtCooldown > 0) {
            this.crystalHurtCooldown--;
         }

         if (this.isElytraTarget()) {
            this.tickElytraFlight();
         } else if (this.isCrystalAura()) {
            this.tickCrystalFallPhysics();
         } else {
            super.tick();
            this.baseTick();
            this.aiStep();
         }
      }

      private void tickCrystalFallPhysics() {
         this.baseTick();
         this.setNoGravity(false);
         this.noPhysics = false;
         this.setSwimming(false);
         this.setSprinting(false);
         boolean var1 = this.hasGroundSupport();
         this.setOnGround(var1);
         Vec3 var2 = this.getDeltaMovement();
         if (!var1) {
            var2 = var2.add(0.0, -0.08, 0.0);
            if (var2.y < -3.92) {
               var2 = new Vec3(var2.x, -3.92, var2.z);
            }
         } else if (var2.y < 0.0) {
            var2 = new Vec3(var2.x, 0.0, var2.z);
         }

         float var3 = var1 ? 0.6F : 0.91F;
         var2 = new Vec3(var2.x * var3, var2.y * 0.98, var2.z * var3);
         if (Math.abs(var2.x) < 0.003) {
            var2 = new Vec3(0.0, var2.y, var2.z);
         }

         if (Math.abs(var2.z) < 0.003) {
            var2 = new Vec3(var2.x, var2.y, 0.0);
         }

         this.setDeltaMovement(var2);
         this.move(MoverType.SELF, this.getDeltaMovement());
         if (this.verticalCollision && this.getDeltaMovement().y < 0.0 && this.hasGroundSupport()) {
            this.setOnGround(true);
            Vec3 var4 = this.getDeltaMovement();
            this.setDeltaMovement(var4.x, 0.0, var4.z);
         } else if (!this.hasGroundSupport()) {
            this.setOnGround(false);
            if (this.getDeltaMovement().y > -0.1) {
               this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.12, 0.0));
            }
         }

         this.fallDistance = this.onGround() ? 0.0 : this.fallDistance + Math.max(0.0, -this.getDeltaMovement().y);
      }

      private void applyCrystalKnockback(Vec3 var1, float var2) {
         float var3 = 12.0F;
         double var4 = Math.sqrt(this.distanceToSqr(var1)) / var3;
         if (!(var4 > 1.0)) {
            float var6 = this.getExplosionExposure(var1);
            if (!(var6 <= 0.0F) || this.isCrystalAura()) {
               if (this.isCrystalAura() && var6 <= 0.0F) {
                  var6 = 0.65F;
               }

               double var7 = (1.0 - var4) * var6 * var2;
               Vec3 var9 = this.getBoundingBox().getCenter().subtract(var1);
               double var10 = var9.length();
               if (this.isCrystalAura()) {
                  double var12;
                  double var14;
                  if (var10 < 1.0E-4) {
                     var12 = (this.getRandom().nextDouble() - 0.5) * 0.35;
                     var14 = (this.getRandom().nextDouble() - 0.5) * 0.35;
                  } else {
                     var12 = var9.x / var10 * var7 * 0.85;
                     var14 = var9.z / var10 * var7 * 0.85;
                  }

                  double var16 = -0.35 - var7 * 0.55;
                  if (var1.y < this.getY() + 0.2) {
                     var16 = -0.55 - var7 * 0.75;
                  }

                  this.setDeltaMovement(var12, var16, var14);
               } else if (var10 < 1.0E-4) {
                  this.setDeltaMovement(
                     this.getDeltaMovement().add((this.getRandom().nextDouble() - 0.5) * 0.15, 0.4 * var7, (this.getRandom().nextDouble() - 0.5) * 0.15)
                  );
               } else {
                  Vec3 var21 = var9.multiply(1.0 / var10, 1.0 / var10, 1.0 / var10);
                  this.setDeltaMovement(this.getDeltaMovement().add(var21.x * var7, var21.y * var7, var21.z * var7));
               }

               this.hurtMarked = true;
               this.setOnGround(false);
               this.setNoGravity(false);
               this.noPhysics = false;
            }
         }
      }

      private void applyLocalDamage(float var1, DamageSource var2, boolean var3) {
         float var4 = this.getHealth();
         float var5 = var4 - var1;
         this.hurtDuration = 10;
         this.hurtTime = 10;
         this.invulnerableTime = 20;
         this.walkAnimation.setSpeed(1.5F);
         this.handleDamageEvent(var2);
         if (this.isCrystalAura()) {
            if (var5 <= 1.0F) {
               this.setHealth(20.0F);
               this.removeAllEffects();
               this.handleEntityEvent((byte)35);
               if (FakeplayerCommand.mc.player != null) {
                  FakeplayerCommand.mc.player.playSound(SoundEvents.TOTEM_USE, 0.35F, this.getVoicePitch());
               }
            } else {
               this.setHealth(var5);
            }
         } else if (var5 <= 0.0F) {
            if (!this.useTotem()) {
               this.setHealth(0.0F);
               this.remove(RemovalReason.KILLED);
            }
         } else {
            this.setHealth(var5);
         }

         if (var3 && FakeplayerCommand.mc.player != null) {
            float var6 = FakeplayerCommand.mc.player.getAttackStrengthScale(0.5F);
            int var7 = var6 > 0.9F ? 1 : 0;
            int var8 = var7 != 0
                  && FakeplayerCommand.mc.player.fallDistance > 0.0
                  && !FakeplayerCommand.mc.player.onGround()
                  && !FakeplayerCommand.mc.player.onClimbable()
                  && !FakeplayerCommand.mc.player.isInWater()
                  && !FakeplayerCommand.mc.player.isPassenger()
                  && !FakeplayerCommand.mc.player.isSprinting()
               ? 1
               : 0;
            byte var9 = 0;
            if (var7 != 0 && var8 == 0 && FakeplayerCommand.mc.player.onGround()) {
               double var10 = FakeplayerCommand.mc.player.getDeltaMovement().horizontalDistanceSqr();
               double var12 = FakeplayerCommand.mc.player.getSpeed() * 2.5;
               if (var10 < Mth.square(var12) && FakeplayerCommand.mc.player.getItemInHand(InteractionHand.MAIN_HAND).is(ItemTags.SWORDS)) {
                  var9 = 1;
               }
            }

            if (var8 != 0) {
               FakeplayerCommand.mc.player.playSound(SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundVolume(), this.getVoicePitch());
            } else if (var9 != 0) {
               FakeplayerCommand.mc.player.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundVolume(), this.getVoicePitch());
            } else if (var7 != 0) {
               FakeplayerCommand.mc.player.playSound(SoundEvents.PLAYER_ATTACK_STRONG, this.getSoundVolume(), this.getVoicePitch());
            } else {
               FakeplayerCommand.mc.player.playSound(SoundEvents.PLAYER_ATTACK_WEAK, this.getSoundVolume(), this.getVoicePitch());
            }
         }
      }

      private void tickElytraFlight() {
         super.tick();
         this.flightTicks++;
         this.setNoGravity(true);
         this.noPhysics = false;
         this.setOnGround(false);
         this.setSwimming(false);
         this.startFallFlying();
         this.setPose(Pose.FALL_FLYING);
         this.fallDistance = 0.0;
         Vec3 var1 = this.flightOrigin.subtract(this.position());
         if (this.flightTicks >= this.nextFlightTurn) {
            this.flightYaw = this.getYRot() + this.getRandom().nextFloat() * 140.0F - 70.0F;
            this.flightPitch = this.getRandom().nextFloat() * 30.0F - 20.0F;
            this.nextFlightTurn = this.flightTicks + 50 + this.getRandom().nextInt(60);
         }

         if (var1.horizontalDistanceSqr() > 2025.0 || this.horizontalCollision) {
            this.flightYaw = (float)(Math.toDegrees(Math.atan2(var1.z, var1.x)) - 90.0);
         }

         float var2 = Mth.clamp(this.flightPitch - (float)var1.y * 2.0F, -30.0F, 20.0F);
         this.setYRot(this.getYRot() + Mth.clamp(Mth.wrapDegrees(this.flightYaw - this.getYRot()) * 0.08F, -2.5F, 2.5F));
         this.setXRot(this.getXRot() + Mth.clamp((var2 - this.getXRot()) * 0.08F, -1.0F, 1.0F));
         this.setYHeadRot(this.getYRot());
         this.yBodyRot = this.getYRot();
         double var3 = this.flightTicks >= 300 && this.flightTicks % 300 < 30 ? 1.25 : 0.65;
         Vec3 var5 = this.getLookAngle().scale(var3);
         Vec3 var6 = this.getDeltaMovement().scale(0.9).add(var5.scale(0.1));
         this.setDeltaMovement(var6);
         this.move(MoverType.SELF, var6);
         if (this.flightTicks % 300 == 0) {
            this.swing(InteractionHand.MAIN_HAND);

            class Anonymous1 extends FireworkRocketEntity {
               public Anonymous1(Level nullx, final ItemStack nullxx, LivingEntity nullxxx) {
                  super(nullx, nullxx, nullxxx);
               }

               public void tick() {
                  super.tick();
                  if (this.tickCount >= 30 || FakePlayer.this.isRemoved()) {
                     this.discard();
                  }
               }
            }

            this.flightRocket = new Anonymous1(this.level(), this.getMainHandItem(), this);
            this.flightRocket.setId(FakeplayerCommand.NEXT_ENTITY_ID.getAndIncrement());
            ((ClientLevel)this.level()).addEntity(this.flightRocket);
         }
      }

      public void remove(RemovalReason var1) {
         if (this.flightRocket != null) {
            this.flightRocket.discard();
            this.flightRocket = null;
         }

         super.remove(var1);
      }

      public void damageFromCrystal(Vec3 var1) {
         if (this.crystalHurtCooldown <= 0) {
            float var2 = this.calculateCrystalDamage(var1);
            if (var2 <= 0.0F) {
               if (this.isCrystalAura()) {
                  this.applyCrystalKnockback(var1, 0.45F);
               }
            } else {
               this.crystalHurtCooldown = 8;
               this.applyCrystalKnockback(var1, this.isCrystalAura() ? 1.15F : 1.0F);
               this.applyLocalDamage(var2, this.damageSources().explosion(null, null), false);
            }
         }
      }

      private float getExplosionExposure(Vec3 var1) {
         AABB var2 = this.getBoundingBox();
         double var3 = 1.0 / (var2.getXsize() * 2.0 + 1.0);
         double var5 = 1.0 / (var2.getYsize() * 2.0 + 1.0);
         double var7 = 1.0 / (var2.getZsize() * 2.0 + 1.0);
         if (!(var3 <= 0.0) && !(var5 <= 0.0) && !(var7 <= 0.0)) {
            double var9 = (1.0 - Math.floor(1.0 / var3) * var3) / 2.0;
            double var11 = (1.0 - Math.floor(1.0 / var7) * var7) / 2.0;
            int var13 = 0;
            int var14 = 0;

            for (double var15 = 0.0; var15 <= 1.0; var15 += var3) {
               for (double var17 = 0.0; var17 <= 1.0; var17 += var5) {
                  for (double var19 = 0.0; var19 <= 1.0; var19 += var7) {
                     Vec3 var21 = new Vec3(
                        Mth.lerp(var15, var2.minX, var2.maxX) + var9, Mth.lerp(var17, var2.minY, var2.maxY), Mth.lerp(var19, var2.minZ, var2.maxZ) + var11
                     );
                     BlockHitResult var22 = this.level().clip(new ClipContext(var21, var1, Block.COLLIDER, Fluid.NONE, this));
                     if (var22.getType() == Type.MISS) {
                        var13++;
                     }

                     var14++;
                  }
               }
            }

            return var14 == 0 ? 0.0F : (float)var13 / var14;
         } else {
            return 0.0F;
         }
      }

      private float calculateCrystalDamage(Vec3 var1) {
         float var2 = 12.0F;
         double var3 = Math.sqrt(this.distanceToSqr(var1)) / var2;
         if (var3 > 1.0) {
            return 0.0F;
         }

         float var5 = this.getExplosionExposure(var1);
         if (var5 <= 0.0F) {
            return 0.0F;
         }

         double var6 = (1.0 - var3) * var5;
         float var8 = (float)((var6 * var6 + var6) / 2.0 * 7.0 * var2 + 1.0);
         float var9 = this.getArmorValue();
         float var10 = (float)this.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
         float var11 = 2.0F + var10 / 4.0F;
         float var12 = Mth.clamp(var9 - var8 / var11, var9 * 0.2F, 20.0F);
         return var8 * (1.0F - var12 / 25.0F);
      }

      public FakePlayer(ClientLevel var1, GameProfile var2, FakeplayerCommand.FakeMode var3) {
         super(var1, var2);
         this.mode = var3;
         if (var3 == FakeplayerCommand.FakeMode.CRYSTAL_AURA) {
            this.setNoGravity(false);
            this.noPhysics = false;
         }
      }

      private boolean hasGroundSupport() {
         AABB var1 = this.getBoundingBox();
         AABB var2 = new AABB(var1.minX + 0.05, var1.minY - 0.08, var1.minZ + 0.05, var1.maxX - 0.05, var1.minY + 0.01, var1.maxZ - 0.05);
         int var3 = Mth.floor(var2.minX);
         int var4 = Mth.floor(var2.maxX);
         int var5 = Mth.floor(var2.minY);
         int var6 = Mth.floor(var2.maxY);
         int var7 = Mth.floor(var2.minZ);
         int var8 = Mth.floor(var2.maxZ);
         MutableBlockPos var9 = new MutableBlockPos();

         for (int var10 = var3; var10 <= var4; var10++) {
            for (int var11 = var5; var11 <= var6; var11++) {
               for (int var12 = var7; var12 <= var8; var12++) {
                  var9.set(var10, var11, var12);
                  BlockState var13 = this.level().getBlockState(var9);
                  if (!var13.isAir() && !var13.canBeReplaced() && !var13.getCollisionShape(this.level(), var9).isEmpty()) {
                     return true;
                  }
               }
            }
         }

         return false;
      }

      private float calculateMeleeDamage(DamageSource var1) {
         if (var1.getEntity() instanceof Player var3) {
            float var4 = (float)var3.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float var5 = var3.getAttackStrengthScale(0.5F);
            var4 *= 0.2F + var5 * var5 * 0.8F;
            if (var3.getMainHandItem().is(ItemTags.SWORDS)) {
               var4 += 6.0F;
            }

            return Math.max(1.0F, var4);
         } else {
            return 2.0F;
         }
      }
   }
}
