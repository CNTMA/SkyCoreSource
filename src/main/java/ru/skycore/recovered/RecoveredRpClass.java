package ru.skycore.recovered;

import com.adl.nativeprotect.User;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.glfw.GLFWImage.Buffer;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.SharedLibrary;
import org.lwjgl.system.windows.WindowsLibrary;

public final class RecoveredRpClass {
   private static long styledWindow;
   private static long titleWindow;
   private static long dwmSetWindowAttribute;
   private static SharedLibrary dwmLibrary;
   private static String appliedTitle;
   private static final String ICON_RESOURCE = "/assets/skycore/textures/window-icon.png";
   private static long iconWindow;
   private static boolean dwmResolved;
   private static final int[] ICON_SIZES = new int[]{16, 32, 48, 256};
   private static final int DWMWA_USE_IMMERSIVE_DARK_MODE = 20;
   private static final int DWMWA_USE_IMMERSIVE_DARK_MODE_OLD = 19;

   private static int setDwmAttribute(long var0, int var2, int var3) {
      MemoryStack var4 = MemoryStack.stackPush();

      int var6;
      try {
         IntBuffer var5 = var4.ints(var3);
         var6 = JNI.callPPPI(var0, (long)var2, MemoryUtil.memAddress(var5), 4, dwmSetWindowAttribute);
      } catch (Throwable var11) {
         if (var4 != null) {
            try {
               var4.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (var4 != null) {
         var4.close();
      }

      return var6;
   }

   private static String apiUsername() {
      try {
         String var0 = User.getInstance().profile("username");
         if (var0 != null && !var0.isBlank()) {
            return var0.trim();
         }
      } catch (Throwable var1) {
      }

      return "Unknown";
   }

   private static synchronized void resolveDwm() {
      if (!dwmResolved) {
         dwmResolved = true;

         try {
            dwmLibrary = new WindowsLibrary("dwmapi.dll");
            dwmSetWindowAttribute = dwmLibrary.getFunctionAddress("DwmSetWindowAttribute");
         } catch (Throwable var4) {
            dwmSetWindowAttribute = 0L;
         }
      }
   }

   private static synchronized void applyWindowIcon(long var0) {
      if (var0 != 0L && iconWindow != var0) {
         ByteBuffer var2 = null;
         ByteBuffer var3 = null;
         ByteBuffer[] var4 = new ByteBuffer[ICON_SIZES.length];
         iconWindow = var0;

         try {
            try (InputStream var5 = RecoveredRpClass.class.getResourceAsStream("/assets/skycore/textures/window-icon.png")) {
               if (var5 != null) {
                  byte[] var6 = var5.readAllBytes();
                  var2 = MemoryUtil.memAlloc(var6.length);
                  var2.put(var6).flip();
                  MemoryStack var7 = MemoryStack.stackPush();

                  label288: {
                     try {
                        IntBuffer var8 = var7.mallocInt(1);
                        IntBuffer var9 = var7.mallocInt(1);
                        IntBuffer var10 = var7.mallocInt(1);
                        var3 = STBImage.stbi_load_from_memory(var2, var8, var9, var10, 4);
                        if (var3 != null) {
                           Buffer var11 = GLFWImage.malloc(ICON_SIZES.length, var7);

                           for (int var12 = 0; var12 < ICON_SIZES.length; var12++) {
                              int var13 = ICON_SIZES[var12];
                              var4[var12] = resizeIcon(var3, var8.get(0), var9.get(0), var13);
                              ((GLFWImage)var11.get(var12)).width(var13).height(var13).pixels(var4[var12]);
                           }

                           GLFW.glfwSetWindowIcon(var0, var11);
                           break label288;
                        }
                     } catch (Throwable var28) {
                        if (var7 != null) {
                           try {
                              var7.close();
                           } catch (Throwable var27) {
                              var28.addSuppressed(var27);
                           }
                        }

                        throw var28;
                     }

                     if (var7 != null) {
                        var7.close();
                     }

                     return;
                  }

                  if (var7 != null) {
                     var7.close();
                  }

                  return;
               }
            } catch (Throwable var29) {
            }
         } finally {
            for (ByteBuffer var19 : var4) {
               if (var19 != null) {
                  MemoryUtil.memFree(var19);
               }
            }

            if (var3 != null) {
               STBImage.stbi_image_free(var3);
            }

            if (var2 != null) {
               MemoryUtil.memFree(var2);
            }
         }
      }
   }

   private static void applyWindows11TitleBar(long var0) {
      if (var0 != 0L && styledWindow != var0 && Platform.get() == Platform.WINDOWS) {
         styledWindow = var0;

         try {
            resolveDwm();
            if (dwmSetWindowAttribute == 0L) {
               return;
            }

            long var2 = GLFWNativeWin32.glfwGetWin32Window(var0);
            if (var2 == 0L) {
               return;
            }

            if (setDwmAttribute(var2, 20, 1) != 0) {
               setDwmAttribute(var2, 19, 1);
            }
         } catch (Throwable var4) {
         }
      }
   }

   private RecoveredRpClass() {
   }

   public static ByteBuffer resizeIcon(ByteBuffer var0, int var1, int var2, int var3) {
      ByteBuffer var4 = MemoryUtil.memAlloc(var3 * var3 * 4);

      try {
         if (STBImageResize.stbir_resize_uint8_linear(var0, var1, var2, 0, var4, var3, var3, 0, 4) == null) {
            throw new IllegalStateException("Failed to resize the window icon");
         } else {
            return var4;
         }
      } catch (Throwable var9) {
         MemoryUtil.memFree(var4);
         throw var9;
      }
   }

   public static void apply(Minecraft var0) {
      if (var0 != null && var0.getWindow() != null) {
         long var1 = var0.getWindow().handle();
         String var3 = "by any " + apiUsername();
         if (titleWindow != var1 || !var3.equals(appliedTitle)) {
            var0.getWindow().setTitle(var3);
            titleWindow = var1;
            appliedTitle = var3;
         }

         applyWindows11TitleBar(var1);
         applyWindowIcon(var1);
      }
   }
}
