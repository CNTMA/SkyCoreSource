package ru.skycore.recovered;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Input;

public final class RecoveredXuClass {
   private Input input = Input.EMPTY;
   private Object connection;
   private final Map<Object, Input> pending = new IdentityHashMap<>();

   public RecoveredXuClass() {
   }

   public synchronized void sent(Object var1, Input var2) {
      if (this.connection != var1) {
         this.clear();
         this.connection = var1;
      }

      this.input = var2;
   }

   public synchronized void begin(Object var1, Object var2, Input var3, Consumer<Input> var4) {
      if (this.connection != var1) {
         this.sent(var1, var3);
      }

      if (this.input.shift() && !this.pending.containsKey(var2)) {
         Input var5 = this.input;
         this.pending.put(var2, var5);

         try {
            var4.accept(new Input(var5.forward(), var5.backward(), var5.left(), var5.right(), var5.jump(), false, var5.sprint()));
         } catch (RuntimeException | Error var10) {
            this.pending.remove(var2);
            throw var10;
         }
      }
   }

   public synchronized void end(Object var1, Object var2, Consumer<Input> var3) {
      if (this.connection == var1) {
         Input var4 = this.pending.remove(var2);
         if (var4 != null) {
            var3.accept(var4);
         }
      }
   }

   public synchronized void clear() {
      this.connection = null;
      this.input = Input.EMPTY;
      this.pending.clear();
   }
}
