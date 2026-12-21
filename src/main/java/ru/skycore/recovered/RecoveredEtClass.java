package ru.skycore.recovered;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredEtClass {
   private static final Random RANDOM = new Random();

   public static int bestHotbar(BlockState var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return -1;
      }

      int var2 = -1;
      ItemStack var3 = ItemStack.EMPTY;
      float var4 = RecoveredEmClass.rate(var3, var0);

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var1.getInventory().getItem(var5);
         float var7 = RecoveredEmClass.rate(var6, var0);
         if (betterTool(var6, var3, var7, var4, var0)) {
            var2 = var5;
            var3 = var6;
            var4 = var7;
         }
      }

      return var2;
   }

   public static float random(float var0, float var1) {
      return var0 + RANDOM.nextFloat() * (var1 - var0);
   }

   public static boolean betterTool(ItemStack var0, ItemStack var1, float var2, float var3, BlockState var4) {
      if (var4 != null && var4.is(Blocks.COBWEB)) {
         boolean var5 = var0.is(Items.SHEARS);
         boolean var6 = var1.is(Items.SHEARS);
         if (var5 != var6) {
            return var5;
         }
      }

      if (var2 > var3 + 1.0E-4F) {
         return true;
      }

      if (var2 + 1.0E-4F < var3) {
         return false;
      }

      byte var14 = (byte)(var0.isCorrectToolForDrops(var4) ? 1 : 0);
      int var15 = !var1.isEmpty() && var1.isCorrectToolForDrops(var4) ? 1 : 0;
      if (var14 != var15) {
         return var14 != 0;
      }

      float var7 = RecoveredEmClass.efficiency(var0);
      float var8 = RecoveredEmClass.efficiency(var1);
      if (var7 != var8) {
         return var7 > var8;
      }

      int var9 = var0.is(Items.SHEARS) && var7 <= 0.0F ? 1 : 0;
      int var10 = var1.is(Items.SHEARS) && var8 <= 0.0F ? 1 : 0;
      return var9 != var10 && var9 == 0;
   }

   public static double relativeDegrees(Vec3 var0, float var1) {
      float var2 = (float)Math.atan2(-var0.x, var0.z);
      return Math.toDegrees(Mth.wrapDegrees(var2 - Math.toRadians(Mth.wrapDegrees(var1))));
   }

   public static Input directionalInput(Input var0, double var1, float var3) {
      int var4 = var1 >= -90.0F + var3 && var1 <= 90.0F - var3 ? 1 : 0;
      int var5 = var4 == 0 && (var1 < -90.0F - var3 || var1 > 90.0F + var3) ? 1 : 0;
      int var6 = var1 >= var3 && var1 <= 180.0F - var3 ? 1 : 0;
      int var7 = var6 == 0 && var1 >= -180.0F + var3 && var1 <= -var3 ? 1 : 0;
      return new Input(
         var4 != 0 || var0.forward(),
         var5 != 0 || var0.backward(),
         var7 != 0 || var0.left(),
         var6 != 0 || var0.right(),
         var0.jump(),
         var0.shift(),
         var0.sprint()
      );
   }

   public static ItemStack bestTool(BlockState var0) {
      return RecoveredEgClass.method406(var0);
   }

   private RecoveredEtClass() {
   }

   public static int enchantment(ItemStack var0, ResourceKey<Enchantment> var1) {
      for (Entry var3 : var0.getEnchantments().entrySet()) {
         if (((Holder)var3.getKey()).is(var1)) {
            return var3.getIntValue();
         }
      }

      return 0;
   }

   public static boolean visible(Vec3 var0) {
      Minecraft var1 = Minecraft.getInstance();
      return var1.level.clip(new ClipContext(var1.player.getEyePosition(), var0, Block.COLLIDER, Fluid.NONE, var1.player)).getType() == Type.MISS;
   }
}
