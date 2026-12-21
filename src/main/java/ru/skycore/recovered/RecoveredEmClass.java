package ru.skycore.recovered;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;

public final class RecoveredEmClass {
   private static Map<BlockState, Float> field567;
   private static float field570 = Float.MAX_VALUE;
   private static float field571 = Float.MAX_VALUE;
   private static int field568;
   private static int field565;
   private static float field572 = Float.MAX_VALUE;
   private static int field573 = Integer.MIN_VALUE;
   private static ResourceKey<Attribute> field569;
   private static int field566;

   public static float ticks(BlockState var0, BlockPos var1) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
         if (field568 != Minecraft.getInstance().player.tickCount) {
            field567.clear();
            field568 = Minecraft.getInstance().player.tickCount;
         }

         Float var2 = field567.get(var0);
         if (var2 != null) {
            return var2;
         }

         float var3 = computeTicks(var0, var1);
         field567.put(var0, var3);
         return var3;
      } else {
         return Float.MAX_VALUE;
      }
   }

   public static int divisor(ItemStack var0, BlockState var1) {
      int var2 = var1.requiresCorrectToolForDrops() && !var0.isCorrectToolForDrops(var1) ? 0 : 1;
      return var2 != 0 ? 30 : 100;
   }

   public static float destroySpeed(ItemStack var0, BlockState var1) {
      float var2 = var0.isEmpty() ? 1.0F : var0.getDestroySpeed(var1);
      if (var2 > 1.0F) {
         var2 += efficiency(var0);
      }

      return var2;
   }

   public static float rate(ItemStack var0, BlockState var1) {
      return destroySpeed(var0, var1) / divisor(var0, var1);
   }

   public static float efficiency(ItemStack var0) {
      if (var0.isEmpty()) {
         return 0.0F;
      }

      if (field569 == null) {
         field569 = (ResourceKey<Attribute>)Attributes.MINING_EFFICIENCY.unwrapKey().orElseThrow();
      }

      Attribute var1 = (Attribute)Attributes.MINING_EFFICIENCY.value();
      double[] var2 = new double[]{var1.getDefaultValue(), 0.0, 1.0};
      var0.forEachModifier(EquipmentSlot.MAINHAND, (var1x, var2xx) -> {
         if (var1x.is(field569)) {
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
      float var3 = (float)var1.sanitizeValue(var2[0] * (1.0 + var2[1]) * var2[2]);
      int var4 = 0;

      for (Entry<Holder<Enchantment>> var6 : EnchantmentHelper.getEnchantmentsForCrafting(var0).entrySet()) {
         if (var6.getKey().unwrapKey().map(var0x -> var0x.identifier().getPath().equals("efficiency")).orElse(false)) {
            var4 = Math.max(var4, var6.getIntValue());
         }
      }

      return Math.max(var3, var4 > 0 ? (float)var4 * var4 + 1.0F : 0.0F);
   }

   public static float ticks(BlockPos var0) {
      return Minecraft.getInstance().level == null ? Float.MAX_VALUE : ticks(Minecraft.getInstance().level.getBlockState(var0), var0);
   }

   public static void initialize() {
      field567 = new HashMap<>();
      field568 = Integer.MIN_VALUE;
   }

   private RecoveredEmClass() {
   }

   private static float computeTicks(BlockState var0, BlockPos var1) {
      float var2 = var0.getDestroyProgress(Minecraft.getInstance().player, Minecraft.getInstance().level, var1);
      if (var2 <= 0.0F) {
         return Float.MAX_VALUE;
      }

      float var3 = rate(Minecraft.getInstance().player.getInventory().getSelectedItem(), var0);
      float var4 = rate(RecoveredEtClass.bestTool(var0), var0);
      if (var3 > 0.0F && var4 > 0.0F) {
         var2 *= var4 / var3;
      }

      return 1.0F / var2;
   }

   static {
      initialize();
   }
}
