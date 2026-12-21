#version 330 core
uniform sampler2D MaskSampler;


in vec2 vTexCoord;
layout(std140) uniform HandsData {
    vec4 FillColor;
    float Time; float _padding1a; float _padding1b; float _padding1c;
};

out vec4 fragColor;
float hash21(vec2 value){value=fract(value*vec2(123.34,345.45));value+=dot(value,value+34.345);return fract(value.x*value.y);}
float noise(vec2 value){vec2 cell=floor(value);vec2 local=fract(value);local=local*local*(3.0-2.0*local);float a=hash21(cell),b=hash21(cell+vec2(1.0,0.0)),c=hash21(cell+vec2(0.0,1.0)),d=hash21(cell+vec2(1.0));return mix(mix(a,b,local.x),mix(c,d,local.x),local.y);}
void main(){
  float mask=texture(MaskSampler,vTexCoord).a;
  if(mask<0.01) discard;
  vec2 position=vTexCoord*vec2(6.0,10.0);
  float firstWarp=noise(position*0.6+vec2(Time*0.45,-Time*0.6));
  float secondWarp=noise(position*1.3+firstWarp*2.2+vec2(-Time*0.35,Time*0.5));
  float value=noise(position+secondWarp*2.4+vec2(Time*0.2,-Time*0.7));
  float energy=smoothstep(0.15,0.95,value);
  float vein=pow(energy,2.5);
  vec3 color=mix(FillColor.rgb*0.3,FillColor.rgb*1.7,energy);
  color+=FillColor.rgb*vein*0.9;
  fragColor=vec4(clamp(color,0.0,1.0),clamp(mask*FillColor.a,0.0,1.0));
}
