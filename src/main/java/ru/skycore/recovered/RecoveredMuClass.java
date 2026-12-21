package ru.skycore.recovered;

public final class RecoveredMuClass {
   private String name;
   private String atlas;
   private String data;

   public RecoveredMuClass() {
   }

   public RecoveredMuClass atlas(String var1) {
      this.atlas = var1;
      return this;
   }

   public RecoveredNeClass build() {
      if (this.atlas != null && this.data != null) {
         return RecoveredNeClass.builder().name(this.name == null ? this.data : this.name).atlas(this.atlas).data(this.data).expensiveRendering().build();
      } else {
         throw new IllegalStateException("Expensive font needs an atlas and JSON data");
      }
   }

   public RecoveredMuClass name(String var1) {
      this.name = var1;
      return this;
   }

   public RecoveredMuClass data(String var1) {
      this.data = var1;
      return this;
   }
}
