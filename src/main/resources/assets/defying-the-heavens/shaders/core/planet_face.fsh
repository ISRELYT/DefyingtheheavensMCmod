#version 150

// A planet's face as it turns (client/PlanetDraw; PlanetDay: the user's word of 2026-11-28, the planets turn), lit as the painter lit it
// (PlanetPainter#paint) but by the hour of each place on its land: vanilla's own reckoning of the sun's angle from the day time
// (DimensionType#timeOfDay), the farther east the later, so the side one sees in the night is where its land has night.
//
// Sampler0: its land's and seas' colours, unlit. Sampler1 (PlanetPainter#layers): r, g its slopes east and north (as the shading takes
// them, its relief made more of; s / (1 + |s|), from 0.5 at flat), b its glow (lava, crystal, fissures), a its clouds' cover.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

// Vanilla's frac(dayTime / 24000 - 0.25) at the land's longitude 0 (its middle, u 0.5): the day begun there, from noon.
uniform float DayStart;
uniform vec3 CloudColour;
// The look's cloud cover (PlanetLooks): how dense a cloud of a given cover is, for its light.
uniform float CloudCover;
uniform vec3 AirColour;
// 0 where there is no air.
uniform float AirStrength;
uniform vec3 GlowColour;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

const float PI = 3.14159265358979;

// Smooth from 0 at `from` to 1 at `to` (either way round: GLSL's smoothstep wants them in order).
float smoothTo(float from, float to, float x) {
    float t = clamp((x - from) / (to - from), 0.0, 1.0);
    return t * t * (3.0 - 2.0 * t);
}

float slope(float stored) {
    float e = clamp(stored * 2.0 - 1.0, -0.995, 0.995);
    return e / (1.0 - abs(e));
}

void main() {
    vec3 albedo = texture(Sampler0, texCoord0).rgb;
    vec4 relief = texture(Sampler1, texCoord0);

    // The place: longitude round the equator from the land's west edge, latitude from its north pole.
    float lon = (texCoord0.x * 2.0 - 1.0) * PI;
    float lat = (0.5 - texCoord0.y) * PI;
    float cl = cos(lat), sl = sin(lat), co = cos(lon), so = sin(lon);
    vec3 up = vec3(cl * co, sl, cl * so);
    vec3 east = vec3(-so, 0.0, co);
    vec3 north = vec3(-sl * co, cl, -sl * so);

    // The hour here, as the land's own sky has it: the sun's angle past noon by vanilla's reckoning of the day time, and the sun that far
    // west of overhead (over the equator: the planet's axis stands square to it).
    float d = fract(DayStart + texCoord0.x - 0.5);
    float hour = (2.0 * d + 0.5 - 0.5 * cos(PI * d)) / 3.0 * 2.0 * PI;
    float sunLon = lon - hour;
    vec3 light = vec3(cos(sunLon), 0.0, sin(sunLon));

    vec3 n = normalize(up - east * slope(relief.r) - north * slope(relief.g));
    float d0 = dot(up, light);
    float dn = dot(n, light);
    float day = smoothTo(-0.14, 0.16, d0);
    float lit = max(0.0, dn) * day;

    // Clouds, and their shadow on the land a little toward the sun's far side.
    float cloud = relief.a;
    vec3 off = normalize(up - light * 0.012);
    vec2 offUv = vec2(atan(off.z, off.x) / (2.0 * PI) + 0.5, 0.5 - asin(clamp(off.y, -1.0, 1.0)) / PI);
    float shadow = texture(Sampler1, offUv).a;
    lit *= 1.0 - 0.45 * shadow;
    float density = 0.9 - CloudCover + 0.32 * cloud;
    float cloudLit = smoothTo(-0.1, 0.25, d0) * (0.75 + 0.25 * max(0.0, d0)) * (0.82 + 0.18 * density);

    // Sunlight, reddened where it comes in low across the air at the terminator.
    float warm = AirStrength > 0.0 ? smoothTo(0.35, 0.0, d0) * day : 0.0;
    vec3 l = lit * vec3(1.0 + 0.15 * warm, 1.0 - 0.15 * warm, 1.0 - 0.35 * warm);
    vec3 colour = albedo * (0.02 + l * 1.05);
    // A little of the air's own colour over the lit land.
    if (AirStrength > 0.0) colour = mix(colour, AirColour * lit, 0.1 * AirStrength * day);
    // Glow: lava and crystal, seen most on the night side, through the clouds dimly.
    float shine = relief.b * (1.0 - 0.7 * cloud) * (0.45 + 0.55 * (1.0 - day));
    colour += shine * GlowColour;
    colour = mix(colour, CloudColour * cloudLit, cloud);
    fragColor = vec4(colour, vertexColor.a);
}
