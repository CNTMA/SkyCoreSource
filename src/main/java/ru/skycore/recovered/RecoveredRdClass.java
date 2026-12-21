package ru.skycore.recovered;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.world.item.ItemStack;

public final class RecoveredRdClass {
   public static Int2ObjectMap<HashedStack> hashStacks(Int2ObjectMap<ItemStack> var0) {
      Int2ObjectOpenHashMap var1 = new Int2ObjectOpenHashMap(var0.size());
      HashGenerator var2 = stackHasher();
      var0.forEach((var2xx, var3) -> var1.put(var2xx, HashedStack.create(var3, var2)));
      return var1;
   }

   public static HashedStack hash(ItemStack var0) {
      return var0 != null && !var0.isEmpty() ? HashedStack.create(var0, stackHasher()) : HashedStack.EMPTY;
   }

   public static HashGenerator stackHasher() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null && var0.getConnection() != null) {
         return var0.getConnection().decoratedHashOpsGenenerator();
      } else {
         throw new IllegalStateException("Network handler is not available");
      }
   }

   private RecoveredRdClass() {
   }
}
