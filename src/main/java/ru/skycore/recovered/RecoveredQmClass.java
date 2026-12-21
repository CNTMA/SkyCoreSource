package ru.skycore.recovered;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.Optional;
import net.minecraft.resources.Identifier;

public final class RecoveredQmClass {
   private static final BindGroupLayout WORLD_SKY_CLOUDS_LAYOUT = BindGroupLayout.builder()
      .withSampler("DepthSampler")
      .withUniform("WorldSkyUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final BindGroupLayout WORLD_SKY_LAYOUT = BindGroupLayout.builder()
      .withSampler("DepthSampler")
      .withSampler("CloudSampler")
      .withUniform("WorldSkyUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final BindGroupLayout SATURATION_LAYOUT = BindGroupLayout.builder()
      .withSampler("SceneSampler")
      .withUniform("SaturationUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   public static final GpuFormat SKY_CLOUDS_FORMAT = GpuFormat.RGBA16_FLOAT;
   public static final GpuFormat EFFECT_FORMAT = GpuFormat.RGBA8_UNORM;
   public static final RenderPipeline WORLD_SKY_CLOUDS_DEEP_SPACE = skyCloudsPipeline("sky_clouds_deep_space", "skycore:world/sky/clouds_deep_space");
   public static final RenderPipeline WORLD_SKY_CLOUDS_NEBULA = skyCloudsPipeline("sky_clouds_nebula", "skycore:world/sky/clouds_nebula");
   public static final RenderPipeline WORLD_SKY_CLOUDS_PLASMA = skyCloudsPipeline("sky_clouds_plasma", "skycore:world/sky/clouds_plasma");
   public static final RenderPipeline WORLD_SKY_CLOUDS_VOLUMETRIC = skyCloudsPipeline("sky_clouds_volumetric", "skycore:world/sky/clouds_volumetric");
   public static final RenderPipeline WORLD_SKY_DEEP_SPACE = worldPostPipeline("sky_deep_space", "skycore:world/sky/deep_space", WORLD_SKY_LAYOUT);
   public static final RenderPipeline WORLD_SKY_NEBULA = worldPostPipeline("sky_nebula", "skycore:world/sky/nebula", WORLD_SKY_LAYOUT);
   public static final RenderPipeline WORLD_SKY_PLASMA = worldPostPipeline("sky_plasma", "skycore:world/sky/plasma", WORLD_SKY_LAYOUT);
   public static final RenderPipeline WORLD_SKY_VOLUMETRIC_CLOUDS = worldPostPipeline(
      "sky_volumetric_clouds", "skycore:world/sky/volumetric_clouds", WORLD_SKY_LAYOUT
   );
   public static final RenderPipeline WORLD_SKY_SIYANIE = worldPostPipeline("sky_siyanie", "skycore:world/sky/siyanie", WORLD_SKY_CLOUDS_LAYOUT);
   public static final RenderPipeline WORLD_SATURATION = worldPostPipeline("saturation", "skycore:post/world_saturation", SATURATION_LAYOUT);

   private static RenderPipeline worldPostPipeline(String var0, String var1, BindGroupLayout var2) {
      return RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:pipeline/world/" + var0))
         .withVertexShader(Identifier.parse("skycore:post/blurs/kawase_common"))
         .withFragmentShader(Identifier.parse(var1))
         .withBindGroupLayout(var2)
         .withColorTargetState(ColorTargetState.DEFAULT)
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(false)
         .build();
   }

   public static RenderPipeline[] all() {
      return new RenderPipeline[]{
         RecoveredQhClass.PIPELINE,
         RecoveredQfClass.pipelines()[0],
         RecoveredQfClass.pipelines()[1],
         RecoveredQfClass.pipelines()[2],
         RecoveredQjClass.BLOCK,
         RecoveredQjClass.PLASMA,
         RecoveredQjClass.SUMMER,
         WORLD_SKY_CLOUDS_DEEP_SPACE,
         WORLD_SKY_CLOUDS_NEBULA,
         WORLD_SKY_CLOUDS_PLASMA,
         WORLD_SKY_CLOUDS_VOLUMETRIC,
         WORLD_SKY_DEEP_SPACE,
         WORLD_SKY_NEBULA,
         WORLD_SKY_PLASMA,
         WORLD_SKY_VOLUMETRIC_CLOUDS,
         WORLD_SKY_SIYANIE,
         WORLD_SATURATION
      };
   }

   private static RenderPipeline skyCloudsPipeline(String var0, String var1) {
      return RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:pipeline/world/" + var0))
         .withVertexShader(Identifier.parse("skycore:post/blurs/kawase_common"))
         .withFragmentShader(Identifier.parse(var1))
         .withBindGroupLayout(WORLD_SKY_CLOUDS_LAYOUT)
         .withColorTargetState(new ColorTargetState(Optional.empty(), SKY_CLOUDS_FORMAT, 15))
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(false)
         .build();
   }

   private RecoveredQmClass() {
   }
}
