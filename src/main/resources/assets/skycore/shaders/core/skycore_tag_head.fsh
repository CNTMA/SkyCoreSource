#version 330

#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec2 texCoord;
in vec4 tintColor;
in vec2 localPos;
flat in vec2 halfSize;
flat in float cornerRadius;

out vec4 fragColor;

void main() {
    
    float radius = floor(cornerRadius);
    float hurt = fract(cornerRadius);
    vec2 q = abs(localPos) - (halfSize - radius - 1.0);
    float distance = length(max(q, 0.0)) - radius;
    float mask = 1.0 - smoothstep(0.0, 1.0, distance);
    vec4 skin = texture(Sampler0, mix(vec2(8.0, 8.0), vec2(16.0, 16.0), texCoord) / 64.0);
    vec4 hat = texture(Sampler0, mix(vec2(40.0, 8.0), vec2(48.0, 16.0), texCoord) / 64.0);
    vec3 color = mix(skin.rgb, hat.rgb, hat.a);
    color = mix(color, vec3(1.0, 0.0, 0.0), hurt);
    fragColor = vec4(color, max(skin.a, hat.a) * mask) * tintColor * ColorModulator;
}
