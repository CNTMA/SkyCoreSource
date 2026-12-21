package ru.skycore.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import ru.skycore.input.BindMode;
import ru.skycore.setting.Setting;

public abstract class Module {
   private final Category category;
   private static final ThreadLocal<Integer> SILENT = ThreadLocal.withInitial(() -> 0);
   private BindMode bindMode;
   private static final List<Module.ModuleToggleListener> TOGGLE_LISTENERS = new CopyOnWriteArrayList<>();
   private final String description;
   private boolean enabled;
   private final String name;
   private int keyBind;
   private final List<Setting<?>> settings = new ArrayList<>();

   public Module(String var1, String var2, Category var3) {
      this.keyBind = -1;
      this.bindMode = BindMode.TOGGLE;
      this.name = Objects.requireNonNull(var1);
      this.description = var2 == null ? "" : var2;
      this.category = Objects.requireNonNull(var3);
   }

   public void onEnable() {
   }

   public final <T extends Setting<?>> T add(T var1) {
      this.settings.add(Objects.requireNonNull(var1));
      return var1;
   }

   public boolean affectsGameplay() {
      return this.category == Category.COMBAT || this.category == Category.MOVEMENT || this.category == Category.PLAYER;
   }

   public final void setKeyBind(int var1) {
      this.keyBind = var1;
   }

   public final String getDescription() {
      return this.description;
   }

   public static boolean silent() {
      return SILENT.get() > 0;
   }

   public static void setToggleListener(Module.ModuleToggleListener var0) {
      TOGGLE_LISTENERS.clear();
      if (var0 != null) {
         TOGGLE_LISTENERS.add(var0);
      }
   }

   public final BindMode getBindMode() {
      return this.bindMode;
   }

   public static void addToggleListener(Module.ModuleToggleListener var0) {
      if (var0 != null) {
         TOGGLE_LISTENERS.add(var0);
      }
   }

   public void onDisable() {
   }

   public final void toggle() {
      this.setEnabled(!this.enabled);
   }

   public final String getName() {
      return this.name;
   }

   public static void runSilently(Runnable var0) {
      SILENT.set(SILENT.get() + 1);

      try {
         var0.run();
      } finally {
         SILENT.set(Math.max(0, SILENT.get() - 1));
      }
   }

   public final void setBindMode(BindMode var1) {
      this.bindMode = var1 == null ? BindMode.TOGGLE : var1;
   }

   public void onTick() {
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public boolean supportsHoldBind() {
      return true;
   }

   public final void setEnabled(boolean var1) {
      if (this.enabled != var1 && (var1 || this.canDisable())) {
         this.enabled = var1;
         if (var1) {
            this.onEnable();
         } else {
            this.onDisable();
         }

         if (!silent()) {
            for (Module.ModuleToggleListener var3 : TOGGLE_LISTENERS) {
               var3.onToggle(this, var1);
            }
         }
      }
   }

   public final void addSettings(Setting<?>... var1) {
      for (Setting var5 : var1) {
         this.add(var5);
      }
   }

   public final List<Setting<?>> getSettings() {
      return Collections.unmodifiableList(this.settings);
   }

   public final Category getCategory() {
      return this.category;
   }

   public boolean canDisable() {
      return true;
   }

   public final int getKeyBind() {
      return this.keyBind;
   }

   public final void tick() {
      if (this.enabled) {
         this.onTick();
      }
   }

   @FunctionalInterface
   public interface ModuleToggleListener {
      void onToggle(Module var1, boolean var2);
   }
}
