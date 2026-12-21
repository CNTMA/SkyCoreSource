#version 330 core
uniform sampler2D SceneSampler;
uniform sampler2D MaskSampler;


in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec4 GlassColor;
    float Mirror; float _padding1a; float _padding1b; float _padding1c;
};

out vec4 fragColor;
void main() {
  float maskAlpha = texture(MaskSampler, vTexCoord).a;
  if (maskAlpha < 0.01) discard;
  vec2 sceneUv = vTexCoord;
  if (Mirror > 0.5) sceneUv.x = 1.0 - sceneUv.x;
  vec3 scene = texture(SceneSampler, sceneUv).rgb;
  float tintAmount = clamp(GlassColor.a, 0.0, 1.0) * 0.5;
  vec3 tinted = mix(scene, GlassColor.rgb, tintAmount);
  fragColor = vec4(clamp(tinted, 0.0, 1.0), clamp(maskAlpha, 0.0, 1.0));
}
