#version 150

// A body in one colour (client/PlanetDraw#cover): under a shader pack, by night, a planet's disc into the sky layer's alpha, which says where
// the pack's frame is laid back without its points of light (sky_layer_cover). Its blend joins its alpha to what's there (planet_solid.json).

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec4 vertexColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vertexColor = Color;
}
