package com.adl.nativeprotect;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class NativeLoader {
   private static final String FALLBACK_LOAD_CODE = "P100";
   private static final String FALLBACK_BIND_CODE = "P400";
   private static final String FALLBACK_DIR = ".cache-layout";
   private static final Set<String> LOADED = ConcurrentHashMap.newKeySet();
   private static final Set<String> NATIVE_FILE_LOADED = ConcurrentHashMap.newKeySet();
   private static final ClassValue<ConcurrentHashMap<Long, NativeLoader.SiteCell>> INDY_SITES = new ClassValue<ConcurrentHashMap<Long, NativeLoader.SiteCell>>() {
      protected ConcurrentHashMap<Long, NativeLoader.SiteCell> computeValue(Class<?> var1) {
         return new ConcurrentHashMap<>();
      }
   };
   private static final Object NULL_CONSTANT = new Object();
   private static final ClassValue<ConcurrentHashMap<Integer, NativeLoader.ConstantCell>> NATIVE_CONSTANTS = new ClassValue<ConcurrentHashMap<Integer, NativeLoader.ConstantCell>>() {
      protected ConcurrentHashMap<Integer, NativeLoader.ConstantCell> computeValue(Class<?> var1) {
         return new ConcurrentHashMap<>();
      }
   };

   private NativeLoader() {
   }

   public static synchronized void loadLibraryFromJar(String var0) {
      String var1 = System.mapLibraryName(Objects.requireNonNull(var0, "libraryBaseName"));
      loadFromJar("/native/" + var1);
   }

   public static synchronized void loadFromJar(String var0) {
      Objects.requireNonNull(var0, "resourcePath");
      if (!LOADED.contains(var0)) {
         String var1 = System.getProperty("rt.cfg.npath");
         if (var1 != null && !var1.isEmpty()) {
            try {
               if (!NATIVE_FILE_LOADED.contains(var1)) {
                  System.load(var1);
                  NATIVE_FILE_LOADED.add(var1);
               }

               LOADED.add(var0);
            } catch (UnsatisfiedLinkError var9) {
               throw fail("Protected component couldn't be loaded.", "P100", var9);
            }
         } else {
            try (InputStream var2 = NativeLoader.class.getResourceAsStream(var0)) {
               if (var2 == null) {
                  throw fail("Protected component couldn't be loaded.", "P100", null);
               }

               String var3 = Path.of(var0).getFileName().toString();
               String var4 = var3;
               int var5 = var3.lastIndexOf(46);
               if (var5 > 0) {
                  var4 = var3.substring(0, var5);
               }

               if (var4.length() < 3) {
                  var4 = "ntl" + var4;
               }

               String var6 = var5 > 0 ? var3.substring(var5) : null;
               Path var7 = createExtractPath(var4, var6);
               var7.toFile().deleteOnExit();
               Files.copy(var2, var7, StandardCopyOption.REPLACE_EXISTING);
               System.load(var7.toAbsolutePath().toString());
               LOADED.add(var0);
            } catch (UnsatisfiedLinkError var11) {
               throw fail("Protected component couldn't be loaded.", "P100", var11);
            } catch (IOException var12) {
               throw fail("Protected component couldn't be loaded.", "P100", var12);
            }
         }
      }
   }

   public static void ensureNativeClassInitialized(String var0, String var1, Class<?> var2) {
   }

   private static IllegalStateException fail(String var0, String var1, Throwable var2) {
      String var3 = sanitizeSupportCode(var1);
      String var4 = var0 + " Support code: " + var3 + ".";
      System.err.println("[adl-native] " + var4);
      return var2 != null ? new IllegalStateException(var4, var2) : new IllegalStateException(var4);
   }

   private static String sanitizeSupportCode(String var0) {
      if (var0 == null) {
         return "P000";
      }

      String var1 = var0.trim();
      if (!var1.isEmpty() && var1.length() <= 16) {
         for (int var2 = 0; var2 < var1.length(); var2++) {
            char var3 = var1.charAt(var2);
            if ((var3 < 'A' || var3 > 'Z') && (var3 < '0' || var3 > '9')) {
               return "P000";
            }
         }

         return var1;
      } else {
         return "P000";
      }
   }

   private static Path createExtractPath(String var0, String var1) throws IOException {
      try {
         return Files.createTempFile(var0, var1);
      } catch (IOException var11) {
         IOException var3 = var11;
         Path[] var4 = new Path[]{
            Path.of(System.getProperty("user.home")).resolve(".cache-layout"), Path.of(System.getProperty("user.dir")).resolve(".cache-layout")
         };

         for (Path var8 : var4) {
            try {
               Files.createDirectories(var8);
               return Files.createTempFile(var8, var0, var1);
            } catch (IOException var10) {
               var3 = var10;
            }
         }

         throw var3;
      }
   }

   private static ClassLoader resolveCallerLoader(Class<?> var0) {
      ClassLoader var1 = var0 != null ? var0.getClassLoader() : null;
      if (var1 == null) {
         var1 = Thread.currentThread().getContextClassLoader();
      }

      if (var1 == null) {
         var1 = NativeLoader.class.getClassLoader();
      }

      return var1;
   }

   public static Object bootstrapLambda(
      Class<?> var0,
      long var1,
      String var3,
      String var4,
      String var5,
      int var6,
      String var7,
      String var8,
      String var9,
      String var10,
      int var11,
      String[] var12,
      String[] var13,
      Object[] var14
   ) throws Throwable {
      Objects.requireNonNull(var0, "callerClass");
      NativeLoader.SiteCell var15 = INDY_SITES.get(var0).computeIfAbsent(var1, var0x -> new NativeLoader.SiteCell());
      CallSite var43;
      synchronized (var15) {
         if (var15.failure != null) {
            throw var15.failure;
         }

         if (var15.resolving) {
            throw new BootstrapMethodError("Recursive invokedynamic linking");
         }

         if (var15.value == null) {
            var15.resolving = true;

            try {
               Objects.requireNonNull(var0, "callerClass");
               ClassLoader var18 = resolveCallerLoader(var0);
               Class var19 = Class.forName(var7.replace('/', '.'), false, var18);
               Lookup var20 = MethodHandles.privateLookupIn(var0, MethodHandles.lookup());
               MethodType var21 = MethodType.fromMethodDescriptorString(var4, var18);
               MethodType var22 = MethodType.fromMethodDescriptorString(var5, var18);
               MethodType var23 = MethodType.fromMethodDescriptorString(var10, var18);
               MethodHandle var24 = resolveMethodHandle(var20, var0, var19, var6, var8, var9);
               if (var11 != 0 || var12 != null && var12.length != 0 || var13 != null && var13.length != 0) {
                  int var25 = var12 != null ? var12.length : 0;
                  int var26 = var13 != null ? var13.length : 0;
                  boolean var27 = (var11 & 2) != 0;
                  boolean var28 = (var11 & 4) != 0;
                  Object[] var29 = new Object[4 + (var27 ? 1 + var25 : 0) + (var28 ? 1 + var26 : 0)];
                  int var30 = 0;
                  var29[var30++] = var22;
                  var29[var30++] = var24;
                  var29[var30++] = var23;
                  var29[var30++] = var11;
                  if (var27) {
                     var29[var30++] = var25;

                     for (String var34 : var12) {
                        var29[var30++] = Class.forName(var34.replace('/', '.'), false, var18);
                     }
                  }

                  if (var28) {
                     var29[var30++] = var26;

                     for (String var52 : var13) {
                        var29[var30++] = MethodType.fromMethodDescriptorString(var52, var18);
                     }
                  }

                  var43 = LambdaMetafactory.altMetafactory(var20, var3, var21, var29);
               } else {
                  var43 = LambdaMetafactory.metafactory(var20, var3, var21, var22, var24, var23);
               }

               var15.value = var43;
            } catch (Throwable var40) {
               var15.failure = var40 instanceof Error ? var40 : new BootstrapMethodError("Native invokedynamic linking failed", var40);
               throw var15.failure;
            } finally {
               var15.resolving = false;
            }
         }

         var43 = var15.value;
      }

      Object[] var17 = var14 != null ? var14 : new Object[0];
      return var43.getTarget().invokeWithArguments(var17);
   }

   public static Object bootstrapInvokeDynamic(
      Class<?> var0,
      long var1,
      String var3,
      String var4,
      int var5,
      String var6,
      String var7,
      String var8,
      int[] var9,
      long[] var10,
      String[] var11,
      String[] var12,
      String[] var13,
      Object[] var14
   ) throws Throwable {
      Objects.requireNonNull(var0, "callerClass");
      NativeLoader.SiteCell var15 = INDY_SITES.get(var0).computeIfAbsent(var1, var0x -> new NativeLoader.SiteCell());
      CallSite var34;
      synchronized (var15) {
         if (var15.failure != null) {
            throw var15.failure;
         }

         if (var15.resolving) {
            throw new BootstrapMethodError("Recursive invokedynamic linking");
         }

         if (var15.value == null) {
            var15.resolving = true;

            try {
               Objects.requireNonNull(var0, "callerClass");
               ClassLoader var18 = resolveCallerLoader(var0);
               Lookup var19 = MethodHandles.privateLookupIn(var0, MethodHandles.lookup());
               MethodType var20 = MethodType.fromMethodDescriptorString(var4, var18);
               Class var21 = Class.forName(var6.replace('/', '.'), false, var18);
               MethodHandle var22 = resolveMethodHandle(var19, var0, var21, var5, var7, var8);
               int var23 = var9 != null ? var9.length : 0;
               Object[] var24 = new Object[3 + var23];
               var24[0] = var19;
               var24[1] = var3;
               var24[2] = var20;

               for (int var25 = 0; var25 < var23; var25++) {
                  var24[3 + var25] = decodeBootstrapArg(
                     var18,
                     var19,
                     var0,
                     var9[var25],
                     var10 != null && var25 < var10.length ? var10[var25] : 0L,
                     var11 != null && var25 < var11.length ? var11[var25] : "",
                     var12 != null && var25 < var12.length ? var12[var25] : "",
                     var13 != null && var25 < var13.length ? var13[var25] : ""
                  );
               }

               Object var35 = var22.invokeWithArguments(var24);
               if (!(var35 instanceof CallSite) || !((CallSite)var35).type().equals(var20)) {
                  throw new BootstrapMethodError("Invalid invokedynamic CallSite/type");
               }

               var34 = (CallSite)var35;
               var15.value = var34;
            } catch (Throwable var31) {
               var15.failure = var31 instanceof Error ? var31 : new BootstrapMethodError("Native invokedynamic linking failed", var31);
               throw var15.failure;
            } finally {
               var15.resolving = false;
            }
         }

         var34 = var15.value;
      }

      Object[] var17 = var14 != null ? var14 : new Object[0];
      return var34.getTarget().invokeWithArguments(var17);
   }

   private static Object decodeBootstrapArg(ClassLoader var0, Lookup var1, Class<?> var2, int var3, long var4, String var6, String var7, String var8) throws Throwable {
      switch (var3) {
         case 1:
            return var6;
         case 2:
            return Class.forName(var6.replace('/', '.'), false, var0);
         case 3:
            return (int)var4;
         case 4:
            return var4;
         case 5:
            return Float.intBitsToFloat((int)var4);
         case 6:
            return Double.longBitsToDouble(var4);
         case 7:
            return MethodType.fromMethodDescriptorString(var6, var0);
         case 8:
            return resolveMethodHandle(var1, var2, Class.forName(var6.replace('/', '.'), false, var0), (int)var4, var7, var8);
         case 9:
            return resolveNativeConstant(var2, (int)var4, var6);
         default:
            throw new IllegalStateException("Unsupported bootstrap arg tag: " + var3);
      }
   }

   public static Object resolveNativeConstant(Class<?> var0, int var1, String var2) throws Throwable {
      byte[] var3 = Base64.getDecoder().decode(var2);
      DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var3));
      NativeLoader.ConstantNode var5 = readConstantNode(var4, 0);
      if (var5.index == var1 && var4.available() == 0) {
         return resolveConstantNode(var0, var5);
      } else {
         throw new LinkageError("Invalid native constant metadata");
      }
   }

   private static String constantText(DataInputStream var0) throws IOException {
      int var1 = var0.readInt();
      if (var1 >= 0 && var1 <= var0.available()) {
         return new String(var0.readNBytes(var1), StandardCharsets.UTF_8);
      } else {
         throw new IOException("Invalid constant string length");
      }
   }

   private static NativeLoader.ConstantNode readConstantNode(DataInputStream var0, int var1) throws IOException {
      if (var1 > 64) {
         throw new IOException("Deep constant graph");
      }

      NativeLoader.ConstantNode var2 = new NativeLoader.ConstantNode();
      var2.index = var0.readUnsignedShort();
      var2.tag = var0.readUnsignedByte();
      switch (var2.tag) {
         case 3:
         case 4:
            var2.bits = var0.readInt();
            break;
         case 5:
         case 6:
            var2.bits = var0.readLong();
            break;
         case 7:
         case 8:
         case 16:
            var2.a = constantText(var0);
            break;
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         default:
            throw new IOException("Unsupported constant tag " + var2.tag);
         case 15:
            var2.kind = var0.readUnsignedByte();
            var2.a = constantText(var0);
            var2.b = constantText(var0);
            var2.c = constantText(var0);
            break;
         case 17:
            var2.a = constantText(var0);
            var2.b = constantText(var0);
            var2.handle = readConstantNode(var0, var1 + 1);
            var2.args = new NativeLoader.ConstantNode[var0.readUnsignedShort()];

            for (int var3 = 0; var3 < var2.args.length; var3++) {
               var2.args[var3] = readConstantNode(var0, var1 + 1);
            }
      }

      return var2;
   }

   private static Object resolveConstantNode(Class<?> var0, NativeLoader.ConstantNode var1) throws Throwable {
      NativeLoader.ConstantCell var2 = NATIVE_CONSTANTS.get(var0).computeIfAbsent(var1.index, var0x -> new NativeLoader.ConstantCell());
      synchronized (var2) {
         if (var2.failure != null) {
            throw var2.failure;
         }

         if (var2.value != null) {
            return var2.value == NULL_CONSTANT ? null : var2.value;
         }

         if (var2.resolving) {
            throw new BootstrapMethodError("Recursive dynamic constant");
         }

         var2.resolving = true;

         Lookup var20;
         try {
            Object var19;
            label137: {
               ClassLoader var4 = var0.getClassLoader();
               Class var7;
               Object[] var8;
               int var9;
               switch (var1.tag) {
                  case 3:
                     var19 = (int)var1.bits;
                     break label137;
                  case 4:
                     var19 = Float.intBitsToFloat((int)var1.bits);
                     break label137;
                  case 5:
                     var19 = var1.bits;
                     break label137;
                  case 6:
                     var19 = Double.longBitsToDouble(var1.bits);
                     break label137;
                  case 7:
                     var19 = Class.forName(var1.a.replace('/', '.'), false, var4);
                     break label137;
                  case 8:
                     var19 = var1.a.intern();
                     break label137;
                  case 9:
                  case 10:
                  case 11:
                  case 12:
                  case 13:
                  case 14:
                  default:
                     throw new LinkageError("Unknown native constant tag");
                  case 15:
                     var19 = resolveMethodHandle(
                        MethodHandles.privateLookupIn(var0, MethodHandles.lookup()),
                        var0,
                        Class.forName(var1.a.replace('/', '.'), false, var4),
                        var1.kind,
                        var1.b,
                        var1.c
                     );
                     break label137;
                  case 16:
                     var19 = MethodType.fromMethodDescriptorString(var1.a, var4);
                     break label137;
                  case 17:
                     var20 = MethodHandles.privateLookupIn(var0, MethodHandles.lookup());
                     var7 = fieldTypeFromDesc(var1.b, var4);
                     var8 = new Object[3 + var1.args.length];
                     var8[0] = var20;
                     var8[1] = var1.a;
                     var8[2] = var7;
                     var9 = 0;
               }

               while (var9 < var1.args.length) {
                  var8[3 + var9] = resolveConstantNode(var0, var1.args[var9]);
                  var9++;
               }

               var19 = ((MethodHandle)resolveConstantNode(var0, var1.handle)).invokeWithArguments(var8);
               var19 = (Object)MethodHandles.identity(var7).invoke((Object)var19);
            }

            var2.value = var19 == null ? NULL_CONSTANT : var19;
            var20 = (Lookup)var19;
         } catch (Throwable var15) {
            Throwable var5;
            if (var15 instanceof Error) {
               var5 = var15;
            } else if (var1.tag == 17) {
               var5 = new BootstrapMethodError("Native dynamic constant failed", var15);
            } else {
               var5 = new LinkageError("Native constant resolution failed", var15);
            }

            var2.failure = var5;
            throw var5;
         } finally {
            var2.resolving = false;
         }

         return var20;
      }
   }

   private static MethodHandle resolveMethodHandle(Lookup var0, Class<?> var1, Class<?> var2, int var3, String var4, String var5) throws NoSuchMethodException, NoSuchFieldException, IllegalAccessException, ClassNotFoundException {
      switch (var3) {
         case 1:
            return var0.findGetter(var2, var4, fieldTypeFromDesc(var5, var2.getClassLoader()));
         case 2:
            return var0.findStaticGetter(var2, var4, fieldTypeFromDesc(var5, var2.getClassLoader()));
         case 3:
            return var0.findSetter(var2, var4, fieldTypeFromDesc(var5, var2.getClassLoader()));
         case 4:
            return var0.findStaticSetter(var2, var4, fieldTypeFromDesc(var5, var2.getClassLoader()));
         case 5:
         case 9:
            return var0.findVirtual(var2, var4, MethodType.fromMethodDescriptorString(var5, var2.getClassLoader()));
         case 6:
            return var0.findStatic(var2, var4, MethodType.fromMethodDescriptorString(var5, var2.getClassLoader()));
         case 7:
            return var0.findSpecial(var2, var4, MethodType.fromMethodDescriptorString(var5, var2.getClassLoader()), var1);
         case 8:
            return var0.findConstructor(var2, MethodType.fromMethodDescriptorString(var5, var2.getClassLoader()));
         default:
            throw new IllegalStateException("Unsupported method handle kind: " + var3);
      }
   }

   private static Class<?> fieldTypeFromDesc(String var0, ClassLoader var1) {
      return MethodType.fromMethodDescriptorString("()" + var0, var1).returnType();
   }

   private static final class ConstantCell {
      Object value;
      Throwable failure;
      boolean resolving;

      private ConstantCell() {
      }
   }

   private static final class ConstantNode {
      int index;
      int tag;
      int kind;
      long bits;
      String a;
      String b;
      String c;
      NativeLoader.ConstantNode handle;
      NativeLoader.ConstantNode[] args;

      private ConstantNode() {
      }
   }

   private static final class SiteCell {
      CallSite value;
      Throwable failure;
      boolean resolving;

      private SiteCell() {
      }
   }
}
