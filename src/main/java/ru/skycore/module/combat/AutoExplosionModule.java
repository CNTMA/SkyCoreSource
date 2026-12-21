package ru.skycore.module.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.BlockEvent;
import ru.skycore.event.CancellableEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSjClass;
import ru.skycore.recovered.RecoveredSlClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.setting.BooleanSetting;

public final class AutoExplosionModule extends Module implements RecoveredRaClass {
   private BlockPos pkmPlacePos;
   private Vec3 pendingCrystalPos;
   private final BooleanSetting fast;
   public static final AutoExplosionModule INSTANCE = new AutoExplosionModule();
   private int pendingCrystalId = -1;
   private boolean blocked;
   private AABB crystalArea;
   private boolean needSync;
   private final BooleanSetting test;
   private BlockPos targetPos;
   private int explodeTicks;
   private boolean pkmBlocked;
   private int pkmCrystalSlot = -1;
   private int targetSlot;
   private int pendingCrystalTicks;
   private int oldSlot;
   private final BooleanSetting noExplodeResources;

   private void rotateToObsidian(BlockPos var1) {
      this.applyRotationToPoint(this.getCrystalAimPoint(var1.above()));
   }

   private void onPlaceBlock(BlockEvent var1) {
      if (this.isEnabled() && mc.player != null && mc.level != null && !BlockerModule.INSTANCE.isBuilding() && var1.getBlock() == Blocks.OBSIDIAN) {
         if (mc.player.getCooldowns().isOnCooldown(Items.END_CRYSTAL.getDefaultInstance())) {
            return;
         }

         int var2 = RecoveredQxClass.findHotbarSlot(Items.END_CRYSTAL, -1);
         if (var2 == -1) {
            return;
         }

         this.targetPos = var1.getPos();
         this.targetSlot = var2;
         this.scheduleCrystalExplosion(var1.getPos());
         this.blocked = true;
      }
   }

