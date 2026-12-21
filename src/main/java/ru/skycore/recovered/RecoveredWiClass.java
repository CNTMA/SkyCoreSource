package ru.skycore.recovered;

public final class RecoveredWiClass {
   private String prefix;
   private String username;
   private String timestamp;
   private String message;

   public RecoveredWiClass() {
   }

   public void setUsername(String var1) {
      this.username = var1;
   }

   public String getMessage() {
      return this.message;
   }

   public String getTimestamp() {
      return this.timestamp;
   }

   public void setMessage(String var1) {
      this.message = var1;
   }

   public void setPrefix(String var1) {
      this.prefix = var1;
   }

   public String getUsername() {
      return this.username;
   }

   public void setTimestamp(String var1) {
      this.timestamp = var1;
   }

   public String getPrefix() {
      return this.prefix;
   }
}
