#version 330 core
uniform sampler2D BlurredSampler;
uniform sampler2D MaskSampler;
uniform sampler2D SceneSampler;






in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec3 FlameColor; float _padding0a;
    vec2 Resolution; vec2 _padding1a;
    float RayStrength; float _padding2a; float _padding2b; float _padding2c;
    float Softness; float _padding3a; float _padding3b; float _padding3c;
    float Time; float _padding4a; float _padding4b; float _padding4c;
    int ColorMode; int _padding5a; int _padding5b; int _padding5c;
};

out vec4 fragColor;
float hash21(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);float a=hash21(i),b=hash21(i+vec2(1.0,0.0)),c=hash21(i+vec2(0.0,1.0)),d=hash21(i+vec2(1.0,1.0));return mix(mix(a,b,f.x),mix(c,d,f.x),f.y);}
float bloomA(vec2 uv){return texture(BlurredSampler,clamp(uv,0.001,0.999)).a;}
float maskA(vec2 uv){return texture(MaskSampler,clamp(uv,0.001,0.999)).a;}
vec3 sampleHeldItemColor(vec2 uv){
  vec2 texel=1.0/max(Resolution,vec2(1.0));
  vec2 p=uv; vec3 best=texture(SceneSampler,clamp(uv,0.001,0.999)).rgb; float bestM=maskA(uv);
  for(int i=0;i<10;i++){
    vec2 sp=clamp(p,0.001,0.999); float m=maskA(sp); vec3 c=texture(SceneSampler,sp).rgb;
    if(m>bestM){bestM=m;best=c;} if(m>0.62) break;
    float mL=maskA(p-vec2(texel.x*3.0,0.0)); float mR=maskA(p+vec2(texel.x*3.0,0.0));
    float mU=maskA(p+vec2(0.0,texel.y*3.0)); float mD=maskA(p-vec2(0.0,texel.y*3.0));
    vec2 g=vec2(mR-mL,mU-mD); if(length(g)<0.0004) break; p+=normalize(g)*texel*4.0;
  }
  float lum=dot(best,vec3(0.299,0.587,0.114)); return clamp(mix(vec3(lum),best,1.65),0.0,1.0);
}
void main(){
  vec2 uv=vTexCoord;
  float mask=maskA(uv);
  if(mask>0.82) discard;
  float bloom=bloomA(uv);
  if(bloom<0.004) discard;
  vec2 texel=1.0/max(Resolution,vec2(1.0));
  float soft=clamp(Softness,0.0,1.0);
  float mL=maskA(uv-vec2(texel.x*2.0,0.0));
  float mR=maskA(uv+vec2(texel.x*2.0,0.0));
  float mU=maskA(uv+vec2(0.0,texel.y*2.0));
  float mD=maskA(uv-vec2(0.0,texel.y*2.0));
  float nearMask=max(max(mL,mR),max(mU,mD));
  float near=smoothstep(0.0,0.55,nearMask);
  float outer=1.0-clamp(mask,0.0,1.0);
  float local=bloom*outer*near;
  if(local<0.004) discard;
  vec2 grad=vec2(mR-mL,mU-mD);
  float gLen=length(grad);
  vec2 outDir=gLen>0.001?normalize(grad):vec2(0.0,1.0);
  float t=Time;
  float maxPx=mix(10.0,28.0,soft);
  float stepPx=maxPx/12.0;
  vec2 stepDir=-outDir*texel*stepPx;
  float rays=0.0;
  float decay=1.0;
  vec2 coord=uv;
  float warp=noise(uv*6.0+vec2(t*0.8,-t*0.5))-0.5;
  for(int i=0;i<12;i++){
    float fi=float(i);
    vec2 wob=vec2(-outDir.y,outDir.x)*texel*(1.2+soft)*sin(t*2.2+fi*0.55+warp*3.0);
    coord+=stepDir+wob*0.35;
    float sampleBloom=bloomA(coord)*(1.0-maskA(coord));
    rays+=sampleBloom*decay;
    decay*=0.82;
  }
  rays/=12.0;
  float ang=atan(outDir.y,outDir.x);
  float wisp=pow(max(0.0,sin(ang*3.0+t*1.4+warp*2.5)),3.5);
  wisp*=local*(0.55+0.45*sin(t*2.6+ang));
  float ribbon=pow(max(0.0,sin(ang*2.0-t*1.1+bloom*4.0)),3.0)*local*0.55;
  float falloff=smoothstep(0.0,0.12,local)*smoothstep(0.95,0.2,mask);
  float field=(rays*1.35+wisp*0.55+ribbon*0.35)*RayStrength*falloff;
  if(field<0.004) discard;
  vec3 theme=max(FlameColor,vec3(0.05));
  if(ColorMode==2) theme=sampleHeldItemColor(uv);
  else if(ColorMode==0) theme=mix(vec3(0.18,0.48,0.95),vec3(0.55,0.92,1.0),0.45);
  vec3 col=mix(theme*0.8,theme*1.05,clamp(rays+wisp,0.0,1.0));
  float flicker=0.92+0.08*noise(vec2(t*2.4,uv.x*4.0));
  float intensity=clamp(field*0.48*flicker,0.0,0.65);
  fragColor=vec4(clamp(col,0.0,1.0),intensity);
}
