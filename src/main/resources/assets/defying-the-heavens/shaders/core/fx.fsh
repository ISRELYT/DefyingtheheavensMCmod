#version 150

// The cinematics' effects (client/fx/Fx), drawn into their own high-range layer (FxLayer), premultiplied: light is added without
// covering anything (alpha 0), smoke and cloud cover what's behind them. The blending itself is set by Fx, per batch.
//   FxMode 0, light in the texture's own colours: its colour times its alpha, times the vertex colour and its alpha, times FxGain.
//   FxMode 1, light through the heat ramp: the texture's alpha times the vertex alpha is the heat; the hottest runs to cream-white,
//             cooler light takes the vertex colour, so every ribbon, ring and flame has a white-hot core and coloured edges.
//   FxMode 2, cover: the texture's colour times the vertex colour, covering by their alphas (cloud, smoke, dust).
//   FxMode 3, a picture as light: the texture's brightness (a player's skin) times its alpha and the vertex alpha is the heat, through
//             the same ramp (the golden soul: the player's own skin as light, its bright parts white-hot).
// FxCold (0 to 1) turns every mode's colours to the ghost path's palette (a film playing in the Netherworld: B3, 2026-11-22).

uniform sampler2D Sampler0;
uniform float FxMode;
uniform float FxGain;
uniform float FxCold;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

// The ghost path's palette: warm light (gold, orange, fire, the array's red) turned to yin cyan and teal, as bright as it was; the greys
// of smoke and storm given the Netherworld's teal cast; what is neither (the soul's violet, the nebula's blue) kept.
vec3 palette(vec3 c) {
    if (FxCold < 0.001) return c;
    float hi = max(c.r, max(c.g, c.b)), lo = min(c.r, min(c.g, c.b));
    float warm = clamp((c.r - c.b) * 2.0 / max(hi, 1e-4), 0.0, 1.0);
    float grey = 1.0 - smoothstep(0.1, 0.35, hi <= 0.0 ? 0.0 : (hi - lo) / hi);
    vec3 cold = vec3(c.b, (c.r + c.g) * 0.5, (c.r + c.g) * 0.5);
    vec3 teal = c * vec3(0.55, 1.15, 1.12);
    return mix(c, mix(mix(c, teal, grey), cold, warm), FxCold);
}

// The white the hottest light runs to: cream, or under the ghost path's palette a cold white.
vec3 hotWhite() {
    return mix(vec3(1.0, 0.975, 0.86), vec3(0.88, 1.0, 1.0), FxCold);
}

void main() {
    vec4 t = texture(Sampler0, texCoord0);
    if (FxMode < 0.5) {
        fragColor = vec4(palette(t.rgb * vertexColor.rgb) * t.a * vertexColor.a * FxGain, 0.0);
    } else if (FxMode < 1.5) {
        float heat = t.a * vertexColor.a;
        vec3 c = mix(palette(vertexColor.rgb), hotWhite(), smoothstep(0.5, 1.0, heat));
        fragColor = vec4(c * heat * FxGain, 0.0);
    } else if (FxMode < 2.5) {
        float a = t.a * vertexColor.a;
        fragColor = vec4(palette(t.rgb * vertexColor.rgb) * a, a);
    } else {
        float luma = dot(t.rgb, vec3(0.2126, 0.7152, 0.0722));
        float heat = (0.25 + 0.75 * luma) * t.a * vertexColor.a;
        vec3 c = mix(palette(vertexColor.rgb), hotWhite(), smoothstep(0.5, 1.0, heat));
        fragColor = vec4(c * heat * FxGain, 0.0);
    }
}
