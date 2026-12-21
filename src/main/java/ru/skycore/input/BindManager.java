package ru.skycore.input;

import java.util.IdentityHashMap;
import java.util.Map;
import ru.skycore.module.Module;

public final class BindManager {
   private final Map<Module, Boolean> states = new IdentityHashMap<>();

   public BindManager() {
   }

   public void clear() {
      this.states.clear();
   }

   public void update(Module var1, boolean var2) {
      boolean var3 = this.states.getOrDefault(var1, false);
      if (var1.getBindMode() == BindMode.HOLD && var1.supportsHoldBind()) {
         var1.setEnabled(var2);
      } else if (var2 && !var3) {
         var1.toggle();
      }

      this.states.put(var1, var2);
   }
}
