#version 330 core
// SOULBASE HandShader shader, CC0 1.0. See SOULBASE_HAND_SHADER_LICENSE.txt.

in vec2 uv;
#define texCoord uv

out vec4 finalColor;

uniform sampler2D BeforeSampler;
uniform sampler2D AfterSampler;
uniform sampler2D DepthBeforeSampler;
uniform sampler2D DepthAfterSampler;

layout(std140) uniform MaskData {
    vec4 params;
};

void main() {
    float depthBefore = texture(DepthBeforeSampler, texCoord).r;
    float depthAfter = texture(DepthAfterSampler, texCoord).r;

    
    float depthDiff = depthAfter - depthBefore;

    float topDistance = (params.y - gl_FragCoord.y) / max(params.y, 1.0);
    
    bool isHand = depthDiff > 0.0001 && depthAfter <= 1.0;

    
    
    
    
    
    
    
    
    if (!isHand && abs(depthDiff) < 0.0001 && topDistance > 0.07) {
        vec4 before = texture(BeforeSampler, texCoord);
        vec4 after = texture(AfterSampler, texCoord);
        vec4 colorDiff = abs(after - before);
        float maxColorDiff = max(max(colorDiff.r, colorDiff.g), max(colorDiff.b, colorDiff.a));
        isHand = maxColorDiff > 0.025;
    }

    float result = isHand ? 1.0 : 0.0;
    
    
    result *= smoothstep(0.055, 0.09, topDistance);
    finalColor = vec4(result, result, result, 1.0);
}
