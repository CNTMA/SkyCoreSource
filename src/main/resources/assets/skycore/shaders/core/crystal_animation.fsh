#version 330 core

in vec4 tint;
in vec2 surfaceUV;
layout(std140) uniform CrystalParams { vec4 animation; };
out vec4 finalColor;
#define accent tint.rgb
float hash21(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float vnoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash21(i), hash21(i + vec2(1.0, 0.0)), u.x),
        mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), u.x),
        u.y
    );
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * vnoise(p);
        p = p * 2.07 + vec2(2.1, 5.3);
        a *= 0.5;
    }
    return v;
}

float nebulaDensity(vec2 p, float t) {
    vec2 warp = vec2(
        fbm(p + vec2(0.0, t * 0.12)),
        fbm(p + vec2(5.2, -t * 0.10))
    );
    return fbm(p + 2.2 * warp);
}

vec3 nebulaPalette(float t, vec3 acc) {
    float m = max(max(acc.r, acc.g), max(acc.b, 0.001));
    vec3 base = acc / m;
    vec3 deep = base * vec3(0.45, 0.45, 0.70);
    vec3 c1 = deep * 0.020;
    vec3 c2 = base * 0.110;
    vec3 c3 = base * 0.380;
    vec3 c4 = base * 0.900;
    vec3 c5 = mix(base, vec3(1.0), 0.55);
    t = clamp(t, 0.0, 1.0);
    if (t < 0.18) return mix(c1, c2, t / 0.18);
    if (t < 0.38) return mix(c2, c3, (t - 0.18) / 0.20);
    if (t < 0.60) return mix(c3, c4, (t - 0.38) / 0.22);
    if (t < 0.82) return mix(c4, c5, (t - 0.60) / 0.22);
    return mix(c5, vec3(1.0), (t - 0.82) / 0.18);
}

float starField(vec2 uv, float density, float t) {
    vec2 g = floor(uv);
    vec2 f = fract(uv) - 0.5;
    float h = hash21(g);
    if (h < density) {
        return 0.0;
    }
    float tw = 0.35 + 0.65 * sin(t * 2.4 + h * 47.0);
    return smoothstep(0.30, 0.0, length(f)) * tw * smoothstep(density, 1.0, h);
}

vec3 sampleCosmos(vec2 sUv, float t) {
    vec2 p = sUv * 4.5;
    float n1 = nebulaDensity(p, t);
    float n2 = nebulaDensity(p * 1.8 + 11.3, -t * 0.6);
    float n = mix(n1, n2, 0.45);
    float d = smoothstep(0.18, 0.95, n);
    d = pow(d, 1.05);
    d *= 1.0 - smoothstep(0.35, 0.05, n) * 0.85;

    vec3 col = nebulaPalette(d, accent);
    float lum = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(vec3(lum), col, 1.22);
    col += nebulaPalette(min(1.0, d + 0.10), accent) * smoothstep(0.58, 0.92, d) * 0.52;
    col += vec3(1.0) * smoothstep(0.85, 0.99, d) * 0.38;

    float maxA = max(max(accent.r, accent.g), max(accent.b, 0.001));
    vec3 accN = accent / maxA;
    float stars = starField(sUv * 80.0, 0.958, t) * 1.5 + starField(sUv * 36.0 + 7.0, 0.982, t * 0.7) * 2.3;
    col += mix(vec3(1.0), accN, 0.12) * stars;
    col *= 0.94 + 0.06 * sin(t * 1.3 + n * 5.0);
    return col / (1.0 + col * 0.22) * 1.12;
}

void main() {
    if (tint.a <= 0.004) discard;
    vec2 uv = surfaceUV;
    float t = animation.x;
    float flow = fbm(uv * 12.0 + vec2(t * 0.14, -t * 0.10));
    float veins = 1.0 - smoothstep(0.012, 0.065, abs(flow - 0.48));
    vec3 base = accent / max(max(accent.r, accent.g), max(accent.b, 0.001));
    vec3 dark = base * 0.09 + sampleCosmos(uv, t) * 0.22;
    vec3 electric = mix(base, vec3(1.0), 0.32) * veins * 0.85;
    finalColor = vec4(clamp(dark + electric, 0.0, 1.0), tint.a);
}
