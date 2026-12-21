package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;

public final class RecoveredMwClass {
   @SerializedName("width")
   private int width;
   @SerializedName("type")
   private String type;
   @SerializedName("distanceRange")
   private float distanceRange;
   @SerializedName("distanceRangeMiddle")
   private float distanceRangeMiddle;
   @SerializedName("yOrigin")
   private String yOrigin;
   @SerializedName("size")
   private float size;
   @SerializedName("height")
   private int height;

   public RecoveredMwClass() {
   }

   public float size() {
      return this.size;
   }

   public String yOrigin() {
      return this.yOrigin;
   }

   public int width() {
      return this.width;
   }

   public float distanceRangeMiddle() {
      return this.distanceRangeMiddle;
   }

   public int height() {
      return this.height;
   }

   public float distanceRange() {
      return this.distanceRange;
   }

   public String type() {
      return this.type;
   }
}
