package ru.skycore.recovered;

import net.minecraft.world.item.ItemStack;

public final class RecoveredXhClass {
   private static final ThreadLocal<ItemStack> RENDER_STACK = new ThreadLocal<>();

   private RecoveredXhClass() {
   }

   public static ItemStack peek() {
      return RENDER_STACK.get();
   }

   public static void pop() {
      RENDER_STACK.remove();
   }

   public static void push(ItemStack var0) {
      RENDER_STACK.set(var0);
   }
}
