#version 150

// A star's face (client/StarDraw): a real sphere round the star, its positions already turned to the camera (the sky's pose), its normal
// left in space's own axes so the surface's pattern stays the star's as the camera turns.

in vec3 Position;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 viewPos;
out vec3 skyNormal;
out vec4 vertexColor;

void main() {
    vec4 p = ModelViewMat * vec4(Position, 1.0);
    viewPos = p.xyz;
    gl_Position = ProjMat * p;
    skyNormal = Normal;
    vertexColor = Color;
}
