package com.example.defyingtheheavens;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.function.Supplier;

public final class CultivationManager {
	/** The client's mirror of its own player's cultivation; the client sets this, the server never reads it. */
	public static Supplier<PlayerCultivation> clientMirror = PlayerCultivation::new;

	/**
	 * The cultivation {@code player} has now: their own, or, while their soul is in another's body (Possession), the body's (its
	 * realm, qi, abilities and spells are theirs to use, and meditating cultivates it). One whose own body is held answers as a mortal
	 * with nothing (Possession#sealed): the soul in it plays their record, and nothing of it may be reckoned twice.
	 */
	public static PlayerCultivation get(ServerPlayer player) {
		PlayerCultivation body = Possession.borrowed(player);
		if (body != null) return body;
		// (In their clone it is their own, played at the clone's strength: Clones#strength.)
		if (Possession.isHeld(player.getUUID())) return Possession.sealed();
		// A soul held in a puppet, or playing it: its own cultivation dormant in it (PuppetPlayers; the puppet is all it has).
		if (PuppetPlayers.isBound(player)) return Possession.sealed();
		return own(player);
	}

	/** {@code player}'s own record, whatever body their soul is in: what Soul Projection reckons the soul by (its realm, pool, tether). */
	public static PlayerCultivation own(ServerPlayer player) {
		return own(player.server, player.getUUID());
	}

	/** The own record of the player {@code id}, online or not. */
	public static PlayerCultivation own(MinecraftServer server, java.util.UUID id) {
		return CultivationSavedData.forServer(server).getOrCreate(id);
	}

	/** For code that runs on both sides (items): the server's record, or on the client the synced mirror of the local player. */
	public static PlayerCultivation forPlayer(Player player) {
		return player instanceof ServerPlayer serverPlayer ? get(serverPlayer) : clientMirror.get();
	}

	public static void markDirty(MinecraftServer server) {
		CultivationSavedData.forServer(server).setDirty();
	}

	public static void sync(ServerPlayer player) {
		if (Possession.isHeld(player.getUUID())) return; // a held body's owner: their screen keeps what it last showed of them
		if (PuppetPlayers.isBound(player)) return; // a soul in a puppet: likewise (PuppetPlayers)
		ModPackets.sendSync(player, get(player), MeditationManager.isMeditating(player.getUUID()));
	}

	/** Called after any change to realm/stage: stats, save flag, client sync. */
	public static void refresh(ServerPlayer player) {
		CultivationStats.apply(player, get(player));
		markDirty(player.server);
		sync(player);
	}

	/**
	 * Breakthrough button: no longer an instant rank-up, it starts the tribulation of the path whose qi is drawn in
	 * (TwoPaths#cultivatesGhost): the Heavenly Tribulation, or the ghost path's, the Netherworld's (the dead's only one).
	 */
	public static void tryBreakthrough(ServerPlayer player) {
		// A soul summoned to a Master's Hall (SeatSummons): its body sits elsewhere; no tribulation for a soul nothing can strike (Checkpoint G).
		if (SeatSummons.isSummoned(player)) return;
		// A clone breaks through to nothing (Clones): its realm is its maker's, sitting in the main body.
		if (Clones.inClone(player)) {
			player.displayClientMessage(Component.translatable(ModLang.MSG_CLONE_CANNOT), true);
			return;
		}
		if (TwoPaths.cultivatesGhost(get(player))) {
			TribulationManager.startGhost(player);
			return;
		}
		if (TwoPaths.cultivatesDemon(get(player))) { // the Demon Path's, the heavens' own, the harder (DemonPath)
			TribulationManager.startDemon(player);
			return;
		}
		if (TwoPaths.cultivatesBody(get(player))) { // the Body Path's: the heavens' lightning on the flesh (BodyPath)
			TribulationManager.startBody(player);
			return;
		}
		if (GhostSystem.isGhost(player)) { // a mortal's ghost: no path to break through on
			player.displayClientMessage(Component.translatable(ModLang.MSG_GHOST_CANNOT), true);
			return;
		}
		TribulationManager.start(player);
	}

