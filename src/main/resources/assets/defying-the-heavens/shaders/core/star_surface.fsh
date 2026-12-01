#version 150

// A star's face (client/StarDraw, the Astral brief's Part A, 2026-11-23):
//   - limb darkening, the quadratic law, darker and redder toward the edge (StarLimb) from a near-white heart (StarHot);
//   - granulation: bright cells parted by dark lanes, fixed on the sphere (StarCells across its radius), so they grow on screen as one
//     comes near; faded out while a cell is under a couple of pixels (StarCellPx: a cell's size on screen), with a coarser pattern
//     (supergranulation) that shows first;
//   - faculae, brighter patches toward the limb (no sunspots: the user's word, 2026-11-23);
//   - a slow turn about its pole, and the cells crawling.
// The angle to the eye comes from the sphere itself (StarCentre, in the camera's space), not the vertex normal, so the limb is exact.

uniform vec3 StarCentre;
uniform float StarTime;
uniform float StarSeed;
uniform float StarCells;
uniform float StarCellPx;
uniform vec3 StarHot;
uniform vec3 StarLimb;
uniform float StarGrain;
uniform float StarCurve;
uniform float StarGain;
uniform float StarAlpha;

in vec3 viewPos;
in vec3 skyNormal;
in vec4 vertexColor;

out vec4 fragColor;

float hash13(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

vec3 hash33(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.xxy + p.yxx) * p.zyx);
}

float noise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    vec3 u = f * f * (3.0 - 2.0 * f);
    float a = mix(mix(hash13(i), hash13(i + vec3(1, 0, 0)), u.x), mix(hash13(i + vec3(0, 1, 0)), hash13(i + vec3(1, 1, 0)), u.x), u.y);
    float b = mix(mix(hash13(i + vec3(0, 0, 1)), hash13(i + vec3(1, 0, 1)), u.x), mix(hash13(i + vec3(0, 1, 1)), hash13(i + vec3(1, 1, 1)), u.x), u.y);
    return mix(a, b, u.z);
}

// Cells: 1 in a cell's heart, 0 on the lanes between (the nearest of a jittered lattice's points against the second nearest).
float cells(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    float d1 = 8.0, d2 = 8.0;
    for (int z = -1; z <= 1; z++) {
        for (int y = -1; y <= 1; y++) {
            for (int x = -1; x <= 1; x++) {
                vec3 o = vec3(x, y, z);
                vec3 c = o + hash33(i + o) - f;
                float d = dot(c, c);
                if (d < d1) {
                    d2 = d1;
                    d1 = d;
                } else if (d < d2) {
                    d2 = d;
                }
            }
        }
    }
    return clamp((sqrt(d2) - sqrt(d1)) * 2.2, 0.0, 1.0);
}

// Turned about the star's pole (+Y in space).
vec3 turn(vec3 v, float a) {
    float c = cos(a), s = sin(a);
    return vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
}

void main() {
    vec3 n = normalize(skyNormal);
    vec3 toEye = normalize(-viewPos);
    vec3 out_ = normalize(viewPos - StarCentre);
    float mu = clamp(dot(out_, toEye), 0.0, 1.0);
    float k = 1.0 - mu;
    vec3 s = turn(n, StarTime * 0.004 + StarSeed * 0.37);

    // A sun's limb darkening, not a planet's terminator; the cells a faint texture, not scales. White-hot at its heart (the user,
    // 2026-11-23, "make the body of the sun brighter") and gold to orange toward its limb, to some 56% at the edge: pure white held to
    // the heart only (brighter all over, nine tenths of the face clipped to a flat white disc with no surface: Checkpoint B's reviews).
    float limb = 1.06 * (1.0 - 0.32 * k - 0.12 * k * k);
    float fine = smoothstep(1.5, 5.0, StarCellPx), coarse = smoothstep(1.5, 5.0, StarCellPx * 4.3);
    float g = cells(s * StarCells + vec3(0.0, StarTime * 0.012, StarTime * 0.007));
    float g2 = cells(s * StarCells * 0.23 + vec3(17.0 + StarSeed));
    // Faint (at 16% the cells read as a honeycomb of scales, as in Part A's first rounds), fainter still on a red star (StarGrain:
    // Checkpoint B, round 3's visual review, a honeycomb).
    // (Checkpoint B's fixes: with the glare's core no longer laid over a large face, its cells showed as a network: a little fainter.)
    float gran = 1.0 + StarGrain * (fine * (0.09 * g - 0.05) + coarse * (0.05 * g2 - 0.025));
    float fac = smoothstep(0.6, 0.88, noise(s * 5.0 + StarSeed)) * k * k * 0.7;

    // No sunspots (the user, 2026-11-23: "Remove the sun spot"). The limb's colour by StarCurve: 0.8 holds it to the outer edge; on a red
    // star 1.6 brings it in gently from the middle (held to the edge, it read as a thin bright band: Checkpoint B, round 3's visual review).
    // The whole held under white as the face fills the view (StarGain: round 3, up close at 45 degrees it clipped flat).
    vec3 colour = mix(StarLimb, StarHot, pow(mu, StarCurve));
    colour *= limb * gran * (1.0 + fac) * StarGain;
    fragColor = vec4(colour, StarAlpha * vertexColor.a);
}
