package ru.skycore.setting;

public final class ActionSetting extends Setting<Boolean> {
   private Runnable action = () -> {};
   private String actionLabel;

   public ActionSetting action(Runnable var1) {
      this.action = var1 == null ? () -> {} : var1;
      return this;
   }

   public boolean hasSeparateLabel() {
      return this.actionLabel != null && !this.actionLabel.isEmpty();
   }

   public void press() {
      this.action.run();
   }

   public ActionSetting(String var1, String var2) {
      super(var1, var2, Boolean.FALSE);
   }

   public ActionSetting actionLabel(String var1) {
      this.actionLabel = var1;
      return this;
   }

   public ActionSetting(String var1) {
      super(var1, Boolean.FALSE);
   }

   public String getActionLabel() {
      return this.actionLabel != null && !this.actionLabel.isEmpty() ? this.actionLabel : this.getName();
   }
}
