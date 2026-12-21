package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;

public final class RecoveredNdClass {
   @SerializedName("unicode2")
   private int unicode2;
   @SerializedName("advance")
   private float advance;
   @SerializedName("unicode1")
   private int unicode1;

   public RecoveredNdClass() {
   }

   public int unicode2() {
      return this.unicode2;
   }

   public float advance() {
      return this.advance;
   }

   public int unicode1() {
      return this.unicode1;
   }
}
