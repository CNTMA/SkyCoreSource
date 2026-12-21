#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <skycore:ui_common.glsl>
#moj_import <skycore:ui_fragment.glsl>

in vec2 localPos;
in vec4 fillColor;
flat in vec2 halfSize;
flat in vec4 cornerRadii;
flat in vec4 effectColor;
flat in float effectValue;
flat in float shadowMode;

out vec4 fragColor;

void main() {
    vec4 effect = effectColor * ColorModulator;
    vec2 half_ = max(halfSize, vec2(0.5));
    
    
    if (cornerRadii.x >= 700.0) {
        float halfThickness = cornerRadii.x - 712.0;
        float phase = cornerRadii.y;
        float amplitude = cornerRadii.z;
        float wavelength = max(cornerRadii.w, 1.0);
        
        
        float capX = max(half_.x - halfThickness - 1.0, 0.0);
        float sampleX = clamp(localPos.x, -capX, capX);
        float centerY = amplitude * sin((sampleX + half_.x - phase) * 6.28318530718 / wavelength);
        float d = length(vec2(localPos.x - sampleX, localPos.y - centerY)) - halfThickness;
        float coverage = ui_coverage(d);
        if (coverage <= 0.0) discard;
        fragColor = fillColor * ColorModulator;
        fragColor.a *= coverage;
        return;
    }
    bool superellipse = cornerRadii.x >= 512.0;
    vec4 decodedRadii = cornerRadii;
    if (superellipse) {
        decodedRadii.x -= 512.0;
        
        decodedRadii *= 1.20;
    }
    vec4 radii = ui_fitRadii(decodedRadii, half_ * 2.0);
    float dist = ui_roundedBoxSdf(localPos, half_, radii);
    if (superellipse) {
        float r = ui_selectRadius(localPos, radii);
        dist = ui_continuousBoxSdf(localPos, half_, r);
    }

    if (shadowMode > 0.5) {
        float shadowAlpha = effect.a * ui_gaussFalloff(dist, max(effectValue, 0.5));
        if (shadowAlpha <= 0.002) {
            discard;
        }
        fragColor = vec4(effect.rgb, shadowAlpha);
        return;
    }
    float outerCoverage = ui_coverage(dist);
    float borderThickness = clamp(effectValue, 0.0, min(half_.x, half_.y));
    float innerDist = dist + borderThickness;
    if (superellipse && borderThickness > 0.0) {
        vec2 innerHalf = max(half_ - vec2(borderThickness), vec2(0.5));
        vec4 innerRadii = max(radii - vec4(borderThickness), vec4(0.0));
        float innerRadius = ui_selectRadius(localPos, innerRadii);
        innerDist = ui_continuousBoxSdf(localPos, innerHalf, innerRadius);
    }
    float innerCoverage = borderThickness > 0.0 ? ui_coverage(innerDist) : outerCoverage;
    if (outerCoverage <= 0.0) {
        discard;
    }

    vec4 fill = fillColor * ColorModulator;
    float fillAlpha = fill.a * innerCoverage;
    float borderAlpha = effect.a * max(outerCoverage - innerCoverage, 0.0);

    vec4 composed = ui_compositePremul(
        vec4(effect.rgb * borderAlpha, borderAlpha),
        vec4(fill.rgb * fillAlpha, fillAlpha)
    );
    if (composed.a <= 0.0) {
        discard;
    }
    fragColor = ui_unpremultiply(composed);
}
