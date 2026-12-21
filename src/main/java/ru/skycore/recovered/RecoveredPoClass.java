package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

public final class RecoveredPoClass {
   private static long lastCheckTime;
   private static long lastMonitorHandle;
   private static final long CHECK_INTERVAL_NS = 1000000000L;
   private static int lastRefreshRate = 60;

   private RecoveredPoClass() {
   }

   private static int refreshRateFromMonitor(long var0) {
      GLFWVidMode var2 = GLFW.glfwGetVideoMode(var0);
      return var2 != null ? var2.refreshRate() : 60;
   }

   private static long monitorFromWindowPosition(long var0, int var2, int var3) {
      int[] var4 = new int[1];
      int[] var5 = new int[1];
      GLFW.glfwGetWindowPos(var0, var4, var5);
      int var6 = var4[0] + var2 / 2;
      int var7 = var5[0] + var3 / 2;
      long var8 = GLFW.glfwGetPrimaryMonitor();
      PointerBuffer var10 = GLFW.glfwGetMonitors();
      if (var10 != null) {
         for (int var11 = 0; var11 < var10.limit(); var11++) {
            long var12 = var10.get(var11);
            int[] var14 = new int[1];
            int[] var15 = new int[1];
            GLFW.glfwGetMonitorPos(var12, var14, var15);
            GLFWVidMode var16 = GLFW.glfwGetVideoMode(var12);
            if (var16 != null && var6 >= var14[0] && var6 < var14[0] + var16.width() && var7 >= var15[0] && var7 < var15[0] + var16.height()) {
               var8 = var12;
               break;
            }
         }
      }

      return var8;
   }

   public static int getRefreshRate() {
      return 60;
   }

   public static void updateDisplayInfo() {
      long var0 = System.nanoTime();
      if (var0 - lastCheckTime >= 1000000000L) {
         lastCheckTime = var0;
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null && var2.getWindow() != null) {
            long var3 = var2.getWindow().handle();
            long var5 = GLFW.glfwGetWindowMonitor(var3);
            if (var5 == 0L) {
               var5 = monitorFromWindowPosition(var3, var2.getWindow().getWidth(), var2.getWindow().getHeight());
            }

            if (var5 != lastMonitorHandle) {
               lastRefreshRate = refreshRateFromMonitor(var5);
               lastMonitorHandle = var5;
            }
         }
      }
   }
}
