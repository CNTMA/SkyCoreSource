#version 330 core
uniform sampler2D BlurredSampler;
uniform sampler2D MaskSampler;
uniform sampler2D SceneSampler;




in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec4 FlameColor;
    vec2 Resolution; vec2 _padding1a;
    float Time; float _padding2a; float _padding2b; float _padding2c;
    int ColorMode; int _padding3a; int _padding3b; int _padding3c;
};

out vec4 fragColor;
float hash21(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float vnoise(vec2 p){vec2 i=floor(p),f=fract(p);float a=hash21(i),b=hash21(i+vec2(1.0,0.0)),c=hash21(i+vec2(0.0,1.0)),d=hash21(i+vec2(1.0,1.0));vec2 u=f*f*(3.0-2.0*f);return mix(mix(a,b,u.x),mix(c,d,u.x),u.y);}
vec3 sampleHeldItemColor(vec2 uv){
  vec2 texel=1.0/max(Resolution,vec2(1.0));
  vec2 p=uv; vec3 best=texture(SceneSampler,clamp(uv,0.001,0.999)).rgb; float bestM=texture(MaskSampler,clamp(uv,0.001,0.999)).a;
  for(int i=0;i<10;i++){
    vec2 sp=clamp(p,0.001,0.999); float m=texture(MaskSampler,sp).a; vec3 c=texture(SceneSampler,sp).rgb;
    if(m>bestM){bestM=m;best=c;} if(m>0.62) break;
    float mL=texture(MaskSampler,clamp(p-vec2(texel.x*3.0,0.0),0.001,0.999)).a;
    float mR=texture(MaskSampler,clamp(p+vec2(texel.x*3.0,0.0),0.001,0.999)).a;
    float mU=texture(MaskSampler,clamp(p+vec2(0.0,texel.y*3.0),0.001,0.999)).a;
    float mD=texture(MaskSampler,clamp(p-vec2(0.0,texel.y*3.0),0.001,0.999)).a;
    vec2 g=vec2(mR-mL,mU-mD); if(length(g)<0.0004) break; p+=normalize(g)*texel*4.0;
  }
  float lum=dot(best,vec3(0.299,0.587,0.114)); return clamp(mix(vec3(lum),best,1.65),0.0,1.0);
}
void main(){
  vec2 uv=vTexCoord;
  float maskAlpha=texture(MaskSampler,uv).a;
  if(maskAlpha>0.85) discard;
  vec2 texel=1.0/vec2(textureSize(BlurredSampler,0));
  float field=texture(BlurredSampler,uv).a*0.5
    +texture(BlurredSampler,uv+vec2(texel.x,0.0)).a*0.125
    +texture(BlurredSampler,uv-vec2(texel.x,0.0)).a*0.125
    +texture(BlurredSampler,uv+vec2(0.0,texel.y)).a*0.125
    +texture(BlurredSampler,uv-vec2(0.0,texel.y)).a*0.125;
  if(field<0.004) discard;
  float glow=pow(clamp(field,0.0,1.0),1.0);
  float flicker=0.92+0.08*vnoise(vec2(Time*3.0,uv.x*9.0));
  vec3 tint=FlameColor.rgb;
  if(ColorMode==2) tint=sampleHeldItemColor(uv);
  else if(ColorMode==0) tint=mix(vec3(0.18,0.48,0.95),vec3(0.55,0.92,1.0),0.5);
  vec3 outputColor=tint*(1.0+glow*0.45);
  float intensity=glow*FlameColor.a*flicker;
  fragColor=vec4(outputColor,clamp(intensity,0.0,1.0));
}
