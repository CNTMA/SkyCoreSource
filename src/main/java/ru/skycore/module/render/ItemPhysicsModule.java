package ru.skycore.module.render;

import java.lang.reflect.Field;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class ItemPhysicsModule extends Module {
   public static final ItemPhysicsModule INSTANCE = new ItemPhysicsModule();

   @Override
   public void onDisable() {
      this.syncModState();
   }

   private static void setBoolean(Object var0, String var1, boolean var2) throws ReflectiveOperationException {
      Field var3 = var0.getClass().getField(var1);
      var3.setBoolean(var0, var2);
   }

   @Override
   public void onEnable() {
      this.syncModState();
   }

   @Override
   public void onTick() {
      this.syncModState();
   }

   private static Object publicField(Object var0, String var1) throws ReflectiveOperationException {
      return var0.getClass().getField(var1).get(var0);
   }

   private ItemPhysicsModule() {
      super("ItemPhysics", "Makes dropped items lie naturally on the ground", Category.RENDER);
      this.syncModState();
   }

   private void syncModState() {
      try {
         Class var1 = Class.forName("team.creative.itemphysic.ItemPhysic");
         Object var2 = var1.getField("CONFIG").get(null);
         if (var2 == null) {
            return;
         }

         Object var3 = publicField(var2, "rendering");
         if (var3 != null) {
            setBoolean(var3, "vanillaRendering", !this.isEnabled());
            setBoolean(var3, "disableThrowHUD", true);
         }

         Object var4 = publicField(var2, "throwConfig");
         if (var4 != null) {
            setBoolean(var4, "enabled", false);
         }

         Class var5 = Class.forName("team.creative.itemphysic.client.ItemPhysicClient");
         var5.getField("throwCharge").setInt(null, 0);
      } catch (Throwable var6) {
      }
   }
}
