package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;

public final class RecoveredNbClass {
   @SerializedName("advance")
   private float advance;
   @SerializedName("planeBounds")
   private RecoveredNaClass planeBounds;
   @SerializedName("unicode")
   private int unicode;
   @SerializedName("atlasBounds")
   private RecoveredNaClass atlasBounds;

   public RecoveredNbClass() {
   }

   public float advance() {
      return this.advance;
   }

   public RecoveredNaClass atlasBounds() {
      return this.atlasBounds;
   }

   public int unicode() {
      return this.unicode;
   }

   public RecoveredNaClass planeBounds() {
      return this.planeBounds;
   }
}
