package com.example.defyingtheheavens;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Astral Realm (AstralPlanets, PlanetTerrain, AstralRealm, VoidVestige, VestigeSpawner): the catalog, the planets' lands,
 * the way from the sky to the land and back, the fliers' and the Vestiges' speeds and strengths. (The game-test server loads none
 * of the mod's dimensions, so going there is checked in game.)
 */
public class AstralGameTests implements FabricGameTest {
	private static AstralPlanets catalog() {
		return AstralPlanets.forSeed(AstralPlanets.astralSeed(20261017L));
	}

	/**
	 * Part F (2026-11-28): the corpse realms come after everything, from their own random stream, so worlds already played keep every
	 * star and planet exactly as it was: the catalog hashed as it was before Part F (its code run on the four seeds, 22:45), and the
	 * corpse realms as the brief places them: about one for every 28 systems, never home's nor near it, each past its system's last
	 * planet, clear of every body's air and every star's heat, and under its own sun alone (no other star nearer, or within 16 of its
	 * radii); three adrift, with no sun.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseRealmsLeaveEveryStarAndPlanetAsItWas(GameTestHelper helper) {
		long[][] before = {{0L, -4646004699821569448L}, {12345L, 6371690165260820868L}, {-5693763373818902362L, 1963653262602872647L},
				{7949085099466295036L, -928199488499157874L}};
		for (long[] seed : before) {
			AstralPlanets planets = AstralPlanets.build(seed[0]);
			helper.assertTrue(catalogHash(planets) == seed[1], "seed " + seed[0] + ": every star and planet as before Part F");
			List<AstralPlanets.Corpse> corpses = planets.corpses();
			int systems = planets.stars().size() - 1;
			int inSystems = 0, adrift = 0;
			for (AstralPlanets.Corpse c : corpses) {
				if (c.adrift()) {
					adrift++;
					for (AstralPlanets.Star star : planets.stars()) {
						helper.assertTrue(star.pos().distanceTo(c.pos()) > c.shield() + star.radius() * AstralRealm.STAR_HEAT, "corpse " + c.index() + " adrift clear of every star");
					}
				} else {
					inSystems++;
					AstralPlanets.Star star = planets.star(c.system());
					helper.assertTrue(c.system() > 0 && star.pos().distanceTo(AstralPlanets.SPACE_CENTRE) > AstralPlanets.CORPSE_HOME_CLEAR,
							"corpse " + c.index() + " neither home's nor near it");
					double outer = 0;
					for (AstralPlanets.Planet p : planets.planets()) if (p.system() == c.system()) outer = Math.max(outer, p.pos().distanceTo(star.pos()));
					helper.assertTrue(c.pos().distanceTo(star.pos()) > outer, "corpse " + c.index() + " past its system's last planet");
					// Under its own sun alone (round 3's takes: a hand hung nearer a neighbour's star than its own, a second sun in its night).
					for (AstralPlanets.Star other : planets.stars()) {
						if (other.index() == c.system()) continue;
						double d = other.pos().distanceTo(c.pos());
						helper.assertTrue(d > c.pos().distanceTo(star.pos()) && d >= other.radius() * AstralPlanets.CORPSE_FOREIGN_STARS,
								"corpse " + c.index() + " under its own sun alone (star " + other.index() + " " + Math.round(d / other.radius()) + " of its radii off)");
					}
				}
				helper.assertTrue(AstralPlanets.inBound(c.pos(), c.shield()), "corpse " + c.index() + " inside space's bound");
				for (AstralPlanets.Planet p : planets.planets()) {
					helper.assertTrue(p.pos().distanceTo(c.pos()) > c.shield() + p.atmosphere(), "corpse " + c.index() + " clear of planet " + p.index());
				}
				helper.assertTrue(c.landLength() >= 6_000 && c.landLength() <= 40_000, "corpse " + c.index() + " 6,000 to 40,000 blocks long");
				helper.assertTrue(c.unrest() >= 10 && c.unrest() <= 60, "corpse " + c.index() + " starts at 10 to 60 unrest");
				helper.assertTrue(Math.abs(c.axis().dot(c.face())) < 1e-6, "corpse " + c.index() + "'s land square to its length");
			}
			// The first wave (about one for every 28 systems) and the second (2026-12-01): CORPSES_IN_SYSTEMS in systems all told, one to a
			// system; the drifting ones numbered right after the first wave, as they always were.
			int wanted = Math.round(systems / (float) AstralPlanets.SYSTEMS_PER_CORPSE);
			helper.assertTrue(inSystems >= AstralPlanets.CORPSES_IN_SYSTEMS - 5 && inSystems <= AstralPlanets.CORPSES_IN_SYSTEMS,
					"about " + AstralPlanets.CORPSES_IN_SYSTEMS + " in systems (" + inSystems + ")");
			helper.assertTrue(adrift == AstralPlanets.CORPSES_ADRIFT, "three adrift (" + adrift + ")");
			java.util.Map<Integer, Integer> perSystem = new java.util.HashMap<>();
			int firstAdrift = -1;
			for (AstralPlanets.Corpse c : corpses) {
				if (c.adrift()) {
					if (firstAdrift < 0) firstAdrift = c.index();
				} else {
					helper.assertTrue(perSystem.merge(c.system(), 1, Integer::sum) <= 2, "at most two corpse realms to system " + c.system());
				}
				helper.assertTrue(CorpseLand.hasLand(c.index()), "corpse " + c.index() + " has a land on the grid");
			}
			helper.assertTrue(firstAdrift >= wanted - 2 && firstAdrift <= wanted, "the drifting ones numbered after the first wave (" + firstAdrift + ")");
			// The same on the client as on the server: made again from the seed, the same.
			AstralPlanets again = AstralPlanets.build(seed[0]);
			for (int i = 0; i < corpses.size(); i++) helper.assertTrue(again.corpses().get(i).equals(corpses.get(i)), "corpse " + i + " the same from the seed");
		}
		helper.succeed();
	}

	/** Every star and planet of {@code planets} hashed (the same sums as Part F's baseline, taken from the code before it). */
	private static long catalogHash(AstralPlanets p) {
		long h = 0xcbf29ce484222325L;
		for (AstralPlanets.Star s : p.stars()) {
			h = mixHash(h, s.index()); h = mixHash(h, Double.doubleToLongBits(s.pos().x)); h = mixHash(h, Double.doubleToLongBits(s.pos().y));
			h = mixHash(h, Double.doubleToLongBits(s.pos().z)); h = mixHash(h, Float.floatToIntBits(s.radius())); h = mixHash(h, s.colour()); h = mixHash(h, s.name().hashCode());
		}
		for (AstralPlanets.Planet q : p.planets()) {
			h = mixHash(h, q.index()); h = mixHash(h, q.system()); h = mixHash(h, q.parent()); h = mixHash(h, q.kind().ordinal());
			h = mixHash(h, Double.doubleToLongBits(q.pos().x)); h = mixHash(h, Double.doubleToLongBits(q.pos().y)); h = mixHash(h, Double.doubleToLongBits(q.pos().z));
			h = mixHash(h, Float.floatToIntBits(q.radius())); h = mixHash(h, Double.doubleToLongBits(q.qi())); h = mixHash(h, q.seed()); h = mixHash(h, q.rings() ? 1 : 0);
			h = mixHash(h, q.name().hashCode());
		}
		return h;
	}

	private static long mixHash(long h, long v) {
		h ^= v;
		h *= 0x100000001b3L;
		return h ^ (h >>> 29);
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void theCatalogHoldsThirtySixHundredPlanetsApart(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		helper.assertTrue(planets.planets().size() == AstralPlanets.PLANETS, "3600 planets (" + planets.planets().size() + ")");
		helper.assertTrue(AstralPlanets.forSeed(planets.seed()) == planets, "One catalog to a seed");
		AstralPlanets again = new AstralPlanetsProbe(planets.seed()).make();
		helper.assertTrue(again.planets().get(1234).pos().equals(planets.planets().get(1234).pos()) && again.planets().get(1234).kind() == planets.planets().get(1234).kind(),
				"The same seed, the same planets");
		Map<AstralPlanets.Kind, Integer> kinds = new EnumMap<>(AstralPlanets.Kind.class);
		for (AstralPlanets.Planet planet : planets.planets()) {
			kinds.merge(planet.kind(), 1, Integer::sum);
			helper.assertTrue(AstralPlanets.inBound(planet.pos(), planet.atmosphere() + 4000) && !AstralPlanets.inOldLayout(planet.pos().subtract(0, planet.atmosphere(), 0)),
					planet.name() + " lies inside space's bound with room to spare, above where the old layout lay");
			helper.assertTrue(planet.qi() > 0 && planet.qi() <= 3.0 && AstralPlanets.MAX_QI <= 3.0, planet.name() + "'s qi never passes three times the lower realms' (" + planet.qi() + ")");
			helper.assertTrue(planets.planetAt(planet.landX(), planet.landZ()) == planet, planet.name() + "'s land is its own");
		}
		helper.assertTrue(kinds.size() == AstralPlanets.Kind.values().length, "Every kind of planet is among them (" + kinds + ")");
		// Clear of every star's heat, not its own star's alone: an outer planet of one system used to stray into the next's.
		for (AstralPlanets.Planet planet : planets.planets()) {
			for (AstralPlanets.Star star : planets.stars()) {
				helper.assertTrue(planet.pos().distanceTo(star.pos()) - planet.atmosphere() > star.radius() * AstralRealm.STAR_HEAT,
						planet.name() + "'s air is clear of " + star.name() + "'s heat" + (star.index() == planet.system() ? " (its own star)" : ""));
			}
		}
		// No planet's air touches another's, in its own system or any other, nor the Overworld's.
		java.util.List<AstralPlanets.Planet> all = new java.util.ArrayList<>(planets.planets());
		all.add(planets.overworld());
		for (int i = 0; i < all.size(); i++) {
			AstralPlanets.Planet a = all.get(i);
			for (int j = i + 1; j < all.size(); j++) {
				AstralPlanets.Planet b = all.get(j);
				double reach = a.atmosphere() + b.atmosphere();
				if (Math.abs(a.pos().x - b.pos().x) > reach || Math.abs(a.pos().z - b.pos().z) > reach) continue;
				helper.assertTrue(a.pos().distanceTo(b.pos()) > reach, a.name() + " and " + b.name() + " stand apart");
			}
		}
		helper.succeed();
	}

	/**
	 * Where each player has been (AstralVisits, the Astral brief's Part B): a system reached and a planet landed on count once, are told
	 * apart by player, and outlive a save and load; a planet's count of planets holds the Overworld in its own system.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void visitsAreKeptAndCountedOnce(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralVisits.Data data = new AstralVisits.Data();
		java.util.UUID a = java.util.UUID.randomUUID(), b = java.util.UUID.randomUUID();
		helper.assertTrue(data.reach(a, 12), "The first time a system is reached counts");
		helper.assertFalse(data.reach(a, 12), "The second doesn't");
		helper.assertTrue(data.land(a, 345), "A first landing counts");
		helper.assertFalse(data.land(a, -1), "The Overworld is never 'landed on' (it has no land of the Astral Realm's)");
		helper.assertFalse(data.reached(b, 12), "Another player hasn't been there");
		AstralVisits.Data loaded = AstralVisits.Data.load(data.save(new net.minecraft.nbt.CompoundTag()));
		helper.assertTrue(loaded.reached(a, 12) && loaded.landed(a, 345) && !loaded.reached(a, 13) && !loaded.landed(b, 345), "Saved and loaded as they were");
		int home = AstralVisits.planetsOf(planets, 0), counted = 1;
		for (AstralPlanets.Planet p : planets.planets()) if (p.system() == 0 && p.parent() < 0) counted++;
		helper.assertTrue(home == counted && home >= 4, "Taiyang's planets count the Overworld (" + home + ")");
		helper.succeed();
	}

	/** A catalog's every number but its places: its stars' and planets' order, sizes, colours, kinds, qi, seeds, rings and names. */
	private static long fingerprint(AstralPlanets planets) {
		StringBuilder b = new StringBuilder();
		for (AstralPlanets.Star s : planets.stars()) b.append(s.index()).append('|').append(s.radius()).append('|').append(s.colour()).append('|').append(s.name()).append(';');
		for (AstralPlanets.Planet q : planets.planets()) b.append(q.index()).append('|').append(q.system()).append('|').append(q.parent()).append('|').append(q.kind().getId())
				.append('|').append(q.radius()).append('|').append(q.qi()).append('|').append(q.seed()).append('|').append(q.rings()).append('|').append(q.name()).append(';');
		long h = 0xcbf29ce484222325L;
		for (int i = 0; i < b.length(); i++) {
			h ^= b.charAt(i);
			h *= 0x100000001b3L;
		}
		return h;
	}

	/**
	 * Space as a ball round home (the "space all around you" brief, 2026-11-24): the same systems and planets as the old flat layout made,
	 * in the same order, with the same land (their every number but their place: the fingerprint is the old code's own for this seed),
	 * home in its middle with the Overworld beside Taiyang as ever, the neighbours as far apart as they were, the near systems near, the
	 * sky from home filled above and below, each system round its star in a plane of its own (home's flat), and everything inside the
	 * bound, above where the old layout lay.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void spaceIsABallRoundHome(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		long print = fingerprint(planets);
		helper.assertTrue(print == 0x4c9fc522afc605bdL, "The flat layout's stars and planets, in its order (" + Long.toHexString(print) + ")");
		for (AstralPlanets.Planet planet : planets.planets()) {
			helper.assertTrue(planet.landX() == AstralPlanets.cellCentre(planet.index() % AstralPlanets.GRID) && planet.landZ() == AstralPlanets.cellCentre(planet.index() / AstralPlanets.GRID),
					planet.name() + "'s land is where its index puts it, as ever");
		}
		AstralPlanets.Star home = planets.star(0);
		helper.assertTrue(home.pos().equals(AstralPlanets.SPACE_CENTRE) && planets.overworld().pos().equals(AstralPlanets.OVERWORLD_POS)
				&& home.pos().subtract(planets.overworld().pos()).equals(new Vec3(-2600, 260, 1500)), "Taiyang in space's middle, the Overworld beside it as ever");
		// Home in the middle: the stars as many to every side of it.
		Vec3 mean = Vec3.ZERO;
		double farthest = 0;
		for (AstralPlanets.Star s : planets.stars()) {
			mean = mean.add(s.pos().subtract(home.pos()));
			farthest = Math.max(farthest, s.pos().distanceTo(home.pos()));
		}
		mean = mean.scale(1.0 / planets.stars().size());
		helper.assertTrue(mean.length() < 0.06 * farthest && farthest > 90_000 && farthest < 125_000,
				"Home in the middle of a ball (the stars' mean " + Math.round(mean.length()) + " off it, the farthest " + Math.round(farthest) + " out)");
		// Neighbours as far apart as the flat layout's (its median 14,700), the systems made first the nearest home.
		double[] nearest = new double[planets.stars().size()];
		for (AstralPlanets.Star a : planets.stars()) {
			double best = Double.MAX_VALUE;
			for (AstralPlanets.Star b : planets.stars()) if (a != b) best = Math.min(best, a.pos().distanceTo(b.pos()));
			nearest[a.index()] = best;
		}
		java.util.Arrays.sort(nearest);
		double median = nearest[nearest.length / 2];
		helper.assertTrue(median > 13_500 && median < 16_000, "Neighbours some 14,700 apart (median " + Math.round(median) + ")");
		for (int k = 1; k <= 10; k++) {
			helper.assertTrue(planets.star(k).pos().distanceTo(home.pos()) < 2.2 * AstralPlanets.BALL_STEP, planets.star(k).name() + ", made early, lies near home");
		}
		// The whole sky from home: a fifth of the stars or more 30 degrees and more above its horizon, and as many below.
		int above = 0, below = 0;
		for (AstralPlanets.Star s : planets.stars()) {
			Vec3 to = s.pos().subtract(planets.overworld().pos());
			double up = Math.toDegrees(Math.asin(to.y / to.length()));
			if (up >= 30) above++;
			if (up <= -30) below++;
		}
		helper.assertTrue(above > planets.stars().size() / 5 && below > planets.stars().size() / 5, "Stars high above home (" + above + ") and far below it (" + below + ")");
		// Each system in a plane of its own, tilted every way; home's flat. Its planets (not moons) in it, but for a few settle moved.
		helper.assertTrue(planets.tilt(0).equals(new Vec3(0, 1, 0)), "Taiyang's planets lie flat");
		int steep = 0, inPlane = 0, all = 0;
		for (int k = 1; k < planets.stars().size(); k++) if (Math.abs(planets.tilt(k).y) < Math.sqrt(0.5)) steep++;
		helper.assertTrue(steep > planets.stars().size() / 2, "Most systems tilted past 45 degrees (" + steep + ")");
		for (AstralPlanets.Planet planet : planets.planets()) {
			if (planet.parent() >= 0) continue;
			all++;
			Vec3 off = planet.pos().subtract(planets.star(planet.system()).pos());
			if (Math.abs(off.dot(planets.tilt(planet.system()))) <= AstralPlanets.PLANET_TILT + 1) inPlane++;
		}
		helper.assertTrue(inPlane >= all * 0.97, "Planets round their star in its plane (" + inPlane + " of " + all + ")");
		// Nothing near the bound, nor down where the old layout lay.
		helper.assertTrue(AstralPlanets.SPACE_CENTRE.y - AstralPlanets.SPACE_RADIUS > AstralPlanets.OLD_CEILING + 4000, "The ball's lowest point above the old layout's space");
		for (AstralPlanets.Star s : planets.stars()) {
			helper.assertTrue(AstralPlanets.inBound(s.pos(), s.radius() * AstralRealm.STAR_HEAT + 4000), s.name() + "'s heat inside space's bound with room to spare");
		}
		helper.succeed();
	}

	/**
	 * What was left in space under the old flat layout (space became a ball, 2026-11-24): a thing by a planet goes with it into the ball
	 * (AstralPlanets#fromOldLayout), a Vestige of the Void is let go, and a flier is set down at home, safely (AstralRealm#leftInOldSpace),
	 * while one in the new space is left be.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void whatWasLeftInTheOldSpaceIsPutRight(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		int same = 0;
		AstralPlanets.Planet by = null;
		for (AstralPlanets.Planet planet : planets.planets()) {
			Vec3 old = planets.oldPlace(planet.index());
			helper.assertTrue(AstralPlanets.inOldLayout(old), planet.name() + " hung where the old layout lay");
			if (planets.fromOldLayout(old).distanceTo(planet.pos()) < 1) {
				same++;
				if (by == null && planet.system() > 0 && planet.parent() < 0) by = planet;
			}
		}
		helper.assertTrue(same >= planets.planets().size() * 0.97 && by != null, "Each planet's old place leads to the planet (" + same + ")");
		Vec3 old = planets.oldPlace(by.index()).add(by.atmosphere() + 60, 0, 0);
		Vec3 now = planets.fromOldLayout(old);
		helper.assertTrue(Math.abs(now.distanceTo(by.pos()) - (by.atmosphere() + 60)) < 1, "A thing left 60 blocks out of " + by.name() + "'s air is 60 out of it still");
		ServerLevel space = helper.getLevel().getServer().getLevel(ModDimensions.ASTRAL_VOID);
		helper.assertTrue(space != null, "Space is loaded");
		ItemEntity thing = new ItemEntity(space, old.x, old.y, old.z, new ItemStack(Items.DIAMOND));
		AstralRealm.putRight(thing, planets);
		helper.assertTrue(thing.position().distanceTo(now) < 1.0e-6 && !thing.isRemoved(), "A thing dropped there moves with its system");
		VoidVestige vestige = ModEntities.VOID_VESTIGE.create(space);
		helper.assertTrue(vestige != null, "A Vestige");
		vestige.moveTo(old.x, old.y + 300, old.z);
		AstralRealm.putRight(vestige, planets);
		helper.assertTrue(vestige.isRemoved(), "A Vestige there is let go");
		ServerPlayer flier = FakePlayer.get(space, new GameProfile(java.util.UUID.randomUUID(), "old-space-flier"));
		ServerPlayer stayer = FakePlayer.get(space, new GameProfile(java.util.UUID.randomUUID(), "new-space-flier"));
		try {
			flier.moveTo(old.x, old.y, old.z);
			flier.getAbilities().flying = true;
			stayer.moveTo(planets.overworld().pos().add(0, 900, 0));
			helper.assertFalse(AstralRealm.leftInOldSpace(stayer), "One in the new space is left be");
			helper.assertTrue(AstralRealm.leftInOldSpace(flier), "One in the old space is set down");
			helper.assertTrue(flier.level().dimension() == Level.OVERWORLD && Math.abs(flier.getY() - AstralRealm.ARRIVAL_MAX_Y) < 1e-6
					&& CultivationManager.get(flier).isFallProtected(), "...over home, the landing harmless (" + flier.level().dimension().location() + ", " + flier.getY() + ")");
		} finally {
			if (flier.level() instanceof ServerLevel level && level.players().contains(flier)) level.removePlayerImmediately(flier, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
			AstralRealm.forget(flier.getUUID());
			AstralRealm.forget(stayer.getUUID());
		}
		helper.succeed();
	}

	/** A second catalog of the same seed, made afresh (forSeed keeps the one in use). */
	private record AstralPlanetsProbe(long seed) {
		AstralPlanets make() {
			AstralPlanets.forSeed(seed ^ 1);
			return AstralPlanets.forSeed(seed);
		}
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void eachKindsLandIsItsOwn(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		Map<AstralPlanets.Kind, AstralPlanets.Planet> one = new EnumMap<>(AstralPlanets.Kind.class);
		for (AstralPlanets.Planet planet : planets.planets()) if (planet.parent() < 0) one.putIfAbsent(planet.kind(), planet);
		for (AstralPlanets.Planet planet : one.values()) {
			PlanetTerrain terrain = PlanetTerrain.of(planet);
			RandomSource r = RandomSource.create(planet.seed());
			int wet = 0, n = 400;
			for (int i = 0; i < n; i++) {
				// Spread over the sphere (not the map, which crowds its poles).
				double z = r.nextDouble() * 2 - 1, a = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
				double[] land = PlanetTerrain.landUnder(new Vec3(s * Math.cos(a), z, s * Math.sin(a)));
				PlanetTerrain.Column c = terrain.column(land[0], land[1], false);
				helper.assertTrue(c.ground() >= PlanetTerrain.MIN_Y && c.ground() <= PlanetTerrain.MAX_GROUND, planet.name() + "'s ground in bounds (" + c.ground() + ")");
				helper.assertTrue(c.ground() + Math.max(0, c.spire()) <= PlanetTerrain.TOP_Y + 30, "...and its spires");
				if (c.underFluid()) wet++;
			}
			double share = wet / (double) n;
			switch (planet.kind()) {
				case OCEAN -> helper.assertTrue(share > 0.6, "An ocean world is mostly sea (" + share + ")");
				case DESERT -> helper.assertTrue(share < 0.3, "A desert world is mostly dry (" + share + ")");
				case BARREN, ASHEN -> helper.assertTrue(share == 0, planet.kind() + " has no seas (" + share + ")");
				default -> { }
			}
		}
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void theWayDownIsTheLandBelowAndTheWayUpIsOverIt(GameTestHelper helper) {
		RandomSource r = RandomSource.create(7);
		for (int i = 0; i < 200; i++) {
			double z = r.nextDouble() * 1.8 - 0.9, a = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
			Vec3 way = new Vec3(s * Math.cos(a), z, s * Math.sin(a));
			double[] land = PlanetTerrain.landUnder(way.scale(500));
			helper.assertTrue(Math.abs(land[0]) <= AstralPlanets.LAND_RADIUS && Math.abs(land[1]) <= AstralPlanets.LAND_POLE, "The land under any way in is the planet's own");
			Vec3 back = PlanetTerrain.directionOver(land[0], land[1]);
			helper.assertTrue(back.distanceTo(way) < 1e-6, "...and the way out over that land is the way in (" + back + " vs " + way + ")");
		}
		helper.assertTrue(PlanetTerrain.directionOver(0, -AstralPlanets.LAND_POLE).y > 0.999, "North on the land is the planet's north pole");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void vestigesGrowWithTheirStrengthAndOutpaceTheirOwnStage(GameTestHelper helper) {
		VoidVestige weakest = ModEntities.VOID_VESTIGE.create(helper.getLevel());
		VoidVestige strongest = ModEntities.VOID_VESTIGE.create(helper.getLevel());
		weakest.setRank(VoidVestige.MIN_RANK);
		strongest.setRank(VoidVestige.MAX_RANK);
		helper.assertTrue(weakest.realm() == Realm.NASCENT_SOUL && weakest.stage() == Stage.EARLY, "The weakest is of Nascent Soul Early");
		helper.assertTrue(strongest.length() > 6 * weakest.length() && strongest.length() > 80, "The strongest is huge (" + strongest.length() + " blocks)");
		helper.assertTrue(strongest.getMaxHealth() > weakest.getMaxHealth() && strongest.getBbWidth() > weakest.getBbWidth(), "...stronger and larger to hit");
		for (int rank = VoidVestige.MIN_RANK; rank <= VoidVestige.MAX_RANK; rank++) {
			VoidVestige v = ModEntities.VOID_VESTIGE.create(helper.getLevel());
			v.setRank(rank);
			double flier = 20.2 * AstralRealm.spaceSpeed(v.realm(), v.stage()); // a cultivator of its stage sprinting through space
			helper.assertTrue(v.maxSpeed() > flier && v.maxSpeed() < flier * 1.2, "A Vestige of " + v.realm() + " " + v.stage() + " is a little faster than its stage flies");
			v.discard();
		}
		helper.assertTrue(20.2 * AstralRealm.spaceSpeed(Realm.HEAVENLY_BEING, Stage.EARLY) > weakest.maxSpeed(), "A Heavenly Being outflies the weakest");
		weakest.discard();
		strongest.discard();
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void vestigesAreStrongerFartherFromHome(GameTestHelper helper) {
		RandomSource r = RandomSource.create(3);
		for (int i = 0; i < 100; i++) {
			helper.assertTrue(VestigeSpawner.rankFor(AstralPlanets.OVERWORLD_POS.add(5000, 0, 0), r) <= VoidVestige.MIN_RANK + 1, "Near home: Nascent Soul Early (now and then Mid)");
			helper.assertTrue(VestigeSpawner.rankFor(AstralPlanets.OVERWORLD_POS.add(0, -5000, 0), r) <= VoidVestige.MIN_RANK + 1, "Just below home too");
			int far = VestigeSpawner.rankFor(AstralPlanets.OVERWORLD_POS.add(400000, 0, 0), r);
			helper.assertTrue(far >= VoidVestige.MAX_RANK - 3 && far <= VoidVestige.MAX_RANK, "Far out: Heavenly Being (" + far + ")");
			// Space is a ball (2026-11-24): the distance in any direction counts, a stage every 14,000, the strongest among the outermost
			// systems (the farthest stars some 106,000 out).
			int above = VestigeSpawner.rankFor(AstralPlanets.OVERWORLD_POS.add(0, 100_000, 0), r);
			helper.assertTrue(above >= VoidVestige.MAX_RANK - 3, "Far straight above home: Heavenly Being (" + above + ")");
			int mid = VestigeSpawner.rankFor(AstralPlanets.OVERWORLD_POS.add(0, -40_000, 30_000), r); // 50,000 out: three stages up
			helper.assertTrue(mid >= VoidVestige.MIN_RANK && mid <= VoidVestige.MIN_RANK + 4 && VoidVestige.MIN_RANK + 3 < VoidVestige.MAX_RANK,
					"Halfway out, below and across: three stages up at most, now and then four (" + mid + ")");
		}
		helper.assertTrue(VestigeSpawner.REACH_PER_STAGE * (VoidVestige.MAX_RANK - VoidVestige.MIN_RANK) < 106_000,
				"The strongest within the farthest stars' reach");
		helper.succeed();
	}

	/**
	 * Home stays as it was (the "space all around" brief, 2026-11-24): over several worlds, each of Taiyang's planets lies by it exactly where
	 * the old flat layout had it, out of every star's heat. Round 1 of the ball left one out of place in 3 worlds of 701 (the technical
	 * review's worlds 118, 565 and 685: the world seeds 118, 565 and 685 times 7919 and 12,345 more, here); and world 1436's (11,384,029)
	 * is one of the few where a neighbour's star is nudged off home's air (AstralPlanets#ball: the review's round 2).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void homeStaysAsItWas(GameTestHelper helper) {
		Vec3 oldTaiyang = new Vec3(-2600, AstralPlanets.OLD_SPACE_Y + 260, 1500);
		for (long world : new long[] {20261017L, 1, 4, 9, 20, 946_787L, 4_486_580L, 5_436_860L, 11_384_029L}) {
			AstralPlanets planets = AstralPlanets.build(AstralPlanets.astralSeed(world));
			for (AstralPlanets.Planet planet : planets.planets()) {
				if (planet.system() != 0) continue;
				Vec3 now = planet.pos().subtract(AstralPlanets.SPACE_CENTRE), then = planets.oldPlace(planet.index()).subtract(oldTaiyang);
				helper.assertTrue(now.distanceTo(then) < 1.0e-6, "World " + world + ": " + planet.name() + " lies by Taiyang where it did (" + Math.round(now.distanceTo(then)) + " off)");
				for (AstralPlanets.Star star : planets.stars()) {
					helper.assertTrue(planet.pos().distanceTo(star.pos()) - planet.atmosphere() > star.radius() * AstralRealm.STAR_HEAT,
							"World " + world + ": " + planet.name() + " out of " + star.name() + "'s heat");
				}
			}
		}
		helper.succeed();
	}

	/**
	 * The dead sun's crater (the Sun-Shooting Bow's) stays on the world it fell on before space became a ball: the barren or ashen world
	 * that lay nearest the Overworld then (LegendSites#deadStarWorld). The worlds are the old code's own picks (2026-11-24): world 4's is
	 * planet 38, of the fourth system, though in the ball another dead world lies nearer; the test seed's is planet 0.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theDeadSunStaysWhereItFell(GameTestHelper helper) {
		AstralPlanets four = AstralPlanets.build(AstralPlanets.astralSeed(4));
		AstralPlanets.Planet fell = LegendSites.deadStarWorld(four);
		helper.assertTrue(fell != null && fell.index() == 38, "World 4: the crater's on planet 38, as before (" + (fell == null ? "none" : fell.index()) + ")");
		AstralPlanets.Planet nearest = null;
		for (AstralPlanets.Planet p : four.planets()) {
			boolean dead = p.kind() == AstralPlanets.Kind.BARREN || p.kind() == AstralPlanets.Kind.ASHEN;
			if (dead && (nearest == null || p.pos().distanceTo(AstralPlanets.OVERWORLD_POS) < nearest.pos().distanceTo(AstralPlanets.OVERWORLD_POS))) nearest = p;
		}
		helper.assertTrue(nearest != null && nearest != fell, "...though in the ball another dead world lies nearer (" + (nearest == null ? "none" : nearest.index()) + ")");
		AstralPlanets.Planet test = LegendSites.deadStarWorld(AstralPlanets.build(AstralPlanets.astralSeed(20261017L)));
		helper.assertTrue(test != null && test.index() == 0, "The test seed's: planet 0 (" + (test == null ? "none" : test.index()) + ")");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void spaceFliesFasterTheStrongerOneIs(GameTestHelper helper) {
		float last = 0;
		for (Realm realm : new Realm[] {Realm.NASCENT_SOUL, Realm.HEAVENLY_BEING, Realm.FOUR_AXIS}) {
			for (Stage stage : Stage.values()) {
				float speed = AstralRealm.spaceSpeed(realm, stage);
				helper.assertTrue(speed > last, "Faster with every stage (" + realm + " " + stage + ": " + speed + ")");
				last = speed;
			}
		}
		helper.assertTrue(AstralRealm.spaceSpeed(Realm.NASCENT_SOUL, Stage.EARLY) > SwordFlight.QI_FLIGHT_SPEED * 2, "Space's speed is well past Qi Flight's");
		// Since 2026-10-19 (the user's call) no lower realm: no cap holds there, and a Heavenly Being of Grand Perfection may break into
		// Four Axis there, as anywhere not suppressed.
		helper.assertTrue(!ModDimensions.isLowerRealm(ModDimensions.ASTRAL_VOID) && !ModDimensions.isLowerRealm(ModDimensions.ASTRAL_SURFACES),
				"The Astral Realm is no lower realm (no cap holds there)");
		PlayerCultivation c = new PlayerCultivation();
		c.setState(Realm.HEAVENLY_BEING, Stage.GRAND_PERFECTION, PlayerCultivation.required(Realm.HEAVENLY_BEING, Stage.GRAND_PERFECTION));
		c.setLowerRealmBound(true);
		helper.assertTrue(c.isSuppressed() == false && c.isBreakthroughLocked(), "In the lower realms, Four Axis is out of reach");
		c.setLowerRealmBound(false);
		helper.assertTrue(!c.isBreakthroughLocked(), "Anywhere unsuppressed (the Astral Realm, not only the Upper Realm), within reach");
		helper.succeed();
	}

	/**
	 * The new planets' land (Part C, PlanetNoise; its generator asked here directly): vanilla's Overworld router, rebuilt round a
	 * temperate world's own climate, builds from the server's
	 * registries and chooses one of the Overworld's biomes at the ground, sea where the planet's shape is sea and land where it's land;
	 * and the painter takes a zone there from orbit.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aNewPlanetsLandIsTheOverworldsKind(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.kind() == AstralPlanets.Kind.TEMPERATE && p.parent() < 0) {
				temperate = p;
				break;
			}
		}
		helper.assertTrue(temperate != null, "A temperate world");
		PlanetTerrain terrain = PlanetTerrain.of(temperate);
		Set<Holder<Biome>> overworld = new HashSet<>();
		for (Pair<?, Holder<Biome>> entry : PlanetNoise.biomes().values()) overworld.add(entry.getSecond());
		RandomSource r = RandomSource.create(temperate.seed());
		int sea = 0, seaAgrees = 0, land = 0, landAgrees = 0;
		for (int i = 0; i < 64; i++) {
			// Spread over the sphere, short of the poles.
			double z = r.nextDouble() * 1.6 - 0.8, a = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
			double[] at = PlanetTerrain.landUnder(new Vec3(s * Math.cos(a), z, s * Math.sin(a)));
			int bx = temperate.landX() + (int) at[0], bz = temperate.landZ() + (int) at[1];
			Holder<Biome> biome = PlanetNoise.biome(temperate, QuartPos.fromBlock(bx), QuartPos.fromBlock(64), QuartPos.fromBlock(bz));
			helper.assertTrue(overworld.contains(biome), "One of the Overworld's biomes at " + bx + ", " + bz);
			boolean wet = biome.is(BiomeTags.IS_OCEAN);
			PlanetTerrain.Climate shape = terrain.climate(at[0], at[1]);
			if (shape.land() < -0.2) {
				sea++;
				if (wet) seaAgrees++;
			} else if (shape.land() > 0.2) {
				land++;
				if (!wet) landAgrees++;
			}
			helper.assertTrue(PlanetClimate.zoneFromOrbit(terrain, at[0], at[1]) != null, "The painter's zone");
		}
		helper.assertTrue(sea == 0 || seaAgrees >= sea * 0.8, "Sea where its shape is sea (" + seaAgrees + " of " + sea + ")");
		helper.assertTrue(land == 0 || landAgrees >= land * 0.8, "Land where its shape is land (" + landAgrees + " of " + land + ")");
		helper.assertTrue(sea + land > 20, "Enough of both measured (" + sea + " sea, " + land + " land)");
		helper.succeed();
	}

	/**
	 * Old planets stay old (Phase 5, PlanetGenerations; the user's answer), end to end in a world folder of its own (the live list left
	 * alone): the first start finds the planets with land on disk from the lands' region files (each file's table: a chunk kept in one
	 * world's land, none in another's file) and keeps the list in both copies; a later start reads it and never finds it again, though
	 * land of a new world is on disk by then; a copy deleted or broken is read from the other and written again; a region file cut short,
	 * or a list that can be kept in neither copy, keeps nothing, and every planet counts as old meanwhile. A world so found is made the old
	 * way while another of its kind is new; the volcanic, ashen, barren and crystal worlds and the moons never are.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oldPlanetsStayOld(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet kept = null, fresh = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.parent() >= 0 || !PlanetNoise.vanillaKind(p.kind())) continue;
			if (kept == null) {
				kept = p;
			} else if (p.kind() == kept.kind()) {
				fresh = p;
				break;
			}
		}
		helper.assertTrue(kept != null && fresh != null, "Two worlds of one kind");
		List<Path> roots = new ArrayList<>();
		try {
			// World folders of the test's own, in the test server's folder (C:\Dev's game-test run), gone after.
			Path base = Files.createDirectories(Path.of("dth-test-worlds"));
			Path root = Files.createTempDirectory(base, "dth-world");
			roots.add(root);
			Path regions = root.resolve(PlanetGenerations.REGIONS), first = root.resolve("data").resolve(PlanetGenerations.FILE);
			Path second = root.resolve(PlanetGenerations.SECOND).resolve(PlanetGenerations.FILE);
			Files.createDirectories(regions);
			region(regions, kept.landX() + 5_000, kept.landZ() - 3_000, 37);
			region(regions, fresh.landX(), fresh.landZ(), -1);
			Set<Integer> found = PlanetGenerations.load(root, planets);
			helper.assertTrue(found.equals(Set.of(kept.index())), "Only the world with a chunk kept is old (" + found + ")");
			helper.assertTrue(Files.isRegularFile(first) && Files.isRegularFile(second), "The list kept in both copies");
			helper.assertFalse(PlanetNoise.isNew(kept, found), kept.name() + " stays old");
			helper.assertTrue(PlanetNoise.isNew(fresh, found), fresh.name() + ", of the same kind, is new");
			// The new world's land on disk now: a later start reads the list and doesn't find it again.
			region(regions, fresh.landX() + 2_000, fresh.landZ() + 1_000, 5);
			helper.assertTrue(PlanetGenerations.load(root, planets).equals(found), "A later start keeps the list as it was");
			Files.delete(first);
			helper.assertTrue(PlanetGenerations.load(root, planets).equals(found) && Files.isRegularFile(first), "A copy deleted: read from the other, written again");
			Files.write(first, new byte[] {31, -117, 8, 0, 0, 0});
			helper.assertTrue(PlanetGenerations.load(root, planets).equals(found), "A copy cut short: read from the other");
			// A world whose region file is cut short: nothing kept, and every planet old meanwhile (one with no land on disk too: land made
			// new now would read as old at the next start).
			Path broken = Files.createTempDirectory(base, "dth-world");
			roots.add(broken);
			Path brokenRegions = broken.resolve(PlanetGenerations.REGIONS);
			Files.createDirectories(brokenRegions);
			Files.write(brokenRegions.resolve("r." + Math.floorDiv(kept.landX(), 512) + "." + Math.floorDiv(kept.landZ(), 512) + ".mca"), new byte[100]);
			Set<Integer> meanwhile = PlanetGenerations.load(broken, planets);
			helper.assertTrue(meanwhile.contains(kept.index()) && meanwhile.contains(fresh.index()),
					"A file cut short: every planet counts as old meanwhile, " + fresh.name() + " (no land on disk) too");
			for (AstralPlanets.Planet p : planets.planets()) helper.assertFalse(PlanetNoise.isNew(p, meanwhile), "...none new (" + p.name() + ")");
			helper.assertFalse(Files.exists(broken.resolve("data").resolve(PlanetGenerations.FILE)), "...and nothing is kept");
			// A world whose list can be kept in neither copy (each copy's folder a file): the same, every planet old meanwhile (land made
			// new now would read as old at the next start's scan).
			Path unkept = Files.createTempDirectory(base, "dth-world");
			roots.add(unkept);
			Path unkeptRegions = unkept.resolve(PlanetGenerations.REGIONS);
			Files.createDirectories(unkeptRegions);
			region(unkeptRegions, kept.landX() + 5_000, kept.landZ() - 3_000, 37);
			Files.write(unkept.resolve("data"), new byte[0]);
			Files.write(unkept.resolve(PlanetGenerations.SECOND), new byte[0]);
			Set<Integer> unkeptList = PlanetGenerations.load(unkept, planets);
			helper.assertTrue(unkeptList.contains(kept.index()) && unkeptList.contains(fresh.index()),
					"Kept in neither copy: every planet counts as old meanwhile, " + fresh.name() + " (no land on disk) too");
			for (AstralPlanets.Planet p : planets.planets()) helper.assertFalse(PlanetNoise.isNew(p, unkeptList), "...none new (" + p.name() + ")");
		} catch (IOException e) {
			helper.fail("The test's world folders: " + e);
		} finally {
			for (Path root : roots) {
				try (var walk = Files.walk(root)) {
					for (Path f : walk.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(f);
				} catch (IOException ignored) {
					// a temporary folder
				}
			}
		}
		for (AstralPlanets.Planet p : planets.planets()) {
			if (!PlanetNoise.vanillaKind(p.kind())) helper.assertFalse(PlanetNoise.isNew(p, Set.of()), p.kind() + " worlds are never new");
			if (p.parent() >= 0) helper.assertFalse(PlanetNoise.isNew(p, Set.of()), "Moons are never new (" + p.name() + ", " + p.kind() + ")");
		}
		helper.succeed();
	}

	/**
	 * Each kind's new worlds are their kind's (Phase 5, PlanetClimate#lean and #swapAt): over two of each kind's new worlds, the surface
	 * biome (vanilla's table at depth 0, swapped as the kind has it) at 48 by 24 points from 85 S to 85 N, the biomes the kind is known by
	 * make up most of the land; the warm-leant worlds have no desert, an ocean world little land. (The capture harness's kindbiomes
	 * measured the shares over four worlds each; these bounds sit some way under them.)
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void eachNewWorldIsItsKind(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		Map<AstralPlanets.Kind, Set<String>> known = new EnumMap<>(AstralPlanets.Kind.class);
		Map<AstralPlanets.Kind, Double> least = new EnumMap<>(AstralPlanets.Kind.class);
		known.put(AstralPlanets.Kind.JUNGLE, Set.of("jungle", "bamboo_jungle", "sparse_jungle"));
		least.put(AstralPlanets.Kind.JUNGLE, 0.7);
		known.put(AstralPlanets.Kind.MUSHROOM, Set.of("mushroom_fields"));
		least.put(AstralPlanets.Kind.MUSHROOM, 0.9);
		known.put(AstralPlanets.Kind.MESA, Set.of("badlands", "eroded_badlands", "wooded_badlands"));
		least.put(AstralPlanets.Kind.MESA, 0.85);
		known.put(AstralPlanets.Kind.DESERT, Set.of("desert"));
		least.put(AstralPlanets.Kind.DESERT, DESERT_LEAST);
		known.put(AstralPlanets.Kind.FROZEN, Set.of("snowy_plains", "snowy_taiga", "ice_spikes", "snowy_slopes", "grove", "frozen_peaks",
				"jagged_peaks", "snowy_beach", "frozen_river"));
		least.put(AstralPlanets.Kind.FROZEN, 0.8);
		known.put(AstralPlanets.Kind.TAIGA, Set.of("taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga", "snowy_taiga"));
		least.put(AstralPlanets.Kind.TAIGA, 0.5);
		known.put(AstralPlanets.Kind.SWAMP, Set.of("swamp", "mangrove_swamp"));
		least.put(AstralPlanets.Kind.SWAMP, SWAMP_LEAST);
		known.put(AstralPlanets.Kind.BLOSSOM, Set.of("cherry_grove"));
		least.put(AstralPlanets.Kind.BLOSSOM, 0.45);
		known.put(AstralPlanets.Kind.SAVANNA, Set.of("savanna", "savanna_plateau", "windswept_savanna"));
		least.put(AstralPlanets.Kind.SAVANNA, 0.5);
		Set<String> hot = Set.of("desert", "badlands", "eroded_badlands", "wooded_badlands");
		var table = PlanetNoise.biomes();
		for (AstralPlanets.Kind kind : AstralPlanets.Kind.values()) {
			if (!PlanetNoise.vanillaKind(kind)) continue;
			int land = 0, all = 0, ours = 0, hotLand = 0, worlds = 0;
			for (AstralPlanets.Planet p : planets.planets()) {
				if (p.kind() != kind || p.parent() >= 0 || !PlanetNoise.isNew(p) || worlds >= 2) continue;
				worlds++;
				var sampler = PlanetNoise.state(p).sampler();
				for (int i = 0; i < 48; i++) {
					for (int j = 0; j < 24; j++) {
						int x = p.landX() + (int) (((i + 0.5) / 48 * 2 - 1) * AstralPlanets.LAND_RADIUS);
						int z = p.landZ() + (int) (((j + 0.5) / 24 * 2 - 1) * AstralPlanets.LAND_POLE * (85 / 90.0));
						var t = sampler.sample(QuartPos.fromBlock(x), 16, QuartPos.fromBlock(z));
						Holder<Biome> b = PlanetNoise.swapped(p, table.findValue(new net.minecraft.world.level.biome.Climate.TargetPoint(t.temperature(),
								t.humidity(), t.continentalness(), t.erosion(), 0, t.weirdness())), x, z);
						all++;
						if (b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_BEACH)) continue;
						land++;
						String name = b.unwrapKey().map(k -> k.location().getPath()).orElse("?");
						if (known.getOrDefault(kind, Set.of()).contains(name)) ours++;
						if (hot.contains(name)) hotLand++;
					}
				}
			}
			helper.assertTrue(worlds > 0, kind + " has new worlds to measure");
			helper.assertTrue(land > 0, kind + " worlds have land");
			double share = ours / (double) land;
			if (least.containsKey(kind)) {
				helper.assertTrue(share >= least.get(kind), kind + " worlds are " + known.get(kind) + " over " + least.get(kind) + " of their land ("
						+ Math.round(share * 1000) / 10.0 + "%)");
			}
			if (PlanetClimate.lean(kind) == PlanetClimate.Lean.WARM || kind == AstralPlanets.Kind.SWAMP || kind == AstralPlanets.Kind.BLOSSOM) {
				helper.assertTrue(hotLand <= land * 0.01, kind + " worlds have no desert or badlands (" + hotLand + " of " + land + ")");
			}
			if (kind == AstralPlanets.Kind.OCEAN) helper.assertTrue(land <= all * 0.25, "An ocean world is mostly sea (" + land + " of " + all + " land)");
		}
		helper.succeed();
	}

	/** The desert worlds' desert, and the swamp worlds' swamps and mangroves, at least: some way under kindbiomes' measure. */
	private static final double DESERT_LEAST = 0.55, SWAMP_LEAST = 0.5;

	/** A region file over block (x, z) of the lands, chunk {@code entry} of its table kept (none if -1). */
	private static void region(Path dir, int x, int z, int entry) throws IOException {
		byte[] header = new byte[8192];
		if (entry >= 0) {
			header[entry * 4 + 2] = 2;
			header[entry * 4 + 3] = 1;
		}
		Files.write(dir.resolve("r." + Math.floorDiv(x, 512) + "." + Math.floorDiv(z, 512) + ".mca"), header);
	}

	/**
	 * A landing on a new planet's land asked for ahead (SpatialArrivals#prepare, as AstralRealm does nearing a planet) waits no longer
	 * than the hold (AstralRealm#HOLD_TICKS: after it one is landed whether the land is ready or not): ready within the hold's ticks (as
	 * the hold counts), at a fixed place of a new jungle world. Logged ("[DTH-LAND]"): the wall-clock ms, the ticks and the server's worst
	 * tick meanwhile, none of them held: other tests build alongside, and the test server's ticks run to seconds (a quiet server's figures
	 * are the capture harness's landprep). The test world is kept between runs, so after its first run the land is loaded, not made.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void aNewPlanetsLandIsReadyInTime(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets.Planet planet = null;
		for (AstralPlanets.Planet p : planets.planets()) {
			if (p.parent() < 0 && p.kind() == AstralPlanets.Kind.JUNGLE && PlanetNoise.isNew(p)) {
				planet = p;
				break;
			}
		}
		helper.assertTrue(surfaces != null && planet != null, "A new jungle world");
		// 20° north, a sixth of the way east round the land.
		BlockPos column = new BlockPos(planet.landX() + AstralPlanets.LAND_RADIUS / 3, 0, planet.landZ() - AstralPlanets.LAND_POLE * 2 / 9);
		boolean made = surfaces.getChunkSource().getChunkNow(column.getX() >> 4, column.getZ() >> 4) != null;
		SpatialArrivals.prepare(surfaces, column);
		int start = server.getTickCount();
		long began = System.nanoTime();
		long[] worst = {0};
		helper.onEachTick(() -> {
			worst[0] = Math.max(worst[0], server.tickTimes[Math.floorMod(server.getTickCount() - 1, server.tickTimes.length)]);
			if (!SpatialArrivals.ready(surfaces, column)) return;
			int took = server.getTickCount() - start;
			long ms = (System.nanoTime() - began) / 1_000_000;
			DefyingTheHeavens.LOGGER.info("[DTH-LAND] a new planet's land ready in {} ms, {} ticks{}; the worst server tick meanwhile {} ms", ms, took,
					made ? " (it was loaded already)" : "", worst[0] / 1_000_000);
			helper.assertTrue(took <= AstralRealm.HOLD_TICKS, "Ready within the hold (" + took + " ticks of " + AstralRealm.HOLD_TICKS + ")");
			helper.succeed();
		});
	}

	// --- Part D: life on the planets (PlanetLife) ---

	/** The first planet (no moon) of {@code kind} in {@code planets}. */
	private static AstralPlanets.Planet firstOf(AstralPlanets planets, AstralPlanets.Kind kind) {
		for (AstralPlanets.Planet p : planets.planets()) if (p.kind() == kind && p.parent() < 0) return p;
		return null;
	}

	/** The chunk at the middle of {@code planet}'s land, moved {@code dx} blocks east. */
	private static net.minecraft.world.level.ChunkPos middle(AstralPlanets.Planet planet, int dx) {
		return new net.minecraft.world.level.ChunkPos((planet.landX() + dx) >> 4, planet.landZ() >> 4);
	}

	/**
	 * Part D's structures (PlanetSurfaceGenerator#createState, PlanetLife): the planets' lands take the Overworld's structure sets but the
	 * strongholds and the ruined portals, with their own sects and dens and none of the mod's other worlds'; a world of any other biome
	 * source never takes the planets' own (ChunkGeneratorStructureStateMixin), while it keeps the Overworld's sects. Where one may start
	 * (PlanetLife#mayStand): a temperate world's middle takes a village and a sect; a volcanic, ashen or barren world's nothing; a crystal
	 * world's a sect and a clan but no village; never in the void, within PlanetLife#EDGE of a land's edge, or within PlanetLife#REACH chunks
	 * of land made before. The planets' sects stand on the Overworld's sects' biomes and the crystal worlds' land.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void planetsTakeTheOverworldsStructures(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		helper.assertTrue(surfaces != null, "The planets' lands");
		Set<net.minecraft.resources.ResourceLocation> onPlanets = new HashSet<>();
		for (Holder<net.minecraft.world.level.levelgen.structure.StructureSet> set : surfaces.getChunkSource().getGeneratorState().possibleStructureSets()) {
			set.unwrapKey().ifPresent(key -> onPlanets.add(key.location()));
		}
		for (String vanilla : new String[] {"villages", "desert_pyramids", "jungle_temples", "igloos", "swamp_huts", "woodland_mansions", "mineshafts",
				"shipwrecks", "ocean_ruins", "ocean_monuments", "buried_treasures", "trail_ruins", "ancient_cities", "pillager_outposts"}) {
			helper.assertTrue(onPlanets.contains(new net.minecraft.resources.ResourceLocation(vanilla)), "The planets take the Overworld's " + vanilla);
		}
		helper.assertFalse(onPlanets.contains(new net.minecraft.resources.ResourceLocation("strongholds"))
				|| onPlanets.contains(new net.minecraft.resources.ResourceLocation("ruined_portals")), "No strongholds or ruined portals on a planet");
		helper.assertTrue(onPlanets.contains(ModStructures.SECTS_PLANETS.location()) && onPlanets.contains(ModStructures.DEMON_CLANS_PLANETS.location()),
				"The planets' own sects and dens");
		for (net.minecraft.resources.ResourceLocation id : onPlanets) {
			helper.assertTrue(!id.getNamespace().equals(DefyingTheHeavens.MOD_ID) || PlanetLife.OWN.stream().anyMatch(key -> key.location().equals(id)),
					"None of the mod's other worlds' on a planet: " + id);
		}
		// Another world (plains, as the Overworld has them): its own sects, never the planets'.
		var biomes = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
		var sets = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE_SET);
		var plains = new net.minecraft.world.level.biome.FixedBiomeSource(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS));
		Set<net.minecraft.resources.ResourceLocation> elsewhere = new HashSet<>();
		for (Holder<net.minecraft.world.level.levelgen.structure.StructureSet> set : net.minecraft.world.level.chunk.ChunkGeneratorStructureState.createForNormal(
				surfaces.getChunkSource().randomState(), 1L, plains, sets).possibleStructureSets()) {
			set.unwrapKey().ifPresent(key -> elsewhere.add(key.location()));
		}
		helper.assertTrue(elsewhere.contains(DefyingTheHeavens.id("sects")) && elsewhere.contains(new net.minecraft.resources.ResourceLocation("villages")),
				"Plains elsewhere take the Overworld's sects and villages");
		helper.assertFalse(elsewhere.contains(ModStructures.SECTS_PLANETS.location()) || elsewhere.contains(ModStructures.DEMON_CLANS_PLANETS.location()),
				"...and never the planets' own");

		var structures = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
		var village = structures.get(new net.minecraft.resources.ResourceLocation("village_plains"));
		var sect = structures.get(ModStructures.SECT_PLANET);
		var clan = structures.get(ModStructures.DEMON_CLAN_PLANET);
		helper.assertTrue(village != null && sect != null && clan != null, "A village, the planets' sect and den");
		helper.assertTrue(sect.biomes().contains(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS))
				&& sect.biomes().contains(biomes.getOrThrow(ModBiomes.ASTRAL_CRYSTAL)) && !sect.biomes().contains(biomes.getOrThrow(ModBiomes.ASTRAL_VOLCANIC)),
				"The planets' sects on the Overworld's sects' biomes and the crystal worlds', never a volcanic world's");
		helper.assertTrue(clan.biomes().contains(biomes.getOrThrow(ModBiomes.ASTRAL_CRYSTAL)), "...and their dens on the crystal worlds' too");

		AstralPlanets planets = catalog();
		it.unimi.dsi.fastutil.longs.LongSet none = it.unimi.dsi.fastutil.longs.LongSets.EMPTY_SET;
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE), crystal = firstOf(planets, AstralPlanets.Kind.CRYSTAL);
		helper.assertTrue(temperate != null && crystal != null, "A temperate and a crystal world");
		helper.assertTrue(PlanetLife.mayStand(planets, village, middle(temperate, 0), none, Set.of())
				&& PlanetLife.mayStand(planets, sect, middle(temperate, 0), none, Set.of()), "A temperate world's middle takes a village and a sect");
		for (AstralPlanets.Kind wild : new AstralPlanets.Kind[] {AstralPlanets.Kind.VOLCANIC, AstralPlanets.Kind.ASHEN, AstralPlanets.Kind.BARREN}) {
			AstralPlanets.Planet p = firstOf(planets, wild);
			helper.assertTrue(p != null, "A " + wild.getId() + " world");
			helper.assertFalse(PlanetLife.mayStand(planets, village, middle(p, 0), none, Set.of()) || PlanetLife.mayStand(planets, sect, middle(p, 0), none, Set.of()),
					"Nothing on a " + wild.getId() + " world");
		}
		helper.assertTrue(!PlanetLife.mayStand(planets, village, middle(crystal, 0), none, Set.of()) && PlanetLife.mayStand(planets, sect, middle(crystal, 0), none, Set.of())
				&& PlanetLife.mayStand(planets, clan, middle(crystal, 0), none, Set.of()), "A crystal world: sects and clans, no village");
		// The void past the land's east edge; its edge; just inside the margin.
		helper.assertFalse(PlanetLife.mayStand(planets, village, middle(temperate, AstralPlanets.LAND_RADIUS + 1000), none, Set.of()), "Nothing in the void");
		helper.assertFalse(PlanetLife.mayStand(planets, village, middle(temperate, AstralPlanets.LAND_RADIUS - 100), none, Set.of()), "Nothing at a land's edge");
		helper.assertTrue(PlanetLife.mayStand(planets, village, middle(temperate, AstralPlanets.LAND_RADIUS - PlanetLife.EDGE - 48), none, Set.of()),
				"Just inside the margin");
		// Land made before: nothing within REACH chunks of it, as near as the next chunk past.
		net.minecraft.world.level.ChunkPos made = middle(temperate, 0);
		it.unimi.dsi.fastutil.longs.LongSet before = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(new long[] {made.toLong()});
		Set<Integer> on = Set.of(temperate.index());
		helper.assertFalse(PlanetLife.mayStand(planets, village, new net.minecraft.world.level.ChunkPos(made.x + PlanetLife.REACH, made.z), before, on),
				"Nothing within reach of land made before");
		helper.assertTrue(PlanetLife.mayStand(planets, village, new net.minecraft.world.level.ChunkPos(made.x + PlanetLife.REACH + 1, made.z), before, on),
				"...and as before past it");
		helper.succeed();
	}

	/**
	 * Part D's strength by a planet's qi (PlanetLife#lift, the user's answer): none at x1 or less, a stage a quarter above it, eight at x3;
	 * but within the lower realms' (the user, 2026-11-28: "Planet sects should have lower realm cap. So no 4 axis, they never reach middle
	 * realm sect level"): a sect's founding ranks lifted with its master at most Nascent Soul Grand Perfection and the rest below the
	 * master, its floor at most Core Formation Early, a wanderer at most Heavenly Being Grand Perfection; a cultivator on a planet's land
	 * climbs no higher than Heavenly Being Grand Perfection, where one in the Upper Realm climbs on; the planets' lands held as a lower
	 * realm (PlanetLife#lowerRealm, so a sect's member who becomes a Heavenly Being leaves it), not space nor the Upper Realm.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void planetSectsAreAsStrongAsTheirQi(GameTestHelper helper) {
		double[] qi = {0.6, 1.0, 1.24, 1.25, 2.0, 2.4, 3.0};
		int[] lift = {0, 0, 0, 1, 4, 5, 8};
		for (int i = 0; i < qi.length; i++) {
			AstralPlanets.Planet p = new AstralPlanets.Planet(7, 0, -1, AstralPlanets.Kind.TEMPERATE, Vec3.ZERO, 100f, qi[i], 1L, false, "Test");
			helper.assertTrue(PlanetLife.lift(p) == lift[i], "Qi x" + qi[i] + " lifts " + lift[i] + " (" + PlanetLife.lift(p) + ")");
		}
		RandomSource random = RandomSource.create(7);
		for (int n = 0; n < 200; n++) {
			int[] ranks = SectManager.foundingRanks(random, 10 + random.nextInt(11), false);
			int[] up = PlanetLife.liftedRanks(ranks, PlanetLife.MAX_LIFT);
			helper.assertTrue(up[0] <= PlanetLife.masterCap() && up[0] >= ranks[0], "A master lifted, no higher than the lower realms' masters");
			for (int i = 1; i < up.length; i++) helper.assertTrue(up[i] < up[0] && up[i] >= ranks[i], "Its members lifted, below their master");
		}
		int heavenlyBeing = PlayerCultivation.rank(Realm.HEAVENLY_BEING, Stage.EARLY), lowerTop = PlayerCultivation.rank(Realm.HEAVENLY_BEING, Stage.GRAND_PERFECTION);
		helper.assertTrue(PlanetLife.masterCap() == PlayerCultivation.rank(Realm.NASCENT_SOUL, Stage.GRAND_PERFECTION) && PlanetLife.masterCap() < heavenlyBeing,
				"A planet's sect's master at most Nascent Soul Grand Perfection: none a Heavenly Being, who would leave it");
		helper.assertTrue(PlanetLife.wanderCap() == lowerTop && PlanetLife.lifted(lowerTop - 2, PlanetLife.MAX_LIFT, PlanetLife.wanderCap()) == lowerTop,
				"A wanderer lifted to Heavenly Being Grand Perfection at most, never Four Axis");
		helper.assertTrue(PlanetLife.lifted(0, PlanetLife.MAX_LIFT, PlanetLife.floorCap()) == PlayerCultivation.rank(Realm.CORE_FORMATION, Stage.EARLY)
				&& PlanetLife.lifted(0, 2, PlanetLife.floorCap()) == 2 && PlanetLife.lifted(CultivatorNpc.MORTAL, 8, PlanetLife.floorCap()) == CultivatorNpc.MORTAL,
				"The floor lifted to Core Formation Early at most; a mortal stays one");
		helper.assertTrue(PlanetLife.lowerRealm(ModDimensions.ASTRAL_SURFACES) && !PlanetLife.lowerRealm(ModDimensions.ASTRAL_VOID)
				&& !PlanetLife.lowerRealm(ModDimensions.UPPER_REALM), "The planets' lands held as a lower realm; not space, not the Upper Realm");
		// A cultivator on a planet's land climbs no higher than the lower realms' cap; one in the Upper Realm climbs on.
		MinecraftServer server = helper.getLevel().getServer();
		AstralPlanets.Planet temperate = firstOf(catalog(), AstralPlanets.Kind.TEMPERATE);
		CultivatorNpc planetNpc = ModEntities.CULTIVATOR.create(server.getLevel(ModDimensions.ASTRAL_SURFACES));
		planetNpc.setPos(temperate.landX() + 0.5, 120, temperate.landZ() + 0.5);
		planetNpc.setRank(heavenlyBeing);
		planetNpc.advance(1.0e12);
		helper.assertTrue(planetNpc.getRank() == lowerTop, "Held at Heavenly Being Grand Perfection on a planet (" + planetNpc.getRank() + ")");
		CultivatorNpc upperNpc = ModEntities.CULTIVATOR.create(server.getLevel(ModDimensions.UPPER_REALM));
		upperNpc.setPos(0.5, 120, 0.5);
		upperNpc.setRank(heavenlyBeing);
		upperNpc.advance(1.0e12);
		helper.assertTrue(upperNpc.getRank() > lowerTop, "Not held there in the Upper Realm (" + upperNpc.getRank() + ")");
		helper.succeed();
	}

	/**
	 * Part D's settlements (Settlements#clearOfPeople), against worldgen's own answer: on a temperate world, for its first sites round its
	 * land's middle (until some are kept and some cleared, at most 30), a site is kept just when no village and none of the planets' sects
	 * starts (Settlements#startsAt: Structure#findValidGenerationPoint, as /locate asks) at any chunk of the 21 x 21 round it, searched chunk
	 * by chunk.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
	public void settlementsKeepClearOfVillagesAndSects(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		helper.assertTrue(surfaces != null && temperate != null, "The planets' lands and a temperate world");
		var state = surfaces.getChunkSource().getGeneratorState();
		var registry = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE_SET);
		List<net.minecraft.world.level.levelgen.structure.StructureSet> peopled = List.of(
				registry.get(new net.minecraft.resources.ResourceLocation("villages")), registry.get(ModStructures.SECTS_PLANETS));
		int cx0 = Math.floorDiv(temperate.landX(), Settlements.CELL), cz0 = Math.floorDiv(temperate.landZ(), Settlements.CELL);
		int kept = 0, cleared = 0, asked = 0;
		long began = System.nanoTime();
		search:
		for (int cx = cx0 - 12; cx <= cx0 + 12; cx++) {
			for (int cz = cz0 - 12; cz <= cz0 + 12; cz++) {
				if (asked >= 30 || asked >= 8 && kept > 0 && cleared > 0) break search;
				Settlements.Site site = Settlements.site(planets, cx, cz);
				if (site == null) continue;
				asked++;
				boolean clear = Settlements.clearOfPeople(surfaces, site.x(), site.z());
				boolean near = false;
				int sx = site.x() >> 4, sz = site.z() >> 4;
				for (int dx = -Settlements.CLEAR_CHUNKS; dx <= Settlements.CLEAR_CHUNKS && !near; dx++) {
					for (int dz = -Settlements.CLEAR_CHUNKS; dz <= Settlements.CLEAR_CHUNKS && !near; dz++) {
						net.minecraft.world.level.ChunkPos at = new net.minecraft.world.level.ChunkPos(sx + dx, sz + dz);
						for (var set : peopled) if (Settlements.startsAt(surfaces, state, set, at)) near = true;
					}
				}
				helper.assertTrue(clear == !near, "A site's clearance as worldgen has it, chunk by chunk, at " + site.x() + ", " + site.z());
				if (clear) kept++;
				else cleared++;
			}
		}
		DefyingTheHeavens.LOGGER.info("[DTH-SETTLE] temperate world {}: of {} sites, {} kept, {} kept clear of a village or a sect ({} ms)", temperate.name(),
				asked, kept, cleared, (System.nanoTime() - began) / 1_000_000);
		helper.assertTrue(kept > 0 && cleared > 0, "Some sites kept, some kept clear (" + kept + " and " + cleared + ")");
		helper.succeed();
	}

	/**
	 * Part D: no secret realm's Seal stands on a planet (the user's call, 2026-11-21: every realm's world is its own, none the planets' lands);
	 * the land made before is found from the region files' tables (PlanetLife#scan): a chunk a table names, on a planet's land; every chunk
	 * on land of a file cut short; none of a file with nothing in it; and kept once (PlanetLife#find), in world folders of the test's own
	 * (gone after): a fresh world keeps none and is never scanned again (land made afterwards isn't taken for land made before), its list
	 * lost it's scanned again, and a world that can't keep it is unknown (nothing starts on a planet that start).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void noSealOnAPlanetAndTheLandMadeBeforeIsFound(GameTestHelper helper) {
		for (SecretRealm realm : SecretRealm.values()) helper.assertTrue(realm.home() != ModDimensions.ASTRAL_SURFACES, "No Seal on a planet: " + realm);
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		net.minecraft.world.level.ChunkPos chunk = middle(temperate, 0);
		int rx = chunk.x >> 5, rz = chunk.z >> 5;
		byte[] table = new byte[8192];
		int i = (chunk.x & 31) + (chunk.z & 31) * 32;
		table[i * 4 + 2] = 2;
		table[i * 4 + 3] = 1;
		List<Path> made = new ArrayList<>();
		try {
			// Folders of the test's own, in the test server's folder (C:\Dev's game-test run), gone after.
			Path base = Files.createDirectories(Path.of("dth-test-worlds"));
			Path regions = Files.createTempDirectory(base, "dth-planet-life");
			made.add(regions);
			Files.write(regions.resolve("r." + rx + "." + rz + ".mca"), table);
			Files.write(regions.resolve("r." + (rx + 2) + "." + rz + ".mca"), new byte[100]); // cut short
			Files.write(regions.resolve("r." + (rx + 4) + "." + rz + ".mca"), new byte[0]); // nothing in it
			PlanetLife.Scan scan = PlanetLife.scan(regions, planets);
			helper.assertTrue(scan != null && scan.chunks().contains(chunk.toLong()), "The chunk its file's table names");
			int cut = 0, empty = 0;
			for (long c : scan.chunks()) {
				int x = net.minecraft.world.level.ChunkPos.getX(c) >> 5;
				if (x == rx + 2) cut++;
				if (x == rx + 4) empty++;
			}
			helper.assertTrue(cut == 1024 && empty == 0, "Every chunk of a file cut short (" + cut + "), none of an empty one (" + empty + ")");
			helper.assertTrue(scan.chunks().size() == 1 + 1024, "Nothing else (" + scan.chunks().size() + ")");

			// A world made with Part D: none, kept; land made afterwards never read as made before.
			Path root = Files.createTempDirectory(base, "dth-world");
			made.add(root);
			PlanetLife.Found fresh = PlanetLife.find(root, planets);
			Path kept = root.resolve("data").resolve(PlanetLife.FILE);
			helper.assertTrue(!fresh.unknown() && fresh.made().isEmpty() && Files.isRegularFile(kept), "A fresh world: none, kept");
			Path worldRegions = Files.createDirectories(root.resolve(PlanetGenerations.REGIONS));
			Files.write(worldRegions.resolve("r." + rx + "." + rz + ".mca"), table);
			helper.assertTrue(PlanetLife.find(root, planets).made().isEmpty(), "Land made afterwards isn't taken for land made before");
			// Its list lost: found again from the region files (all of them now), kept again.
			Files.delete(kept);
			PlanetLife.Found again = PlanetLife.find(root, planets);
			helper.assertTrue(!again.unknown() && again.made().contains(chunk.toLong()) && again.on().contains(temperate.index()) && Files.isRegularFile(kept),
					"A lost list found again from the region files and kept");
			helper.assertTrue(PlanetLife.find(root, planets).made().equals(again.made()), "...and read back as kept");
			// A world that can't keep it (its data folder a file): unknown, and nothing kept.
			Path unkeepable = Files.createTempDirectory(base, "dth-world");
			made.add(unkeepable);
			Files.write(unkeepable.resolve("data"), new byte[0]);
			helper.assertTrue(PlanetLife.find(unkeepable, planets).unknown(), "A list that can be kept nowhere: unknown");
		} catch (IOException e) {
			throw new RuntimeException(e);
		} finally {
			for (Path folder : made) {
				try (java.util.stream.Stream<Path> walk = Files.walk(folder)) {
					for (Path f : walk.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(f);
				} catch (IOException ignored) {
					// a temporary folder
				}
			}
		}
		helper.succeed();
	}

	/**
	 * Part D: each planet's biomes as its land has them (PlanetLife#biomesOf): a volcanic world's its own, a temperate world's vanilla's,
	 * its caves' too (a new world's); and where a world has none of a structure's biomes, none may stand on it, so a search for one
	 * (/locate's own reach, 100 regions) ends at once. Timed ("[DTH-LOCATE]"); and /astral life's search on a temperate world.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
	public void aSearchForWhatAWorldCantHoldEndsAtOnce(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets planets = catalog();
		var structures = server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
		var biomes = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
		AstralPlanets.Planet volcanic = firstOf(planets, AstralPlanets.Kind.VOLCANIC), temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		helper.assertTrue(PlanetLife.biomesOf(volcanic).contains(biomes.getOrThrow(ModBiomes.ASTRAL_VOLCANIC)), "A volcanic world's own biome");
		Set<Holder<Biome>> mild = PlanetLife.biomesOf(temperate);
		helper.assertTrue(mild.contains(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS))
				&& (mild.contains(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES))
				|| mild.contains(biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.LUSH_CAVES))), "A temperate world's plains, and its caves'");
		// A world and a structure none of whose biomes it has (the planets' sect, a woodland mansion), searched as /locate searches. Each
		// world's biomes sampled here first, timed (the first search on a world pays for it once; round 2's technical review).
		net.minecraft.world.level.levelgen.structure.Structure found = null;
		AstralPlanets.Planet where = null;
		for (AstralPlanets.Kind kind : new AstralPlanets.Kind[] {AstralPlanets.Kind.MUSHROOM, AstralPlanets.Kind.DESERT, AstralPlanets.Kind.MESA}) {
			AstralPlanets.Planet p = firstOf(planets, kind);
			long sampling = System.nanoTime();
			int count = PlanetLife.biomesOf(p).size();
			DefyingTheHeavens.LOGGER.info("[DTH-LOCATE] {} ({}): its {} biomes sampled in {} ms", p.name(), kind.getId(), count, (System.nanoTime() - sampling) / 1_000_000);
			for (var key : List.of(ModStructures.SECT_PLANET, net.minecraft.world.level.levelgen.structure.BuiltinStructures.WOODLAND_MANSION)) {
				var s = structures.get(key);
				boolean any = false;
				for (Holder<Biome> b : PlanetLife.biomesOf(p)) any |= s.biomes().contains(b);
				if (!any && found == null) {
					found = s;
					where = p;
				}
			}
		}
		helper.assertTrue(found != null, "A world without some structure's biomes");
		var holder = structures.wrapAsHolder(found);
		long began = System.nanoTime();
		var answer = surfaces.getChunkSource().getGenerator().findNearestMapStructure(surfaces, net.minecraft.core.HolderSet.direct(holder),
				new BlockPos(where.landX(), 64, where.landZ()), 100, false);
		long ms = (System.nanoTime() - began) / 1_000_000;
		DefyingTheHeavens.LOGGER.info("[DTH-LOCATE] {} searched for on {} ({}), 100 regions: {} in {} ms", structures.getKey(found), where.name(),
				where.kind().getId(), answer == null ? "none" : answer.getFirst(), ms);
		helper.assertTrue(answer == null && ms < 10_000, "None, at once (" + ms + " ms)");
		// /astral life's own search (6 regions) for a sect on a temperate world.
		began = System.nanoTime();
		var sect = surfaces.getChunkSource().getGenerator().findNearestMapStructure(surfaces,
				net.minecraft.core.HolderSet.direct(structures.getHolderOrThrow(ModStructures.SECT_PLANET)), new BlockPos(temperate.landX(), 64, temperate.landZ()), 6, false);
		long sectMs = (System.nanoTime() - began) / 1_000_000;
		DefyingTheHeavens.LOGGER.info("[DTH-LOCATE] a sect searched for on {} (temperate), 6 regions: {} in {} ms", temperate.name(),
				sect == null ? "none" : sect.getFirst(), sectMs);
		helper.assertTrue(sectMs < 10_000, "/astral life's search, within ten seconds (" + sectMs + " ms)");
		helper.succeed();
	}

	/**
	 * Part D: the rest keeps to the worlds people live on, and a sect's errands to its own planet: living wanderers and beasts on the
	 * Overworld and a temperate world's land, never open space, a barren world or the void between lands (NpcSpawner#spawnsLivingAt);
	 * the same world (PlanetLife#sameWorld) one planet's two places, never two planets'.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theRestKeepsToItsWorld(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE), barren = firstOf(planets, AstralPlanets.Kind.BARREN);
		BlockPos mild = new BlockPos(temperate.landX(), 80, temperate.landZ()), bare = new BlockPos(barren.landX(), 80, barren.landZ());
		BlockPos voidPos = new BlockPos(temperate.landX() + AstralPlanets.LAND_RADIUS + 5000, 80, temperate.landZ());
		helper.assertTrue(NpcSpawner.spawnsLivingAt(Level.OVERWORLD, BlockPos.ZERO) && NpcSpawner.spawnsLivingAt(ModDimensions.ASTRAL_SURFACES, mild),
				"Wanderers in the Overworld and on a temperate world");
		helper.assertFalse(NpcSpawner.spawnsLivingAt(ModDimensions.ASTRAL_VOID, mild) || NpcSpawner.spawnsLivingAt(ModDimensions.ASTRAL_SURFACES, bare)
				|| NpcSpawner.spawnsLivingAt(ModDimensions.ASTRAL_SURFACES, voidPos), "None in open space, on a barren world or in the void");
		helper.assertTrue(PlanetLife.sameWorld(ModDimensions.ASTRAL_SURFACES, mild, ModDimensions.ASTRAL_SURFACES, mild.offset(900, 0, -600))
				&& PlanetLife.sameWorld(Level.OVERWORLD, BlockPos.ZERO, Level.OVERWORLD, new BlockPos(5000, 0, 0)), "One planet's two places, the Overworld's");
		helper.assertFalse(PlanetLife.sameWorld(ModDimensions.ASTRAL_SURFACES, mild, ModDimensions.ASTRAL_SURFACES, bare)
				|| PlanetLife.sameWorld(Level.OVERWORLD, mild, ModDimensions.ASTRAL_SURFACES, mild), "Never two planets', nor two dimensions'");
		helper.succeed();
	}

	/**
	 * Part D: the old land shaped round a building (PlanetSurfaceGenerator#shape): a crystal world's column with a spire 50 high beside a
	 * hall's box 3 over its ground is drawn up toward the box's floor, and nothing of the spire is left hanging over it; a column far from
	 * any piece is left as it was.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theOldLandIsShapedRoundABuildingAndNoSpireHangs(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet crystal = firstOf(planets, AstralPlanets.Kind.CRYSTAL);
		PlanetTerrain terrain = PlanetTerrain.of(crystal);
		int x = crystal.landX(), z = crystal.landZ(), g = 70;
		PlanetTerrain.Column spired = new PlanetTerrain.Column(g, g, PlanetTerrain.Fluid.NONE, PlanetTerrain.Zone.CRYSTAL_FIELDS, 0.5, 0, 50, PlanetTerrain.Spire.AMETHYST);
		net.minecraft.world.level.block.state.BlockState[] out = new net.minecraft.world.level.block.state.BlockState[PlanetTerrain.HEIGHT];
		int top = PlanetSurfaceGenerator.stack(terrain, spired, 0, x, z, out);
		helper.assertTrue(top == g + 50, "The spire stands 50 over its ground (" + top + ")");
		var box = new net.minecraft.world.level.levelgen.structure.BoundingBox(x + 2, g + 3, z - 4, x + 12, g + 12, z + 4);
		var beard = new net.minecraft.world.level.levelgen.Beardifier(new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(List.of(
				new net.minecraft.world.level.levelgen.Beardifier.Rigid(box, net.minecraft.world.level.levelgen.structure.TerrainAdjustment.BEARD_THIN, 0))).iterator(),
				new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.level.levelgen.structure.pools.JigsawJunction>().iterator());
		int shaped = PlanetSurfaceGenerator.shape(beard, terrain, spired, x, z, out);
		helper.assertTrue(shaped != PlanetSurfaceGenerator.NOT_SHAPED && shaped > g, "Drawn up toward the hall's floor (" + shaped + ")");
		for (int y = shaped + 1; y <= PlanetTerrain.TOP_Y; y++) {
			var state = out[y - PlanetTerrain.MIN_Y];
			helper.assertTrue(state == null || state.isAir(), "Nothing hangs over the shaped land, at " + y + ": " + state);
		}
		// Far from the box: as it was.
		net.minecraft.world.level.block.state.BlockState[] far = new net.minecraft.world.level.block.state.BlockState[PlanetTerrain.HEIGHT];
		PlanetSurfaceGenerator.stack(terrain, spired, 0, x - 200, z, far);
		net.minecraft.world.level.block.state.BlockState[] before = far.clone();
		helper.assertTrue(PlanetSurfaceGenerator.shape(beard, terrain, spired, x - 200, z, far) == PlanetSurfaceGenerator.NOT_SHAPED
				&& java.util.Arrays.equals(before, far), "A column far from any piece: as it was");
		helper.succeed();
	}

	/**
	 * Part D round 3: no crystal spire stands in a sect's or a den's grounds (PlanetSurfaceGenerator#inGrounds, as fillFromNoise takes each
	 * column of the old land): under a hall's box whose floor is the ground (where the shaping leaves the ground as it was), and in a way's
	 * cell, the spire is gone and nothing stands over the ground; a spire whose foot only touches the grounds is gone whole, its columns
	 * outside them too (none cut at their edge); one clear of every grounds stands.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
	public void noSpireStandsInASectsGrounds(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet crystal = firstOf(planets, AstralPlanets.Kind.CRYSTAL);
		PlanetTerrain terrain = PlanetTerrain.of(crystal);
		int lx = crystal.landX(), lz = crystal.landZ();
		// A spire on the land, its middle column (land coordinates first).
		double[] spire = null;
		for (int i = 0; i < 128 && spire == null; i++) {
			for (int j = 0; j < 128 && spire == null; j++) {
				int dx = i * 4, dz = j * 4;
				if (terrain.column(dx, dz, false).spire() <= 0) continue;
				double[] s = terrain.spireAt(dx, dz);
				if (s != null && terrain.column(Math.floor(s[0]), Math.floor(s[1]), false).spire() > 10) spire = s;
			}
		}
		helper.assertTrue(spire != null, "A spire on the crystal world's land");
		int sx = (int) Math.floor(spire[0]) + lx, sz = (int) Math.floor(spire[1]) + lz;
		double r = spire[2];
		PlanetTerrain.Column middle = terrain.column(sx - lx, sz - lz, false), side = terrain.column(sx + 1 - lx, sz - lz, false);
		int g = middle.ground();
		var grounds = List.of(new net.minecraft.world.level.levelgen.structure.BoundingBox(sx - 60, -64, sz - 60, sx + 60, -63, sz + 60));
		// Under a hall whose floor is its ground: no spire, and with the hall's shaping (its floor at the ground: the ground as it was)
		// nothing over the ground.
		PlanetTerrain.Column bare = PlanetSurfaceGenerator.inGrounds(terrain, middle, grounds, sx, sz, lx, lz);
		helper.assertTrue(middle.spire() > 10 && bare.spire() == 0, "The spire gone from the hall's column (" + middle.spire() + " -> " + bare.spire() + ")");
		net.minecraft.world.level.block.state.BlockState[] out = new net.minecraft.world.level.block.state.BlockState[PlanetTerrain.HEIGHT];
		int top = PlanetSurfaceGenerator.stack(terrain, bare, 0, sx, sz, out);
		var hall = new net.minecraft.world.level.levelgen.structure.BoundingBox(sx - 4, g, sz - 4, sx + 4, g + 12, sz + 4);
		var beard = new net.minecraft.world.level.levelgen.Beardifier(new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(List.of(
				new net.minecraft.world.level.levelgen.Beardifier.Rigid(hall, net.minecraft.world.level.levelgen.structure.TerrainAdjustment.BEARD_THIN, 0))).iterator(),
				new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.level.levelgen.structure.pools.JigsawJunction>().iterator());
		int shaped = PlanetSurfaceGenerator.shape(beard, terrain, bare, sx, sz, out);
		int ground = shaped == PlanetSurfaceGenerator.NOT_SHAPED ? top : shaped;
		helper.assertTrue(ground <= g + 1, "The hall's column ends at its ground (" + ground + ", ground " + g + ")");
		for (int y = ground + 1; y <= PlanetTerrain.TOP_Y; y++) {
			var state = out[y - PlanetTerrain.MIN_Y];
			helper.assertTrue(state == null || state.isAir(), "Nothing stands over the hall's ground, at " + y + ": " + state);
		}
		// A way's cell of the grounds (beside the hall): no spire.
		helper.assertTrue(PlanetSurfaceGenerator.inGrounds(terrain, side, grounds, sx + 1, sz, lx, lz).spire() == 0, "None in a way's cell");
		// Grounds that only touch the spire's foot (their east edge a block into it, on its west): gone whole, its east side too.
		int west = (int) Math.floor(spire[0] + lx - r) + 1;
		var touching = List.of(new net.minecraft.world.level.levelgen.structure.BoundingBox(west - 120, -64, sz - 60, west, -63, sz + 60));
		helper.assertTrue(side.spire() > 0 && PlanetSurfaceGenerator.inGrounds(terrain, side, touching, sx + 1, sz, lx, lz).spire() == 0,
				"A spire touching the grounds gone whole, none cut at their edge");
		// Its farthest column from those grounds (up to twice its radius out, maybe in a chunk they don't cross): that chunk still has the
		// grounds in its list (PlanetSurfaceGenerator#groundsNear keeps those within SPIRE_REACH, from its own and its neighbours' starts),
		// and makes the column without it (round 3's technical review: such a chunk had none, and the rest of the spire stood, cut flat).
		int farX = (int) Math.floor(spire[0] + lx + r - 0.01);
		PlanetTerrain.Column farColumn = terrain.column(farX - lx, sz - lz, false);
		helper.assertTrue(PlanetSurfaceGenerator.reaches(touching.get(0), new net.minecraft.world.level.ChunkPos(farX >> 4, sz >> 4)), "The far column's chunk has the grounds");
		helper.assertTrue(farColumn.spire() <= 0 || PlanetSurfaceGenerator.inGrounds(terrain, farColumn, touching, farX, sz, lx, lz).spire() == 0,
				"The spire's far column made without it");
		// A chunk 13 blocks past grounds it doesn't cross has them; one 29 past doesn't.
		var plot = new net.minecraft.world.level.levelgen.structure.BoundingBox(0, -64, 0, 99, -63, 99);
		helper.assertTrue(PlanetSurfaceGenerator.reaches(plot, new net.minecraft.world.level.ChunkPos(7, 3))
				&& !PlanetSurfaceGenerator.reaches(plot, new net.minecraft.world.level.ChunkPos(8, 3)),
				"Grounds reach the chunks within SPIRE_REACH of them, no farther");
		// Grounds far off: the spire stands.
		var far = List.of(new net.minecraft.world.level.levelgen.structure.BoundingBox(sx + 300, -64, sz - 60, sx + 420, -63, sz + 60));
		helper.assertTrue(PlanetSurfaceGenerator.inGrounds(terrain, middle, far, sx, sz, lx, lz).spire() == middle.spire(), "A spire clear of any grounds stands");
		helper.succeed();
	}

	/**
	 * Part D round 3: the land banked up under a building raised over low land, as the planets shape it (SectBeard#bank): a plaza's box
	 * 8 over a shore, as round 2's den had it. With vanilla's shaping alone (its beard, a block higher as SectBeard has it) the column under
	 * the box's edge keeps a hollow between the ground drawn up under the paving and the shore (Part D's visual review, round 2); banked, it
	 * is solid from the shore to the paving, and a slope of 45° runs out from the box's side; no bank comes into a lower building's room or
	 * within 3 of its walls over its floor, and none over the paving.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aBuildingOverALowShoreStandsOnABank(GameTestHelper helper) {
		int shore = 63, paving = 71;
		var plaza = new net.minecraft.world.level.levelgen.structure.BoundingBox(0, paving, 0, 20, paving + 7, 20);
		var mound = new net.minecraft.world.level.levelgen.structure.BoundingBox(24, 62, 0, 34, 70, 10); // an elder's mound on the shore
		List<net.minecraft.world.level.levelgen.structure.BoundingBox> boxes = List.of(plaza, mound);
		var beard = new net.minecraft.world.level.levelgen.Beardifier(new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(List.of(
				new net.minecraft.world.level.levelgen.Beardifier.Rigid(plaza, net.minecraft.world.level.levelgen.structure.TerrainAdjustment.BEARD_THIN, 1),
				new net.minecraft.world.level.levelgen.Beardifier.Rigid(mound, net.minecraft.world.level.levelgen.structure.TerrainAdjustment.BEARD_THIN, 1))).iterator(),
				new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.level.levelgen.structure.pools.JigsawJunction>().iterator());
		// The land flat at the shore, its density falling 0.05 a block over it (vanilla's near the ground: PlanetSurfaceGenerator#FALL).
		int edge = 20, z = 14;
		int hollow = 0, gaps = 0;
		for (int y = shore + 1; y <= paving; y++) {
			double land = (shore + 0.5 - y) * 0.05 + beard.compute(new net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext(edge, y, z));
			if (land <= 0) hollow++;
			if (land + SectBeard.bank(boxes, edge, y, z) <= 0) gaps++;
		}
		helper.assertTrue(hollow >= 2, "Vanilla's shaping alone leaves a hollow under the box's edge (" + hollow + " blocks)");
		helper.assertTrue(gaps == 0, "Banked, solid from the shore to the paving (" + gaps + " blocks of air)");
		helper.assertTrue(SectBeard.bank(boxes, edge + 3, paving - 4, z) > 0, "In the slope: 3 out, 5 under the paving");
		helper.assertTrue(SectBeard.bank(boxes, edge + 6, paving - 2, z) == 0, "Past the slope: 6 out, 3 under");
		helper.assertTrue(SectBeard.bank(List.of(plaza), 25, 66, 5) > 0 && SectBeard.bank(boxes, 25, 66, 5) == 0, "None in the mound's room");
		helper.assertTrue(SectBeard.bank(List.of(plaza), 22, 65, 5) > 0 && SectBeard.bank(boxes, 22, 65, 5) == 0, "None round the mound's walls");
		helper.assertTrue(SectBeard.bank(boxes, 10, paving + 2, 10) == 0, "None over the paving");
		helper.succeed();
	}

	/**
	 * 2026-11-28 (the user: "Overworld sects should get the same ground banking fix"): the Overworld's land is banked under its sects' and
	 * dens' buildings as the new planets' is (SectBeard#banked); another realm's (the Upper Realm's) is shaped as before.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theOverworldsSectsStandOnBanksToo(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		helper.assertTrue(SectBeard.banked(server.overworld().getChunkSource().getGenerator()), "The Overworld's land banked under its sects' buildings");
		ServerLevel upper = server.getLevel(ModDimensions.UPPER_REALM);
		helper.assertTrue(upper != null && !SectBeard.banked(upper.getChunkSource().getGenerator()), "Not the Upper Realm's");
		helper.assertTrue(SectBeard.banked(PlanetNoise.generator()), "The new planets' still");
		helper.assertFalse(SectBeard.banked(null), "None for no generator");
		helper.succeed();
	}

	/**
	 * 2026-11-28 (the user's word: the planets turn, PlanetDay): a planet's hour is where one stands on its land: its own start at its
	 * middle, a tick later every 40 blocks east, a whole day round its equator, the Overworld's its own. Turned to the hour in space, a
	 * planet has noon on the land under its star and midnight on the far side, its axes square and its pole square to its star; one coming
	 * down under its star lands at noon (AstralRealm#landingColumn) and rises from there toward it; its painted face reckons the hour as its
	 * land does (PlanetDay#dayStart); its sky has the star overhead at noon on the equator, setting in the west, and lower toward the poles.
	 * Rising from the Overworld comes out over its lit side by day and its night side by night.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPlanetsHourIsWhereOneStands(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		long world = 123_456L, start = PlanetDay.start(temperate);
		helper.assertTrue(PlanetDay.dayTime(world, temperate, temperate.landX()) == world + start, "Its own start at its land's middle");
		helper.assertTrue(PlanetDay.dayTime(world, temperate, temperate.landX() + 4000) == world + start + 100, "100 ticks later 4,000 blocks east");
		helper.assertTrue(PlanetDay.dayTime(world, temperate, temperate.landX() - AstralPlanets.LAND_RADIUS) >= world, "Never behind the world's day");
		helper.assertTrue(PlanetDay.dayTime(world, temperate, temperate.landX() + AstralPlanets.LAND_RADIUS)
				- PlanetDay.dayTime(world, temperate, temperate.landX() - AstralPlanets.LAND_RADIUS) == PlanetDay.DAY, "A whole day round its equator");
		helper.assertTrue(PlanetDay.dayTime(world, planets.overworld(), 5000) == world, "The Overworld keeps its own day");
		Set<Long> starts = new HashSet<>();
		for (int i = 0; i < 40; i++) starts.add(PlanetDay.start(planets.planets().get(i)));
		helper.assertTrue(starts.size() > 30, "No two planets' noons alike (" + starts.size() + " starts among 40)");

		for (AstralPlanets.Planet p : List.of(temperate, firstOf(planets, AstralPlanets.Kind.CRYSTAL), planets.planets().get(7))) {
			Vec3 sun = PlanetDay.sun(planets, p);
			for (long t : new long[] {0, 6_000, 13_337, 987_654_321L}) {
				PlanetDay.Frame frame = PlanetDay.frame(planets, p, t);
				helper.assertTrue(Math.abs(frame.pole().dot(sun)) < 1e-9 && Math.abs(frame.x().dot(frame.pole())) < 1e-9
						&& frame.x().cross(frame.pole()).distanceTo(frame.z()) < 1e-9, p.name() + ": its axes square, its pole square to its star");
				double[] under = PlanetTerrain.landUnder(frame.toLand(sun));
				long noon = Math.floorMod(PlanetDay.dayTime(t, p, p.landX() + under[0]), PlanetDay.DAY);
				helper.assertTrue(Math.abs(noon - 6000) <= 2 && Math.abs(under[1]) < 1, p.name() + ": noon on its equator under its star at " + t + " (" + noon + ")");
				double[] far = PlanetTerrain.landUnder(frame.toLand(sun.scale(-1)));
				long midnight = Math.floorMod(PlanetDay.dayTime(t, p, p.landX() + far[0]), PlanetDay.DAY);
				helper.assertTrue(Math.abs(midnight - 18000) <= 2, p.name() + ": midnight on the far side (" + midnight + ")");
				// The painted face's hour, as its land's.
				double begun = PlanetDay.dayStart(p, t);
				for (double lon : new double[] {-3, -1, 0, 0.5, 2.9}) {
					double dx = lon / Math.PI * AstralPlanets.LAND_RADIUS;
					double want = Math.floorMod(PlanetDay.dayTime(t, p, p.landX() + dx) - 6000, PlanetDay.DAY) / (double) PlanetDay.DAY;
					double got = begun + lon / (2 * Math.PI);
					got -= Math.floor(got);
					double off = Math.abs(got - want);
					helper.assertTrue(Math.min(off, 1 - off) < 2.0 / PlanetDay.DAY, p.name() + ": its face reckons the hour as its land at longitude " + lon);
				}
				if (p == temperate) {
					BlockPos column = AstralRealm.landingColumn(p, p.pos().add(sun.scale(p.atmosphere())), t);
					long landed = Math.floorMod(PlanetDay.dayTime(t, p, column.getX() + 0.5), PlanetDay.DAY);
					helper.assertTrue(Math.abs(landed - 6000) <= 3, "Coming down under its star: noon (" + landed + ")");
					Vec3 out = frame.toSpace(PlanetTerrain.directionOver(column.getX() + 0.5 - p.landX(), column.getZ() + 0.5 - p.landZ()));
					helper.assertTrue(out.dot(sun) > 0.999, "Rising from there: toward its star (" + out.dot(sun) + ")");
				}
			}
		}

		Vec3 sun = PlanetDay.sun(planets, temperate);
		helper.assertTrue(PlanetDay.sky(planets, temperate, 0, 0)[0].dot(sun) > 0.9999, "Overhead at noon on the equator");
		Vec3[] dusk = PlanetDay.sky(planets, temperate, 0, Math.PI / 2 - 0.01);
		helper.assertTrue(sun.dot(dusk[1]) < -0.99 && Math.abs(sun.dot(dusk[0])) < 0.02, "Setting in the west at dusk");
		Vec3[] northern = PlanetDay.sky(planets, temperate, -AstralPlanets.LAND_POLE / 2.0, 0);
		helper.assertTrue(Math.abs(northern[0].dot(sun) - Math.cos(Math.PI / 4)) < 0.01 && northern[2].dot(sun) < 0,
				"Halfway to the north pole: 45 degrees up at noon, in the south");

		Vec3 home = PlanetDay.sun(planets, planets.overworld());
		helper.assertTrue(AstralRealm.overworldWay(planets, 0, 0, 6000).dot(home) > 0.5, "Rising from the Overworld at noon: over its lit side");
		helper.assertTrue(AstralRealm.overworldWay(planets, 0, 0, 18000).dot(home) < -0.5, "At midnight: over its night side");
		helper.succeed();
	}

	/**
	 * 2026-11-28 (PlanetDay, LevelDayMixin): on a planet's land the level's day time, day and night and darkness are those of the place
	 * asked from (an entity ticking there: PlanetDay#enter), the light by the block (PlanetDay#skyDarkenAt): an entity where it is noon has
	 * noon and the day, one on the far side the night; asked from nowhere on it, the world's own day. The Overworld's day is its own
	 * wherever it's asked from.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPlanetsLandKeepsTheHourWhereItsAsked(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		helper.assertTrue(surfaces != null && AstralPlanets.get() == planets, "The planets' lands, the catalog in use");
		long own = surfaces.getLevelData().getDayTime();
		// Where its land has noon now, and midnight (half its girth on).
		long k = Math.floorMod(6000 - own - PlanetDay.start(temperate), PlanetDay.DAY);
		double dxNoon = k * PlanetDay.BLOCKS_PER_TICK + PlanetDay.BLOCKS_PER_TICK / 2;
		if (dxNoon >= AstralPlanets.LAND_RADIUS) dxNoon -= 2 * AstralPlanets.LAND_RADIUS;
		double dxNight = dxNoon >= 0 ? dxNoon - AstralPlanets.LAND_RADIUS : dxNoon + AstralPlanets.LAND_RADIUS;
		double noonX = temperate.landX() + dxNoon, nightX = temperate.landX() + dxNight, z = temperate.landZ() + 0.5;
		BlockPos noonPos = BlockPos.containing(noonX, 100, z), nightPos = BlockPos.containing(nightX, 100, z);
		long there = Math.floorMod(PlanetDay.dayTimeAt(surfaces, noonPos), PlanetDay.DAY);
		helper.assertTrue(Math.abs(there - 6000) <= 1, "Noon there (" + there + ")");
		helper.assertTrue(PlanetDay.skyDarkenAt(surfaces, nightPos) == 11 && PlanetDay.skyDarkenAt(surfaces, noonPos) < 11, "The light by the block: dark at midnight's place, lit at noon's");

		PlanetDay.enter(noonX, z);
		long timeAtNoon = surfaces.getDayTime();
		boolean dayAtNoon = surfaces.isDay();
		int darkAtNoon = surfaces.getSkyDarken();
		long overworldTime = server.overworld().getDayTime();
		PlanetDay.leave();
		PlanetDay.enter(nightX, z);
		boolean dayAtNight = surfaces.isDay();
		int darkAtNight = surfaces.getSkyDarken();
		PlanetDay.leave();
		helper.assertTrue(Math.abs(Math.floorMod(timeAtNoon, PlanetDay.DAY) - 6000) <= 1, "One ticking where it's noon asks noon");
		helper.assertTrue(dayAtNoon || surfaces.isThundering(), "...and has the day (unless a thunderstorm darkens it, as vanilla's)");
		helper.assertTrue(darkAtNight == 11 && !dayAtNight && darkAtNoon < darkAtNight, "One on the far side has the night (" + darkAtNoon + ", " + darkAtNight + ")");
		helper.assertTrue(surfaces.getDayTime() == own, "Asked from nowhere on its land: the world's own day");
		helper.assertTrue(overworldTime == server.overworld().getLevelData().getDayTime(), "The Overworld's day its own whoever asks");
		helper.succeed();
	}

	/**
	 * DN round 1's technical review: a sect on a planet's land keeps the hour at its core, as NpcLife#tick reckons its day (its bell, its
	 * sleep, its lectures; NpcLife#phaseAt): where its land has midnight it's night for the sect, where it has noon day, whatever the
	 * Overworld's hour; the Overworld's sects keep the Overworld's.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aPlanetSectKeepsItsOwnHour(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets planets = catalog();
		AstralPlanets.Planet temperate = firstOf(planets, AstralPlanets.Kind.TEMPERATE);
		helper.assertTrue(surfaces != null && AstralPlanets.get() == planets, "The planets' lands, the catalog in use");
		long own = surfaces.getLevelData().getDayTime();
		// Where its land has midnight now, and noon (half its girth on).
		long k = Math.floorMod(18000 - own - PlanetDay.start(temperate), PlanetDay.DAY);
		double dxMidnight = k * PlanetDay.BLOCKS_PER_TICK + PlanetDay.BLOCKS_PER_TICK / 2;
		if (dxMidnight >= AstralPlanets.LAND_RADIUS) dxMidnight -= 2 * AstralPlanets.LAND_RADIUS;
		double dxNoon = dxMidnight >= 0 ? dxMidnight - AstralPlanets.LAND_RADIUS : dxMidnight + AstralPlanets.LAND_RADIUS;
		BlockPos midnight = BlockPos.containing(temperate.landX() + dxMidnight, 80, temperate.landZ() + 0.5);
		BlockPos noon = BlockPos.containing(temperate.landX() + dxNoon, 80, temperate.landZ() + 0.5);
		helper.assertTrue(NpcLife.phaseAt(surfaces, midnight) == NpcLife.Phase.NIGHT, "A sect where its land has midnight: night");
		helper.assertTrue(NpcLife.phaseAt(surfaces, noon) == NpcLife.Phase.DAY, "A sect where its land has noon: day");
		helper.assertTrue(NpcLife.phaseAt(server.overworld(), midnight) == NpcLife.Phase.of(NpcLife.timeOfDay(server.overworld())),
				"An Overworld sect keeps the Overworld's hour");
		helper.assertTrue(surfaces.getDayTime() == own, "Nothing left held after asking");
		helper.succeed();
	}

	/**
	 * 2026-11-28 (PlanetSleep, the user's word: "sleeping should skip the night by on a planet"): sleeping on a planet's land skips that
	 * planet's own night. Its one player deep asleep where its land has midnight: its day goes on to the next sunrise there (the next whole
	 * day, as vanilla's sleep sets a level's) and its sleeper wakes; another planet's sleeper, too few of its players asleep (one of two,
	 * every one needed), sleeps on, its day unmoved; the Overworld's clock unmoved. One not yet deep asleep (a bed's first hundred ticks)
	 * skips nothing; with the days not going by its sleepers only wake. The nights slept away are kept with the world.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void sleepingOnAPlanetSkipsItsOwnNight(GameTestHelper helper) throws ReflectiveOperationException {
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel surfaces = server.getLevel(ModDimensions.ASTRAL_SURFACES);
		AstralPlanets planets = catalog();
		helper.assertTrue(surfaces != null && AstralPlanets.get() == planets, "The planets' lands, the catalog in use");
		// Two worlds whose hour no other test asks.
		AstralPlanets.Planet a = firstOf(planets, AstralPlanets.Kind.DESERT), b = firstOf(planets, AstralPlanets.Kind.FROZEN);
		helper.assertTrue(a != null && b != null && a != b && a.index() != 7 && b.index() != 7, "Two worlds");
		long aheadA = PlanetDay.sleptAhead(a), aheadB = PlanetDay.sleptAhead(b);
		java.lang.reflect.Field counter = net.minecraft.world.entity.player.Player.class.getDeclaredField("sleepCounter");
		counter.setAccessible(true);
		try {
			long world = surfaces.getLevelData().getDayTime();
			BlockPos bedA = midnightOn(a, world), bedB = midnightOn(b, world);
			// Players made in the test's own level (no land made for them), standing on the worlds' lands.
			ServerPlayer sleeperA = sleeper(helper.getLevel(), bedA, "planet-sleeper-a"), sleeperB = sleeper(helper.getLevel(), bedB, "planet-sleeper-b");
			ServerPlayer wakerB = FakePlayer.get(helper.getLevel(), new GameProfile(java.util.UUID.randomUUID(), "planet-waker-b"));
			wakerB.moveTo(bedB.getX() + 8.5, bedB.getY(), bedB.getZ() + 0.5);
			List<ServerPlayer> players = List.of(sleeperA, sleeperB, wakerB);
			helper.assertTrue(Math.abs(Math.floorMod(PlanetDay.dayTime(world, a, bedA.getX() + 0.5), PlanetDay.DAY) - 18000) <= 1, "Midnight where it lies");

			PlanetSleep.reckon(surfaces, players, 100, true);
			helper.assertTrue(PlanetDay.sleptAhead(a) == aheadA && sleeperA.isSleeping(), "Not yet deep asleep: its night goes on");

			counter.setInt(sleeperA, 100);
			counter.setInt(sleeperB, 100);
			long before = PlanetDay.dayTime(world, a, bedA.getX() + 0.5), beforeB = PlanetDay.dayTime(world, b, bedB.getX() + 0.5);
			long overworld = server.overworld().getDayTime();
			PlanetSleep.reckon(surfaces, players, 100, true);
			long after = PlanetDay.dayTime(world, a, bedA.getX() + 0.5);
			helper.assertTrue(Math.floorMod(after, PlanetDay.DAY) == 0 && after > before && after - before <= PlanetDay.DAY,
					"Its night skipped: the next sunrise where its sleeper lies (" + Math.floorMod(before, PlanetDay.DAY) + " -> " + Math.floorMod(after, PlanetDay.DAY) + ")");
			helper.assertTrue(!sleeperA.isSleeping(), "...and its sleeper woken");
			helper.assertTrue(PlanetDay.dayTime(world, b, bedB.getX() + 0.5) == beforeB && sleeperB.isSleeping(),
					"Another world, one of its two players asleep and both needed: its night goes on, its sleeper asleep");
			helper.assertTrue(server.overworld().getDayTime() == overworld && surfaces.getLevelData().getDayTime() == world, "The Overworld's clock unmoved");
			helper.assertTrue(PlanetSleep.needed(2, 50) == 1 && PlanetSleep.needed(0, 100) == 1 && PlanetSleep.needed(3, 100) == 3
					&& PlanetSleep.needed(3, 101) == 4, "Vanilla's count of sleepers needed");

			// Half its players needed, the other world's one sleeper is enough; with the days not going by it only wakes.
			PlanetSleep.reckon(surfaces, players, 50, false);
			helper.assertTrue(!sleeperB.isSleeping() && PlanetDay.sleptAhead(b) == aheadB, "With the days not going by its sleepers only wake");

			PlanetSleep.Data kept = PlanetSleep.Data.load(PlanetSleep.Data.get(server).save(new net.minecraft.nbt.CompoundTag()));
			helper.assertTrue(PlanetDay.sleptAhead(a) > aheadA && kept.ahead.get(a.seed()) == PlanetDay.sleptAhead(a), "The nights slept away kept with the world");

			// Only a night is slept away (DNF round 1's technical review): deep asleep where it's day but for a thunderstorm (which a planet's
			// sleep doesn't clear), its sleeper only wakes, or one would sleep day after day away. (The test world's weather is clear: the rain's
			// earlier dusk, round 2's, isn't in play here.)
			boolean clear = surfaces.getRainLevel(1.0F) <= 0;
			helper.assertTrue(!clear || PlanetDay.nightBesidesThunder(surfaces, 18000) && PlanetDay.nightBesidesThunder(surfaces, 13000)
					&& !PlanetDay.nightBesidesThunder(surfaces, 6000) && !PlanetDay.nightBesidesThunder(surfaces, 0)
					&& !PlanetDay.nightBesidesThunder(surfaces, 12000), "Night in clear weather: midnight and an hour after dusk, not noon, sunrise or dusk");
			long aheadNow = PlanetDay.sleptAhead(a);
			ServerPlayer noonA = sleeper(helper.getLevel(), placeAt(a, world, 6000), "planet-sleeper-noon");
			counter.setInt(noonA, 100);
			PlanetSleep.reckon(surfaces, List.of(noonA), 100, true);
			helper.assertTrue(!noonA.isSleeping() && PlanetDay.sleptAhead(a) == aheadNow, "Deep asleep where it's day by the clock: woken, no day slept away");
		} finally {
			PlanetSleep.set(server, a, aheadA);
			PlanetSleep.set(server, b, aheadB);
		}
		helper.assertTrue(PlanetDay.sleptAhead(a) == aheadA && PlanetDay.sleptAhead(b) == aheadB, "The worlds' days put back");
		helper.succeed();
	}

	/** A place on {@code planet}'s equator where its land has midnight at world day time {@code world}. */
	private static BlockPos midnightOn(AstralPlanets.Planet planet, long world) {
		return placeAt(planet, world, 18000);
	}

	/** A place on {@code planet}'s equator where its land's day time is {@code hour} (of a day's) at world day time {@code world}. */
	private static BlockPos placeAt(AstralPlanets.Planet planet, long world, long hour) {
		long k = Math.floorMod(hour - world - PlanetDay.start(planet), PlanetDay.DAY);
		double dx = k * PlanetDay.BLOCKS_PER_TICK + PlanetDay.BLOCKS_PER_TICK / 2;
		if (dx >= AstralPlanets.LAND_RADIUS) dx -= 2 * AstralPlanets.LAND_RADIUS;
		return BlockPos.containing(planet.landX() + dx, 90, planet.landZ() + 0.5);
	}

	/** A player (made in {@code level}, not put in any) lying asleep in a bed at {@code bed}, not yet deep asleep. */
	private static ServerPlayer sleeper(ServerLevel level, BlockPos bed, String name) {
		ServerPlayer p = FakePlayer.get(level, new GameProfile(java.util.UUID.randomUUID(), name));
		p.moveTo(bed.getX() + 0.5, bed.getY() + 0.5625, bed.getZ() + 0.5);
		p.setSleepingPos(bed);
		p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
		return p;
	}

	// --- Part F, stage 5: people ---

	/**
	 * Part D's people on the corpses with a sun: the corpse realms' structures include the planets' own sects and clans and vanilla's
	 * villages; one may start well in from a sunlit corpse's edge, never near its edge and never on one adrift.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseRealmsTakePeopleOnlyWhereTheyMayStand(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		ServerLevel realms = helper.getLevel().getServer().getLevel(ModDimensions.CORPSE_REALMS);
		helper.assertTrue(realms != null, "The corpse realms' lands are loaded");
		net.minecraft.core.Registry<net.minecraft.world.level.levelgen.structure.Structure> structures =
				realms.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
		var state = realms.getChunkSource().getGeneratorState();
		helper.assertTrue(!state.getPlacementsForStructure(structures.getHolderOrThrow(ModStructures.SECT_PLANET)).isEmpty()
				&& !state.getPlacementsForStructure(structures.getHolderOrThrow(ModStructures.DEMON_CLAN_PLANET)).isEmpty(), "The planets' sects and clans may stand there");
		int sunlit = 0, adrift = 0;
		for (AstralPlanets.Corpse c : planets.corpses()) {
			if (!CorpseLand.hasLand(c.index())) continue;
			int[] heart = CorpseLand.heart(c);
			// Its depth where mayStand asks it: at the heart's chunk's middle (2026-12-01: with five times the corpse realms, a narrow land's
			// heart lay within a few blocks of STRUCTURE_IN, its chunk's middle on the other side of it).
			net.minecraft.world.level.ChunkPos heartChunk = new net.minecraft.world.level.ChunkPos(new BlockPos(heart[0], 0, heart[1]));
			boolean deep = CorpseLand.depth(c, heartChunk.getMiddleBlockX(), heartChunk.getMiddleBlockZ()) >= CorpseLand.STRUCTURE_IN;
			helper.assertTrue(CorpseLand.mayStand(heartChunk) == (deep && !c.adrift()),
					c.name() + (c.adrift() ? ", adrift: nothing stands" : ": at its heart, " + (deep ? "a structure may stand" : "too narrow for one")));
			double z = heart[1];
			while (CorpseLand.depth(c, heart[0], z) > 40) z += 8;
			helper.assertFalse(CorpseLand.mayStand(new net.minecraft.world.level.ChunkPos(new BlockPos(heart[0], 0, net.minecraft.util.Mth.floor(z)))), "...none by its edge");
			if (c.adrift()) adrift++;
			else if (deep) sunlit++;
		}
		helper.assertTrue(sunlit >= 10 && adrift > 0, "Room for people on " + sunlit + " sunlit corpses, none on the " + adrift + " adrift");
		helper.succeed();
	}

	// --- Part F, stage 4: unrest ---

	/**
	 * The rot kills only a plainly wild tree (CorpseUnrest#wildTree; round 5's technical review, B1: it felled any column of logs with a wild
	 * leaf over it, a player's post or wall under a tree's overhang): an oak's trunk on grass or coarse dirt, its crown's leaf on it or
	 * against its top log, is one; a post of the same logs with a wild leaf two blocks over it, a wall's post with a plank beside it, a post
	 * standing on planks, logs lying on their side, and (round 6's technical review, S17) a post of stripped logs, a post with a torch on it,
	 * and a post on tuff or gravel are not.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theRotKillsOnlyWildTrees(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		net.minecraft.world.level.block.state.BlockState log = net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState();
		net.minecraft.world.level.block.state.BlockState leaf = net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState();
		net.minecraft.world.level.block.state.BlockState grass = net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState();
		java.util.function.BiFunction<Integer, Integer, int[]> post = (x, z) -> {
			BlockPos ground = helper.absolutePos(new BlockPos(x, 1, z));
			level.setBlock(ground, grass, 2);
			for (int y = 1; y <= 3; y++) level.setBlock(ground.above(y), log, 2);
			return new int[] {ground.getX(), ground.getY() + 3, ground.getZ()};
		};
		// A wild tree: its crown's leaf on its top.
		int[] tree = post.apply(1, 1);
		level.setBlock(new BlockPos(tree[0], tree[1] + 1, tree[2]), leaf, 2);
		helper.assertTrue(CorpseUnrest.wildTree(level, tree[0], tree[1], tree[2]), "A wild oak's trunk, its crown on it, the rot may kill");
		// A post under a tree's overhang: the leaf two blocks over it, not on it.
		int[] overhung = post.apply(4, 1);
		level.setBlock(new BlockPos(overhung[0], overhung[1] + 2, overhung[2]), leaf, 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, overhung[0], overhung[1], overhung[2]), "A post under a tree's leaves is never felled");
		// A wall's post: a wild leaf on it, a plank beside it.
		int[] wall = post.apply(1, 4);
		level.setBlock(new BlockPos(wall[0], wall[1] + 1, wall[2]), leaf, 2);
		level.setBlock(new BlockPos(wall[0] + 1, wall[1] - 1, wall[2]), net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, wall[0], wall[1], wall[2]), "A wall's post, a plank beside it, is never felled");
		// A post standing on planks: no soil under it.
		int[] floored = post.apply(4, 4);
		level.setBlock(new BlockPos(floored[0], floored[1] + 1, floored[2]), leaf, 2);
		level.setBlock(new BlockPos(floored[0], floored[1] - 3, floored[2]), net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, floored[0], floored[1], floored[2]), "A post on a floor of planks is never felled");
		// Logs lying on their side (a beam, a log roof): not a trunk.
		BlockPos beam = helper.absolutePos(new BlockPos(6, 3, 6));
		level.setBlock(beam, log.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X), 2);
		level.setBlock(beam.above(), leaf, 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, beam.getX(), beam.getY(), beam.getZ()), "A beam lying on its side is never felled");
		// A torch post: its top against a wild crown (block for block a tree, till something's set on it).
		int[] lit = post.apply(6, 1);
		level.setBlock(new BlockPos(lit[0] + 1, lit[1], lit[2]), leaf, 2);
		helper.assertTrue(CorpseUnrest.wildTree(level, lit[0], lit[1], lit[2]), "A trunk, its crown's leaf against its top log, the rot may kill");
		level.setBlock(new BlockPos(lit[0], lit[1] + 1, lit[2]), net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState(), 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, lit[0], lit[1], lit[2]), "A post with a torch on it is never felled");
		// Stripped logs (a post someone dressed): no tree grows them.
		BlockPos dressed = helper.absolutePos(new BlockPos(1, 1, 6));
		level.setBlock(dressed, grass, 2);
		for (int y = 1; y <= 3; y++) level.setBlock(dressed.above(y), net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 2);
		level.setBlock(dressed.above(4), leaf, 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, dressed.getX(), dressed.getY() + 3, dressed.getZ()), "A post of stripped logs is never felled");
		// The ground under it: soil trees grow on (coarse dirt too), never tuff or gravel (a path, a floor).
		int[] grounded = post.apply(4, 6);
		BlockPos foot = new BlockPos(grounded[0], grounded[1] - 3, grounded[2]);
		level.setBlock(new BlockPos(grounded[0], grounded[1] + 1, grounded[2]), leaf, 2);
		level.setBlock(foot, net.minecraft.world.level.block.Blocks.TUFF.defaultBlockState(), 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, grounded[0], grounded[1], grounded[2]), "A post on tuff is never felled");
		level.setBlock(foot, net.minecraft.world.level.block.Blocks.GRAVEL.defaultBlockState(), 2);
		helper.assertTrue(!CorpseUnrest.wildTree(level, grounded[0], grounded[1], grounded[2]), "A post on gravel is never felled");
		level.setBlock(foot, net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState(), 2);
		helper.assertTrue(CorpseUnrest.wildTree(level, grounded[0], grounded[1], grounded[2]), "A trunk on coarse dirt, its crown on it, the rot may kill");
		helper.succeed();
	}

	/**
	 * A corpse realm's unrest: from its catalog's, held to 0..100, kept through a save (its risen Vestige's too); its rot reaching farther the
	 * more restless it is, over natural grass and soil only (never stone, planks or a path); its Vestiges' kinds and the risen one's might
	 * (Entering Nirvana's, past the Vestiges' own cap) kept through a save.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseUnrestIsKeptAndTheRotTakesOnlyNaturalGround(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		AstralPlanets.Corpse c = planets.corpse(0);
		helper.assertTrue(c != null, "A corpse realm");
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		int before = CorpseUnrest.of(server, c);
		try {
			helper.assertTrue(before >= 0 && before <= CorpseUnrest.MAX, "Its unrest within bounds (" + before + ")");
			CorpseUnrest.set(server, c, 250);
			helper.assertTrue(CorpseUnrest.of(server, c) == CorpseUnrest.MAX, "Held to 100");
			CorpseUnrest.set(server, c, -5);
			helper.assertTrue(CorpseUnrest.of(server, c) == 0, "...and to 0");
			CorpseUnrest.set(server, c, 63);
			java.util.UUID risen = java.util.UUID.randomUUID();
			data.risen.put(c.index(), risen);
			long top = new BlockPos(1, 70, -3).asLong();
			data.rotted(c.index()).add(top);
			CorpseUnrest.Data loaded = CorpseUnrest.Data.load(data.save(new net.minecraft.nbt.CompoundTag()));
			helper.assertTrue((int) loaded.unrest(c) == 63 && risen.equals(loaded.risen.get(c.index())) && loaded.rotted(c.index()).contains(top),
					"Kept through a save, the rot's own changes too");
			data.rotted(c.index()).remove(top);
			CorpseUnrest.set(server, c, 40);
			helper.assertTrue(!data.risen.containsKey(c.index()), "Set below risen, its risen record goes");
		} finally {
			CorpseUnrest.set(server, c, before);
		}
		helper.assertTrue(CorpseUnrest.rotThreshold(0) == CorpseLand.ROT_FROM && CorpseUnrest.rotThreshold(25) == CorpseLand.ROT_FROM
				&& CorpseUnrest.rotThreshold(60) < CorpseLand.ROT_FROM && CorpseUnrest.rotThreshold(100) < CorpseUnrest.rotThreshold(60), "The rot reaches farther as it stirs");
		helper.assertTrue(CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState())
				&& CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState())
				&& !CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState())
				&& !CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState())
				&& !CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.DIRT_PATH.defaultBlockState())
				&& !CorpseUnrest.natural(net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState()), "The rot takes grass and soil, never what's built");
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		helper.assertTrue(realms != null, "The corpse realms' lands are loaded");
		VoidVestige outbreak = ModEntities.VOID_VESTIGE.create(realms), risen = ModEntities.VOID_VESTIGE.create(realms);
		helper.assertTrue(outbreak != null && risen != null, "Vestiges");
		outbreak.outbreakOf(c, VoidVestige.MIN_RANK + 2);
		risen.risenOf(c);
		helper.assertTrue(outbreak.kind() == VoidVestige.OUTBREAK && outbreak.corpse() == c.index() && outbreak.mightRank() == VoidVestige.MIN_RANK + 2,
				"An outbreak's Vestige, its realm's");
		helper.assertTrue(risen.kind() == VoidVestige.RISEN && risen.mightRank() == VoidVestige.RISEN_MIGHT && risen.getRank() == VoidVestige.MAX_RANK,
				"The risen one, Entering Nirvana's might at a Heavenly Being's size");
		VoidVestige again = ModEntities.VOID_VESTIGE.create(realms);
		net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
		risen.addAdditionalSaveData(saved);
		again.readAdditionalSaveData(saved);
		helper.assertTrue(again.kind() == VoidVestige.RISEN && again.corpse() == c.index() && again.mightRank() == VoidVestige.RISEN_MIGHT, "...kept through a save");
		helper.succeed();
	}

	// --- Part F, stages 2 and 3: the corpse realms' lands and shields ---

	/** The corpses' gates open at each dawn (the world's day time 0) for three minutes, the next one's wait counted from any hour. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseGatesOpenAtEachDawnForThreeMinutes(GameTestHelper helper) {
		helper.assertTrue(CorpseRealms.gateOpen(0) && CorpseRealms.gateOpen(3599) && !CorpseRealms.gateOpen(3600) && !CorpseRealms.gateOpen(23_999)
				&& CorpseRealms.gateOpen(24_000L * 5 + 10) && !CorpseRealms.gateOpen(-1), "Open from each dawn for 3,600 ticks, shut the rest of the day");
		helper.assertTrue(CorpseRealms.untilGate(1000) == 0 && CorpseRealms.untilGate(22_800) == CorpseRealms.GATE_WARNING
				&& CorpseRealms.untilGate(3600) == 20_400, "...and the wait till the next");
		helper.succeed();
	}

	/**
	 * Each corpse's land is its body's top face, in its own square: its heart well in, its square's corner past its edge, a landing from
	 * over the body on its land, its gate over its land under the lid, its essence hollows well in from its edge.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseLandsAreTheirBodiesTopFaces(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		int lands = 0, hollows = 0, fingers = 0;
		for (AstralPlanets.Corpse c : planets.corpses()) {
			if (!CorpseLand.hasLand(c.index())) continue;
			lands++;
			int[] heart = CorpseLand.heart(c);
			helper.assertTrue(CorpseLand.at(heart[0], heart[1]) == c, c.name() + "'s heart is in its own square");
			helper.assertTrue(CorpseLand.depth(c, heart[0], heart[1]) > 100, c.name() + "'s heart lies well in (" + CorpseLand.depth(c, heart[0], heart[1]) + ")");
			double corner = CorpseLand.CELL * 0.49;
			helper.assertTrue(CorpseLand.depth(c, CorpseLand.landX(c.index()) + corner, CorpseLand.landZ(c.index()) + corner) < 0, c.name() + "'s square's corner is past its edge");
			for (double day : new double[] {0, 6000, 12_000, 18_000}) {
				double[] down = CorpseLand.landing(c, c.pos().add(AstralPlanets.corpseFace(c, day).scale(c.shield())), day);
				helper.assertTrue(CorpseLand.depth(c, down[0], down[1]) >= 47.9, "Down through " + c.name() + "'s shield at " + day + ", over its land");
				Vec3 out = CorpseLand.outOver(c, down[0], down[1], day, CorpseRealms.LEAVE_MARGIN);
				helper.assertTrue(planets.corpseShieldAt(out, 0) == null && out.distanceTo(c.pos()) < c.shield() + CorpseRealms.LEAVE_MARGIN + 1,
						"Up out of it, just past its shield");
			}
			// Its shield a spheroid round its body (Corpse#shieldAcross): all of the body inside it, each part whole (a capsule's ends and an
			// ellipsoid as balls their size; round 4: a horn's root reached past the shield's end, and its radius grew to hold what it never
			// could), and met from afar just where it lies.
			Vec3 face = AstralPlanets.corpseFace(c, 0), across = c.axis().cross(face);
			for (CorpseShape.Part p : CorpseShape.of(c).body()) {
				List<float[]> balls = new ArrayList<>();
				if (p instanceof CorpseShape.Capsule k) {
					balls.add(new float[] {k.ax(), k.ay(), k.az(), k.ra()});
					balls.add(new float[] {k.bx(), k.by(), k.bz(), k.rb()});
				} else if (p instanceof CorpseShape.Ellipsoid e) {
					balls.add(new float[] {e.cx(), e.cy(), e.cz(), Math.max(e.rx(), Math.max(e.ry(), e.rz()))});
				}
				for (float[] ball : balls) {
					Vec3 middle = c.pos().add(c.axis().scale(ball[0] * c.length())).add(face.scale(ball[1] * c.length())).add(across.scale(ball[2] * c.length()));
					// Its 26 farthest points each way and between (round 4's technical review, N24: off its line both up and across, a ball
					// reaches farthest on a diagonal).
					for (int i = -1; i <= 1; i++) {
						for (int j = -1; j <= 1; j++) {
							for (int k = -1; k <= 1; k++) {
								if (i == 0 && j == 0 && k == 0) continue;
								Vec3 way = c.axis().scale(i).add(face.scale(j)).add(across.scale(k)).normalize();
								helper.assertTrue(c.inShield(middle.add(way.scale(ball[3] * c.length())), c.length() * 1e-4),
										c.name() + " (" + c.kind().getId() + ")'s body inside its shield, whole");
							}
						}
					}
				}
			}
			for (Vec3 way : new Vec3[] {face, across, c.axis(), face.add(c.axis()).normalize()}) {
				AstralPlanets.CorpseCrossing met = planets.corpseShieldAlong(c.pos().add(way.scale(c.shield() + 500)), c.pos());
				helper.assertTrue(met != null && met.corpse() == c && Math.abs(met.at().distanceTo(c.pos()) - c.shieldTowards(way)) < 1,
						c.name() + "'s shield met where it lies (" + (met == null ? "missed" : met.at().distanceTo(c.pos()) + " for " + c.shieldTowards(way)) + ")");
			}
			int[] gate = CorpseLand.gate(c);
			helper.assertTrue(CorpseLand.depth(c, gate[0], gate[2]) > 100 && gate[1] < CorpseLand.LID_Y && gate[1] > 200, c.name() + "'s gate over its land, under the lid");
			for (CorpseLand.Hollow h : CorpseLand.hollows(c)) {
				hollows++;
				helper.assertTrue(CorpseLand.depth(c, h.x(), h.z()) >= CorpseLand.HOLLOW_IN, c.name() + "'s essence hollow well in from its edge");
			}
			if (c.kind() == AstralPlanets.CorpseKind.FINGER) {
				// Its ring lake round the first joint (CorpseShape): water on the ring's line each side of the joint, dry land at its middle.
				fingers++;
				int x = (int) Math.round(CorpseLand.landX(c.index()) - 0.33 * c.landLength());
				int ring = (int) Math.round(0.028 * c.landLength());
				for (int side : new int[] {-1, 1}) {
					double cont = CorpseLand.shape(c, x, CorpseLand.landZ(c.index()) + side * ring).continents();
					helper.assertTrue(cont < -0.19, c.name() + "'s ring lake on its first joint (" + c.landLength() + " long: " + cont + ")");
				}
				helper.assertTrue(CorpseLand.shape(c, x, CorpseLand.landZ(c.index())).continents() > -0.11, c.name() + "'s ring holds land in its middle");
			}
		}
		helper.assertTrue(lands >= 20 && hollows >= lands / 2, "Every corpse a land (" + lands + "), and essence hollows on them (" + hollows + ")");
		helper.assertTrue(fingers > 0, "A finger among them (" + fingers + ")");
		helper.succeed();
	}

	/**
	 * Every corpse's land is one piece, its gate on it, whatever its bays do. First its land as its bays bite it, walked over a grid (240 by
	 * 240 over its square's middle, its land's length and a fifth again across) from its heart: every cell of land but a sliver reached, its
	 * gate's too (round 2's technical review: a hand's land was four islands, a spine's two, the gate on one the heart's couldn't reach:
	 * below Four Axis no way out but death). Then the proof that no bay could cut it (#landNoBayCanCut; round 3's technical review: a bay cut
	 * a short thigh bone's smaller knob off, and the walk above, on its seeds, never met one that did). The test catalog's corpses, and two of
	 * every kind at the shortest and the longest land, of either seed's parity (the gate's end: CorpseLand#gate).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseLandsAreOnePieceTheirGatesOnIt(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		int n = 240;
		List<AstralPlanets.Corpse> all = new ArrayList<>(planets.corpses());
		for (AstralPlanets.CorpseKind kind : AstralPlanets.CorpseKind.values()) {
			for (int landLength : new int[] {6_000, 40_000}) {
				for (int variant = 0; variant < 2; variant++) {
					for (int parity = 0; parity < 2; parity++) {
						// Each its own seed (the bodies, hearts and gates are kept by seed), the last bit the gate's end.
						long seed = 0x5EED_0000L + kind.ordinal() * 64L + (landLength > 6_000 ? 16 : 0) + variant * 4L + parity;
						all.add(new AstralPlanets.Corpse(0, 0, kind, Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(0, 1, 0), 3_000f, landLength,
								"Test " + kind.getId(), "decay", 0.5f, 0.5f, 0.5f, "Test", 20, seed));
					}
				}
			}
		}
		int[] ends = new int[2];
		for (AstralPlanets.Corpse c : all) {
			if (!CorpseLand.hasLand(c.index())) continue;
			ends[(int) (c.seed() & 1)]++;
			String proof = landNoBayCanCut(c);
			helper.assertTrue(proof == null, c.name() + " (" + c.kind().getId() + ", " + c.landLength() + " long, seed " + Long.toHexString(c.seed())
					+ "): " + proof);
			double step = c.landLength() * 1.2 / n;
			double x0 = CorpseLand.landX(c.index()) - c.landLength() * 0.6, z0 = CorpseLand.landZ(c.index()) - c.landLength() * 0.6;
			boolean[] land = new boolean[n * n];
			int count = 0;
			for (int j = 0; j < n; j++) {
				for (int i = 0; i < n; i++) {
					if (CorpseLand.depth(c, x0 + (i + 0.5) * step, z0 + (j + 0.5) * step) >= 0) {
						land[j * n + i] = true;
						count++;
					}
				}
			}
			int[] heart = CorpseLand.heart(c), gate = CorpseLand.gate(c);
			int start = (int) Math.floor((heart[1] - z0) / step) * n + (int) Math.floor((heart[0] - x0) / step);
			helper.assertTrue(land[start], c.name() + "'s heart on its land");
			boolean[] seen = new boolean[n * n];
			java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
			seen[start] = true;
			queue.add(start);
			int reached = 0;
			while (!queue.isEmpty()) {
				int at = queue.poll();
				reached++;
				int i = at % n, j = at / n;
				int[][] next = {{i + 1, j}, {i - 1, j}, {i, j + 1}, {i, j - 1}};
				for (int[] q : next) {
					if (q[0] < 0 || q[0] >= n || q[1] < 0 || q[1] >= n) continue;
					int k = q[1] * n + q[0];
					if (land[k] && !seen[k]) {
						seen[k] = true;
						queue.add(k);
					}
				}
			}
			int gateCell = (int) Math.floor((gate[2] - z0) / step) * n + (int) Math.floor((gate[0] - x0) / step);
			helper.assertTrue(seen[gateCell], c.name() + " (" + c.kind().getId() + ", " + c.landLength() + " long): its gate reached from its heart");
			helper.assertTrue(reached >= count * 0.98, c.name() + " (" + c.kind().getId() + ", " + c.landLength() + " long) one piece: " + reached
					+ " of " + count + " cells of its land reached from its heart");
		}
		helper.assertTrue(ends[0] >= 14 && ends[1] >= 14, "Gates at both ends walked to (" + ends[0] + " even seeds, " + ends[1] + " odd)");
		helper.succeed();
	}

	/**
	 * How much faster than a block a block a body's depth (CorpseLand#rawDepth: the deepest of its parts' shadows) may change: its balls' and
	 * ellipsoids' shadows and its membranes' no faster, a tapering capsule's a few hundredths more by its taper; the margin over that taken.
	 */
	private static final double RAW_SLOPE = 1.25;

	/**
	 * The proof that no bay can cut corpse {@code c}'s land, its heart from its gate or from any of it deeper than a cell or two: null if so,
	 * else what fails. A bay bites the land's line back so the bitten depth is over 0 wherever the body's depth is over EDGE_BITE x BITE_FADE /
	 * (EDGE_BITE + BITE_FADE) (24 blocks: CorpseLand#depth), whatever the bay noise does. Over a grid of cells the land's length / 500 across,
	 * a cell whose middle's body's depth is over that and its half-diagonal's change (RAW_SLOPE) is such land through and through; such cells
	 * walked eight ways from the heart's (two touching at a corner share that corner, such land too), every one of them deeper by two cells'
	 * change more is reached (just over the line, a tapering part's tip may come out as a crumb or two the grid can't join), and from the gate
	 * toward the heart, every half block over the line plus a half block's change, one of them is met. The shortest land is the hardest case
	 * (a body's necks grow with its length, a bay's bite doesn't); land shallower than the cells' margin is left to the walk of the bitten
	 * land above (round 4's technical review, N20: checked at a block outside the project, every kind one piece at 6,000 to 40,000).
	 */
	private static String landNoBayCanCut(AstralPlanets.Corpse c) {
		int n = 600;
		double step = c.landLength() * 1.2 / n;
		double x0 = CorpseLand.landX(c.index()) - c.landLength() * 0.6, z0 = CorpseLand.landZ(c.index()) - c.landLength() * 0.6;
		double safe = CorpseLand.EDGE_BITE * CorpseLand.BITE_FADE / (CorpseLand.EDGE_BITE + CorpseLand.BITE_FADE);
		double sure = safe + RAW_SLOPE * step * Math.sqrt(0.5), deep = sure + 2 * RAW_SLOPE * step;
		float[] raw = new float[n * n];
		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) raw[j * n + i] = (float) CorpseLand.rawDepth(c, x0 + (i + 0.5) * step, z0 + (j + 0.5) * step);
		}
		int[] heart = CorpseLand.heart(c), gate = CorpseLand.gate(c);
		int start = (int) Math.floor((heart[1] - z0) / step) * n + (int) Math.floor((heart[0] - x0) / step);
		if (raw[start] <= sure) return "its heart's cell is not sure land (" + raw[start] + " deep)";
		boolean[] seen = new boolean[n * n];
		int[] queue = new int[n * n];
		int head = 0, tail = 0;
		seen[start] = true;
		queue[tail++] = start;
		while (head < tail) {
			int at = queue[head++], i = at % n, j = at / n;
			for (int dj = -1; dj <= 1; dj++) {
				for (int di = -1; di <= 1; di++) {
					int ii = i + di, jj = j + dj;
					if ((di == 0 && dj == 0) || ii < 0 || jj < 0 || ii >= n || jj >= n) continue;
					int k = jj * n + ii;
					if (!seen[k] && raw[k] > sure) {
						seen[k] = true;
						queue[tail++] = k;
					}
				}
			}
		}
		int missed = 0;
		double far = 0;
		for (int k = 0; k < n * n; k++) {
			if (raw[k] < deep || seen[k]) continue;
			missed++;
			far = Math.max(far, raw[k]);
		}
		if (missed > 0) return missed + " cells of its land, up to " + Math.round(far) + " deep, a bay could cut off from its heart";
		double gx = gate[0] + 0.5, gz = gate[2] + 0.5, dx = heart[0] - gx, dz = heart[1] - gz, length = Math.sqrt(dx * dx + dz * dz);
		for (double t = 0; t <= length; t += 0.5) {
			double px = gx + dx * t / length, pz = gz + dz * t / length;
			int i = (int) Math.floor((px - x0) / step), j = (int) Math.floor((pz - z0) / step);
			if (i >= 0 && j >= 0 && i < n && j < n && seen[j * n + i]) return null;
			if (CorpseLand.rawDepth(c, px, pz) <= safe + RAW_SLOPE * 0.5) {
				return "its gate (" + gate[0] + ", " + gate[2] + ") a bay could cut off from its heart, at (" + Math.round(px) + ", " + Math.round(pz) + ")";
			}
		}
		return "its gate never met its heart's land";
	}

	/**
	 * The shield's rules on a player: below Four Axis the lid presses one back under it, from Four Axis on one rises through it into space
	 * over the fragment; the wall sets everyone back inside; an open gate lets anyone out up through its ring.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void corpseLidHoldsBelowFourAxisTheWallHoldsAllTheGateLetsOut(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		ServerLevel realms = helper.getLevel().getServer().getLevel(ModDimensions.CORPSE_REALMS);
		helper.assertTrue(realms != null, "The corpse realms' lands are loaded");
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) if (CorpseLand.hasLand(k.index()) && !k.adrift()) {
			c = k;
			break;
		}
		helper.assertTrue(c != null, "A corpse realm with a sun");
		int[] heart = CorpseLand.heart(c);
		ServerPlayer weak = FakePlayer.get(realms, new GameProfile(java.util.UUID.randomUUID(), "corpse-lid-weak"));
		ServerPlayer strong = FakePlayer.get(realms, new GameProfile(java.util.UUID.randomUUID(), "corpse-lid-strong"));
		try {
			CultivationManager.get(strong).setState(Realm.FOUR_AXIS, Stage.EARLY, PlayerCultivation.required(Realm.FOUR_AXIS, Stage.EARLY));
			// Both held to the lower realms' cap, as anyone arriving in a corpse realm is (RealmSuppressionHandler: round 1's technical review
			// found the lid going by the capped rank, which a fake player never held to the cap couldn't show).
			for (ServerPlayer p : List.of(weak, strong)) RealmSuppressionHandler.applyRealm(CultivationManager.get(p), ModDimensions.CORPSE_REALMS);
			helper.assertTrue(CultivationManager.get(strong).isLowerRealmBound(), "Inside, the lower realms' cap holds");
			weak.moveTo(heart[0] + 0.5, CorpseLand.LID_Y + 1, heart[1] + 0.5);
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(weak.level() == realms && weak.getY() < CorpseLand.LID_Y, "Below Four Axis, pressed back under the lid (" + weak.getY() + ")");
			strong.moveTo(heart[0] + 0.5, CorpseLand.LID_Y + 1, heart[1] + 0.5);
			CorpseRealms.tickPlayer(strong, realms, false, 1);
			helper.assertTrue(strong.level().dimension() == ModDimensions.ASTRAL_VOID && planets.corpseShieldAt(strong.position(), 0) == null
					&& strong.position().distanceTo(c.pos()) < c.shield() + CorpseRealms.LEAVE_MARGIN + 2, "Four Axis rises out into space, just past its shield");
			// Past the edge: out from the heart along z till well outside.
			double z = heart[1];
			while (CorpseLand.depth(c, heart[0], z) > -20) z += 8;
			weak.moveTo(heart[0] + 0.5, 120, z);
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(CorpseLand.depth(c, weak.getX(), weak.getZ()) >= -CorpseLand.WALL, "The wall sets one back inside");
			// Off the cliffs into a bay bitten into them (round 3's own check: its floor of bone far down, the fall not caught): caught before
			// its floor and set back on the land, the fall forgotten; one standing on a bay's floor, let be. The bay: where a way out from the
			// heart first leaves the land, the body's own edge still farther on.
			double[] bay = null;
			for (int k = 0; k < 64 && bay == null; k++) {
				double a = Math.PI * 2 * k / 64;
				for (double step = 0; step < 20_000; step += 4) {
					if (CorpseLand.depth(c, heart[0] + Math.cos(a) * step, heart[1] + Math.sin(a) * step) >= -0.5) continue;
					for (double back = Math.max(0, step - 4); back <= step; back += 0.5) {
						double x = heart[0] + Math.cos(a) * back, bz = heart[1] + Math.sin(a) * back;
						if (CorpseLand.depth(c, x, bz) < -0.5) {
							if (CorpseLand.rawDepth(c, x, bz) > 2) bay = new double[] {x, bz};
							break;
						}
					}
					break;
				}
			}
			helper.assertTrue(bay != null, "A bay bitten into " + c.name() + "'s cliffs");
			weak.moveTo(bay[0], PlanetTerrain.MIN_Y + 24, bay[1]);
			weak.fallDistance = 0;
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(weak.getY() < PlanetTerrain.MIN_Y + 30, "Not falling, one low in a bay is let be (" + weak.position() + ")");
			weak.fallDistance = 90;
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(weak.getY() > PlanetTerrain.SEA_LEVEL - 40 && CorpseLand.depth(c, weak.getX(), weak.getZ()) > 0 && weak.fallDistance == 0,
					"Fallen into a bay, caught and set back on the land (" + weak.position() + ")");
			int[] gate = CorpseLand.gate(c);
			weak.moveTo(gate[0] + 0.5, gate[1] + 1, gate[2] + 0.5);
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(weak.level() == realms, "The gate shut, one stays");
			CorpseRealms.tickPlayer(weak, realms, true, 1);
			helper.assertTrue(weak.level().dimension() == ModDimensions.ASTRAL_VOID, "Open, it lets one out below Four Axis too");
		} finally {
			for (ServerPlayer p : List.of(weak, strong)) {
				if (p.level() instanceof ServerLevel level && level.players().contains(p)) level.removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
				AstralRealm.forget(p.getUUID());
			}
		}
		helper.succeed();
	}

	/**
	 * A corpse's land made (one chunk at its heart, every step of it): ground under its sky, and under the ordinary stone its body (bone,
	 * calcite, the darker band, the decayed core, the qi veins); a chunk wholly past its edge, nothing at all.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
	public void corpseLandIsMadeWithItsBodyUnderIt(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		ServerLevel realms = helper.getLevel().getServer().getLevel(ModDimensions.CORPSE_REALMS);
		helper.assertTrue(realms != null, "The corpse realms' lands are loaded");
		AstralPlanets.Corpse c = null;
		for (AstralPlanets.Corpse k : planets.corpses()) if (CorpseLand.hasLand(k.index())) {
			c = k;
			break;
		}
		helper.assertTrue(c != null, "A corpse realm");
		int[] heart = CorpseLand.heart(c);
		net.minecraft.world.level.chunk.LevelChunk chunk = realms.getChunk(heart[0] >> 4, heart[1] >> 4);
		int body = 0, rock = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				for (int y = -30; y <= -12; y++) {
					net.minecraft.world.level.block.state.BlockState s = chunk.getBlockState(pos.set(chunk.getPos().getMinBlockX() + dx, y, chunk.getPos().getMinBlockZ() + dz));
					if (s.isAir() || !s.getFluidState().isEmpty()) continue;
					rock++;
					if (s.is(net.minecraft.world.level.block.Blocks.BONE_BLOCK) || s.is(net.minecraft.world.level.block.Blocks.CALCITE)
							|| s.is(net.minecraft.world.level.block.Blocks.DRIPSTONE_BLOCK) || s.is(net.minecraft.world.level.block.Blocks.NETHER_WART_BLOCK)) body++;
				}
			}
		}
		helper.assertTrue(rock > 0 && body * 2 > rock, "Under the stone, its body (" + body + " of " + rock + " blocks from y -30 to -12)");
		int top = realms.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, heart[0], heart[1]);
		helper.assertTrue(top > 40 && top < CorpseLand.LID_Y, "Ground under the lid (" + top + ")");
		// A chunk wholly past the edge.
		int x = heart[0], z = heart[1];
		while (CorpseLand.depth(c, x, z) > -60) z += 16;
		net.minecraft.world.level.chunk.LevelChunk empty = realms.getChunk(x >> 4, z >> 4);
		boolean nothing = true;
		for (int y = -64; y < 320 && nothing; y += 3) {
			if (!empty.getBlockState(pos.set(x, y, z)).isAir()) nothing = false;
		}
		helper.assertTrue(nothing, "Past its edge, nothing");
		helper.succeed();
	}

	// --- Part G, stage G1: the Seats and their keepers (RealmSeat, SacredMasters) ---

	/** The {@code n}th corpse realm of {@code planets} with a Seat (a sun and a land). */
	private static AstralPlanets.Corpse seated(AstralPlanets planets, int n) {
		for (AstralPlanets.Corpse c : planets.corpses()) if (SacredMasters.hasSeat(c) && n-- == 0) return c;
		return null;
	}

	/** A fake player in {@code level} at {@code realm}'s {@code stage}. */
	private static ServerPlayer cultivator(ServerLevel level, String name, Realm realm, Stage stage) {
		ServerPlayer p = FakePlayer.get(level, new GameProfile(java.util.UUID.randomUUID(), name));
		CultivationManager.get(p).setState(realm, stage, 0);
		return p;
	}

	/** {@code players} taken out of whatever level they ended in, and forgotten by the Astral Realm. */
	private static void letGo(List<ServerPlayer> players) {
		for (ServerPlayer p : players) {
			if (p.level() instanceof ServerLevel level && level.players().contains(p)) level.removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
			AstralRealm.forget(p.getUUID());
		}
	}

	/** Corpse realms {@code cs}' Seats and unrest as they were, for a test to put back. */
	private static Map<Integer, net.minecraft.nbt.CompoundTag> keepSeats(MinecraftServer server, AstralPlanets.Corpse... cs) {
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = new java.util.HashMap<>();
		for (AstralPlanets.Corpse c : cs) {
			net.minecraft.nbt.CompoundTag tag = RealmSeat.seat(server, c).save();
			tag.putInt("Unrest", CorpseUnrest.of(server, c));
			kept.put(c.index(), tag);
		}
		return kept;
	}

	private static void putBack(MinecraftServer server, AstralPlanets planets, Map<Integer, net.minecraft.nbt.CompoundTag> kept) {
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		kept.forEach((index, tag) -> {
			data.seats.put(index, RealmSeat.Seat.load(tag));
			CorpseUnrest.set(server, planets.corpse(index), tag.getInt("Unrest"));
		});
		RealmSeat.forgetRites();
	}

	/**
	 * One Seat a player, one keeper a realm: a keeper can't take a second Seat; a kept Seat can't be taken; a rite for a Seat taken meanwhile
	 * comes to nothing; and a Seat is kept through a save.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void oneSeatPerPlayerAndOneKeeperPerRealm(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		helper.assertTrue(realms != null, "The corpse realms' lands are loaded");
		AstralPlanets.Corpse a = seated(planets, 0), b = seated(planets, 1);
		helper.assertTrue(a != null && b != null, "Two corpse realms with Seats");
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, a, b);
		ServerPlayer keeper = cultivator(realms, "seat-one-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer other = cultivator(realms, "seat-one-other", Realm.SACRED_VESSEL, Stage.LATE);
		try {
			RealmSeat.seat(server, a).newTerm();
			RealmSeat.seat(server, b).newTerm();
			CorpseUnrest.set(server, a, 0);
			RealmSeat.seated(server, a, keeper);
			helper.assertTrue(RealmSeat.seatOf(server, keeper.getUUID()) == a.index() && RealmSeat.seat(server, a).player() == keeper.getUUID()
					&& RealmSeat.seat(server, a).revealed(), "Seated: theirs, its true name known");
			// A second Seat: refused (one Seat to a keeper).
			int[] atB = RealmSeat.place(b);
			keeper.moveTo(atB[0] + 0.5, 200, atB[1] + 0.5);
			helper.assertTrue(RealmSeat.take(keeper) == 0 && RealmSeat.seatOf(server, keeper.getUUID()) == a.index(), "A keeper can't take a second Seat");
			// A kept Seat: refused to another.
			int[] atA = RealmSeat.place(a);
			other.moveTo(atA[0] + 0.5, 200, atA[1] + 0.5);
			helper.assertTrue(RealmSeat.take(other) == 0, "A kept Seat can't be taken");
			// A rite begun for it anyway (as if it were empty) comes to nothing: one keeper a realm.
			long start = server.overworld().getGameTime();
			helper.assertTrue(RealmSeat.beginRite(other, a, false, null, false), "A rite begun");
			helper.assertFalse(RealmSeat.beginRite(keeper, a, false, null, false), "...and no second at the same Seat");
			RealmSeat.tickRites(server, start + RealmSeat.RITE_TICKS);
			helper.assertTrue(RealmSeat.seatOf(server, other.getUUID()) < 0 && RealmSeat.seat(server, a).player() == keeper.getUUID(),
					"The rite for a kept Seat comes to nothing; its keeper keeps it");
			// Kept through a save.
			RealmSeat.Seat s = RealmSeat.seat(server, a);
			s.shield = RealmSeat.Shield.LIST;
			s.list.add(other.getUUID());
			s.gate = RealmSeat.Gate.SEALED;
			s.exiles.put(java.util.UUID.randomUUID(), Long.MAX_VALUE);
			RealmSeat.Seat again = RealmSeat.Seat.load(s.save());
			helper.assertTrue(again.keeper() == RealmSeat.PLAYER && keeper.getUUID().equals(again.player()) && again.shield() == RealmSeat.Shield.LIST
					&& again.list.contains(other.getUUID()) && again.gate() == RealmSeat.Gate.SEALED && again.exiles.size() == 1 && again.revealed(),
					"Kept through a save: keeper, shield, list, gate, exiles, its true name known");
			CorpseUnrest.Data loaded = CorpseUnrest.Data.load(CorpseUnrest.Data.get(server).save(new net.minecraft.nbt.CompoundTag()));
			helper.assertTrue(loaded.seats.get(a.index()) != null && keeper.getUUID().equals(loaded.seats.get(a.index()).player()),
					"...in the corpse realms' one SavedData");
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(keeper, other));
		}
		helper.succeed();
	}

	/**
	 * Exile, in and out: a barred player inside is put out into space over the realm; flying in, turned away at the shield, outside it; pardoned,
	 * let in. A closed shield and a list the same way; the keeper always passes; an NPC keeper's shield stands open but for its exiles.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void exileTurnsAwayAndPutsOut(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS), space = server.getLevel(ModDimensions.ASTRAL_VOID);
		helper.assertTrue(realms != null && space != null, "The corpse realms and space are loaded");
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer keeper = cultivator(realms, "exile-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer visitor = cultivator(realms, "exile-visitor", Realm.FOUR_AXIS, Stage.EARLY);
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			RealmSeat.seated(server, c, keeper);
			long now = server.overworld().getGameTime();
			helper.assertTrue(RealmSeat.refusal(server, c, visitor) == null, "Open to all at first");
			s.exiles.put(visitor.getUUID(), Long.MAX_VALUE);
			helper.assertTrue(ModLang.MSG_SEAT_TURNED_BARRED.equals(RealmSeat.refusal(server, c, visitor)), "Barred");
			// Inside, put out into space over the realm.
			int[] heart = CorpseLand.heart(c);
			visitor.moveTo(heart[0] + 0.5, 150, heart[1] + 0.5);
			RealmSeat.putOut(visitor, c);
			helper.assertTrue(visitor.level().dimension() == ModDimensions.ASTRAL_VOID && planets.corpseShieldAt(visitor.position(), 0) == null
					&& visitor.position().distanceTo(c.pos()) < c.shield() + CorpseRealms.LEAVE_MARGIN + 2, "Put out into space, just past its shield");
			// Flying in: turned away at the shield, outside it.
			Vec3 way = visitor.position().subtract(c.pos()).normalize();
			Vec3 met = c.pos().add(way.scale(c.shieldTowards(way)));
			CorpseRealms.enter(visitor, c, met);
			helper.assertTrue(visitor.level().dimension() == ModDimensions.ASTRAL_VOID && planets.corpseShieldAt(visitor.position(), 0) == null,
					"Turned away at the shield, left outside it");
			// Pardoned: let in.
			s.exiles.remove(visitor.getUUID());
			CorpseRealms.enter(visitor, c, met);
			helper.assertTrue(visitor.level() == realms && CorpseLand.at(visitor.getX(), visitor.getZ()) == c, "Pardoned, let in");
			// A closed shield; a list; the keeper always.
			s.shield = RealmSeat.Shield.CLOSED;
			helper.assertTrue(ModLang.MSG_SEAT_TURNED_CLOSED.equals(RealmSeat.refusal(server, c, visitor)) && RealmSeat.refusal(server, c, keeper) == null,
					"Closed to anyone new, never to its keeper");
			s.shield = RealmSeat.Shield.LIST;
			helper.assertTrue(ModLang.MSG_SEAT_TURNED_LISTED.equals(RealmSeat.refusal(server, c, visitor)), "Kept to its list: not on it");
			s.list.add(visitor.getUUID());
			helper.assertTrue(RealmSeat.refusal(server, c, visitor) == null, "...on it");
			// An exile order with a term lapses.
			s.exiles.put(visitor.getUUID(), now + 100);
			helper.assertTrue(s.exiled(visitor.getUUID(), now) && !s.exiled(visitor.getUUID(), now + 100), "A term's exile lapses at its end");
			// An NPC keeper: its shield open, its exiles barred.
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = SacredMasters.keeperFor(c);
			s.shield = RealmSeat.Shield.CLOSED;
			helper.assertTrue(RealmSeat.refusal(server, c, visitor) == null, "An NPC keeper's shield stands open");
			s.exiles.put(visitor.getUUID(), Long.MAX_VALUE);
			helper.assertTrue(ModLang.MSG_SEAT_TURNED_BARRED.equals(RealmSeat.refusal(server, c, visitor)), "...but for its exiles");
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(keeper, visitor));
		}
		helper.succeed();
	}

	/** The capacity strain: five strong arrivals of the day inside strain a realm; one out eases it; a day-old arrival doesn't count; the weak aren't logged. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void tooManyStrongArrivalsStrainARealm(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		List<ServerPlayer> made = new ArrayList<>();
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.arrivals.clear();
			long now = server.overworld().getGameTime();
			for (int i = 0; i < 5; i++) {
				ServerPlayer p = cultivator(realms, "strain-" + i, Realm.FOUR_AXIS, Stage.EARLY);
				made.add(p);
				RealmSeat.arrived(server, c, p);
			}
			ServerPlayer weak = cultivator(realms, "strain-weak", Realm.HEAVENLY_BEING, Stage.GRAND_PERFECTION);
			made.add(weak);
			RealmSeat.arrived(server, c, weak);
			helper.assertTrue(s.arrivals.size() == 5 && !s.arrivals.containsKey(weak.getUUID()), "Four Axis and up logged, the weaker not");
			long first = s.arrivals.get(made.get(0).getUUID());
			RealmSeat.arrived(server, c, made.get(0));
			helper.assertTrue(s.arrivals.get(made.get(0).getUUID()) == first, "Once a day each");
			ServerPlayer keeper = cultivator(realms, "strain-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
			made.add(keeper);
			s.newTerm();
			s.keeper = RealmSeat.PLAYER;
			s.player = keeper.getUUID();
			RealmSeat.arrived(server, c, keeper);
			helper.assertFalse(s.arrivals.containsKey(keeper.getUUID()), "Its keeper coming home isn't an arrival");
			List<ServerPlayer> inside = new ArrayList<>(made.subList(0, 5));
			helper.assertTrue(RealmSeat.strongInside(s, inside, now) > RealmSeat.CAPACITY, "Five inside: strained");
			inside.remove(0);
			helper.assertTrue(RealmSeat.strongInside(s, inside, now) <= RealmSeat.CAPACITY, "One turned away: eased");
			helper.assertTrue(RealmSeat.strongInside(s, made.subList(0, 5), now + PlanetDay.DAY) == 0, "A day on, their arrivals don't count");
		} finally {
			putBack(server, planets, kept);
			letGo(made);
		}
		helper.succeed();
	}

	/**
	 * Unrest under a keeper: +2 a day unkept, -3 with its keeper at home (an NPC keeper's always), +1 with a player keeper away and others in;
	 * offerings lower it by worth; at 100 a player keeper is drawn in (the Seat empty; their qi and weakness when they're back; no cultivation lost).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void unrestUnderAKeeper(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer keeper = cultivator(realms, "unrest-keeper", Realm.SACRED_VESSEL, Stage.MID);
		ServerPlayer guest = cultivator(realms, "unrest-guest", Realm.FOUR_AXIS, Stage.EARLY);
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			helper.assertTrue(RealmSeat.perDay(server, c, List.of(guest)) == CorpseUnrest.RISE_PER_DAY, "Unkept: +2 a day");
			s.keeper = RealmSeat.NPC;
			s.npc = SacredMasters.keeperFor(c);
			helper.assertTrue(RealmSeat.perDay(server, c, List.of(guest)) == RealmSeat.KEPT_PER_DAY, "An NPC keeper: -3 a day");
			s.newTerm();
			RealmSeat.seated(server, c, keeper);
			helper.assertTrue(RealmSeat.perDay(server, c, List.of(guest, keeper)) == RealmSeat.KEPT_PER_DAY, "Its keeper at home: -3 a day");
			helper.assertTrue(RealmSeat.perDay(server, c, List.of(guest)) == RealmSeat.AWAY_PER_DAY, "Its keeper away, a guest in: +1 a day");
			// Offerings: one unrest for a Supreme stone's worth, a High stone's a ninth of that.
			CorpseUnrest.set(server, c, 60);
			RealmSeat.feedWorth(server, c, RealmSeat.OFFERING_WORTH * 10);
			helper.assertTrue(Math.abs(data.unrest(c) - 50) < 1.0e-6, "Ten Supreme stones' worth: 60 to 50 (" + data.unrest(c) + ")");
			RealmSeat.feedWorth(server, c, 81);
			helper.assertTrue(Math.abs(data.unrest(c) - (50 - 1 / 9.0)) < 1.0e-6, "A High stone: a ninth of one");
			// Only as many stones as it takes (the bug sweep of G1: the whole stack went).
			helper.assertTrue(RealmSeat.stonesNeeded(10, RealmSeat.OFFERING_WORTH, 64) == 10 && RealmSeat.stonesNeeded(0.5, 6561, 3) == 1
					&& RealmSeat.stonesNeeded(50, 81, 5) == 5 && RealmSeat.stonesNeeded(1, RealmSeat.OFFERING_WORTH, 64) == 1
					&& RealmSeat.stonesNeeded(10.2, RealmSeat.OFFERING_WORTH, 64) == 11, "An offering takes only the stones it needs");
			// Drawn in at 100, away: the Seat empty; the qi and the weakness on their return; their cultivation kept.
			PlayerCultivation pc = CultivationManager.get(keeper);
			pc.setState(Realm.SACRED_VESSEL, Stage.MID, 1234);
			pc.setQi(pc.maxQi());
			CorpseUnrest.set(server, c, CorpseUnrest.MAX);
			RealmSeat.second(server, server.overworld().getGameTime());
			helper.assertTrue(RealmSeat.seatOf(server, keeper.getUUID()) < 0 && !RealmSeat.seat(server, c).kept(), "Drawn in: thrown from the Seat, which stands empty");
			helper.assertTrue(data.drawnAway.get(keeper.getUUID()) != null, "Away: their draw-in waits for them");
			data.drawnAway.remove(keeper.getUUID());
			RealmSeat.weaken(keeper, c);
			helper.assertTrue(pc.getQi() == 0 && RealmSeat.mightFactor(keeper) == RealmSeat.WEAK_MIGHT && keeper.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),
					"Their qi spilled, at half strength a long while");
			// The weakness's icon follows the weakness: taken off at its end; a potion's left be.
			RealmSeat.showWeakness(keeper, 0);
			helper.assertFalse(keeper.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "The weakness over: its icon gone");
			keeper.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 400, 0));
			RealmSeat.showWeakness(keeper, 0);
			helper.assertTrue(keeper.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS), "...a potion's Weakness left be");
			keeper.removeEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
			helper.assertTrue(pc.getRealm() == Realm.SACRED_VESSEL && pc.getStage() == Stage.MID && Math.abs(pc.getCultivation() - 1234) < 1.0e-6,
					"No cultivation lost");
		} finally {
			data.weakUntil.remove(keeper.getUUID());
			data.drawnAway.remove(keeper.getUUID());
			putBack(server, planets, kept);
			letGo(List.of(keeper, guest));
		}
		helper.succeed();
	}

	/** The Entering Nirvana cost while seated: at Sacred Vessel GP each gain counts half while seated, whole when not; on every path; barred, none. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aSeatHalvesTheWayToEnteringNirvana(GameTestHelper helper) {
		ServerPlayer p = cultivator(helper.getLevel(), "seat-bound", Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION);
		PlayerCultivation c = CultivationManager.get(p);
		try {
			double required = c.cultivationRequired();
			c.addCultivation(1000);
			helper.assertTrue(Math.abs(c.getCultivation() - 1000) < 1.0e-6, "Unseated, whole (" + c.getCultivation() + ")");
			c.setSeatBound(true);
			c.addCultivation(1000);
			helper.assertTrue(Math.abs(c.getCultivation() - 1500) < 1.0e-6 && c.cultivationRequired() == required, "Seated, half: the bar the same, the way twice as long");
			c.setState(Realm.SACRED_VESSEL, Stage.LATE, 0);
			c.addCultivation(1000);
			helper.assertTrue(Math.abs(c.getCultivation() - 1000) < 1.0e-6, "Not yet at the last stage: whole");
			helper.assertTrue(c.seatShare(RealmSeat.BOUND_RANK, 10) == 5 && c.seatShare(RealmSeat.BOUND_RANK - 1, 10) == 10
					&& c.netherworld().seatShare(RealmSeat.BOUND_RANK, 10) == 5, "The demon, body and ghost paths' gains alike");
			c.setCultivationBarred(true);
			c.addCultivation(1000);
			helper.assertTrue(Math.abs(c.getCultivation() - 1000) < 1.0e-6 && c.seatShare(RealmSeat.BOUND_RANK - 1, 10) == 0
					&& c.netherworld().seatShare(0, 10) == 0, "Barred: nothing gained on any path");
			c.setSeatBound(false);
			c.setCultivationBarred(false);
			c.setState(Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION, 0);
			c.addCultivation(1000);
			helper.assertTrue(Math.abs(c.getCultivation() - 1000) < 1.0e-6, "The Seat handed on: whole again");
		} finally {
			c.setSeatBound(false);
			c.setCultivationBarred(false);
		}
		helper.succeed();
	}

	/**
	 * A keeper at home: health and blows ×4, ×1 away, the health keeping its share both ways as the stats are applied on the way in or out (a
	 * change of world applies them: the bug sweep of G1); mending ×4 at home; a spell's harm ×4 at home; drawn-in's weakness halves it.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aKeeperIsFourTimesMightyAtHome(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0), other = seated(planets, 1);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer keeper = cultivator(realms, "home-might", Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION);
		PlayerCultivation pc = CultivationManager.get(keeper);
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		try {
			RealmSeat.seat(server, c).newTerm();
			RealmSeat.seated(server, c, keeper);
			int[] away = CorpseLand.heart(other), home = CorpseLand.heart(c);
			keeper.moveTo(away[0] + 0.5, 150, away[1] + 0.5);
			helper.assertTrue(!RealmSeat.atHome(keeper) && RealmSeat.mightFactor(keeper) == 1, "Away: ×1");
			CultivationStats.apply(keeper, pc);
			float maxAway = keeper.getMaxHealth();
			double blowAway = keeper.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
			float spellAway = Spells.harm(keeper, Spell.FLAME_BOLT);
			double mendAway = CultivationStats.mendFactor(keeper);
			keeper.setHealth(maxAway / 2);
			keeper.moveTo(home[0] + 0.5, 150, home[1] + 0.5);
			helper.assertTrue(RealmSeat.atHome(keeper) && RealmSeat.mightFactor(keeper) == RealmSeat.HOME_MIGHT, "At home: ×4");
			CultivationStats.apply(keeper, pc); // as the change of world into its realm applies them
			double blowHome = keeper.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
			helper.assertTrue(Math.abs((keeper.getMaxHealth() + 0.0) / maxAway - RealmSeat.HOME_MIGHT) < 0.01, "Its health ×4 ("
					+ maxAway + " to " + keeper.getMaxHealth() + ")");
			helper.assertTrue(Math.abs((blowHome - 1) / (blowAway - 1) - RealmSeat.HOME_MIGHT) < 0.01, "Its blows ×4 (" + blowAway + " to " + blowHome + ")");
			helper.assertTrue(Math.abs(keeper.getHealth() / keeper.getMaxHealth() - 0.5) < 0.01, "In at half health, half of its fourfold health ("
					+ keeper.getHealth() + " of " + keeper.getMaxHealth() + ")");
			CultivationStats.apply(keeper, pc);
			helper.assertTrue(Math.abs(keeper.getHealth() / keeper.getMaxHealth() - 0.5) < 0.01, "Applied again at home: as it was");
			helper.assertTrue(Math.abs(CultivationStats.mendFactor(keeper) / mendAway - RealmSeat.HOME_MIGHT) < 0.01, "It mends ×4, whole in the same time");
			helper.assertTrue(Math.abs(Spells.harm(keeper, Spell.FLAME_BOLT) / spellAway - RealmSeat.HOME_MIGHT) < 0.01, "A spell's harm ×4");
			// Out again at half: half of its own health, not healed whole; in at full: full, not a quarter.
			keeper.moveTo(away[0] + 0.5, 150, away[1] + 0.5);
			CultivationStats.apply(keeper, pc);
			helper.assertTrue(Math.abs(keeper.getMaxHealth() - maxAway) < 1 && Math.abs(keeper.getHealth() / keeper.getMaxHealth() - 0.5) < 0.01,
					"Out at half health: half its own (" + keeper.getHealth() + " of " + keeper.getMaxHealth() + ")");
			keeper.setHealth(keeper.getMaxHealth());
			keeper.moveTo(home[0] + 0.5, 150, home[1] + 0.5);
			CultivationStats.apply(keeper, pc);
			helper.assertTrue(keeper.getHealth() > keeper.getMaxHealth() - 1, "In at full health: full (" + keeper.getHealth() + " of " + keeper.getMaxHealth() + ")");
			data.weakUntil.put(keeper.getUUID(), server.overworld().getGameTime() + 1000);
			helper.assertTrue(RealmSeat.mightFactor(keeper) == RealmSeat.HOME_MIGHT * RealmSeat.WEAK_MIGHT, "Weakened at home: ×2");
		} finally {
			data.weakUntil.remove(keeper.getUUID());
			putBack(server, planets, kept);
			CultivationStats.apply(keeper, pc);
			letGo(List.of(keeper));
		}
		helper.succeed();
	}

	/**
	 * The Seating rite: resisted by unrest (none for a Seat handed on), the strike an SV GP's blow; broken by leaving the ring; passed after the
	 * minute in it and the strike: seated, its true name known, an NPC keeper who handed it on gone for the Great Void; a player keeper's
	 * Seat passed to their successor.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theSeatingRite(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer one = cultivator(realms, "rite-one", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer two = cultivator(realms, "rite-two", Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION);
		ServerPlayer three = cultivator(realms, "rite-three", Realm.SACRED_VESSEL, Stage.MID);
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		int departedBefore = data.departed.size();
		try {
			helper.assertTrue(RealmSeat.resistance(0) == 0 && RealmSeat.resistance(50) == 3 && RealmSeat.resistance(100) == 6, "As many as its unrest");
			helper.assertTrue(RealmSeat.resistMight(0) == PlayerCultivation.rank(Realm.VOID_SHATTERING, Stage.EARLY)
					&& RealmSeat.resistMight(100) == VoidVestige.MAX_MIGHT, "...and as strong: Void Shattering Early to the Vestiges' cap");
			helper.assertTrue(Math.abs(RealmSeat.testStrike() - (1 + CultivationStats.attackDamage(Realm.SACRED_VESSEL, Stage.GRAND_PERFECTION))) < 1.0e-3
					&& RealmSeat.testStrike() < CultivationStats.maxHealth(Realm.SACRED_VESSEL, Stage.EARLY) + 20, "The strike an SV GP's blow, which a whole SV Early survives");
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			s.revealed = false;
			CorpseUnrest.set(server, c, 0);
			int[] at = RealmSeat.place(c);
			for (ServerPlayer p : List.of(one, two, three)) p.moveTo(at[0] + 0.5, 180, at[1] + 0.5);
			helper.assertTrue(RealmSeat.shownName(server, c).equals(c.name()), "Its own name till its true one is known");
			// Risen, the corpse takes no keeper (the bug sweep of G1: seated at 100, one was drawn in a second later): no rite begins; one
			// that sees it rise before its end comes to nothing.
			CorpseUnrest.set(server, c, CorpseUnrest.MAX);
			helper.assertFalse(RealmSeat.beginRite(one, c, false, null, false), "No rite while the corpse has risen");
			CorpseUnrest.set(server, c, 0);
			helper.assertTrue(RealmSeat.beginRite(one, c, false, null, false), "Begun quiet");
			long risenStart = RealmSeat.riteAt(c.index()).start;
			CorpseUnrest.set(server, c, CorpseUnrest.MAX);
			RealmSeat.tickRites(server, risenStart + RealmSeat.RITE_TICKS);
			helper.assertTrue(RealmSeat.riteAt(c.index()) == null && RealmSeat.seatOf(server, one.getUUID()) < 0, "...risen before its end: it comes to nothing");
			CorpseUnrest.set(server, c, 0);
			// Broken by leaving the ring.
			long start = server.overworld().getGameTime();
			helper.assertTrue(RealmSeat.beginRite(one, c, false, null, false) && RealmSeat.inRite(one), "Kneeling");
			RealmSeat.tickRites(server, start + 600);
			helper.assertTrue(RealmSeat.riteAt(c.index()) != null, "Half a minute in the ring: still kneeling");
			one.moveTo(at[0] + 40.5, 180, at[1] + 0.5);
			RealmSeat.tickRites(server, start + 610);
			helper.assertTrue(RealmSeat.riteAt(c.index()) == null && RealmSeat.seatOf(server, one.getUUID()) < 0, "Out of the ring: the rite breaks");
			// Passed: a minute in the ring, then the strike.
			one.moveTo(at[0] + 0.5, 180, at[1] + 0.5);
			helper.assertTrue(RealmSeat.beginRite(one, c, false, null, false), "Kneeling again");
			long again = RealmSeat.riteAt(c.index()).start;
			RealmSeat.tickRites(server, again + RealmSeat.RITE_TICKS - 1);
			helper.assertTrue(RealmSeat.riteAt(c.index()) != null && RealmSeat.seatOf(server, one.getUUID()) < 0, "Not yet a minute");
			RealmSeat.tickRites(server, again + RealmSeat.RITE_TICKS);
			helper.assertTrue(RealmSeat.seatOf(server, one.getUUID()) == c.index() && s.revealed() && s.known.contains(one.getUUID())
					&& RealmSeat.shownName(server, c).equals(RealmSeat.trueName(c)), "Struck and still standing: seated, the realm known by its true name");
			// Handed on (calm): the Seat passes to the successor.
			helper.assertTrue(RealmSeat.beginRite(two, c, true, one.getUUID(), false) && RealmSeat.riteAt(c.index()).resist == 0, "Handed on: calm");
			RealmSeat.tickRites(server, RealmSeat.riteAt(c.index()).start + RealmSeat.RITE_TICKS);
			helper.assertTrue(RealmSeat.seatOf(server, two.getUUID()) == c.index() && RealmSeat.seatOf(server, one.getUUID()) < 0, "The Seat passes to the successor");
			// From an NPC keeper's offer: the old keeper gone for the Great Void.
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = new SacredMasters.Keeper(java.util.UUID.randomUUID(), "Old Keeper", SacredMasters.YOUNG_RANK, SacredMasters.Archetype.YOUNG);
			helper.assertTrue(RealmSeat.beginRite(three, c, true, null, true), "Offered by its NPC keeper: kneeling, calm");
			RealmSeat.tickRites(server, RealmSeat.riteAt(c.index()).start + RealmSeat.RITE_TICKS);
			helper.assertTrue(RealmSeat.seatOf(server, three.getUUID()) == c.index() && data.departed.size() == departedBefore + 1
					&& data.departed.get(data.departed.size() - 1).keeper().name().equals("Old Keeper"), "Seated; the old keeper set out for the Great Void");
		} finally {
			while (data.departed.size() > departedBefore) data.departed.remove(data.departed.size() - 1);
			putBack(server, planets, kept);
			letGo(List.of(one, two, three));
		}
		helper.succeed();
	}

	/**
	 * NPC keepers by seed: exactly half the realms with a Seat start kept (none adrift); each keeper at Sacred Vessel GP, a Young Keeper at its
	 * Early stage; names from their ids; the Judge's exile orders at 3 kills, another's at 6, each for its term; driving the unrest up 5 or 10;
	 * the Two-Faced's minds take turns; the young and the withered offer their Seats to the worthy.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void npcKeepersBySeed(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		int withSeats = 0, keptCount = 0;
		for (AstralPlanets.Corpse c : planets.corpses()) {
			if (c.adrift()) helper.assertFalse(SacredMasters.hasSeat(c) || SacredMasters.startsKept(c), c.name() + ", adrift: no Seat, no keeper");
			if (!SacredMasters.hasSeat(c)) continue;
			withSeats++;
			if (SacredMasters.startsKept(c)) keptCount++;
			SacredMasters.Keeper k = SacredMasters.keeperFor(c), again = SacredMasters.keeperFor(c);
			helper.assertTrue(k.equals(again) && k.name().equals(NpcNames.of(k.id())) && !k.name().isEmpty(), c.name() + "'s keeper by its seed, named by its id");
			helper.assertTrue(k.archetype() == SacredMasters.Archetype.YOUNG ? k.rank() == SacredMasters.YOUNG_RANK : k.rank() == SacredMasters.GP_RANK,
					c.name() + "'s keeper: a young one at SV Early, the rest at SV GP");
		}
		helper.assertTrue(withSeats > 0 && keptCount == Math.round(withSeats / 2.0), "Half the realms with Seats start kept (" + keptCount + " of " + withSeats + ")");
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer killer = cultivator(realms, "npc-killer", Realm.FOUR_AXIS, Stage.EARLY);
		ServerPlayer brawler = cultivator(realms, "npc-brawler", Realm.FOUR_AXIS, Stage.EARLY);
		ServerPlayer worthy = cultivator(realms, "npc-worthy", Realm.SACRED_VESSEL, Stage.EARLY);
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			long now = server.overworld().getGameTime();
			// A keeper of another kind: barred at the sixth kill, for ten days.
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = new SacredMasters.Keeper(java.util.UUID.randomUUID(), "Withered One", SacredMasters.GP_RANK, SacredMasters.Archetype.WITHERED);
			for (int i = 0; i < SacredMasters.KILLS - 1; i++) SacredMasters.killed(server, c, killer);
			helper.assertFalse(s.exiled(killer.getUUID(), now), "Five of its people killed: not yet barred");
			SacredMasters.killed(server, c, killer);
			Long until = s.exiles.get(killer.getUUID());
			helper.assertTrue(until != null && until >= now + SacredMasters.EXILE_DAYS * PlanetDay.DAY - 100, "The sixth: barred for ten days");
			for (int i = 0; i < 9; i++) SacredMasters.droveUp(server, c, brawler, 1);
			helper.assertFalse(s.exiled(brawler.getUUID(), now), "Its unrest driven up 9: not yet");
			SacredMasters.droveUp(server, c, brawler, 1);
			helper.assertTrue(s.exiled(brawler.getUUID(), now), "...10: barred");
			// The Judge: at 3 kills, for thirty days.
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = new SacredMasters.Keeper(java.util.UUID.randomUUID(), "Judge", SacredMasters.GP_RANK, SacredMasters.Archetype.JUDGE);
			for (int i = 0; i < SacredMasters.KILLS_JUDGED; i++) SacredMasters.killed(server, c, killer);
			until = s.exiles.get(killer.getUUID());
			helper.assertTrue(until != null && until >= now + SacredMasters.EXILE_DAYS_JUDGED * PlanetDay.DAY - 100, "The Judge: barred at the third, for thirty days");
			// The Two-Faced: its minds take turns.
			SacredMasters.Keeper faces = new SacredMasters.Keeper(java.util.UUID.randomUUID(), "Faces", SacredMasters.GP_RANK, SacredMasters.Archetype.TWO_FACED);
			long turn = SacredMasters.FACE_DAYS * PlanetDay.DAY;
			helper.assertTrue(SacredMasters.dangerous(faces, 0) != SacredMasters.dangerous(faces, turn)
					&& SacredMasters.dangerous(faces, 0) == SacredMasters.dangerous(faces, 2 * turn), "The Two-Faced's minds take turns, three days each");
			helper.assertTrue(SacredMasters.judges(faces, 0) == SacredMasters.dangerous(faces, 0), "...the dangerous one judging as the Judge does");
			// Offers: the young and the withered, to the worthy.
			helper.assertTrue(SacredMasters.offers(new SacredMasters.Keeper(faces.id(), "y", SacredMasters.YOUNG_RANK, SacredMasters.Archetype.YOUNG))
					&& SacredMasters.offers(new SacredMasters.Keeper(faces.id(), "w", SacredMasters.GP_RANK, SacredMasters.Archetype.WITHERED))
					&& !SacredMasters.offers(faces), "The young and the withered offer their Seats; the others don't");
			s.newTerm();
			s.keeper = RealmSeat.NPC;
			s.npc = new SacredMasters.Keeper(faces.id(), "Young One", SacredMasters.YOUNG_RANK, SacredMasters.Archetype.YOUNG);
			helper.assertTrue(SacredMasters.worthy(server, s, worthy) && !SacredMasters.worthy(server, s, killer), "A Sacred Vessel is worthy; a Four Axis isn't");
			s.killed.put(worthy.getUUID(), 1);
			helper.assertFalse(SacredMasters.worthy(server, s, worthy), "...not one who's killed its people");
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(killer, brawler, worthy));
		}
		helper.succeed();
	}

	/** The gate's rhythm per realm: its dawn, held open, sealed; a sealed gate keeps a weak player in even at dawn. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void eachGateKeepsItsKeepersRhythm(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer weak = cultivator(realms, "gate-weak", Realm.NASCENT_SOUL, Stage.EARLY);
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.gate = RealmSeat.Gate.DAWN;
			helper.assertTrue(RealmSeat.gateOpen(server, c, true) && !RealmSeat.gateOpen(server, c, false), "Its dawn: open at dawn only");
			s.gate = RealmSeat.Gate.OPEN;
			helper.assertTrue(RealmSeat.gateOpen(server, c, true) && RealmSeat.gateOpen(server, c, false), "Held open: always");
			s.gate = RealmSeat.Gate.SEALED;
			helper.assertTrue(!RealmSeat.gateOpen(server, c, true) && !RealmSeat.gateOpen(server, c, false), "Sealed: never");
			RealmSuppressionHandler.applyRealm(CultivationManager.get(weak), ModDimensions.CORPSE_REALMS);
			int[] gate = CorpseLand.gate(c);
			weak.moveTo(gate[0] + 0.5, gate[1] + 1, gate[2] + 0.5);
			CorpseRealms.tickPlayer(weak, realms, true, 1);
			helper.assertTrue(weak.level() == realms, "Sealed, even at dawn: one stays");
			s.gate = RealmSeat.Gate.OPEN;
			CorpseRealms.tickPlayer(weak, realms, false, 1);
			helper.assertTrue(weak.level().dimension() == ModDimensions.ASTRAL_VOID, "Held open, at any hour: out through it");
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(weak));
		}
		helper.succeed();
	}

	/**
	 * A Master's Hall (G2a), built in the empty void past a land's edge (no land of a realm made or touched): its Seat and stele where they
	 * belong; unkept, dark and overgrown; kept, lit and clean; laid again in another style, its walls changed and what its keeper put inside
	 * left; its barrier holding against all but its keeper; kneeling measured from its Seat block.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aMastersHallIsBuiltKeptAndGuarded(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		int[] heart = CorpseLand.heart(c);
		int z = heart[1];
		while (CorpseLand.depth(c, heart[0], z) > -120) z += 16;
		BlockPos centre = new BlockPos(heart[0], 120, z);
		ServerPlayer keeper = cultivator(realms, "hall-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer outsider = cultivator(realms, "hall-outsider", Realm.FOUR_AXIS, Stage.EARLY);
		try {
			helper.assertTrue(CorpseLand.at(centre.getX(), centre.getZ()) == c, "The test's spot in " + c.name() + "'s square, past its land");
			MasterHall.buildAt(realms, centre, MasterHall.Style.JADE, true);
			BlockPos seatAt = MasterHall.seatAt(centre), steleAt = MasterHall.steleAt(centre);
			helper.assertTrue(realms.getBlockState(seatAt).is(ModBlocks.SACRED_SEAT) && realms.getBlockState(seatAt).getValue(SacredSeatBlock.FACING) == net.minecraft.core.Direction.SOUTH,
					"The Seat on its dais, facing out of the hall");
			helper.assertTrue(realms.getBlockState(steleAt).is(ModBlocks.TRUE_NAME_STELE) && realms.getBlockEntity(steleAt) instanceof TrueNameSteleBlockEntity, "The stele before it");
			helper.assertTrue(realms.getBlockState(seatAt.above()).is(ModBlocks.SACRED_SEAT)
					&& realms.getBlockState(seatAt.above()).getValue(SacredSeatBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER
					&& realms.getBlockState(steleAt.above()).getValue(TrueNameSteleBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER
					&& realms.getBlockEntity(steleAt.above()) == null, "Each two blocks tall, the stele's name on its lower half's");
			helper.assertTrue(realms.getBlockState(centre.offset(0, -1, 0)).is(net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ)
					&& realms.getBlockState(centre.offset(0, -2, 0)).is(net.minecraft.world.level.block.Blocks.CALCITE), "A white floor on a calcite plinth");
			helper.assertTrue(realms.getBlockState(centre.offset(0, 16, 0)).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK), "A gold finial on its peak");
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			s.hall = centre;
			s.seatBlock = seatAt;
			// Unkept: dark and overgrown.
			MasterHall.applyLook(realms, s, false, c.seed());
			BlockPos candle = centre.offset(2, 2, -4);
			helper.assertTrue(!realms.getBlockState(seatAt).getValue(SacredSeatBlock.LIT) && realms.getBlockState(candle).is(net.minecraft.world.level.block.Blocks.WHITE_CANDLE)
					&& !realms.getBlockState(candle).getValue(net.minecraft.world.level.block.CandleBlock.LIT), "Unkept: the Seat dark, the candles out");
			int grown = 0;
			for (MasterHall.Growth g : MasterHall.overgrowth(centre, RandomSource.create(c.seed() ^ 0x6A11L))) if (realms.getBlockState(g.pos()).is(g.state().getBlock())) grown++;
			helper.assertTrue(grown > 10, "...and overgrown (" + grown + " vines, mosses and webs)");
			for (BlockPos lantern : MasterHall.lanterns(centre)) helper.assertFalse(realms.getBlockState(lantern).is(net.minecraft.world.level.block.Blocks.LANTERN), "...no lanterns");
			// Kept: lit and clean.
			MasterHall.applyLook(realms, s, true, c.seed());
			int left = 0;
			for (MasterHall.Growth g : MasterHall.overgrowth(centre, RandomSource.create(c.seed() ^ 0x6A11L))) if (realms.getBlockState(g.pos()).is(g.state().getBlock())) left++;
			helper.assertTrue(realms.getBlockState(seatAt).getValue(SacredSeatBlock.LIT) && realms.getBlockState(candle).getValue(net.minecraft.world.level.block.CandleBlock.LIT) && left == 0,
					"Kept: the Seat aglow, the candles lit, the overgrowth gone (" + left + " left)");
			for (BlockPos lantern : MasterHall.lanterns(centre)) helper.assertTrue(realms.getBlockState(lantern).is(net.minecraft.world.level.block.Blocks.LANTERN), "...lanterns at the eaves");
			// Another style: its walls changed, the keeper's own things left.
			BlockPos wall = centre.offset(-5, 1, 0), chest = centre.offset(1, 0, 1);
			helper.assertTrue(realms.getBlockState(wall).is(net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS), "Jade: quartz walls");
			realms.setBlock(chest, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
			MasterHall.restyle(realms, c, s, MasterHall.Style.INK);
			helper.assertTrue(realms.getBlockState(wall).is(net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS) && s.style == MasterHall.Style.INK,
					"Ink: blackstone walls");
			helper.assertTrue(realms.getBlockState(chest).is(net.minecraft.world.level.block.Blocks.CHEST) && realms.getBlockState(seatAt).getValue(SacredSeatBlock.LIT),
					"...the keeper's chest left, the Seat still aglow");
			// Its barrier: all but its keeper refused.
			RealmSeat.seated(server, c, keeper);
			helper.assertTrue(MasterHall.protects(realms, wall, outsider) && !MasterHall.protects(realms, wall, keeper), "Its barrier holds against others, not its keeper");
			helper.assertFalse(MasterHall.protects(realms, centre.offset(30, 0, 0), outsider), "...only over the hall and its terrace");
			helper.assertTrue(MasterHall.sets(new ItemStack(Items.FLINT_AND_STEEL)) && MasterHall.sets(new ItemStack(Items.FIRE_CHARGE))
					&& MasterHall.sets(new ItemStack(Items.STONE)) && !MasterHall.sets(new ItemStack(Items.STICK)), "...nor fire set in it (the G2 sweep)");
			// Kneeling from the Seat block; the ring round the terrace.
			outsider.moveTo(seatAt.getX() + 0.5, seatAt.getY(), seatAt.getZ() + 2.5);
			helper.assertTrue(RealmSeat.atTheSeat(outsider, c), "Two blocks before the Seat: at it");
			outsider.moveTo(centre.getX() + 0.5, centre.getY(), centre.getZ() + 8.5);
			helper.assertFalse(RealmSeat.atTheSeat(outsider, c), "At the stele: not at the Seat");
			helper.assertTrue(java.util.Arrays.equals(RealmSeat.ringMiddle(server, c), new int[] {centre.getX(), centre.getZ()}) && RealmSeat.inTheHall(outsider, c),
					"The ring round the terrace's middle");
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(keeper, outsider));
		}
		helper.succeed();
	}

	/**
	 * The Seat's screen's acts (G2b), sent as the screen sends them (C2S seat_act, RealmSeat#act): its keeper at home sets the shield, the
	 * sect, the list, exiles and pardons, the gate, who may cultivate, each outcome kept for the screen's foot; another's acts change nothing.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void theSeatsScreenActsByTheSeatsRules(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer keeper = cultivator(realms, "screen-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer other = cultivator(realms, "screen-other", Realm.SACRED_VESSEL, Stage.EARLY);
		GameProfile visitor = new GameProfile(java.util.UUID.randomUUID(), "screen-visitor");
		try {
			RealmSeat.TEST_NAMES.put("screen-visitor", visitor); // the test server keeps no profile cache
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			RealmSeat.seated(server, c, keeper);
			int[] heart = CorpseLand.heart(c);
			keeper.moveTo(heart[0] + 0.5, 150, heart[1] + 0.5);
			other.moveTo(heart[0] + 2.5, 150, heart[1] + 0.5);
			// Another's acts: nothing changes, and they're told why.
			RealmSeat.act(other, RealmSeat.ACT_SHIELD, "closed");
			helper.assertTrue(s.shield() == RealmSeat.Shield.OPEN && RealmSeat.lastSaid(other.getUUID()) != null, "Not its keeper: the shield unchanged, told why");
			// Its keeper's.
			RealmSeat.act(keeper, RealmSeat.ACT_SHIELD, "list");
			RealmSeat.act(keeper, RealmSeat.ACT_SECT, "on");
			RealmSeat.act(keeper, RealmSeat.ACT_GATE, "sealed");
			helper.assertTrue(s.shield() == RealmSeat.Shield.LIST && s.sect && s.gate() == RealmSeat.Gate.SEALED, "Its keeper: the shield to its list, its sect let in, the gate sealed");
			RealmSeat.act(keeper, RealmSeat.ACT_LIST_ADD, "screen-visitor");
			helper.assertTrue(s.list.contains(visitor.getId()), "A name added to the list");
			RealmSeat.act(keeper, RealmSeat.ACT_LIST_REMOVE, "screen-visitor");
			RealmSeat.act(keeper, RealmSeat.ACT_EXILE, "screen-visitor");
			helper.assertTrue(!s.list.contains(visitor.getId()) && s.exiled(visitor.getId(), server.overworld().getGameTime()), "...taken off it, then barred");
			RealmSeat.act(keeper, RealmSeat.ACT_PARDON, "screen-visitor");
			RealmSeat.act(keeper, RealmSeat.ACT_FORBID, "screen-visitor");
			helper.assertTrue(s.exiles.isEmpty() && s.forbidden.contains(visitor.getId()), "...pardoned, then forbidden to cultivate");
			RealmSeat.act(keeper, RealmSeat.ACT_ALLOW, "screen-visitor");
			helper.assertTrue(s.forbidden.isEmpty() && RealmSeat.lastSaid(keeper.getUUID()) != null, "...allowed again, each outcome kept for the screen's foot");
			net.minecraft.network.chat.Component said = RealmSeat.lastSaid(keeper.getUUID());
			RealmSeat.act(keeper, RealmSeat.ACT_REFRESH, "");
			RealmSeat.act(keeper, RealmSeat.ACT_REFRESH, "");
			helper.assertTrue(said.equals(RealmSeat.lastSaid(keeper.getUUID())), "The screen's refresh keeps that word at its foot (the G2 sweep: gone in two seconds)");
			RealmSeat.act(keeper, RealmSeat.ACT_STYLE, "ink");
			helper.assertTrue(s.style == MasterHall.Style.JADE, "No hall yet: its style unchanged (told so)");
		} finally {
			RealmSeat.TEST_NAMES.remove("screen-visitor");
			putBack(server, planets, kept);
			letGo(List.of(keeper, other));
		}
		helper.succeed();
	}

	/** A hall for G2c's tests, built in the empty void past {@code c}'s land (as the hall's own test), its Seat kept by {@code c}'s seed's NPC keeper. */
	private static BlockPos keptHall(ServerLevel realms, AstralPlanets.Corpse c, RealmSeat.Seat s, SacredMasters.Archetype kind) {
		int[] heart = CorpseLand.heart(c);
		int z = heart[1];
		while (CorpseLand.depth(c, heart[0], z) > -120) z += 16;
		BlockPos centre = new BlockPos(heart[0], 120, z);
		MasterHall.buildAt(realms, centre, MasterHall.Style.JADE, true);
		SacredMasters.Keeper k = SacredMasters.keeperFor(c);
		s.newTerm();
		s.keeper = RealmSeat.NPC;
		s.npc = new SacredMasters.Keeper(k.id(), k.name(), kind == SacredMasters.Archetype.YOUNG ? SacredMasters.YOUNG_RANK : SacredMasters.GP_RANK, kind);
		s.hall = centre;
		s.seatBlock = MasterHall.seatAt(centre);
		s.keeperHealth = 1;
		return centre;
	}

	/**
	 * An NPC keeper in its hall (G2c): one body, by its record's id and name, titled and settled at its Seat, sat on it; ×4 might on its land
	 * and not off it; the Withered wounded; its attendants' posts and ranks; one who struck it barred only once the fight is over; its death
	 * leaving the realm unkept.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aKeeperSitsInItsHallStrongAtHome(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer striker = cultivator(realms, "keeper-striker", Realm.ENTERING_NIRVANA, Stage.EARLY);
		List<net.minecraft.world.entity.Entity> made = new java.util.ArrayList<>();
		try {
			SacredKeepers.clear();
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			BlockPos centre = keptHall(realms, c, s, SacredMasters.Archetype.JUDGE);
			BlockPos seat = s.seatBlock;
			CultivatorNpc keeper = SacredKeepers.arrive(realms, c, s, seat, null);
			helper.assertTrue(keeper != null, "Its keeper comes to its hall");
			made.add(keeper);
			helper.assertTrue(keeper.getUUID().equals(s.npc().id()) && keeper.getPersonalName().equals(s.npc().name()) && keeper.getTitle() == NpcTitle.SACRED_MASTER
					&& keeper.getRank() == s.npc().rank() && seat.equals(keeper.settledAt()) && SacredKeepers.isKeeper(keeper) && !keeper.isWanderingRogue(),
					"By its record's id, name and rank, a Sacred Master settled at its Seat, no wanderer");
			helper.assertTrue(SacredKeepers.arrive(realms, c, s, seat, null) == null, "Asked again: never a second body");
			helper.assertTrue(SacredKeepers.toSeat(keeper, seat, true) && keeper.isMeditating() && Math.abs(keeper.getY() - (seat.getY() + 7 / 16.0)) < 0.01
					&& keeper.blockPosition().getX() == seat.getX() && keeper.blockPosition().getZ() == seat.getZ(), "Sat cross-legged on its Seat");
			// ×4 on its land (its square), ×1 off it.
			helper.assertTrue(SacredKeepers.homeMight(keeper) == RealmSeat.HOME_MIGHT, "×4 at home");
			float home = keeper.getMaxHealth();
			AstralPlanets.Corpse other = seated(planets, 1);
			int[] away = CorpseLand.heart(other);
			keeper.moveTo(away[0] + 0.5, 150, away[1] + 0.5);
			keeper.refreshStrength();
			helper.assertTrue(SacredKeepers.homeMight(keeper) == 1 && keeper.getMaxHealth() * 3 < home, "Off its land an ordinary Sacred Vessel (" + home + " → " + keeper.getMaxHealth() + ")");
			keeper.moveTo(seat.getX() + 0.5, seat.getY() + 7 / 16.0, seat.getZ() + 0.5);
			keeper.refreshStrength();
			helper.assertTrue(keeper.getMaxHealth() == home, "...and ×4 again back home");
			// Its attendants: three posts in the hall, Four Axis each.
			List<BlockPos> posts = SacredKeepers.posts(centre);
			helper.assertTrue(posts.size() == SacredKeepers.ATTENDANTS, "Three attendants' posts");
			for (int i = 0; i < posts.size(); i++) {
				int rank = SacredKeepers.attendantRank(c, i);
				helper.assertTrue(CultivatorNpc.realmOf(rank) == Realm.FOUR_AXIS && rank == SacredKeepers.attendantRank(c, i), "Four Axis, the same each time by its seed");
			}
			CultivatorNpc attendant = SacredKeepers.arriveAttendant(realms, c, posts.get(0), SacredKeepers.attendantRank(c, 0));
			made.add(attendant);
			helper.assertTrue(attendant != null && SacredKeepers.isAttendant(attendant) && attendant.getTitle() == NpcTitle.HALL_ATTENDANT && SacredKeepers.hallOf(attendant) == c
					&& SacredKeepers.homeMight(attendant) == 1, "An attendant of its hall, of no home might");
			// Struck: fought, barred only when the fight is over.
			long now = server.overworld().getGameTime();
			SacredKeepers.onStruck(realms, keeper, striker);
			helper.assertTrue(SacredKeepers.fighting(c, striker.getUUID()) && attendant.getTarget() == striker, "Struck: its attendants set on the striker");
			SacredKeepers.strikers(server, c, s, keeper, now);
			helper.assertFalse(s.exiled(striker.getUUID(), now), "Not barred mid-fight (so a Seat can still be taken by force)");
			SacredKeepers.strikers(server, c, s, keeper, now + SacredKeepers.FIGHT_ENDS);
			helper.assertTrue(s.exiled(striker.getUUID(), now) && !SacredKeepers.fighting(c, striker.getUUID()), "The fight over, the striker barred");
			helper.assertTrue(s.exiles.get(striker.getUUID()) - now == SacredMasters.EXILE_DAYS_JUDGED * PlanetDay.DAY, "...for the Judge's thirty days");
			// The Withered: wounded.
			helper.assertTrue(SacredKeepers.lookOf(s.npc(), 0) == SacredKeepers.LOOK_KEEPER, "The Judge: no look of its own");
			SacredMasters.Keeper withered = new SacredMasters.Keeper(s.npc().id(), s.npc().name(), s.npc().rank(), SacredMasters.Archetype.WITHERED);
			SacredMasters.Keeper twoFaced = new SacredMasters.Keeper(s.npc().id(), s.npc().name(), s.npc().rank(), SacredMasters.Archetype.TWO_FACED);
			helper.assertTrue(SacredKeepers.lookOf(withered, 0) == SacredKeepers.LOOK_WITHERED, "The Withered's look");
			boolean[] faces = new boolean[2];
			for (long day = 0; day < 8 * PlanetDay.DAY; day += PlanetDay.DAY) faces[SacredKeepers.lookOf(twoFaced, day) == SacredKeepers.LOOK_DANGEROUS ? 1 : 0] = true;
			helper.assertTrue(faces[0] && faces[1], "The Two-Faced's two faces, by turns");
			// Its death: the realm unkept.
			int unrest = CorpseUnrest.of(server, c);
			keeper.kill();
			helper.assertTrue(!s.kept() && CorpseUnrest.of(server, c) >= Math.min(100, unrest + RealmSeat.FALLEN) - 1, "Fallen: its realm unkept, its unrest up");
		} finally {
			for (net.minecraft.world.entity.Entity e : made) if (e != null && !e.isRemoved()) e.discard();
			SacredKeepers.clear();
			putBack(server, planets, kept);
			letGo(List.of(striker));
		}
		helper.succeed();
	}

	/**
	 * Its keeper and the risen Vestige (G2c): stepped to it from afar and set on it; one who strikes it then remembered (+25 regard, on the
	 * Seat's record), once a fight.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aKeeperFacesTheRisenAndRemembersHelp(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer helperPlayer = cultivator(realms, "risen-helper", Realm.ENTERING_NIRVANA, Stage.EARLY);
		List<net.minecraft.world.entity.Entity> made = new java.util.ArrayList<>();
		try {
			SacredKeepers.clear();
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			BlockPos centre = keptHall(realms, c, s, SacredMasters.Archetype.YOUNG);
			CultivatorNpc keeper = SacredKeepers.arrive(realms, c, s, s.seatBlock, null);
			made.add(keeper);
			VoidVestige risen = ModEntities.VOID_VESTIGE.create(realms);
			risen.moveTo(centre.getX() + 0.5 + 90, centre.getY(), centre.getZ() + 0.5);
			risen.risenOf(c);
			realms.addFreshEntity(risen);
			made.add(risen);
			SacredKeepers.duty(realms, c, s, keeper, risen);
			helper.assertTrue(keeper.distanceTo(risen) < SacredKeepers.STEP_FROM && keeper.getTarget() == risen && !keeper.isMeditating(),
					"Down from its Seat: stepped to the risen one (" + (int) keeper.distanceTo(risen) + " blocks) and set on it");
			int before = keeper.regard(helperPlayer);
			SacredKeepers.onRisenStruck(risen, helperPlayer);
			SacredKeepers.onRisenStruck(risen, helperPlayer);
			helper.assertTrue(s.helped.contains(helperPlayer.getUUID()) && keeper.regard(helperPlayer) == before + SacredKeepers.HELPED_REGARD,
					"One who struck it beside its keeper remembered, once a fight (" + before + " → " + keeper.regard(helperPlayer) + ")");
			risen.discard();
			SacredKeepers.offDuty(realms, c, s, keeper);
			helper.assertTrue(keeper.getTarget() == null && SacredKeepers.toSeat(keeper, s.seatBlock, true) && keeper.blockPosition().getX() == s.seatBlock.getX(),
					"The risen one gone: back on its Seat");
			net.minecraft.nbt.CompoundTag saved = s.save();
			helper.assertTrue(RealmSeat.Seat.load(saved).helped.contains(helperPlayer.getUUID()), "...its helper kept on the Seat's record");
		} finally {
			for (net.minecraft.world.entity.Entity e : made) if (e != null && !e.isRemoved()) e.discard();
			SacredKeepers.clear();
			putBack(server, planets, kept);
			letGo(List.of(helperPlayer));
		}
		helper.succeed();
	}

	/**
	 * A summons in soul (G2c): queued for the one summoned (an offer outweighing the strong's), none for one in creative; begun, the body
	 * left sitting where they stood and the soul in the hall, taking no harm; ended, back at the body, the body gone; a blow to the body
	 * brings the soul back; accepting the offer at the Seat ends it there in the flesh.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aSummonsTakesTheSoulAndBringsItBack(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer p = cultivator(realms, "summoned", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer builder = cultivator(realms, "summons-creative", Realm.VOID_SHATTERING, Stage.EARLY);
		try {
			SacredKeepers.clear();
			SeatSummons.clear();
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			BlockPos centre = keptHall(realms, c, s, SacredMasters.Archetype.WITHERED);
			int[] heart = CorpseLand.heart(c);
			p.teleportTo(realms, heart[0] + 0.5, 150, heart[1] + 0.5, 0, 0);
			Vec3 stood = p.position();
			builder.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
			helper.assertFalse(SeatSummons.request(server, c, s, builder, SeatSummons.Reason.STRONG), "None for one in creative");
			helper.assertTrue(SeatSummons.request(server, c, s, p, SeatSummons.Reason.STRONG) && SeatSummons.request(server, c, s, p, SeatSummons.Reason.OFFER)
					&& SeatSummons.request(server, c, s, p, SeatSummons.Reason.STRONG) && SeatSummons.reasonOf(p) == SeatSummons.Reason.OFFER,
					"Queued; an offer outweighs the strong's");
			SeatSummons.begin(server, c, s, p, SeatSummons.Reason.OFFER);
			helper.assertTrue(SeatSummons.isSummoned(p) && p.position().distanceTo(Vec3.atBottomCenterOf(centre)) < 2, "The soul before the Seat");
			java.util.Optional<InnerBodyEntity> body = java.util.Optional.ofNullable(SeatSummons.bodyOf(p));
			helper.assertTrue(body.isPresent() && !body.get().isRemoved() && SeatSummons.holds(p, body.get().getUUID()) && body.get().position().distanceTo(stood) < 0.1,
					"The body left sitting where they stood");
			float health = p.getHealth();
			p.hurt(realms.damageSources().generic(), 4);
			helper.assertTrue(p.getHealth() == health, "The soul takes no harm");
			SeatSummons.end(p, false);
			helper.assertTrue(!SeatSummons.isSummoned(p) && p.position().distanceTo(stood) < 0.1 && body.get().isRemoved(), "Ended: back at the body, the body gone");
			// A blow to the body: the soul snaps back.
			SeatSummons.begin(server, c, s, p, SeatSummons.Reason.STRONG);
			InnerBodyEntity sitting = SeatSummons.bodyOf(p);
			helper.assertTrue(sitting != null && !sitting.isRemoved(), "Summoned again, a body again");
			// (As InnerBodyEntity#hurt calls it for its owner online; a test's player isn't on the server's list.)
			SeatSummons.onBodyHurt(p, realms.damageSources().generic(), 1);
			helper.assertTrue(!SeatSummons.isSummoned(p) && p.position().distanceTo(stood) < 0.1 && sitting.isRemoved(), "A blow to the body: the soul back to take it");
			// Accepting at the Seat in soul: there in the flesh.
			SeatSummons.begin(server, c, s, p, SeatSummons.Reason.OFFER);
			Vec3 before = p.position();
			SeatSummons.stay(p);
			helper.assertTrue(!SeatSummons.isSummoned(p) && p.position().distanceTo(before) < 0.1, "Accepting in soul: they stay at the Seat in the flesh");
			helper.assertTrue(SeatSummons.kindOf(s.npc(), 0).equals("withered") && SeatSummons.kindOf(new SacredMasters.Keeper(s.npc().id(), "", 0, SacredMasters.Archetype.TWO_FACED), 0).matches("gracious|dangerous"),
					"Its words by its kind");
		} finally {
			SeatSummons.end(p, false);
			SeatSummons.clear();
			SacredKeepers.clear();
			putBack(server, planets, kept);
			letGo(List.of(p, builder));
		}
		helper.succeed();
	}

	/** A departed keeper's journey (G2c): a leg an in-game day; past the last, due at the Shore of Nirvana, where it comes as itself. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aDepartedKeeperComesToTheShore(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		AstralPlanets.Corpse c = seated(planets, 0);
		CorpseUnrest.Data data = CorpseUnrest.Data.get(server);
		List<RealmSeat.Departed> was = new java.util.ArrayList<>(data.departed);
		CultivatorNpc came = null;
		try {
			data.departed.clear();
			long now = server.overworld().getGameTime();
			SacredMasters.Keeper k = SacredMasters.keeperFor(c);
			RealmSeat.Departed onTheWay = new RealmSeat.Departed(c.index(), k, now - 2 * SacredKeepers.LEG_TICKS);
			data.departed.add(onTheWay);
			helper.assertTrue(SacredKeepers.leg(onTheWay, now) == 2 && SacredKeepers.dueAtShore(server) == null, "Two days out: crossing " + SacredKeepers.LEGS[2]);
			RealmSeat.Departed arrived = new RealmSeat.Departed(c.index(), k, now - SacredKeepers.LEGS.length * SacredKeepers.LEG_TICKS);
			data.departed.add(arrived);
			helper.assertTrue(SacredKeepers.dueAtShore(server) == arrived, "Its journey over: due at the Shore");
			ServerLevel greatVoid = server.getLevel(ModDimensions.GREAT_VOID);
			came = NirvanaCamp.arriveAs(greatVoid, 220, greatVoid.getRandom(), k);
			helper.assertTrue(came != null && came.getUUID().equals(k.id()) && came.getPersonalName().equals(k.name()) && came.getRank() == k.rank(),
					"It comes to the camp as itself (" + (came == null ? "none" : came.getPersonalName()) + ")");
			SacredKeepers.arrivedAtShore(server, arrived);
			helper.assertTrue(!data.departed.contains(arrived) && data.departed.contains(onTheWay), "...its journey off the list, the other still on its way");
		} finally {
			if (came != null) came.discard();
			data.departed.clear();
			data.departed.addAll(was);
		}
		helper.succeed();
	}

	/**
	 * A keeper's powers (G2d): the eight awaken with a Seat and not without, within the switches' 64; refused off one's own land; on their
	 * cooldowns; the weather turning in its round; the step's ground on its land and none past its edge; the white strike as hard as the
	 * rite's test at home.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aKeepersPowersAwakenAndKeepHome(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0), other = seated(planets, 1);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer keeper = cultivator(realms, "power-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		try {
			KeeperPowers.clear();
			helper.assertTrue(Ability.values().length <= 64, "The abilities fit the switches' 64 (" + Ability.values().length + ")");
			PlayerCultivation pc = CultivationManager.get(keeper);
			pc.setSeatBound(false);
			for (Ability a : Ability.values()) if (KeeperPowers.isPower(a)) helper.assertFalse(a.isUnlocked(pc), a.getId() + ": not without a Seat");
			pc.setSeatBound(true);
			int powers = 0;
			for (Ability a : Ability.values()) if (KeeperPowers.isPower(a)) {
				helper.assertTrue(a.isUnlocked(pc), a.getId() + ": awakened with one");
				powers++;
			}
			helper.assertTrue(powers == 8, "Eight powers (" + powers + ")");
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			RealmSeat.seated(server, c, keeper);
			// Off its own land: refused, nothing used.
			int[] away = CorpseLand.heart(other);
			keeper.teleportTo(realms, away[0] + 0.5, 150, away[1] + 0.5, 0, 0);
			long now = server.overworld().getGameTime();
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			helper.assertTrue(s.weather == -1 && KeeperPowers.home(keeper) == null, "Off its own land: no power");
			// At home: the weather turns, once a day.
			int[] heart = CorpseLand.heart(c);
			keeper.teleportTo(realms, heart[0] + 0.5, 150, heart[1] + 0.5, 0, 0);
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			helper.assertTrue(s.weather == KeeperPowers.CLEAR && s.weatherNext > now, "At home: the weather turns (clear first), then waits a day");
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			helper.assertTrue(s.weather == KeeperPowers.CLEAR, "...not again within the day");
			s.weatherNext = 0;
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			s.weatherNext = 0;
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			s.weatherNext = 0;
			KeeperPowers.act(keeper, Ability.REALM_WEATHER);
			helper.assertTrue(s.weather == KeeperPowers.CLEAR, "...round clear, rain, storm and clear again");
			// Cooldowns.
			KeeperPowers.used(keeper.getUUID(), Ability.REALM_QUAKE, now);
			helper.assertTrue(KeeperPowers.waitFor(keeper.getUUID(), Ability.REALM_QUAKE, now) == KeeperPowers.QUAKE_COOLDOWN
					&& KeeperPowers.waitFor(keeper.getUUID(), Ability.REALM_QUAKE, now + KeeperPowers.QUAKE_COOLDOWN) == 0, "A quake waits its 30 s");
			// The step's ground: on its land, none past its edge.
			Vec3 ground = KeeperPowers.groundAt(realms, c, heart[0], heart[1]);
			int z = heart[1];
			while (CorpseLand.depth(c, heart[0], z) > -40) z += 16;
			helper.assertTrue(ground != null && ground.y < CorpseLand.LID_Y && KeeperPowers.groundAt(realms, c, heart[0], z) == null
					&& KeeperPowers.groundAt(realms, c, away[0], away[1]) == null, "The step: its land's ground, none past its edge nor on another's");
			helper.assertTrue(KeeperPowers.stepTo(keeper, heart[0] + " " + heart[1]) && keeper.position().distanceTo(ground) < 0.1, "Stepped onto it");
			helper.assertFalse(KeeperPowers.stepTo(keeper, heart[0] + " " + heart[1]), "...and not again for its 10 s");
		} finally {
			KeeperPowers.clear();
			putBack(server, planets, kept);
			letGo(List.of(keeper));
		}
		helper.succeed();
	}

	/**
	 * The title and the Codex (G2e): a keeper's plate carries its Seat's realm (a non-keeper's none), as does the Lists' row of an NPC keeper;
	 * the rite's ring arc closes round with its time; the three pages stand, unlocked as the Astral pages are.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aKeepersTitleAndTheRitesRing(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0), other = seated(planets, 1);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c, other);
		ServerPlayer keeper = cultivator(realms, "title-keeper", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer stranger = cultivator(realms, "title-stranger", Realm.SACRED_VESSEL, Stage.EARLY);
		try {
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			s.newTerm();
			RealmSeat.seated(server, c, keeper);
			helper.assertTrue(PlayerTitles.plateOf(keeper).seat().equals(RealmSeat.shownName(server, c)), "A keeper's plate: its realm under its name");
			helper.assertTrue(PlayerTitles.plateOf(stranger).seat().isEmpty(), "...a non-keeper's none");
			RealmSeat.Seat npcSeat = RealmSeat.seat(server, other);
			npcSeat.newTerm();
			npcSeat.keeper = RealmSeat.NPC;
			npcSeat.npc = SacredMasters.keeperFor(other);
			helper.assertTrue(RealmSeat.shownName(server, other).equals(RealmSeat.seatRealm(server, npcSeat.npc().id())), "An NPC keeper's too (the Lists' row)");
			helper.assertTrue(RealmSeat.riteArc(0) == 0 && RealmSeat.riteArc(RealmSeat.RITE_TICKS) == RealmSeat.RING_POINTS
					&& RealmSeat.riteArc(RealmSeat.RITE_TICKS / 2) == RealmSeat.RING_POINTS / 2 && RealmSeat.riteArc(RealmSeat.RITE_TICKS * 3) == RealmSeat.RING_POINTS,
					"The rite's ring: none lit at its start, half at its half, whole at its end");
			for (String id : new String[] {"sacred_masters", "taking_a_seat", "keeper_powers"}) {
				Codex.Entry page = Codex.entry(id);
				helper.assertTrue(page != null && page.unlocks().equals(Codex.entry("corpse_realms").unlocks()), "The Codex's " + id + " page, unlocked as the Astral pages are");
			}
		} finally {
			putBack(server, planets, kept);
			letGo(List.of(keeper, stranger));
		}
		helper.succeed();
	}

	/**
	 * A keeper's powers and the land (the brief §8.9; Checkpoint G's technical review, B2): with spellGriefing off, a power's mark on the ground
	 * is only for a while (HeavenSpells' temporary blocks, given back); with it on, for good.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aKeepersPowersMarkTheLandOnlyWithGriefing(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		MinecraftServer server = level.getServer();
		net.minecraft.world.level.GameRules.BooleanValue rule = server.getGameRules().getRule(ModGameRules.SPELL_GRIEFING);
		boolean was = rule.get();
		ServerPlayer caster = cultivator(level, "land-caster", Realm.SACRED_VESSEL, Stage.EARLY);
		BlockPos off = helper.absolutePos(new BlockPos(1, 1, 1)), on = helper.absolutePos(new BlockPos(3, 1, 1));
		net.minecraft.world.level.block.state.BlockState cracked = net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
		try {
			level.setBlock(off, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			level.setBlock(on, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			rule.set(false, server);
			KeeperPowers.landTo(level, caster, off, cracked, null);
			helper.assertTrue(level.getBlockState(off).is(net.minecraft.world.level.block.Blocks.STONE) || HeavenSpells.isTemporary(level, off),
					"spellGriefing off: the land unchanged, or changed only for a while");
			rule.set(true, server);
			KeeperPowers.landTo(level, caster, on, cracked, null);
			helper.assertTrue(level.getBlockState(on).is(net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS) && !HeavenSpells.isTemporary(level, on),
					"spellGriefing on: changed for good");
		} finally {
			rule.set(was, server);
			letGo(List.of(caster));
		}
		helper.succeed();
	}

	/**
	 * A keeper's quake (G2d): a ring strikes and tosses a creature in it, not one inside it, nor a player while PvP is off; an NPC keeper picks
	 * its powers in turn, one at a time, at its pace.
	 */
	@GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 600)
	public void aKeepersQuakeAndAnNpcKeepersTurns(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		MinecraftServer server = helper.getLevel().getServer();
		ServerLevel realms = server.getLevel(ModDimensions.CORPSE_REALMS);
		AstralPlanets.Corpse c = seated(planets, 0);
		Map<Integer, net.minecraft.nbt.CompoundTag> kept = keepSeats(server, c);
		ServerPlayer caster = cultivator(realms, "quake-caster", Realm.SACRED_VESSEL, Stage.EARLY);
		ServerPlayer bystander = cultivator(realms, "quake-bystander", Realm.FOUR_AXIS, Stage.EARLY);
		List<net.minecraft.world.entity.Entity> made = new java.util.ArrayList<>();
		boolean pvp = server.isPvpAllowed();
		try {
			KeeperPowers.clear();
			SacredKeepers.clear();
			RealmSeat.Seat s = RealmSeat.seat(server, c);
			BlockPos centre = keptHall(realms, c, s, SacredMasters.Archetype.JUDGE);
			Vec3 at = Vec3.atBottomCenterOf(centre.offset(0, 0, 4)); // (in the realm's square: the hall's own void spot)
			net.minecraft.world.entity.animal.Pig ringed = net.minecraft.world.entity.EntityType.PIG.create(realms), inside = net.minecraft.world.entity.EntityType.PIG.create(realms);
			ringed.moveTo(at.x + 6, at.y, at.z);
			inside.moveTo(at.x + 1, at.y, at.z);
			realms.addFreshEntity(ringed);
			realms.addFreshEntity(inside);
			made.add(ringed);
			made.add(inside);
			caster.teleportTo(realms, at.x - 2, at.y, at.z, 0, 0);
			bystander.teleportTo(realms, at.x, at.y, at.z + 6, 0, 0);
			server.setPvpAllowed(false);
			float ringedBefore = ringed.getHealth(), insideBefore = inside.getHealth(), playerBefore = bystander.getHealth();
			KeeperPowers.quakeRing(realms, caster, at, 4, 8, 1);
			helper.assertTrue(ringed.getHealth() < ringedBefore && ringed.getDeltaMovement().y > 0, "A creature in the ring struck and tossed");
			helper.assertTrue(inside.getHealth() == insideBefore, "...not one inside it");
			helper.assertTrue(bystander.getHealth() == playerBefore, "...nor a player with PvP off");
			// An NPC keeper's turns: the white strike first, then nothing till its pace allows, then the next ready one.
			CultivatorNpc keeper = SacredKeepers.arrive(realms, c, s, s.seatBlock, null);
			made.add(keeper);
			keeper.moveTo(at.x + 8, at.y, at.z);
			Ability first = KeeperPowers.npcUse(realms, c, s, keeper, ringed);
			helper.assertTrue(first == Ability.WHITE_STRIKE, "Near its foe: the white strike first (" + first + ")");
			helper.assertTrue(KeeperPowers.npcUse(realms, c, s, keeper, ringed) == null, "...then nothing till its pace allows");
			KeeperPowers.npcRested(keeper.getUUID());
			Ability second = KeeperPowers.npcUse(realms, c, s, keeper, ringed);
			helper.assertTrue(second == Ability.REALM_QUAKE, "...then the quake, the strike cooling (" + second + ")");
		} finally {
			server.setPvpAllowed(pvp);
			for (net.minecraft.world.entity.Entity e : made) if (e != null && !e.isRemoved()) e.discard();
			KeeperPowers.clear();
			SacredKeepers.clear();
			putBack(server, planets, kept);
			letGo(List.of(caster, bystander));
		}
		helper.succeed();
	}

	/** True names: one for each realm of a catalog, none alike, by seed, two words of our own; and each Seat's place well in on its land, clear of its gate. */
	@GameTest(template = EMPTY_STRUCTURE)
	public void trueNamesAndTheSeatsPlaces(GameTestHelper helper) {
		AstralPlanets planets = catalog();
		Set<String> names = new HashSet<>();
		for (AstralPlanets.Corpse c : planets.corpses()) {
			String name = RealmSeat.trueName(c);
			helper.assertTrue(name.split(" ").length == 2 && !name.contains("Cedar") && !name.contains("Painting") && !name.equals(c.name()),
					c.name() + "'s true name, two words of our own (" + name + ")");
			helper.assertTrue(names.add(name), "No two alike (" + name + ")");
			helper.assertTrue(name.equals(RealmSeat.trueName(c)), "...the same each time");
			if (!SacredMasters.hasSeat(c)) continue;
			long started = System.nanoTime();
			int[] at = RealmSeat.place(c);
			long ms = (System.nanoTime() - started) / 1_000_000;
			DefyingTheHeavens.LOGGER.info("[DTH-SEAT] {} ({}, {} long): its Seat at {} {}, found in {} ms", c.name(), c.kind().getId(), c.landLength(), at[0], at[1], ms);
			int[] gate = CorpseLand.gate(c);
			double fromGate = Math.hypot(at[0] - gate[0], at[1] - gate[2]);
			helper.assertTrue(CorpseLand.at(at[0], at[1]) == c && CorpseLand.depth(c, at[0], at[1]) >= 40 && (fromGate >= 300 || java.util.Arrays.equals(at, CorpseLand.heart(c))),
					c.name() + "'s Seat well in on its land, clear of its gate (" + CorpseLand.depth(c, at[0], at[1]) + " in, " + fromGate + " from it)");
			helper.assertTrue(RealmSeat.place(c) == at, "...found once");
		}
		helper.succeed();
	}
}