   private AutoExplosionModule() {
      super("Auto Explosion", "Automatically detonates crystals within three blocks", Category.COMBAT);
      this.test = this.add(new BooleanSetting("Right-Click Explosion", true));
      this.fast = this.add(new BooleanSetting("Fast", true));
      this.noExplodeResources = this.add(new BooleanSetting("Protect Resources", false));
      SkycoreClient.events().subscribe(BlockEvent.class, this::onPlaceBlock);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onUpdate);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
      SkycoreClient.events().subscribe(CancellableEvent.class, this::onClick);
   }

   private void clearExplosionState() {
      this.crystalArea = null;
      this.pendingCrystalId = -1;
      this.pendingCrystalPos = null;
      this.pendingCrystalTicks = 0;
   }

   private void scheduleCrystalExplosion(BlockPos var1) {
      BlockPos var2 = var1.above();
      this.crystalArea = new AABB(var2).inflate(this.fast.get() ? 0.5 : 0.1);
      this.explodeTicks = this.fast.get() ? 7 : 5;
      this.pendingCrystalId = -1;
      this.pendingCrystalPos = new Vec3(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5);
      this.pendingCrystalTicks = this.fast.get() ? 8 : 6;
   }

   private void rotateToCrystal(Entity var1) {
      if (var1 != null && mc.player != null && !BlockerModule.INSTANCE.isBuilding() && !var1.getBoundingBox().contains(mc.player.getEyePosition())) {
         this.applyRotationToPoint(this.getCrystalAimPoint(var1.getBoundingBox()));
      }
   }

   private Vec3 getCrystalAimPoint(AABB var1) {
      Vec3 var2 = mc.player.getEyePosition();
      double var3 = (var1.minY + var1.maxY) * 0.5;
      double var5;
      if (var2.y < var1.minY) {
         var5 = var3 + (var1.maxY - var1.minY) * 0.15;
      } else if (var2.y > var1.maxY) {
         var5 = var3;
      } else {
         var5 = Mth.clamp(var2.y, var1.minY + 0.2, var1.maxY - 0.2);
      }

      return new Vec3((var1.minX + var1.maxX) * 0.5, var5, (var1.minZ + var1.maxZ) * 0.5);
   }

   private void handlePkmPlace() {
      if (this.test.get() && this.pkmPlacePos != null) {
         if (mc.level.getBlockState(this.pkmPlacePos).getBlock() != Blocks.OBSIDIAN || !mc.level.getBlockState(this.pkmPlacePos.above()).isAir()) {
            this.pkmPlacePos = null;
            this.pkmCrystalSlot = -1;
            this.pkmBlocked = false;
         } else if (this.pkmBlocked) {
            this.pkmBlocked = false;
         } else if (this.pkmCrystalSlot == -1) {
            this.pkmPlacePos = null;
         } else {
            this.placeCrystalOnObsidian(this.pkmPlacePos, this.pkmCrystalSlot, InteractionHand.MAIN_HAND);
            this.needSync = true;
            this.pkmPlacePos = null;
            this.pkmCrystalSlot = -1;
         }
      }
   }

   private void cancelForBlocker() {
      this.clearExplosionState();
      this.targetPos = null;
      this.blocked = false;
      this.explodeTicks = 0;
      this.pkmPlacePos = null;
      this.pkmCrystalSlot = -1;
      this.pkmBlocked = false;
      if (this.needSync) {
         if (mc.player.getMainHandItem().is(Items.END_CRYSTAL) && !RecoveredEaClass.select(this.oldSlot)) {
            RecoveredEaClass.restoreLater(this.oldSlot, mc.player.getInventory().getSelectedSlot());
         }

         this.needSync = false;
      }

      RecoveredTeClass.INSTANCE.stopRotationIfPriority(6);
   }

   private void onPacket(PacketEventBe var1) {
      if (this.isEnabled()
         && !BlockerModule.INSTANCE.isBuilding()
         && var1.getPacket() instanceof ClientboundAddEntityPacket var2
         && var2.getType() == EntityTypes.END_CRYSTAL) {
         double var14 = var2.getX();
         double var5 = var2.getY();
         double var7 = var2.getZ();
         if (this.crystalArea != null && this.crystalArea.inflate(0.5).contains(var14, var5, var7) && this.pendingCrystalId == -1) {
            this.pendingCrystalId = var2.getId();
            this.pendingCrystalPos = new Vec3(var14, var5, var7);
            this.pendingCrystalTicks = this.fast.get() ? 8 : 6;
            if (this.fast.get() && mc.level != null) {
               this.tryAttackPendingCrystal();
               if (mc.level.getEntity(var2.getId()) instanceof EndCrystal var10 && !this.shouldNotExplodeBecauseOfResources(var10)) {
                  this.rotateToCrystal(var10);
                  this.attackCrystal(var10);
                  this.clearExplosionState();
                  return;
               }
            }

            this.explodeTicks = this.fast.get() ? 7 : 3;
            this.attackCrystalInArea();
         }
      }
   }

   private boolean shouldNotExplodeBecauseOfResources(Entity var1) {
      if (!this.noExplodeResources.get()) {
         return false;
      }

      if (mc.level == null) {
         return false;
      }

      for (ItemEntity var3 : mc.level.getEntitiesOfClass(ItemEntity.class, var1.getBoundingBox().inflate(6.0), var0 -> true)) {
         Item var4 = var3.getItem().getItem();
         if (var4 == Items.TOTEM_OF_UNDYING
            || var4 == Items.END_CRYSTAL
            || var4 == Items.ENCHANTED_GOLDEN_APPLE
            || var4 == Items.NETHERITE_HELMET
            || var4 == Items.NETHERITE_CHESTPLATE
            || var4 == Items.NETHERITE_LEGGINGS
            || var4 == Items.NETHERITE_BOOTS
            || var4 == Items.NETHERITE_SWORD
            || var4 == Items.DIAMOND_SWORD
            || var4 == Items.ELYTRA
            || var4 == Items.TRIDENT) {
            return true;
         }
      }

      return false;
   }

   private void handleObsidianPlace() {
      if (this.needSync) {
         this.needSync = false;
         RecoveredQxClass.switchToHotbarSlot(this.oldSlot);
      } else if (this.targetPos != null) {
         if (mc.level.getBlockState(this.targetPos).isAir()) {
            this.targetPos = null;
         } else if (this.blocked) {
            this.blocked = false;
         } else {
            this.placeCrystalOnObsidian(this.targetPos, this.targetSlot, InteractionHand.MAIN_HAND);
            this.needSync = true;
            this.targetPos = null;
         }
      }
   }

   private boolean isHoldingCrystal() {
      return mc.player.getMainHandItem().is(Items.END_CRYSTAL) || mc.player.getOffhandItem().is(Items.END_CRYSTAL);
   }

   private void onUpdate(PlayerEventBj var1) {
      if (this.isEnabled() && mc.player != null && mc.level != null && mc.gameMode != null) {
         if (BlockerModule.INSTANCE.isBuilding()) {
            this.cancelForBlocker();
         } else {
            this.handlePkmPlace();
            this.handleObsidianPlace();
            if (this.explodeTicks > 0) {
               this.explodeTicks--;
            }

            this.tryAttackPendingCrystal();
            if (this.crystalArea != null) {
               this.attackCrystalInArea();
            }
         }
      }
   }

   private void placeCrystalOnObsidian(BlockPos var1, int var2, InteractionHand var3) {
      if (!BlockerModule.INSTANCE.isBuilding()) {
         Vec3 var4 = mc.player.getEyePosition();
         Vec3 var5 = RecoveredSlClass.getClosestVec(var4, new AABB(var1));
         this.rotateToObsidian(var1);
         this.oldSlot = mc.player.getInventory().getSelectedSlot();
         RecoveredQxClass.switchToHotbarSlot(var2);
         Vec3 var6 = var5.subtract(var4).scale(-1.0);
         mc.gameMode.useItemOn(mc.player, var3, new BlockHitResult(var5, Direction.getApproximateNearest(var6.x, var6.y, var6.z), var1, false));
         mc.player.swing(var3);
         this.scheduleCrystalExplosion(var1);
      }
   }

   private void onClick(CancellableEvent var1) {
      if (this.isEnabled() && mc.player != null && mc.level != null && !BlockerModule.INSTANCE.isBuilding() && mc.hitResult instanceof BlockHitResult var2) {
         BlockPos var8 = var2.getBlockPos();
         if (mc.level.getBlockState(var8).getBlock() == Blocks.OBSIDIAN && mc.level.getBlockState(var8.above()).getBlock() == Blocks.AIR) {
            if (this.isHoldingCrystal()) {
               this.rotateToObsidian(var8);
               this.scheduleCrystalExplosion(var8);
            } else if (this.test.get()) {
               int var4 = RecoveredQxClass.findHotbarSlot(Items.END_CRYSTAL, -1);
               if (var4 != -1
                  && (!(mc.player.getMainHandItem().getItem() instanceof BlockItem) || mc.player.getMainHandItem().getItem() == Items.PLAYER_HEAD)
                  && (!(mc.player.getOffhandItem().getItem() instanceof BlockItem) || mc.player.getOffhandItem().getItem() == Items.PLAYER_HEAD)) {
                  this.pkmPlacePos = var8;
                  this.pkmCrystalSlot = var4;
                  this.pkmBlocked = true;
                  this.scheduleCrystalExplosion(var8);
                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   private void applyRotationToPoint(Vec3 var1) {
      if (mc.player != null) {
         Vec3 var2 = mc.player.getEyePosition();
         Vec3 var3 = var1.subtract(var2);
         float var4 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var3.z, var3.x)) - 90.0);
         float var5 = (float)(-Math.toDegrees(Math.atan2(var3.y, Math.hypot(var3.x, var3.z))));
         RecoveredTeClass.update(new RecoveredTdClass(var4, var5), 180.0F, 180.0F, 1, 6);
      }
   }

   private void attackCrystal(Entity var1) {
      if (var1 != null && mc.player != null && !BlockerModule.INSTANCE.isBuilding()) {
         RecoveredSjClass.sendFixedAttack(mc.player, var1);
         if (var1 instanceof EndCrystal) {
            var1.discard();
         }
      }
   }

   private Vec3 getCrystalAimPoint(BlockPos var1) {
      return this.getCrystalAimPoint(new AABB(var1).expandTowards(0.0, 1.0, 0.0));
   }

   @Override
   public void onDisable() {
      this.clearExplosionState();
      this.targetPos = null;
      this.pkmPlacePos = null;
      this.pkmCrystalSlot = -1;
      this.pkmBlocked = false;
      super.onDisable();
   }

   private void tryAttackPendingCrystal() {
      if (this.pendingCrystalTicks > 0 && mc.level != null) {
         this.pendingCrystalTicks--;
         if ((this.pendingCrystalId == -1 ? null : mc.level.getEntity(this.pendingCrystalId)) instanceof EndCrystal var2
            && !this.shouldNotExplodeBecauseOfResources(var2)) {
            this.rotateToCrystal(var2);
            this.attackCrystal(var2);
            this.clearExplosionState();
         } else if (this.pendingCrystalTicks <= 0) {
            this.clearExplosionState();
         }
      }
   }

   private void attackCrystalInArea() {
      if (this.crystalArea != null
         && mc.player != null
         && mc.level != null
         && (this.pendingCrystalId == -1 ? null : mc.level.getEntity(this.pendingCrystalId)) instanceof EndCrystal var2
         && this.crystalArea.inflate(0.5).contains(var2.position())) {
         if (this.shouldNotExplodeBecauseOfResources(var2)) {
            this.clearExplosionState();
            return;
         }

         this.rotateToCrystal(var2);
         this.attackCrystal(var2);
         this.clearExplosionState();
      }
   }

   public boolean isSilentLooking() {
      return this.isEnabled() && !BlockerModule.INSTANCE.isBuilding() && RecoveredTeClass.INSTANCE.isRotating();
   }

   public void onCrystalSpawnApplied(ClientboundAddEntityPacket var1) {
      if (this.isEnabled()
         && !BlockerModule.INSTANCE.isBuilding()
         && var1 != null
         && var1.getType() == EntityTypes.END_CRYSTAL
         && var1.getId() == this.pendingCrystalId
         && mc.level != null) {
         this.attackCrystalInArea();
      }
   }
}
