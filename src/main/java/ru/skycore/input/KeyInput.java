package ru.skycore.input;

import java.util.Locale;
import org.lwjgl.glfw.GLFW;

public final class KeyInput {
   public static final int MOUSE_BASE = 1000;

   public static boolean isPressed(long var0, int var2) {
      if (var2 < 0) {
         return false;
      } else {
         return var2 >= 1000 ? GLFW.glfwGetMouseButton(var0, var2 - 1000) == 1 : GLFW.glfwGetKey(var0, var2) == 1;
      }
   }

   public static String name(int var0) {
      if (var0 < 0) {
         return "None";
      }

      if (var0 >= 1000) {
         return "M" + (var0 - 1000 + 1);
      }

      if (var0 >= 290 && var0 <= 314) {
         return "F" + (var0 - 290 + 1);
      }

      return switch (var0) {
         case 32 -> "Space";
         case 256 -> "Esc";
         case 257 -> "Enter";
         case 258 -> "Tab";
         case 259 -> "Backspace";
         case 260 -> "Insert";
         case 261 -> "Delete";
         case 262 -> "Right";
         case 263 -> "Left";
         case 264 -> "Down";
         case 265 -> "Up";
         case 266 -> "PageUp";
         case 267 -> "PageDown";
         case 268 -> "Home";
         case 269 -> "End";
         case 280 -> "CapsLock";
         case 281 -> "ScrollLock";
         case 282 -> "NumLock";
         case 283 -> "PrintScreen";
         case 284 -> "Pause";
         case 340 -> "LShift";
         case 341 -> "LCtrl";
         case 342 -> "LAlt";
         case 344 -> "RShift";
         case 345 -> "RCtrl";
         case 346 -> "RAlt";
         default -> {
            if (var0 >= 65 && var0 <= 90) {
               yield Character.toString((char)(65 + var0 - 65));
            } else if (var0 >= 48 && var0 <= 57) {
               yield Character.toString((char)(48 + var0 - 48));
            } else {
               switch (var0) {
                  case 39:
                     yield "'";
                  case 44:
                     yield ",";
                  case 45:
                     yield "-";
                  case 46:
                     yield ".";
                  case 47:
                     yield "/";
                  case 59:
                     yield ";";
                  case 61:
                     yield "=";
                  case 91:
                     yield "[";
                  case 92:
                     yield "\\";
                  case 93:
                     yield "]";
                  case 96:
                     yield "`";
                  default:
                     String var1 = GLFW.glfwGetKeyName(var0, 0);
                     yield var1 == null ? "Key " + var0 : var1.toUpperCase(Locale.ROOT);
               }
            }
         }
      };
   }

   public static int parse(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         String var2 = var1.toUpperCase(Locale.ROOT);
         if (var2.matches("M\\d+")) {
            try {
               int var3 = Integer.parseInt(var2.substring(1)) - 1;
               if (var3 >= 0 && var3 <= 7) {
                  return 1000 + var3;
               }
            } catch (NumberFormatException var7) {
            }
         }

         if (var2.matches("F\\d+")) {
            try {
               int var8 = Integer.parseInt(var2.substring(1));
               if (var8 >= 1 && var8 <= 25) {
                  return 290 + (var8 - 1);
               }
            } catch (NumberFormatException var6) {
            }
         }
         return switch (var2) {
            case "RSHIFT", "RIGHT_SHIFT" -> 344;
            case "LSHIFT", "LEFT_SHIFT", "SHIFT" -> 340;
            case "RCTRL", "RCONTROL", "RIGHT_CONTROL" -> 345;
            case "LCTRL", "LCONTROL", "LEFT_CONTROL", "CTRL", "CONTROL" -> 341;
            case "RALT", "RIGHT_ALT" -> 346;
            case "LALT", "LEFT_ALT", "ALT" -> 342;
            case "SPACE" -> 32;
            case "ENTER", "RETURN" -> 257;
            case "TAB" -> 258;
            case "ESC", "ESCAPE" -> 256;
            case "BACKSPACE", "BACK" -> 259;
            case "DELETE", "DEL" -> 261;
            case "INSERT", "INS" -> 260;
            case "HOME" -> 268;
            case "END" -> 269;
            case "PAGEUP", "PGUP" -> 266;
            case "PAGEDOWN", "PGDN" -> 267;
            case "UP" -> 265;
            case "DOWN" -> 264;
            case "LEFT" -> 263;
            case "RIGHT" -> 262;
            default -> {
               label217: {
                  if (var2.length() == 1) {
                     char var5 = var2.charAt(0);
                     if (var5 >= 'A' && var5 <= 'Z') {
                        yield 65 + (var5 - 'A');
                     }

                     if (var5 >= '0' && var5 <= '9') {
                        yield 48 + (var5 - '0');
                     }
                  }

                  for (int var10 = 32; var10 <= 348; var10++) {
                     if (name(var10).equalsIgnoreCase(var1)) {
                        yield var10;
                     }
                  }

                  yield -1;
               }
            }
         };
      } else {
         return -1;
      }
   }

   private KeyInput() {
   }

   public static boolean isPrimaryMouseButton(int var0) {
      return var0 == 1000 || var0 == 1001;
   }
}
