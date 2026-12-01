#version 150

// A star's light (client/StarDraw, the Astral brief's Part A), worked out per pixel in full precision and dithered to the screen's 8
// bits, with no cut: vanilla's own textured shader throws away every pixel under a tenth (position_tex_color.fsh), so each soft glow
// drawn through it ended in a hard rim (Checkpoint B, round 3's reviews: the halo's edged disc, the spikes' stepped ends, the
// prominences' square sides). From textures, a glow's faint outer reaches also came in steps of 1/255, and on the black of space each
// step showed as a ring; dithered, each glow adds whole levels, its steps broken into a grain finer than the eye picks out.
//
// GlowShape 0, the corona: a soft rim hugging the face, then thin streamers of uneven lengths turning with the quad (its two layers turn
// opposite ways), fading to nothing well inside the quad, the same share of the face at every distance (the quad is CORONA faces across).
// GlowShape 1, the glare: a bright core falling off as 1/r^2 (its weight in the vertex's alpha: a large face is its own core), and a
// broad faint flood.
// GlowShape 2, the sprites: the shape in each vertex's alpha (eighths), its light in its colour: 1 a point's halo, 2 a spike (along the
// quad's u), 3 a point's core, 4 a small face, 5 a prominence's cross-section (across the quad's u).

uniform float GlowShape;
uniform float GlowCorona;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float streamers(float theta) {
    // A handful of narrow rays, each its own width and reach (sharpened cosines of different counts round the face).
    float s = 0.0;
    s += pow(0.5 + 0.5 * cos(theta * 5.0 + 1.2), 6.0) * 1.0;
    s += pow(0.5 + 0.5 * cos(theta * 7.0 + 0.3), 10.0) * 0.9;
    s += pow(0.5 + 0.5 * cos(theta * 11.0 + 2.1), 14.0) * 0.8;
    s += pow(0.5 + 0.5 * cos(theta * 17.0 + 4.0), 18.0) * 0.6;
    s += pow(0.5 + 0.5 * cos(theta * 23.0 + 5.3), 22.0) * 0.5;
    return clamp(s / 1.6, 0.0, 1.0);
}

float corona(vec2 p) {
    float r = length(p);
    float inFaces = r * GlowCorona;
    float out_ = inFaces - 1.0;
    float k;
    if (out_ < 0.0) {
        // Over the face, a faint sliver at its edge only (it softens the limb; at 0.30 it drew a bright line round a red star's darker
        // limb: Checkpoint B, round 3's visual review).
        k = smoothstep(0.96, 1.0, inFaces) * 0.12;
    } else {
        float rays = streamers(atan(p.y, p.x));
        // The rim: soft, well under the face's limb (round 3: a rim at 0.30 read as a bright edge line on a red star). The streamers:
        // the brighter a ray, the farther it reaches.
        float rim = 0.16 * exp(-out_ / 0.10);
        float skirt = 0.11 * exp(-out_ / 0.38);
        float ray = 0.22 * rays * exp(-out_ / (0.25 + 0.45 * rays));
        k = rim + skirt + ray;
    }
    // Gone well inside the quad's edge.
    return k * (1.0 - smoothstep(0.80, 1.0, r));
}

float glare(vec2 p, float core) {
    float r = length(p);
    float k = pow(1.0 / (1.0 + (r / 0.06) * (r / 0.06)), 0.9) * 0.75 * core + exp(-r * r * 5.0) * 0.3;
    return k * (1.0 - smoothstep(0.6, 1.0, r));
}

// The glow's profile (PlanetPainter#glow's, without the cut): a soft fall to nothing at r = 1, a little sharper heart.
float glowProfile(float r) {
    return r >= 1.0 ? 0.0 : pow(1.0 - r, 2.2) * 0.85 + exp(-r * r * 60.0) * 0.15;
}

// A warm star's faint outer light run toward gold, by t (0 to 1), as much as the star is warm (its red over its blue): faint, a
// pale warm white reads grey or olive on the black (Checkpoint B, round 3's visual review); a blue-white star's keeps its own colour.
vec3 warmed(vec3 c, float t) {
    float warm = clamp((c.r - c.b) / max(c.r, 1e-4) * 3.0, 0.0, 1.0);
    return mix(vec3(1.0), vec3(1.0, 0.86, 0.62), t * warm);
}

vec3 sprite(vec2 p) {
    int shape = int(floor(vertexColor.a * 8.0 + 0.5));
    float r = length(p);
    vec3 c = vertexColor.rgb;
    if (shape == 1) {
        // A point's halo, warming toward gold as it fades.
        return c * glowProfile(r) * warmed(c, smoothstep(0.25, 0.85, r));
    }
    if (shape == 2) {
        // A diffraction spike: the glow's profile along its length, to nothing at its tips (cut at 64% of it, its end was a step).
        return c * glowProfile(abs(p.x));
    }
    if (shape == 3) {
        // A point's core: flat to a fifth of its radius, falling softly to nothing at its edge.
        float k = 1.0 - smoothstep(0.2, 1.0, r);
        return c * k * k;
    }
    if (shape == 4) {
        // A small face, its quad 1.5 times the face (r 1 the limb at 1/1.5 of the quad): bright to near its edge, a warm limb darkening,
        // its edge soft over 18% of its radius and never over less than a pixel and a half (a face a few pixels across had an edge under
        // half a pixel soft, and enlarged it read as a square: Checkpoint B's reviews, a stepped outline). The fade straddles the limb,
        // half in, half out, so it overlaps the corona's rim there (ending at the limb, the two left a half-pixel dip between them: a
        // ring of dark pixels, round 4's technical review).
        float rf = r * 1.5;
        float rr = min(rf, 1.0);
        float mu = sqrt(max(0.0, 1.0 - rr * rr));
        float k = 1.0 - 0.32 * (1.0 - mu) - 0.12 * (1.0 - mu) * (1.0 - mu);
        float soft = min(0.9, max(0.18, 1.5 * fwidth(rf)));
        return c * vec3(k, k * (0.84 + 0.16 * mu), k * (0.66 + 0.34 * mu)) * (1.0 - smoothstep(1.0 - soft * 0.5, 1.0 + soft * 0.5, rf));
    }
    // A prominence's cross-section: a broad soft band across, clear at both its sides (its length's fade is in the vertices' colours).
    float u = abs(p.x);
    return c * exp(-u * u / 0.22) * (1.0 - smoothstep(0.85, 1.0, u));
}

void main() {
    vec2 p = texCoord0 * 2.0 - 1.0;
    vec3 c;
    // The corona's outer reaches warmed as the halo's are (the face's edge at 1 / GlowCorona of the quad). Its light comes at half in the
    // vertices' colour, doubled here: a vertex's colour is bytes, and a small face's corona brighter than whole wrapped round in them (its
    // red past 255 came back as a deep violet, StarDraw#coronaGain).
    if (GlowShape < 0.5) c = vertexColor.rgb * 2.0 * warmed(vertexColor.rgb, smoothstep(1.2, 2.2, length(p) * GlowCorona)) * (corona(p) * vertexColor.a);
    else if (GlowShape < 1.5) c = vertexColor.rgb * glare(p, vertexColor.a);
    else c = sprite(p);
    c = floor(c * 255.0 + hash12(gl_FragCoord.xy)) / 255.0;
    fragColor = vec4(c, 1.0);
}
