package ru.skycore.module.movement;

import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class VelocityModule extends Module {
   public static final VelocityModule INSTANCE = new VelocityModule();

   private VelocityModule() {
      super("Velocity", "Убирает отбрасывание от ударов, снарядов и взрывов", Category.MOVEMENT);
   }

   public static boolean cancelsExplosion() {
      return INSTANCE.isEnabled();
   }

   public static boolean cancelsLocalKnockback() {
      return cancelsKnockback();
   }

   public static boolean cancelsKnockback() {
      return INSTANCE.isEnabled();
   }
}
