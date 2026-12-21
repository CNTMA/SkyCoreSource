#version 330 core
uniform sampler2D inTex;
uniform sampler2D anchorTex;







in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec2 offset; vec2 _padding0a;
    vec2 texSize; vec2 _padding1a;
    float fade; float _padding2a; float _padding2b; float _padding2c;
    float t; float _padding3a; float _padding3b; float _padding3c;
    float dt; float _padding4a; float _padding4b; float _padding4c;
    float turb; float _padding5a; float _padding5b; float _padding5c;
    float flickAmp; float _padding6a; float _padding6b; float _padding6c;
};

out vec4 fragColor;
float wob(float y, float tt) {
  return sin(y * 11.0 + tt * 5.1) * 0.55 + sin(y * 19.0 - tt * 2.8) * 0.28 + sin(y * 5.0 + tt * 1.7) * 0.42 + sin(y * 31.0 + tt * 6.4) * 0.18;
}
vec4 blurSample(vec2 p) {
  vec2 px = 1.0 / max(texSize, vec2(1.0));
  vec4 c = texture(inTex, p) * 0.34;
  c += texture(inTex, p + vec2( px.x, 0.0)) * 0.165;
  c += texture(inTex, p + vec2(-px.x, 0.0)) * 0.165;
  c += texture(inTex, p + vec2(0.0,  px.y)) * 0.165;
  c += texture(inTex, p + vec2(0.0, -px.y)) * 0.165;
  return c;
}
void main() {
  vec2 uv = vTexCoord;
  vec2 px = 1.0 / max(texSize, vec2(1.0));
  float mirroredY = 1.0 - uv.y;
  float dxTurb = (wob(mirroredY, t) - wob(mirroredY, t - dt)) * turb;
  float yFactor = 0.85 + mirroredY * 1.05;
  vec2 disp = vec2(offset.x + dxTurb, offset.y * yFactor);
  vec4 c = blurSample(uv - disp);
  float anchor = texture(anchorTex, uv).a;
  anchor = max(anchor, texture(anchorTex, uv + vec2(px.x * 2.0, 0.0)).a);
  anchor = max(anchor, texture(anchorTex, uv + vec2(-px.x * 2.0, 0.0)).a);
  anchor = max(anchor, texture(anchorTex, uv + vec2(0.0, px.y * 2.0)).a);
  anchor = max(anchor, texture(anchorTex, uv + vec2(0.0, -px.y * 2.0)).a);
  anchor = clamp(anchor * 1.45, 0.0, 1.0);
  float flick = 1.0 - flickAmp + flickAmp * (0.5 + 0.5 * sin(t * 16.0) + 0.3 * sin(t * 10.7));
  float oldA = c.a;
  float retention = mix(0.22, 0.99, anchor) * flick;
  float fadeBoost = mix(3.6, 1.0, anchor);
  float newA = max(0.0, oldA * retention - fade * fadeBoost);
  float scale = oldA > 0.001 ? newA / oldA : 0.0;
  fragColor = vec4(c.rgb * scale, newA);
}