	/** Abilities tab switch. Only abilities the player's realm has awakened can be switched. */
	public static void toggleAbility(ServerPlayer player, int index) {
		Ability ability = Ability.byIndex(index);
		PlayerCultivation c = get(player);
		if (ability == null || !ability.isUnlocked(c)) return;
		if (SeatSummons.isSummoned(player)) return; // a soul summoned to a Master's Hall: its abilities sit with its body (Checkpoint G)
		// Soul Projection is an act: its switch sends the soul out, or calls it home (the switch shows where it is).
		if (ability == Ability.SOUL_PROJECTION) {
			SoulProjection.toggle(player);
			return;
		}
		// So are detonating the golden core (asked twice) and tearing space open (into the Spatial Gap, or out of it).
		if (ability == Ability.CORE_DETONATION) {
			CoreDetonation.toggle(player);
			return;
		}
		if (ability == Ability.SPATIAL_TEAR) {
			SpatialTrialHandler.tear(player);
			return;
		}
		// And the clone (Clones): split one off, go into it or back, or (sneaking, near the other body) draw it back in.
		if (ability == Ability.CLONE) {
			Clones.act(player);
			return;
		}
		// The dead's own possession (GhostPossession): into the body looked at, or out of the one it is in.
		if (ability == Ability.GHOST_POSSESSION) {
			GhostPossession.act(player);
			return;
		}
		// One's natal treasure called to one's hand (NatalTreasures#recall).
		if (ability == Ability.NATAL_RECALL) {
			NatalTreasures.recall(player);
			return;
		}
		// The races' acts (RaceGifts): a tiger's roar, a fox's illusion.
		if (ability == Ability.TIGERS_ROAR) {
			RaceGifts.roar(player);
			return;
		}
		if (ability == Ability.ILLUSION) {
			RaceGifts.illusion(player);
			return;
		}
		// And one's small world (SmallWorlds): its door opened or closed, or, inside it, the way out.
		if (ability == Ability.SMALL_WORLD) {
			SmallWorlds.toggle(player);
			return;
		}
		// And one's sleeve (Sleeves): a place in it offered to the one looked at, or (sneaking) everyone in it let out.
		if (ability == Ability.SLEEVE) {
			Sleeves.act(player);
			return;
		}
		// And a corpse realm's keeper's powers at home (KeeperPowers, Part G's G2d).
		if (KeeperPowers.isPower(ability)) {
			KeeperPowers.act(player, ability);
			return;
		}
		// And the Body Path's techniques (BodyTechniques): its acts done for vigor, Blood Frenzy switched on or off.
		if (BodyTechniques.isTechnique(ability)) {
			BodyTechniques.act(player, ability);
			return;
		}
		c.setAbilityEnabled(ability, !c.isAbilityEnabled(ability));
		markDirty(player.server);
		sync(player);
		// Pressure starts or lifts at once, not at the next scan; and those let up off (TalkSystem's release) are pressed anew.
		if (ability == Ability.REALM_SUPPRESS) {
			RealmSuppressSystem.forgetReleases(player);
			RealmSuppressSystem.refreshNow();
		}
		// Opening or closing Qi Sense changes which projected souls this player perceives: the tracker re-asks at once.
		if (ability == Ability.QI_SENSE) SoulProjection.refreshTracking(player);
		// The other form taken, or the true one again, for all to see at once.
		if (ability == Ability.FORM_SHIFT) TwoPaths.shifted(player);
		// One's lifespan set alight, or put out (refused with too few years left).
		if (ability == Ability.BURN_LIFESPAN) BurnLifespan.toggled(player);
		// One's immortal essence lit, or put out (refused on too little of it).
		if (ability == Ability.IMMORTAL_ESSENCE) ImmortalEssence.toggled(player);
		// A Law's domain unfurled (any other folded away: PlayerCultivation#setAbilityEnabled), or folded (refused on too little essence).
		if (ability.law() != null) LawDomains.toggled(player, ability);
	}

	/**
	 * The ability wheel editor (Abilities tab): put an ability in a slot, or empty it ({@code index} -1). Only awakened
	 * abilities can be placed; an unknown slot or ability (a client with a different list) is ignored.
	 */
	public static void setWheelSlot(ServerPlayer player, int slot, int index) {
		PlayerCultivation c = get(player);
		Ability ability = index < 0 ? null : Ability.byIndex(index);
		if (slot < 0 || slot >= PlayerCultivation.WHEEL_SLOTS || index >= 0 && (ability == null || !ability.isUnlocked(c))) return;
		c.setWheelSlot(slot, ability);
		markDirty(player.server);
		sync(player);
	}

	/**
	 * The ability wheel: select an ability for the Use Selected Ability key, or select none ({@code index} -1). Only an awakened
	 * ability can be selected; an unknown one is ignored.
	 */
	public static void selectAbility(ServerPlayer player, int index) {
		PlayerCultivation c = get(player);
		Ability ability = index < 0 ? null : Ability.byIndex(index);
		if (index >= 0 && (ability == null || !ability.isUnlocked(c))) return;
		c.setSelectedAbility(ability);
		markDirty(player.server);
		sync(player);
	}

	private CultivationManager() {}
}
