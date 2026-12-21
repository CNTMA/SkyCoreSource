package ru.skycore.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.combat.AntiTotemModule;
import ru.skycore.module.combat.AutoTotemModule;
import ru.skycore.module.render.ImpulseModule;
import ru.skycore.module.render.KillEffectModule;
import ru.skycore.module.render.ParticlesModule;
import ru.skycore.module.render.ThunderShatterModule;
import ru.skycore.recovered.RecoveredRlClass;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_as {
   public ClientPacketListenerMixin_as() {
   }

   @Inject(method = "handleDamageEvent", at = @At("HEAD"))
   private void skycore$captureIncomingDamage(ClientboundDamageEventPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         KillEffectModule.INSTANCE.damage(var1);
         ImpulseModule.INSTANCE.damage(var1);
      }
   }

   @Inject(method = "handleEntityEvent", at = @At("HEAD"))
   private void skycore$handleEntityEvent(ClientboundEntityEventPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(var1xx -> var1xx.onEntityEvent(var1));
         ThunderShatterModule.INSTANCE.onEntityEvent(var1);
         KillEffectModule.INSTANCE.death(var1);
         ImpulseModule.INSTANCE.entityEvent(var1);
         SkycoreClient.modules().get(AntiTotemModule.class).ifPresent(var1xx -> var1xx.onEntityEvent(var1));
         ParticlesModule.INSTANCE.onEntityEvent(var1);
      }
   }

   @Inject(method = "handleAddEntity", at = @At("TAIL"))
   private void skycore$extraTotemOnCrystalSpawn(ClientboundAddEntityPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()
         && Minecraft.getInstance().level != null
         && Minecraft.getInstance().level.getEntity(var1.getId()) instanceof EndCrystal) {
         SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(var1xx -> var1xx.onCrystalSpawn(var1.getX(), var1.getY(), var1.getZ()));
      }
   }

   @Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
   private void skycore$extraTotemOnSlotUpdate(ClientboundContainerSetSlotPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(AutoTotemModule::onInventoryUpdated);
      }
   }

   @Inject(method = "handleContainerContent", at = @At("TAIL"))
   private void skycore$extraTotemOnContentUpdate(ClientboundContainerSetContentPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(AutoTotemModule::onInventoryUpdated);
      }
   }

   @Inject(method = "handleSetPlayerInventory", at = @At("TAIL"))
   private void skycore$extraTotemOnInventoryUpdate(ClientboundSetPlayerInventoryPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         SkycoreClient.modules().get(AutoTotemModule.class).ifPresent(AutoTotemModule::onInventoryUpdated);
      }
   }

   @Inject(method = "handleBlockEntityData", at = @At("HEAD"))
   private void skycore$normalizeSkullProfileOnUpdatePacket(ClientboundBlockEntityDataPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         RecoveredRlClass.normalize(var1.getTag());
      }
   }

   @Inject(method = "handleContainerContent", at = @At("HEAD"))
   private void skycore$fixSkullItemsOnContent(ClientboundContainerSetContentPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         for (ItemStack var4 : var1.items()) {
            RecoveredRlClass.fixItemStack(var4);
         }

         RecoveredRlClass.fixItemStack(var1.carriedItem());
      }
   }

   @Inject(method = "handleContainerSetSlot", at = @At("HEAD"))
   private void skycore$fixSkullItemOnSlot(ClientboundContainerSetSlotPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         RecoveredRlClass.fixItemStack(var1.getItem());
      }
   }

   @Inject(method = "handleSetCursorItem", at = @At("HEAD"))
   private void skycore$fixSkullItemOnCursor(ClientboundSetCursorItemPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         RecoveredRlClass.fixItemStack(var1.contents());
      }
   }

   @Inject(method = "handleSetPlayerInventory", at = @At("HEAD"))
   private void skycore$fixSkullItemOnInventory(ClientboundSetPlayerInventoryPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         RecoveredRlClass.fixItemStack(var1.contents());
      }
   }

   @Inject(method = "handleSetEquipment", at = @At("HEAD"))
   private void skycore$fixSkullItemOnEquipment(ClientboundSetEquipmentPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         for (Pair var4 : var1.getSlots()) {
            RecoveredRlClass.fixItemStack((ItemStack)var4.getSecond());
         }
      }
   }

   @Inject(method = "handleSetEntityData", at = @At("HEAD"))
   private void skycore$fixSkullItemOnEntityData(ClientboundSetEntityDataPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         for (DataValue var4 : var1.packedItems()) {
            if (var4.serializer() == EntityDataSerializers.ITEM_STACK && var4.value() instanceof ItemStack var5) {
               RecoveredRlClass.fixItemStack(var5);
            }
         }
      }
   }
}
