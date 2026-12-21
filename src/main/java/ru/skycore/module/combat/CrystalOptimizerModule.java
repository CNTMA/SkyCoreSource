package ru.skycore.module.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBf;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSjClass;

public final class CrystalOptimizerModule extends Module implements RecoveredRaClass {
   private int attackedId;
   private int placementTick = -100;
   public static final CrystalOptimizerModule INSTANCE = new CrystalOptimizerModule();
   private BlockPos manualBase;

   public void onCrystalSpawnApplied(ClientboundAddEntityPacket var1) {
      if (this.isEnabled()
         && this.manualBase != null
         && mc.player != null
         && mc.level != null
         && !BlockerModule.INSTANCE.isBuilding()
         && var1.getType() == EntityTypes.END_CRYSTAL
         && mc.player.tickCount - this.placementTick <= 8
         && this.attackedId != var1.getId()) {
         Vec3 var2 = Vec3.atBottomCenterOf(this.manualBase.above());
         if (!(Math.abs(var1.getX() - var2.x) > 0.6)
            && !(Math.abs(var1.getY() - var2.y) > 0.6)
            && !(Math.abs(var1.getZ() - var2.z) > 0.6)
            && mc.level.getEntity(var1.getId()) instanceof EndCrystal var4) {
            double var5 = mc.player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
            if (!(mc.player.getEyePosition().distanceToSqr(var4.position()) > var5 * var5)) {
               this.attackedId = var1.getId();
               this.manualBase = null;
               RecoveredSjClass.sendFixedAttack(mc.player, var4);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.manualBase = null;
      this.placementTick = -100;
      this.attackedId = -1;
   }

   private CrystalOptimizerModule() {
      super("CrystalOptimizer", "Моментально взрывает вручную установленные кристаллы", Category.COMBAT);
      this.attackedId = -1;
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onSend);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> {
         if (mc.player != null && mc.player.tickCount - this.placementTick > 8) {
            this.manualBase = null;
         }
      });
   }

   private void onSend(PacketEventBf var1) {
      if (this.isEnabled()
         && mc.player != null
         && mc.level != null
         && !BlockerModule.INSTANCE.isBuilding()
         && var1.getPacket() instanceof ServerboundUseItemOnPacket var2) {
         boolean var8 = (var2.getHand() == InteractionHand.MAIN_HAND ? mc.player.getMainHandItem() : mc.player.getOffhandItem()).is(Items.END_CRYSTAL);
         if (var8) {
            BlockPos var4 = var2.getHitResult().getBlockPos();
            if (mc.level.getBlockState(var4).is(Blocks.OBSIDIAN) || mc.level.getBlockState(var4).is(Blocks.BEDROCK)) {
               this.manualBase = var4.immutable();
               this.placementTick = mc.player.tickCount;
               this.attackedId = -1;
            }
         }
      }
   }
}
