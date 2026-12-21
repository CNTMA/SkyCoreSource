#version 330 core
uniform sampler2D PrevSampler;
uniform sampler2D InjectSampler;


in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec2 TexelSize; vec2 _padding0a;
    float Decay; float _padding1a; float _padding1b; float _padding1c;
    float Rise; float _padding2a; float _padding2b; float _padding2c;
    float Time; float _padding3a; float _padding3b; float _padding3c;
    float EmissionFloor; float _padding4a; float _padding4b; float _padding4c;
    float EmissionScale; float _padding5a; float _padding5b; float _padding5c;
};

out vec4 fragColor;
float hash21(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float vnoise(vec2 p){vec2 i=floor(p),f=fract(p);float a=hash21(i),b=hash21(i+vec2(1.0,0.0)),c=hash21(i+vec2(0.0,1.0)),d=hash21(i+vec2(1.0,1.0));vec2 u=f*f*(3.0-2.0*f);return mix(mix(a,b,u.x),mix(c,d,u.x),u.y);}
float fbm(vec2 p){float value=0.0,amplitude=0.5;for(int index=0;index<4;index++){value+=amplitude*vnoise(p);p=p*2.0+vec2(1.7,9.2);amplitude*=0.5;}return value;}
void main(){
  vec2 uv=vTexCoord;
  vec2 flowUv=uv*vec2(6.0,4.0);
  float side=fbm(flowUv+vec2(0.0,-Time*1.4))-0.5;
  vec2 sourceUv=uv+vec2(side*TexelSize.x*3.5,Rise*TexelSize.y);
  float inBounds=step(0.0,sourceUv.x)*step(sourceUv.x,1.0)*step(0.0,sourceUv.y)*step(sourceUv.y,1.0);
  float decay=clamp(Decay,0.0,0.96);
  float advected=texture(PrevSampler,clamp(sourceUv,0.0,1.0)).a*decay*inBounds;
  float coverage=texture(InjectSampler,uv).a;
  float band=smoothstep(0.12,0.50,coverage);
  float tongues=smoothstep(0.35,0.82,fbm(flowUv*1.6+vec2(5.0,-Time*2.2)));
  float scale=max(EmissionScale,0.1);
  float emission=clamp(band*(EmissionFloor+(1.0-EmissionFloor)*tongues)*1.55*scale,0.0,1.0);
  float value=max(emission,advected);
  if(value<0.008) value=0.0;
  fragColor=vec4(1.0,1.0,1.0,clamp(value,0.0,1.0));
}
