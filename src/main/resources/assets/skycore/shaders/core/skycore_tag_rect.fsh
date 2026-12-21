#version 330

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 localPos;
in vec4 fillColor;
flat in vec2 halfSize;
flat in vec4 cornerRadii;

out vec4 fragColor;

void main() {
    
    
    float radius = cornerRadii.x;
    vec2 q = abs(localPos) - (halfSize - 1.0) + radius;
    float distance = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
    float alpha = 1.0 - smoothstep(0.0, 1.0, distance);
    vec4 color = fillColor * ColorModulator;
    fragColor = vec4(color.rgb, alpha * color.a);
}
