#version 330
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <skycore:ui_common.glsl>
#moj_import <skycore:ui_fragment.glsl>
uniform sampler2D Sampler0;
in vec2 texCoord;
in vec4 fillColor;
flat in vec4 outlineColor;
flat in float pxRange;
flat in float outlineSdf;
flat in float fontMode;
out vec4 fragColor;



const float SS_SHARPNESS = 1.35;

float sampleSd(vec2 uv, vec2 dx, vec2 dy) {
    
    return ui_median3(textureGrad(Sampler0, uv, dx, dy).rgb) - 0.5;
}


vec2 coverage(float sd, float scale, float bias, float outlineBias, bool expensive) {
    float fill = (sd + bias) * scale;
    float expanded = (sd + bias + outlineBias) * scale;
    if (expensive) {
        return vec2(smoothstep(-0.5, 0.5, fill), smoothstep(-0.5, 0.5, expanded));
    }
    return clamp(vec2(fill, expanded) + 0.5, 0.0, 1.0);
}

void main() {
    vec2 atlasSize = vec2(textureSize(Sampler0, 0));
    vec2 dx = dFdx(texCoord);
    vec2 dy = dFdy(texCoord);
    bool expensive = fontMode > 2.5;

    float scale;
    float bias;
    if (expensive) {
        
        
        vec2 h = vec2(dx.x, dy.y) * atlasSize;
        scale = 10.0 * inversesqrt(max(dot(h, h), 0.00000001));
        bias = 0.05;
    } else {
        scale = ui_screenPxRange(texCoord, atlasSize, max(pxRange, 1.0));
        bias = 0.0;
    }
    float outlineBias = max(outlineSdf, 0.0);

    vec2 cov = coverage(sampleSd(texCoord, dx, dy), scale, bias, outlineBias, expensive);

    
    
    
    
    vec2 texelsPerPixel = (abs(dx) + abs(dy)) * atlasSize;
    float minification = max(texelsPerPixel.x, texelsPerPixel.y);
    float ssWeight = smoothstep(1.25, 2.5, minification);
    if (ssWeight > 0.0) {
        float ssScale = scale * SS_SHARPNESS;
        vec2 ss = coverage(sampleSd(texCoord + dx * -0.125 + dy * -0.375, dx, dy), ssScale, bias, outlineBias, expensive)
                + coverage(sampleSd(texCoord + dx *  0.375 + dy * -0.125, dx, dy), ssScale, bias, outlineBias, expensive)
                + coverage(sampleSd(texCoord + dx *  0.125 + dy *  0.375, dx, dy), ssScale, bias, outlineBias, expensive)
                + coverage(sampleSd(texCoord + dx * -0.375 + dy *  0.125, dx, dy), ssScale, bias, outlineBias, expensive);
        cov = mix(cov, ss * 0.25, ssWeight);
    }

    float fillAlpha = cov.x;
    vec4 fill = fillColor * ColorModulator;
    vec4 outline = outlineColor * ColorModulator;
    float outlineAlpha = 0.0;
    if (outlineSdf > 0.0 && outline.a > 0.0) {
        outlineAlpha = outline.a * max(cov.y - fillAlpha, 0.0);
    }
    vec4 composed = ui_compositePremul(vec4(outline.rgb * outlineAlpha, outlineAlpha), vec4(fill.rgb * (fill.a * fillAlpha), fill.a * fillAlpha));
    if (composed.a <= 0.001) discard;
    fragColor = ui_unpremultiply(composed);
}
