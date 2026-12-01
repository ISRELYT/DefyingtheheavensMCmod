package com.example.defyingtheheavens;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Dao Codex, the mod's guide in game (the user's ask, 2026-10-27: "a little encyclopaedia or mod guide that players always have
 * access to in game ... Preferably, it doesn't spoil too much (maybe info unlocks as you go?)"; their picks: the J key and a button on
 * the cultivation menu, a sealed page shown as ??? with a vague hint, a toast and a gold dot for what is new, a player's guide: what things
 * are and how to do them, few exact numbers). Written in plain English (the user's ask, 2026-10-27, after "half again as fast" read as
 * half speed): needs, not "wants"; numbers as numbers.
 * <p>
 * Its chapters and their pages, each page opened by any one of the mod's advancements (ModAdvancements) or open from the first day. Kept
 * on the common side, though only the client reads it (CodexScreen, CodexState, CodexToast) and the datagen writes its words
 * (ModEnglishLangProvider), so a game test can hold its advancements to those the server loads (CodexGameTests).
 * <p>
 * A page's text: paragraphs one to a line; a line beginning "- " is a point of a list, one beginning "# " a small heading; {@code {name}}
 * is a key (one of {@link #KEYS}), shown as the key it is bound to now. A line beginning "@" is a picture (the user's pick, 2026-10-28:
 * diagrams and rows of items), one of {@link #PICTURES}:
 * <ul>
 *   <li>"@items jade minecraft:bone_meal*2 + ... > ...": a row of items (the mod's own by their name alone, "*n" for how many), with
 *   "+" and an arrow (">") drawn between where they stand;</li>
 *   <li>"@brew foundation_pill": the cauldron's recipe for it, as AlchemyRecipes has it;</li>
 *   <li>"@craft low_storage_formation": a crafting recipe, by its id, as the game has it;</li>
 *   <li>"@diagram worlds": one of {@link #DIAGRAMS}, drawn by the client (CodexDiagrams);</li>
 *   <li>"@beast iron_hide_boar": a Bestiary page's creature, turning in its frame, with what it is and what it drops.</li>
 * </ul>
 * The Bestiary's pages (the user's pick, 2026-10-28) open when their creature is first seen up close (CodexState), not by advancements.
 */
public final class Codex {
	/** What a sealed page says of what opens it: vague on purpose (the user's pick). */
	public enum Hint {
		CULTIVATE("cultivate", "Cultivate further to open this page."),
		STUDY("study", "Learn more of the cultivation arts to open this page."),
		FIND("find", "Find a certain treasure to open this page."),
		SEEK("seek", "Meet more of the world's cultivators to open this page."),
		SECT("sect", "Join a sect to open this page."),
		VENTURE("venture", "Travel farther to open this page."),
		DEAD("dead", "Only the dead know of this."),
		BLOOD("blood", "Only those with a beast's bloodline know of this."),
		HUNT("hunt", "Hunt the great beasts to open this page."),
		IMMORTAL("immortal", "Only immortals know of this."),
		SIGHT("sight", "Come upon this creature to record it.");

		private final String id;
		private final String english;

		Hint(String id, String english) {
			this.id = id;
			this.english = english;
		}

		public String id() { return id; }

		public String english() { return english; }
	}

	/** A chapter: its pages in the order they are listed, and the hint it gives while every one of them is sealed. */
	public record Chapter(String id, ItemLike icon, Hint hint, String title, List<Entry> entries) {
		public String titleKey() {
			return ModLang.codexChapter(id);
		}
	}

	/**
	 * A page: what opens it (advancement ids under the mod's namespace, any one of them; empty: open from the first day), or for the
	 * Bestiary's, the creature that opens it once seen ({@code sight}, an entity type's id: CodexState notes what its player has come upon).
	 */
	public record Entry(String id, String chapter, ItemLike icon, List<String> unlocks, Hint hint, String title, String text, String sight) {
		public boolean open() {
			return unlocks.isEmpty() && sight == null;
		}

		public String titleKey() {
			return ModLang.codexEntryTitle(id);
		}

		public String textKey() {
			return ModLang.codexEntryText(id);
		}
	}

	/** The keys a page may name ({@code {menu}}): the mod's own and a few of vanilla's, each shown as it is bound now. */
	public static final Set<String> KEYS = Set.of("menu", "meditate", "circulate", "abilities", "quick", "spells", "cast", "codex",
			"jump", "sneak", "sprint", "forward", "use");
	public static final Pattern KEY = Pattern.compile("\\{([a-z]+)}");

	private static final List<Chapter> CHAPTERS = new ArrayList<>();
	private static final List<Entry> ENTRIES = new ArrayList<>();

	/** Every chapter, in the order the Codex shows them. */
	public static List<Chapter> chapters() {
		return Collections.unmodifiableList(CHAPTERS);
	}

	/** Every page, chapter by chapter. */
	public static List<Entry> entries() {
		return Collections.unmodifiableList(ENTRIES);
	}

	public static Entry entry(String id) {
		for (Entry entry : ENTRIES) if (entry.id().equals(id)) return entry;
		return null;
	}

	/** Every creature the Bestiary has a page for (Entry#sight: entity type ids). */
	public static Set<String> sights() {
		Set<String> sights = new HashSet<>();
		for (Entry entry : ENTRIES) if (entry.sight() != null) sights.add(entry.sight());
		return sights;
	}

	public static Chapter chapterOf(Entry entry) {
		for (Chapter chapter : CHAPTERS) if (chapter.id().equals(entry.chapter())) return chapter;
		return CHAPTERS.get(0);
	}

	/** Every chapter's title and every page's title and text, by key (for ModEnglishLangProvider). */
	public static Map<String, String> english() {
		Map<String, String> english = new LinkedHashMap<>();
		for (Chapter chapter : CHAPTERS) english.put(chapter.titleKey(), chapter.title());
		for (Entry entry : ENTRIES) {
			english.put(entry.titleKey(), entry.title());
			english.put(entry.textKey(), entry.text());
		}
		return english;
	}

	/** The keys a page's text names that aren't {@link #KEYS} (none, if it is written right). */
	public static Set<String> unknownKeys(String text) {
		Set<String> unknown = new HashSet<>();
		Matcher matcher = KEY.matcher(text);
		while (matcher.find()) if (!KEYS.contains(matcher.group(1))) unknown.add(matcher.group(1));
		return unknown;
	}

	// --- Pictures ---

	/**
	 * The pictures a page may hold ("@items ..."), and the diagrams (client CodexDiagrams: the map of the worlds and the rest). "@beast id"
	 * is a Bestiary page's creature (the mod's entity type): its likeness turning, what it is, and what it drops.
	 */
	public static final Set<String> PICTURES = Set.of("items", "brew", "craft", "diagram", "beast");
	public static final Set<String> DIAGRAMS = Set.of("worlds", "realms", "elements");

	/** The picture a line of a page is ("items", for "@items jade"), or null if it is words. */
	public static String pictureKind(String line) {
		if (!line.startsWith("@")) return null;
		int space = line.indexOf(' ');
		return space < 0 ? line.substring(1) : line.substring(1, space);
	}

	/** What a picture's line names after its kind, one word each. */
	public static List<String> pictureParts(String line) {
		int space = line.indexOf(' ');
		return space < 0 ? List.of() : List.of(line.substring(space + 1).strip().split("\\s+"));
	}

	/** A name a picture gives ("jade", "minecraft:bone_meal"), as an id: the mod's own unless it names another; null if it can't be one. */
	public static ResourceLocation pictureId(String name) {
		return ResourceLocation.tryParse(name.contains(":") ? name : DefyingTheHeavens.MOD_ID + ":" + name);
	}

	/** The item a picture's word names ("jade*4": four Jade), or null if there is no such item. */
	public static Item pictureItem(String word) {
		int star = word.indexOf('*');
		ResourceLocation id = pictureId(star < 0 ? word : word.substring(0, star));
		return id != null && BuiltInRegistries.ITEM.containsKey(id) ? BuiltInRegistries.ITEM.get(id) : null;
	}

	/** How many of its item a picture's word shows: 1, or the number after "*" (0 if that isn't one). */
	public static int pictureCount(String word) {
		int star = word.indexOf('*');
		if (star < 0) return 1;
		try {
			return Integer.parseInt(word.substring(star + 1));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	/** What is wrong with a page's pictures (nothing, if they are written right); a craft's recipe is the server's to know (CodexGameTests). */
	public static List<String> pictureProblems(String text) {
		List<String> problems = new ArrayList<>();
		for (String line : text.split("\n")) {
			String kind = pictureKind(line);
			if (kind == null) continue;
			List<String> parts = pictureParts(line);
			switch (kind) {
				case "diagram" -> {
					if (parts.size() != 1 || !DIAGRAMS.contains(parts.get(0))) problems.add("no such diagram: " + line);
				}
				case "craft" -> {
					if (parts.size() != 1 || pictureId(parts.get(0)) == null) problems.add("one recipe id: " + line);
				}
				case "beast" -> {
					ResourceLocation id = parts.size() == 1 ? pictureId(parts.get(0)) : null;
					if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) problems.add("no such creature: " + line);
				}
				case "brew" -> {
					Item item = parts.size() == 1 ? pictureItem(parts.get(0)) : null;
					if (item == null || AlchemyRecipes.forOutput(item) == null) problems.add("nothing brews it: " + line);
				}
				case "items" -> {
					if (parts.isEmpty()) problems.add("no items: " + line);
					for (String part : parts) {
						if (part.equals("+") || part.equals(">")) continue;
						int count = pictureCount(part);
						if (pictureItem(part) == null || count < 1 || count > 64) problems.add("no such item: " + part);
					}
				}
				default -> problems.add("no such picture: " + line);
			}
		}
		return problems;
	}

	// --- How the pages are written ---

	private static List<Entry> writing;
	private static String writingId;
	private static Hint writingHint;

	private static void chapter(String id, ItemLike icon, Hint hint, String title) {
		writing = new ArrayList<>();
		writingId = id;
		writingHint = hint;
		CHAPTERS.add(new Chapter(id, icon, hint, title, Collections.unmodifiableList(writing)));
	}

	/** A page of the chapter being written, with the chapter's hint; {@code unlocks} "a|b" (any one), or null for open. */
	private static void page(String id, ItemLike icon, String unlocks, String title, String text) {
		page(id, icon, unlocks, writingHint, title, text);
	}

	private static void page(String id, ItemLike icon, String unlocks, Hint hint, String title, String text) {
		add(new Entry(id, writingId, icon, unlocks == null ? List.of() : List.of(unlocks.split("\\|")), hint, title, text.strip(), null));
	}

	/** A Bestiary page: opened once its creature ({@code entity}, the mod's own) is seen, its picture first ("@beast"), then its words. */
	private static void creature(String entity, ItemLike icon, String title, String text) {
		add(new Entry("beast_" + entity, writingId, icon, List.of(), Hint.SIGHT, title, "@beast " + entity + "\n" + text.strip(),
				DefyingTheHeavens.MOD_ID + ":" + entity));
	}

	private static void add(Entry entry) {
		for (Entry other : ENTRIES) if (other.id().equals(entry.id())) throw new IllegalStateException("Two Codex pages are " + entry.id());
		writing.add(entry);
		ENTRIES.add(entry);
	}

	// The advancements that open pages (ModAdvancements' ids).
	private static final String QR = "cultivation/root", FB = "cultivation/foundation_building", CF = "cultivation/core_formation",
			NS = "cultivation/nascent_soul", HB = "cultivation/heavenly_being", FA = "cultivation/four_axis", DI = "cultivation/dao_integration",
			VS = "cultivation/void_shattering", SV = "cultivation/sacred_vessel", EN = "cultivation/entering_nirvana", TI = "cultivation/true_immortal";

	static {
		// ===================================================== First Steps =====================================================
		chapter("start", ModBlocks.MEDITATION_MAT, Hint.CULTIVATE, "First Steps");
		page("codex", Items.BOOK, null, "The Dao Codex", """
				This is your guide to cultivation. Press {codex} to open it at any time, or click Codex at the foot of the cultivation menu's \
				tabs.
				The Codex grows with you. Most pages are sealed at first and show only ???, with a hint of how to open them. Reach a new \
				realm, learn a new art or set foot in a new world, and the pages about it open. A toast tells you when that happens, and a \
				gold square marks every page you haven't read yet.
				Choose a chapter on the left, then a page from its list.""");
		page("mortal", Items.IRON_PICKAXE, null, "A Mortal Body", """
				Everyone begins as a mortal, with no qi, no cultivation and no abilities. Meditation does nothing yet.
				First you must temper your body through four stages: Mortal Low, Mid, High and Peak. Fighting, mining, sprinting and eating \
				all temper it, and so does eating spirit herbs raw. The cultivation menu ({menu}) shows your progress, and each stage makes \
				you a little stronger.
				At Mortal Peak your body is ready to have its meridians opened. (Demons are born with a demon core and start at Qi Refining \
				instead.)""");
		page("meridians", ModItems.MARROW_CLEANSING_ELIXIR, null, "Opening the Meridians", """
				At Mortal Peak, drink a Marrow Cleansing Elixir. It opens your meridians, and you begin cultivating at Qi Refining Early, \
				the first realm. The elixir only works at Mortal Peak.
				Brew it in an Alchemy Cauldron from Ginseng, a Honey Bottle and two Bone Meal.
				@brew marrow_cleansing_elixir
				Ginseng grows wild on the ground: right-click a plant to dig it up.""");
		page("cauldron", ModBlocks.ALCHEMY_CAULDRON, null, "The Alchemy Cauldron", """
				Pills are brewed, not crafted. Make an Alchemy Cauldron from a cauldron, two copper ingots and a gold ingot (the mod's \
				crafting recipes have their own tab in the recipe book).
				@craft alchemy_cauldron
				- Fill it with a water bucket.
				- Light a fire under it: fire, soul fire, a lit campfire, lava or a magma block.
				@items minecraft:flint_and_steel minecraft:campfire minecraft:soul_campfire minecraft:lava_bucket minecraft:magma_block
				- Right-click the cauldron with each ingredient, one at a time. An ingredient that fits no recipe is refused, so nothing is \
				wasted.
				Once the ingredients make a recipe, the water turns jade and brewing begins; when it finishes, the pill pops out. Right-click \
				with an empty hand to see what's inside, or sneak and right-click to take the ingredients back out. Each pill's tooltip lists \
				its ingredients.""");
		page("meditation", ModBlocks.MEDITATION_MAT, null, "Meditation", """
				Once you can cultivate, meditation is how you grow, but only with a method: without one it gathers nothing (see Methods and \
				Arts; any cultivator will teach you the basics). Press {meditate} (or the Meditate button on the Cultivation tab) and keep \
				still. Press it again, or move, to stop.
				Meditation draws the world's qi into your cultivation. Some places are much richer in qi than others, and meditation mats, \
				spirit pedestals, a spirit stone held in your hand and cultivator clothing all speed it up.
				Now and then your qi surges: you hear a chime, and a small game appears around the crosshair. Play it with {circulate} to \
				earn Qi Harmony, which speeds up your meditation for a while. If you ignore it, nothing is lost, but fail it badly and you \
				suffer a qi deviation.
				If you meditate long enough, your soul turns inward to your own Inner Realm.""");
		page("menu", ModItems.JADE, null, "The Cultivation Menu", """
				Press {menu} to open the cultivation menu. Its tabs:
				- Cultivation: your realm and stage, the cultivation bar, and the Meditate and Breakthrough buttons.
				- Stats: what your realm gives your body, and your stat points.
				- Abilities: the abilities you have awakened, each with its own switch.
				- Methods: each path's method and the one you practise, your scriptures and foundations.
				- Arts: the arts your scriptures and foundations have taught you.
				- Sect: your sect, once you belong to one.
				- Journal: what you have heard from cultivators, and the events of your own story.""");
		page("keys", Items.TRIPWIRE_HOOK, null, "Keys", """
				The mod's keys, all of which can be changed in Controls:
				- {menu}: the cultivation menu
				- {meditate}: start or stop meditating
				- {circulate}: circulate qi (for the qi surge games)
				- {abilities} (hold): the ability wheel
				- {quick}: use your selected ability
				- {spells} (hold): the art wheel
				- {cast}: cast your readied art
				- {codex}: the Dao Codex""");
		page("physique", ModItems.SPIRIT_GINSENG, null, "Your Physique", """
				Every cultivator is born with a physique. Yours was rolled when you first joined, announced in chat, and is shown on the \
				Stats tab.
				Its grade (Low, Mid, High, Supreme or Immortal) is your talent: the higher it is, the faster you cultivate and the fewer \
				years meditation costs you. Many physiques also have special gifts, and every physique has spiritual roots, which decide \
				which elements are yours: whose qi Qi Circulation draws on, whose scriptures you can learn and use, and whose ways you can \
				take up (see The Five Elements).
				Some bodies can't take certain methods at all: roots of fewer than five elements never cycle all five (Five Elements \
				Cycling) nor attune to every Dao field (Dao Field Attunement), and a way of one element wants its root (Spirit Herb Refining \
				wood, Turtle Breath water, Nirvana Rebirth fire, Vessel Nurturing metal); a Heaven Sacred Body takes no devilish way; a Blood Demon or Soul-Devouring Body none of the righteous rites, \
				shrines or the Judgement Hall's errand; a Heaven-Defying Body bows to no heaven (no rites, no shrines); a Nine Yang Body \
				takes none of the deepest yin; a Ghost Devil Body no rites. Each physique's description names them.
				The higher the grade, the rarer it is.""");
		page("bodies", Items.SKELETON_SKULL, null, "The Bodies of the Dead", """
				When a player or a cultivator dies, their body stays where they fell, and everything they carried stays with it instead of \
				scattering. Break the body to take it back: it spills everything it holds.
				A body is fresh for two minutes, then rots, and after five minutes only bones are left. Bones lie there until someone breaks \
				them, so what you carried waits for you, even while your soul is among the dead.
				- Right-click a body to see whose it was.
				- Right-click a fresh cultivator's body with a glass bottle to draw its blood, once: Cultivator's Blood of their realm. \
				Drawing it darkens your path.
				- The dead give off ghostly qi around them, more for a higher realm and less once they are bones, so a ghost cultivator can \
				cultivate beside them.
				- One practising Corpse Yin Refining draws a body's yin into the ghost path, with an empty hand (see Methods and Arts).
				- A projected soul, or one of the dead, can rise in a body and walk in it (see Possession).
				Experience still drops as it always has.""");

		// ================================================ The Way of Cultivation ================================================
		chapter("way", ModItems.CULTIVATION_PILL, Hint.CULTIVATE, "The Way of Cultivation");
		page("stages", Items.EXPERIENCE_BOTTLE, QR, "Realms and Stages", """
				Cultivation climbs through realms, and each realm has four stages: Early, Mid, Late and Grand Perfection. Meditation fills \
				the cultivation bar on the Cultivation tab.
				@diagram realms
				The ladder names each realm once you reach it, and shows where its qi is rich enough to cultivate it. Your own realm is \
				marked in gold.
				Below Nascent Soul, a full bar moves you up to the next stage automatically. Grand Perfection is a realm's peak: there the \
				bar stays full until you break through into the next realm. From Nascent Soul on, every new stage needs a breakthrough too.
				Each realm makes your body far stronger than the last, and many bring new abilities.
				Your qi is shown at the top left of the screen. Abilities, flight and arts use it up, and it refills as you gather qi.""");
		page("unrefined", ModItems.CULTIVATION_FRUIT, QR, "Unrefined Qi", """
				Cultivation Pills and Cultivation Fruit give cultivation, but not all at once. Their qi waits beside your cultivation bar, \
				unrefined, and meditating turns it into cultivation.
				Each pill or fruit you take makes the next one weaker for a while. This medicinal toxicity fades over time; the cultivation \
				menu and the tooltips show how much you have.
				While your bar is full at a realm's peak, or while your method has no volume of your realm, nothing is refined, but nothing \
				is lost either.""");
		page("breakthroughs", ModItems.FOUNDATION_PILL, QR, "Breakthroughs", """
				At a realm's Grand Perfection, once the bar is full, press Breakthrough on the Cultivation tab. Breaking into a new realm \
				needs:
				- for Foundation Building, a Foundation Pill eaten at the peak; for Core Formation, a Core Pill;
				- surviving a heavenly tribulation.
				No method is needed to break through, but without your method's volume of the new realm you gather nothing there until \
				you find one (see Methods and Arts), so look for it before you go. The Demon Path is the exception: it can't break \
				through at all without its race's blood of the realm ahead.
				The Cultivation tab tells you what is still missing. Realms after Core Formation need no pill, but some have other \
				requirements of their own.""");
		page("ritual", ModBlocks.HEAVEN_ALTAR, QR, "Ritual to the Heavens", """
				At Qi Refining Mid your bar fills up and stops: to go further, you need the heavens' permission to cultivate.
				- Craft a Heaven Altar (smooth stone, jade, a Low-Grade Spirit Stone and copper), place it under the open sky, and build \
				around it: a grander altar earns more favour.
				@craft heaven_altar
				- Right-click it and place your offerings in its ring. The dial shows your chance of success; richer offerings raise it.
				- Sneak and right-click it with an empty hand to begin, then kneel still until the heavens answer.
				If they stay silent, your offering is still used up, and you can try again from the next dawn. Granting it, the heavens also \
				teach you the first volume of their rites (see Heaven-Petitioning Rites).""");
		page("tribulations", Items.LIGHTNING_ROD, QR, "Tribulations", """
				Breaking into a new realm calls down a heavenly tribulation: a storm gathers over you and strikes you with lightning again \
				and again. From Nascent Soul on, every new stage brings one too.
				Survive every strike and the breakthrough succeeds. If the lightning kills you, you die and also drop back a stage.
				The higher the realm, the more strikes there are and the harder they hit. The first one is easy; after that, wear good \
				armour or cultivator clothing with Protection enchantments, and later bring potions as well. Keep your health high.""");
		page("breakthrough_films", Items.NETHER_STAR, NS, "Breakthrough Films", """
				Surviving the tribulation into Heavenly Being plays a film of your breakthrough: the storm opening over you, your soul \
				rising out of your body as light and burning to gold, the blast that clears the sky, and the land around you made new. \
				While it plays, the camera is the film's; your body stays seated where it was, kept safe from harm, and you get your \
				camera back when it ends.
				- The first time you reach it by a path you see the whole film, about a minute. After that (the realm reached again \
				after falling back) you see a short one of eighteen seconds, its strongest moments cut together, unless your settings \
				say otherwise.
				- Hold the sneak key (Left Shift unless you changed it) for a second to skip it.
				- Each later stage you reach within the realm is marked by a stage flourish instead, about six seconds long, with your \
				camera left to you: threads of light gather on you, a ring of gold pulses out from your feet, a short pillar of light \
				flashes up, gold strands flare round you, and the stage you reached shows at the top of your screen. It plays even with \
				films Off.
				- Everyone near you sees it too, from where they stand: the storm, the pillar of light, the blast and the renewal.
				- Its lights light the world round you as they burn: your face, the land and the trees round the pillar, and anyone \
				near. It is light the game draws; nothing in the world is changed. A stage flourish's pillar and strands light you too.
				- Under a roof or in a cave, the pillar blasts a shaft through the rock to the open sky as it strikes, about five blocks \
				wide. It never breaks protected ground, another sect's grounds, or what holds back water or lava. Chests and anything \
				else that holds things, and a barrier's walls, are left standing in the light. The gamerule breakthroughCarves turns it \
				off.
				- Where it plays changes it. Over water, ripples and rings run out across the water, and spray is thrown up round the \
				pillar's foot. In the Netherworld it burns in the ghost path's cold cyan and teal. Under the Upper Realm's jade sky its \
				storm takes a jade cast. In space, where there are no clouds, the pillar runs on up into the stars.
				- Your own settings are on the Hall's Settings tab, the last of its tabs, over the Codex: Breakthrough films Full, Short \
				(always the short one) or Off (a new stage's flourish still plays), Camera shake from none to full, Flashes Reduced \
				to soften the bright flashes, and Reduce motion to take out the sudden swings and the roll. Each takes hold at once, \
				and they're kept in config/defying-the-heavens-client.json.
				The other realms' films are still to come.""");
		page("lifespan", Items.CLOCK, null, "Lifespan", """
				Everyone ages: one year for every day of play, starting from age sixteen. A mortal lives a hundred years, and each realm you \
				reach adds more years, far more with every realm. The Stats tab shows your age and your lifespan.
				Time is life: meditating at a faster pace costs years, and so do some arts. Longevity Pills give some years back.
				When your years run out, the heavens send a storm to take your life. It only ends if you gain new years by breaking through \
				into a new realm. If you die during it, you lose everything you have cultivated.""");
		page("stat_points", Items.GOLDEN_APPLE, QR, "Stat Points", """
				Each stage you reach gives you stat points, and each new realm gives more. Spend them on the Stats tab's Stat Points page, \
				across six stats: Strength, Constitution, Agility, Endurance, Spirit and Insight.
				Stat points belong to you, not to one path: every path you walk shares them. If you fall back, the points you spent last are \
				taken back first.""");
		page("body_path", Items.ANVIL, null, "The Body Path", """
				A fourth path beside the heaven, ghost and Demon paths: the body tempered on its own, needing no qi at all.
				- Anyone whose mortal body has reached Peak can begin it, mortal or cultivator: press Begin Body on the Cultivation tab. \
				Shattered Meridians begin it by themselves at Peak.
				- Its realms stand beside the qi realms, four stages each: Copper Skin (beside Qi Refining), Iron Flesh, Steel Sinew, Jade \
				Bone, Silver Marrow, Golden Blood (beside Four Axis), Diamond Heart, the Star-Forged Body, the Heaven-Bone Body, the Undying \
				Body, and the Indestructible Body (beside True Immortal); then up the ladder, the Earth-Bearing Body (beside Earth \
				Immortal), the Sky-Pillar Body, the Imperishable Gold Body, the Primordial Saint Body, the Chaos-Tempered Body, and the \
				Body of Heaven and Earth (beside Heavenly Lord).
				- With it drawn in (the Cultivation tab's Path button), meditation circulates your blood instead of any qi, and your deeds \
				temper it, meditating or not: charged blows, harm you take, foes you slay (more the stronger they are), stone and ore you \
				mine, ground you sprint. A hard fight tempers it faster than sitting still. That is Body Tempering, its own method; it has \
				others too (see Body Methods).
				- Its gates are the other paths': the heavens' lightning at every Grand Perfection and at every stage from Jade Bone on, the \
				lower realms' cap, and the axes of virtue at Golden Blood.
				- Its way up the worlds: Cloud-Treading Steps (Silver Marrow) carry the body up the Spatial Gap into the Upper Realm. A \
				Diamond Heart rides a Void Breach up into the Great Void, a Star-Forged Body tears one itself with Comet Charge, and an \
				Undying Body passes the Immortal Gate, the climb's pressure weighed by its body.
				- Past the Indestructible Body, as on every path: each breakthrough is made only in the Immortal Realm and wants a total of \
				levels of the Laws (see The Laws). An Indestructible Body is an immortal to them: it comprehends the Laws by meditating in \
				the Immortal Realm and from Dao Fragments (the greater Laws from the Imperishable Gold Body), the Law of Time readies its \
				techniques sooner, and Life and Death mends it more. The Five Decays come for it too, and a judgement that strikes it down \
				costs a stage of the body. It has no immortal essence, so no Law domain.
				Where it is your mightiest path, it gives your body: half again as strong as its rank in health, armour and blows. It gives \
				no qi and none of the qi realms' abilities, but techniques of its own as it climbs (see Body Techniques), and its realms add \
				their years to your life as any path's do.
				Others weigh you by your body, a mortal's too: a cultivator's Realm Suppress presses you only if they stand above your \
				body's realm. Those who read realms by qi alone (how people address you, a sect's titles) still see no cultivator in you, \
				though a body cultivator knows a body for what it is (see Body Cultivators).""");
		page("body_techniques", Items.IRON_INGOT, null, "Body Techniques", """
				The Body Path's own techniques, one awakened as your body reaches each realm. Put them on your ability wheel (the Abilities \
				tab) like any ability; a mortal on the Body Path wields them too.
				They spend vigor, your body's own pool (the bronze bar under your health): 100 at Copper Skin and 10 more for each realm \
				after it, 200 at the Indestructible Body and 260 at the Body of Heaven and Earth. Eating fills it, a steak about a quarter of it; rest refills a hundredth of it a \
				second once you've neither struck nor been struck for 5 seconds and aren't sprinting, three times as fast meditating. Every \
				technique leaves you a little hungrier too.
				- Copper Skin, Iron Skin: for 8 seconds blows harm you far less (more the higher your body) and nothing knocks you back.
				- Iron Flesh, Mountain Stomp: every foe around you is struck with your own strength, flung back and slowed.
				- Steel Sinew, Ground-Splitting Leap: a great leap where you look, safe from the fall, with a shockwave where you land.
				- Jade Bone, Thousand-Pound Fist: your next blow of the hand strikes three times as hard or more and hurls its foe away.
				- Silver Marrow, Blood Frenzy: switched on, you strike harder and move faster while it burns your vigor.
				- Silver Marrow, Cloud-Treading Steps: switched on, you stride on the air as on clouds (double-tap jump), two thirds as \
				fast as Qi Flight, for 2 vigor a second aloft. Vigor doesn't refill in the air (eating still fills it), and the clouds give \
				way when it runs dry.
				- Golden Blood, Golden Body: for a few seconds every blow is turned aside. A tribulation's lightning still strikes.
				- Diamond Heart, Diamond Will: for 10 seconds nothing harmful takes hold of you, nothing knocks you back, and no one's \
				Realm Suppress weighs on you.
				- Star-Forged Body, Comet Charge: you hurl yourself a dozen blocks along the ground, striking every foe you pass through. \
				High in the Jade Firmament's sky it tears a Void Breach open before you instead.
				- Heaven-Bone Body, Rebounding Bones: for a while half of every blow you take strikes back at whoever dealt it.
				- Undying Body, Flesh Reborn: almost a third of your health back at once, fire and harm gone, and half more over 10 seconds.
				- Indestructible Body, Heaven-Shattering Fist: one colossal blow strikes every foe in a wide cone before you and hurls it \
				away.
				- Earth-Bearing Body, Earthshaker: the earth heaves out round you in three rings, fifteen blocks out; every foe they pass \
				under is struck and tossed into the air.
				- Sky-Pillar Body, Sky-Pillar Strike: you spring up into the sky and come slamming down where you look, up to 24 blocks \
				off, striking all round where you land.
				- Imperishable Gold Body, Imperishable Gold: for 8 seconds no blow and no harmful effect touches you; as it ends, all it \
				turned aside bursts out on those near you.
				- Primordial Saint Body, Primordial Roar: every foe within 16 blocks loses its wards and stands stunned for 3 seconds.
				- Chaos-Tempered Body, Myriad Fists: ten blows in two seconds before you, the last hurling its foes far.
				- Body of Heaven and Earth, Dharma Body of Heaven and Earth: for 20 seconds your own body stands behind you, thirty \
				blocks of gold; its fist comes down out of the sky where yours lands, and it stamps its foot when you stomp.
				Each grows with your body's realm: wider, harder, longer. The Abilities tab shows its numbers at yours.""");
		page("body_methods", Items.CAULDRON, null, "Body Methods", """
				Body Tempering is the Body Path's own method, but not its only one. Four more are learned from Method Manuals (see Method \
				Manuals), and like every method, the one you practise is the only one that tempers: meditation and the deeds of Body \
				Tempering count only under Body Tempering. Each needs the Body Path drawn in, and costs a twelfth of the years, your talent \
				counting by its square root.
				- Medicinal Bath (Copper Skin to Silver Marrow): steep a water cauldron by right-clicking it with spirit herbs, each a minute \
				of soaking at its own strength (the strongest soaked first), then stand in it. It tempers at twice your meditation's pace, \
				more for herbs older than your realm.
				- Beast Blood Bathing (Copper Skin to Jade Bone): a demon beast that dies spills a pool of its blood for a minute. Stand in \
				it to temper at three times your meditation's pace, more for a beast above your realm, less below.
				- Weighted Training (Copper Skin to Jade Bone): wear heavy armour and move. Every block you walk, run, swim or climb \
				tempers, more the heavier the armour; without armour, nothing. In water only swimming counts: a current carries you for \
				nothing.
				- Hundred Battles (Iron Flesh to Silver Marrow): spar with cultivators. Every blow traded tempers, more against a stronger \
				partner, and winning is worth a minute more.
				Switching methods costs the stages of your realm, never the realm, as on every path.""");
		page("body_cultivators", Items.IRON_BARS, null, "Body Cultivators", """
				Not every cultivator you meet walks a qi path. About one wandering cultivator in five, in the lower realms and the Upper \
				Realm, tempers the body instead; and now and then a whole new sect does, a body sect, with a name like the Iron Bone Hall \
				or the Vajra Fist Gate.
				- Their realms are the Body Path's (Steel Sinew, Jade Bone and the rest), and their bodies are half again as strong as a \
				qi cultivator's of the same rank: more health and armour, harder blows.
				- They have no qi: no spells, no flight, no Realm Suppress, no consciousness domain. A foe up in the air is out of their reach.
				- In a fight they use the body's techniques of their realm: Iron Skin or Golden Body under blows, Diamond Will when harried \
				or pressed, a leap or a Comet Charge to close in, Mountain Stomp when crowded, the Thousand-Pound Fist up close, Blood \
				Frenzy in a long fight, Flesh Reborn when low, and at the Indestructible Body the Heaven-Shattering Fist.
				- They are warmer to anyone on the Body Path, and call them by their body's realm where other cultivators see a mortal. \
				They spar as any cultivator does (good for Hundred Battles), sell the manual of the body method they follow, and now and \
				then drop it when struck down.
				- A body sect's library and master's hall keep body method manuals instead of scriptures' Art Manuals, its exchange \
				sells them instead of spell manuals, and it takes only disciples who walk the Body Path, mortal or not.""");
		page("obsession", Items.HEART_OF_THE_SEA, NS, "Name Your Obsession", """
				Before the tribulation from Nascent Soul into Heavenly Being, the heavens ask what your heart cannot let go of: Longevity, \
				Fortune, Merit or Enlightenment.
				Each gives its own boon, and at Four Axis it makes the axis of the same name faster to fill. You can only choose once, so \
				read them all before you face the tribulation.""");
		page("four_axes", Items.COMPASS, FA, "The Four Axes", """
				Four Axis isn't climbed on qi alone. Each of its stages has an axis of virtue, and you can't break out of that stage until \
				its axis is complete:
				- Early, the Axis of Longevity: heal the sick and fading, and accept the years they can spare.
				- Mid, the Axis of Fortune: bring people the goods they lack, and share in their fortune.
				- Late, the Axis of Merit: slay whatever preys on the people.
				- Grand Perfection, the Axis of Enlightenment: help lesser cultivators break through their bottlenecks.
				These wishes come from the settlers on the Astral Realm's worlds: ask a settler about their wish.
				The axes are everyone's method at Four Axis, on every path: no method has a volume of this realm, and meditation fills \
				nothing here. Each stage's bar shows how far its axis is filled, and once the axis is complete, its tribulation waits.""");

		// ====================================================== The Realms ======================================================
		chapter("realms", ModItems.FOUNDATION_PILL, Hint.CULTIVATE, "The Realms");
		page("qi_refining", ModItems.QI_GATHERING_PILL, QR, "Qi Refining", """
				The first realm: your meridians are open, and qi flows through them.
				- Learn a heaven scripture, then meditate: without one you gather nothing. Any cultivator will teach you the basics (see \
				Methods and Arts).
				- At Qi Refining Mid, perform the Ritual to the Heavens.
				- You already have your consciousness domain, Realm Suppress, Burn Lifespan and the Inner Realm (see Abilities).
				To break through at Grand Perfection, you need a Foundation Pill (brewed from Ginseng, Lingzhi, Spirit Ginseng and Jade), \
				and to survive a weak tribulation. Find a Foundation Building scripture as well, or you will gather nothing there.
				@brew foundation_pill""");
		page("foundation_building", ModItems.FOUNDATION_PILL, FB, "Foundation Building", """
				Your foundation is laid. Your qi now sustains you, so you no longer get hungry. Hold a sword and you can ride it through the \
				air (Sword Flight).
				To break through, you need a Core Pill (Spirit Ginseng, Spirit Lotus, a Cultivation Fruit and Blaze Powder), and to survive \
				a tribulation that calls for armour; and a Core Formation scripture, to gather anything there.
				@brew core_pill""");
		page("core_formation", ModItems.CORE_PILL, CF, "Core Formation", """
				Your qi condenses into a golden core. You can fly on your qi (Qi Flight, with Meteor Flight as its fast mode), see the qi of \
				the world (Qi Sense), and you float while you meditate. Your core is also a last resort (Core Detonation).
				To break through, you need to survive a harder tribulation (and a Nascent Soul scripture, to gather anything there). From \
				here on, no pill is needed.""");
		page("nascent_soul", ModItems.SPIRIT_LOTUS, NS, "Nascent Soul", """
				A soul is born inside your core. It can leave your body (Soul Projection) and take over another body (Possession), and from \
				this realm you can learn techniques (see Methods and Arts). Fly high enough and you can rise beyond the sky itself.
				From Nascent Soul on, every stage needs a breakthrough with its own tribulation. Before you leave this realm, the heavens \
				will ask you to name your obsession.""");
		page("heavenly_being", ModItems.SPIRIT_DEW, HB, "Heavenly Being", """
				You rise above the mortal world, and can tear space itself open (Spatial Tear).
				This is as high as anyone can climb in the lower realms: you can only break through to Four Axis above them, in the Jade \
				Firmament (see Worlds Beyond).""");
		page("four_axis", ModItems.JADE, FA, "Four Axis", """
				You stand upon the four axes of heaven and earth. Each stage of this realm has an axis of virtue to complete (see The Four \
				Axes, in The Way of Cultivation), filled by granting the wishes of the lower realms' people.
				No method has a volume of this realm: your axes are your method here, and they alone fill your stages, on every path. In the \
				lower realms your strength is capped at Heavenly Being's.""");
		page("dao_integration", ModItems.TECHNIQUE_MANUAL, DI, "Dao Integration", """
				You become one with the Dao, and your might doubles again. Its scriptures are rare: only the few cultivators of this realm, \
				and the libraries of the Jade Firmament's greatest sects, keep them.
				In the lower realms your strength is still capped at Heavenly Being's.""");
		page("void_shattering", Items.ENDER_EYE, VS, "Void Shattering", """
				You shatter the void: the lower realms no longer hold you back, and you keep your full strength everywhere.
				- Tear space high in the Jade Firmament's sky to open a Void Breach into the Great Void (see Worlds Beyond).
				- Take a title of your own on the Cultivation tab; it is announced to the whole world.
				Cultivating this realm needs the Great Void's dense qi: anywhere else it is many times slower.""");
		page("sacred_vessel", ModItems.NINE_PROVINCES_DING, SV, "Sacred Vessel", """
				You temper yourself into a vessel for the heavens' power. The Patriarchs of the Holy Lands and the Sovereigns of the Demon \
				Palaces are of this realm, and few others in the world.
				Its scriptures are among the rarest of all: look for them in the Great Void and in the Jade Firmament's most wondrous lands.""");
		page("entering_nirvana", Items.TOTEM_OF_UNDYING, EN, "Entering Nirvana", """
				Burn, and be reborn from the ashes. Cultivators of this realm gather on the Shore of Nirvana in the Great Void, waiting for \
				the Immortal Gate to open.
				The Gate's passage crushes all but the strongest: attempt it at Grand Perfection, well armoured and with healing at hand.""");
		page("true_immortal", ModItems.IMMORTAL_JADE, TI, "True Immortal", """
				Immortality: your years have no end. From now on you can only break through in the Immortal Realm, and no method can take \
				you higher: the Laws do (see Laws and Immortality).
				Your immortal essence only fills in the Immortal Realm. And every ten days, the Five Decays come for you.""");
		page("beyond", ModItems.OCHRE_HUANGJING, TI, "Past True Immortal", """
				The ladder continues: Earth Immortal, Heaven Immortal, Golden Immortal, Taiyi Golden Immortal, Profound Sovereign and, at \
				the summit of the Dao, Heavenly Lord.
				Each realm is twice as mighty as the one before, and each needs more total levels of the Laws. No Heavenly Lord walks any \
				world.""");

		// ==================================================== Methods and Arts ====================================================
		chapter("methods", ModItems.METHOD_MANUAL, Hint.STUDY, "Methods and Arts");
		page("cultivation_methods", ModItems.METHOD_MANUAL, QR, "Methods: How You Cultivate", """
				A method is how you cultivate, and without one you can't cultivate at all: your meditation gathers nothing.
				A method comes in volumes, one for each realm. Without the volume of the realm you stand in, you gather nothing there. You \
				can still break through into a realm whose volume you lack (all but the Demon Path), but you will gather nothing in it until \
				you find one.
				Each path has its own method:
				- The heaven path's is Qi Circulation. Its volumes come from its own Method Manuals, from steles and from cultivators who \
				teach it.
				- The ghost path's is Netherworld Breathing, learned the same way; death teaches every soul its first volume.
				- The Demon Path's is Bloodline Purification. Your blood is its volume: every realm you reach has one, and the race's blood \
				of the realm ahead is also the only way through its breakthrough.
				- The Body Path's is Body Tempering. The body is its own volume, every realm of it (see The Body Path).
				At Four Axis no method has a volume: the four axes are everyone's method there (see The Four Axes).
				Your first method is guaranteed: any living cultivator will teach a beginner the basics (talk to them), the dead are taught \
				Netherworld Breathing as they die, and a demon's blood is its own.
				Each path has other methods too, learned from Method Manuals, and many of them gather in their own way rather than by \
				meditation. You practise one method a path at a time, chosen on the Methods tab (see Switching Methods).""");
		page("switching_methods", ModItems.METHOD_MANUAL, QR, "Switching Methods", """
				The Methods tab lists every method you know under its path (the Demon Path has a page of its own), and marks the one you \
				practise.
				- Press Practise beside another to switch to it. A switch re-lays the path's foundation: the path falls back to its realm's \
				Early, and its cultivation in this realm is lost. Your realm is never lost. You are asked to confirm first.
				- At Four Axis, and before a path has begun, switching costs nothing: the four axes are your method there, and the method \
				you choose waits for the realm beyond.
				- Carrying on with the same method into the next realm costs nothing: you only need its next volume.
				If the method you practise has no volume of your realm, or doesn't gather by meditation, meditation gathers nothing on that \
				path, and you are told why.""");
		page("method_manuals", ModItems.METHOD_MANUAL, QR, "Method Manuals", """
				Every method is learned from a Method Manual. Right-click one to read it: it teaches the method's volumes from its first \
				realm up to the realm it is written to, and isn't used up.
				- Qi Circulation's are in every sect's library, and cultivators sell and drop them with their scriptures; Netherworld \
				Breathing's the ghosts keep with their foundations.
				- The vanilla world's chests hold them too: dungeons, mineshafts, temples, shipwrecks and ruins the lower realms', \
				strongholds, mansions, ancient cities, bastions and fortresses deeper ones, end cities the deepest.
				- Steles each hold one method as well (see Steles).
				- Some bodies can't take certain methods at all (see Your Physique).
				- Sect libraries and masters' halls keep them: righteous and neutral sects the heaven path's ways (the rites, Turtle \
				Breath, Five Elements Cycling, Spirit Beast Bond, Spirit Herb Refining, Clone Seclusion, the realms' own ways; Incense and \
				Faith the righteous, Ancestral Incense the neutral) and the Judgement Hall's errand, devilish sects the ghost path's darker \
				ways (Borrowed Life among them) and Turtle Breath, demon clans the Demon Path's. The Body Path's ways too (see Body \
				Methods): the Medicinal Bath, Weighted Training and Hundred Battles in righteous sects, all four in neutral ones, Beast Blood \
				Bathing and Weighted Training in devilish ones. The higher a sect, the higher its manuals. The dead can read them too, and a \
				mortal on the Body Path can read the body's.
				- The Great Void's Holy Lands and Demon Palaces keep manuals as deep as Entering Nirvana, its ways among them; the ancients' \
				vaults in the Fallen Holy Land keep those ways too. True Immortal's volumes are the Immortal Realm's alone: its sects keep \
				manuals of Entering Nirvana and True Immortal, the Celestial Court's Quartermaster sells one way's True Immortal volume each \
				day to Captains, and the Fallen Immortal's Tomb keeps the ways that begin there.
				- A Demon Path manual teaches its whole method at once, since your blood is its volume. You need a demon core to take one \
				up.
				- The dead can't learn the heaven path's.
				Two methods are never written down: Thunder Tempering is born with the Heavenly Thunder Body, and the heavens themselves \
				teach the first volume of their rites when they grant your Ritual to the Heavens.""");
		page("method_talent", Items.EXPERIENCE_BOTTLE, QR, "Methods and Talent", """
				Every gain costs years of your life (see Lifespan), and your talent divides those years: a genius pays a sliver of what a \
				common talent pays. How much of your talent counts depends on the method:
				- In full: the orthodox methods, Turtle Breath and Immortal Essence Refining, the road of the gifted.
				- By its square root: most of the methods that gather in their own way, and the places' meditations.
				- Not at all: the rites, the shrines' worship, and the ways of a single deed (Haunting, the Soul River Feast, Heart Demon \
				Tempering, Nirvana Rebirth, Rift Haunting, Bloodline Nirvana).
				Each method also costs its own share of the years. The unorthodox ways cost far fewer than the orthodox, each at a price of \
				its own (offerings, lightning, enemies, blood and cores, a place you must go to), and on them a low talent can climb a \
				realm or two past where Qi Circulation would leave it. But for anyone with real talent and every aid, Qi Circulation still \
				goes furthest.""");
		page("heaven_rites", ModBlocks.HEAVEN_ALTAR, QR, "Heaven-Petitioning Rites", """
				A heaven path method that gathers nothing by meditation. Instead you petition the heavens at a Heaven Altar, as you made \
				the Ritual to the Heavens: offerings in its ring, then sneak and right-click it with an empty hand, and kneel still.
				- Only at dawn, on a night of the full moon, or in a thunderstorm.
				- One rite an altar a day, whatever the answer.
				- The offering it wants grows nine times with each realm: a Proper offering at Qi Refining is a poor one at Foundation \
				Building.
				- The heavens hear the virtuous more often, and the devilish less.
				Granted, a rite is a quarter of your stage. Refused, the heavens rebuke you with lightning. Its first volume is taught when \
				the heavens grant your Ritual to the Heavens; the rest, up to Heavenly Being, are in Method Manuals. Talent counts for \
				nothing on it, and its years are a sixteenth.""");
		page("turtle_breath", Items.SCUTE, FB, "Turtle Breath", """
				A heaven path method of deep seclusion, from Foundation Building to Sacred Vessel. It gathers only in your Inner Realm, or \
				shut away where no light of the sky reaches you, with walls and a roof within six blocks of you on every side.
				It gathers at half Qi Circulation's pace, but costs only a third of the years, and that third is all it saves: mats, \
				pedestals, clothes, a stone in hand and the Inner Realm save it nothing more (though they still speed it), only denser qi \
				does. A gathering formation doesn't help it.
				For the talented without every aid it stretches their years far; a low talent with every aid does as well on Qi \
				Circulation.
				It is a way of water: it wants a water root.""");
		page("thunder_tempering", Items.LIGHTNING_ROD, CF, "Thunder Tempering", """
				The Heavenly Thunder Body's own method, from Core Formation to True Immortal: known from birth, learned by no one else, \
				and practised only if you choose it on the Methods tab.
				Meditating under the open sky, you call the heavens' lightning down on yourself: a strike every thirty seconds, every ten \
				in a thunderstorm. Each strike is real, taking about a seventh of your health, and one that finds you too weak kills you. \
				Each wins what a minute of meditation would, half again in a storm; meditation gathers nothing else on it.
				Talent counts by its square root, and its years are a twelfth.""");
		page("corpse_yin", Items.SKELETON_SKULL, "springs/ghost_path", Hint.DEAD, "Corpse Yin Refining", """
				A ghost path method, from Qi Refining to Heavenly Being, that gathers nothing by meditation: you draw the yin out of the \
				bodies of the dead instead. Right-click a body with an empty hand; each body gives up its yin once.
				- The mightier the dead against your ghost path, the more: twice as much for each realm above yours, half for each below, \
				at most half a stage.
				- A fresh body gives the most, a rotting one less, bones least, and a mortal's next to nothing.
				Its price: every draw darkens your path and fills a living body with yin, and if the dead belonged to a sect, its people \
				who see you turn on you. Talent counts by its square root.
				Devilish cultivators drain the dead too: when a fight is over, they go to the fresh bodies near them and draw the yin out \
				where all can see, and a drained body has none left for you.""");
		page("demon_methods", ModItems.DEMON_CORE, "sects/bloodline", Hint.BLOOD, "The Blood's Other Ways", """
				Beside Bloodline Purification, the Demon Path has methods of its own, each learned whole from its Method Manual (Beast \
				Deity Worship is in Shrines and Incense, the later realms' in The Ancestors' Ways). These three:
				- Kin Blood Hoarding (Qi Refining to Sacred Vessel): drink your own race's blood, even blood you already hold. A phial is \
				a fifth of your stage, twice as much for each realm the blood stands above your path, at most three quarters.
				- Core Devouring (Foundation Building to Entering Nirvana): eat demon cores. Each is a share of your stage by its realm \
				against yours. A core of another element than your race's taints your blood: every gain on the path is that much smaller \
				until Bloodline Purification's meditation cleanses it.
				- Territorial Dominion (Qi Refining to Core Formation): mark a territory where you stand with a phial of your own race's \
				blood (Mark Territory, on the Methods tab's Demon Path page) and meditate within it, at half again Bloodline \
				Purification's pace for a third of its years. Outside it you gather nothing. While you meditate there, a wild beast of \
				your realm comes to challenge you every few minutes: die in your territory, or leave it while a challenger lives, and it \
				is lost.
				The first two gather nothing by meditation. Talent counts by its square root on all three.""");
		page("five_elements_cycling", Items.BLAZE_POWDER, QR, "Five Elements Cycling", """
				A heaven path method, from Qi Refining to Entering Nirvana, that gathers nothing by meditation. You take the five elements \
				into yourself instead, one offering at a time, in the order each gives rise to the next: wood feeds fire, fire leaves earth, \
				earth bears metal, metal gathers water, and water nourishes wood again.
				@items minecraft:oak_sapling > minecraft:blaze_powder > minecraft:clay_ball > minecraft:iron_ingot > minecraft:water_bucket
				Sneak and use an offering into the air (not at a block) to take it in. Begin with any element you like.
				- Wood: saplings, logs, sticks and herbs. Fire: blaze powder and rods, coal, charcoal, fire charges and magma cream. Earth: \
				clay, bricks and dirt. Metal: iron, gold and copper ingots and nuggets. Water: a water bucket, prismarine and snowballs. A \
				demon core of one of the five elements is an offering of its element too.
				- When the fifth closes the cycle, each offering is worth a tenth of your stage at your own realm, twice as much for each \
				realm it stands above yours (at most two), half for each below. Mortal things stand at Qi Refining, a herb at Foundation \
				Building and higher with its age, a demon core at its own realm. While you practise it, an offering's tooltip says where \
				it stands.
				- Then the elements circulate in you for two minutes before another cycle can begin.
				- An element out of its order is a qi deviation: the cycle is lost, your qi is shaken, and a twentieth of your stage goes \
				with it. The same element twice is only refused.
				Talent counts by its square root, and its years are a twelfth. It wants roots of all five elements.""");
		page("shrines", ModBlocks.SHRINE, QR, "Shrines and Incense", """
				Three methods gather by a shrine to yourself instead of by meditation, each with its own look:
				- Incense and Faith (heaven path, Foundation Building to True Immortal): a jade statue.
				- Ancestral Incense (ghost path, Qi Refining to True Immortal): an ancestral tablet.
				- Beast Deity Worship (Demon Path, Core Formation to True Immortal): a beast idol, prayed to by mortals only.
				@craft shrine
				Set one down where people gather (a village, a sect, a city). Every half minute those about it pray: a villager a little, a \
				cultivator far more. Others may burn incense there. Their faith flows to you every minute while you practise the method, \
				more for stronger worshippers.
				@craft incense
				Once a day your worshippers ask something of you; right-click the shrine with it to answer, and their devotion rises. Leave \
				it unanswered and it falls. Right-click your shrine to see its faith and what they ask. A shrine broken by another's hand, \
				or blown apart, wounds you.""");
		page("spirit_beast_bond", Items.LEAD, CF, "Spirit Beast Bond", """
				A heaven path method, from Core Formation to True Immortal. Subdue a wild demon beast (bring it down to a quarter of its \
				health, one of no higher rank than yours, never an elder) and right-click it with an empty hand to bind it. One at a time.
				Bound, it follows you, fights whoever hurts you or whom you strike, and never turns on you. You grow as it grows:
				- Feed it demon cores (right-click it holding one): each is a share of your stage by its realm, and a core of its rank or \
				above raises it a stage, toward yours.
				- Each cultivator or beast it slays is a share of your stage too.
				If it dies, the realm's progress it carried goes with it: you fall back to your realm's Early.
				Ride it: right-click your own beast with an empty hand to climb on its back, and sneak to get off. It must be big enough to \
				carry you (about a block wide): boars, tigers, bears, rhinos, antelopes, crocodiles, turtles, pythons, frost apes, rocs and \
				flood dragons from the start; wolves, foxes, hawks, vipers and monkeys once they have grown a few stages, since a beast grows \
				a little larger with every stage.
				- On the ground it runs at its kind's pace, and Space jumps. In water it swims along the top, a crocodile, turtle or flood \
				dragon swiftest.
				- A roc (or a grown hawk) flies: forward goes where you look, so look down to come down, and Space climbs. It flies only \
				where you could fly yourself: not under the Weak Water's weight or a Killing Formation's, and in a secret realm only if you \
				fly freely there.
				- While you ride it, it fights nothing of its own accord. Get off, and it fights for you again. If it dies under you, the \
				bond's loss is yours as ever.
				- Fight from the saddle: look at a foe and press B (Saddle Strike), and your beast strikes it with its own move, as hard \
				as its wild kin. A tiger pounces, a boar, antelope or rhino charges, a roc dives and a hawk swoops, a frost ape or bear \
				slams the ground round it, a fox breathes fire, a python coils, a fire monkey throws a burning stone and a flood dragon \
				a jet of water; wolves, vipers, crocodiles and turtles lunge and bite. Each move needs its own rest before the next.""");
		page("court_of_the_dead", Items.GOLDEN_HELMET, "springs/ghost_path", Hint.DEAD, "Court of the Dead", """
				A Ghost King's method, from Core Formation to True Immortal. Stand at the throne of a ghost palace whose king has been slain, \
				and after a few seconds the palace is yours: its retainers become your subjects and turn on you no more.
				While you hold court within your palace, each subject brings you tribute every minute, the stronger the more.
				Born again, or no longer a Ghost King, you give the throne up.""");
		page("soul_river_feast", ModItems.NETHERWORLD_LOTUS, "springs/ghost_path", Hint.DEAD, "Soul River Feast", """
				A ghost path method, from Foundation Building to Sacred Vessel. Travelling the Soul River, you see the souls it carries \
				drift past; press {circulate} to seize the nearest and feed on it.
				The river carries the common dead, mostly far below you. A soul above you fights back: it tears at you, breaks free half the \
				time, and in the struggle the river may take a memory, a quarter of your ghost path's stage.""");
		page("haunting", Items.SOUL_LANTERN, "springs/ghost_path", Hint.DEAD, "Haunting", """
				A method of the dead, from Qi Refining to Nascent Soul. Practising it, you may go down the Soul River as a Ghost King may, \
				and come out among the living where you died. You still touch nothing.
				By night the villagers about you take fright, and their fear feeds you; by day the light drives you back to the Ghost Gate.
				A village haunted too often sends for an exorcist, whose rite burns you while you stay near, and in the end its people flee \
				for good.""");
		page("realm_ways", ModItems.NINE_PROVINCES_DING, NS, "Ways of One Realm", """
				Some heaven path methods have a single volume: each is the way of its own realm, for those whose talent would not carry \
				them so far on Qi Circulation.
				- Heart Demon Tempering (Nascent Soul): meditate until you turn inward, and your heart demon comes for you again and \
				again, every twenty to thirty seconds. Each one slain is a tenth of your stage; each defeat costs a tenth, besides \
				throwing you back to your body.
				- Dao Field Attunement (Dao Integration): meditation in the Great Void's Dao field of your stage (wood for Early, fire for \
				Mid, earth for Late, metal or water for Grand Perfection), twice as fast there and nothing anywhere else. It wants roots \
				of all five elements.
				- Rift Walking (Void Shattering): each Void Breach you climb through into the Great Void is a tenth of your stage, each \
				bolt of a Spatial Gap storm you live through a twentieth.
				- Vessel Nurturing (Sacred Vessel): use a Sacred Vessel while sneaking to pour half your qi pool into it, and draw back a \
				tenth of your stage. It rests half a minute after, and one time in twenty the relic cracks and is gone. It wants a metal \
				root.
				- Nirvana Rebirth (Entering Nirvana): struck down on the Shore of Nirvana, three times in four you rise again from your \
				ashes, whole, with half a stage won. The fourth time you die. The void beyond the shore, and a tribulation's lightning, \
				are no deaths you rise from. It wants a fire root.
				- Immortal Essence Refining (True Immortal): meditation in the Immortal Realm that burns a sixtieth of your essence pool \
				a second for twice the gain; with no essence left, nothing.
				None of them is kept past its realm: carry on with another method in the next.""");
		page("dead_later_ways", Items.SOUL_CAMPFIRE, "springs/ghost_path", Hint.DEAD, "The Dead's Later Ways", """
				The ghost path's methods of its higher realms:
				- Yellow Springs Immersion (Nascent Soul to Heavenly Being): soak in the waters of the Yellow Springs, the Netherworld's \
				golden riverlands. Each second in them is a share of your stage, a little less in each realm past Nascent Soul. Their \
				waters are Meng Po's own: each minute you soak, one time in ten, a memory is forgotten, a quarter of your ghost path's stage.
				- Judgement Hall Service (Heavenly Being to Dao Integration): right-click a wandering ghost while sneaking and it follows \
				you (two at once at most; again, and you let it go). Bring it within eight blocks of the Wheel of Reincarnation at the \
				Ghost Gate and it passes on, a share of your stage. Left far behind, it wanders off.
				- Rift Haunting (Void Shattering): near a rift in space (a spatial rift, the Yellow Springs' rift, a Spatial Tear), the \
				souls lost between the worlds slip out to you every twenty seconds or so. Press {circulate} to seize the nearest, as on \
				the Soul River.
				- Soul Furnace Refining (Entering Nirvana): meditation in your own ghost fire. Each second burns hotter, its gain and its \
				harm growing together, up to a fifth of your health a second. Stand up to end it; run out of health and the furnace \
				breaks, the stage's cultivation burnt away, and you scatter (the living die).
				- Ten Thousand Ghosts Union (True Immortal): a devilish way. Every ghost you slay by your own hand is taken in: a Hungry \
				Ghost a little, one of the dead's cultivators more. Each one darkens your path.""");
		page("ancestors_ways", Items.BONE_BLOCK, "sects/bloodline", Hint.BLOOD, "The Ancestors' Ways", """
				The Demon Path's methods of its higher realms, each learned whole from its Method Manual:
				- Ancestral Communion (Nascent Soul to Heavenly Being): meditation among the primeval dragon's bones in the Primeval \
				Beast Graveyard (four bone blocks within eight of you), three times as fast as Bloodline Purification, and nothing \
				anywhere else. The graveyard stands open only twenty minutes in six years.
				- Bloodline Nirvana (Entering Nirvana): drink your own race's blood of Entering Nirvana or above, even blood you already \
				hold. Seven times in ten your blood burns down and is reborn: any taint burnt out of it, and half a stage won. Otherwise \
				it burns and doesn't rise: the stage's cultivation is lost, and much of your health with it.
				- Primordial Return (True Immortal): meditation within 48 blocks of a living primordial beast, your blood's first \
				ancestor, twice as fast as Bloodline Purification, and nothing anywhere else.""");
		page("spirit_herb_refining", ModItems.GINSENG, QR, "Spirit Herb Refining", """
				A heaven path method, from Qi Refining to Dao Integration, that gathers nothing by meditation. You eat spirit herbs for \
				their essence instead.
				@items ginseng spirit_ginseng lingzhi purple_lingzhi huangjing ochre_huangjing spirit_lotus
				Right-click any herb (the Netherworld's too) and hold it, as you would eat, and its essence is refined into your stage.
				- A herb of your own realm is a tenth of your stage, twice as much for each realm it stands above yours (at most two), \
				half for each below.
				- A herb's realm is its age's: Foundation Building under a hundred years, Core Formation from a hundred, Nascent Soul \
				from five hundred, Heavenly Being from a thousand, Dao Integration from five thousand. The rarer kinds (Spirit Ginseng, \
				Purple Lingzhi, Ochre Huangjing, the lotuses, the Other Shore Flower) stand a realm higher.
				- After each herb, all your herbs rest thirty seconds while its essence settles.
				While you practise it, a herb's tooltip says the realm it stands at. Talent counts by its square root, and its years are a \
				twelfth. It wants a wood root.""");
		page("clone_seclusion", Items.ARMOR_STAND, NS, "Clone Seclusion", """
				A heaven path method, from Nascent Soul to Entering Nirvana, for those who know the Clone technique. Your own meditation \
				gathers nothing: your clone meditates for you.
				- Split off your clone and leave it standing, or go back to your main body and leave it where it stood. While you are in \
				the world, it sits in seclusion and gathers at half your realm's own pace (no mats, no Inner Realm, no other aid), and the \
				land about it stays loaded.
				- It holds at most a whole stage. Draw it back in (sneak and use Clone beside it), and what it gathered is yours.
				- Every five minutes a wild beast of your realm comes for it, and you are told. Go into your clone to fight with its \
				strength, or hurry back: if it is slain, everything it gathered is lost with it.
				Talent counts by its square root, and its years are a quarter.""");
		page("borrowed_life", Items.WITHER_ROSE, "springs/ghost_path", Hint.DEAD, "Borrowed Life", """
				A ghost path method, from Nascent Soul to Void Shattering, that gathers nothing by meditation. Your soul feeds on the \
				living from inside them.
				- Project your soul (Soul Projection) and possess a living cultivator: one of the world's, or a player where blows \
				between players are allowed.
				- Every five seconds you draw off some of its life: a little over a hundredth of your stage, twice as much for each realm \
				the host stands above your ghost path, half for each below. The host loses as much of its own stage.
				- What you draw settles in you when you leave the body, however you leave it.
				- The host's soul fights back. You hold it a minute, half as long for each realm it stands above your ghost path and \
				twice as long for each below (twenty seconds to three minutes). Then it throws you out, reeling, and a cultivator \
				remembers what you did.
				Talent counts by its square root, and its years are a twelfth.""");
		page("gathering_formations", ModBlocks.gatheringFormation(GatheringFormations.Kind.QI, GatheringFormations.Tier.HIGH), QR, "Gathering Formations", """
				A gathering formation thickens the qi around it while it burns spirit stones: a Qi-Gathering Formation the heavens' qi, a \
				Yin-Gathering Formation the ghostly qi. Three tiers:
				- Low: one and a quarter times as thick, within 8 blocks. A Low spirit stone keeps it lit ten minutes.
				- Mid: one and a half times, within 12 blocks. A Mid spirit stone keeps it lit nine minutes.
				- High: twice as thick, within 16 blocks. A High spirit stone keeps it lit nine minutes.
				@craft low_qi_gathering_formation
				Right-click it with spirit stones to feed it one (sneak to feed it the whole stack), or with anything else to see how long \
				it will burn. Mid and High formations are made from the tier below.
				Only Qi Circulation and Netherworld Breathing gather by it, that much faster; the years their gains cost stay the same. \
				Formations don't add up: the best one reaching you counts, and in your Inner Realm, the one by your body.""");
		page("heaven_methods", ModItems.TECHNIQUE_MANUAL, QR, "Heaven Scriptures", """
				Heaven scriptures come one for each element in every realm, from Qi Refining up to their own. A scripture:
				- teaches its element's arts, of its own realm and every realm below it, all at once;
				- gives a passive bonus of its element that grows as your realm climbs through it;
				- is yours only while your roots hold its element: one of another element won't take, and one known from before is \
				sealed, its arts and passive closed to you.
				A scripture carries none of Qi Circulation's volumes: those come from its own Method Manuals (see Methods: How You \
				Cultivate). Nor does it set your pace: your roots do (see The Five Elements).
				Each of its arts is wielded once your cultivation reaches the stage it stands at: the Arts tab says where each one opens.""");
		page("learning", ModItems.TECHNIQUE_MANUAL, QR, "Art Manuals", """
				Scriptures, ghost foundations and single arts are learned from Art Manuals. Right-click one to read it: a scripture's or a \
				foundation's teaches it whole, every art with it, and none is used up.
				- The basics: any living cultivator will teach someone with no Qi Circulation its first volume, and someone with no \
				scripture a Qi Refining one, free.
				- Cultivators carry Art Manuals, sect libraries keep them, elders and rogues sell them to people they like, and the vanilla \
				world's chests hold them too.
				- Teachers: a sect's elders and master, and rogues, may teach you their scripture, and the Qi Circulation they breathe by, \
				once their regard for you is Warm.
				Scriptures of different elements add their passives together; for scriptures of the same element, only the highest counts.""");
		page("steles", ModBlocks.DAO_STELE, QR, "Steles", """
				Dao Steles stand in the wilds, Method Steles in the Netherworld. Each holds one method of its own, of any path: the heavens \
				chose it for the stele's place, and it never changes. The deeper the stele's carving, the deeper the realm of the method.
				- Right-click a stele to be told its method, its path, the volumes it holds and what it does, and whether you can take it.
				- Meditate within four blocks of it for seven seconds, whichever qi you draw in, to learn its volumes up to the stele's \
				realm.
				- Practising its method, you cultivate a quarter faster meditating beside it.
				Some bodies can't take certain methods at all (see Your Physique); the stele tells you so.""");
		page("elements", Items.BLAZE_POWDER, QR, "The Five Elements", """
				Wood, water, fire, earth and metal. Every heaven scripture belongs to one element, and its arts are of that element too.
				Your physique's spiritual roots decide which elements are yours. A scripture of an element your roots don't hold won't take, \
				and one known from before is sealed: its arts and passive are closed to you.
				Qi Circulation sustains all five: it draws in the qi of every element your roots hold, and their share of the qi where you \
				sit, on average, sets its pace: three quarters of the base pace where there is none of them, the base pace at an even \
				fifth, up to half again where they run thick (forests for wood, seas for water, deserts and the Nether for fire, mountains \
				and caves for earth and metal). Roots of all five cultivate at the base pace anywhere; a single root swings the most. The \
				Methods tab shows your roots' share where you sit.
				# The cycle of the five
				Each element overcomes one other: fire melts metal, metal fells wood, wood breaks earth, earth dams water and water quenches \
				fire.
				@diagram elements
				Shielding arts ward you with their element. A ward holds best against the element it overcomes (a water ward stops \
				fire), while the element that overcomes it strikes harder through it. Point at an element to see which it overcomes.
				Each also gives rise to another, in a cycle of its own: wood feeds fire, fire leaves earth in its ash, earth bears metal, \
				metal gathers water, and water feeds wood.""");
		page("spells", Items.FIRE_CHARGE, "arts/root", "Arts", """
				Your scriptures and foundations teach their arts the moment you read them, each wielded once your path reaches its stage; a \
				demon's blood teaches its own, and an Art Manual of a single art teaches that one at its realm. You'll find them on the Arts \
				tab.
				Ready an art there, or hold {spells} to open the art wheel and pick one, then press {cast} to cast it (each press casts \
				once). Arts cost qi, and each has a cooldown before it can be cast again: half as long for every realm you stand above the \
				art's own, a little shorter with each stage you climb, never under a second while there is one; six realms above an art, \
				there is none at all. Only Phoenix Nirvana and the Wheel of Samsara always keep a wait.
				An art also strikes harder the mightier you stand above it, though against your equals the arts of your own realm still \
				strike hardest. The Arts tab shows each one's wait and strength as they are for you. Arrange the art wheel on the Arts tab.
				The higher your realm, the farther and wider your arts reach. Whether arts permanently change the land is a world setting, \
				which an operator can switch at the bottom of the Arts tab.""");
		page("spells_both", Items.DRAGON_BREATH, "arts/heaven_demon|sects/bloodline", Hint.BLOOD, "Arts of Both Paths", """
				From Foundation Building on, each realm has one art that belongs to both the heaven path and the Demon Path. You can use \
				it once both of those paths have reached its realm.
				Only the living can cast these arts, and they use your qi.""");
		page("techniques", ModItems.TECHNIQUE_JADE_SLIP, NS, Hint.CULTIVATE, "Techniques", """
				Techniques are arts learned from a Technique Jade Slip, rather than gained with a realm. Sects keep these slips in their \
				masters' halls, and more rarely in their libraries; end cities hold them now and then.
				Read a slip at its realm and the technique is yours for good. The slip isn't used up, so you can pass it on; if you're \
				below its realm, it tells you which realm you need.
				The techniques so far are Clone and Universe in a Sleeve, and the secret realms' Sword Intent and Blood Battle (see \
				Abilities).""");

		// ======================================================= Abilities =======================================================
		chapter("abilities", Items.FEATHER, Hint.CULTIVATE, "Abilities");
		page("wheel", Items.RECOVERY_COMPASS, QR, "The Ability Wheel", """
				Your abilities are listed on the Abilities tab, each with its own switch, and placed on the ability wheel. Hold \
				{abilities}, point toward a slot and click to select it; click it again, right-click, or press its number to switch it on \
				or off (or to use it, for one-time abilities).
				{quick} uses your selected ability without opening the wheel. You can rearrange the wheel on the Abilities tab.
				New abilities awaken as you climb the realms.""");
		page("domain", Items.SPYGLASS, QR, "Consciousness Domain", """
				Your consciousness spreads around you as a domain, growing wider with every stage. Inside it you see every living thing \
				outlined, even through walls, along with each cultivator's realm.
				Realm Suppress (off until you switch it on) weighs down everything weaker than you inside your domain, at a cost in qi.""");
		page("inner_realm", Items.ENDER_PEARL, QR, "The Inner Realm", """
				Meditate for a while and your soul turns inward: you open your eyes on an island of your own in a void, while your body \
				stays sitting where you left it. Meditation there is a quarter faster, and costs a fifth fewer years.
				Walk the island as you like, and press {meditate} to return to your body. If anything hits your body, you are pulled back \
				at once.
				You can switch it off on the Abilities tab if you'd rather stay where you sit.""");
		page("burn_lifespan", Items.TORCH, QR, "Burn Lifespan", """
				Set your own years alight for strength. While they burn, your blows and arts hit 1.5 times as hard and you move faster, \
				but your lifespan burns away quickly.
				It switches itself off before it would leave you with too few years.""");
		page("sword_flight", Items.IRON_SWORD, FB, "Sword Flight", """
				Hold any sword in your main hand and double-tap {jump}: the sword lies flat under your feet and carries you through the \
				air. It costs little qi, but it is slow, and no realm makes it faster.
				Only one of Sword Flight and Qi Flight can be switched on at a time.""");
		page("qi_flight", Items.FEATHER, CF, "Qi Flight", """
				Double-tap {jump} to fly on your qi, as freely as in creative mode. Flying uses up qi, and a young core's pool runs dry \
				quickly, so keep an eye on it and land before it empties. In the Jade Firmament, and from Heavenly Being on, it never runs \
				out.
				Meteor Flight is its fast mode.""");
		page("meteor_flight", Items.FIRE_CHARGE, CF, "Meteor Flight", """
				Qi Flight's fast mode, off until you switch it on. With it on, hold {forward} to fly where you look, and hold {sprint} to \
				build up to your realm's top speed.
				From Nascent Soul, you blaze across the sky and can smash through whatever stands in your way, if the world's settings \
				allow it.
				It flies in the Spatial Gap from Void Shattering on, and in a Void Breach from Entering Nirvana on, where it outflies the \
				current. Below those realms the gap is flown at normal speed and a breach only carries you.""");
		page("qi_sense", Items.GLOW_INK_SAC, CF, "Qi Sense", """
				You can see the plane of qi. While Qi Sense is on, the world turns grey and its qi appears as motes in the colours of their \
				elements, crowded where qi is thick. Spirit treasures keep their colours.
				Switch it off on the Abilities tab or the wheel to see the world normally again.""");
		page("core_detonation", Items.TNT, CF, "Core Detonation", """
				A last resort. Use it once and your core trembles as a warning; use it again within a few seconds and your core breaks, \
				swells and bursts. The blast grows with your realm and tears through everything nearby.
				You die, and your golden core is lost: you fall back to Foundation Building.""");
		page("soul_projection", Items.SOUL_LANTERN, NS, "Soul Projection", """
				Your soul can leave your body. Switch Soul Projection on while standing on steady, dry ground and keep still for a few \
				seconds, and your soul rises out. Your body stays sitting where you left it, and any harm done to it is done to you.
				Your soul flies freely on a tether to your body, unseen except by those who can perceive souls. Switch the ability again to \
				call it home.""");
		page("possession", Items.ARMOR_STAND, NS, "Possession", """
				A projected soul can take over a body at least one realm below the highest of your paths: right-click it. In a \
				cultivator's body you play as yourself, with everything it carries, and others see its face and name.
				Let go, or call your soul home, to leave the body. If the body dies, your soul is thrown out unharmed.
				A player's puppet is gone into for good, whatever its realm: right-click it and your body dies where it sits, your soul \
				held in the puppet. Your own you play freely; another's holds you for its puppeteer until you struggle free. A soul \
				already in it is driven out if it stands below you, and one as strong or stronger keeps you out (see Players in Puppets).
				The dead can be walked in too. Right-click a body lying where it fell, fresh, rotting or bare bones, and you rise in it. \
				The dead have their own way in: Ghostly Possession, every ghost's ability from the lowest realm. Look at a body and use it: \
				one of the dead lying where it fell, or a living player or cultivator, at least a realm below your highest path. No soul goes \
				out, so nothing tethers you, however far you walk; it costs ghostly qi to go in and a little each second to stay. Use it again \
				to leave. In a body of the dead you are what the dead was, at the whole strength \
				of their realm, with their arts and what they held, but a body that walks doesn't fly, eat or heal itself, except slowly \
				where the yin is thick. It keeps rotting while you walk in it, slower the higher you stand, until you walk as a skeleton, \
				a demon's with its race's bare skull and tail bones. A soul sent out stays tethered to its own body in there. \
				Leave it and it lies down again where you stand.
				The righteous fall on the walking dead, mortals run from them, and a sect that sees its own dead walk turns on you for good. \
				Meditating in a body refines Corpse Yin Refining for your own ghost path, yours when you leave it.""");
		page("clone", ModItems.BLANK_MANUAL, NS, "Clone", """
				A technique for Nascent Soul and above, learned from its jade slip. Use it to split off a second body at the cost of half your \
				qi; use it again to move into the clone while your main body sits in meditation.
				The clone is you, at your own realm, but with half your strength.""");
		page("spatial_tear", Items.OBSIDIAN, HB, "The Spatial Tear", """
				Tear space open: a rift appears in front of you and stays open for a while, and anyone can walk through it. Its rim shows \
				where it leads: violet into the Spatial Gap, green out to the Overworld, gold out to the Jade Firmament.
				Each tear costs part of your qi.""");
		page("sleeve", Items.ENDER_EYE, HB, "Universe in a Sleeve", """
				A technique for Heavenly Beings and above, learned from its jade slip. Look at another player close by and use it to offer \
				them a place in your sleeve. Up to four can be inside at once. Anyone who accepts vanishes into it: safe, untouchable, and \
				seeing what you see.
				They go wherever you go, up through the Spatial Gap, the Void Breach and the Immortal Gate, whatever their realm, and step \
				out beside you when you arrive. You pay for it: the spatial pressure on you doubles for each person you carry. Even a True \
				Immortal, who feels nothing at the Immortal Gate on its own, takes a quarter of its body over the climb, doubled the same \
				way.
				Sneak and use it to let everyone out, anywhere but partway through a climb. If you die on the way, they're thrown out \
				where you fell.
				Anyone inside your small world travels with you the same way, at the same cost.""");
		page("sword_intent", ModItems.SLEEPING_SWORD, CF, "Sword Intent", """
				A technique for Core Formation and above, the Sunken Sword Tomb's Great Inheritance. Switch it on and your intent rides \
				your blade: every blow you land with a sword is followed a moment later by a second cut of lingering intent, half as \
				strong as the blow.
				It costs a little qi every second while it's on, and goes out when you run short. The tomb's own lingering intent never \
				cuts one whose Sword Intent is lit.""");
		page("blood_battle", ModItems.WAR_GENERALS_BANNER, NS, "Blood Battle", """
				A technique for Nascent Soul and above, the Ancient Battlefield's Great Inheritance. Switch it on and battle feeds you: \
				every blow you land heals you a tenth of it.
				With more than one foe set on you close by, each one past the first takes a tenth off the harm their blows do you, up to \
				half.
				It costs a little qi every second while it's on, and goes out when you run short.""");

		// ================================================= Treasures and Alchemy =================================================
		chapter("treasures", ModItems.LOW_SPIRIT_STONE, Hint.FIND, "Treasures and Alchemy");
		page("spirit_stones", ModItems.LOW_SPIRIT_STONE, null, "Spirit Stones", """
				Spirit stones are heaven and earth's qi condensed into stone: the cultivators' money, and a store of qi. There are five \
				grades (Low, Mid, High, Supreme and Immortal), each worth nine of the grade below. Nine stones craft into one of the next \
				grade, and one breaks back down into nine.
				@items low_spirit_stone > mid_spirit_stone > high_spirit_stone > supreme_spirit_stone > immortal_spirit_stone
				@craft mid_spirit_stone_from_low
				- Hold right-click to absorb a stone's qi into your pool.
				- Meditate with one in your hand to cultivate faster while its qi lasts.
				They are mined from spirit stone veins in the Overworld's stone (the richer veins lie deepest), and cultivators carry them.""");
		page("fruit", ModItems.CULTIVATION_FRUIT, null, "Cultivation Fruit", """
				Cultivation Fruit is rare. It hangs under the leaves of wild trees and ages as the days pass: the older it is, the brighter \
				its aura and the more qi it holds. Right-click it to pick it. A picked fruit keeps its age but grows no older.
				Eating it gives cultivation, refined as you meditate. Now and then one leaves a Peach Pit, which grows into a Spirit Peach \
				Tree of your own.""");
		page("marrow_washing", ModItems.MARROW_WASHING_FRUIT, "worlds/secret_realm", "Marrow Washing", """
				The Marrow-Washing Fruit, half of the Cave Abode of a Heavenly Being's Great Inheritance, grew once in its master's garden. \
				Eat it and it washes your marrow: your physique rises a grade, Low to Mid, Mid to High and so on, and your talent and pace \
				with it. Its gifts and its spiritual roots stay as they were.
				It works once in a life, and does nothing for a physique of the Immortal grade, a mortal, one of the dead, or a soul in \
				another's body.""");
		page("herbs", ModItems.GINSENG, null, "Spirit Herbs", """
				Spirit herbs grow wild and age like fruit does: Ginseng and the rarer Spirit Ginseng, Lingzhi in dark forests, Huangjing, \
				the Spirit Lotus on still water, and Spirit Dew Grass, which gathers beads of dew. Right-click a herb to dig it up. It keeps \
				its age, and the older the herbs, the better the pills brewed from them.
				@items ginseng spirit_ginseng lingzhi purple_lingzhi huangjing ochre_huangjing spirit_lotus spirit_dew
				A fully grown plant gives seeds when you dig it up. Purple Lingzhi and Ochre Huangjing are rare kinds that count as twice \
				their age.""");
		page("pills", ModItems.QI_GATHERING_PILL, QR, Hint.CULTIVATE, "Pills", """
				Brewed in the Alchemy Cauldron:
				- Qi Gathering Pill: you gather more qi for a while.
				@brew qi_gathering_pill
				- Cultivation Pill: gives cultivation, refined as you meditate.
				@brew cultivation_pill
				- Foundation Pill and Core Pill: needed to break into Foundation Building and Core Formation.
				@brew foundation_pill
				@brew core_pill
				- Longevity Pill: adds years of life; each one adds fewer than the last.
				@brew longevity_pill
				A pill comes out at Low, Mid, High, Supreme or Immortal grade: the older its herbs, the higher the grade and the stronger \
				the pill. A practised alchemist does better still (see Craft Mastery).""");
		page("mastery", Items.ENCHANTED_BOOK, null, "Craft Mastery", """
				Alchemy, forging, formations and talismans are crafts, and each grows with practice through five ranks: Apprentice, Adept, Master, \
				Grandmaster and Saint. The Stats tab's Crafts page shows how far you have come in each.
				- Alchemy: every brew teaches you, and harder pills teach more. A pill harder than your rank can fail, ruining its herbs, \
				though you still learn half as much from it. The Marrow Cleansing Elixir never fails.
				- Each rank past Apprentice gives a chance of a pill one grade better than its herbs would give, never better than \
				herbs that age could give at all. Grandmasters and Saints sometimes draw two pills from one brew.
				- Forging: every artifact forged teaches you, and higher grades teach more. A grade harder than your rank can fail, and \
				each rank brings a chance of finer work (see Forging Artifacts).
				- Formations grow by crafting and refining them, and by keeping a Formation Core's barrier or concealment up.
				- Talismans grow by drawing them, harder patterns teaching more (see Talismans).
				Your mastery is your own: it stays with you through death and rebirth.""");
		page("talismans", ModItems.FIRE_TALISMAN, null, "Talismans", """
				Talismans are drawn, not crafted. Hold the Inscription Brush in one hand and Talisman Paper in the other (four paper and a \
				yellow dye make four), then use the brush: pick a pattern, and hold use to draw it. Sneak and use to pick another.
				@craft talisman_paper
				- Each drawing takes a sheet of paper, a redstone dust for its cinnabar, a share of your qi pool and a stroke of the brush's \
				wear. Cultivators of the Body Path, with no qi, can't draw them, but can use them.
				- A talisman is as strong as the one who drew it: their realm is written on it, so a friend can carry yours. In weaker \
				hands it works at most a realm above theirs. One found with no hand on it is as strong as whoever uses it.
				- A pattern harder than your rank can fail, spoiling the paper and cinnabar. Practice brings finer work: Fine (a tenth \
				stronger) from Adept, Perfect (a quarter stronger) from Master.
				Thrown, they burst where they land:
				- Fire: flame that burns all round it. Five Thunder: a bolt of lightning. Frost: cold that slows all it catches. Binding: \
				holds the one it strikes where they stand for a few seconds, but nothing a realm or more above it.
				- Qi-Sealing: the one it strikes can't cast a spell or fly for a few seconds, the fewer the stronger they are, and \
				nothing a realm or more above it is sealed.
				Burnt (use), they work on you:
				- Golden Light: a shell that soaks up harm for half a minute. Divine Speed: swift feet for a minute.
				- Thousand-Li Escape: a flash of a hundred blocks or more the way you face, onto safe ground. Not where space is sealed: \
				a Space domain, the ways between the worlds, the secret realms.
				- Concealment: beasts and cultivators don't notice you for a minute, until you strike, unless they stand two realms or \
				more above the talisman.
				- Homeward: stand still and unhurt for five seconds and it carries you to your own nearest Formation Core in this world. \
				A step or a blow and it burns out for nothing. Not where space is sealed.
				- Revealing: for half a minute you see through Concealment barriers, and anyone hidden near you, by a Concealment \
				Talisman or behind a barrier of their own, is outlined in gold. Not what stands two realms or more above the talisman.
				Each kind has its own short wait between two. The Yang Fire and Ghost-Quelling Talismans can be drawn too.""");
		page("rankings", ModBlocks.RANKING_STELE, null, "The Lists", """
				Every world keeps its list of its hundred strongest: the Earth List (the lower realms), the Heaven List (the Jade \
				Firmament), the Void List (the Great Void), the Immortal List (the Immortal Realm) and the Netherworld List (the dead).
				- Cultivators are on the list of the world they live in. You are on the list of the highest world you have ascended to, \
				so visiting a world below never puts you at the top of its list; while you are dead, on the Netherworld's.
				- Strength comes first: realm, stage, then how far into it. But beat someone ranked above you, in a spar or by killing them, \
				and you take their place, just above them. They pass you again only by breaking through, or by beating you back. \
				Cultivators' own bouts count too.
				- Read them at a Ranking Stele: one stands beside every sect's and clan's mission board and in every immortal city's \
				market square, and you can make one. The Journal tab's second page shows them too.
				@craft ranking_stele
				- Cultivators know their world's list: one of its hundred is greeted by their place, and thought the better of. When a \
				place in its top ten changes hands, people talk of it for a few days.
				- The lists' Sects page (beside Cultivators) shows each world's ten strongest sects. A sect's score is the strength of its ten strongest people added \
				up, and more for each of them on that world's list, the more the higher they stand. A sect a player founded is on it too, \
				so yours climbs as its disciples grow. The members of a top-ten sect are thought the better of, and when a sect rises \
				into the top three, it is talked of.""");
		page("forge", ModBlocks.ARTIFACT_FORGE, null, "The Artifact Forge", """
				Artifacts are forged, not crafted. Make an Artifact Forge from five copper ingots, a blast furnace, two iron ingots and a \
				Low-Grade spirit stone.
				@craft artifact_forge
				- Light a fire under it, as under the Alchemy Cauldron. Lava, soul fire or a magma block burns hotter: the forge works 1.5 \
				times as fast over them.
				@items minecraft:campfire minecraft:soul_campfire minecraft:lava_bucket minecraft:magma_block
				- Right-click the forge with each material, one at a time. A material that fits nothing it could forge is refused, so \
				nothing is wasted.
				- Once everything for an artifact is in, right-click with an empty hand to begin. (Some artifacts start the same way, so \
				the forge waits for you.)
				- Stay within 5 blocks while it works: it draws qi from you every second, more for higher grades. If you walk away or run \
				out of qi, it stops until you are back.
				Right-click with an empty hand to see what is inside or how far along it is. Sneak and right-click to take the materials \
				back out; a work in progress stops, and the qi it used is lost.""");
		page("forging", ModItems.artifact(ArtifactKind.FLYING_SWORD, ArtifactGrade.SPIRIT), null, "Forging Artifacts", """
				Every artifact is forged at one of five grades: Mortal, Spirit, Earth, Heaven or Immortal. A grade takes its own metal, two \
				spirit stones of its own grade and, from Spirit up, a demon core:
				- Mortal: iron ingots and Low-Grade stones.
				- Spirit: gold ingots, Mid-Grade stones and a demon core of Qi Refining or above.
				- Earth: diamonds, High-Grade stones and a Core Formation core or better.
				- Heaven: netherite ingots, Supreme stones and a Nascent Soul core or better.
				- Immortal: Immortal Jade, Immortal stones and a Dao Integration core or better.
				Each kind of artifact is made the same way at every grade. At Mortal grade:
				@items minecraft:iron_ingot*2 + minecraft:stick + low_spirit_stone*2 > mortal_flying_sword
				@items minecraft:iron_ingot*3 + minecraft:leather + low_spirit_stone*2 > mortal_saber
				@items minecraft:iron_ingot + minecraft:stick*2 + low_spirit_stone*2 > mortal_spear
				@items minecraft:iron_ingot*2 + minecraft:stick*2 + low_spirit_stone*2 > mortal_glaive
				@items minecraft:white_wool*2 + minecraft:stick + low_spirit_stone*2 > mortal_element_banner
				@items minecraft:pumpkin + minecraft:glass_bottle + low_spirit_stone*2 > mortal_qi_gourd
				@items jade*2 + minecraft:string + low_spirit_stone*2 > mortal_protective_jade
				- A banner takes its element from its demon core. A Mortal banner has no core, so it takes a token instead: blaze powder \
				(fire), a prismarine shard (water), a sapling (wood), clay (earth) or an iron nugget (metal).
				- From Earth grade up, a gourd and a jade also take one of the grade's metal.
				- Higher grades take longer and draw more qi.
				Your forging rank (see Craft Mastery) decides how it turns out. A grade harder than your rank can fail: the materials burn \
				away, though a demon core comes back. Each rank past Apprentice adds 10 percent to the chance of Fine work, and each rank \
				from Master on adds 5 percent to the chance of Perfect work. A Fine artifact is 10 percent stronger in everything, a \
				Perfect one 25 percent.""");
		page("artifacts", ModItems.artifact(ArtifactKind.GOURD, ArtifactGrade.EARTH), null, "Artifacts", """
				What each artifact does. The higher its grade, the stronger it is.
				@items mortal_flying_sword > spirit_flying_sword > earth_flying_sword > heaven_flying_sword > immortal_flying_sword
				- Flying sword: made to be ridden. Sword Flight on it costs less qi: 10 percent less at Mortal grade, up to 50 percent \
				at Immortal.
				- Saber: heavy and slow, the hardest-hitting blade.
				- Spear: each blow also strikes the foes standing behind your target: one at Mortal and Spirit grade, two at Earth and \
				Heaven, three at Immortal.
				- Glaive: each blow also strikes everyone close around you.
				- From Spirit grade up, every blade also makes all your blows stronger: 5 percent more at Spirit, up to 25 percent at \
				Immortal (a saber a little more).
				- Element banner: held in either hand, your arts of its element hit harder: 5 percent at Mortal, up to 20 percent at \
				Immortal. It doesn't add to a Sacred Vessel's power: the stronger of the two counts.
				- Qi gourd: stores spare qi for later. Sneak and right-click to pour your qi in, right-click to drink it back. Higher \
				grades hold far more.
				- Protective jade: worn in a ring slot (right-click it to put it on). Part of the harm you take (10 percent at Mortal, up to 30 percent at Immortal) \
				comes out of your qi instead of your health. It never softens a heavenly tribulation.
				Heaven and Immortal artifacts don't burn, and Immortal blades never wear out. Sect elders, sect masters, wandering rogues \
				and the Immortal Realm's merchants sell artifacts, and sect treasuries keep some.""");
		page("natal_treasure", ModItems.artifact(ArtifactKind.SABER, ArtifactGrade.EARTH), null, "Natal Treasure", """
				From Core Formation you can bind one blade to your golden core as your natal treasure. It must be a blade you forged \
				yourself: every blade remembers who forged it (its tooltip says so).
				- To bind it, hold it and sneak and right-click the Artifact Forge. You can have one at a time.
				- In your hand it grows with you: it adds 10 percent to all your blows at Core Formation, and 10 percent more for every \
				realm above. In anyone else's hand it is an ordinary blade.
				- To raise its grade, put it in the forge with the next grade's materials for its kind, and forge as usual. Only you can \
				work it. It keeps its work, and comes out as good as new. If the forging fails, the materials burn but the blade comes \
				back unharmed.
				- Natal Recall (an ability) calls it to your hand from anywhere in the world you are in: off the ground, out of anyone's \
				pack, or from a chest in loaded land. It costs 10 percent of your qi. Lying on the ground it never despawns or burns.
				If it breaks, it is gone, and your soul is wounded for 20 minutes: half your qi pool, and your blows 30 percent weaker. \
				Unbinding it at the forge (sneak and right-click with it, twice) wounds you the same, as does binding another blade while \
				one is still bound.""");
		page("elemental_weapons", ModItems.artifact(ArtifactKind.FLAME_BLADE, ArtifactGrade.SPIRIT), null, "Weapons of the Elements", """
				Some weapons are not made of metal but of an element itself, given a weapon's shape by a demon core of that element. They \
				are forged at the Artifact Forge like any other artifact, from Spirit grade up.
				@items spirit_flame_blade spirit_tide_spear spirit_vine_whip spirit_mountain_hammer spirit_golden_light_sword
				Each takes its element's own matter, two spirit stones of its grade and a demon core of its own element: Qi Refining or \
				above for Spirit grade, Core Formation for Earth, Nascent Soul for Heaven and Dao Integration for Immortal.
				@items minecraft:blaze_rod*2 + minecraft:magma_cream + mid_spirit_stone*2 + demon_core > spirit_flame_blade
				@items minecraft:prismarine_crystals*3 + mid_spirit_stone*2 + demon_core > spirit_tide_spear
				@items minecraft:vine*2 + blue_spirit_log + mid_spirit_stone*2 + demon_core > spirit_vine_whip
				@items minecraft:obsidian*2 + jade_stone + mid_spirit_stone*2 + demon_core > spirit_mountain_hammer
				@items minecraft:gold_ingot*2 + minecraft:glowstone_dust + mid_spirit_stone*2 + demon_core > spirit_golden_light_sword
				Every blow adds part of your strike as its element's qi, which passes armour, and does what its element does:
				- Flame Blade: sets what it strikes burning.
				- Tide Spear: slows what it strikes and puts out its fire.
				- Vine Whip: roots what it strikes in place for a moment. The same foe can't be rooted again straight away.
				- Mountain Hammer: the heaviest and slowest. It staggers what it strikes, throwing it back and dazing it.
				- Golden Light Sword: the largest share of qi of any, cutting straight through armour.
				Right-click with one in your main hand to use its art. An art costs 8 percent of your qi, and it takes a few seconds before \
				you can use it again:
				- Flame Arc: a sweep of fire in front of you.
				- Surging Tide: ride a wave forward, striking and slowing everything in the way.
				- Binding Lash: lash a foe at a distance and root it.
				- Mountain Quake: slam the ground and stagger everything around you.
				- Golden Crescent: a crescent of golden qi that cuts through everything in a line.
				They are mended with their own element's matter (a blaze rod, prismarine crystals, a vine, obsidian, a gold ingot), and \
				the Flame Blade never burns.""");
		page("mats", ModBlocks.SPIRIT_PEDESTAL, QR, Hint.CULTIVATE, "Mats and Pedestals", """
				A Meditation Mat, or the finer Red Silk Meditation Mat, speeds up your meditation: right-click it to sit down and meditate.
				@craft meditation_mat
				A Spirit Pedestal holds one Cultivation Fruit or herb, floating above it. Place pedestals close around where you meditate \
				and their qi feeds you: the older what they hold, the more it helps. Only the oldest few count.
				@craft spirit_pedestal""");
		page("clothing", Items.LEATHER_CHESTPLATE, null, "Cultivator Clothing", """
				Robes, guan, trousers and boots worn instead of armour, in five grades: Mortal, Spirit, Earth, Heaven and Immortal. Each \
				grade protects as well as the matching tier of armour, and also speeds up your qi gathering and meditation.
				@items mortal_cultivator_robe > spirit_cultivator_robe > earth_cultivator_robe > heaven_cultivator_robe > immortal_cultivator_robe
				Mortal clothing is crafted from wool and string, and each piece can be upgraded one grade at a time in the crafting grid, \
				keeping its enchantments. Cultivators wear it too, and sometimes drop it.
				@craft mortal_cultivator_robe""");
		page("storage_formations", ModBlocks.storageFormation(StorageFormations.Tier.LOW), FB, Hint.CULTIVATE, "Storage Formations", """
				A storage formation folds a space into a sealed block. Craft a Low-Grade one from a chest, four Low-Grade spirit stones and \
				four jade, and place it. Only you, and those you trust, can open it.
				@craft low_storage_formation
				Refine it (the Refine button beside its search line) to raise its grade: each grade holds more, and its seal is \
				stronger. The Immortal grade holds without end.
				@items low_storage_formation > mid_storage_formation > high_storage_formation > supreme_storage_formation > immortal_storage_formation
				- Its seal: no pickaxe, blast or art breaks it. A stranger as strong as its seal (Foundation Building for Low, up to \
				True Immortal for Immortal) can force it open by staying beside it for a while, and you are warned when they start. A \
				broken seal stays open until you open the formation again.
				- Refining needs the next grade's spirit stones and more, a realm as high as the new seal, and from Supreme on, some \
				mastery of formations.
				- It stays where you set it down: nothing is carried off inside one. Once it is empty, sneak and right-click it with an \
				empty hand to take it up and set it down elsewhere.
				- Use its Trust button to name the players who may open it as you do.
				Sect treasuries keep their riches in storage formations too. An old Storage Ring you carry unfolds into a storage \
				formation of its size, with everything it held.""");
		page("jade", ModBlocks.JADE_ORE, null, "Jade and Spirit Wood", """
				Jade Ore is found in mountains, about as rare as diamonds; mine it with an iron pickaxe. Jade goes into the Foundation Pill, \
				spirit pedestals, storage formations and more.
				Blue Spirit Trees, spruces with blue qi flowing up their trunks, grow among the spruces of the taiga.""");
		page("sacred_vessels", ModItems.JIANMU_BOUGH_VASE, "arts/sacred_vessel|worlds/great_void", Hint.VENTURE, "Sacred Vessels", """
				Five treasures from the old tales, one for each element: the Jianmu Bough Vase, the Heaven Furnace Censer, the Nine \
				Provinces Ding, the Immortal-Forging Bell and the Sealed Ocean Gourd.
				@items jianmu_bough_vase heaven_furnace_censer nine_provinces_ding immortal_forging_bell sealed_ocean_gourd
				Each lies on a relic altar in the Great Void, and a guardian rises to protect it from anyone who comes near. Held in your \
				hand, a vessel makes arts of its element hit harder.""");
		page("chaos_treasures", ModItems.DAO_FRAGMENT, "arts/dao_fragment|arts/origin_stone|worlds/chaos_frontier", Hint.IMMORTAL,
				"Chaos Treasures", """
				Two treasures come from the Chaos Frontier:
				@items dao_fragment chaos_origin_stone
				- A Dao Fragment is a shard of one Law. An immortal can use it to gain half a level of insight into that Law.
				- A Chaos Origin Stone is hardened chaos, the material of a small world's seed. Chaos Fiends drop them, and Chaos Origin Ore \
				in the Frontier's land holds them.""");

		// ======================================================= Puppetry ======================================================
		chapter("puppetry", ModItems.COMMAND_SEAL, Hint.FIND, "Puppetry");
		page("puppetry", ModBlocks.PUPPET_WORKBENCH, null, "Making a Puppet", """
				A puppet is a body of wood or metal with a demon core for its heart, moved by lines of qi you paint on its circuit board. \
				It never cultivates, never tires and never mends by itself, but it stands as strong as its core: a puppeteer of Qi \
				Refining can make a Heavenly Being's puppet, given the materials.
				1. Forge a frame at the Artifact Forge: a humanoid (it fights and guards) or a bee (it carries and runs messages). No demon \
				core goes into the forge. At Mortal grade:
				@items minecraft:oak_log*3 + minecraft:iron_ingot + minecraft:string*2 + low_spirit_stone*2 > mortal_humanoid_frame
				@items minecraft:oak_log*2 + minecraft:iron_ingot + minecraft:feather*2 + low_spirit_stone*2 > mortal_bee_frame
				Higher grades are built of copper (bronze), iron with jade, quartz (silver-white) and gold, with the grade's own metal \
				and stones.
				2. Lay the frame on a Puppet Workbench, then set a demon core in it. The frame's grade decides the realms its puppet \
				can stand at, and the core decides where within them: Mortal Qi Refining to Foundation Building, Spirit Core \
				Formation, Earth Nascent Soul to Heavenly Being, Heaven Four Axis to Void Shattering, Immortal Sacred Vessel to True \
				Immortal. A core too weak for the frame won't go in; one too strong runs at the frame's top.
				@craft puppet_workbench
				3. Right-click the bench to open its board, and paint the circuits with an Inscription Brush in your pack (see The \
				Circuit Board).
				4. Press Seal. Sealing takes four spirit stones of the frame's grade and a free slot, and the heart of command must be \
				fed. The puppet stands up from the bench.
				Left-click the bench to take the frame and its core back (it doesn't break while something lies on it): the drawing \
				stays on the frame.
				Puppetry is a craft of its own. It grows when you seal puppets (more for bigger frames and better circuits) and when you \
				mend their cut lines.""");
		page("circuit_board", ModItems.INSCRIPTION_BRUSH, null, "The Circuit Board", """
				A frame's board is a square of cells: 9 x 9 at Mortal grade up to 17 x 17 at Immortal. The core's socket sits in the \
				middle, with an outlet on each side. The nodes are the puppet's parts: limbs, head, its art (mouth or stinger) and its \
				heart of command. Joints and flaws block cells; a Normal frame has three random flaws, a Fine frame one, a Perfect frame none.
				Left-click paints the chosen stroke, right-click wipes. Each stroke wears the brush. Lines that touch join; a line from an \
				outlet carries qi to every node it reaches, through the node's four sides, and a node passes the qi on to whatever else \
				touches it: a line from the mouth feeds the head beyond it. A node no line reaches is dead: a dead leg slows the puppet, \
				a dead arm weakens it, a dead head blinds it, a dead art node leaves it no art, and a dead heart leaves it inert, deaf to \
				you. Each side a line reaches a node by is a vein into it (see Qi and Veins).
				The board is weighed on five scores, each 0 to 100:
				- Flow: how directly each node is fed (a bend counts as a cell). Raises its blows and its art.
				- Stability: each vein carries its node's load all the way from the core. A plain line holds as much as the frame's \
				matter: 2 on a Mortal or Spirit frame, 3 on an Earth or Heaven one, 4 on an Immortal one; a thick line twice that. \
				What is over turns to heat (the eight cells round the core carry whatever it gives).
				- Harmony: paired limbs fed alike, with as many veins, the one line the other's mirror. Its pace, aim and dodging.
				- Clarity: different channels too close leak, dead ends and unfed lines waste. How quickly it acts, how true its art \
				flies, and how far it hears you.
				- Resilience: how much of it keeps a way to the core whatever single cell is cut: two veins on separate ways.
				Their average is its grade, Crude, Normal, Fine or Perfect, and never more than one grade above its weakest score.
				Your Puppetry rank gives you strokes and readings:
				- Apprentice: plain lines; the nodes, fed or dead; the trunk path.
				- Adept: relay knots; reads Flow.
				- Master: thick lines, bridges and diagonals; reads Stability and Harmony.
				- Grandmaster: cooling vents (an iron ingot) and gathering knots (a spirit stone); reads Clarity, Resilience and the grade \
				as you paint; a heat map.
				- Saint: ward knots and the resonance ring; shows the weak spots, where a single cut kills a node.
				The Path button lays your rank's Circuit Path over the board as a ghost, every stroke in its own colour: a layout for a \
				flawless frame, and each press shows another build (Balanced, Brawler, Scout, Sentinel, Caster; a bee's Courier). Paint \
				over it by hand, working round your frame's own flaws.""");
		page("circuit_veins", ModItems.DEMON_CORE, null, "Qi and Veins", """
				The core gives the board its qi: 14 on a Mortal frame, 18 on a Spirit, 22 on an Earth, 24 on a Heaven and 26 on an \
				Immortal one, a point more for each stage past Early its core stands at, and 3 more with the resonance ring closed. The \
				Qi bar on the board shows what the veins want of it. A board whose veins want more than its core gives won't seal.
				Every vein into a part draws that part's load: a limb, the head and the heart 1 each, the mouth or stinger 2. A Mortal \
				frame has no art: its mouth or stinger draws nothing and only passes the qi on.
				Every vein makes its part stronger, one vein to four:
				- Arms: blows x1, x1.2, x1.35, x1.5.
				- Legs: pace x1, x1.1, x1.2, x1.3. A bee's legs: load x1 to x2.5.
				- Wings: flight x1, x1.15, x1.3, x1.45.
				- Head: sight 32, 40, 52, 64 blocks; it takes up a foe in all, three quarters, half, a quarter of the time.
				- Mouth or stinger: its art x1, x1.25, x1.5, x1.75 (a bee's sting too).
				- Heart: it hears you x1 to x1.75 as far, and a seizer needs a rank more for each vein past the first.
				So the qi is a choice: two veins to every part make a tough, even puppet, while feeding the arms hardest makes a brawler \
				whose legs die to one cut. Only veins on separate ways keep a part alive through a cut; veins sharing one line all fall \
				together, and heat it besides.
				A puppet made before the veins drew qi keeps its drawing: if its veins want more than its core gives, the ones farthest \
				from the core go unfed.""");
		page("circuit_elements", Items.BLAZE_POWDER, null, "Elements in the Circuits", """
				From Master, paint a phase seal on one of the core's four outlets (the palette's last slot: click it again, or press 0, for \
				another element). It takes the element's token, as an element banner does at the forge: an iron nugget for Metal, a \
				sapling for Wood, a prismarine shard for Water, blaze powder for Fire, a clay ball for Earth.
				The seal tunes the lines joined to it (never across a part) to its element, and every vein those lines bring a part \
				carries it; a part fed by two elements gets both. Seals of two elements in one set of lines clash: they lose their \
				element, and the lines show red.
				- Metal: blows bite through a third of the foe's armour; the art carries on to a second foe; on the body, each vein a \
				15 percent chance a cut glances off.
				- Wood: blows heal the puppet a tenth of their harm; the art roots the foe; on the body, a cut Wood line grows back in \
				30 seconds.
				- Water: blows and the art slow the foe; on the body, full speed in water and no fall damage.
				- Fire: blows and the art set the foe alight; on the body, a tenth swifter, but every blow heats it more.
				- Earth: blows knock the foe back, the art staggers it; on the body, each vein a tenth more health and knockback \
				resistance (half again at most).
				The arms carry the blows (a bee's stinger its sting), the mouth or stinger the art, and the legs, wings, head and heart \
				the body.
				A seal of the core's own element gives 2 qi more, one of the element that overcomes it 2 less. Lines of two elements \
				close to each other, where Clarity reads a leak, don't leak if the one feeds the other (Wood feeds Fire, Fire Earth, \
				Earth Metal, Metal Water, Water Wood), and give 1 qi more a pair; if the one overcomes the other they leak twice over and \
				heat.""");
		page("circuit_arrays", ModItems.INSCRIPTION_BRUSH, null, "Arrays", """
				A small shape of strokes drawn touching a part gives the puppet a technique. The board knows each by its shape, outlines \
				it in its colour, and tells of it when you point at the part. Each draws its qi from the core's after every vein: short of \
				qi, the arrays go unfed first. Whoever can paint the strokes can draw them. None stands in the eight cells round the core: \
				those are the core's own.
				- Eye of Discernment: a relay knot touching the head, lines on its other free sides. It sees the unseen, takes up a foe at \
				once and sees 16 blocks farther. 2 qi.
				- Guard Coil: four thick lines in a block, two by two, touching an arm. It turns a foe's blow aside every 8 seconds. 2 qi.
				- Gale Stair: three diagonals in a slant, one touching a leg or a wing. It dashes up to 8 blocks at a foe out of its reach, \
				every 6 seconds. 2 qi.
				- Gathering Spiral: a gathering knot touching the mouth or stinger, lines on its other free sides. Its art's charges come \
				back twice as fast. 2 qi.
				- Iron Lock: a ward knot touching the heart, bridges on its other free sides. No Command Seal can seize it, and a \
				Circuit-Freeze Talisman holds it half as long. 3 qi.
				A knot's sides on the frame's matter, past the edge or in the core's square are left as they are; it wants two lines at \
				least (a ward, one bridge). An array works while its part is fed and the core's qi reaches its strokes.
				Twin Seal: the same Guard Coil or Gale Stair drawn on both halves of a pair, each the other's mirror, halves its wait for \
				1 qi more.
				Without an Eye a puppet doesn't see an invisible foe at all.
				The Circuit Paths draw them where the frame has room: the Scout and the Sentinel an Eye from Adept; the Brawler a Guard \
				Coil, and the Scout (the Courier on a wing) a Gale Stair, from Master; the Caster a Gathering Spiral from Grandmaster; \
				the Balanced and the Sentinel an Iron Lock at Saint, and a Saint's coil or stair mirrored.""");
		page("puppet_souls", Items.SOUL_LANTERN, null, "Souls in Puppets", """
				Every puppet has a Soul-Binding Ring. Empty, the puppet is hollow: it does as it is told and fights plainly.
				- Catching a soul: a beast (an animal or a demon beast) or a cultivator slain by you or one of your puppets within 16 blocks \
				of one of your puppets whose ring is empty is drawn into the nearest such ring. Binding a cultivator's soul is a devilish \
				deed.
				- A beast's soul gives its instincts: 8 blocks more sight, a tenth of blows slipped, a tenth swifter.
				- A cultivator's soul gives its mind: the puppet goes by its name, holds a charge more of its core's art, and casts one or \
				two of the cultivator's own arts in a fight, every ten seconds, at the puppet's own realm.
				- The copy: while you are in the world with it and it can act, its circuits copy the soul. After an hour (three of the \
				world's days) the copy is whole: the real soul goes on, and the puppet keeps all it gave.
				- At a Puppet Workbench: open the puppet's board with the brush, the puppet within 8 blocks of a bench. Release lets the \
				real soul go before its copy is whole (letting a cultivator go draws you back toward the righteous a little); Move puts it \
				into another of your puppets with an empty ring by the same bench, its copying begun anew there; Wipe Soul wipes a whole \
				copy, its mind lost.
				A soul is never an item: it goes only from ring to ring.""");
		page("puppet_bodies", Items.BONE, null, "Bodies of Flesh", """
				A slain cultivator's body, fresh or rotting, can become a puppet's body. Sneak and right-click it with the Inscription Brush: \
				what it held spills where it lay, and you carry the Body of the dead, a humanoid frame of the grade whose realms hold \
				theirs. It is a devilish deed. Never a player's body, a mortal's, bones, or one too long dead.
				- Its board is the body's own meridians: a well-balanced layout already drawn, in the colour of flesh. They can't be \
				wiped or painted over. Rot has broken some of them (two when fresh, more the longer it lay, up to twelve): mend a break \
				with a plain line. Add what else you will, as on a frame.
				- Laid on a Puppet Workbench it refines for a day of the world's (twenty minutes) before it can be sealed; the board tells \
				how far. Taken off the bench, it keeps what it refined.
				- Its heart: a demon core of at least the dead's realm. A demon's body comes with its own core.
				- Sealed, the puppet stands at the dead's own realm and stage whatever its core, at a cultivator's whole strength (a \
				frame's is seven tenths), in the dead's likeness; its art is the dead's element where they had one.
				- Wrecked, it leaves its core and bones; taken apart, its body, still refined.
				Righteous cultivators who see you with one take you for an enemy.""");
		page("puppets", ModItems.artifact(ArtifactKind.HUMANOID_FRAME, ArtifactGrade.SPIRIT), null, "Puppets", """
				A puppet is seven tenths as strong as a cultivator of its realm, as its circuits allow. It never gains a stage.
				- A humanoid fights and guards. From Spirit grade its art is a beam from its mouth in its core's element.
				- A bee carries goods between two chests and runs messages. From Spirit grade its art flies from its stinger. A Heaven or \
				Immortal bee steps through space instead of flying.
				Its art has a charge (two with a gathering knot) that comes back by itself. Every blow heats its lines, every art three \
				times as much, and it sheds a point of heat every two seconds. Past what its Stability bears (from 85 it never does; \
				below that, past 24 heat; below 65, past 12; below 40, past 6) it overheats: it stalls, smoking, and its art is locked a while.
				Every fifth of its health it loses cuts a line of its board, and every blow of Metal qi cuts one more and strikes half \
				again as hard. Right-click your puppet with the Inscription Brush to open its board and paint the cuts again (this \
				teaches Puppetry). Right-click it with its frame's body matter (an oak log for a Mortal frame, copper for Spirit, iron \
				for Earth, quartz for Heaven, gold for Immortal) to mend a quarter of its health.
				A wrecked puppet leaves its core and some of its matter. With Qi Sense on, you see the circuits glowing on any puppet's \
				back, its own or an enemy's.
				Some wandering cultivators are puppeteers, a puppet or two at their side. With their maker gone, such puppets fall apart.""");
		page("command_seal", ModItems.COMMAND_SEAL, null, "The Command Seal", """
				@craft command_seal
				- Right-click at the air: the list of your puppets, with their orders, health and where they are.
				- Right-click one of your puppets: its page. Follow, Guard (where you stand), Hold.
				- Sneak and right-click a chest: marks it for a bee's work, first the chest to carry from, then the one to carry to. Then \
				give the bee Work with the seal in hand.
				- A bee's page also sends a message to any player in this world: the bee flies off, speaks it beside them, and comes back.
				- Take apart: stand beside it and press twice. Its frame (drawing and all) and its core drop where it stood.
				Your rank decides how many puppets you keep: their weight in slots, a Mortal puppet 1 up to an Immortal one 5 (Apprentice \
				2, Adept 4, Master 7, Grandmaster 11, Saint 16, one more for every 20 points of Spirit). A puppet hears you within your \
				reach (Apprentice 32 blocks up to Saint 128, or your Consciousness Domain if wider), less with poor Clarity, more with \
				more veins to its heart. Out of reach, it stands still.
				Hold the seal on someone else's puppet to seize it: your Puppetry must stand a rank above its maker's (two for Fine \
				circuits, three for Perfect, and one more for each vein to its heart past the first), your seal must be of a grade above \
				the one it is bound to (see Ranks of Command), and it takes longer the clearer its circuits.
				A Circuit-Freeze Talisman, drawn with the brush, freezes the puppets where it lands for five seconds.""");
		page("puppet_ranks", ModItems.SUB_SEAL, null, "Ranks of Command", """
				- The seal's grade: a Command Seal is Mortal when made. Sneak and right-click a Puppet Workbench with it to raise it a \
				grade, for 4 spirit stones of the new grade. Your Puppetry holds a seal so high at most: Apprentice Mortal, Adept \
				Spirit, Master Earth, Grandmaster Heaven, Saint Immortal. A puppet is bound to the best seal you carry when you seal \
				it, and to a better one you give it an order with. Seizing it wants a seal above that grade in hand; a wandering \
				puppeteer's puppets are bound at Spirit.
				- Sub-Seals: the Sub-Seal button on a puppet's page writes one on a sheet of paper. Whoever holds it right-clicks the \
				puppet: it follows them and fights for them; again, it guards where they stand; again, it holds. Any order you give it \
				yourself takes it back, and Revoke voids every Sub-Seal written for it so far.
				- Generals: a Grandmaster or a Saint can make a humanoid of an Earth frame or better a General on its page, for 8 \
				spirit stones of its frame's grade. Muster takes up to 8 of your other puppets within 16 blocks of it into its ranks: \
				out of the world, kept in it as they were, still on your list and in your slots. Deploy sets them down round it, a \
				guard guarding where it lands. A General wrecked or taken apart lets its ranks out where it stood.
				- A mind of its own: once a Saint's puppet has copied its soul whole, three more of the world's days under your control \
				(an hour) grow a mind of its own. It takes a name of its own and a bent from what it did most while it grew: Fierce \
				(blows landed; strikes harder), Watchful (time on guard or holding; sees farther and takes up a foe sooner), Steadfast \
				(harm borne; a fifth more health), Swift (ground covered; quicker on foot and wing) or Canny (arts cast; sheds heat \
				twice as fast, its art comes back sooner).""");
		page("puppet_players", Items.PLAYER_HEAD, null, "Players in Puppets", """
				A player's soul can be held in a puppet's Soul-Binding Ring.
				- Against their will: a player slain by you or one of your puppets within 16 blocks of one of your puppets whose ring is \
				empty. Their body falls as any body does; at the respawn they are in the puppet. A devilish deed. The gamerule \
				puppetSoulBinding turns this off.
				- Willingly: on a hollow puppet's Command Seal page, beside it, Enter it (pressed twice): your body dies and your soul \
				goes in, free. Or Offer to the player beside you: their screen shows the offer, to Accept or Decline, and if they accept \
				their soul is held in it.
				- By Soul Projection: your nascent soul, out of its body, right-clicks a puppet (the reach and the qi of a possession; its \
				realm is no bar). Your own hollow puppet you enter for good, as Enter it does; another's hollow puppet holds you in its \
				ring, its puppeteer's to steer, until you struggle free (only a player's puppet: an NPC puppeteer's seal holds its own \
				shut). A soul in it already you drive out if it stands below your highest path, realm and stage (a beast's or a \
				cultivator's soul, or a copy, is gone; a player's goes on as from a wrecked puppet, and only where players may fight); \
				one as strong as you or stronger holds its place. Your soul goes home first and your body dies where it sat.
				- Your soul's screen opens as you wake in the puppet. While you are held your inventory key opens it. On it: Let go, \
				Struggle and Its board, and once the puppet is yours, Leave it, Its board, and Your puppets (your list, to order your \
				other puppets).
				- Circuits: the first tab of your menu, in the Cultivation tab's place (a puppet never cultivates), is the puppet's \
				board. Your own body's you paint with your own qi, with Leave it and Your puppets under its Soul line. Your captor's you \
				only look at: its command line, the line from its core to its heart that holds you, glows violet, the cell your \
				struggle cuts next fills as you cut it (each cell's seconds shown as you point at it), and Struggle and Let go wait \
				under its Soul line.
				- Held: you watch through its eyes and can't look away; chat is your voice. Let go at any time and you die as any death \
				goes (a nascent soul lingers there, free to take another body as the dead do). While your puppeteer controls it (they in \
				the world with it; you, logged out or not), its circuits copy you: after an hour (three of the world's days) the copy is \
				whole, your own soul is pushed out to the Netherworld, and the puppet keeps your name and your look.
				- Struggle (Puppetry at least your puppeteer's, or your own realm above the puppet's): from within you take its command \
				line, from the core toward its heart, a cell every 30 seconds, half that for each rank or realm above, four times as long \
				where a ward keeps it. Your puppeteer is told and can paint the cells again. With no line of theirs left to its heart, you \
				are free.
				- Your puppeteer's page: Release (you play it), Control (you watch again), Sever (free for good). With your puppeteer \
				away you play it until they come back; with your puppeteer slain you are free.
				- Playing it: you ride inside it and move it as your own body, a bee flying where you look; left-click strikes with its \
				blow, the cast key looses its art. Everything else as ever: your pack, doors, chests and beings to use, digging, taking \
				things up (a puppet never sleeps, and rides nothing else). No one sees you, nothing strikes you but through it, and you \
				neither hunger, age nor cultivate. A free soul's board paints its lines with its own qi, no brush needed. Leave it \
				steps you out of it (it stays yours, hollow), and your soul goes on as after any death; wrecked, it sends your soul on the same way.
				Seizing a puppet that is a player's own body takes half a minute of the seal held on it.""");
		page("circuit_diagrams", ModItems.CIRCUIT_DIAGRAM, null, "Circuit Diagrams", """
				The Copy button on a board copies it onto a sheet of paper with four strokes of the brush: a Circuit Diagram. Hold a \
				diagram while painting a board of the same make and grade, and the Path button lays it over the board after your own \
				Circuit Path. Strokes above your rank show grey.
				The Bronze Puppets of the secret realms carry torn Circuit Fragments: quarters of the diagrams the puppeteers of old drew. \
				With all four quarters of one diagram in your pack, right-click one to join them into an Ancient Circuit Diagram, the \
				best layout there is for its frame.""");
		page("puppet_army", ModBlocks.PUPPET_FACTORY, null, "The Linked Army", """
				Puppets of a Grandmaster's making can stand together as one army.
				- Link Knot (Grandmaster; key L on the board): painted against the heart of command, a vein of the heart coming in through it. \
				Your linked puppets within 16 blocks of each other strike harder for each other, 3 in a hundred for each, 30 at most. They pass \
				your orders on too: a linked puppet beyond your reach hears you through a chain of your linked puppets, each within 16 blocks of \
				the next, from one that hears you itself. A Grandmaster's or a Saint's Circuit Path draws one.
				- Formations: four or more of your linked puppets fighting one foe spread round it. Standing close round it on every side, they \
				lock it: it can't move, jump or fly, and each second it is crushed for a quarter of their blows together.
				- Puppet Factory: give it a Circuit Diagram, a frame's forging matter and 4 spirit stones of its grade, and a demon core for each \
				puppet. While you are in the world it builds copies of the diagram's layout, within your slots and your Puppetry, and stands \
				them on itself. It mends your puppets within 8 blocks too: a cut line every 5 seconds, and their health for a piece of their \
				frame's matter. Its button switches it to repair only.
				@craft puppet_factory
				- Overseer Core: keeps your Circuit Diagrams. Every cut and every overheating of your puppets in fights is recorded by their \
				design, and shows on its diagrams as a wear map: on its screen, and over the board when you hold the diagram at the bench. \
				Puppets get better as you redraw them, not on their own.
				@craft overseer_core
				- Knowing the enemy's circuits: wreck a puppet that isn't yours and you know its design. Against every puppet built to it you \
				strike a quarter harder, your blows cut its weakest lines, and seizing it wants a rank less. Its Circuit Diagram lies in its wreck.
				- Self-repair: pour a Spring of the Ancients into your puppet (right-click it with the bottle). From then on it mends its own cut \
				lines, one every 20 seconds. The spring stays in its frame if you take it apart.
				- Shielded core: a demon core crafted with 4 Jade and 4 Obsidian is shielded. In the lower realms a puppet above Heavenly Being \
				Grand Perfection stands at half its strength, and another's Realm Suppress halves any puppet; a shielded core keeps it whole.
				- Self-destruct: the button at the head of a puppet's page (pressed twice). A moment later it bursts, six times its blow to all \
				round it (a quarter of that at the edge, wider for higher frames), never you or yours, no block broken. Its core goes with it; \
				a player's soul in it dies as any death goes.""");

		// ======================================================= Legends =======================================================
		chapter("legends", ModItems.legend(Legend.GANJIANG), Hint.SEEK, "Legends");
		page("legends", ModItems.legend(Legend.MOYE), "arts/legends", "Legendary Weapons", """
				Some weapons were never made at any forge you know. The legends say each was made once, long ago, and there is only one of \
				each in all the worlds. The world's cultivators talk of them: ask them for rumours.
				@items ganjiang moye tribulation_spear xuanyuan_sword sun_shooting_bow sea_fixing_needle
				@items pangu_axe azure_dragon_glaive white_tiger_saber vermilion_bird_fan black_tortoise_mace yellow_dragon_seal
				- One of a kind: there is only ever one true one. A copy, from a command or the creative menu, is a hollow echo with no \
				power at all.
				- Too heavy for the weak: below the lowest realm that can wield it, it slips from your hand.
				- Bonding: its powers answer only its owner. Meditate with it in your main hand for two minutes to bond with it. Whoever \
				takes it after you, from your body or anywhere else, must bond with it anew.
				- Awakening: it grows with you. Its powers wake in three stages, at its lowest realm, two realms above that and four \
				realms above that, and each stage hits harder than the last.
				- It comes back: one that falls out of the world or is left lying until it vanishes returns to its resting place a day \
				later, its trial or its keeper with it.""");
		page("ganjiang_moye", ModItems.legend(Legend.GANJIANG), "arts/legend_ganjiang_moye", "Ganjiang and Moye", """
				The paired swords, yang and yin, wielded from Core Formation.
				@items ganjiang moye
				- Ganjiang sleeps in a sword tomb on a mountain of the Overworld. Come near it and the tomb's old blades rise against you, \
				in two waves. Beat them both, then right-click the stone to draw the sword.
				- Moye lies in a yin pool among the Other Shore's flowers in the Netherworld. Come near and a woman's ghost rises from the \
				pool with the sword in her hand. Beat her and she drops it.
				- Ganjiang's blows add fire qi and set your foes burning. Moye's add yin, which passes armour, and chill them, and her \
				blows reach the dead in full.
				- Hold one in each hand, both bonded to you, and every blow strikes twice: yang fire and yin cold.
				- Right-click: Twin Dragons. A spirit of each sword you hold flies out and fights for you for a while. It costs 8 \
				percent of your qi.""");
		page("tribulation_spear", ModItems.legend(Legend.TRIBULATION_SPEAR), "arts/legend_tribulation_spear", Hint.IMMORTAL,
				"Heaven's Tribulation Spear", """
				A bolt of heavenly tribulation that never fell, wielded from True Immortal. Lei Zhen the Tribulation Breaker tamed it long \
				ago, and it drove him mad.
				@items tribulation_spear
				- Lei Zhen roams the Immortal Realm under his own storm. He is a Golden Immortal, and he attacks anyone who comes into his \
				consciousness. Slay him and he drops the spear.
				- To tame it, meditate with it in your main hand for two minutes, then survive the three bolts it calls down on you.
				- Each blow's lightning leaps on into the foes around its target.
				- Right-click: Heaven's Brand. A tribulation bolt strikes the foe you look at, for 10 percent of your qi. A player it \
				strikes is branded: every heavenly tribulation they face from then on brings more bolts, for good, up to twice as many.
				- Hold it in your hand through your own heavenly tribulation and it drinks every third bolt. None of those reach you, and \
				each one it drinks makes it a little stronger, for good.""");
		page("xuanyuan_sword", ModItems.legend(Legend.XUANYUAN), "arts/legend_xuanyuan", "The Xuanyuan Sword", """
				The Yellow Emperor's holy sword, the bane of evil, wielded from Nascent Soul by the righteous alone.
				@items xuanyuan_sword
				- It rests in a stone on a jade shrine at the highest peak near the heart of the Jade Firmament. Only a righteous \
				cultivator can draw it.
				- Drawing it wakes the shade of Chiyou, the war god the Yellow Emperor slew. The ox-headed shade hunts whoever drew the \
				sword. Strike it down, or get far enough away, and it is gone.
				- It will not stay with the devilish. If one of them holds it, it flies back to its stone. Its powers answer its owner \
				only while they are righteous.
				- Its blows add golden qi, twice as much against the devilish, demons and the dead, and they reach the dead in full.
				- Right-click: Yellow Emperor's Judgement. The sword falls from the sky, vast, where you look, twice as hard on the evil. \
				It costs 10 percent of your qi.""");
		page("sun_shooting_bow", ModItems.legend(Legend.SUN_BOW), "arts/legend_sun_bow", Hint.VENTURE, "The Sun-Shooting Bow", """
				The bow that shot down the suns, wielded from Heavenly Being.
				@items sun_shooting_bow
				- A dead sun fell on a barren or ashen world of the Astral Realm near the Overworld, most often one of its own sun's \
				(the rumours of it name the world), on its east-facing side. The bow lies in the cinder at the heart of its crater.
				- The Golden Crow keeps the crater, and rises when you come near. While it lives, the bow cannot be drawn.
				- It needs no arrows. Draw it and let go, and it looses an arrow of sun qi that burns what it strikes.
				- Sneak and let go at full draw: Falling Sun. A sun falls where you aim and bursts into sunfire. It costs 10 percent of \
				your qi.""");
		page("sea_fixing_needle", ModItems.legend(Legend.SEA_NEEDLE), "arts/legend_sea_needle", Hint.IMMORTAL, "The Sea-Fixing Needle", """
				The gold-banded iron pillar that once held the East Sea still, wielded from Entering Nirvana.
				@items sea_fixing_needle
				- It stands as a pillar over the Immortal Realm's open sea of clouds. Lay your hand on it at Entering Nirvana or above \
				and it shrinks into your hand.
				- Pulling it shakes the sea: everyone near is thrown back, and Ao Guang, Dragon King of the East Sea, rises to take it \
				back. He is a True Immortal.
				- You keep it behind your ear: it is never dropped when you die.
				- Its blows add earth qi and throw your foe back.
				- Right-click: As You Will. It stretches out where you look, striking everyone along it. Sneak and right-click: it grows \
				to a mountain and comes down where you look. Each costs 10 percent of your qi.""");
		page("pangu_axe", ModItems.legend(Legend.PANGU_AXE), "arts/legend_pangu_axe", Hint.IMMORTAL, "Pangu's Axe", """
				The axe that split heaven from earth, wielded from Earth Immortal, the realm past True Immortal.
				@items pangu_axe
				- It lies in the heart of the Primordial Chaos, out in the Immortal Realm's Chaos Frontier. Slay the Chaos and the axe \
				falls out of it. Lost, it is in the heart of the next Chaos.
				- Its blows add metal qi, and they pass every ward: no aura, Golden Bell, ward or protective jade turns them.
				- No barrier holds against it. Its wielder can break any barrier, and every blow on one shatters it.
				- Foes' Law domains have no hold on its wielder, and a blow on a domain's owner folds their domain.
				- Right-click: Split Heaven and Earth. A cleave runs along the land where you look and a tear in space opens down its \
				length. Everyone near it is struck and thrown aside, and every barrier and Law domain on it breaks. A player's also \
				splits the land. It costs 10 percent of your qi.""");
		page("venerables_weapons", ModItems.legend(Legend.AZURE_GLAIVE), "arts/legend_venerables", Hint.IMMORTAL, "The Venerables' Weapons", """
				The Four Symbols and the Yellow Dragon: the Celestial Court's five Heavenly Venerables each hold the strongest weapon of their \
				element, wielded from True Immortal.
				@items azure_dragon_glaive white_tiger_saber vermilion_bird_fan black_tortoise_mace yellow_dragon_seal
				- Azure Dragon Glaive (wood): its roots slow. Art: Azure Dragon.
				- White Tiger Saber (metal): the keenest edge. Art: White Tiger's Pounce.
				- Vermilion Bird Fan (fire): sets foes burning. Art: Vermilion Bird's Descent.
				- Black Tortoise Mace (water): chills and throws. Art: Black Tortoise Bastion.
				- Yellow Dragon Seal (earth): staggers, and brings fliers down. Art: Seal of Ten Thousand Mountains.
				- Each weapon's art is its symbol's own, cast through the weapon at your own realm, for 10 percent of your qi.
				- Dao Duel: a General of the Court can challenge a Venerable for its weapon. Talk to it, choose Spar, then the Dao Duel, \
				holding 32 Court Merit Tokens as your stake. It holds back to your realm. Win, and it hands you its weapon and keeps \
				its post; lose, and it keeps the tokens. One Dao Duel a day with each Venerable.
				- A Venerable's weapon that is lost returns to its Venerable's hand.""");

		// ================================================= Sects and Cultivators =================================================
		chapter("sects", ModItems.SECT_PASS, Hint.SEEK, "Sects and Cultivators");
		page("cultivators", Items.PLAYER_HEAD, null, "Cultivators", """
				The world is full of cultivators: wandering rogues, hermits in seclusion, and sect disciples. Each has a realm (your \
				consciousness domain shows it), a temperament and an alignment.
				They live their own lives: they cultivate, travel, spar, trade and break through, and some of them die. Talk to them, and \
				most will have something to tell you.""");
		page("talking", Items.WRITABLE_BOOK, null, "Talking", """
				Right-click a cultivator to talk. The talk wheel offers Greet, Ask, Spar, Trade, Gift and Provoke.
				- Ask: about them, their sect, rumours, and what they could teach or sell you.
				- Trade: buy and sell for spirit stones.
				- Gift: give them something they value to raise their regard for you.
				Mind your manners with cultivators far above your realm.""");
		page("regard", Items.GOLD_NUGGET, "sects/root", "Regard", """
				Every cultivator has a regard for you, ranging from Hostile through Polite, Courteous, Warm and Trusted up to Sworn. \
				Greetings, gifts and spars raise it; provoking or harming them lowers it.
				The warmer their regard, the better their prices, and the more they will sell you and teach you.""");
		page("alignment", Items.SHIELD, null, "Alignment", """
				Alignment runs from Devilish through Neutral to Righteous. Neutral cultivators keep the peace unless provoked, while \
				righteous and devilish ones attack each other on sight, except in the Immortal Realm. Sects treat you according to your \
				alignment.
				Cultivators below Entering Nirvana run from someone of the other path a realm or more above them. From Entering Nirvana \
				up, they stand their ground.
				Killing a cultivator who didn't provoke you makes your alignment more devilish; killing devilish cultivators makes it more \
				righteous.""");
		page("sparring", Items.WOODEN_SWORD, "sects/root", "Sparring", """
				Ask a cultivator to spar: a friendly bout with pulled blows that ends when one side drops to half health, not a fight to the \
				death. You can bet spirit stones on it.
				Winning spars earns respect, and some sects' entrance trials are spars.""");
		page("sects", ModBlocks.FORMATION_CORE, null, "Sects", """
				Sects are villages of cultivators built around a main hall, protected by the barrier of their Formation Core. A gate stands \
				on the road in, watched by gate guards, and the members follow a daily routine of lectures, practice, sleep and night watch.
				A sect's library keeps Art Manuals and Method Manuals, and its sealed treasury holds its riches. Members are ranked by strength, from Outer \
				Disciples up to the Sect Master. Demon clans live the same way, each made up of a single race.""");
		page("barriers", Items.GLASS, null, "Protective Formations", """
				A Formation Core raises a barrier around itself that only its sect (or its owner) can pass, and no monsters spawn inside it. \
				A cultivator at least as strong as the formation can slowly break through. Break the core, or let it run out of qi, and the \
				whole barrier falls.
				Craft a Formation Core of your own to raise a barrier for yourself and the people you trust. It rises with you as you break \
				through, and keeps its strength if your realm ever falls.
				@craft formation_core""");
		page("concealment", ModBlocks.FORMATION_CORE, null, "Concealment", """
				A Formation Core you own can also raise a concealment: its second tab. Inside its sphere, everyone else sees the land as it \
				was before any player changed it. Your buildings, your digging, the barrier itself, and the players inside are all hidden, \
				along with their sounds and particles.
				- You, the players you trust, and anyone stronger than you see through it. Walking inside reveals nothing.
				- It hides, but it doesn't block: outsiders walk straight through what they can't see, and over the ground they see. They \
				can't mine or use the hidden blocks. Raise the barrier as well to keep them out: with both up, your home is unseen and \
				no one can enter.
				- It keeps your land: what anyone but you and the players you trust mines, blasts, burns or breaks with a spell inside it \
				only looks done, to them and everyone else. For you and the players you trust it never happened, and when the concealment \
				comes down the land is as you know it. Outside its sphere, their destruction is real.
				- A new block they place inside it, on empty air or over grass, is there for them and everyone else, but not for you and \
				the players you trust: you can't see or touch it, you walk straight through it, and building on the spot pops it off. When \
				the concealment comes down, it is simply there.
				- It has its own radius and switch, and costs three quarters of a barrier's upkeep, from the same Qi Veins and store. Both \
				can run at once if your veins carry them. When the qi runs short, the concealment falls before the barrier does.
				- Mastery of formations lowers both upkeeps, and keeping them up teaches it.
				The world remembers what stood in every spot players have changed, so a concealment raised long after you built still \
				hides everything.""");
		page("joining", ModItems.SECT_PASS, "sects/root", "Joining a Sect", """
				Ask any sect member to join. A disciple will send you to an elder, who judges you: most set an entrance trial, a spar that \
				you must either win or last to the end. A gifted physique, or an elder whose regard for you is Warm, may let you in without \
				one.
				As a disciple you can pass the barrier, and you cultivate faster on the sect's grounds. Follow the treasury's rules: a thief \
				is warned once, then expelled.""");
		page("rising", Items.LECTERN, "sects/joined", Hint.SECT, "Rising in a Sect", """
				Your title in a sect depends on your strength compared with its members: Outer Disciple, Inner Disciple, Elder or Grand \
				Elder. It changes as you, or they, break through. Elders may open the treasury.
				The Sect tab shows your sect, your title, the sect's regard for you, and its members.""");
		page("player_sects", ModBlocks.SECT_PLAQUE, NS, Hint.CULTIVATE, "A Sect of Your Own", """
				From Nascent Soul on, you can found a sect of your own at your own Formation Core, on its Sect page.
				- You must belong to no sect, and your core's barrier must be up with at least three meditation mats inside it, in a world \
				with sects of its own, on no other sect's land. Name your sect: its path is yours, a demon founds a clan of their race, and \
				one who tempers only the body founds a body sect. On the core of a fallen sect you claimed, that sect lives again under you.
				- Its places are its meditation mats inside the barrier: up to 9 at Nascent Soul, 12 at Heavenly Being, 16 at Four Axis, 20 \
				at Dao Integration and 24 from Void Shattering on. About one aspirant a day comes while there is room, most at the weakest \
				realm of the world and now and then a stronger one. You are its Sect Master, and its cultivators are titled under you, a \
				Grand Elder at most.
				@craft sect_plaque
				- Hang Sect Plaques by your gates: aspirants come in there, and its guards keep them. A Heaven Altar inside the barrier is \
				its Altar of Heaven.
				- Its cultivators bring tribute every day, more the stronger they are, kept for up to thirty days: collect it at the core.
				- It keeps a mission board of its own on its plaza, where you send its cultivators out on errands.
				- Players join only when you invite them from the Sect page. They accept on their own Sect tab, or with the link in their \
				chat. Cast anyone out from the Sect page or the Sect tab.
				- Disband it at the core. If its core is broken, it breaks up. Either way its cultivators go their own ways, and its players \
				belong to no sect.""");
		page("personal_disciple", Items.WRITABLE_BOOK, null, "A Disciple of Your Own", """
				You can take one cultivator as your own disciple, through talk: "Will you be my disciple?" It must be weaker than you, \
				no elder, and either one of your own sect or a wanderer who thinks warmly of you.
				- Your disciple follows you and fights for you with its own spells. In talk ("Disciple, hear me.") tell it to follow you, \
				to stay where it is, or to guard the place you stand. While you are away, it waits for you in meditation.
				- Pick its method from the heaven methods you know, and teach it the war arts you know, Sword Intent and Blood Battle, \
				once its realm is high enough.
				- Within 32 blocks of you it cultivates half again as fast, walking or not. It can reach the Lists, and it may outgrow you.
				- At the gate of a new realm it asks you for a pill: that breakthrough's own, or a Cultivation Pill. Give it as a gift and \
				it breaks through at once. Without one, it tries on its own after a day.
				- A righteous disciple thinks less of you when it sees you kill the innocent or do other devilish things, and in the end \
				it leaves you.
				- If your disciple dies, a week must pass before you take another. You can also let it go its own way at any time.""");
		page("sect_errands", ModBlocks.MISSION_BOARD, NS, Hint.CULTIVATE, "Sending Your Disciples Out", """
				A sect of your own keeps a mission board on its plaza, by its Formation Core. As its founder you have a Send Out page on \
				it, where you send its cultivators out on errands.
				- Hunt: a demon beast of the realm you pick, from Qi Refining to Core Formation, 400 to 900 blocks out. About two days. \
				They bring back its demon core, its hide and meat.
				- Herbs: spirit herbs 250 to 600 blocks out. About a day. The stronger they are, the older and rarer the herbs.
				- Secret Realm: into a secret realm of your world, only while one stands open. About three days. Spirit stones, and now \
				and then a rarity.
				- Letter: to the nearest other sect, which thinks better of you for it. About a day.
				- At most a third of your cultivators can be out at once, and the page warns you when a task is above the one you send.
				- They really travel. Out of everyone's sight they go on unseen, but come near and you find them on the road or at their \
				hunting ground, to be met, talked to, or fought. One who goes into a secret realm stays inside until their time is up.
				- When their time is up they come back with the spoils; or wounded, with half of them, to rest a few days; or now and \
				then broken through on the road. Some never come back, the likelier the further the task stood above them: the sect \
				mourns them, and it is talked of nearby.
				- The spoils wait at your Formation Core. Collect on its Sect page takes them with the tribute.""");
		page("missions", ModBlocks.MISSION_BOARD, "sects/joined", Hint.SECT, "The Mission Board", """
				Every sect keeps a mission board on its plaza, by its Formation Core. Each day it posts five missions for each of its \
				disciples, fitted to their realm: Easy, Fitting or Hard. You may hold three at once.
				@items mission_board mission_slip sealed_letter
				- Hunt a beast that troubles the sect's lands, or purge a cultivator who preys on its people. Hold the mission's slip to be \
				shown the way: the quarry comes out, glowing, when you draw near, and fights only you.
				- Gather what the sect's stores want, or brew pills and forge artifacts for it, and hand them in at the board.
				- Carry a sealed letter to another sect, and hand it to any of its people.
				- Keep watch at the gate for three minutes while waves come at it.
				A mission seen through pays Contribution and raises the sect's regard for you; one left to lapse lowers it. Spend \
				Contribution at the board's exchange on pills, herbs, manuals, artifacts and more. The better wares are kept for Inner \
				Disciples and Elders. If you leave the sect, your Contribution stays with it.""");
		page("address", Items.GOLD_INGOT, "sects/root", "Forms of Address", """
				Cultivators address you according to your realm and theirs: those below you are polite or humble, and those above you talk \
				down to you. If you stand four or more realms above a cultivator, they kneel before you.
				Within your sect, members below you address you by your title.""");
		page("titles", Items.NAME_TAG, VS, Hint.CULTIVATE, "A Title of Your Own", """
				From Void Shattering on, you can take a title of your own: type it into the field on the Cultivation tab and press Enter. It \
				is announced to the whole world and shown above your name.""");
		page("court", ModItems.COURT_MERIT_TOKEN, "worlds/immortal_realm", Hint.VENTURE, "The Celestial Court", """
				The Immortal Realm's court: the Heavenly King on the throne, five Heavenly Venerables in their halls, and the Immortal \
				Generals at its gate.
				Ask a Venerable to join its service. You earn merit by standing watch at the Southern Heavenly Gate, slaying devilish \
				immortals and fighting the primordial beasts. Merit raises your rank from Officer to Captain and General, and the \
				Quartermaster trades goods for it.""");

		// ================================================= Beasts and Bloodlines =================================================
		chapter("beasts", ModItems.DEMON_CORE, Hint.BLOOD, "Beasts and Bloodlines");
		page("demon_beasts", Items.BONE, null, "Demon Beasts", """
				Beasts with cultivation of their own roam the wilds, from Qi Refining up to Core Formation. They are as strong as \
				cultivators of the same rank, and the stronger they are, the bigger they grow. Your consciousness domain shows their realm.
				Each kind lives in its own lands and has its own way of fighting.""");
		page("demon_cores", ModItems.DEMON_CORE, "arts/demon_core", Hint.FIND, "Demon Cores", """
				A slain demon beast may drop its demon core; the higher its rank, the more likely. A core records the beast's realm, stage \
				and element, and its look shows its realm. One whose Demon Path practises Core Devouring can eat it (see The Blood's Other \
				Ways, in Methods and Arts).
				Beasts related to a demon race may also drop a phial of that race's blood.""");
		page("bloodlines", ModItems.DEMON_BLOOD, null, "Bloodlines", """
				When you first join, you choose your bloodline, once and for good: Human, or one of the demon races (Tiger, Lizard, Fox or \
				Dragon), each in three colourings.
				A demon is born with a demon core, so its Demon Path and its heaven path have both already begun. Each race has its own \
				gifts.""");
		page("demon_path", Items.CRIMSON_FUNGUS, "sects/bloodline", "The Demon Path", """
				A third path beside the heaven path and the ghost path, with the same realms and stages and its own cultivation bar. You can \
				walk it alongside the heaven path.
				At a realm's Grand Perfection, the Demon Path can only break through once you have drunk your race's blood of the next \
				realm: unlike the heaven and ghost paths, it never breaks through without it. Your blood is your method's volume, too \
				(Bloodline Purification: see Methods and Arts).""");
		page("demon_blood", ModItems.DEMON_BLOOD, "sects/bloodline", "Demon Blood", """
				Tiger, Lizard, Fox and Dragon Blood, each of a certain realm, drunk like a potion. Demons of that race drop it, and so do \
				wild beasts related to it.
				- A demon can only drink its own race's blood, which opens the way for its Demon Path to break through.
				- A human who drinks it forms a demon core and becomes a half-blood: human in looks, with half the race's gifts. Each drink \
				makes the blood purer. A drink that would turn you completely into that race is refused with a warning, unless you drink it \
				while sneaking. There is no way back.""");
		page("primeval_blood_essence", ModItems.PRIMEVAL_BLOOD_ESSENCE, "worlds/secret_realm", "Primeval Blood Essence", """
				The blood of the primeval dragon whose bones lie in the Primeval Beast Graveyard, the blood every beast's blood came from: \
				that realm's Great Inheritance.
				- A demon who drinks it wakes its blood a realm further, as far as Entering Nirvana.
				- A half-blood's own race's blood grows purer, as if it had drunk that race's blood a realm above its other paths.
				- A human who drinks it wakes a dragon's blood in them and becomes a Dragon half-blood. You are warned first, and must \
				drink it sneaking: there is no way back.
				The dead and mortals can't drink it.""");
		page("clans", Items.RED_NETHER_BRICKS, "sects/bloodline|sects/root", Hint.SEEK, "Demon Clans", """
				A demon clan is a sect of a single demon race, led by its Clan Head. It works like a sect: it has a barrier, a treasury and \
				titles by strength. Its members are demons of that race, cultivating the Demon Path.
				A clan only takes in demons of its own race.""");
		page("great_beasts", ModItems.DEMON_BLOOD, "arts/elder_beast|worlds/battlefield", Hint.HUNT, "The Elder Beasts", """
				On the Great Void's Ancient Battlefields, each pool of blood holds a phial of a demon race's blood. Come near, and that \
				race's elder rises out of the pool to guard it: the Elder White Tiger, the Nine-Tailed Fox, the Mountain-Bearing Lizard King \
				or the Azure Dragon.
				They stay by their pools, and leave alone anyone a realm or more above them.""");
		page("primordials", Items.DRAGON_HEAD, "arts/primordial_beast|worlds/immortal_realm", Hint.HUNT, "Primordial Beasts", """
				The Immortal Realm's world bosses, one of each at a time: the Kun-Peng, the True Phoenix and the True Dragon, each stronger \
				than a True Immortal at its peak. A fourth, the Primordial Chaos, lurks far out in the Chaos Frontier.
				The Heavenly Venerables know where to find them, and the Court rewards those who fight them.""");

		// ======================================================= Bestiary =======================================================
		// The user's pick, 2026-10-28: a page for every creature, sealed until it is seen up close (CodexState), its picture first.
		chapter("bestiary", Items.SPYGLASS, Hint.SIGHT, "Bestiary");
		creature("iron_hide_boar", ModItems.beastEgg(BeastKind.IRON_HIDE_BOAR), "Iron-Hide Boar", """
				A boar whose hide is as hard as iron plate. When anything comes near, it lowers its head and charges in a straight line, \
				throwing back whatever it hits. It roams forests, taiga, plains and meadows.""");
		creature("shadow_wolf", ModItems.beastEgg(BeastKind.SHADOW_WOLF), "Shadow Wolf", """
				Dark wolves that hunt in packs of three to five and fight as one: hurt one and the whole pack turns on you. At night \
				they hunt harder still. They run through taiga, dark forests and snowy lands.""");
		creature("jade_viper", ModItems.beastEgg(BeastKind.JADE_VIPER), "Jade Viper", """
				A green viper whose bite poisons, and the stronger the viper, the worse its venom. It hides in jungles, swamps and \
				flower forests. Kin to the lizard race, it sometimes drops a phial of Lizard Blood.""");
		creature("rock_shell_turtle", ModItems.beastEgg(BeastKind.ROCK_SHELL_TURTLE), "Rock-Shell Turtle", """
				A peaceful turtle with a shell of stone. It only fights back, and when hurt it draws into its shell, where little can \
				reach it. It lives on beaches, on riverbanks and in swamps.""");
		creature("wind_hawk", ModItems.beastEgg(BeastKind.WIND_HAWK), "Wind Hawk", """
				A hawk that circles high above mountains, hills and badlands, dives on its prey and climbs away again before you can \
				strike back.""");
		creature("fire_monkey", ModItems.beastEgg(BeastKind.FIRE_MONKEY), "Fire Monkey", """
				Monkeys that come in troops of two or three and hurl burning stones from a distance. They live in jungles, savannas, \
				badlands and deserts.""");
		creature("bloodfang_tiger", ModItems.beastEgg(BeastKind.BLOODFANG_TIGER), "Bloodfang Tiger", """
				A red-striped tiger that leaps onto its prey from a distance. It hunts in jungles, savannas and dark forests. Kin to \
				the tiger race, it sometimes drops a phial of Tiger Blood.""");
		creature("frost_ape", ModItems.beastEgg(BeastKind.FROST_APE), "Frost Ape", """
				A great white ape of the snowfields. It slams the ground with a burst of frost that slows everything around it. It \
				lives on snowy plains, slopes and peaks.""");
		creature("earthquake_bear", ModItems.beastEgg(BeastKind.EARTHQUAKE_BEAR), "Earthquake Bear", """
				A huge bear whose pounding makes the ground heave around it. It is found in taiga, on windswept hills and on stony \
				peaks.""");
		creature("iron_jaw_crocodile", ModItems.beastEgg(BeastKind.IRON_JAW_CROCODILE), "Iron-Jaw Crocodile", """
				Its bite holds on, and in the water it drags you under. It lurks in swamps, rivers and jungle waters. Kin to the \
				lizard race, it sometimes drops a phial of Lizard Blood.""");
		creature("lightning_antelope", ModItems.beastEgg(BeastKind.LIGHTNING_ANTELOPE), "Lightning Antelope", """
				A swift antelope that grazes in small herds on savannas, plains and meadows. It only fights back, charging with a \
				spark that slows whatever it hits.""");
		creature("ember_fox", ModItems.beastEgg(BeastKind.EMBER_FOX), "Ember Fox", """
				A fiery fox that breathes flame in a cone before it. It lives in deserts, badlands and savannas. Kin to the fox race, \
				it sometimes drops a phial of Fox Blood.""");
		creature("golden_winged_roc", ModItems.beastEgg(BeastKind.GOLDEN_WINGED_ROC), "Golden-Winged Roc", """
				A great golden bird of the high peaks. It circles, then dives, and the gust from its wings throws back everything \
				near it.""");
		creature("jade_scaled_python", ModItems.beastEgg(BeastKind.JADE_SCALED_PYTHON), "Jade-Scaled Python", """
				A vast serpent that coils around its prey, holding and crushing it. It hides in jungles and swamps. Kin to the lizard \
				race, it sometimes drops a phial of Lizard Blood.""");
		creature("horned_thunder_rhino", ModItems.beastEgg(BeastKind.HORNED_THUNDER_RHINO), "Horned Thunder Rhino", """
				A grey rhino whose charge stuns whatever it hits. It roams savannas, badlands and plains.""");
		creature("flood_dragon", ModItems.beastEgg(BeastKind.FLOOD_DRAGON), "Flood Dragon", """
				A dragon of the seas and rivers that never leaves the water. It strikes from afar with jets of water that knock you \
				back. Kin to the dragon race, it sometimes drops a phial of Dragon Blood.""");
		creature("elder_white_tiger", ModItems.beastEgg(BeastKind.ELDER_WHITE_TIGER), "Elder White Tiger", """
				The tiger race's elder. It rises from a pool of Tiger Blood on the Great Void's Ancient Battlefields to guard it, and \
				its pounce reaches far. It leaves alone anyone a realm or more above it.""");
		creature("nine_tailed_fox", ModItems.beastEgg(BeastKind.NINE_TAILED_FOX), "Nine-Tailed Fox", """
				The fox race's elder, guarding a pool of Fox Blood on the Great Void's Ancient Battlefields. Its fire breath reaches far. \
				It leaves alone anyone a realm or more above it.""");
		creature("mountain_lizard_king", ModItems.beastEgg(BeastKind.MOUNTAIN_LIZARD_KING), "Mountain-Bearing Lizard King", """
				The lizard race's elder, guarding a pool of Lizard Blood on the Great Void's Ancient Battlefields. When it pounds the \
				ground, the land heaves far around it. It leaves alone anyone a realm or more above it.""");
		creature("azure_dragon", ModItems.beastEgg(BeastKind.AZURE_DRAGON), "Azure Dragon", """
				The dragon race's elder, guarding a pool of Dragon Blood on the Great Void's Ancient Battlefields. It flies, circles \
				and dives with a great gust. It leaves alone anyone a realm or more above it.""");
		creature("kun_peng", ModItems.beastEgg(BeastKind.KUN_PENG), "Kun-Peng", """
				A fish as vast as an island, swimming in the Immortal Realm's sea of clouds. Bring it to half its strength and it \
				breaks from the clouds as the Peng, a bird whose wings cover the sky. It drops the Art Manual of a True Immortal \
				scripture of its element.""");
		creature("true_phoenix", ModItems.beastEgg(BeastKind.TRUE_PHOENIX), "True Phoenix", """
				A bird of fire that circles the Immortal Realm. Strike it down once and it falls as an ember and is reborn from its \
				ashes: you must slay it twice. It drops True Immortal Fox Blood.""");
		creature("true_dragon", ModItems.beastEgg(BeastKind.TRUE_DRAGON), "True Dragon", """
				The longest of the primordial beasts. It brings a storm with it and calls lightning down on its foes. It drops True \
				Immortal Dragon Blood.""");
		creature("primordial_chaos", ModItems.beastEgg(BeastKind.PRIMORDIAL_CHAOS), "Primordial Chaos", """
				What remains of Hundun, faceless chaos on six legs and four wings, in its lair far out in the Chaos Frontier. It is a \
				Golden Immortal, stronger than the other primordial beasts, and its Unmaking undoes what it touches. It drops Dao \
				Fragments, Chaos Origin Stones and Immortal Jade.""");
		creature("chaos_fiend", ModItems.beastEgg(BeastKind.CHAOS_FIEND), "Chaos Fiend", """
				Wraiths of smoke and stone that rise out of the Chaos Frontier's air, stronger the deeper you go. They circle their \
				prey loosing bolts of chaos, then dive to claw. They leave alone anyone a realm or more above them, and they burn away \
				in the First Flame's light.""");
		creature("golden_crow", ModItems.beastEgg(BeastKind.GOLDEN_CROW), "Golden Crow", """
				The sun's own crow, black and gold, with three legs. One keeps the crater of a dead sun on a barren world of the \
				Astral Realm, where the Sun-Shooting Bow lies in the cinder. It rises when someone comes near, and it is a Heavenly \
				Being at Grand Perfection. While it lives, the bow cannot be drawn.""");
		creature("hungry_ghost", Items.SOUL_LANTERN, "Hungry Ghost", """
				The dead who starved in life and hunger still, gaunt and cyan. They gather in packs of two to four, most often in the \
				Netherworld's Bone Wastes. Their blows strike the dead hard, and drive the Netherworld's yin into the living. A ghost \
				who disperses one takes some of its ghostly qi.""");
		creature("heart_demon", Items.ECHO_SHARD, "Heart Demon", """
				Your own shadow, risen in your Inner Realm during a qi surge from Nascent Soul on. It fights only you, matched to \
				your own strength. Slay it for a great surge of cultivation; if it wins, your soul is thrown back to your body.""");
		creature("void_vestige", Items.PHANTOM_MEMBRANE, "Vestige of the Void", """
				A black thing of the deep void, shaped like a dragonfish, larger with every stage of its strength. It hunts whoever \
				flies through open space, and the climbers of the Void Breach, but it turns away from a planet's air. It drops \
				spirit stones.""");

		// ===================================================== Worlds Beyond =====================================================
		chapter("worlds", Items.ENDER_EYE, Hint.VENTURE, "Worlds Beyond");
		page("map", Items.MAP, null, "Map of the Worlds", """
				@diagram worlds
				Every world, and which worlds lead to which. Point at a world to see the way in. A world you haven't been to yet shows \
				??? for everything else; once you have been there, it also shows its name, its qi and the realm you should reach before \
				you go.
				Qi is counted against the lower realms' qi, and ghostly qi against a soul sand valley's. A gold ring marks the world \
				you're in.""");
		page("spatial_gap", Items.OBSIDIAN, HB + "|worlds/spatial_gap", "The Spatial Gap", """
				Between the Overworld and the Jade Firmament lies the Spatial Gap, a sea of torn space. A rift at the very centre of the \
				Overworld leads into it, and so does a Spatial Tear.
				Anyone who can fly flies freely there; anyone who can't falls back out. Every block you cross in the gap counts as many \
				blocks in the world. Its pressure and storms wear you down the whole time, so bring healing. A body that heals faster than \
				the pressure presses doesn't feel it at all.
				Its storms are the real danger. Each bolt strikes the same for everyone, and armour doesn't help. Under or inside a storm \
				its winds halve your flight and carry you along with it, and in the upper layers the storms close in on whoever climbs \
				toward them. Watch for them early and go round.
				Rise through its upper layers to come out in the Jade Firmament; sink through its floor and you fall into the Overworld's \
				sky.""");
		page("jade_firmament", Items.EMERALD, HB + "|worlds/jade_firmament", "The Jade Firmament", """
				The Upper Realm: islands of jade-veined land under a jade sky, far richer in qi than the lower realms. Its sects are \
				stronger, its herbs and spirit stones richer, and its steles hold the methods of deeper realms.
				Four Axis and Dao Integration are cultivated here.""");
		page("astral", Items.AMETHYST_CLUSTER, NS + "|worlds/astral", "The Astral Realm", """
				Beyond the Overworld's sky lies space. The Overworld is one planet among thousands, circling hundreds of stars, and every \
				other planet has land of its own to explore.
				Worlds like the Overworld are made as it is, with its caves, rivers and biomes, each leaning to its kind: jungle worlds \
				all jungle, frozen worlds snowbound, mushroom worlds low isles in a deep sea. A world whose land you walked before keeps \
				the land it had.
				From Nascent Soul, fly high enough above the Overworld or the Jade Firmament and you rise out into space. Settlers live on \
				its worlds, and they have wishes of their own.
				The worlds people live on have what the Overworld has: villages, temples and ruins, sects and demon clans, wild beasts \
				and wandering cultivators. A sect is known by its world ("of" it), and the richer a world's qi, the stronger its sects, \
				though they are lower realm sects all the same: none climbs past Heavenly Being, and a disciple who becomes one leaves \
				to make their own way. Crystal worlds hold only sects, clans and settlers; barren, \
				ashen and volcanic worlds, nobody.
				Every world turns once a day, so the hour on it is where you stand: noon under its star, night on its far side, and the \
				night side you see from space is where its land has night. Come down on it and you land into that hour; its monsters, \
				beds and people keep it too. Its star stands overhead at noon on its equator and lower toward its poles.
				Sleep through a night on a world and that world alone wakes to its sunrise; home and the other worlds keep their hours.
				The stars lie all round home, above and below as well as ahead, and in space you fly where you look: forward takes you \
				up or down as you face, as fast as level flight.""");
		page("star_sight", Items.SPYGLASS, NS + "|worlds/astral", "Star Sight and Courses", """
				In space, the stars you could fly to are steady points, larger than the painted sky behind them; the nearest few wear faint \
				spikes. A far star is a speck; fly toward it and it grows, without a jump, into a sun.
				- Rest your eye on a star a moment and its name shows beside it: how far it is, how long it takes at your sprint, its \
				planets (the ones people could live on marked in jade), and whether you have been there. Inside a system, its planets too.
				- Press the course key (N) on what you're looking at to set it as your course: its bracket stays on it, and when it's \
				behind you a mark at the screen's edge points the way. Press it again to clear it. /astral where tells you the course too.
				- Arriving in a system, its name is told once. Close to a star its glare floods your sight and the edges of your view \
				burn: turn back before its fire reaches you.""");
		page("corpse_realms", Items.BONE_BLOCK, NS + "|worlds/astral", "Decaying Corpse Realms", """
				Long ago, True Immortals fell in the war between Heaven and the demons. Pieces of their bodies drifted down into the \
				Astral Realm, and each became a small world: a finger, a thigh bone, a hand, a rib cage, a spine, a demon's horn or wing, \
				hanging in the far reaches of a distant star's system, or adrift in the dark between the stars with no sun at all.
				- Each is a land on the body's upper face, under a shield, from space a faint glass dome over it: from within, an unseen \
				lid over its sky and a wall round its edge. Fly into its shield from space and you come down over the land beneath. Where \
				the land ends, cliffs drop away and the bone curves off below.
				- Below Four Axis the lid presses you back down and no tear opens through it: you leave by its gate, a ring of old bone \
				and light high over one end of the land, open three minutes at each dawn. From Four Axis on you rise straight out.
				- Their qi is thin, half the lower realms', for they are decaying, and the lower realms' cap holds there. An essence \
				hollow, where the last essence pools under a vein, holds three times that, and a sealed vault lies under its floor.
				- Under the ordinary stone lies the body: bands of bone, the decayed core, and dark red qi veins like blood vessels. Where \
				decay has broken through, the land is rot barrens: ash, bone and dead trees under a low cold mist, and nothing lives there.
				- Star Sight marks one with a bone: its name, what it was, how restless it is, and whether its shield will let you out. \
				/astral where, inside one, tells you its True Immortal and when its gate opens.""");
		page("corpse_vestiges", Items.SCULK, NS + "|worlds/astral", "Vestiges of the Corpses", """
				A corpse nobody keeps grows restless: the more while anyone is on its land, and more again when cultivators of Four Axis \
				or above fight there.
				- Restless: now and then the ground shudders, and the rot creeps out from the barrens over grass and soil, never over \
				what you've built. It recedes as the corpse quiets.
				- Stirring: by night, Vestiges crawl out of the rot, as strong as a Nascent Soul to a Heavenly Being. Put them down and \
				the corpse settles a little.
				- Groaning: its corpse-light thickens over the sky, its qi thins further, and the Vestiges come by day too.
				- Risen: the corpse's own Vestige rises, its body the fragment's own bone trailing the void behind it, as mighty as an \
				Entering Nirvana cultivator, and roams its land. Put it down and the corpse sleeps deeper. It never leaves its realm.""");
		// Part G's G2e: the Sacred Masters, taking a Seat, a keeper's powers (the vault's plan-G-sacred-masters).
		page("sacred_masters", ModBlocks.SACRED_SEAT, NS + "|worlds/astral", "Sacred Masters", """
				A corpse realm with a sun has a Seat, in the Master's Hall on its Sacred Mountain. Whoever holds it is its Sacred Master: the \
				corpse's gravekeeper, near all-powerful on its land, an ordinary Sacred Vessel off it. One Seat to a realm, one keeper to a Seat.
				- Half the realms with a sun start with an NPC keeper on the Seat, three Hall Attendants about it. One keeper in four is a Young \
				Keeper at Sacred Vessel Early, tired and longing for a successor; the rest are at its Grand Perfection: the Withered (a radiant \
				illusion over a wounded body, seen through from Void Shattering on), the Two-Faced (two minds taking turns every three days, \
				one gracious, one dangerous), the Lightless (now and then it forbids the light over its realm for a night) or the Judge.
				- At home a keeper has four times its might and fights with the realm itself. When the corpse's own Vestige rises, it steps \
				down to put it down, and remembers whoever fought beside it.
				- It keeps the realm, not its people. Kill six of them on its land, or drive its unrest up ten through Four Axis fights, and \
				you're barred for ten days (the Judge, and the Two-Faced's dangerous mind, at three and five, for thirty). Strike it, and \
				you're barred once the fight is over, if it still stands.
				- It summons the strong to its hall in soul, your body sitting safe where you stood: a Void Shattering or stronger coming onto \
				its land, one halfway to its exile, one who breaks through to Sacred Vessel there. The Young and the Withered offer their \
				Seat to the first Sacred Vessel who comes in, holds no Seat, isn't barred and has killed none of its people.
				- Kill a keeper and its realm stands unkept, its unrest up forty. One that hands its Seat on rises from its hall and leaves \
				for the Great Void, to wait on the Shore of Nirvana.""");
		page("taking_a_seat", ModBlocks.TRUE_NAME_STELE, NS + "|worlds/astral", "Taking a Seat", """
				Only a Sacred Vessel can hold a Seat, at any stage, on any path, and only one. Three ways in: an empty Seat, a Seat offered or \
				handed to you, or by force: put its NPC keeper down, then take the empty Seat. Use the Seat itself (or /astral seat take, \
				/astral seat accept) within four blocks of it.
				- The rite: kneel sixty seconds within the hall's ring, sixteen blocks round its terrace. A ring of light closes round you as \
				it goes. Leave the ring, fall or go, and it breaks.
				- The corpse resists: a Vestige crawls out of the floor for every sixteen of its unrest, up to six, the stronger the more \
				restless it is. A Seat handed on is calm. No Seat is taken while the corpse has risen.
				- The test: one white strike from the lid, as hard as a Sacred Vessel Grand Perfection's blow. Survive it and the realm \
				knows you: its sky flashes, everyone on its land and every keeper hears it, the Seat lights, and the stele before the hall \
				shows the realm's true name, by which it's known from then on.
				- The hall answers you: Jade, Vermilion, Moon or Ink. Only you break or build within its barrier.
				- Use the Seat as its keeper and its screen opens: the realm and its map, who enters (the shield open, closed or to a list, \
				your sect, exiles), the gate (its dawn, held open, sealed), who may cultivate and the best spot, offerings, the hall.""");
		page("keeper_powers", Items.LIGHTNING_ROD, NS + "|worlds/astral", "A Keeper's Powers and Burdens", """
				Holding a Seat awakens eight powers on the ability wheel, used only on your own realm's land.
				- Step (10 s): pick a place on the realm's map and you're there. Quake (30 s), Eruption (45 s), Meteor Shower (90 s) and \
				White Strike (60 s) land where you look, within 64 blocks: they hurt other players only where PvP is on, and change the \
				land for good only with spellGriefing on.
				- The Realm's Weather (once a day): clear, rain or storm over its land. Lightless Night (once a week, after dusk): no sun, \
				moon or stars, and darkness on all on its land but you, till dawn. Broadcast (60 s): your words across its whole sky.
				- At home your health and harm are four times your own. Your presence holds the corpse's unrest down; offerings at the Seat \
				lower it more, one for every Supreme spirit stone's worth.
				- Feed it: if its unrest reaches 100 while you hold the Seat, you're drawn into the corpse, thrown from the Seat, your qi \
				emptied, and a long weakness on you. The realm stands unkept till someone takes it again.
				- Bound: every gain toward Entering Nirvana counts half while you hold a Seat. Hand it on first.
				- Leaving: hand it on at the Seat to a successor standing in the hall with you, or abandon it (asked twice; its unrest up forty).
				- Fair to the offline: unrest moves only while its land is loaded; with you away and others inside, it rises at half the \
				unkept pace.""");
		page("great_void", Items.CRYING_OBSIDIAN, VS + "|worlds/great_void", "The Great Void", """
				Above the Jade Firmament: floating continents under a black-violet void full of stars, with a hundred times the lower \
				realms' qi.
				- Reach it through a Void Breach, torn high in the Jade Firmament's sky from Void Shattering on. A Dao Integration \
				cultivator can only pass through a breach held open by someone stronger.
				- The climb takes a while, through shattered space where no flight works, and the void presses on you all the way.
				- To go back down, fall off a continent's edge or tear space.
				Drifting rifts of starlight carry whoever touches them far across the void.""");
		page("holy_lands", Items.QUARTZ_PILLAR, "worlds/great_void|worlds/holy_land|worlds/demon_palace", "Holy Lands", """
				The Great Void's sects. A Holy Land is a sect of white jade and gold, led by a Sacred Vessel Patriarch; a Demon Palace is the \
				demons' version, of a single race, led by its Demon Sovereign.
				Both are rare, and both take in disciples like any sect or clan.""");
		page("battlefields", Items.SKELETON_SKULL, "worlds/great_void|worlds/battlefield", "Ancient Battlefields", """
				Lands scarred by the ancient war between Heaven and the demons: craters, fissures and toppled spires, bones and broken \
				walls, and water that runs red.
				Their ghostly qi is denser than anywhere else, even the Netherworld, which makes them the best place for the ghost path. \
				Elder beasts guard pools of blood there.""");
		page("shore", Items.CAMPFIRE, EN + "|worlds/shore_of_nirvana", "The Shore of Nirvana", """
				At the edge of the Great Void's sea, a camp of Entering Nirvana hermits and old monsters waits for the Immortal Gate. They \
				trade, and are rarely hostile.
				Attack one of them and the whole camp fights you.""");
		page("gate", Items.END_PORTAL_FRAME, EN + "|worlds/shore_of_nirvana", "The Immortal Gate", """
				The Gate hangs in the Great Void's sky beyond the Shore of Nirvana. It opens every few days for a few minutes, and everyone \
				is told a minute before.
				Crossing it means climbing through its passage under crushing pressure: True Immortals cross unharmed, Entering Nirvana \
				cultivators at Grand Perfection survive with care, and anyone weaker is crushed or turned back.""");
		page("immortal_realm", Items.BEACON, "worlds/immortal_realm", "The Immortal Realm", """
				An endless sea of clouds with jade peaks rising out of it, under a golden sky, with a thousand times the lower realms' qi. \
				Nobody below Entering Nirvana can enter.
				Its cities and markets, its island sects and the Celestial Court are here. The only way back down is through the Gate while \
				it is open. Far out, the land breaks up into chaos.
				The immortals here think the quarrel between the righteous and the devilish is beneath them. Nobody attacks you on sight \
				or runs from you because of your path, and they'll talk and trade with you whatever it is. Attack one and it fights back.""");
		page("chaos_frontier", ModItems.CHAOS_ORIGIN_STONE, "worlds/chaos_frontier", "The Chaos Frontier", """
				The Immortal Realm's edge, where chaos from before heaven and earth still churns: floating shards that, farther out, merge \
				into one wasteland.
				- Its storm wears you down while you're unsheltered. A lit Law domain shelters you, and so does the light of the First \
				Flame, whose spring lies far to the south.
				- Chaos Fiends appear out of the air, stronger the deeper you go.
				- Meditating in the First Flame's light comprehends a Law much faster.""");
		page("small_worlds", ModItems.WORLD_SEED, TI + "|worlds/small_world", Hint.IMMORTAL, "Small Worlds", """
				An immortal's own world: a floating island under the stars. Craft a World Seed from five Chaos Origin Stones and four \
				Immortal Jade, then, as a True Immortal, hold it in use to refine it.
				@craft world_seed
				After that, you can open its door wherever you stand, for yourself and the guests you allow.
				Your world travels with you. Anyone inside it when you go through the Spatial Gap, the Void Breach or the Immortal Gate \
				comes through with you, whatever their realm, and its gate then leads out to your open door, or else beside you, on the \
				ground if you are in the air. As with Universe in a Sleeve, the spatial pressure on you doubles for each of them. If you \
				die on the way, they stay safe inside, and its gate still leads back to where they came in.""");

		// ================================================== The Secret Realms ===================================================
		chapter("secret_realms", ModItems.DEPARTURE_JADE, Hint.VENTURE, "Secret Realms");
		page("secret_realms", ModItems.DEPARTURE_JADE, QR + "|worlds/secret_realm", "Secret Realms", """
				Sealed worlds the ancients left behind, each under a Seal in the world: a ring of old pillars round a stone gate. Every few \
				years one stirs. A pillar of light rises from its Seal, and everyone strong enough to enter is told which way it lies and \
				roughly how far, but never exactly where.
				- Half a day later its gate fills with light and stays open for the first quarter of its time. Walk into it to go in.
				- Each realm has a lowest realm it lets in. There is no upper limit: anyone at or above it may enter, by their strongest \
				path. Only the living may enter (except the Yellow Springs Hollow, a realm of the dead), in their own bodies, carrying no one \
				in a sleeve or a world.
				- Inside, its qi is three times as dense as its world's, and that world's law still holds you.
				- The sky presses down. You can fly no higher than a few blocks above the ground, unless you stand two whole realms above \
				the realm it is meant for. Over the void between a floating realm's lands, the sky's hold counts from the land's level.
				- Space is sealed: no Spatial Tear, no small world's door, no sleeve. You leave early only by holding up a Departure Jade, \
				which a blow interrupts.
				- Two minutes before it closes, the land quakes. When it closes, everyone still inside is thrown out beside its Seal with \
				what they carry.
				- Whoever dies inside stays inside: their body, and everything they carried, lies there until someone finds it.
				Sects send their disciples, and rogues and devilish cultivators come too. They take what they find, force vaults and race \
				you through the realm's trials. Your own sect's disciples stand with you; the devilish go for anyone badly hurt.
				As a realm quakes, the strongest of the devilish inside may slip out early to lie in wait at its Seal. Whoever comes out \
				carrying more than they took in is their prey.""");
		page("verdant_herb_valley", ModItems.SPIRIT_GINSENG, "worlds/secret_realm", "The Verdant Herb Valley", """
				A misty valley of terraced herb gardens round a lake, from Qi Refining Late, meant for Foundation Building. It opens every \
				three years (three in-game days) for a quarter of an hour.
				- The terraces: beds of old herbs, a Vine Keeper lying beside each. Take a herb from a bed and its keeper wakes.
				- The ruins about the lake: the old alchemists' Pill Hall, Library, Furnace Court, Quarters, Stele Court and Medicine \
				Garden. Bronze Puppets guard them, and killing formations hide among them, plain under Qi Sense; break a formation's eye \
				to stop it. Their vaults are sealed formations: force one if you have its seal's realm, and the puppets near it wake.
				- Herbs nobody picks age a century for every year the valley sleeps.
				- Once each opening, the valley's heart blooms: a ten-thousand-year Spirit Ginseng flowers on the island for a minute, and \
				its Elder Keeper wakes.
				- The island: the Pill Sage's hall and his two trials. Defeat the Gatekeeper before its door; it fights you as an equal, \
				at your own strength. Then brew a Foundation Pill of Mid-Grade or better in his cauldron inside.
				@brew foundation_pill
				The first to pass both in this world takes his Great Inheritance: the Pill Sage's Cauldron, with its own fire, quicker \
				brews, fewer failures and pills a grade better, and his Notes, a whole rank of alchemy. After that, the first to pass each \
				opening takes a lesser legacy.
				Look for Departure Jade, Ancient Essence (one more stat point) and the Spring of the Ancients (faster cultivation for a \
				day) in its vaults.""");
		page("sunken_sword_tomb", ModItems.SLEEPING_SWORD, "worlds/secret_realm", "The Sunken Sword Tomb", """
				A gorge sunk deep into grey stone, from Foundation Building Late, meant for Core Formation. It opens every four years \
				(four in-game days) for twenty minutes.
				- You arrive on ledges at the heads of four branch canyons; stairs lead down them to the gorge's floor, strewn with the \
				swords of a sect that fell here. Its ruins stand about the floor, each with a vault, and Sword Wraiths keep them.
				- Lingering sword intent hangs in patches on the floor, glinting faintly, plainly under Qi Sense. Walk or sneak through it \
				and it leaves you be; run, fly or fight in it and it cuts you.
				- Some of the old swords in the floor still glint. Right-click one to draw it and take what it kept: a blade, a sword \
				art's manual or spirit stones. The wraiths about it wake.
				- Some time into each opening the swords wake: for a minute, blades rise from the gorge and fall like rain about everyone \
				inside. A glint marks where each will land.
				- The spire at its heart: the Sword Path winds up its face to the Sleeping Sword's shrine on the summit. Walk it on foot, \
				from the bottom to the top. Its intent bears down harder the higher you climb, drags fliers down onto its steps and cuts \
				now and then; step off it and you must begin again.
				- Then the sword's spirit meets you before the shrine as an equal, at your own strength. Defeat it, then right-click the \
				sword in the shrine's stone.
				@items sleeping_sword
				The first in this world to pass both takes its Great Inheritance: the Sleeping Sword, a master's jian that wakes as its \
				bearer grows (Spirit grade, then Earth from Nascent Soul, Heaven from Four Axis and Immortal from Void Shattering), and \
				the manual of Sword Intent. After that, the first to pass each opening takes a lesser legacy.""");
		page("ancient_battlefield_realm", ModItems.WAR_GENERALS_BANNER, "worlds/secret_realm", "The Ancient Battlefield", """
				A red plain an old war was fought over, from Core Formation Late, meant for Nascent Soul. It opens every five years for \
				twenty minutes.
				- Trenches and earthworks ring the General's hill at its heart. War banners stand all over the plain, and the bones of \
				its dead lie everywhere, each with what it died with. Its yin is thick: its ghostly qi is three times the Netherworld's.
				- Bone Soldiers kneel where they fell, and rise for whoever comes close. A general's tent stands on each diagonal \
				between the trenches, its war chest sealed as a vault.
				- Some time into each opening the dead rise: for a minute and a half, old soldiers claw up out of the earth around \
				everyone inside.
				- The trial: hold the General's hill. Step into the ring of banners on its top and the war drum sounds; five waves of \
				Battle Spirits come up the hill at you, the last led by the General's Spirit. Leave the ring for more than a moment, or \
				fall, and you have lost it.
				- Held, the General's tomb in the hill's far side lets you through its barrier: go to his bier.
				@items war_generals_banner
				The first in this world to hold it takes his Great Inheritance: the War General's Banner and the manual of Blood Battle. \
				Held in either hand, the banner strengthens your side within sixteen blocks: you, your sect's fellows and those it calls \
				strike harder and are harder to harm. Raised, it calls four soldiers of the old army to fight beside you for forty \
				seconds, for a fifth of your qi, then rests five minutes. After that, the first to hold the hill each opening takes a \
				lesser legacy.""");
		page("primeval_beast_graveyard", ModItems.PRIMEVAL_BLOOD_ESSENCE, "worlds/secret_realm", "The Primeval Beast Graveyard", """
				A jungle basin walled by cliffs, from Core Formation Late, meant for Nascent Soul. It opens every six years for twenty \
				minutes.
				- The bones of a primeval dragon lie in a great curve across its heart: its skull open-jawed, its ribs arching over the \
				jungle floor, its tail tapering away.
				- Wild demon beasts gather here and grow past their kind on its bones, as strong as the realm it is meant for, each \
				keeping to its own ground. Three great ones keep about its ribs.
				- Old herbs grow in the dragon's shadow, older for every year it slept. Two beast tamers' lodges lie fallen in across the \
				basin, each with a vault.
				- Some time into each opening the bones roar: for a minute every beast in it goes wild, swifter and stronger, and rushes \
				the nearest visitor.
				- The trial: before the skull, the dragon's echo rises for whoever faces it, as an equal, at their own strength. Best it, \
				then step into the hollow of the skull, where its blood essence gathers.
				@items primeval_blood_essence
				The first in this world to do so takes the Primeval Blood Essence. After that, the first to best the echo each opening \
				takes a lesser legacy: dragon blood, a great beast's core and spirit stones.""");
		page("cave_abode", ModItems.MARROW_WASHING_FRUIT, "worlds/secret_realm", "The Cave Abode of a Heavenly Being", """
				A lone mountain in a basin of pines round a still lake, from Nascent Soul Late, meant for Heavenly Being. It opens every \
				seven years for twenty-five minutes.
				- Its abode is hollowed out of the mountain: the gate at its foot across the lake's causeway, a long hall with a library on \
				one side and a hall of spirit springs on the other, then the lecture hall. At its heart a garden lies open to the sky down \
				a shaft cut through the peak. Bronze Puppets guard its halls.
				- Bathe in the spirit springs and they mend you. The library's vault keeps Art Manuals and Method Manuals; the springs', the \
				Spring of the Ancients.
				- Some time into each opening the master's voice lectures in the lecture hall for two minutes: meditate there and you \
				gather five times as much. Sit through enough of it and an Insight stays with you after.
				- The trials lie off the garden. First the hall of the five elements: light its five pillars in the order each element \
				gives rise to the next (see The Five Elements), beginning where you will. Touch one out of turn and they strike you back, \
				and all five go dark.
				- Then walk the maze to its heart. Its walls hold against every hand and art.
				- Then the master's puppet before his chamber meets you as an equal, at your own strength. Best it, and his chamber's \
				barrier lets you through: go to his altar.
				@items marrow_washing_fruit
				The first in this world to pass takes his Great Inheritance: his own scripture, to Four Axis, and the Marrow-Washing Fruit. \
				After that, the first to pass each opening takes a lesser legacy.""");
		page("yellow_springs_hollow", ModItems.OTHER_SHORE_FLOWER, "worlds/secret_realm", "The Yellow Springs Hollow", """
				A drowned city of the dead in the Netherworld, from Nascent Soul Late, meant for Heavenly Being. It opens every five years \
				for twenty minutes, and it lets in the dead as well as the living. Inside it the dead lay hands on things as the living do.
				- Its islands stand out of murky golden water over the city's sunken streets, joined by bridges of black stone. Drowned \
				Shades keep them, and two of its houses keep vaults. Now and then a vault holds one of the dead's deepest foundations, \
				from Dao Integration to Entering Nirvana.
				- Other Shore Flowers grow on its islands, older for every year it slept.
				- At its heart the Ghost King's tomb stands on an island, ringed by the Yellow Springs themselves: deep water that drags \
				down and withers whoever swims it.
				- Some time into each opening comes the lantern night: for two minutes lanterns of the dead rise from the water, every \
				Other Shore Flower blooms three centuries older, the drowned rise, and the Ferryman carries everyone who asks.
				- The trial: the Ferryman's judgement at his landing. The righteous he takes across for nothing; the neutral for his toll, \
				three Yin Jade or two Mid spirit stones; the devilish must best him, as an equal, at their own strength. Right-click him \
				to be judged, and again to cross. Ring the bell on the far jetty to be taken back.
				- The tomb's door lets in those he has judged: go to the Ghost King's coffin.
				The first in this world to reach it takes his Great Inheritance: his own foundation, the Six Paths Reincarnation \
				Canon, with Yin Jade from his tomb. After that, the first each opening takes a lesser legacy.""");
		page("jade_lake_mirage", ModItems.JADE_LAKE_MIRROR, "worlds/secret_realm", "The Jade Lake Mirage", """
				A still lake of pale jade under the Jade Firmament, from Four Axis Late, meant for Dao Integration. It opens every eight \
				years for twenty-five minutes.
				- White isles stand in the lake, joined by bridges of jade. Not every bridge is real: about a third have a span that is \
				only a mirage, and whoever walks onto it falls through into the lake. Mirror Shades keep the isles and the bridges.
				- Spirit lotuses grow by the isles, and mirage lotuses among them; two vaults stand on the isles, and two mirage caskets \
				in their likeness. A mirage dissolves into mist at a touch. Under Qi Sense a mirage shimmers, plain for what it is.
				- Some time into each opening the mirror wakes: for a minute, each visitor's reflection rises from the lake beside them, \
				at half their strength.
				- The trial: the Mirror Pavilion on the isle at its heart. Touch its great mirror and your reflection steps out of it, as \
				strong as you, in your armour, casting your own arts. Only your blows touch it. Best it, and the mirror is a door to you: \
				walk through it to the altar behind.
				@items jade_lake_mirror
				The first in this world to reach the altar takes the Jade Lake Mirror: raised, it turns the next three blows or arts \
				that strike you back on whoever struck them, then rests a minute. After that, the first each opening takes a lesser \
				legacy.""");
		page("fallen_holy_land", Items.CHISELED_QUARTZ_BLOCK, "worlds/secret_realm", "The Ruins of a Fallen Holy Land", """
				The shards of a holy land broken in some war of the ancients, floating in the Great Void, from Sacred Vessel Late, meant \
				for Entering Nirvana. It opens every ten years for half an hour.
				- Its shards hang over nothing: fall from one and you are caught and set back where you came in. Void currents run \
				between them, two to each pair, there and back. Step into one and it carries you to its far end.
				- The holy land's remnant guards keep the shards, and two of its broken halls keep vaults.
				- Some time into each opening comes the void tide: for a minute the currents surge, and the void tears anyone near a \
				shard's edge off it.
				- The trial: the ancestral hall on the greatest shard stands under a formation, its walls unbreakable and its door \
				barred. Four formation eyes on the shards about it hold it up, each kept by a guard. Bring the guard down, then break its \
				eye by hand. When all four are broken the formation falls, and the hall stands open to everyone for the rest of the \
				opening.
				The first in this world to reach its ancestral altar takes the holy land's ancestral sword, a flying sword of Heaven grade \
				and Perfect quality. After that, the first each opening takes a lesser legacy.""");
		page("fallen_immortal_tomb", ModItems.DAO_FRAGMENT, "worlds/secret_realm", "The Tomb of a Fallen Immortal", """
				A fallen immortal's palace on a floating base over a sea of golden cloud in the Immortal Realm, from Entering Nirvana \
				Late, meant for True Immortal. It opens every twelve years for half an hour.
				- Round its court stand eight halls, one for each Law, each door sealed by its Law: the seal lets through only one who \
				holds that Law. Inside each, a vault of that Law's Dao Fragments and immortal spirit stones.
				- Decayed celestial guards keep the court and the halls. The palace's walls can't be broken: go in by its doors.
				- Some time into each opening the Five Decays that took him spread through it: for a minute everyone's blows and armour \
				weaken.
				- The trial: his sanctum beyond the court, up its steps. Its door opens to one who holds three Laws, or to one who bests \
				his decayed spirit before it, as an equal, at their own strength.
				@items dao_fragment
				The first in this world to reach his coffin takes his Great Inheritance: his glaive, of Immortal grade and Perfect \
				quality, and Dao Fragments of three Laws. After that, the first each opening takes a lesser legacy.""");

		// ================================================== The Yellow Springs ==================================================
		chapter("springs", ModItems.OTHER_SHORE_FLOWER, Hint.DEAD, "The Yellow Springs");
		page("death", Items.SKELETON_SKULL, "springs/root", "Death", """
				Death is not the end. When you die, you wake at the Ghost Gate in the Netherworld as a ghost: cyan light in your own \
				likeness. You fly freely (double-tap {jump}) and can't touch anything in the living world.
				Your items drop where you died. You keep everything you cultivated, but while you are dead you can only cultivate the ghost \
				path (the heaven path and the Demon Path wait until you live again), and the dead cultivate it 1.5 times as fast as the \
				living.
				If you are struck down as a ghost, you scatter and re-form at the Gate.
				From Nascent Soul on, your soul first lingers among the living a while: see The Soul After Death.""");
		page("soul_after_death", Items.SOUL_LANTERN, "springs/root", "The Soul After Death", """
				From Nascent Soul on (on any qi path), a death outside the Netherworld doesn't take you down at once: you rise where your \
				body lies as your nascent soul, violet light, and linger among the living. Only those who see souls see you, but anyone's \
				blow lands on you in full, and cultivators of Nascent Soul and above may hunt you.
				- The Netherworld's Pull, under your qi: when it fills, you are taken down to the Ghost Gate. It takes a minute and a half, \
				and longer the further your ghost path has come.
				- Right-click a person a realm or more below you, or a body of the dead (your own too), to take that body. In a body the \
				pull fills three times as slowly, but it still fills.
				- Struck down, or logging out, you go down at once.
				- One who walks the ghost path alone rises as a ghost instead, at any realm, and holds out twice as long.
				- Nothing lingers after a tribulation's strike, the Five Decays, the Judge's gaze, old age, a soul scattered or severed, \
				or the Chaos storm.""");
		page("returning", ModItems.REBIRTH_PILL, "springs/ghost", "Coming Back", """
				- The Wheel of Reincarnation, across the bridge from the Gate: use its hub to return to life at your spawn point. Nothing a \
				ghost carries comes back with it.
				- Meng Po's soup, by the bridge: drink it before the Wheel, and your medicinal toxicity is cleared when you live again.
				- The Terrace for Gazing Homeward: from its top, a ghost can see where it died.""");
		page("netherworld", Items.SOUL_SOIL, "springs/root", "The Netherworld", """
				The realm of the dead: golden riverlands, fields of red spider lilies, wastes of ash and bone, and the dark Nine Nether \
				Peaks, where ghostly qi is densest.
				The Ghost Gate is its hub. Ghost cultivators wander it, Hungry Ghosts gather in the Bone Wastes, and Ghost Kings rule from \
				their palaces.""");
		page("soul_river", ModItems.NETHERWORLD_LOTUS, "springs/root", "The Soul River", """
				The living reach the Netherworld through the Gate of the Yellow Springs, a rift at the very centre of the Nether: walk into \
				it, and the Soul River carries you up to the Ghost Gate.
				To go back down, use the rift on the Gate's plaza.""");
		page("yin", Items.BLUE_ICE, "springs/root", "Yin Corruption", """
				A living body in the Netherworld fills up with its yin, shown by the Yin Corruption bar under your qi. Frost creeps in from \
				the edges of the screen as it rises, with warnings along the way.
				When it is full, your body gives way and you become a ghost where you stand. Outside the Netherworld it slowly drains away.""");
		page("ghostly_qi", ModItems.YIN_JADE, "springs/root", "Ghostly Qi", """
				The second kind of qi. It belongs to places, not to you: the ghost path is cultivated on it, and your ghostly qi pool fills \
				from it. Under Qi Sense it appears as cyan yin motes.
				It is thickest on the Great Void's Ancient Battlefields, thick in the Netherworld (thicker on the Nine Nether Peaks), thin \
				in soul sand valleys and faint in the Overworld.
				Your ghostly qi pool grows with your ghost path's realm, as your qi pool grows with the heaven path's, and the ghost foundations \
				and arts you know add to it. It refills on its own wherever you are, as your qi pool does, the faster the higher your ghost path, and \
				faster still where ghostly qi is thick: three times as fast in the Netherworld, about twenty times on the Ancient \
				Battlefields.""");
		page("ghost_path", ModItems.METHOD_MANUAL, "springs/root", "The Ghost Path", """
				The path of ghostly qi, walked by both the dead and the living, with its own cultivation bar and its own tribulations. \
				It begins with its method or a ghost foundation, learned from a manual, a stele, or a ghost cultivator willing to teach \
				it.
				Its method is Netherworld Breathing, in volumes from its own Method Manuals. The ghost foundations, from Art Manuals, \
				teach its arts, each wielded once the ghost path reaches its stage. The dead are taught Breathing's first volume and the \
				first foundation, the Netherworld Breathing Art, as they die.
				The living choose which qi they draw in with the Path button on the Cultivation tab.""");
		page("ghost_kings", Items.GOLDEN_HELMET, "springs/ghost_path", "Ghost Kings", """
				A dead cultivator whose ghost path has reached Core Formation becomes a Ghost King: crowned, mighty, and a lord of the \
				Netherworld. The heaven path never makes a king, however high it goes.
				The Netherworld's own kings rule palaces and courts, and keep treasuries under their seal.""");
		page("two_paths", ModItems.YIN_GATHERING_PILL, "springs/ghost_path", "The Two Paths", """
				Neither path builds on the other, but someone who walks both is stronger than someone who walks only one. Your body follows \
				the stronger of the two, and the other adds its share.
				The living get the heaven path's full strength and part of the ghost path's; for the dead, it is the other way round.""");
		page("exorcist", ModItems.PEACH_WOOD_SWORD, "springs/root", "The Exorcist's Tools", """
				Tools against the dead:
				@items peach_wood_sword inscription_brush ghost_quelling_talisman yang_fire_talisman yang_preservation_pill yin_gathering_pill
				- A Peach Wood Sword hits the dead with full force, and twice as hard.
				- An Inscription Brush paints talismans. The Ghost-Quelling Talisman, thrown, strikes the dead and binds them; the Yang Fire \
				Talisman, burned, drives the Netherworld's yin out of your body.
				- The Yang Preservation Pill stops yin corruption from rising; the Yin Gathering Pill, brewed from an Other-Shore Flower and \
				a Netherworld Lotus, speeds up the ghost path.
				@brew yin_gathering_pill
				Yin Jade, mined in the Netherworld, goes into the Ghost-Quelling Talisman, and the dead value it highly.""");

		// ================================================= Laws and Immortality =================================================
		chapter("laws", Items.NETHER_STAR, Hint.IMMORTAL, "Laws and Immortality");
		page("laws", Items.WRITTEN_BOOK, TI, "The Laws", """
				Metal, Wood, Water, Fire and Earth, and the greater Laws of Space, Time, and Life and Death, each with nine levels. Past \
				True Immortal, breaking into each realm needs a total of Law levels, every Law's levels added together: Earth Immortal \
				%d, Heaven Immortal %d, Golden Immortal %d, Taiyi Golden Immortal %d, Profound Sovereign %d and Heavenly Lord %d. Until \
				you hold them, the breakthrough waits at Grand Perfection.
				- Meditate in the Immortal Realm to comprehend the Law you are focusing on.
				- Slay strong foes with an element's arts for glimpses of that element's Law.
				- Survive the Five Decays to gain a level of your choice.
				Each Law strengthens its own arts. The greater Laws open at Golden Immortal. You'll find them on the Methods tab's Laws \
				page, with how many levels the realm ahead wants. A body of the Indestructible Body or past it comprehends them too (see \
				The Body Path).""".formatted(Laws.needed(Realm.EARTH_IMMORTAL), Laws.needed(Realm.HEAVEN_IMMORTAL), Laws.needed(Realm.GOLDEN_IMMORTAL),
				Laws.needed(Realm.TAIYI_GOLDEN_IMMORTAL), Laws.needed(Realm.PROFOUND_SOVEREIGN), Laws.needed(Realm.HEAVENLY_LORD)));
		page("law_domains", Items.END_CRYSTAL, "cultivation/law", "Law Domains", """
				Once you comprehend a Law's first level, you awaken its domain: the Law's own ground spread out around you. Only one domain \
				can be lit at a time, and it burns immortal essence. Foes inside it suffer the Law's effects, and your arts of that Law \
				hit them harder.""");
		page("decays", Items.WITHER_ROSE, TI, "The Five Decays", """
				Every ten days the heavens judge an immortal, with a warning the day before. Five signs come a minute apart: your robes \
				stain (your armour weakens), your flowers wither (nothing heals you), your qi falters (qi gathering is halved), your body \
				sweats (your blows and arts weaken) and your mind can't rest (no meditation). Then comes the judgement: a storm of \
				lightning.
				Survive it and choose a level of the Laws. If it strikes you down, you live on, but one stage lower. An immortal body is \
				judged by its body, and it is the body that falls a stage.""");
		page("essence", Items.GOLD_BLOCK, TI, "Immortal Essence", """
				A True Immortal's golden essence pool. It only fills in the Immortal Realm and drains away anywhere else. Switch on the \
				Immortal Essence ability and your blows and arts hit harder while it lasts. Law domains use it up too.""");
	}

	private Codex() {}
}
