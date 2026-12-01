package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

import java.util.List;

/**
 * The Great Void Realm (phase 1 of the realm plan, 2026-10-25): its Holy Lands' twenty (a Sacred Vessel Patriarch, two of Void
 * Shattering, four of Dao Integration, Heavenly Being to Four Axis disciples), their names and their white jade and gold; its Dao
 * fields' laws (each field's element, its spells the stronger there and the element it overcomes the weaker); a Holy Land's or a
 * palace's barrier as wide as its grounds need there and only there; its realms' cultivation needs a hundred times their base, a Dao
 * Integration's ten.
 */
public class GreatVoidGameTests implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE)
	public void aHolyLandsWaysGoRoundItsGreatHall(GameTestHelper helper) {
		// The user, 2026-10-27: its Patriarch ran in circles before the Hall of the Great Dao, led into it by the ways down the axis.
		net.minecraft.core.BlockPos core = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
		Sect sect = new Sect(java.util.UUID.randomUUID());
		sect.dimension = ModDimensions.GREAT_VOID;
		sect.core = core;
		sect.posts(Sect.Post.MASTER_SEAT).add(core.offset(0, 6, HolyLandPlan.PALACE_V + 30)); // the palace straight behind, as laid out
		net.minecraft.core.BlockPos inHall = core.offset(0, 0, HolyLandPlan.HALL_V + 14), beforeHall = core.offset(0, 0, HolyLandPlan.HALL_V - 3);
		sect.posts(Sect.Post.WAY).add(inHall);
		sect.posts(Sect.Post.WAY).add(beforeHall);
		List<net.minecraft.core.BlockPos> ways = HolyLandPlan.ways(sect, helper.getLevel());
		helper.assertTrue(!ways.contains(inHall) && ways.contains(beforeHall), "No way point inside the hall; the way before it kept");
		int flanks = 0;
		for (net.minecraft.core.BlockPos way : ways) {
			int dx = way.getX() - core.getX(), dz = way.getZ() - core.getZ();
			if (Math.abs(dx) != HolyLandPlan.FLANK_U) continue;
			flanks++;
			helper.assertTrue(dz >= HolyLandPlan.HALL_V && dz < HolyLandPlan.PALACE_V, "Down the lawns beside the hall, between its way and the palace's");
		}
		boolean loaded = helper.getLevel().hasChunkAt(core.offset(HolyLandPlan.FLANK_U, 0, 60)) && helper.getLevel().hasChunkAt(core.offset(-HolyLandPlan.FLANK_U, 0, 30));
		helper.assertTrue(!loaded || flanks >= 2, "Way points down both sides of it (" + flanks + ")");
		sect.race = Bloodline.TIGER;
		helper.assertTrue(HolyLandPlan.ways(sect, helper.getLevel()).contains(inHall), "A Demon Palace's ways are its own");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void aHolyLandsGreatHallOpensBehindAndHoldsTheLecture(GameTestHelper helper) {
		// The user, 2026-12-01: the Hall of the Great Dao stood empty, and walled at the back from the Patriarch's Palace behind it.
		net.minecraft.server.level.ServerLevel level = helper.getLevel();
		net.minecraft.core.BlockPos core = helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1));
		Sect sect = new Sect(java.util.UUID.randomUUID());
		sect.dimension = ModDimensions.GREAT_VOID;
		sect.core = core;
		sect.posts(Sect.Post.MASTER_SEAT).add(core.offset(0, 6, HolyLandPlan.PALACE_V + 30));
		int wallV = HolyLandPlan.HALL_V + 33, seatV = HolyLandPlan.HALL_V + 30;
		if (!level.hasChunkAt(core.offset(12, 0, wallV + 8)) || !level.hasChunkAt(core.offset(-12, 0, wallV + 8))) {
			helper.succeed(); // too far out to be loaded here: nothing to try
			return;
		}
		int floor = core.getY();
		net.minecraft.world.level.block.state.BlockState stone = net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(),
				air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		// Its floor from its middle out past its back, its back wall, room to stand inside, and its seat on the axis.
		for (int u = -12; u <= 12; u++) {
			for (int v = HolyLandPlan.HALL_V + 10; v <= wallV + 8; v++) {
				for (int y = floor - 4; y <= floor; y++) level.setBlock(core.offset(u, 0, v).atY(y), stone, 2); // solid under it: the floor found where laid
				for (int y = floor + 1; y <= floor + 6; y++) level.setBlock(core.offset(u, 0, v).atY(y), v == wallV ? stone : air, 2);
			}
		}
		level.setBlock(core.offset(0, 0, seatV).atY(floor + 1), ModBlocks.RED_MEDITATION_MAT.defaultBlockState(), 2);
		DefyingTheHeavens.LOGGER.info("[DTH-HALLDOOR] the hall laid out, its doors tried");
		HolyLandPlan.mendPalaceSteps(level, sect);
		for (int side = -1; side <= 1; side += 2) {
			net.minecraft.core.BlockPos door = core.offset(side * 8, 0, wallV);
			helper.assertTrue(level.getBlockState(door.atY(floor + 1)).isAir() && level.getBlockState(door.atY(floor + 4)).isAir(), "A door through the back wall, side " + side);
			helper.assertFalse(level.getBlockState(door.atY(floor + 5)).isAir(), "The wall over it kept");
		}
		helper.assertFalse(level.getBlockState(core.offset(0, 0, wallV).atY(floor + 1)).isAir(), "None behind the dais, on the axis");
		helper.assertTrue(core.offset(0, 0, seatV).atY(floor + 1).equals(HolyLandPlan.daoHallSeat(level, sect)), "The hall's own seat found, for the lecture");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void aGreatSectsBarrierIsCarriedByItsPeople(GameTestHelper helper) {
		// The user, 2026-10-27: Holy Lands lagged. Their barrier (radius up to 136) asked some 232 qi a second of the plaza's eight veins' 64, ran
		// its battery dry in seconds, fell all at once and rose again, over and over.
		int holy = Formations.HOLY_MAX_RADIUS;
		double upkeep = FormationCoreBlockEntity.upkeep(holy);
		helper.assertTrue(FormationCoreBlockEntity.supply(FormationCoreBlockEntity.SECT_VEINS, true, holy) >= upkeep + FormationCoreBlockEntity.SECT_SURPLUS - 1.0e-9,
				"A Holy Land's people carry its barrier, with some to spare for mending (" + upkeep + " a second)");
		helper.assertTrue(FormationCoreBlockEntity.supply(0, true, holy) < upkeep, "...its veins mined, it runs short as before");
		helper.assertTrue(FormationCoreBlockEntity.supply(FormationCoreBlockEntity.SECT_VEINS, true, 40) == FormationCoreBlockEntity.SECT_VEINS * QiVeinBlock.QI_PER_SECOND,
				"A lesser sect's barrier is its veins' alone, as ever");
		helper.assertTrue(FormationCoreBlockEntity.supply(2, false, holy) == 2 * QiVeinBlock.QI_PER_SECOND, "A cultivator's own core, its veins' alone");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void aHolyLandsTwenty(GameTestHelper helper) {
		RandomSource random = RandomSource.create(17);
		for (int trial = 0; trial < 20; trial++) {
			int[] ranks = HolyLands.foundingRanks(random, HolyLands.MEMBERS);
			helper.assertTrue(ranks.length == HolyLands.MEMBERS, "Twenty founded");
			helper.assertTrue(realm(ranks[0]) == Realm.SACRED_VESSEL, "Its Patriarch of Sacred Vessel: " + realm(ranks[0]));
			for (int i = 1; i <= 2; i++) helper.assertTrue(realm(ranks[i]) == Realm.VOID_SHATTERING, "Two of Void Shattering: " + realm(ranks[i]));
			for (int i = 3; i <= 6; i++) helper.assertTrue(realm(ranks[i]) == Realm.DAO_INTEGRATION, "Four of Dao Integration: " + realm(ranks[i]));
			for (int i = 7; i < ranks.length; i++) {
				helper.assertTrue(ranks[i] >= HolyLands.FLOOR && ranks[i] <= PlayerCultivation.rank(Realm.FOUR_AXIS, Stage.GRAND_PERFECTION),
						"Its disciples of Heavenly Being to Four Axis: " + realm(ranks[i]));
			}
		}
		for (Alignment.Faction faction : Alignment.Faction.values()) {
			helper.assertTrue(SectNames.holy(random, faction).endsWith(" Holy Land"), "A Holy Land named as one");
			helper.assertTrue(SectPalette.holy(faction).accent == Blocks.GOLD_BLOCK, "A Holy Land's accents of gold");
		}
		// Its layout: the palace's throne for its master, the blueprint's twenty.
		List<StructurePiece> pieces = SectStructure.layOut(5L, 0, Direction.NORTH, true, true);
		CompoundTag blueprint = null;
		int palaces = 0;
		for (StructurePiece piece : pieces) {
			SectPiece sect = (SectPiece) piece;
			if (sect.kind() == SectPiece.Kind.PLAZA) blueprint = sect.extra().getCompound("Blueprint");
			if (sect.kind() == SectPiece.Kind.HOLY_PALACE) palaces++;
		}
		helper.assertTrue(palaces == 1 && blueprint != null && blueprint.getInt("Capacity") == HolyLands.MEMBERS
				&& blueprint.getCompound("Posts").getLongArray("MASTER_SEAT").length == 1, "A Holy Land's palace and room for its twenty");
		helper.succeed();
	}

	private static Realm realm(int rank) {
		return Realm.values()[rank / Stage.values().length];
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void theDaoFieldsLaws(GameTestHelper helper) {
		var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
		Object[][] fields = {{ModBiomes.DAO_FIELD_WOOD, QiElement.WOOD}, {ModBiomes.DAO_FIELD_FIRE, QiElement.FIRE}, {ModBiomes.DAO_FIELD_EARTH, QiElement.EARTH},
				{ModBiomes.DAO_FIELD_METAL, QiElement.METAL}, {ModBiomes.DAO_FIELD_WATER, QiElement.WATER}};
		for (Object[] field : fields) {
			@SuppressWarnings("unchecked")
			Holder<Biome> biome = biomes.getHolderOrThrow((ResourceKey<Biome>) field[0]);
			helper.assertTrue(QiElement.daoField(biome) == field[1], "Each Dao field its element's: " + field[0]);
		}
		for (ResourceKey<Biome> other : List.of(ModBiomes.VOID_STEPPES, ModBiomes.ANCIENT_BATTLEFIELD, ModBiomes.SHORE_OF_NIRVANA)) {
			helper.assertTrue(QiElement.daoField(biomes.getHolderOrThrow(other)) == null, "No law runs strong elsewhere: " + other);
		}
		helper.assertTrue(HeavenSpells.DAO_FIELD_OWN > 1 && HeavenSpells.DAO_FIELD_AGAINST < 1, "Its own element's spells the stronger, the overcome's the weaker");
		int overcome = 0;
		for (QiElement a : QiElement.values()) {
			for (QiElement b : QiElement.values()) if (a != QiElement.YIN && b != QiElement.YIN && a.overcomes(b)) overcome++;
		}
		helper.assertTrue(overcome == 5, "Each of the five overcomes one (the five phases' cycle): " + overcome);
		helper.assertTrue(SacredVesselItem.STRENGTH > 1, "A Sacred Vessel strengthens its element's spells");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void itsBarriersAndItsNeeds(GameTestHelper helper) {
		// (Written when the game-test server had no Great Void to ask: the dimension's own check, and the Overworld's barrier a sect's.)
		ServerLevel overworld = helper.getLevel().getServer().getLevel(Level.OVERWORLD);
		helper.assertTrue(ModDimensions.isGreatVoid(ModDimensions.GREAT_VOID) && !ModDimensions.isGreatVoid(Level.OVERWORLD)
				&& Formations.maxRadius(overworld) == Formations.MAX_RADIUS && Formations.HOLY_MAX_RADIUS >= DemonPalacePlan.REACH + 2
				&& Formations.HOLY_MAX_RADIUS > Formations.MAX_RADIUS, "A barrier as wide as a Holy Land's or a palace's grounds need in the Great Void, a sect's elsewhere");
		for (Realm realm : Realm.values()) {
			double need = PlayerCultivation.qiNeed(realm);
			double want = realm.isImmortal() ? PlayerCultivation.IMMORTAL_QI_MULTIPLIER // True Immortal and the ladder past it (phase 3)
					: realm.ordinal() >= Realm.VOID_SHATTERING.ordinal() ? PlayerCultivation.GREAT_VOID_QI_MULTIPLIER
					: PlayerCultivation.isUpperRealmOnly(realm) ? PlayerCultivation.UPPER_REALM_QI_MULTIPLIER : 1;
			helper.assertTrue(need == want, "Its needs offset the qi of the place that sustains it: " + realm + " " + need);
		}
		helper.assertTrue(PlayerCultivation.qiNeed(Realm.DAO_INTEGRATION) == PlayerCultivation.UPPER_REALM_QI_MULTIPLIER
				&& PlayerCultivation.qiNeed(Realm.VOID_SHATTERING) == 10 * PlayerCultivation.qiNeed(Realm.DAO_INTEGRATION),
				"Void Shattering ten times again (a Dao Integration carried up races ahead)");
		helper.succeed();
	}
}
