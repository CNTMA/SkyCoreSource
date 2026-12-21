#version 330 core
uniform sampler2D DepthSampler;
layout(std140) uniform ImpulseUniforms {
    mat4 inverseViewProjection;
    vec4 theme;
    vec4 waves[8];
};
in vec2 uv;
out vec4 finalColor;

float waveRadius(float t) {
    return 64.0 * t * (0.60 + 0.40 * t);
}


float edgeAcross(float center, float left, float right) {
    float a = center - left;
    float b = right - center;
    return abs(a - b) / max(abs(a) + abs(b), 0.000002);
}

float edgeMask(float depth) {
    vec2 pixel = 2.0 / vec2(textureSize(DepthSampler, 0));
    vec2 dx = vec2(pixel.x, 0.0), dy = vec2(0.0, pixel.y);
    float x = edgeAcross(depth, texture(DepthSampler, uv - dx).r, texture(DepthSampler, uv + dx).r);
    float y = edgeAcross(depth, texture(DepthSampler, uv - dy).r, texture(DepthSampler, uv + dy).r);
    return smoothstep(0.22, 0.85, max(x, y));
}

void main() {
    float depth = texture(DepthSampler, uv).r;
    bool zeroToOne = theme.w > 0.5;
    if (depth == 0.0 || depth == 1.0) discard;
    vec4 pos = inverseViewProjection * vec4(uv * 2.0 - 1.0, zeroToOne ? depth : depth * 2.0 - 1.0, 1.0);
    vec3 surface = pos.xyz / pos.w;
    float glow = 0.0;
    for (int i = 0; i < 8; i++) {
        float phase = waves[i].w;
        if (phase < 0.0) break;
        bool totem = phase >= 2.0;
        float t = totem ? phase - 2.0 : phase;
        float distanceToOrigin = distance(surface, waves[i].xyz);
        if (distanceToOrigin > 64.0) continue;
        float radius = waveRadius(t);
        float lag = radius - distanceToOrigin;
        float crest = 1.0 - smoothstep(0.0, 1.65, abs(lag));
        float halo = 1.0 - smoothstep(0.0, 5.0, abs(lag - 1.0));
        float intensity;
        if (totem) {
            
            float delay = 1.0 / 6.0;
            float secondLag = waveRadius(max(0.0, t - delay)) - distanceToOrigin;
            float beat = 1.0 - smoothstep(0.0, 1.85, abs(secondLag));
            intensity = 0.63 * crest + 0.28 * halo
                    + 0.68 * beat * smoothstep(delay, delay + 0.025, t);
        } else {
            float trail = smoothstep(0.0, 1.2, lag) * (1.0 - smoothstep(1.2, 9.0, lag));
            intensity = 0.78 * crest + 0.30 * halo + 0.35 * trail;
        }
        float fade = smoothstep(0.0, 0.025, t) * (1.0 - smoothstep(0.9, 1.0, t));
        glow = max(glow, fade * min(1.0, intensity));
    }
    if (glow < 0.002) discard;
    float edge = edgeMask(depth);
    finalColor = vec4(mix(theme.rgb, vec3(1.0), glow * (0.36 + 0.54 * edge)),
                      min(1.0, glow * (1.0 + 0.55 * edge)));
}
