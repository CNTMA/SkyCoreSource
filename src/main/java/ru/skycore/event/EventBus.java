package ru.skycore.event;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import ru.skycore.recovered.RecoveredBlClass;

public final class EventBus {
   private final Map<Class<?>, CopyOnWriteArrayList<Consumer<Object>>> listeners = new ConcurrentHashMap<>();

   public EventBus() {
   }

   public void post(Object var1) {
      if (var1 != null) {
         this.listeners.forEach((var1xx, var2) -> {
            if (var1xx.isInstance(var1)) {
               for (Consumer var4 : var2) {
                  var4.accept(var1);
               }
            }
         });
      }
   }

   public <T> RecoveredBlClass subscribe(Class<T> var1, Consumer<? super T> var2) {
      Consumer<Object> var3 = var1xx -> var2.accept(var1.cast(var1xx));
      CopyOnWriteArrayList var4 = this.listeners.computeIfAbsent(var1, var0 -> new CopyOnWriteArrayList<>());
      var4.add(var3);
      return new EventBus.EventSubscription(var4, var3);
   }

   public static final class EventSubscription implements RecoveredBlClass {
      private final CopyOnWriteArrayList<Consumer<Object>> bucket;
      private boolean closed;
      private final Consumer<Object> listener;

      private EventSubscription(CopyOnWriteArrayList<Consumer<Object>> var1, Consumer<Object> var2) {
         this.bucket = var1;
         this.listener = var2;
      }

      @Override
      public void close() {
         if (!this.closed) {
            this.closed = true;
            this.bucket.remove(this.listener);
         }
      }
   }
}
