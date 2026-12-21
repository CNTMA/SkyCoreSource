package ru.skycore.recovered;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class RecoveredRfClass {
   private RecoveredRfClass() {
   }

   public static void startFallFlying() {
      Minecraft var0 = Minecraft.getInstance();
      LocalPlayer var1 = var0.player;
      if (var1 != null && var1.connection != null) {
         var1.connection.send(new ServerboundPlayerCommandPacket(var1, Action.START_FALL_FLYING));
         var1.startFallFlying();
      }
   }

   public static ServerboundContainerClickPacket createClickSlotPacket(int var0, int var1, int var2, ContainerInput var3, Player var4) {
      if (var4 == null) {
         return null;
      }

      AbstractContainerMenu var5 = var4.containerMenu;
      if (var0 != var5.containerId) {
         return null;
      }

      NonNullList var6 = var5.slots;
      int var7 = var6.size();
      ArrayList<Object> var8 = Lists.newArrayListWithCapacity(var7);

      for (Object recoveredElement46 : var6) {
         Slot var10 = (Slot)recoveredElement46;
         var8.add(var10.getItem().copy());
      }

      var5.clicked(var1, var2, var3, var4);
      Int2ObjectOpenHashMap var16 = new Int2ObjectOpenHashMap();

      for (int var17 = 0; var17 < var7; var17++) {
         ItemStack var11 = (ItemStack)var8.get(var17);
         ItemStack var12 = ((Slot)var6.get(var17)).getItem();
         if (!ItemStack.matches(var11, var12)) {
            var16.put(var17, var12.copy());
         }
      }

      return new ServerboundContainerClickPacket(
         var0, var5.getStateId(), (short)var1, (byte)var2, var3, RecoveredRdClass.hashStacks(var16), RecoveredRdClass.hash(var5.getCarried().copy())
      );
   }
}
