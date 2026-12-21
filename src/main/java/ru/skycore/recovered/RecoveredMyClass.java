package ru.skycore.recovered;

import com.google.gson.annotations.SerializedName;

public final class RecoveredMyClass {
   @SerializedName("emSize")
   private float emSize;
   @SerializedName("descender")
   private float descender;
   @SerializedName("ascender")
   private float ascender;
   @SerializedName("lineHeight")
   private float lineHeight;
   @SerializedName("underlineThickness")
   private float underlineThickness;
   @SerializedName("underlineY")
   private float underlineY;

   public RecoveredMyClass() {
   }

   public float ascent() {
      return this.ascender;
   }

   public float underlineThickness() {
      return this.underlineThickness;
   }

   public float descent() {
      return this.descender;
   }

   public float emSize() {
      return this.emSize;
   }

   public float lineHeight() {
      return this.lineHeight;
   }

   public float underlineY() {
      return this.underlineY;
   }
}
