package com.example.defyingtheheavens;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * The planets' days (the user's word, 2026-11-28: "if the night and day cycle on the planet isn't done yet do that"; they chose that the
 * planets turn). Every planet and moon of the Astral Realm turns once a Minecraft day, each from its own start, about an axis square to the
 * way to its star (so day and night part along a line from pole to pole), the axis leaning with its system's plane (home's upright); the
 * Overworld seen from space turns too, its home meridian at the Overworld's own hour.
 * <ul>
 *   <li><b>On a planet's land the hour is where one stands</b> ({@link #dayTime}): noon under its star, midnight on the far side, a tick
 *   later for every {@link #BLOCKS_PER_TICK} blocks east (the land's 960,000 blocks round its equator a whole day). Days and nights as long
 *   as the Overworld's, by vanilla's own reckoning of the hour (DimensionType#timeOfDay).</li>
 *   <li><b>All in the surfaces that goes by the hour asks it where it is</b> (LevelDayMixin): the light by the block
 *   (Level#getMaxLocalRawBrightness); the level's own day, night and darkness by the place of whatever is ticking ({@link #enter}: an entity
 *   and its passengers, a player, one going to bed, a daylight detector); on the client, by the eye ({@link #eye}). Asked elsewhere (a command,
 *   the level's own tick), the realm's own hour, the Overworld's.</li>
 *   <li><b>Seen from space the planet is turned to the hour</b> ({@link #frame}): one coming down lands under where one met its air as it
 *   lies then (AstralRealm#landingColumn), one leaving rises over where one stood, and its face is lit by the hour of each of its places
 *   (the client's PlanetDraw), so the side one sees in the night is the side where it is night.</li>
 *   <li><b>Sleeping on its land skips its own night</b> (PlanetSleep): its day goes on to the next sunrise where its sleeper lies
 *   ({@link #sleptAhead}), the Overworld's and every other planet's unmoved.</li>
 * </ul>
 */
public final class PlanetDay {
	private PlanetDay() {}

	/** A day's ticks. */
	public static final long DAY = 24_000L;
	/** Blocks east for each tick later the hour is: the land's girth round its equator over a day's ticks (960,000 / 24,000 = 40). */
	public static final double BLOCKS_PER_TICK = 2.0 * AstralPlanets.LAND_RADIUS / DAY;

	// --- The hour on the land ---

	/**
	 * The day time at land (x of the surfaces) of {@code planet}, the world's day time {@code worldDay} (the Overworld's: every realm keeps
	 * that clock): {@link #start} at its middle, the more ahead the farther east. Never below {@code worldDay} (its land's west edge
	 * {@code start - 12,000} ahead, and {@code start} is at least 12,000): vanilla's days count from 0.
	 */
	public static long dayTime(long worldDay, AstralPlanets.Planet planet, double x) {
		if (planet == null || planet.isOverworld()) return worldDay;
		double dx = Mth.clamp(x - planet.landX(), -AstralPlanets.LAND_RADIUS, AstralPlanets.LAND_RADIUS);
		return worldDay + start(planet) + (long) Math.floor(dx / BLOCKS_PER_TICK);
	}

	/**
	 * How far ahead of the world's day {@code planet}'s day is at the middle of its land (its longitude 0): 12,000 and its own share of a
	 * day more (from its seed: no two planets' noons alike), and the nights slept away on it since ({@link #sleptAhead}); the Overworld's
	 * home meridian keeps its own hour (0).
	 */
	public static long start(AstralPlanets.Planet planet) {
		if (planet == null || planet.isOverworld()) return 0;
		long h = planet.seed() ^ 0xDA75L;
		h *= 0x9E3779B97F4A7C15L;
		h ^= h >>> 31;
		return DAY / 2 + Math.floorMod(h, DAY) + sleptAhead(planet);
	}

	/**
	 * The ticks each planet's day has gone on by its sleepers (PlanetSleep), by planet seed: the server's, kept with its world, and its
	 * clients' as it sends them (one map where they share a game: one's own world).
	 */
	private static volatile Long2LongMap sleptAhead = Long2LongMaps.EMPTY_MAP;

	/** The ticks {@code planet}'s day has gone on by its sleepers skipping its nights (PlanetSleep): none if no night was slept away. */
	public static long sleptAhead(AstralPlanets.Planet planet) {
		Long2LongMap ahead = sleptAhead;
		return ahead.isEmpty() ? 0 : ahead.get(planet.seed());
	}

	/** Every planet's nights slept away, by planet seed (the server's as it starts and as one is slept away, the client's as it's sent). */
	public static void setSleptAhead(Long2LongMap ahead) {
		sleptAhead = ahead.isEmpty() ? Long2LongMaps.EMPTY_MAP : Long2LongMaps.unmodifiable(new Long2LongOpenHashMap(ahead));
	}

	/** No nights slept away known (a server stopped, a client left it). */
	public static void forgetSleptAhead() {
		sleptAhead = Long2LongMaps.EMPTY_MAP;
	}

	/** The world's day time: the Overworld's (every realm's clock is it). */
	public static long worldDay(MinecraftServer server) {
		return server.overworld().getLevelData().getDayTime();
	}

	/**
	 * The day time {@code level} keeps at (x, z): a planet's land's own there; on a corpse realm adrift between the systems (Part F: no sun),
	 * midnight always; {@code own} (the level's) anywhere else (a corpse realm with a sun keeps the world's: its land's dawn is the world's).
	 */
	public static long dayTimeAt(Level level, long own, double x, double z) {
		if (ModDimensions.isCorpseRealm(level.dimension())) {
			AstralPlanets.Corpse c = CorpseLand.at(x, z);
			return c != null && c.adrift() ? Math.floorDiv(own, DAY) * DAY + 18_000 : own;
		}
		if (!ModDimensions.isPlanetSurface(level.dimension())) return own;
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Planet planet = planets == null ? null : planets.planetAt(x, z);
		return planet == null ? own : dayTime(own, planet, x);
	}

	/** {@link #dayTimeAt} at {@code pos}, the level's own day time the realm's. */
	public static long dayTimeAt(Level level, BlockPos pos) {
		return dayTimeAt(level, level.getLevelData().getDayTime(), pos.getX() + 0.5, pos.getZ() + 0.5);
	}

	/**
	 * {@code level}'s sky darkness (0 at noon to 11 at night, as Level#updateSkyBrightness reckons it: its rain and thunder too) at day time
	 * {@code dayTime}.
	 */
	public static int skyDarken(Level level, long dayTime) {
		double rain = 1.0 - level.getRainLevel(1.0F) * 5.0F / 16.0;
		double thunder = 1.0 - level.getThunderLevel(1.0F) * 5.0F / 16.0;
		double sun = 0.5 + 2.0 * Mth.clamp(Mth.cos(level.dimensionType().timeOfDay(dayTime) * Mth.TWO_PI), -0.25, 0.25);
		return (int) ((1.0 - sun * rain * thunder) * 11.0);
	}

	/**
	 * Whether day time {@code dayTime} is night in {@code level} but for a thunderstorm (its sky darkness 4 or more by the hour and the rain,
	 * as {@link #skyDarken} reckons it without the thunder): rain's earlier dusk is (vanilla lets one sleep then), a thunderstorm's dark by
	 * day isn't (PlanetSleep: only a night is slept away; DNF round 2's technical review, rain at dusk).
	 */
	public static boolean nightBesidesThunder(Level level, long dayTime) {
		double rain = 1.0 - level.getRainLevel(1.0F) * 5.0F / 16.0;
		double sun = 0.5 + 2.0 * Mth.clamp(Mth.cos(level.dimensionType().timeOfDay(dayTime) * Mth.TWO_PI), -0.25, 0.25);
		return (int) ((1.0 - sun * rain) * 11.0) >= 4;
	}

	/** {@code level}'s sky darkness at {@code pos}: a planet's land's by its own hour there, the level's own anywhere else. */
	public static int skyDarkenAt(Level level, BlockPos pos) {
		if (!ModDimensions.hasOwnHours(level.dimension())) return level.getSkyDarken();
		long own = level.getLevelData().getDayTime();
		long here = dayTimeAt(level, own, pos.getX() + 0.5, pos.getZ() + 0.5);
		return here == own ? level.getSkyDarken() : skyDarken(level, here);
	}

	/** Whether it is night at (x, z) of {@code level} (Level#isNight, by the hour there). */
	public static boolean isNight(Level level, double x, double z) {
		if (!ModDimensions.hasOwnHours(level.dimension())) return level.isNight();
		if (level.dimensionType().hasFixedTime()) return false;
		return skyDarken(level, dayTimeAt(level, level.getLevelData().getDayTime(), x, z)) >= 4;
	}

	// --- Where the hour is asked (LevelDayMixin) ---

	/** The places the hour is asked at on this thread, innermost last: x and z. */
	private static final class Here {
		double[] x = new double[8], z = new double[8];
		int depth;
	}

	private static final ThreadLocal<Here> HERE = ThreadLocal.withInitial(Here::new);

	/** The client's eye in the surfaces (the render thread's, set each frame and tick: AstralClient). */
	private static volatile double eyeX, eyeZ;
	private static volatile boolean eyeSet;

	/** The hour is asked at (x, z) on this thread until {@link #leave}: the place of what is ticking (nested: a passenger in its vehicle). */
	public static void enter(double x, double z) {
		Here h = HERE.get();
		if (h.depth == h.x.length) {
			h.x = Arrays.copyOf(h.x, h.depth * 2);
			h.z = Arrays.copyOf(h.z, h.depth * 2);
		}
		h.x[h.depth] = x;
		h.z[h.depth] = z;
		h.depth++;
	}

	/**
	 * The hour is asked from no place until {@link #leave}: the world's own, wherever the thread was (the time a player is sent:
	 * PlayerListDayMixin; their client reckons the hour where they stand from the world's).
	 */
	public static void enterNowhere() {
		enter(Double.NaN, Double.NaN);
	}

	/** The place last {@link #enter}ed is let go. */
	public static void leave() {
		Here h = HERE.get();
		if (h.depth > 0) h.depth--;
	}

	/** Every place let go (a level's tick begins: none left by a tick that failed half way lingers). */
	public static void reset() {
		HERE.get().depth = 0;
	}

	/** The client's eye stands at (x, z) (each frame and tick). */
	public static void eye(double x, double z) {
		eyeX = x;
		eyeZ = z;
		eyeSet = true;
	}

	/** The client has left its world: no eye. */
	public static void noEye() {
		eyeSet = false;
	}

	/**
	 * The day time {@code level} keeps where its hour is asked now ({@code own}: the level's own): on a planet's land, the client's at its
	 * eye and the server's at the place {@link #enter}ed last; the level's own where neither is, and in every other realm.
	 */
	public static long dayTimeHere(Level level, long own) {
		if (!ModDimensions.hasOwnHours(level.dimension())) return own;
		double x, z;
		if (level.isClientSide) {
			if (!eyeSet) return own;
			x = eyeX;
			z = eyeZ;
		} else {
			Here h = HERE.get();
			if (h.depth == 0) return own;
			x = h.x[h.depth - 1];
			z = h.z[h.depth - 1];
			if (Double.isNaN(x)) return own; // asked from nowhere (enterNowhere)
		}
		return dayTimeAt(level, own, x, z);
	}

	/** {@code level}'s sky darkness where its hour is asked now (as {@link #dayTimeHere}), or -1 where it keeps its own. */
	public static int skyDarkenHere(Level level) {
		if (!ModDimensions.hasOwnHours(level.dimension())) return -1;
		long own = level.getLevelData().getDayTime();
		long here = dayTimeHere(level, own);
		return here == own ? -1 : skyDarken(level, here);
	}

	// --- Seen from space ---

	/**
	 * A planet's own axes in space at an hour: its land's x (longitude 0 on its equator, the land's middle), its north pole (the land's
	 * north, toward -z), and its land's z (longitude 90 degrees, east of x). PlanetTerrain#directionOver and #landUnder are in these axes.
	 */
	public record Frame(Vec3 x, Vec3 pole, Vec3 z) {
		/** A way out of the planet's middle in its own axes, in space's. */
		public Vec3 toSpace(Vec3 d) {
			return x.scale(d.x).add(pole.scale(d.y)).add(z.scale(d.z));
		}

		/** A way in space, in the planet's own axes. */
		public Vec3 toLand(Vec3 v) {
			return new Vec3(v.dot(x), v.dot(pole), v.dot(z));
		}
	}

	/** The way from {@code planet} to its star (a unit vector; the Overworld's is Taiyang). */
	public static Vec3 sun(AstralPlanets planets, AstralPlanets.Planet planet) {
		AstralPlanets.Star star = planets.star(planet.system());
		if (star == null) return new Vec3(1, 0, 0);
		Vec3 way = star.pos().subtract(planet.pos());
		return way.lengthSqr() < 1e-9 ? new Vec3(1, 0, 0) : way.normalize();
	}

	/**
	 * {@code planet}'s north pole: its system's plane's up (AstralPlanets#tilt; home's straight up) laid square to the way to its star
	 * {@code sun}, so the star always stands over its equator and day and night part from pole to pole.
	 */
	public static Vec3 axis(AstralPlanets planets, AstralPlanets.Planet planet, Vec3 sun) {
		Vec3 up = planets.tilt(planet.system());
		Vec3 a = up.subtract(sun.scale(up.dot(sun)));
		if (a.lengthSqr() < 1e-6) {
			Vec3 side = Math.abs(sun.x) < 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
			a = side.subtract(sun.scale(side.dot(sun)));
		}
		return a.normalize();
	}

	/**
	 * The longitude (radians, -pi to pi) of {@code planet}'s land where it is noon at world day time {@code worldDay} (ticks, a fraction
	 * of one for the frame between them): where its star stands overhead.
	 */
	public static double noonLongitude(AstralPlanets.Planet planet, double worldDay) {
		// The day time at longitude L is worldDay + start + L / 2pi * DAY; noon is 6,000.
		double turns = (Math.floorMod(6000L - start(planet), DAY) - Math.floorMod((long) Math.floor(worldDay), DAY) - (worldDay - Math.floor(worldDay))) / DAY;
		turns -= Math.floor(turns);
		return (turns >= 0.5 ? turns - 1 : turns) * 2 * Math.PI;
	}

	/** {@code planet}'s axes in space at world day time {@code worldDay}: turned so the land where it is noon faces its star. */
	public static Frame frame(AstralPlanets planets, AstralPlanets.Planet planet, double worldDay) {
		Vec3 sun = sun(planets, planet);
		Vec3 pole = axis(planets, planet, sun);
		Vec3 east = sun.cross(pole); // the way east over the land under its star
		double noon = noonLongitude(planet, worldDay);
		double c = Math.cos(noon), s = Math.sin(noon);
		// Longitude 0 lies {@code noon} west of the star's place, longitude 90 degrees east of it.
		return new Frame(sun.scale(c).subtract(east.scale(s)), pole, sun.scale(s).add(east.scale(c)));
	}

	/**
	 * Where day {@code d} begins on {@code planet}'s land for the client's painted face, as its shader reckons the hour: vanilla's
	 * {@code frac(dayTime / DAY - 0.25)} (DimensionType#timeOfDay's own start) at longitude 0, at world day time {@code worldDay}.
	 */
	public static double dayStart(AstralPlanets.Planet planet, double worldDay) {
		double d = (Math.floorMod(start(planet) - 6000L, DAY) + Math.floorMod((long) Math.floor(worldDay), DAY) + (worldDay - Math.floor(worldDay))) / DAY;
		return d - Math.floor(d);
	}

	/**
	 * The way up, east and north in space over land {@code dz} (south of its middle) of {@code planet} when its star stands {@code hour}
	 * from noon there (radians: the sky's own, Level#getTimeOfDay times 2 pi, the star west of overhead after noon): {up, east, north}.
	 * The star overhead at noon on the equator, lower toward the poles; risen and set at the same hours everywhere.
	 */
	public static Vec3[] sky(AstralPlanets planets, AstralPlanets.Planet planet, double dz, double hour) {
		Vec3 sun = sun(planets, planet), pole = axis(planets, planet, sun), east0 = sun.cross(pole);
		double lat = Mth.clamp(PlanetTerrain.lat(dz), -1.55, 1.55);
		// Noon's place on the equator turned east by the hour: the land one stands on has come round that far from under its star.
		Vec3 equator = sun.scale(Math.cos(hour)).add(east0.scale(Math.sin(hour)));
		Vec3 up = equator.scale(Math.cos(lat)).add(pole.scale(Math.sin(lat))).normalize();
		Vec3 east = up.cross(pole).normalize();
		Vec3 north = east.cross(up).normalize();
		return new Vec3[] {up, east, north};
	}
}
