package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import ru.skycore.util.EngineAccess;

public final class RecoveredNqClass {
   public static final RenderPipeline RECT = builder("rect", "rect", false).build();
   public static final RenderPipeline RING = builder("ring", "ring", false).build();
   public static final RenderPipeline TEXT = builder("text", "text", true).build();
   public static final RenderPipeline TEXTURE = builder("texture", "texture", true).build();
   public static final RenderPipeline SKYCORE_TAG_RECT = builder("skycore_tag_rect", "rect", false)
      .withFragmentShader(Identifier.parse("skycore:core/skycore_tag_rect"))
      .build();
   public static final RenderPipeline SKYCORE_TAG_HEAD = builder("skycore_tag_head", "texture", true)
      .withFragmentShader(Identifier.parse("skycore:core/skycore_tag_head"))
      .build();
   public static final RenderPipeline TEXTURE_TRIANGLES = triangleBuilder("texture_triangles", "texture", true).build();
   public static final RenderPipeline GLASS_SHADOW = builder("glass_shadow", "rect", false).build();
   public static final RenderPipeline BLUR_RECT = builder("blur_rect", "blur_rect", true).build();
   public static final RenderPipeline MATTE_BLUR_RECT = builder("matte_blur_rect", "blur_rect", true).build();
   public static final RenderPipeline COLOR_GRID = builder("color_grid", "color_grid", true).build();
   public static final RenderPipeline MENU_BACKGROUND = builder("menu_background", "menu_background", false).build();
   private static final BindGroupLayout GUI_BLUR_LAYOUT = BindGroupLayout.builder()
      .withSampler("CurrentInput")
      .withUniform("GuiKawaseUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   public static final RenderPipeline GUI_BLUR_DOWN = blurBuilder("gui_blur_down", "gui_kawase_down").build();
   public static final RenderPipeline GUI_BLUR_UP = blurBuilder("gui_blur_up", "gui_kawase_up").build();
   public static final RenderPipeline GUI_MATTE_BLUR_DOWN = blurBuilder("gui_matte_blur_down", "matte_kawase_down").build();
   public static final RenderPipeline GUI_MATTE_BLUR_UP = blurBuilder("gui_matte_blur_up", "matte_kawase_up").build();
   private static final RenderPipeline[] ITEM_DOWNSCALE = new RenderPipeline[]{
      itemDownscalePipeline(1),
      itemDownscalePipeline(2),
      itemDownscalePipeline(3),
      itemDownscalePipeline(4),
      itemDownscalePipeline(5),
      itemDownscalePipeline(6),
      itemDownscalePipeline(7),
      itemDownscalePipeline(8)
   };

   private static Builder triangleBuilder(String var0, String var1, boolean var2) {
      return uiBuilder(var0, var1, var2, PrimitiveTopology.TRIANGLES);
   }

   private static Builder builder(String var0, String var1, boolean var2) {
      return uiBuilder(var0, var1, var2, PrimitiveTopology.QUADS);
   }

   public static RenderPipeline itemDownscale(int var0) {
      return ITEM_DOWNSCALE[Math.clamp(var0, 1, ITEM_DOWNSCALE.length) - 1];
   }

   public static RenderPipeline[] itemDownscaleVariants() {
      return (RenderPipeline[])ITEM_DOWNSCALE.clone();
   }

   private static RenderPipeline itemDownscalePipeline(int var0) {
      return RenderPipeline.builder(new Snippet[]{EngineAccess.guiTexturedSnippet()})
         .withLocation(Identifier.parse("skycore:gui/item_downscale_" + var0))
         .withVertexShader(Identifier.parse("skycore:core/item_downscale"))
         .withFragmentShader(Identifier.parse("skycore:core/item_downscale"))
         .withShaderDefine("TEXEL_SIZE", var0)
         .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
         .build();
   }

   private RecoveredNqClass() {
   }

   private static Builder blurBuilder(String var0, String var1) {
      return RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:gui/" + var0))
         .withVertexShader(Identifier.parse("skycore:post/blurs/kawase_common"))
         .withFragmentShader(Identifier.parse("skycore:post/blurs/" + var1))
         .withBindGroupLayout(GUI_BLUR_LAYOUT)
         .withColorTargetState(ColorTargetState.DEFAULT)
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(false);
   }

   private static Builder uiBuilder(String var0, String var1, boolean var2, PrimitiveTopology var3) {
      Builder var4 = RenderPipeline.builder(new Snippet[]{EngineAccess.guiSnippet()})
         .withLocation(Identifier.parse("skycore:gui/" + var0))
         .withVertexShader(Identifier.parse("skycore:core/" + var1))
         .withFragmentShader(Identifier.parse("skycore:core/" + var1))
         .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
         .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
         .withVertexBinding(0, RecoveredNrClass.UI)
         .withPrimitiveTopology(var3)
         .withCull(false);
      if (var2) {
         var4.withBindGroupLayout(BindGroupLayouts.SAMPLER0);
      }

      return var4;
   }
}
