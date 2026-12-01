#version 150

// The tribulation layer (TribulationLayer): a tribulation's storm, its bolts and the overcast near it, drawn with the game's own
// shaders over a clear target, so each colour is already weighed by what it covers (the blend set in code: one, one minus alpha).
// Laid over a shader pack's finished frame as it is.

uniform sampler2D Sampler0;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord);
}
