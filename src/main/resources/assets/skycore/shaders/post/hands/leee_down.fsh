#version 330 core
uniform sampler2D inTexture;

in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec2 uOffset; vec2 _padding0a;
    vec2 uHalfPixel; vec2 _padding1a;
    vec2 uSize; vec2 _padding2a;
};

out vec4 fragColor;
void main() {
  vec2 u = vTexCoord, h = uHalfPixel * uOffset;
  fragColor = (texture(inTexture, u) * 4.0 + texture(inTexture, u - h) + texture(inTexture, u + h) + texture(inTexture, u + vec2(h.x, -h.y)) + texture(inTexture, u - vec2(h.x, -h.y))) / 8.0;
}
