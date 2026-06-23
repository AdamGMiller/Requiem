#version 150

// Vendored replacement for vanilla's minecraft:shaders/program/blur, which was
// removed in Minecraft 1.21. Performs a directional blur preserving rgba so the
// shadow_player post effect can blur the player silhouette as it did pre-1.21.

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform vec2 BlurDir;
uniform float Radius;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 oneTexel = 1.0 / InSize;

    vec4 blurred = vec4(0.0);
    float totalStrength = 0.0;

    for (float r = -Radius; r <= Radius; r += 1.0) {
        float strength = 1.0 - abs(r) / (Radius + 1.0);
        totalStrength += strength;
        blurred += texture(DiffuseSampler, texCoord + oneTexel * r * BlurDir) * strength;
    }

    fragColor = blurred / totalStrength;
}
