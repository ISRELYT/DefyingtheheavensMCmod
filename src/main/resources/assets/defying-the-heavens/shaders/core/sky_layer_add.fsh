#version 150

// The planets' layer on a planet's land under a shader pack (SkyLayer, adding): the planets' and moons' light (Sampler0's colour) added to
// the pack's finished frame where the world's depth (Sampler1, kept from before the hand) is the far plane, the pack's frame kept by one
// less the layer's alpha. The alpha is 0 but where a planet's disc covers the sky by the full night (PlanetDraw#cover), and on such a
// night sky_layer_cover lays the layer on instead (the sky where the planet stands); here, only were that program not loaded, the pack's
// frame behind the planet is hidden whole. By day and at twilight the alpha is 0 and this adds the layer.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    if (texture(Sampler1, texCoord).r < 0.99999) {
        discard;
    }
    fragColor = texture(Sampler0, texCoord);
}
