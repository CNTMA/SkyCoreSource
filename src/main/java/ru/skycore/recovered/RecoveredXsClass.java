package ru.skycore.recovered;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class RecoveredXsClass {
   private static Integer restoreProtocolId;
   public static final int PROTO_1_21_4 = 769;
   public static final int PROTO_1_21_8 = 776;
   private static volatile boolean nativeBypassActive;
   private static long nextRefreshAt;
   public static final int PROTO_1_19 = 759;
   private static Integer cachedProtocolId;
   public static final int PROTO_1_17 = 755;
   private static Integer cachedNativeId;
   public static final int PROTO_1_17_1 = 756;
   private static final long CACHE_MS = 500L;
   public static final int PROTO_1_20_5 = 766;
   private static boolean cachedViaPresent;
   public static final int PROTO_1_21_2 = 768;

   private static Object resolveNativeVersionObject() {
      try {
         Class var0 = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
         return var0.getField("NATIVE_VERSION").get(null);
      } catch (Throwable var7) {
         try {
            Class var1 = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
            Integer var2 = resolveNativeId();
            if (var2 != null) {
               return var1.getMethod("getProtocol", int.class).invoke(null, var2);
            }
         } catch (Throwable var3) {
         }

         return null;
      }
   }

   public static Integer getTargetProtocolId() {
      refresh();
      return cachedProtocolId;
   }

   public static boolean isTarget117x() {
      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 >= 755 && var0 <= 756;
   }

   private static Integer resolveNativeId() {
      try {
         Class var0 = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
         Field var1 = var0.getField("NATIVE_VERSION");
         return readVersion(var1.get(null));
      } catch (Throwable var5) {
         return null;
      }
   }

   public static boolean needsEndTickSafe() {
      if (!isViaTranslationActive()) {
         return false;
      }

      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 >= 768;
   }

   public static boolean isViaTranslationActive() {
      return isViaFabricPlusPresent() && !nativeBypassActive && isNonNativeProtocol();
   }

   public static void applyNativeBypassOnConnection(Object var0) {
      nativeBypassActive = false;
   }

   public static boolean isNonNativeProtocol() {
      Integer var0 = getTargetProtocolId();
      Integer var1 = getNativeProtocolId();
      if (var0 == null) {
         return false;
      } else {
         return var1 == null ? var0 < 768 : !var0.equals(var1);
      }
   }

   public static boolean shouldBypassViaPipeline() {
      return nativeBypassActive;
   }

   public static synchronized void prepareViaForConnect(String var0) {
      nativeBypassActive = false;
      invalidateCache();
      if (isViaFabricPlusPresent()) {
         String var1 = var0 == null ? "" : var0.trim().toLowerCase();

         Integer var2 = switch (var1) {
            case "pvp.mioclient.me" -> 776;
            case "kondr.reallyworld.ru" -> 769;
            default -> null;
         };
         if (var2 == null) {
            restoreForcedTargetProtocol();
         } else {
            Integer var8 = getTargetProtocolId();
            if (restoreProtocolId == null && var8 != null && !var8.equals(var2)) {
               restoreProtocolId = var8;
            }

            if (var8 == null || !var8.equals(var2)) {
               setTargetProtocol(var2);
            }

            nativeBypassActive = false;
         }
      }
   }

   public static boolean needsReallyWorld1171Takeoff() {
      return RecoveredRkClass.isReallyWorld() && isTarget1171();
   }

   public static boolean needsSkycoreActionStop() {
      Integer var0 = getTargetProtocolId();
      return isViaFabricPlusPresent() && var0 != null && var0 >= 769 && var0 < 1000000;
   }

   public static boolean needsReallyWorld1214Fixes() {
      return needsEndTickSafe() && RecoveredRkClass.isReallyWorld();
   }

   public static boolean isNativeTarget() {
      Integer var0 = getTargetProtocolId();
      Integer var1 = getNativeProtocolId();
      return var0 == null ? false : var1 != null && var0.equals(var1);
   }

   private static void ensureNativeTargetVersion(boolean var0) {
      Object var1 = resolveNativeVersionObject();
      if (var1 != null) {
         try {
            Class var2 = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");

            try {
               Class var3 = Class.forName("com.viaversion.viafabricplus.ViaFabricPlusImpl");
               Object var4 = var3.getField("INSTANCE").get(null);
               if (var4 != null) {
                  var3.getMethod("setTargetVersion", var2).invoke(var4, var1);
               }
            } catch (Throwable var5) {
            }

            Class var10 = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
            var10.getMethod("setTargetVersion", var2, boolean.class).invoke(null, var1, var0);
            invalidateCache();
         } catch (Throwable var6) {
         }
      }
   }

   public static synchronized void restoreForcedTargetProtocol() {
      nativeBypassActive = false;
      Integer var0 = restoreProtocolId;
      restoreProtocolId = null;
      if (var0 != null) {
         setTargetProtocol(var0);
      } else {
         invalidateCache();
      }
   }

   public static Integer getNativeProtocolId() {
      refresh();
      return cachedNativeId;
   }

   public static boolean isReallyWorldAddress(String... var0) {
      if (var0 == null) {
         return false;
      }

      for (String var4 : var0) {
         if (var4 != null && !var4.isEmpty()) {
            String var5 = var4.toLowerCase();
            if (var5.contains("reallyworld") || var5.contains("playrw")) {
               return true;
            }
         }
      }

      return false;
   }

   public static void resetNativeBypass() {
      nativeBypassActive = false;
   }

   public static boolean isViaFabricPlusPresent() {
      refresh();
      return cachedViaPresent;
   }

   public static boolean needsInteractMoveSync() {
      if (!isViaTranslationActive()) {
         return false;
      }

      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 >= 755 && var0 <= 766;
   }

   private static Integer tryProtocolTranslator() {
      try {
         Class var0 = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
         return readVersion(var0.getMethod("getTargetVersion").invoke(null));
      } catch (Throwable var4) {
         return null;
      }
   }

   public static boolean isTarget1171() {
      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 == 756;
   }

   private static void invalidateCache() {
      nextRefreshAt = 0L;
      cachedProtocolId = null;
   }

   private RecoveredXsClass() {
   }

   private static Integer resolveProtocolId() {
      Integer var0 = tryViaFabricPlusImpl();
      return var0 != null ? var0 : tryProtocolTranslator();
   }

   private static Integer readVersion(Object var0) {
      if (var0 == null) {
         return null;
      }

      try {
         if (var0.getClass().getMethod("getVersion").invoke(var0) instanceof Number var14) {
            return var14.intValue();
         }
      } catch (Throwable var9) {
      }

      try {
         for (Method var4 : var0.getClass().getMethods()) {
            if (Modifier.isPublic(var4.getModifiers()) && var4.getParameterCount() == 0) {
               Class var5 = var4.getReturnType();
               if (var5 == int.class || var5 == Integer.class) {
                  String var6 = var4.getName().toLowerCase();
                  if ((var6.contains("version") || var6.contains("protocol")) && var4.invoke(var0) instanceof Number var7) {
                     int var16 = var7.intValue();
                     if (var16 > 0 && var16 < 10000) {
                        return var16;
                     }
                  }
               }
            }
         }
      } catch (Throwable var10) {
      }

      return null;
   }

   public static boolean isTarget1214() {
      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 == 769;
   }

   public static boolean isTargetProtocolBelowOneNineteen() {
      Integer var0 = getTargetProtocolId();
      return var0 != null && var0 < 759;
   }

   private static void refresh() {
      long var0 = System.currentTimeMillis();
      if (var0 >= nextRefreshAt) {
         nextRefreshAt = var0 + 500L;
         cachedViaPresent = detectViaPresent();
         cachedNativeId = resolveNativeId();
         cachedProtocolId = resolveProtocolId();
      }
   }

   private static boolean detectViaPresent() {
      try {
         Class.forName("com.viaversion.viafabricplus.ViaFabricPlusImpl");
         return true;
      } catch (Throwable var6) {
         try {
            Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
            return true;
         } catch (Throwable var5) {
            return false;
         }
      }
   }

   public static void prepareViaForConnect() {
      prepareViaForConnect(null);
   }

   private static Integer tryViaFabricPlusImpl() {
      try {
         Class var0 = Class.forName("com.viaversion.viafabricplus.ViaFabricPlusImpl");
         Object var1 = var0.getField("INSTANCE").get(null);
         return var1 == null ? null : readVersion(var0.getMethod("getTargetVersion").invoke(var1));
      } catch (Throwable var5) {
         return null;
      }
   }

   public static boolean needsPacketOrderSafe() {
      Integer var0 = getNativeProtocolId();
      return var0 == null || var0 >= 768;
   }

   public static boolean setTargetProtocol(int var0) {
      try {
         Class var1 = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
         Object var2 = null;
         if (var0 == 756) {
            try {
               var2 = var1.getField("v1_17_1").get(null);
            } catch (Throwable var6) {
            }
         }

         if (var2 == null) {
            var2 = var1.getMethod("getProtocol", int.class).invoke(null, var0);
         }

         if (var2 == null) {
            return false;
         }

         try {
            Class var3 = Class.forName("com.viaversion.viafabricplus.ViaFabricPlusImpl");
            Object var4 = var3.getField("INSTANCE").get(null);
            if (var4 != null) {
               var3.getMethod("setTargetVersion", var1).invoke(var4, var2);
               invalidateCache();
               return true;
            }
         } catch (Throwable var5) {
         }

         Class var11 = Class.forName("com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator");
         var11.getMethod("setTargetVersion", var1).invoke(null, var2);
         invalidateCache();
         return true;
      } catch (Throwable var10) {
         return false;
      }
   }
}
