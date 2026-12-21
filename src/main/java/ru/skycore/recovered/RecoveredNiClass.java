package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.BindGroupLayout.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.Identifier;

public final class RecoveredNiClass {
   private static final BlendFunction ADDITIVE = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE);
   private static final List<RenderPipeline> PIPELINES = new ArrayList<>();
   public static final RecoveredNiClass.Effect DOWN = effect(
      "leee_down", null, new String[]{"inTexture"}, new String[]{"vec2:uOffset", "vec2:uHalfPixel", "vec2:uSize"}
   );
   public static final RecoveredNiClass.Effect UP = effect(
      "leee_up", null, new String[]{"inTexture"}, new String[]{"vec2:uOffset", "vec2:uHalfPixel", "vec2:uSize", "vec3:color"}
   );
   public static final RecoveredNiClass.Effect MASK = effect(
      "leee_mask", null, new String[]{"beforeTexture", "afterTexture", "beforeDepthTexture", "afterDepthTexture"}, new String[]{"int:useColorMask"}
   );
   public static final RecoveredNiClass.Effect FILL = effect(
      "leee_fill",
      BlendFunction.TRANSLUCENT,
      new String[]{"originalTexture", "maskTexture"},
      new String[]{
         "vec3:fillColor",
         "float:fillAlpha",
         "float:shadingStrength",
         "int:keepShading",
         "int:rainbow",
         "float:rainbowTime",
         "float:rainbowSpeed",
         "float:rainbowScale",
         "float:screenH"
      }
   );
   public static final RecoveredNiClass.Effect GLASS = effect(
      "leee_glass", BlendFunction.TRANSLUCENT, new String[]{"SceneSampler", "MaskSampler"}, new String[]{"vec4:GlassColor", "float:Mirror"}
   );
   public static final RecoveredNiClass.Effect PLASMA = effect(
      "leee_plasma", BlendFunction.TRANSLUCENT, new String[]{"MaskSampler"}, new String[]{"vec4:FillColor", "float:Time"}
   );
   public static final RecoveredNiClass.Effect SHADER = effect(
      "leee_shader",
      BlendFunction.TRANSLUCENT,
      new String[]{"sceneTex", "maskTex"},
      new String[]{"vec2:resolution", "float:time", "float:alpha", "float:speed", "vec3:primaryColor", "vec3:accentColor"}
   );
   public static final RecoveredNiClass.Effect GLOW = effect(
      "leee_glow",
      ADDITIVE,
      new String[]{"bloomTexture", "maskTexture", "sceneTexture"},
      new String[]{
         "vec3:glowColor1",
         "vec3:glowColor2",
         "float:exposure",
         "float:saturation",
         "float:time",
         "float:blurSoft",
         "float:rayStrength",
         "vec2:resolution",
         "int:outerOnly",
         "int:colorMode"
      }
   );
   public static final RecoveredNiClass.Effect OUTLINE = effect(
      "leee_outline",
      BlendFunction.TRANSLUCENT,
      new String[]{"inTex", "bloomTex"},
      new String[]{
         "vec2:texelSize",
         "float:width",
         "float:alpha",
         "float:rainbowTime",
         "float:rainbowSpeed",
         "float:rainbowScale",
         "float:screenH",
         "float:saturation",
         "int:colorMode",
         "vec3:solidColor"
      }
   );
   public static final RecoveredNiClass.Effect FLAME_FADE = effect(
      "leee_flame_fade",
      null,
      new String[]{"inTex", "anchorTex"},
      new String[]{"vec2:offset", "vec2:texSize", "float:fade", "float:t", "float:dt", "float:turb", "float:flickAmp"}
   );
   public static final RecoveredNiClass.Effect FLAME_OUTER = effect(
      "leee_flame_outer",
      ADDITIVE,
      new String[]{"bloomTexture", "maskTexture", "sceneTexture"},
      new String[]{"vec3:glowColor1", "vec3:glowColor2", "vec2:resolution", "float:exposure", "float:saturation", "float:time", "int:colorMode"}
   );
   public static final RecoveredNiClass.Effect BLIT = effect("leee_blit", null, new String[]{"inTex"}, new String[0]);
   public static final RecoveredNiClass.Effect FLAME_TRAIL = effect(
      "leee_flame_trail",
      null,
      new String[]{"PrevSampler", "InjectSampler"},
      new String[]{"vec2:TexelSize", "float:Decay", "float:Rise", "float:Time", "float:EmissionFloor", "float:EmissionScale"}
   );
   public static final RecoveredNiClass.Effect FLAME_3 = effect(
      "leee_flame_3",
      ADDITIVE,
      new String[]{"BlurredSampler", "MaskSampler", "SceneSampler"},
      new String[]{"vec4:FlameColor", "vec2:Resolution", "float:Time", "int:ColorMode"}
   );
   public static final RecoveredNiClass.Effect FLAME_4 = effect(
      "leee_flame_4",
      ADDITIVE,
      new String[]{"BlurredSampler", "MaskSampler", "SceneSampler"},
      new String[]{"vec3:FlameColor", "vec2:Resolution", "float:RayStrength", "float:Softness", "float:Time", "int:ColorMode"}
   );
   public static final RecoveredNiClass.Effect ADD_BLIT = effect("leee_blit", ADDITIVE, new String[]{"inTex"}, new String[0]);

   private static RecoveredNiClass.Effect effect(String var0, BlendFunction var1, String[] var2, String[] var3) {
      Builder var4 = BindGroupLayout.builder();

      for (String var8 : var2) {
         var4.withSampler(var8);
      }

      if (var3.length != 0) {
         var4.withUniform("HandsData", UniformType.UNIFORM_BUFFER);
      }

      String var12 = var0 + (var1 == ADDITIVE && var0.equals("leee_blit") ? "_add" : "");
      RenderPipeline var13 = RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:pipeline/hands/" + var12))
         .withVertexShader(Identifier.parse("skycore:post/hands/leee_fullscreen"))
         .withFragmentShader(Identifier.parse("skycore:post/hands/" + var0))
         .withBindGroupLayout(var4.build())
         .withColorTargetState(var1 == null ? ColorTargetState.DEFAULT : new ColorTargetState(var1))
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(false)
         .build();
      PIPELINES.add(var13);
      return new RecoveredNiClass.Effect(var13, var2, var3);
   }

   private RecoveredNiClass() {
   }

   public static List<RenderPipeline> all() {
      return List.copyOf(PIPELINES);
   }

   public record Effect(RenderPipeline pipeline, String[] samplers, String[] uniforms) {
      public Effect {
      }
   }
}
