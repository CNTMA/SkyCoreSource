#version 330 core
uniform sampler2D bloomTexture;
uniform sampler2D maskTexture;
uniform sampler2D sceneTexture;




in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec3 glowColor1; float _padding0a;
    vec3 glowColor2; float _padding1a;
    float exposure; float _padding2a; float _padding2b; float _padding2c;
    float saturation; float _padding3a; float _padding3b; float _padding3c;
    float time; float _padding4a; float _padding4b; float _padding4c;
    float blurSoft; float _padding5a; float _padding5b; float _padding5c;
    float rayStrength; float _padding6a; float _padding6b; float _padding6c;
    vec2 resolution; vec2 _padding7a;
    int outerOnly; int _padding8a; int _padding8b; int _padding8c;
    int colorMode; int _padding9a; int _padding9b; int _padding9c;
};

out vec4 fragColor;
float maskA(vec2 uv){return texture(maskTexture,clamp(uv,0.001,0.999)).a;}
float bloomA(vec2 uv){return texture(bloomTexture,clamp(uv,0.001,0.999)).a;}
void main() {
  vec2 u = vTexCoord;
  vec4 b = texture(bloomTexture, u);
  float mask = maskA(u);
  float outerMask = 1.0 - clamp(mask, 0.0, 1.0);
  float soft = clamp(blurSoft, 0.05, 1.0);
  float edge = outerOnly == 1 ? smoothstep(0.08, 0.95, outerMask) : 1.0;
  vec2 texel = 1.0 / max(resolution, vec2(1.0));
  float mL=maskA(u-vec2(texel.x*1.5,0.0)), mR=maskA(u+vec2(texel.x*1.5,0.0));
  float mU=maskA(u+vec2(0.0,texel.y*1.5)), mD=maskA(u-vec2(0.0,texel.y*1.5));
  float mMax=max(max(mL,mR),max(mU,mD));
  float rim=pow(smoothstep(0.02,0.55,clamp(mMax-mask,0.0,1.0)),0.65);
  vec2 grad=vec2(mR-mL,mU-mD);
  float gLen=length(grad);
  vec2 outDir=gLen>0.001?normalize(grad):vec2(0.0,1.0);
  float rays=0.0;
  float decay=1.0;
  vec2 coord=u;
  vec2 stepDir=-outDir*texel*mix(2.0,5.5,soft);
  for(int i=0;i<14;i++){
    coord+=stepDir;
    rays+=bloomA(coord)*(1.0-maskA(coord))*decay;
    decay*=0.88;
  }
  rays=(rays/14.0)*smoothstep(0.0,0.55,mMax)*outerMask;
  float ang=atan(outDir.y,outDir.x);
  float spokes=pow(max(0.0,sin(ang*8.0+time*1.2)),8.0)*outerMask*bloomA(u);
  float aura=b.a*edge;
  float structure=rim*0.95+(rays*0.9+spokes*0.35)*rayStrength;
  float field=mix(aura, aura*0.5+structure*0.65, soft*0.7)+structure*(0.22+soft*0.35);
  float i = field * exposure * 0.72;
  if (i <= 0.001) discard;
  if (outerOnly == 1 && mask > 0.88) discard;
  vec3 themed;
  if (colorMode == 0) {
    themed = mix(glowColor1, glowColor2, clamp(u.y, 0.0, 1.0));
  } else if (colorMode == 2) {
    vec2 texel=1.0/max(resolution,vec2(1.0));
    vec2 p=u; vec3 itemCol=texture(sceneTexture,u).rgb; float bestM=mask;
    for(int si=0;si<10;si++){
      vec2 sp=clamp(p,0.001,0.999); float m=texture(maskTexture,sp).a; vec3 c=texture(sceneTexture,sp).rgb;
      if(m>bestM){bestM=m;itemCol=c;} if(m>0.62) break;
      float mL=texture(maskTexture,clamp(p-vec2(texel.x*3.0,0.0),0.001,0.999)).a;
      float mR=texture(maskTexture,clamp(p+vec2(texel.x*3.0,0.0),0.001,0.999)).a;
      float mU=texture(maskTexture,clamp(p+vec2(0.0,texel.y*3.0),0.001,0.999)).a;
      float mD=texture(maskTexture,clamp(p-vec2(0.0,texel.y*3.0),0.001,0.999)).a;
      vec2 g=vec2(mR-mL,mU-mD); if(length(g)<0.0004) break; p+=normalize(g)*texel*4.0;
    }
    float lum = dot(itemCol, vec3(0.299, 0.587, 0.114));
    themed = clamp(mix(vec3(lum), itemCol, 1.65), 0.0, 1.0);
  } else {
    themed = mix(glowColor1, glowColor2, clamp(u.y, 0.0, 1.0));
  }
  vec3 c = b.rgb / max(b.a, 0.001);
  float m = max(c.r, max(c.g, c.b));
  if (m > 0.001) c /= m;
  float l = dot(c, vec3(0.299, 0.587, 0.114));
  vec3 autoCol = clamp(mix(vec3(l), c, saturation), 0.0, 1.0);
  float themedWeight = colorMode == 0 ? 0.88 : (colorMode == 2 ? 0.95 : 0.78);
  vec3 col = clamp(autoCol * (1.0 - themedWeight) + themed * themedWeight, 0.0, 1.0);
  vec3 hot = mix(themed, vec3(1.0, 0.99, 0.97), 0.28);
  col = mix(col, hot, clamp(rim * 0.28 + rays * rayStrength * 0.12, 0.0, 0.4));
  fragColor = vec4(col, clamp(i, 0.0, 0.9));
}

