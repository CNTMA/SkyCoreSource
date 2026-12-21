package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

public final class RecoveredDrClass {
   private RecoveredDrClass() {
   }

   private static float miningEfficiency(ItemStack var0) {
      if (var0.isEmpty()) {
         return 0.0F;
      }

      Attribute var1 = (Attribute)Attributes.MINING_EFFICIENCY.value();
      double[] var2 = new double[]{var1.getDefaultValue(), 0.0, 1.0};
      var0.forEachModifier(EquipmentSlot.MAINHAND, (var1x, var2xx) -> {
         if (var1x.is((ResourceKey)Attributes.MINING_EFFICIENCY.unwrapKey().orElseThrow())) {
            switch (var2xx.operation()) {
               case ADD_VALUE:
                  var2[0] += var2xx.amount();
                  break;
               case ADD_MULTIPLIED_BASE:
                  var2[1] += var2xx.amount();
                  break;
               case ADD_MULTIPLIED_TOTAL:
                  var2[2] *= 1.0 + var2xx.amount();
            }
         }
      });
      return (float)var1.sanitizeValue(var2[0] * (1.0 + var2[1]) * var2[2]);
   }

   public static float destroySpeed(ItemStack var0, BlockState var1) {
      float var2 = var0.isEmpty() ? 1.0F : var0.getDestroySpeed(var1);
      return var2 > 1.0F ? var2 + miningEfficiency(var0) : var2;
   }

   public static int bestHotbarSlot(BlockState var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return -1;
      }

      int var2 = -1;
      ItemStack var3 = ItemStack.EMPTY;
      float var4 = rate(ItemStack.EMPTY, var0);

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var1.getInventory().getItem(var5);
         float var7 = rate(var6, var0);
         if (betterTool(var6, var3, var7, var4, var0)) {
            var2 = var5;
            var3 = var6;
            var4 = var7;
         }
      }

      return var2;
   }

   public static float rate(ItemStack var0, BlockState var1) {
      float var2 = destroySpeed(var0, var1);
      int var3 = var1.requiresCorrectToolForDrops() && !var0.isCorrectToolForDrops(var1) ? 0 : 1;
      return var2 / (var3 != 0 ? 30.0F : 100.0F);
   }

   public static boolean betterTool(ItemStack var0, ItemStack var1, float var2, float var3, BlockState var4) {
      if (var2 > var3 + 1.0E-4F) {
         return true;
      }

      if (var2 + 1.0E-4F < var3) {
         return false;
      }

      byte var5 = (byte)(var0.isCorrectToolForDrops(var4) ? 1 : 0);
      int var6 = !var1.isEmpty() && var1.isCorrectToolForDrops(var4) ? 1 : 0;
      if (var5 != var6) {
         return var5 != 0;
      }

      float var7 = miningEfficiency(var0);
      float var8 = miningEfficiency(var1);
      if (var7 != var8) {
         return var7 > var8;
      }

      int var9 = var0.is(Items.SHEARS) && var7 <= 0.0F ? 1 : 0;
      int var10 = var1.is(Items.SHEARS) && var8 <= 0.0F ? 1 : 0;
      return var9 != var10 && var9 == 0;
   }
}
