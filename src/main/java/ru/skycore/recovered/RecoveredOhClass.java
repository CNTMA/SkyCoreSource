package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

public final class RecoveredOhClass implements GuiElementRenderState {
   private final ScreenRectangle bounds;
   private final List<GuiElementRenderState> parts;

   public ScreenRectangle scissorArea() {
      return this.parts.getFirst().scissorArea();
   }

   public RenderPipeline pipeline() {
      return this.parts.getFirst().pipeline();
   }

   public ScreenRectangle bounds() {
      return this.bounds;
   }

   public RecoveredOhClass(List<GuiElementRenderState> var1) {
      if (!var1.isEmpty() && var1.getFirst() instanceof RecoveredNuClass var2) {
         int var10 = Integer.MAX_VALUE;
         int var4 = Integer.MAX_VALUE;
         int var5 = Integer.MIN_VALUE;
         int var6 = Integer.MIN_VALUE;

         for (GuiElementRenderState var8 : var1) {
            if (!compatible(var2, var8)) {
               throw new IllegalArgumentException("Incompatible text batch");
            }

            ScreenRectangle var9 = var8.bounds();
            if (var9 != null) {
               var10 = Math.min(var10, var9.left());
               var4 = Math.min(var4, var9.top());
               var5 = Math.max(var5, var9.right());
               var6 = Math.max(var6, var9.bottom());
            }
         }

         this.parts = List.copyOf(var1);
         this.bounds = var10 > var5 ? null : new ScreenRectangle(var10, var4, var5 - var10, var6 - var4);
      } else {
         throw new IllegalArgumentException("Expected text elements");
      }
   }

   public TextureSetup textureSetup() {
      return this.parts.getFirst().textureSetup();
   }

   public void buildVertices(VertexConsumer var1) {
      for (GuiElementRenderState var3 : this.parts) {
         var3.buildVertices(var1);
      }
   }

   public static boolean compatible(RecoveredNuClass var0, GuiElementRenderState var1) {
      return var1 instanceof RecoveredNuClass var2 && var0.font() == var2.font() && Objects.equals(var0.scissorArea(), var2.scissorArea());
   }
}
