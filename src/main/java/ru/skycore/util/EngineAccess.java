package ru.skycore.util;

import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display.TextDisplay;

public final class EngineAccess {
   private EngineAccess() {
   }

   public static Component text(TextDisplay display) {
      try {
         Method method = TextDisplay.class.getDeclaredMethod("getText");
         method.setAccessible(true);
         return (Component)method.invoke(display);
      } catch (ReflectiveOperationException error) {
         throw new IllegalStateException("Minecraft 26.2 TextDisplay.getText is unavailable", error);
      }
   }

   public static Snippet guiSnippet() {
      return snippet("GUI_SNIPPET");
   }

   public static Snippet guiTexturedSnippet() {
      return snippet("GUI_TEXTURED_SNIPPET");
   }

   private static Snippet snippet(String name) {
      try {
         Field field = RenderPipelines.class.getDeclaredField(name);
         field.setAccessible(true);
         return (Snippet)field.get(null);
      } catch (ReflectiveOperationException error) {
         throw new IllegalStateException("Minecraft 26.2 RenderPipelines." + name + " is unavailable", error);
      }
   }
}
