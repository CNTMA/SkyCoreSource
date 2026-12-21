package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;

public final class RecoveredNaClass {
   @SerializedName("top")
   private float top;
   @SerializedName("left")
   private float left;
   @SerializedName("right")
   private float right;
   @SerializedName("bottom")
   private float bottom;

   public RecoveredNaClass() {
   }

   public float left() {
      return this.left;
   }

   public float top() {
      return this.top;
   }

   public float bottom() {
      return this.bottom;
   }

   public float right() {
      return this.right;
   }
}
