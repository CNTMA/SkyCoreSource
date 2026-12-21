package ru.skycore.module.movement;

import java.util.concurrent.TimeUnit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class WebIgnoreModule extends Module {
   public static final WebIgnoreModule INSTANCE = new WebIgnoreModule();
   private volatile long tempUntilNanos;

   private WebIgnoreModule() {
      super("Web Ignore", "Allows breaking and interacting through cobwebs", Category.MOVEMENT);
   }

   public static boolean shouldIgnore(BlockState var0) {
      return var0 != null && var0.is(Blocks.COBWEB) && (INSTANCE.isEnabled() || INSTANCE.isTempActive());
   }

   public boolean isTempActive() {
      return System.nanoTime() < this.tempUntilNanos;
   }

   public void requestTemp(int var1) {
      if (var1 > 0) {
         long var2 = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(var1 * 50L);
         this.tempUntilNanos = Math.max(this.tempUntilNanos, var2);
      }
   }
}
