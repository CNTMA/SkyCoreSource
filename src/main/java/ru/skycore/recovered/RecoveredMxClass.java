package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public final class RecoveredMxClass {
   @SerializedName("kerning")
   private List<RecoveredNdClass> kernings;
   @SerializedName("glyphs")
   private List<RecoveredNbClass> glyphs;
   @SerializedName("metrics")
   private RecoveredMyClass metrics;
   @SerializedName("atlas")
   private RecoveredMwClass atlas;

   public RecoveredMxClass() {
   }

   public List<RecoveredNbClass> glyphs() {
      return this.glyphs;
   }

   public RecoveredMwClass atlas() {
      return this.atlas;
   }

   public List<RecoveredNdClass> kernings() {
      return this.kernings;
   }

   public RecoveredMyClass metrics() {
      return this.metrics;
   }
}
