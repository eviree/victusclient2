#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;
uniform float Strength;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 cur = texture(DiffuseSampler, texCoord).rgb;
    vec3 prev = texture(PrevSampler, texCoord).rgb;
    fragColor = vec4(mix(cur, prev, Strength), 1.0);
}
