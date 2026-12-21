package ru.skycore.recovered;

import com.mojang.math.Transformation;
import java.util.Optional;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RecoveredXjClass {
   private RecoveredXjClass() {
   }

   public static Optional<Transformation> withLegacyDefault(Optional<Transformation> var0) {
      return var0.isPresent()
         ? var0
         : Optional.of(new Transformation(new Vector3f(0.5F, 0.0F, 0.5F), new Quaternionf(1.0F, 0.0F, 0.0F, 0.0F), new Vector3f(1.0F), new Quaternionf()));
   }
}
