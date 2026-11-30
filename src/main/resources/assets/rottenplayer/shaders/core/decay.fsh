#version 150

uniform sampler2D Sampler0;
uniform sampler2D NoiseSampler;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 texCoord1;
in vec2 texCoord2;
in vec4 normal;

out vec4 fragColor;

void main() {
    vec4 noise = texture(NoiseSampler, texCoord0);
    vec4 player = texture(Sampler0, texCoord0);
    vec4 color = mix(noise,player, noise.a);

    if (color.a < vertexColor.a) {
        discard;
    }

    fragColor = color;
}