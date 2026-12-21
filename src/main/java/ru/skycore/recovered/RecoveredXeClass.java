package ru.skycore.recovered;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

public final class RecoveredXeClass {
   private static boolean installed;

   private static Set<String> alwaysTrueSet() {
      class Anonymous1 extends AbstractSet<String> {
         public Anonymous1() {
         }

         @Override
         public boolean contains(Object var1) {
            return true;
         }

         @Override
         public int size() {
            return Integer.MAX_VALUE;
         }

         @Override
         public boolean containsAll(Collection<?> var1) {
            return true;
         }

         @Override
         public Iterator<String> iterator() {
            return Collections.emptyIterator();
         }
      }

      return new Anonymous1();
   }

   private RecoveredXeClass() {
   }

   public static void install() {
      if (!installed) {
         installed = true;

         try {
            Class var0 = Class.forName("com.mojang.authlib.yggdrasil.TextureUrlChecker");
            forceSet(var0, "ALLOWED_DOMAINS", alwaysTrueSet());
            forceSet(var0, "ALLOWED_SCHEMES", Set.of("http", "https"));
            Method var1 = var0.getMethod("isAllowedTextureDomain", String.class);
            var1.invoke(null, "https://cdn.example/skin.png");
         } catch (Throwable var2) {
         }
      }
   }

   private static Object unsafe() throws Exception {
      try {
         Field var0 = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
         var0.setAccessible(true);
         return var0.get(null);
      } catch (ClassNotFoundException var6) {
         Class var1 = Class.forName("jdk.internal.misc.Unsafe");
         Method var2 = var1.getDeclaredMethod("getUnsafe");
         var2.setAccessible(true);
         return var2.invoke(null);
      }
   }

   private static void forceSet(Class<?> var0, String var1, Object var2) throws Throwable {
      Field var3 = var0.getDeclaredField(var1);
      var3.setAccessible(true);

      try {
         try {
            Field var16 = Field.class.getDeclaredField("modifiers");
            var16.setAccessible(true);
            var16.setInt(var3, var3.getModifiers() & -17);
         } catch (NoSuchFieldException var12) {
         }

         var3.set(null, var2);
      } catch (Throwable var15) {
         Object var4 = unsafe();
         Method var5 = var4.getClass().getMethod("staticFieldBase", Field.class);
         Method var6 = var4.getClass().getMethod("staticFieldOffset", Field.class);
         Method var7 = var4.getClass().getMethod("putObject", Object.class, long.class, Object.class);
         Object var8 = var5.invoke(var4, var3);
         long var9 = (Long)var6.invoke(var4, var3);
         var7.invoke(var4, var8, var9, var2);
      }
   }
}
