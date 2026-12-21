#version 330 core
uniform sampler2D beforeTexture;
uniform sampler2D afterTexture;
uniform sampler2D beforeDepthTexture;
uniform sampler2D afterDepthTexture;

in vec2 vTexCoord;
layout(std140) uniform HandsData {
    int useColorMask; int _padding0a; int _padding0b; int _padding0c;
};

out vec4 fragColor;
void main() {
  vec2 uv = vTexCoord;
  float depthBefore = texture(beforeDepthTexture, uv).r;
  float depthAfter = texture(afterDepthTexture, uv).r;
  float depthMask = step(0.0001, depthAfter - depthBefore);
  float mask = depthMask;
  if (useColorMask == 1) {
    vec3 beforeColor = texture(beforeTexture, uv).rgb;
    vec3 afterColor = texture(afterTexture, uv).rgb;
    float colorMask = smoothstep(0.018, 0.10, length(afterColor - beforeColor));
    mask = max(depthMask, colorMask);
  }
  fragColor = vec4(mask);
}
