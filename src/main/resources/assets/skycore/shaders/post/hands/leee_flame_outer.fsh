#version 330 core
uniform sampler2D bloomTexture;
uniform sampler2D maskTexture;
uniform sampler2D sceneTexture;




in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec3 glowColor1; float _padding0a;
    vec3 glowColor2; float _padding1a;
    vec2 resolution; vec2 _padding2a;
    float exposure; float _padding3a; float _padding3b; float _padding3c;
    float saturation; float _padding4a; float _padding4b; float _padding4c;
    float time; float _padding5a; float _padding5b; float _padding5c;
    int colorMode; int _padding6a; int _padding6b; int _padding6c;
};

out vec4 fragColor;
float hash21(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);float a=hash21(i),b=hash21(i+vec2(1.0,0.0)),c=hash21(i+vec2(0.0,1.0)),d=hash21(i+vec2(1.0,1.0));return mix(mix(a,b,f.x),mix(c,d,f.x),f.y);}
float fbm(vec2 p){float v=0.0,a=0.52;for(int i=0;i<4;i++){v+=noise(p)*a;p=mat2(1.58,-1.16,1.16,1.58)*p+vec2(5.2,2.7);a*=0.5;}return v;}
vec3 sat(vec3 c,float k){float g=dot(c,vec3(0.299,0.587,0.114));return clamp(mix(vec3(g),c,k),0.0,1.0);}
vec3 softLimit(vec3 c){c=max(c,vec3(0.0));return c/(1.0+c*0.35);}
vec3 sampleHeldItemColor(sampler2D sceneTex, sampler2D maskTex, vec2 uv, vec2 res){
  vec2 texel=1.0/max(res,vec2(1.0));
  vec2 p=uv;
  vec3 best=texture(sceneTex,clamp(uv,0.001,0.999)).rgb;
  float bestM=texture(maskTex,clamp(uv,0.001,0.999)).a;
  for(int i=0;i<10;i++){
    vec2 sp=clamp(p,0.001,0.999);
    float m=texture(maskTex,sp).a;
    vec3 c=texture(sceneTex,sp).rgb;
    if(m>bestM){bestM=m;best=c;}
    if(m>0.62) break;
    float mL=texture(maskTex,clamp(p-vec2(texel.x*3.0,0.0),0.001,0.999)).a;
    float mR=texture(maskTex,clamp(p+vec2(texel.x*3.0,0.0),0.001,0.999)).a;
    float mU=texture(maskTex,clamp(p+vec2(0.0,texel.y*3.0),0.001,0.999)).a;
    float mD=texture(maskTex,clamp(p-vec2(0.0,texel.y*3.0),0.001,0.999)).a;
    vec2 g=vec2(mR-mL,mU-mD);
    if(length(g)<0.0004) break;
    p+=normalize(g)*texel*4.0;
  }
  float lum=dot(best,vec3(0.299,0.587,0.114));
  best=mix(vec3(lum),best,1.65);
  return clamp(max(best,vec3(0.03)),0.0,1.0);
}
vec3 pickFlameColor(vec3 glowColor1, vec3 glowColor2, vec3 hot, vec3 coreDefault, vec3 edgeDefault, int colorMode, vec3 sceneCol){
  if (colorMode == 0) return mix(edgeDefault, coreDefault, 0.5);
  if (colorMode == 2) {
    float lum = dot(sceneCol, vec3(0.299, 0.587, 0.114));
    vec3 ic = mix(vec3(lum), sceneCol, 1.7);
    return clamp(max(ic, vec3(0.04)), 0.0, 1.0);
  }
  return mix(glowColor1, glowColor2, 0.55);
}
void main(){
  vec2 uv=vTexCoord;
  vec2 fxUv=vec2(uv.x, 1.0-uv.y);
  vec4 b=texture(bloomTexture, uv);
  float mask=texture(maskTexture, uv).a;
  vec3 sceneCol=colorMode==2?sampleHeldItemColor(sceneTexture,maskTexture,uv,resolution):texture(sceneTexture, uv).rgb;
  float outerMask=1.0-clamp(mask,0.0,1.0);
  float edge=smoothstep(0.10,0.92,outerMask);
  float outer=b.a*edge;
  float rawAlpha=outer*exposure;
  if(rawAlpha<=0.001) discard;
  float aspect=resolution.x/max(resolution.y,1.0);
  vec2 p=fxUv*vec2(aspect,1.0)*3.8;
  float t=time*1.35;
  vec2 flow=p+vec2(sin(p.y*3.4+t*2.8)*0.30, -t*1.9);
  flow+=vec2(cos(p.x*5.1-t*1.6), sin(p.x*4.2+t*1.9))*0.16;
  float n1=fbm(flow*1.15+vec2(0.0,t*0.55));
  float n2=fbm(flow*0.92-vec2(t*0.42, t*0.68));
  float fire=clamp(n1*0.58+n2*0.42, 0.0, 1.0);
  float tongue=pow(max(0.0, sin((p.x*2.1-p.y*3.4)+fire*5.4+t*1.7)*0.5+0.5), 5.2);
  float aura=smoothstep(0.05,0.98,outerMask);
  fire=clamp(fire*aura+tongue*aura*0.38, 0.0, 1.0);
  vec3 hot=vec3(1.0, 0.99, 0.94);
  vec3 coreDefault=mix(glowColor2, vec3(0.55, 0.92, 1.0), colorMode == 0 ? 0.62 : 0.18);
  vec3 edgeDefault=mix(glowColor1, vec3(0.18, 0.48, 0.95), colorMode == 0 ? 0.45 : 0.12);
  vec3 baseCol=pickFlameColor(glowColor1, glowColor2, hot, coreDefault, edgeDefault, colorMode, sceneCol);
  vec3 core=mix(baseCol, hot, 0.35);
  vec3 edgeCol=baseCol*0.72;
  vec3 col=mix(edgeCol, core, smoothstep(0.18, 0.72, fire));
  float whiteAmt=colorMode==2?0.22:0.92;
  col=mix(col, hot, smoothstep(0.58, 0.98, fire)*whiteAmt);
  col+=hot*tongue*(colorMode==2?0.08:0.22)*aura;
  col=softLimit(sat(col, 1.0+clamp(saturation,0.5,2.2)*0.14));
  float intensity=clamp(rawAlpha*(0.55+fire*0.62+tongue*0.16*aura), 0.0, 1.0);
  fragColor=vec4(col, intensity);
}

