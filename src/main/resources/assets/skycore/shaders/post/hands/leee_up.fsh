#version 330 core
uniform sampler2D inTexture;


in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec2 uOffset; vec2 _padding0a;
    vec2 uHalfPixel; vec2 _padding1a;
    vec2 uSize; vec2 _padding2a;
    vec3 color; float _padding3a;
};

out vec4 fragColor;
void main() {
  vec2 u = vTexCoord, h = uHalfPixel * uOffset;
  vec4 s = texture(inTexture, u + vec2(-h.x * 2.0, 0.0)) + texture(inTexture, u + vec2(-h.x, h.y)) * 2.0 + texture(inTexture, u + vec2(0.0, h.y * 2.0)) + texture(inTexture, u + vec2(h.x, h.y)) * 2.0 + texture(inTexture, u + vec2(h.x * 2.0, 0.0)) + texture(inTexture, u + vec2(h.x, -h.y)) * 2.0 + texture(inTexture, u + vec2(0.0, -h.y * 2.0)) + texture(inTexture, u + vec2(-h.x, -h.y)) * 2.0;
  vec4 r = s / 12.0;
  fragColor = vec4(r.rgb * color, r.a);
}
