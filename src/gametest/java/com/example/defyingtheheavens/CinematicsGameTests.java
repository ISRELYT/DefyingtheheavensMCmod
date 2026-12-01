package com.example.defyingtheheavens;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The breakthrough cinematics' server side (Cinematics, the VFX plan's step B1, 2026-11-21): which version a breakthrough plays; the
 * record of those seen, kept with the player by path; played in every game, with or without the dev flag (since step B2's end); and
 * the hold: the player kept where they sat and harmed by nothing that can be warded off, let go when its length is up, on a skip or at
 * their death; at the blast the hostile mobs near thrown back unharmed. The two that throw mobs about run in a batch of their own, so no
 * other test's mobs are within their reach.
 */
public class CinematicsGameTests implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE)
	public void whichVersionABreakthroughPlays(GameTestHelper helper) {
		Realm hb = Realm.HEAVENLY_BEING;
		Cinematics.Version later = Cinematics.SHORT_READY ? Cinematics.Version.SHORT : Cinematics.Version.FULL;
		helper.assertTrue(Cinematics.versionFor(hb, Stage.EARLY, Cinematics.Pref.FULL, false) == Cinematics.Version.FULL,
				"Into Heavenly Being the first time by a path: the full version");
		helper.assertTrue(Cinematics.versionFor(hb, Stage.EARLY, Cinematics.Pref.FULL, true) == later,
				"...seen before: the short one once it is made (until then the full)");
		helper.assertTrue(Cinematics.versionFor(hb, Stage.EARLY, Cinematics.Pref.SHORT, false) == later, "...asked for short: the same");
		helper.assertTrue(Cinematics.versionFor(hb, Stage.EARLY, Cinematics.Pref.OFF, false) == null, "...turned off: none");
		helper.assertTrue(Cinematics.versionFor(hb, Stage.MID, Cinematics.Pref.FULL, false) == null
				&& Cinematics.versionFor(hb, Stage.GRAND_PERFECTION, Cinematics.Pref.FULL, false) == null, "A new stage within a realm: none");
		helper.assertTrue(Cinematics.versionFor(Realm.CORE_FORMATION, Stage.EARLY, Cinematics.Pref.FULL, false) == null,
				"A realm without a cinematic yet: none (its old burst)");
		helper.succeed();
	}

	/**
	 * A survived tribulation's storm is let go by the film that follows (TribulationManager#stormRelease; B4's gate, round 2: no test held
	 * the short's numbers): held into the full film's stillness, held briefly into the short's, thinned at once with none; and gone well
	 * before each version's pillar (the full film's at world 360, the short's at 120).
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aSurvivedStormIsLetGoByTheFilmThatFollows(GameTestHelper helper) {
		int[] full = TribulationManager.stormRelease(Cinematics.Version.FULL), shortOne = TribulationManager.stormRelease(Cinematics.Version.SHORT),
				none = TribulationManager.stormRelease(null);
		helper.assertTrue(full[0] == 90 && full[1] == 150, "The full film: held 90 world ticks, thinned over 150 (" + full[0] + ", " + full[1] + ")");
		helper.assertTrue(shortOne[0] == 15 && shortOne[1] == 45, "The short: held 15, thinned over 45 (" + shortOne[0] + ", " + shortOne[1] + ")");
		helper.assertTrue(none[0] == 0 && none[1] == 40, "No film: thinned over 40 at once (" + none[0] + ", " + none[1] + ")");
		int pillarFull = CinematicTimes.ticks(CinematicTimes.of(Realm.HEAVENLY_BEING).of(true).pillar()),
				pillarShort = CinematicTimes.ticks(CinematicTimes.of(Realm.HEAVENLY_BEING).of(false).pillar());
		helper.assertTrue(full[0] + full[1] < pillarFull && shortOne[0] + shortOne[1] < pillarShort,
				"...each gone before its version's pillar (" + (full[0] + full[1]) + " < " + pillarFull + ", " + (shortOne[0] + shortOne[1]) + " < " + pillarShort + ")");
		helper.succeed();
	}

	/**
	 * A film's music, dropped by the sound engine, is begun again only as CinematicTimes#musicBegunAgain says (B3's gate, round 2): never a
	 * piece the engine didn't hold (the volume at nothing), nor one it still holds, nor its own end on a film running behind; once, and
	 * with more than 40 film ticks of its cue to run, or a quarter of a short version's cut cue (B4's gate, round 1). The heavenly being's
	 * first piece is cued from film 0 to 246: 18.45 s at the pace; the short's second from 80 to 146.
	 */
	@GameTest(template = EMPTY_STRUCTURE)
	public void aFilmsMusicIsBegunAgainOnlyWhenTheEngineDroppedIt(GameTestHelper helper) {
		helper.assertTrue(CinematicTimes.musicBegunAgain(true, false, false, 100, 0, 246, 7_500),
				"Held, then dropped (F3+T) halfway through: begun again");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(false, false, false, 100, 0, 246, 75),
				"Never held (its volume at nothing: the engine never keeps it): not begun again");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(true, true, false, 100, 0, 246, 7_500), "Still held: not begun again");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(true, false, true, 100, 0, 246, 7_500), "Begun again once already: not again");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(true, false, false, 206, 0, 246, 7_500),
				"With 40 film ticks of its cue left or fewer: not begun again");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(true, false, false, 150, 0, 246, 18_000),
				"Its own 18 s played out while the film ran behind (a slow server, at film 150): its own end, not begun again");
		helper.assertTrue(CinematicTimes.musicBegunAgain(true, false, false, 150, 0, 246, 15_000),
				"...but dropped after 15 s of it, at film 150: begun again");
		helper.assertTrue(CinematicTimes.musicBegunAgain(true, false, false, 120, 80, 146, 3_000),
				"The short's second piece dropped at its tick 120, 26 film ticks of its cut cue left: begun again (a quarter of 66 is 16)");
		helper.assertTrue(!CinematicTimes.musicBegunAgain(true, false, false, 131, 80, 146, 3_800),
				"...but not with 15 left");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void theSeenRecordIsKeptByPath(GameTestHelper helper) {
		String heaven = Cinematics.key(TwoPaths.Path.HEAVEN, Realm.HEAVENLY_BEING), ghost = Cinematics.key(TwoPaths.Path.GHOST, Realm.HEAVENLY_BEING);
		PlayerCultivation c = new PlayerCultivation();
		helper.assertTrue(!c.hasSeenCinematic(heaven), "A new cultivator has seen none");
		c.markCinematicSeen(heaven);
		PlayerCultivation loaded = PlayerCultivation.load(c.save());
		helper.assertTrue(loaded.hasSeenCinematic(heaven), "One seen is remembered through a save and a load");
		helper.assertTrue(!loaded.hasSeenCinematic(ghost), "...by its path: the same realm by another path is still new");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void aRealBreakthroughPlaysItsFilmWithOrWithoutTheDevFlag(GameTestHelper helper) {
		boolean command = helper.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("breakthroughfx") != null;
		helper.assertTrue(command == DevTools.ENABLED, "/breakthroughfx is there exactly when the dev flag is on (flag: " + DevTools.ENABLED + ")");
		List<ServerPlayer> made = new ArrayList<>();
		try {
			ServerPlayer p = player(helper, made);
			boolean flourished = Cinematics.onBreakthrough(p, Realm.HEAVENLY_BEING, Stage.MID, TwoPaths.Path.HEAVEN);
			helper.assertTrue(flourished && !Cinematics.isPlaying(p),
					"A new stage within the realm: its stage flourish (step B4) in place of the old burst, nothing held, no camera taken");
			helper.assertTrue(!Cinematics.onBreakthrough(p, Realm.CORE_FORMATION, Stage.MID, TwoPaths.Path.HEAVEN) && !Cinematics.isPlaying(p),
					"...and in a realm with no film yet, the old burst still");
			boolean played = Cinematics.onBreakthrough(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN);
			helper.assertTrue(played && Cinematics.isPlaying(p),
					"A breakthrough into Heavenly Being plays its cinematic in every game since step B2 (flag: " + DevTools.ENABLED + ")");
			helper.succeed();
		} finally {
			leave(made);
		}
	}

	/**
	 * The stage flourish (step B4) with films Off, and over a film (B4's gate, round 1: neither tested): with films Off a new stage still
	 * has its flourish and a realm's first stage no film; a new stage reached while a film of theirs plays leaves that film as it was, with
	 * neither a flourish nor the old burst over it.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics")
	public void aStageFlourishPlaysWithFilmsOffAndNeverOverAFilm(GameTestHelper helper) {
		List<ServerPlayer> made = new ArrayList<>();
		try {
			ServerPlayer p = player(helper, made);
			Cinematics.setPref(p.getUUID(), Cinematics.Pref.OFF);
			helper.assertTrue(Cinematics.onBreakthrough(p, Realm.HEAVENLY_BEING, Stage.LATE, TwoPaths.Path.HEAVEN) && !Cinematics.isPlaying(p),
					"Films Off: a new stage still has its flourish (the brief §6.10), nothing held");
			helper.assertTrue(!Cinematics.onBreakthrough(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN) && !Cinematics.isPlaying(p),
					"...and a realm's first stage no film: the old burst");
			Cinematics.setPref(p.getUUID(), Cinematics.Pref.SHORT);
			Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.SHORT, 11L);
			long began = Cinematics.startedAt(p);
			helper.assertTrue(Cinematics.onBreakthrough(p, Realm.HEAVENLY_BEING, Stage.MID, TwoPaths.Path.HEAVEN),
					"A new stage while their film plays: the film marks it, and no old burst is drawn over it");
			helper.assertTrue(Cinematics.isPlaying(p) && Cinematics.startedAt(p) == began, "...the film playing on as it was");
			Cinematics.end(p.server, p.getUUID(), "skipped");
			helper.succeed();
		} finally {
			leave(made);
		}
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics")
	public void theBlastThrowsHostilesBackUnharmed(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Vec3 at = helper.absoluteVec(new Vec3(2.5, 2, 2.5));
		helper.setBlock(new BlockPos(5, 1, 2), Blocks.STONE);
		helper.setBlock(new BlockPos(2, 1, 5), Blocks.STONE);
		Spider spider = helper.spawn(EntityType.SPIDER, new BlockPos(5, 2, 2));
		Cow cow = helper.spawn(EntityType.COW, new BlockPos(2, 2, 5));
		try {
			float health = spider.getHealth();
			Vec3 cowWas = cow.getDeltaMovement();
			List<Mob> thrown = Cinematics.throwBack(level, at);
			Vec3 push = spider.getDeltaMovement(), away = spider.position().subtract(at).multiply(1, 0, 1).normalize();
			helper.assertTrue(thrown.contains(spider) && !thrown.contains(cow), "The hostile mob near is thrown back; the cow isn't");
			helper.assertTrue(push.x * away.x + push.z * away.z > 1.5 && push.y > 0, "...away from the player, hard (" + push + ")");
			helper.assertTrue(cow.getDeltaMovement().equals(cowWas), "...the cow left as it was");
			helper.assertTrue(spider.isAlive() && spider.getHealth() == health, "...and the spider unharmed");
			helper.succeed();
		} finally {
			spider.discard();
			cow.discard();
			helper.setBlock(new BlockPos(5, 1, 2), Blocks.AIR);
			helper.setBlock(new BlockPos(2, 1, 5), Blocks.AIR);
		}
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics", timeoutTicks = 900)
	public void theHoldKeepsThePlayerUnharmedAndLetsGo(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<ServerPlayer> made = new ArrayList<>();
		ServerPlayer p = player(helper, made);
		Vec3 at = p.position();
		// The short timing to wait less (240 film ticks: 360 of the world's at CinematicTimes.PACE 1.5, so "still held" at 333 is the pace
		// working: unpaced it would be over at 242); the server holds either the same way.
		int length = CinematicTimes.ticks(CinematicTimes.of(Realm.HEAVENLY_BEING).of(false).length());
		guarded(made, () -> {
			Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.SHORT, 7L);
			helper.assertTrue(Cinematics.isPlaying(p), "It plays");
			float health = p.getHealth();
			p.hurt(level.damageSources().generic(), 6);
			helper.assertTrue(p.getHealth() == health, "Held, the player is harmed by nothing that can be warded off");
			p.hurt(level.damageSources().fellOutOfWorld(), 2);
			helper.assertTrue(p.getHealth() < health, "...but the void still harms them");
			p.setHealth(p.getMaxHealth());
			p.teleportTo(at.x + 3, at.y, at.z); // pushed off where they sat
		});
		helper.startSequence()
				.thenExecuteAfter(3, () -> guarded(made, () ->
						helper.assertTrue(p.position().distanceTo(at) < 0.6, "...and put back where they sat (" + p.position().distanceTo(at) + " off)")))
				.thenExecuteAfter(length - 30, () -> guarded(made, () -> helper.assertTrue(Cinematics.isPlaying(p), "Still held just short of its length")))
				// Past its length the server waits for the client's word that its film ran out (step B3): a test player sends none.
				.thenExecuteAfter(40, () -> guarded(made, () -> {
					helper.assertTrue(Cinematics.isPlaying(p), "Past its length, still held: no word yet from the player's client");
					Cinematics.clientDone(p.getUUID());
				}))
				.thenExecuteAfter(2, () -> guarded(made, () -> {
					helper.assertTrue(!Cinematics.isPlaying(p), "Let go once its client says its film ran out");
					Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.SHORT, 10L);
				}))
				// No word at all: the server's own clock lets go END_CAP ticks on (no client can keep itself held longer).
				.thenExecuteAfter(length + Cinematics.END_GRACE + Cinematics.END_CAP - 5, () -> guarded(made, () ->
						helper.assertTrue(Cinematics.isPlaying(p), "With no word, still held just short of the cap")))
				.thenExecuteAfter(10, () -> guarded(made, () -> {
					helper.assertTrue(!Cinematics.isPlaying(p), "...and let go at the cap by the server's clock");
					Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.FULL, 8L);
					Cinematics.end(p.server, p.getUUID(), "skipped");
					helper.assertTrue(!Cinematics.isPlaying(p), "Let go at once on a skip");
					Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.FULL, 9L);
					p.kill();
					helper.assertTrue(!Cinematics.isPlaying(p), "Let go at their death");
				}))
				.thenExecute(() -> leave(made))
				.thenSucceed();
	}

	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics")
	public void theHeldActOnNothing(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<ServerPlayer> made = new ArrayList<>();
		helper.setBlock(new BlockPos(2, 1, 4), Blocks.STONE);
		Cow cow = helper.spawn(EntityType.COW, new BlockPos(2, 2, 4));
		try {
			ServerPlayer p = player(helper, made);
			BlockPos block = helper.absolutePos(new BlockPos(2, 1, 2));
			boolean[] ran = {false};
			ModPackets.unlessHeld(level.getServer(), p, () -> ran[0] = true);
			helper.assertTrue(ran[0], "Not held, what a player sends to act is done");
			Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.FULL, 3L);
			helper.assertTrue(AttackEntityCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND, cow, null) == InteractionResult.FAIL,
					"Held, they strike no blow");
			helper.assertTrue(AttackBlockCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND, block, Direction.UP) == InteractionResult.FAIL,
					"...hit no block");
			helper.assertTrue(UseItemCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND).getResult() == InteractionResult.FAIL,
					"...use nothing");
			helper.assertTrue(UseBlockCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.atCenterOf(block), Direction.UP, block, false)) == InteractionResult.FAIL, "...use no block, place nothing");
			helper.assertTrue(UseEntityCallback.EVENT.invoker().interact(p, level, InteractionHand.MAIN_HAND, cow, null) == InteractionResult.FAIL,
					"...use no creature");
			helper.assertTrue(!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, p, block, level.getBlockState(block), null),
					"...break no block");
			ran[0] = false;
			ModPackets.unlessHeld(level.getServer(), p, () -> ran[0] = true);
			helper.assertTrue(!ran[0], "...and what they send to act (a cast, an ability, a strike, a breakthrough) is dropped");
			helper.succeed();
		} finally {
			leave(made);
			cow.discard();
			helper.setBlock(new BlockPos(2, 1, 4), Blocks.AIR);
		}
	}

	/**
	 * Under a roof, the pillar carves a shaft to the sky as it strikes (BreakthroughShaft; the user's ask, 2026-11-22): five blocks wide,
	 * what holds something left standing, the roof past its edge whole. With the gamerule off, or water over the roof or beside its
	 * middle, there is none. A barrier's cell stands in the light, the rock under it taken.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics", timeoutTicks = 300)
	public void underARoofThePillarCarvesAShaftToTheSky(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<ServerPlayer> made = new ArrayList<>();
		ServerPlayer p = player(helper, made);
		// In the middle of the test's ground, so the roof stays inside it.
		helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
		BlockPos feet = helper.absolutePos(new BlockPos(4, 2, 4));
		p.moveTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0, 0);
		clearOverhead(level, feet, 64);
		// A roof of stone five over their feet, seven wide, a chest set in it beside the middle.
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) level.setBlockAndUpdate(feet.offset(dx, 5, dz), Blocks.STONE.defaultBlockState());
		}
		level.setBlockAndUpdate(feet.offset(1, 5, 0), Blocks.CHEST.defaultBlockState());
		int pillar = CinematicTimes.ticks(CinematicTimes.of(Realm.HEAVENLY_BEING).of(false).pillar());
		var rule = level.getGameRules().getRule(ModGameRules.BREAKTHROUGH_CARVES);
		guarded(made, () -> {
			rule.set(false, level.getServer());
			helper.assertTrue(BreakthroughShaft.plan(level, p, p.position()) == null, "With breakthroughCarves off, no shaft");
			rule.set(true, level.getServer());
			level.setBlockAndUpdate(feet.offset(0, 6, 0), Blocks.WATER.defaultBlockState());
			helper.assertTrue(BreakthroughShaft.plan(level, p, p.position()) == null, "Water over the roof: no shaft (the cave never floods)");
			level.setBlockAndUpdate(feet.offset(0, 6, 0), Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(feet.offset(0, 5, 1), Blocks.WATER.defaultBlockState());
			helper.assertTrue(BreakthroughShaft.plan(level, p, p.position()) == null, "Water beside the roof's middle: no shaft");
			level.setBlockAndUpdate(feet.offset(0, 5, 1), Blocks.STONE.defaultBlockState());
			Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.SHORT, 11L);
			helper.assertTrue(Cinematics.shaftOver(p), "Under the roof a shaft is planned (" + BreakthroughShaft.lastRefusal + ")");
			helper.assertTrue(level.getBlockState(feet.offset(0, 5, 0)).is(Blocks.STONE), "...not carved before the pillar strikes");
		});
		helper.startSequence()
				.thenExecuteAfter(pillar + 10, () -> guarded(made, () -> {
					helper.assertTrue(level.getBlockState(feet.offset(0, 5, 0)).isAir() && level.getBlockState(feet.offset(2, 5, 1)).isAir()
							&& level.getBlockState(feet.offset(-1, 5, -2)).isAir(), "The pillar carved the roof open over them, five blocks wide");
					helper.assertTrue(level.getBlockState(feet.offset(1, 5, 0)).is(Blocks.CHEST), "...leaving what holds something standing");
					helper.assertTrue(level.getBlockState(feet.offset(3, 5, 0)).is(Blocks.STONE) && level.getBlockState(feet.offset(2, 5, 2)).is(Blocks.STONE),
							"...and the roof past its edge whole");
					// A barrier's cell over the rock: planned and carved here in one tick (a lone cell goes on a random tick).
					level.setBlockAndUpdate(feet.offset(0, 5, 0), Blocks.STONE.defaultBlockState());
					level.setBlock(feet.offset(0, 6, 0), ModBlocks.SECT_BARRIER.defaultBlockState(), 2);
					BreakthroughShaft again = BreakthroughShaft.plan(level, p, p.position());
					helper.assertTrue(again != null, "A barrier's cell over the rock: still a shaft (" + BreakthroughShaft.lastRefusal + ")");
					while (!again.carve(level, p)) {}
					helper.assertTrue(level.getBlockState(feet.offset(0, 5, 0)).isAir() && level.getBlockState(feet.offset(0, 6, 0)).is(ModBlocks.SECT_BARRIER),
							"...the rock taken, the barrier's cell left standing");
					level.setBlock(feet.offset(0, 6, 0), Blocks.AIR.defaultBlockState(), 2);
					// A block floating far over them (an island high in the Upper Realm's sky) is no roof: never bored through.
					level.setBlock(feet.offset(0, 60, 0), Blocks.STONE.defaultBlockState(), 2);
					helper.assertTrue(BreakthroughShaft.plan(level, p, p.position()) == null, "Stone 60 blocks over them is the sky's: no shaft");
					level.setBlock(feet.offset(0, 60, 0), Blocks.AIR.defaultBlockState(), 2);
				}))
				.thenExecute(() -> leave(made))
				.thenSucceed();
	}

	/**
	 * A shaft begun is carved whole however its film ends (BreakthroughShaft#begun, Cinematics#end): a skip in the moment it opens in
	 * never leaves it half-open.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "cinematics", timeoutTicks = 300)
	public void aShaftBegunIsCarvedWholeWhenItsFilmEnds(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<ServerPlayer> made = new ArrayList<>();
		ServerPlayer p = player(helper, made);
		BlockPos feet = p.blockPosition();
		clearOverhead(level, feet, 90);
		// A roof 80 blocks thick over them, one column wide: at 12 layers a tick its shaft takes 7 ticks to carve.
		for (int dy = 5; dy < 85; dy++) level.setBlock(feet.above(dy), Blocks.STONE.defaultBlockState(), 2);
		int pillar = CinematicTimes.ticks(CinematicTimes.of(Realm.HEAVENLY_BEING).of(false).pillar());
		guarded(made, () -> {
			Cinematics.start(p, Realm.HEAVENLY_BEING, Stage.EARLY, TwoPaths.Path.HEAVEN, Cinematics.Version.SHORT, 12L);
			helper.assertTrue(Cinematics.shaftOver(p), "Under the stone a shaft is planned (" + BreakthroughShaft.lastRefusal + ")");
		});
		helper.startSequence()
				.thenExecuteAfter(pillar + 2, () -> guarded(made, () -> {
					helper.assertTrue(level.getBlockState(feet.above(5)).isAir() && level.getBlockState(feet.above(84)).is(Blocks.STONE),
							"The pillar struck: its shaft begun, not yet carved to the top");
					Cinematics.end(level.getServer(), p.getUUID(), "a skip");
					helper.assertTrue(level.getBlockState(feet.above(84)).isAir(), "Its film ended: the rest of the shaft carved at once");
				}))
				.thenExecute(() -> {
					for (int dy = 5; dy < 85; dy++) level.setBlock(feet.above(dy), Blocks.AIR.defaultBlockState(), 2);
					leave(made);
				})
				.thenSucceed();
	}

	/**
	 * The ground over {@code feet}, up to {@code up} blocks and two each way (a shaft's width), kept clear of other tests' leftovers. The
	 * game-test world persists, and their raised formations and live sects stand where they were left, far above the ground each test
	 * clears for itself, where a shaft's column may meet one. (The coordinator's run, 2026-11-22: no shaft was planned under 80 blocks of
	 * stone, and it passed when run again.) Every formation whose sphere or shell reaches the column is taken away, and every sect whose
	 * grounds hold it is ended.
	 */
	private static void clearOverhead(ServerLevel level, BlockPos feet, int up) {
		FormationData formations = FormationData.get(level);
		for (Formation formation : new ArrayList<>(formations.all())) {
			if (reaches(feet, up, pos -> formation.encloses(pos) || formation.isNearShell(pos, 3))) formations.remove(formation.id);
		}
		for (Sect sect : SectData.get(level.getServer()).all()) {
			if (!sect.extinct && sect.dimension == level.dimension() && reaches(feet, up, sect.bounds::isInside)) sect.extinct = true;
		}
		// The world's own water or lava beside or over the column (an aquifer the test's tall stack passes through: B3's round 2 build,
		// "the middle stops under stone at y -32: a liquid over it or beside it") set to stone, three each way, so the shaft's rule against
		// letting a liquid in (rightly) stops nothing here. The tests that want a liquid there place their own after this.
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		for (int dy = 0; dy <= up + 1; dy++) {
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					at.set(feet.getX() + dx, feet.getY() + dy, feet.getZ() + dz);
					if (!level.getFluidState(at).isEmpty()) level.setBlock(at, Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
				}
			}
		}
	}

	/** Whether {@code test} holds anywhere in the column over {@code feet}, up to {@code up} and two each way. */
	private static boolean reaches(BlockPos feet, int up, java.util.function.Predicate<BlockPos> test) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = 0; dy <= up; dy += 2) if (test.test(feet.offset(dx, dy, dz))) return true;
			}
		}
		return false;
	}

	/** A survival player on the player list (the hold looks them up there), standing at (2, 2, 2) on stone. */
	private static ServerPlayer player(GameTestHelper helper, List<ServerPlayer> made) {
		ServerPlayer p = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "cinematic")) {
			@Override
			public boolean isCreative() {
				return false;
			}
		};
		helper.getLevel().getServer().getPlayerList().placeNewPlayer(new Connection(PacketFlow.SERVERBOUND), p);
		made.add(p);
		p.setGameMode(GameType.SURVIVAL);
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
		BlockPos at = helper.absolutePos(new BlockPos(2, 2, 2));
		p.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
		p.setOnGround(true);
		return p;
	}

	/** A step that, failing, still takes its players off the list (and so lets any hold of theirs go). */
	private static void guarded(List<ServerPlayer> made, Runnable step) {
		try {
			step.run();
		} catch (RuntimeException | AssertionError e) {
			leave(made);
			throw e;
		}
	}

	private static void leave(List<ServerPlayer> made) {
		for (ServerPlayer p : made) {
			Cinematics.end(p.server, p.getUUID(), "the test ended");
			if (p.server.getPlayerList().getPlayer(p.getUUID()) == p) p.server.getPlayerList().remove(p);
		}
		made.clear();
	}
}
