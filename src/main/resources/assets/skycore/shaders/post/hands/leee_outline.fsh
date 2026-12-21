#version 330 core
uniform sampler2D inTex;
uniform sampler2D bloomTex;




in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec2 texelSize; vec2 _padding0a;
    float width; float _padding1a; float _padding1b; float _padding1c;
    float alpha; float _padding2a; float _padding2b; float _padding2c;
    float rainbowTime; float _padding3a; float _padding3b; float _padding3c;
    float rainbowSpeed; float _padding4a; float _padding4b; float _padding4c;
    float rainbowScale; float _padding5a; float _padding5b; float _padding5c;
    float screenH; float _padding6a; float _padding6b; float _padding6c;
    float saturation; float _padding7a; float _padding7b; float _padding7c;
    int colorMode; int _padding8a; int _padding8b; int _padding8c;
    vec3 solidColor; float _padding9a;
};

out vec4 fragColor;
vec3 hue2rgb(float h) {
  vec3 p = abs(fract(vec3(h) + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0);
  return clamp(p - 1.0, 0.0, 1.0);
}
void main() {
  vec2 uv = vTexCoord;
  vec4 c = texture(inTex, uv);
  if (c.a > 0.01) discard;
  float maxA = 0.0;
  for (int x = -2; x <= 2; x++) {
    for (int y = -2; y <= 2; y++) {
      if (x == 0 && y == 0) continue;
      vec2 d = vec2(float(x), float(y)) * texelSize * width;
      maxA = max(maxA, texture(inTex, uv + d).a);
    }
  }
  if (maxA < 0.01) discard;
  vec3 col;
  if (colorMode == 1) {
    float yN = gl_FragCoord.y / max(screenH, 1.0);
    float h = fract(yN * rainbowScale + rainbowTime * rainbowSpeed);
    col = hue2rgb(h);
  } else if (colorMode == 2) {
    vec4 b = texture(bloomTex, uv);
    vec3 cb = b.rgb / max(b.a, 0.001);
    float m = max(cb.r, max(cb.g, cb.b));
    if (m > 0.001) cb /= m;
    float l = dot(cb, vec3(0.299, 0.587, 0.114));
    col = clamp(mix(vec3(l), cb, saturation), 0.0, 1.0);
  } else {
    col = solidColor;
  }
  fragColor = vec4(col, maxA * alpha);
}
