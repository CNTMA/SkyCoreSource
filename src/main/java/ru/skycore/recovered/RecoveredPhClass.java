package ru.skycore.recovered;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;

public final class RecoveredPhClass {
   private static final ThreadLocal<Float> ACTIVE_ALPHA = new ThreadLocal<>();
   private static final Map<GuiItemRenderState, Float> ALPHAS = Collections.synchronizedMap(new WeakHashMap<>());

   public static float consume(GuiItemRenderState var0) {
      if (var0 == null) {
         return 1.0F;
      }

      Float var1 = ALPHAS.remove(var0);
      return var1 == null ? 1.0F : clamp(var1);
   }

   private static float clamp(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   public static void withAlpha(float var0, Runnable var1) {
      Float var2 = ACTIVE_ALPHA.get();
      ACTIVE_ALPHA.set(clamp(var0));

      try {
         var1.run();
      } finally {
         if (var2 == null) {
            ACTIVE_ALPHA.remove();
         } else {
            ACTIVE_ALPHA.set(var2);
         }
      }
   }

   public static void capture(GuiItemRenderState var0) {
      Float var1 = ACTIVE_ALPHA.get();
      if (var0 != null && var1 != null && var1 < 0.999F) {
         ALPHAS.put(var0, var1);
      }
   }

   private RecoveredPhClass() {
   }
}
