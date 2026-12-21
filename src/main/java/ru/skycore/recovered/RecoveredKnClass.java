package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.Items;

public final class RecoveredKnClass {
   public RecoveredKnClass() {
   }

   public static void apply(RecoveredKqClass var0) {
      RecoveredKmClass var1 = RecoveredKmClass.I;
      PoseStack var2 = var0.pose;
      double var3 = var0.right ? 1.0 : -1.0;
      String var5 = RecoveredKtClass.kind(var0.item);
      if (RecoveredKtClass.empty(var0.item) && var1.IВ > 0.0) {
         RecoveredKvClass.Ъ(var2, 1.5 * var3);
         RecoveredKvClass.л(var2, -0.3);
         RecoveredKvClass.з(var2, -0.47);
         RecoveredKvClass.Ъ(var2, 15.0, 0.5 * var3, 0.5, 0.5);
         RecoveredKvClass.л(var2, 35.0 * var3, 0.5 * var3, 0.5, 0.5);
         RecoveredKvClass.з(var2, -65.0 * var3, 0.5 * var3, 0.5, 0.5);
         RecoveredKvClass.л(var2, 0.9, 0.9, 0.9);
      }

      double var6 = var0.main ? var1.Iь : var1.Iв;
      double var8 = RecoveredKpClass.й(RecoveredKvClass.тк(RecoveredKvClass.ж(var6, 0.09723, 0.60632) * 3.24 * 1.65 - 0.1));
      if ((
            RecoveredKtClass.西(var0.item, RecoveredKrClass.л)
               || RecoveredKtClass.西(var0.item, Items.ENDER_PEARL)
               || RecoveredKtClass.西(var0.item, Items.ENDER_EYE)
               || RecoveredKtClass.projectile(var0.item)
               || RecoveredKtClass.西(var0.item, RecoveredKrClass.П)
               || RecoveredKtClass.西(var0.item, RecoveredKrClass.А)
               || RecoveredKtClass.西(var0.item, RecoveredKrClass.б)
         )
         && !var5.equals("trident")) {
         RecoveredKvClass.rotateX(var2, 10.0 * var8);
         RecoveredKvClass.Э(var2, 6.0 * var8);
      }
   }
}
