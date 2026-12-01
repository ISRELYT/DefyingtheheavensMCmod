package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.Ability;
import com.example.defyingtheheavens.Alignment;
import com.example.defyingtheheavens.ArtifactGrade;
import com.example.defyingtheheavens.ArtifactKind;
import com.example.defyingtheheavens.Artifacts;
import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.ClothingStyle;
import com.example.defyingtheheavens.ClothingTier;
import com.example.defyingtheheavens.Codex;
import com.example.defyingtheheavens.CodexMap;
import com.example.defyingtheheavens.CraftMastery;
import com.example.defyingtheheavens.CultivationMethod;
import com.example.defyingtheheavens.GatheringFormations;
import com.example.defyingtheheavens.GhostMethod;
import com.example.defyingtheheavens.Spell;
import com.example.defyingtheheavens.ModBlocks;
import com.example.defyingtheheavens.StorageFormations;
import com.example.defyingtheheavens.NpcTitle;
import net.minecraft.world.item.ArmorItem;
import com.example.defyingtheheavens.ModEntities;
import com.example.defyingtheheavens.ModEffects;
import com.example.defyingtheheavens.ModItems;
import com.example.defyingtheheavens.Technique;
import com.example.defyingtheheavens.ModLang;
import com.example.defyingtheheavens.MortalStage;
import com.example.defyingtheheavens.NpcLines;
import com.example.defyingtheheavens.PillGrade;
import com.example.defyingtheheavens.QiElement;
import com.example.defyingtheheavens.Realm;
import com.example.defyingtheheavens.Stage;
import com.example.defyingtheheavens.PlayerCultivation;
import com.example.defyingtheheavens.StatPoints;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

public class ModEnglishLangProvider extends FabricLanguageProvider {
	/** What every Law domain's description ends with (LawDomains): its cost, one at a time, when it folds away. */
	private static final String DOMAIN_TAIL = " Burns immortal essence: a full pool lasts %2$s s. One domain at a time; it folds away when the pool runs dry, "
			+ "and when you die or log out.";

	public ModEnglishLangProvider(FabricDataOutput output) {
		super(output, "en_us");
	}

	@Override
	public void generateTranslations(TranslationBuilder t) {
		// The heaven methods' names, lore and spells (generated from their spec sheet)
		HeavenLangText.add(t);
		// Items
		t.add(ModItems.CULTIVATION_FRUIT, "Cultivation Fruit");
		t.add(ModBlocks.CULTIVATION_FRUIT, "Cultivation Fruit");
		t.add("item.defying-the-heavens.cultivation_fruit.age", "Age: %s years");
		t.add("item.defying-the-heavens.cultivation_fruit.gain", "Eat for up to %s unrefined qi");
		t.add("item.defying-the-heavens.cultivation_fruit.picked", "Harvested: no longer ages");
		t.add("item.defying-the-heavens.cultivation_fruit.full", "Inventory full.");
		t.add(ModBlocks.MEDITATION_MAT, "Meditation Mat");
		t.add("gui.defying-the-heavens.baubles", "Baubles");
		t.add("config.jade.plugin_defying-the-heavens.fruit_age", "Fruit and Herb Age"); // Jade's toggle for the fruit-age tooltip
		t.add(ModBlocks.RED_MEDITATION_MAT, "Red Silk Meditation Mat");
		t.add(ModBlocks.SPIRIT_PEDESTAL, "Spirit Pedestal");
		t.add(ModLang.PEDESTAL_TOOLTIP, "Holds a fruit or herb to aid meditation");
		t.add(ModItems.GINSENG, "Ginseng");
		t.add(ModBlocks.GINSENG, "Ginseng");
		t.add(ModItems.SPIRIT_GINSENG, "Spirit Ginseng");
		t.add(ModBlocks.SPIRIT_GINSENG, "Spirit Ginseng");
		t.add(ModItems.PEACH_PIT, "Peach Pit");
		t.add(ModBlocks.SPIRIT_PEACH_SAPLING, "Spirit Peach Sapling");
		t.add(ModBlocks.SPIRIT_PEACH_LEAVES, "Spirit Peach Leaves");
		t.add(ModBlocks.SPIRIT_PEACH_HEART, "Spirit Peach Heart");
		t.add(ModLang.PEACH_PIT_TOOLTIP, "Plant it in soil to grow a Spirit Peach Tree");
		t.add(ModLang.PEACH_NEED_CORE, "Only a Golden Core can feed the tree qi.");
		t.add(ModLang.PEACH_NOT_ENOUGH, "Not enough qi (next year costs %s).");
		t.add(ModLang.PEACH_MAX, "Max age: 10,000 years.");
		t.add(ModLang.PEACH_FED, "-%s qi: the tree grows %s years (now %s).");
		t.add(ModLang.GINSENG_INGREDIENT, "Alchemy ingredient");
		t.add(ModLang.GINSENG_HARVESTED, "Harvested: no longer ages");
		t.add(ModLang.GINSENG_FULL, "Inventory full.");
		t.add(ModItems.GINSENG_SEEDS, "Ginseng Seeds");
		t.add(ModItems.SPIRIT_GINSENG_SEEDS, "Spirit Ginseng Seeds");
		t.add(ModLang.GINSENG_SEEDS_TOOLTIP, "Plant in soil. Grown at %s years; drops seeds when dug up");
		t.add(ModLang.GINSENG_NEED_CORE, "Only a Golden Core can feed herbs qi.");
		t.add(ModLang.GINSENG_NOT_ENOUGH, "Not enough qi (next year costs %s).");
		t.add(ModLang.GINSENG_MAX, "Max age: 10,000 years.");
		t.add(ModLang.GINSENG_FED, "-%s qi: the herb grows %s years (now %s).");
		t.add(ModLang.FRUIT_PEDESTAL_TOOLTIP, "On a pedestal: +%s%% meditation speed nearby");
		t.add(ModItems.RING_OF_POWER, "Ring of Power");
		t.add(ModLang.RING_OF_POWER_TOOLTIP, "Worn: +%s cultivation/s while meditating");
		t.add(ModItems.RING_OF_TRANSCENDENCE, "Ring of Transcendence");
		t.add(ModLang.RING_OF_TRANSCENDENCE_TOOLTIP, "When worn: Heavenly Tribulation damage x%s");

		// Entities
		t.add(ModEntities.TRIBULATION_LIGHTNING, "Tribulation Lightning");
		t.add(ModEntities.INNER_BODY, "Meditating Body");
		t.add(ModEntities.HEART_DEMON, "Heart Demon");
		t.add(ModEntities.SOUL_BODY, "Body");
		t.add(ModEntities.SOUL_VESSEL, "Seized Body");
		t.add(ModBlocks.SOUL_CRYSTAL, "Soul Crystal");
		// The rest, named (the bug sweep of 2026-10-27: a death message falls back on the harm's own name when its caster is gone, and
		// these showed as raw keys there and wherever else an entity is named).
		t.add(ModEntities.TRIBULATION_CLOUD, "Tribulation Cloud");
		t.add(ModEntities.SPELL_PROJECTILE, "Art");
		t.add(ModEntities.SPELL_FIELD, "Art Field");
		t.add(ModEntities.SPELL_CONSTRUCT, "Art Construct");
		t.add(ModEntities.SPELL_BLOCK, "Art Block");
		t.add(ModEntities.EARTH_GOLEM, "Earth Golem");
		t.add(ModEntities.PUPPET_HUMANOID, "Humanoid Puppet");
		t.add(ModEntities.PUPPET_BEE, "Bee Puppet");
		t.add(ModEntities.SWORD_SPIRIT, "Sword Spirit");
		t.add(ModEntities.COLOSSUS, "Legend Made Vast");
		t.add(ModEntities.DIRT_TIDE, "Dirt Tide");
		t.add(ModEntities.SPATIAL_TEAR, "Spatial Tear");

		// Blocks
		t.add(ModBlocks.SPATIAL_RIFT, "Spatial Rift");
		t.add(ModBlocks.YELLOW_SPRINGS_RIFT, "Yellow Springs Rift");
		t.add(ModBlocks.WHEEL_OF_REINCARNATION, "Wheel of Reincarnation");
		t.add(ModBlocks.IMMORTAL_GATE_LIGHT, "Light of the Immortal Gate");
		t.add(ModBlocks.JADE_STONE, "Jade Stone");
		t.add(ModBlocks.JADE_ORE, "Jade Ore");
		t.add(ModBlocks.DEEPSLATE_JADE_ORE, "Deepslate Jade Ore");
		t.add(ModItems.JADE, "Jade");
		t.add(ModBlocks.WHITE_BLOSSOM_LEAVES, "White Blossom Leaves");
		t.add(ModBlocks.BLUE_SPIRIT_LOG, "Blue Spirit Log");
		t.add(ModBlocks.BLUE_SPIRIT_WOOD, "Blue Spirit Wood");
		t.add(ModBlocks.BLUE_SPIRIT_PLANKS, "Blue Spirit Planks");

		// The Jade Firmament's (the Upper Realm's) biomes and the Spatial Gap
		t.add(ModLang.biomeKey("dense_qi_peaks"), "Dense Qi Peaks");
		t.add(ModLang.biomeKey("spirit_forest"), "Spirit Forest");
		t.add(ModLang.biomeKey("peach_blossom_sanctuary"), "Peach Blossom Sanctuary");
		t.add(ModLang.biomeKey("thunder_peaks"), "Thunder Peaks");
		t.add(ModLang.biomeKey("ancient_sword_graveyard"), "Ancient Sword Graveyard");
		t.add(ModLang.biomeKey("spatial_gap"), "Spatial Gap");
		// The Great Void Realm's lands, and the Void Breach
		t.add(ModLang.biomeKey("void_steppes"), "Void Steppes");
		t.add(ModLang.biomeKey("dao_field_wood"), "Dao Field of Wood");
		t.add(ModLang.biomeKey("dao_field_fire"), "Dao Field of Fire");
		t.add(ModLang.biomeKey("dao_field_earth"), "Dao Field of Earth");
		t.add(ModLang.biomeKey("dao_field_metal"), "Dao Field of Metal");
		t.add(ModLang.biomeKey("dao_field_water"), "Dao Field of Water");
		t.add(ModLang.biomeKey("ancient_battlefield"), "Ancient Battlefield");
		t.add(ModLang.biomeKey("shore_of_nirvana"), "Shore of Nirvana");
		t.add(ModLang.biomeKey("void_breach"), "Void Breach");
		t.add(ModLang.biomeKey("blood_ring"), "Blood Ring");
		// The Immortal Realm's (phase 2, 2026-10-25), and the Gate's passage
		t.add(ModLang.biomeKey("jade_peaks"), "Jade Peaks");
		t.add(ModLang.biomeKey("immortal_gardens"), "Immortal Gardens");
		t.add(ModLang.biomeKey("chaos_frontier"), "Chaos Frontier");
		t.add(ModLang.biomeKey("celestial_heights"), "Celestial Heights");
		t.add(ModLang.biomeKey("jade_capital"), "Jade Capital");
		t.add(ModLang.biomeKey("immortal_passage"), "Immortal Gate");
		t.add(ModLang.biomeKey("inner_realm"), "Inner Realm");
		// The Netherworld's biomes, and the Soul River
		t.add(ModLang.biomeKey("yellow_springs"), "Yellow Springs");
		t.add(ModLang.biomeKey("fields_of_the_other_shore"), "Fields of the Other Shore");
		t.add(ModLang.biomeKey("bone_wastes"), "Bone Wastes");
		t.add(ModLang.biomeKey("nine_nether_peaks"), "Nine Nether Peaks");
		t.add(ModLang.biomeKey("soul_river"), "Soul River");
		t.add(ModBlocks.RED_SPIDER_LILY, "Red Spider Lily");
		t.add(ModLang.MSG_HEAVENS_BLIND, "The heavens cannot see you here.");
		t.add(ModLang.MSG_GATE_PROTECTED, "The Ghost Gate's ground is not yours to change.");
		t.add(ModLang.MSG_WHEEL_LIVING, "The Wheel turns only for the dead.");
		t.add(ModLang.MSG_ARRIVE_NETHERWORLD, "The Netherworld. Its yin seeps into the living: leave before it fills you.");
		t.add(ModLang.MSG_ARRIVE_NETHER, "The river sets you down in the Nether.");
		t.add(ModLang.MSG_RIVER_ASCEND, "Up the Soul River: keep to its flow for %s seconds.");
		t.add(ModLang.MSG_RIVER_DESCEND, "Down the Soul River: keep to its flow for %s seconds.");
		t.add(ModLang.MSG_RIVER_ABYSS, "The abyss gives you to the Soul River: keep to its flow for %s seconds.");
		t.add(ModLang.MSG_RIVER_RESTART, "Back on the Soul River: keep to its flow for %s seconds.");
		t.add(ModLang.MSG_RIVER_SCATTERED_UP, "Your soul scattered, and gathered again at the Nether's gate.");
		t.add(ModLang.MSG_RIVER_SCATTERED_DOWN, "Your soul scattered: the river spat you out into the Nether.");
		t.add(ModLang.MSG_RIVER_COOLDOWN, "Your soul is still unsettled from the river. Wait %s seconds.");
		t.add(ModLang.HUD_RIVER, "The Soul River  %s s");
		t.add(ModLang.HUD_RIVER_STRAY, "Back into the flow!");
		t.add(ModLang.DEATH_SOUL_SCATTER, "%1$s's soul scattered on the Soul River");
		t.add(ModLang.DEATH_SOUL_SCATTER + ".player", "%1$s's soul scattered on the Soul River while fighting %2$s");
		t.add(ModLang.DEATH_JUDGE_GAZE, "%1$s met the gaze of the Chief Judge of the Netherworld");
		t.add(ModLang.DEATH_JUDGE_GAZE + ".player", "%1$s met the gaze of the Chief Judge of the Netherworld while fighting %2$s");
		t.add(ModLang.MSG_JUDGE_WARNING, "The Chief Judge's eye has turned on you. Look away!");
		t.add(ModLang.MSG_JUDGE_STRIPPED, "The Chief Judge's gaze unmade you: you are back at Qi Refining Early.");
		t.add(ModLang.MSG_JUDGE_MORTAL, "The Chief Judge's gaze unmade you.");
		t.add(ModLang.DEATH_GHOSTLY, "%1$s was torn at by the dead");
		t.add(ModLang.DEATH_GHOSTLY + ".player", "%1$s was torn at by the dead %2$s");
		// The heaven methods' qi (ModDamageTypes#qi)
		String death = "death.attack." + com.example.defyingtheheavens.DefyingTheHeavens.MOD_ID + ".qi_";
		t.add(death + "wood", "%1$s was strangled by living wood");
		t.add(death + "wood.player", "%1$s was strangled by %2$s's wood qi");
		t.add(death + "water", "%1$s was drowned in qi-born water");
		t.add(death + "water.player", "%1$s was drowned in %2$s's water qi");
		t.add(death + "fire", "%1$s was burnt away by fire qi");
		t.add(death + "fire.player", "%1$s was burnt away by %2$s's fire qi");
		t.add(death + "earth", "%1$s was crushed beneath earth qi");
		t.add(death + "earth.player", "%1$s was crushed beneath %2$s's earth qi");
		t.add(death + "metal", "%1$s was cut down by metal qi");
		t.add(death + "metal.player", "%1$s was cut down by %2$s's metal qi");
		// The spells of both paths' heaven-and-demon qi (ModDamageTypes#heavenDemon)
		t.add(ModLang.DEATH_HEAVEN_DEMON, "%1$s was torn apart by heaven's light and a demon's qi");
		t.add(ModLang.DEATH_HEAVEN_DEMON + ".player", "%1$s was torn apart by %2$s's heaven and demon qi");
		t.add(ModLang.GAMERULE_AFTER_DEATH, "The dead go to the Netherworld");
		t.add(ModLang.GAMERULE_AFTER_DEATH + ".description", "Players who die wake at the Ghost Gate as ghosts, and return to life at the Wheel of Reincarnation.");
		t.add(ModLang.MSG_GHOST_WAKE, "You are dead. The Wheel of Reincarnation, across the bridge, will return you to life.");
		t.add(ModLang.MSG_LINGER_RISE_SOUL, "Your body is dead, but your nascent soul flees it. The Netherworld pulls at you: about %s seconds before it takes you down. Right-click someone a realm or more below you, or a body of the dead, to take that body and hold out longer.");
		t.add(ModLang.MSG_LINGER_RISE_GHOST, "You step out of your body as one of the dead. The ghost path is the Netherworld's own: it calls you home slowly, in about %s seconds.");
		t.add(ModLang.MSG_LINGER_WANING, "The Netherworld's pull grows strong: %s seconds left among the living.");
		t.add(ModLang.MSG_LINGER_PULLED, "The Netherworld's pull drags you down. You stand before the Ghost Gate, one of the dead.");
		t.add(ModLang.MSG_LINGER_STRUCK, "Struck down, your soul is torn from the living world.");
		t.add(ModLang.MSG_LINGER_NO_PROJECTION, "Your soul is already out of its body, and has none to leave behind.");
		t.add(ModLang.MSG_YIN_OVERTAKEN, "The yin overtakes you: you walk on among the dead.");
		t.add(ModLang.MSG_BELONGINGS_LEFT, "What you carried stays behind at the Wheel.");
		t.add(ModLang.MSG_GHOST_KING, "You are a Ghost King: you can touch the world again, and cross to the living.");
		t.add(ModLang.MSG_GHOST_KING_LOST, "You are no longer a Ghost King.");
		t.add(ModLang.JOURNAL_GHOST_KING, "A Ghost King");
		t.add(ModLang.JOURNAL_GHOST_KING_TEXT, "Dead, with my ghost path at Core Formation, I am a Ghost King. My hands are my own again, and the "
				+ "Soul River carries me down to the world of the living, unseen but by those who see souls.");
		t.add(ModLang.MSG_GHOST_DISPERSED, "You scatter...");
		t.add(ModLang.MSG_GHOST_REFORMED, "You gather yourself again at the Ghost Gate.");
		t.add(ModLang.MSG_GHOST_CANNOT, "The dead can't do that.");
		t.add(ModLang.MSG_WHEEL_TURNS, "The Wheel of Reincarnation turns for you...");
		t.add(ModLang.MSG_WHEEL_HARDCORE, "Your thread of life has been cut.");
		t.add(ModLang.MSG_REVIVED, "You wake, alive.");
		t.add(ModLang.MSG_YIN_HALF, "The yin has half filled you.");
		t.add(ModLang.MSG_YIN_THREE_QUARTERS, "The yin creeps toward your heart.");
		t.add(ModLang.MSG_YIN_NEAR, "The yin has nearly filled you: leave, or burn a Yang Fire Talisman!");
		t.add(ModLang.MSG_YIN_CLEANSED, "The yang fire burns away %s%% of the yin (%s%% left).");
		t.add(ModLang.MSG_YIN_NONE, "There is no yin in you to burn away.");
		t.add(ModLang.YIN_LINE, "Yin corruption: %s%%");
		t.add(ModLang.YIN_EBBING, "Yin corruption: %s%% (ebbing)");
		t.add(ModLang.YIN_HELD, "Yin corruption: %s%% (held still, %s s)");
		t.add(ModLang.GHOST_QI_HERE, "Ghostly qi here: %s");
		t.add(ModLang.GHOST_QI_TEEMING, "teeming x%s (an ancient battlefield's dead)");
		t.add(ModLang.GHOST_QI_DENSE, "dense x%s");
		t.add(ModLang.GHOST_QI_PEAKS, "dense x%s (Nine Nether Peaks)");
		t.add(ModLang.GHOST_QI_THIN, "thin x%s");
		t.add(ModLang.GHOST_QI_FAINT, "faint x%s");
		t.add(ModLang.HUD_GHOST_QI_LABEL, "Ghost Qi");
		t.add(ModLang.HUD_YIN_CORRUPTION_LABEL, "Yin Corruption");
		t.add(ModLang.HUD_PULL_LABEL, "Netherworld's Pull");
		t.add(ModLang.HUD_PERCENT, "%s%%");
		t.add(ModItems.YANG_FIRE_TALISMAN, "Yang Fire Talisman");
		t.add(ModLang.TOOLTIP_YANG_FIRE_TALISMAN, "Burn it to drive a third of the Netherworld's yin out of your body");
		t.add(ModLang.DEATH_SPATIAL_PRESSURE, "%1$s was crushed by spatial pressure");
		t.add(ModLang.DEATH_SPATIAL_PRESSURE + ".player", "%1$s was crushed by spatial pressure while fighting %2$s");
		t.add(ModLang.DEATH_CHAOS_STORM, "%1$s was unmade by the chaos storm");
		t.add(ModLang.DEATH_CHAOS_STORM + ".player", "%1$s was unmade by the chaos storm while fighting %2$s");
		t.add(ModLang.DEATH_SPATIAL_STORM, "%1$s was struck down by a spatial storm");
		t.add(ModLang.DEATH_SPATIAL_STORM + ".player", "%1$s was struck down by a spatial storm while fighting %2$s");
		t.add(ModLang.DEATH_SOUL_SEVERED, "%1$s's nascent soul was severed from their body");
		t.add(ModLang.DEATH_SOUL_SEVERED + ".player", "%1$s's nascent soul was severed from their body by %2$s");
		t.add(ModLang.DEATH_SOUL_WENT_ON, "%1$s's soul was pushed out of a puppet by its copy");
		t.add(ModLang.DEATH_SOUL_WENT_ON + ".player", "%1$s's soul was pushed out of %2$s's puppet by its copy");
		t.add(ModLang.DEATH_SOUL_LEFT_PUPPET, "%1$s's soul left a puppet");
		t.add(ModLang.DEATH_SOUL_LEFT_PUPPET + ".player", "%1$s's soul left %2$s's puppet");
		t.add(ModLang.DEATH_SOUL_INTO_PUPPET, "%1$s gave up their body, their soul gone into a puppet");
		t.add(ModLang.DEATH_SOUL_INTO_PUPPET + ".player", "%1$s gave up their body to %2$s's puppet");
		t.add(ModLang.DEATH_OLD_AGE, "%1$s's years ran out");
		t.add(ModLang.DEATH_OLD_AGE + ".player", "%1$s's years ran out");
		t.add(ModLang.DEATH_SOUL_SEIZED, "%1$s's body was seized by %2$s's nascent soul");
		t.add(ModLang.DEATH_SOUL_SEIZED + ".item", "%1$s's body was seized by %2$s's nascent soul");
		t.add(ModLang.DEATH_SOUL_SEIZED + ".player", "%1$s's body was seized by %2$s's nascent soul");

		// Spatial Gap, Realm Suppression and portals
		t.add(ModLang.MSG_ARRIVE_UPPER, "The Jade Firmament. Its dense qi makes cultivation %sx faster.");
		t.add(ModLang.MSG_SUPPRESSED, "The lower realm suppresses you to %s.");
		t.add(ModLang.MSG_RESTORED, "Suppression lifted: %s.");
		t.add(ModLang.MSG_REALM_LOCKED, "Past %s, only the Jade Firmament and the realms above it can hold you.");
		t.add(ModLang.MSG_IMMORTAL_REALM_LOCKED, "Only the Immortal Realm can hold a breakthrough into %s: go up through the Immortal Gate.");
		t.add(ModLang.MSG_PORTAL_BLOCKED, "The laws of this realm reject the portal.");
		t.add(ModLang.SUPPRESSED, "Realm Suppression! Stats capped at:");
		t.add(ModLang.SUPPRESSED_TO, "%s");
		t.add(ModLang.BREAKTHROUGH_SEALED, "Only the Jade Firmament and the realms above it can hold this breakthrough.");

		// The creative tab
		t.add(ModLang.CREATIVE_TAB, "Defying The Heavens");

		// Keybinds
		t.add(ModLang.KEY_CATEGORY, "Defying The Heavens");
		t.add(ModLang.KEY_MENU, "Open Cultivation Menu");
		t.add(ModLang.KEY_MEDITATE, "Meditate (Lotus Position)");
		t.add(ModLang.KEY_CIRCULATE, "Circulate Qi (qi surges)");
		t.add(ModLang.KEY_ABILITY_WHEEL, "Ability Wheel (hold)");

		// Realms and stages
		for (Realm realm : Realm.values()) t.add(realm.getTranslationKey(), realmName(realm));
		for (Stage stage : Stage.values()) {
			t.add(stage.getTranslationKey(), switch (stage) {
				case EARLY -> "Early";
				case MID -> "Mid";
				case LATE -> "Late";
				case GRAND_PERFECTION -> "Grand Perfection";
			});
		}

		// Menu
		t.add(ModLang.TITLE, "Cultivation");
		t.add(ModLang.REALM, "Realm: %s");
		t.add(ModLang.STAGE, "Stage: %s");
		t.add(ModLang.CULTIVATION, "Cultivation: %s / %s");
		t.add(ModLang.CULTIVATION_MAX, "Cultivation: %s (Maximum)");
		t.add(ModLang.METHOD_LINE, "%s: +%s/s");
		t.add(ModLang.METHOD_LINE_NONE, "No scripture practised");
		t.add(ModLang.METHOD_LINE_NO_VOLUME, "%s: your method holds no volume of this realm, +0/s");
		t.add(ModLang.UPPER_REALM_LINE, "Jade Firmament: qi x%s");
		t.add(ModLang.GREAT_VOID_LINE, "Great Void: qi x%s");
		t.add(ModLang.IMMORTAL_REALM_LINE, "Immortal Realm: immortal qi x%s");
		t.add(ModLang.HUD_QI, "%s / %s");
		t.add(ModLang.BOTTLENECK, "Bottleneck reached! Break through to advance.");
		t.add(ModLang.BOTTLENECK_NEXT, "Next: %s");
		t.add(ModLang.PINNACLE, "You stand at the pinnacle of cultivation.");
		t.add(ModLang.TAB_CULTIVATION, "Cultivation");
		t.add(ModLang.TAB_STATS, "Stats");
		t.add(ModLang.TAB_ABILITIES, "Abilities");
		t.add(ModLang.TAB_METHODS, "Methods");
		t.add(ModLang.TAB_SPELLS, "Arts");
		t.add(ModLang.TAB_SETTINGS, "Settings");
		t.add(ModLang.SETTINGS_FILMS, "Breakthrough films");
		t.add(ModLang.SETTINGS_FILMS_HINT, "The film of your breakthrough. Off: none plays, but a new stage still has its short flourish.");
		t.add(ModLang.SETTINGS_FULL, "Full");
		t.add(ModLang.SETTINGS_SHORT, "Short");
		t.add(ModLang.SETTINGS_SHORT_LATER, "The short films are still to come.");
		t.add(ModLang.SETTINGS_SHAKE, "Camera shake");
		t.add(ModLang.SETTINGS_SHAKE_HINT, "How hard the film's camera shakes.");
		t.add(ModLang.SETTINGS_PERCENT, "%s%%");
		t.add(ModLang.SETTINGS_FLASHES, "Flashes");
		t.add(ModLang.SETTINGS_FLASHES_HINT, "Reduced softens the film's brightest flashes.");
		t.add(ModLang.SETTINGS_REDUCED, "Reduced");
		t.add(ModLang.SETTINGS_MOTION, "Reduce motion");
		t.add(ModLang.SETTINGS_MOTION_HINT, "No sudden camera swings, and no roll.");
		t.add(ModLang.SETTINGS_FILE, "Kept in config/defying-the-heavens-client.json");
		t.add(ModLang.STATS_SUPPRESSED, "is suppressed to");
		t.add(ModLang.STATS_COL_STAT, "Stat");
		t.add(ModLang.STATS_COL_BASE, "Base");
		t.add(ModLang.STATS_COL_BONUS, "Realm");
		t.add(ModLang.STATS_COL_CURRENT, "Current");
		t.add(ModLang.STATS_COL_TRUE, "True");
		t.add(ModLang.STATS_COL_NOW, "Now");
		t.add(ModLang.STAT_NAME_HEALTH, "Max Health");
		t.add(ModLang.STAT_NAME_DAMAGE, "Attack Damage");
		t.add(ModLang.STAT_NAME_SPEED, "Speed");
		t.add(ModLang.STAT_NAME_ARMOR, "Armor");
		t.add(ModLang.STAT_NAME_TOUGHNESS, "Toughness");
		t.add(ModLang.STAT_NAME_KNOCKBACK, "Knockback Res.");
		t.add(ModLang.STAT_NAME_MAX_QI, "Max Qi");
		t.add(ModLang.STAT_NAME_QI_GATHER, "Qi Gather");
		t.add(ModLang.STATS_QI_GATHER_UPPER, "Qi gather x%s in the Jade Firmament");
		t.add(ModLang.STATS_QI_GATHER_GREAT_VOID, "Qi gather x%s in the Great Void");
		t.add(ModLang.STATS_QI_GATHER_IMMORTAL, "Qi gather x%s in the Immortal Realm");
		t.add(ModLang.ABILITIES_TITLE, "Abilities");
		t.add(ModLang.ABILITIES_EMPTY, "No abilities awakened yet.");
		t.add(ModLang.ABILITIES_HINT, "Abilities you awaken will appear here.");
		t.add(ModLang.ABILITY_ON, "On");
		t.add(ModLang.ABILITY_OFF, "Off");
		t.add(ModLang.BTN_ARRANGE_WHEEL, "Arrange Wheel");
		t.add(ModLang.BTN_ABILITY_LIST, "Ability List");
		t.add(ModLang.WHEEL_TITLE, "Ability Wheel");
		t.add(ModLang.WHEEL_HINT, "Click: select (use with %s). Click again, right-click or its number: switch now.");
		t.add(ModLang.WHEEL_EMPTY, "Nothing on the wheel yet. Arrange it on the Abilities tab.");
		t.add(ModLang.WHEEL_EMPTY_SLOT, "Empty slot");
		t.add(ModLang.WHEEL_EDITOR_HINT, "Drag an ability onto a slot. Drag a slot onto another to swap them, or off the wheel to empty it.");
		t.add(ModLang.WHEEL_EDITOR_KEY, "Hold %s to open the wheel.");
		t.add(ModLang.WHEEL_EDITOR_PICK, "Drag onto a slot");
		for (Ability ability : Ability.values()) {
			String key = ModLang.abilityKey(ability.getId());
			t.add(key, switch (ability) {
				case QI_SUSTENANCE -> "Qi Sustenance";
				case QI_FLIGHT -> "Qi Flight";
				case QI_SENSE -> "Qi Sense";
				case CONSCIOUSNESS_DOMAIN -> "Consciousness Domain";
				case REALM_SUPPRESS -> "Realm Suppress";
				case INNER_REALM -> "Inner Realm";
				case SWORD_FLIGHT -> "Sword Flight";
				case SOUL_PROJECTION -> "Soul Projection";
				case GHOST_EYE -> "Ghost Eye";
				case NETHERWORLD_VEIL -> "Netherworld Veil";
				case YIN_WIND_STEPS -> "Yin Wind Steps";
				case GHOST_FLIGHT -> "Ghost Flight";
				case FORM_SHIFT -> "Form Shift";
				case CORE_DETONATION -> "Golden Core Detonation";
				case SPATIAL_TEAR -> "Spatial Tear";
				case BURN_LIFESPAN -> "Burn Lifespan";
				case CLONE -> "Clone";
				case METEOR_FLIGHT -> "Meteor Flight";
				case TIGERS_ROAR -> "Tiger's Roar";
				case ILLUSION -> "Illusion";
				case IMMORTAL_ESSENCE -> "Immortal Essence";
				case METAL_DOMAIN -> "Metal Domain";
				case WOOD_DOMAIN -> "Wood Domain";
				case WATER_DOMAIN -> "Water Domain";
				case FIRE_DOMAIN -> "Fire Domain";
				case EARTH_DOMAIN -> "Earth Domain";
				case SPACE_DOMAIN -> "Space Domain";
				case TIME_DOMAIN -> "Time Domain";
				case LIFE_AND_DEATH_DOMAIN -> "Life and Death Domain";
				case SMALL_WORLD -> "Small World";
				case SLEEVE -> "Universe in a Sleeve";
				case SWORD_INTENT -> "Sword Intent";
				case BLOOD_BATTLE -> "Blood Battle";
				case IRON_SKIN -> "Iron Skin";
				case MOUNTAIN_STOMP -> "Mountain Stomp";
				case GROUND_SPLITTING_LEAP -> "Ground-Splitting Leap";
				case THOUSAND_POUND_FIST -> "Thousand-Pound Fist";
				case BLOOD_FRENZY -> "Blood Frenzy";
				case GOLDEN_BODY -> "Golden Body";
				case DIAMOND_WILL -> "Diamond Will";
				case COMET_CHARGE -> "Comet Charge";
				case REBOUNDING_BONES -> "Rebounding Bones";
				case FLESH_REBORN -> "Flesh Reborn";
				case HEAVEN_SHATTERING_FIST -> "Heaven-Shattering Fist";
				case CLOUD_TREADING -> "Cloud-Treading Steps";
				case EARTHSHAKER -> "Earthshaker";
				case SKY_PILLAR_STRIKE -> "Sky-Pillar Strike";
				case IMPERISHABLE_GOLD -> "Imperishable Gold";
				case PRIMORDIAL_ROAR -> "Primordial Roar";
				case MYRIAD_FISTS -> "Myriad Fists";
				case DHARMA_BODY -> "Dharma Body of Heaven and Earth";
				case GHOST_POSSESSION -> "Ghostly Possession";
				case NATAL_RECALL -> "Natal Recall";
				case KEEPER_STEP -> "Step";
				case REALM_QUAKE -> "Quake";
				case REALM_ERUPTION -> "Eruption";
				case METEOR_SHOWER -> "Meteor Shower";
				case WHITE_STRIKE -> "White Strike";
				case REALM_WEATHER -> "The Realm's Weather";
				case LIGHTLESS_NIGHT -> "Lightless Night";
				case REALM_BROADCAST -> "Broadcast";
			});
			t.add(key + ".description", switch (ability) {
				case QI_SUSTENANCE -> "Qi keeps you fed. Hunger stays full.";
				case QI_FLIGHT -> "Double-tap jump to fly, at a cost of %s qi/s. Switching it on switches Sword Flight off.";
				case QI_SENSE -> "See the plane of Qi: the five elements drifting through a grey world. No qi cost.";
				case CONSCIOUSNESS_DOMAIN -> "Sense all life within %s blocks, even through walls. Cultivators show their realm. No qi cost.";
				case REALM_SUPPRESS -> "Your realm crushes weaker beings within %s blocks, harder the weaker they are. Costs qi per target.";
				case INNER_REALM -> "After 10 s of meditation your soul turns inward (+25% cultivation, and its years cost a fifth less). Walk freely; stop meditating to return. Harm to your body pulls you back.";
				case SWORD_FLIGHT -> "Hold a sword and double-tap jump to ride it, at a cost of %s qi/s. Cheaper than Qi Flight but slower (75%% of its speed, at every realm); the sword takes no wear. Switching it on switches Qi Flight off.";
				case SOUL_PROJECTION -> "Send your nascent soul out of your body (5 s to leave, 5 s to return) while your body sits on. It flies through walls on %s hearts (they mend only while it rests in a body, never while it's out), within %s blocks of your body, for %s-%s qi/s (more the farther it goes). Right-click a being a realm or more below you to possess it. If its tether is cut or your body slain, you die and fall to Core Formation.";
				case GHOST_EYE -> "See the dead and the Method Steles through walls within 32 blocks. Costs %s ghost qi/s.";
				case NETHERWORLD_VEIL -> "Wrap your body in the Netherworld's own yin: it seeps into you at half the rate. Costs %s ghost qi/s.";
				case YIN_WIND_STEPS -> "Walk on the yin wind: %s%% swifter, and falls do you no harm. Costs %s ghost qi/s.";
				case GHOST_FLIGHT -> "The dead fly at a drift (double-tap jump); with this, as swiftly as on qi, at a cost of %s ghost qi/s.";
				case FORM_SHIFT -> "Your true form is the form of your higher path: now your %s. Switched on, you take your %s instead. "
						+ "In a Ghost King's form you are seen as the dead are: outside the Netherworld, only by those who perceive souls. "
						+ "Dead, a Ghost King's true form is the King's, and its human form is seen by all as the living are. "
						+ "One who has reigned as a Ghost King keeps the King's form when born again. No cost.";
				case CORE_DETONATION -> "The last resort. Use it twice within 5 s and your golden core breaks: 3 s later it bursts, everything within %s blocks "
						+ "harmed by its distance and how far its realm stands below yours (a cultivator of your own realm in good armour may live). "
						+ "You die, and the core is lost: you return at Foundation Building Grand Perfection.";
				case SPATIAL_TEAR -> "Tear space open before you: a rift that stands 20 s, that you and anyone with you can walk through, into the Spatial Gap "
						+ "or out of it again into the realm you came from. There you fly freely, "
						+ "each block crossing %s in the world, under spatial pressure (worse in its stormy layers: rise through the upper ones to cross "
						+ "into the Jade Firmament, or sink slowly through the lower ones to fall into the mortal world). "
						+ "Costs %s%% of your qi to tear in, %s%% to tear out. From Void Shattering on, torn high in the Jade Firmament's sky "
						+ "(Y 448 and up) it opens a Void Breach into the Great Void Realm instead, for half your qi, held open while you stay "
						+ "by it; torn in the Great Void, a way down onto the Jade Firmament.";
				case BURN_LIFESPAN -> "Set your own years alight for strength: while it burns, your blows and arts strike %2$s%% harder and you move "
						+ "%3$s%% faster, for %1$s%% of your whole lifespan a second (the same share at every realm). It goes out by itself before "
						+ "it would leave you fewer than %4$s years, and when you die or log out.";
				case CLONE -> "A technique (from its jade slip). Use it to split a clone off your body, at your own realm with your abilities and "
						+ "arts but %1$s%% of your strength (health, blows, armour, qi pool); splitting it off takes %2$s%% of your qi. Use it "
						+ "again to go into the clone (your body sits down in meditation where it was) and again to come back (the clone stays "
						+ "standing). Sneak and use it within %3$s blocks of the other body to draw the clone back in, its qi and its things "
						+ "with it. It needs no tether and nothing to stay out; what it spends comes from your own pool. Slain, it dissolves and "
						+ "you wake in your body, and no other can be split off for %4$s minutes; if your body is slain, you die.";
				case METEOR_FLIGHT -> "Qi Flight's fast mode (switched off, you fly at normal speed at every realm, for fine control). Hold forward "
						+ "to fly where you look, laid out flat; sprint to speed up to %1$s blocks a second. Past the speed of sound you break "
						+ "the barrier with a boom. From Nascent Soul, holding top speed sets you ablaze, and you smash through what's in your way "
						+ "(not obsidian or anything harder, nor barriers or ground you couldn't dig). Flying fast costs %2$s qi/s (from Heavenly "
						+ "Being, never more than you gather). Let go of forward to hover and steer as usual. In the Spatial Gap, where it can't be "
						+ "flown, it gives your normal flight your realm's old swiftness instead (from Void Shattering); space keeps its own speeds.";
				case TIGERS_ROAR -> "Your tiger blood's roar: everything within %1$s blocks standing %2$s stages or more below you is weakened and "
						+ "slowed for %3$s s. Every %4$s s, for %5$s%% of your qi.";
				case ILLUSION -> "Your fox blood's illusion: unseen for %1$s s, until you strike. Every %2$s s, for %3$s%% of your qi.";
				case IMMORTAL_ESSENCE -> "Set your immortal essence to work: while it's on, your blows and arts strike %1$s%% harder, and a full "
						+ "pool lasts %2$s s. Your pool holds %3$s, and fills only in the Immortal Realm (or your small world): empty to full in %4$s minutes, %5$s times "
						+ "as fast meditating. Anywhere else it leaks away, a full pool in %6$s minutes: below the Gate an immortal keeps the might "
						+ "of its realm, but not its essence. It goes out when the pool runs dry, and when you die or log out.";
				case METAL_DOMAIN -> "Unfurl the domain of your Law of Metal, %1$s blocks round you. Each second every foe in it (monsters, whatever "
						+ "attacks you, those you're fighting) is cut for %4$s%% of your blow as metal qi, and its armour is cut by %5$s%% while it stays. "
						+ "Your metal arts strike foes in it %3$s%% harder." + DOMAIN_TAIL;
				case WOOD_DOMAIN -> "Unfurl the domain of your Law of Wood, %1$s blocks round you. Each second its roots drain every foe in it "
						+ "(monsters, whatever attacks you, those you're fighting) for %4$s%% of your blow as wood qi, %6$s%% of it back to you as "
						+ "life, and hold them slowed (Slowness %5$s). Your wood arts strike foes in it %3$s%% harder." + DOMAIN_TAIL;
				case WATER_DOMAIN -> "Unfurl the domain of your Law of Water, %1$s blocks round you. Each second its waters crush every foe in it "
						+ "(monsters, whatever attacks you, those you're fighting) for %4$s%% of your blow as water qi and slow them (Slowness %5$s); "
						+ "what burns on them goes out, and the fire they deal is %6$s%% weaker. Your water arts strike foes in it %3$s%% harder."
						+ DOMAIN_TAIL;
				case FIRE_DOMAIN -> "Unfurl the domain of your Law of Fire, %1$s blocks round you. Each second its true fire burns every foe in it "
						+ "(monsters, whatever attacks you, those you're fighting) for %4$s%% of your blow as fire qi, past any resistance or "
						+ "immunity to fire, and sets them alight. Your fire arts strike foes in it %3$s%% harder." + DOMAIN_TAIL;
				case EARTH_DOMAIN -> "Unfurl the domain of your Law of Earth, %1$s blocks round you. Each second its weight crushes every foe in it "
						+ "(monsters, whatever attacks you, those you're fighting) for %4$s%% of your blow as earth qi and slows them (Slowness %5$s); "
						+ "fliers are dragged down out of the air and can't fly in it, though spared the fall. Your earth arts strike foes in it "
						+ "%3$s%% harder." + DOMAIN_TAIL;
				case SPACE_DOMAIN -> "Unfurl the domain of your Law of Space, %1$s blocks round you. Space is locked on every foe in it (monsters, "
						+ "whatever attacks you, those you're fighting): none can step or tear through it, nothing it catches can leave it (it is held "
						+ "to its edge as you go), and all are slowed (Slowness %4$s). Your arts of space strike foes in it %3$s%% harder."
						+ DOMAIN_TAIL;
				case TIME_DOMAIN -> "Unfurl the domain of your Law of Time, %1$s blocks round you. Time runs slow for every foe in it (monsters, "
						+ "whatever attacks you, those you're fighting): they move (Slowness %3$s) and strike more slowly, and their arts cool "
						+ "%4$s%% more slowly." + DOMAIN_TAIL;
				case LIFE_AND_DEATH_DOMAIN -> "Unfurl the domain of your Law of Life and Death, %1$s blocks round you. No foe in it (monsters, "
						+ "whatever attacks you, those you're fighting) can heal at all, and %4$s%% of the harm you deal them comes back to you as "
						+ "life. Your ghost path arts strike foes in it %3$s%% harder." + DOMAIN_TAIL;
				case SMALL_WORLD -> "Open the door to your small world before you, for %1$s s: walk through it, and so may those on its guest list "
						+ "(/smallworld guest add). Its qi is the Immortal Realm's: your essence fills there, and meditating there comprehends your "
						+ "Law in focus (its breakthroughs are still the Immortal Realm's alone). Inside, use this again, or walk through its gate, to "
						+ "go out where you came in. Its land reaches %2$s blocks out, %3$s more for every level of the Laws you hold. Your world "
						+ "goes with you: anyone inside it when you take the Spatial Gap, the Void Breach or the Immortal Gate comes through with you, "
						+ "whatever their realm, and its gate then leads out beside you. As with Universe in a Sleeve, the spatial pressure on you "
						+ "doubles for each of them.";
				case SLEEVE -> "A technique (from its jade slip). Look at another player within %1$s blocks and use this to offer them a place in "
						+ "your sleeve (up to %2$s at once). If they accept, they vanish into it: safe, untouchable, seeing what you see. They go "
						+ "wherever you go, up through the Spatial Gap, the Void Breach and the Immortal Gate, whatever their realm, and come out "
						+ "beside you when you arrive in a world. You pay for it: the spatial pressure on you doubles for each person you carry "
						+ "(a True Immortal, who feels none at the Immortal Gate, takes %3$s%% of their body over the climb there, doubled the "
						+ "same way). Sneak and use it to let them out beside you (not partway through a climb). If you die, they're cast out "
						+ "where you fell.";
				case SWORD_INTENT -> "A technique (from its jade slip), the Sunken Sword Tomb's. Switched on, your intent rides your blade: every blow "
						+ "you land with a sword is followed a moment later by a second cut of lingering intent, %1$s%% of the blow. The tomb's own "
						+ "lingering intent no longer cuts you. Costs %2$s qi/s while on; it goes out when your qi runs short.";
				case BLOOD_BATTLE -> "A technique (from its jade slip), the Ancient Battlefield's. Switched on, battle feeds you: every blow you land "
						+ "heals you %1$s%% of it, and with more than one foe set on you within %4$s blocks their blows harm you %2$s%% less for each "
						+ "one past the first (at most %3$s%% less). Costs %5$s qi/s while on; it goes out when your qi runs short.";
				case IRON_SKIN -> "A Body Path technique (Copper Skin). Your skin turns to iron for %1$s s: blows harm you %2$s%% less, and "
						+ "nothing knocks you back. %3$s vigor, every %4$s s.";
				case MOUNTAIN_STOMP -> "A Body Path technique (Iron Flesh). Stomp the ground: every foe within %1$s blocks takes %2$s%% of your "
						+ "blow, is flung back and slowed for %3$s s. Needs ground under your feet. %4$s vigor, every %5$s s.";
				case GROUND_SPLITTING_LEAP -> "A Body Path technique (Steel Sinew). Leap far ahead where you look, and the fall does you no harm; "
						+ "where you land, a shockwave strikes every foe within %1$s blocks for %2$s%% of your blow. Needs ground under your feet. "
						+ "%3$s vigor, every %4$s s.";
				case THOUSAND_POUND_FIST -> "A Body Path technique (Jade Bone). Gather a thousand pounds into your fist: your next blow of the "
						+ "hand within %1$s s strikes %2$s times as hard and hurls its foe away. %3$s vigor, every %4$s s.";
				case BLOOD_FRENZY -> "A Body Path technique (Silver Marrow). Switched on, your blood boils: your blows and body techniques strike "
						+ "%1$s%% harder and you move %2$s%% faster, for %3$s vigor a second. Vigor doesn't refill while it burns, and it goes out "
						+ "when your vigor runs dry.";
				case GOLDEN_BODY -> "A Body Path technique (Golden Blood). Your body turns to gold for %1$s s: every blow is turned aside, "
						+ "without harm or knockback (a tribulation's lightning still strikes). %2$s vigor, every %3$s s.";
				case DIAMOND_WILL -> "A Body Path technique (Diamond Heart). Your heart turns to diamond for %1$s s: every harmful effect on "
						+ "you is cleared and none can take hold, nothing knocks you back, and no cultivator's Realm Suppress weighs on you. "
						+ "%2$s vigor, every %3$s s.";
				case COMET_CHARGE -> "A Body Path technique (Star-Forged Body). Hurl yourself about %1$s blocks along the ground where you look, "
						+ "like a falling star: every foe you pass through takes %2$s%% of your blow and is thrown aside. Walls stop you, and "
						+ "the charge does you no harm from a fall. Needs ground under your feet. From Star-Forged Body on, high in the Jade "
						+ "Firmament's sky (Y 448 and up), it tears the void instead: a Void Breach opens before you, ground or no ground. "
						+ "%3$s vigor, every %4$s s.";
				case REBOUNDING_BONES -> "A Body Path technique (Heaven-Bone Body). For %1$s s your bones throw blows back: %2$s%% of every "
						+ "blow you take strikes whoever dealt it (within %3$s blocks), though you still take it. %4$s vigor, every %5$s s.";
				case FLESH_REBORN -> "A Body Path technique (Undying Body). Your flesh is reborn: %1$s%% of your health back at once, fire and "
						+ "every harmful effect gone, and another %2$s%% over %3$s s. %4$s vigor, every %5$s s.";
				case HEAVEN_SHATTERING_FIST -> "A Body Path technique (Indestructible Body). One colossal blow where you look: every foe "
						+ "within %1$s blocks before you, in a wide cone, takes %2$s%% of your blow and is hurled away. %3$s vigor, every %4$s s.";
				case CLOUD_TREADING -> "A Body Path technique (Silver Marrow). Switched on, you stride on the air as on clouds: double-tap jump "
						+ "to rise wherever no qi or sword carries you, at %2$s%% of Qi Flight's pace. It burns %1$s vigor a second while you are "
						+ "aloft, vigor doesn't refill in the air, and the clouds give way when your vigor runs dry. It carries the body up the "
						+ "Spatial Gap; beyond it, a Diamond Heart rides a Void Breach, a Star-Forged Body tears one with Comet Charge, and an "
						+ "Undying Body passes the Immortal Gate.";
				case EARTHSHAKER -> "A Body Path technique (Earth-Bearing Body). Strike the ground and the earth heaves out round you in %1$s rings, "
						+ "the last %2$s blocks out: every foe a ring passes under takes %3$s%% of your blow and is tossed into the air. Needs "
						+ "ground under your feet. %4$s vigor, every %5$s s.";
				case SKY_PILLAR_STRIKE -> "A Body Path technique (Sky-Pillar Body). Spring up as a pillar into the sky and come slamming down "
						+ "where you look, up to %1$s blocks off: where you land every foe within %2$s blocks takes %3$s%% of your blow and is "
						+ "flung out, and the fall does you no harm. Needs ground under your feet. %4$s vigor, every %5$s s.";
				case IMPERISHABLE_GOLD -> "A Body Path technique (Imperishable Gold Body). For %1$s s your body is imperishable gold: every "
						+ "blow turned aside, every harmful effect refused, nothing knocks you back (a tribulation's lightning still strikes). As "
						+ "it ends, all the harm it turned aside bursts out on every foe within %2$s blocks, at most %3$s times your blow. "
						+ "%4$s vigor, every %5$s s.";
				case PRIMORDIAL_ROAR -> "A Body Path technique (Primordial Saint Body). A roar from before the world: every foe within %1$s "
						+ "blocks has its wards stripped away (an element's ward, a Golden Bell, a body's own guard) and stands stunned for "
						+ "%2$s s, rooted, its blows weak and slow. %3$s vigor, every %4$s s.";
				case MYRIAD_FISTS -> "A Body Path technique (Chaos-Tempered Body). A flurry of %1$s blows in %2$s s before you: each strikes "
						+ "every foe close before you for %3$s%% of your blow, and the last hurls them far. %4$s vigor, every %5$s s.";
				case DHARMA_BODY -> "A Body Path technique (Body of Heaven and Earth). For %1$s s your own body stands behind you as tall as "
						+ "heaven and earth, %2$s blocks of gold. Where a blow of your hand lands, its fist comes down out of the sky on it for "
						+ "%3$s%% of your blow; when you stomp (Mountain Stomp, Earthshaker) it stamps its foot, striking all round it for "
						+ "%4$s%%. %5$s vigor, every %6$s s.";
				case GHOST_POSSESSION -> "The dead's own possession: no soul sent out, so nothing tethers you. Look at a body within %1$s blocks "
						+ "and use it to slip inside: one of the dead lying where it fell, or a living player or cultivator, at least a realm "
						+ "below your highest path (a mortal's ghost takes only mortals). In it you are the body, its things and its strength "
						+ "yours, and no ghost to the world. Going in costs %2$s%% of your ghostly qi, staying %3$s ghostly qi a second, however "
						+ "far you go. Use it again to leave.";
				case NATAL_RECALL -> "Call your natal treasure to your hand from anywhere in this world: off the ground, out of anyone's pack, "
						+ "or from a chest in loaded land. Costs %1$s%% of your qi pool; once every %2$s s.";
				// A keeper's powers at home (KeeperPowers, Part G's G2d).
				case KEEPER_STEP -> "Your realm's map opens: pick a place on its land and you step there, gone in a flash and there in another. "
						+ "Only in your own realm; once every %s s.";
				case REALM_QUAKE -> "The earth heaves where you look (up to %1$s blocks): %2$s rings out to %3$s blocks, striking and tossing all in "
						+ "them, the ground cracking. Players only where PvP is on; the land cracked for good only with spellGriefing on. Once every %4$s s.";
				case REALM_ERUPTION -> "The ground where you look (up to %1$s blocks) glows, then fire bursts out of it %2$s blocks high, burning "
						+ "everyone within %3$s blocks; magma round the vent (for good only with spellGriefing on). Once every %4$s s.";
				case METEOR_SHOWER -> "Meteors dragged in from the sky onto where you look (up to %1$s blocks): %2$s of them within %3$s blocks of "
						+ "it, each a Blazing Meteor's fall (craters only with spellGriefing on). Once every %4$s s.";
				case WHITE_STRIKE -> "A white bolt from your realm's lid onto where you look (up to %1$s blocks), after a moment's warning ring: "
						+ "it strikes all within %2$s blocks as hard as the Seating rite's test. Once every %3$s s.";
				case REALM_WEATHER -> "Your realm's weather turns to the next of clear, rain and storm, over its land only. Once an in-game day.";
				case LIGHTLESS_NIGHT -> "After dusk: no sun, moon or stars over your realm, and darkness on all on its land but you, till dawn. "
						+ "Once every %s in-game days.";
				case REALM_BROADCAST -> "Chat opens with /astral seat broadcast: your words (%1$s characters at most) cross your realm's whole sky in "
						+ "a harmless flash, for everyone on its land to read. Once every %2$s s.";
			});
		}
		// Clone while playing the clone (Clones): the way back.
		t.add(ModLang.abilityKey(Ability.CLONE.getId()) + ".description.clone", "You are in your clone. Use this to go back to your body "
				+ "(the clone stays standing where it is). Sneak and use it within %s blocks of your body to draw the clone back in. A clone "
				+ "can't meditate, project its soul, break through or detonate a core.");
		// Ghostly Possession while one of the dead is in a body by it (GhostPossession): the way out of it.
		t.add(ModLang.abilityKey(Ability.GHOST_POSSESSION.getId()) + ".description.leave", "You are in this body by your own possession, using "
				+ "it as your own: its things, its strength, its cultivation. Use this to leave it: a living body is its owner's again, one of the "
				+ "dead lies down where you stand, and you are a ghost again.");
		// Soul Projection while the soul is in another's body (Possession): the way out of it.
		t.add(ModLang.abilityKey(Ability.SOUL_PROJECTION.getId()) + ".description.leave", "You are in another's body, using it as your own: "
				+ "its things, its strength, its cultivation. Use this to leave it; your soul goes out where the body stands, and the body is "
				+ "its owner's again.");
		// From Void Shattering the soul's tether has no end (PlayerCultivation#soulTetherEndless): it costs what it does beside the body anywhere.
		t.add(ModLang.abilityKey(Ability.SOUL_PROJECTION.getId()) + ".description.endless", "Send your nascent soul out of your body (5 s to leave, "
				+ "5 s to return) while your body sits on. It flies through walls on %s hearts (they mend only while it rests in a body, never while "
				+ "it's out), as far from your body as you like: from Void Shattering its tether has no end. It costs %s qi/s wherever it goes "
				+ "(more while it possesses). Right-click a being a realm or more below you to possess it. If its tether is cut or your body slain, "
				+ "you die and fall to Core Formation.");
		t.add(ModLang.abilityKey(Ability.SOUL_PROJECTION.getId()) + ".description.ghost.endless", "Send your nascent soul, born of your ghost "
				+ "path, out of your body (5 s to leave, 5 s to return) while your body sits on. It flies through walls on %s hearts (they mend only "
				+ "while it rests in a body, never while it's out), as far from your body as you like: from Void Shattering its tether has no end. "
				+ "It costs %s ghost qi/s wherever it goes (more while it possesses). Right-click a being a realm or more below you to possess it. "
				+ "If its tether is cut or your body slain, you die and your ghost path falls to Core Formation.");
		// The realm's abilities awakened by the ghost path rather than the heaven path (TwoPaths#awakens): paid in its ghost qi, and
		// what is lost is the ghost path's.
		t.add(ModLang.abilityKey(Ability.SOUL_PROJECTION.getId()) + ".description.ghost", "Send your nascent soul, born of your ghost path, out of "
				+ "your body (5 s to leave, 5 s to return) while your body sits on. It flies through walls on %s hearts (they mend only while it rests "
				+ "in a body, never while it's out), within %s blocks of your body, "
				+ "for %s-%s ghost qi/s (more the farther it goes). Right-click a being a realm or more below you to possess it. If its tether is cut "
				+ "or your body slain, you die and your ghost path falls to Core Formation.");
		t.add(ModLang.abilityKey(Ability.CORE_DETONATION.getId()) + ".description.ghost", "The last resort. Use it twice within 5 s and your ghost "
				+ "path's core breaks: 3 s later it bursts, everything within %s blocks harmed by its distance and how far its realm stands below "
				+ "yours (a cultivator of your own realm in good armour may live). You die, and the core is lost: your ghost path returns to "
				+ "Foundation Building Grand Perfection.");
		t.add(ModLang.abilityKey(Ability.SPATIAL_TEAR.getId()) + ".description.ghost", "Tear space open before you: a rift that stands 20 s, that "
				+ "you and anyone with you can walk through, into the Spatial Gap or out of it again into the realm you came from. There you fly "
				+ "freely, each block crossing %s in the world, under spatial pressure (worse in its stormy layers: rise through the upper ones to "
				+ "cross into the Jade Firmament, or sink slowly through the lower ones to fall into the mortal world). Costs %s%% of your ghost qi "
				+ "to tear in, %s%% to tear out. From Void Shattering on, torn high in the Jade Firmament's sky (Y 448 and up) it opens a Void "
				+ "Breach into the Great Void Realm instead, for half your ghost qi, held open while you stay by it; torn in the Great Void, a way "
				+ "down onto the Jade Firmament.");
		t.add(ModLang.METHODS_TITLE, "Cultivation Methods");
		t.add(ModLang.METHODS_EMPTY, "No ghost foundations or arts learned yet.");
		t.add(ModLang.METHODS_HINT, "The foundations and arts you learn will appear here.");
		t.add(ModLang.SPELLS_TITLE, "Arts");
		t.add(ModLang.SPELLS_EMPTY, "No arts learned yet.");
		t.add(ModLang.SPELLS_HINT, "Arts you learn will appear here.");
		// The ghost methods and their spells
		for (GhostMethod method : GhostMethod.values()) {
			t.add(ModLang.methodKey(method.getId()), switch (method) {
				case NETHERWORLD_BREATHING -> "Netherworld Breathing Art";
				case GHOST_FIRE_SCRIPTURE -> "Ghost Fire Scripture";
				case WANDERING_SOUL_STEPS -> "Wandering Soul Steps";
				case YELLOW_SPRINGS_MARROW -> "Yellow Springs Marrow Art";
				case GHOST_CORE_CANON -> "Ghost Core Canon";
				case NINE_NETHER_SOUL_SUTRA -> "Nine Nether Soul Sutra";
				case YAMA_JUDGEMENT -> "Yama's Judgement Scripture";
				case SIX_PATHS_CANON -> "Six Paths Reincarnation Canon";
				case TEN_THOUSAND_GHOSTS_UNION -> "Ten Thousand Ghosts Union Scripture";
				case VOID_RENDING_NETHER_CANON -> "Void-Rending Nether Canon";
				case HELL_FORGED_VESSEL_SUTRA -> "Hell-Forged Vessel Sutra";
				case UNDERWORLD_NIRVANA_SCRIPTURE -> "Underworld Nirvana Scripture";
				case NETHERWORLD_IMMORTAL_CANON -> "Netherworld Immortal Sovereign Canon";
			});
			t.add(ModLang.methodKey(method.getId()) + ".description", switch (method) {
				case NETHERWORLD_BREATHING -> "The first foundation of the ghost cultivators: breathe the Netherworld's yin and keep it. It carries "
						+ "your ghost path through Qi Refining, with a deeper ghost qi pool, a ghost's hearts, and longer among the dead for the living.";
				case GHOST_FIRE_SCRIPTURE -> "Cold fire drawn out of yin, that burns the dead worst of all. A ghost's blows strike harder.";
				case WANDERING_SOUL_STEPS -> "How the dead drift where the wind goes. A ghost moves swifter.";
				case YELLOW_SPRINGS_MARROW -> "The second foundation: steep the bones in the Yellow Springs' waters until the marrow runs with yin. "
						+ "It carries your ghost path from Qi Refining through Foundation Building.";
				case GHOST_CORE_CANON -> "The third foundation, the Ghost Kings' own: gather the yin into a core of cold fire. It carries your "
						+ "ghost path from Qi Refining through Core Formation, where the dead are kings.";
				case NINE_NETHER_SOUL_SUTRA -> "The fourth foundation, out of the depths of the Nine Nethers: a soul born again of yin. It carries "
						+ "your ghost path from Qi Refining through Nascent Soul.";
				case YAMA_JUDGEMENT -> "The fifth foundation, the Judges' own: weigh souls as the courts of the underworld weigh them. It carries "
						+ "your ghost path from Qi Refining through Heavenly Being.";
				case SIX_PATHS_CANON -> "The sixth foundation, the law of the Wheel itself: the six paths of rebirth turn within you. It carries "
						+ "your ghost path from Qi Refining all the way through Four Axis.";
				case TEN_THOUSAND_GHOSTS_UNION -> "The seventh foundation: the yin of every soul that ever passed the Ghost Gate, gathered into one Dao "
						+ "and made your own. It carries your ghost path from Qi Refining through Dao Integration.";
				case VOID_RENDING_NETHER_CANON -> "The eighth foundation: a ghost's hand closes on the void between the realms and tears it like "
						+ "cloth. Only a handful have ever read it. It carries your ghost path from Qi Refining through Void Shattering.";
				case HELL_FORGED_VESSEL_SUTRA -> "The ninth foundation: the soul forged in the fires of the lowest hell into a vessel no heaven "
						+ "can break. It carries your ghost path from Qi Refining through Sacred Vessel.";
				case UNDERWORLD_NIRVANA_SCRIPTURE -> "The tenth foundation: to die a last time in the Nine Nethers and come out of it beyond "
						+ "death. It carries your ghost path from Qi Refining through Entering Nirvana.";
				case NETHERWORLD_IMMORTAL_CANON -> "The last foundation, written by the Chief Judge's own hand: the dead's way to immortality. It "
						+ "carries your ghost path from Qi Refining all the way through True Immortal.";
			});
			t.add(ModLang.methodKey(method.getId()) + ".gains", switch (method) {
				// Since 2026-11-16 (no layers but the Laws'): what each brings as the ghost path reaches it, learned all at once.
				case NETHERWORLD_BREATHING -> "Qi Refining's foundation: Ghost Eye and Ghostly Wail at its Mid stage, Netherworld Veil at its Late. Your "
						+ "ghost qi pool grows as your ghost path climbs the realm.";
				case GHOST_FIRE_SCRIPTURE -> "Ghost Fire at once; Ghost Fire Bolt from Foundation Building; from Core Formation the fire leaps to a second foe. "
						+ "A ghost's blows +30% at Qi Refining, +60% at Foundation Building, +90% from Core Formation (by your ghost path).";
				case WANDERING_SOUL_STEPS -> "Yin Wind Steps and Soul Dash at once; from Foundation Building the free flight of the dead and of a Ghost "
						+ "King's form +30% swifter, +60% from Core Formation. A ghost +9% speed at Qi Refining, +18% at Foundation Building, +27% from "
						+ "Core Formation (by your ghost path).";
				case YELLOW_SPRINGS_MARROW -> "Qi Refining to Foundation Building: Yellow Springs Tide at Foundation Building Mid, Marrow Ward at its "
						+ "Late. Your ghost qi pool grows as your ghost path climbs its realms.";
				case GHOST_CORE_CANON -> "Qi Refining to Core Formation: Ghost Core Burst at Core Formation Mid, King's Decree at its Late. Your ghost "
						+ "qi pool grows as your ghost path climbs its realms.";
				case NINE_NETHER_SOUL_SUTRA -> "Qi Refining to Nascent Soul: Soul Rend at Nascent Soul Mid, Nine Nether Step at its Late. Your ghost "
						+ "qi pool grows as your ghost path climbs its realms.";
				case YAMA_JUDGEMENT -> "Qi Refining to Heavenly Being: Yama's Verdict at Heavenly Being Mid, Chains of Hell at its Late. Your ghost "
						+ "qi pool grows as your ghost path climbs its realms.";
				case SIX_PATHS_CANON -> "Qi Refining to Four Axis: Wheel of Samsara at Four Axis Mid, Six Paths Annihilation at its Late. Your ghost "
						+ "qi pool grows as your ghost path climbs its realms.";
				case TEN_THOUSAND_GHOSTS_UNION -> "Qi Refining to Dao Integration: Procession of Ten Thousand Ghosts at Dao Integration Mid, Gate of Ten "
						+ "Thousand Ghosts at its Late. Your ghost qi pool grows as your ghost path climbs its realms.";
				case VOID_RENDING_NETHER_CANON -> "Qi Refining to Void Shattering: Rift to the Nine Nethers at Void Shattering Mid, Bridge of No Return at "
						+ "its Late. Your ghost qi pool grows as your ghost path climbs its realms.";
				case HELL_FORGED_VESSEL_SUTRA -> "Qi Refining to Sacred Vessel: Mirror of Retribution at Sacred Vessel Mid, Soul-Locking Pagoda at its "
						+ "Late. Your ghost qi pool grows as your ghost path climbs its realms.";
				case UNDERWORLD_NIRVANA_SCRIPTURE -> "Qi Refining to Entering Nirvana: Black and White Impermanence at Entering Nirvana Mid, Book of Life "
						+ "and Death at its Late. Your ghost qi pool grows as your ghost path climbs its realms.";
				case NETHERWORLD_IMMORTAL_CANON -> "Qi Refining to True Immortal: Fengdu's Walls Rise at True Immortal Mid, Ten Thousand Souls Ascend at "
						+ "its Late. Your ghost qi pool grows as your ghost path climbs its realms.";
			});
		}
		for (Spell spell : Spell.values()) {
			if (spell.isHeaven()) continue; // the heaven methods' are with HeavenLangText
			t.add(ModLang.spellKey(spell.getId()), switch (spell) {
				case GHOST_FIRE -> "Ghost Fire";
				case GHOST_FIRE_BOLT -> "Ghost Fire Bolt";
				case SOUL_DASH -> "Soul Dash";
				case GHOSTLY_WAIL -> "Ghostly Wail";
				case YELLOW_SPRINGS_TIDE -> "Yellow Springs Tide";
				case MARROW_WARD -> "Marrow Ward";
				case GHOST_CORE_BURST -> "Ghost Core Burst";
				case KINGS_DECREE -> "King's Decree";
				case SOUL_REND -> "Soul Rend";
				case NINE_NETHER_STEP -> "Nine Nether Step";
				case YAMA_VERDICT -> "Yama's Verdict";
				case HELL_CHAINS -> "Chains of Hell";
				case SAMSARA_WHEEL -> "Wheel of Samsara";
				case SIX_PATHS_ANNIHILATION -> "Six Paths Annihilation";
				case PROCESSION_OF_TEN_THOUSAND_GHOSTS -> "Procession of Ten Thousand Ghosts";
				case GATE_OF_TEN_THOUSAND_GHOSTS -> "Gate of Ten Thousand Ghosts";
				case HEAVEN_DEMON_PALM -> "Heaven-Demon Palm";
				case HEAVEN_DEMON_MANTLE -> "Heaven-Demon Mantle";
				case DEVOURING_SEAL -> "Devouring Seal";
				case HEAVEN_DEMON_CLAW -> "Heaven-Demon Claw";
				case HEAVEN_AND_DEMON_AS_ONE -> "Heaven and Demon as One";
				case HEAVEN_DEMON_AVATAR -> "Heaven-Demon Avatar";
				case RIFT_TO_THE_NINE_NETHERS -> "Rift to the Nine Nethers";
				case BRIDGE_OF_NO_RETURN -> "Bridge of No Return";
				case HEAVEN_DEMON_VOID_SHATTER -> "Heaven-Demon Void Shatter";
				case MIRROR_OF_RETRIBUTION -> "Mirror of Retribution";
				case SOUL_LOCKING_PAGODA -> "Soul-Locking Pagoda";
				case HEAVEN_DEMON_BELL -> "Heaven-Demon Bell";
				case BLACK_AND_WHITE_IMPERMANENCE -> "Black and White Impermanence";
				case BOOK_OF_LIFE_AND_DEATH -> "Book of Life and Death";
				case HEAVEN_DEMON_ECLIPSE -> "Heaven-Demon Eclipse";
				case FENGDU_WALLS_RISE -> "Fengdu's Walls Rise";
				case TEN_THOUSAND_SOULS_ASCEND -> "Ten Thousand Souls Ascend";
				case PRIMORDIAL_CHAOS -> "Primordial Chaos";
				default -> throw new IllegalStateException(spell.getId()); // a heaven spell: skipped above
			});
			t.add(ModLang.spellKey(spell.getId()) + ".description", switch (spell) {
				case GHOST_FIRE -> "Wreathe your hands in cold fire: your next 3 blows within 20 seconds set what they strike burning (3 ghost qi each). "
						+ "It burns the dead three times as hard.";
				case GHOST_FIRE_BOLT -> "Throw a bolt of ghost fire up to 24 blocks: it strikes the first being in its path and sets it burning.";
				case SOUL_DASH -> "Rush forward on the yin wind, about eight blocks, your own ghost left along the way. Falls do you no harm for a moment after.";
				case GHOSTLY_WAIL -> "Your own ghost rises giant at your back and wails: everything within 8 blocks is driven back, slowed and weakened, and the dead are torn at.";
				case YELLOW_SPRINGS_TIDE -> "A surge of the Yellow Springs' water rushes 7 blocks ahead: all it reaches is driven back and slowed, "
						+ "and the dead take 3 hearts.";
				case MARROW_WARD -> "Your bones hold like iron for 10 seconds: Resistance II and 4 hearts of absorption.";
				case GHOST_CORE_BURST -> "Your core flares: everything within 5 blocks takes 4 hearts of ghostly harm, is thrown back and set "
						+ "burning with ghost fire.";
				case KINGS_DECREE -> "A Ghost King's word: every foe within 16 blocks is weakened, slowed and shown glowing for 8 seconds.";
				case SOUL_REND -> "A beam of the Nine Nethers' dark, 32 blocks: every being in its line takes 8 hearts of ghostly harm.";
				case NINE_NETHER_STEP -> "Step through the dark to where you look, up to 24 blocks, short of any wall. Falls do you no harm for a "
						+ "moment after.";
				case YAMA_VERDICT -> "Judge the being you look at, up to 32 blocks: 10 hearts of ghostly harm, twice that if it is below half "
						+ "its health.";
				case HELL_CHAINS -> "A way to hell tears open at your feet and chains of black iron lash out of it to every foe within 12 blocks (with none, the nearest living thing your arts may take), haul them to you and hold them fast for 3 seconds.";
				case SAMSARA_WHEEL -> "The six paths turn: your health is made whole, your harmful effects are gone, and half your yin "
						+ "corruption with them.";
				case SIX_PATHS_ANNIHILATION -> "Six pillars of cold fire rise round you: everything within 12 blocks takes 20 hearts of ghostly "
						+ "harm and is hurled away.";
				// Dao Integration's: their numbers as the realm's heaven spells give theirs (health, not hearts; sizes by its realm).
				case PROCESSION_OF_TEN_THOUSAND_GHOSTS -> "A column of the dead, ghost fire and mist, pours out along your look for 61 blocks, "
						+ "8 wide: every being it passes through takes 90 ghostly harm and is slowed and weakened for 5 s. The dead take half as much "
						+ "again.";
				case GATE_OF_TEN_THOUSAND_GHOSTS -> "A gate of the dead, bone-white mist and ghost fire, opens where you look, up to 82 blocks, "
						+ "for 8 s: every foe within 18 blocks of it is dragged toward it and takes 30 ghostly harm a second. Then it slams shut: 120 "
						+ "ghostly harm to everything within 18 blocks. A quarter of all the harm it does mends you.";
				case HEAVEN_DEMON_PALM -> "An art of both paths, heaven and demon. A palm of gold light, a demon's crimson claw within it, strikes "
						+ "the first being within 16 blocks: 5 hearts of harm, and it is thrown back. A quarter of the harm mends you.";
				case HEAVEN_DEMON_MANTLE -> "An art of both paths, heaven and demon. Gold light and crimson demon scales wrap you for 10 seconds: "
						+ "arrows and fireballs shot at you are turned back on whoever shot them, and you have Resistance I.";
				case DEVOURING_SEAL -> "An art of both paths, heaven and demon. Seal the being you look at, up to 32 blocks: heaven's seal holds "
						+ "it while a demon's maw devours it, for 8 seconds. It loses 2 hearts a second and is slowed, and half of it comes to you.";
				case HEAVEN_DEMON_CLAW -> "An art of both paths, heaven and demon. A great claw of gold light and crimson demon qi rakes down where "
						+ "you look, up to 32 blocks: everything within 5 blocks takes 15 hearts of harm, is thrown up and weakened for 5 seconds.";
				case HEAVEN_AND_DEMON_AS_ONE -> "An art of both paths, heaven and demon made one. Everything within 16 blocks is dragged in and "
						+ "takes 25 hearts of harm; a tenth of all of it mends you, and you have Strength II for 10 seconds.";
				case HEAVEN_DEMON_AVATAR -> "An art of both paths, heaven and demon. A colossal projection of your own body, 41 blocks tall, rises out of a cloud of gold "
						+ "and crimson behind you for 8 s: its right side heaven's gold, haloed, its hand held up in heaven's sign; its left the demon's "
						+ "crimson, horned in fire, clawed; a seam of fire burning down it where the two meet. Twice it raises a hand and that hand comes "
						+ "down out of the sky where you look, up to 82 blocks: heaven's palm, then the demon's claw. Each strikes everything within 14 "
						+ "blocks for 140 harm and throws it down, slowed; a fifth of all the harm mends you. Heaven's palm crushes a crater 18 blocks "
						+ "round and 8 deep into the land, cracks running out of it to 39 blocks; the demon's claw rakes four gouges 28 blocks long across "
						+ "where it struck.";
				// Void Shattering's.
				case RIFT_TO_THE_NINE_NETHERS -> "The ground where you look, up to 118 blocks, tears open onto the Nine Nethers, nine rings of ghost "
						+ "fire turning down into it, for 6 s: every foe within 22 blocks is dragged toward it and down, and takes 100 ghostly harm a "
						+ "second. Then it seals: 300 ghostly harm to everything within 8 blocks of it, and Weakness II for 8 s. The dead take half as "
						+ "much again. The land is left as it was.";
				case BRIDGE_OF_NO_RETURN -> "The Naihe Bridge, that the dead cross over the River of Forgetting, rises out of the mist along your "
						+ "look, span after span, 118 blocks: everything within 6 blocks of it as it rises takes 300 ghostly harm and forgets every "
						+ "blessing on it (its good effects are gone). Then for 5 s whoever is on or under it is slowed and pays its toll, 50 ghostly "
						+ "harm a second. The dead take half as much again.";
				case HEAVEN_DEMON_VOID_SHATTER -> "An art of both paths, heaven and demon. A colossal fist, heaven's gauntlet of gold plates round a "
						+ "demon's crimson claws, forms over your shoulder and punches out to where you look, up to 118 blocks: where it lands, space "
						+ "itself shatters like glass. Everything within 18 blocks takes 520 harm, through armour, and is thrown out; the shattered "
						+ "space hangs there for 5 s, cutting whoever stays in it for 60 harm a second. The land under it is smashed into a crater 28 "
						+ "blocks round and 15 deep, twelve cracks running out of it to 55 blocks.";
				// Sacred Vessel's.
				case MIRROR_OF_RETRIBUTION -> "The karma mirror of Yama's court, that shows every soul its sins, rises over you, behind your head, "
						+ "and turns with your look for 3 s: its light pours out over you along your look, 64 blocks, and every being in it is shown its "
						+ "sins: it takes 140 ghostly "
						+ "harm a second, is weakened and slowed, and is shown glowing wherever it hides for 8 s. Then the mirror flashes: 500 ghostly "
						+ "harm to everything in its light. The dead take half as much again.";
				case SOUL_LOCKING_PAGODA -> "A pagoda of seven tiers, black iron and bone forged in the lowest hell, its eaves hung with soul "
						+ "lanterns, falls out of the sky onto where you look, up to 136 blocks: 300 ghostly harm to everything under it. Every foe "
						+ "within 15 blocks of it is locked in it for 6 s: it can't leave (it is brought back to its walls) and takes 120 ghostly harm "
						+ "a second, ghost fire pouring from the eaves. Then it seals: 500 ghostly harm to all locked in it, and Weakness II for 10 s. "
						+ "The dead take half as much again. The land is left as it was.";
				case HEAVEN_DEMON_BELL -> "An art of both paths, heaven and demon. A colossal bell, heaven's gold on one side and the demon's "
						+ "crimson bronze on the other, falls out of the sky over where you look, up to 136 blocks, its rim pressing a crater 19 blocks "
						+ "round into the land, and tolls three times, a second apart: each toll strikes everything under it, within 19 blocks, for 500 "
						+ "harm, through armour, and its wave runs out over the land to 38 blocks, striking everything there for 200 and throwing it "
						+ "back, the land cracking under it out to 40 blocks. A fifth of all the harm mends you. Then it rises away.";
				// Entering Nirvana's.
				case BLACK_AND_WHITE_IMPERMANENCE -> "The two soul-catchers of the underworld rise out of the mist to either side of the soul you look at, up to 72 blocks, and come "
						+ "for it: the White, who smiles, in white mourning robes and a tall hat, its long red tongue hanging from its mouth, brings its "
						+ "mourning staff down on it, 500 ghostly harm, slowing it; the Black, who scowls, in black, red-eyed, thrusts out its hand and its "
						+ "chain lashes out and binds it, holding it for 3 s at 300 ghostly harm a second; and then both reach in and take their share of "
						+ "its soul, a tenth of its whole health (no more than 1200). The dead take half as much again.";
				case BOOK_OF_LIFE_AND_DEATH -> "The Book of Life and Death, in which every soul's span is written, opens over your head, its judge's "
						+ "brush red with cinnabar, and finds the names of the foes round you, eight at most within 72 blocks, nearest first: each is "
						+ "marked, shown glowing wherever it is, and for 3 s takes 250 ghostly harm a second. Then the brush strikes their names out: "
						+ "900 ghostly harm to each, and any left with less than a quarter of its whole health is struck out of life (a great one of "
						+ "the world, the Ender Dragon, the Wither, the Warden, takes 2000 more instead). The dead take half as much again.";
				case HEAVEN_DEMON_ECLIPSE -> "An art of both paths, heaven and demon. Heaven's sun and the demon's moon come together 58 blocks over where you look, up to "
						+ "154 blocks, the black moon sliding across the blazing sun until it covers it, its corona flaring out round them; then a beam of "
						+ "darkness edged with crimson and gold pours straight down from the moon's face to the ground, as wide as its harm reaches, and "
						+ "pulses three times, three quarters of a second apart: each strikes everything under it, within 22 blocks, for 1200, then 600, "
						+ "then 600 harm, through armour, holding it where it stands, and the first burns the land into a crater of black glass 19 blocks "
						+ "round and 7 deep, ash and embers welling up about it. A fifth of all the harm mends you.";
				// True Immortal's.
				case FENGDU_WALLS_RISE -> "Eight lengths of the walls of Fengdu, the city of the dead, black stone, crenellated, a gate-tower at "
						+ "the middle of each and soul lanterns at their ends, rise out of the land in a ring 37 blocks round where you look, up to "
						+ "136 blocks away, facing in: for 5 s no foe within gets out past them, and every half second the city's dead fall on every "
						+ "foe within, 800 ghostly harm, slowing them. Then the walls topple in on its heart: 4000 ghostly harm to every foe within. "
						+ "The dead take half as much again.";
				case TEN_THOUSAND_SOULS_ASCEND -> "A pit of the dark opens where you look, up to 136 blocks away, and a whirlwind of ghost fire winds up out of it, the souls of "
						+ "the dead pouring up it by the hundred, wailing faces as they rise out of the dark that burn away into wisps of cold blue fire as "
						+ "they climb. For 5 s every foe within 34 blocks is drawn in to it, and those within 14 carried up round it as high as 20 (a great "
						+ "beast only drawn, slowly), the souls tearing at them, 1000 ghostly harm every half second. Then it is dragged back down into the "
						+ "dark, dragging them down with it: 5000 ghostly harm to each. The dead take half as much again.";
				case PRIMORDIAL_CHAOS -> "An art of both paths, heaven and demon. A sphere of the chaos before heaven and earth were parted, heaven's "
						+ "gold and the demon's crimson swirled together, swells out of a point 24 blocks over where you look, up to 218 blocks "
						+ "away, and churns for 5 s: everything within 54 blocks is drawn in toward it, and every half second everything within 27 "
						+ "blocks of its heart takes 1000 harm, through armour. Then it bursts: 15000 harm to everything within 34 blocks, through "
						+ "armour, thrown out, the land under it burnt into a crater of glass 24 blocks round and 10 deep. A fifth of all the harm "
						+ "mends you.";
				default -> throw new IllegalStateException(spell.getId()); // a heaven spell: skipped above
			});
		}
		t.add(ModLang.SPELLS_QI_COST, "%s qi");
		t.add(ModLang.SPELLS_LOCKED_BOTH, "Heaven and Demon Paths at %s");
		t.add(ModLang.MSG_SPELL_BOTH_PATHS, "New art: %2$s (the heaven path and the Demon Path at %1$s).");
		t.add(ModLang.STATS_GHOST_BODY, "Ghost path: %s");
		t.add(ModLang.STATS_HARMONY, ", harmony +%s%%");
		t.add(ModLang.TWO_PATHS_LINE, "Paths in harmony: +%s%%");
		t.add(ModLang.HEAVEN_PATH_LINE, "Heaven path: %s");
		t.add(ModLang.VESSEL_INVENTORY, "%s's body");
		t.add(ModLang.EFFECTIVE_LINE, "Effective cultivation: %s");
		t.add(ModLang.EFFECTIVE_QUASI_STAGE, "%s - Quasi-%s");
		t.add(ModLang.EFFECTIVE_QUASI_REALM, "Quasi-%s");
		t.add(ModLang.EFFECTIVE_BEYOND, "%s - beyond %s");
		t.add(ModLang.EFFECTIVE_TOWARD, "%s (%s%%)");
		t.add(ModLang.METHOD_BAR, "Method practised: %s");
		t.add(ModLang.METHOD_BAR_SHORT, "%s, %s of %s");
		t.add(ModLang.CULTIVATION_SHORT, "%s / %s");
		t.add(ModLang.CULTIVATION_MAX_SHORT, "%s (Max)");
		t.add(ModLang.GHOST_COLUMN_NO_QI, "No ghost qi here");
		t.add(ModLang.GHOST_COLUMN_PACE, "%s: +%s/s");
		t.add(ModLang.GHOST_COLUMN_PACE_SHORT, "+%s/s");
		t.add(ModLang.COLUMN_RESTING, "Resting (not drawn in)");
		t.add(ModLang.GHOST_BOTTLENECK, "Your ghost path's bottleneck: break through to %s (the Netherworld's tribulation).");
		t.add(ModLang.GHOST_BOTTLENECK_SWITCH, "Your ghost path's bottleneck: draw in ghostly qi (Path: Ghost) to break through to %s.");
		t.add(ModLang.BOTTLENECK_SWITCH, "Heaven path's bottleneck! Draw in the heavens' qi (Path: Heaven) to break through.");
		t.add(ModLang.GHOST_PINNACLE, "Your ghost path stands at its pinnacle.");
		t.add(ModLang.GHOST_GATE_NONE, "No Netherworld Breathing volume for %s yet: you can break through, but your ghost path will gather nothing there until you find its volume (a Method Manual, a stele, a ghost who teaches).");
		t.add(ModLang.MSG_GHOST_NO_VOLUME, "You hold no Netherworld Breathing volume for %s: your ghost path gathers nothing until you find one (a Method Manual of it, a stele that holds it, a ghost who teaches).");
		t.add(ModLang.MSG_GHOST_TAUGHT_BREATHING, "Death teaches every soul its first breath: you know Netherworld Breathing, the method of the dead, and the %s, the dead's first art.");
		t.add(ModLang.BTN_PATH_HEAVEN, "Path: Heaven");
		t.add(ModLang.BTN_PATH_GHOST, "Path: Ghost");
		t.add(ModLang.MSG_PATH_HEAVEN, "You draw in the heavens' qi: meditating cultivates your heaven path.");
		t.add(ModLang.MSG_PATH_GHOST, "You draw in ghostly qi: meditating cultivates your ghost path.");
		t.add(ModLang.MSG_PATH_NO_GHOST, "You have no ghost path to cultivate: learn Netherworld Breathing or a ghost foundation first (the dead are taught both).");
		t.add(ModLang.MSG_GHOST_PATH_RISES, "Your ghost path rises: %s!");
		t.add(ModLang.MSG_GHOST_BOTTLENECK, "Your ghost path is at its bottleneck: break through in the cultivation menu to face the Netherworld's tribulation.");
		t.add(ModLang.MSG_GHOST_TRIB_START, "The Netherworld answers your ghost path's rise to %s! Survive %s strikes of yin lightning!");
		t.add(ModLang.MSG_GHOST_TRIB_START_SINGLE, "The Netherworld answers your ghost path's rise to %s! Survive its strike of yin lightning!");
		t.add(ModLang.MSG_GHOST_BREAKTHROUGH, "The Netherworld's tribulation survived: your ghost path stands at %s!");
		t.add(ModLang.MSG_GHOST_TRIB_FALL, "Backlash! Your ghost path falls to %s.");
		t.add(ModLang.MSG_GHOST_TRIB_FLED, "You fled the Netherworld's tribulation. Backlash! Your ghost path falls to %s.");
		t.add(ModLang.TRIB_HUD_GHOST, "The Netherworld's Tribulation (%s) - strikes left: %s");
		t.add(ModLang.DEATH_YIN_LIGHTNING, "%1$s was struck down by the Netherworld's tribulation");
		t.add(ModLang.DEATH_YIN_LIGHTNING + ".player", "%1$s was struck down by the Netherworld's tribulation while fighting %2$s");
		t.add(ModLang.DEATH_YIN_TRIBULATION, "%1$s was unmade by the Netherworld's yin");
		t.add(ModLang.DEATH_YIN_TRIBULATION + ".player", "%1$s was unmade by the Netherworld's yin while fighting %2$s");
		t.add(ModLang.FORM_PREFIX + "human", "human form");
		t.add(ModLang.FORM_PREFIX + "ghost_king", "Ghost King form");
		t.add(ModLang.MSG_FORMS_OPEN, "Your ghost path reached Core Formation: Form Shift (Abilities) takes a Ghost King's form.");
		t.add(ModLang.MSG_FORMS_KEPT, "You reigned as a Ghost King among the dead: its form is still yours. Form Shift (Abilities) takes it.");
		t.add(ModLang.MSG_METHOD_MERIDIANS, "Your meridians are sealed: the ghost path, like the heaven path, opens only once a Marrow "
				+ "Cleansing Elixir has opened them.");
		t.add(ModLang.MSG_METHOD_MERIDIANS_DEAD, "Your meridians were never opened in life: the ghost path, like the heaven path, waits on a "
				+ "Marrow Cleansing Elixir. The dead can drink one too, at Mortal Peak (fighting and running temper a ghost as they do the "
				+ "living).");
		t.add(ModLang.MSG_TRUE_FORM, "Your true form is now your %s.");
		t.add(ModLang.MSG_FORM_TAKEN, "You take your %s.");
		t.add(ModLang.JOURNAL_FORMS, "Two forms");
		t.add(ModLang.JOURNAL_FORMS_TEXT, "My ghost path reached Core Formation, and I found a second form in me: a Ghost King's, crowned in "
				+ "soul fire. While I live, the form of whichever path stands higher is my true one, and the other I can take at will "
				+ "(Form Shift); in the Ghost King's, outside the Netherworld only those who perceive souls see me. Dead, as a Ghost King, "
				+ "it is my human form I take.");
		t.add(ModLang.KEY_SPELL_WHEEL, "Art Wheel (hold)");
		t.add(ModLang.KEY_CAST_SPELL, "Cast Readied Art");
		t.add(ModLang.MSG_METHOD_PRACTISED, "Your meditation now leans on the %s.");
		t.add(ModLang.MSG_GHOST_QI_SPENT, "Your ghost qi is spent. Your ghostly arts fade.");
		t.add(ModLang.MSG_STELE_READING, "You read %s carved in the stele...");
		t.add(ModLang.MSG_SLIP_KNOWN, "You already know the %s.");
		// The ghost jade slips of before 2026-11-16, turned into art manuals as soon as they're held (GhostJadeSlipItem).
		t.add(ModItems.GHOST_JADE_SLIP, "Ghost Jade Slip");
		t.add(ModBlocks.METHOD_STELE, "Method Stele");
		t.add(ModBlocks.LEGEND_STONE, "Legend's Stone");
		t.add(ModBlocks.SEA_PILLAR, "Sea-Fixing Pillar");
		t.add(ModBlocks.BURIED_BLADE, "Buried Blade");
		t.add(ModEffects.GHOST_FIRE, "Ghost Fire");
		t.add(ModLang.MSG_SPELL_NONE_READY, "No art readied. Hold the art wheel key and click one.");
		t.add(ModLang.MSG_SPELL_NOT_HERE, "The river's flow won't let you shape an art.");
		t.add(ModLang.MSG_SPELL_COOLING, "%s: ready again in %s s.");
		t.add(ModLang.MSG_SPELL_NO_QI, "Not enough ghost qi for %s.");
		t.add(ModLang.MSG_SPELL_READIED, "%s readied.");
		t.add(ModLang.MSG_GHOST_FIRE_ARMED, "Ghost fire wreathes your hands: your next %s blows set what they strike burning.");
		t.add(ModLang.METHODS_KNOWN, "%s of %s ghost foundations and arts known");
		t.add(ModLang.METHODS_ARTS_ALL, "All %s of its arts are yours to wield.");
		t.add(ModLang.METHODS_ARTS_NEXT, "%s of its %s arts yours to wield; next, %s at %s.");
		t.add(ModLang.METHODS_ARTS_DORMANT, "Its %s arts lie dormant in you.");
		t.add(ModLang.BTN_SPELL_LIST, "Art List");
		t.add(ModLang.LIFE_MODE_HEALTH, "Moves: Health");
		t.add(ModLang.LIFE_MODE_QI, "Moves: Qi");
		t.add(ModLang.LIFE_MODE_YEARS, "Moves: Years");
		t.add(ModLang.MSG_LIFE_MODE, "Life Force Drain and Gain now move %s.");
		t.add(ModLang.MSG_LIFE_NO_YEARS, "It has no years of life to draw on, nor to be given: only a player keeps a lifespan.");
		t.add(ModLang.MSG_LIFE_NO_QI, "You have no qi left to give.");
		t.add(ModLang.MSG_LIFE_YEARS_GIFTED, "%s years of your life given to %s.");
		t.add(ModLang.MSG_LIFE_YEARS_RECEIVED, "%s gave you %s years of their life.");
		t.add(ModLang.MSG_BOUGH_NO_FRUIT, "Hold the Cultivation Fruit you would return to the bough.");
		t.add(ModLang.MSG_BOUGH_NO_TREE, "Look at the leaves of a tree with room beneath them to hang it.");
		t.add(ModLang.MSG_BOUGH_HUNG, "%s Cultivation Fruit returned to the bough: they ripen on from %s years.");
		t.add(ModLang.BTN_GRIEFING_ON, "Grief: On");
		t.add(ModLang.BTN_GRIEFING_OFF, "Grief: Off");
		t.add(ModLang.TIP_GRIEFING, "Whether arts change the land for good. On: craters, cuts, lakes and floods, ice, and fire that spreads. Off: the land is left as it was; the arts' fire catches nothing and puts itself out, and the water they pour drains away. (The gamerule spellGriefing.)");
		t.add(ModLang.TIP_GRIEFING_LOCKED, "Whether arts change the land for good (the gamerule spellGriefing). Only an operator or the world's host may change it.");
		t.add(ModLang.MSG_GRIEFING_ON, "%s let the arts change the land: they leave their mark for good.");
		t.add(ModLang.MSG_GRIEFING_OFF, "%s kept the arts from changing the land: they leave it as it was.");
		t.add(ModLang.METHODS_GHOST_PATH, "Ghost path: %s");
		t.add(ModLang.METHODS_GHOST_PATH_NONE, "Ghost path: not yet begun");
		t.add(ModLang.METHODS_GHOST_PATH_SEALED, "Ghost path: sealed, your meridians not yet opened (a Marrow Cleansing Elixir)");
		t.add(ModLang.METHODS_UNKNOWN_DEEP, "Not yet learned. Its Art Manual is seldom found, and the ghosts who know it seldom teach it.");
		t.add(ModLang.METHODS_ACTIVE, "Practising");
		t.add(ModLang.METHODS_UNKNOWN, "Not yet learned. Its Art Manual lies in a ghost's keeping somewhere: a ghost cultivator, a Ghost King's treasury.");
		t.add(ModLang.BTN_PRACTISE, "Practise");
		t.add(ModLang.SPELLS_COST, "%s ghost qi");
		t.add(ModLang.SPELLS_COOLDOWN, "%s s cooldown");
		t.add(ModLang.SPELLS_NO_COOLDOWN, "no cooldown");
		t.add(ModLang.SPELLS_HARM, "strikes x%s as hard");
		t.add(ModLang.SPELLS_LOCKED, "%s: opens at %s");
		t.add(ModLang.SPELLS_READY, "Ready");
		t.add(ModLang.SPELLS_READIED, "Readied");
		t.add(ModLang.SPELLS_COOLING, "Ready in %s s");
		t.add(ModLang.SPELLS_ON_WHEEL, "Art wheel");
		t.add(ModLang.SPELLS_ARRANGE_HINT, "Drag an art onto a slot of the wheel. Drag a slot off the wheel, or right-click it, to empty it. Hold %s for the wheel, press %s to cast.");
		t.add(ModLang.SPELL_WHEEL_TITLE, "Art Wheel");
		t.add(ModLang.SPELL_WHEEL_HINT, "Click: ready (cast with %s). Right-click: cast now.");
		t.add(ModLang.SPELL_WHEEL_EMPTY, "No arts on the wheel yet. Art Manuals teach them: a heaven scripture's or a ghost foundation's all at once, or a single art.");
		t.add(ModLang.HUD_READIED_SPELL, "Art: %s");
		// The heaven methods (the names, lore, gains and spells are with HeavenMethodText)
		for (QiElement element : QiElement.five()) {
			t.add(ModLang.ELEMENT_PREFIX + element.name().toLowerCase(java.util.Locale.ROOT), switch (element) {
				case WOOD -> "Wood";
				case WATER -> "Water";
				case FIRE -> "Fire";
				case EARTH -> "Earth";
				default -> "Metal";
			});
		}
		t.add(ModLang.ELEMENT_PREFIX + "yin", "Yin"); // ghostly qi's, named in the Codex's Bestiary

		// The five passives (HeavenPassives): each one's name, and its amount on the Methods tab
		for (QiElement element : QiElement.five()) {
			t.add(ModLang.passiveKey(element), switch (element) {
				case WOOD -> "Evergreen Vitality";
				case WATER -> "Ceaseless Flow";
				case FIRE -> "Fury of the Fanned Flame";
				case EARTH -> "Unshaken Mountain Body";
				default -> "Whetted Edge";
			});
			t.add(ModLang.passiveKey(element) + ".amount", switch (element) {
				case WOOD -> "%s health regained each second";
				case WATER -> "+%s qi regained each second";
				case FIRE -> "+%s%% attack speed";
				case EARTH -> "%s%% less harm taken";
				default -> "+%s melee harm";
			});
		}
		t.add(ModLang.MSG_HEAVEN_METHOD_MERIDIANS, "Your meridians are sealed: no heaven scripture takes hold until a Marrow Cleansing Elixir has opened them.");
		t.add(ModLang.MSG_HEAVEN_METHOD_DEAD, "The heaven scriptures are the living's. The dead cultivate the ghost path alone.");
		t.add(ModLang.MSG_HEAVEN_PRACTISED, "Your Qi Circulation now follows the %s.");
		t.add(ModLang.MSG_HEAVEN_NONE_KNOWN, "No method, no cultivation: you know no volume of Qi Circulation, so your meditation gathers nothing. Any cultivator will teach you its first volume (talk to them); or read a Method Manual of it, or sit by a stele that holds it.");
		t.add(ModLang.MSG_HEAVEN_NO_VOLUME, "You hold no Qi Circulation volume for %s: your meditation gathers nothing until you find one (a Method Manual of it, a stele that holds it, a sect elder).");
		t.add(ModLang.HEAVEN_GATE_NONE, "No Qi Circulation volume for %s yet: you can break through, but you will gather nothing there until you find its volume (a Method Manual, a stele, a sect elder).");
		t.add(ModLang.METHOD_GATE_AXES, "Four Axis lies ahead: no method has a volume of it. Your four axes of virtue are your method there, and fill its stages.");
		t.add(ModLang.MSG_AXES_ARE_THE_METHOD, "At Four Axis your axes of virtue are your method: meditation fills nothing, each axis fills its stage.");
		t.add(ModLang.JOURNAL_HEAVEN_METHOD, "A heaven scripture");
		t.add(ModLang.JOURNAL_HEAVEN_METHOD_TEXT, "I learned the %s, a scripture of %s qi. %s");
		t.add(ModLang.MSG_SPELL_NO_HEAVEN_QI, "Not enough qi for %s.");
		t.add(ModLang.MSG_SPELL_NO_HOLD, "Nothing there for the art to take hold of.");
		t.add(ModLang.MSG_YANG_BOMB_SET, "A ball of yang fire waits where you left it. Cast the art again to set it off.");
		t.add(ModLang.MSG_YANG_BOMB_FAR, "Your yang fire is too far away to answer you.");
		t.add(ModLang.MSG_YANG_BOMB_GONE, "Your yang fire gutters out.");
		t.add(ModLang.MSG_NO_EARTH, "There is no earth here for the art to draw on.");
		t.add(ModLang.MSG_ORES_FOUND, "Your consciousness draws %s ores out of the rock.");
		t.add(ModLang.MSG_NO_ORES, "Your consciousness finds no ore within its reach.");
		t.add(ModLang.MSG_PHOENIX_REBORN, "You rise again from your own flames!");
		t.add(ModLang.MSG_LIFE_SEALED, "The treasury's seal holds what grows in it: break the seal first.");
		t.add(ModLang.MSG_LIFE_HOLD_ONE, "Hold a single fruit or herb: a whole stack can't be drawn on at once.");
		// The body one is born with (Physique), body refining (BodyRefining)
		t.add(ModLang.physiqueGradeKey("low"), "Low");
		t.add(ModLang.physiqueGradeKey("mid"), "Mid");
		t.add(ModLang.physiqueGradeKey("high"), "High");
		t.add(ModLang.physiqueGradeKey("supreme"), "Supreme");
		t.add(ModLang.physiqueGradeKey("immortal"), "Immortal");
		physique(t, "five_element_spiritual_roots", "Five Elements Spiritual Roots",
				"Roots of all five elements: any element's scriptures and ways may be learned, and Qi Circulation draws on all five, at the "
						+ "ordinary pace wherever you sit.");
		physique(t, "cursed_meridian_body", "Cursed Meridian Body", "Meridians that leak: qi gathers 0.8 times as fast into a pool 0.8 times as deep.");
		physique(t, "shattered_meridians", "Shattered Meridians",
				"Meridians that will never hold qi: no qi cultivation, no heaven scriptures, no arts. The Body Path is theirs instead: at a "
						+ "mortal's Peak it begins by itself, and the body can be tempered on through all its realms, by meditation and by deeds. "
						+ "It is never the lot of one already cultivating.");
		physique(t, "three_element_spiritual_roots", "Three Elements Spiritual Roots",
				"Roots of three elements only: scriptures and ways of those three alone (any other element's arts are sealed), cultivated 1.5 times "
						+ "as fast, and the faster where their qi runs thick. Five Elements Cycling and Dao Field Attunement, which want all five, never "
						+ "take hold.");
		physique(t, "yin_soul_body", "Yin Soul Body",
				"A soul at home in yin: yin corruption never takes hold of it, and the ghost path is cultivated 1.2 times as fast.");
		physique(t, "heaven_sacred_body", "Heaven Sacred Body",
				"The heavens favour it: no Ritual to the Heavens is wanted at Qi Refining Mid, and the heaven path is cultivated 1.2 times as fast. "
						+ "No devilish method takes hold of it: Corpse Yin Refining, Haunting, Soul River Feast, Rift Haunting, Soul Furnace Refining, "
						+ "Ten Thousand Ghosts Union, Borrowed Life.");
		physique(t, "innate_alchemy_body", "Innate Alchemy Body", "Pills and elixirs brewed by its hands work twice as strongly.");
		physique(t, "true_element_spiritual_root", "True Element Spiritual Root",
				"A single pure root: one element's scriptures and ways alone (any other element's arts are sealed), cultivated twice as fast, "
						+ "the faster where its qi runs thick and the slower where it is thin. Five Elements Cycling and Dao Field Attunement, which want "
						+ "all five, never take hold.");
		physique(t, "innate_consciousness_body", "Innate Consciousness Body",
				"A Consciousness Domain as wide as a Four Axis cultivator's the day it opens. It never grows past that.");
		physique(t, "blessed_meridian_body", "Blessed Meridian Body",
				"Wide, clean meridians: qi gathers 1.5 times as fast into a pool 1.5 times as deep, and Qi Sense opens from a mortal's first day.");
		physique(t, "jade_poison_body", "Jade Poison Body",
				"No medicinal toxicity ever builds up, and the qi of pills and spirit fruit is refined the moment it is taken. No poison nor wither "
						+ "takes hold of it, and its blows poison what they strike, the more strongly the higher its realm.");
		physique(t, "fallen_true_immortal", "Fallen True Immortal",
				"An immortal reborn in a mortal body: any element, and five times the pace on both paths.");
		physique(t, "ghost_devil_body", "Ghost Devil Body",
				"Half the dead's already: the ghost path at twice the pace, and a Ghost King's form of its own anywhere, even among the living, "
						+ "as strong as its ghost path allows. In that form it has the whole of its ghost path's strength, as the dead do; in its "
						+ "human form, half, as any living cultivator's ghost path gives. Find a ghost foundation of a deeper realm and the ghost path leaps to it. "
						+ "The heavens' rites are not for it: Heaven-Petitioning Rites never takes hold.");
		physique(t, "heavenly_thunder_body", "Heavenly Thunder Body",
				"A tribulation's lightning feeds it instead of harming it: every bolt taken becomes cultivation and qi.");
		physique(t, "spirit_eye_body", "Spirit-Eye Body",
				"Eyes open to what others can't see: from its first day, as if the Ghost Eye were always open, it sees souls and the dead clearly, "
						+ "and the dead and the Method Steles even through walls within 32 blocks, for nothing.");
		physique(t, "nine_yang_body", "Nine Yang Body",
				"A body of the blazing sun: fire and lava never burn it. The heaven path is cultivated 1.3 times as fast; the ghost path, yin to its "
						+ "yang, at half the pace. The deepest yin is barred to it: Corpse Yin Refining, Yellow Springs Immersion and Soul Furnace "
						+ "Refining never take hold.");
		physique(t, "starborn_body", "Starborn Body",
				"Born under the stars: the void bears it from Core Formation, a realm before anyone else. A star's heat never burns it, space's thin qi "
						+ "is whole to it, and it flies through space 1.5 times as fast, paying the years of its flight there by as much less.");
		physique(t, "ancient_holy_body", "Ancient Holy Body",
				"A body of the ancient sages: health and strength 1.3 times another's, a tribulation's strikes a quarter weaker, and its tempering "
						+ "twice as fast.");
		physique(t, "blood_demon_body", "Blood Demon Body", "It feeds on the blood it spills: every blow it deals heals it by 15%% of the harm done. "
				+ "No righteous method takes hold of it: Heaven-Petitioning Rites, Incense and Faith, Judgement Hall Service.");
		physique(t, "hundred_refinements_body", "Hundred Refinements Body", "Refined in a hundred fires: one stat point more at every breakthrough.");
		physique(t, "primordial_chaos_body", "Primordial Chaos Body",
				"The chaos from before heaven and earth parted: meditation feeds both paths at once, each at its full pace, no element is barred to it, "
						+ "and its arts strike a quarter harder. The heavens hate it: every tribulation strikes half as many times again.");
		physique(t, "heaven_defying_body", "Heaven-Defying Body",
				"The heavens can't strike it down: a tribulation's killing strike leaves it one heart, and the tribulation fails instead. No failed "
						+ "tribulation costs it a stage or its cultivation: it may face the heavens again at once. It asks no leave of the heavens (no "
						+ "Ritual to the Heavens), but the heaven path comes to it at 0.75 times the pace, and the righteous sense something wrong in it "
						+ "(-15 regard). Nor will it bow to them: Heaven-Petitioning Rites and Incense and Faith never take hold.");
		physique(t, "soul_devouring_body", "Soul-Devouring Body",
				"It feeds on souls: every cultivator it slays, players too, gives it a tenth of what the victim's stage takes, on the path it "
						+ "cultivates. Each righteous or neutral one drags its own path toward the devilish, and the righteous think the less of it "
						+ "(-20 regard). No righteous method takes hold of it: Heaven-Petitioning Rites, Incense and Faith, Judgement Hall Service.");
		physique(t, "eternal_reincarnation_body", "Eternal Reincarnation Body",
				"The rarest of all, and no gift to cultivation: a Low grade's talent and pace. A soul that never forgets: when its life is spent "
						+ "or its soul scatters, it is born again with this same body and all its cultivation, every realm, stage, scripture and art on each "
						+ "path, its years begun anew (a Rebirth Pill has no hold on it). Whoever keeps at it reaches True Immortal in the end.");
		physique(t, "myriad_form_body", "Myriad Form Body",
				"As rare as the Eternal Reincarnation Body: born with two more physiques at once, of Mid to Supreme grade and never two that clash, "
						+ "with all their gifts.");
		t.add(ModLang.bodyRefiningKey("peak"), "Mortal Peak");
		t.add(ModLang.bodyRefiningKey("copper_skin"), "Copper Skin");
		t.add(ModLang.bodyRefiningKey("iron_flesh"), "Iron Flesh");
		t.add(ModLang.bodyRefiningKey("steel_sinew"), "Steel Sinew");
		t.add(ModLang.bodyRefiningKey("jade_bone"), "Jade Bone");
		t.add(ModLang.bodyRefiningKey("silver_marrow"), "Silver Marrow");
		t.add(ModLang.bodyRefiningKey("golden_blood"), "Golden Blood");
		t.add(ModLang.bodyRefiningKey("diamond_heart"), "Diamond Heart");
		t.add(ModLang.bodyRefiningKey("star_forged_body"), "Star-Forged Body");
		t.add(ModLang.bodyRefiningKey("heaven_bone_body"), "Heaven-Bone Body");
		t.add(ModLang.bodyRefiningKey("undying_body"), "Undying Body");
		t.add(ModLang.bodyRefiningKey("indestructible_body"), "Indestructible Body");
		// The Body Path's ladder past the Indestructible Body (BodyPath, the user's "Go, all three parts", 2026-11-01): beside Earth Immortal to Heavenly Lord.
		t.add(ModLang.bodyRefiningKey("earth_bearing_body"), "Earth-Bearing Body");
		t.add(ModLang.bodyRefiningKey("sky_pillar_body"), "Sky-Pillar Body");
		t.add(ModLang.bodyRefiningKey("imperishable_gold_body"), "Imperishable Gold Body");
		t.add(ModLang.bodyRefiningKey("primordial_saint_body"), "Primordial Saint Body");
		t.add(ModLang.bodyRefiningKey("chaos_tempered_body"), "Chaos-Tempered Body");
		t.add(ModLang.bodyRefiningKey("body_of_heaven_and_earth"), "Body of Heaven and Earth");
		t.add(ModLang.MSG_PHYSIQUE_BORN, "You were born with a %s (%s grade).");
		t.add(ModLang.MSG_PHYSIQUE_ROOTS, "Your roots are of %s.");
		t.add(ModLang.MSG_PHYSIQUE_WRONG_ELEMENT, "Your roots won't take %s qi: only %s scriptures can be learned with your body.");
		t.add(ModLang.MSG_PHYSIQUE_SHATTERED, "Your meridians are shattered: they will never hold qi. Temper your body instead.");
		t.add(ModLang.MSG_BODY_REFINED, "Your body is refined: %s!");
		t.add(ModLang.MSG_THUNDER_ABSORBED, "Your body drinks in the lightning (+%s cultivation)");
		t.add(ModLang.JOURNAL_PHYSIQUE, "My body");
		t.add(ModLang.JOURNAL_PHYSIQUE_TEXT, "I was born with a %s, a %s grade physique. %s");
		t.add(ModLang.STATS_PHYSIQUE, "Physique: %s (%s, talent ×%s)");
		t.add(ModLang.STATS_ROOTS, "Roots: %s");
		t.add(ModLang.STATS_BODY_REFINING, "Body refining: %s");
		t.add(ModLang.CMD_PHYSIQUE_GET, "%s was born with a %s");
		t.add(ModLang.CMD_PHYSIQUE_SET, "%s now has a %s");
		t.add(ModLang.CMD_PHYSIQUE_UNKNOWN, "No physique called %s");
		t.add(ModLang.MSG_PHYSIQUE_FORMS, "Within it lie two more: %s.");
		t.add(ModLang.JOURNAL_PHYSIQUE_FORM, "Within it, a %s: %s");
		t.add(ModLang.STATS_FORMS, "Forms: %s");
		t.add(ModLang.MSG_DEVOURED, "You devour %s's cultivation: +%s.");
		t.add(ModLang.MSG_DEVOURED_DRAG, "Their blood drags your path toward the devilish (-%s): %s");
		t.add(ModLang.MSG_DEVOURED_FALL, "%s devoured your cultivation: you fall to %s.");
		t.add(ModLang.MSG_TRIB_DEFIED, "The heavens cannot strike you down! Their tribulation breaks against you, and fails.");
		t.add(ModLang.MSG_TRIB_HOLDS, "Your cultivation holds: you stand at %s still, and may face the tribulation again.");
		t.add(ModLang.MSG_REINCARNATED, "Your Eternal Reincarnation Body carries you on: nothing of your cultivation lost, a new life begun at %s.");
		t.add(ModLang.PILL_ALCHEMY_BODY, "Brewed by an Innate Alchemy Body: twice as strong");
		// The storage formations (StorageFormations, StorageFormationItem) and their screen; an old Storage Ring
		t.add(ModItems.STORAGE_RING, "Storage Ring");
		t.add(ModLang.STORAGE_RING_OLD, "An old ring: carried, it unfolds into a storage formation with all it holds");
		for (StorageFormations.Tier tier : StorageFormations.Tier.values()) {
			String name = switch (tier) {
				case LOW -> "Low";
				case MID -> "Mid";
				case HIGH -> "High";
				case SUPREME -> "Supreme";
				case IMMORTAL -> "Immortal";
			};
			t.add(ModLang.storageTier(tier.getId()), name);
			t.add(ModBlocks.storageFormation(tier), name + "-Grade Storage Formation");
		}
		t.add(ModLang.STORAGE_TOOLTIP_STACKS, "A folded space: holds %s stacks");
		t.add(ModLang.STORAGE_TOOLTIP_BOUNDLESS, "A space without end: holds anything, any number of it");
		t.add(ModLang.STORAGE_TOOLTIP_SEAL, "Sealed: only a cultivator of %s can force it");
		t.add(ModLang.STORAGE_TOOLTIP_HOLDS, "Packed up: everything it held is still inside");
		t.add(ModLang.STORAGE_TOOLTIP_USE, "Place it to use it. It stays where it is set: only an empty one can be taken up (sneak + right-click with an empty hand)");
		t.add(ModLang.STORAGE_USED, "%s / %s stacks");
		t.add(ModLang.STORAGE_USED_BOUNDLESS, "%s kinds, no end");
		t.add(ModLang.STORAGE_TITLE, "%s-Grade Storage Formation");
		t.add(ModLang.STORAGE_SEARCH, "Search...");
		t.add(ModLang.STORAGE_EMPTY, "The space is empty.");
		t.add(ModLang.STORAGE_NO_MATCH, "Nothing here matches.");
		t.add(ModLang.STORAGE_REFINE, "Refine");
		t.add(ModLang.STORAGE_REFINE_TO, "Refine into %s grade: %s");
		t.add(ModLang.STORAGE_REFINE_STACKS, "holds %s stacks");
		t.add(ModLang.STORAGE_REFINE_ENDLESS, "holds without end");
		t.add(ModLang.STORAGE_REFINE_REALM, "Needs a cultivator of %s or above");
		t.add(ModLang.STORAGE_REFINE_MASTERY, "Needs %s of Formations");
		t.add(ModLang.STORAGE_REFINE_LAST, "Immortal: there is no grade beyond");
		t.add(ModLang.STORAGE_COUNT, "In the formation: %s");
		t.add(ModLang.STORAGE_TRUST, "Trust");
		t.add(ModLang.STORAGE_TRUST_TIP, "Those you trust open it as you do");
		t.add(ModLang.STORAGE_TRUST_NAME, "A player's name...");
		t.add(ModLang.STORAGE_TRUST_ADD, "Add");
		t.add(ModLang.STORAGE_TRUST_NONE, "You trust no one with it.");
		t.add(ModLang.MSG_STORAGE_LAST_TIER, "This formation is already Immortal grade.");
		t.add(ModLang.MSG_STORAGE_REALM, "Only a cultivator of %s can seal a space of %s grade.");
		t.add(ModLang.MSG_STORAGE_MASTERY, "Only %s of Formations can refine one to %s grade.");
		t.add(ModLang.MSG_STORAGE_COST, "Refining it takes %s %s.");
		t.add(ModLang.MSG_STORAGE_REFINED, "The space within unfolds: %s grade!");
		t.add(ModLang.MSG_STORAGE_NOT_YOURS, "This storage formation isn't yours.");
		t.add(ModLang.MSG_STORAGE_NOT_EMPTY, "Empty it first: a storage formation can only be taken up when it holds nothing.");
		t.add(ModLang.MSG_STORAGE_SEALED, "A seal of %s holds it shut.");
		t.add(ModLang.MSG_STORAGE_MENDED, "You mend the broken seal.");
		t.add(ModLang.MSG_STORAGE_FORCE_BEGIN, "You set to forcing the seal: stay by it for %s seconds.");
		t.add(ModLang.MSG_STORAGE_FORCING, "Forcing the seal: %s%%");
		t.add(ModLang.MSG_STORAGE_FORCED_BY_ANOTHER, "Someone else is forcing this seal.");
		t.add(ModLang.MSG_STORAGE_FORCE_ABANDONED, "You leave the seal: it closes again.");
		t.add(ModLang.MSG_STORAGE_FORCE_DONE, "The seal breaks: the formation is open.");
		t.add(ModLang.MSG_STORAGE_OWNER_FORCED, "%s is forcing the seal of your storage formation %s!");
		t.add(ModLang.MSG_STORAGE_OWNER_BROKEN, "%s has broken the seal of your storage formation %s!");
		t.add(ModLang.MSG_STORAGE_PLACE, "at %s, %s, %s");
		t.add(ModLang.MSG_STORAGE_RING_UNFOLDED, "Your Storage Ring unfolds into a storage formation: everything it held is inside.");
		// The Artifact Forge and its artifacts (ArtifactForgeBlockEntity, ArtifactRecipes, Artifacts, the artifact items)
		t.add(ModBlocks.ARTIFACT_FORGE, "Artifact Forge");
		t.add(ModLang.FORGE_TOOLTIP, "Forges artifacts over a fire: put the materials in one by one, then right-click with an empty hand");
		for (ArtifactGrade grade : ArtifactGrade.values()) {
			String name = switch (grade) {
				case MORTAL -> "Mortal";
				case SPIRIT -> "Spirit";
				case EARTH -> "Earth";
				case HEAVEN -> "Heaven";
				case IMMORTAL -> "Immortal";
			};
			t.add(ModLang.artifactGrade(grade.getId()), name);
			for (ArtifactKind kind : ArtifactKind.values()) {
				if (!kind.has(grade)) continue;
				String thing = switch (kind) {
					case FLYING_SWORD -> "Flying Sword";
					case SABER -> "Saber";
					case SPEAR -> "Spear";
					case GLAIVE -> "Glaive";
					case BANNER -> "Element Banner";
					case GOURD -> "Qi Gourd";
					case JADE -> "Protective Jade";
					case FLAME_BLADE -> "Flame Blade";
					case TIDE_SPEAR -> "Tide Spear";
					case VINE_WHIP -> "Vine Whip";
					case MOUNTAIN_HAMMER -> "Mountain Hammer";
					case GOLDEN_SWORD -> "Golden Light Sword";
					case HUMANOID_FRAME -> "Humanoid Frame";
					case BEE_FRAME -> "Bee Frame";
				};
				t.add(ModItems.artifact(kind, grade), name + " " + thing);
			}
		}
		t.add(ModLang.artifactQuality(Artifacts.Quality.NORMAL.getId()), "Normal");
		t.add(ModLang.artifactQuality(Artifacts.Quality.FINE.getId()), "Fine");
		t.add(ModLang.artifactQuality(Artifacts.Quality.PERFECT.getId()), "Perfect");
		t.add(ModLang.ARTIFACT_QUALITY_NAME, "%s %s");
		t.add(ModLang.ARTIFACT_GRADE_LINE, "%s-grade artifact");
		t.add(ModLang.ARTIFACT_QUALITY_LINE, "%s work: all its powers +%s%%");
		t.add(ModLang.FLYING_SWORD_PERK, "Made to be ridden: Sword Flight on it costs %s%% less qi");
		t.add(ModLang.SABER_PERK, "Heavy and slow: the hardest-hitting blade");
		t.add(ModLang.SPEAR_PERK, "Pierces: each blow also hits up to %s foes behind the target, for %s%% of it");
		t.add(ModLang.GLAIVE_PERK, "Sweeps: each blow also hits everyone within %s blocks of you, for %s%% of it");
		t.add(ModLang.BANNER_NAMED, "%s Banner of %s");
		t.add(ModLang.BANNER_PERK, "Held in either hand: your %s arts strike %s%% harder (a Sacred Vessel's power doesn't add to it)");
		t.add(ModLang.BANNER_NO_ELEMENT, "It bears no element, so it strengthens nothing");
		t.add(ModLang.GOURD_HOLDS, "Holds %s / %s qi");
		t.add(ModLang.GOURD_USE, "Sneak + right-click to pour your qi in, right-click to drink it back");
		t.add(ModLang.GOURD_EMPTY, "The gourd is empty.");
		t.add(ModLang.GOURD_POOL_FULL, "Your qi is already full.");
		t.add(ModLang.GOURD_FULL, "The gourd is full.");
		t.add(ModLang.GOURD_NO_QI, "You have no qi to pour.");
		t.add(ModLang.GOURD_POURED, "You pour %s qi into the gourd (it holds %s).");
		t.add(ModLang.GOURD_DRUNK, "You drink %s qi from the gourd (%s left).");
		t.add(ModLang.JADE_PERK, "Worn as a ring: %s%% of the harm you take comes out of your qi instead (never a tribulation's)");
		t.add(ModLang.FORGE_ADDED, "Added %s. In the forge: %s");
		t.add(ModLang.FORGE_REJECTED, "%s fits nothing the forge could make with what's in it.");
		t.add(ModLang.FORGE_FULL, "The forge can't hold any more.");
		t.add(ModLang.FORGE_READY, "All in for the %s: right-click with an empty hand to begin.");
		t.add(ModLang.FORGE_EMPTY, "The forge is empty.");
		t.add(ModLang.FORGE_CONTENTS, "In the forge: %s");
		t.add(ModLang.FORGE_NEEDS_HEAT, "The forge needs a fire beneath it.");
		t.add(ModLang.FORGE_BEGUN, "The forging of the %s begins: stay close and feed it %s qi a second.");
		t.add(ModLang.FORGE_WORKING, "Forging the %s: %s%%");
		t.add(ModLang.FORGE_STALLED, "The forging stands still: stay within 5 blocks and keep your qi up.");
		t.add(ModLang.FORGE_FAILED, "The forging of the %s fails: the materials burn away.");
		t.add(ModLang.FORGE_DONE, "Forged: %s!");
		t.add(ModLang.FORGE_EMPTIED, "You take the materials back out.");
		t.add(ModLang.FORGE_NEEDS_CORE, "a demon core of %s or above");
		t.add(ModLang.FORGE_NEEDS_TOKEN, "an element's token (blaze powder, a prismarine shard, a sapling, clay or an iron nugget)");
		t.add(ModLang.FORGE_NEEDS_ELEMENT_CORE, "a %s demon core of %s or above");
		// Natal treasures (NatalTreasures, 2026-11-13)
		t.add(ModLang.NATAL_TREASURE, "your natal treasure");
		t.add(ModLang.MSG_NATAL_TOO_LOW, "Only from Core Formation can a treasure be bound to your core.");
		t.add(ModLang.MSG_NATAL_NOT_FORGED, "Only a blade you forged yourself can be bound to your core.");
		t.add(ModLang.MSG_NATAL_OTHERS, "%s is bound to another's core.");
		t.add(ModLang.MSG_NATAL_BOUND, "%s is bound to your core: your natal treasure.");
		t.add(ModLang.MSG_NATAL_UNBIND_ASK, "Unbinding %s will wound your soul. Do it again to unbind it.");
		t.add(ModLang.MSG_NATAL_UNBOUND, "%s is unbound, and your soul is wounded.");
		t.add(ModLang.MSG_NATAL_SEVER_ASK, "Another treasure is bound to your core: binding %s severs that bond and wounds your soul. Do it again to go ahead.");
		t.add(ModLang.MSG_NATAL_BROKEN, "%s breaks, and your soul is wounded.");
		t.add(ModLang.MSG_NATAL_RECALLED, "%s flies to your hand.");
		t.add(ModLang.MSG_NATAL_NOT_FOUND, "Your natal treasure is nowhere in this world's loaded land.");
		t.add(ModLang.MSG_NATAL_IN_HAND, "Your natal treasure is in your hand already.");
		t.add(ModLang.MSG_NATAL_RECALL_QI, "Calling your natal treasure takes %s qi.");
		t.add(ModLang.MSG_NATAL_RECALL_WAIT, "You can call your natal treasure again in %s s.");
		t.add(ModLang.MSG_NATAL_ONLY_OWNER, "Only the one whose core %s is bound to can raise it.");
		t.add(ModLang.TOOLTIP_NATAL_OF, "Natal treasure of %s");
		t.add(ModLang.TOOLTIP_NATAL_MIGHT, "+%s%% to all its owner's blows, by their realm");
		t.add(ModLang.TOOLTIP_FORGED_BY, "Forged by %s");
		// The weapons made of their element (ElementalWeaponItem)
		t.add(ModLang.ELEMENTAL_SHARE, "Each blow adds %s%% of your strike as %s qi, which passes armour");
		t.add(ModLang.FLAME_BLADE_PERK, "Made of living flame: sets what it strikes burning for %s seconds");
		t.add(ModLang.TIDE_SPEAR_PERK, "Made of water: slows what it strikes for %s seconds and puts out its fire");
		t.add(ModLang.VINE_WHIP_PERK, "Made of living wood: roots what it strikes in place for %s seconds (not twice running)");
		t.add(ModLang.MOUNTAIN_HAMMER_PERK, "Made of mountain stone: staggers what it strikes, throwing it back and dazing it for %s seconds");
		t.add(ModLang.GOLDEN_SWORD_PERK, "Made of metal qi: the greatest share of any, cutting straight through armour");
		t.add(ModLang.ART_FLAME_ARC, "Right-click: Flame Arc, a sweep of fire before you, %s blocks deep");
		t.add(ModLang.ART_SURGING_TIDE, "Right-click: Surging Tide, ride a wave up to %s blocks forward, striking and slowing all in the way");
		t.add(ModLang.ART_BINDING_LASH, "Right-click: Binding Lash, lash a foe up to %s blocks away and root it");
		t.add(ModLang.ART_MOUNTAIN_QUAKE, "Right-click: Mountain Quake, slam the ground and stagger all within %s blocks");
		t.add(ModLang.ART_GOLDEN_CRESCENT, "Right-click: Golden Crescent, a crescent of metal qi cutting %s blocks through all in its way");
		t.add(ModLang.ART_COST, "Costs %s%% of your qi; ready again after %s s");
		t.add(ModLang.ART_NO_QI, "Not enough qi for its art (it needs %s).");
		// The legendary weapons (LegendaryWeaponItem, Legends, LeiZhen)
		t.add(ModLang.legendName("ganjiang"), "Ganjiang");
		t.add(ModLang.legendName("moye"), "Moye");
		t.add(ModLang.legendName("tribulation_spear"), "Heaven's Tribulation Spear");
		t.add(ModLang.legendLore("ganjiang"), "The yang sword of the pair, forged by the smith Ganjiang with the fire of his own life");
		t.add(ModLang.legendLore("moye"), "The yin sword of the pair, named for the smith's wife, who gave herself to the furnace to finish them");
		t.add(ModLang.legendLore("tribulation_spear"), "A bolt of heavenly tribulation that never fell: Lei Zhen tamed it, and it drove him mad");
		t.add(ModLang.LEGEND_HOLLOW_LINE, "A hollow echo of the true one: no power answers in it");
		t.add(ModLang.LEGEND_WIELDED_FROM, "Wielded from %s: too heavy for anyone below");
		t.add(ModLang.LEGEND_UNBONDED, "Bonded to no one");
		t.add(ModLang.LEGEND_BONDED_TO, "Bonded to %s");
		t.add(ModLang.LEGEND_STAGE, "Awakened: stage %s of 3");
		t.add(ModLang.LEGEND_GANJIANG_POWER, "Yang: each blow adds %s%% of your strike as fire qi and sets its foe burning for %s seconds");
		t.add(ModLang.LEGEND_MOYE_POWER, "Yin: each blow adds %s%% of your strike as yin, which passes armour, and chills its foe; its blows reach the dead in full");
		t.add(ModLang.LEGEND_PAIR_POWER, "With %s in your other hand: every blow strikes twice, yang fire and yin cold");
		t.add(ModLang.LEGEND_DRAGONS, "Right-click: Twin Dragons, a spirit of each sword you hold flies out and fights for you for %s seconds");
		t.add(ModLang.LEGEND_SPEAR_POWER, "Each blow's lightning adds %s%% of your strike, then leaps on into %s more foes about its target");
		t.add(ModLang.LEGEND_SPEAR_DRINKS, "Held in hand through your own heavenly tribulation, it drinks every third bolt: none of them reaches you");
		t.add(ModLang.LEGEND_SPEAR_DRUNK, "Bolts drunk: %s (+%s%% might, for good)");
		t.add(ModLang.LEGEND_BRAND, "Right-click: Heaven's Brand, a tribulation bolt on the foe you look at, up to %s blocks off. A player it strikes is branded: %s%% more bolts in every heavenly tribulation they face, for good (%s%% at most)");
		t.add(ModLang.LEGEND_HOW_TO_BOND, "Meditate with it in your main hand for two minutes to bond with it");
		t.add(ModLang.LEGEND_HOW_TO_TAME, "Meditate with it in your main hand for two minutes, then survive the three bolts it calls down on you, to bond with it");
		t.add(ModLang.LEGEND_TOO_HEAVY, "%s is too heavy for you and slips from your hand (it is wielded from %s).");
		t.add(ModLang.LEGEND_AWAKENS, "%s wakes further in your hands: stage %s.");
		t.add(ModLang.LEGEND_BONDING, "Bonding with %s: %s%%");
		t.add(ModLang.LEGEND_BONDED, "%s is bonded to you: its powers answer you now.");
		t.add(ModLang.LEGEND_HOLLOW, "This %s is a hollow echo: no power answers in it.");
		t.add(ModLang.LEGEND_NOT_BONDED, "%s won't answer one it isn't bonded to. Meditate with it in hand to bond.");
		t.add(ModLang.LEGEND_TAMING, "The spear turns its lightning on you. Survive three bolts to tame it!");
		t.add(ModLang.LEGEND_BRAND_NONE, "Nobody to brand where you look (within %s blocks).");
		t.add(ModLang.LEGEND_BRANDED, "%s is branded: %s%% more bolts in their tribulations now.");
		t.add(ModLang.LEGEND_BRANDED_YOU, "%s brands you with Heaven's Tribulation Spear. Your heavenly tribulations will bring %s%% more bolts, for good.");
		t.add(ModLang.LEGEND_DRINKS_BOLT, "%s drinks the bolt (%s drunk)");
		t.add(ModLang.LEGEND_STONE_EMPTY, "The stone is empty.");
		t.add(ModLang.LEGEND_TOMB_GUARDED, "The sword won't move while the tomb's blades stand. Beat them first.");
		t.add(ModLang.LEGEND_TOMB_WAKES, "The tomb's old blades wake and rise against you!");
		t.add(ModLang.LEGEND_TOMB_SECOND, "More blades tear themselves out of the ground!");
		t.add(ModLang.LEGEND_TOMB_QUIET, "The tomb falls quiet. %s may be drawn from its stone.");
		t.add(ModLang.LEGEND_MOYE_RISES, "A woman's ghost rises from the pool, a sword of yin in her hand.");
		t.add(ModLang.LEGEND_MOYE_GUARDED, "The sword won't leave the pool while its keeper stands.");
		t.add(ModLang.LEGEND_DRAWN, "%s draws %s from its stone!");
		// Phase 3b's legends
		t.add(ModLang.legendName("xuanyuan_sword"), "Xuanyuan Sword");
		t.add(ModLang.legendName("sun_shooting_bow"), "Sun-Shooting Bow");
		t.add(ModLang.legendName("sea_fixing_needle"), "Sea-Fixing Needle");
		t.add(ModLang.legendLore("xuanyuan_sword"), "The Yellow Emperor's holy sword, with which he slew the war god Chiyou: the bane of evil");
		t.add(ModLang.legendLore("sun_shooting_bow"), "The bow that shot nine of the ten suns out of the sky, each a three-legged crow of gold");
		t.add(ModLang.legendLore("sea_fixing_needle"), "The iron pillar that held the East Sea still, until one took it as a staff that grows and shrinks as you will");
		t.add(ModLang.LEGEND_XUANYUAN_POWER, "Each blow adds %s%% of your strike as golden qi, twice as much against the devilish, demons and the dead; its blows reach the dead in full");
		t.add(ModLang.LEGEND_XUANYUAN_RIGHTEOUS, "It answers the righteous alone, and it won't stay with the devilish");
		t.add(ModLang.LEGEND_JUDGEMENT, "Right-click: Yellow Emperor's Judgement, the sword falls vast from the sky where you look, up to %s blocks off, twice as hard on the evil");
		t.add(ModLang.LEGEND_BOW_POWER, "Needs no arrows: draw it and let go to loose an arrow of sun qi, adding %s%% of your strike as fire and burning what it strikes");
		t.add(ModLang.LEGEND_FALLING_SUN, "Sneak and let go at full draw: Falling Sun, a sun falls where you aim, up to %s blocks off, and bursts into sunfire");
		t.add(ModLang.LEGEND_NEEDLE_POWER, "Each blow adds %s%% of your strike as earth qi and throws its foe back");
		t.add(ModLang.LEGEND_NEEDLE_KEPT, "Kept behind your ear: never dropped when you die");
		t.add(ModLang.LEGEND_AS_YOU_WILL, "Right-click: As You Will, it stretches %s blocks where you look. Sneak and right-click: it grows to a mountain and comes down there");
		t.add(ModLang.LEGEND_XUANYUAN_REFUSES, "%s won't answer one who is not righteous.");
		t.add(ModLang.LEGEND_XUANYUAN_UNWORTHY, "%s won't stir for one who is not righteous.");
		t.add(ModLang.LEGEND_XUANYUAN_LEAVES, "%s won't stay with the devilish: it tears itself from you and flies home to its stone.");
		t.add(ModLang.LEGEND_CHIYOU_RISES, "The shrine shakes. Chiyou's shade rises, the war god the Yellow Emperor slew, and it hunts whoever took the sword!");
		t.add(ModLang.CHIYOU_NAME, "Chiyou's Shade");
		t.add(ModLang.CHIYOU_GONE, "Chiyou's shade loses its prey and sinks back into the earth.");
		t.add(ModLang.LEGEND_CROW_RISES, "The cinder flares. The Golden Crow rises out of the dead sun!");
		t.add(ModLang.LEGEND_CROW_GUARDED, "The bow won't move while the Golden Crow lives. Slay it first.");
		t.add(ModLang.LEGEND_CROW_FALLS, "The Golden Crow falls, and the dead sun's last light goes out. %s may be drawn from its stone.");
		t.add(ModLang.LEGEND_PILLAR_STILL, "The pillar doesn't move.");
		t.add(ModLang.LEGEND_PILLAR_UNMOVED, "The pillar won't move for you. Only one of %s or above can pull it free.");
		t.add(ModLang.LEGEND_NEEDLE_PULLED, "%s pulls %s free! The sea of clouds heaves.");
		t.add(ModLang.LEGEND_AO_GUANG_RISES, "Ao Guang, Dragon King of the East Sea, rises out of the clouds to take back the Needle!");
		t.add(ModLang.AO_GUANG_GONE, "Ao Guang loses sight of the thief and sinks back into the sea of clouds.");
		t.add(ModLang.LEGEND_NEEDLE_KEPT_MSG, "%s is still behind your ear.");
		t.add(ModLang.LEGEND_SUN_GATHERING, "The next sun is still gathering its fire (%s seconds): an arrow flies instead.");
		// Phase 3c's legends
		t.add(ModLang.legendName("pangu_axe"), "Pangu's Axe");
		t.add(ModLang.legendName("azure_dragon_glaive"), "Azure Dragon Glaive");
		t.add(ModLang.legendName("white_tiger_saber"), "White Tiger Saber");
		t.add(ModLang.legendName("vermilion_bird_fan"), "Vermilion Bird Fan");
		t.add(ModLang.legendName("black_tortoise_mace"), "Black Tortoise Mace");
		t.add(ModLang.legendName("yellow_dragon_seal"), "Yellow Dragon Seal");
		t.add(ModLang.legendLore("pangu_axe"), "The axe Pangu woke with in the egg of chaos, that split the clear heavens from the heavy earth");
		t.add(ModLang.legendLore("azure_dragon_glaive"), "The Wood Venerable's glaive: the Azure Dragon of the East coils along its blade");
		t.add(ModLang.legendLore("white_tiger_saber"), "The Metal Venerable's saber: the White Tiger of the West, the keenest edge under heaven");
		t.add(ModLang.legendLore("vermilion_bird_fan"), "The Fire Venerable's fan: each feather of it a feather of the Vermilion Bird of the South");
		t.add(ModLang.legendLore("black_tortoise_mace"), "The Water Venerable's mace: the Black Tortoise of the North's shell, the serpent wound about it");
		t.add(ModLang.legendLore("yellow_dragon_seal"), "The Earth Venerable's seal: the Yellow Dragon of the Centre, the weight of the land in its stamp");
		t.add(ModLang.LEGEND_AXE_POWER, "Each blow adds %s%% of your strike as metal qi");
		t.add(ModLang.LEGEND_AXE_CLEAVES, "Its blows pass every ward and shatter any barrier; foes' Law domains have no hold on you, and one whose owner it strikes folds");
		t.add(ModLang.LEGEND_SPLIT, "Right-click: Split Heaven and Earth, a cleave %s blocks along the land where you look: a tear in space runs down it, everyone near it struck, barriers and Law domains on it broken");
		t.add(ModLang.legendSymbolPower("azure_dragon_glaive"), "Wood: each blow adds %s%% of your strike as wood qi, and its roots slow your foe");
		t.add(ModLang.legendSymbolPower("white_tiger_saber"), "Metal: each blow adds %s%% of your strike as metal qi, the keenest of edges");
		t.add(ModLang.legendSymbolPower("vermilion_bird_fan"), "Fire: each blow adds %s%% of your strike as fire qi and sets your foe burning");
		t.add(ModLang.legendSymbolPower("black_tortoise_mace"), "Water: each blow adds %s%% of your strike as water qi, chills your foe and throws it back");
		t.add(ModLang.legendSymbolPower("yellow_dragon_seal"), "Earth: each blow adds %s%% of your strike as earth qi, staggers your foe and brings a flier down");
		t.add(ModLang.LEGEND_SYMBOL_ART, "Right-click: %s, its symbol's own art, cast through it");
		t.add(ModLang.LEGEND_AXE_FALLS, "%s falls out of the heart of the Primordial Chaos!");
		t.add(ModLang.LEGEND_DUEL_HANDED, "%s bows and hands you the %s. The Dao Duel is yours; it keeps its post.");
		t.add(ModLang.MSG_TRIB_BRANDED, "Heaven's brand on you calls down %s more bolts.");
		t.add(ModLang.leiZhenRave(0), "The heavens send another! I will break this one too!");
		t.add(ModLang.leiZhenRave(1), "Thunder, thunder... do you hear it calling your name?");
		t.add(ModLang.leiZhenRave(2), "Nine times nine bolts. No. More. There are always more!");
		t.add(ModLang.leiZhenRave(3), "You are a bolt. You are a bolt! Then come down!");
		// The sect mission board (SectMissions, SectExchange, MissionSlipItem, MissionBoardScreen)
		t.add(ModBlocks.MISSION_BOARD, "Mission Board");
		t.add(ModItems.MISSION_SLIP, "Mission Slip");
		t.add(ModItems.SEALED_LETTER, "Sealed Letter");
		t.add(ModLang.MISSION_BOARD, "Mission Board");
		t.add(ModLang.MISSION_BOARD_OF, "%s: Mission Board");
		t.add(ModLang.MISSION_NO_SECT, "This board belongs to no sect.");
		t.add(ModLang.MISSION_IN_BODY, "The board doesn't know you in this body.");
		t.add(ModLang.MISSION_NOT_DISCIPLE, "Only the disciples of %s take its missions. Ask one of its people to join it.");
		t.add(ModLang.MISSION_TAB_MISSIONS, "Missions");
		t.add(ModLang.MISSION_TAB_EXCHANGE, "Exchange");
		t.add(ModLang.MISSION_CONTRIBUTION, "Contribution: %s");
		t.add(ModLang.MISSION_EARNED, "Earned all told: %s");
		t.add(ModLang.MISSION_HELD, "Taken: %s of %s");
		t.add(ModLang.MISSION_POSTED, "Posted for you today");
		t.add(ModLang.MISSION_NOTHING, "Nothing more is posted for you today. New missions go up each day.");
		t.add(ModLang.MISSION_TAKEN_TAG, "Taken");
		t.add(ModLang.MISSION_TAKE, "Take it");
		t.add(ModLang.MISSION_ABANDON, "Abandon");
		t.add(ModLang.MISSION_HAND_IN, "Hand in");
		t.add(ModLang.MISSION_NEW_SLIP, "A new slip");
		t.add(ModLang.MISSION_GRADE_FOR, "%s, for %s");
		t.add(ModLang.MISSION_PAYS, "Pays %s Contribution, and +%s with the sect");
		t.add(ModLang.MISSION_LASTS, "%s days to see it through once taken");
		t.add(ModLang.MISSION_LEFT, "%s left");
		t.add(ModLang.MISSION_SLAIN, "Slain: %s of %s");
		t.add(ModLang.MISSION_WATCHED, "Watched: %s of %s");
		t.add(ModLang.MISSION_HAVE, "You carry %s of %s");
		t.add(ModLang.MISSION_YEARS, "Each at least %s years old");
		t.add(ModLang.MISSION_CORE_REALM, "Each of %s or above");
		t.add(ModLang.MISSION_TIME_DAYS, "%s %s");
		t.add(ModLang.MISSION_TIME_DAY, "1 day");
		t.add(ModLang.MISSION_TIME_N_DAYS, "%s days");
		t.add(ModLang.MISSION_TIME_HOUR, "1 hour");
		t.add(ModLang.MISSION_TIME_HOURS, "%s hours");
		t.add(ModLang.MISSION_TIME_SOON, "less than an hour");
		t.add(ModLang.MISSION_SAID_DONE, "%s %s");
		t.add(ModLang.MISSION_SAID_TAKEN, "%s has taken on %s");
		t.add(ModLang.missionKind("hunt"), "Hunt");
		t.add(ModLang.missionKind("purge"), "Purge");
		t.add(ModLang.missionKind("gather"), "Gather");
		t.add(ModLang.missionKind("craft"), "Craft");
		t.add(ModLang.missionKind("deliver"), "Deliver");
		t.add(ModLang.missionKind("guard"), "Guard");
		t.add(ModLang.missionGrade("easy"), "Easy");
		t.add(ModLang.missionGrade("fitting"), "Fitting");
		t.add(ModLang.missionGrade("hard"), "Hard");
		t.add(ModLang.missionTitle("hunt"), "Hunt: %s");
		t.add(ModLang.missionTitle("purge"), "Purge: %s");
		t.add(ModLang.missionTitle("gather"), "Gather: %2$s x%1$s");
		t.add(ModLang.missionTitle("brew"), "Brew: %2$s x%1$s");
		t.add(ModLang.missionTitle("forge"), "Forge: %2$s");
		t.add(ModLang.missionTitle("deliver"), "Deliver: a letter to %s");
		t.add(ModLang.missionTitle("guard"), "Guard: the gate watch");
		t.add(ModLang.missionText("hunt"), "A %1$s of %2$s troubles the sect's lands, about %3$s blocks %4$s of the sect. It comes out when you draw near, and fights only you.");
		t.add(ModLang.missionText("hunt_pack"), "A pack of %5$s, each a %1$s of %2$s, prowls the sect's lands about %3$s blocks %4$s of the sect. They come out when you draw near, and fight only you.");
		t.add(ModLang.missionText("hunt_chaos"), "A %1$s of %2$s haunts the Chaos Frontier, about %3$s blocks %4$s of the sect. It comes out of the storm when you draw near, and fights only you.");
		t.add(ModLang.missionText("purge.devilish"), "%1$s, a devilish cultivator of %2$s, preys on the sect's people about %3$s blocks %4$s of the sect. Put an end to them: they come out when you draw near, and fight only you.");
		t.add(ModLang.missionText("purge.righteous"), "%1$s, a righteous zealot of %2$s, hunts the sect's people about %3$s blocks %4$s of the sect. Put an end to them: they come out when you draw near, and fight only you.");
		t.add(ModLang.missionText("gather"), "The sect's stores want %1$s %2$s. Bring them to the board.");
		t.add(ModLang.missionText("brew"), "The alchemy hall wants %1$s %2$s of %3$s grade or better. Brew them, and bring them to the board.");
		t.add(ModLang.missionText("forge"), "The armoury wants a %2$s of %3$s grade or better. Forge it, and bring it to the board.");
		t.add(ModLang.missionText("deliver"), "Carry a sealed letter to %1$s, about %2$s blocks %3$s of the sect, and hand it to any of its people.");
		t.add(ModLang.missionText("guard"), "Keep watch at the gate for %1$s minutes, standing within twelve blocks of it. %2$s waves will come at it; leave it for twenty seconds and the watch is lost.");
		t.add(ModLang.missionDeed("hunt"), "slew the %s");
		t.add(ModLang.missionDeed("purge"), "put an end to %s");
		t.add(ModLang.missionDeed("gather"), "filled the stores with %s");
		t.add(ModLang.missionDeed("brew"), "brewed %s for the alchemy hall");
		t.add(ModLang.missionDeed("forge"), "forged a %s for the armoury");
		t.add(ModLang.missionDeed("deliver"), "carried our letter to %s");
		t.add(ModLang.missionDeed("guard"), "held the gate through the watch");
		t.add(ModLang.missionUndertaking("hunt"), "the hunt for the %s");
		t.add(ModLang.missionUndertaking("purge"), "the purge of %s");
		t.add(ModLang.missionUndertaking("gather"), "the gathering of %s");
		t.add(ModLang.missionUndertaking("brew"), "the brewing of %s");
		t.add(ModLang.missionUndertaking("forge"), "the forging of a %s");
		t.add(ModLang.missionUndertaking("deliver"), "the letter to %s");
		t.add(ModLang.missionUndertaking("guard"), "the gate watch");
		t.add(ModLang.missionPillGrade("low"), "Low");
		t.add(ModLang.missionPillGrade("mid"), "Mid");
		t.add(ModLang.missionPillGrade("high"), "High");
		t.add(ModLang.missionPillGrade("supreme"), "Supreme");
		t.add(ModLang.missionPillGrade("immortal"), "Immortal");
		t.add(ModLang.MSG_MISSION_TAKEN, "Mission taken: %s.");
		t.add(ModLang.MSG_MISSION_HELD_FULL, "You hold %s missions already: see one through, or abandon one, first.");
		t.add(ModLang.MSG_MISSION_ABANDONED, "Mission abandoned: %s.");
		t.add(ModLang.MSG_MISSION_DONE, "Mission done: %s. +%s Contribution (%s now).");
		t.add(ModLang.MSG_MISSION_LAPSED, "Your mission lapsed: %s. The sect thinks a little less of you.");
		t.add(ModLang.MSG_MISSION_BRING, "Bring %s more: %s.");
		t.add(ModLang.MSG_MISSION_QUARRY, "%s comes out of the land!");
		t.add(ModLang.MSG_MISSION_NEW_SLIP, "A new slip for: %s.");
		t.add(ModLang.MSG_MISSION_HAS_SLIP, "You carry its slip already.");
		t.add(ModLang.MSG_WATCH_BEGINS, "The watch begins: hold the gate for %s minutes.");
		t.add(ModLang.MSG_WATCH_WAVE, "They come at the gate!");
		t.add(ModLang.MSG_WATCH_LEFT, "The watch: %s left");
		t.add(ModLang.MSG_WATCH_AWAY, "Back to the gate, or the watch is lost: %s s");
		t.add(ModLang.MSG_WATCH_FAILED, "You left the gate: the watch is lost, and the sect thinks a little less of you.");
		t.add(ModLang.MSG_SLIP_CRUMBLES, "The slip crumbles: its mission is over.");
		t.add(ModLang.MSG_SLIP_POINT, "%s: %s blocks %s");
		t.add(ModLang.MSG_SLIP_HERE, "%s: here");
		t.add(ModLang.MSG_SLIP_ELSEWHERE, "%s: in another world");
		t.add(ModLang.MSG_SLIP_HAND_IN, "%s: hand them in at the board");
		t.add(ModLang.MISSION_SLIP_OF, "A mission of %s, taken by %s");
		t.add(ModLang.MISSION_SLIP_HINT, "Hold it to be shown the way. It crumbles when its mission is over.");
		t.add(ModLang.SEALED_LETTER_HINT, "Hand it to any of the people of %s (talk to one: Ask).");
		t.add(ModLang.EXCHANGE_PRICE, "%s Contribution");
		t.add(ModLang.EXCHANGE_LEFT, "%s of %s left today");
		t.add(ModLang.EXCHANGE_LOCKED, "For %s and above");
		t.add(ModLang.EXCHANGE_BUY, "Exchange");
		t.add(ModLang.MSG_EXCHANGE_BOUGHT, "Exchanged %s Contribution for %s %s.");
		t.add(ModLang.MSG_EXCHANGE_POOR, "That takes %s Contribution; you have %s.");
		t.add(ModLang.MSG_EXCHANGE_SOLD_OUT, "No more of that today.");
		t.add(ModLang.MSG_EXCHANGE_LOCKED, "That is kept for %s and above.");
		t.add(ModLang.SECT_TAB_CONTRIBUTION, "Contribution: %s (earned %s) - missions: %s of %s");
		t.add(ModLang.talkTopic("deliver"), "I carry a sealed letter for your sect.");
		t.add(ModLang.talkTopic("basics"), "I have no method. Will you teach me the basics?");
		// A personal disciple (PersonalDisciples, 2026-11-13)
		t.add(ModLang.talkTopic("take_disciple"), "Will you be my disciple?");
		t.add(ModLang.talkTopic("disciple"), "Disciple, hear me.");
		t.add(ModLang.DISCIPLE_HAVE_ONE, "You have a disciple already.");
		t.add(ModLang.DISCIPLE_MOURNING, "You still mourn your last disciple: %s more days.");
		t.add(ModLang.DISCIPLE_TAKEN, "%s is someone's disciple already.");
		t.add(ModLang.DISCIPLE_TOO_STRONG, "%s is no weaker than you.");
		t.add(ModLang.DISCIPLE_ELDER, "%s is an elder of its sect, no one's disciple.");
		t.add(ModLang.DISCIPLE_OTHER_SECT, "%s's sect won't give one of its own to you.");
		t.add(ModLang.DISCIPLE_OWN_ROAD, "%s has a road of its own.");
		t.add(ModLang.DISCIPLE_NOT_ADMIRED, "%s doesn't think enough of you to follow you.");
		t.add(ModLang.DISCIPLE_TAKEN_SAY, "I will follow you, Master %s, and learn all you would teach me.");
		t.add(ModLang.DISCIPLE_TAKEN_MSG, "%s is your disciple now.");
		t.add(ModLang.DISCIPLE_NOT_YOURS, "You are not my master.");
		t.add(ModLang.DISCIPLE_ORDER_FOLLOW, "Follow me.");
		t.add(ModLang.DISCIPLE_ORDER_STAY, "Stay here.");
		t.add(ModLang.DISCIPLE_ORDER_GUARD, "Guard this place.");
		t.add(ModLang.DISCIPLE_ORDER_RELEASE, "Go your own way.");
		t.add(ModLang.DISCIPLE_METHOD, "Cultivate the %s.");
		t.add(ModLang.DISCIPLE_METHOD_CURRENT, "Its method now");
		t.add(ModLang.DISCIPLE_TEACH, "Learn %s from me.");
		t.add(ModLang.DISCIPLE_TEACH_KNOWN, "Learned already");
		t.add(ModLang.DISCIPLE_TEACH_LOW, "Needs %s");
		t.add(ModLang.DISCIPLE_SAY_FOLLOW, "I follow, Master.");
		t.add(ModLang.DISCIPLE_SAY_STAY, "I will wait here, Master.");
		t.add(ModLang.DISCIPLE_SAY_GUARD, "Nothing will pass here, Master.");
		t.add(ModLang.DISCIPLE_SAY_RELEASED, "Then I go my own way. I won't forget what you taught me.");
		t.add(ModLang.DISCIPLE_RELEASED_MSG, "You let %s go its own way.");
		t.add(ModLang.DISCIPLE_SAY_METHOD, "I will cultivate the %s, Master.");
		t.add(ModLang.DISCIPLE_SAY_TAUGHT, "I have it, Master: %s.");
		t.add(ModLang.DISCIPLE_SAY_PUZZLED, "Master?");
		t.add(ModLang.DISCIPLE_ASKS_PILL, "%s: \"Master, I stand at the gate of %s. A %s would steady me.\" (Give it as a gift.)");
		t.add(ModLang.DISCIPLE_PILL_TAKEN, "%s takes the pill and breaks through into %s.");
		t.add(ModLang.DISCIPLE_DISMAYED, "%s looks away from you, troubled by what you did.");
		t.add(ModLang.DISCIPLE_LEAVES, "%s will not follow one who does such things, and leaves you.");
		t.add(ModLang.DISCIPLE_DIED, "Your disciple %s has fallen. A week must pass before you take another.");
		// Sending one's sect's people out (SectErrands, 2026-11-13).
		t.add(ModLang.errandTask("hunt"), "Hunt");
		t.add(ModLang.errandTask("gather"), "Herbs");
		t.add(ModLang.errandTask("realm"), "Secret Realm");
		t.add(ModLang.errandTask("letter"), "Letter");
		t.add(ModLang.errandState("home"), "At the sect");
		t.add(ModLang.errandState("out"), "Out (%1$s): back in %2$s");
		t.add(ModLang.errandState("returning"), "On the way back");
		t.add(ModLang.errandState("resting"), "Resting from wounds: %s");
		t.add(ModLang.errandState("personal"), "A personal disciple: keeps to their master");
		t.add(ModLang.errandAbout("hunt"), "Hunt a demon beast of %1$s, %2$s to %3$s blocks out. About %4$s. They bring back its demon core, its hide and meat.");
		t.add(ModLang.errandAbout("gather"), "Gather spirit herbs %1$s to %2$s blocks out. About %3$s. The stronger they are, the older and rarer the herbs.");
		t.add(ModLang.errandAbout("realm"), "Go into the %1$s while it stands open. About %2$s. They bring back spirit stones, and now and then a rarity.");
		t.add(ModLang.errandAbout("letter"), "Carry a letter to the %1$s: they will think better of you for it. About %2$s.");
		t.add(ModLang.ERRAND_NOT_FOUNDER, "Only your sect's founder may send its people out.");
		t.add(ModLang.ERRAND_NO_ONE, "Nobody there to send. Look at the board again.");
		t.add(ModLang.ERRAND_AWAY, "%s is not at the sect to be sent.");
		t.add(ModLang.ERRAND_RESTING, "%s is still resting from their wounds.");
		t.add(ModLang.ERRAND_PERSONAL, "%s is a personal disciple, and keeps to their master's side.");
		t.add(ModLang.ERRAND_TOO_MANY, "At most %s of your sect's people may be out at once.");
		t.add(ModLang.ERRAND_NO_REALM, "No secret realm of this world stands open now.");
		t.add(ModLang.ERRAND_NO_SECT, "There is no other sect in this world to write to.");
		t.add(ModLang.ERRAND_HUNT_OF, "a hunt for a demon beast of %s");
		t.add(ModLang.ERRAND_GATHER, "gathering spirit herbs");
		t.add(ModLang.ERRAND_REALM_OF, "into the %s");
		t.add(ModLang.ERRAND_LETTER_TO, "a letter to the %s");
		t.add(ModLang.ERRAND_SENT, "%1$s sets out: %2$s. Back in about %3$s.");
		t.add(ModLang.ERRAND_A_DAY, "a day");
		t.add(ModLang.ERRAND_DAYS, "%s days");
		t.add(ModLang.ERRAND_BACK_DONE, "%1$s is back from their errand (%2$s). The spoils wait at your Formation Core.");
		t.add(ModLang.ERRAND_BACK_WOUNDED, "%1$s came back from their errand (%2$s) wounded. Half the spoils wait at your Formation Core; they must rest a few days.");
		t.add(ModLang.ERRAND_BACK_BREAKTHROUGH, "%1$s is back from their errand (%2$s), and broke through on the road! The spoils wait at your Formation Core.");
		t.add(ModLang.ERRAND_BACK_LOST, "%1$s never came back from their errand (%2$s). Your sect mourns them.");
		t.add(ModLang.ERRAND_TAB, "Send Out");
		t.add(ModLang.ERRAND_OUT_OF, "Out: %s of %s");
		t.add(ModLang.ERRAND_NOBODY, "Your sect has nobody to send yet.");
		t.add(ModLang.ERRAND_SEND_TO, "Send them to:");
		t.add(ModLang.ERRAND_ABOVE, "This is above them: they may come back wounded, or not at all.");
		t.add(ModLang.ERRAND_SEND, "Send");
		t.add(ModLang.ERRAND_SPOILS_WAITING, "Spoils waiting at your Formation Core: %s");
		t.add(ModLang.ERRAND_RANK, "Realm: %s");
		t.add(ModLang.ERRAND_NO_REALM_OPEN, "No secret realm of this world stands open now.");
		t.add(ModLang.ERRAND_NO_LETTER, "There is no other sect in this world to write to.");
		t.add(ModLang.TALK_TEACH_BASICS, "Everyone begins somewhere. Here is Qi Circulation's first volume, the breath every cultivator starts from, and the %s for your first arts. Breathe with %s qi, and keep at it.");
		t.add(ModLang.TALK_TEACH_BASICS_PLAIN, "Everyone begins somewhere. Here is Qi Circulation's first volume, the breath every cultivator starts from. Keep at it.");
		t.add(ModLang.TALK_TEACH_NO_VOLUME, "Your %s, then... But no guidance carries you where your method has no volume: find your realm's volume first.");
		t.add(ModLang.talkLine("deliver", "righteous"), "A letter from %s? You have our thanks, courier. I will see it reaches the elders.");
		t.add(ModLang.talkLine("deliver", "neutral"), "From %s. Fine. I'll pass it on.");
		t.add(ModLang.talkLine("deliver", "devilish"), "A letter from %s... Let's see what they want. You may go, courier.");
		t.add(ModLang.talkLine("deliver.none"), "You carry nothing for us.");
		t.add(ModLang.talkLine("sect.board"), "Our disciples take its missions at the board by the Formation Core, for the sect's contribution.");
		// The Dao Codex (Codex, CodexScreen, CodexState, CodexToast)
		t.add(ModLang.KEY_CODEX, "Open the Dao Codex");
		t.add(ModLang.CODEX_TITLE, "The Dao Codex");
		t.add(ModLang.CODEX_BUTTON, "The Dao Codex (%s)");
		t.add(ModLang.CODEX_LOCKED, "???");
		t.add(ModLang.CODEX_COUNT, "%s of %s pages");
		t.add(ModLang.CODEX_SEALED_NOTE, "A page still closed: %s");
		t.add(ModLang.CODEX_TOAST_NEW, "New in the Codex");
		t.add(ModLang.CODEX_TOAST_MANY, "%s new pages");
		for (Codex.Hint hint : Codex.Hint.values()) t.add(ModLang.codexHint(hint.id()), hint.english());
		Codex.english().forEach((key, text) -> t.add(key, text));
		// The crafts' mastery (CraftMastery, the Stats tab's Crafts page)
		for (CraftMastery.Craft craft : CraftMastery.Craft.values()) t.add(ModLang.craftName(craft.getId()), switch (craft) {
			case ALCHEMY -> "Alchemy";
			case FORGING -> "Forging";
			case FORMATIONS -> "Formations";
			case TALISMANS -> "Talismans";
			case PUPPETRY -> "Puppetry";
		});
		for (CraftMastery.Rank rank : CraftMastery.Rank.values()) t.add(ModLang.craftRank(rank.name().toLowerCase(java.util.Locale.ROOT)), switch (rank) {
			case APPRENTICE -> "Apprentice";
			case ADEPT -> "Adept";
			case MASTER -> "Master";
			case GRANDMASTER -> "Grandmaster";
			case SAINT -> "Saint";
		});
		// JEI's pages for the crafts (client/compat/jei)
		t.add(ModLang.JEI_BREW_TIME, "%s s over a fire");
		t.add(ModLang.JEI_NEVER_FAILS, "Never fails");
		t.add(ModLang.JEI_SURE_FROM, "Never fails from %s");
		t.add(ModLang.JEI_AGED, "Its years set the pill's grade");
		t.add(ModLang.JEI_RARE_HERB, "A rarer herb counts as twice its years");
		t.add(ModLang.JEI_CAULDRON_HOW, "Fill the cauldron with water and light a fire beneath it, then add the ingredients one at a time: the brew begins as soon as they make a recipe.");
		t.add(ModLang.JEI_FORGE_TIME, "%s: %s s over a fire");
		t.add(ModLang.JEI_FORGE_QI, "Draws %s qi a second");
		t.add(ModLang.JEI_FORGE_HOW, "Put the materials in one at a time, then use the forge with an empty hand to begin. It needs a fire beneath it, and draws qi from you while you stay by it.");
		t.add(ModLang.JEI_CORE, "Any demon core of %s or above");
		t.add(ModLang.JEI_ELEMENT_CORE, "A %s demon core of %s or above");
		t.add(ModLang.JEI_TOKEN, "An element's token: it gives the banner its element");
		t.add(ModLang.JEI_REFINING, "Natal refining: %s");
		t.add(ModLang.JEI_NATAL_IN, "Only your own natal treasure can be refined");
		t.add(ModLang.JEI_NATAL_OUT, "The same treasure, risen a grade");
		t.add(ModLang.JEI_TALISMAN_QI, "Takes %s%% of your qi");
		t.add(ModLang.JEI_TALISMAN_HOW, "Hold the Inscription Brush in one hand and Talisman Paper in the other. Use the brush to choose this pattern, then use it again and hold to draw. The redstone is its cinnabar.");
		t.add(ModLang.JEI_BRUSH, "Held in your other hand: each drawing wears it a little");
		t.add(ModLang.MSG_CRAFT_RANK, "Your %s has reached %s.");
		t.add(ModLang.CAULDRON_FAILED, "The brew turns to ash: the %s is ruined.");
		t.add(ModLang.BTN_STAT_CRAFTS, "Crafts");
		t.add(ModLang.CRAFTS_TITLE, "%s: %s");
		t.add(ModLang.CRAFTS_PRACTICE, "Practice %s of %s for %s");
		t.add(ModLang.CRAFTS_PRACTICE_TOP, "Practice %s: the highest rank");
		t.add(ModLang.CRAFTS_ALCHEMY_GRADE, "A pill one grade better %s%% of the time.");
		t.add(ModLang.CRAFTS_ALCHEMY_FAIL, "Brews harder than your rank can fail: the hardest pills %s%% of the time.");
		t.add(ModLang.CRAFTS_ALCHEMY_NEVER_FAILS, "No pill fails in your hands.");
		t.add(ModLang.CRAFTS_ALCHEMY_SECOND, "Two pills from one brew %s%% of the time.");
		t.add(ModLang.CRAFTS_FORGING, "Grown at the Artifact Forge.");
		t.add(ModLang.CRAFTS_FORMATIONS, "Grown by crafting formations.");
		t.add(ModLang.CRAFTS_TALISMANS, "Grown by drawing talismans: harder patterns fail less, and from Adept they can come out Fine or Perfect.");
		t.add(ModLang.CRAFTS_PUPPETRY, "Grown by sealing puppets at the Puppet Workbench (more for bigger frames and better circuits) and by mending their cut lines. Each rank opens new strokes, more of a board's scores to read, and a better Circuit Path.");
		t.add(ModLang.CRAFTS_PUPPETRY_HOLDS, "At this rank: puppets weighing %s slots (a Mortal frame 1, an Immortal 5), heard within %s blocks.");
		t.add(ModLang.CRAFTS_HINT, "Every craft grows with practice.");
		// Talismans (Talismans, TalismanItem)
		t.add(ModLang.TALISMAN_TITLE, "Draw a Talisman");
		t.add(ModLang.TALISMAN_HINT, "Choose a pattern, then hold use to draw it");
		t.add(ModLang.TALISMAN_OPTION, "%s: %s qi, sure from %s");
		t.add(ModLang.MSG_TALISMAN_CHOSEN, "%s chosen: hold use to draw it. Sneak and use to choose another.");
		t.add(ModLang.MSG_TALISMAN_NO_PAPER, "Hold Talisman Paper in your other hand to draw.");
		t.add(ModLang.MSG_TALISMAN_NO_QI_POOL, "You have no qi to draw a talisman with.");
		t.add(ModLang.MSG_TALISMAN_LOW_QI, "Drawing a %s takes %s qi; you have %s.");
		t.add(ModLang.MSG_TALISMAN_NEEDS, "Drawing a %s needs %s.");
		t.add(ModLang.MSG_TALISMAN_SPOILED, "Your stroke slips: the %s is spoiled.");
		t.add(ModLang.MSG_TALISMAN_DRAWN, "You draw a %s.");
		t.add(ModLang.MSG_TALISMAN_DRAWN_FINE, "You draw a %s: %s work.");
		t.add(ModLang.MSG_TALISMAN_UNBOUND, "%s stands too far above the talisman to be bound.");
		t.add(ModLang.MSG_TALISMAN_BOUND, "A talisman binds you where you stand.");
		t.add(ModLang.MSG_TALISMAN_ESCAPE_SEALED, "Space is sealed here: the talisman can't carry you.");
		t.add(ModLang.MSG_TALISMAN_ESCAPE_NO_GROUND, "No safe ground lies that way: the talisman won't carry you.");
		t.add(ModLang.MSG_TALISMAN_CONCEALED, "You fade from notice.");
		t.add(ModLang.MSG_TALISMAN_REVEALED, "You strike, and are noticed again.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_NONE, "You have no Formation Core of your own in this world: the talisman has nowhere to take you.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_START, "The talisman burns: stand still and unhurt for %s seconds.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_LEFT, "Homeward in %s...");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_MOVED, "You stir, and the Homeward Talisman burns out.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_HURT, "You are struck, and the Homeward Talisman burns out.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_GONE, "Your Formation Core is gone, or there is no room beside it: the talisman burns out.");
		t.add(ModLang.MSG_TALISMAN_HOMEWARD_HOME, "The talisman carries you home.");
		t.add(ModLang.MSG_TALISMAN_UNSEALED, "%s stands too far above the talisman to be sealed.");
		t.add(ModLang.MSG_TALISMAN_SEALED, "A talisman seals your qi: no spell and no flight for %s seconds.");
		t.add(ModLang.MSG_QI_SEALED_CAST, "Your qi is sealed: you can't cast.");
		t.add(ModLang.MSG_TALISMAN_REVEALING, "Your eyes see through concealment for %s seconds.");
		t.add(ModLang.TOOLTIP_TALISMAN_THROW, "Throw it");
		t.add(ModLang.TOOLTIP_TALISMAN_BURN, "Burn it (use)");
		t.add(ModLang.TOOLTIP_TALISMAN_DRAWN, "Drawn by %s at %s");
		t.add(ModLang.TOOLTIP_TALISMAN_CAP, "In weaker hands, at most a realm above theirs");
		t.add(ModLang.TOOLTIP_TALISMAN_UNSIGNED, "Of no known hand: as strong as whoever uses it");
		t.add(ModLang.TOOLTIP_TALISMAN_REACH, "Carries you %s blocks the way you face");
		t.add(ModLang.TOOLTIP_TALISMAN_PAPER, "Hold it in one hand and the Inscription Brush in the other to draw a talisman");
		t.add(ModLang.talismanTooltip("fire"), "Bursts into flame where it lands");
		t.add(ModLang.talismanTooltip("five_thunder"), "Calls a bolt of the Five Thunders down where it lands");
		t.add(ModLang.talismanTooltip("frost"), "Bursts into frost where it lands, slowing all it catches");
		t.add(ModLang.talismanTooltip("binding"), "Holds whoever it strikes where they stand for a few seconds");
		t.add(ModLang.talismanTooltip("golden_light"), "A shell of golden light that soaks up harm for half a minute");
		t.add(ModLang.talismanTooltip("divine_speed"), "Swift feet for a minute");
		t.add(ModLang.talismanTooltip("thousand_li_escape"), "Flashes you far the way you face, onto safe ground");
		t.add(ModLang.talismanTooltip("concealment"), "Beasts and cultivators don't notice you for a minute, until you strike");
		t.add(ModLang.talismanTooltip("homeward"), "Stand still and unhurt five seconds: it takes you to your nearest Formation Core in this world");
		t.add(ModLang.talismanTooltip("qi_sealing"), "Whoever it strikes can't cast or fly for a few seconds, the fewer the stronger they are");
		t.add(ModLang.talismanTooltip("revealing"), "For half a minute you see through Concealment barriers, and the hidden are outlined");
		t.add(ModLang.talismanTooltip("circuit_freeze"), "The puppets where it lands stand frozen five seconds, their circuits locked, whatever their realm");
		t.add(ModItems.TALISMAN_PAPER, "Talisman Paper");
		t.add(ModItems.FIRE_TALISMAN, "Fire Talisman");
		t.add(ModItems.FIVE_THUNDER_TALISMAN, "Five Thunder Talisman");
		t.add(ModItems.FROST_TALISMAN, "Frost Talisman");
		t.add(ModItems.BINDING_TALISMAN, "Binding Talisman");
		t.add(ModItems.GOLDEN_LIGHT_TALISMAN, "Golden Light Talisman");
		t.add(ModItems.DIVINE_SPEED_TALISMAN, "Divine Speed Talisman");
		t.add(ModItems.THOUSAND_LI_ESCAPE_TALISMAN, "Thousand-Li Escape Talisman");
		t.add(ModItems.CONCEALMENT_TALISMAN, "Concealment Talisman");
		t.add(ModItems.HOMEWARD_TALISMAN, "Homeward Talisman");
		t.add(ModItems.QI_SEALING_TALISMAN, "Qi-Sealing Talisman");
		t.add(ModItems.REVEALING_TALISMAN, "Revealing Talisman");
		t.add(ModItems.CIRCUIT_FREEZE_TALISMAN, "Circuit-Freeze Talisman");
		t.add(ModEntities.TALISMAN, "Talisman");
		t.add(ModEffects.BOUND, "Bound");
		t.add(ModEffects.GOLDEN_LIGHT, "Golden Light");
		t.add(ModEffects.CONCEALED, "Concealed");
		t.add(ModEffects.QI_SEALED, "Qi Sealed");
		t.add(ModEffects.REVEALING, "Revealing");
		t.add(ModEffects.SOUL_WOUND, "Soul Wound");
		for (CodexMap.World world : CodexMap.World.values()) {
			t.add(world.nameKey(), world.english());
			t.add(world.wayKey(), world.wayEnglish());
		}
		t.add(ModLang.CODEX_QI, "Qi: %s");
		t.add(ModLang.CODEX_QI_BODY, "Qi: as where your body sits, %s");
		t.add(ModLang.CODEX_GHOST_QI, "Ghostly qi: %s");
		t.add(ModLang.CODEX_GHOST_QI_IN_PLACES, "Ghostly qi: %s on its Ancient Battlefields, none elsewhere");
		t.add(ModLang.CODEX_TIMES, "×%s");
		t.add(ModLang.CODEX_RANGE, "%s to %s");
		t.add(ModLang.CODEX_RECOMMENDED, "Recommended realm: %s");
		t.add(ModLang.CODEX_ANY_REALM, "any");
		t.add(ModLang.CODEX_REALM_STAGE, "%s, %s");
		t.add(ModLang.CODEX_HERE, "You are here");
		t.add(ModLang.CODEX_ANYWHERE, "From anywhere");
		t.add(ModLang.CODEX_LOWER_REALMS, "The lower realms");
		t.add(ModLang.CODEX_YOUR_REALM, "Your realm");
		t.add(ModLang.CODEX_CULTIVATED_IN, "Cultivated in: %s");
		t.add(ModLang.CODEX_OVERCOMES, "Overcomes %s");
		t.add(ModLang.CODEX_OVERCOME_BY, "Overcome by %s");
		t.add(ModLang.CODEX_BEAST_REALM, "Realm: %s");
		t.add(ModLang.CODEX_BEAST_STAGE, "%s %s");
		t.add(ModLang.CODEX_BEAST_WITHIN, "%s, %s to %s");
		t.add(ModLang.CODEX_BEAST_YOUR_REALM, "your own");
		t.add(ModLang.CODEX_BEAST_ELEMENT, "Element: %s");
		t.add(ModLang.CODEX_BEAST_HUNTS, "Attacks whoever comes near");
		t.add(ModLang.CODEX_BEAST_FIGHTS_BACK, "Fights only when attacked");
		t.add(ModLang.CODEX_BEAST_DROPS, "Drops:");
		t.add(ModLang.CODEX_BEAST_DROPS_NOTHING, "Drops nothing.");
		t.add(ModLang.codexBeastMoves("ground"), "On foot");
		t.add(ModLang.codexBeastMoves("amphibious"), "On land and in water");
		t.add(ModLang.codexBeastMoves("flying"), "In the air");
		t.add(ModLang.codexBeastMoves("swimming"), "In the water");
		t.add(ModLang.KEY_QUICK_ABILITY, "Use Selected Ability");
		t.add(ModLang.KEY_SADDLE_STRIKE, "Saddle Strike (Your Beast Strikes)");
		t.add(ModLang.KEY_COURSE, "Set a Course (Astral Realm)");
		for (int slot = 1; slot <= PlayerCultivation.WHEEL_SLOTS; slot++) t.add(ModLang.KEY_ABILITY_SLOT_PREFIX + slot, "Ability Wheel Slot " + slot);
		t.add(ModLang.MSG_QUICK_ABILITY_STATE, "%s: %s");
		t.add(ModLang.MSG_QUICK_ABILITY_EMPTY, "Slot %s of your ability wheel is empty (arrange it on the Abilities tab).");
		t.add(ModLang.MSG_SELECTED_ABILITY_NONE, "No ability selected: hold %s and click one to select it.");
		t.add(ModLang.MSG_SELECTED_ABILITY_ASLEEP, "%s can't be used right now.");
		t.add(ModLang.WHEEL_SELECTED, "Selected");
		t.add(ModLang.HUD_SELECTED_ABILITY, "Ability: %s");
		// Detonating the golden core (CoreDetonation)
		t.add(ModLang.MSG_CORE_CONFIRM, "Detonate again within %s seconds to break your golden core. You will die.");
		t.add(ModLang.MSG_CORE_TOO_LATE, "Your core is already breaking. Nothing can stop it now.");
		t.add(ModLang.MSG_CORE_BREAKING, "%s's golden core is breaking apart! Get away!");
		t.add(ModLang.MSG_CORE_FIZZLED, "The core you broke is no longer in the body you stand in. Its light goes out.");
		t.add(ModLang.DEATH_CORE_DETONATION, "%1$s detonated their golden core");
		t.add(ModLang.DEATH_CORE_DETONATION + ".player", "%1$s detonated their golden core against %2$s");
		// The Spatial Tear and travel through the gap
		t.add(ModLang.MSG_GAP_TRAVEL, "The Spatial Gap: each block here is %s in the world. Tear space again to step out.");
		t.add(ModLang.MSG_GAP_TRAVEL_NO_TEAR, "The Spatial Gap: each block here is %s in the world. Fly up through it into the Jade Firmament, or sink through its floor back to the Overworld.");
		t.add(ModLang.MSG_GAP_TRAVEL_SHALLOWS, "The shallows - the world beneath: %s, %s - %s blocks to the crossing");
		t.add(ModLang.MSG_GAP_TRAVEL_UPPER, "The upper layers - the world beneath: %s, %s - %s blocks to the crossing");
		t.add(ModLang.MSG_GAP_TRAVEL_LOWER, "The lower layers - the world beneath: %s, %s - %s blocks to the floor");
		t.add(ModLang.MSG_GAP_SETTLING, "Space settles about your way out...");
		t.add(ModLang.MSG_TEAR_COOLING, "Space hasn't settled from your last tear (%s s).");
		t.add(ModLang.MSG_TEAR_OPEN, "Space tears open before you. Step through it, and any with you, before it closes.");
		t.add(ModLang.MSG_TEAR_NOT_HERE, "Space here won't tear: only the mortal world, the Jade Firmament and the Great Void open onto another realm.");
		t.add(ModLang.MSG_TEAR_NO_QI, "Tearing space open takes %s qi.");
		t.add(ModLang.MSG_TEAR_NO_GHOST_QI, "Tearing space open takes %s ghost qi.");
		t.add(ModLang.MSG_TEAR_OUT, "You tear your way out of the gap at %s, %s.");
		t.add(ModLang.MSG_TEAR_OUT_UPPER, "You tear your way out into the Jade Firmament at %s, %s.");
		t.add(ModLang.MSG_BREACH_OPEN, "You tear the void open: a breach into the Great Void. Stay by it to hold it open for those who follow.");
		t.add(ModLang.MSG_BREACH_TURNED_BACK, "The void's pressure turns you back: only Dao Integration and above may ride a breach.");
		t.add(ModLang.MSG_BREACH_ENTER, "Shattered space. The breach's current carries you up for %s seconds; the void presses on all sides, and its shards strike where the light gathers.");
		t.add(ModLang.MSG_BREACH_CLIMB, "Void Breach: %s blocks to the Great Void");
		t.add(ModLang.MSG_ARRIVE_GREAT_VOID, "The Great Void Realm. Its qi runs %s times the mortal world's: here Void Shattering and above cultivate at their own pace.");
		t.add(ModLang.MSG_TEAR_DOWN, "You tear space open onto the Jade Firmament below.");
		t.add(ModLang.MSG_FALL_TO_FIRMAMENT, "You fall out of the Great Void into the Jade Firmament's sky.");
		t.add(ModLang.MSG_TEAR_IMMORTAL, "Immortal space holds: it will not tear. The Immortal Gate is the only way down.");
		t.add(ModLang.MSG_CLOUDS_BEAR_UP, "The sea of clouds bears you back up. The only way down is the Immortal Gate.");		t.add(ModLang.MSG_GATE_STIRS, "The sky over the Great Void's void sea stirs: the Immortal Gate opens in a minute.");
		t.add(ModLang.MSG_GATE_OPENS, "The Immortal Gate opens over the Shore of Nirvana! For %s minutes the way to the Immortal Realm stands open, and the way down from it.");
		t.add(ModLang.MSG_GATE_CLOSES, "The Immortal Gate closes. It opens again in %s days.");
		t.add(ModLang.MSG_GATE_TURNED_BACK, "The Gate's pressure turns you back: only Entering Nirvana and above may pass.");
		t.add(ModLang.MSG_GATE_ENTER, "You pass into the Immortal Gate. Its light bears you up for %s seconds; its pressure is on you all the way.");
		t.add(ModLang.MSG_GATE_CLIMB, "The Immortal Gate: %s blocks to the Southern Heavenly Gate");
		t.add(ModLang.MSG_ARRIVE_IMMORTAL, "You come through the Southern Heavenly Gate into the Immortal Realm. Immortal qi here: x%s.");
		t.add(ModLang.MSG_GATE_DOWN, "You pass back down through the Immortal Gate onto the Shore of Nirvana.");
		t.add(ModLang.MSG_GATE_SHUT_DAYS, "The Gate is shut. It opens again in %s days.");
		t.add(ModLang.MSG_GATE_SHUT_HOURS, "The Gate is shut. It opens again in %s hours.");
		t.add(ModLang.MSG_CURRENT_SWEPT, "A current of the void takes you, and its light fills your eyes...");
		t.add(ModLang.MSG_CURRENT_LANDED, "The current sets you down on land far from where it found you.");
		t.add(ModLang.MSG_ELDER_RISES, "The blood in the pool stirs: the %s rises out of it to keep what lies there!");
		t.add(ModLang.MSG_STELE_SEALED, "The method carved here is of %s, too deep for this world: its words won't open to you. It is the Immortal Realm's to teach.");
		// A stele touched (SteleTeachings, 2026-11-16): the method it holds, chosen by the heavens for the stele's place, and how to learn it.
		t.add(ModLang.MSG_STELE_HOLDS, "This stele holds %s, a method of the %s.");
		t.add(ModLang.MSG_STELE_HELD, "Its volumes are yours already. Practising it, you cultivate a quarter faster meditating beside it.");
		t.add(ModLang.MSG_STELE_MEDITATE, "Meditate beside it for %s seconds to learn it, whichever qi you draw in.");
		t.add(ModLang.MSG_PHYSIQUE_BARS_METHOD, "Your %s rejects %s: it can't be cultivated with the body you were born with.");
		t.add(ModLang.MSG_METHOD_VOLUMES_TAUGHT, "%s: your volumes now reach %s.");
		t.add(ModLang.MSG_GHOST_NONE_KNOWN, "No method, no cultivation: you know no volume of Netherworld Breathing, so your ghost path gathers nothing. Read a Method Manual of it, sit by a stele that holds it, or find a ghost who teaches.");
		t.add(ModLang.MSG_ART_LEARNED, "Learned the %s: its %s arts are yours, each to wield once your cultivation reaches its stage.");
		t.add(ModLang.MSG_GHOST_ART_LEARNED, "Learned the %s: its arts are yours, each to wield once your ghost path reaches its stage.");
		t.add(ModLang.MSG_ARTS_OPENED, "New arts to wield: %s.");
		// Techniques and their manuals (Technique, TechniqueManualItem), and writing them out
		t.add(ModLang.techniqueKey(Technique.CLONE.getId()), "Clone");
		t.add(ModLang.techniqueKey(Technique.CLONE.getId()) + ".description", "Split a clone off your body and walk in it as yourself: your "
				+ "realm, abilities and arts, half your strength.");
		t.add(ModLang.techniqueKey(Technique.SLEEVE.getId()), "Universe in a Sleeve");
		t.add(ModLang.techniqueKey(Technique.SLEEVE.getId()) + ".description", "Carry others in your sleeve, whatever their realm, up through "
				+ "the Spatial Gap, the Void Breach and the Immortal Gate. The spatial pressure on you doubles for each one.");
		// Since 2026-11-16 the arts' manuals (a scripture's, a ghost foundation's, or one art) and the techniques' jade slips.
		t.add(ModItems.TECHNIQUE_MANUAL, "Art Manual");
		t.add(ModLang.ITEM_SPELL_MANUAL_OF, "Art Manual: %s");
		t.add(ModItems.TECHNIQUE_JADE_SLIP, "Technique Jade Slip");
		t.add(ModLang.ITEM_TECHNIQUE_SLIP_OF, "Technique Jade Slip: %s");
		t.add(ModLang.TOOLTIP_TECHNIQUE_SLIP, "Read it to learn the technique (it isn't used up)");
		t.add(ModLang.TOOLTIP_ART_HEAVEN, "A %1$s scripture, to %3$s: %2$s arts");
		t.add(ModLang.TOOLTIP_ART_READ, "Read it to learn the scripture and all its arts at once, each wielded once your cultivation reaches its stage (it isn't used up)");
		t.add(ModLang.TOOLTIP_ART_GHOST, "A ghost foundation of Qi Refining to %s");
		t.add(ModLang.TOOLTIP_ART_GHOST_OWN, "A ghost art, the dead's own");
		t.add(ModLang.TOOLTIP_ART_READ_GHOST, "Read it to learn it and all its arts at once, each wielded once your ghost path reaches its stage (it isn't used up)");
		t.add(ModLang.TOOLTIP_MANUAL, "Read it to learn what it holds (it isn't used up)");
		t.add(ModLang.TOOLTIP_MANUAL_REALM, "Wants %s");
		t.add(ModLang.TOOLTIP_MANUAL_GHOST, "%s (ghost path)");
		t.add(ModLang.TOOLTIP_MANUAL_AUTHOR, "Written out by %s");
		t.add(ModItems.BLANK_MANUAL, "Blank Manual");
		t.add(ModLang.TOOLTIP_BLANK_MANUAL, "Hold it in one hand and an Inscription Brush in the other, and use the brush to write out a technique or an art you know");
		t.add(ModLang.MSG_MANUAL_LEARNED, "You have learned %s.");
		t.add(ModLang.MSG_MANUAL_KNOWN, "You already know %s.");
		t.add(ModLang.MSG_MANUAL_TOO_LOW, "You can't grasp %s yet: it wants %s.");
		t.add(ModLang.MSG_MANUAL_ROOTS, "Your roots won't take %s's element.");
		t.add(ModLang.MSG_MANUAL_DEAD, "The dead can't take up %s: it is the heaven path's.");
		t.add(ModLang.INSCRIBE_TITLE, "Write Out a Manual");
		t.add(ModLang.INSCRIBE_HINT, "Choose what to write on the Blank Manual");
		t.add(ModLang.INSCRIBE_NONE, "You know nothing that can be written out yet.");
		t.add(ModLang.INSCRIBE_TECHNIQUE, "Technique: %s");
		t.add(ModLang.MSG_INSCRIBED, "You write out %s.");
		// Clone (Clones)
		t.add(ModEntities.CLONE_BODY, "Body");
		t.add(ModLang.MSG_CLONE_BUSY, "Not while your soul is away, in another's body, or in a tribulation.");
		t.add(ModLang.MSG_CLONE_SPLIT, "A clone of you splits off and stands beside you.");
		t.add(ModLang.MSG_CLONE_LOST, "Your clone is beyond reach.");
		t.add(ModLang.MSG_CLONE_INTO, "You are in your clone. Your body sits on in meditation.");
		t.add(ModLang.MSG_CLONE_BACK, "You are back in your body. Your clone stands where you left it.");
		t.add(ModLang.MSG_CLONE_ABSORBED, "You draw your clone back into yourself.");
		t.add(ModLang.MSG_CLONE_HURT, "Your clone is under attack! (%s / %s)");
		t.add(ModLang.MSG_CLONE_MAIN_HURT, "Your body is under attack! (%s / %s)");
		t.add(ModLang.MSG_CLONE_SLAIN, "Your clone was slain, and dissolves. Another can be split off in %s minutes.");
		t.add(ModLang.MSG_CLONE_MAIN_SLAIN, "Your body was slain where it sat. Your clone dissolves with you.");
		t.add(ModLang.MSG_CLONE_FELL, "Your clone dissolves: you wake in your body. Another can be split off in %s minutes.");
		t.add(ModLang.MSG_CLONE_CANNOT, "A clone can't do that: your body can.");
		t.add(ModLang.MSG_CLONE_REFORMING, "Your last clone was lost: another can be split off in %s.");
		t.add(ModLang.MSG_CLONE_DOMAIN_MET, "Your clone's consciousness touches another's: %s (%s)");
		// Universe in a Sleeve (Sleeves, SleeveCommand)
		t.add(ModLang.MSG_SLEEVE_HOW, "Look at someone within %1$s blocks and use this to offer them a place in your sleeve. You carry %2$s of %3$s. "
				+ "Sneak and use it to let them out.");
		t.add(ModLang.MSG_SLEEVE_EMPTY, "Your sleeve is empty.");
		t.add(ModLang.MSG_SLEEVE_OFFER, "You offer %s a place in your sleeve.");
		t.add(ModLang.MSG_SLEEVE_OFFERED, "%s offers to carry you in their sleeve.");
		t.add(ModLang.SLEEVE_ACCEPT, "[Accept]");
		t.add(ModLang.SLEEVE_REFUSE, "[Refuse]");
		t.add(ModLang.SLEEVE_LEAVE, "[Step out]");
		t.add(ModLang.MSG_SLEEVE_NO_OFFER, "Nobody is offering you a place in their sleeve now.");
		t.add(ModLang.MSG_SLEEVE_REFUSED, "%s won't go into your sleeve.");
		t.add(ModLang.MSG_SLEEVE_YOU_REFUSED, "You turn down %s's offer.");
		t.add(ModLang.MSG_SLEEVE_NOT_ON_THE_WAY, "Not here: you can only take someone in out in a world, not on the way between realms.");
		t.add(ModLang.MSG_SLEEVE_FULL, "Your sleeve holds no more than %2$s.");
		t.add(ModLang.MSG_SLEEVE_CANT_TAKE, "%1$s can't be taken into your sleeve now.");
		t.add(ModLang.MSG_SLEEVE_TAKEN, "%s is in your sleeve (%s of %s).");
		t.add(ModLang.MSG_SLEEVE_INSIDE, "You are in %s's sleeve. You'll come out beside them when they arrive.");
		t.add(ModLang.MSG_SLEEVE_COST, "You carry %s in your sleeve. With everyone you bring, the spatial pressure on you is %s times what it would be.");
		t.add(ModLang.MSG_SLEEVE_MID_CLIMB, "Not partway through the climb: wait until you're through.");
		t.add(ModLang.MSG_SLEEVE_LET_OUT, "You let them out of your sleeve.");
		t.add(ModLang.MSG_SLEEVE_OUT, "%s lets you out of their sleeve.");
		t.add(ModLang.MSG_SLEEVE_ARRIVED, "You come out of %s's sleeve beside them.");
		t.add(ModLang.MSG_SLEEVE_CAST_OUT, "%s has fallen: you are cast out of their sleeve!");
		t.add(ModLang.MSG_SLEEVE_BEARER_GONE, "%s is gone: you are set down where they took you in.");
		t.add(ModLang.MSG_SLEEVE_OUT_AWAY, "While you were away, %s let you out of their sleeve.");
		t.add(ModLang.MSG_SLEEVE_NOT_IN, "You aren't in anyone's sleeve.");
		t.add(ModLang.MSG_SLEEVE_CANT_LEAVE, "You can't step out on the way between realms: wait until they arrive.");
		t.add(ModLang.MSG_SLEEVE_STEPPED_OUT, "%s steps out of your sleeve.");
		t.add(ModLang.MSG_SLEEVE_YOU_STEPPED_OUT, "You step out of %s's sleeve.");
		t.add(ModLang.MSG_BODY_DOMAIN_MET, "Your main body's consciousness touches another's: %s (%s)");
		t.add(ModLang.HUD_CLONE_IN, "In your clone");
		t.add(ModLang.HUD_CLONE_MAIN, "Body %s / %s");
		// The scriptures' jade slips of before 2026-11-16, turned into art manuals as soon as they're held (JadeSlipItem).
		t.add(ModItems.JADE_SLIP, "Jade Slip");
		t.add(ModBlocks.DAO_STELE, "Dao Stele");
		t.add(ModLang.METHODS_PAGE_GHOST, "Ghost Path");
		t.add(ModLang.METHODS_PAGE_HEAVEN, "Heaven Path");
		t.add(ModLang.METHODS_HEAVEN_KNOWN, "%s of %s heaven scriptures known");
		t.add(ModLang.METHODS_HEAVEN_EMPTY, "No heaven scriptures learned yet.");
		t.add(ModLang.METHODS_HEAVEN_HINT, "Scriptures teach the heaven path's arts: read an Art Manual of one and all its arts are yours at once, each wielded once your cultivation reaches its stage. What you gather comes from your method (Qi Circulation, from its Method Manuals). Any cultivator will teach you the basics (talk to them); cultivators, sect libraries and old ruins keep Art Manuals.");
		t.add(ModLang.METHODS_HEAVEN_DEAD, "The heaven scriptures are the living's: the dead cultivate the ghost path alone.");
		t.add(ModLang.METHODS_HEAVEN_SEALED, "Heaven scriptures: sealed, your meridians not yet opened (a Marrow Cleansing Elixir)");
		t.add(ModLang.METHODS_HEAVEN_SHARE, "Your roots (%s): %s%% of the qi here, Qi Circulation x%s");
		t.add(ModLang.METHODS_HEAVEN_SEALED_ART, "Sealed: your roots hold no %s, so its arts and passive are closed to you.");
		t.add(ModLang.METHODS_HEAVEN_UNKNOWN, "%s of the %s %s scriptures unknown. Their Art Manuals are kept by cultivators, in sect libraries, "
				+ "ruins and old strongholds; the deepest seldom below the Jade Firmament, the deepest of all in the Great Void.");
		t.add(ModLang.METHODS_HEAVEN_PASSIVE, "%s: %s");
		t.add(ModLang.TALK_TEACH_HEAVEN, "Then listen. This is the %s, as my teachers gave it to me, and the Qi Circulation I breathe by... Sit where the qi of your roots runs thick.");
		t.add(ModLang.TALK_TEACH_HEAVEN_PROGRESS, "Your %s, then. Here, where you falter... (%s minutes' progress)");
		t.add(ModLang.STATS_HEADER, "Stats (cultivation bonus in brackets)");
		t.add(ModLang.STAT_HEALTH, "Max Health: %s (%s)");
		t.add(ModLang.STAT_DAMAGE, "Attack Damage: %s (%s)");
		t.add(ModLang.STAT_SPEED, "Movement Speed: %s (%s)");
		t.add(ModLang.STAT_ARMOR, "Armor: %s (%s)");
		t.add(ModLang.STAT_TOUGHNESS, "Armor Toughness: %s (%s)");
		t.add(ModLang.STAT_KNOCKBACK, "Knockback Resistance: %s (%s)");
		t.add(ModLang.STATUS_MEDITATING, "Meditating...");
		t.add(ModLang.STATUS_IDLE, "Not meditating");
		t.add(ModLang.BTN_MEDITATE, "Meditate");
		t.add(ModLang.BTN_STOP, "Stop Meditating");
		t.add(ModLang.BTN_BREAKTHROUGH, "Breakthrough");

		// Messages
		t.add(ModLang.MSG_START, "You sit and begin gathering qi.");
		t.add(ModLang.MSG_STOP, "You open your eyes, ending your meditation.");
		t.add(ModLang.MSG_INTERRUPTED, "Your meditation was interrupted!");
		t.add(ModLang.MSG_MEDITATION_FELL, "Your qi can no longer hold you up: you fall from your meditation!");
		t.add(ModLang.MSG_BOOST, "Cultivation speed +%s%% (%s)");
		t.add(ModLang.MSG_BOOST_NONE, "Your surroundings no longer aid you.");
		t.add(ModLang.BOOST_PEDESTAL, "1 Spirit Pedestal");
		t.add(ModLang.BOOST_PEDESTALS, "%s Spirit Pedestals");
		t.add(ModLang.BOOST_HEIGHT, "High Altitude");
		t.add(ModLang.BOOST_TRANQUIL, "Tranquil Surroundings");
		t.add(ModLang.MSG_CANNOT, "You need steady, dry ground to meditate.");
		t.add(ModLang.MSG_STAGE_UP, "Your cultivation advances: %s - %s!");
		t.add(ModLang.MSG_BREAKTHROUGH, "Tribulation survived: %s!");
		t.add(ModLang.MSG_NOT_READY, "You are not ready to break through.");
		t.add(ModLang.MSG_BOTTLENECK, "Bottleneck! Break through in the cultivation menu.");
		t.add(ModLang.MSG_QI_FLIGHT_GAINED, "Your golden core can carry you. Double-tap jump to fly.");
		t.add(ModLang.MSG_QI_FLIGHT_EXHAUSTED, "Out of qi! Flight returns at %s%%.");
		t.add(ModLang.MSG_SWORD_FLIGHT_GAINED, "Sword Flight: hold a sword and double-tap jump to ride it.");
		t.add("gamerule.meteorFlightSmashes", "Meteor Flight smashes through blocks");
		t.add("gamerule.breakthroughCarves", "A breakthrough's pillar carves through a roof to the sky");
		t.add(ModLang.MSG_FLIGHT_EXCLUSIVE, "One flight at a time: Qi Flight on, Sword Flight off.");
		t.add(ModLang.MSG_QI_SENSE_GAINED, "You can now peer into the plane of Qi.");
		t.add(ModLang.MSG_SUPPRESS_EXHAUSTED, "Out of qi: your pressure lifts. It returns at %s%%.");
		t.add(ModLang.CONSCIOUSNESS_ALERT_TITLE, "A foreign consciousness touches yours");
		t.add(ModLang.CONSCIOUSNESS_ALERT_DETAIL, "%s - %s");
		t.add(ModLang.CONSCIOUSNESS_UNKNOWN, "Unknown realm");
		t.add(ModLang.PRESSURE, "A higher realm weighs on you!");
		t.add(ModLang.PRESSURE_DETAIL, "Strength and qi -%s%%");
		t.add(ModLang.STATS_PRESSED, "is pressed down to");
		t.add(ModLang.HUD_PRESSURE, "Suppressed -%s%%");
		t.add(ModLang.MSG_TRIB_START, "The heavens notice your ascent to %s! Survive %s strikes!");
		t.add(ModLang.MSG_TRIB_START_SINGLE, "The heavens notice your ascent to %s! Survive the strike!");
		t.add(ModLang.MSG_TRIB_BUSY, "Not during a tribulation.");
		t.add(ModLang.MSG_TRIB_FAILED, "%s failed their breakthrough!");
		t.add(ModLang.MSG_TRIB_FALL, "Backlash! You fall to %s.");
		t.add(ModLang.MSG_TRIB_ABANDONED, "You fled the tribulation. Breakthrough abandoned.");
		t.add(ModLang.MSG_TRIB_FLED, "You fled the tribulation. Backlash! You fall to %s.");
		t.add(ModLang.TRIB_HUD, "Heavenly Tribulation (%s) - strikes left: %s");

		// The mortal path and alchemy
		t.add(ModItems.MARROW_CLEANSING_ELIXIR, "Marrow Cleansing Elixir");
		t.add(ModItems.FOUNDATION_PILL, "Foundation Pill");
		t.add(ModItems.CORE_PILL, "Core Pill");
		t.add(ModItems.QI_GATHERING_PILL, "Qi Gathering Pill");
		t.add(ModItems.CULTIVATION_PILL, "Cultivation Pill");
		t.add(ModBlocks.ALCHEMY_CAULDRON, "Alchemy Cauldron");
		t.add(ModEffects.QI_GATHERING, "Qi Gathering");
		for (PillGrade grade : PillGrade.values()) {
			t.add(ModLang.pillGradeKey(grade.getId()), switch (grade) {
				case LOW -> "Low-Grade %s";
				case MID -> "Mid-Grade %s";
				case HIGH -> "High-Grade %s";
				case SUPREME -> "Supreme-Grade %s";
				case IMMORTAL -> "Immortal-Grade %s";
			});
		}
		t.add(ModLang.MORTAL, "Mortal");
		t.add(ModLang.MORTAL_DETAIL, "Your body is ready. Open your meridians to cultivate.");
		t.add(ModLang.MORTAL_RECIPE, "At Mortal Peak, drink a %s. Brew it in an Alchemy Cauldron: %s.");
		t.add(ModLang.MORTAL_STATS, "Each stage of tempering makes your body a little stronger.");
		t.add(ModLang.MORTAL_HOW, "Fight, mine, sprint, and eat food and raw herbs to temper your body.");
		t.add(ModLang.TEMPERING, "Tempering: %s / %s");
		for (MortalStage stage : MortalStage.values()) {
			t.add(stage.getTranslationKey(), switch (stage) {
				case LOW -> "Mortal Low";
				case MID -> "Mortal Mid";
				case HIGH -> "Mortal High";
				case PEAK -> "Mortal Peak";
			});
		}
		t.add(ModLang.MSG_TEMPERED, "Body tempered: %s!");
		t.add(ModLang.MSG_TEMPERED_PEAK, "Mortal Peak! You're ready for the Marrow Cleansing Elixir.");
		t.add(ModLang.MSG_TEMPER_FULL, "Your body is fully tempered.");
		t.add(ModLang.MSG_ELIXIR_TOO_WEAK, "Your body is too weak. Reach Mortal Peak first.");
		t.add(ModLang.MSG_HERB_EATEN, "+%s tempering");
		t.add(ModLang.NEED_PILL, "%2$s needs a %1$s.");
		t.add(ModLang.PILL_PREPARED, "A pill's power waits to carry you into %s.");
		t.add(ModLang.QI_BOOST_LINE, "Qi Gathering Pill: +%s%%");
		t.add(ModLang.PILL_RESISTANCE_LINE, "Medicinal toxicity: %s%%");
		t.add(ModLang.UNREFINED_LINE, "Unrefined qi: %s");
		t.add(ModLang.MSG_INNER_ENTER, "You close your eyes and turn inward.");
		t.add(ModLang.MSG_INNER_PULLED, "Your body is disturbed! Your soul snaps back.");
		t.add(ModLang.MSG_INNER_TRIBULATION, "Return to your body first.");
		t.add(ModLang.MSG_DEVIATION, "Qi deviation! Your circulation went astray.");
		t.add(ModLang.CIRCULATION_HINT, "[%s] Circulate qi");
		t.add(ModLang.CIRCULATION_STREAK, "Circulation x%s");
		t.add(ModLang.SURGE_CIRCUIT, "Qi surge: tap [%s] as the bead meets each lit point");
		t.add(ModLang.SURGE_ELEMENTS, "Qi surge: tap [%s] on the element that comes next");
		t.add(ModLang.SURGE_BREATH, "Qi surge: hold [%s] as it swells, let go as it shrinks");
		t.add(ModLang.SURGE_SYNC, "In rhythm: %s%%");
		t.add(ModLang.MSG_HARMONY, "Qi harmony: meditation x%s");
		t.add(ModLang.MSG_SURGE_FAILED, "The surge passes.");
		t.add(ModLang.MSG_WISPS, "Stray qi drifts onto your island. Gather it!");
		t.add(ModLang.MSG_WISPS_DONE, "Gathered %s of %s wisps.");
		t.add(ModLang.MSG_SEQUENCE, "The leylines stir. Watch the tiles.");
		t.add(ModLang.MSG_SEQUENCE_GO, "Now walk them in order.");
		t.add(ModLang.MSG_SEQUENCE_FAIL, "The pattern fades.");
		t.add(ModLang.MSG_DEMON, "Your heart demon takes shape!");
		t.add(ModLang.MSG_DEMON_WIN, "Heart demon slain. Your dao heart steadies.");
		t.add(ModLang.MSG_DEMON_LOSE, "Your heart demon overwhelms you!");
		t.add(ModLang.MSG_DEMON_FADE, "Your heart demon fades... for now.");
		t.add(ModLang.MSG_MORTAL_MEDITATE, "Your meridians are sealed. You can't gather qi yet.");
		t.add(ModLang.MSG_NEED_PILL, "Need a %s to enter %s. Eat it here, then break through.");
		t.add(ModLang.MSG_AWAKENED, "Your meridians open. You begin cultivating: %s!");
		t.add(ModLang.MSG_AWAKENED_DEAD, "Your meridians open, even in death: the ghost path is yours.");
		t.add(ModLang.MSG_ALREADY_AWAKENED, "Your meridians are already open.");
		t.add(ModLang.MSG_PILL_PREPARED, "%s absorbed. The way into %s is open (+%s%% head start).");
		t.add(ModLang.MSG_PILL_WRONG_TIME, "This pill is only of use at %s.");
		t.add(ModLang.MSG_PILL_ALREADY, "You have already taken a pill for %s.");
		t.add(ModLang.MSG_PILL_MORTAL, "A mortal body can't absorb this.");
		t.add(ModLang.MSG_PILL_BOTTLENECK, "Bottleneck: the pill would be wasted.");
		t.add(ModLang.MSG_PILL_CULTIVATION, "+%s unrefined qi (%s%% effective). Meditate to refine it.");
		t.add(ModLang.MSG_PILL_QI, "+%s%% qi gathering for %s minutes");
		t.add(ModLang.MSG_FRUIT_MORTAL, "A mortal body can't hold the fruit's qi. Drink a Marrow Cleansing Elixir first.");
		t.add(ModLang.MSG_FRUIT_BOTTLENECK, "Your cultivation can't hold any more right now. The fruit would be wasted.");
		t.add(ModLang.MSG_FRUIT_EATEN, "+%s cultivation");
		t.add(ModLang.PILL_AGE, "Ingredients: %s years old");
		t.add(ModLang.PILL_AGE_SHORT, " (%s years)");
		t.add(ModLang.PILL_RECIPE, "Brewed from: %s");
		t.add(ModLang.PILL_EFFECT_AWAKEN, "Opens a Mortal Peak's meridians");
		t.add(ModLang.PILL_EFFECT_BREAKTHROUGH, "Opens the way into %s");
		t.add(ModLang.PILL_EFFECT_START, "Start %s%% of the way into the new stage");
		t.add(ModLang.PILL_EFFECT_QI, "+%s%% qi gathering for %s minutes");
		t.add(ModLang.PILL_EFFECT_CULTIVATION, "+%s%% of your stage's cultivation");
		t.add(ModLang.PILL_EFFECT_RESISTANCE, "Toxicity: works at %s%% right now");
		t.add(ModLang.PILL_WHEN, "Take it at %s");
		t.add(ModLang.CAULDRON_TOOLTIP, "Add water, light a fire below, add ingredients");
		t.add(ModLang.CAULDRON_NEEDS_WATER, "Fill the cauldron with a water bucket first.");
		t.add(ModLang.CAULDRON_EMPTY, "Water ready. Add ingredients.");
		t.add(ModLang.CAULDRON_CONTENTS, "Cauldron: %s (sneak + empty hand to tip out)");
		t.add(ModLang.CAULDRON_ADDED, "%s added. In the cauldron: %s");
		t.add(ModLang.CAULDRON_REJECTED, "%s fits no recipe here.");
		t.add(ModLang.CAULDRON_FULL, "The cauldron can't hold any more ingredients.");
		t.add(ModLang.CAULDRON_EMPTIED, "You tip the ingredients back out.");
		t.add(ModLang.CAULDRON_BREWING, "Brewing %s... %s%%");
		t.add(ModLang.CAULDRON_NEEDS_HEAT, "%s is ready. Light a fire below.");
		t.add(ModLang.CAULDRON_DONE, "%s is ready!");

		// More herbs (see GinsengBlock, SpiritLotusBlock, SpiritDewGrassBlock)
		t.add(ModItems.LINGZHI, "Lingzhi");
		t.add(ModBlocks.LINGZHI, "Lingzhi");
		t.add(ModItems.PURPLE_LINGZHI, "Purple Lingzhi");
		t.add(ModBlocks.PURPLE_LINGZHI, "Purple Lingzhi");
		t.add(ModItems.HUANGJING, "Huangjing");
		t.add(ModBlocks.HUANGJING, "Huangjing");
		t.add(ModItems.OCHRE_HUANGJING, "Ochre Huangjing");
		t.add(ModBlocks.OCHRE_HUANGJING, "Ochre Huangjing");
		t.add(ModItems.SPIRIT_LOTUS, "Spirit Lotus");
		t.add(ModBlocks.SPIRIT_LOTUS, "Spirit Lotus");
		t.add(ModItems.LINGZHI_SPORES, "Lingzhi Spores");
		t.add(ModItems.PURPLE_LINGZHI_SPORES, "Purple Lingzhi Spores");
		t.add(ModItems.HUANGJING_SEEDS, "Huangjing Seeds");
		t.add(ModItems.OCHRE_HUANGJING_SEEDS, "Ochre Huangjing Seeds");
		t.add(ModItems.SPIRIT_LOTUS_SEEDS, "Spirit Lotus Seeds");
		t.add(ModItems.SPIRIT_DEW, "Spirit Dew");
		t.add(ModBlocks.SPIRIT_DEW_GRASS, "Spirit Dew Grass");
		t.add(ModLang.LOTUS_SEEDS_TOOLTIP, "Place on still water. Grown at %s years; drops seeds when picked");
		t.add(ModLang.DEW_TOOLTIP, "Drink to restore %s%% of your qi");
		t.add(ModLang.MSG_DEW_MORTAL, "A mortal body can't hold the dew's qi.");
		t.add(ModLang.MSG_DEW_FULL, "Your qi is already full.");
		t.add(ModLang.MSG_DEW_DRUNK, "+%s qi");
		t.add(ModLang.PILL_SUBSTITUTE, "Replaces %s in recipes, at twice its age");

		// Alignment
		for (Alignment.Faction faction : Alignment.Faction.values()) {
			t.add(ModLang.factionKey(faction.getId()), switch (faction) {
				case RIGHTEOUS -> "Righteous";
				case NEUTRAL -> "Neutral";
				case DEVILISH -> "Devilish";
			});
		}
		t.add(ModLang.ALIGNMENT_VALUE, "%s (%s)");
		t.add(ModLang.ALIGNMENT_LINE, "Path: %s");
		t.add(ModLang.MSG_ALIGNMENT_UP, "Slaying the wicked strengthens your heart: alignment +%s (%s)");
		t.add(ModLang.MSG_ALIGNMENT_DOWN, "Innocent blood stains your hands: alignment -%s (%s)");

		// NPC cultivators and sects
		t.add(ModEntities.CULTIVATOR, "Cultivator");
		t.add(ModItems.CULTIVATOR_SPAWN_EGG, "Cultivator Spawn Egg");
		// The Netherworld's dead: ghost cultivators, the Gate's keepers, Hungry Ghosts
		t.add(ModEntities.GHOST_CULTIVATOR, "Ghost Cultivator");
		t.add(ModItems.GHOST_CULTIVATOR_SPAWN_EGG, "Ghost Cultivator Spawn Egg");
		t.add(ModEntities.HUNGRY_GHOST, "Hungry Ghost");
		t.add(ModItems.HUNGRY_GHOST_SPAWN_EGG, "Hungry Ghost Spawn Egg");
		// The wild demon beasts (BeastKind) and their spawn eggs; a projectile of theirs; the demon cores they leave (DemonCoreItem)
		for (com.example.defyingtheheavens.BeastKind kind : com.example.defyingtheheavens.BeastKind.values()) {
			String name = switch (kind) {
				case IRON_HIDE_BOAR -> "Iron-Hide Boar";
				case SHADOW_WOLF -> "Shadow Wolf";
				case JADE_VIPER -> "Jade Viper";
				case ROCK_SHELL_TURTLE -> "Rock-Shell Turtle";
				case WIND_HAWK -> "Wind Hawk";
				case FIRE_MONKEY -> "Fire Monkey";
				case BLOODFANG_TIGER -> "Bloodfang Tiger";
				case FROST_APE -> "Frost Ape";
				case EARTHQUAKE_BEAR -> "Earthquake Bear";
				case IRON_JAW_CROCODILE -> "Iron-Jaw Crocodile";
				case LIGHTNING_ANTELOPE -> "Lightning Antelope";
				case EMBER_FOX -> "Ember Fox";
				case GOLDEN_WINGED_ROC -> "Golden-Winged Roc";
				case JADE_SCALED_PYTHON -> "Jade-Scaled Python";
				case HORNED_THUNDER_RHINO -> "Horned Thunder Rhino";
				case FLOOD_DRAGON -> "Flood Dragon";
				case ELDER_WHITE_TIGER -> "Elder White Tiger";
				case NINE_TAILED_FOX -> "Nine-Tailed Fox";
				case MOUNTAIN_LIZARD_KING -> "Mountain-Bearing Lizard King";
				case AZURE_DRAGON -> "Azure Dragon";
				case KUN_PENG -> "Kun-Peng";
				case TRUE_PHOENIX -> "True Phoenix";
				case TRUE_DRAGON -> "True Dragon";
				case CHAOS_FIEND -> "Chaos Fiend";
				case PRIMORDIAL_CHAOS -> "Primordial Chaos";
				case GOLDEN_CROW -> "Golden Crow";
			};
			t.add(ModEntities.beast(kind), name);
			t.add(ModItems.beastEgg(kind), name + " Spawn Egg");
		}
		t.add(ModEntities.BEAST_SHOT, "Beast's Shot");
		t.add("gamerule.demonBeastsSpawn", "Wild demon beasts spawn");
		t.add(ModItems.DEMON_CORE, "Demon Core");
		t.add(ModLang.CORE_NAME, "%s Demon Core");
		t.add(ModLang.CORE_RANK, "Formed at %s");
		t.add(ModLang.CORE_ELEMENT, "Element: %s");
		t.add(ModLang.CORE_FROM, "Taken from: %s");
		t.add(ModLang.CORE_USE, "A demon's whole cultivation, condensed: prized for crafting and artifact forging, and eaten by those who practise Core Devouring");
		t.add(ModItems.DEMON_BLOOD, "Demon Blood");
		// The bodies of the dead (Corpses) and their blood
		t.add(ModBlocks.CORPSE, "Body");
		t.add(ModItems.CULTIVATORS_BLOOD, "Cultivator's Blood");
		t.add(ModLang.CULTIVATORS_BLOOD_NAME, "%s Cultivator's Blood");
		t.add(ModLang.CULTIVATORS_BLOOD_OF, "Drawn from the body of %s");
		t.add(ModLang.CULTIVATORS_BLOOD_USE, "A cultivator's blood, for the devilish arts");
		t.add(ModLang.MSG_CORPSE_WHO, "The body of %s, %s");
		t.add(ModLang.MSG_CORPSE_WHO_MORTAL, "The body of %s, a mortal");
		t.add(ModLang.MSG_CORPSE_BLED, "You draw the blood of %s's body, and your path darkens.");
		t.add(ModLang.MSG_CORPSE_BLED_ALREADY, "Its blood has already been drawn.");
		t.add(ModLang.MSG_CORPSE_BLOOD_SPOILT, "Its blood has gone bad: only a fresh body can be bled.");
		t.add(ModLang.MSG_CORPSE_MORTAL_BLOOD, "A mortal's blood holds no qi.");
		t.add(ModLang.GAMERULE_LEAVE_CORPSES, "The dead leave their bodies");
		t.add(ModLang.GAMERULE_LEAVE_CORPSES + ".description", "Players and cultivators lie where they fall with everything they carried, rotting to bones. Off, what they carried drops as usual.");
		t.add("gamerule.spellCooldowns", "Arts wait out their cooldowns");
		t.add("gamerule.spellGriefing", "Arts change the land for good");
		t.add("gamerule.puppetSoulBinding", "Puppets take slain players' souls");
		t.add("gamerule.puppetSoulBinding.description", "A player slain by a puppeteer or their puppet near one of the puppeteer's puppets with an empty Soul-Binding Ring has their soul drawn into it. Off, no one's soul is taken against their will.");
		secretRealms(t);
		cultivationMethods(t);
		cultivationMethodsPhaseThree(t);
		cultivationMethodsPhaseFour(t);
		cultivationMethodsSecondRound(t);
		t.add(ModLang.BLOOD_NAME, "%s %s Blood");
		t.add(ModLang.BLOOD_UNKNOWN, "Blood of no race known");
		t.add(ModLang.BLOOD_USE, "Drink it: a %1$s awakens its blood to %2$s, and its Demon Path may break through into that realm; a human forms a demon core of it, a half-blood of the %1$s");
		t.add(ModLang.BLOOD_TURN_TIP, "Too much of it, or blood two realms or more above your heaven and ghost paths, and you become a %s");
		t.add(ModLang.MSG_BLOOD_UNKNOWN, "This blood is of no race: it won't take.");
		t.add(ModLang.MSG_BLOOD_ELSEWHERE, "Your own blood is in your own body: not while you're in another's.");
		t.add(ModLang.MSG_BLOOD_DEAD, "The dead have no blood for it to take in.");
		t.add(ModLang.MSG_BLOOD_MORTAL, "Your meridians are sealed: the blood finds nothing to take hold of. Open them first.");
		t.add(ModLang.MSG_BLOOD_OTHER, "Your blood is the %s's: it rejects another race's.");
		t.add(ModLang.MSG_BLOOD_HELD, "Your blood is already awake to %s: this adds nothing.");
		t.add(ModLang.MSG_BLOOD_WARN, "This blood would make you a %s for good, body and look, with no way back. Drink it while sneaking if you mean to.");
		t.add(ModLang.MSG_BLOOD_CORE, "The %s's blood takes hold: a demon core forms in you. Your Demon Path begins at Qi Refining Early; your blood's inheritance is %s.");
		t.add(ModLang.MSG_BLOOD_AWAKENS, "Your blood awakens to %s: your Demon Path may break through into it.");
		t.add(ModLang.MSG_BLOOD_PURITY, "The %s's blood in you grows purer: %s%%.");
		t.add(ModLang.MSG_BLOOD_TURNED, "The blood overwhelms you: you are a %s now, wholly.");
		t.add(ModLang.JOURNAL_HALF_BLOOD, "A Half-Blood");
		t.add(ModLang.JOURNAL_HALF_BLOOD_TEXT, "I drank the %s's blood and a demon core formed in me. I am still human to look at, and to every sect and clan, but I walk the Demon Path now, and my blood gives me its race's gifts at half their strength and its inheritance's arts, %s. The more I drink, the purer it grows: at the whole, or drinking blood far above my other paths, I will become one of them, with no way back.");
		t.add(ModLang.JOURNAL_TURNED, "Turned by Blood");
		t.add(ModLang.JOURNAL_TURNED_TEXT, "The blood I drank has made me a %s, wholly: my body and my look, its gifts at their full strength. My Demon Path is as it was. There is no going back.");
		t.add(ModLang.HALF_BLOOD_LINE, "%s half-blood · blood purity %s%%");
		t.add(ModLang.DEMON_HELD_BY_BLOOD, "Your blood holds your Demon Path at %s: drink %s blood of %s or higher to break through.");
		t.add(ModLang.CMD_BLOODLINE_HALF, "%s is human, a %s half-blood (blood purity %s%%, awake to %s)");
		t.add(ModItems.SECT_PASS, "Sect Guest Pass");
		t.add(ModLang.PASS_NAME, "Guest Pass of %s");
		t.add(ModLang.PASS_BLANK, "A blank token: its sect's people sell them made out");
		t.add(ModLang.PASS_USE, "Carry it and its sect's barrier lets you through, as it does its own");
		t.add(ModLang.PASS_LEFT, "Good for %s more minutes");
		t.add(ModLang.PASS_LAPSED, "Lapsed");
		t.add(ModLang.PASS_BOUND, "Bound to %s: no one else can pass with it");
		t.add(ModLang.MSG_PASS_REVOKED, "You turned on the sect: its guest pass crumbles in your hand.");
		t.add(ModItems.JIANMU_BOUGH_VASE, "Jianmu Bough Vase");
		t.add(ModItems.HEAVEN_FURNACE_CENSER, "Heaven Furnace Censer");
		t.add(ModItems.NINE_PROVINCES_DING, "Nine Provinces Ding");
		t.add(ModItems.IMMORTAL_FORGING_BELL, "Immortal-Forging Bell");
		t.add(ModItems.SEALED_OCEAN_GOURD, "Sealed Ocean Gourd");
		t.add(ModLang.SACRED_VESSEL_USE, "A Sacred Vessel of %s: held in either hand, your arts of it strike %s%% harder");
		t.add(ModLang.SACRED_VESSEL_NURTURE, "Vessel Nurturing: use it sneaking to pour half your qi in and draw it back refined");
		t.add(ModLang.SACRED_VESSEL_LORE, "A relic of the ancients, found still on its altar in the Great Void");
		t.add(ModLang.officialName("ox_head"), "Ox-Head");
		t.add(ModLang.officialName("horse_face"), "Horse-Face");
		t.add(ModLang.officialName("meng_po"), "Meng Po");
		t.add(ModLang.TALK_SOUP, "She ladles a bowl of thin, bitter soup and presses it into your hands. As it goes down, the past grows "
				+ "faint: when the Wheel returns you to life, your body will be washed clean of every pill's poison.");
		t.add(ModLang.TALK_SOUP_LIVING, "\"Not for you, child. You still have a life to remember. Go home.\"");
		t.add(ModLang.MSG_SOUP, "Meng Po's soup: your next life begins free of medicinal toxicity.");
		t.add(ModLang.MSG_SOUP_AGAIN, "You have drunk the soup already. One bowl is enough to forget.");
		t.add(ModLang.MSG_SOUP_LIVING, "Meng Po's soup is for the dead.");
		t.add(ModLang.TALK_TEACH_LEARN, "Listen, then. This is the %s, all of it... Its arts will come to you as your ghost path climbs.");
		t.add(ModLang.TALK_TEACH_PROGRESS, "You know the %s already. Here: this is how I breathe it. (%s minutes' progress.)");
		t.add(ModLang.MSG_TERRACE, "From the Terrace you see, far off, %s.");
		t.add(ModLang.TERRACE_PLACE, "the place you died: %s, near %s, %s, %s");
		t.add(ModLang.JOURNAL_TERRACE, "The Terrace for Gazing Homeward");
		t.add(ModLang.JOURNAL_TERRACE_TEXT, "I looked homeward, and saw %s.");
		t.add(ModLang.JOURNAL_METHOD, "Of the ghost path");
		t.add(ModLang.JOURNAL_METHOD_TEXT, "I learned the %s. %s");
		t.add(ModLang.DIMENSION_OVERWORLD, "the Overworld");
		t.add(ModLang.DIMENSION_NETHER, "the Nether");
		t.add(ModLang.DIMENSION_END, "the End");
		t.add(ModLang.DIMENSION_UPPER_REALM, "the Jade Firmament");
		t.add(ModLang.DIMENSION_GREAT_VOID, "the Great Void Realm");
		t.add(ModLang.DIMENSION_VOID_BREACH, "a Void Breach");
		t.add(ModLang.DIMENSION_IMMORTAL_REALM, "the Immortal Realm");
		t.add(ModLang.DIMENSION_IMMORTAL_PASSAGE, "the Immortal Gate");
		t.add(ModLang.DIMENSION_NETHERWORLD, "the Netherworld");
		// The Astral Realm
		t.add(ModLang.DIMENSION_ASTRAL_VOID, "the Astral Realm");
		t.add(ModLang.DIMENSION_ASTRAL_SURFACES, "a world of the Astral Realm");
		t.add(ModLang.MSG_ASTRAL_TOO_WEAK, "Above you the sky thins to nothing. Only a Nascent Soul could bear the void beyond.");
		t.add(ModLang.MSG_ASTRAL_ENTER, "You rise past the last of the sky into the Astral Realm. The stars lie open before you.");
		t.add(ModLang.MSG_ASTRAL_LAND, "You descend through the sky of %s, a %s world. Its qi: x%s.");
		t.add(ModLang.MSG_ASTRAL_HOME, "You come down through the Overworld's sky.");
		t.add(ModLang.MSG_ASTRAL_LEAVE, "You rise out of the sky of %s into the void.");
		t.add(ModLang.MSG_ASTRAL_HOLD, "The land of %s comes into view...");
		t.add(ModLang.MSG_ASTRAL_STAR_HEAT, "The fire of %s sears you: turn back!");
		t.add(ModLang.ASTRAL_SYSTEM, "The %s system · %s planets");
		t.add(ModLang.ASTRAL_SIGHT_BLOCKS, "%s blocks");
		t.add(ModLang.ASTRAL_SIGHT_SECONDS, "%s s");
		t.add(ModLang.ASTRAL_SIGHT_MINUTES, "%s min");
		t.add(ModLang.ASTRAL_SIGHT_HOURS, "%s h");
		t.add(ModLang.ASTRAL_SIGHT_AWAY, "%s · %s at your sprint");
		t.add(ModLang.ASTRAL_SIGHT_PLANETS, "%s planets");
		t.add(ModLang.ASTRAL_SIGHT_REACHED, "Been there");
		t.add(ModLang.ASTRAL_SIGHT_UNREACHED, "Not been there yet");
		t.add(ModLang.ASTRAL_SIGHT_LANDED, "Landed here");
		t.add(ModLang.ASTRAL_SIGHT_UNLANDED, "Not landed here yet");
		t.add(ModLang.ASTRAL_SIGHT_KIND, "a %s world");
		t.add(ModLang.ASTRAL_SIGHT_QI, "qi x%s");
		t.add(ModLang.ASTRAL_SIGHT_COURSE, "Course");
		t.add(ModLang.ASTRAL_SIGHT_CORPSE, "A corpse realm");
		t.add(ModLang.ASTRAL_SIGHT_UNKEPT, "%s · no keeper");
		t.add(ModLang.ASTRAL_UNREST_QUIET, "Quiet");
		t.add(ModLang.ASTRAL_UNREST_RESTLESS, "Restless");
		t.add(ModLang.ASTRAL_UNREST_STIRRING, "Stirring");
		t.add(ModLang.ASTRAL_UNREST_GROANING, "Groaning");
		t.add(ModLang.ASTRAL_UNREST_RISEN, "Risen");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.FINGER), "a True Immortal's finger");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.THIGH), "a True Immortal's thigh bone");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.HAND), "a True Immortal's hand");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.RIBS), "a True Immortal's rib cage");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.SPINE), "a True Immortal's spine");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.HORN), "a demon Immortal's horn");
		t.add(ModLang.corpseKind(com.example.defyingtheheavens.AstralPlanets.CorpseKind.WING), "a demon Immortal's wing");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_GATE, "Shield: in · out by its dawn gate");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_FREE, "Shield: in and out");
		t.add(ModLang.DIMENSION_CORPSE_REALMS, "a corpse realm of the Astral Realm");
		t.add(ModLang.MSG_CORPSE_ENTER, "You pass through the shield of %s, %s, and come down over its land.");
		t.add(ModLang.MSG_CORPSE_FIRST, "This land is the body of %s, a True Immortal who fell in the war between Heaven and the demons and drifted"
				+ " here. Its shield is a lid over the sky and a wall round the land's edge: below Four Axis you leave only by its gate, a ring of old"
				+ " bone high over one end of the land, open three minutes at each dawn.");
		t.add(ModLang.MSG_CORPSE_LID, "The sky is a shield here and presses you back: below Four Axis only its gate lets you out, at dawn.");
		t.add(ModLang.MSG_CORPSE_WALL, "The shield's wall: the land ends here.");
		t.add(ModLang.MSG_CORPSE_CAUGHT, "The shield catches you and sets you back on the land.");
		t.add(ModLang.MSG_CORPSE_LEAVE, "You rise out through the shield of %s into the void.");
		t.add(ModLang.MSG_CORPSE_GATE_SOON, "Dawn comes in a minute: the gate of %s will open, high over the land's end.");
		t.add(ModLang.MSG_CORPSE_GATE_OPEN, "Dawn: the gate of %s stands open for three minutes. Fly up through its ring to leave.");
		t.add(ModLang.MSG_CORPSE_GATE_CLOSED, "The gate of %s has closed till the next dawn.");
		t.add(ModLang.MSG_TEAR_SHIELD, "The corpse's shield holds space shut: below Four Axis no tear opens through it.");
		t.add(ModLang.ASTRAL_COURSE_SET, "Course set: %s");
		t.add(ModLang.ASTRAL_COURSE_CLEARED, "Course cleared");
		t.add(ModLang.ASTRAL_WHERE_COURSE, "Course: %s, %s blocks off, that way: %s");
		t.add(com.example.defyingtheheavens.ModEntities.VOID_VESTIGE, "Vestige of the Void");
		t.add(ModLang.VESTIGE_NAME, "Vestige of the Void (%s)");
		t.add(ModLang.VESTIGE_CORPSE_NAME, "Vestige of the Corpse (%s)");
		t.add(ModLang.VESTIGE_RISEN_NAME, "%s, Risen (%s)");
		t.add(ModLang.MSG_CORPSE_TREMOR, "The ground shudders: something under the land stirs.");
		t.add(ModLang.MSG_CORPSE_STEP_RESTLESS, "%s grows restless: the ground will shudder now and then, and the rot creeps outward.");
		t.add(ModLang.MSG_CORPSE_STEP_STIRRING, "%s is stirring: by night, Vestiges crawl out of its rot.");
		t.add(ModLang.MSG_CORPSE_STEP_GROANING, "%s groans: its corpse-light thickens over the sky, its qi thins, and the Vestiges come by day too.");
		t.add(ModLang.MSG_CORPSE_RISEN, "%s has risen. The corpse's own Vestige walks its land.");
		t.add(ModLang.MSG_CORPSE_RISEN_DOWN, "The risen %s is put down. The corpse sleeps a little deeper.");
		t.add(ModLang.MSG_CORPSE_OUTBREAK, "Something crawls out of the rot nearby.");
		// The corpse realms' Seats and their keepers (Part G: RealmSeat, SacredMasters)
		t.add(ModLang.MSG_SEAT_TURNED_BARRED, "The shield of %s turns you away: its keeper has barred you.");
		t.add(ModLang.MSG_SEAT_TURNED_CLOSED, "The shield of %s is closed: it lets nobody new in.");
		t.add(ModLang.MSG_SEAT_TURNED_LISTED, "The shield of %s lets in only those its keeper has named.");
		t.add(ModLang.MSG_SEAT_EXILED, "%1$s, keeper of %2$s, bars you from its realm until it pardons you.");
		t.add(ModLang.MSG_SEAT_EXILED_DAYS, "%1$s, keeper of %2$s, bars you from its realm for %3$s days.");
		t.add(ModLang.MSG_SEAT_PUT_OUT, "The shield of %s puts you out into the void.");
		t.add(ModLang.MSG_SEAT_PARDONED, "%1$s, keeper of %2$s, has lifted your exile.");
		t.add(ModLang.MSG_SEAT_RITE_BEGIN, "You kneel at the Seat of %s. Hold the hall's ring for a minute: the corpse will resist, and then the sky will test you.");
		t.add(ModLang.MSG_SEAT_RITE_CALM, "You kneel at the Seat of %s. The Seat is handed on and the corpse lies calm. Hold the hall's ring for a minute, then the sky will test you.");
		t.add(ModLang.MSG_SEAT_RITE_RESIST, "The corpse resists: something crawls out of the ground by the Seat.");
		t.add(ModLang.MSG_SEAT_RITE_BROKE_RING, "The rite breaks: you left the hall's ring.");
		t.add(ModLang.MSG_SEAT_RITE_BROKE_LEFT, "The rite breaks: you left the realm.");
		t.add(ModLang.MSG_SEAT_RITE_BROKE_FELL, "The rite breaks: you fell.");
		t.add(ModLang.MSG_SEAT_RITE_STRIKE, "The lid above answers. A strike of light comes down to test you.");
		t.add(ModLang.MSG_SEAT_TAKEN, "%1$s has taken the Seat of %2$s.");
		t.add(ModLang.MSG_SEAT_TRUE_NAME, "The realm shows its true name: %s.");
		t.add(ModLang.MSG_SEAT_OLD_KEEPER, "%s, the old keeper, bows and sets out for the Great Void.");
		t.add(ModLang.MSG_SEAT_OFFER, "%1$s, keeper of %2$s, has waited a long time for a successor. It would give you its Seat. Kneel at the Seat (%3$s) and %4$s.");
		t.add(ModLang.MSG_SEAT_HANDOVER, "%1$s would hand you the Seat of %2$s. Kneel at the Seat and %3$s.");
		t.add(ModLang.MSG_SEAT_ACCEPT_WORD, "accept");
		t.add(ModLang.MSG_SEAT_ABANDON_ASK, "Abandon the Seat of %s? Its unrest will rise 40. Say it again within 30 seconds to abandon it.");
		t.add(ModLang.MSG_SEAT_ABANDONED, "%1$s has abandoned the Seat of %2$s.");
		t.add(ModLang.MSG_SEAT_DRAWN, "%1$s is drawn into the corpse of %2$s. The Seat stands empty.");
		t.add(ModLang.MSG_SEAT_DRAWN_YOU, "The corpse of %s stirs and draws you in. You're thrown from its Seat, your qi spills away, and a long weakness takes you.");
		t.add(ModLang.MSG_SEAT_FALLEN, "%1$s, keeper of %2$s, has fallen. The Seat stands empty.");
		t.add(ModLang.MSG_SEAT_GATE_DAWN, "The keeper of %s gives its gate back to the dawn.");
		t.add(ModLang.MSG_SEAT_GATE_OPEN, "The keeper of %s opens its gate. Fly up through its ring to leave.");
		t.add(ModLang.MSG_SEAT_GATE_SEALED, "The keeper of %s seals its gate.");
		t.add(ModLang.MSG_SEAT_COMES, "%1$s comes into %2$s.");
		t.add(ModLang.MSG_SEAT_GOES, "%1$s leaves %2$s.");
		t.add(ModLang.MSG_SEAT_STRAIN, "Too many strong arrivals strain %s. The ground shudders and its veins run unsteady.");
		t.add(ModLang.MSG_SEAT_STRAIN_EASES, "The strain on %s eases.");
		t.add(ModLang.MSG_SEAT_BOUND, "Bound to the Seat of %s, your cultivation toward Entering Nirvana gathers at half its pace. Hand the Seat on to be free of it.");
		t.add(ModLang.MSG_SEAT_FORBIDDEN, "The keeper of %s bars your cultivation here.");
		t.add(ModLang.MSG_SEAT_ALLOWED, "The keeper of %s lets you cultivate here again.");
		t.add(ModLang.MSG_SEAT_SPOT, "The veins of %s gather here. For a day this is the richest place in the realm.");
		t.add(ModLang.MSG_SEAT_FED, "The corpse of %1$s takes your offering. Its unrest falls to %2$s.");
		t.add(ModLang.SEAT_TITLE, "Sacred Master of %s");
		t.add(ModLang.MSG_HALL_BARRIER, "The hall's barrier holds: only its keeper builds here.");
		// The Seat's screen (Part G, G2b: SeatScreen)
		String[][] seatScreen = {
				{"title", "The Seat of %s"}, {"unrest", "Unrest %s · %s"},
				{"tab_realm", "Realm"}, {"tab_enter", "Who enters"}, {"tab_gate", "Gate"}, {"tab_cultivation", "Cultivation"},
				{"tab_offerings", "Offerings"}, {"tab_hall", "Hall"},
				{"true_name", "Its true name: %s"}, {"true_name_unknown", "Its true name isn't known yet."},
				{"kept_for", "Kept by %s for %s days."}, {"unrest_line", "Unrest %s: %s."},
				{"strained", "Strained: too many strong arrivals are inside. The ground shudders, the veins run thin."},
				{"on_land", "On its land: %s."}, {"gate_dawn_in", "The gate opens at dawn, in %s min."},
				{"gate_open_now", "The gate stands open for the dawn."}, {"gate_held", "The gate is held open."},
				{"gate_sealed", "The gate is sealed."}, {"map_hint", "Point at a mark on the map for who it is."},
				{"map_you", "You"}, {"map_hall", "The Master's Hall"}, {"map_gate", "The gate"}, {"map_spot", "The best spot"},
				{"map_cultivator", "A cultivator"}, {"map_vestige", "A Vestige of the Corpse"}, {"map_risen", "The risen Vestige"},
				{"shield", "The shield"}, {"open", "Open"}, {"closed", "Closed"}, {"listed", "List"},
				{"shield_open", "Open: anyone may come in but the exiled."}, {"shield_closed", "Closed: nobody new comes in."},
				{"shield_listed", "List: only those named, and your sect if you let it in."},
				{"sect_on", "Your sect: let in"}, {"sect_off", "Your sect: as anyone"},
				{"list", "The list"}, {"exiles", "Exiles"}, {"nobody", "Nobody."}, {"till_pardoned", "till pardoned"}, {"days", "%s days"},
				{"name_hint", "A name"}, {"add", "Add to list"}, {"exile", "Exile"}, {"remove", "Remove %s"}, {"pardon", "Pardon %s"},
				{"gate_title", "The gate's rhythm"}, {"dawn", "Dawn"}, {"held", "Held open"}, {"sealed", "Sealed"},
				{"gate_help", "At its dawn it opens for three minutes. Held open, anyone may fly out at any hour; sealed, none below Four Axis leaves."},
				{"forbidden", "Forbidden to cultivate"}, {"forbid", "Forbid"}, {"allow", "Allow %s"}, {"spot", "The best spot here"},
				{"spot_on", "The best spot: %s, %s, for %s min more."}, {"spot_ready", "The realm's veins gather where you stand, once a day."},
				{"spot_wait", "The veins answer again in %s min."},
				{"offer_help", "The corpse must be fed. Each Supreme spirit stone's worth lowers its unrest by 1."},
				{"in_hand", "In your hand: %s Low stones' worth (%s stones)."}, {"would_take", "It would take %s of them."},
				{"nothing_in_hand", "Hold spirit stones to offer them."}, {"offer", "Offer the stones in hand"},
				{"style", "The hall's style"}, {"style_jade", "Jade"}, {"style_vermilion", "Vermilion"}, {"style_moon", "Moon"},
				{"style_ink", "Ink"}, {"handover", "Hand the Seat on"}, {"handover_help", "Your successor stands in the hall with you; they accept at the Seat."},
				{"abandon", "Abandon the Seat"}, {"abandon_help", "Its unrest rises 40. Press twice within 30 seconds."}};
		for (String[] line : seatScreen) t.add(ModLang.seatScreen(line[0]), line[1]);
		t.add(ModLang.MSG_HALL_STYLE, "The Master's Hall of %s reshapes itself: %s.");
		// Part G, G2c: the NPC keepers in their halls, and their summons in soul.
		t.add(ModLang.MSG_KEEPER_STEPS, "%s steps down from the Seat to face the risen corpse.");
		t.add(ModLang.MSG_KEEPER_RETURNS, "%s returns to the Seat of %s.");
		t.add(ModLang.MSG_KEEPER_HELPED, "%s marks that you stood beside them.");
		t.add(ModLang.MSG_KEEPER_DEPARTS, "%s rises from the Master's Hall and leaves %s for the Great Void.");
		t.add(ModLang.MSG_SUMMONS_DRAWN, "Your soul is drawn to the Master's Hall of %s. Your body sits where you stood.");
		t.add(ModLang.MSG_SUMMONS_BACK, "Your soul returns to your body.");
		t.add(ModLang.MSG_SUMMONS_EMPTY, "The hall stands empty: its keeper is away. Your soul returns.");
		t.add(ModLang.MSG_SUMMONS_ACCEPT, "Use the Seat to accept it (or /astral seat accept).");
		String[][] summons = {
				{"withered", "strong", "You see me as I wish to be seen. Rest a while in my realm; it asks only that you leave it whole."},
				{"withered", "warning", "The corpse stirs at your fighting. I am too worn to mend what you break. Stop, or I bar the gate to you."},
				{"withered", "offer", "I have kept this Seat past my strength. You are a Sacred Vessel with clean hands. Take it from me before the corpse takes me."},
				{"withered", "vessel", "A new Sacred Vessel, born on my land. Come back when you are ready to carry something heavier than yourself."},
				{"withered", "helped", "You stood with me against the risen corpse. I have not forgotten it."},
				{"gracious", "strong", "Welcome. My realm is quiet today, and so am I. Enjoy both while they last."},
				{"gracious", "warning", "You're shaking my realm awake. I'm patient now. I won't always be."},
				{"gracious", "vessel", "Sacred Vessel already? Then you've begun to feel what a realm weighs. Visit me again."},
				{"gracious", "helped", "You stood beside me when the corpse rose. Both my faces remember it."},
				{"dangerous", "strong", "I know your weight. Walk softly here, or my other face is the last one you'll see."},
				{"dangerous", "warning", "Every blow you strike here wakes the dead thing under us. Strike again and you leave by force."},
				{"dangerous", "vessel", "Another Sacred Vessel. Seats are not given to the hungry. Remember that."},
				{"dangerous", "helped", "You fought the risen one at my side. That buys you one mercy. Only one."},
				{"young", "strong", "Strong, aren't you? Not strong enough to sit still for a hundred years, I'd wager. Few are."},
				{"young", "warning", "Please stop fighting on my land. I'm tired of soothing the corpse's temper."},
				{"young", "offer", "At last, a Sacred Vessel. I've sat here so long the Seat knows my shape. Take it, please: kneel at it and it's yours."},
				{"young", "vessel", "You broke through here, on my land! When you hold no Seat, come and find me. I'll be waiting. I'm always waiting."},
				{"young", "helped", "You helped me put the corpse down! Nobody ever helps."},
				{"lightless", "strong", "You carry light in with you. In my realm, light is mine to give or keep. Remember whose sky this is."},
				{"lightless", "warning", "Fight here again and I take the light from your path, and the gate from your back."},
				{"lightless", "vessel", "A Sacred Vessel, made under my sky. Learn to keep a dark realm before you want a bright one."},
				{"lightless", "helped", "You stood with me in the dark when the corpse rose. Few do."},
				{"judge", "strong", "State your purpose in my realm. Keep its people whole and its corpse quiet, and we need not meet again."},
				{"judge", "warning", "You have driven the corpse half way to my limit. The other half is exile."},
				{"judge", "vessel", "A Sacred Vessel. I will be watching how you carry it."},
				{"judge", "helped", "You stood with me against the risen corpse. It is weighed in your favour."}};
		for (String[] line : summons) t.add(ModLang.seatSummons(line[0], line[1]), line[2]);
		// Part G, G2d: a keeper's powers at home.
		t.add(ModLang.MSG_POWER_HOME_ONLY, "Only in your own realm.");
		t.add(ModLang.MSG_POWER_WAIT, "Not yet: %s.");
		t.add(ModLang.MSG_POWER_NO_AIM, "Nothing in reach: look at the ground of your realm.");
		t.add(ModLang.MSG_POWER_NOT_NIGHT, "Light can only be forbidden after dusk.");
		t.add(ModLang.MSG_POWER_OFF_LAND, "That is past your realm's land.");
		t.add(ModLang.MSG_POWER_WEATHER, "The weather over %s turns: %s.");
		t.add(ModLang.MSG_POWER_LIGHTLESS, "%s forbids the light over %s until dawn.");
		t.add(ModLang.MSG_POWER_LIGHTLESS_ENDS, "Dawn: the light returns to %s.");
		t.add(ModLang.MSG_POWER_BROADCAST, "%s, over all %s: %s");
		t.add(ModLang.MSG_POWER_STEP_HINT, "Step: click a place on the map to go there.");
		t.add(ModLang.MSG_SEAT_TAKEN_TITLE, "takes the Seat of %s");
		t.add(ModLang.MSG_POWER_LIGHTLESS_WORDS, "Tonight my realm keeps no light. Be still until the dawn.");
		t.add(ModLang.realmWeather(0), "clear skies");
		t.add(ModLang.realmWeather(1), "rain");
		t.add(ModLang.realmWeather(2), "a storm");
		t.add(com.example.defyingtheheavens.ModBlocks.SACRED_SEAT, "Sacred Seat");
		t.add(com.example.defyingtheheavens.ModBlocks.TRUE_NAME_STELE, "True-Name Stele");
		t.add(ModLang.DEATH_SEAT_TEST, "%1$s fell to the realm's test");
		t.add(ModLang.DEATH_SEAT_TEST + ".player", "%1$s fell to the realm's test while fighting %2$s");
		t.add(ModLang.address("sacred_master"), "Sacred Master");
		t.add(ModLang.ASTRAL_SIGHT_KEPT_BY, "%s · kept by %s");
		t.add(ModLang.ASTRAL_SIGHT_KEPT, "%s · kept");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_BARRED, "Shield: barred to you");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_CLOSED, "Shield: closed");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_LISTED, "Shield: only its keeper's list");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_SEALED, "Shield: in · its gate sealed");
		t.add(ModLang.ASTRAL_SIGHT_SHIELD_HELD, "Shield: in · its gate held open");
		t.add(ModLang.ASTRAL_QI_LINE, "Astral Realm: qi x%s");
		t.add(ModLang.STATS_QI_GATHER_PLACE, "Qi gather x%s here");
		t.add(ModLang.MSG_VESTIGE_NEAR, "Something vast stirs in the dark...");
		for (AstralPlanets.Kind kind : AstralPlanets.Kind.values()) {
			t.add(ModLang.astralKind(kind), switch (kind) {
				case VERDANT -> "verdant";
				case TEMPERATE -> "temperate";
				case OCEAN -> "ocean";
				case DESERT -> "desert";
				case MESA -> "mesa";
				case FROZEN -> "frozen";
				case JUNGLE -> "jungle";
				case MUSHROOM -> "mushroom";
				case VOLCANIC -> "volcanic";
				case ASHEN -> "ashen";
				case CRYSTAL -> "crystal";
				case SWAMP -> "swamp";
				case BARREN -> "barren";
				case BLOSSOM -> "blossom";
				case SAVANNA -> "savanna";
				case TAIGA -> "taiga";
			});
		}
		t.add("biome.defying-the-heavens.astral_void", "Astral Void");
		t.add("biome.defying-the-heavens.astral_volcanic", "Volcanic Wastes");
		t.add("biome.defying-the-heavens.astral_ashen", "Ash Plains");
		t.add("biome.defying-the-heavens.astral_crystal", "Crystal Fields");
		t.add("biome.defying-the-heavens.astral_barren", "Barren Regolith");
		t.add("biome.defying-the-heavens.corpse_rot_barrens", "Rot Barrens");
		t.add("biome.defying-the-heavens.corpse_essence_hollow", "Essence Hollow");
		// The Netherworld's herbs, materials and items
		t.add(ModItems.OTHER_SHORE_FLOWER, "Other-Shore Flower");
		t.add(ModBlocks.OTHER_SHORE_FLOWER, "Other-Shore Flower");
		t.add(ModItems.OTHER_SHORE_FLOWER_SEEDS, "Other-Shore Flower Bulbs");
		t.add(ModItems.NETHERWORLD_LOTUS, "Netherworld Lotus");
		t.add(ModBlocks.NETHERWORLD_LOTUS, "Netherworld Lotus");
		t.add(ModItems.NETHERWORLD_LOTUS_SEEDS, "Netherworld Lotus Seeds");
		t.add(ModItems.YIN_JADE, "Yin Jade");
		t.add(ModBlocks.YIN_JADE_ORE, "Yin Jade Ore");
		t.add(ModBlocks.YIN_JADE_BLOCK, "Block of Yin Jade");
		t.add(ModItems.PEACH_WOOD_SWORD, "Peach Wood Sword");
		t.add(ModLang.TOOLTIP_PEACH_WOOD_SWORD, "Against the dead every blow lands in full, and twice as hard");
		t.add(ModItems.YANG_PRESERVATION_PILL, "Yang Preservation Pill");
		t.add(ModItems.YIN_GATHERING_PILL, "Yin Gathering Pill");
		t.add(ModEffects.YANG_PRESERVATION, "Yang Preservation");
		t.add(ModEffects.YIN_GATHERING, "Yin Gathering");
		t.add(ModLang.MSG_PILL_NO_METHOD, "You have no ghost path for its yin to feed: learn a ghost foundation first.");
		t.add(ModLang.MSG_PILL_YANG, "Yang warmth spreads through you: the Netherworld's yin is held still for %s minutes");
		t.add(ModLang.MSG_PILL_YIN, "+%s%% ghost path cultivation for %s minutes");
		t.add(ModLang.PILL_EFFECT_YANG, "Holds the Netherworld's yin still for %s minutes");
		t.add(ModLang.PILL_EFFECT_YIN, "+%s%% ghost path cultivation for %s minutes");
		t.add(ModItems.LONGEVITY_PILL, "Longevity Pill");
		t.add(ModLang.PILL_EFFECT_LONGEVITY, "+%s years of lifespan");
		t.add(ModLang.PILL_EFFECT_LONGEVITY_LESS, "%s%% of that for you: %s taken already this life");
		t.add(ModLang.MSG_PILL_LONGEVITY, "Your lifespan grows by %s years (%s in all)");
		t.add(ModLang.MSG_PILL_LONGEVITY_ENDLESS, "An immortal's years have no end: the pill would add nothing to them.");
		t.add(ModItems.REBIRTH_PILL, "Rebirth Pill");
		t.add(ModLang.TOOLTIP_REBIRTH_PILL, "Ends this life's cultivation whole, as a spent life does, and begins it anew: a mortal again, in a body born anew");
		t.add(ModLang.TOOLTIP_REBIRTH_PILL_WARN, "Eaten only while sneaking");
		t.add(ModLang.MSG_REBIRTH_CONFIRM, "It would end everything you have cultivated: eat it while sneaking to begin your life anew.");
		t.add(ModLang.MSG_REBIRTH, "The pill dissolves all you were. You begin your life anew.");
		t.add(ModLang.MSG_REBIRTH_ETERNAL, "Your Eternal Reincarnation Body is born again as itself, whatever comes: the pill has no hold on it.");
		t.add(ModItems.GHOST_QUELLING_TALISMAN, "Ghost-Quelling Talisman");
		t.add(ModLang.TOOLTIP_GHOST_QUELLING_TALISMAN, "Throw it at the dead: it strikes them and binds them where they stand for %s seconds");
		t.add(ModEntities.GHOST_QUELLING_TALISMAN, "Ghost-Quelling Talisman");
		t.add(ModEffects.QUELLED, "Quelled");
		t.add(ModLang.MSG_QUELLED, "A talisman seals your brow: you are bound where you stand!");
		t.add(ModLang.MSG_QUELLED_OTHER, "The talisman binds %s where they stand");
		t.add(ModLang.MSG_QUELLED_HELD, "The talisman holds you where you stand.");
		t.add(ModLang.MSG_SPACE_LOCKED, "The earth's veins lock space here: it won't open for you.");
		for (NpcTitle title : NpcTitle.values()) {
			t.add(ModLang.titleKey(title.getId()), switch (title) {
				case SECT_MASTER -> "Sect Master";
				case GRAND_ELDER -> "Grand Elder";
				case ELDER -> "Elder";
				case INNER_DISCIPLE -> "Inner Disciple";
				case OUTER_DISCIPLE -> "Outer Disciple";
				case ROGUE -> "Rogue Cultivator";
				case WANDERER -> "Wandering Mortal";
				case WANDERING_GHOST -> "Wandering Ghost";
				case GHOST_ELDER -> "Ghost Elder";
				case GATE_WARDEN -> "Gate Warden";
				case BRIDGE_KEEPER -> "Keeper of the Naihe Bridge";
				case GHOST_KING -> "Ghost King";
				case GHOST_RETAINER -> "Ghost Retainer";
				case RELIC_KEEPER -> "Relic Keeper";
				case IMMORTAL_OFFICER -> "Immortal Officer";
				case IMMORTAL_MERCHANT -> "Immortal Merchant";
				case HEAVENLY_KING -> "Heavenly King";
				case HEAVENLY_VENERABLE -> "Heavenly Venerable";
				case IMMORTAL_GENERAL -> "Immortal General";
				case COURT_QUARTERMASTER -> "Court Quartermaster";
				case FALLEN_WAR_GOD -> "Fallen War God";
				case DRAGON_KING -> "Dragon King";
				case SACRED_MASTER -> "Sacred Master";
				case HALL_ATTENDANT -> "Hall Attendant";
			});
		}
		t.add(ModLang.titleKey("clan_head"), "Clan Head"); // a demon clan's master (NpcTitle#getDisplayName(boolean))
		t.add(ModLang.titleKey("patriarch"), "Patriarch"); // a Holy Land's master (NpcTitle#getDisplayName(boolean, boolean))
		t.add(ModLang.titleKey("demon_sovereign"), "Demon Sovereign"); // a Demon Palace's master (the same)
		t.add(ModLang.titleKey("sect_lord"), "Sect Lord"); // an immortal sect's master (NpcTitle#getDisplayName(boolean, boolean, boolean))
		t.add(ModLang.NPC_TITLE_BRACKETS, "[%s]");
		t.add(ModLang.NPC_GATE_GUARD, "Gate Guard");
		t.add(ModLang.NPC_OF_SECT, "%s of the %s");
		t.add(ModLang.NPC_GREET_RIGHTEOUS, "%s nods to you: \"May your path be clear and your heart steady.\"");
		t.add(ModLang.NPC_GREET_NEUTRAL, "%s regards you calmly and goes back to their own affairs.");
		t.add(ModLang.NPC_GREET_DEVILISH, "%s smiles thinly: \"Walk carefully, little one.\"");
		t.add(ModLang.NPC_GREET_HOSTILE, "%s glares at you with open killing intent.");
		t.add(ModLang.NPC_GREET_SECLUDED, "%s sits in deep seclusion and does not stir.");
		// Talking to cultivators (TalkSystem): the wheel, the dialogue box, and what they say.
		t.add("cultivation.defying-the-heavens.talk.and", "%s and %s");
		t.add("cultivation.defying-the-heavens.talk.back", "Esc  Back to the wheel");
		t.add("cultivation.defying-the-heavens.talk.busy", "%s is in no state to talk.");
		t.add("cultivation.defying-the-heavens.talk.direction.east", "east");
		t.add("cultivation.defying-the-heavens.talk.direction.north", "north");
		t.add("cultivation.defying-the-heavens.talk.direction.north_east", "north-east");
		t.add("cultivation.defying-the-heavens.talk.direction.north_west", "north-west");
		t.add("cultivation.defying-the-heavens.talk.direction.south", "south");
		t.add("cultivation.defying-the-heavens.talk.direction.south_east", "south-east");
		t.add("cultivation.defying-the-heavens.talk.direction.south_west", "south-west");
		t.add("cultivation.defying-the-heavens.talk.direction.west", "west");
		t.add("cultivation.defying-the-heavens.talk.gift_empty", "Hold what you mean to give in your hand.");
		t.add("cultivation.defying-the-heavens.talk.intent.ask", "Ask");
		t.add("cultivation.defying-the-heavens.talk.intent.ask.hint", "Open a conversation: who they are, their sect and its people, the sects nearby.");
		t.add("cultivation.defying-the-heavens.talk.intent.gift", "Gift");
		t.add("cultivation.defying-the-heavens.talk.intent.gift.hint", "Give what you hold. Old herbs, fine pills and Cultivation Fruit please the weak most; the strong are harder to impress.");
		t.add("cultivation.defying-the-heavens.talk.intent.greet", "Greet");
		t.add("cultivation.defying-the-heavens.talk.intent.greet.hint", "Bow, or cup your fist, as befits the two of you. Good manners are remembered, once a day.");
		t.add("cultivation.defying-the-heavens.talk.intent.provoke", "Provoke");
		t.add("cultivation.defying-the-heavens.talk.intent.provoke.hint", "Insult them. They will think less of you, and they may decide to teach you a lesson.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.commoner", "Me, Immortal? I know very little, but ask.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.commoner.mortal", "Ask away, friend.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.above", "Questions cost nothing. Answers might.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.below", "Senior wishes to know? Ask, ask.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.far_above", "You want something from me? How bold. Ask, before I lose interest.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.far_below", "This one will hold nothing back from Senior!");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.mortal", "A curious mortal. Ask; it amuses me.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.devilish.peer", "Ask. I'll decide what's true.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.above", "Ask.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.below", "Ask, Senior.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.far_above", "Be brief.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.far_below", "Senior need only ask.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.mortal", "What does a mortal want to know?");
		t.add("cultivation.defying-the-heavens.talk.line.ask.neutral.peer", "What would you know?");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.above", "Questions? Ask, then. I have a little time.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.below", "Senior may ask anything.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.far_above", "Speak quickly, junior. This one has little time.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.far_below", "Whatever Senior wishes to know, this one will answer.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.mortal", "Ask, then. Briefly.");
		t.add("cultivation.defying-the-heavens.talk.line.ask.righteous.peer", "Ask, fellow Daoist. I'll answer what I can.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.enough.commoner", "You've given me plenty today, Immortal. Keep it.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.enough.devilish", "Again? Keep your trinkets.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.enough.neutral", "You've given me enough of those today.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.enough.righteous", "You are too generous. Keep it, friend.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.good.commoner", "This is too much, Immortal. Thank you!");
		t.add("cultivation.defying-the-heavens.talk.line.gift.good.devilish", "Now this is a proper gift.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.good.neutral", "Useful. My thanks.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.good.righteous", "This is generous. I won't forget it.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.great.commoner", "I... I don't know what to say. Thank you, Immortal!");
		t.add("cultivation.defying-the-heavens.talk.line.gift.great.devilish", "Ha! You do understand how the world works.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.great.neutral", "This is worth a great deal. I'll remember it.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.great.righteous", "Such a treasure... this one is in your debt.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.refuse.commoner", "I couldn't take that, Immortal.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.refuse.devilish", "Are you mocking me?");
		t.add("cultivation.defying-the-heavens.talk.line.gift.refuse.neutral", "What would I do with that?");
		t.add("cultivation.defying-the-heavens.talk.line.gift.refuse.righteous", "This one cannot accept that.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.small.commoner", "For me? Thank you, Immortal.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.small.devilish", "Is that all?");
		t.add("cultivation.defying-the-heavens.talk.line.gift.small.neutral", "Hm. Thank you.");
		t.add("cultivation.defying-the-heavens.talk.line.gift.small.righteous", "A kind thought. Thank you.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.commoner", "Greetings, Immortal. Safe travels.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.commoner.mortal", "Good day to you, traveller.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.above", "Little one, you have manners. They might even keep you alive.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.below", "Senior... this one meant no offence. None at all.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.far_above", "An ant that bows. How sweet. Crawl along.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.far_below", "S-senior! This worthless one greets Senior!");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.mortal", "A mortal, walking right up to me. Brave, or stupid?");
		t.add("cultivation.defying-the-heavens.talk.line.greet.devilish.peer", "Fellow Daoist. Tea? It isn't poisoned. Probably.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.above", "Junior. What is it?");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.below", "Senior. This one is listening.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.far_above", "Hm.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.far_below", "Senior's presence is... considerable. How can this one help?");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.mortal", "A mortal. Keep out from underfoot and no one will trouble you.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.neutral.peer", "Fellow Daoist. Tea's hot, if you want it.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.above", "Well met, little friend. Your foundation looks steady.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.below", "Senior honours this one by stopping. Please, be at ease.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.far_above", "Junior. Keep to the path and mind your manners on this mountain.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.far_below", "This junior greets Senior! What does Senior require?");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.mortal", "A mortal this far up? Go carefully, and keep to the path.");
		t.add("cultivation.defying-the-heavens.talk.line.greet.righteous.peer", "Fellow Daoist. Sit and take some tea with me; may your path be clear and your heart steady.");
		t.add("cultivation.defying-the-heavens.talk.line.nearby", "The %1$s, on the %2$s path, lies %3$s of here, %4$s blocks or so.");
		t.add("cultivation.defying-the-heavens.talk.line.nearby.enemy", "The %1$s, %2$s-path dogs, are %3$s of here, %4$s blocks or so. Keep clear of them.");
		t.add("cultivation.defying-the-heavens.talk.line.nearby.none", "No sect that I know of, not within a few days on foot.");
		t.add("cultivation.defying-the-heavens.talk.line.people", "Guarding the treasury and the core: %1$s. Sect Master %2$s keeps the main hall.");
		t.add("cultivation.defying-the-heavens.talk.line.people.alone", "There is no one else to answer for this sect.");
		t.add("cultivation.defying-the-heavens.talk.line.people.master_self", "Guarding the treasury and the core: %1$s. The main hall is mine.");
		t.add("cultivation.defying-the-heavens.talk.line.people.no_elders", "Sect Master %1$s keeps the main hall. We have no elders now.");
		t.add("cultivation.defying-the-heavens.talk.line.people.no_master", "Guarding the treasury and the core: %1$s. We have no master now.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.attack.commoner", "That's enough! I won't be spoken to like that!");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.attack.devilish", "I was hoping you'd say that.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.attack.neutral", "You'll regret that.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.attack.righteous", "Then let your blade speak for you!");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.scorn.commoner", "Please, Immortal, I don't want any trouble.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.scorn.devilish", "Barking at me? Cute.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.scorn.neutral", "I've no time for fools.");
		t.add("cultivation.defying-the-heavens.talk.line.provoke.scorn.righteous", "Your words dirty only yourself.");
		t.add("cultivation.defying-the-heavens.talk.line.sect", "The %1$s: %2$s of us, on the %3$s path, led by Sect Master %4$s at %5$s.");
		t.add("cultivation.defying-the-heavens.talk.line.sect.no_master", "The %1$s: %2$s of us, on the %3$s path.");
		t.add("cultivation.defying-the-heavens.talk.line.sect.self_master", "The %1$s: %2$s of us, on the %3$s path. I lead it.");
		t.add("cultivation.defying-the-heavens.talk.line.self.commoner", "%1$s. I'm only a mortal, Immortal. I have no cultivation to speak of.");
		t.add("cultivation.defying-the-heavens.talk.line.self.rogue.devilish", "%1$s, at %2$s. I answer to no sect, and to no one.");
		t.add("cultivation.defying-the-heavens.talk.line.self.rogue.neutral", "%1$s. %2$s. I go where the qi is.");
		t.add("cultivation.defying-the-heavens.talk.line.self.rogue.righteous", "I am %1$s, a wandering cultivator at %2$s. No sect, only the road.");
		t.add("cultivation.defying-the-heavens.talk.line.self.sect.devilish", "%1$s, %2$s of the %3$s, at %4$s. Remember the name. It may be the last one you learn.");
		t.add("cultivation.defying-the-heavens.talk.line.self.sect.neutral", "%1$s, %2$s of the %3$s. %4$s. That's all there is to say.");
		t.add("cultivation.defying-the-heavens.talk.line.self.sect.righteous", "I am %1$s, %2$s of the %3$s, at %4$s. I walk the righteous path.");
		// Body cultivators (BodyCultivators, CultivatorNpc#isBodyCultivator): their own words of themselves, and of a body sect.
		t.add(ModLang.talkLine("self.body", "righteous"), "I walk the Body Path: no qi in me, only flesh tempered past what mortals bear.");
		t.add(ModLang.talkLine("self.body", "neutral"), "No qi. Only this body, tempered.");
		t.add(ModLang.talkLine("self.body", "devilish"), "Qi is for those who fear being struck. I am the weapon.");
		t.add(ModLang.talkLine("self.body_rogue", "righteous"), "I am %1$s, a wandering body cultivator at %2$s. No sect, no qi: only the road and this body.");
		t.add(ModLang.talkLine("self.body_rogue", "neutral"), "%1$s. %2$s. I temper the body, and go where the fighting is.");
		t.add(ModLang.talkLine("self.body_rogue", "devilish"), "%1$s, at %2$s. No qi, no sect, no master. Strike me and see what that means.");
		t.add(ModLang.talkLine("sect.body"), "We temper the body here, not qi: no flying swords, only flesh made harder than iron.");
		t.add("cultivation.defying-the-heavens.talk.list", ", ");
		t.add("cultivation.defying-the-heavens.talk.mortal", "Mortal");
		t.add("cultivation.defying-the-heavens.talk.occupied", "%s is speaking with someone else.");
		t.add("cultivation.defying-the-heavens.talk.path.devilish", "devilish");
		t.add("cultivation.defying-the-heavens.talk.path.neutral", "neutral");
		t.add("cultivation.defying-the-heavens.talk.path.righteous", "righteous");
		t.add("cultivation.defying-the-heavens.talk.pick", "Click, or press 1-%s");
		t.add("cultivation.defying-the-heavens.talk.possessed", "%s doesn't seem to hear you.");
		t.add(ModLang.TALK_UNSEEN, "%s looks straight through you, as if nobody were there.");
		t.add(ModLang.TALK_UNSEEN_KING, "%s looks straight through you: the living don't see the dead. In your human form (Form Shift) they would.");
		// Talk phases 2-4 (TalkSystem, SparSystem, Rumours, CultivatorTrades) and spirit stones (SpiritStoneItem)
		t.add("cultivation.defying-the-heavens.talk.interrupted", "The blow breaks off your talk with %s.");
		t.add("cultivation.defying-the-heavens.talk.intent.spar", "Spar");
		t.add("cultivation.defying-the-heavens.talk.intent.spar.hint", "A bout of several exchanges, its blows pulled to half strength: it ends when either of you has lost half their health. Set terms: friendly, a wager on what you hold, or at their full strength.");
		t.add("cultivation.defying-the-heavens.talk.intent.trade", "Trade");
		t.add("cultivation.defying-the-heavens.talk.intent.trade.hint", "Barter for spirit stones. They sell by their station, buy herbs, pills and fruit from you, and the better they like you, the better the deal.");
		t.add("cultivation.defying-the-heavens.talk.intent.demand", "Demand");
		t.add("cultivation.defying-the-heavens.talk.intent.demand.hint", "Take tribute while your realm presses on them. They'll hate you for it, and your path darkens.");
		t.add("cultivation.defying-the-heavens.talk.intent.release", "Release");
		t.add("cultivation.defying-the-heavens.talk.intent.release.hint", "Lift your pressure off them, and let them stand.");
		t.add("cultivation.defying-the-heavens.talk.intent.spare", "Spare");
		t.add("cultivation.defying-the-heavens.talk.intent.spare.hint", "Let them live. They owe you a life, and your path brightens.");
		t.add("cultivation.defying-the-heavens.talk.intent.leave", "Leave");
		t.add("cultivation.defying-the-heavens.talk.intent.leave.hint", "Walk away.");
		t.add("cultivation.defying-the-heavens.talk.topic.rumours", "Rumours");
		t.add("cultivation.defying-the-heavens.talk.topic.guidance", "Guidance");
		t.add("cultivation.defying-the-heavens.talk.topic.soup", "Drink the soup");
		t.add("cultivation.defying-the-heavens.talk.rumour.stele", "A stele that holds %1$s stands %2$s of here, in the %3$s, some %4$s blocks off. Sit by it a while and it will teach you.");
		t.add("cultivation.defying-the-heavens.talk.needs", "(needs %s)");
		t.add(ModLang.TRADE_LOCKED, "Locked: sold to those it regards as %s (you: %s)");
		t.add("cultivation.defying-the-heavens.talk.at_realm", "%s (%s)");
		t.add("cultivation.defying-the-heavens.talk.line.self.years", "I have cultivated some %s years.");
		t.add("cultivation.defying-the-heavens.talk.line.self.progress", "I'm about %s%% of the way through this stage.");
		t.add("cultivation.defying-the-heavens.talk.line.sect.enemy", "Our enemies, the %s, lie %s of here.");
		t.add("cultivation.defying-the-heavens.talk.line.people.gates", "Our gates are kept by %s.");
		t.add("cultivation.defying-the-heavens.talk.rumour.old", "%1$s grows %2$s of here, in the %3$s, some %4$s blocks off: %5$s years old, they say.");
		t.add("cultivation.defying-the-heavens.talk.rumour.cave", "A Heavenly Being, %1$s, sits in seclusion %2$s of here, in the %3$s, some %4$s blocks off. Disturb them at your peril.");
		t.add("cultivation.defying-the-heavens.talk.rumour.core", "The %1$s fell, but their Formation Core still stands unclaimed, %2$s of here in the %3$s, some %4$s blocks off.");
		t.add("cultivation.defying-the-heavens.talk.rumour.killing", "%1$s was slain %2$s of here, in the %3$s, some %4$s blocks off, %5$s. They say %6$s did it.");
		t.add(ModLang.rumour("legend.lost"), "They say %s is lost to the world for now. Such things find their way home in time.");
		t.add(ModLang.rumour("legend.loose"), "%s has left its resting place, and nobody can say whose hands it is in now.");
		t.add(ModLang.rumour("legend.held"), "%s has a new master, they say: %s.");
		t.add(ModLang.rumour("legend.ganjiang.here"), "There is a sword tomb on a mountain %1$s of here, in the %2$s, some %3$s blocks off. The sword Ganjiang sleeps in it, and the old blades about it rise against whoever comes for it.");
		t.add(ModLang.rumour("legend.ganjiang.far"), "In the mortal world there is a sword tomb on a mountain, where the sword Ganjiang sleeps among the old blades that keep it.");
		t.add(ModLang.rumour("legend.moye.here"), "Moye, Ganjiang's other half, lies in a yin pool among the Other Shore's flowers, %1$s of here, in the %2$s, some %3$s blocks off. A woman's ghost keeps it.");
		t.add(ModLang.rumour("legend.moye.far"), "In the Netherworld, among the Other Shore's flowers, the sword Moye lies in a yin pool, and a woman's ghost keeps it.");
		t.add(ModLang.rumour("legend.tribulation_spear.here"), "Mad Lei Zhen roams this realm under his own storm with Heaven's Tribulation Spear. He was last seen %1$s of here, in the %2$s, some %3$s blocks off. Whoever his consciousness touches, he attacks.");
		t.add(ModLang.rumour("legend.tribulation_spear.far"), "Far above, in the Immortal Realm, mad Lei Zhen roams under his own storm with Heaven's Tribulation Spear in his hand.");
		t.add(ModLang.rumour("legend.xuanyuan_sword.here"), "The Xuanyuan Sword rests on a jade shrine on the highest peak near this realm's heart, %1$s of here, in the %2$s, some %3$s blocks off. Only the righteous can draw it, and the shade of the war god it slew rises against whoever does.");
		t.add(ModLang.rumour("legend.xuanyuan_sword.far"), "In the Jade Firmament, on the highest peak near its heart, the Yellow Emperor's sword rests on a jade shrine, waiting for one of the righteous.");
		t.add(ModLang.rumour("legend.sun_shooting_bow.world"), "Long ago a dead sun fell on %s, on the side that faces east, and the Sun-Shooting Bow lies in its cinder. A Golden Crow keeps it.");
		t.add(ModLang.rumour("legend.sun_shooting_bow.here"), "A dead sun fell on a barren world near here, on the side that faces east. The Sun-Shooting Bow lies in its cinder, and a Golden Crow keeps it.");
		t.add(ModLang.rumour("legend.sun_shooting_bow.far"), "Out among the stars, a dead sun fell on a barren world not far from the Overworld. The Sun-Shooting Bow lies in its cinder, and a Golden Crow keeps it.");
		t.add(ModLang.rumour("legend.sea_fixing_needle.here"), "A pillar of black iron banded with gold stands out of the sea of clouds %1$s of here, some %3$s blocks off: the Sea-Fixing Needle. The Dragon King of the East Sea wants it back.");
		t.add(ModLang.rumour("legend.sea_fixing_needle.far"), "Far above, in the Immortal Realm, the Sea-Fixing Needle stands as a pillar over the open sea of clouds, and the Dragon King of the East Sea wants it back.");
		t.add(ModLang.rumour("legend.pangu_axe.here"), "Pangu's Axe lies in the heart of the Primordial Chaos, out in the Chaos Frontier %1$s of here, some %3$s blocks off. Slay the Chaos and the axe falls out of it.");
		t.add(ModLang.rumour("legend.pangu_axe.far"), "Far above, in the Immortal Realm's Chaos Frontier, Pangu's Axe lies in the heart of the Primordial Chaos, waiting for whoever can slay it.");
		for (String id : new String[] {"azure_dragon_glaive", "white_tiger_saber", "vermilion_bird_fan", "black_tortoise_mace", "yellow_dragon_seal"}) {
			String weapon = switch (id) {
				case "azure_dragon_glaive" -> "the Azure Dragon Glaive, and the Wood Venerable";
				case "white_tiger_saber" -> "the White Tiger Saber, and the Metal Venerable";
				case "vermilion_bird_fan" -> "the Vermilion Bird Fan, and the Fire Venerable";
				case "black_tortoise_mace" -> "the Black Tortoise Mace, and the Water Venerable";
				default -> "the Yellow Dragon Seal, and the Earth Venerable";
			};
			t.add(ModLang.rumour("legend." + id + ".here"), "The Celestial Court keeps " + weapon + " holds it, %1$s of here, some %3$s blocks off. A General of the Court may challenge it to a Dao Duel for it.");
			t.add(ModLang.rumour("legend." + id + ".far"), "Far above, in the Immortal Realm, the Celestial Court keeps " + weapon + " holds it. A General of the Court may win it in a Dao Duel.");
		}
		t.add("cultivation.defying-the-heavens.talk.rumour.today", "today");
		t.add("cultivation.defying-the-heavens.talk.rumour.yesterday", "yesterday");
		t.add("cultivation.defying-the-heavens.talk.rumour.days_ago", "%s days ago");
		t.add("cultivation.defying-the-heavens.talk.rumour.about", "about %s");
		t.add("cultivation.defying-the-heavens.talk.rumour.between", "%s to %s");
		t.add("cultivation.defying-the-heavens.talk.rumour.wilds", "wilds");
		t.add("cultivation.defying-the-heavens.talk.rumour.subject.fruit", "A Cultivation Fruit");
		t.add("cultivation.defying-the-heavens.talk.rumour.subject.peach_tree", "A Spirit Peach Tree");
		t.add("cultivation.defying-the-heavens.talk.line.rumour.none.righteous", "I've heard nothing worth repeating, I'm afraid.");
		t.add("cultivation.defying-the-heavens.talk.line.rumour.none.neutral", "Nothing new.");
		t.add("cultivation.defying-the-heavens.talk.line.rumour.none.devilish", "Gossip? Go bore someone else.");
		t.add("cultivation.defying-the-heavens.talk.line.rumour.none.commoner", "Nothing, I fear. Quiet times.");
		t.add("cultivation.defying-the-heavens.talk.journal_noted", "Noted in your journal.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.righteous", "Breathe out slower than you breathe in, and let the qi settle at the dantian before you push. Sit with that.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.neutral", "Your circulation stumbles at the third meridian. Fix it.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.devilish", "You force your qi like a drunk forcing a door. Coax it. There: free advice.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.again.righteous", "That is enough for one day. Let it settle.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.again.neutral", "Enough for today.");
		t.add("cultivation.defying-the-heavens.talk.line.guidance.again.devilish", "Greedy. Come back tomorrow.");
		t.add("cultivation.defying-the-heavens.talk.insight", "%s's guidance: +%s%% cultivation from meditation, for %s minutes.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.terms.righteous", "A friendly bout? Gladly. Name your terms, and we keep to them.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.terms.neutral", "A spar. Terms?");
		t.add("cultivation.defying-the-heavens.talk.line.spar.terms.devilish", "You want to trade blows with me? Name your terms, and try not to weep.");
		t.add("cultivation.defying-the-heavens.talk.spar_terms.friendly", "A friendly spar");
		t.add("cultivation.defying-the-heavens.talk.spar_terms.wager", "For a wager: what I hold");
		t.add("cultivation.defying-the-heavens.talk.spar_terms.full", "Don't hold back");
		t.add("cultivation.defying-the-heavens.talk.spar_terms.wager_full", "A wager, and don't hold back");
		t.add(ModLang.sparTerms("duel"), "A Dao Duel for its weapon");
		t.add(ModLang.SPAR_NO_DUEL, "%s has no weapon to stake on a Dao Duel with you: that is for a General of the Celestial Court.");
		t.add(ModLang.SPAR_DUEL_TOO_WEAK, "%s won't stake its weapon against one who couldn't lift it: come back a True Immortal.");
		t.add(ModLang.SPAR_DUEL_NO_STAKE, "%s waits for your stake: hold the Court Merit Tokens a Dao Duel takes.");
		t.add(ModLang.SPAR_DUEL_STAKE, "(hold %s Court Merit Tokens to stake)");
		t.add(ModLang.SPAR_DUEL_BEGINS, "A Dao Duel: your %s Court Merit Tokens against the %s. It holds back to your realm.");
		t.add("cultivation.defying-the-heavens.spar.busy", "Not now; I already have a bout to settle.");
		t.add("cultivation.defying-the-heavens.spar.hurt", "Rest first. Neither of us should spar like this.");
		t.add("cultivation.defying-the-heavens.spar.no_stake", "A wager needs a stake. Hold what you'd put up.");
		t.add("cultivation.defying-the-heavens.spar.wagered", "No more wagers today; once is enough.");
		t.add("cultivation.defying-the-heavens.spar.hold_stake", "(hold a herb, pill or stones)");
		t.add("cultivation.defying-the-heavens.spar.beneath", "A wager, against you? I'd only be handing it over. A friendly bout, if you like.");
		t.add("cultivation.defying-the-heavens.spar.friendly_only", "(friendly only: beneath your realm)");
		t.add("cultivation.defying-the-heavens.spar.stakes", "Stakes: your %s against their %s. The winner takes both.");
		t.add("cultivation.defying-the-heavens.spar.count", "%s %s");
		t.add("cultivation.defying-the-heavens.spar.begin", "%s takes a stance. Three breaths, then begin!");
		t.add(ModLang.SPAR_FOLLOW, "%s leads the way to the sparring ground. Follow: the bout begins there.");
		t.add(ModLang.SPAR_LEADING, "Follow %s to the sparring ground.");
		t.add(ModLang.SPAR_WAITING, "%s waits for you at the sparring ground.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.called_off.righteous", "You did not come. Another day, then.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.called_off.neutral", "Not coming? Then there's no bout.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.called_off.devilish", "Wasting my time. Begone.");
		t.add("cultivation.defying-the-heavens.spar.countdown", "%s...");
		t.add("cultivation.defying-the-heavens.spar.fight", "Begin!");
		t.add("cultivation.defying-the-heavens.talk.line.spar.won.righteous", "Well fought. I am bested, and gladly.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.won.neutral", "You win.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.won.devilish", "Tch. Lucky. Next time I won't be so kind.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.lost.righteous", "A good bout. Mind your footwork, and you'll have me next time.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.lost.neutral", "Again, when you're stronger.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.lost.devilish", "Pathetic. Come back when you can stand.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.forfeit.righteous", "You leave mid-bout? That is no way to spar.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.forfeit.neutral", "Walked off. Hm.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.forfeit.devilish", "Running already? I'll remember that.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.draw.righteous", "Neither yields. An honourable draw.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.draw.neutral", "Even. Enough for today.");
		t.add("cultivation.defying-the-heavens.talk.line.spar.draw.devilish", "We'll finish this another day.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.righteous", "Take it, then. The heavens see what you do.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.neutral", "Take it. Go.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.devilish", "Hah... take it. I won't forget your face.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.commoner", "Please, take it, take it all...");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.again.righteous", "I have nothing more to give you today.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.again.neutral", "Nothing left.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.again.devilish", "You've bled me once today already.");
		t.add("cultivation.defying-the-heavens.talk.line.tribute.again.commoner", "There's nothing more, I swear it!");
		t.add("cultivation.defying-the-heavens.talk.line.release.righteous", "Senior is merciful. This one thanks you.");
		t.add("cultivation.defying-the-heavens.talk.line.release.neutral", "...Thank you.");
		t.add("cultivation.defying-the-heavens.talk.line.release.devilish", "Hah. Generous of you.");
		t.add("cultivation.defying-the-heavens.talk.line.release.commoner", "Thank you, Immortal, thank you!");
		t.add("cultivation.defying-the-heavens.talk.line.spared.righteous", "This one owes you a life. I will not forget it.");
		t.add("cultivation.defying-the-heavens.talk.line.spared.neutral", "I owe you. I won't forget.");
		t.add("cultivation.defying-the-heavens.talk.line.spared.devilish", "...You let me live? Fool. Or perhaps not.");
		t.add("cultivation.defying-the-heavens.talk.line.spared.commoner", "Bless you, Immortal! Bless you!");
		t.add("cultivation.defying-the-heavens.talk.begs", "%s throws themself to the ground and begs for their life. (Right-click them to answer.)");
		t.add("cultivation.defying-the-heavens.talk.aid", "%s comes to your aid!");
		t.add("cultivation.defying-the-heavens.talk.gift_back", "%s gives you %s.");
		t.add("cultivation.defying-the-heavens.message.stone.mortal", "Your meridians are closed; the stone's qi has nowhere to go.");
		t.add("cultivation.defying-the-heavens.message.stone.qi_full", "Your qi is already full.");
		t.add("cultivation.defying-the-heavens.message.stone.absorbed", "You draw in the stone's qi: +%s qi.");
		t.add("cultivation.defying-the-heavens.stone.worth", "Worth %s Low-Grade Spirit Stones");
		t.add("cultivation.defying-the-heavens.stone.absorb", "Hold use to absorb: +%s qi");
		t.add("cultivation.defying-the-heavens.stone.meditate", "Held while meditating: +%s%% cultivation");
		t.add("cultivation.defying-the-heavens.stone.qi_left", "Qi left in this stone: %s%%");
		t.add(ModLang.STONE_FORTUNE, "A settlement's fortune, shared with %s: absorbed by them, it fills their Axis of Fortune");
		t.add("cultivation.defying-the-heavens.tab.journal", "Journal");
		t.add("cultivation.defying-the-heavens.journal.empty", "Nothing yet. Cultivators who think well enough of you (Courteous) will tell you rumours if you ask; what they tell you is noted here.");
		t.add("cultivation.defying-the-heavens.journal.entry", "Day %s, from %s");
		t.add(ModLang.JOURNAL_ENTRY_OWN, "Day %s: %s");
		t.add("item.defying-the-heavens.low_spirit_stone", "Low-Grade Spirit Stone");
		t.add("item.defying-the-heavens.mid_spirit_stone", "Mid-Grade Spirit Stone");
		t.add("item.defying-the-heavens.high_spirit_stone", "High-Grade Spirit Stone");
		t.add("item.defying-the-heavens.supreme_spirit_stone", "Supreme-Grade Spirit Stone");
		t.add("item.defying-the-heavens.immortal_spirit_stone", "Immortal-Grade Spirit Stone");
		t.add("item.defying-the-heavens.immortal_jade", "Immortal Jade");
		t.add(ModLang.STONE_JADE, "The Immortal Realm's coin: nine Immortal-Grade Spirit Stones");
		t.add("block.defying-the-heavens.spirit_stone_ore", "Spirit Stone Vein");
		t.add("block.defying-the-heavens.deepslate_spirit_stone_ore", "Deepslate Spirit Stone Vein");
		t.add("block.defying-the-heavens.rich_spirit_stone_ore", "Rich Spirit Stone Vein");
		t.add("effect.defying-the-heavens.insight", "Insight");
		t.add("cultivation.defying-the-heavens.talk.regard", "Regard");
		t.add("cultivation.defying-the-heavens.talk.regard.courteous", "Courteous");
		t.add("cultivation.defying-the-heavens.talk.regard.hostile", "Hostile");
		t.add("cultivation.defying-the-heavens.talk.regard.indifferent", "Indifferent");
		t.add("cultivation.defying-the-heavens.talk.regard.polite", "Polite");
		t.add("cultivation.defying-the-heavens.talk.regard.resentful", "Resentful");
		t.add("cultivation.defying-the-heavens.talk.regard.sworn", "Sworn friend");
		t.add("cultivation.defying-the-heavens.talk.regard.trusted", "Trusted");
		t.add("cultivation.defying-the-heavens.talk.regard.warm", "Warm");
		t.add("cultivation.defying-the-heavens.talk.regard_delta", "  Regard %s");
		t.add("cultivation.defying-the-heavens.talk.says", "%s: %s");
		t.add("cultivation.defying-the-heavens.talk.titled", "%s %s");
		t.add("cultivation.defying-the-heavens.talk.topic.nearby", "Any other sects near here?");
		t.add("cultivation.defying-the-heavens.talk.topic.people", "Who leads it?");
		t.add("cultivation.defying-the-heavens.talk.topic.sect", "Tell me about your sect.");
		t.add("cultivation.defying-the-heavens.talk.topic.self", "Who are you?");
		t.add("cultivation.defying-the-heavens.talk.topic.method", "Will you teach me your scripture and your method?");
		t.add(ModLang.MSG_SECLUSION_REPULSE, "A concealment barrier pushes you back. Disturbing a secluded cultivator would be unwise.");

		// Cultivator clothing
		for (ClothingStyle style : ClothingStyle.values()) {
			t.add(ModLang.clothingStyleKey(style.getId()), switch (style) {
				case RIGHTEOUS -> "Righteous white";
				case NEUTRAL -> "Neutral blue";
				case DEVILISH -> "Devilish red and black";
			});
		}
		for (ClothingTier tier : ClothingTier.values()) {
			String grade = switch (tier) {
				case MORTAL -> "Mortal-Grade";
				case SPIRIT -> "Spirit-Grade";
				case EARTH -> "Earth-Grade";
				case HEAVEN -> "Heaven-Grade";
				case IMMORTAL -> "Immortal-Grade";
			};
			for (ArmorItem.Type type : ArmorItem.Type.values()) {
				String piece = switch (type) {
					case HELMET -> "Cultivator's Hair Crown";
					case CHESTPLATE -> "Cultivator's Robe";
					case LEGGINGS -> "Cultivator's Trousers";
					case BOOTS -> "Cloud-Stepping Boots";
				};
				t.add(ModItems.clothing(tier, type), grade + " " + piece);
			}
		}
		t.add(ModLang.CLOTHING_QI, "+%s%% qi gathering");
		t.add(ModLang.CLOTHING_MEDITATION, "+%s%% cultivation while meditating");
		t.add(ModLang.CLOTHING_UPGRADE_HINT, "Dye it, or raise its grade, at a crafting table");
		t.add(ModLang.BOOST_GARMENTS, "Cultivator's Garments");

		// Formations
		t.add(ModBlocks.QI_VEIN, "Qi Vein");
		t.add(ModBlocks.DEEPSLATE_QI_VEIN, "Deepslate Qi Vein");
		t.add(ModBlocks.FORMATION_CORE, "Formation Core");
		t.add(ModBlocks.SECT_BARRIER, "Formation Barrier");
		t.add(ModBlocks.SEAL, "Seal of Qi Ink");
		t.add(ModItems.INSCRIPTION_BRUSH, "Inscription Brush");
		puppetry(t);
		t.add(ModLang.CORE_TOOLTIP, "Raises a protective barrier and a concealment, fed by Qi Veins joined to it with seals");
		t.add(ModLang.CORE_TITLE, "Formation Core");
		t.add(ModLang.CORE_OWNER, "Keeper: %s");
		t.add(ModLang.CORE_RADIUS, "Barrier radius: %s");
		t.add(ModLang.CORE_SWITCH_ON, "Raise the Barrier");
		t.add(ModLang.CORE_SWITCH_OFF, "Lower the Barrier");
		t.add(ModLang.CORE_BATTERY, "Stored qi: %s / %s");
		t.add(ModLang.CORE_VEINS, "Qi Veins joined: %s (+%s qi/s)");
		t.add(ModLang.CORE_UPKEEP, "Barrier upkeep: %s qi/s");
		t.add(ModLang.CORE_SHORTFALL, "The veins fall short: the store runs dry in %s s");
		t.add(ModLang.CORE_SHORTFALL_DRY, "The veins fall short, and the store is dry");
		t.add(ModLang.CORE_STRENGTH, "Only %s or stronger can break through");
		t.add(ModLang.CORE_STRENGTH_MORTAL, "Set by a mortal: anyone can break through");
		t.add(ModLang.CORE_RAISED, "The barrier stands.");
		t.add(ModLang.CORE_LOWERED, "The barrier is down.");
		t.add(ModLang.CORE_SHATTERED, "The barrier was shattered. It can rise again in %s s.");
		t.add(ModLang.CORE_HINT, "Paint seals from the core to Qi Veins with an Inscription Brush (within 64 blocks). Only Qi Sense shows them.");
		t.add(ModLang.CORE_TAB_BARRIER, "Barrier");
		t.add(ModLang.CORE_TAB_VEIL, "Concealment");
		t.add(ModLang.CORE_VEIL_RADIUS, "Radius: %s");
		t.add(ModLang.CORE_VEIL_ON, "Raise Concealment");
		t.add(ModLang.CORE_VEIL_OFF, "Lower Concealment");
		t.add(ModLang.CORE_VEIL_UPKEEP, "Concealment upkeep: %s qi/s");
		t.add(ModLang.CORE_UPKEEP_BOTH, "Both together: %s qi/s");
		t.add(ModLang.CORE_VEIL_STRENGTH, "Hidden from everyone but those stronger than %s");
		t.add(ModLang.CORE_VEIL_STRENGTH_MORTAL, "Set by a mortal: any cultivator sees through it");
		t.add(ModLang.CORE_VEIL_RAISED, "The concealment holds: outsiders see the land as it was.");
		t.add(ModLang.CORE_VEIL_LOWERED, "The concealment is down.");
		t.add(ModLang.CORE_MASTERY, "Your mastery of formations saves %s%% of the upkeep");
		t.add(ModLang.MSG_CORE_SECT, "The formation of the %s refuses your touch.");
		t.add(ModLang.MSG_CORE_NOT_YOURS, "This formation answers only to %s.");
		t.add(ModLang.MSG_BARRIER_TOO_STRONG, "The formation is too strong for your cultivation to break.");
		t.add(ModLang.MSG_BARRIER_GROUND, "A formation's shell runs through this ground. You are not strong enough to dig through it.");
		t.add(ModLang.MSG_BARRIER_EXPELLED, "The formation will not suffer one so weak within it. You are cast out.");
		t.add(ModLang.MSG_SEAL_UNSEEN, "The qi ink sinks into the surface, unseen by mortal eyes. Only Qi Sense reveals it.");
		t.add(ModLang.MSG_TREASURY_SEALED, "A seal of %s holds it shut. Only one a realm above its elders could break it.");
		t.add(ModLang.MSG_TREASURY_SEAL_BROKEN, "The elders' seal shatters under your hand. The treasury lies open.");
		// Players in sects (SectMembership)
		t.add(ModLang.MSG_SECT_JOINED, "You are now a disciple of the %s: %s.");
		t.add(ModLang.MSG_SECT_LEFT, "You have left the %s.");
		t.add(ModLang.MSG_SECT_EXPELLED, "You have been cast out of the %s: %s");
		t.add(ModLang.MSG_SECT_EXPELLED_TREASURY, "you laid hands on the elders' treasury again.");
		t.add(ModLang.MSG_SECT_EXPELLED_VIOLENCE, "you struck one of your own sect.");
		t.add(ModLang.MSG_SECT_EXPELLED_BANISHED, "by the word of one of its seniors.");
		t.add(ModLang.MSG_SECT_BODY_LEFT, "%s leaves the %s.");
		t.add(ModLang.MSG_SECT_BANISHED, "%s is cast out of the %s.");
		t.add(ModLang.MSG_SECT_TREASURY_WARNING, "The treasury is the elders' alone. Lay hands on it again and you will be cast out.");
		t.add(ModLang.MSG_SECT_TITLE, "By your strength you are now %s of the %s.");
		t.add(ModLang.STATS_SECT, "%s - %s");
		t.add(ModLang.TAB_SECT, "Sect");
		t.add(ModLang.SECT_TAB_LOADING, "...");
		t.add(ModLang.SECT_TAB_NONE, "You belong to no sect.");
		t.add(ModLang.SECT_TAB_HOW, "To join one, talk to any of its members and ask to join: its disciples send you to an elder, who sets you an entrance trial (a spar, holding back to your realm; win it or stand your ground to the end). A body of High grade or better, or an elder Warm to you, needs no trial. Its disciples cultivate a quarter faster on its grounds, pass its barrier, and are helped by its members.");
		t.add(ModLang.SECT_TAB_NEAREST, "Nearest: %s, %s, %s blocks to the %s.");
		t.add(ModLang.SECT_TAB_NEAREST_NONE, "No sect is known of within 4,000 blocks.");
		t.add(ModLang.SECT_TAB_BARRED, "It won't hear you for %s more day(s).");
		t.add(ModLang.SECT_TAB_INVITED, "The %s invites you to join it.");
		t.add(ModLang.SECT_TAB_ACCEPT, "Accept");
		t.add(ModLang.SECT_TAB_TITLE, "Your title: %s");
		t.add(ModLang.SECT_TAB_STANDING, "Its regard for you: %s (%s)");
		t.add(ModLang.SECT_TAB_GROUNDS_HERE, "Grounds: you stand on them (cultivating %s%% faster)");
		t.add(ModLang.SECT_TAB_GROUNDS_AWAY, "Grounds: %s blocks to the %s");
		t.add(ModLang.SECT_TAB_GROUNDS_ELSEWHERE, "Grounds: in another world");
		t.add(ModLang.SECT_TAB_BARRIER_UP, "Barrier: raised (it lets you through)");
		t.add(ModLang.SECT_TAB_BARRIER_DOWN, "Barrier: down");
		t.add(ModLang.SECT_TAB_TREASURY_OPEN, "Treasury: yours to open (Elder and above)");
		t.add(ModLang.SECT_TAB_TREASURY_CLOSED, "Treasury: elders only (a first try: a warning)");
		t.add(ModLang.SECT_TAB_TREASURY_LAST, "Treasury: warned once; another try casts you out");
		t.add(ModLang.SECT_TAB_MEMBERS, "Members: %s cultivator(s), %s player(s)");
		t.add(ModLang.SECT_TAB_DAYS, "A disciple for %s day(s). To leave, ask an elder.");
		t.add(ModLang.SECT_TAB_LEAVE, "To leave, ask an elder.");
		t.add(ModLang.SECT_TAB_PLAYER, "%s (player)");
		t.add(ModLang.SECT_TAB_OFFLINE, "away");
		t.add(ModLang.SECT_TAB_BODY, "As the body you are in:");
		t.add(ModLang.SECT_TAB_LEAVE_BUTTON, "[Leave the sect]");
		t.add(ModLang.SECT_TAB_BANISH_BUTTON, "[Banish]");
		t.add(ModLang.SECT_TAB_SURE, "[Sure?]");
		for (StatPoints.Stat stat : StatPoints.Stat.values()) {
			String name = switch (stat) {
				case STRENGTH -> "Strength";
				case CONSTITUTION -> "Constitution";
				case AGILITY -> "Agility";
				case ENDURANCE -> "Endurance";
				case SPIRIT -> "Spirit";
				case INSIGHT -> "Insight";
			};
			String effect = switch (stat) {
				case STRENGTH -> "+%s%% melee harm";
				case CONSTITUTION -> "+%s%% max health";
				case AGILITY -> "+%s%% speed, attack speed";
				case ENDURANCE -> "+%s%% armour, toughness";
				case SPIRIT -> "+%s%% qi pools";
				case INSIGHT -> "+%s%% cultivation, half in qi";
			};
			t.add(ModLang.STAT_POINT_PREFIX + stat.getId(), name);
			t.add(ModLang.STAT_POINT_PREFIX + stat.getId() + ".effect", effect);
		}
		t.add(ModLang.MSG_LIFESPAN_WARN, "Your body grows old: %s years of your lifespan remain. Break through to a new realm, or win years another way, before they run out: the heavens come to collect a spent life.");
		t.add(ModLang.MSG_LIFESPAN_END, "Your spent life is over. Everything you cultivated went with it: you begin again as a mortal, in a body born anew.");
		t.add(ModLang.MSG_SOUL_TIME_WARN, "Your soul thins among the dead: %s years of your lifespan remain before the Netherworld comes to collect it.");
		t.add(ModLang.MSG_SOUL_TIME_END, "Your lifespan is spent among the dead. Your soul scatters into the Soul River and is born again, a mortal remembering nothing of its cultivation.");
		t.add(ModLang.STATS_LIFESPAN, "Age: %s of %s years");
		t.add(ModLang.STATS_LIFESPAN_ENDLESS, "Age: %s, an immortal's years without end");
		t.add(ModLang.CMD_LIFESPAN, "%s: %s of %s years (%s left)");
		t.add(ModLang.CMD_LIFESPAN_ENDLESS, "%s: %s years lived, an immortal's without end");
		t.add(ModLang.LIFE_TRIB_HUD, "Lifespan Tribulation: %s%%");
		t.add(ModLang.LIFE_TRIB_HUD_DEAD, "The Netherworld's Lifespan Tribulation: %s%%");
		t.add(ModLang.LIFE_TRIB_HUD_WAITING, "Lifespan Tribulation, waiting beyond the gap: %s%%");
		t.add(ModLang.MSG_LIFE_TRIB_START, "Your lifespan is spent, and the heavens come to collect it: a tribulation that grows until nothing can bear it. Break through into a new realm, or take years from the grateful, before it takes you.");
		t.add(ModLang.MSG_LIFE_TRIB_START_DEAD, "Your lifespan is spent, and the Netherworld comes to collect your soul: a yin tribulation that grows until nothing can bear it. Break through into a new realm before it scatters you into the Soul River.");
		t.add(ModLang.MSG_LIFE_TRIB_BROADCAST, "The heavens come for %s: their lifespan is spent.");
		t.add(ModLang.MSG_LIFE_TRIB_PAUSED, "The heavens lose sight of you in the Spatial Gap: your lifespan tribulation waits, as strong as it was, until you come out.");
		t.add(ModLang.MSG_LIFE_TRIB_RESUMED, "The heavens find you again: your lifespan tribulation goes on, as strong as it was.");
		t.add(ModLang.MSG_LIFE_TRIB_RENEWED, "Your lifespan is renewed: the heavens withdraw.");
		t.add(ModLang.MSG_LIFE_TRIB_RENEWED_BROADCAST, "%s has won new years: the heavens withdraw.");
		t.add(ModLang.MSG_LIFE_TRIB_NO_PILL, "No pill buys a spent life back from the heavens.");
		t.add(ModLang.MSG_POSSESS_HEAVENS, "The heavens come for %s's spent life: you are driven out of the body.");
		t.add(ModLang.MSG_SOUL_BODY_TAKEN, "The heavens strike your body down where it sits: your soul goes with it.");
		// What years are spent on besides (the user's asks, 2026-10-21): the meditation's pace, space travel, Burn Lifespan, Life
		// Force's years, a mortal's old age.
		t.add(ModLang.BTN_PACE, "×%s");
		t.add(ModLang.TIP_PACE_1, "Meditation pace ×1: your own pace. Click for ×2 (twice as fast, each bit of it for twice the years).");
		t.add(ModLang.TIP_PACE_2, "Meditation pace ×2: you cultivate twice as fast, but each bit of it costs twice the years (four times the years a minute). Click for ×3.");
		t.add(ModLang.TIP_PACE_3, "Meditation pace ×3: you cultivate three times as fast, but each bit of it costs four times the years (twelve times the years a minute). Click for ×1.");
		t.add(ModLang.MSG_PACE_1, "Meditation pace ×1: your own pace.");
		t.add(ModLang.MSG_PACE_2, "Meditation pace ×2: twice as fast, each bit for twice the years.");
		t.add(ModLang.MSG_PACE_3, "Meditation pace ×3: three times as fast, each bit for four times the years.");
		t.add(ModLang.MSG_MEDITATION_SLOWED, "Your years run short: your meditation slows to its own pace (×1). You may set it faster again.");
		t.add(ModLang.SECLUSION_LINE, "Years to this realm's peak: %s (of %s left)");
		t.add(ModLang.HUD_SPACE_YEARS, "Space: %s years spent · %s left · %s to fly home");
		t.add(ModLang.HUD_CINEMATIC_SKIP, "Hold %s to skip");
		t.add(ModLang.HUD_SPACE_HOME, "Home, the Overworld: %s blocks");
		t.add(ModLang.HUD_SPACE_HOME_ABOVE, "Home, the Overworld: %s blocks, above you");
		t.add(ModLang.HUD_SPACE_HOME_BELOW, "Home, the Overworld: %s blocks, below you");
		t.add(ModLang.HUD_PLANET_WAY_OUT, "To leave: fly up past Y %s, then follow the way home");
		t.add(ModLang.MSG_SPACE_NO_WAY_HOME, "You no longer have the years to fly straight home: it would take %s, and you have %s left.");
		t.add(ModLang.MSG_SPACE_REARRANGED, "The heavens have shifted while you were away: the stars now lie all round, above and below, and you are set down at home.");
		t.add(ModLang.MSG_OLD_AGE, "Your body grows old: from now on it weakens, a little more every year (a cultivator's never does).");
		t.add(ModLang.MSG_BURN_ON, "Your lifespan burns: %s years a second (%s%% of it).");
		t.add(ModLang.MSG_BURN_ON_ENDLESS, "Your lifespan burns, and an immortal's years have no end: it costs you nothing.");
		t.add(ModLang.MSG_BURN_OFF, "Your lifespan stops burning.");
		t.add(ModLang.MSG_BURN_OUT, "Too little of your life is left to burn: the flame goes out.");
		t.add(ModLang.MSG_BURN_TOO_FEW, "Too little of your life is left to burn.");
		t.add(ModLang.MSG_ESSENCE_ON, "Your immortal essence flows: your blows and arts strike %s%% harder, for %s seconds of it.");
		t.add(ModLang.MSG_ESSENCE_OFF, "Your immortal essence settles.");
		t.add(ModLang.MSG_ESSENCE_SPENT, "Your immortal essence is spent. Only the Immortal Realm (or a small world) fills it again.");
		t.add(ModLang.MSG_ESSENCE_TOO_LITTLE, "Too little immortal essence is left in you. Only the Immortal Realm (or a small world) fills it again.");
		t.add(ModLang.MSG_DOMAIN_ON, "You unfurl the domain of your %s, %s blocks round you: %s seconds of your essence.");
		t.add(ModLang.MSG_DOMAIN_OFF, "The domain of your %s folds away.");
		t.add(ModLang.MSG_DOMAIN_SPENT, "Your immortal essence is spent: the domain of your %s folds away. Only the Immortal Realm (or a small world) fills it again.");
		t.add(ModLang.MSG_DOMAIN_TOO_LITTLE, "Too little immortal essence is left in you to unfurl a domain. Only the Immortal Realm (or a small world) fills it again.");
		t.add(ModLang.MSG_DOMAIN_LOST, "The domain of your %s can't hold here, and folds away.");
		t.add(ModLang.MSG_DOMAIN_SPACE_LOCKED, "A domain of the Law of Space locks space here: it won't open for you.");
		t.add(ModLang.MSG_DOMAIN_UNMADE, "The Unmaking tears your domain of %s apart. It folds away.");
		// The Chaos Frontier (ChaosFrontier, FirstFlame, phase 3c): crossing in and out, its storm, the First Flame's spring, the Primordial
		// Chaos's Unmaking, its stones and fragments.
		t.add(ModLang.MSG_CHAOS_ENTER, "You cross into the Chaos Frontier. Here chaos from before heaven and earth still churns: unsheltered, its storm unmakes you, and your body will not mend of itself. A Law's domain shelters you, or the First Flame's light.");
		t.add(ModLang.MSG_CHAOS_LEAVE, "You leave the Chaos Frontier behind.");
		t.add(ModLang.MSG_CHAOS_EXPOSED, "The chaos storm tears at you!");
		t.add(ModLang.MSG_CHAOS_SHELTERED, "Sheltered from the chaos storm.");
		t.add(ModLang.MSG_FIRST_FLAME, "A white-gold flame burns here, as it burned before heaven and earth were parted: the First Flame. In its light the storm can't reach you, and the Laws come the clearer.");
		t.add(ModLang.MSG_CHAOS_UNMAKING, "The Primordial Chaos draws in on itself... get clear!");
		t.add(ModLang.MSG_DAO_FRAGMENT, "The Dao Fragment dissolves into you: insight into the Law of %s.");
		t.add("item.defying-the-heavens.dao_fragment", "Dao Fragment");
		t.add(ModLang.ITEM_DAO_FRAGMENT_OF, "Dao Fragment of %s");
		t.add(ModLang.TOOLTIP_DAO_FRAGMENT, "Use it to take in its Law: %s%% of the next level's insight. Greater Laws only from Golden Immortal.");
		t.add("item.defying-the-heavens.chaos_origin_stone", "Chaos Origin Stone");
		t.add(ModLang.TOOLTIP_CHAOS_ORIGIN_STONE, "Chaos from before heaven and earth, set hard. A small world's seed is made of it.");
		t.add(ModBlocks.CHAOS_ORIGIN_ORE, "Chaos Origin Ore");
		t.add(ModBlocks.FIRST_FLAME, "First Flame");
		// The small worlds (SmallWorlds, phase 3d): the seed, its refining, the door, coming in and going out, the land grown, the guest list.
		t.add("item.defying-the-heavens.world_seed", "World Seed");
		t.add(ModLang.TOOLTIP_WORLD_SEED, "Chaos Origin Stones and Immortal Jade made one. A True Immortal (or one past it) who holds it in use for %s s refines it into a small world of their own.");
		t.add(ModBlocks.SMALL_WORLD_GATE, "Small World Gate");
		t.add("entity.defying-the-heavens.small_world_door", "Small World Door");
		t.add(ModLang.biomeKey("small_world"), "Small World");
		t.add(ModLang.MSG_SEED_NOT_IMMORTAL, "Only a True Immortal, or one past it, can refine a world out of the seed.");
		t.add(ModLang.MSG_SEED_HAVE_ONE, "You have a small world already: one is all an immortal holds.");
		t.add(ModLang.MSG_SEED_REFINING, "You draw chaos into the seed... hold it %s s.");
		t.add(ModLang.MSG_SEED_REFINED, "The seed takes root in the void and opens into a world of your own. Its land reaches %s blocks out, and grows with every level of the Laws you hold. Open its door with the Small World ability.");
		t.add(ModLang.MSG_DOOR_OPEN, "The door to your world stands open for %s s.");
		t.add(ModLang.MSG_DOOR_CLOSED, "The door to your world closes.");
		t.add(ModLang.MSG_DOOR_NOT_HERE, "Your world's door won't open here.");
		t.add(ModLang.MSG_DOOR_NOT_IMMORTAL, "Fallen below True Immortal, you can't open your world's door.");
		t.add(ModLang.MSG_DOOR_TURNED_AWAY, "The door to %s's world isn't open to you.");
		t.add(ModLang.MSG_WORLD_OWN, "Your own world. Its qi is the Immortal Realm's: x%s.");
		t.add(ModLang.MSG_WORLD_GUEST, "%s's world, a guest's welcome. Its gate is the way out.");
		t.add(ModLang.MSG_WORLD_LEFT, "You step out of the small world.");
		t.add(ModLang.MSG_WORLD_GROWN, "Your world grows with your Laws: its land reaches %s blocks out.");
		t.add(ModLang.MSG_WORLD_CAUGHT, "Beyond the island is nothing: the world sets you back on its land.");
		t.add(ModLang.MSG_WORLD_SENT_OUT, "This world isn't open to you any more: you are sent out of it.");
		t.add(ModLang.MSG_WORLD_BORNE, "Your small world comes with you, and the %s inside it. With everyone you bring, the spatial pressure on you is %s times what it would be.");
		t.add(ModLang.MSG_WORLD_CARRIED_UP, "%s has carried this world through to the other side: its gate now leads out beside them there.");
		t.add(ModLang.MSG_WORLD_BROUGHT, "You brought %s through in your small world: its gate now leads out here.");
		t.add(ModLang.MSG_GUEST_INVITED, "%s has put you on the guest list of their small world: you may walk through its door.");
		t.add(ModLang.CMD_WORLD_NONE, "You have no small world: refine a World Seed (five Chaos Origin Stones and four Immortal Jade) as a True Immortal.");
		t.add(ModLang.CMD_WORLD_INFO, "Your small world: its land reaches %s blocks out (%s laid so far), %s guests.");
		t.add(ModLang.CMD_WORLD_GUESTS, "Your world's guests: %s.");
		t.add(ModLang.CMD_WORLD_NO_GUESTS, "Your world has no guests yet: /smallworld guest add <player>.");
		t.add(ModLang.CMD_GUEST_ADDED, "%s is on your world's guest list.");
		t.add(ModLang.CMD_GUEST_ALREADY, "%s is on your world's guest list already.");
		t.add(ModLang.CMD_GUEST_SELF, "Your world is your own: no need to be your own guest.");
		t.add(ModLang.CMD_GUEST_REMOVED, "%s is off your world's guest list.");
		t.add(ModLang.CMD_GUEST_UNKNOWN, "No guest of your world is named %s.");
		// The titles players take (PlayerTitles, 2026-10-27)
		t.add(ModLang.TITLE_LABEL, "Title");
		t.add(ModLang.TITLE_HINT, "Name yourself (Enter to set)");
		t.add(ModLang.TITLE_TIP, "From Void Shattering on you may take a title: up to 50 characters. Type it and press Enter; empty the field and press Enter to clear it. It stands over your name, above your sect's title, and cultivators call you by it.");
		t.add(ModLang.MSG_TITLE_SET, "You now go by the title %s.");
		t.add(ModLang.MSG_TITLE_ANNOUNCED, "%s has taken the title %s");
		t.add(ModLang.MSG_TITLE_CLEARED, "You go by no title now.");
		t.add(ModLang.MSG_TITLE_LOCKED, "Only from Void Shattering on may you take a title.");
		// What cultivators call a player (NpcAddress, 2026-10-27): by how far above them the player stands, or below
		t.add(ModLang.address("ancestor"), "Ancestor");
		t.add(ModLang.address("lord_immortal"), "Lord Immortal");
		t.add(ModLang.address("revered"), "Revered Senior");
		t.add(ModLang.address("esteemed"), "Esteemed Senior");
		t.add(ModLang.address("senior"), "Senior");
		t.add(ModLang.address("peer"), "Fellow Daoist");
		t.add(ModLang.address("friend"), "friend");
		t.add(ModLang.address("immortal"), "Immortal %s");
		t.add(ModLang.address("above.righteous"), "young friend");
		t.add(ModLang.address("above.neutral"), "junior");
		t.add(ModLang.address("above.devilish"), "brat");
		t.add(ModLang.address("above.ghost"), "young soul");
		t.add(ModLang.address("far_above.righteous"), "little friend");
		t.add(ModLang.address("far_above.neutral"), "junior");
		t.add(ModLang.address("far_above.devilish"), "ant");
		t.add(ModLang.address("far_above.ghost"), "little soul");
		t.add(ModLang.address("mortal.righteous"), "young one");
		t.add(ModLang.address("mortal.neutral"), "mortal");
		t.add(ModLang.address("mortal.devilish"), "mortal worm");
		t.add(ModLang.address("mortal.ghost"), "warm one");
		t.add(ModLang.address("mortal.ghost_dead"), "little shade"); // the dead to one of the dead with no qi (NpcAddress#address)
		t.add(ModLang.address("titled_junior.righteous"), "young %s");
		t.add(ModLang.address("titled_junior.neutral"), "%s");
		t.add(ModLang.address("titled_junior.devilish"), "little %s");
		t.add(ModLang.address("titled_junior.ghost"), "young %s");
		// The Laws (Laws, phase 3)
		t.add(ModLang.lawKey("metal"), "Law of Metal");
		t.add(ModLang.lawKey("wood"), "Law of Wood");
		t.add(ModLang.lawKey("water"), "Law of Water");
		t.add(ModLang.lawKey("fire"), "Law of Fire");
		t.add(ModLang.lawKey("earth"), "Law of Earth");
		t.add(ModLang.lawKey("space"), "Law of Space");
		t.add(ModLang.lawKey("time"), "Law of Time");
		t.add(ModLang.lawKey("life_and_death"), "Law of Life and Death");
		for (String element : new String[]{"metal", "wood", "water", "fire", "earth"}) {
			String name = Character.toUpperCase(element.charAt(0)) + element.substring(1);
			t.add(ModLang.lawKey(element) + ".gains", "Each level: your " + name + " arts strike 10% harder and reach 5% farther.");
			t.add(ModLang.lawKey(element) + ".now", "Now: your " + name + " arts +%s%% harm, +%s%% reach.");
		}
		t.add(ModLang.lawKey("space") + ".gains", "Each level: Void Shattering's arts strike 10% harder and reach 5% farther, as do Nine Nether Step and Soul Dash; the Spatial Tear is ready 3% sooner.");
		t.add(ModLang.lawKey("space") + ".now", "Now: Void Shattering's arts and the steps +%s%% harm, +%s%% reach; the Spatial Tear %s%% sooner.");
		t.add(ModLang.lawKey("time") + ".gains", "Each level: every art's and body technique's cooldown 3% shorter.");
		t.add(ModLang.lawKey("time") + ".now", "Now: every art's and body technique's cooldown %s%% shorter.");
		t.add(ModLang.lawKey("life_and_death") + ".gains", "Each level: the ghost path's arts strike 10% harder, and all healing you take is 10% greater.");
		t.add(ModLang.lawKey("life_and_death") + ".now", "Now: the ghost path's arts +%s%% harm; your healing +%s%%.");
		t.add(ModLang.LAW_GATE, "Breaking into %s wants %s levels of the Laws comprehended (you hold %s). Meditate on a Law in the Immortal Realm: the Methods tab's Laws page.");
		t.add(ModLang.MSG_LAW_LEVEL, "You comprehend the %s to its level %s of %s.");
		t.add(ModLang.MSG_LAW_WAY_OPEN, "The Laws you hold open the way into %s.");
		t.add(ModLang.MSG_LAW_GLIMPSE, "In the blow that fells it, a glimpse of the %s.");
		t.add(ModLang.MSG_LAW_FOCUSED, "Your meditation in the Immortal Realm turns to the %s.");
		t.add(ModLang.MSG_LAW_UNFOCUSED, "No Law in your meditation's focus.");
		t.add(ModLang.MSG_LAW_GREATER_SHUT, "The %s opens to comprehension only at Golden Immortal (a body's Imperishable Gold Body).");
		t.add(ModLang.MSG_LAW_COMPLETE, "You comprehend the %s whole already.");
		t.add(ModLang.MSG_LAW_NOT_IMMORTAL, "The %s is comprehended only by a True Immortal and those past it (or an Indestructible Body and past it).");
		t.add(ModLang.METHODS_PAGE_LAWS, "Laws");
		t.add(ModLang.LAWS_TITLE, "The Laws");
		t.add(ModLang.LAWS_SEALED, "The Laws are comprehended only by a True Immortal and those past it: past True Immortal, no method carries a cultivator on, but the Laws do.");
		t.add(ModLang.LAWS_TOTAL, "Laws comprehended: %s levels");
		t.add(ModLang.LAWS_NEXT, "The way into %s wants %s");
		t.add(ModLang.LAWS_NEXT_OPEN, "The way into %s is open (it wants %s)");
		t.add(ModLang.LAWS_LADDER, "Breaking into each realm past True Immortal wants this many levels of the Laws, all together: %s.");
		t.add(ModLang.LAWS_FOCUS, "Meditating here comprehends the %s");
		t.add(ModLang.LAWS_FOCUS_AWAY, "The %s in focus: only meditation in the Immortal Realm (or a small world) comprehends it");
		t.add(ModLang.LAWS_NO_FOCUS, "No Law in focus: choose one below for your meditation in the Immortal Realm (or a small world)");
		t.add(ModLang.LAWS_CHOICES, "%s levels yours to choose, for the Five Decays weathered: +1 on a Law");
		t.add(ModLang.LAWS_CHOICE_ONE, "A level yours to choose, for the Five Decays weathered: +1 on a Law");
		t.add(ModLang.LAWS_LEVEL, "Level %s / %s");
		t.add(ModLang.LAWS_INSIGHT, "Insight toward level %s: %s%%");
		t.add(ModLang.LAWS_COMPLETE, "Comprehended whole");
		t.add(ModLang.LAWS_GREATER_SHUT, "Opens to comprehension at Golden Immortal");
		t.add(ModLang.LAWS_FOCUSED, "In focus");
		t.add(ModLang.BTN_LAW_FOCUS, "Focus");
		t.add(ModLang.BTN_LAW_CHOOSE, "+1");
		// The Five Decays (FiveDecays, phase 3)
		t.add(ModLang.MSG_DECAY_WARNING, "A shadow falls on your immortality: the Five Decays of Heaven and Man come for you tomorrow.");
		t.add(ModLang.MSG_DECAY_SIGN[0], "The first of the Five Decays: your robes stain, and your body's armour wanes.");
		t.add(ModLang.MSG_DECAY_SIGN[1], "The second: the flowers in your hair wither. Nothing mends you now.");
		t.add(ModLang.MSG_DECAY_SIGN[2], "The third: your qi falters, gathering at half, and your immortal essence drains away.");
		t.add(ModLang.MSG_DECAY_SIGN[3], "The fourth: your body sweats, and your blows and arts weaken.");
		t.add(ModLang.MSG_DECAY_SIGN[4], "The fifth: your mind can find no rest. In a minute the heavens judge you.");
		t.add(ModLang.MSG_DECAY_JUDGEMENT, "The heavens' judgement falls: %s strikes in thirty seconds, and nothing mends you. Weather it!");
		t.add(ModLang.MSG_DECAY_JUDGEMENT_BROADCAST, "%s faces the judgement of the Five Decays.");
		t.add(ModLang.MSG_DECAY_STRIKES, "Judgement of the Five Decays: %s strikes to come");
		t.add(ModLang.MSG_DECAY_WAITS, "Where the heavens can't see you, the Five Decays wait.");
		t.add(ModLang.MSG_DECAY_WEATHERED, "You have weathered the Five Decays. A level of the Laws is yours to choose: the Methods tab's Laws page.");
		t.add(ModLang.MSG_DECAY_WEATHERED_BROADCAST, "%s has weathered the Five Decays of Heaven and Man.");
		t.add(ModLang.MSG_DECAY_FAILED, "The judgement of the Five Decays strikes you down, and you live on, fallen to %s.");
		t.add(ModLang.MSG_DECAY_FAILED_BROADCAST, "%s fell to the judgement of the Five Decays.");
		t.add(ModLang.MSG_DECAY_RESTLESS, "Under the Five Decays your mind can find no rest: you cannot meditate.");
		t.add(ModLang.LAWS_DECAY_IN, "The Five Decays come for you in %s days");
		t.add(ModLang.LAWS_DECAY_SOON, "The Five Decays come for you within a day");
		t.add(ModLang.LAWS_DECAY_SIGN, "The Five Decays are upon you: sign %s of 5");
		t.add(ModLang.LAWS_DECAY_JUDGEMENT, "The judgement of the Five Decays is upon you");
		t.add(ModLang.MSG_LIFE_YEARS_DRAWN, "You drew %s years of life out of %s (%s of them are yours).");
		t.add(ModLang.MSG_LIFE_YEARS_LOST, "%s drew %s years of your life away.");
		t.add(ModLang.MSG_LIFE_YEARS_GIVEN, "You gave it %s years of your life: %s years of growth.");
		t.add(ModLang.MSG_LIFE_YEARS_TOO_FEW, "Your years are too few to give any away.");
		t.add(ModLang.AXIS_PREFIX + "longevity", "Axis of Longevity");
		t.add(ModLang.AXIS_PREFIX + "fortune", "Axis of Fortune");
		t.add(ModLang.AXIS_PREFIX + "merit", "Axis of Merit");
		t.add(ModLang.AXIS_PREFIX + "enlightenment", "Axis of Enlightenment");
		t.add(ModLang.AXIS_UNIT_PREFIX + "longevity", "years");
		t.add(ModLang.AXIS_UNIT_PREFIX + "fortune", "stones' worth");
		t.add(ModLang.AXIS_UNIT_PREFIX + "merit", "hearts");
		t.add(ModLang.AXIS_UNIT_PREFIX + "enlightenment", "stages");
		t.add(ModLang.AXIS_HOW_PREFIX + "longevity", "Heal the sick in the settlements of the Astral Realm's worlds and take years of life from them, "
				+ "%s in all. Each year taken goes onto your own lifespan too.");
		t.add(ModLang.AXIS_HOW_PREFIX + "fortune", "Bring the settlements of the Astral Realm's worlds what they lack, and absorb the spirit stones "
				+ "they share with you in turn: %s Low-Grade Spirit Stones' worth in all.");
		t.add(ModLang.AXIS_HOW_PREFIX + "merit", "Rid the settlements of the Astral Realm's worlds of what preys on them: each one slain by your "
				+ "own hand counts its hearts, %s in all.");
		t.add(ModLang.AXIS_HOW_PREFIX + "enlightenment", "Guide the lesser cultivators in the settlements of the Astral Realm's worlds through "
				+ "their walls, beside them or from within their bodies: %s stages in all.");
		t.add(ModLang.AXIS_GATE, "Your %s stands at %s / %s %s: complete it before you break through.");
		t.add(ModLang.AXIS_BAR, "%s: %s / %s %s");
		t.add(ModLang.AXIS_BAR_SHORT, "%s / %s %s");
		t.add(ModLang.MSG_AXIS_PROGRESS, "+%s toward your %s (%s / %s %s)");
		t.add(ModLang.MSG_AXIS_COMPLETE, "Your %s stands complete.");
		t.add("cultivation.defying-the-heavens.talk.topic.wish", "Their wish");
		t.add(ModLang.WISH_NOT_FOUR_AXIS, "(Only one of Four Axis could grant it.)");
		t.add(ModLang.WISH_AXES_DONE, "(Your four axes stand complete: there is no more virtue for you in it.)");
		t.add(ModLang.WISH_AXIS_DONE, "(Your axis stands complete: break through before you seek the next.)");
		t.add(ModLang.WISH_OTHER_AXIS, "(It would serve the %s, not the axis you stand at.)");
		t.add(ModLang.WISH_NONE, "We want for nothing now, thanks to you. Perhaps some other day.");
		t.add(ModLang.WISH_SAY + "longevity.1", "My mother lies sick, and fades more each day. No herb of ours can touch it.");
		t.add(ModLang.WISH_SAY + "longevity.2", "My brother took a fever three nights ago and has not woken since.");
		t.add(ModLang.WISH_SAY + "longevity.3", "Our elder is dying. Without her we would not know how to live on this world.");
		t.add(ModLang.WISH_SAY + "fortune.1", "Our stores are bare and the season turns against us. If only we had %s %s.");
		t.add(ModLang.WISH_SAY + "fortune.2", "We came here with too little. %s %s would see us through.");
		t.add(ModLang.WISH_SAY + "fortune.3", "The traders stopped coming. We need %s %s, and no one here can spare them.");
		t.add(ModLang.WISH_SAY + "merit.beast", "A great beast comes out of the wilds at night and tramples everything in its way. We cannot stand against it.");
		t.add(ModLang.WISH_SAY + "merit.rider", "Raiders ride a great beast down on us and take whatever they like. We cannot stand against them.");
		t.add(ModLang.WISH_SAY + "merit.sorcerer", "A sorcerer haunts the land past our fields. Two of ours went out and did not come back.");
		t.add(ModLang.WISH_SAY + "merit.illusionist", "Something that wears many faces haunts the woods. Those who follow it come back blind, or not at all.");
		t.add(ModLang.WISH_SAY + "merit.raiders", "Raiders come every few nights and take what we have grown. Next time they will take us.");
		t.add(ModLang.WISH_SAY + "merit.coven", "Witches have made their home nearby. Our children sicken, and our well tastes of their brews.");
		t.add(ModLang.WISH_SAY + "merit.undead", "The dead walk out of the old barrows, and they no longer rest even by day.");
		t.add(ModLang.WISH_SAY + "merit.horsemen", "Riders of bone come out of the storms. Whoever they pass falls down dead.");
		t.add(ModLang.WISH_SAY + "merit.brood", "A brood of great spiders nests in the hills. They take whatever strays from the village.");
		t.add(ModLang.WISH_SAY + "merit.pack", "A wolf pack has learned how easy our flocks are. Soon it will learn how easy we are.");
		t.add(ModLang.WISH_SAY + "merit.devilish", "A cultivator of the devilish path has made us a hunting ground. Each moon one of us is taken for a cauldron.");
		t.add(ModLang.WISH_SAY + "enlightenment.1", "I have sat at the same wall for years. I can feel the way through and cannot take it.");
		t.add(ModLang.WISH_SAY + "enlightenment.2", "My cultivation is stuck. If someone far above me would sit with me only once...");
		t.add(ModLang.WISH_SAY + "enlightenment.3", "There is no master on this world. I have gone as far as I can alone.");
		t.add(ModLang.WISH_HEALED, "They breathe easy, colour in their face again. They owe you their life: %s years they could give you, if you would take them.");
		t.add(ModLang.WISH_THREAT_OUT, "It is out there now, and it has your scent. Kill it and we are free of it.");
		t.add(ModLang.WISH_GUIDE_SIT, "Sit with me in meditation, close by. (%s seconds more)");
		t.add(ModLang.WISH_TAKE_NONE, "Take nothing.");
		t.add(ModLang.WISH_TAKE_FEW, "Take a few years (%s).");
		t.add(ModLang.WISH_TAKE_SHARE, "Take a share (%s years).");
		t.add(ModLang.WISH_TAKE_ALL, "Take all they can spare (%s years).");
		t.add(ModLang.WISH_GRANT_HEAL, "Heal them with your qi.");
		t.add(ModLang.WISH_GRANT_GIVE, "Give %s %s.");
		t.add(ModLang.WISH_GRANT_THREAT, "I'll deal with it.");
		t.add(ModLang.WISH_GRANT_GUIDE, "I'll guide you.");
		t.add(ModLang.WISH_HEAL_QI, "(Healing them takes %s%% of your qi, and you haven't that much now.)");
		t.add(ModLang.WISH_TOOK_NONE, "You ask for nothing? We will never forget you.");
		t.add(ModLang.WISH_TOOK, "It is fair, for a life. %s years are yours.");
		t.add(ModLang.WISH_GIVE_LACK, "(You haven't %s %s on you.)");
		t.add(ModLang.WISH_GIVE_OWED, "You already carry enough of others' fortune to complete your axis. Take it into yourself first; "
				+ "we would not have you carry what you don't need.");
		t.add(ModLang.WISH_GIVEN, "You've saved us. Take these, it's little enough: %s Mid-Grade Spirit Stones, a share of all we have. "
				+ "(Absorb them to fill your Axis of Fortune.)");
		t.add(ModLang.WISH_THREAT_SLAIN, "The threat to %s's people is slain.");
		t.add(ModLang.WISH_GUIDED, "Guided by you, %s breaks through to %s.");
		t.add(ModLang.WISH_NOT_FOUR_AXIS_DEAD, "(Only one of Four Axis could grant it: of the dead, one whose ghost path is.)");
		t.add(ModLang.WISH_THREAT_OUT_MANY, "They are out there now, %s of them, and they have your scent. Kill them all and we are free of them.");
		t.add(ModLang.WISH_THREAT_LOST, "What preyed on %s's people is gone, but not by your hand: their wish still stands.");
		t.add(ModLang.WISH_GUIDED_WITHIN, "From within, you carry %s through its wall to %s.");
		t.add(ModLang.MSG_SETTLEMENT_NEAR, "A settlement of the lower realms' people: %s");
		t.add(ModLang.OBSESSION_PREFIX + "longevity", "Longevity");
		t.add(ModLang.OBSESSION_PREFIX + "fortune", "Fortune");
		t.add(ModLang.OBSESSION_PREFIX + "merit", "Merit");
		t.add(ModLang.OBSESSION_PREFIX + "enlightenment", "Enlightenment");
		t.add(ModLang.OBSESSION_BOON_PREFIX + "longevity", "Lifespan x1.2");
		t.add(ModLang.OBSESSION_BOON_PREFIX + "fortune", "You pay x0.8 in trade");
		t.add(ModLang.OBSESSION_BOON_PREFIX + "merit", "+10 regard with everyone");
		t.add(ModLang.OBSESSION_BOON_PREFIX + "enlightenment", "Cultivation x1.2");
		t.add(ModLang.OBSESSION_TITLE, "Name Your Obsession");
		t.add(ModLang.OBSESSION_INTRO, "Before the tribulation, name the one thing your heart will not let go of. Your road will bend toward it, and it can never be named again.");
		t.add(ModLang.OBSESSION_AXIS, "Its axis fills twice as fast");
		t.add(ModLang.OBSESSION_CHOOSE, "Choose one, then face the tribulation.");
		t.add(ModLang.OBSESSION_CHOSEN, "Your obsession: %s");
		t.add(ModLang.OBSESSION_CONFIRM, "Face the Tribulation");
		t.add(ModLang.MSG_OBSESSION_NAMED, "You name your obsession: %s (%s). Your road bends toward it, for good.");
		t.add(ModLang.STATS_OBSESSION, "Obsession: %s");
		t.add(ModLang.STATS_OBSESSION_BOON, "Obsession: %s (%s)");
		t.add(ModLang.CMD_OBSESSION, "%s's obsession: %s (%s)");
		t.add(ModLang.CMD_OBSESSION_NONE, "%s has named no obsession yet");
		// Bloodlines: the races, their colourings and lore; the picker; what one is told; the command.
		t.add(ModLang.bloodlineKey("human"), "Human");
		t.add(ModLang.bloodlineKey("tiger"), "Tiger");
		t.add(ModLang.bloodlineKey("lizard"), "Lizard");
		t.add(ModLang.bloodlineKey("fox"), "Fox");
		t.add(ModLang.bloodlineKey("dragon"), "Dragon");
		t.add(ModLang.bloodlineVariantKey("tiger", "golden"), "Golden Tiger");
		t.add(ModLang.bloodlineVariantKey("tiger", "white"), "White Tiger");
		t.add(ModLang.bloodlineVariantKey("tiger", "black"), "Black Tiger");
		t.add(ModLang.bloodlineVariantKey("lizard", "jade"), "Jade Lizard");
		t.add(ModLang.bloodlineVariantKey("lizard", "black"), "Black Lizard");
		t.add(ModLang.bloodlineVariantKey("lizard", "crimson"), "Crimson Lizard");
		t.add(ModLang.bloodlineVariantKey("fox", "red"), "Red Fox");
		t.add(ModLang.bloodlineVariantKey("fox", "snow"), "Snow Fox");
		t.add(ModLang.bloodlineVariantKey("fox", "silver"), "Silver Fox");
		t.add(ModLang.bloodlineVariantKey("dragon", "azure"), "Azure Dragon");
		t.add(ModLang.bloodlineVariantKey("dragon", "gold"), "Golden Dragon");
		t.add(ModLang.bloodlineVariantKey("dragon", "crimson"), "Crimson Dragon");
		t.add(ModLang.bloodlineLoreKey("human"), "Born of men, with your own face. The heavens' path is yours by birth; a beast's blood may yet be awakened in you.");
		t.add(ModLang.bloodlineLoreKey("tiger"), "Kin of the White Tiger of the west. Striped and fierce, born with a demon core, its blows heavy and its eyes keen in the dark.");
		t.add(ModLang.bloodlineLoreKey("lizard"), "Of the great lizards that bask on sun-hot stones and hunt the marshes. Cold-blooded and patient, born with a demon core, quick as a whip.");
		t.add(ModLang.bloodlineLoreKey("fox"), "A fox spirit, born with a demon core and one tail. Another grows with every realm, until nine tails fan out behind it.");
		t.add(ModLang.bloodlineLoreKey("dragon"), "Of the true dragons, rarest of the demon races. Born with a demon core, horned and whiskered, slow to grow and mighty when it has.");
		t.add(ModLang.BLOODLINE_TITLE, "Choose Your Bloodline");
		t.add(ModLang.BLOODLINE_INTRO, "Whose blood runs in you? A demon beast wears its race's whole form; a human keeps their own.");
		t.add(ModLang.BLOODLINE_COLOURING, "%s");
		t.add(ModLang.BLOODLINE_OWN_SKIN, "Your own skin");
		t.add(ModLang.BLOODLINE_CORE, "Born with a demon core");
		t.add(ModLang.BLOODLINE_CONFIRM, "Begin");
		t.add(ModLang.BLOODLINE_FINAL, "Chosen once, for good.");
		t.add(ModLang.MSG_BLOODLINE_BEAST, "You are of the %s's blood: a demon of the %s race, born with a demon core.");
		t.add(ModLang.MSG_BLOODLINE_HUMAN, "You are human, born of men. A beast's blood may yet be awakened in you.");
		t.add(ModLang.JOURNAL_BLOODLINE, "Your Bloodline");
		t.add(ModLang.CMD_BLOODLINE, "%s is of the %s race: %s");
		t.add(ModLang.CMD_BLOODLINE_HUMAN, "%s is human");
		t.add(ModLang.CMD_BLOODLINE_NONE, "%s has chosen no bloodline yet");
		t.add(ModLang.CMD_BLOODLINE_ASKED, "%s is asked to choose a bloodline again");
		// The Demon Path.
		t.add(ModLang.MSG_DEMON_CORE, "A demon core burns in you, as in every %s born: your Demon Path begins at Qi Refining Early. Your blood's inheritance is %s.");
		t.add(ModLang.JOURNAL_DEMON_PATH, "The Demon Path");
		t.add(ModLang.JOURNAL_DEMON_PATH_TEXT, "Born of the %s race with a demon core, I walk the Demon Path beside the heavens' own: the same realms, its own bar. No scripture, pill or ritual carries it; my blood does (Bloodline Purification, its method), and as it climbs it teaches me my inheritance's arts, %s. Its body is the mightier and its life the longer, but the heavens strike it the harder. I cultivate it with the Cultivation tab's Path set to Demon.");
		t.add(ModLang.MSG_DEMON_STAGE_UP, "Demon Path: %s");
		t.add(ModLang.MSG_DEMON_INHERITS, "Your blood remembers: you have inherited %s.");
		t.add(ModLang.MSG_DEMON_BOTTLENECK, "Your Demon Path is at its bottleneck: break through in the cultivation menu to face the heavens' tribulation.");
		t.add(ModLang.MSG_DEMON_TRIB_START, "The heavens see a demon rise to %s, and hate it! Survive %s strikes!");
		t.add(ModLang.MSG_DEMON_TRIB_START_SINGLE, "The heavens see a demon rise to %s, and hate it! Survive the strike!");
		t.add(ModLang.MSG_DEMON_BREAKTHROUGH, "The heavens' hatred survived: your Demon Path stands at %s!");
		t.add(ModLang.MSG_DEMON_TRIB_FALL, "Backlash! Your Demon Path falls to %s.");
		t.add(ModLang.MSG_DEMON_TRIB_FLED, "You fled the heavens' tribulation. Backlash! Your Demon Path falls to %s.");
		t.add(ModLang.MSG_PATH_DEMON, "You draw on your demon core: meditating cultivates your Demon Path.");
		t.add(ModLang.BTN_PATH_DEMON, "Path: Demon");
		t.add(ModLang.METHODS_PAGE_DEMON, "Demon Path");
		t.add(ModLang.DEMON_COLUMN_PACE, "%s blood: +%s/s");
		t.add(ModLang.DEMON_COLUMN_PACE_SHORT, "+%s/s");
		t.add(ModLang.DEMON_BOTTLENECK, "Your Demon Path's bottleneck: break through to %s (the heavens' tribulation, the harder).");
		t.add(ModLang.DEMON_BOTTLENECK_SWITCH, "Your Demon Path's bottleneck: draw on your demon core (Path: Demon) to break through to %s.");
		t.add(ModLang.DEMON_PINNACLE, "Your Demon Path stands at its very pinnacle.");
		t.add(ModLang.STATS_DEMON_BODY, "Demon Path: %s");
		// The races' gifts.
		t.add(ModLang.MSG_SHED_SKIN, "You shed your skin and rise again, whole enough to fight on. (Again in %s minutes.)");
		t.add(ModLang.MSG_GIFT_COOLDOWN, "Not yet: %s s.");
		t.add(ModLang.MSG_GIFT_NO_QI, "Not enough qi (%s).");
		t.add(ModLang.MSG_ROARED, "You roar! %s cowed.");
		t.add(ModLang.MSG_ILLUSION, "You fade into an illusion for %s s.");
		t.add(ModLang.MSG_ILLUSION_BROKEN, "Your strike breaks the illusion.");
		t.add(ModLang.MSG_SETTLEMENT_SMOKE, "Smoke rises from a settlement some %s blocks to the %s.");
		t.add(ModLang.MSG_SETTLER_ARRIVES, "A newcomer has come to %s.");
		t.add(ModLang.MSG_STAT_POINTS_RETURNED, "Your cultivation has fallen: the %s stat points its lost stages gave are gone with them, the last you put in. "
				+ "The rest stay where you put them; climb back and they are yours to spend again.");
		t.add(ModLang.BTN_STAT_POINTS, "Stat Points");
		t.add(ModLang.BTN_STAT_LIST, "Stats");
		t.add(ModLang.STAT_POINTS_UNSPENT, "Points to spend: %s");
		t.add(ModLang.STAT_POINTS_EARNED, "%s earned: %s a stage, %s a realm");
		t.add(ModLang.STAT_POINTS_HINT, "+ spends a point, shift-click five");
		t.add(ModLang.STAT_POINTS_MORTAL, "Points come with your first breakthrough.");
		t.add("cultivation.defying-the-heavens.talk.topic.join", "May I join your sect?");
		t.add("cultivation.defying-the-heavens.talk.topic.trial", "I am ready for the entrance trial.");
		t.add("cultivation.defying-the-heavens.talk.topic.leave_sect", "I wish to leave the sect.");
		t.add(ModLang.talkLine("join.disciple"), "I am only a disciple. Speak to one of our elders: they decide who joins us. "
				+ "Go in, our barrier will let you pass.");
		t.add(ModLang.talkLine("join.ghost"), "The dead have no place in a sect of the living.");
		t.add(ModLang.talkLine("join.possessed"), "There is another soul behind those eyes. Come to us in your own body, if you would join us.");
		t.add(ModLang.talkLine("join.mortal"), "You have not even begun to cultivate. Open your meridians first, then come to us.");
		t.add(ModLang.talkLine("join.other_sect"), "You are already a disciple of the %s. A cultivator serves one sect.");
		t.add(ModLang.talkLine("join.barred"), "We will not take you back yet. Come again in %s days, if you still wish it.");
		t.add(ModLang.talkLine("join.hated"), "Our sect has not forgotten what you have done to us. Leave.");
		t.add(ModLang.talkLine("join.too_strong"), "One of your strength would be no disciple of ours. We cannot take you in.");
		t.add(ModLang.talkLine("join.tried"), "You have been tested today already. Train, and come back tomorrow.");
		t.add(ModLang.talkLine("join.trial"), "Then show me what you have learned: an entrance trial, against me. I will hold back to your realm. "
				+ "Win, or stand your ground until the time runs out, and you are one of us. Say when you are ready.");
		t.add(ModLang.talkLine("join.gifted"), "A body like yours needs no testing. Welcome to the %s: from today you are %s.");
		t.add(ModLang.talkLine("join.friend"), "You have long been a friend to us. Welcome to the %s: from today you are %s.");
		t.add(ModLang.talkLine("join.kin"), "Our own blood runs in you: there is nothing to test. Welcome to the %s: from today you are %s.");
		t.add(ModLang.talkLine("join.human"), "You smell of men. A clan of our blood takes no one without a beast's blood in them. Go.");
		t.add(ModLang.talkLine("join.not_body"), "We temper the body here, not qi. Begin on the Body Path, then come back to us.");
		t.add(ModLang.talkLine("join.passed"), "Well fought. From today you are one of us. Our gates are open to you.");
		t.add(ModLang.talkLine("join.failed"), "Not yet. Train, and come back tomorrow.");
		t.add(ModLang.talkLine("leave.disciple"), "Only an elder can release you from the sect.");
		t.add(ModLang.talkLine("leave.done"), "So be it. You are no longer one of us. Go well.");
		t.add(ModLang.talkLine("leave.founder"), "You are our master: we are your sect. If you would end it, do it at its Formation Core.");
		t.add(ModLang.talkLine("join.founder_only"), "Our sect is %s's. Only those our master invites may join us.");
		// The Celestial Court (CelestialCourt): a Heavenly Venerable's topic and answers, its people's own words of themselves, its merit.
		t.add("cultivation.defying-the-heavens.talk.topic.court", "I would serve the Celestial Court.");
		// (Every answer is shown in quotation marks of its own (TalkSystem#speech): these carry none, and are wholly the speaker's words.)
		t.add(ModLang.talkLine("court.join"), "Then I write your name into the Court's rolls. From today you are an Officer of the Celestial Court. "
				+ "Keep watch on the Southern Heavenly Gate's plaza while the Gate stands open, and hunt down the devilish immortals of this realm. "
				+ "The Court pays its officers in merit; its Quartermaster, on the palace terrace, takes it.");
		t.add(ModLang.talkLine("court.member"), "You hold the rank of %s in the Celestial Court, with %s merit to your name. Earn %s more "
				+ "and you will be made a %s.");
		t.add(ModLang.talkLine("court.member.top"), "You hold the rank of %s in the Celestial Court, with %s merit to your name. The Court "
				+ "has no higher rank to give you.");
		t.add(ModLang.talkLine("court.too_weak"), "The Court takes no one who could not climb the Gate.");
		t.add(ModLang.talkLine("self.court"), "I am %1$s, %2$s of the Celestial Court: a %3$s.");
		t.add(ModLang.talkLine("self.court.venerable"), "I am %1$s, the Heavenly Venerable of %2$s of the Celestial Court: a %3$s.");
		t.add(ModLang.TALK_NEEDS_COURT, "(needs the rank of Court %s)");
		t.add(ModLang.TRADE_LOCKED_RANK, "Locked: for a Court %s or higher (you: %s)");
		t.add(ModLang.TRADE_NOT_OF_COURT, "not of the Court");
		t.add(ModLang.courtRank("officer"), "Officer");
		t.add(ModLang.courtRank("captain"), "Captain");
		t.add(ModLang.courtRank("general"), "General");
		t.add(ModLang.MSG_COURT_MERIT_WATCH, "+1 merit: a minute's watch at the Southern Heavenly Gate (%s in all)");
		t.add(ModLang.MSG_COURT_MERIT_SLAIN, "+%2$s merit: %1$s, a devilish immortal, slain (%3$s in all)");
		t.add(ModLang.MSG_COURT_RANK_UP, "The Celestial Court raises you: you are one of its %ss now.");
		t.add("item.defying-the-heavens.court_merit_token", "Court Merit Token");
		t.add(ModLang.TOKEN_EARNED, "The Celestial Court's pay for its officers: a minute's watch at the open Southern Heavenly Gate, a devilish immortal slain, a primordial beast fought");
		t.add(ModLang.TOKEN_SPENT, "Spent with the Court's Quartermaster");
		t.add(ModLang.SECT_TAB_COURT, "Celestial Court: %s, %s merit");
		t.add(ModLang.SECT_TAB_COURT_NEXT, " (%s at %s)");
		// The primordial beasts (PrimordialBeast, PrimordialBeasts): their coming, the Kun become the Peng, the Phoenix's rebirth, one slain, the
		// Court's merit for one, and what a Heavenly Venerable says of them.
		t.add(ModLang.primordialComes("kun_peng"), "Far out over the sea of clouds something vast moves beneath them: the Kun has come.");
		t.add(ModLang.primordialComes("true_phoenix"), "Fire crowns a far peak: the True Phoenix has come to its roost.");
		t.add(ModLang.primordialComes("true_dragon"), "Thunder rolls across the sky: the True Dragon rides its storm here.");
		t.add(ModLang.primordialComes("primordial_chaos"), "The chaos thickens and takes a shape with no face: the Primordial Chaos stirs.");
		t.add(ModLang.MSG_PRIMORDIAL_BREACH, "The Kun breaks from the sea of clouds and spreads its wings: it is the Peng!");
		t.add(ModLang.MSG_PRIMORDIAL_EMBER, "The True Phoenix burns down to an ember... but its fire is not out.");
		t.add(ModLang.MSG_PRIMORDIAL_REBORN, "The True Phoenix rises again from its own fire!");
		t.add(ModLang.MSG_PRIMORDIAL_SLAIN, "The %s has fallen. Another of its kind will come in five days.");
		t.add(ModLang.MSG_COURT_MERIT_PRIMORDIAL, "+%2$s merit: the %1$s slain (%3$s in all)");
		t.add("cultivation.defying-the-heavens.talk.topic.beasts", "Where are the primordial beasts?");
		t.add(ModLang.talkLine("primordial"), "Four beasts older than the Court keep this realm, and none of them bows to it.");
		t.add(ModLang.primordialWhere("kun_peng"), "The Kun swims the sea of clouds %s of the Southern Heavenly Gate, some %s blocks out (about %s, %s). Wound it deep and it is the Peng.");
		t.add(ModLang.primordialGone("kun_peng"), "The Kun-Peng was slain; another comes to its waters in %s days.");
		t.add(ModLang.primordialWhere("true_phoenix"), "The True Phoenix roosts on a peak %s of the Gate, some %s blocks out (about %s, %s). Kill it once and it burns, and rises again.");
		t.add(ModLang.primordialGone("true_phoenix"), "The True Phoenix was slain; another comes to its peak in %s days.");
		t.add(ModLang.primordialWhere("true_dragon"), "The True Dragon rides its storm high in the sky %s of the Gate, some %s blocks out (about %s, %s).");
		t.add(ModLang.primordialGone("true_dragon"), "The True Dragon was slain; another rides its storm in %s days.");
		t.add(ModLang.primordialWhere("primordial_chaos"), "Out past the realm's edge, in the Chaos Frontier %s of the Gate, some %s blocks out (about %s, %s), what is left of Hundun, the Primordial Chaos, still churns. It unmakes what it catches.");
		t.add(ModLang.primordialGone("primordial_chaos"), "The Primordial Chaos was scattered; the chaos gathers into it again in %s days.");
		t.add(ModLang.MSG_PALACE_SEALED, "The Ghost King's seal of %s holds it shut. Only one a realm above the king could break it.");
		t.add(ModLang.MSG_PALACE_SEAL_BROKEN, "The Ghost King's seal shatters under your hand. The treasury lies open.");
		t.add(ModLang.BRUSH_TOOLTIP, "Paints seals of qi ink on floors and walls, to join Qi Veins to a Formation Core");
		t.add(ModLang.BRUSH_TOOLTIP_ERASE, "Sneak to wipe a seal away. Only Qi Sense shows the ink.");
		t.add(ModLang.MSG_CORE_CLAIMED, "The formation of the fallen %s answers to you now.");
		t.add(ModLang.CORE_TRUSTED_BUTTON, "Trusted...");
		t.add(ModLang.CORE_TRUSTED_TITLE, "Trusted Cultivators");
		t.add(ModLang.CORE_TRUSTED_HINT, "They pass and see through as you do.");
		t.add(ModLang.CORE_TRUSTED_COUNT, "%s of %s");
		t.add(ModLang.CORE_TRUSTED_NONE, "No one yet: only you may pass.");
		t.add(ModLang.CORE_TRUST_ADD, "Trust");
		t.add(ModLang.CORE_TRUST_REMOVE, "Stop trusting %s");
		t.add(ModLang.CORE_BACK, "Back");
		t.add(ModLang.MSG_TRUST_ADDED, "%s may now pass through the barrier.");
		t.add(ModLang.MSG_TRUST_REMOVED, "%s may no longer pass through the barrier.");
		t.add(ModLang.MSG_TRUST_UNKNOWN, "No cultivator called %s has been seen in this world.");
		t.add(ModLang.MSG_TRUST_FULL, "A formation can know at most %s cultivators.");
		t.add(ModLang.MSG_TRUST_SELF, "The formation already answers to you.");

		// Soul Projection
		t.add(ModLang.MSG_SOUL_GAINED, "Your nascent soul has formed: Soul Projection is yours.");
		t.add(ModLang.MSG_SOUL_GATHERING, "Your nascent soul gathers itself. Hold still (%s s)...");
		t.add(ModLang.MSG_SOUL_CANCELLED, "Your soul settles back into your body.");
		t.add(ModLang.MSG_SOUL_MOVED, "You moved: your soul settles back into your body.");
		t.add(ModLang.MSG_SOUL_NOT_HERE, "Your soul can't leave your body here.");
		t.add(ModLang.MSG_SOUL_GROUND, "You need steady, dry ground to send out your soul.");
		t.add(ModLang.MSG_SOUL_LOW_QI, "Not enough qi: your soul needs %s%% of your pool to leave.");
		t.add(ModLang.MSG_SOUL_LOW_GHOST_QI, "Not enough ghost qi: your soul needs %s%% of your ghost qi to leave.");
		t.add(ModLang.MSG_SOUL_NO_GHOST_QI, "Your ghost qi is spent: your soul snaps back into your body.");
		t.add(ModLang.MSG_POSSESS_GHOST_QI, "Not enough ghost qi: taking hold of a body costs %s%% of your ghost qi.");
		t.add(ModLang.MSG_SOUL_OUT, "Your nascent soul leaves your body.");
		t.add(ModLang.MSG_SOUL_RECALLING, "Your soul returns along its tether (%s s)...");
		t.add(ModLang.MSG_SOUL_BACK, "Your soul is back in your body.");
		t.add(ModLang.MSG_SOUL_NO_QI, "Your qi is spent: your soul snaps back into your body.");
		t.add(ModLang.MSG_SOUL_BUSY, "Not while your soul is out of your body.");
		t.add(ModLang.MSG_SOUL_LOST, "Your nascent soul is lost. You fall to %s.");
		t.add(ModLang.MSG_SOUL_DESTROYED, "Your nascent soul was destroyed.");
		t.add(ModLang.MSG_SOUL_SEVERED, "Your soul's tether was cut.");
		t.add(ModLang.MSG_SOUL_BODY_SLAIN, "Your body was slain while your soul was away.");
		t.add(ModLang.MSG_SOUL_BODY_GONE, "Your body is gone: your soul has nothing to return to.");
		t.add(ModLang.MSG_SOUL_FLED, "You fled a fight with your soul out of your body: its tether snapped.");
		t.add(ModLang.MSG_SOUL_BODY_HURT, "Your body is under attack! (%s / %s)");
		t.add(ModLang.MSG_SOUL_TETHER_STRUCK, "%s strikes at your tether!");
		t.add(ModLang.MSG_SOUL_SENSED, "You sense a nascent soul nearby.");
		t.add(ModLang.MSG_SOUL_BARRIER, "A barrier of qi turns your soul back.");
		t.add(ModLang.MSG_POSSESS_START, "You take hold of %s. Sneak to let go.");
		t.add(ModLang.MSG_POSSESS_CANNOT, "Your soul can't take hold of that.");
		t.add(ModLang.MSG_POSSESS_PVP, "You can't seize another player's body here.");
		t.add(ModLang.MSG_POSSESS_TOO_STRONG, "Too strong: you can only possess beings at least a realm below your own.");
		t.add(ModLang.MSG_POSSESS_QI, "Not enough qi: taking hold of a body costs %s%% of your pool.");
		t.add(ModLang.MSG_POSSESS_EJECTED, "The body you held is dead: your soul is thrown out, exposed.");
		t.add(ModLang.MSG_POSSESS_TETHER, "Your tether pulls your soul out of the body.");
		t.add(ModLang.MSG_POSSESS_DEAD, "The dead have no body to take.");
		t.add(ModLang.MSG_POSSESS_INHABIT, "You are in %s's body: everything they carry, their strength and their cultivation are yours to use. "
				+ "Soul Projection (on your ability wheel) leaves it.");
		t.add(ModLang.MSG_POSSESS_TAKEN, "%s's nascent soul has taken your body. You can only watch through its eyes until it lets go.");
		t.add(ModLang.MSG_POSSESS_FREED, "Your body is your own again.");
		t.add(ModLang.MSG_POSSESS_LET_GO, "You leave the body.");
		t.add(ModLang.MSG_POSSESS_BODY_DIED, "The body you were in has died: your soul is thrown out.");
		t.add(ModLang.MSG_CORPSE_RISE, "You rise in the body of %s.");
		t.add(ModLang.MSG_CORPSE_FELL, "The body falls where it stands, and you are thrown out of it.");
		t.add(ModLang.MSG_CORPSE_LEFT, "You leave the body. It lies down again.");
		t.add(ModLang.MSG_CORPSE_NO_GHOST_QI, "Your ghostly qi runs dry: the body falls, and you are a ghost again.");
		t.add(ModLang.MSG_CORPSE_ROTS, "The body of %s begins to rot.");
		t.add(ModLang.MSG_CORPSE_BARE, "The body of %s is bare bones now.");
		t.add(ModLang.MSG_CORPSE_SECT_TURNS, "The %s sees its dead walk, and turns on you.");
		t.add(ModLang.MSG_CORPSE_NO_FOOD, "The dead eat nothing.");
		t.add(ModLang.MSG_CORPSE_YIN_NONE, "Meditating in the dead refines only Corpse Yin Refining, and your ghost path doesn't practise it.");
		t.add(ModLang.MSG_CORPSE_YIN_OWED, "Corpse yin refined: %s%% of a stage, yours when you leave this body.");
		t.add(ModLang.MSG_GHOST_POSSESS_NONE, "No body before you: look at one within %s blocks, one of the dead lying there, or a living player or cultivator.");
		t.add(ModLang.MSG_GHOST_POSSESS_DRY, "Your ghostly qi runs dry: you slip out of the body, a ghost again.");
		t.add(ModLang.MSG_GHOST_POSSESS_INHABIT, "You are in %s's body: everything they carry, their strength and their cultivation are yours to use. "
				+ "Ghostly Possession (on your ability wheel) leaves it.");
		t.add(ModLang.MSG_GHOST_POSSESS_TAKEN, "%s's ghost has taken your body. You can only watch through its eyes until it lets go.");
		t.add(ModLang.MSG_POSSESS_OWNER_LEFT, "The body's owner is gone, and their body with them: your soul is thrown out.");
		t.add(ModLang.MSG_POSSESS_LOST, "The body slips from your hold: your soul is thrown out.");
		t.add(ModLang.MSG_POSSESS_OWNER_AWAY, "%s has left the world; their body is still yours.");
		t.add(ModLang.MSG_POSSESS_OWNER_BACK, "%s is back, watching through their body's eyes.");
		t.add(ModLang.MSG_POSSESS_STILL_HELD, "%s's nascent soul still holds your body. You can only watch through its eyes until it lets go.");
		t.add(ModLang.MSG_POSSESS_DIED_AWAY, "Your body died while another's soul held it.");
		t.add(ModLang.MSG_POSSESS_GUIDANCE, "Your soul stands above this body: meditating in it, you cultivate it %s times as fast as it could alone.");
		t.add(ModLang.MSG_POSSESS_MERIDIANS, "Your soul's might forces open %s's meridians: the body can cultivate now.");
		t.add(ModLang.MSG_POSSESS_MERIDIANS_TAKEN, "The soul in your body has forced your meridians open: you can cultivate now.");
		t.add(ModLang.ABILITY_SOUL_WOUNDED, "Your soul is wounded: %s of %s hearts. It mends while it rests in a body (yours, or one it possesses).");
		t.add(ModLang.HUD_SOUL_GATHERING, "Leaving your body... %s s");
		t.add(ModLang.HUD_SOUL_RECALLING, "Returning to your body... %s s");
		t.add(ModLang.HUD_SOUL_TETHER, "Tether: %s / %s blocks");
		t.add(ModLang.HUD_SOUL_BODY, "Body %s / %s");
		t.add(ModLang.HUD_SOUL_POSSESSING, "In %s (sneak to let go)");
		t.add(ModLang.HUD_SOUL_INSIDE, "In %s's body (Soul Projection leaves it)");
		t.add(ModLang.HUD_SOUL_OWN_QI_LABEL, "Own Qi");
		t.add(ModLang.HUD_ESSENCE_LABEL, "Essence");
		t.add(ModLang.HUD_SOUL_OWN_GHOST_QI_LABEL, "Own Ghost Qi");
		t.add(ModLang.HUD_SOUL_TETHER_AWAY, "Tether: across the realms");
		t.add(ModLang.HUD_SOUL_TETHER_ENDLESS, "Tether: %s blocks, no end");
		t.add(ModLang.HUD_BAR_HEALTH, "Health");
		t.add(ModLang.HUD_BAR_QI, "Qi");
		t.add(ModLang.HUD_BAR_SOUL, "Soul");
		t.add(ModLang.HUD_SOUL_HEADER, "%s's soul");
		t.add(ModLang.HUD_SOUL_OUT, "Soul out");
		t.add(ModLang.HUD_SOUL_BODY_HEADER, "Body");
		t.add(ModLang.HUD_PRESSED_TO, "Pressed to %s: -%s%%");
		t.add(ModLang.HUD_SLOT_SPELL, "Art");
		t.add(ModLang.HUD_SLOT_ABILITY, "Ability");
		t.add(ModLang.HALL_LADDER, "Ladder of Realms");
		t.add(ModLang.HALL_DRAWN_IN, "Drawn in");
		t.add(ModLang.HALL_REALM_STAGE, "%s, %s");
		t.add(ModLang.HALL_CODEX, "Codex");
		t.add(ModLang.HALL_PATH_TIP, "Meditation draws in this path's qi. Press for the next path.");
		t.add(ModLang.HALL_CULT, "Cultivation: %s / %s (%s%%)");
		t.add(ModLang.HALL_CULT_MAX, "Cultivation: Maximum");
		t.add(ModLang.HALL_PER_SECOND, "+%s a second");
		t.add(ModLang.HALL_NO_METHOD, "gathers nothing");
		t.add(ModLang.HALL_AXES_FILL, "filled by your axes");
		t.add(ModLang.HALL_RESTING, "Resting");
		t.add(ModLang.HALL_STOP, "Stop");

		// The Ritual to the Heavens (HeavenRitual, HeavenAltar)
		t.add(ModBlocks.HEAVEN_ALTAR, "Heaven Altar");
		t.add(ModLang.ritualOffering("unworthy"), "Unworthy");
		t.add(ModLang.ritualOffering("proper"), "Proper");
		t.add(ModLang.ritualOffering("generous"), "Generous");
		t.add(ModLang.ritualOffering("lavish"), "Lavish");
		t.add(ModLang.ritualOffering("heavenly"), "Heavenly");
		t.add(ModLang.ritualGrandeur("humble"), "Humble");
		t.add(ModLang.ritualGrandeur("modest"), "Modest");
		t.add(ModLang.ritualGrandeur("grand"), "Grand");
		t.add(ModLang.ritualGrandeur("magnificent"), "Magnificent");
		t.add(ModLang.ALTAR_TOOLTIP, "Where the Ritual to the Heavens is performed: the heavens' permission to cultivate past Qi Refining Mid");
		t.add(ModLang.ALTAR_TOOLTIP_BEGIN, "Right-click: lay offerings. Sneak + right-click, empty-handed: begin");
		t.add(ModLang.ALTAR_TRAY, "Offerings to the Heavens");
		t.add(ModLang.ALTAR_CHANCE, "Chance");
		t.add(ModLang.ALTAR_OFFERING, "Offering");
		t.add(ModLang.ALTAR_WORTH, "Worth %s");
		t.add(ModLang.ALTAR_WORTH_NEXT, "Worth %1$s · %2$s at %3$s");
		t.add(ModLang.ALTAR_ALTAR, "Altar");
		t.add(ModLang.ALTAR_HEIGHT, "Height");
		t.add(ModLang.ALTAR_HEIGHT_Y, "Y %s");
		t.add(ModLang.ALTAR_REWARD, "Reward");
		t.add(ModLang.ALTAR_REWARD_LEAVE, "Permission to cultivate");
		t.add(ModLang.ALTAR_REWARD_FAVOUR, "+ Heaven's Favour %1$s (+%2$s%%)");
		t.add(ModLang.ALTAR_REWARD_HAVE, "Favour %s already yours");
		t.add(ModLang.altarPart("platform"), "Platform");
		t.add(ModLang.altarPart("terraces"), "Levels");
		t.add(ModLang.altarPart("noble"), "Noble stone");
		t.add(ModLang.altarPart("pillars"), "Pillars");
		t.add(ModLang.altarPart("lights"), "Lights");
		t.add(ModLang.altarPart("treasures"), "Treasures");
		t.add(ModLang.altarState("ready"), "Sneak + right-click the altar, empty-handed, to begin.");
		t.add(ModLang.altarState("granted"), "The heavens have already permitted you to cultivate.");
		t.add(ModLang.altarState("not_yet"), "The ritual waits for Qi Refining Mid.");
		t.add(ModLang.altarState("dawn"), "The heavens will not hear you again until dawn.");
		t.add(ModLang.altarState("busy"), "Not now: finish what you are doing first.");
		t.add(ModLang.altarState("no_sky"), "The heavens can't see this altar: it needs open sky.");
		t.add(ModLang.ALTAR_NO_SKY, "The heavens cannot see this altar: it needs open sky above it.");
		t.add(ModLang.FAVOUR_LINE, "Heaven's Favour: +%s%%");
		t.add(ModLang.RITUAL_AHEAD, "Before Qi Refining Late: the Ritual to the Heavens.");
		t.add(ModLang.RITUAL_GATE, "The heavens must grant you leave to go on.");
		t.add(ModLang.RITUAL_HOW, "At a Heaven Altar under open sky, lay offerings, then sneak, right-click it empty-handed and kneel there, still, for 15 seconds.");
		t.add(ModLang.MSG_RITUAL_GATE, "Qi Refining Mid is full. Perform the Ritual to the Heavens at a Heaven Altar to go further.");
		t.add(ModLang.MSG_RITUAL_BEGIN, "The ritual begins (%1$s, %2$s chance). Kneel still.");
		t.add(ModLang.MSG_RITUAL_NOT_NOW, "The heavens have nothing to grant you now.");
		t.add(ModLang.MSG_RITUAL_DAWN, "The heavens will not hear you again until dawn.");
		t.add(ModLang.MSG_RITUAL_ALTAR_BUSY, "Someone is already praying at this altar.");
		t.add(ModLang.MSG_RITUAL_BUSY, "Not now: finish what you are doing first.");
		t.add(ModLang.MSG_RITUAL_MOVED, "You moved: the ritual is broken, the offering lost.");
		t.add(ModLang.MSG_RITUAL_BROKEN, "The ritual is broken, the offering lost.");
		t.add(ModLang.MSG_RITUAL_SUCCESS, "The heavens permit you to cultivate past Qi Refining Mid.");
		t.add(ModLang.MSG_RITUAL_FAVOUR, "Heaven's Favour: +%s%% cultivation");
		t.add(ModLang.MSG_RITUAL_FAIL, "The heavens are silent. Ask again after dawn.");
		t.add(ModLang.RITUAL_TITLE_SUCCESS, "The Heavens Grant You Permission");
		t.add(ModLang.RITUAL_TITLE_FAIL, "The Heavens Are Silent");
		t.add(ModLang.HUD_RITUAL, "Kneeling before the heavens... %s:%s");

		// What cultivators say of their own accord (NpcLife, NpcSpeech): every line and its variants, kept in NpcLines.
		NpcLines.english().forEach((key, text) -> t.add(key, text));

		// The mod's advancements (ModAdvancements): each one's title and description.
		ModAdvancements.english().forEach((key, text) -> t.add(key, text));
	}

	/** The secret realms (SecretRealms, HerbValleyWorks, SecretRealmRivals, 2026-10-31): their blocks, items, guardians, words and tales. */
	private static void secretRealms(TranslationBuilder t) {
		t.add(ModLang.secretRealm("verdant_herb_valley"), "Verdant Herb Valley");
		t.add("biome.defying-the-heavens.herb_valley", "Verdant Herb Valley");
		t.add("gamerule.secretRealms", "Secret realms stir and open");
		t.add("gamerule.secretRealms.description", "Each secret realm opens in its turn by the world's clock. Off, none stirs, one open now closes, and its Seal stays shut.");
		t.add(ModBlocks.SECRET_REALM_GATE, "Secret Realm Gate");
		t.add(ModBlocks.SECRET_REALM_SEAL, "Seal Keystone");
		t.add(ModBlocks.KILLING_FORMATION, "Killing Formation Eye");
		t.add(ModBlocks.TRIAL_BARRIER, "Trial Barrier");
		t.add(ModBlocks.PILL_SAGE_CAULDRON, "Pill Sage's Cauldron");
		t.add(ModItems.DEPARTURE_JADE, "Departure Jade");
		t.add(ModItems.ANCIENT_ESSENCE, "Ancient Essence");
		t.add(ModItems.SPRING_OF_THE_ANCIENTS, "Spring of the Ancients");
		t.add(ModItems.PILL_SAGE_NOTES, "The Pill Sage's Notes");
		t.add(ModItems.PILL_SAGE_PAGE, "A Page of the Pill Sage's Notes");
		t.add(ModEntities.VINE_KEEPER, "Vine Keeper");
		t.add(ModEntities.BRONZE_PUPPET, "Bronze Puppet");
		t.add(com.example.defyingtheheavens.ModEffects.ANCIENT_SPRING, "Spring of the Ancients");
		t.add(ModLang.TOOLTIP_DEPARTURE_JADE, "Inside a secret realm, hold it up for %s seconds to be carried out beside its Seal. A blow breaks its light.");
		t.add(ModLang.TOOLTIP_ANCIENT_ESSENCE, "A vanished master's refined essence: one more stat point, for good");
		t.add(ModLang.TOOLTIP_ANCIENT_SPRING, "Drunk, meditation gathers %s more cultivation for a day");
		t.add(ModLang.TOOLTIP_SAGE_NOTES, "Read it: a whole rank of alchemy at once");
		t.add(ModLang.TOOLTIP_SAGE_PAGE, "Read it: a fifth of the way to your next rank of alchemy");
		t.add(ModLang.MSG_JADE_OUTSIDE, "The jade stirs only inside a secret realm.");
		t.add(ModLang.MSG_JADE_GATHERS, "The jade's light gathers... hold it %s seconds.");
		t.add(ModLang.MSG_JADE_BROKEN, "The blow breaks the jade's light.");
		t.add(ModLang.MSG_ESSENCE_TAKEN, "The ancient essence settles into you: one more stat point (%s to spend).");
		t.add(ModLang.MSG_SPRING_DRUNK, "The ancients' spring runs clear through your meridians.");
		t.add(ModLang.MSG_SAGE_NOTES_NOTHING, "There is nothing in these pages you do not already know.");
		t.add(ModLang.MSG_SAGE_NOTES_READ, "You read the Pill Sage's notes from cover to cover, and the cauldron's ways open before you.");
		t.add(ModLang.MSG_SAGE_PAGE_READ, "You study the Pill Sage's page closely.");
		t.add(ModLang.MSG_SECRET_STIRS, "The %1$s stirs. Its Seal lies %2$s, some %3$s blocks away. It opens in %4$s minutes.");
		t.add(ModLang.MSG_SECRET_OPENS, "The %s has opened. Its gate stands open for %s minutes.");
		t.add(ModLang.MSG_SECRET_GATE_SEALED, "The gate of the %s has sealed behind those within.");
		t.add(ModLang.MSG_SECRET_QUAKES, "The %s quakes. It closes in %s minutes.");
		t.add(ModLang.MSG_SECRET_CAST_OUT, "The %s casts you out.");
		t.add(ModLang.MSG_SECRET_DEPARTED, "The Departure Jade's light carries you out of the %s.");
		t.add(ModLang.MSG_SECRET_BACK_AT_SEAL, "You come to beside the Seal of the %s.");
		t.add(ModLang.MSG_SECRET_ENTERED, "You enter the %1$s. Its qi is %2$s times as dense. %3$s minutes remain.");
		t.add(ModLang.MSG_SECRET_LIVING_ONLY, "The %s admits only the living.");
		t.add(ModLang.MSG_SECRET_OWN_BODY, "Only one in their own body may pass the Seal.");
		t.add(ModLang.MSG_SECRET_BEARING, "The Seal will not let you pass bearing others.");
		t.add(ModLang.MSG_SECRET_BUSY, "Not in the middle of a tribulation.");
		t.add(ModLang.MSG_SECRET_TOO_WEAK, "The %s turns you back. It admits only %s and above.");
		t.add(ModLang.MSG_SECRET_CAUGHT, "The edge of the %s turns you back.");
		t.add(ModLang.MSG_SECRET_PRESSED, "The sky of the %s presses you down.");
		t.add(ModLang.MSG_SECRET_SEALED_SPACE, "Space is sealed in a secret realm.");
		t.add(ModLang.MSG_SECRET_INFO, "The %1$s: it admits %2$s and above, and is meant for %3$s.");
		t.add(ModLang.MSG_SECRET_INFO_GATE, "Its gate stands open for %s more.");
		t.add(ModLang.MSG_SECRET_INFO_SEALED, "It stands open behind a sealed gate, %s more.");
		t.add(ModLang.MSG_SECRET_INFO_STIRRING, "It stirs, and opens in %s.");
		t.add(ModLang.MSG_SECRET_INFO_SLEEPING, "It sleeps, and stirs again in about %s.");
		t.add(ModLang.MSG_SECRET_INFO_HEIR, "Its Great Inheritance was taken by %s.");
		t.add(ModLang.MSG_SECRET_INFO_HEIR_WAITS, "Its Great Inheritance still waits for an heir.");
		t.add(ModLang.MSG_SECRET_YEARS, "%s years");
		t.add(ModLang.MSG_SECRET_YEAR, "a year");
		t.add(ModLang.MSG_SECRET_HOURS, "%s hours");
		t.add(ModLang.SECRET_SOMEONE, "Someone");
		t.add(ModLang.MSG_GATEKEEPER_WAKES, "The Gatekeeper wakes and meets you as an equal, at %s.");
		t.add(ModLang.MSG_GATEKEEPER_BUSY, "The Gatekeeper is fighting another challenger.");
		t.add(ModLang.MSG_GATEKEEPER_PASSED, "The Gatekeeper kneels. The hall's barrier will let you through.");
		t.add(ModLang.MSG_SAGE_TRIALS, "Two trials stand before the Pill Sage's hall: defeat its Gatekeeper, then brew a Foundation Pill of Mid-Grade or better in the master's cauldron. %s");
		t.add(ModLang.MSG_SAGE_GREAT, "His Great Inheritance still waits.");
		t.add(ModLang.MSG_SAGE_LESSER, "His Great Inheritance is taken; a lesser legacy waits for the first to pass this time.");
		t.add(ModLang.MSG_SAGE_FALLS_SHORT, "The master's cauldron is not satisfied: a Foundation Pill of Mid-Grade or better.");
		t.add(ModLang.MSG_SAGE_INHERITED, "%s has taken the Pill Sage's Great Inheritance in the %s!");
		t.add(ModLang.MSG_SAGE_LEGACY, "The Pill Sage's hall grants you a lesser legacy. His Great Inheritance went to %s.");
		t.add(ModLang.MSG_SAGE_SILENT, "The hall is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_BLOOM_BEGINS, "The valley's heart blooms! A ten-thousand-year Spirit Ginseng flowers on the island, for %s minute.");
		t.add(ModLang.MSG_BLOOM_TAKEN, "%s took the heart's bloom.");
		t.add(ModLang.MSG_BLOOM_WITHERS, "The heart's bloom withers, untaken.");
		t.add(ModLang.CMD_SECRET_STIRRED, "The %s stirs.");
		t.add(ModLang.CMD_SECRET_OPENED, "The %s opens.");
		t.add(ModLang.CMD_SECRET_CLOSED, "The %s closes.");
		t.add(ModLang.CMD_SECRET_UNKNOWN, "No secret realm is called %s.");
		t.add(ModLang.CMD_SECRET_OPEN, "Open, %s left; %s players inside.");
		t.add(ModLang.CMD_SECRET_STIRRING, "Stirring: it opens in %s.");
		t.add(ModLang.CMD_SECRET_SLEEPING, "Sleeping: it stirs again in about %s.");
		t.add(ModLang.CMD_SECRET_SEAL_AT, "Its Seal: %s %s %s (opened %s times).");
		t.add(ModLang.HUD_SECRET_INSIDE, "%s · %s left");
		t.add(ModLang.HUD_SECRET_QUAKING, "%s is closing · %s");
		t.add(ModLang.HUD_SECRET_STIRRING, "%s stirs · opens in %s");
		t.add(ModLang.HUD_SECRET_GATE, "%s · its gate open %s");
		t.add(ModLang.rumour("realm.stirs"), "They say the %1$s stirs. Its Seal lies %2$s of here, in the %3$s, some %4$s blocks off.");
		t.add(ModLang.rumour("realm.heir"), "They say %s took the Great Inheritance of the %s.");
		t.add(ModLang.rumour("realm.fallen"), "They say %s fell in the %s. Whatever they carried lies there still.");
		// The lists (Rankings) and a sect founded by a player (PlayerSects), talked of round their world.
		t.add(ModLang.rumour("ranking"), "Have you heard? %s beat %s, and stands number %s on the %s now.");
		t.add(ModLang.rumour("founding"), "They say a new sect has been founded, the %1$s, by %2$s. Its grounds lie %3$s of here, in the %4$s, some %5$s blocks off.");
		t.add(ModLang.TALK_RANKED, "Number %s of the %s! %s");
		t.add(ModLang.RANKING_TITLE, "The Lists");
		t.add(ModLang.RANKING_EMPTY, "No one is known on this list yet.");
		t.add(ModLang.RANKING_YOU, "You stand number %s on the %s.");
		t.add(ModLang.RANKING_YOU_OFF, "You aren't among the hundred on the %s.");
		t.add(ModLang.RANKING_ROW, "%s. %s");
		t.add(ModLang.RANKING_HINT, "Strongest first. Beat one above you to take their place.");
		t.add(ModLang.rumour("sect_ranking"), "Have you heard? The %1$s has passed the %2$s, and is number %3$s of the sects on the %4$s now.");
		t.add(ModLang.rumour("lost"), "They say %1$s of the %2$s was sent out (%3$s) and never came back.");
		t.add(ModLang.RANKING_MODE_PEOPLE, "Cultivators");
		t.add(ModLang.RANKING_MODE_SECTS, "Sects");
		t.add(ModLang.RANKING_SECT_YOU, "Your sect stands number %s of the sects on the %s.");
		t.add(ModLang.RANKING_SECT_YOU_OFF, "Your sect isn't among the ten sects on the %s.");
		t.add(ModLang.RANKING_SECT_EMPTY, "No sect stands on this list yet.");
		t.add(ModLang.RANKING_SECT_SCORE, "%s");
		t.add(ModLang.RANKING_SECT_PEOPLE, "%s people, the strongest at %s");
		t.add(ModLang.RANKING_SECT_PLAYERS, "Founded by a player");
		t.add(ModLang.BTN_JOURNAL_RUMOURS, "Rumours");
		t.add(ModLang.BTN_JOURNAL_RANKINGS, "The Lists");
		t.add(ModLang.TOOLTIP_RANKING_STELE, "Right-click to read the hundred strongest of every world");
		for (com.example.defyingtheheavens.Rankings.Board board : com.example.defyingtheheavens.Rankings.Board.values()) {
			t.add(ModLang.rankingBoard(board.getId()), switch (board) {
				case EARTH -> "Earth List";
				case HEAVEN -> "Heaven List";
				case VOID -> "Void List";
				case IMMORTAL -> "Immortal List";
				case NETHERWORLD -> "Netherworld List";
			});
			t.add(ModLang.rankingBoardShort(board.getId()), switch (board) {
				case EARTH -> "Earth";
				case HEAVEN -> "Heaven";
				case VOID -> "Void";
				case IMMORTAL -> "Immortal";
				case NETHERWORLD -> "Netherworld";
			});
		}
		t.add(ModBlocks.RANKING_STELE, "Ranking Stele");

		// Sects founded by players (PlayerSects, 2026-11-10): founding at a Formation Core, aspirants, invitations, tribute, disbanding.
		t.add(ModLang.MSG_PSECT_NOT_OWNER, "Only this core's owner may found a sect on it.");
		t.add(ModLang.MSG_PSECT_DEAD, "The dead found no sects.");
		t.add(ModLang.MSG_PSECT_IN_SECT, "You are of the %s already: one belongs to a single sect.");
		t.add(ModLang.MSG_PSECT_WEAK, "Only one of Nascent Soul or above may found a sect.");
		t.add(ModLang.MSG_PSECT_NO_SECTS, "No sects stand in this world: no aspirant would ever come.");
		t.add(ModLang.MSG_PSECT_TERRITORY, "This is the %s's land, or too near it.");
		t.add(ModLang.MSG_PSECT_BARRIER, "Raise the barrier first: a sect lives behind its own.");
		t.add(ModLang.MSG_PSECT_MATS, "Lay at least %s meditation mats inside the barrier (%s there now).");
		t.add(ModLang.MSG_PSECT_FOUNDED, "You found the %s. Aspirants will come, about one a day while it has places.");
		t.add(ModLang.MSG_PSECT_REVIVED, "The %s lives again, with you as its master. Aspirants will come, about one a day while it has places.");
		t.add(ModLang.MSG_PSECT_RENAMED, "Your sect is called the %s now.");
		t.add(ModLang.MSG_PSECT_ARRIVED, "An aspirant, %s (%s), comes to the %s and is taken in as %s.");
		t.add(ModLang.MSG_PSECT_INVITE_UNKNOWN, "No one called %s is here.");
		t.add(ModLang.MSG_PSECT_INVITE_MEMBER, "%s is of the %s already.");
		t.add(ModLang.MSG_PSECT_INVITE_PENDING, "%s has your invitation already: it stands a few minutes yet.");
		t.add(ModLang.MSG_PSECT_INVITE_SENT, "You invite %s to join the %s. The invitation stands for five minutes.");
		t.add(ModLang.MSG_PSECT_INVITED, "%s invites you to join the %s.");
		t.add(ModLang.MSG_PSECT_ACCEPT, "[Accept]");
		t.add(ModLang.MSG_PSECT_ACCEPT_HOVER, "Join the %s");
		t.add(ModLang.MSG_PSECT_NO_INVITE, "No sect's invitation stands for you now.");
		t.add(ModLang.MSG_PSECT_ACCEPTED, "%s joins the %s.");
		t.add(ModLang.MSG_PSECT_JOIN_POSSESSED, "Come in your own body to join a sect.");
		t.add(ModLang.MSG_PSECT_JOIN_DEAD, "The dead join no sect of the living.");
		t.add(ModLang.MSG_PSECT_JOIN_HUMAN, "The %s is a clan: it takes only those with a beast's blood.");
		t.add(ModLang.MSG_PSECT_JOIN_NOT_BODY, "The %s tempers the body: begin on the Body Path first.");
		t.add(ModLang.MSG_PSECT_JOIN_MORTAL, "Begin cultivating first: a sect takes no mortal.");
		t.add(ModLang.MSG_PSECT_JOIN_OTHER, "You are of the %s: leave it before you join another.");
		t.add(ModLang.MSG_PSECT_TRIBUTE, "You take %s Low spirit stones' worth of tribute from the %s.");
		t.add(ModLang.MSG_PSECT_NO_TRIBUTE, "No tribute is waiting yet.");
		t.add(ModLang.MSG_PSECT_SPOILS, "You take the %s stacks of spoils your people brought back to the %s.");
		t.add(ModLang.MSG_PSECT_DISBANDED, "The %s is disbanded. Its people go their own ways.");
		t.add(ModLang.MSG_PSECT_CORE_LOST, "The %s's Formation Core is gone, and the sect breaks up. Its people go their own ways.");
		t.add(ModLang.MSG_PSECT_FOUNDER_STAYS, "You founded the %s: if you would end it, disband it at its Formation Core.");
		t.add(ModLang.CORE_SECT_BUTTON, "Sect");
		t.add(ModLang.CORE_SECT_FOUND_TITLE, "Found a Sect");
		t.add(ModLang.CORE_SECT_NAME_HINT, "Its name");
		t.add(ModLang.CORE_SECT_FOUND, "Found");
		t.add(ModLang.CORE_SECT_REVIVE, "The fallen %s would live again here (its name, unless you give another).");
		t.add(ModLang.CORE_SECT_RULES, "One of Nascent Soul or above, of no sect, may found a sect at their core: its barrier up, %s or more meditation mats inside, in a world with sects, on no other sect's land.");
		t.add(ModLang.CORE_SECT_MATS, "Meditation mats inside the barrier: %s. Places for your realm: %s at most.");
		t.add(ModLang.CORE_SECT_READY, "All is ready: name it and found it.");
		t.add(ModLang.CORE_SECT_PLACES, "Members %s of %s places (%s mats inside, %s at most for your realm)");
		t.add(ModLang.CORE_SECT_GROUNDS, "Gates (Sect Plaques): %s. Altar of Heaven: %s.");
		t.add(ModLang.CORE_SECT_NO_GATE, "Hang a Sect Plaque by your gate: aspirants come in there, and guards keep it.");
		t.add(ModLang.CORE_SECT_TRIBUTE, "Tribute waiting: %s Low stones' worth (%s a day)");
		t.add(ModLang.CORE_SECT_SPOILS, "Spoils from errands waiting: %s stacks (Collect takes them too)");
		t.add(ModLang.CORE_SECT_NEXT, "The next aspirant comes in about %s.");
		t.add(ModLang.CORE_SECT_FULL, "Every place is filled: lay more mats for more.");
		t.add(ModLang.CORE_SECT_RENAME, "Rename");
		t.add(ModLang.CORE_SECT_INVITE, "Invite");
		t.add(ModLang.CORE_SECT_INVITE_HINT, "A player's name");
		t.add(ModLang.CORE_SECT_COLLECT, "Collect");
		t.add(ModLang.CORE_SECT_DISBAND, "Disband");
		t.add(ModLang.CORE_SECT_SURE, "Sure?");
		t.add(ModLang.CORE_SECT_NONE, "No one yet: aspirants come about one a day.");
		t.add(ModLang.CORE_SECT_EXPEL, "Cast %s out of the sect");
		t.add(ModLang.CORE_SECT_PLAYER, "%s (player)");
		t.add(ModLang.TOOLTIP_SECT_PLAQUE, "Hang it by your sect's gate: its aspirants come in there, and its guards keep it");
		t.add(ModBlocks.SECT_PLAQUE, "Sect Plaque");

		// The second phase (2026-10-31): the Sunken Sword Tomb (SwordTombWorks) and the Ancient Battlefield (BattlefieldWorks).
		t.add(ModLang.secretRealm("sunken_sword_tomb"), "Sunken Sword Tomb");
		t.add(ModLang.secretRealm("ancient_battlefield"), "Ancient Battlefield");
		t.add("biome.defying-the-heavens.sword_tomb", "Sunken Sword Tomb");
		t.add("biome.defying-the-heavens.old_war_field", "Ancient Battlefield");
		t.add(ModBlocks.BURIED_SWORD, "Buried Sword");
		t.add(ModItems.SLEEPING_SWORD, "Sleeping Sword");
		t.add(ModItems.WAR_GENERALS_BANNER, "War General's Banner");
		t.add(ModEntities.SWORD_WRAITH, "Sword Wraith");
		t.add(ModEntities.BONE_SOLDIER, "Bone Soldier");
		t.add(ModEntities.BATTLE_SPIRIT, "Battle Spirit");
		t.add(ModEntities.GENERAL_SPIRIT, "General's Spirit");
		t.add(ModEntities.ARMY_SPIRIT, "Soldier of the Old Army");
		t.add(ModLang.techniqueKey(Technique.SWORD_INTENT.getId()), "Sword Intent");
		t.add(ModLang.techniqueKey(Technique.SWORD_INTENT.getId()) + ".description", "Let your intent ride your blade: each blow you land with a sword "
				+ "is followed by a second cut of lingering intent.");
		t.add(ModLang.techniqueKey(Technique.BLOOD_BATTLE.getId()), "Blood Battle");
		t.add(ModLang.techniqueKey(Technique.BLOOD_BATTLE.getId()) + ".description", "Let battle feed you: each blow you land heals you, and the more "
				+ "foes set on you, the less their blows harm you.");
		String death = "death.attack." + com.example.defyingtheheavens.DefyingTheHeavens.MOD_ID + ".sword_intent";
		t.add(death, "%1$s was cut down by lingering sword intent");
		t.add(death + ".player", "%1$s was cut down by %2$s's sword intent");
		t.add(ModLang.TOOLTIP_SLEEPING_SWORD, "A master's sword, asleep in stone for ten thousand years.");
		t.add(ModLang.TOOLTIP_SLEEPING_SWORD_GROWS, "It wakes as its bearer grows: %s grade now");
		t.add(ModLang.TOOLTIP_WAR_BANNER, "Held, it strengthens your side within %1$s blocks: they strike harder and are harder to harm. Raised, it calls "
				+ "%2$s soldiers of the old army to fight beside you for %3$s seconds, for a fifth of your qi; then it rests %4$s minutes.");
		t.add(ModLang.MSG_TOMB_TRIALS, "Two trials stand before the Sleeping Sword: walk the Sword Path to its summit, all the way from its foot, "
				+ "then defeat the sword's spirit before the shrine. %s");
		t.add(ModLang.MSG_TOMB_GREAT, "Its Great Inheritance still waits.");
		t.add(ModLang.MSG_TOMB_LESSER, "Its Great Inheritance is taken; a lesser legacy waits for the first to pass this time.");
		t.add(ModLang.MSG_TOMB_PATH_BEGUN, "You set foot on the Sword Path. Its intent bears down harder the higher you climb.");
		t.add(ModLang.MSG_TOMB_PATH_LEFT, "You stepped off the Sword Path. Walk it again from its foot.");
		t.add(ModLang.MSG_TOMB_PATH_WALKED, "You have walked the Sword Path. The sword's spirit will meet you before the shrine.");
		t.add(ModLang.MSG_TOMB_PATH_DRAGGED, "The path's intent drags you down onto its steps.");
		t.add(ModLang.MSG_TOMB_INTENT_CUT, "Lingering sword intent cuts you. Walk carefully here.");
		t.add(ModLang.MSG_TOMB_SWORDS_WAKE, "The buried swords wake! Blades rise from the gorge and fall like rain, for %s minute.");
		t.add(ModLang.MSG_TOMB_SWORDS_SLEEP, "The swords settle back into the earth.");
		t.add(ModLang.MSG_TOMB_DUEL_UNWALKED, "The sword's spirit does not stir for one who has not walked the Sword Path.");
		t.add(ModLang.MSG_TOMB_SPIRIT_WAKES, "The sword's spirit rises and meets you as an equal, at %s.");
		t.add(ModLang.MSG_TOMB_SPIRIT_BOWS, "The sword's spirit lowers its blade. The Sleeping Sword will answer your hand.");
		t.add(ModLang.MSG_TOMB_STONE_HOLDS, "The stone holds the sword fast. It answers only one who has passed both trials.");
		t.add(ModLang.MSG_TOMB_INHERITED, "%s has drawn the Sleeping Sword in the %s!");
		t.add(ModLang.MSG_TOMB_LEGACY, "The shrine grants you a lesser legacy. The Sleeping Sword went to %s.");
		t.add(ModLang.MSG_TOMB_SILENT, "The shrine is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_RELIC_DRAWN, "You draw the old sword from the earth; what it kept is yours.");
		t.add(ModLang.MSG_FIELD_TRIALS, "The General's hill: step into its ring of banners and hold it against %1$s waves of the old army, the "
				+ "General's Spirit last. Then his tomb beneath the hill will open to you. %2$s");
		t.add(ModLang.MSG_FIELD_GREAT, "His Great Inheritance still waits.");
		t.add(ModLang.MSG_FIELD_LESSER, "His Great Inheritance is taken; a lesser legacy waits for the first to hold the hill this time.");
		t.add(ModLang.MSG_HILL_DRUM, "The war drum sounds on the General's hill: %s has stepped into the ring!");
		t.add(ModLang.MSG_HILL_WAVE, "Wave %s of %s comes up the hill.");
		t.add(ModLang.MSG_HILL_GENERAL, "Wave %s of %s: the General's Spirit leads the last charge himself!");
		t.add(ModLang.MSG_HILL_HELD, "You have held the General's hill. His tomb beneath it will let you in.");
		t.add(ModLang.MSG_HILL_LOST, "You have lost the hill. The old army falls back to wait for another.");
		t.add(ModLang.MSG_HILL_BUSY, "%s holds the hill now. Wait for the ring to clear.");
		t.add(ModLang.MSG_DEAD_RISE, "The dead of the battlefield rise! Old soldiers claw out of the earth.");
		t.add(ModLang.MSG_DEAD_REST, "The dead lie still again.");
		t.add(ModLang.MSG_FIELD_INHERITED, "%s has taken up the War General's Banner in the %s!");
		t.add(ModLang.MSG_FIELD_LEGACY, "The General's tomb grants you a lesser legacy. His banner went to %s.");
		t.add(ModLang.MSG_FIELD_SILENT, "The tomb is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_BANNER_CALLED, "The old army answers your banner, for %s seconds.");
		t.add(ModLang.MSG_BANNER_RESTING, "The banner rests. It can call again in %s.");
		t.add(ModLang.MSG_BANNER_NO_QI, "You have too little qi to raise the banner: it takes a fifth of your qi.");
		t.add(ModLang.MSG_ART_FADES, "Your qi runs short: %s goes out.");

		// The third phase (2026-10-31): the Primeval Beast Graveyard, the Cave Abode of a Heavenly Being, the Yellow Springs Hollow; the ambushes.
		t.add(ModLang.secretRealm("primeval_beast_graveyard"), "Primeval Beast Graveyard");
		t.add(ModLang.secretRealm("cave_abode"), "Cave Abode of a Heavenly Being");
		t.add(ModLang.secretRealm("yellow_springs_hollow"), "Yellow Springs Hollow");
		t.add("biome.defying-the-heavens.beast_graveyard", "Primeval Beast Graveyard");
		t.add("biome.defying-the-heavens.cave_abode", "Cave Abode of a Heavenly Being");
		t.add("biome.defying-the-heavens.springs_hollow", "Yellow Springs Hollow");
		t.add(ModBlocks.ELEMENT_PILLAR, "Element Pillar");
		t.add(ModItems.PRIMEVAL_BLOOD_ESSENCE, "Primeval Blood Essence");
		t.add(ModItems.MARROW_WASHING_FRUIT, "Marrow-Washing Fruit");
		t.add(ModEntities.DRAGON_ECHO, "Dragon's Echo");
		t.add(ModEntities.MASTER_PUPPET, "Master's Puppet");
		t.add(ModEntities.DROWNED_SHADE, "Drowned Shade");
		t.add(ModEntities.FERRYMAN, "The Ferryman");
		t.add(com.example.defyingtheheavens.ModEffects.MASTERS_LECTURE, "The Master's Lecture");
		t.add(ModLang.MSG_GRAVE_TRIALS, "Before the primeval dragon's skull its echo waits: face it, and it meets you as an equal. Best it, and its blood "
				+ "essence gathers in the hollow of the skull. %s");
		t.add(ModLang.MSG_GRAVE_GREAT, "Its Great Inheritance still waits.");
		t.add(ModLang.MSG_GRAVE_LESSER, "Its Great Inheritance is taken; a lesser legacy waits for the first to best the echo this time.");
		t.add(ModLang.MSG_GRAVE_ROAR, "The dragon's bones roar! Every beast in the graveyard goes wild, for a minute.");
		t.add(ModLang.MSG_GRAVE_ROAR_ENDS, "The bones fall silent. The beasts calm.");
		t.add(ModLang.MSG_GRAVE_ECHO_WAKES, "The dragon's echo rises from its bones and meets you as an equal, at %s.");
		t.add(ModLang.MSG_GRAVE_ECHO_BOWS, "The dragon's echo sinks back into its bones. Its blood essence gathers in the hollow of the skull.");
		t.add(ModLang.MSG_GRAVE_INHERITED, "%s has taken the Primeval Blood Essence in the %s!");
		t.add(ModLang.MSG_GRAVE_LEGACY, "The dragon's skull grants you a lesser legacy. Its blood essence went to %s.");
		t.add(ModLang.MSG_GRAVE_SILENT, "The skull is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_ESSENCE_NOTHING, "Your blood is already as awake as the primeval essence can make it.");
		t.add(ModLang.MSG_ESSENCE_WARN, "The primeval dragon's blood would wake a dragon's in you, for good. Sneak and drink to accept.");
		t.add(ModLang.MSG_ESSENCE_AWAKENS, "The primeval blood roars through you: your bloodline wakes to %s.");
		t.add(ModLang.TOOLTIP_PRIMEVAL_ESSENCE, "The blood of the dragon every beast's blood came from. A demon's blood wakes a realm further; a half-blood's grows purer.");
		t.add(ModLang.TOOLTIP_PRIMEVAL_ESSENCE_WARN, "Drunk by a human, it wakes a dragon's blood in them, for good.");
		t.add(ModLang.MSG_MARROW_ALREADY, "Your marrow has been washed already.");
		t.add(ModLang.MSG_MARROW_HIGHEST, "Your physique is of the highest grade: there is nothing left to wash.");
		t.add(ModLang.MSG_MARROW_WASHED, "The fruit washes your marrow clean: your %s is of the %s grade now.");
		t.add(ModLang.JOURNAL_MARROW_WASHED, "Marrow Washed");
		t.add(ModLang.JOURNAL_MARROW_WASHED_TEXT, "I ate the Marrow-Washing Fruit. My %s rose to the %s grade.");
		t.add(ModLang.TOOLTIP_MARROW_FRUIT, "Eaten, it washes the marrow: your physique a grade higher, once in a life.");
		t.add(ModLang.MSG_ABODE_TRIALS, "Three trials guard the master's chamber. In the hall of the five elements, light the pillars in the order each "
				+ "element gives rise to the next, beginning where you will: out of turn, they strike back. Then walk the maze to its heart. Then best the "
				+ "master's puppet before his door. %s");
		t.add(ModLang.MSG_ABODE_GREAT, "His Great Inheritance still waits.");
		t.add(ModLang.MSG_ABODE_LESSER, "His Great Inheritance is taken; a lesser legacy waits for the first to pass this time.");
		t.add(ModLang.MSG_ABODE_PILLAR_LIT, "The %s pillar answers you.");
		t.add(ModLang.MSG_ABODE_PILLARS_WRONG, "Out of turn! The pillars' formation strikes you back, and all five go dark.");
		t.add(ModLang.MSG_ABODE_ELEMENTS_DONE, "The five pillars burn as one: the maze's heart will answer you.");
		t.add(ModLang.MSG_ABODE_MAZE_CLOSED, "The maze's heart is dark: first light the five pillars in their order.");
		t.add(ModLang.MSG_ABODE_MAZE_DONE, "You reach the maze's heart. The master's puppet will meet you before his door.");
		t.add(ModLang.MSG_ABODE_MAZE_HOLDS, "The maze's formation holds: its walls will not yield.");
		t.add(ModLang.MSG_ABODE_PUPPET_UNREADY, "The master's puppet does not stir for one who has not walked the maze to its heart.");
		t.add(ModLang.MSG_ABODE_PUPPET_WAKES, "The master's puppet wakes and meets you as an equal, at %s.");
		t.add(ModLang.MSG_ABODE_PUPPET_BOWS, "The master's puppet steps aside. His chamber's barrier will let you through.");
		t.add(ModLang.MSG_ABODE_LECTURE, "A bell sounds deep in the mountain: the master's voice fills the lecture hall, for %s minutes. Meditate there to "
				+ "gather five times as much.");
		t.add(ModLang.MSG_ABODE_LECTURE_HEARD, "The master's words stay with you: Insight.");
		t.add(ModLang.MSG_ABODE_LECTURE_ENDS, "The master's voice falls silent.");
		t.add(ModLang.MSG_ABODE_INHERITED, "%s has taken the master's Great Inheritance in the %s!");
		t.add(ModLang.MSG_ABODE_LEGACY, "The master's altar grants you a lesser legacy. His Great Inheritance went to %s.");
		t.add(ModLang.MSG_ABODE_SILENT, "The altar is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_HOLLOW_TRIALS, "The Ferryman waits at his landing to judge who would cross the Yellow Springs: the righteous he takes for nothing, "
				+ "the neutral for his toll (%1$s Yin Jade, or %2$s Mid spirit stones), the devilish must best him. Across, the Ghost King's tomb lets in "
				+ "those he has judged. %3$s");
		t.add(ModLang.MSG_HOLLOW_GREAT, "The Ghost King's Great Inheritance still waits.");
		t.add(ModLang.MSG_HOLLOW_LESSER, "The Ghost King's Great Inheritance is taken; a lesser legacy waits for the first to reach his coffin this time.");
		t.add(ModLang.MSG_HOLLOW_PULL, "The Yellow Springs drag at you!");
		t.add(ModLang.MSG_HOLLOW_NIGHT, "Lanterns rise from the Yellow Springs: the lantern night has come, for %s minutes. The Other Shore Flowers bloom, "
				+ "the drowned rise, and tonight the Ferryman carries all who ask.");
		t.add(ModLang.MSG_HOLLOW_NIGHT_ENDS, "The lanterns sink back into the springs.");
		t.add(ModLang.MSG_HOLLOW_INHERITED, "%s has taken the Ghost King's Great Inheritance in the %s!");
		t.add(ModLang.MSG_HOLLOW_LEGACY, "The Ghost King's coffin grants you a lesser legacy. His Great Inheritance went to %s.");
		t.add(ModLang.MSG_HOLLOW_SILENT, "The coffin is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_FERRY_CROSSING, "The Ferryman poles his boat out into the yellow mist...");
		t.add(ModLang.MSG_FERRY_LANDED, "The boat grounds on the far shore.");
		t.add(ModLang.MSG_FERRY_NIGHT, "On the lantern night the Ferryman asks nothing of anyone.");
		t.add(ModLang.MSG_FERRY_JUDGED, "The Ferryman has judged you already. Touch him to cross.");
		t.add(ModLang.MSG_FERRY_TOLL_SHORT, "The Ferryman's toll is %s Yin Jade or %s Mid spirit stones. You have neither.");
		t.add(ModLang.MSG_FERRY_LIGHT, "The Ferryman weighs your deeds and finds them light: he asks nothing of you.");
		t.add(ModLang.MSG_FERRY_TOLL_PAID, "The Ferryman takes his toll: %s %s.");
		t.add(ModLang.MSG_FERRY_WAKES, "The Ferryman weighs your deeds and finds them heavy. He lowers his pole to meet you as an equal, at %s.");
		t.add(ModLang.MSG_FERRY_BOWS, "The Ferryman nods: you may cross. Touch him to be ferried over.");
		t.add(ModLang.MSG_AMBUSH, "%s was lying in wait at the Seal of the %s, and comes for what you carry out!");

		// The fourth phase (2026-10-31): the Jade Lake Mirage, the Ruins of a Fallen Holy Land, the Tomb of a Fallen Immortal.
		t.add(ModLang.secretRealm("jade_lake_mirage"), "Jade Lake Mirage");
		t.add(ModLang.secretRealm("fallen_holy_land"), "Ruins of a Fallen Holy Land");
		t.add(ModLang.secretRealm("fallen_immortal_tomb"), "Tomb of a Fallen Immortal");
		t.add("biome.defying-the-heavens.mirage_lake", "Jade Lake Mirage");
		t.add("biome.defying-the-heavens.fallen_holy_land", "Ruins of a Fallen Holy Land");
		t.add("biome.defying-the-heavens.immortal_tomb", "Tomb of a Fallen Immortal");
		t.add(ModBlocks.MIRAGE_JADE, "Jade Stone");
		t.add(ModBlocks.MIRAGE_LOTUS, "Spirit Lotus");
		t.add(ModBlocks.MIRAGE_CASKET, "High-Grade Storage Formation");
		t.add(ModBlocks.JADE_MIRROR, "Jade Mirror");
		t.add(ModBlocks.FORMATION_EYE, "Formation Eye");
		t.add(ModBlocks.LAW_SEAL, "Law Seal");
		t.add(ModItems.JADE_LAKE_MIRROR, "Jade Lake Mirror");
		t.add(ModEntities.MIRROR_SHADE, "Mirror Shade");
		t.add(ModEntities.MIRROR_REFLECTION, "Reflection");
		t.add(ModEntities.HOLY_REMNANT, "Holy Land Remnant");
		t.add(ModEntities.DECAYED_GUARD, "Decayed Celestial Guard");
		t.add(ModEntities.DECAYED_IMMORTAL, "The Fallen Immortal's Spirit");
		t.add(com.example.defyingtheheavens.ModEffects.MIRROR_RAISED, "Mirror Raised");
		t.add(com.example.defyingtheheavens.ModEffects.DECAYING, "Decaying");
		t.add(ModLang.MSG_MIRAGE_DISSOLVES, "It was a mirage: it goes into mist at your touch.");
		t.add(ModLang.MSG_MIRAGE_TRIALS, "In the Mirror Pavilion the lake's great mirror waits: touch it, and your reflection steps out of it, as strong as you, "
				+ "with your own arts. Best it, and the mirror is a door to you; the altar is behind it. %s");
		t.add(ModLang.MSG_MIRAGE_GREAT, "Its Great Inheritance still waits.");
		t.add(ModLang.MSG_MIRAGE_LESSER, "Its Great Inheritance is taken; a lesser legacy waits for the first to pass the mirror this time.");
		t.add(ModLang.MSG_MIRAGE_REFLECTION, "The mirror's surface ripples, and you step out of it to meet yourself.");
		t.add(ModLang.MSG_MIRAGE_MIRROR_PASSED, "Your reflection shatters. The mirror lets you through.");
		t.add(ModLang.MSG_MIRAGE_MIRROR_OPEN, "The mirror shows the hall behind it: walk through.");
		t.add(ModLang.MSG_MIRAGE_WAKES, "The lake grows still as glass: the mirror wakes, and from the water each of you meets their own reflection!");
		t.add(ModLang.MSG_MIRAGE_WAKE_ENDS, "The lake ripples again. The reflections fade.");
		t.add(ModLang.MSG_MIRAGE_HALL_HOLDS, "The hall behind the mirror will not be broken into: go through the mirror.");
		t.add(ModLang.MSG_MIRAGE_INHERITED, "%s has taken the Jade Lake Mirror in the %s!");
		t.add(ModLang.MSG_MIRAGE_LEGACY, "The altar behind the mirror grants you a lesser legacy. Its Great Inheritance went to %s.");
		t.add(ModLang.MSG_MIRAGE_SILENT, "The altar is silent: its legacy for this opening has been taken.");
		t.add(ModLang.MSG_MIRROR_RAISED, "You raise the Jade Lake Mirror.");
		t.add(ModLang.MSG_MIRROR_RESTS, "The Jade Lake Mirror dims: it must rest.");
		t.add(ModLang.TOOLTIP_JADE_LAKE_MIRROR, "Raised, it turns the next %s blows or arts that strike you back on whoever struck them, for %s seconds. "
				+ "Then it rests %s seconds.");
		t.add(ModLang.NAME_REFLECTION, "Reflection of %s");
		t.add(ModLang.MSG_HOLY_TRIALS, "The ancestral hall stands under its formation. Four eyes on the shards about it hold the formation up, each kept by a "
				+ "guard: bring the guard down, then break the eye. When all four are broken the formation falls, and the hall is open to all. %s");
		t.add(ModLang.MSG_HOLY_GREAT, "Its Great Inheritance still waits.");
		t.add(ModLang.MSG_HOLY_LESSER, "Its Great Inheritance is taken; a lesser legacy waits for the first to reach the altar this time.");
		t.add(ModLang.MSG_HOLY_EYE_GUARDED, "Its guard still stands: the eye will not break.");
		t.add(ModLang.MSG_HOLY_EYE_BROKEN, "A formation eye shatters! (%s of %s)");
		t.add(ModLang.MSG_HOLY_FORMATION_FALLS, "The ancestral formation shatters! The way into the ancestral hall is open.");
		t.add(ModLang.MSG_HOLY_TIDE, "The void tide rises! The currents surge, and the void tears at anyone near a shard's edge.");
		t.add(ModLang.MSG_HOLY_TIDE_ENDS, "The void tide ebbs.");
		t.add(ModLang.MSG_HOLY_HALL_HOLDS, "The ancestral formation holds: break its four eyes first.");
		t.add(ModLang.MSG_HOLY_INHERITED, "%s has taken the holy land's ancestral sword in the %s!");
		t.add(ModLang.MSG_HOLY_LEGACY, "The ancestral altar grants you a lesser legacy. Its Great Inheritance went to %s.");
		t.add(ModLang.MSG_HOLY_SILENT, "The altar is silent: its legacy for this opening has been taken.");
		t.add(ModLang.ITEM_ANCESTRAL_SWORD, "Ancestral Sword of the Fallen Holy Land");
		t.add(ModLang.MSG_IMMORTAL_TOMB_TRIALS, "Round the court eight halls stand, each sealed by a Law: its seal lets through one who holds that Law. The "
				+ "sanctum beyond opens to one who holds %1$s Laws, or to one who bests the immortal's decayed spirit before its door. %2$s");
		t.add(ModLang.MSG_IMMORTAL_TOMB_GREAT, "His Great Inheritance still waits.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_LESSER, "His Great Inheritance is taken; a lesser legacy waits for the first to reach his coffin this time.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_DECAY, "The Five Decays that took him spread through the palace: your blows and your armour weaken, for a minute.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_DECAY_ENDS, "The decay settles back into the stone.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_LAWS_KNOWN, "The sanctum's seal feels the Laws you hold, and opens to you.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_HOLDS, "The immortal's palace will not be broken into: go in by its doors.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_SPIRIT_WAKES, "The fallen immortal's spirit rises, rotted with his decay, and meets you as an equal, at %s.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_SPIRIT_BOWS, "The immortal's spirit sinks back into his decay. His sanctum's door will let you through.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_INHERITED, "%s has taken the fallen immortal's Great Inheritance in the %s!");
		t.add(ModLang.MSG_IMMORTAL_TOMB_LEGACY, "The immortal's coffin grants you a lesser legacy. His Great Inheritance went to %s.");
		t.add(ModLang.MSG_IMMORTAL_TOMB_SILENT, "The coffin is silent: its legacy for this opening has been taken.");
		t.add(ModLang.ITEM_FALLEN_IMMORTAL_GLAIVE, "Glaive of the Fallen Immortal");
	}

	/**
	 * The methods overhaul's phase 2: the cultivation methods (CultivationMethod: each one's name, what it is, and how it gathers when not by
	 * meditation), switching, the Method Manuals, the gathering formations, and the Methods tab's methods and Demon Path page.
	 */
	private static void cultivationMethods(TranslationBuilder t) {
		method(t, CultivationMethod.QI_CIRCULATION, "Qi Circulation", "The heaven path's orthodox method: the heavens' qi drawn in by meditation "
				+ "and circulated through the meridians. It sustains all five elements and draws on the qi of every element your roots hold, quicker "
				+ "where they run thick and slower where they are thin (whatever scripture you know). Its volumes, one "
				+ "a realm, are in its own Method Manuals (and steles hold them, and cultivators teach them). Your talent counts in full.",
				"meditating, with its volume of your realm");
		method(t, CultivationMethod.HEAVEN_RITES, "Heaven-Petitioning Rites", "Petition the heavens at a Heaven Altar instead of meditating, as the "
				+ "Ritual to the Heavens is made: only at dawn, on a night of the full moon or in a thunderstorm, one rite an altar a day. Granted, a "
				+ "quarter of your stage; refused, their lightning. The offering it wants grows ninefold a realm, and the heavens hear the virtuous "
				+ "more often. Talent counts for nothing; its years are a sixteenth. Qi Refining to Heavenly Being: the heavens' leave teaches its first volume.",
				"petitioning the heavens at a Heaven Altar, at dawn, under a full moon or in a storm");
		method(t, CultivationMethod.TURTLE_BREATH, "Turtle Breath", "Breath slowed to a turtle's in deep seclusion: it gathers only in your Inner "
				+ "Realm, or shut away where no light of the sky reaches you, with walls and a roof within 6 blocks. Half Qi Circulation's pace, for a "
				+ "third of its years; nothing outside you saves it more (a mat, pedestals, a stone in hand), only denser qi. Your talent counts in "
				+ "full. A way of water: it wants a water root. Foundation Building to Sacred Vessel.",
				"meditating in deep seclusion");
		method(t, CultivationMethod.THUNDER_TEMPERING, "Thunder Tempering", "The Heavenly Thunder Body's own method, known from birth: meditating "
				+ "under the open sky, you call the lightning down on yourself, a strike every 30 seconds (every 10 in a thunderstorm). Each takes "
				+ "15%% of your health, and can kill; each wins what a minute of meditation would, half again in a storm. Talent counts by its square "
				+ "root; its years are a twelfth. Core Formation to True Immortal.",
				"calling the lightning down on yourself as you meditate under the open sky");
		method(t, CultivationMethod.NETHERWORLD_BREATHING, "Netherworld Breathing", "The ghost path's orthodox method: the ghostly qi breathed in "
				+ "by meditation. Its volumes, one a realm, are in its own Method Manuals (and steles hold them, and ghosts teach them; death "
				+ "teaches every soul the first). Your talent counts in full.",
				"meditating, with its volume of your ghost path's realm");
		method(t, CultivationMethod.CORPSE_YIN, "Corpse Yin Refining", "Draw the yin out of the bodies of the dead instead of meditating: an "
				+ "empty hand to a body, once a body. The mightier the dead against your ghost path, the more, up to half a stage: a fresh body the "
				+ "most, bones the least, a mortal's next to nothing. It darkens your path and fills the living with yin, and the dead's own sect "
				+ "turns on whoever drains their dead. Talent counts by its square root; its years are a twelfth. Qi Refining to Heavenly Being.",
				"drawing the yin out of the bodies of the dead, an empty hand to them");
		method(t, CultivationMethod.BLOODLINE_PURIFICATION, "Bloodline Purification", "The Demon Path's orthodox method: meditation refining your "
				+ "blood toward its ancestors'. Its volumes are your blood itself, in every realm it has reached or awakened to. Your talent counts in "
				+ "full, and it cleanses any taint in your blood as it gathers.",
				"meditating");
		method(t, CultivationMethod.KIN_BLOOD, "Kin Blood Hoarding", "Drink your own race's blood instead of meditating, even blood you already "
				+ "hold: a phial is a fifth of your Demon Path's stage, twice as much for each realm the blood stands above your path and half for "
				+ "each below, at most three quarters. Talent counts by its square root; its years are a twelfth. Qi Refining to Sacred Vessel.",
				"drinking phials of your own race's blood");
		method(t, CultivationMethod.CORE_DEVOURING, "Core Devouring", "Eat the demon cores of slain beasts instead of meditating: a core is a "
				+ "share of your Demon Path's stage, twice as much for each realm it stands above your path and half for each below. A core of "
				+ "another element than your race's taints your blood, every gain slower until Bloodline Purification's meditation cleanses it. "
				+ "Talent counts by its square root; its years are a twelfth. Foundation Building to Entering Nirvana.",
				"eating demon cores");
		method(t, CultivationMethod.TERRITORIAL_DOMINION, "Territorial Dominion", "Mark a territory with a phial of your own race's blood (the "
				+ "Methods tab's Demon Path page) and meditate within it: half again Bloodline Purification's pace for a third of its years, and "
				+ "nothing outside it. While you meditate there a challenger comes every few minutes, a wild beast of your realm: die in your "
				+ "territory, or leave it while a challenger lives, and it is lost. Talent counts by its square root. Qi Refining to Core Formation.",
				"meditating within a territory marked with your blood");
		method(t, CultivationMethod.FOUR_AXES, "The Four Axes", "Four Axis's method, everyone's: your four axes of virtue fill its stages, each in "
				+ "its own way, and meditation gathers nothing there. The method you have chosen waits for the realm beyond.",
				"filling your four axes of virtue");
		// Gathering and switching
		t.add(ModLang.MSG_METHOD_NO_VOLUME, "You hold no volume of %s for %s: practised, it gathers nothing in this realm. Find more of it, or practise another method.");
		t.add(ModLang.MSG_METHOD_NOT_BY_MEDITATION, "You practise %s: meditation gathers nothing on its path. It gathers by %s.");
		t.add(ModLang.MSG_TURTLE_NOT_SECLUDED, "Turtle Breath gathers only in deep seclusion: shut away from the sky, walls and a roof within 6 blocks, or in your Inner Realm.");
		t.add(ModLang.MSG_TERRITORY_OUTSIDE, "Territorial Dominion gathers only within your territory: go back to it, or mark one on the Methods tab.");
		t.add(ModLang.MSG_METHOD_UNKNOWN, "You don't know %s.");
		t.add(ModLang.MSG_METHOD_SWITCH_COST, "You re-lay your foundation for %s: the path falls to %s, its cultivation there lost. Your realm is kept.");
		t.add(ModLang.MSG_CULTIVATION_METHOD_PRACTISED, "You now cultivate by %s.");
		t.add(ModLang.MSG_METHOD_KNOWN, "This manual teaches you nothing new of %s.");
		t.add(ModLang.MSG_CULTIVATION_METHOD_LEARNED, "You learn %s, its volumes to %s. Practise it from the Methods tab.");
		t.add(ModLang.MSG_METHOD_LEARNED_BLOOD, "You learn %s: your blood is its volume. Practise it from the Methods tab's Demon Path page.");
		t.add(ModLang.MSG_METHOD_NOT_TAUGHT, "%s is not learned from a manual.");
		t.add(ModLang.MSG_METHOD_NEEDS_CORE, "%s is a Demon Path method: without a demon core it finds nothing in you to take hold of.");
		t.add(ModLang.MSG_METHOD_GAIN, "%s: +%s%% of your stage");
		t.add(ModLang.JOURNAL_CULTIVATION_METHOD, "A method of cultivation");
		t.add(ModLang.JOURNAL_CULTIVATION_METHOD_TEXT, "I learned %s. %s");
		// The unorthodox methods' own ways
		t.add(ModLang.MSG_CORPSE_YIN, "You draw the yin out of the body of %s.");
		t.add(ModLang.MSG_CORPSE_YIN_DRAWN, "The body of %s holds no more yin.");
		t.add(ModLang.MSG_THUNDER_CALLED, "You call the heavens' lightning down on yourself...");
		t.add(ModLang.MSG_TERRITORY_NEEDS_BLOOD, "A territory is marked in your own race's blood: you carry no phial of %s blood.");
		t.add(ModLang.MSG_TERRITORY_MARKED, "You pour out your blood and mark your territory, %s blocks round. Meditate within it: challengers will come.");
		t.add(ModLang.MSG_TERRITORY_CHALLENGED, "A challenger comes for your territory: %s!");
		t.add(ModLang.MSG_TERRITORY_HELD, "Your territory is held: no challenger is left.");
		t.add(ModLang.MSG_TERRITORY_LOST, "Your territory is lost. Mark another with your blood.");
		t.add(ModLang.MSG_CORE_NOT_DEVOURED, "Only one whose Demon Path practises Core Devouring can eat a demon core.");
		t.add(ModLang.MSG_CORE_TAINT, "Its %s qi is foreign to your blood: your blood is tainted (%s%% of every gain lost). Bloodline Purification cleanses it.");
		t.add(ModLang.MSG_RITE_HOUR, "The heavens hear rites only at dawn, on a night of the full moon, or in a thunderstorm.");
		t.add(ModLang.MSG_RITE_ALTAR_TODAY, "This altar has had its rite today: come back tomorrow, or seek another altar.");
		t.add(ModLang.MSG_RITE_FULL, "Your stage is full: break through before you petition again.");
		t.add(ModLang.MSG_RITES_TAUGHT, "Granting their leave, the heavens teach you their rites: you learn the first volume of %s.");
		t.add(ModLang.MSG_RITE_REBUKED, "The heavens refuse your rite, and rebuke you!");
		t.add(ModLang.RITE_TITLE_SUCCESS, "The Heavens Hear You");
		t.add(ModLang.RITE_TITLE_FAIL, "The Heavens Refuse");
		// The gathering formations (GatheringFormations)
		for (GatheringFormations.Kind kind : GatheringFormations.Kind.values()) {
			for (GatheringFormations.Tier tier : GatheringFormations.Tier.values()) {
				String grade = switch (tier) {
					case LOW -> "Low";
					case MID -> "Mid";
					case HIGH -> "High";
				};
				t.add(ModBlocks.gatheringFormation(kind, tier), grade + (kind == GatheringFormations.Kind.QI ? " Qi" : " Yin") + "-Gathering Formation");
			}
		}
		t.add(ModLang.MSG_GATHERING_STATUS, "%1$s: %2$s%% within %3$s blocks. Fuel left: %4$s.");
		t.add(ModLang.GATHERING_OUT, "none (feed it spirit stones)");
		t.add(ModLang.GATHERING_HOURS, "%s h %s min");
		t.add(ModLang.GATHERING_MINUTES, "%s min");
		t.add(ModLang.TOOLTIP_QI_GATHERING, "Lit, it thickens the heavens' qi to %s%% within %s blocks: Qi Circulation gathers that much faster there");
		t.add(ModLang.TOOLTIP_YIN_GATHERING, "Lit, it thickens the ghostly qi to %s%% within %s blocks: Netherworld Breathing gathers that much faster there");
		t.add(ModLang.TOOLTIP_GATHERING_FUEL, "Burns spirit stones: a %s keeps it lit %s min (sneak to feed it the whole stack)");
		// The Method Manuals (MethodManualItem)
		t.add(ModItems.METHOD_MANUAL, "Method Manual");
		t.add(ModLang.ITEM_METHOD_MANUAL_OF, "Method Manual: %s");
		t.add(ModLang.TOOLTIP_MANUAL_BLOOD, "A Demon Path method: your blood is its volume, in every realm it has reached");
		t.add(ModLang.TOOLTIP_MANUAL_VOLUMES, "Its volumes: %s to %s");
		t.add(ModLang.TOOLTIP_MANUAL_VOLUME, "Its one volume: %s");
		t.add(ModLang.TOOLTIP_MANUAL_READ, "Use it to read it and learn its method");
		// The Methods tab's methods, and its Demon Path page
		t.add(ModLang.METHODS_SECTION, "Cultivation Methods");
		t.add(ModLang.METHODS_PRACTISING, "Practising");
		t.add(ModLang.BTN_PRACTISE_METHOD, "Practise");
		t.add(ModLang.BTN_CONFIRM_SWITCH, "Confirm");
		t.add(ModLang.METHODS_SWITCH_WARNING, "Switching re-lays this path's foundation: it falls to its realm's Early, its cultivation there lost (never the realm). Click Confirm to switch.");
		t.add(ModLang.METHODS_SWITCH_FREE, "At Four Axis, or before the path begins, switching costs nothing. Click Confirm to switch.");
		t.add(ModLang.METHODS_METHOD_REACH, "Your volumes reach %1$s (it has %2$s to %3$s)");
		t.add(ModLang.METHODS_METHOD_ONE, "Its one volume: %s");
		t.add(ModLang.METHODS_METHOD_BLOOD, "Your blood is its volume (it has %s to %s)");
		t.add(ModLang.METHODS_METHOD_BLOOD_ONE, "Your blood is its volume (it has %s alone)");
		t.add(ModLang.METHODS_METHOD_REALMS, "It has %s to %s");
		t.add(ModLang.METHODS_DEMON_TAINT, "Blood tainted: %s%% of every gain lost (Bloodline Purification cleanses it)");
		t.add(ModLang.METHODS_TERRITORY, "Territory: %s blocks round %s");
		t.add(ModLang.METHODS_TERRITORY_NONE, "No territory marked: mark one where you stand, with a phial of your own race's blood.");
		t.add(ModLang.BTN_MARK_TERRITORY, "Mark Territory");
		t.add(ModLang.METHODS_DEMON_EMPTY, "No demon core yet.");
		t.add(ModLang.METHODS_DEMON_HINT, "A demon core forms when a beast's blood takes hold in you: drink the blood of a demon race. Its methods will appear here.");
	}

	/**
	 * The methods overhaul's phase 3: the shrine system's three methods (Incense and Faith, Ancestral Incense, Beast Deity Worship), Five
	 * Elements Cycling, Spirit Beast Bond, Court of the Dead, Soul River Feast and Haunting; the shrine, incense, and their messages.
	 */
	private static void cultivationMethodsPhaseThree(TranslationBuilder t) {
		method(t, CultivationMethod.FIVE_ELEMENTS, "Five Elements Cycling", "Take the five elements into yourself, one offering at a time, in "
				+ "the order each gives rise to the next: wood, fire, earth, metal, water, and round to wood again. Sneak and use an offering "
				+ "into the air to take it in: saplings, logs, sticks or herbs for wood; blaze powder, coal or magma cream for fire; clay, bricks "
				+ "or dirt for earth; ingots or nuggets for metal; a water bucket, prismarine or snowballs for water; or a demon core of the "
				+ "element. When the fifth closes the cycle, each offering is a tenth of your stage at your own realm, twice as much for each "
				+ "realm it stands above yours (at most two), half for each below: mortal things stand at Qi Refining, herbs higher with their "
				+ "age, cores at their own realm. Then the elements circulate in you for two minutes. An element out of order is a qi "
				+ "deviation that loses the cycle and a twentieth of your stage. Meditation gathers nothing. Talent counts by its square root; "
				+ "its years are a twelfth. It wants roots of all five elements. Qi Refining to Entering Nirvana.",
				"taking the five elements in as offerings, in the order each gives rise to the next");
		method(t, CultivationMethod.INCENSE_FAITH, "Incense and Faith", "Set down shrines to yourself (a jade statue) in villages, sects and "
				+ "cities, and the people about them pray there: their faith flows to you instead of meditation. Villagers' prayers are worth "
				+ "little, cultivators' far more; others may burn incense to you. Once a day your worshippers ask something of you: bring it, or "
				+ "their devotion thins. A shrine desecrated by another's hand wounds you. Talent counts for nothing; its years are a sixteenth. "
				+ "Foundation Building to True Immortal.",
				"the faith of those who pray at your shrines");
		method(t, CultivationMethod.SPIRIT_BEAST_BOND, "Spirit Beast Bond", "Subdue a wild demon beast (bring it down to a quarter of its health, "
				+ "one of no higher rank than yours) and bind it with an empty hand. It follows you and fights your foes, and you grow as it "
				+ "grows: each demon core you feed it, and each foe it slays, is a share of your stage, and cores raise its rank toward yours. If "
				+ "it dies, the realm's progress it carried goes with it. Talent counts by its square root; its years are a twelfth. Core "
				+ "Formation to True Immortal.",
				"feeding your bound beast demon cores and fighting beside it");
		method(t, CultivationMethod.ANCESTRAL_INCENSE, "Ancestral Incense", "The shrine as the dead's ancestral tablet: set one down where the "
				+ "living gather, and the incense they burn and the prayers they say feed your ghost path. Its people ask things of you as a "
				+ "statue's do, and a tablet broken by another's hand wounds you. Talent counts for nothing; its years are a sixteenth. Qi "
				+ "Refining to True Immortal.",
				"the prayers and incense offered at your ancestral tablets");
		method(t, CultivationMethod.HAUNTING, "Haunting", "One of the dead haunting the living: practising it, you may go down the Soul River as a "
				+ "Ghost King may, and come out among the living where you died. By night the villagers about you take fright, and their fear "
				+ "feeds you; by day the light drives you back to the Ghost Gate. A village haunted too often sends for an exorcist, whose rite "
				+ "burns you, and in the end its people flee. Talent counts for nothing; its years are a sixteenth. Qi Refining to Nascent Soul.",
				"frightening the living's villages by night");
		method(t, CultivationMethod.SOUL_RIVER_FEAST, "Soul River Feast", "On the Soul River, the souls it carries drift past you; press "
				+ "Circulate to seize the nearest and feed on it. The river carries the common dead, mostly far below you; one above you fights "
				+ "back, tearing at you, breaks free half the time, and in the struggle the river may take a memory: a quarter of your ghost "
				+ "path's stage. Talent counts for nothing; its years are a sixteenth. Foundation Building to Sacred Vessel.",
				"seizing the souls that drift past you on the Soul River");
		method(t, CultivationMethod.COURT_OF_THE_DEAD, "Court of the Dead", "A Ghost King's way: stand at the throne of a ghost palace whose king "
				+ "is slain, and the palace is yours, its retainers your subjects. Holding court within it, each brings you tribute every "
				+ "minute, the stronger the more. Born again, or no longer a king, you give the throne up. Talent counts by its square root; its "
				+ "years are a twelfth. Core Formation to True Immortal.",
				"your subjects' tribute, holding court in your palace");
		method(t, CultivationMethod.BEAST_DEITY, "Beast Deity Worship", "Mortals worship you as their mountain god: set down your idol (a "
				+ "shrine) where they live, and their prayers feed your Demon Path, cultivators' counting for nothing. Its people ask things of "
				+ "you, and an idol broken by another's hand wounds you. Your blood is its volume. Talent counts for nothing; its years are a "
				+ "sixteenth. Core Formation to True Immortal.",
				"mortals' worship of you as their mountain god");
		t.add(ModLang.MSG_CYCLE_LINK, "%1$s taken in (%2$s of %3$s): %4$s comes next");
		t.add(ModLang.MSG_CYCLE_COMPLETE, "The five elements close their cycle: +%1$s%% of your stage. They circulate in you for %2$s seconds.");
		t.add(ModLang.MSG_CYCLE_DEVIATION, "%1$s can't follow %2$s: your qi deviates, the cycle is lost, and a twentieth of your stage with it.");
		t.add(ModLang.MSG_CYCLE_SAME, "%1$s is taken in already: %2$s comes next");
		t.add(ModLang.MSG_CYCLE_CIRCULATING, "The elements still circulate in you: %s seconds more");
		t.add(ModLang.MSG_CYCLE_SETTLED, "The elements have settled: a new cycle may begin");
		t.add(ModLang.MSG_CYCLE_STALLED, "Your stage is full: the elements have nowhere to go until you break through");
		t.add(ModLang.TOOLTIP_CYCLE_OFFERING, "Five Elements offering: %1$s, at %2$s");
		// The shrines (Shrines)
		t.add(ModBlocks.SHRINE, "Shrine");
		t.add(ModItems.INCENSE, "Incense");
		t.add(ModLang.MSG_SHRINE_REQUEST, "Your worshippers pray for %s %s, at your shrine at %s.");
		t.add(ModLang.MSG_SHRINE_ANSWERED, "Their prayer answered, your worshippers' devotion rises to x%s.");
		t.add(ModLang.MSG_SHRINE_OWN_INCENSE, "Incense burned to yourself is worth nothing to you.");
		t.add(ModLang.MSG_SHRINE_INCENSE, "You burn incense at %s's shrine.");
		t.add(ModLang.MSG_SHRINE_STATUS, "Your shrine (%s): %s faith laid up, devotion x%s; %s");
		t.add(ModLang.MSG_SHRINE_OF, "A shrine to %s (%s).");
		t.add(ModLang.SHRINE_NO_REQUEST, "they ask nothing of you now.");
		t.add(ModLang.SHRINE_ASKS, "they pray for %s %s.");
		t.add(ModLang.MSG_SHRINE_DESECRATED, "Your shrine at %s has been desecrated: the blow wounds you.%s");
		t.add(ModLang.MSG_SHRINE_DESECRATED_BY, "Your shrine at %s has been desecrated by %s: the blow wounds you.");
		// Spirit Beast Bond (SpiritBonds)
		t.add(ModLang.MSG_BOND_TOO_GREAT, "%s is too great a beast to be bound.");
		t.add(ModLang.MSG_BOND_TOO_STRONG, "%s stands above you: you can't bind it.");
		t.add(ModLang.MSG_BOND_NOT_SUBDUED, "%s is not subdued: bring it down to a quarter of its health first.");
		t.add(ModLang.MSG_BOND_ALREADY, "You are bound to %s already.");
		t.add(ModLang.MSG_BOND_BOUND, "You bind %s to you: it will follow you and fight your foes.");
		t.add(ModLang.MSG_BOND_FED, "%s eats the core and grows, but you practise no Spirit Beast Bond to grow with it.");
		t.add(ModLang.MSG_BOND_DIED, "Your bound beast, %s, has died.");
		t.add(ModLang.MSG_BOND_DIED_LOST, "Your bound beast, %s, has died, and the realm's progress it carried goes with it: you fall back to %s.");
		t.add(ModLang.MSG_MOUNT_TOO_SMALL, "%s is too small to carry you yet: it must grow larger first.");
		t.add(ModLang.MSG_MOUNT_CANT, "%s can't carry you now.");
		t.add(ModLang.MSG_SADDLE_RESTING, "%s isn't ready to strike again (%s s).");
		t.add(ModLang.MSG_SADDLE_NOTHING, "%s has nothing to strike where you look.");
		// Court of the Dead (CourtOfTheDead)
		t.add(ModLang.MSG_COURT_CLAIMED, "You take the empty throne: the palace is yours, and its %s retainers your subjects.");
		t.add(ModLang.MSG_COURT_LOST, "No longer a Ghost King, you give your palace's throne up.");
		t.add(ModLang.MSG_COURT_EMPTY, "Your palace has no subjects left to bring you tribute.");
		// Soul River Feast (SoulRiverFeast)
		t.add(ModLang.MSG_FEAST_NONE, "No soul drifts within reach.");
		t.add(ModLang.MSG_FEAST_ESCAPED, "The soul fights back and breaks free.");
		t.add(ModLang.MSG_FEAST_MEMORY, "In the struggle the river takes a memory: %s%% of your ghost path's stage is gone, to gather again.");
		// Haunting (Haunting)
		t.add(ModLang.MSG_HAUNT_ARRIVE, "The river lets you out among the living, where you died. Haunt their villages by night: by day the light will drive you back.");
		t.add(ModLang.MSG_HAUNT_DAWN, "Dawn breaks: the light drives you back down to the Ghost Gate.");
		t.add(ModLang.MSG_HAUNT_FLED, "A villager flees the haunted village for good.");
		t.add(ModLang.MSG_HAUNT_EXORCIST, "The village has sent for an exorcist.");
		t.add(ModLang.MSG_HAUNT_RITE, "An exorcist's rite burns you!");
	}

	/**
	 * The methods overhaul's phase 4: the ways of one realm (and of a few): Heart Demon Tempering, Dao Field Attunement, Rift Walking, Vessel
	 * Nurturing, Nirvana Rebirth, Immortal Essence Refining; Yellow Springs Immersion, Judgement Hall Service, Rift Haunting, Soul Furnace
	 * Refining, Ten Thousand Ghosts Union; Ancestral Communion, Bloodline Nirvana, Primordial Return; and their messages.
	 */
	private static void cultivationMethodsPhaseFour(TranslationBuilder t) {
		method(t, CultivationMethod.HEART_DEMON_TEMPERING, "Heart Demon Tempering", "Your heart demon called up again and again: meditate until "
				+ "you turn inward to your Inner Realm, and there it comes for you every twenty to thirty seconds, with no other qi surge. Each one "
				+ "you slay is a tenth of your stage; each defeat throws you back to your body, shaken and drained of qi as ever, and costs you a "
				+ "tenth of your stage besides. Meditation itself gathers nothing. Talent counts for nothing; its years are a sixteenth. Nascent "
				+ "Soul alone.",
				"besting the heart demon that comes for you again and again in your Inner Realm (meditate on the ground to turn inward)");
		method(t, CultivationMethod.DAO_FIELD_ATTUNEMENT, "Dao Field Attunement", "Meditation attuned to the law of a Great Void Dao field, "
				+ "one after another: the wood field for Early, the fire field for Mid, the earth field for Late, the metal or the water "
				+ "field for Grand Perfection. In your stage's field it gathers twice as fast; anywhere else, nothing. It wants roots of all five "
				+ "elements. Talent counts by its square root; its years are a quarter. Dao Integration alone.",
				"meditating in the Great Void's Dao field of your stage");
		method(t, CultivationMethod.RIFT_WALKING, "Rift Walking", "Walk through space's tears instead of meditating: each Void Breach you climb "
				+ "through into the Great Void is a tenth of your stage, and each bolt of a Spatial Gap storm you live through a twentieth. The way "
				+ "down costs nothing, and counts for nothing. Talent counts by its square root; its years are a twelfth. Void Shattering alone.",
				"climbing Void Breaches and bearing the Spatial Gap's storms");
		method(t, CultivationMethod.VESSEL_NURTURING, "Vessel Nurturing", "Pour your qi into a Sacred Vessel and draw it back refined: use a vessel "
				+ "sneaking, and half your qi pool flows into it and returns as a tenth of your stage. The vessel rests half a minute after; and "
				+ "one time in twenty the relic cracks under it and is gone. Talent counts by its square root; its years are a twelfth. A way of "
				+ "metal: it wants a metal root. Sacred Vessel alone.",
				"pouring your qi into a Sacred Vessel, sneaking, and drawing it back refined");
		method(t, CultivationMethod.NIRVANA_REBIRTH, "Nirvana Rebirth", "Death on the Shore of Nirvana as your cultivation: struck down there, "
				+ "three times in four you rise again from your own ashes, whole, with half a stage won; the fourth time the death is real. Falling "
				+ "into the void beyond the shore, or a tribulation's lightning, is no death it rises from. Talent counts for nothing; its years "
				+ "are a sixteenth. A way of fire: it wants a fire root. Entering Nirvana alone.",
				"dying on the Shore of Nirvana and rising again from your ashes");
		method(t, CultivationMethod.IMMORTAL_ESSENCE_REFINING, "Immortal Essence Refining", "Meditation that burns immortal essence: in the "
				+ "Immortal Realm, each second of it burns a sixtieth of your essence pool, and gathers twice as fast while the essence lasts; with "
				+ "none left, nothing, until the pool fills again. Outside the Immortal Realm, nothing. Your talent counts in full; its years are "
				+ "half. True Immortal alone.",
				"meditating in the Immortal Realm, burning immortal essence");
		method(t, CultivationMethod.YELLOW_SPRINGS_IMMERSION, "Yellow Springs Immersion", "Soak in the waters of the Yellow Springs, the "
				+ "Netherworld's golden riverlands, instead of meditating: each second in them is a share of your ghost path's stage, a little less "
				+ "in each realm past Nascent Soul. Their waters are Meng Po's own: each minute you soak, one time in ten, a memory is lost, a "
				+ "quarter of your ghost path's stage. Talent counts by its square root; its years are a quarter. Nascent Soul to Heavenly Being.",
				"soaking in the waters of the Yellow Springs");
		method(t, CultivationMethod.JUDGEMENT_HALL_SERVICE, "Judgement Hall Service", "Run the Judgement Hall's errand: lead the wandering dead "
				+ "to the Wheel of Reincarnation. Right-click a wandering ghost while sneaking and it follows you (two at once, at most; again, and "
				+ "you let it go); bring it within eight blocks of the Wheel at the Ghost Gate and it passes on, a share of your ghost path's stage. "
				+ "Leave it far behind, and it wanders off. Talent counts by its square root; its years are a twelfth. Heavenly Being to Dao "
				+ "Integration.",
				"leading wandering ghosts to the Wheel of Reincarnation");
		method(t, CultivationMethod.RIFT_HAUNTING, "Rift Haunting", "Haunt the rifts in space: near a spatial rift, the Yellow Springs' rift or a "
				+ "Spatial Tear, the souls lost between the worlds slip out to you, one every twenty seconds; press Circulate to seize the nearest "
				+ "and feed on it, as on the Soul River. One above you fights back, and may break free. Talent counts for nothing; its years are a "
				+ "sixteenth. Void Shattering alone.",
				"seizing the souls that slip out of space's rifts");
		method(t, CultivationMethod.SOUL_FURNACE, "Soul Furnace Refining", "Meditation in your own ghost fire, in place of the yin drawn in: each "
				+ "second burns hotter, its gain growing and its harm with it, from a hundredth of your health a second to a fifth at most. The "
				+ "burning never breaks the meditation: stand up to end it, and sit down to a cold furnace. Run out of health and the furnace "
				+ "breaks: the stage's cultivation burns away, and the dead scatter, the living die. Talent counts by its square root; its years "
				+ "are a twelfth. Entering Nirvana alone.",
				"meditating in your own ghost fire for as long as you can bear it");
		method(t, CultivationMethod.TEN_THOUSAND_GHOSTS, "Ten Thousand Ghosts Union", "A devilish way: take in the ghosts you slay by your own "
				+ "hand. A Hungry Ghost is a little of your ghost path's stage; one of the dead's cultivators more, the more the mightier, up to "
				+ "half a stage. Each one taken in darkens your path. Talent counts by its square root; its years are a twelfth. True Immortal "
				+ "alone.",
				"slaying ghosts and taking them into yourself");
		method(t, CultivationMethod.ANCESTRAL_COMMUNION, "Ancestral Communion", "Meditation among the ancestors' bones: in the Primeval Beast "
				+ "Graveyard, where the primeval dragon's bones lie (four bone blocks within eight of you), it gathers three times as fast as "
				+ "Bloodline Purification, and anywhere else nothing. The graveyard stands open only twenty minutes in six years. Your blood is its "
				+ "volume. Talent counts by its square root; its years are a quarter. Nascent Soul to Heavenly Being.",
				"meditating among the primeval dragon's bones, in the Primeval Beast Graveyard");
		method(t, CultivationMethod.BLOODLINE_NIRVANA, "Bloodline Nirvana", "Drink your own race's blood of Entering Nirvana or above, even blood "
				+ "you already hold, to burn your blood down and be remade: seven times in ten it is reborn, any taint burnt out of it and half "
				+ "a stage won; else it burns and doesn't rise, the stage's cultivation lost and much of your health with it. Your blood is its "
				+ "volume. Talent counts for nothing; its years are a sixteenth. Entering Nirvana alone.",
				"drinking your own race's blood of Entering Nirvana or above");
		method(t, CultivationMethod.PRIMORDIAL_RETURN, "Primordial Return", "Meditation beside the primordial beasts, your blood's first "
				+ "ancestors: within 48 blocks of a living one it gathers twice as fast as Bloodline Purification, and anywhere else nothing. Your "
				+ "blood is its volume. Talent counts by its square root; its years are a quarter. True Immortal alone.",
				"meditating near a living primordial beast");
		// Where the places' ways gather (MethodGrounds)
		t.add(ModLang.MSG_DAO_FIELD_OUTSIDE, "Dao Field Attunement gathers only in the Great Void's %s, your stage's.");
		t.add(ModLang.DAO_FIELD_OF, "%s Dao field");
		t.add(ModLang.DAO_FIELDS_OF, "%s or %s Dao field");
		t.add(ModLang.MSG_COMMUNION_OUTSIDE, "Ancestral Communion gathers only among the primeval dragon's bones, in the Primeval Beast Graveyard.");
		t.add(ModLang.MSG_PRIMORDIAL_FAR, "Primordial Return gathers only within %s blocks of a living primordial beast.");
		t.add(ModLang.MSG_ESSENCE_REFINING_OUTSIDE, "Immortal Essence Refining gathers only in the Immortal Realm.");
		t.add(ModLang.MSG_ESSENCE_REFINING_EMPTY, "You have no immortal essence left to burn: Immortal Essence Refining gathers nothing until your pool fills.");
		// The ways' own messages
		t.add(ModLang.MSG_TEMPERING_LOST, "Your heart demon's victory costs you a share of your stage.");
		t.add(ModLang.MSG_VESSEL_LOW_QI, "The vessel wants %s%% of your qi pool: you haven't that much.");
		t.add(ModLang.MSG_VESSEL_CRACKED, "%s cracks under the qi and crumbles away!");
		t.add(ModLang.MSG_NIRVANA_RISEN, "You rise again from your own ashes on the Shore of Nirvana!");
		t.add(ModLang.MSG_NIRVANA_FAILED, "The flames of Nirvana take you, and you do not rise.");
		t.add(ModLang.MSG_SPRINGS_SOAKING, "Soaking in the Yellow Springs: %s s");
		t.add(ModLang.MSG_SPRINGS_MEMORY, "Meng Po's waters take a memory: %s%% of your ghost path's stage is gone, to gather again.");
		t.add(ModLang.MSG_ESCORT_TAKEN, "%s follows you to the Wheel.");
		t.add(ModLang.MSG_ESCORT_LET_GO, "You let %s go.");
		t.add(ModLang.MSG_ESCORT_LED_ALREADY, "%s is led to the Wheel already.");
		t.add(ModLang.MSG_ESCORT_NOT_WANDERING, "%s is no wandering soul: it won't go with you.");
		t.add(ModLang.MSG_ESCORT_FULL, "You lead %s souls already.");
		t.add(ModLang.MSG_ESCORT_PASSED, "%s passes on into the Wheel of Reincarnation.");
		t.add(ModLang.MSG_ESCORT_LOST, "Left behind, %s wanders off.");
		t.add(ModLang.MSG_RIFT_SOUL_NONE, "No lost soul within reach.");
		t.add(ModLang.MSG_FURNACE_BURNING, "The ghost fire burns: %s s, %s%% of your health a second");
		t.add(ModLang.MSG_FURNACE_BREAKS, "Your soul furnace breaks: the stage's cultivation burns away!");
		t.add(ModLang.MSG_BLOOD_NIRVANA_RISEN, "Your blood burns down and is reborn, its taint burnt out of it!");
		t.add(ModLang.MSG_BLOOD_NIRVANA_BURNT, "Your blood burns, and doesn't rise again: the stage's cultivation is lost.");
	}

	/** A cultivation method's name, what it is, and how it gathers (CultivationMethod; MSG_METHOD_NOT_BY_MEDITATION). */
	/** The methods of the user's second brainstorm (2026-11-01): Spirit Herb Refining, Clone Seclusion, Borrowed Life; and their messages. */
	private static void cultivationMethodsSecondRound(TranslationBuilder t) {
		method(t, CultivationMethod.SPIRIT_HERB_REFINING, "Spirit Herb Refining", "Eat spirit herbs for their essence: practising it, "
				+ "right-click any herb and hold it to eat it, and its essence is refined into your stage. A herb of your own realm is a tenth of "
				+ "your stage, twice as much for each realm it stands above yours (at most two), half for each below. A herb's realm is its "
				+ "age's: Foundation Building under a hundred years, Core Formation from a hundred, Nascent Soul from five hundred, Heavenly "
				+ "Being from a thousand, Dao Integration from five thousand; the rarer kinds a realm higher. After each, your herbs rest "
				+ "thirty seconds while the essence settles. Meditation gathers nothing. Talent counts by its square root; its years are a "
				+ "twelfth. A way of wood: it wants a wood root. Qi Refining to Dao Integration.",
				"eating spirit herbs for their essence");
		method(t, CultivationMethod.CLONE_SECLUSION, "Clone Seclusion", "Leave your clone in seclusion: while it stands where you left it "
				+ "and you are in the world, it sits in meditation and gathers for you, at half your realm's own pace with no aids, holding at "
				+ "most a whole stage. Draw it back in, and what it gathered is yours. Every five minutes a wild beast of your realm comes for "
				+ "it: go into it to fight, or hurry back; if it is slain, all it gathered is lost with it. You need the Clone technique. Your "
				+ "own meditation gathers nothing. Talent counts by its square root; its years are a quarter. Nascent Soul to Entering Nirvana.",
				"your clone's seclusion, drawn back into you");
		method(t, CultivationMethod.BORROWED_LIFE, "Borrowed Life", "Feed on the living from inside them: practising it, while your soul is "
				+ "in a living cultivator's body (possessed with Soul Projection), every five seconds you draw off a little of its life, more "
				+ "from a host above your ghost path, less from one below, and the host loses as much of its own stage. What you draw settles in "
				+ "you when you leave the body. The host's soul fights back: you hold it a minute, less if it stands above you, longer if below; "
				+ "then it throws you out, reeling, and a cultivator remembers you. Meditation gathers nothing. Talent counts by its square "
				+ "root; its years are a twelfth. Nascent Soul to Void Shattering.",
				"drawing off the life of the living bodies you possess");
		t.add(ModLang.MSG_HERB_STALLED, "Your stage is full: the herb's essence has nowhere to go until you break through");
		t.add(ModLang.TOOLTIP_HERB_ESSENCE, "Spirit Herb Refining: a herb of %s");
		t.add(ModLang.MSG_CLONE_SECLUSION_BANKED, "Your clone in seclusion has gathered %s%% of your stage");
		t.add(ModLang.MSG_CLONE_SECLUSION_FULL, "Your clone in seclusion holds a whole stage: draw it back in to take it.");
		t.add(ModLang.MSG_CLONE_SECLUSION_CHALLENGED, "%s comes for your clone in seclusion!");
		t.add(ModLang.MSG_CLONE_SECLUSION_LOST, "What your clone had gathered in seclusion (%s%% of your stage) is lost with it.");
		t.add(ModLang.MSG_BORROWED_DRAW, "You draw on %1$s's life: %2$s%% of your stage held (its soul stirs: %3$s%%)");
		t.add(ModLang.MSG_BORROWED_THROWN_OUT, "%s's soul throws you out! You reel from it, and it will remember you.");
		bodyPath(t);
	}

	/** The Body Path (BodyPath, 2026-11-01): its method, its buttons and lines, its messages. */
	private static void bodyPath(TranslationBuilder t) {
		method(t, CultivationMethod.BODY_TEMPERING, "Body Tempering", "The Body Path's own way: with the Body Path drawn in, meditation "
				+ "circulates your blood instead of any qi, at your stage's own pace, and your deeds temper the body too, meditating or not: "
				+ "charged blows, harm you take, foes you slay (more the stronger they are), stone and ore you mine, ground you sprint. The body "
				+ "is its own volume, every realm of it. Talent counts in full. Copper Skin to the Indestructible Body.",
				"circulating the blood, and the body's own deeds");
		t.add(ModLang.MSG_BODY_NOT_PEAK, "Your mortal body must reach Peak before the Body Path can begin.");
		t.add(ModLang.MSG_BODY_BEGUN, "You begin the Body Path: %s. Your meditation circulates blood now, and your deeds temper the body.");
		t.add(ModLang.MSG_BODY_STAGE_UP, "Body Path: %s");
		t.add(ModLang.MSG_BODY_BOTTLENECK, "Your Body Path's bottleneck: break through to %s (the heavens' lightning on the flesh).");
		t.add(ModLang.MSG_PATH_BODY, "You turn to your body: meditating and your deeds temper the Body Path.");
		t.add(ModLang.MSG_BODY_TRIB_START, "The heavens test your flesh for %s: %s strikes. Endure them!");
		t.add(ModLang.MSG_BODY_TRIB_START_SINGLE, "The heavens test your flesh for %s: one strike. Endure it!");
		t.add(ModLang.MSG_BODY_TRIB_PASSED, "Your flesh endured the heavens: Body Path %s.");
		t.add(ModLang.MSG_BODY_TRIB_FAILED, "The heavens broke your flesh. Your Body Path falls to %s.");
		t.add(ModLang.METHODS_PAGE_BODY, "Body Path");
		t.add(ModLang.BTN_BEGIN_BODY, "Begin Body");
		t.add(ModLang.BTN_PATH_BODY, "Path: Body");
		t.add(ModLang.BODY_BEGIN_HINT, "Begin the Body Path: temper your body beside your qi, or alone. Drawn in, your meditation and your deeds "
				+ "temper it; where it is your mightiest path, your body is half again as strong as its rank. It gives no qi.");
		t.add(ModLang.BODY_PINNACLE, "Your Body Path stands at its very pinnacle.");
		t.add(ModLang.BODY_BOTTLENECK, "Your Body Path's bottleneck: break through to %s (the heavens' lightning on the flesh).");
		t.add(ModLang.BODY_BOTTLENECK_SWITCH, "Your Body Path's bottleneck: turn to your body (Path: Body) to break through to %s.");
		t.add(ModLang.BODY_DEEDS, "Tempering: meditation, charged blows, harm taken, foes slain, mining and sprinting all temper your body.");
		// Its techniques (BodyTechniques): vigor, their messages, the harm they deal.
		t.add(ModLang.MSG_VIGOR_SHORT, "Not enough vigor: it takes %1$s, you have %2$s. Eat, or rest.");
		t.add(ModLang.MSG_BODY_NEEDS_GROUND, "You need solid ground under your feet.");
		t.add(ModLang.MSG_IRON_SKIN, "Your skin turns to iron (%s s).");
		t.add(ModLang.MSG_STOMPED, "Mountain Stomp! %s struck.");
		t.add(ModLang.MSG_FIST_PRIMED, "A thousand pounds gather in your fist: strike within %s s.");
		t.add(ModLang.MSG_FRENZY_ON, "Your blood boils: Blood Frenzy.");
		t.add(ModLang.MSG_FRENZY_SPENT, "Your vigor is spent: Blood Frenzy fades.");
		t.add(ModLang.MSG_GOLDEN_BODY, "Your body turns to gold (%s s): every blow is turned aside.");
		t.add(ModLang.MSG_DIAMOND_WILL, "Your heart turns to diamond (%s s): nothing binds you, nothing weighs on you.");
		t.add(ModLang.MSG_REBOUNDING_BONES, "Your bones ring hard (%s s): blows come back on those who strike you.");
		t.add(ModLang.MSG_FLESH_REBORN, "Your flesh is reborn.");
		t.add(ModLang.MSG_SHATTERED, "Heaven-Shattering Fist! %s struck.");
		t.add(ModLang.MSG_TREAD_ON, "Cloud-Treading Steps: double-tap jump to stride on the air (%s vigor a second aloft).");
		t.add(ModLang.MSG_TREAD_SPENT, "Your vigor is spent: the clouds give way under you.");
		t.add(ModLang.MSG_EARTHSHAKER, "Earthshaker! %s struck.");
		t.add(ModLang.MSG_SKY_PILLAR, "Sky-Pillar Strike! %s struck.");
		t.add(ModLang.MSG_IMPERISHABLE, "Your body is imperishable gold (%s s): nothing touches you.");
		t.add(ModLang.MSG_GOLD_BURST, "The gold bursts: %s harm turned back on %s foes.");
		t.add(ModLang.MSG_PRIMORDIAL_ROAR, "Primordial Roar! %s stunned.");
		t.add(ModLang.MSG_MYRIAD, "Myriad Fists!");
		t.add(ModLang.MSG_DHARMA, "Dharma Body of Heaven and Earth (%s s): your body towers over the land.");
		// Its other ways (MedicinalBath, BeastBlood, WeightedTraining, HundredBattles).
		method(t, CultivationMethod.MEDICINAL_BATH, "Medicinal Bath", "Soak your body in a bath of spirit herbs: right-click a water cauldron "
				+ "with a spirit herb to steep it (each herb a minute of soaking at its own strength, the strongest soaked first; ten minutes "
				+ "at most), then "
				+ "stand in the cauldron. Each second tempers your body at twice your meditation's pace, twice again for each realm the "
				+ "herbs stand above your body (at most two), half for each below. A herb's realm is its age's: Foundation Building under a "
				+ "hundred years, Core Formation from a hundred, Nascent Soul from five hundred, Heavenly Being from a thousand; the rarer "
				+ "kinds a realm higher. Anyone may steep a bath; emptying the cauldron loses it. Needs the Body Path drawn in; meditation "
				+ "tempers nothing. Talent counts by its square root; its years are a twelfth. Copper Skin to Silver Marrow.",
				"soaking in a cauldron steeped with spirit herbs");
		method(t, CultivationMethod.BEAST_BLOOD_BATHING, "Beast Blood Bathing", "Bathe your body in the blood of demon beasts: a demon "
				+ "beast that dies spills its blood where it falls, a pool that soaks away in a minute. Stand in it, and each second tempers "
				+ "your body at three times your meditation's pace, twice again for each realm the beast stood above your body (at most two), "
				+ "half for each below. Bathing doesn't use a pool up, and anyone's kill spills one. Needs the Body Path drawn in; meditation "
				+ "tempers nothing. Talent counts by its square root; its years are a twelfth. Copper Skin to Jade Bone.",
				"bathing in the blood of slain demon beasts");
		method(t, CultivationMethod.WEIGHTED_TRAINING, "Weighted Training", "Train your body under the weight of heavy armour: every block "
				+ "you cover on your own feet, walking, running, jumping or swimming (in water only swimming counts: a current carries you for "
				+ "nothing), and every block you climb, tempers it, more the heavier "
				+ "your armour (by its defence and toughness: full iron is a weight of 1, diamond nearly 2, netherite past 2). Sprinting in "
				+ "full iron tempers at about twice your meditation's pace. Without armour, nothing; riding, flying and gliding don't count. "
				+ "Needs the Body Path drawn in; meditation tempers nothing. Talent counts by its square root; its years are a twelfth. "
				+ "Copper Skin to Jade Bone.",
				"moving on your own feet under heavy armour");
		method(t, CultivationMethod.HUNDRED_BATTLES, "Hundred Battles", "Temper your body in the trading of blows: spar with a cultivator "
				+ "(talk to one and ask for a spar), and every blow traded that lands, given or taken, tempers your body by four seconds of "
				+ "your meditation's pace, twice for each realm your partner fights at above your body (at most two; one holding back fights "
				+ "at your own realm), half for each below. Winning the spar is worth a minute more, the same way. Needs the Body Path drawn "
				+ "in; meditation tempers nothing. Talent counts by its square root; its years are a twelfth. Iron Flesh to Silver Marrow.",
				"blows traded in a spar with a cultivator");
		t.add(ModLang.MSG_METHOD_NEEDS_BODY_PATH, "%s is a Body Path way: begin the Body Path first (the Cultivation tab's Begin Body).");
		t.add(ModLang.MSG_BATH_STEEPED, "The bath is steeped: a %2$s herb's minute of soaking, %1$s s in all.");
		t.add(ModLang.MSG_BATH_FULL, "The bath can take no more herbs: it holds %s s of soaking at most.");
		t.add(ModLang.MSG_BATH_SOAKING, "Soaking: +%1$s%% of your stage (%2$s s of the bath left).");
		t.add(ModLang.MSG_BATH_SPENT, "The bath's herbs are spent.");
		t.add(ModLang.MSG_BLOOD_BATHING, "Bathing in a %1$s beast's blood: +%2$s%% of your stage.");
		t.add(ModLang.MSG_WEIGHTS_TRAINING, "Weighted Training under a weight of %1$s: +%2$s%% of your stage.");
		t.add(ModLang.MSG_WEIGHTS_NONE, "Weighted Training wants heavy armour on you.");
		t.add(ModLang.MSG_HUNDRED_BATTLES, "Hundred Battles: +%s%% of your stage.");
		t.add(ModLang.MSG_HUNDRED_BATTLES_WON, "The spar is won: Hundred Battles tempers your body +%s%% of your stage.");
		t.add(ModLang.HUD_VIGOR_LABEL, "Vigor");
		String death = "death.attack." + com.example.defyingtheheavens.DefyingTheHeavens.MOD_ID + ".body_art";
		t.add(death, "%1$s was crushed by a body technique");
		t.add(death + ".player", "%1$s was crushed by %2$s's body technique");
	}

	/**
	 * Puppetry's words (Puppetry, PuppetFrameItem, the Puppet Workbench, PuppetBoards and its screen, PuppetEntity, the Command Seal and its
	 * list, the messenger bees).
	 */
	private static void puppetry(TranslationBuilder t) {
		t.add(com.example.defyingtheheavens.ModBlocks.PUPPET_WORKBENCH, "Puppet Workbench");
		t.add(ModItems.COMMAND_SEAL, "Command Seal");
		t.add(ModLang.BENCH_TOOLTIP, "Lay a puppet frame on it, set a demon core in it, right-click it to paint the circuits (an Inscription Brush in your pack), and seal the puppet. Left-click takes the frame and its core back");
		t.add(ModLang.FRAME_GRADE_LINE, "%s-grade puppet frame");
		t.add(ModLang.FRAME_HUMANOID_ROLE, "A humanoid: it fights and guards; from Spirit grade its art beams from its mouth");
		t.add(ModLang.FRAME_BEE_ROLE, "A bee: it carries from chest to chest and runs messages; from Spirit grade its art flies from its stinger");
		t.add(ModLang.FRAME_BAND, "Its puppet stands from %s to %s, as strong as its core");
		t.add(ModLang.FRAME_BAND_ONE, "Its puppet stands at %s, as strong as its core");
		t.add(ModLang.FRAME_BOARD, "Circuit board %s x %s, %s flaws (%s work)");
		t.add(ModLang.FRAME_DRAWN, "%s cells of circuits painted");
		t.add(ModLang.FRAME_UNDRAWN, "No circuits painted yet");
		t.add(ModLang.FRAME_USE, "Lay it on a Puppet Workbench");
		t.add(ModLang.PUPPET_SLOTS, "Puppets: %s of %s slots");
		t.add(ModLang.BENCH_HAS_FRAME, "A frame already lies on the bench.");
		t.add(ModLang.BENCH_FRAME_LAID, "The frame is laid on the bench. Set a demon core in it, then right-click the bench to paint its circuits. Left-click takes it back.");
		t.add(ModLang.BENCH_TOOK_BOTH, "You take the frame and its core back, its circuits kept on the frame.");
		t.add(ModLang.BENCH_TOOK_CORE, "You take the core back.");
		t.add(ModLang.BENCH_TOOK_FRAME, "You take the frame back, its circuits kept on it.");
		t.add(ModLang.BENCH_FRAME_FIRST, "Lay a puppet frame on the bench first.");
		t.add(ModLang.BENCH_HAS_CORE, "Its heart is already set.");
		t.add(ModLang.BENCH_CORE_TOO_WEAK, "This frame wants a demon core of %s or stronger.");
		t.add(ModLang.BENCH_CORE_SET, "The core is set: its puppet will stand at %s.");
		t.add(ModLang.BENCH_CORE_SET_TOP, "The core is set: its puppet will stand at %s, the most this frame can hold.");
		t.add(ModLang.BENCH_EMPTY, "Lay a puppet frame on the bench (forged at the Artifact Forge), then set a demon core in it.");
		t.add(ModLang.BOARD_NO_CORE, "No core yet: set a demon core of %s or stronger in the frame.");
		t.add(ModLang.BOARD_CORE, "Its puppet will stand at %s.");
		t.add(ModLang.BOARD_CORE_ELEMENT, "Its puppet will stand at %s; its art of %s.");
		t.add(ModLang.BOARD_CORE_LIVE, "It stands at %s.");
		t.add(ModLang.BOARD_CORE_ELEMENT_LIVE, "It stands at %s; its art of %s.");
		t.add(ModLang.BOARD_WIPED, "The board is wiped clean.");
		t.add(ModLang.PAINT_RANK, "That stroke wants Puppetry of %s.");
		t.add(ModLang.PAINT_NO_BRUSH, "You need an Inscription Brush with strokes left in it.");
		t.add(ModLang.PAINT_NEEDS, "That wants %s from your pack.");
		t.add(ModLang.boardRefusal("occupied"), "Something is already there.");
		t.add(ModLang.boardRefusal("empty"), "Nothing to wipe there.");
		t.add(ModLang.boardRefusal("edge"), "A cooling vent goes on the board's edge.");
		t.add(ModLang.boardRefusal("art"), "A gathering knot goes against the art's node.");
		t.add(ModLang.boardRefusal("outlet"), "No bridge beside the core's socket.");
		t.add(ModLang.boardRefusal("ring"), "The resonance ring runs two cells out from the core.");
		t.add(ModLang.boardRefusal("relays"), "A board holds two relay knots at most.");
		t.add(ModLang.boardRefusal("wards"), "A board holds two ward knots at most.");
		t.add(ModLang.boardRefusal("heart"), "A link knot goes against the heart of command.");
		t.add(ModLang.boardRefusal("same"), "That is already painted there.");
		t.add(ModLang.SEAL_NO_CORE, "Set a demon core in the frame first: it is the puppet's heart.");
		t.add(ModLang.SEAL_HEART_UNFED, "Its heart of command is fed by nothing: paint a line from the core to it.");
		t.add(ModLang.SEAL_NO_SLOTS, "This puppet weighs %s slots; you keep %s of %s already.");
		t.add(ModLang.SEAL_NO_STONES, "Sealing takes %s %s.");
		t.add(ModLang.SEAL_DONE, "%s stands up from the bench: %s circuits (Flow %s, Stability %s, Harmony %s, Clarity %s, Resilience %s).");
		t.add(ModLang.SEAL_OVER_BUDGET, "Its veins want %s qi; its core gives only %s. Feed fewer veins, or set in a stronger core.");
		t.add(ModLang.BOARD_QI, "Qi %s / %s");
		t.add(ModLang.BOARD_QI_ABOUT, "The qi its core gives: by the frame's grade, a point more for each stage past Early its core stands at, 3 more "
				+ "with the resonance ring closed. Every vein into a part draws that part's load (a limb, the head and the heart 1, the art 2), "
				+ "and every array its own.");
		t.add(ModLang.BOARD_QI_OVER, "Its veins want %s: more than its core gives. It won't seal.");
		t.add(ModLang.BOARD_NODE_VEINS, "Veins: %s");
		t.add(ModLang.BOARD_NODE_UNFED_VEINS, "%s more unfed: its core's qi runs short");
		t.add(ModLang.BOARD_NODE_DRAWS, "Draws %s qi");
		t.add(ModLang.BOARD_NODE_SURE, "Two separate ways in: one cut won't cut it off");
		t.add(ModLang.BOARD_NODE_WARDED, "Its way in is warded: one cut won't cut it off");
		t.add(ModLang.BOARD_NODE_FRAIL, "One cut can cut it off");
		t.add(ModLang.BOARD_NODE_NO_ART, "A Mortal frame has no art: it draws nothing and only passes the qi on");
		for (String[] power : new String[][] {{"arm", "Blows x%s"}, {"leg", "Pace x%s"}, {"wing", "Flight x%s"}, {"cargo", "Load x%s"},
				{"head", "Sight %s blocks; takes up a foe in x%s the time"}, {"art", "Art x%s"},
				{"heart", "Hears you x%s as far; %s more Puppetry rank to seize"}, {"heart_locked", "Hears you x%s as far; no seal can seize it"}}) {
			t.add(ModLang.boardNodePower(power[0]), power[1]);
		}
		String[][] builds = {
				{"balanced", "Balanced", "Every part fed alike, as far as the qi goes: tough and even. At Saint, an Iron Lock on its heart."},
				{"brawler", "Brawler", "The arms fed hardest: heavy blows, the rest left thinner. From Master a Guard Coil on an arm (on both at Saint)."},
				{"scout", "Scout", "The legs and the head fed hardest: swift, far-sighted, quick to act. From Adept an Eye of Discernment, from Master "
						+ "a Gale Stair on a leg (on both at Saint)."},
				{"courier", "Courier", "The wings and the legs fed hardest: swift flight, heavy loads. From Master a Gale Stair on a wing (on both at "
						+ "Saint)."},
				{"sentinel", "Sentinel", "The head and the heart fed hardest: it sees far, acts at once, hears you from afar and is hard to seize. "
						+ "From Adept an Eye of Discernment, at Saint an Iron Lock."},
				{"caster", "Caster", "The art's node fed hardest: a heavy art. From Grandmaster a Gathering Spiral."}};
		for (String[] build : builds) {
			t.add(ModLang.pathBuild(build[0]), build[1]);
			t.add(ModLang.pathBuildAbout(build[0]), build[2]);
		}
		t.add(ModLang.BOARD_PATH_BUILD, "%s: %s");
		t.add(ModLang.BOARD_SEAL_CYCLE, "Click it again (or press 0) for another element.");
		t.add(ModLang.BOARD_NODE_PHASES, "Elements: %s");
		t.add(ModLang.BOARD_QI_PHASES, "Its elements: %s qi (its core's own element +2, the one overcoming it -2, a feeding pair close by +1)");
		t.add(ModLang.boardRefusal("seal_outlet"), "A phase seal goes on one of the core's four outlets.");
		String[][] effects = {
				{"blows", "metal", "Metal: its blows bite through a third of their armour"},
				{"blows", "wood", "Wood: its blows heal it a tenth of their harm"},
				{"blows", "water", "Water: its blows slow the foe 2 s"},
				{"blows", "fire", "Fire: its blows set the foe alight 3 s"},
				{"blows", "earth", "Earth: its blows knock the foe back"},
				{"art", "metal", "Metal: its art carries on to a second foe, half as hard"},
				{"art", "wood", "Wood: its art roots the foe 1 s"},
				{"art", "water", "Water: its art slows the foe 3 s"},
				{"art", "fire", "Fire: its art sets the foe alight 5 s"},
				{"art", "earth", "Earth: its art staggers the foe"},
				{"sting", "metal", "Metal: its sting bites through armour, its art carries on to a second foe"},
				{"sting", "wood", "Wood: its sting heals it, its art roots the foe"},
				{"sting", "water", "Water: its sting and its art slow the foe"},
				{"sting", "fire", "Fire: its sting and its art set the foe alight"},
				{"sting", "earth", "Earth: its sting knocks back, its art staggers"},
				{"body", "metal", "Metal: each vein a 15% chance a cut glances off"},
				{"body", "wood", "Wood: a cut Wood line grows back in 30 s"},
				{"body", "water", "Water: full speed in water, no fall damage"},
				{"body", "fire", "Fire: 10% swifter, but each blow heats it 1 more"},
				{"body", "earth", "Earth: each vein 10% more health and knockback resistance (half again at most)"}};
		for (String[] e : effects) t.add(ModLang.boardPhaseEffect(e[0], e[1]), e[2]);
		// The deeper circuits, phase C: arrays.
		String[][] arrays = {
				{"eye", "Eye of Discernment", "A relay knot touching the head, lines on its other free sides: it sees the unseen, takes up a foe at "
						+ "once and sees 16 blocks farther. Draws 2 qi."},
				{"guard_coil", "Guard Coil", "A two-by-two block of thick lines touching an arm: it turns a foe's blow aside every 8 s. Draws 2 qi."},
				{"gale_stair", "Gale Stair", "Three diagonals in a slant, one touching a leg or a wing: it dashes up to 8 blocks at a foe out of reach, "
						+ "every 6 s. Draws 2 qi."},
				{"gathering_spiral", "Gathering Spiral", "A gathering knot touching the art's node, lines on its other free sides: its art's charges "
						+ "come back twice as fast. Draws 2 qi."},
				{"iron_lock", "Iron Lock", "A ward knot touching the heart, bridges on its other free sides: no Command Seal can seize it, and a "
						+ "Circuit-Freeze Talisman holds it half as long. Draws 3 qi."}};
		for (String[] a : arrays) {
			t.add(ModLang.boardArray(a[0]), a[1]);
			t.add(ModLang.boardArrayAbout(a[0]), a[2]);
		}
		t.add(ModLang.BOARD_NODE_ARRAY, "Array: %s (draws %s qi)");
		t.add(ModLang.BOARD_NODE_ARRAY_TWIN, "Twin Seal: mirrored on its pair, its wait halved");
		t.add(ModLang.BOARD_NODE_ARRAY_UNREACHED, "Its array isn't reached by the core's qi: it does nothing");
		t.add(ModLang.BOARD_NODE_ARRAY_UNFED, "Its array is unfed: its core's qi runs short");
		t.add(ModLang.BOARD_QI_ARRAYS, "Its arrays draw %s qi (a Twin Seal 1 more)");
		t.add(ModLang.SEIZE_LOCKED, "An Iron Lock holds its heart: no seal can take it.");
		for (String[] grade : new String[][] {{"crude", "Crude"}, {"normal", "Normal"}, {"fine", "Fine"}, {"perfect", "Perfect"}}) {
			t.add(ModLang.circuitGrade(grade[0]), grade[1]);
		}
		String[][] strokes = {
				{"line", "Line", "A plain line of qi: it joins whatever touches it and carries what the frame's matter holds: 2 on a Mortal or Spirit "
						+ "frame, 3 on an Earth or Heaven one, 4 on an Immortal one. Each side of a part a line reaches is a vein into it."},
				{"thick", "Thick Line", "A line painted twice over: it carries twice a plain line's, so a trunk feeding many veins doesn't heat. Four in "
						+ "a block touching an arm: a Guard Coil."},
				{"diagonal", "Diagonal", "A line that also joins the diagonal strokes at its corners: shorter ways across the board. Three in a slant "
						+ "touching a leg or a wing: a Gale Stair."},
				{"bridge", "Bridge", "Two lines crossing without joining: the one up and down, the other across. Keeps channels apart."},
				{"relay", "Relay Knot", "Takes two cells off the length of any route through it. Two to a board. Touching the head, lines round it: an "
						+ "Eye of Discernment."},
				{"vent", "Cooling Vent", "On the board's edge, it draws heat off the lines near it. Takes an iron ingot."},
				{"gather", "Gathering Knot", "Against the art's node: a vein of the art that gathers a second charge of it (it holds no more than a "
						+ "plain line). Takes a spirit stone of the frame's grade. Lines round it: a Gathering Spiral."},
				{"ward", "Ward Knot", "The cells round it can't be cut. Two to a board. Touching the heart, bridges round it: an Iron Lock."},
				{"ring", "Resonance Ring", "Painted on every free cell two out from the core, the closed ring makes the core give 3 qi more. It carries "
						+ "as much as a thick line, and feeds any part it touches."},
				{"seal_metal", "Metal Seal", "On an outlet: its channel, and every part it feeds, takes Metal. Seals of two elements in one channel clash."},
				{"seal_wood", "Wood Seal", "On an outlet: its channel, and every part it feeds, takes Wood. Seals of two elements in one channel clash."},
				{"seal_water", "Water Seal", "On an outlet: its channel, and every part it feeds, takes Water. Seals of two elements in one channel clash."},
				{"seal_fire", "Fire Seal", "On an outlet: its channel, and every part it feeds, takes Fire. Seals of two elements in one channel clash."},
				{"seal_earth", "Earth Seal", "On an outlet: its channel, and every part it feeds, takes Earth. Seals of two elements in one channel clash."},
				{"link", "Link Knot", "Against the heart of command, a vein of the heart coming in through it: the puppet is linked. Your linked puppets "
						+ "within 16 blocks of each other strike 3% harder for each (30% at most), pass your orders on beyond your reach, and four or "
						+ "more lock a foe in a crushing formation. It holds no more than a plain line."}};
		for (String[] stroke : strokes) {
			t.add(ModLang.boardStroke(stroke[0]), stroke[1]);
			t.add(ModLang.boardStrokeAbout(stroke[0]), stroke[2]);
		}
		t.add(ModLang.boardStroke("none"), "Nothing");
		t.add(ModLang.boardStrokeAbout("none"), "");
		String[][] scores = {
				{"flow", "Flow", "How directly each part is fed: the best way possible over its nearest vein's, a bend as long as a cell. Its blows and art, x0.8 to x1.1."},
				{"stability", "Stability", "The lines' load against what they hold (each vein carries its part's load all the way); what's over is heat. "
						+ "Every blow heats the puppet, an art three times as much: from 85 it never overheats; below, it stalls past 24 heat, below 65 past "
						+ "12, below 40 past 6."},
				{"harmony", "Harmony", "Each pair of limbs fed alike: as many veins, the one line the other's mirror. Its pace, aim and dodging, x0.8 to x1.1."},
				{"clarity", "Clarity", "Channels too close leak into each other, dead ends and unfed lines waste. How quick it is to act, how true its art flies, how far it hears you."},
				{"resilience", "Resilience", "The share of its load whose part keeps a way to the core whatever single cell is cut: two veins on separate ways."}};
		for (String[] score : scores) {
			t.add(ModLang.boardScore(score[0]), score[1]);
			t.add(ModLang.boardScoreAbout(score[0]), score[2]);
		}
		String[][] nodes = {{"head", "Head"}, {"mouth", "Mouth"}, {"heart", "Heart of command"}, {"left_arm", "Left arm"}, {"right_arm", "Right arm"},
				{"left_leg", "Left leg"}, {"right_leg", "Right leg"}, {"stinger", "Stinger"}, {"left_wing", "Left wing"}, {"right_wing", "Right wing"}};
		for (String[] node : nodes) t.add(ModLang.puppetNode(node[0]), node[1]);
		String[] paths = {"Trunk Path", "Adept's Path", "Master's Path", "Grandmaster's Path", "Saint's Path"};
		for (int r = 0; r < paths.length; r++) t.add(ModLang.pathName(r), paths[r]);
		t.add(ModLang.BOARD_GRADE, "Circuits: %s");
		t.add(ModLang.BOARD_GRADE_HIDDEN, "Their grade shows when the puppet is sealed (as you paint, from Grandmaster).");
		t.add(ModLang.BOARD_SCORE_LOCKED, "Read from %s Puppetry");
		t.add(ModLang.BOARD_NODE_FED, "Fed");
		t.add(ModLang.BOARD_NODE_DEAD, "Dead: no line from the core reaches it");
		t.add(ModLang.BOARD_SOCKET, "The core's socket: a channel begins at each of its four sides");
		t.add(ModLang.BOARD_OUTLET, "An outlet of the core");
		t.add(ModLang.BOARD_JOINT, "A joint of the frame: no line crosses it");
		t.add(ModLang.BOARD_FLAW, "A flaw in the frame's forging: no line crosses it");
		t.add(ModLang.BOARD_CUT, "Cut: paint it again to mend it");
		t.add(ModLang.BOARD_UNFED_LINE, "Nothing feeds this line: dead weight");
		t.add(ModLang.BOARD_WEAK_SPOT, "A weak spot: cut here, a node dies");
		t.add(ModLang.BOARD_HEAT_AT, "Heat: %s");
		t.add(ModLang.BOARD_PATH, "Path");
		t.add(ModLang.BOARD_HEAT, "Heat");
		t.add(ModLang.BOARD_WEAK, "Weak");
		t.add(ModLang.BOARD_WIPE, "Wipe");
		t.add(ModLang.BOARD_SURE, "Sure?");
		t.add(ModLang.BOARD_SEAL, "Seal");
		t.add(ModLang.BOARD_SEAL_COST, "Sealing: %s %s; slots %s of %s, this puppet %s");
		t.add(ModLang.BOARD_SLOTS, "Slots: %s of %s, this puppet %s");
		t.add(ModLang.BOARD_BRUSH, "Brush: %s strokes left");
		t.add(ModLang.BOARD_NO_BRUSH, "No Inscription Brush in your pack");
		t.add(ModLang.BOARD_BRUSH_CREATIVE, "Brush: unworn (creative)");
		t.add(ModLang.BOARD_HINT, "Left: paint. Right: wipe. 1-9, 0, L: strokes. P: a build's path (again: the next). H: heat. K: weak spots.");
		t.add(ModLang.BOARD_NODES, "Nodes: %s of %s fed");
		t.add(ModLang.BOARD_WEAR, "Wears the brush %s");
		t.add(ModLang.BOARD_NEEDS_RANK, "Painted from %s Puppetry");
		t.add(ModLang.BOARD_SEALED_NOTE, "Sealed: your strokes take hold at once.");
		for (String[] order : new String[][] {{"follow", "Follow"}, {"guard", "Guard"}, {"hold", "Hold"}, {"work", "Work"}}) {
			t.add(ModLang.puppetOrder(order[0]), order[1]);
		}
		t.add(ModLang.PUPPET_NAME, "%s %s");
		t.add(ModLang.PUPPET_WENT_INERT, "%s's heart of command is cut off: it no longer hears you. Mend its lines with the brush.");
		t.add(ModLang.PUPPET_HEARS_AGAIN, "%s hears you again.");
		t.add(ModLang.PUPPET_OVERHEATED, "%s overheats and stalls!");
		t.add(ModLang.PUPPET_WRECKED, "%s was wrecked at %s %s %s.");
		t.add(ModLang.PUPPET_CHEST_GONE, "%s can't find a chest it was carrying between; it holds where it is.");
		// Puppetry phase 2a: souls in puppets.
		t.add(ModLang.PUPPET_SOUL_NAME, "%s (Puppet)");
		t.add(ModLang.SOUL_BOUND_BEAST, "The soul of the %s is drawn into %s's Soul-Binding Ring.");
		t.add(ModLang.SOUL_BOUND_CULTIVATOR, "%s's soul is torn into %s's Soul-Binding Ring. A devilish deed.");
		t.add(ModLang.SOUL_COPY_WHOLE, "%s's circuits have copied %s's soul whole: the real soul has gone on, and the copy is the puppet's own.");
		t.add(ModLang.SOUL_NONE_REAL, "No real soul in its ring to let go or move.");
		t.add(ModLang.SOUL_NO_COPY, "No whole copy of a soul in its ring to wipe.");
		t.add(ModLang.SOUL_NOT_AT_BENCH, "Stand the puppet within %s blocks of a Puppet Workbench.");
		t.add(ModLang.SOUL_NO_RING, "None of your other puppets within %s blocks of the bench has an empty ring.");
		t.add(ModLang.SOUL_RELEASED, "You let %s's soul go: it slips free, and the ring is hollow again.");
		t.add(ModLang.SOUL_MOVED, "%s's soul passes into %s's ring; its copying begins anew there.");
		t.add(ModLang.SOUL_WIPED, "The copy of %s's soul is wiped away: its mind is lost, and the ring is empty again.");
		t.add(ModLang.SOUL_FREED_DISMANTLED, "Taken apart, %s lets %s's soul go.");
		t.add(ModLang.soulKind("beast"), "a beast");
		t.add(ModLang.soulKind("cultivator"), "a cultivator");
		t.add(ModLang.soulGives("beast"), "A beast's instincts: 8 blocks more sight, a tenth of blows slipped, a tenth swifter.");
		t.add(ModLang.soulGives("cultivator"), "A cultivator's mind: its name, a charge more of the core's art, and its own arts in a fight.");
		t.add(ModLang.BOARD_SOUL_HOLLOW, "Soul: hollow");
		t.add(ModLang.BOARD_SOUL_REAL, "Soul: %s (%s), copied %s%%");
		t.add(ModLang.BOARD_SOUL_COPY, "Soul: a copy of %s (%s)");
		t.add(ModLang.BOARD_SOUL_ABOUT, "Its Soul-Binding Ring. A beast or cultivator slain by you or your puppets within 16 blocks of one of your "
				+ "puppets with an empty ring is drawn into it. While you are in the world with it, its circuits copy the soul; after an hour the copy "
				+ "is whole and the real soul goes on. By a Puppet Workbench: let the real soul go, move it into another of your puppets, or wipe a "
				+ "whole copy.");
		t.add(ModLang.BOARD_SOUL_ARTS, "Its arts: %s");
		t.add(ModLang.BOARD_SOUL_RELEASE, "Release");
		t.add(ModLang.BOARD_SOUL_MOVE, "Move");
		t.add(ModLang.BOARD_SOUL_WIPE, "Wipe Soul");
		t.add(ModLang.BOARD_SOUL_AT_BENCH, "Stand it by a Puppet Workbench to let its soul go, move it or wipe a copy.");
		t.add(ModLang.BOARD_SOUL_NO_RING, "No other puppet of yours by the bench has an empty ring.");
		// Puppetry phase 2b: bodies of flesh.
		t.add(ModLang.BODY_NAME, "Body of %s");
		t.add(ModLang.BODY_WHO, "Once a cultivator of %s");
		t.add(ModLang.BODY_BOARD, "Its board is its own meridians, %s x %s: they can't be wiped; mend their breaks with a plain line");
		t.add(ModLang.BODY_REFINED, "Refined %s%% (a day on a Puppet Workbench)");
		t.add(ModLang.BODY_OWN_CORE, "A demon's body: its own demon core is its heart (%s)");
		t.add(ModLang.BODY_WANTS_CORE, "Its heart: a demon core of %s or stronger");
		t.add(ModLang.BODY_NOT_PLAYERS, "A player's body is their own: it can't be taken.");
		t.add(ModLang.BODY_MORTAL, "A mortal's body has no meridians worth refining.");
		t.add(ModLang.BODY_TOO_OLD, "This body is too long dead to refine.");
		t.add(ModLang.BODY_BONES, "Only bones are left: nothing to refine.");
		t.add(ModLang.BODY_TAKEN, "You take up the body of %s to refine into a puppet. A devilish deed.");
		t.add(ModLang.BODY_REFINING, "It is still refining (%s%%): a body lies a day on the bench before it can be sealed.");
		t.add(ModLang.BODY_CORE_TOO_WEAK, "This body wants a demon core of %s or stronger.");
		t.add(ModLang.BENCH_BODY_LAID, "The body is laid on the bench to refine: a day, and it can be sealed. Set a demon core in it.");
		t.add(ModLang.BOARD_REFINING, "Refining %s%%: it seals after a day");
		t.add(ModLang.BOARD_MERIDIAN, "The body's own meridian");
		t.add(ModLang.boardRefusal("meridian"), "That is the body's own meridian: it can't be wiped or painted over.");
		t.add(ModLang.boardRefusal("meridian_break"), "A broken meridian is mended with a plain line.");
		t.add(ModLang.COMMAND_SEAL_TOOLTIP, "Right-click: your puppets. On one of yours: its orders. Held on another's: seize it");
		t.add(ModLang.COMMAND_SEAL_MARKS, "Sneak and right-click a chest: marks it for a bee's work (first the one to carry from, then the one to carry to)");
		t.add(ModLang.COMMAND_SEAL_FROM, "Carry from: %s %s %s");
		t.add(ModLang.COMMAND_SEAL_TO, "Carry to: %s %s %s");
		t.add(ModLang.SEAL_MARKED_FROM, "Marked to carry from: %s %s %s. Now mark the chest to carry to.");
		t.add(ModLang.SEAL_MARKED_TO, "Marked to carry to: %s %s %s.");
		t.add(ModLang.SEIZE_BEGUN, "You bear down on %s's seal...");
		t.add(ModLang.SEIZE_BROKEN, "The seizing is broken off.");
		t.add(ModLang.SEIZE_NEVER, "Its seal is beyond any puppeteer's reach.");
		t.add(ModLang.SEIZE_RANK, "Seizing it wants Puppetry of %s.");
		t.add(ModLang.SEIZE_DONE, "%s is yours now.");
		t.add(ModLang.SEIZE_LOST, "%s was seized by %s!");
		t.add(ModLang.COMMAND_GONE, "That puppet is gone.");
		t.add(ModLang.COMMAND_AWAY, "It is away on an errand.");
		t.add(ModLang.COMMAND_UNLOADED, "It stands where your will can't reach it now (an unloaded place).");
		t.add(ModLang.COMMAND_DISMANTLE_NEAR, "Stand within %s blocks of it to take it apart.");
		t.add(ModLang.COMMAND_DISMANTLED, "%s is taken apart: its frame (circuits and all) and its core lie where it stood.");
		t.add(ModLang.COMMAND_OUT_OF_REACH, "It is beyond your reach: come nearer.");
		t.add(ModLang.COMMAND_INERT, "It is inert: its heart of command is fed by nothing. Mend its lines with the brush.");
		t.add(ModLang.COMMAND_TOLD, "%s: %s.");
		t.add(ModLang.COMMAND_BEES_ONLY, "Only a bee does that.");
		t.add(ModLang.COMMAND_MARK_FIRST, "Mark two chests with the Command Seal first (sneak and right-click them), then give the order with it in hand.");
		t.add(ModLang.COMMAND_WORKING, "%s carries from %s %s %s to %s %s %s.");
		t.add(ModLang.COMMAND_NO_MESSAGE, "Write a message first.");
		t.add(ModLang.COMMAND_NO_ADDRESSEE, "No one named %s is in the world.");
		t.add(ModLang.COURIER_OTHER_WORLD, "%s is in another world: a bee doesn't fly between worlds.");
		t.add(ModLang.COURIER_SENT, "%s flies off to %s (some %s seconds).");
		t.add(ModLang.COURIER_MESSAGE, "A puppet bee alights by you and speaks in %s's words: \"%s\"");
		t.add(ModLang.COURIER_DELIVERED, "%s has spoken your message to %s.");
		t.add(ModLang.COURIER_BACK, "%s is back from %s.");
		t.add(ModLang.COURIER_BACK_UNDELIVERED, "%s is back: %s was gone from the world, your message unspoken.");
		t.add(ModLang.LIST_TITLE, "Your Puppets");
		t.add(ModLang.LIST_SLOTS, "Slots %s/%s");
		t.add(ModLang.LIST_REACH, "Reach %s");
		t.add(ModLang.LIST_NONE, "You have no puppets. Forge a frame at the Artifact Forge, lay it on a Puppet Workbench with a demon core, paint its circuits and seal it.");
		t.add(ModLang.LIST_AWAY, "away on an errand");
		t.add(ModLang.LIST_INERT, "inert");
		t.add(ModLang.LIST_FAR, "%s blocks away");
		t.add(ModLang.LIST_OTHER_WORLD, "in %s");
		t.add(ModLang.LIST_OUT_OF_REACH, "%s blocks away, out of reach");
		t.add(ModLang.LIST_HEALTH, "Health %s / %s");
		t.add(ModLang.LIST_PLACE, "At %s %s %s");
		t.add(ModLang.LIST_ORDER, "Order: %s");
		t.add(ModLang.LIST_SCORES, "%s circuits: Flow %s, Stability %s, Harmony %s, Clarity %s, Resilience %s");
		t.add(ModLang.LIST_CUTS, "%s lines cut: mend them with the brush");
		t.add(ModLang.LIST_UNLOADED, "Its circuits can't be read from here.");
		t.add(ModLang.LIST_FOLLOW, "Follow");
		t.add(ModLang.LIST_GUARD, "Guard here");
		t.add(ModLang.LIST_HOLD, "Hold");
		t.add(ModLang.LIST_WORK, "Work the marked chests");
		t.add(ModLang.LIST_WORK_UNMARKED, "Sneak-mark two chests with the seal");
		t.add(ModLang.LIST_MESSAGE_TO, "To");
		t.add(ModLang.LIST_MESSAGE, "Message");
		t.add(ModLang.LIST_SEND, "Send");
		t.add(ModLang.LIST_DISMANTLE, "Take apart");
		t.add(ModLang.LIST_MESSENGER, "A bee carries a message to any player in this world, and comes back.");
		// Puppetry phase 2c: graded seals, Sub-Seals, Generals, a Saint's puppets' minds of their own.
		t.add(ModLang.COMMAND_SEAL_GRADED, "%s Command Seal");
		t.add(ModLang.COMMAND_SEAL_GRADE, "Grade: %s. Sneak and right-click a Puppet Workbench to raise it (%s %s)");
		t.add(ModLang.COMMAND_SEAL_GRADE_TOP, "Grade: %s, the highest");
		t.add(ModLang.SEAL_RAISED, "Your Command Seal is raised to %s grade.");
		t.add(ModLang.SEAL_AT_TOP, "Your Command Seal is of the highest grade.");
		t.add(ModLang.SEAL_RANK_HOLDS, "A %s of Puppetry holds a seal of %s grade at most.");
		t.add(ModLang.SEAL_RAISE_STONES, "Raising it to %s grade wants %s %s.");
		t.add(ModLang.SEAL_BOUND, "%s is bound to your %s seal now.");
		t.add(ModLang.SEIZE_SEAL, "It is bound to a seal of %s grade: seizing it wants a seal above that in your hand.");
		t.add(ModItems.SUB_SEAL, "Sub-Seal");
		t.add(ModLang.SUB_SEAL_NAME, "Sub-Seal of %s");
		t.add(ModLang.SUB_SEAL_BOUND, "Bound to %s, %s's puppet");
		t.add(ModLang.SUB_SEAL_USE, "Right-click it: it follows you; again, it guards where you stand; again, it holds. Its puppeteer's own order takes it back");
		t.add(ModLang.SUB_SEAL_BLANK, "Written for a puppet on the Command Seal's page");
		t.add(ModLang.SUB_SEAL_WRITTEN, "A Sub-Seal for %s is written: whoever holds it commands it, until you order it yourself or revoke it.");
		t.add(ModLang.SUB_SEAL_NEEDS, "A Sub-Seal is written on a sheet of paper: you have none.");
		t.add(ModLang.SUB_SEAL_REVOKED, "Every Sub-Seal written for %s is void.");
		t.add(ModLang.SUB_SEAL_VOID, "This Sub-Seal is void: its puppeteer revoked it, or the puppet is someone else's now.");
		t.add(ModLang.SUB_SEAL_OTHER, "This Sub-Seal is bound to %s.");
		t.add(ModLang.SUB_SEAL_FOLLOW, "%s follows you.");
		t.add(ModLang.SUB_SEAL_GUARD, "%s guards where you stand.");
		t.add(ModLang.SUB_SEAL_HOLD, "%s holds where it is.");
		t.add(ModLang.SUB_SEAL_LENT, "%s answers %s's Sub-Seal now.");
		t.add(ModLang.GENERAL_MADE, "%s is a General: it takes up to %s of your puppets into its ranks.");
		t.add(ModLang.GENERAL_RANK, "Making a General wants a %s of Puppetry.");
		t.add(ModLang.GENERAL_FRAME, "Only a humanoid of an Earth frame or better can be made a General.");
		t.add(ModLang.GENERAL_STONES, "Making it a General wants %s %s.");
		t.add(ModLang.GENERAL_MUSTERED, "%s takes %s of your puppets into its ranks.");
		t.add(ModLang.GENERAL_NONE_NEAR, "None of your puppets stands within %s blocks of it.");
		t.add(ModLang.GENERAL_FULL, "Its ranks are full (%s).");
		t.add(ModLang.GENERAL_DEPLOYED, "%s sets %s puppets down round it.");
		t.add(ModLang.GENERAL_EMPTY, "Its ranks are empty.");
		t.add(ModLang.GENERAL_FELL, "%s fell: the %s puppets in its ranks spill out where it stood.");
		t.add(ModLang.COMMAND_IN_RANKS, "It is in %s's ranks: deploy them from the General's page.");
		t.add(ModLang.PUPPET_GREW_A_MIND, "Your puppet has grown a mind of its own: it calls itself %s. It is %s: %s.");
		t.add(ModLang.puppetTrait("fierce"), "Fierce");
		t.add(ModLang.puppetTrait("watchful"), "Watchful");
		t.add(ModLang.puppetTrait("steadfast"), "Steadfast");
		t.add(ModLang.puppetTrait("swift"), "Swift");
		t.add(ModLang.puppetTrait("canny"), "Canny");
		t.add(ModLang.puppetTraitAbout("fierce"), "its blows strike 15%% harder");
		t.add(ModLang.puppetTraitAbout("watchful"), "it sees 8 blocks farther and takes up a foe twice as quickly");
		t.add(ModLang.puppetTraitAbout("steadfast"), "a fifth more health");
		t.add(ModLang.puppetTraitAbout("swift"), "it moves and flies 15%% quicker");
		t.add(ModLang.puppetTraitAbout("canny"), "it sheds heat twice as fast and its art's charges come back half again as fast");
		t.add(ModLang.LIST_SEAL, "Seal: %s");
		t.add(ModLang.LIST_NO_SEAL, "No seal in hand");
		t.add(ModLang.LIST_BOUND_SEAL, "%s seal");
		t.add(ModLang.LIST_LENT, "lent to %s");
		t.add(ModLang.LIST_GENERAL, "General: %s of %s in its ranks");
		t.add(ModLang.LIST_IN_RANKS, "in %s's ranks");
		t.add(ModLang.LIST_MIND, "A mind of its own, %s: %s");
		t.add(ModLang.LIST_MAKE_GENERAL, "Make General (%s %s)");
		t.add(ModLang.LIST_MAKE_GENERAL_TIP, "A General takes up to %s of your other puppets into its ranks and sets them down again where it stands. Press twice: it costs %s %s.");
		t.add(ModLang.LIST_MUSTER, "Muster (%s/%s)");
		t.add(ModLang.LIST_MUSTER_TIP, "Takes up to %s of your puppets within %s blocks of it into its ranks: out of the world, kept in it, still yours. They come out if it falls.");
		t.add(ModLang.LIST_DEPLOY, "Deploy");
		t.add(ModLang.LIST_DEPLOY_TIP, "Sets its ranks down round it, each as it went in (a guard guards where it lands).");
		t.add(ModLang.LIST_SUB_SEAL, "Sub-Seal");
		t.add(ModLang.LIST_SUB_SEAL_TIP, "Writes a Sub-Seal for it on a sheet of paper. Whoever holds it can order this puppet (follow them, guard, hold) until you order it yourself.");
		t.add(ModLang.LIST_REVOKE, "Revoke");
		t.add(ModLang.LIST_REVOKE_TIP, "Voids every Sub-Seal written for it: it answers you alone again.");
		// Puppetry phase 2d: players' souls in puppets.
		t.add(ModLang.soulKind("player"), "a player");
		t.add(ModLang.soulGives("player"), "A player's own soul, held: they watch through it; released, they play it. Its copy pushes them out when whole.");
		t.add(ModLang.SOUL_BOUND_PLAYER, "%s's soul is torn into %s's Soul-Binding Ring. A devilish deed.");
		t.add(ModLang.PUPPET_SOUL_A_PUPPET, "a puppet");
		t.add(ModLang.PUPPET_SOUL_HELD_IN, "Your soul is held in %s: you watch through its eyes, its puppeteer's to steer.");
		t.add(ModLang.PUPPET_SOUL_FREE_IN, "Your soul is in %s, your own body now.");
		t.add(ModLang.PUPPET_SOUL_LET_GO_BUTTON, "Let go");
		t.add(ModLang.PUPPET_SOUL_LET_GO_TIP, "Your soul goes on, as the dead go: out of the puppet for good.");
		t.add(ModLang.PUPPET_SOUL_LEAVE_BUTTON, "Leave it");
		t.add(ModLang.PUPPET_SOUL_LEAVE_TIP, "Your soul leaves the puppet, hollow and still yours, and goes on as the dead go.");
		t.add(ModLang.PUPPET_SOUL_BOARD_BUTTON, "Its board");
		t.add(ModLang.PUPPET_SOUL_BOARD_TIP, "Opens your puppet body's board: paint its lines with your own qi, no brush needed.");
		t.add(ModLang.PUPPET_SOUL_STRUGGLE_BUTTON, "Struggle");
		t.add(ModLang.PUPPET_SOUL_STRUGGLE_TIP, "Cut the line to its heart from within, cell by cell, if your Puppetry is at least your puppeteer's or your realm is above the puppet's. Its heart cut off, you are free.");
		t.add(ModLang.PUPPET_SOUL_GONE_OUT, "Your soul is out of %s: it goes on.");
		t.add(ModLang.PUPPET_SOUL_MASTER_FELL, "%s's puppeteer has fallen: %s is free of them.");
		t.add(ModLang.PUPPET_SOUL_PLAYS, "Released, you play %s: walk and jump with its legs, strike with left-click, loose its art with %s, and use, "
				+ "take up and carry things as ever. Its circuits, and your struggle, are the first tab of your menu (%s).");
		t.add(ModLang.PUPPET_SOUL_PLAYS_OWN, "You move as %s, your own body: walk and jump with its legs, strike with left-click, loose its art with %s, "
				+ "and use, take up and carry things as ever. Its circuits are the first tab of your menu (%s).");
		t.add(ModLang.PUPPET_SOUL_STRUGGLED_FREE, "%s's heart is cut off from within: %s has struggled free of you.");
		t.add(ModLang.PUPPET_SOUL_PUSHED_OUT, "The copy of your soul in %s is whole: your own soul is pushed out, and goes on.");
		t.add(ModLang.PUPPET_SOUL_NOW_FREE, "%s is yours now, your own body: no puppeteer holds you.");
		t.add(ModLang.PUPPET_SOUL_SEVERED, "%s is severed from your seal: %s is free.");
		t.add(ModLang.PUPPET_SOUL_NONE, "No player's soul is held in it.");
		t.add(ModLang.PUPPET_SOUL_RELEASED, "%s is released: %s plays it.");
		t.add(ModLang.PUPPET_SOUL_CONTROLLED, "%s is under your control again: %s only watches.");
		t.add(ModLang.PUPPET_SOUL_RELEASED_TOLD, "%s releases you: you play the puppet.");
		t.add(ModLang.PUPPET_SOUL_CONTROLLED_TOLD, "%s takes control again: you only watch.");
		t.add(ModLang.PUPPET_SOUL_AWAY, "%s is away: their soul can be severed when they are back.");
		t.add(ModLang.PUPPET_SOUL_SEVERED_DONE, "You sever %s's soul from your seal: the puppet is theirs now.");
		t.add(ModLang.PUPPET_SOUL_ALREADY, "Your soul is in a puppet already.");
		t.add(ModLang.PUPPET_SOUL_NOT_NOW, "Your soul can't go into a puppet now: you must be alive, in your own body.");
		t.add(ModLang.PUPPET_SOUL_ENTER_NONE, "None of your hollow puppets stands within %s blocks.");
		t.add(ModLang.PUPPET_SOUL_ENTER_BUTTON, "Enter it");
		t.add(ModLang.PUPPET_SOUL_ENTER_TIP, "Your body dies; your soul goes into the puppet.");
		t.add(ModLang.PUPPET_SOUL_TAKEN, "%s's soul is in a puppet already.");
		t.add(ModLang.PUPPET_SOUL_OFFERED, "%s offers you %s: your body would die, your soul held in their puppet.");
		t.add(ModLang.PUPPET_SOUL_ACCEPT_BUTTON, "Accept");
		t.add(ModLang.PUPPET_SOUL_ACCEPT_TIP, "Your body dies; your soul goes into their puppet, theirs to steer.");
		t.add(ModLang.PUPPET_SOUL_OFFER_SENT, "You offer %s your %s: they have a minute to accept.");
		t.add(ModLang.PUPPET_SOUL_NO_OFFER, "No offer stands for you.");
		t.add(ModLang.PUPPET_SOUL_ACCEPTED, "%s accepts: their soul goes into %s.");
		t.add(ModLang.PUPPET_SOUL_NOT_BOUND, "Your soul isn't held in a puppet.");
		t.add(ModLang.PUPPET_SOUL_FREE_ALREADY, "You are free already: the puppet is your own.");
		t.add(ModLang.PUPPET_SOUL_CANT_STRUGGLE, "You can't struggle: it wants Puppetry at least your puppeteer's, or a realm above %s.");
		t.add(ModLang.PUPPET_SOUL_STRUGGLING, "You struggle: a cell of the line to its heart every %s seconds.");
		t.add(ModLang.PUPPET_SOUL_STRUGGLE_TOLD, "%s struggles inside %s, cutting the line to its heart: mend it with the brush.");
		t.add(ModLang.PUPPET_SOUL_NOT_FREE, "Only a soul free in its own puppet can do that.");
		t.add(ModLang.PUPPET_SOUL_LEFT, "You leave %s: your soul goes on.");
		t.add(ModLang.PUPPET_SOUL_LET_GO, "You let go of %s: your soul goes on.");
		t.add(ModLang.PUPPET_SOUL_CUT_FROM_WITHIN, "A line to %s's heart is cut from within!");
		t.add(ModLang.PUPPET_SOUL_NO_ART, "Its art isn't ready.");
		t.add(ModLang.PUPPET_SOUL_NO_TARGET, "Nothing in its sight to loose its art at.");
		t.add(ModLang.PUPPET_SOUL_WRECKED, "%s is wrecked: your soul goes on.");
		t.add(ModLang.PUPPET_SOUL_DISMANTLED, "%s is taken apart: your soul goes on.");
		t.add(ModLang.PUPPET_SOUL_RELEASED_AT_BENCH, "%s's puppeteer lets your soul go at the bench: it goes on.");
		t.add(ModLang.PUPPET_SOUL_NO_ERRANDS, "A player's soul is in it: it runs no errands.");
		t.add(ModLang.LIST_RELEASE_SOUL, "Release");
		t.add(ModLang.LIST_RELEASE_SOUL_TIP, "Lets the player held in it play it, under your seal, until you take control again.");
		t.add(ModLang.LIST_CONTROL_SOUL, "Control");
		t.add(ModLang.LIST_CONTROL_SOUL_TIP, "Takes control again: the player held in it only watches, and its copy of them grows.");
		t.add(ModLang.LIST_SEVER_SOUL, "Sever");
		t.add(ModLang.LIST_SEVER_SOUL_TIP, "Frees the player held in it for good: the puppet becomes their own body. Press twice.");
		t.add(ModLang.LIST_PERSON_HELD, "A player's soul, held: copied %s%%");
		t.add(ModLang.LIST_PERSON_RELEASED, "A player's soul, released: copied %s%%, fading");
		t.add(ModLang.LIST_ENTER_SOUL_TIP, "Your body dies here (what you carry falls with it) and your soul goes into this puppet, free: you play it as your own body. Press twice.");
		t.add(ModLang.LIST_OFFER_SOUL, "Offer to %s");
		t.add(ModLang.LIST_OFFER_SOUL_TIP, "Offers this puppet to the player beside you: if they accept, their body dies and their soul is held in it, yours to steer.");
		t.add(ModLang.LIST_OFFER_NOBODY, "Offer (no one near)");
		t.add(ModLang.PUPPET_SOUL_OFFER_NONE, "No other player stands within %s blocks of you.");
		t.add(ModLang.PUPPET_SOUL_DECLINED, "%s declines your offer.");
		t.add(ModLang.SOUL_SCREEN_TITLE, "Your Soul");
		t.add(ModLang.SOUL_SCREEN_NONE, "Your soul is in your own body.");
		t.add(ModLang.SOUL_SCREEN_RELEASED, "Your soul is in %s: %s has released you, and you play it.");
		t.add(ModLang.SOUL_SCREEN_AWAY, "Your soul is in %s: %s is away, and you play it until they come back.");
		t.add(ModLang.SOUL_SCREEN_COPIED, "Its copy of you: %s%%. Whole, it pushes your soul out.");
		t.add(ModLang.SOUL_SCREEN_PLAYING, "Walk and jump with its legs (a bee flies where you look). Left-click: its blow. The cast key: its art. "
				+ "Everything else as ever: your pack, using and taking things.");
		t.add(ModLang.SOUL_SCREEN_OFFER, "%s offers you %s: your body would die here, your soul held in their puppet. (%s seconds to answer)");
		t.add(ModLang.SOUL_SCREEN_DECLINE, "Decline");
		t.add(ModLang.SOUL_SCREEN_HINT, "Your soul is in a puppet. %s: its screen. %s: its circuits");
		t.add(ModLang.SOUL_SCREEN_HEALTH, "Its health %s/%s.");
		t.add(ModLang.SOUL_SCREEN_PUPPETS, "Your puppets");
		t.add(ModLang.SOUL_SCREEN_PUPPETS_TIP, "Your list of puppets, to order them as with a Command Seal (you keep your Puppetry in your puppet body).");
		t.add(ModLang.SOUL_HINT_FREE, "%s: its art. %s: its circuits");
		t.add(ModLang.SOUL_HINT_PLAYING, "%s: its art. %s: its circuits");
		t.add(ModLang.TAB_CIRCUITS, "Circuits");
		t.add(ModLang.BOARD_SOUL_OWN, "Soul: your own, free in this body");
		t.add(ModLang.BOARD_OWN_QI, "Painted with your own qi: no brush");
		t.add(ModLang.BOARD_CAPTIVE_PAINT, "These lines are your captor's: you can't paint them. Struggle, and cut the line to its heart from within.");
		t.add(ModLang.BOARD_SOUL_CAPTIVE, "Soul: your own, held by %s");
		t.add(ModLang.BOARD_CAPTIVE_BRUSH, "Your captor's lines: not yours to paint");
		t.add(ModLang.BOARD_CAPTIVE_ABOUT, "The violet line is your captor's hold on you: the line from its core to its heart. Struggle cuts it from "
				+ "within, a cell at a time from the core; a ward holds a cell four times as long. Once its heart is cut off, the puppet is yours.");
		t.add(ModLang.BOARD_COMMAND_LINE, "Your captor's command line");
		t.add(ModLang.BOARD_COMMAND_CELL, "Cut from within in %s seconds");
		t.add(ModLang.BOARD_COMMAND_WARDED, "A ward holds it: four times as long");
		t.add(ModLang.BOARD_COMMAND_NEXT, "Your struggle is cutting it: %s%%");
		t.add(ModLang.BOARD_COMMAND_FIRST, "Your struggle would cut it first");
		t.add(ModLang.BOARD_STRUGGLE_ON, "Struggling");
		t.add(ModLang.BOARD_CAPTIVE_HINT, "Your captor's board: you can only look. The violet line holds you; Struggle cuts it from within.");
		t.add(ModLang.PUPPET_SOUL_BOARD_CAPTIVE_TIP, "Opens the puppet's board: its lines as they stand, and your captor's command line, which you struggle against.");
		t.add(ModLang.MSG_POSSESS_PUPPET_STRONGER, "The soul in %s is as strong as yours or stronger: it holds its place.");
		t.add(ModLang.MSG_POSSESS_PUPPET_NPC, "%s answers only to its puppeteer's seal: your soul can't take hold of it.");
		t.add(ModLang.PUPPET_SOUL_DRIVEN_OUT, "A stronger soul drives yours out of %s: it goes on.");
		t.add(ModLang.PUPPET_SOUL_DROVE_OUT, "Your soul drives %s out of %s.");
		t.add(ModLang.PUPPET_SOUL_DROVE_OUT_TOLD, "%s's soul drives %s out of %s.");
		t.add(ModLang.PUPPET_SOUL_PROJECTED_OWN, "Your soul goes into %s for good: your body dies where it sat.");
		t.add(ModLang.PUPPET_SOUL_PROJECTED_HELD, "Your soul goes into %s, and %s's Soul-Binding Ring holds it: your body dies where it sat. Struggle to break free.");
		t.add(ModLang.PUPPET_SOUL_ENTERED_TOLD, "%s's soul comes into %s of its own will: your ring holds it, yours to steer.");
		t.add(ModLang.LIST_PERSON_OWN, "Your own soul is in it: it is your body");
		t.add(ModLang.DESIGN_LEARNED, "You take %s's wreck apart and know its circuits now: against every puppet built to them you strike %s%% harder, "
				+ "your blows cut their weakest lines, and seizing them wants a rank less. Its Circuit Diagram lies in the wreck.");
		t.add(ModLang.PUPPET_HELD_DOWN, "%s is held down where qi is suppressed: half its strength (a shielded core keeps it whole).");
		t.add(ModLang.PUPPET_WHOLE_AGAIN, "%s stands at its whole strength again.");
		t.add(ModLang.PUPPET_SPRING_ALREADY, "A spring already flows in %s.");
		t.add(ModLang.PUPPET_SPRING_POURED, "You pour the Spring of the Ancients into %s: from now on it mends its own cut lines, one every %s seconds.");
		t.add(ModLang.PUPPET_FUSE_LIT, "%s's core flares: it bursts in a moment.");
		t.add(ModLang.PUPPET_BURST, "%s bursts, its core with it: %s caught in the blast.");
		t.add(ModLang.FRAME_SPRING, "A spring flows in it: its puppet mends its own cut lines");
		t.add(ModLang.CORE_SHIELDED, "Shielded: its puppet keeps its whole strength where qi is suppressed");
		t.add(ModLang.DIAGRAM_WEAR, "Wear in fights: cut %s times, overheated %s times (kept in an Overseer Core)");
		t.add(ModLang.BOARD_WEAR_KEY, "Its wear in fights: red where its lines were cut (deeper, more often), orange rings where they ran hot.");
		t.add(ModLang.LIST_SELF_DESTRUCT, "Self-destruct");
		t.add(ModLang.LIST_SELF_DESTRUCT_TIP, "It bursts a moment later, its core with it: six times its blow to all round it, less toward the edge, never "
				+ "you or yours, no block broken. Nothing is left of it. A player's soul in it dies as any death goes. Press twice.");
		t.add(ModLang.LIST_LINKED, "Linked: %s fellows near, +%s%% to its blows and art");
		t.add(ModLang.LIST_HELD_DOWN, "Held down here: half its strength (a shielded core keeps it whole)");
		t.add(ModLang.LIST_SPRING, "A spring flows in it: it mends its own cut lines");
		t.add(com.example.defyingtheheavens.ModBlocks.PUPPET_FACTORY, "Puppet Factory");
		t.add(com.example.defyingtheheavens.ModBlocks.OVERSEER_CORE, "Overseer Core");
		t.add(ModLang.FACTORY_TITLE, "Puppet Factory");
		t.add(ModLang.FACTORY_TOOLTIP, "Give it a Circuit Diagram, a frame's forging matter and %s spirit stones of its grade, and a demon core for each "
				+ "puppet: it builds copies of the diagram's layout for you, within your slots. It mends your puppets within %s blocks too.");
		t.add(ModLang.FACTORY_NOT_YOURS, "This Puppet Factory answers to %s.");
		t.add(ModLang.FACTORY_BUILT, "Your Puppet Factory at %s %s %s builds %s: %s circuits.");
		t.add(ModLang.FACTORY_BUILT_COUNT, "Built so far: %s");
		t.add(ModLang.FACTORY_DIAGRAM, "Diagram");
		t.add(ModLang.FACTORY_MATTER, "Matter");
		t.add(ModLang.FACTORY_CORES, "Demon cores");
		t.add(ModLang.FACTORY_NEEDS, "Each copy (%s) takes:");
		t.add(ModLang.FACTORY_MODE_BUILD, "Builds copies");
		t.add(ModLang.FACTORY_MODE_REPAIR, "Repair only");
		t.add(ModLang.FACTORY_MODE_TIP, "Builds copies of the diagram while you are in the world, and mends your puppets within %s blocks: a cut line every 5 "
				+ "seconds, and their health for a piece of their frame's matter. Repair only: it mends, and builds nothing.");
		t.add(ModLang.FACTORY_BUILDING, "Building a copy: %s%%");
		t.add(ModLang.FACTORY_NO_DIAGRAM, "Lay a Circuit Diagram in it: it builds copies of its layout.");
		t.add(ModLang.FACTORY_NO_RANK, "The diagram wants Puppetry of %s.");
		t.add(ModLang.FACTORY_NO_SLOTS, "You keep no slot free for one more puppet.");
		t.add(ModLang.FACTORY_NO_MATTER, "It wants more matter (below).");
		t.add(ModLang.FACTORY_NO_CORE, "It wants a demon core of %s or stronger.");
		t.add(ModLang.FACTORY_WONT_SEAL, "Its layout won't seal with these cores: its heart unfed, or its veins want more qi than they give.");
		t.add(ModLang.FACTORY_AWAY, "Its maker is away: it builds only while you are in the world.");
		t.add(ModLang.FACTORY_REPAIRING, "Repair only: it mends your puppets within %s blocks.");
		t.add(ModLang.FACTORY_NO_OWNER, "No one's yet: open it to make it yours.");
		t.add(ModLang.OVERSEER_TITLE, "Overseer Core");
		t.add(ModLang.OVERSEER_TOOLTIP, "Keeps your Circuit Diagrams. Every cut and overheating your puppets suffer in fights is recorded by their design, "
				+ "and shows on the diagrams here as a wear map: on its screen, and over the board when you hold the diagram at the bench.");
		t.add(ModLang.OVERSEER_NOT_YOURS, "This Overseer Core watches over %s's puppets.");
		t.add(ModLang.OVERSEER_EMPTY, "Lay your Circuit Diagrams in it. Each shows where your puppets built to it were cut, and where they ran hot, in fights.");
		t.add(ModLang.OVERSEER_NO_WEAR, "No puppet of this design has been cut or overheated yet.");
		t.add(ModLang.OVERSEER_CUTS, "Cut %s times in fights (%s at most on one cell)");
		t.add(ModLang.OVERSEER_HEAT, "Overheated %s times");
		t.add(ModLang.OVERSEER_KEY, "Red: cut, deeper the more. Orange rings: ran hot. Redraw it so they don't.");
		t.add(ModLang.PUPPET_SOUL_NO_SLEEP, "A puppet never sleeps.");
		t.add(ModLang.PUPPET_SOUL_DORMANT, "Your own cultivation lies dormant while your soul is in a puppet.");
		t.add(ModItems.CIRCUIT_DIAGRAM, "Circuit Diagram");
		t.add(ModItems.CIRCUIT_FRAGMENT, "Circuit Fragment");
		t.add(ModLang.DIAGRAM_NAME, "Circuit Diagram");
		t.add(ModLang.DIAGRAM_ANCIENT_NAME, "Ancient Circuit Diagram");
		t.add(ModLang.DIAGRAM_FOR, "For a %s (board %s x %s)");
		t.add(ModLang.DIAGRAM_ANCIENT, "Drawn by a puppeteer of old: a Saint's layout");
		t.add(ModLang.DIAGRAM_AUTHOR, "Drawn by %s");
		t.add(ModLang.DIAGRAM_CELLS, "%s cells; painted whole from %s Puppetry");
		t.add(ModLang.DIAGRAM_USE, "Hold it while painting a board of its make: the Path button lays it over the board");
		t.add(ModLang.FRAGMENT_OF, "Quarter %s of 4 of an ancient circuit diagram for a %s");
		t.add(ModLang.FRAGMENT_USE, "With all four quarters in your pack, right-click to join them");
		t.add(ModLang.FRAGMENT_MISSING, "You have quarters %s of 4 of this diagram.");
		t.add(ModLang.FRAGMENT_JOINED, "The four quarters join: %s.");
		t.add(ModLang.BOARD_COPY, "Copy");
		t.add(ModLang.BOARD_COPIED, "The board is copied onto paper: a Circuit Diagram.");
		t.add(ModLang.BOARD_COPY_NEEDS, "Copying the board takes a sheet of paper and four strokes of the brush.");
		t.add(ModLang.BOARD_DIAGRAM, "Plan");
		t.add(ModLang.BOARD_DIAGRAM_ABOVE, "The diagram in your hand, laid over the board: what is above your rank, greyed");
	}

	private static void method(TranslationBuilder t, CultivationMethod method, String name, String description, String how) {
		t.add(ModLang.cultivationMethodKey(method.getId()), name);
		t.add(ModLang.cultivationMethodKey(method.getId()) + ".description", description);
		t.add(ModLang.cultivationMethodKey(method.getId()) + ".how", how);
	}

	/** A physique's name and description (Physique). */
	private static void physique(TranslationBuilder t, String id, String name, String description) {
		t.add(ModLang.physiqueKey(id), name);
		t.add(ModLang.physiqueKey(id) + ".description", description);
	}

	/** A realm's English name (its lang entry, and the texts that name it). */
	static String realmName(Realm realm) {
		return switch (realm) {
			case QI_REFINING -> "Qi Refining";
			case FOUNDATION_BUILDING -> "Foundation Building";
			case CORE_FORMATION -> "Core Formation";
			case NASCENT_SOUL -> "Nascent Soul";
			case HEAVENLY_BEING -> "Heavenly Being";
			case FOUR_AXIS -> "Four Axis";
			case DAO_INTEGRATION -> "Dao Integration";
			case VOID_SHATTERING -> "Void Shattering";
			case SACRED_VESSEL -> "Sacred Vessel";
			case ENTERING_NIRVANA -> "Entering Nirvana";
			case TRUE_IMMORTAL -> "True Immortal";
			case EARTH_IMMORTAL -> "Earth Immortal";
			case HEAVEN_IMMORTAL -> "Heaven Immortal";
			case GOLDEN_IMMORTAL -> "Golden Immortal";
			case TAIYI_GOLDEN_IMMORTAL -> "Taiyi Golden Immortal";
			case PROFOUND_SOVEREIGN -> "Profound Sovereign";
			case HEAVENLY_LORD -> "Heavenly Lord";
		};
	}
}
