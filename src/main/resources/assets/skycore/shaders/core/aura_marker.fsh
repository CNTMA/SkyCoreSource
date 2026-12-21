#version 330

in vec2 uv;
in vec4 tintColor;
out vec4 finalColor;

uniform sampler2D texSampler;

void main() {
    vec4 sampleColor = texture(texSampler, uv);
    vec4 outputColor = sampleColor * tintColor;
    if (outputColor.a < 0.01) {
        discard;
    }
    finalColor = outputColor;
}
