#version 330 core
uniform sampler2D originalTexture;
uniform sampler2D maskTexture;





in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec3 fillColor; float _padding0a;
    float fillAlpha; float _padding1a; float _padding1b; float _padding1c;
    float shadingStrength; float _padding2a; float _padding2b; float _padding2c;
    int keepShading; int _padding3a; int _padding3b; int _padding3c;
    int rainbow; int _padding4a; int _padding4b; int _padding4c;
    float rainbowTime; float _padding5a; float _padding5b; float _padding5c;
    float rainbowSpeed; float _padding6a; float _padding6b; float _padding6c;
    float rainbowScale; float _padding7a; float _padding7b; float _padding7c;
    float screenH; float _padding8a; float _padding8b; float _padding8c;
};

out vec4 fragColor;
vec3 hue2rgb(float h) {
  vec3 p = abs(fract(vec3(h) + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0);
  return clamp(p - 1.0, 0.0, 1.0);
}
void main() {
  vec2 uv = vTexCoord;
  float mask = texture(maskTexture, uv).a;
  if (mask < 0.01) discard;
  vec4 s = texture(originalTexture, uv);
  vec3 f;
  if (rainbow == 1) {
    float yN = gl_FragCoord.y / max(screenH, 1.0);
    float h = fract(yN * rainbowScale + rainbowTime * rainbowSpeed);
    f = hue2rgb(h);
  } else {
    f = fillColor;
  }
  if (keepShading == 1) f *= mix(1.0, dot(s.rgb, vec3(0.299, 0.587, 0.114)), shadingStrength);
  fragColor = vec4(mix(s.rgb, f, fillAlpha), mask * fillAlpha);
}
