#version 150

// A planet's face (client/PlanetDraw): its sphere turned to the hour (PlanetDay#frame), its texture coordinates the place on its land
// (u round the equator from its land's west edge, v from its north pole), which is all the fragment needs to reckon its hour and its light.

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texCoord0;
out vec4 vertexColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    vertexColor = Color;
}
