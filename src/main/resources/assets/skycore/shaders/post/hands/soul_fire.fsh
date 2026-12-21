#version 330 core

in vec2 uv;
#define texCoord uv
#define texelSize (1.0 / resolution.xy)  
 

out vec4 finalColor;

uniform sampler2D SceneSampler;
uniform sampler2D BlurSampler;
uniform sampler2D MaskSampler;
uniform sampler2D MaskGlowSampler;
uniform sampler2D InnerGlowSampler;

layout(std140) uniform HandFireData {
    vec4 resolution;
    vec4 glowColor;
    vec4 settings;
    vec4 settings2;
    vec4 outlineSettings;
    vec4 cloudColor; 
    vec4 fillSettings; 
};

float sampleMask(vec2 uv) {
    return texture(MaskSampler, clamp(uv, vec2(0.0), vec2(1.0))).r;
}



float edgeMask(vec2 point, float thickness) {
    float center = smoothstep(0.25, 0.75, sampleMask(point));
    float expanded = center;
    vec2 pixel = texelSize * max(1.0, thickness);
    
    const float diag = 0.70710678118;
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(1.0, 0.0))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(diag, diag))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(0.0, 1.0))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(-diag, diag))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(-1.0, 0.0))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(-diag, -diag))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(0.0, -1.0))));
    expanded = max(expanded, smoothstep(0.25, 0.75, sampleMask(point + pixel * vec2(diag, -diag))));
    return clamp(expanded - center, 0.0, 1.0);
}

void main() {
    float topDistance = (resolution.y - gl_FragCoord.y) / max(resolution.y, 1.0);
    float topEdgeFade = smoothstep(0.012, 0.085, topDistance);
    vec4 scene = texture(SceneSampler, texCoord);
    vec4 smoke = texture(BlurSampler, texCoord);

    float intensity = clamp(resolution.w, 0.0, 1.5);
    float glowSoftness = clamp((settings.w - 0.4) / 2.1, 0.0, 1.0);
    float mask = sampleMask(texCoord);
    float handBloom = texture(MaskGlowSampler, texCoord).r;
    float innerBloom = texture(InnerGlowSampler, texCoord).r;
    
    
    if (mask < 0.9 && max(handBloom, innerBloom) > 0.08) {
        vec2 offset = texelSize * 1.5;
        float left = sampleMask(texCoord - vec2(offset.x, 0.0));
        float right = sampleMask(texCoord + vec2(offset.x, 0.0));
        float up = sampleMask(texCoord + vec2(0.0, offset.y));
        float down = sampleMask(texCoord - vec2(0.0, offset.y));
        mask = max(mask, max(min(left, right), min(up, down)));
    }
    
    
    float edge = outlineSettings.x > 0.5 ? edgeMask(texCoord, outlineSettings.y) : 0.0;

    
    
    float trail = clamp(smoke.a, 0.0, 1.0);
    
    
    float smokeAlpha = clamp(pow(trail, 0.81), 0.0, 0.78);
    smokeAlpha *= smoothstep(0.025, 0.085, trail);
    smokeAlpha *= (1.0 - smoothstep(0.05, 0.50, mask)) * topEdgeFade;

    
    
    
    vec3 cloudTint = mix(cloudColor.rgb, vec3(0.98, 0.97, 1.0), 0.35);
    float bodyLight = smoothstep(0.06, 0.64, trail);
    vec3 smokeColor = mix(cloudTint * 0.75, cloudTint, bodyLight);
    smokeColor = mix(smokeColor, smoke.rgb, 0.10);
    if (cloudColor.a > 0.5) {
        float hue = fract(resolution.z * glowColor.a * 0.12
                + (texCoord.x - texCoord.y * 0.55) * settings.x * 0.48);
        vec3 rgb = clamp(abs(fract(hue + vec3(0.0, 0.6666667, 0.3333333))
                * 6.0 - 3.0) - 1.0, 0.0, 1.0);
        smokeColor = mix(smokeColor, rgb * rgb * (3.0 - 2.0 * rgb), 0.88);
    }
    vec3 outColor = mix(scene.rgb, smokeColor, smokeAlpha * 0.88);
    
    
    
    float outside = 1.0 - smoothstep(0.05, 0.85, mask);
    
    
    float outerBand = pow(clamp(handBloom, 0.0, 1.0),
                          mix(1.25, 0.75, glowSoftness)) * outside;
    float innerBand = pow(clamp(innerBloom, 0.0, 1.0), 1.35) * outside;
    
    vec3 baseGlowColor = glowColor.rgb;
    if (settings2.w > 0.5) {
        float hue = fract(resolution.z * glowColor.a * 0.12
                + (texCoord.x - texCoord.y * 0.55) * settings.x * 0.48);
        vec3 rainbow = clamp(abs(fract(hue + vec3(0.0, 0.6666667, 0.3333333))
                * 6.0 - 3.0) - 1.0, 0.0, 1.0);
        baseGlowColor = rainbow * rainbow * (3.0 - 2.0 * rainbow);
    }
    vec3 outerColor = mix(baseGlowColor, vec3(1.0), 0.14);
    vec3 innerColor = mix(baseGlowColor, vec3(1.0), 0.25);
    outColor += outerColor * outerBand * (0.27 + intensity * 0.23) * topEdgeFade;
    outColor += innerColor * innerBand * (0.18 + intensity * 0.24) * topEdgeFade;
    
    
    
    float surface = smoothstep(0.10, 0.82, mask);
    vec3 fillColor = baseGlowColor;
    if (fillSettings.y > 0.5) {
        float luminance = dot(scene.rgb, vec3(0.299, 0.587, 0.114));
        fillColor *= mix(0.63, 1.12, luminance);
    }
    float fillOpacity = clamp(fillSettings.x, 0.0, 1.0) * surface;
    outColor = mix(outColor, fillColor, fillOpacity);

    
    vec3 rimColor = mix(baseGlowColor, vec3(1.0), 0.34);
    outColor += rimColor * edge * (0.23 + intensity * 0.21) * topEdgeFade;

    
    
    finalColor = vec4(clamp(outColor, 0.0, 1.0), 1.0);
}
