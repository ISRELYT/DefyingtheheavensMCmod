#version 150

// The planets' layer on a planet's land under a shader pack by the full night, when a planet covers the sky (SkyLayer#composite): written
// where the world's depth (Sampler1, kept from before the hand) is the far plane, the layer's colour (Sampler0) on the pack's finished
// frame (Sampler2, copied just before). Where the layer's alpha says a planet covers the sky (PlanetDraw#cover), the frame there with its
// points of light taken out: the middle one (by brightness) of thirteen samples, the point and a ring round it, so a star behind the
// planet (a bright point among them) is gone and what's left is the sky where it stands (the dark night high up, the pack's haze and its
// clouds low down, as if before the planet: DNF round 4's reviews; the least of them took the dark gaps between the clouds' blocks).
// The mod's real stars behind a covered planet aren't in the frame at all (AstralSky#universe leaves them out of the pack's pass).
// Elsewhere the layer is added to the frame as it is (sky_layer_add's way). Its output's alpha is 1, so its blend (the standard one, kept
// so vanilla's remembered blend mode isn't left opaque: round 5's technical review) lays it whole.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

uniform vec2 Texel;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    if (texture(Sampler1, texCoord).r < 0.99999) {
        discard;
    }
    vec4 layer = texture(Sampler0, texCoord);
    vec3 back = texture(Sampler2, texCoord).rgb;
    if (layer.a > 0.0) {
        vec3 s[13];
        float l[13];
        s[0] = back;
        // 4 px at 720 px tall, as much more as the frame is taller (the mod's stars are sized by angle: DNF round 5's technical review).
        float ring = 4.0 * max(1.0, 1.0 / (Texel.y * 720.0));
        for (int i = 0; i < 12; i++) {
            float a = float(i) * 0.5235988;
            s[i + 1] = texture(Sampler2, texCoord + vec2(cos(a), sin(a)) * ring * Texel).rgb;
        }
        for (int i = 0; i < 13; i++) {
            l[i] = dot(s[i], vec3(0.2126, 0.7152, 0.0722));
        }
        vec3 middle = back;
        for (int i = 0; i < 13; i++) {
            int below = 0;
            for (int j = 0; j < 13; j++) {
                if (l[j] < l[i] || (l[j] == l[i] && j < i)) {
                    below++;
                }
            }
            if (below == 6) {
                middle = s[i];
            }
        }
        // What the planet hides is the far sky (the mod's dark night as the pack lays it, some 3 or 4 in 255); what lies before it is
        // the pack's air (its haze and clouds, 10 and up): of the middle sample only what's brighter than that dark night is kept,
        // eased in between 4 and 10 (DNF round 5's first take: the dark night behind left the planet's unlit side faintly grey).
        middle *= smoothstep(4.0 / 255.0, 10.0 / 255.0, dot(middle, vec3(0.2126, 0.7152, 0.0722)));
        back = mix(back, middle, layer.a);
    }
    fragColor = vec4(layer.rgb + back, 1.0);
}
