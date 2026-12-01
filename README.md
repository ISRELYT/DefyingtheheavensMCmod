# Defying The Heavens

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

### Windows launcher

Double-click **Play Defying The Heavens.exe** to build and play this checkout.
Keep the EXE beside `gradlew.bat` and the entire `launcher` folder. Java downloads,
Gradle caches, and launcher logs stay in the ignored `.launcher` folder.

To rebuild the EXE, run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\launcher\Build-Launcher.ps1
```

See [launcher/README.md](launcher/README.md) for setup and troubleshooting.

### Libraries

**GeckoLib** 4.8.4 (animated entity, armour and item models, made in Blockbench) is packed inside the mod's jar (jar-in-jar:
`include` in `build.gradle`), so players don't install it themselves; one who has a newer GeckoLib of their own (another
mod's) gets that one instead, as Fabric picks the newest. It comes from GeckoLib's Cloudsmith maven (`build.gradle`,
repositories); its version is `geckolib_version` in `gradle.properties`. Added 2026-10-23, ready for models to come: nothing
uses it yet.

**Jade** and **JEI** are compiled against but never required (see "JEI and the other mods of a modpack" near the end): Jade from
Modrinth's maven, JEI from its jar in `libs/` (`jei_version`), the one the user's instance runs.

## Creative tab

Everything the mod adds has its own creative tab, **Defying The Heavens** (`ModCreativeTab`, shown with a Cultivation
Fruit; with vanilla's tabs full it sits on the second page, behind the arrows at the top). In order: what cultivation is
done with (meditation mats, Spirit Pedestal, Heaven Altar, Alchemy Cauldron, Formation Core, Inscription Brush, the
rings, the storage formations, the gathering formations, a Method Manual of each method to its last realm, the Artifact Forge and every artifact at every grade, a banner of each element), what is taken (a one-year Cultivation Fruit, every pill at every grade from Low to Immortal, Spirit Dew), the
herbs (a year old) and their seeds, spores and pit, spirit stones of every grade and jade, the world's blocks (jade
stone, ores, qi veins, Blue Spirit Wood, leaves), the clothing (every path's colours, grade and piece), the
Netherworld's things (Yang Fire Talisman, Ghost-Quelling Talisman, Peach Wood Sword, Red Spider Lily, the Other-Shore Flower and Netherworld Lotus
a year old with their bulbs and seeds, Yin Jade with its ore and block, the Yang Preservation and Yin Gathering Pills at
every grade), the Art Manuals (every ghost art, every heaven art, every spell that can be written out), a Technique Jade Slip of
each technique, the Blank Manual, and the spawn eggs: Cultivator, Ghost Cultivator and Hungry Ghost. An
item added later that the list doesn't name still shows, at the end. The items stay in vanilla's tabs too. The mod's
other creatures (tribulation clouds, heart demons, the bodies left behind by the Inner Realm and Soul Projection) only
arise from what makes them, so they have no eggs.

## Advancements

The mod's own advancements (the user's ask, 2026-10-27: "advancements like normal Minecraft but for the mod"), 82 of them in five
tabs of the advancements screen (L), each with its toast and told in chat as vanilla's are (`announceAdvancements`); none gives a
reward (the user's pick).

| Tab | What it follows |
| --- | --- |
| **Defying the Heavens** | The realms, Qi Refining to Heavenly Lord (the highest of your paths: heaven, ghost or Demon Path); a tribulation survived, and one into True Immortal or past it; a High-grade physique; the Ritual granted; the four axes of virtue; a Law; the Five Decays weathered |
| **Arts and Treasures** | The first spell, the five elements' spells, a spell of both paths; Qi Sense, Qi Flight, Sword Flight, Meteor Flight; the Inner Realm, Soul Projection, Possession, a Clone, a core detonated (secret); spirit stones and an Immortal one, a storage formation refined, a thousand-year Cultivation Fruit eaten, a Sacred Vessel, a Dao Fragment, an Origin Stone; a demon core, a Chaos Fiend, an elder beast, a primordial beast, the Primordial Chaos |
| **Worlds Beyond** | The Spatial Gap, the Jade Firmament, the Astral Realm, the Great Void, its Ancient Battlefields, a Holy Land, a Demon Palace, the Shore of Nirvana, the Immortal Realm, the Chaos Frontier, a small world of your own |
| **The Yellow Springs** | Death as a ghost, the Soul River, the Nine Nether Peaks, a Hungry Ghost slain, the ghost path, a ghost spell, both paths among the living, a Ghost King's crown, Meng Po's soup, rebirth |
| **Sects and Cultivators** | A talk, an accepted gift, a sworn friend, a spar won, a sect joined, Elder, Sect Master, a beast's bloodline, a cultivator kneeling to you, a title taken, the Celestial Court |

Where a thing happens the mod fires its milestone (`Milestones`, through its own trigger `defying-the-heavens:milestone`); worlds,
treasures and beasts use vanilla's triggers. What is a standing state (a realm, a sect's title, a Ghost King's crown, a title, a
small world) is looked at every two seconds, so a world from before the advancements catches up as its players join (the user's
pick); one-off events (a spar, a spell) count from now on. Code: `Milestones`, `MilestoneTrigger`, `client/ModAdvancements` (the
tree and its English) and `client/ModAdvancementProvider` (datagen); tests `AdvancementsGameTests`.

## The Dao Codex

The mod's guide in game (the user's ask, 2026-10-27: "a little encyclopaedia or mod guide that players always have access to in game
... Preferably, it doesn't spoil too much (maybe info unlocks as you go?)"). The user's picks: the **J** key ("Open the Dao Codex",
rebindable) and a button on the cultivation menu; a sealed page shown as **???** with a vague hint; a **toast** and a **gold dot** for
what is new; a **player's guide**, what things are and how to do them, with few exact numbers.

- **133 pages in 12 chapters**: First Steps, The Way of Cultivation, The Realms, Methods and Spells, Abilities, Treasures and Alchemy,
  Sects and Cultivators, Beasts and Bloodlines, Bestiary, Worlds Beyond, The Yellow Springs, Laws and Immortality. About a fifth are open from
  the first day (First Steps whole: the Codex itself, the mortal body, the elixir, the cauldron, meditation, the menu, the keys, one's
  physique; and the plain things of the world: lifespan, spirit stones, fruit, herbs, clothing, jade, cultivators, talking, alignment,
  sects and their barriers, demon beasts, bloodlines).
- **The rest open with the advancements** (Advancements, above), any one of a page's: each realm's page as one reaches it (the page
  before tells the way to it), the worlds' pages at the realm that can reach them or on arriving, the dead's pages on death, the Laws
  at True Immortal. A page sealed shows ??? and its hint ("Cultivate further, and this page will open to you", "Only the dead know of
  this", ...); a chapter all sealed shows ??? and a darkened icon.
- **The screen** (since 2026-10-30 as its mockup in the cultivation menu's Hall look draws it, in the mockup's own pixels: see "Drawn
  as the mockups are" below; `client/CodexScreen`): the whole screen in ink with far mountains along its foot. Down a column at the
  left, the Codex's name and how many of its pages are open ("34 of 103 pages") over a rule, then the chapters by name, the chapter
  open in jade with a gold diamond, a chapter with a page unread a gold square (a long name a little smaller before it is cut
  short). Beside them the chosen chapter's pages under its name, the page open in jade with a gold diamond, one unread a gold square,
  one sealed ???; under them, while they all fit, what opens a page still sealed ("A page still closed: Hunt the great beasts to open
  this page.": the one pointed at, else the one shown, else the first). Then the page in a framed panel, its icon and title over a
  rule, its text wrapped to fit, points of a list with a gold diamond, the keys named as they are bound now (in gold, so a rebound
  key reads right), its pictures centred under the rule, a thin gold scrollbar when it runs long. On a screen wider than 16:9 the
  list and the page are kept together in the middle. The mouse wheel scrolls the list or the page (and steps through the chapters
  over their column); up and down choose the page, left and right the chapter, Page Up and Down scroll; J or Esc closes it, back to
  the cultivation menu if it came from there. It opens on the newest page not yet read (a new player: the welcome), else where it
  was left. It doesn't pause the game.
- **New pages**: a toast, "New in the Codex", naming the page (or counting them) with the key; a gold square on each page not yet
  read, on its chapter, and on the cultivation menu's **Codex** at the foot of its column of tabs (J opens the Codex from the menu
  too). A world from before the Codex opens what its player has already done the first time they come in, in one toast.
- **Kept on this computer**, per world (the singleplayer world's folder or the server's address): which pages were told of and which
  read, and the map's worlds seen, in `config/defying-the-heavens-codex.json`.
- **Pictures** (2026-10-28, the user's pick: diagrams and rows of items): a page line beginning `@` draws one between the words. `@items`
  a row of items in gold-rimmed slots (counts, `+` and arrows between); `@brew pill` the cauldron's recipe for it and `@craft id` a
  crafting recipe, both read from the game itself so they never go stale (the pills, the elixir, the cauldron, the altar, the Storage
  Ring, the World Seed, the stones' nine-to-one...); `@diagram` one of three drawn in ink and gold. Pointed at, an item shows its
  tooltip.
  - **Map of the Worlds** (the user's ask: "a diagram displaying all the realms ... branches between them showing which ones you can get
    to from what one", ??? until you have been there, then "its name and the qi amount and a recommended realm"): a new page, open
    from the first day, first in Worlds Beyond. Twelve worlds (the Overworld, Nether, End, Spatial Gap, Jade Firmament, Astral Realm,
    Great Void, Immortal Realm, Chaos Frontier, Netherworld, and the Inner Realm and small worlds framed apart as reached from
    anywhere) joined by their ways. A world is known by its advancements (so old saves know where they have been) or by having stood in
    it; pointed at, a known world tells its qi against the lower realms' and its ghostly qi against a soul sand valley's (read from the
    game's numbers), the realm to reach before going, and the way in; an unknown one ??? and its way in alone (the user's follow-up:
    the way always shows, or a world is hard to find). A gold ring marks the world one is in.
    Recommended realms: the realm each way opens at (Astral Nascent Soul, Spatial Gap and Jade Firmament Heavenly Being, Great Void Void
    Shattering, Immortal Realm Entering Nirvana Grand Perfection, Chaos Frontier and small worlds True Immortal, the Netherworld Nascent
    Soul for the living, the Inner Realm Qi Refining); the Nether's Qi Refining and the End's Foundation Building are judgement calls
    (no realm gates them), open to change.
  - **The ladder of the realms** (on Realms and Stages): all seventeen realms, each named once its page is open, one's own in gold,
    bracketed by where its qi is rich enough to cultivate it (the lower realms, the Jade Firmament, the Great Void, the Immortal Realm).
  - **The cycle of the five** (on The Five Elements, with a new paragraph on wards): fire, metal, wood, earth and water round a circle,
    each arrow in the colour of the element that overcomes, as `QiElement#overcomes` has it.
- **The Bestiary** (2026-10-28, the user's pick): a chapter of 28 pages, one for every creature (the 16 wild beasts, the 4 elders, the
  Kun-Peng, True Phoenix, True Dragon and Primordial Chaos, the Chaos Fiend, the Hungry Ghost, the Heart Demon and the Vestige of the
  Void). A page stays ??? ("Come upon this creature to record it") until its creature has been seen up close (in sight within 32 blocks,
  the vast ones farther; noted by the client, kept with the Codex's marks), then opens with a toast like any page. Each begins with
  `@beast id`: the creature itself turning slowly in a frame (the Hungry Ghost, which only the ghost shader draws in the world, as a faded
  body in its skin; the Heart Demon in the reader's own), beside it its realm range, element, how it goes about and its temper (all read
  from `BeastKind`), and under it "Drops:" with what it drops (its core and its kin's blood at its least realm, its remains; the
  primordial beasts' and chaos's own spoils), each with its tooltip; then a few lines on where it lives and how it fights. The chapters'
  column is 16 high now so twelve fit.

Code: `Codex` (the chapters, pages, hints and their English, on the common side so a test can hold the pages to the loaded
advancements; the picture lines), `CodexMap` (the map's worlds, ways, visits, qi and recommended realms), client `CodexScreen` (and its
`Book`; lays out and draws the pictures), `CodexDiagrams` (the three diagrams), `CodexState` (what is open and read, the worlds visited;
`mixin/ClientAdvancementsAccessor` reads the client's advancement progress), `CodexToast`; tests `CodexGameTests` (every picture real,
the map true).

## Recipe book

Every crafting recipe the mod adds has its own tab in the recipe book, last among the crafting table's tabs (and the
inventory's), shown with a Cultivation Fruit: meditation mats, the Spirit Pedestal, Heaven Altar, Alchemy Cauldron and
Formation Core, the Inscription Brush and the talismans painted with it, spirit stones up and down the grades, Blue
Spirit Wood, Yin Jade, the Peach Wood Sword, the Mortal-grade clothing. The search tab finds them too. You don't have to
come by an ingredient first: every player knows all of the mod's recipes from the moment they join (a recipe added in a
later version is learned at the next join), so the first join shows the "New Recipes Unlocked!" toast once.

Not in the book: dyeing and upgrading clothing (they work on any piece, keeping its colours, enchantments and wear, so
like vanilla's own fireworks and banner recipes the book can't show them; see Cultivator clothing), and the Alchemy
Cauldron's brews, which aren't crafting-table recipes (see The mortal path and alchemy).

Code: `ModRecipeBook` (teaching the recipes on join), client `CultivationRecipeTab`, client mixins
`RecipeBookCategoriesMixin` (vanilla's tabs are a fixed enum: the tab is added to it as it loads, and to the crafting
book's tabs and search) and `ClientRecipeBookMixin` (the mod's crafting recipes are sorted into it); tests in
`NetherworldInhabitantsGameTests` (`everyRecipeOfTheModIsInTheRecipeBook`). A new crafting recipe under
`data/defying-the-heavens/recipes/` goes in the tab by itself.

## Cultivation fruit

The Blockbench fruit is available as an edible item and a block hanging directly below leaves.
Right-click the attached fruit to harvest it into your inventory. A full inventory leaves it on the tree.
Breaking the fruit or removing its supporting leaves drops the fruit with its age preserved.

- Starts at 1 year, gains **10 years per Minecraft day** (one year per 2,400 server ticks), and caps at 10,000 years.
- Uses elapsed server game time, including time while its chunk is unloaded; it does not age while the server is stopped. Sleeping and `/time` changes do not accelerate the clock.
- Harvested fruit stores its age permanently, cannot be placed back, and can be eaten even at full hunger. Eating it
  sometimes (1 in 8) leaves a Peach Pit that grows a Spirit Peach Tree (see below).
- Eating grants up to **10 cultivation per year**. Existing suppression, stage caps, and tribulation rules still apply.
- The creative Food & Drinks tab has a one-year fruit.

### Wild fruit

Fruit generates on its own, hanging under the leaves of naturally generated trees in new chunks:
on average one per **64** tree-bearing chunks in the Overworld, and one per **24** in the Upper Realm.
Player-placed leaves never get fruit. Wild fruit starts aging from the moment it is generated.

| Starting age | Chance |
| --- | --- |
| 10–99 years (mostly around 40) | ~82% |
| 100–999 years | 15% |
| 1,000–4,999 years | 2.6% |
| 5,000–10,000 years | 0.4% |

Within each band the younger end is more common, so a 10,000-year fruit is the rarest of all.
Spawn rates are `FRUIT_CHUNKS_*` in `ModPlacedFeatures.java` (re-run `runDatagen` after changing them);
age chances are `NATURAL_*` in `FruitAge.java`.

### Age auras

An attached fruit shows its age (`FruitAura.java` for particles, sounds and timing, `CultivationFruitAuraRenderer.java`
for the glow). Each tier has its own colour and its own way of moving, and every fruit keeps its own time, so fruit
side by side never pulse in unison. The glow fades out as your camera gets right up to the fruit.

- **100+ years (jade):** a small glow that breathes slowly in and out; a few jade motes.
- **500+ years (aqua):** the same size, still like water, with a soft ripple spreading now and then and enchanting
  glyphs swirling in.
- **1,000+ years (white, blue tinge):** a steady, crisp glow that glints like ice catching the light; a frost-white
  ring of qi, a glyph swirl and the odd rising wisp.
- **5,000+ years (white-gold):** radiant. Short beams of light burst out like the Ender Dragon's death, golden and
  fruit-sized, each breathing on its own; counter-rotating golden rings and a two-armed glyph swirl.
- **10,000 years:** a heartbeat. On each slow "lub-dub" the halo swells, the beams surge, the pillar of light flares
  and a golden ripple leaves the fruit; every fourth beat it chimes on both notes. Rings of qi circle on two planes
  and light falls slowly around it.

Preview each tier with `/cultivationfruit attach 100`, `500`, `1000`, `5000` and `10000`.

With cheats/operator permissions, look at a leaves block with empty space underneath and run:

```text
/cultivationfruit attach 1
```

The command accepts any initial age from 1 to 10,000. To test eating an ancient fruit immediately:

```text
/cultivationfruit give 10000
```

Balance constants are in `FruitAge.java`. The fruit is a peach: cream-gold skin with a red blush on its sun side,
a cleft down the front, a stem and two leaves, about half a block across and hanging from the leaves above. The game
uses copies of the model and textures from `Models/CultivationPeach` (`models/block|item/cultivation_fruit.json`,
`textures/item/cultivation_fruit/`); the item model carries display settings sized for the hand and inventory. The
original small fruit is still in `Models/CultivationFruit`.

Run `gradlew.bat runGameTest` for server-side fruit integration tests, or `gradlew.bat build` for tests and a distributable JAR.
Run `gradlew.bat runDatagen` separately before a build when updating generated translations.

## Baubles

Rings are worn in the bauble panel. In the survival inventory, click the small ring button at the top left of the
player preview to open a panel on the left of the inventory with the bauble slots (two ring slots); click it again to
close it. Shift-clicking a ring puts it on even while the panel is closed. The panel closes while the recipe book is
open. In the creative inventory tab the ring slots show right of the armor, as before. Code: `client/BaublePanel.java`,
`client/mixin/InventoryScreenMixin.java`, `RingSlot.java`.

## Storage Formations

The Storage Rings are gone (the user's ask, 2026-10-28): a **storage formation** folds a space into a sealed block instead.
Craft a Low-Grade one from a chest, four Low Spirit Stones and four jade (stones at the corners, jade at the sides, the chest
in the middle) and place it: it is yours, and only you and the players you trust open it. Its screen, in lacquer and gold:
what it holds as a grid (one well a kind, how many beneath it, shortened to k/M/B), a search line with the owner's Trust and
Refine buttons beside it, how full it is, and the pack below. Click a kind to take a stack (right-click: half; shift-click: straight
into the pack); click with something carried to put it in (right-click: one); shift-click the pack to put a stack in. A
packed formation can't go inside a space, nor anything carrying one (a shulker box, a bundle: the bug sweep of 2026-10-23).

**Its seal**: no pickaxe, blast, spell or hopper breaks it or draws from it. A stranger below the seal's realm is turned
away; one of its realm (on any path) forces it by staying within 6 blocks for its time, its owner warned when they begin and
when it breaks. A broken seal stays open to anyone until its owner opens the formation again, which mends it (a stranger
looking in then is shut out). It stays where it is set down, never a store to carry about (the user, 2026-10-30: "i dont
want them to be a portable form of storage otherwise players never make bases"): sneak + right-click with an empty hand, its
owner takes it up only once it holds nothing, a plain formation of its grade. One packed up with its things before then, or
an old ring unfolded, still sets down with all it held (on the ground it never despawns and is proof against fire and
blasts). **Refine** (beside its search line) raises its
grade in place, its space, owner and trust kept:

| Grade | Holds | Seal (and the realm to refine into it) | Forcing takes | Refining into it takes | Formations mastery |
|---|---|---|---|---|---|
| Low | 27 stacks | Foundation Building | 10 s | crafted | - |
| Mid | 54 stacks | Core Formation | 20 s | 16 Mid Spirit Stones, 8 jade | - |
| High | 81 stacks | Heavenly Being | 40 s | 16 High Spirit Stones, 4 shulker shells | - |
| Supreme | 108 stacks | Void Shattering | 80 s | 16 Supreme Spirit Stones, a nether star | Adept |
| Immortal | **without end**: any number of any number of kinds | True Immortal | 160 s | 8 Immortal Spirit Stones, 4 Immortal Jade | Master |

Crafting one and refining teach Formations mastery (CraftMastery). The world's treasuries (the sects', the clans' hoards,
the ghost palaces') keep their riches in formations of no owner, rolled the first time one is opened, their keepers' rules
over them as over the chests before (the elders' seal, the king's): Mid in the mortal world, High in the Upper Realm and
the Netherworld, Supreme in the Great Void, Immortal in the Immortal Realm and small worlds. A player's own formation set
down in a treasury is under its own seal, not the keepers'. An old Storage Ring a player carries (pack, ring slot, ender
chest) unfolds into the formation of its size with its very space: Mortal to Low, Spirit to Mid, Earth to Supreme, Heaven
and Boundless to Immortal (one worn goes to the pack).

Code: `StorageFormations` (tiers, opening, forcing, refining, treasuries, the old rings), `StorageSpaces` (the spaces, saved
data), `StorageFormationBlock`, `StorageFormationBlockEntity`, `StorageFormationItem`, `StorageFormationMenu`; client
`StorageFormationScreen`, `ClientStorageSpace`; tests `StorageFormationGameTests`.

## Meditation mats

A **Meditation Mat** (a flat, round mat of coiled straw) and a **Red Silk Meditation Mat** (the same mat with a square of
red silk laid across it) can be placed on any block. Each is drawn one and a half blocks across, overhanging its block by
a quarter block on every side; only the middle block is solid, so leave a block between mats so they don't overlap. Right-click a mat to sit in its centre and start meditating: the same
checks, messages and cultivation gain as the meditation key. Right-click again, or move, to stop. Sitting on a mat speeds
meditation (see below).

**Meditating in the air** (the user's ask, 2026-10-22): one may sit in meditation while flying (Qi Flight, Sword Flight, the dead's
free flight), not only on the ground. The flight goes on costing its qi all the while, so only where gathering keeps up with it
(from Heavenly Being everywhere, anyone in the Upper Realm) can one stay up there and cultivate indefinitely; a pool run dry ends
the flight and drops one out of the meditation ("Your qi can no longer hold you up"). Sneaking, drifting or rising end it as on the
ground, and the soul turns inward to the Inner Realm only from firm ground (`MeditationManager#steady`).

- Meditation Mat: three wheat over three Blue Spirit Planks (three wheat alone would clash with bread).
- Red Silk Meditation Mat: a Meditation Mat, red carpet and a Jade (shapeless).

Source models are in `Models/MeditationMat` and `Models/RedMeditationMat` (Blockbench project, model JSON and textures);
the game uses copies under `assets/defying-the-heavens` (`meditation_mat*`, `red_meditation_mat*`).

## Ginseng

**Ginseng** and the rarer **Spirit Ginseng** grow wild on the ground and age like Cultivation Fruit: they start at a
natural age and gain 10 years per Minecraft day, up to 10,000 years, with the same age auras as fruit. They are
ingredients for alchemy (see below): a harvested root keeps its age, which carries into the pills brewed from it. A root can
also be set on a Spirit Pedestal, where it counts like a fruit of the same age.

- Right-click a plant to dig it up into your inventory (a full inventory leaves it in the ground). Breaking it, or the
  soil under it, drops it too. Harvested ginseng keeps its age, cannot be replanted and is not food.
- From its 10th year a plant is full grown: digging it up gives 1-3 **Ginseng Seeds** (or Spirit Ginseng Seeds) and
  sometimes extra roots (a second root 25% of the time, a third 10%). Younger plants give one root and no seeds.
- Seeds planted in soil grow a 1-year seedling, a young plant from year 4 and the full bush from year 10
  (`YOUNG_YEARS`, `MATURE_YEARS`, `EXTRA_ROOT_CHANCE`, `THIRD_ROOT_CHANCE` in `GinsengBlock.java`).
- A cultivator with a Golden Core (Core Formation or higher) can sneak and right-click a plant with an empty hand to
  pour qi into it, ageing it at the same rising cost as a Spirit Peach Tree (see `QiFeeding.java`).
- Ginseng grows only on soil (grass, dirt, podzol, moss...). Wild plants appear on grass or podzol, never in caves.
- Spawning, in small patches (Ginseng 2-4 plants, Spirit Ginseng 1-3, each with its own age), on average one patch per
  this many chunks: Ginseng 80 in Overworld forests, taiga and jungles and 32 in the
  Upper Realm; Spirit Ginseng 640 and 160. These are `GINSENG_CHUNKS_*` and `SPIRIT_GINSENG_CHUNKS_*` in
  `ModPlacedFeatures.java` (and the matching `placed_feature/*ginseng*.json`; re-run `runDatagen` after changing them).
- The plants are drawn like vanilla's sweet berry bush, whose leaves they reuse: Ginseng in a warm green with one cluster
  of red berries, Spirit Ginseng in pale jade with golden berries; seedlings and young plants use the bush's earlier
  stages. The harvested items are the forked roots; the seeds are red (Spirit: gold).
- Code: `GinsengBlock`, `GinsengBlockEntity`, `GinsengItem`, `GinsengSeedsItem`, `GinsengFeature`,
  `client/GinsengAuraRenderer.java`.

With cheats/operator permissions:

```text
/ginseng plant 1000          plants 1,000-year Ginseng on the soil you look at
/ginseng plant 10000 spirit  the same, Spirit Ginseng
/ginseng give 500 [spirit]   a harvested root
```

## Spirit Peach Trees

One Cultivation Fruit in 8 leaves its **Peach Pit** when eaten (`PIT_CHANCE` in `CultivationFruitItem.java`). Plant the pit in soil and it grows into a **Spirit Peach Sapling**,
which grows (in light over time, or faster with bone meal, like any sapling) into a small **Spirit Peach Tree**: a
cherry-wood trunk with green leaves and peach blossoms, about 6 blocks tall.

- The tree's base is its **heart** (it looks like cherry wood). The heart keeps the tree's age, which starts at 1 year
  and grows 10 years a day like a fruit, and grows fruit under the tree's leaves: up to 3 at a time, one about every
  5 minutes while there is room. New fruit start at 1 year and age normally, so a tree's fruit is never older than the tree.
- **Pouring qi into the tree:** sneak and right-click the heart with an empty hand. Only a cultivator with a Golden Core
  (Core Formation or higher, on any path, paid from that path's pool: the ghost path's ghost qi) can do it. It spends as much of
  your qi as buys whole years, and ages the tree and every
  fruit on it by that many years. Each year costs more the older the tree is: about 20 qi for a young tree, 180 at 750
  years, 800 at 5,000 years and 1,300 at 9,000. As a guide, taking a tree from nothing to 1,000 years takes about 4 hours
  of feeding at Core Formation, 1 hour at Nascent Soul and 25 minutes at Heavenly Being; 10,000 years takes about 9 hours
  at Four Axis (natural ageing: 33 and 333 hours). The cost curve is `COST_*` in `SpiritPeachHeartBlockEntity.java`.
- Breaking the heart gives an ordinary cherry log, and the tree no longer bears fruit. Spirit Peach leaves drop only to shears.
- Code: `SpiritPeachTree` (the shape), `SpiritPeachSaplingBlock`, `SpiritPeachHeartBlock(Entity)`, `PeachPitItem`.
  Textures: `block/spirit_peach_leaves.png`, `block/spirit_peach_sapling.png`, `item/peach_pit.png`; the wood is vanilla
  cherry. Run `gradlew.bat runDatagen` once so the heart is cut quickly with an axe.

## Spirit Pedestals and meditation boosts

A **Spirit Pedestal** (carved grey stone with jade inlays, about 1.25 blocks tall: a base with a jade
meander band, a column with corner pilasters and a panel bearing a jade medallion, and a flared top with jade nubs, a
row of jade beads and a polished jade disc under the fruit) displays one Cultivation Fruit or ginseng. Right-click it with one to set it
down, and right-click again to take it back. Breaking the pedestal gives back both the pedestal and its fruit, in
creative too. The fruit floats over the
pedestal, turning slowly, and shows the same age aura it had on the tree. Harvested fruit doesn't age, so a fruit's
age stays the same on a pedestal. A sect treasury's pedestals (and a demon clan's hoard's) also hold the odd fine pill or
ring, which floats and turns there as itself; only fruit and ginseng have an aura and speed meditation.

Several things speed up meditation. Their shares add together, and the total multiplies the normal rate:

| Source | Boost |
| --- | --- |
| Sitting on a Meditation Mat / Red Silk Meditation Mat | +10% / +20% |
| Each fruit on a pedestal within 4 blocks (2 up or down); only the 4 oldest count | 1 year +1%, 10 years +7%, 100 years +13%, 1,000 years +19%, 10,000 years +25% (+6% for every tenfold age; halved in the retune of 2026-10-27) |
| Height, under open sky: from y 120 up to y 250 | up to +15% |
| Tranquil places: cherry grove, Peach Blossom Sanctuary, snowy slopes, frozen and jagged peaks | +10% |

The best setup today, a red mat and four 10,000-year fruit high on a snowy peak, gathers about 2.45 times as fast (Immortal
clothing adds +48% more, and the Inner Realm x1.25 on top). When you
sit down, and whenever the boost changes, the action bar shows the total and where it comes from. The rate in the
cultivation menu includes the boost and turns jade when it is boosted. A fruit's tooltip says what it would add on a
pedestal.

While someone meditates, each feeding fruit's qi arcs up off its pedestal and sweeps into its own orbit around them,
in the fruit's aura colour, with beads of light and glyphs flowing along it. The orbits sit at different heights and
widths, lean slightly and turn opposite ways like the rings of an armillary sphere, and stay below eye level and an
arm's length away. Fruit 1,000 years and older also lift wisps of light off their orbit.

- Recipe: polished deepslate in the top and bottom rows, with a Jade in the middle.
- Balance numbers are in `CultivationBoost.java`. Pedestal code is in `SpiritPedestalBlock(Entity).java`, and the
  visuals are in `client/SpiritPedestalRenderer.java` and `client/MeditationFormation.java`.
- Model: `models/block/spirit_pedestal.json`; textures `textures/block/spirit_pedestal_{column,trim,top}.png` (32x32).

### Under Qi Sense

Spirit treasures are vessels of qi, so in the grey plane of Qi they keep their colour:

- The auras of Cultivation Fruit, ginseng and whatever a pedestal holds, and a pedestal's streams and orbits around a
  meditator, are drawn on the Qi Sense layer instead of into the world, so they stay vivid while everything else is grey.
- Each one breathes out wood-qi motes that rise off it, more of them the older it is, with white-gold metal qi mixed in
  from 5,000 years.
- A pedestal feeding a meditator sends its qi into them as motes (in place of the grey particles).
- Code: `client/QiSenseTreasures.java` (and `QiSenseClientHandler#emit`, `SenseOverlay`).

A meditating cultivator draws the land's qi into itself as motes, as many as it truly gathers (`QiSenseClientHandler#inflow`,
by its realm, stage and boosts): in the Upper Realm some 2 a tick at Qi Refining, 5 at Heavenly Being and 6 at Four Axis, and
past that the more for every realm (the user's ask, 2026-10-22, when the realms after Four Axis all drew in Four Axis's 6): Dao
Integration 7 to 8, Void Shattering 9, Sacred Vessel 11, Entering Nirvana 12, True Immortal 14, at most 16 with boosts. The lower
realms' thin qi gives half as many; an NPC cultivator draws in as a player gathering a tenth as fast.

The air's own motes are as thick as its qi (`QiSenseClientHandler#airQi`): some 45 about you in the lower realms, 450 in the Upper
Realm, 4,500 in the Great Void and **45,000 in the Immortal Realm** (its thousandfold air; the user's ask, 2026-10-27, when it showed
barely more than the Great Void's under the old cap of 6,000). Where the air is that crowded, the motes further than 9 blocks off are
drawn as small soft dots without their halo, so it costs no more to draw than the Great Void did. On the Great Void's Ancient
Battlefields their ghostly qi's **cyan yin** drifts besides, as thick as it (`#yinAir`): about half the motes there are yin.

## The mortal path and alchemy

Every new player starts as a **mortal**: no cultivation, no qi and no abilities, and meditation does nothing. First the
body is tempered through four stages, **Mortal Low, Mid, High and Peak**, by fighting, mining, sprinting and eating:

| Tempering from | Points |
|---|---|
| A fully charged melee hit / killing a hostile mob / killing anything else | 0.5 / 4 / 1 |
| Mining stone or deepslate / an ore | 0.2 / 3 |
| Sprinting | 0.1 per second |
| Food | 0.5 per food point (bread 2.5, steak 4) |
| Spirit Dew / a raw herb (right-click to eat) | 12 / 10 to 20 by age, doubled for rare herbs |

Low to Mid takes 120, Mid to High 200, High to Peak 300. Each stage grows the body toward Qi Refining Early's bonuses
(a third at Mid, two thirds at High, all of it at Peak), so awakening never weakens you. Only at **Mortal Peak** can a
**Marrow Cleansing Elixir** open the meridians and start the player at Qi Refining Early (a dusky steam of impurities
leaves the body, then the first light of qi). The ghost path waits on it too: a mortal, alive or dead, takes up and
cultivates no ghost method (see **The two paths**). Players who were already
cultivating in an existing world stay cultivators. Code: `MortalStage.java`, `Tempering.java` (all the amounts).

Pills are brewed in an **Alchemy Cauldron** (shapeless: a cauldron, two copper ingots and a gold ingot). Fill it with a
water bucket, put a fire under it (fire, soul fire, a lit campfire, lava or a magma block), then right-click the
ingredients in one at a time. Anything that doesn't fit a recipe with what's already in is refused, so nothing is lost.
When the ingredients make a recipe the water turns jade and the brew begins; it pauses while the fire is out. When it's
done, the pill pops out and the water is used up. Right-click with an empty hand to see what's inside (sneak to tip the
ingredients back out); an empty bucket takes the water back.

| Pill | Ingredients | Brew | Effect |
|---|---|---|---|
| Marrow Cleansing Elixir | Ginseng, Honey Bottle, 2 Bone Meal | 20 s | Mortal to Qi Refining Early |
| Qi Gathering Pill | Ginseng, Spirit Dew, Glowstone Dust | 20 s | More qi gathered per second for 5 minutes |
| Cultivation Pill | Ginseng, Huangjing, Glistering Melon Slice | 30 s | A share of the current stage's cultivation |
| Foundation Pill | Ginseng, Lingzhi, Spirit Ginseng, Jade | 45 s | Needed to break into Foundation Building |
| Core Pill | Spirit Ginseng, Spirit Lotus, Cultivation Fruit, Blaze Powder | 60 s | Needed to break into Core Formation |
| Longevity Pill | 2 Lingzhi, Huangjing, Golden Apple | 40 s | +20 years of lifespan per point of potency; each one taken in a life works half as well as the one before (Lifespan) |

The **Rebirth Pill** is no brew: it's found in the Upper Realm (Lifespan, below).

- **Grade.** Each pill comes out Low, Mid, High, Supreme or Immortal grade (white, green, aqua, purple, gold). The odds
  depend on the average age of the aged ingredients (the herbs, Cultivation Fruit): fresh ones give mostly Low; Immortal
  is only possible from 1,000 years and still rare (the table is `ODDS` in `PillGrade.java`).
- **Potency** = grade multiplier (1, 1.5, 2, 3, 5) x age factor (1 for fresh ingredients up to 2 at 10,000 years), so 1 to
  10. It scales every effect: Qi Gathering Pill +25% qi gathering per point; Cultivation Pill 15% of a stage per point;
  breakthrough pills start the new realm 5% in per point above 1 (up to 50%). The numbers are constants at the top of
  `PillItem.java`.
- **Breakthrough pills.** At Qi Refining Grand Perfection the breakthrough waits for a Foundation Pill, and at Foundation
  Building Grand Perfection for a Core Pill. Eating it opens the way; the tribulation still has to be survived, and dying
  in it spends the pill. Later realms need no pill.
- **Pill resistance.** Each Cultivation Pill makes the next one 25% weaker (down to 10%); it wears off at one pill's worth
  every ten minutes. A pill that would do nothing right now (a cultivation pill at a bottleneck, a breakthrough pill at the
  wrong stage, anything but the elixir for a mortal) isn't eaten.
- **Rare herbs.** Purple Lingzhi and Ochre Huangjing stand in for Lingzhi and Huangjing in any recipe and count as twice
  their age, so they push the grade up.
- Recipes are in `AlchemyRecipes.java`; the cauldron is `AlchemyCauldronBlock(Entity).java`; the Qi Gathering effect is
  `ModEffects.java`. Pill tooltips list their ingredients, and the cultivation menu names the pill a breakthrough needs.
- **Craft mastery** (2026-10-28, the user's pick: "the more you do it the better results you get"; `CraftMastery.java`).
  Alchemy, Forging and Formations each grow by practice through five ranks: Apprentice (0), Adept (20), Master (80),
  Grandmaster (250), Saint (600). Each recipe has a difficulty 0 to 3 (the elixir 0; Qi Gathering, Cultivation and Yang
  Preservation 1; Foundation and Yin Gathering 2; Core and Longevity 3) and teaches (difficulty + 1) x 2 practice a brew.
  A brew harder than the brewer's rank fails 12% of the time per rank short (the herbs ruined in smoke, half the practice
  still learned; the elixir never fails, so a first step is never lost). Each rank past Apprentice gives a 10% chance of a
  pill one grade better (`PillGrade#better`: never past the best grade herbs of that age can give at all), and a
  Grandmaster (10%) or a Saint (25%) sometimes draws a second pill. The cauldron keeps who started the brew and their rank
  then. Mastery is the player's own (a soul in another's body learns for itself), saved, synced, and carried over a
  reincarnation. The Stats tab has a third page, **Crafts**: each craft's rank, a gold bar toward the next, and what the rank
  does. A Codex page, Craft Mastery (Treasures and Alchemy, open from the start). Tests `CraftMasteryGameTests`.

```
/cultivation mortal                                   back to Mortal Low
/cultivation addtempering <amount>                    temper a mortal's body (500+ reaches Peak from Low)
/give @s defying-the-heavens:core_pill{PillGrade:4,PillAge:10000}   an Immortal-grade pill (grades 0-4)
```

## The Artifact Forge

Artifacts are forged (2026-10-28, the user's picks: "like the cauldron"; mastery "fail less, finer work"; no refining of
grades, forge new ones). The **Artifact Forge** (shaped: five copper ingots round a blast furnace, two iron ingots and a
Low-Grade spirit stone beneath) is a bronze furnace on four feet. Put a fire under it, as under the cauldron (lava, soul
fire or a magma block: 1.5 times as fast), right-click the materials in one at a time (anything that fits no working with
what's already in is refused, nine at most), then right-click with an **empty hand** to begin: some workings start the
same way (a flying sword's two metal and a stick are a glaive's but for a second stick), so none begins by itself. The one
who began it is its forger: they must stay within 5 blocks and it draws its grade's qi from them every second, or it
stands still (told why every few seconds). Empty hand: what's in, or how far along; sneak + empty hand: the materials
back (a working stops, its qi spent); breaking the forge drops them too.

| Grade | Metal | Stones (2) | Demon core | Time | Qi/s | Difficulty |
|---|---|---|---|---|---|---|
| Mortal | iron ingot | Low | none | 20 s | 1 | 0 |
| Spirit | gold ingot | Mid | Qi Refining+ | 30 s | 3 | 1 |
| Earth | diamond | High | Core Formation+ | 45 s | 8 | 2 |
| Heaven | netherite ingot | Supreme | Nascent Soul+ | 60 s | 25 | 3 |
| Immortal | Immortal Jade | Immortal | Dao Integration+ | 90 s | 200 | 4 |

| Kind | Make-up (besides the stones and core) | What it does |
|---|---|---|
| Flying sword (jian) | 2 metal, stick | blow 6-10, 1.6 swings/s; Sword Flight on it costs 10/20/30/40/50% less qi |
| Saber (dao) | 3 metal, leather | blow 7-12, 1.2/s; the most might (below) |
| Spear (qiang) | 1 metal, 2 sticks | blow 6-10, 1.3/s; pierces 1/1/2/2/3 foes behind the target for 50-75% of the blow |
| Glaive (guandao) | 2 metal, 2 sticks | blow 7-12, 1.0/s; sweeps everyone within 2.5-3.5 blocks for 40-65% of the blow |
| Element banner | 2 white wool, stick | held in either hand, its element's spells +5/8/12/16/20% (not added to a Sacred Vessel's: the greater holds) |
| Qi gourd | pumpkin, glass bottle (+1 metal from Earth) | holds 100/300/1,500/8,000/60,000 qi: sneak + use pours your qi in, use drinks it back |
| Protective jade | 2 jade, string (+1 metal from Earth) | in a ring slot, 10/15/20/25/30% of harm paid from qi instead (a whole health bar's worth costs half the pool); never a tribulation's, the Decays' or anything that bypasses invulnerability; two worn don't stack |

- **Might.** From Spirit grade up a blade adds a share of the wielder's whole attack (MULTIPLY_TOTAL): 5/10/15/25%, a
  saber 7/14/21/32%, so a blade stays worth holding as the realms' own strength grows. Every blade is a sword to ride
  (Sword Flight) and sweeps as vanilla swords do. Uses: 400/900/1,800/3,000/unbreakable, repaired with the grade's metal.
- **The banner's element** is its demon core's; a Mortal banner takes a token instead: blaze powder (fire), a prismarine
  shard (water), any sapling (wood), clay (earth), an iron nugget (metal). Its cloth is tinted the element's colour.
- **Mastery** (`CraftMastery`, Forging): a grade harder than the forger's rank fails 12% per rank short (the materials
  burnt, a demon core given back, half the practice still learned); each rank past Apprentice a 10% chance of **Fine**
  work, each rank from Master 5% of **Perfect** (rolled first). Fine raises all its powers 10%, Perfect 25% (NBT
  `ArtifactQuality`; a blade's blow by its work through Fabric's stack-aware `getAttributeModifiers`, so its tooltip
  reads as a sword's). A working teaches (difficulty + 1) x 2 practice.
- Heaven and Immortal artifacts are fireproof; Immortal and Perfect ones shimmer.
- **Where else.** Sect elders sell a Spirit one (Courteous), sect masters an Earth one (Warm), rogues now and then a
  Mortal one, the Immortal Realm's merchants a Heaven one and an Immortal one (Warm), the Court's Quartermaster the day's
  Immortal artifact to Captains (6 tokens). Sect treasuries hold Spirit and Earth ones, Heaven ones beyond the Overworld,
  Immortal ones in the Immortal Realm. Cultivators buy them back at two thirds of the price (`Artifacts#worth`).
- Code: `ArtifactForgeBlock(Entity)`, `ArtifactRecipes`, `ArtifactGrade`, `ArtifactKind`, `Artifacts`, `ArtifactWeaponItem`,
  `ElementBannerItem`, `QiGourdItem`, `ProtectiveJadeItem`; art `tools/beast-art/ArtifactArt.java`. Codex pages The
  Artifact Forge, Forging Artifacts and Artifacts (Treasures and Alchemy). Tests `ArtifactGameTests`.

### Weapons of the elements (phase 2)

Five weapons made of an element itself (2026-10-28, the user's ask "some made of their element"; `ElementalWeaponItem`),
forged at the Artifact Forge from **Spirit grade up** only: the element takes a weapon's shape through a demon core of that
element (the core's element must match; its realm Qi Refining / Core Formation / Nascent Soul / Dao Integration and up, as
the grade's). The grade's two spirit stones go in too, and the element's own matter:

| Weapon | Matter | Blow (Spirit..Immortal), swings/s | On each blow | Right-click art (reach by grade) |
|---|---|---|---|---|
| Flame Blade (fire) | 2 blaze rods, magma cream | 8/9/10/12, 1.6 | +20-40% of the strike as fire qi; burning 4/6/8/10 s | Flame Arc: a 110° sweep of fire, 4/5/6/8 blocks, sets burning |
| Tide Spear (water) | 3 prismarine crystals | 7/8/9/11, 1.3 | +15-30% as water qi; Slowness II 2-5 s (III at Immortal), puts out fire | Surging Tide: ride a wave 5/6/8/10 blocks forward (to the first wall), striking and slowing all in the way, no fall harm |
| Vine Whip (wood) | 2 vines, Blue Spirit Log | 6/7/8/10, 1.8 | +15-30% as wood qi; rooted 0.75-1.5 s (`WoodSpells#bind`), not again until 2 s after | Binding Lash: lash the first foe on a 8/10/12/14 block line and root it twice as long |
| Mountain Hammer (earth) | 2 obsidian, Jade Stone | 10/12/14/17, 0.8 | +15-30% as earth qi; staggered: knockback 0.8-1.5, Slowness III + Weakness 1-2.5 s | Mountain Quake: everyone within 3/4/5/6 blocks struck and staggered |
| Golden Light Sword (metal) | 2 gold ingots, glowstone dust | 8/9/11/13, 1.5 | +35/45/55/70% as metal qi: the cutting edge | Golden Crescent: a line of golden qi 10/13/16/20 blocks (to the first wall), cutting through all on it |

- The qi share is of the wielder's whole strike (`attackOf`: their attack attribute) and passes armour (`ModDamageTypes#qi`,
  the element spells' harm; the blow's moment of grace set aside for it). The element's effect comes once a full swing at
  most (`ArtifactWeaponItem#mayReach`, as the spear's pierce). Might (MULTIPLY_TOTAL) 6-28% (whip 5-24%, hammer 8-36%).
- **Arts** (main hand only): each costs 8% of the wielder's whole pool (`ART_COST`) and has a cooldown shown on the item
  (Flame 2.5 s, Tide 3 s, Lash 2 s, Quake 4 s, Crescent 2.5 s); each strikes for 60-160% of the strike as the element's qi.
- While held, the element drifts off it (server particles every 6 ticks). Mended with its element's matter; the Flame Blade
  is fireproof at every grade. Sold at half again the grade's price (`Artifacts#price(kind, grade)`): an NPC's random
  artifact may be the weapon of its own method's element; sect treasuries hold Spirit ones, the upper worlds' Heaven ones.
- Art: animated 8-frame strips with `.png.mcmeta` (`tools/beast-art/ElementalArt.java`, written with the artifacts).
  Codex page Weapons of the Elements. Tests `ElementalWeaponGameTests`.

```
/give @s defying-the-heavens:artifact_forge
/give @s defying-the-heavens:heaven_element_banner{ArtifactElement:"FIRE",ArtifactQuality:2b}   a Perfect Heaven fire banner
/give @s defying-the-heavens:immortal_golden_light_sword
```

### Natal treasures (2026-11-13)

The user's "Build as designed" (`NatalTreasures`). Every blade forged since stamps its forger on it (`ArtifactForger`,
`ArtifactForgerName`: `ArtifactForgeBlockEntity#finish`, a tooltip line). From Core Formation (`TwoPaths#higherRank`, heaven or
Demon Path), sneak + use the forge (not working) holding a blade one forged oneself: bound as one's natal treasure (`NatalId`,
`NatalOwner`, `NatalOwnerName` on it; `PlayerCultivation#natalTreasure` saved, and synced for the ability), one at a time.
Sneaking with it again asks, and a second time within 5 s unbinds it (a soul wound); binding another while one is bound asks
too, then severs the old bond (the same wound; this is the way out when one's treasure is lost for good).
- **Might:** while its owner holds it, `NatalRank` (their rank, kept each second by `ArtifactWeaponItem#inventoryTick` ->
  `NatalTreasures#held`; removed in anyone else's pack) gives `ArtifactWeaponItem#getAttributeModifiers` a MULTIPLY_TOTAL attack
  modifier of 0.1 for each realm from Core Formation (CF 0.1, NS 0.2, ...). A blade whose bond is gone (`natalTreasure` no longer
  its id) is loosened back into a plain blade when its owner next holds it.
- **Raising its grade** (the one refining there is: the 10-28 "no refining" stands for every other piece): the natal blade in
  the forge with exactly the next grade's materials of its kind (`ArtifactRecipes#refining`/`#nextFor`; the `Tally`'s blades
  apart; a blade fits only as one natal treasure and the next grade's materials) is that grade's working (time, qi, odds); only
  its owner may begin it. Done: `NatalTreasures#raised`, the next grade's item with its tag (work, forger, bond) and no wear;
  failed: the materials burnt, a core given back, the blade given back unharmed.
- **Natal Recall** (`Ability#NATAL_RECALL`, an act; `CultivationManager#toggleAbility`): 10% of the qi pool, once in 10 s; it
  looks in the owner's pack, on the ground (`EntityType.ITEM`), other players' packs, any entity's equipment, item frames and
  container entities, then every block container in the world's loaded chunks (`mixin/ChunkMapAccessor`); to the main hand
  (what was held into a free slot; no room: the pack, or the feet), a streak of light from where it was. Nothing found: nothing
  spent. Not across worlds, and not out of a forge it is being worked in.
- **Breaking** (`ArtifactWeaponItem#wear` for blows and blocks, the sword's own wear with its break told): the bond gone and the
  owner's soul wounded (`NatalTreasures#wound`): `PlayerCultivation#soulWoundUntil` (saved) 20 minutes on, `ModEffects#SOUL_WOUND`
  (attack x0.7) given back each second if milk or death took it early, and `PlayerCultivation#maxQi` x0.5 through
  `NatalTreasures#poolFactor` (the server's flag each second; the client's own from the effect). Broken in another's hands with
  its owner away: wounded when they come back (`#login`, not across a restart). On the ground it never despawns and nothing
  harms it (`mixin/NatalItemEntityMixin`).
- Codex "Natal Treasure"; icon `tools/beast-art` `natalrecall`; tests `NatalTreasureGameTests`.

### Legendary weapons (phase 3a)

Weapons never forged, one of each in the whole world (2026-10-28, the user's ask "some famous weapons ... unique immortal weapons
that some named cultivators have like tamed tribulation lightning", and their picks: one per world, dropped at death and re-bonded).
`Legend`, `Legends` (the record), `LegendaryWeaponItem`, `LeiZhen`, `SwordSpirit`, `LegendSites`; 3b below, the rest of the design in 3c.

- **One true stack**: `Legends` (SavedData) keeps each legend's serial; the stack made last carries it (`LegendSerial`). Any other
  (an older one, the creative menu's, a copy) is a **hollow echo**: no power, and shown so once a player carries it. One lost for
  good (out of the world, a dropped stack left to vanish) **reforms at home a day later**, its trial or keeper with it.
- **Too heavy** below its lowest realm: it slips from the hand. **Bonding**: two minutes' meditation with it in the main hand
  (`BOND_TICKS`); only its owner's hands wake its powers; whoever takes it after must bond anew. **Awakening** by the owner's realm:
  stage 1 at its lowest realm and one on, 2 from two realms on, 3 from four on: blow +2 a stage, might 40/55/70% (0 unwoken 20%).
- **Ganjiang** (yang, from Core Formation): a sword tomb on an Overworld mountain 1,000-2,200 blocks from spawn, laid when someone
  first comes within 96 (old paving, broken pillars, buried bronze-hilted blades: `BuriedBladeBlock`). Within 12 of its stone the old
  blades rise: two waves of sword spirits (3, then 4); beat both, then right-click the stone (`LegendStoneBlock`) to draw it.
  Leave, and the trial waits to be won again. Blows add 30/40/55% of the strike as fire qi and burn 3/4/6 s.
- **Moye** (yin, from Core Formation): a yin pool among the Other Shore's flowers in the Netherworld, 400-800 from its heart. Near
  it, her ghost rises (Core Formation Grand Perfection, a relic keeper) with the sword; slain, she drops it. Blows add yin (the
  dead's harm, passing armour) and chill; her blows reach the dead in full (`GhostSystem#reaches`, `#scaled`).
- **The pair**: one in each hand, both bonded, every blow strikes twice (fire and cold). **Twin Dragons** (right-click, 8% of the
  pool, 15 s): a spirit of each sword held flies out and fights the owner's foes for 6/9/12 s (`SwordSpirit#called`).
- **Heaven's Tribulation Spear** (from True Immortal), a bolt of heavenly tribulation itself (the user's word: drawn by the client's
  `TribulationSpearRenderer`, a jagged spear-shaped bolt of the tribulation's blue struck anew every two ticks, forks crackling off
  it). Carried by **Lei Zhen**, mad (the user's asks): Golden Immortal Grand Perfection (the fourteenth realm), he **roams the
  Immortal Realm's wilds under his own storm** (as the True Dragon's: the sky and fog grey near him, harmless lightning striking about
  him, the oftener while he fights), 800-2,600 blocks from the Southern Heavenly
  Gate and clear of its cities and sects, about three blocks a second whether anyone is near or not; in the world only while
  someone is within 192, he **goes for anyone in his consciousness** (160 blocks), players and cultivators alike (not one in
  creative), raving, and calls the spear's bolt down on whoever he fights. Slain, he drops it. A new owner tames it: two
  minutes' meditation, then three bolts it calls down to survive. Each blow's lightning leaps to 1/2/3 foes about the target.
  - **Heaven's Brand** (right-click, 10% of the pool, 6 s; reach 24/32/40): a tribulation bolt on the foe looked at; a **player** it
    strikes is branded, **10/15/20% more bolts in every heavenly tribulation** they face, for good (one at the least, `TribulationManager#branded`;
    100% at most; heaven's and the Demon Path's tribulations, not the Netherworld's). Lei Zhen's bolt never brands (the user's word).
  - **Held out in its owner's own tribulation** (either hand, bonded) it **drinks every third bolt**: none of those reach them, and
    each makes it the stronger for good (+1% might per 500 bolts, kept in the record so a reformed spear keeps it; the tooltip
    shows the count).
- **Rumours**: every cultivator talks of the legends, in every world (far ones by the world they lie in, near ones by direction
  and distance); a tale is told a player once, and untold legends come first. Codex chapter Legends (three pages, opened by the
  advancements Legends of the World, Yang and Yin, The Tribulation Breaker; One in All the Worlds for bonding).
- Art: Ganjiang's and Moye's 3D models and 16-frame living textures (fire rising, cold sinking along the blade:
  `tools/beast-art/LegendArt.java`, `java BeastArt.java <assets> legends [sheet.png]`). Tests `LegendGameTests`.

### Legendary weapons (phase 3b)

Three more legends, each with its own guardian (`LegendGuards`: a guard hunts its one prey, and whoever strikes it, until one of them
falls or the prey gets 128 blocks away; the hunts aren't saved). Their arts cost 10% of the pool; the vast ones are drawn by `Colossus`
(an item made vast for a moment, its harm landing at its moment: `ColossusRenderer`).

- **Xuanyuan Sword** (from Nascent Soul): a jade shrine (white quartz terrace inlaid with jade, eight pillars, a dais of gold) on the
  **Jade Firmament's highest peak within 640 blocks of its heart**. Only the **righteous** can draw it, and drawing it raises
  **Chiyou's shade** (Nascent Soul Grand Perfection, ox-headed, twice a man's height, the Fallen War God), which hunts the drawer; it is
  made flesh by its hatred, so the living's blows land on it in full. It **won't stay with the devilish** (it flies home to its stone)
  and answers only while its owner is righteous. Blows add 30/40/55% of the strike as golden (metal) qi, **twice that on the evil**
  (the devilish, the Demon Path and demon races, demon beasts, heart demons, the dead), and reach the dead in full.
  **Yellow Emperor's Judgement** (8 s; reach 24/32/40): the sword falls vast out of the sky where you look (10/13/16 times a held one),
  1.5/2.0/2.6 times the strike in golden qi within 4/5/6 blocks, twice on the evil, everyone thrown back.
- **Sun-Shooting Bow** (from Heavenly Being): a dead sun fell on a **barren or ashen world near the Overworld**: the one that lay
  nearest it before space became a ball (`LegendSites#deadStarWorld`, so a world made before keeps its crater; in the ball still the
  nearest in three worlds of four, most often one of Taiyang's own), on its east-facing side (its land's middle): a crater of basalt and blackstone, magma and fires, a gilded cinder in its middle. Near it (24) the
  **Golden Crow** rises (a new beast, `BeastKind#GOLDEN_CROW`, three-legged, black and gold, Heavenly Being Grand Perfection, never born
  wild: `Tier#GUARDIAN`); slay it to draw the bow; leave (40) and it returns to the cinder. Rumours name the world. It **needs no
  arrows**: let go, an arrow of sun qi (a burning spectral arrow, full draw 0.9/1.1/1.4 of the strike, plus 30/40/55% as fire qi).
  **Falling Sun** (sneak and let go at full draw, its own 8 s wait: arrows still fly meanwhile; reach 32/40/48): a sun falls and
  bursts, 1.4/1.8/2.4 times the strike as fire within 4/5/6, burning.
- **Sea-Fixing Needle** (from Entering Nirvana): a black iron pillar banded with gold (`SeaPillarBlock`, unbreakable) standing 40
  blocks out of the **Immortal Realm's open sea of clouds**, 600-1,400 from the Southern Heavenly Gate, clear of people and 400 from the
  Kun's sea. A hand on it at Entering Nirvana or above **pulls it free**: the pillar shrinks into the hand, the sea surges (everyone
  within 24 thrown back, the clouds churning), and **Ao Guang, Dragon King of the East Sea** (a dragon-race True Immortal Early, aloft)
  rises to take it back. **Kept behind the ear**: never dropped at its holder's death (`Legends#keepBehindTheEar`, from
  `Player#dropEquipment` and a ghost's rebirth), given back as they live again. Blows add earth qi and throw. **As You Will**:
  right-click, it stretches 24/32/48 blocks where you look (6 s); sneak, it grows to a mountain (18/24/32 times a held one) and comes
  down where you look (10 s; 1.6/2.1/2.8 times the strike within 5/6/8).
- Codex pages The Xuanyuan Sword, The Sun-Shooting Bow, The Sea-Fixing Needle (advancements The Yellow Emperor's Sword, Nine Suns
  Fell, As You Will), and the Golden Crow's Bestiary page. Art: the Xuanyuan Sword (a golden jian, light flowing up its blade), the
  Needle (black iron, gold bands, old characters glowing down it), the bow (red lacquer and gold, a sun on its grip, its string and
  arrow of sunfire; at rest and three pulls), the pillar's blocks (`LegendArt`), and the Golden Crow's body (`Bodies#goldenCrow`).
- A legend's model now stands on its point in its stone and in the vast arts (+135 about z: a model's "fixed" view mirrors it first;
  at -135 the swords lay flat across their stones from 3a on).

### Legendary weapons (phase 3c)

- **Pangu's Axe** (from Earth Immortal, the realm past True Immortal): in the heart of the **Primordial Chaos**; slain, the Chaos drops
  it (floating, glowing) while it is there (`Legends#fromTheChaos`); lost, it is in the next Chaos. Blows add 30/40/55% of the strike as
  metal qi and **pass every ward** (auras, Golden Bell, wards, protective jade: `HeavenSpells#incoming`); **no barrier holds against
  it** (its wielder can break any, at the fastest, and every blow on one shatters it: `Formations#canBreak`, `#batter`); **foes' Law
  domains have no hold on its wielder**, and a blow on a domain's owner folds it. **Split Heaven and Earth** (10% qi, 12 s; 32/48/64
  blocks): a cleave along the land where you look, a tear in space down its length; everyone within 2.5 of it struck 2.0/2.6/3.4 times
  the strike and thrown aside; barriers it crosses shatter, Law domains on it fold; a player's (spell griefing on) splits the land.
- **The Venerables' five weapons** (from True Immortal), the Four Symbols and the Yellow Dragon: the **Azure Dragon Glaive** (wood),
  **White Tiger Saber** (metal), **Vermilion Bird Fan** (fire), **Black Tortoise Mace** (water), **Yellow Dragon Seal** (earth). Each
  in its Venerable's hand at the Celestial Court (`Legends#venerables`), fought with, its art cast now and then. Blows add the element's
  qi (metal's 1.3 times) and its touch: roots slow, burning, chill and throw, stagger and fliers brought down. Arts (10% qi, 20 s): the
  symbol's own Dao Integration spell cast through it at its wielder's realm (Azure Dragon, White Tiger's Pounce, Vermilion Bird's
  Descent, Black Tortoise Bastion, Seal of Ten Thousand Mountains).
- **Dao Duel** (`SparSystem.Terms#DUEL`): a **General of the Court** talking to a Venerable with its weapon in hand may choose Spar, then
  the Dao Duel, however far above them it stands, holding **32 Court Merit Tokens** as the stake; it holds back to their realm. Won, it
  hands the weapon over and keeps its post (`Legends#handOver`; tokens back); lost, it keeps the tokens. One a day with each. A lost
  weapon reforms in its Venerable's hand.
- Codex pages Pangu's Axe and The Venerables' Weapons (advancements Heaven Above, Earth Below; The Four Symbols; A Dao Duel Won).
  Art: six 3D models with living textures (`tools/beast-art/LegendArt3c.java`: a flat shape built a row at a time, each row its own
  slice of the shape's picture).

```
/legend list                          where each is, who has it, its serial (and the spear's bolts drunk)
/legend give <ganjiang|moye|tribulation_spear>   a new true stack (every other one an echo from then on)
/legend reform <legend>               made anew at home now
/legend goto <legend>                 to its resting place (or near Lei Zhen)
/legend brand <player> <percent>      set heaven's brand on a player (0 lifts it)
```

## Puppetry (phase 1, 2026-11-17)

Puppetry is the fifth craft (Stats tab, Crafts page). A puppet is a **frame**, a **demon core** for its heart and fuel (it never runs
out), and the **circuits** its puppeteer paints on the frame's board with the Inscription Brush. Nothing depends on the puppeteer's own
realm: the frame's grade and the core decide how strong a puppet is.

**Making one.** Forge a frame at the Artifact Forge (no core goes in there): a **humanoid** (fights and guards) or a **bee** (carries
between chests, runs messages), in five grades of the grade's own matter and look: Mortal oak, Spirit copper (bronze), Earth iron with
jade, Heaven quartz (silver-white), Immortal gold, each with the grade's metal for the joints, string (humanoid) or feathers (bee), and
two of the grade's stones. Lay it on a **Puppet Workbench** (crafted: string, a Low stone, planks and a crafting table), set a demon core
in it, right-click the bench to open its board, paint (an Inscription Brush in your pack), and press **Seal** (four of the grade's stones,
a free slot, the heart of command fed). Left-click takes the frame (its drawing kept) and its core back off the bench without breaking it.

| Frame grade | Puppet's realms | Board | Slots |
|---|---|---|---|
| Mortal | Qi Refining to Foundation Building | 9 x 9 | 1 |
| Spirit | Core Formation | 11 x 11 | 2 |
| Earth | Nascent Soul to Heavenly Being | 13 x 13 | 3 |
| Heaven | Four Axis to Void Shattering | 15 x 15 | 4 |
| Immortal | Sacred Vessel to True Immortal | 17 x 17 | 5 |

The core sets the exact realm and stage (one too weak won't go in, one too strong runs at the frame's top). A frame's forged quality
places random **flaws** on its board: 3 Normal, 1 Fine, 0 Perfect.

**The board.** Nodes (limbs, head, art, heart of command) are fed by lines of qi from the core's four outlets; lines that touch join, and
a node passes the qi on to whatever else touches it (a line from the mouth feeds the head beyond it); a node nothing reaches is dead (a dead leg slows, a dead arm weakens, no art node means no art, a dead heart leaves the puppet inert). Five
scores, 0 to 100, decide its **grade** (their average, at most one grade above the weakest score's: Crude, Normal, Fine, Perfect), with
no dice anywhere:

- **Flow** (directness; blows and art x0.8 to x1.1), **Stability** (each vein's load carried all the way from the core against what
  the lines hold: a plain line the frame's matter's 2/2/3/3/4 by grade, a thick line or the ring twice that, the eight cells round the
  core anything; heat), **Harmony** (pairs fed alike, as many veins, mirrored; pace, aim and dodging x0.8 to x1.1), **Clarity** (leaks,
  stubs, dead weight; reaction, misfires, how far it hears you), **Resilience** (its load safe from any single cut: two veins on separate
  ways).

**Qi and veins** (the deeper circuits, phase A, 2026-11-17). The core gives the board **qi**: 14/18/22/24/26 by frame grade, +1 per stage
past Early its core stands at, +3 with the resonance ring closed (the board's Qi bar). Each side of a part a line reaches it by is a
**vein**; every vein draws the part's load (limb, head, heart 1; mouth or stinger 2; nothing on a Mortal frame, which has no art) and makes
the part stronger, one vein to four: arms' blows x1/1.2/1.35/1.5, legs' pace x1/1.1/1.2/1.3, wings' flight x1/1.15/1.3/1.45, a bee's
legs' load x1/1.5/2/2.5, the head's sight 32/40/52/64 blocks and reaction x1/0.75/0.5/0.25, the art (and a bee's sting) x1/1.25/1.5/1.75,
the heart's reach x1/1.25/1.5/1.75 and a seizer one rank more per vein past the first. A board whose veins want more qi than its core gives
**won't seal**; a puppet made before keeps its drawing and its farthest veins go unfed. Every blow heats a puppet (an art 3) on every
frame, shedding a point every 2 s; it overheats past 6/12/24 heat (Stability below 40/65/85; never from 85).

**Elements** (phase B). From Master a **phase seal** (the palette's last slot, clicked again or 0 for another element; its element's
forge token: iron nugget, sapling, prismarine shard, blaze powder, clay ball) on one of the core's four outlets tunes the lines joined to it
(never across a part) to its element; every vein they bring carries it, a part fed by two elements has both; two elements' seals in one
set of lines clash (none, shown red). Blows (arms; a bee's stinger) / art (mouth, stinger) / body (legs, wings, head, heart): **Metal**
bites through a third of armour / carries on to a second foe at half harm / each vein 15% a cut glances off; **Wood** heals the puppet a
tenth of the harm / roots 1 s / a cut Wood line grows back in 30 s; **Water** slows 2 s / slows 3 s / full speed in water, no fall damage;
**Fire** burns 3 s / burns 5 s / 10% swifter but +1 heat a blow; **Earth** knocks back / staggers / each vein +10% health and knockback
resistance (5 veins at most). A seal of the core's own element +2 qi, of the one overcoming it -2; two elements' lines close by (a Clarity leak) don't leak
if the one feeds the other (Wood-Fire-Earth-Metal-Water) and give +1 qi a pair, leak twice over and heat if the one overcomes the other.
From Master the Circuit Paths seal their outlets in the core's own element.

**Arrays** (phase C). A small shape of strokes touching a part, recognised by the board (outlined in its colour, told of on the part's
tooltip), gives a technique and draws its qi after every vein (short of qi, arrays go unfed first); it works while its part is fed and the
core's qi reaches its strokes, never in the eight cells round the core: **Eye of Discernment** (a relay knot touching the head, lines on
its other free sides; 2 qi): sees the invisible, reacts at once, +16 sight - without one a puppet ignores invisible foes; **Guard Coil**
(2x2 thick lines touching an arm; 2): turns a foe's blow aside every 8 s; **Gale Stair** (3 diagonals in a slant touching a leg or wing; 2):
dashes up to 8 blocks at a foe out of reach every 6 s; **Gathering Spiral** (a gathering knot touching the art's node, lines round it; 2):
charges back twice as fast; **Iron Lock** (a ward touching the heart, bridges on its free sides; 3): can't be seized, a Circuit-Freeze
Talisman holds it half as long. A **Twin Seal** (a coil or stair mirrored on both halves of a pair) halves the wait for 1 qi more. Whoever
can paint the strokes can draw them; the paths draw them where the frame has room (Scout/Sentinel Eye from Adept, Brawler coil and
Scout/Courier stair from Master, Caster spiral from Grandmaster, Balanced/Sentinel lock and the twins at Saint). The paths also feed the
head straight through the mouth now, and Balanced raises the art's node last of each round.

**Souls** (puppets, phase 2a). Every puppet has a **Soul-Binding Ring**; empty, it is hollow. A beast (an animal, a demon beast) or a
cultivator slain by you or your puppets within 16 blocks of one of your puppets with an empty ring is drawn into the nearest such ring
(a cultivator's: -10 alignment, a devilish deed). A beast's soul: +8 sight, a 10% dodge, 10% swifter. A cultivator's: the puppet takes its
name, a charge more of its core's art, and casts one or two of the cultivator's own arts (its deepest striking spells) every 10 s in a
fight at the puppet's realm. While its puppeteer is in the world with it and it can act, its circuits **copy** the soul; after an hour
(three game days) the copy is whole, the real soul goes on and the puppet keeps all it gave. By a Puppet Workbench (its board open with the
brush, within 8 blocks of one): **Release** the real soul early (a cultivator's: +5 alignment), **Move** it into another of your puppets
with an empty ring by the same bench (copying anew), **Wipe** a whole copy. A soul is never an item.

**Bodies of flesh** (puppets, phase 2b). Sneak-right-click a fresh or rotting cultivator's body (an NPC's: never a player's, a mortal's,
bones or the long dead's) with the Inscription Brush: its loot spills, you get **Body of <name>** (a humanoid frame of the grade whose
realms hold the dead's; -10 alignment). Its board is its **meridians**: a Master's Balanced layout already drawn (flesh-coloured), never
wiped or painted over; rot breaks 2 to 12 of them, mended with a plain line. It **refines** a game day (20 min) on a Puppet Workbench
before sealing (kept off the bench). Heart: a demon core of at least the dead's realm (a demon's body brings its own). The puppet stands
at the **dead's own rank**, at a cultivator's **full might** (1.0, a frame's 0.7), in the dead's likeness (skin, a demon's head), its art
the dead's element; wrecked it leaves its core and bones, dismantled its body. **Righteous cultivators** who see you with one (within 16)
take you for an enemy.

Ranks give strokes, readings and the **Circuit Path** (a ghost layout laid over the board, every stroke in its own colour; the Path button
again for the next **build**: Balanced, Brawler, Scout, Sentinel, Caster on art frames, a bee's Courier; an Apprentice knows Balanced only):
Apprentice plain lines and the trunk path; Adept relay knots, Flow; Master thick lines, bridges, diagonals, Stability and Harmony;
Grandmaster cooling vents (an iron ingot), gathering knots (a spirit stone; a vein of the art that gathers a second charge), Clarity,
Resilience, the live grade and a heat map; Saint ward knots, the resonance ring (+3 qi) and the weak spots. Each rank's path feeds only as
many veins as its strokes can carry cool. A **Circuit Diagram** (the Copy button: a sheet of paper and four brush strokes) carries a layout to trade or keep;
held, it lies over a board of its make. **Circuit Fragments** from the secret realms' Bronze Puppets join, four quarters, into an Ancient
Circuit Diagram (a Saint's layout).

**Puppets.** Seven tenths of a cultivator of their realm, as their circuits allow; they never cultivate and never mend by themselves.
From Spirit grade a humanoid's art is a mouth beam and a bee's flies from its stinger, in the core's element, with charges that come back.
Each fifth of its health lost cuts a line (Metal qi cuts one more and strikes x1.5); its owner repaints cuts with the brush (right-click
the puppet) and mends a quarter of its health with its frame's matter. Wrecked, it leaves its core and some matter. With Qi Sense on,
its circuits glow on its back. Some wandering cultivators field puppets.

**The Command Seal** (two jade, a gold ingot, string): right-click the air for the list of all your puppets (order, health, place),
right-click a puppet for its page: Follow, Guard (where you stand), Hold; a bee's Work between two chests marked with the seal (sneak and
right-click them), or a
message to any player in the world (it flies off, speaks it, comes back; Heaven and Immortal bees step there at once); Take apart (its
frame, drawing kept, and core back). Slots by rank 2/4/7/11/16 (+1 per 20 Spirit points); reach by rank 32/48/64/96/128 blocks or the
Consciousness Domain, times its Clarity's share and its heart's veins' reach. Held on another's puppet the seal **seizes** it if your
rank stands above its maker's (two above for Fine circuits, three for Perfect, one more per heart vein past the first) and your seal's
grade stands above the one it is bound to. The **Circuit-Freeze Talisman** (drawn with the brush) freezes puppets for five seconds.

**Ranks of command** (puppets, phase 2c). A Command Seal has a **grade**, Mortal to Immortal: sneak-right-click a Puppet Workbench to
raise it one grade for 4 spirit stones of the new grade, as high as your Puppetry allows (Apprentice Mortal ... Saint Immortal). A puppet
is bound to the best seal you carry when you seal it (and to a better one you order it with); seizing wants a seal above that grade (NPC
puppets: Spirit). A **Sub-Seal** (the page's button, a sheet of paper) lends one puppet: its holder right-clicks it to have it follow
them, guard where they stand, hold; your own order takes it back, **Revoke** voids every Sub-Seal written for it. A Grandmaster or Saint
makes an Earth+ humanoid a **General** (its page, 8 stones of its frame's grade): **Muster** takes up to 8 of your puppets within 16 blocks
into its ranks (out of the world, still listed and in your slots), **Deploy** sets them down round it; they spill out if it falls. A
Saint's puppet whose soul copy is whole grows **a mind of its own** after three more game days under control: a name of its own and a
bent from what it did most meanwhile: Fierce (blows: +15% blows), Watchful (on guard: +8 sight, takes up foes twice as fast), Steadfast
(harm borne: +20% health), Swift (ground covered: +15% pace and flight), Canny (arts cast: heat shed x2, art charges x1.5 as fast).

**Players in puppets** (puppets, phase 2d). A player slain by you or your puppets within 16 blocks of one of your puppets with an empty
ring has their soul drawn into it (-10 alignment; gamerule `puppetSoulBinding`, on); willingly, **Enter it** on your own hollow
puppet's Command Seal page (beside it, pressed twice) or **Offer to <the player beside you>** there and their **Accept** (their screen
pops up with Accept/Decline): the body dies, the soul goes in. **By Soul Projection**: a nascent soul out of its body right-clicks a
puppet (possession's reach and qi; the puppet's realm no bar): its own hollow puppet entered for good (as Enter it), another player's
hollow puppet holds it captive (struggle to get free; NPC puppeteers' puppets refuse it); a soul inside below the projector's highest path
(realm and stage) is driven out (beast/cultivator souls and copies gone; a player's goes on as from a wreck, PvP only), one as strong or
stronger holds; the soul snaps home and the body dies there. The soul's own screen ("Your Soul": opens as it wakes in the puppet, then
with the inventory key while held) holds its buttons (held: Let go, Struggle, Its board). The G menu's first tab, in the Cultivation tab's
place, is **Circuits**: a free soul's own body's board (Leave it and Your puppets under its Soul line), or a held soul's captor's board to
look at only, its **command line** (core to heart) glowing violet, the next cell to cut filling as the struggle cuts it (seconds per cell
on hover), Struggle and Let go under its Soul line, refreshed each second. **Held**: a spectator
watching through its eyes; **Let go** is a death as any (no second body; a nascent soul lingers there to take another body); under
control (the puppeteer in its world; the held one online or not) the puppet copies the soul, whole after an hour, then the real soul is
pushed out straight to the Netherworld and the puppet keeps the name and look (the player's skin; released, the copy fades at half
speed). **Struggle** (Puppetry >= the puppeteer's, or own realm above the puppet's): the command line taken from within, core to heart,
a cell per 30 s (halved per rank/realm above, x4 warded); no line left to the heart = free. The puppeteer's page: **Release**/**Control**, **Sever** (free for
good); the puppeteer away = released, slain = free. **Playing it**: the player rides inside, steering it as a soul steers a possessed
body (bees fly), left-click its blow, the cast key (C) its art; otherwise living as ever (the user's ask: right-click uses things, E opens
the pack, digging, picking up and dropping; never sleeps nor rides anything else); untouchable and unseen (not drawn to yourself
either; in first person your hand is the puppet's own arm, a bee's none), what you hold shown in the puppet's hands to everyone, no
hunger, ageing or cultivation (own record sealed, techniques dormant);
free: **Its board** (paint with own qi), **Leave it**, **Your puppets** (the list, no seal needed). Wrecked or taken apart, the soul goes on. Seizing a player's own
puppet body takes 30 s.

**The linked army** (puppets, phase 3). A **Link Knot** (Grandmaster stroke, key L; against the heart, a fed heart vein through it; GM+
Circuit Paths draw one) links a puppet: your linked puppets within 16 blocks of each other get +3% blows and art each (+30% at most), and
pass your orders on (a chain of your linked puppets, each within 16 of the next, from one in your reach). **Formations**: 4+ of your linked
puppets on one foe spread round it at even angles; all within 4 blocks and no gap over 135 degrees: the foe is Bound and crushed each
second for 25% of their blows together. **Puppet Factory** (block; its maker only): a Circuit Diagram, the frame's forging matter + 4 of
its grade's stones and a demon core per copy; while its maker is online, within their slots and Puppetry (the diagram's highest stroke),
it builds copies with exactly that layout (a Normal frame cast with its flaws off the lines, else flawless), 30 s a grade from Mortal's,
hollow, holding on top of it; no practice taught. Within 8 blocks it mends its maker's puppets (a cut line every 5 s, 25% health per piece
of frame matter); its button: **Repair only**. **Overseer Core** (block): 9 diagram slots; every cut and overheat of its keeper's puppets is
recorded by design (make + grade + drawing as drawn), and written on its diagrams as a **wear map** (its screen; the bench's diagram
ghost: red cells cut, orange rings hot). **Knowing the enemy's circuits**: wrecking another's puppet teaches its design and drops its
diagram; against that design +25% damage (you and your puppets), cuts land on its critical lines, seizing wants a rank less. **Self-repair**:
right-click your puppet with a Spring of the Ancients: it mends a cut line every 20 s (kept through dismantling). **Shielded core**:
demon core + 4 Jade + 4 Obsidian (shapeless): in the lower realms a puppet above HB Grand Perfection stands at half health and harm, and
Realm Suppress halves puppets; shielded, neither. **Self-destruct** (its page's top button, twice): a 1.5 s fuse, then 6x its blow
(25% at the edge) within 3 + 1.5 x frame grade blocks, sparing you and yours, no blocks broken; nothing left, its core gone; a player's
soul in it dies normally.

Op: `/cultivation craft` lists every craft's rank and practice; `/cultivation craft <alchemy|forging|formations|talismans|puppetry>
<apprentice|adept|master|grandmaster|saint>` sets that craft to the start of that rank; `/cultivation craft <craft> add <practice>` adds
practice.

## Talismans (2026-11-10)

The fourth craft (the user's "Build as designed"): `Talismans`, `TalismanPattern`, `TalismanItem`, `TalismanEntity`.
- **Drawing:** the Inscription Brush in one hand, Talisman Paper (4 paper + yellow dye = 4) in the other. Use with no pattern set
  (or sneaking) opens the pattern list (the inscription screen, kind 2: `Talismans#offer`, C2S inscribe kind 2 -> `#choose`, set
  on the brush as `TalismanPattern`); use held 40 ticks (`UseAnim.BRUSH`) draws it (`InscriptionBrushItem#finishUsingItem` ->
  `Talismans#draw`): 1 paper, 1 redstone (cinnabar), the pattern's extras, `qiShare` of the qi pool (no pool: can't draw), 1
  brush wear. Craft `CraftMastery.Craft.TALISMANS`: fails `FAIL_PER_RANK_SHORT` 12% a rank short of the pattern's difficulty
  (paper and cinnabar lost, half the practice); Fine/Perfect as the forge (`ArtifactForgeBlockEntity#rollQuality`, the
  `ArtifactQuality` tag). Practice 1 + difficulty.
- **Power:** written on the talisman (`TalismanRank`, `TalismanDrawer`; Escape's `TalismanReach` 100/150/200/300/500 by the
  drawer's rank); in a weaker hand at most `ABOVE_BURNER` 4 stages above it (`#effectiveRank`); none written (loot): the user's.
  Harm is the rank's blow (`CultivationStats#attackDamage`) times the pattern's.
- **Patterns** (difficulty, qi share, own cooldown): Fire (0, 8%, 1.5 s: burst 2.5, x1.5, alight 5 s), Five Thunder (2, 15%, 3 s:
  a visual bolt, x2.5 within 1.5), Frost (0, 8%, 1.5 s: burst 3, x1, Slowness II 5 s, frozen), Binding (1, 12%, 5 s: `BOUND` 3 s +
  1 a realm above, none on one a realm or more above), Golden Light (1, 15%, 30 s: absorption 0.3 of the rank's whole health for
  30 s, `GoldenLightEffect`), Divine Speed (0, 6%, 10 s: Speed II..V by rank, 60 s), Thousand-Li Escape (2, 20%, 30 s: onto the
  heightmap's safe ground the way one faces, stepping back 8 at a time; refused in a Space domain, the Earth's lock, a passage, a
  secret realm, the Inner Realm, space), Concealment (1, 12%, 60 s: `CONCEALED` 60 s, amplifier = rank; `MobConcealmentMixin`
  refuses `Mob#setTarget` on one concealed unless the mob is 8 stages above or was struck by them; any blow landed ends it,
  `Talismans#struck` from `SoulLivingEntityMixin`). Yang Fire and Ghost-Quelling drawable too (their extras: blaze powder + gold
  nugget; Yin Jade, two to a drawing). A Bound one can't jump (SoulLivingEntityMixin) and a bound player is weighed down.
- Found: sect dwellings (paper, Fire, Divine Speed, Frost), elders' chests (paper and the harder ones), the Verdant Herb Valley's
  quarters and the Cave Abode's library (`Talismans#found`); sold by outer disciples (paper), inner disciples and elders (their own
  drawing, `#drawnBy`). Advancements "Ink and Cinnabar", "Saint of Talismans". Codex "Talismans". Tests `TalismanGameTests`.

### Three more talismans (2026-11-13)

The user's "Build as designed" (2026-11-13), appended to `TalismanPattern` after the rest (a brush keeps its pattern by its place):
- **Homeward** (burnt; 1, 12%, 30 s): `Talismans#homeward` finds the burner's own nearest Formation Core in this world
  (`#nearestCore`: `FormationData`, kind CORE, owner theirs); none, or space sealed (as the Escape's `#sealed`): not spent. Else
  the burning starts (`HOMEWARD`, by UUID): stand within `HOMEWARD_STIR` 0.4 blocks of where they burnt it and unhurt for
  `HOMEWARD_TICKS` 100 (`Talismans#tick`, a countdown on the action bar), then `#goHome` loads the core's chunk, checks the core
  still stands (`FormationCoreBlockEntity`) and sets them on the ground beside it (`#beside`, rings 1-3). A step, a blow that
  landed (`Talismans#hurt` from `SoulLivingEntityMixin`'s hurt RETURN), death, another world, a logout: it burns out for nothing.
- **Qi-Sealing** (thrown; 1, 12%, 10 s): `Talismans#seal`, `QI_SEALED` for `SEAL_SECONDS` 5, a second less for each two stages
  the sealed stands above the talisman, none on one a realm or more above it. Sealed: `Spells#cast` refuses (message) and
  `Spells#castBy` too; a player is weighed down (`QiFlight#weighDown`), a cultivator brought down and kept down
  (`CultivatorNpc#setQiFlying` refuses).
- **Revealing** (burnt; 1, 10%, 30 s): `REVEALING` 30 s, amplifier = the talisman's rank. `Concealments#weigh` sees through any
  veil of rank < amplifier + `SEES_THROUGH` 8 (`Talismans#reveals`; the veils re-weighed each second already). Each second
  `Talismans#tick` sends the burner (S2C `revealed`) the ids of those within 32 hidden from it as far (a Concealment Talisman's
  `CONCEALED`, a cultivator behind its own barrier, `CultivatorNpc#isConcealed`, and anyone inside a raised veil the talisman alone
  lets them see into, `Concealments#revealedTo`); the client (`ClientRevealed`, kept 1.5 s)
  outlines them in fire-gold through walls (`ConsciousnessRenderer#isHighlighted`/`#outlineColor`, the domain's outline hooks).
- Items, sprites, effect icons `qi_sealed`/`revealing`; elders and grand elders may sell the three (`CultivatorTrades`). Codex
  "Talismans" lines. Tests `TalismanGameTests#qiSealingStopsSpellsAndFlight`, `#homewardCarriesYouToYourOwnCore`,
  `#revealingSeesThroughConcealment`.

## The Earth and Heaven Lists (2026-11-10)

`Rankings` (SavedData `_rankings`): one list a world (`Board`: EARTH lower realms + astral, HEAVEN Jade Firmament, VOID Great Void,
IMMORTAL Immortal Realm + small worlds, NETHERWORLD; passages, secret realms and the Inner Realm none), its `TOP` 100 shown.
- Who: cultivators as they load (ENTITY_LOAD), break through (`CultivatorNpc` advance) or die (`#slain`); the sects' rolls read in
  each day (`#tick`); players every 5 s (`#note(ServerPlayer)`: rank = the higher path or the body's; their list the highest world
  reached, FA+ at least HEAVEN, TI+ IMMORTAL; NETHERWORLD while dead). Unseen 30 days and no sect member: forgotten; each list kept
  to `KEPT` 300.
- Order: rank + glory, then the stage's progress. `#won(winner, loser)`: if the loser stood above, the winner's glory = loser's
  score - winner's rank + `EDGE` 0.01 (from player spars `SparSystem#end`, NPC bouts `NpcLife#finishBout`, kills). A top-ten place
  won: rumour `RANKING` (Rumours, round its world 3 days).
- Effects: `CultivatorNpc#regard` + `TOP_TEN_REGARD` 10 / `LISTED_REGARD` 5 on the NPC's own world's list; `TalkSystem#greet`
  "Number N of the X List!". Shown by `RankingSteleBlock` (2 tall, handwritten blockstate/models; set by `SectMissions#laySteleBeside`
  beside a sect's board once, `Sect#stele`; `CityMarkets#laySquareStele` in markets once peopled; craftable) and the Journal tab's
  second page (`RankingView`, `RankingScreen`, `ClientRankings`; packets `RANKINGS`, `RANKINGS_REQUEST`). Codex "The Lists".
  Tests `RankingsGameTests` (own batch, lists emptied first).

### The Sect List (2026-11-13)

The user's "Build as designed" (`SectList`): each world's `TOP` 10 sects (`Rankings.Board.of(sect.dimension)`, the extinct left
out), reckoned at most once a second (`#top`, cached). Score (`#standing`): the `STRONGEST` 10 ranks of its people summed, each
rank + 1 (cultivators by `Sect.Member#rank`; its players, disciples and a player sect's founder, by their own record online,
else their Lists entry: `#playerRank`), plus `#placeWorth` for each of its people on that world's cultivators' list (20 x
(101 - place) / 100: 20 for the first, 0.2 for the hundredth). Player sects stand on it as any.
- `CultivatorNpc#regard` + `TOP_REGARD` 5 for a player whose sect (`#sectOf`: a live disciple's, or a founder's) is among the ten
  of the cultivator's world.
- `#tick` each minute compares each list's top three with its last look (in memory; the first look after a start only notes);
  a sect risen into a place, taking it from another, is a `RANKING` rumour with the id `sectlist:<board>:<place>` (told round
  the world 3 days, its own words `talk.rumour.sect_ranking`).
- S2C `RANKINGS` carries, after the cultivators' lists, the player's own sect's world and place and each world's ten (name, score,
  people, strongest rank, path, a player's or not, theirs or not); `RankingView` has a second row of tabs, Cultivators | Sects,
  on the Ranking Stele and the Journal's Lists page alike. Codex "The Lists". Tests `SectListGameTests`.

## Sects founded by players (2026-11-10)

`PlayerSects`: a `Sect` with a `founder` (`Sect#isPlayers`), bound to its founder's own core (`FormationCoreBlockEntity#foundPlayersSect`,
`playersSect`: the owner keeps it, its trusted and concealment; its barrier draws on its veins as any player's; unbound again on disband).
- Founding (the core screen's Sect page, packets `PLAYER_SECT` / `PLAYER_SECT_ACT`): owner, alive (not a ghost, nor walking in a body of
  the dead; since 2026-11-13 in their clone or another's living body too: "Founding from a clone or another's body", below), of no sect,
  `TwoPaths#weighedRank` >= Nascent Soul Early, a sect world (Overworld, Jade Firmament, Great Void, Immortal Realm), not on another
  sect's land (`#landOf`: its territory, or its core within this barrier + margin), barrier raised, `MIN_MATS` 3 mats inside. Alignment
  the founder's; a demon founds a clan (its race); body only (mortal in qi, on the Body Path) a body sect. A claimed fallen sect's core
  (`FormationCoreBlockEntity#getFallenSect`) revives that sect's record (its posts, treasury, name unless renamed). Rumour `FOUNDING`.
- `#survey`: mats, Sect Plaques and a Heaven Altar inside the barrier (16 below to 24 above; sections skipped by `maybeHas`).
  `#lay`: DWELLING/MEDITATION = mats; GATE before each plaque (`SectPlaqueBlock`, wall-hung), GATE_GUARD 2 blocks either side;
  ALTAR; a new sect's CORE/TREASURY/COURTYARD/TRAINING rings round the core. `capacity` = min(mats, cap NS 9 / HB 12 / FA 16 /
  DI 20 / VS+ 24). Looked over every minute while loaded.
- `#tick` (5 s): invitations lapse (5 min), tribute (`dailyTribute`: 2^realm Low stones a member, kept 30 days), aspirants
  (`#arrive`: every 18-30 h while there is room; the world's floor rank, 1 in 6 up to half way to the founder) at a gate.
- Titles: the founder is SECT_MASTER (`SectMembership#titleOf`, `#discipleTitle`), members counted with them
  (`Sect#recalculateTitles`, `#titleAmong`). No replacements and no place lost for good (`SectManager#onMemberDeath`, `#release`,
  `#tick`); cultivators ascending from below of its path may join it as any sect (`#findOpening`); it never turns on its founder
  (`#alert`); the founder is never expelled, can't leave (disband), and casts out anyone (`SectMembership#mayBanish`). NPC elders
  refuse others ("join.founder_only"); players come by `#invite`, then Accept on their Sect tab (SECT_ACT 2) or `/sectaccept`.
- `#disband` (or `#coreLost`, the core broken: `SectManager#onCoreDestroyed`): members `SectManager#banish`ed, disciples dropped,
  `extinct`. Codex "A Sect of Your Own". Tests `PlayerSectGameTests` (own batch; nearby sects set aside while they run).

### A personal disciple (2026-11-13)

The user's "Build as designed" (`PersonalDisciples`). One at a time: `PlayerCultivation#personalDisciple` (saved, its own record's),
`CultivatorNpc#master` (with `discipleOrder`, `discipleSpot`, `taughtMethod`, the pill's gate and time, saved under `Npc.Disciple`).
- Taking (talk topic `TAKE_DISCIPLE`, appended; shown to the living who aren't one's own, greyed with `#refusal`): none taken,
  not mourning, not another's, weaker than one (`TwoPaths#wieldedRank`), no elder; of one's sect (`SectMembership#areFellows`, or
  the sect one founded), or a ROGUE (no settler, no keeper of a post) whose regard is at least `ADMIRE` (Regard.WARM 60).
  Taken: persistent, its activity ended, a bow.
- Instructions (topic `DISCIPLE`; replies `ACTIONS` 300 on, before the wishes' 200): Follow, Stay (its spot now), Guard (the
  master's spot now), each of the master's known heaven methods (`HeavenState#known`, sorted: `CultivatorNpc#heavenMethod` returns
  it), Sword Intent / Blood Battle (theirs, the disciple's realm at the art's: `WarArts#landed` gives a cultivator that knows them
  its second cut and its healing, as its own blows), Let go (`#unbind`, no wait).
- `FollowGoal` (priority 1 with Flee, under Beg; idle while it has a target, a talk or isn't its own): FOLLOW within `FOLLOW` 5,
  at once from past `CATCH_UP` 32 (same world only); its master away, it meditates where it is; STAY meditates at its spot (back
  within 1.5); GUARD keeps within `GUARD_REACH` 10. `DefendGoal` (target 0): the master's attacker or target within 32; guarding,
  any `Enemy` near the spot. `CultivatorNpc#isAlly`: its master and their owned beasts. No departure at Heavenly Being for a sect
  member, no rogue course (`decideRogueCourse`).
- Cultivation (`CultivatorNpc#secondTick`): within `NEAR` 32 of its master, meditating or not, x`FASTER` 1.5 the mat's rate.
- Gates (`CultivatorNpc#advanceUnchecked`): at a realm's last stage, full, it holds (`#holdsAtGate`) and asks its master (chat, if
  online) for `#pillFor` (PillItem#breakthroughPillFor, else a Cultivation Pill), a day (`PILL_WAIT`) at most; given it as a Gift
  (`TalkSystem#gift` -> `#givePill`) it breaks through at once (`advance(0)`).
- Deeds (`#witnessed`: `CultivatorNpc#die`'s alignment shift down for its killer, `Corpses` bleeding, `Physiques` devouring): a
  RIGHTEOUS disciple within 32 loses `WITNESSED` 20 regard; below `LEAVES_BELOW` 20 it leaves (`#unbind`).
- Death (`CultivatorNpc#die` -> `#died`): the master's record cleared, `discipleMournUntil` a week on (`MOURN_TICKS`); a sect member's
  fellows mourn it as any (NpcLife). Codex "A Disciple of Your Own". Tests `PersonalDiscipleGameTests`.

### Sending your disciples out (2026-11-13)

The user's "Build as designed" (`SectErrands`). A player's sect lays its mission board too (`SectMissions#layBoards`, gate or none; no
Ranking Stele on a player's grounds): its disciples see its missions and exchange as at any sect's, and its founder a third tab, Send Out
(`MissionBoardScreen`; `SectMissions#send` appends `SectErrands#writePage`; acts `SEND` 5.. one per task, the id the roll index
<< 20 | the hunt's realm << 16 | the row's mark `#check`, so a roll changed since the page came sends nobody by mistake).
- Tasks (`Task`, in order): HUNT a beast of a realm picked QR..CF (`HUNT_FROM` 400 to `HUNT_TO` 900 blocks out, any way; 2 days),
  GATHER (250..600 out; 1 day), REALM (a secret realm of the sect's world while its gate is open, `#openRealm`: to its seal; 3 days),
  LETTER (the nearest other living sect of the world, `#letterTarget`: to its core; 1 day). Refused (`#send`): not the founder, out,
  on the way back, resting, someone's personal disciple (`#personal`: loaded with a master, or an online player's), more out than
  `#mostOut` (a third of its members, one at least), no realm open / no other sect. The page warns when the task's rank (`#taskRank`:
  the quarry's realm Mid, QR Mid, the realm's `meantFor` Mid, 0) stands above theirs.
- Travel (`ErrandGoal`, priority 2: above seclusion, journeys and the sect's day, below flight, fights and talk): flies (or walks) to
  the task's place and lingers within `THERE` 12; once its time is up, home (settled within 12 of the core). Flying, it keeps 14 to 40
  over the land under it; over nothing at all (an island world's sky), and within `APPROACH` 96 of where it is bound, at least 4 over
  that place's height, so it comes in over a sect on a floating island (it came in under one in a check); it lands only on land, never
  over water or the void. `CultivatorNpc#isLeashed`
  is off while out (it fights back on the road). Out of sight (`#second`: nobody within `NpcTravel#reach` + SLACK; the tick: loaded in
  land that doesn't tick) it is taken out of the world (`#takeOut`: its body's NBT kept on the `Errand`, `travelling` set so its sect
  isn't left), and goes on unseen at `NpcTravel#SPEED` (`Errand#at`, the leg from where it was taken out); a player near where it has
  got to, the land ticking, it is back there (`#bringBack`: cruising if it flies, on the ground if not). Its land unloading under it
  at once (its player teleported or logged out, so it never stood in land that doesn't tick), it goes on unseen from there too
  (`#unloaded` from `CultivatorNpc#onUnload`; `goneOnTheRoad` keeps it from being saved with the land, `CultivatorNpc#shouldBeSaved`).
  One gone in at a secret realm's seal is taken out even if seen, and stays inside till its time is up. Back home unseen, it is set
  down on its own mat (`Sect#dwelling`), the land woken a moment (`NpcLedger#wake`) if nobody is there. A copy loaded while its body
  is out is discarded.
- Coming back (`#tick` every 5 s; `#comeBack`): `#outcome` by the stages between them and the task: LOST (a letter 0.5 in a hundred,
  herbs 0.2..20, else 0.5..50 in a hundred, 2 a stage under), WOUNDED (3..50, 3 a stage), else DONE, 1 in 20 a BREAKTHROUGH (a stage up
  on the roll and the body). Spoils (`#spoils`: a hunt the quarry's demon core, leather, beef; herbs aged by their realm; a realm's
  stones and a Spring of the Ancients 1 in 4; a letter 5 Low stones) at the core (`Sect#spoils`, `SPOILS_KEPT` 54 stacks), half if
  wounded (and `REST_DAYS` 3 resting, `Sect#resting`); a letter `LETTER_STANDING` 10 with the sect it went to. The founder is told.
  LOST (`#gone`): off the roll, mourned at the core (`NpcLife#mournAway`), rumour `LOST` (local, a few days); its body gone; one in
  the world goes on and is gone once out of sight; one stood where its land unloaded is gone the moment it loads (its land woken,
  `LOOKS` 10 times at most; `CultivatorNpc#onLoad` and `#secondTick` don't dismiss it as one let go).
- Off the roll while out (killed on the road, cast out): the errand dropped. The sect disbanded: all of them.
- `PlayerSects#collect` takes the spoils with the tribute; the core's Sect page counts them. Codex "Sending Your Disciples Out".
  Tests `SectErrandsGameTests`.

## The lag and save-size sweep (2026-11-10)

A dedicated test server run with no wait between ticks (12 minutes a run, 4 to 12 game days), a player taken round 14 stops in five
worlds, tick times, chunks and entities logged every 15 s, the world's files measured at the start and end, Java Flight Recorder over
the whole (scratchpad harness: SelfTest-sweep, SweepJfr/SweepCallers/SweepUnder/SweepCpuWindow). The mod's own code was about 11% of
the server thread, the rest vanilla chunk loading and saving (the run's constant teleports). Fixed, by what the recording showed:
- `SecretRealms#setGate` and `ImmortalGate#light` loaded their chunk from disk on the server thread to set a gate's blocks: now only
  while it is loaded, caught up every 5 s (`SecretRealms#keepGates`, the Gate's tick).
- `RealmWorks#work`: a realm's readying reached into land not made yet, and the server made it there and then. Its land is now brought
  in first, in the generator's own time: one realm's at a time, nearest its middle first, eight chunks on their way at once, each held
  (a level-33 ticket, `READYING`: loaded whole, not ticking) until its realm is readied, as far as its land reaches (`SecretRealm#REACH`);
  its steps wait for it (five minutes by the clock at most, then as before). Asked for all at once (a fresh world's nine realms, 4,700
  chunks) it queued every other load behind it, ticks of up to 35 s; held out to the bound and past it, the realms' files grew by half.
- `SectSites` / `HermitSites`: their decided regions were boxed `Set<Long>`s whose keys hash to x ^ z, so neighbouring regions collided
  into tree bins compared by reflection (gigabytes of garbage): fastutil `LongOpenHashSet`s; `SectSites#siteOf` caches each region's
  site chunk (worldgen made a random source for every roll).
- `Formations#isWall` built a shape box for every block the barrier crossed: `isCollisionShapeFullBlock` first; `readyAround` looks up a
  neighbour's chunk only across a chunk edge.
- The Xuanyuan Sword's peak (some 2,000 columns of the generator) is sought off the server thread (`Legends#peakSought`).
- `Stage`, `Realm` and `SecretRealm` keep their `values()` (each call copied the array: hundreds of megabytes a run).

The machine was shared with a game (the rest of it at 54 to 89% of the CPU, the test server below normal priority), so ticks a second
and the longest tick say more about that than about the mod; the server thread's own CPU time a tick (the system's count, from the
recording) does not: 2.25 ms before; 2.11 after the first fixes (all but the readying and the sites' cache: 11% more ticks in the same
12 minutes, the machine as busy); 1.89 and 1.94 with those too (two runs). Under the readying itself, on the
server thread: 18 samples and 300 MB allocated a game day before, 5 and 17 MB after. Its price: a realm's land is made whole before
anyone goes in, 16,560 chunks (65 MB) in the secret realms of a world whose realms nobody has entered, against 13,389 (53 MB), once.

Saved data stayed small (rumours 64 KB, sects 33 KB, the lists 20 KB after 10 days); the world's growth is new land. Noted, and put right
the next day (The Netherworld's springs, below): new Netherworld land washed its spider lilies and crimson roots into items on its first
load.

The talk box (`DialogueScreen`) scrolls what is said (wheel or arrow keys, gold arrows when there is more), and keeps it below the HUD's
top-left stack (`HudCorner#foot`): a Heavenly Venerable's answer on the four primordial beasts was cut off at 427x240, Hundun never named.
Its five lines that carried their own quotation marks inside the box's (`TalkSystem#speech`) are unquoted.

## The bug sweep of the new features (2026-11-10)

The user's ask, after the five above: "do a bug sweep of the new features". Riding, talismans, the lists, players' sects and the sweep's
own changes read through again. It put right:

- **A sect fallen with players on its rolls holds none of them.** An NPC sect falls when its last cultivator dies, and its player
  disciples stayed on its rolls with nobody left to ask leave of: they could neither join another sect nor found their own. Now a fallen
  sect never counts as one's sect for joining or founding (`SectMembership#liveSectOf`), and joining takes one off every other sect's
  rolls (`SectMembership#join`).
- **A revived sect starts afresh.** Founding a sect on a fallen sect's core (PlayerSects) took in the players left on its rolls unasked,
  and kept its grudges: a founder who had brought it down (the likeliest way a core comes to be claimed) was, to its new people, the slayer
  of its old ones. Its old disciples, its standing with everyone and those it barred are cleared, and the founder is taken off any fallen
  sect's rolls they were left on.
- **An invitation stands one at a time.** Sent again while it stood, a sect's invitation rang in its target's chat each time; now the
  founder is told it stands already.
- **A Thousand-Li Escape lands no further past a barrier than its burner could walk** (`Formations#walls`): it landed inside a sect's
  barrier and was only set out again at the barrier's next sweep, its grounds to roam meanwhile. It never lands on a barrier's dome
  (its ground looked for under it: `Formations#surface`), and it looks at a dozen spots at most along its way (each one's land loaded to
  look, made if it never was: in steps of 8 over a wide sea, dozens of them a flash).

Read through and found sound: riding (soul projection and meditation get one off a mount first; possession lets go of its host if
its soul is flashed away; a flier is grounded wherever its rider couldn't fly), the talismans' strength and shells, the lists (a win, a
death, the rolls read in, the stele dropping once), the sweep's site cache and peak search (each only on its own thread), and every new
line of text against its arguments. Tests: `PlayerSectGameTests#aFallenSectHoldsNobodyAndARevivalStartsAfresh`.

## The Netherworld's springs (2026-11-11)

The user's ask: "do the netherworld lily fix now", the loose end the lag sweep noted. Fresh land looked over in game tests far out (245
chunks of the Fields of the Other Shore, where the spider lilies grow thickest) washed 316 plants into items as it first came into
reach: spider lilies, crimson roots, Other-Shore Flowers and their seeds, every one by running water in its scheduled ticks, carried 15
to 18 blocks down the slopes by springs that opened onto the land. The lakes and the Yellow Springs' pools are held in and washed
nothing (none in 245 chunks of the Springs).

A spring (`NetherworldSpringFeature`, the `netherworld/spring_water` configured feature) now forms only where its one way out hangs over
the abyss, nothing beneath it down to the bottom of the world: vanilla's spring otherwise, a waterfall into the dark, as the
Netherworld's springs were meant to be; those that would have run over the land are no longer made. Looked over again, 245 fresh chunks
of the Fields and 245 of the Springs washed none. Land made before keeps the springs it has. Tests: `NetherworldSpringsGameTests` (the
rule at a chasm's edge; fresh Fields land, no plant washed away and no spring running over the land).

2026-11-13, the user's "Fix that rare leak" (the fresh-land test failed about one run in three, one "spring over the land" each time,
mud a block or two under its way out, never a plant washed): the leak was the test's. It took any still water source set in rock above
and below with one open side for a spring; at the edge of a lake (its mud lining under it) or of a Yellow Springs pool (its water line at
Y 79) under an overhang, that open side is more standing water. A spring's way out is open, or carries its falling water, so a "way out"
holding a still source is no longer counted. Checked in the test copy with the springs as they are and the test so corrected, 400 fresh
chunks of the Fields a run: five runs, 2,000 chunks, no spring over the land and no plant washed (the old count would have failed two of
them, on lake edges). The springs themselves are unchanged.

## The gate pavilions' windows, a line said twice, and Qi Circulation's manual undone (2026-11-13)

- **Windows mirrored about the door** (the user's screenshot of the Jade Capital's gate pavilion: "the fences not being in the correct
  spot, its not symmetrical"). The pavilion on a city gate and a shop's upper storey laid their windows (the palette's fence posts) every
  four blocks (three, a shop's) from one end of the wall, not by its pillars: on the capital's 31-wide gate one stood in a door pillar,
  one in the doorway's top corner and one beside the far pillar, nothing mirroring them. Now `SectPiece#bayWindows` sets them in the
  middle of each bay between the pillars `walls` raises (`pillarSpots`, mirrored), two side by side where a bay's plaster is an even
  number of blocks, and none in the doorway's bay. Gates and shops already generated keep theirs. Tests: `WallWindowsGameTests`.
- **The Methods tab said each path's method's reach twice**: a top line ("Your method, Qi Circulation: its volumes reach ...", and the
  ghost page's for Netherworld Breathing) and the methods' list just under it ("Your volumes reach ... (it has ... to ...)"). The heaven
  page's top line is gone (the list is always under it there); the ghost page's shows only while no ghost path is begun (the list
  hidden). The "gathers nothing in this realm" warnings stay.
- **Qi Circulation's own manual, undone** (the user: "revert the qi circulation being a method of its own change"). For a day (the
  builds of 2026-11-12/13) Qi Circulation was a Method Manual of its own and the scriptures taught only their arts. That is gone again:
  the scriptures (Jade Slips, Dao Steles, a teacher's) carry Qi Circulation's volumes up to their realm, as the heaven methods below
  tell. A Qi Circulation manual left from those builds reads as a blank Method Manual that does nothing; a save made with them loads
  as before, Circulation's reach coming from the scriptures known (the manual's stored reach is ignored).

## The gap's storms that matter, and pressure one out-heals (2026-11-13)

The user, on how hard the first ascension is: free flight had made the Spatial Gap's storms easy to fly round, and "people who can out
heal the spatial pressure currently still have the damage tick happen which is annoying". Of my proposal they took the storms; the
pressure, its layers and the realm's mending stay as they were.

- **Pressure one out-heals isn't felt.** Each second's pressure (`SpatialTrialHandler#press`) is skipped entirely, no hurt and no flinch,
  for one whose body mends at least as fast as it presses as fed as it is now (`CultivationStats#mendingNow`: vanilla's natural
  regeneration, quick with food full and some saturation, all of it with Qi Sustenance, slow with food 18 or more, times the realm's
  `mendFactor`, plus Regeneration's). The gap's (a Heavenly Being Grand Perfection mends 4.6 a second against the stormy layers' 8.2,
  so it still feels them; from Four Axis Grand Perfection, fed, nothing), a Void Breach's and the Immortal Gate's climb alike. Hungry,
  the mending slows and the pressure comes back.
- **A bolt strikes a flat 12** (`SpatialStorms#BOLT_DAMAGE`), whatever the realm, armour and its enchantments no help (new damage type
  `spatial_storm`: bypasses armour and enchantments, no impact; Resistance and wards still turn some; "struck down by a spatial storm").
  Worn Rings of Transcendence still halve it; the dead take their share of it as the Netherworld's tribulation's yin. Before, it hit as
  one strike of one's own last tribulation, some ten at Heavenly Being once armour had turned it. A storm in reach of someone still
  strikes every 15-30 ticks, most bolts at them.
- **Its winds drag and carry.** Under a storm in force or inside it (`SpatialStorms#inReach`, `#inForce`: the lightning's reach, 100
  below the cloud's base, up through the cloud), any flight goes at half speed (`SpatialStorms#DRAG`, `QiFlight#dragged`: Qi Flight, a
  sword, Cloud-Treading, the dead's and a Ghost King's form alike; a halved speed is still known as one of ours, `QiFlight#isOurs`), and
  the winds carry one along with the storm's drift (client `GapSinkMixin`, from `ClientSpatialStorms#windAt`: 0.09 of the drift a tick,
  so one comes to drift with it at its pace, 3-6 blocks a second). The server's move check allows for the drift (`QiFlight#moveAllowanceSq`).
- **The upper layers' storms close in.** A storm whose base is in the upper layers turns toward the nearest climber nearing its layer
  (`SpatialStorms#closeIn`, `#steer`: within 700 to the side, from 60 below its lightning's reach up through its cloud; at most 0.03
  radians a tick, its speed kept) while no one is under it; once someone is, it holds its course, so one caught can fly out of it.
  The storms' drift is sent to clients every second, as before.

Codex: The Spatial Gap. Tests: `GapStormsGameTests`.

## Walking in the dead, and founding from a clone or another's body (2026-11-13)

The user: "You can't found a sect when you're a clone currently (or possessing someone). Also, can you posses dead bodies? If so you
should be able to, and they become a walking skeleton as they rot and you roam with them. Ask me lots of questions about this feature."
Built by their answers to 21 questions.

**Founding** (`PlayerSects#refusal`, `#found`): in one's clone (`Clones`), weighed by one's own whole strength (`founderRank` of one's own
record); with one's soul in another's living body (Possession), the sect one's own (founder, name, places by one's own strength), its
alignment and race the body's (and a body sect if it is a body cultivator's). The dead found none: a ghost, or one walking in a body of
the dead ("The dead found no sects.", which replaced "Only the living, in their own bodies, found sects.").

**Ghostly Possession, the dead's own** (`GhostPossession`, `Ability#GHOST_POSSESSION`; the user: "if a ghost possesses a corpse, their
shouldnt be a tether", "ghosts should have their own unique ability to posses that doesnt rely on a nascent soul. no tether"; their picks:
the living and the dead, every ghost; "a nascent soul possessing a corpse should still have a tether"):
- Every ghost has it, from the lowest realm, a mortal's ghost too (`Ability#isUnlocked`); no Nascent Soul, no soul sent out.
- Used looking at a body within 5 blocks: a body of the dead lying there (as above), or a living player or cultivator, at least a realm
  below the ghost's highest path, weighed as any possession is (`SoulProjection#refusal`: PvP for players, nobody in a body themselves).
- It costs 10% of the ghostly qi pool to go in, and a flat 3 ghostly qi a second to stay (`GhostPossession#UPKEEP`: a soul's at its body,
  x1.5), the same however far it goes: nothing tethers it, nothing pulls it out.
- In the body it is the body (Possession, the tenancy marked a ghost's): no ghost to the world (seen by all: `GhostSystem#broadcast`,
  the tracker asked again), the ability on the body's wheel as its way out (`Possession#leaveBy`; its client told by GHOST_TENANT, so the
  wheel shows it open: `Possession#clientGhostBorrowed`), Soul Projection not.
- Out by the ability again, its ghostly qi dry, logging out, or the body's death: a living body dies as its owner's own death
  (`GhostPossession#bodyDying`, `Possession#kill`), a body of the dead falls down where it stands; the ghost a ghost again there.
- The icon: a pale ghost sinking into a body's head, no cord behind it (tools/beast-art `Icons#ghostPossession`,
  `java BeastArt <assets> ghostpossession`).

**Walking in the dead** (`CorpseWalk`, Possession's third kind of body, `Possession#enterCorpse`):
- **Who**: a projected soul (Nascent Soul and up, the living's or the dead's), right-clicking a body (`SoulProjection#tryPossessCorpse`,
  10% of its pool, its upkeep and its tether as in a person's body: past the tether's end it is pulled out, the user's word); or one of
  the dead as it is, by its own Ghostly Possession (below: no soul sent out, so no tether; right-clicking a body does it too). Any
  player's or cultivator's body, fresh, rotting or bones, the secret realms' ancient bones too; at least a realm below the
  walker's highest path, by the dead's realm (`CorpseWalk#refusal`); one's own whatever its realm (one's ghost walks in it, dead still).
- **What it is**: what the dead was. A body keeps the dead's record as they died (`CorpseBlockEntity#record`, `CorpseWalk#snapshot`: a
  player's own record, a cultivator's as possession would have it; the ancient dead and bodies laid before today a bare record of their
  rank), and the walker plays it (`CorpseWalk#recordOf`, never a ghost's): the whole strength of the dead's realm whatever its rot, their
  spells and techniques on the qi they died with, which the yin about it refills (`CorpseWalk#feed`: the realm's pace x the ghostly qi's
  density / a Soul Sand Valley's, at most x2; its own yin left out). It flies by no means (QiFlight), eats nothing ("The dead eat
  nothing."; its belly kept full, so no starving), mends of itself only by yin (half a living body's pace where it is a Soul Sand Valley's
  or thicker; FoodDataMixin mends nothing), and is undead (`CorpseUndeadMixin`: Smite, healing potions harm it, harming ones heal it, no
  Regeneration or poison). Sunlight is nothing to it. What it holds is the walker's (its armour on it: `CorpseWalk#bodyOf`).
- **Its rot** goes on in the walker's keeping, x(1 + realm/2) slower by the walker's highest path (`CorpseWalk#rotSlowed`: Nascent Soul
  2.5, Heavenly Being 3, True Immortal 6), told as it turns; fresh it is drawn paler, rotting grey-green with flies about it (a demon's
  beast's head and tail rotting with it: BeastLayer), bones a skeleton in its shape wearing its armour (client `ClientBodies` corpse look,
  BODY_LOOK kind 3; `CorpseBonesRenderer`; the hand in first person too). Bones last until destroyed or left.
- **A demon's bones** (the user: "demon race skeletons should probably look different to other races' skeletons"), walking or lying
  (`CorpseBonesRenderer`, `CorpseRenderer#drawBones`): its race's bare skull in place of a man's, its own head's shape (snout, jaw, fangs, a
  dragon's antlers) as ivory bone with dark sockets, nostrils and mouth, the soft parts gone (ears, eyelids, tongue, whiskers, beard, mane:
  hidden, `BeastHeadModels#SOFT`); and its tail as vertebrae along the living tail's own pieces, so it sways as it did (a fox's, each of its
  tails; a dragon's with a spine off each). Art: `textures/entity/bloodline/<race>_bones_beast.png` (the head on its living layout, the
  vertebrae packed after it) and `geo/beast/<race>_tail_bones.geo.json`, written by tools/beast-art (`java BeastArt <assets> bones
  <check folder>`: `Beasts#writeBones`, the `BONES` colouring through each race's own head builder; the head's layout written to the check
  folder came out identical to the living head's).
- **A demon's tail on a body lying** (flesh or bones; fixed while checking these in game): laid out straight from the small of the back
  toward its feet, a fox's fanned out as many as it had (`BeastHeadModels.Model#lie`). Before, its standing curl went over with the body
  and stood it up into the sky, and every one of a fox's nine tails showed, one over another.
- **Leaving it** (Soul Projection, qi dry, the tether, logging out, a crash on the next join, its health spent): it lies down again where
  the walker stands, as rotten as it came to be, holding what it carries (`CorpseWalk#layBack`; `Possession#leave`).
- **The world**: righteous cultivators who see it within 24 fall on it (their hatred the body's own: `CorpseBlockEntity#id`), mortals
  within 16 run, the devilish and the rest let it be; its own sect (a player's sect is kept with their body now too), seeing its dead walk
  within 32, turns on the walker for good (`Sect#standing`). It gives off its yin as it walks (`Corpses#yinAt`). Taking a body draws the
  walker 5 toward the devilish path, as bleeding one does.
- **Meditating in it** refines Corpse Yin Refining for the walker's own ghost path (`CorpseWalk#meditate`: the body's drain share,
  `CorpseYin#share` by its rot, every 120 s), owed and paid into the walker's own record as it leaves (kept with the possession, so a
  crash pays it too). Nothing for one whose ghost path doesn't practise it.

Codex: Possession, The Bodies of the Dead. Tests: `CorpseWalkGameTests`, `PlayerSectGameTests#aCloneOrASoulInAnothersBodyFoundsToo`.

## Bloodlines: the demon races

**Built so far: three of four parts** (the user's ask, 2026-10-23): the races and their looks, the Demon Path and the races'
gifts, and the demon clans in their dens (below). The true beast forms come next, and a bloodline awakened in a human after them.

The first time a player joins, **Choose Your Bloodline** comes up: **Human**, or one of the demon races, **Tiger**, **Lizard**,
**Fox** or **Dragon**, each in three colourings (Golden, White, Black Tiger; Jade, Black, Crimson Lizard; Red, Snow, Silver
Fox; Azure, Golden, Crimson Dragon). One's own figure on the left wears what is picked, turning to follow the mouse. Begin
(or Enter) chooses it, **once and for good**. The screen can't be put aside: until something is chosen it comes up again each
time one joins. A character from a world before bloodlines gets it once too, keeping its realm and all.

- **A demon wears its race's whole look** (the user's rule: "Your own skin MUST change to match that of your race, if you're
  human, it stays as it is"):
  - its race's own skin in place of the player's, broad-armed: fur or scales all over, a lighter belly, clawed hands and
    feet, loose trousers and a sash, in first person too;
  - its beast's head (see Beasts' heads) and its tail.
  - **Tiger:** striped, with round ears, fangs and white cheek ruffs, and a long ringed tail with a dark tip.
  - **Lizard:** scaled, with slit eyes and a forked tongue, and a long tail down to the ground and along it behind. (First
    named a snake; the user renamed it for how it looks, 2026-10-23. An old "snake" bloodline reads as a lizard.)
  - **Fox:** tall dark-tipped ears, a white muzzle and chest, dark socks. **It has one bushy white-tipped tail per realm**:
    one at Qi Refining, nine at Sacred Vessel (the higher of its paths).
  - **Dragon:** antlers, whiskers, a mane and a beard, with a long scaled tail ridged along its back and tufted at its end.
- **Where the look shows:** everyone sees it, including on one's body sitting while the soul is out, a clone, a meditator's
  body, a heart demon, a soul vessel's likeness, and one's soul or ghost (drawn in its light).
  A player in another's body wears the body's blood; in an NPC's, the NPC's look. **Whatever coats a body coats the whole form**
  (the user's rule, 2026-10-23, for every race to come): the wards' skins, Flame Armour, Meteor Flight's heat, a possessed body's
  violet veil, a heart demon's shadow, the light of souls and the dead all take in the beast's head and tail.
- **Where it's kept:** with the world (`Bloodlines`), not in a life's record, so it stays one's own through every life.
- **Changing it:** `/cultivation bloodline` tells which; `set <human|tiger|lizard|fox|dragon> [colouring 1-3]` makes it one;
  `choose` undoes the choice and brings the picker back. A bloodline awakened in a human comes later.

Not the **devilish** path of the alignments (formerly "demonic"; renamed at the user's word, 2026-10-23), which a demon may walk
as well as a man. Code: `Bloodline.java`, `Bloodlines.java` (packets `bloodline_ask` S2C, `bloodline_choose` C2S, `bloodlines`
S2C), client `BloodlineScreen`, `ClientBloodlines`, `BeastLayer`, `BeastHeadModels`, `mixin/AbstractClientPlayerMixin`
(the race's skin) and `LivingEntityRendererMixin` (the man's head taken off); tests in `BloodlinesGameTests`.

### The Demon Path

A third path beside the heaven path and the ghost path, with **the same realm and stage names** (the user's pick) and its own
cultivation bar. The user's rule: "you should be able to cultivate both the heaven and demon path as a demon or human, but as
demons you have a demon core already however as humans you need to form one after receiving a bloodline of a beast. human jade
slips teach demons if they are studying heaven path."

- **A demon is born with its demon core:** its Demon Path begun at Qi Refining Early, told in chat and the journal. The core
  opens its meridians, so a demon is never a mortal: its heaven path starts at Qi Refining Early too. No demon keeps Shattered
  Meridians: one that rolled them as it joined (before its blood was chosen) is given another physique as its core opens them
  (the bug sweep of 2026-10-23: such a demon stayed a mortal with a core it could never cultivate; existing ones are mended as
  they next join). A life spent whole is born again with its core at once, and a body freed of a possessing soul gets the core
  it was born to meanwhile. A human has no Demon Path until it drinks a demon race's blood (below).
- **Demon blood** (the user's ask, 2026-10-24: "blood lines should be a physical item like slips... treated as methods basically,
  they just unlock your potential"): **Tiger, Lizard, Fox and Dragon Blood**, each of a realm ("Core Formation Fox Blood"), drunk
  like a potion; the phial finer the higher its realm, its blood its race's hue. It drops from the race's demons (a clan's cultivator
  one time in three, with its core; a demon player slain by another, with its core: blood of the realm its blood is awake to) and
  from the wild beasts of its kin, as often as their cores (the bloodfang tiger's tiger blood, the ember fox's fox blood, the jade
  viper's, jade-scaled python's and iron-jaw crocodile's lizard blood, the flood dragon's dragon blood); the creative tab has all 44.
  - **A demon** drinks its own race's alone. Its blood is awake to Qi Refining from birth; at a realm's Grand Perfection its Demon
    Path breaks through into the next realm only once it has drunk its race's blood of that realm or higher (unlike the heaven
    and ghost paths, which break through without their method's volume and only gather nothing in the new realm: Methods, below),
    the Cultivation tab saying so. Blood it already holds is refused, not wasted. A demon from before blood has its blood awake as
    far as its Demon Path came.
  - **A human** drinks it and a demon core forms: a **half-blood**, its Demon Path begun at Qi Refining Early and its blood's
    element spells coming as it climbs. It still looks human (no tells: the user's word), lives a human's span and is a human to
    every sect and clan, but has its race's gifts at **half strength** (below). Each drink makes its blood purer: 4% for blood below
    the higher of its heaven and ghost paths' realms, 8% at it, 30% a realm above, 15% for blood it already holds. At 100%, or
    drinking blood two realms or more above those paths, it **turns**: wholly that race's (body, look, gifts, a demon's span), its
    Demon Path kept. A drink that would turn it is refused with a warning unless drunk sneaking; there is no way back, and once of a
    race no other race's blood takes. Never a mortal's (meridians sealed), the dead's, nor in another's body.
  - `/cultivation bloodline` tells a half-blood's race, purity and the realm its blood is awake to; the Cultivation tab shows its
    purity under the Demon Path's column.
- **One qi a meditation:** the Path button on the Cultivation tab steps through the paths one has (Heaven, Demon, Ghost) and
  meditation fills the one drawn in. The tab shows a column per path (the drawn one marked), side by side.
- **Its pace:** its realm's and stage's own rate, as the heaven path's, by the race's pace (a dragon's 0.8, the slowest). The
  years it costs (dense qi weighed against its own realm's place), its bottlenecks and seclusion as the heaven path's; each
  stage's gate is **its own tribulation** (the Breakthrough button with the Demon Path drawn in), its strikes 1.25 times as
  hard, Name Your Obsession before its Heavenly Being as on the other paths, and a Heavenly Thunder Body's drunk lightning
  banked into its new stage. Failing it costs a stage of the Demon Path (none for one whose physique holds its stage). A
  surge's reward (wisps, a sequence, a heart demon) counts at the drawn path's rate, the ghost path's too; the heart demon
  comes from Nascent Soul on any path, once in five minutes however often one logs in again.
- **Its method** is **Bloodline Purification** (the methods overhaul, 2026-10-31): the blood is its volume, so every realm the
  Demon Path has reached gathers, except Four Axis, where the axes are every path's method (`DemonPath#canGain`, Methods below).
- **What it teaches:** no scriptures (its blood opens its realms: above). Its blood teaches the spells of its element as the Demon Path reaches each one's realm (onto
  the spell wheel): **Tiger Metal, Lizard Earth, Fox Fire, Dragon Wood**. The heaven path's Art Manuals and Method Manuals teach a
  demon as they teach a man, for the heaven path. **With the heaven path beside it**, it opens the **spells of both paths**, one a
  realm from Foundation Building, heaven's gold light and a demon's crimson qi as one (since 2026-10-24; see The two paths).
- **Its body:** where the Demon Path stands above the heaven path the body takes its strength from it, 1.2 times; the paths'
  harmony from the two highest. Its qi pool is shared: the larger of the heaven path's and 0.85 of the Demon Path's realm's. A
  demon lives as long as a man (half again as long till the retune of 2026-10-27, when the user had it removed so the talent race
  holds for every race). The realm's abilities (Qi Flight and the rest) come from whichever path reaches the realm.
- **The races' gifts**, whatever path they walk (`RaceGifts`; a half-blood's at half strength: blows ×1.075, venom, roar and
  Illusion half as long and the roar milder, Shed Skin to 37.5%, Charm 5, a dragon's health ×1.1 and its might 4 blocks; sight in
  the dark and breath under water whole, but no swift swimming nor a dragon's early flight):
  - **Tiger:** its own blows of the hand 1.15 times as hard (not its spells, a flight's smash or a core's blast); it sees in the
    dark. From Core Formation, **Tiger's Roar** (ability wheel): all within 10 blocks two stages or more below it weakened and
    slowed for 5 s (10% of its qi, every 30 s).
  - **Lizard:** venomous blows (poison 5 s, stronger from Core Formation and again from Heavenly Being); it swims fast and
    breathes underwater; **Shed Skin**: brought below a quarter of its health, it heals to half (once in ten minutes).
  - **Fox:** Charm (NPCs think 10 the better of it); its tails (by its own realm, in another's body too). From Core Formation,
    **Illusion** (ability wheel): unseen for 6 s, broken by a blow of its own, any harm it does (an arrow, a spell) or a spell it
    casts (10% of its qi, every 45 s); a logout ends it.
  - **Dragon:** Qi Flight from Foundation Building (at Core Formation's cost); 1.2 times the health; **Dragon's Might**: those
    within 8 blocks two realms or more below it are slowed while near; the slowest Demon Path.
  - The roar and the might weigh a demon beast by its own rank, and spare what a spell spares (allies, pets, sect fellows,
    players one may not harm, bodies left sitting) and souls and the dead; the acts aren't a soul's out of its body nor a ruled
    ghost's. Their cooldowns outlast a logout (the bug sweep of 2026-10-23).

Op: `/cultivation set demon <realm> <stage>` sets it there (its blood's spells for the stages risen through onto the wheel), and
`/cultivation addcultivation demon <amount>` adds to its bar (stepping on to the next bottleneck); a human has none, so both refuse
until it has a beast's blood (`/cultivation bloodline set <race>`).

Not yet: the Demon Path's tribulation wears the heaven path's look. Code: `DemonState` (saved in the record as "Demon"),
`DemonPath`, `RaceGifts`, the Path switch in `TwoPaths`, `MeditationManager#demonPath`, `TribulationManager#startDemon`; tests in
`DemonPathGameTests`.

### Demon clans

A **demon clan** is a sect of one demon race (the user's design, 2026-10-23), named for it ("Iron Fang Tiger Clan", "Jade Scale
Lizard Clan", "Nine Tails Fox Clan", "Azure Cloud Dragon Clan"), living as a sect lives (titles by strength, the barrier and core,
the treasury and its seal, off-screen lives, replacements, ascension), its master the **Clan Head**, its element its race's (its
elders teach that element's heaven methods). Its people are demons of its race in the race's whole form (skin, head and tail, any
of the three colourings, a fox's tails by its realm), cultivating the Demon Path: never mortals, no Ritual to the Heavens on the
way.

- **Where:** in the Overworld some three in five as many as sects (since 2026-10-24: they came to a fifth, "super rare", 40 chunks
  apart and kept 9 chunks off every place a sect might stand; now 28 apart and 7 off), kept clear of villages and of wherever a sect may stand, each race in
  its own lands (tags `clan/<race>`): **Tiger** the forests, dark forests, taigas and jungles; **Lizard** the swamps, mangroves,
  deserts, badlands and savannas; **Fox** the birch woods, cherry groves and snowy plains and taigas; **Dragon** the highlands
  (meadows, windswept hills and forests, groves). In the Upper Realm 45 in a hundred of the sects' cells are clans' instead (a quarter before 2026-10-24), of any
  race, a dragon's two times in five. They come into being unseen near players, the spawn and the rift, as sects do.
  **With Terralith** (the user's ask, 2026-10-23), 60 of its 85 surface biomes are a race's too, by the same rule: Tiger its
  jungles and conifer forests (the Siberian taiga and grove, the shield, lush valley); Lizard its deserts, oases, mesas,
  savannas, shrublands and the orchid swamp; Fox its birch, sakura, lavender and moonlight woods and its snowy woods and
  shrublands; Dragon its highlands, misty and cloud mountains, windswept spires and plateaus. Its cliffs, peaks, volcanoes,
  sky islands, isles, beach, river and wastes are no race's. They are optional entries: without Terralith nothing changes.
- **Their dens** (the user's pick: wilder dens, a layout of each race's own), hollow mounds and caves on level ground, along
  trails, among the land's trees and undergrowth, with the core on its plaza in the middle:
  - **Tiger:** boulder mounds of mossy stone; the Clan Head's cave hall at the back (fires, bones, furs); the elders' smaller
    mounds; a long rock overhang where the disciples sleep; a hoard cave; a ring of standing stones to spar in, with clawed posts;
    two standing stones for a gate; boulders about the grounds.
  - **Lizard:** domes of mud brick and packed mud under arching mangrove roots; a basking pool in the head's dome; a low burrow
    and a hoard; a root arch for a gate; pools with reeds and lily pads about the grounds.
  - **Fox:** grassy hillocks with round birch-framed doors; the head's little white shrine with vermilion pillars on the
    greatest of them, steps up to it through a cutting; a tunnel of red torii up the way from the gate; stone lanterns.
  - **Dragon:** one great hollow crag of dark rock banded with jade, snow on its top, at the back of the grounds: inside, the
    disciples' mats across the floor, the head's floor raised at the back, the hoard (gold, raw gold, amethyst, chests, pedestals)
    in an alcove, the elders' ledges up the walls; rock spires and a pool before it.
- **Men** (the user's pick: wary): a clan thinks 20 the less of a man, 10 the more of another demon, 20 the more of its own race
  (`Regard#bloodShift`; demon rogues too). A man on a clan's grounds is set upon (not while he spars with one of them, or just
  after); off them he is let be unless he provokes it. A clan takes no man ("You smell of men..."), so its barrier never opens
  to one as its guest.
- **Joining** (the user's pick: any demon): as a sect, by asking an elder; one of the clan's own race needs no trial. No soul
  joins in another's body ("There is another soul behind those eyes..."), a sect of men neither. The Sect tab and `/sect info`
  name a clan's master its Clan Head. Clans keep 10 chunks from villages, as sects do.
- **Cultivators from below:** a demon ascended to the Upper Realm joins a clan, of its own race if one will have it; a man, a
  sect of men.
- **Demon rogues:** one wandering cultivator in eight is a demon of the race whose land it is in (any race in the Upper Realm).

Code: `DenStructure` (the den's plan, its sites), `DenPieces` (the dens drawn), `SectPalette#ofRace`, `Sect#race`,
`CultivatorNpc#setRace` (synced, saved "Race"), `SectNames#clan`, `SectSites` (clans' sites too), data
`worldgen/structure/demon_clan*.json`, `structure_set/demon_clans*.json`, `tags/worldgen/biome/clan/*`; tests in `ClanGameTests`.

### Wild demon beasts and demon cores

**Wild demon beasts** (the user's ask, 2026-10-23): beasts in their animal forms, with no mind yet (mobs), each with a rank on the
cultivation scale from Qi Refining Early up to **Core Formation Grand Perfection**, as strong as a cultivator of that rank (its
kind's health and armour on top) and the larger the higher it stands (a twelfth for each stage above its kind's least). A
consciousness domain senses its realm; Realm Suppress weighs it as a cultivator's. Sixteen kinds, each with its own animated model
(the user's pick: own models), in three tiers:

| Tier | Ranks | Kinds (signature move) |
|---|---|---|
| Common | QR Early..GP | Iron-Hide Boar (charge), Shadow Wolf (packs; a quarter harder at night), Jade Viper (venom), Rock-Shell Turtle (draws into its shell), Wind Hawk (swoops), Fire Monkey (throws burning stones, in troops) |
| Uncommon | QR Late..FB GP | Bloodfang Tiger (pounce), Frost Ape (ice slam: slows, freezes), Earthquake Bear (ground pound: throws all near up and back), Iron-Jaw Crocodile (holds, drags under in water), Lightning Antelope (spark charge), Ember Fox (fire breath) |
| Rare | FB Late..CF GP | Golden-Winged Roc (dive with a gust), Jade-Scaled Python (coils round its prey and crushes), Horned Thunder Rhino (stunning charge), Flood Dragon (water serpent: jets of water) |

- **Temper** (the user's pick: territorial): most go for players and cultivators who come near (14 blocks); the turtle and the
  antelope only fight back. None goes for one a realm or more (four stages) above it. Only the hunters keep a player from sleep.
- **Where:** they turn up round players by day and night, 24-64 blocks off and out of sight, in their kinds' lands (biome tags
  `beast/<id>`: e.g. tigers in jungles, savannas and dark forests; frost apes in the snows; flood dragons in oceans and rivers,
  in water deep enough), at most 6 round a player and 80 in a world, never within a sect's or clan's barrier or close to its
  grounds, and not in peace. The rare are rare (tier weights 60/30/10); in the Upper Realm they come far oftener (20/40/40) and
  stand higher. Gamerule `demonBeastsSpawn` (on) turns them off, and so does the world's own `doMobSpawning`. The caps hold for
  each of a pack. They wander off when no one is near, as monsters do. One brought into the world some other way with no rank
  (a command, another mod) is given one at once, whole at it.
- **Their moves** reach only what they see (no slam, breath or gust through a wall), throw the heavy the less by their knockback
  resistance, and never touch souls, the dead, spectators or the invulnerable; a roc's gust comes only with a dive that lands;
  a python's coil lets go of what is no longer its prey and puts it back only where there is room, never through a wall; a
  wolf pack turns only on what it may attack (the bug sweep of 2026-10-23).
  **With Terralith** (the user's ask, 2026-10-23) every one of its 85 surface biomes is some beasts' land, by its climate and
  look (tigers and wolves in the Siberian taiga, crocodiles and turtles at the oases, hawks and rocs over the sky islands, ember
  foxes and fire monkeys on the volcanoes...), as optional entries: without Terralith nothing changes.
  (`BeastGameTests#terralithsLandsHaveTheirBeastsAndClans` holds the list to Terralith 2.5.4's real biomes.)
- **Demon cores** (`DemonCoreItem`): one item, its realm, stage and element (the beast's, or the race's) and what it was taken from
  on it; it looks its realm (five looks, Qi Refining to Heavenly Being and beyond, larger and brighter, its light its element's
  colour). No use yet: it is to be essential to crafting and artifact forging. Who leaves one (the user's picks: rises with rank,
  slain by a player): a wild beast a third of the time at Qi Refining, two times in three at Foundation Building, always at Core
  Formation; a demon cultivator (clan member or rogue) always, of its rank (above Core Formation too); a demon player only when
  slain by another player (the killing blow's, or the kill's credit: struck by them and finished by a fall), never by another
  mod's machine (a FakePlayer), and they lose nothing else by it.
- Besides its core a beast leaves its kind's remains (hide, meat, bones, feathers, scales, blaze powder, prismarine).

Code: `BeastKind` (the kinds, tiers, signature moves, lands), `DemonBeast` (the mob: rank, strength, size, temper, drops),
`DemonBeastGoals` (moves and targets), `BeastShot` (stones and water jets), `BeastSpawner`, `DemonCoreItem`; client
`BeastModels` (renderer, code-driven animation: gaits, head turning, tails, winding serpents, wings, acts); art from
`tools/beast-art` (`java BeastArt.java <assets> bodies`: `Bodies` for the models, textures and glow masks, `Cores` for the core
icons and models; every cube's UVs are written face by face, `BeastArt#faceUv`: GeckoLib lays a box UV out by the cube's size
rounded down, so the beasts' many cubes a fraction of a pixel thick read the wrong pixels until 2026-10-24); data
`tags/worldgen/biome/beast/*`; tests in `BeastGameTests`.

## Physiques

Every player is born with a **physique**, rolled the first time they join, told in chat and written in the journal; the
Stats tab names it (and its roots), with its grade's colour. An op can change it: `/physique get|set <id>|reroll [player]`.
The rarer the grade, the rarer the roll. Out of every 100 births (evened out 2026-10-20, the user's ask): **Low 56, Mid 24,
High 12, Supreme 5, Immortal 3**. The grade is the body's **talent** (2026-10-21/22): what the years meditation costs are divided
by, Low x1, Mid x5, High x24, Supreme x40, Immortal x64 (the talent ladder of 2026-10-27; it was x1, x1.5, x2.1, x4.5, x16;
Lifespan: the talent race), and a small edge to its pace on both
paths on top of the body's own, Low x1, Mid x1.1, High x1.2, Supreme x1.35, Immortal x1.5 (`Physique.Grade#talent`, `#speed`;
`Physique#talent`, `#speed`: the Eternal Reincarnation Body, for all its Immortal grade, has a Low one's).

| Physique | Grade | Births | What it does |
|---|---|---|---|
| Five Elements Spiritual Roots | Low | 40 | Any element's methods, at the ordinary pace: the plain body (it took the old Mortal Body's share, removed 2026-10-19 as the same body; a save that names it reads as this) |
| Cursed Meridian Body | Low | 10 | Qi gathered 0.8 times as fast into a pool 0.8 times as deep |
| Shattered Meridians | Low | 6 | Can't cultivate: no heaven methods, no Marrow Cleansing Elixir. **Body refining** instead: past Mortal Peak, eight stages (Copper Skin, Iron Flesh, Steel Sinew, Jade Bone, Silver Marrow, Golden Blood, Diamond Heart, Indestructible Body), each a body as strong as a cultivator's a stage higher, the last Core Formation Early's; tempered as a mortal is, and by meditation. It lives as long as that cultivator too (Lifespan, below) |
| Three Elements Spiritual Roots | Mid | 7 | Methods of three elements only, cultivated 1.5 times as fast |
| Heaven Sacred Body | Mid | 5 | No Ritual to the Heavens wanted at Qi Refining Mid; heaven methods 1.2 times as fast |
| Yin Soul Body | Mid | 4 | Yin corruption never takes hold; the ghost path 1.2 times as fast |
| Innate Alchemy Body | Mid | 4 | Pills and elixirs brewed by its hands (it put in the last ingredient) work twice as strongly |
| Spirit-Eye Body | Mid | 4 | Sees souls and the dead from its first day, a mortal's too, as the Ghost Eye does (outside the Netherworld; the dead and the Method Steles through walls within 32 blocks), clearly and for nothing |
| True Element Spiritual Root | High | 3 | One element's methods only, twice as fast |
| Innate Consciousness Body | High | 2 | A Consciousness Domain as wide as a Four Axis cultivator's (160) from the day it opens; it never grows |
| Blessed Meridian Body | High | 3 | Qi gathered 1.5 times as fast into a pool 1.5 times as deep; Qi Sense from a mortal's first day |
| Nine Yang Body | High | 2 | Fire and lava never burn it (its flames go out; a star's heat is fire too); heaven methods 1.3 times as fast, the ghost path at half the pace |
| Starborn Body | High | 2 | The void bears it from **Core Formation** (others need Nascent Soul); a star's heat never burns it; space's thin qi is whole to it (x1, not x0.25); it flies through space 1.5 times as fast, and pays the years of its flight there by as much less (a year every 150 blocks) |
| Jade Poison Body | Supreme | 1.25 | No medicinal toxicity; a pill's or fruit's qi refined the moment it is taken (what doesn't fit before a bottleneck waits); no poison nor wither takes hold of it, and its blows poison (5 s: I, II from Core Formation, III from Heavenly Being) |
| Ancient Holy Body | Supreme | 1.25 | Health (the whole of it) and strength 1.3 times; a tribulation's strikes three quarters as strong; tempering twice as fast |
| Blood Demon Body | Supreme | 1.25 | Heals by 15% of the health its blows take (spells too) |
| Hundred Refinements Body | Supreme | 1.25 | One stat point more at every breakthrough |
| Fallen True Immortal | Immortal | 0.6 | Any element; both paths five times as fast |
| Ghost Devil Body | Immortal | 0.6 | The ghost path twice as fast; a Ghost King's form of its own anywhere from the start (held to its ghost path's might while shown); a Ghost King when dead; learning a ghost foundation of Core Formation or deeper (its Art Manual) takes the ghost path straight to that realm's Early |
| Heaven-Defying Body | Immortal | 0.5 | **The heavens can't strike it down**: a tribulation's killing strike leaves it one heart, and the tribulation fails (the dead don't scatter for it). **No failed tribulation costs it a stage** (the user's, 2026-10-20): struck down, fled or killed by something else, it keeps its stage, its cultivation and any breakthrough pill taken, and may face the heavens again at once. The lifespan tribulation (Lifespan) is another thing: it dies to that as anyone does, and its life is ended. No Ritual to the Heavens wanted. Heaven methods 0.75 times as fast, and the righteous think 15 less of it |
| Primordial Chaos Body | Immortal | 0.4 | Meditation feeds **both paths at once**, each at its full pace (the living, the ghost path begun); no element barred; its spells (the heaven methods' qi, both paths' heaven-and-demon qi, the ghost path's harm) strike a quarter harder. The heavens hate it: every tribulation strikes half as many times again (rounded up: Core Formation's 6 become 9, Four Axis's 100 become 150), at its realm's pace, so it takes the longer; its lifespan tribulation strikes half as often again |
| Soul-Devouring Body | Immortal | 0.4 | Every cultivator it slays, NPC or player, gives it a tenth of what the victim's stage takes, on the path it cultivates (as far as fits before a bottleneck); a player it slays loses a stage of their own, on their higher path (the user's ask, 2026-10-20: a friend killed again and again to feed one pays for every time); each righteous or neutral one drags its alignment 10 toward the devilish; the righteous think 20 less of it |
| Heavenly Thunder Body | Immortal | 0.3 | A tribulation's lightning feeds it: no harm, the qi pool filled, and the strikes bank up to 60% of the new stage's cultivation for the breakthrough. The lifespan tribulation's it drinks whole only up to half its power (cultivation into its bar), less and less after: at the last it is too much even for this body |
| Eternal Reincarnation Body | Immortal | 0.1 | **A Low grade's talent and pace** (x1, no edge) for all its grade, but reborn (a life spent, a soul scattered; a Rebirth Pill has no hold on it, below) it **keeps this body and all its cultivation** (the user's ask, 2026-10-22: "you can reach it if you work hard and you dont lose stuff"): each path's realm, stage and progress, every method as deep as it was, the stat points, the axes of virtue and the obsession, Heaven's Favour, a breakthrough pill taken, its alignment, its abilities and wheels; only the life is new (16, its realm's years ahead of it). A Low talent that keeps everything reaches True Immortal in some 60 lives with nothing saving its years, 4 with all of it (it was set back to half its realm until then, which a Low talent never outgrew: `PlayerCultivation#carryOver`); the rarest, with the next |
| Myriad Form Body | Immortal | 0.1 | Born with **two more physiques** of Mid to Supreme grade, by their weights, with all their gifts (paces and pools multiply); never a pair that clashes: at most one of roots (Three or True Element), never the Nine Yang with the Yin Soul |

Roots' elements are drawn at birth, the elements of any methods already known first (so a save from before keeps its methods);
a Myriad Form Body's form of roots gives the body its roots. An element limit never touches the ghost path. A player already
cultivating is never given Shattered Meridians. Code asks `PlayerCultivation#hasPhysique` (a Myriad Form Body's forms count), its
`physiqueCultivationFactor` / `GhostFactor` / `QiFactor`; `Physique`, `Physiques` (the roll, the command, the gifts that live in no
other system: fire, poison, blood, devouring, Chaos's spells, the righteous's unease), `BodyRefining`; tests `PhysiqueGameTests`,
`PhysiquesPillsGameTests`.

## Stat points

Every breakthrough gives **stat points** to put into the body's six stats: **2** for a stage, **5** for a realm. They're
counted from the cultivation reached (the higher of the two paths), so a cultivator already far along has all of theirs at
once; a mortal on neither path has none. Each point is a share more of what its stat governs:

| Stat | Per point | Governs |
|---|---|---|
| Strength | +1% | Melee harm |
| Constitution | +1% | Maximum health |
| Agility | +0.5% | Walking speed and attack speed |
| Endurance | +1% | Armour and its toughness |
| Spirit | +1% | Every path's pool: the qi pool and the ghostly qi pool |
| Insight | +1% | Every path's cultivation gathered meditating, heaven and ghost alike (and half as much to qi and ghostly qi gathering) |

**The stats are the cultivator's, not one path's** (the user's rule, 2026-10-19): every path's pool, gathering and
cultivation goes through `StatPoints#poolFactor`, `#cultivationFactor` and `#gatherFactor`, and any path added later is to
do the same.

They're spent on the **Stat Points** page of the Stats tab (the two pages are buttons at its top; the Points button turns
gold, with the count, while there are points to spend): each stat with its points, what they give, and a **+** (shift-click:
five). The six stats' spread is drawn as a hexagon, each corner a stat, the gold shape reaching toward it as far as its points
go against the most in any one. **A point spent is locked in** (the user's rule, 2026-10-19). Should cultivation fall back below
what was spent (a golden core detonated, the Chief Judge's gaze), only the points the lost stages gave are taken back, **the
last put in first**; everything spent before the stage you fell to stays where it is, and you're told how many went. Climb
back and those points are earned again, to spend anew (`PlayerCultivation#statPointOrder`, saved). An op can take back all their own with `/cultivation
resetstats`. Code: `StatPoints` (the attribute modifiers, and the shared factors the pools and gathering read), client
`CultivationScreen#renderStatPoints`; tests `StatPointsGameTests`.

## Lifespan

Everyone ages (the user's ask, 2026-10-19): **a year for every game day** spent online (20 minutes), from **16**. A mortal
has **100 years**; each realm reached adds its years on top of all those before it, by the **higher of the two paths**:

| Realm | Years it adds | Lifespan at it |
|---|---|---|
| Mortal / Qi Refining | none | 100 |
| Foundation Building | +200 | 300 |
| Core Formation | +400 | 700 |
| Nascent Soul | +600 | 1,300 |
| Heavenly Being | +1,200 | 2,500 |
| Four Axis | +10,000 | 12,500 |
| Dao Integration | +100,000 | 112,500 |
| Void Shattering | +10 million | some 10.1 million |
| Sacred Vessel | +100 million | some 110 million |
| Entering Nirvana | +10 billion | some 10.1 billion |
| True Immortal | without end | without end |

The user's years for the realms after Four Axis (2026-10-21). **A True Immortal's years have no end** (`Lifespan#endless`): it no
longer ages, no lifespan tribulation comes for it, and nothing costs it years: its meditation, flight through space, Life Force; nor
can its years be drawn out of it, and a Longevity Pill refuses to be wasted on it. Burn Lifespan burns on for nothing (the user's
call, 2026-10-22: left as it is for now). The Stats tab says "an immortal's years without end".

**Body refining** (Shattered Meridians) counts as the realm each of its stages matches (2026-10-20): Foundation Building's
years from Jade Bone, Core Formation's at the Indestructible Body.

Years taken from the grateful (the Axis of Longevity's wishes, below) add to it, and so do **Longevity Pills** (Alchemy): 20
years a point of potency, so 20 for a Low-Grade pill of fresh herbs up to 200 for an Immortal one of 10,000-year herbs (twice by
an Innate Alchemy Body). Each one taken in a life works **half** as well as the one before (the user's call, 2026-10-20, so no
one lives forever on pills: a life's Longevity Pills add at most twice the years of the best of them, so take the best first; the
tooltip says how much less the next will do). Within 10 years of the end you're warned,
and again at the last; the Stats tab shows your age against your span, in red within ten years. Your age **stops at your
span's end** (the user's ask, 2026-10-20), so any years you win after it are yours in full.

**The lifespan tribulation** (the user's ask, 2026-10-20; `LifespanTribulation`). A spent life isn't simply over: **the
heavens come to collect it**, a storm over you that grows for **five minutes** to its full power, its strikes ever faster (one
every 3 seconds at first, ten a second at the last) and ever heavier (a share of your max health: half a percent at first, two
fifths at the last), its cloud and bolts **swelling to three times their size**. Nobody bears its full power. Its strikes pass
armour, enchantments, effects, the heaven methods' wards and totems; healing holds it off for a while (unhealed, most last about
two minutes), and you can go on **meditating** under it. The whole server is told it has begun, and the HUD shows its power.
- **Nowhere to hide but the Spatial Gap**: it follows you into every realm, the Netherworld too, but in the gap the heavens
  lose sight of you and it **waits, as strong as it was**, until you come out. Logging out, it waits the same (it's saved).
- **It ends with years won again**: a breakthrough into a **new realm** (a Grand Perfection into the next realm's Early; a
  stage's breakthrough gives no years, so it goes on), or years taken from the grateful (the Axis of Longevity). Your
  breakthrough's own tribulation strikes on top of it. **No Longevity Pill may be taken under it** (a pill's few years would end
  it, only for it to begin again from nothing). The server is told you have won new years.
- **Any death while it runs ends the life whole**, its strike or anything else (a phoenix's rebirth holds off only other
  deaths, never its own strike): everything cultivated goes with it, both paths, every method, spell and stat point, the axes
  of virtue, and the body itself (a new physique is rolled), and you come back a mortal of 16. Only the journal remembers, and
  the Netherworld's own bookkeeping. The death drops your things as any death does, but it doesn't take you to the Netherworld:
  **you respawn at your own spawn point, alive** (your bed, or the world's spawn). An Eternal Reincarnation Body keeps itself and
  all its cultivation, its years begun anew (Physiques, above).
- **Physiques**: a **Heaven-Defying Body** dies to it like anyone (no heart is left it here); a **Heavenly Thunder Body** drinks
  its strikes whole up to half power (no harm, its qi full, cultivation into its bar), less and less after, and none at the last,
  so it dies too; an Ancient Holy Body and Rings of Transcendence soften it as any tribulation; a Primordial Chaos Body is struck
  half as often again.
- **A soul out of its body** (Soul Projection, possession): the strikes fall on your **body** where it sits, and its death is the
  whole life's. No soul goes out under it, and nobody may possess someone under it; one whose body another soul holds ages on
  (only watching), and when their life runs out the possessor is driven out.
- **Mortals** face it too. **The dead** face the Netherworld's version (yin lightning from a dark teal storm); struck down under it
  (by it or anything else), the soul **scatters into the Soul River** and is born again alive, a mortal of 16. One reborn at the
  Wheel mid-way is still spent: the heavens take over, as strong as it was.

**The Rebirth Pill** (2026-10-20): a way out of a bad roll. Eaten (only while sneaking, so never by a slip), it ends the life's
cultivation exactly as a spent life does, a new physique with it, **but you don't die**; the dead (a Ghost King, the one of them
with hands to eat it) are born again alive, as when their years run out among the dead. Any number may be taken, so it is rare: no
cauldron brews it, and it's found only in the **Upper Realm's** sect treasuries (one chest in 50; a treasury has three) and on
their sect masters. **It has no hold on an Eternal Reincarnation Body** (the user's call, 2026-10-22: born again losing nothing, it
would have had a whole new life of years from it): such a body won't eat it, sneaking or not, and is told so. Code:
`RebirthPillItem` (`#refuses`), `Lifespan#rebirth`, `loot_tables/chests/sect_treasury.json`.

**One clock, alive and dead** (the user's ask, 2026-10-20): the dead go on aging as the living do, against the same span, so
the lifespan limits the whole existence. Dying near the end gives no years back (the dead used to have a clock of their own,
so a death gave a whole span again), and coming back to life gives none either. When the years run out among the dead, the
Netherworld's lifespan tribulation comes (above). So the dead have reason to cultivate too. Creative and spectator players don't
age (but one whose body another soul holds). Saves from before lifespans begin at 16; saves from before the one clock add the
years they had spent among the dead to their age.

**Meditation costs years: the talent race** (the user's vision, 2026-10-21: talent decides how far one gets; it is a race for
most, not for the extraordinarily gifted). Every bit of cultivation won by meditating costs years, on either path and by body
refining. A realm's whole cultivation costs a **share of the years the realm gives**, shared out over its four stages by how long
each takes, and paid as it is won; it is **divided by your talent** (your physique's grade: shown on the Stats tab) and by **what
saves years** where you sit, all four multiplied together (the user's calls, 2026-10-21/22; each only ever helps, so going without
one never costs extra):
- **the meditation's boost**: mats, pedestals, height, tranquillity, garments (the percentage told as you sit down), up to about x2.93;
- **the Inner Realm**: x1.25 while your soul is turned inward (since the retune of 2026-10-27; before, it only sped the gain);
- **a method** practised: what it makes of the gain, by the share of the qi there of your roots' elements, on average (since
  2026-11-23; the scripture's element before: x1 at an even fifth, so x1 anywhere for roots of all five, up to x1.5 where they run
  thick) and x1.25 beside its stele, so up to x1.875 (on the ghost path, its stele's x1.25);
- **a spirit stone** burning in hand: x1.5;
- **dense qi**, where it is denser than the realm's own place: the Upper Realm's (x10) to a Heavenly Being or below, a rich planet's
  (up to x3) in the Astral Realm, the Nine Nether Peaks (x1.2) to the ghost path. Four Axis is cultivated only in the Upper Realm (its
  needs are ten times another's already), so it is measured against the Upper Realm's own and no planet makes it cheaper; so the
  dense qi helps the early realms, where the late ones decide the race.

Only what is won is paid for: waiting at a bottleneck costs nothing, nor do a reward's seconds of meditation, a kill or a
tribulation's strike. The Cultivation tab shows what the rest of your realm will cost against the years you have left (red when they
won't cover it). Besides the years, the grade gives a small **edge to the pace** (Physiques, above: up to x1.5 for an Immortal grade),
so the gifted get there a little sooner too; but the years decide how far.

| Realm | Its years | Share | Years at x1 |
|---|---|---|---|
| Qi Refining | 84 (a body's own, from 16) | 0.9 | 76 |
| Foundation Building | 200 | 3 | 600 |
| Core Formation | 400 | 30 | 12,000 |
| Nascent Soul | 600 | 18 | 10,800 |
| Heavenly Being | 1,200 | 26 | 31,200 |
| Four Axis | 10,000 | 30 | 300,000 |
| Dao Integration | 100,000 | 33 | 3.3 million |
| Void Shattering | 10 million | 48 | 480 million |
| Sacred Vessel | 100 million | 75 | 7.5 billion |
| Entering Nirvana (the middle boundary's end) | 10 billion | 88 | 880 billion |
| True Immortal | without end | none: its cultivation costs no years | |

Where each gets to, in each realm's own world (the years left over from a realm carry into the next; a percentage is how far into
that realm). "Gear" is a red mat, Immortal clothing, height and a calm place; "pedestals" four 10,000-year fruit; "everything" all
of that with the Inner Realm, a spirit stone and the method's stele:

| Talent | Nothing | Red mat + Inner (x1.5) | A method (x1.5) | Method + red mat + Inner (x2.25) | Method + gear + 4 pedestals + Inner (x5.5) | Everything (x10.3) |
|---|---|---|---|---|---|---|
| Low x1 | FB Mid (35%) | FB Late (58%) | FB Late (58%) | FB GP (94%) | CF Mid (26%) | CF Late (53%) |
| Mid x5 | CF Mid (23%) | CF Mid (37%) | CF Mid (37%) | CF Late (58%) | FA GP (96%) | SV Late (69%) |
| High x24 | FA GP (82%) | **VS GP (75%)** | VS GP (75%) | SV GP (73%) | True Immortal | True Immortal |
| Supreme x40 | VS GP (84%) | **SV GP (82%)** | SV GP (82%) | True Immortal | True Immortal | True Immortal |
| Immortal x64 | SV GP (88%) | **True Immortal** | True Immortal | True Immortal | True Immortal | True Immortal |

So (the user's ladder of 2026-10-27, the grades' talents and `SECLUSION_SHARE` retuned with scratchpad `tune3.ps1`; every boost
saving years as before): on a red mat in the Inner Realm alone, **a High grade reaches Void Shattering, a Supreme one Sacred Vessel
and an Immortal one True Immortal**, and further with more. A Mid grade (x5: x13 at first, brought nearer the Low grade the same
evening, "its okay if it cant reach true immortal") reaches Core Formation so, Four Axis with good gear and pedestals, Sacred Vessel
with everything. A Low grade with everything the lower realms give, the best Longevity Pills' 400 years too, runs out of years
inside Core Formation's Grand Perfection (87% of the realm); demons alike, now that they live no longer than men. Only denser qi than a realm's
own world lifts a talent past its line: a Heavenly Being in the Jade Firmament (x10), or anyone carried up into a denser realm, or a
guest in a small world (x1,000, left uncapped by the user's choice). Code: `Lifespan#seclude`, `#seclusionYears`, `#saving`,
`#placeSaving`, `#realmSeclusion`, `SECLUSION_SHARE`, `Physique.Grade#talent`, `#speed`.

**How long it takes** (the same retune). Every stage's cultivation is `PlayerCultivation#STAGE_LENGTH` (2.1: 4.2 at first, halved
the same night, "lets half the time in total it takes to reach each realm"; the years stay as they were) times its realm's base,
on the heaven path, the Demon Path and the ghost path (the world's cultivators keep their own pace). Qi Refining Early to True
Immortal, meditating at x1 in each realm's own world:

| Talent | Nothing | Red mat + Inner | A method | Method + red mat + Inner | Method + gear + 4 pedestals + Inner | Everything |
|---|---|---|---|---|---|---|
| Low | 3.7 days | 2.5 days | 44.9 h | 29.9 h | 7.7 h | 4.1 h |
| Mid | 3.4 days | 2.3 days | 40.8 h | 27.2 h | 7.0 h | 3.7 h |
| High | 3.1 days | 2.1 days | 37.4 h | 24.9 h | 6.4 h | 3.4 h |
| Supreme | 2.8 days | 44.3 h | 33.2 h | 22.1 h | 5.7 h | 3.0 h |
| Immortal | 2.5 days | 39.9 h | 29.9 h | 19.9 h | **5.1 h** | 2.7 h |

(The time the road would take, whether or not the years last for it: talent doesn't speed it beyond the grade's small edge. Surges
played well, up to x2, and the pace x2 or x3 make it shorter still, the pace at its price in years.)

**What years are spent on besides** (the user's asks, 2026-10-21, so that even a long life has to be watched):
- **Flying through space**: every 100 blocks flown there costs a year, **the same at every realm**, so the stars are a risk to
  everyone below Four Axis: the next star (some 16,000 blocks) about 160 years, the planets of one system tens of years apart. A
  **Starborn Body** pays the less by its speed there (1.5 times as fast: a year every 150 blocks). On a planet's land, and
  everywhere else, one ages as always; only flight in space counts (an arrival, a hold at a planet's edge, a teleport cost
  nothing). The HUD shows what the trip has cost, the years left and what flying straight home would cost, turning red (with a
  warning) once the years left can't pay for it; run out out there and the lifespan tribulation finds you there. The dead pay too;
  creative players don't, nor a True Immortal (the line goes away when one becomes one on the way, and a new trip's comes back
  if one stops being one). Fixed 2026-10-22 (the user's report): racing through space faster than its chunks load, a player's own
  tick stopped and the line froze (`AstralRealm#keepTicking` ticks such a one), and its billions of years left were told as
  2,147,483,647 (whole doubles now). Under it, in space, **the way home**: an arrow turned toward the Overworld from where you look,
  whether it lies above or below you, and its distance in blocks (the user's ask, 2026-10-22; a planet just come down onto says how
  to leave it again). Code: `AstralRealm#travel`, `YEARS_PER_BLOCK`, `#yearsPerBlock`, client `TribulationHud#drawWayHome`.
- **Meditating faster**: the Cultivation tab's pace button beside Meditate, x1 / x2 / x3. At x2 every gain of a meditation comes
  twice as fast (both paths, pill and fruit qi refined, a body tempered), but **each bit of it costs twice
  the years** (above: four times the years a minute); at x3, three times as fast, each bit for **four times** the years. A reward
  of so many seconds of meditation (a Merit foe's, a fruit's) is still the plain pace's. With 10 years left, and again with one, a
  fast meditation slows to x1 by itself (you may set it faster again). The base pace is unchanged. Code: `Lifespan#pacePrice`,
  `#cycleMeditationSpeed`, `MeditationManager#pace`, `PlayerCultivation#meditationSpeed`.
- **Burn Lifespan** (an ability from Qi Refining, for every cultivator, off until switched on): while it burns it costs **half a
  percent of your whole lifespan a second** (a share, so every realm alike: 6.5 years a second at Nascent Soul, 62.5 at Four
  Axis), and your blows and spells strike half again as hard and you move a quarter faster, wreathed in crimson. It goes out by
  itself before it would leave you fewer than 10 years (and won't light then), when you die and when you log out. Code:
  `BurnLifespan`.
- **Life Force's years** (Wood, Foundation Building): Life Force Gain grows a herb or fruit on **your own years** (10 a second for
  its 120 years of growth a second, never your last 10; a being is still healed with your health); Life Force Drain on another
  player takes **10 of their years a second** with their life, half of them yours (aged to their span's end, the heavens come
  for them). Beasts and NPCs have no lifespan to take; a herb drawn on still only heals you. Code: `WoodSpells.Life`,
  `Lifespan#draw`.
- **Old age weakens only mortals**: from 60% of their span a mortal's body fails a little more every year, to 40% less max
  health, 20% less speed and 30% weaker blows at the span's end (years won back restore it). A cultivator keeps its vigour to the
  very end, when the heavens come instead. Code: `Lifespan#oldAge`, `#weaken`.

Op: `/cultivation lifespan` (your age against your span), `/cultivation lifespan set <years>` (your age, alive or dead). An
obsession with Longevity (Name Your Obsession, below) makes the whole span x1.2. Code: `Lifespan`, `LifespanTribulation`,
`PlayerCultivation#age`/`extraYears`/`longevityPills`/`lifespanTrial`/`lifeEnded`; tests `LifespanGameTests`, `LifespanCostsGameTests`,
`PhysiquesPillsGameTests`.

## The realms after Four Axis

The user's realms (their order told 2026-10-17, built 2026-10-22): **Dao Integration**, **Void Shattering**, **Sacred Vessel**
and **Entering Nirvana**, which ends the middle boundary, then **True Immortal**, the first of the major boundary, and since phase 3
the ladder past it to **Heavenly Lord** (below, Past True Immortal). Each has the four stages; all are the Upper Realm's alone, as Four Axis is (needing ten times the cultivation,
broken into only there or wherever else the lower realms' cap doesn't hold), every stage longer than the one before. Saves are
safe: realms are saved by their place in the line, and these come after Four Axis.

| Realm (Early; Grand Perfection x1.3) | Health | Strength | Qi pool | Qi a second | Its might over the realm before |
|---|---|---|---|---|---|
| Four Axis | 180 | 50 | 8,000 | 200 | x2 |
| Dao Integration | 360 | 100 | 18,000 | 450 | x2 |
| Void Shattering | 1,440 | 400 | 60,000 | 1,500 | **x4** (the user's: a larger leap) |
| Sacred Vessel | 2,880 | 800 | 130,000 | 3,250 | x2 |
| Entering Nirvana | 5,760 | 1,600 | 280,000 | 7,000 | x2 |
| True Immortal | 57,600 | 16,000 | 2,500,000 | 62,500 | **x10** (the user's: an immense leap) |
| Earth Immortal | 115,200 | 32,000 | 5,000,000 | 125,000 | x2 (phase 3: the ladder, below) |
| Heaven Immortal | 230,400 | 64,000 | 10,000,000 | 250,000 | x2 |
| Golden Immortal | 460,800 | 128,000 | 20,000,000 | 500,000 | x2 |
| Taiyi Golden Immortal | 921,600 | 256,000 | 40,000,000 | 1,000,000 | x2 |
| Profound Sovereign | 1,843,200 | 512,000 | 80,000,000 | 2,000,000 | x2 |
| Heavenly Lord | 3,686,400 | 1,024,000 | 160,000,000 | 4,000,000 | x2 (the last) |

Armour, toughness and knockback resistance stay at Four Axis's: vanilla's caps hold them there anyway (80% of a blow turned).
**Vanilla's caps on max health (1,024) and attack damage (2,048) are lifted** (the user's ask; `BodyCaps`, a mixin accessor on
`RangedAttribute`), on the server and the client alike. The pool refills in some 40 s as Four Axis's does, and flight and the
sword never outrun the gathering. Breaking from Four Axis Grand Perfection into Dao Integration waits on the last axis of
virtue, Enlightenment (each axis holds its own stage's breakthrough). The rest of the mod follows: the heaven methods (below,
Heaven methods), the ghost path to True Immortal (Ghost methods), tribulations of 200 to 3,200 strikes (Tribulations), the years
(Lifespan: a True Immortal's without end; the talent race's shares, above), their few cultivators (Sects and cultivators), the
Netherworld's yin borne twice as long each realm, the Inner Realm's sky turning to the void's violet and then to gold, the
Quasi- names ("Quasi-Dao Integration"; only past the last realm's Grand Perfection, Heavenly Lord's since phase 3, "beyond"). Dao Integration has its own spells
(2026-10-24: the five elements' guardian beasts and the realm's methods' arts, below, Heaven spells: Dao Integration), and so does
Void Shattering (2026-10-24: space torn open and what comes through it, Heaven spells: Void Shattering); the realms after it none
yet, nor new abilities.

**The top-left corner** (the user's asks, 2026-10-22, to pictures of theirs, in the mod's own style; redone 2026-10-30 in the
cultivation menu's Hall look, the user's pick: "the hall panel but remove the black boxes behind the UI and shrink it slightly",
drawn as its mockup is, in the mockup's own pixels and Pixelify Sans: see "Drawn as the mockups are" below):
with bodies of thousands of hearts, vanilla's hearts at the bottom are held to **one row of ten** (`client/mixin/GuiHeartsMixin`:
each heart a tenth of the whole once past twenty; the armour row sits over it as for a body of twenty). Nothing in the corner has a
panel behind it: a gold diamond, your name and the higher of your paths' realms, then **two flat bars** (`client/VitalsHud`, drawn
by `client/HallArt`): your **health** and your **qi**, each in a thin dark-gold frame on a see-through track, what it holds written
across it in white outlined in black ("Health 1,407 / 1,407", or "1.40M / 5.80M": past ten thousand a number keeps three figures
and a letter, so the bars never grow with a realm). The health crimson, lit along its top, a blow's pale trail
draining after the fill, absorption a band of gold along its top; the qi the mod's blue, a glint flowing along it while it fills
(not in a Qi Flight that costs more than gathering brings in). Nothing of hunger, air or armour up there (the user's word): those
stay at the bottom, vanilla's. The health shows when vanilla's hearts do (not in creative or spectator), the qi once your meridians
open; under them thin bars of the same look go on (a soul's own pool in another's body, immortal essence while it holds any or the
land can fill it, the ghostly qi, yin corruption: `QiHud`, `NetherworldHud`), then the pressure line, and a projected soul's
readout hung from them on a dashed cord (its tether as a bar, red while it strains, and the body's health: `SoulHud`). The **readied
spell** and the **selected ability** sit in two slots right of the hotbar, past the offhand slot and the attack indicator
(`client/HotbarSlots`): each its icon, its word over it, its key in its corner; a cooling spell dim with its seconds
across it, an ability that is on framed in jade with a green diamond. Vanilla's boss bars keep clear of the corner (the user,
2026-10-26: "the qi bar covers the boss health bar"): where the centred bars would run under it (a large GUI scale), they are drawn
beside it on their own row, or under it on a screen too narrow for that (`client/HudCorner`, `client/mixin/BossHealthOverlayMixin`).

**The cultivation menu's Hall** (2026-10-30, the user's pick of the redesigns: the full-screen menu, drawn as its mockup is;
`client/CultivationScreen`): the menu takes the whole screen in ink, far mountains along its foot, its tabs down a column at the left
under your name and the higher of your paths' realms (the tab open in jade with a gold diamond), the Dao Codex at the column's foot.
The **Cultivation tab** is rebuilt for it: the **Ladder of Realms** beside it (a rung a realm, Qi Refining at its foot, a diamond on
the rung of each path walked: gold the heaven path, cyan the ghost path, red the Demon Path, closer together where all three share
a rung), then a panel with your title's field, your realm large and under it its stage (or what the body comes to), and a card for
each path you walk, the heaven path, the ghost path, then the Demon Path: its name, realm and stage, "Drawn in" on the one whose qi
a meditation draws, its bar in the path's colour (the heaven path gold, the ghost path teal, the Demon Path crimson; full at the very
last) with the stage's cultivation written in it and what meditating adds a second, its pool under it (the qi, the ghostly qi; the
Demon Path draws on the qi); then the details two to a row (method, effects, what meditating here adds) and the status (a held realm
in a crimson box, the virtue bars). What won't fit scrolls under a scrollbar, the buttons (Meditate, the pace, Path, Breakthrough)
staying at the panel's foot. The other tabs keep their contents in the new frame (a heading with a gold diamond, the page open of a
row of pages in jade, On switches framed in jade).

**Every other screen in the Hall's look** (the user's ask, 2026-10-30: "go through the other menus and make them consistent with the
others too"): the talk wheel and the dialogue, the ability and spell wheels, Choose Your Bloodline, Name Your Obsession, inscribing a
manual, the Formation Core, the mission board, the storage formation, the Heaven Altar, a seized body's pack and the Codex's toast:
ink panels in a thin dark-gold frame, headings with a gold diamond and a rule, the row or tab chosen in jade, cream words and gold for
what matters, and the Hall's buttons in place of vanilla's stone ones (`client/HallHud`, `client/HallButton`, `client/TalkUi`).
Since 2026-10-31 their words lie flat as the mockups' do, without Minecraft's drop shadow under them (`client/mixin/
HallFrameGraphicsMixin`; tooltips and item counts keep theirs), and their diamonds are squares turned on their points.

**Drawn as the mockups are** (the user's asks, 2026-10-30: "it doesnt look like what it looks like in the art artefact thing" and "i
want the UI and HUD to look EXACTLY the same as the artefact at all GUI scales"; their picks: Pixelify Sans, and the same size on the
screen always): the mockups are a 1280 x 720 frame, and that frame is fitted to the window whatever the GUI scale (`client/HallArt`:
window pixels to one of the mockup's), so their numbers are drawn as they stand. The HUD is drawn in those pixels; every screen of
the mod's is laid out in a frame of 427 x 240 at 16:9 (three of the mockup's pixels to one of the frame's, wider or taller on another
shape of window; `client/HallFrame` and its mixins: the screen's size, the mouse, the scissor), so the HUD, the cultivation menu, the
Codex and every other screen look the same at every GUI scale and grow with the window (vanilla's hotbar, hearts and inventory still
follow the GUI scale). Words are in **Pixelify Sans** (copyright 2021 The Pixelify Sans Project Authors,
github.com/eifetx/Pixelify-Sans, from Google Fonts, under the SIL Open Font Licence 1.1: `assets/defying-the-heavens/font/
pixelify_sans.ttf`, the licence beside it as `pixelify_sans_ofl.txt`), each drawn from a font made at the size it comes to on
the screen (`client/HallFonts`: one from 6 to 112 pixels, vanilla's own font standing in for the few marks Pixelify lacks), so they
stay crisp; placed as a browser places them (a CSS font size on a CSS line) and outlined two pixels each way where the mockups' are.
The mod's copy is a **modified version** (2026-10-31, the user: "The 2's and 5's look a little weird"; Pixelify's own 2 curls up at
its foot like a backwards S, and its 5 closes over its top like an S): its 2 has a flat foot and its 5 a square top, drawn on the
font's own grid in its own corners, and its capital Z (which had looked like the old 2) is a Z, its diagonal in steps as the font's
own lowercase z draws it; everything else as it was; and it is a static font of its default weight (its variation tables
left out, as Minecraft reads only the default outlines). It stays under the same licence.

**Swift** (the user's ask, 2026-10-22: "void shattering beings and onwards should be able to travel through space or just in
general super fast"). From Void Shattering on, Qi Flight and the free flight were made far faster, the more with every stage
(Void Shattering 2.4 to 3 times vanilla's flying speed up to True Immortal 6 to 7.2); since 2026-10-23 that swiftness is
**Meteor Flight's** (below, Meteor Flight: True Immortal 200 blocks a second), switched on and off, and Qi Flight is creative
flight's own speed at every realm, for fine work. Space is swifter still (The Astral Realm: to the next star, Void Shattering half
a minute, True Immortal five or six seconds). A sword stays a sword's speed. Vanilla snaps back anyone but the game's host who
moves more than 10 blocks in a tick; a flier may now move as far as its flight carries it, a second of it for packets that come
in bunched (`QiFlight#moveAllowanceSq`, `ServerGamePacketListenerImplMixin`), so a guest isn't pulled back mid-flight.
NPC cultivators fly as before.

**No lower realm holds Void Shattering** (the user's ask, 2026-10-22: "once reaching void shattering realm the lower realm no
longer supresses you"). From Void Shattering on, on either path, Realm Suppression in the Overworld, the Nether and the End holds a
cultivator no longer: its whole health, strength, qi pool, abilities and flight there (`PlayerCultivation#FREE_OF_LOWER_REALMS`,
`#isSuppressed`, `#sustained`, `#wielded`; an NPC cultivator the same, `CultivatorNpc#sustainedRank`). It meditates there too, at the
lower realms' thin qi, up to its stage's full bar; the breakthrough itself still waits for the Upper Realm (`#isBreakthroughLocked`).
Four Axis and Dao Integration are held to Heavenly Being Grand Perfection there as before.

**Titles** (`PlayerTitles`, `ClientPlates`; the user's ask, 2026-10-27). From Void Shattering on (either path) you may name yourself:
type a title into the field under your realm on the Cultivation tab and press Enter, up to 50 characters (colour codes and control
characters are dropped, runs of spaces made one); empty it and press Enter to clear it. It stands over your name in gold, in brackets,
with your sect's title above it in the sect titles' own way, so both show at once, and cultivators call you by it (see Talking to
cultivators). Taking one is told to everyone on the server in chat, as an advancement is: "Name has taken the title [title]", the
title in gold with the realm you took it at over it (a few tries within thirty seconds are told to you alone). Below Void Shattering
it is kept but neither shown nor used.

**Mending** (the user's ask, 2026-10-22: the great bodies healed at vanilla's two a second, hours to mend). Natural regeneration
goes by the realm's body (`CultivationStats#mendFactor`, `mixin/FoodDataMixin`): every heal vanilla gives a fed body is multiplied
by the realm's body over 60, so with Qi Sustenance on a body of any realm mends from nothing to whole in about **30 seconds**
(the first realms' small bodies keep vanilla's quicker pace): Four Axis Grand Perfection about 4 times vanilla's, Void Shattering
some 30, a True Immortal over 1,000. Its food costs stay vanilla's. The dead's mending in the Netherworld goes by it too
(`GhostSystem`), and an NPC cultivator at rest mends its whole body in 30 s (`CultivationStats#mendPerSecond`; 2 a second at
least, as before). It runs in tribulations, the Spatial Gap and a star's heat too (the user's word: "its okay if they become
easier"), so from Nascent Soul up those are gentler than their tables say.

## Tribulations

A breakthrough into a new realm (and, from Nascent Soul, into every stage) brings the **Heavenly Tribulation**: a storm
gathers over you and strikes a set number of times (`TribulationManager#strikes`; the user's counts of 2026-10-20, Heavenly Being
50 and Four Axis 100, the realms below in step; each realm after Four Axis twice the one before, 2026-10-22):

| Into | Strikes | Apart | What lives through it (and the step below that dies) |
|---|---|---|---|
| Foundation Building | 2 | 3 s | nothing needed at full health |
| Core Formation | 6 | 3 s | iron (leather dies) |
| Nascent Soul, its Mid | 18 | ~1.5 s | diamond, or iron with Protection II (plain iron dies) |
| NS Late | 18 | ~1.5 s | diamond with Protection I, or iron with Protection II (plain diamond dies) |
| NS Grand Perfection | 18 | ~1.5 s | diamond with Protection II (Protection I dies) |
| Heavenly Being, its Mid and Late | 50 | 0.53 s | diamond with Protection III (II dies) |
| HB Grand Perfection | 50 | 0.53 s | Protection IV (III dies) |
| Four Axis, its Mid and Late | 100 | 0.26 s | Protection IV and Resistance I (Protection IV alone dies) |
| FA Grand Perfection | 100 | 0.26 s | Protection IV and Resistance II (Resistance I with Regeneration I dies) |
| Dao Integration, every stage | 200 | 0.13 s | Protection IV and Resistance II (Resistance I with Regeneration I dies) |
| Void Shattering | 400 | 15 a second | the same, against its own body's might |
| Sacred Vessel | 800 | 31 a second | the same |
| Entering Nirvana | 1,600 | 62 a second | the same |
| True Immortal | 3,200 | 123 a second (six a tick) | the same |

**No tribulation lasts more than 30 seconds** (the user's ask, 2026-10-22; `TribulationManager#MAX_TICKS`, but the lifespan
tribulation): its clouds gather for 3 s, its strikes come 3 seconds apart while they fit, else all of them fitted evenly into
the 26 seconds before the breakthrough's last second (`#strikeSpan`, `#strikesBy`), several a tick for the greatest; a Primordial
Chaos Body's extra strikes too, the faster (they used to take the longer). Each strike is weaker the more there are, retuned for
the new timing (a simulation of vanilla's damage rules, which gave the old table back exactly: scratchpad `trib-tune-1022b.ps1`)
so the same gear as before lives and the step below dies, with Qi Sustenance's regeneration on (at vanilla's 2 a second: since
2026-10-22 a body mends at its realm's pace, here too at the user's word, so from Nascent Soul up the table asks less than it says;
The realms after Four Axis, Mending); but at Four Axis Grand Perfection,
where in 30 s Regeneration I heals too little to tell one kit from another, Resistance II is wanted now, as in every realm after
it (Protection IV and a beacon are the best gear there is, so past Four Axis the body's own might bears the rest). Strikes in the
same tenth of a second share the bolt drawn (`MIN_BOLT_INTERVAL`), and only one bolt a second lights up the whole sky (the rest
don't, so a fast storm doesn't strobe), and that one only with its first stroke: vanilla's flicker, which strikes a bolt again one
to three times within the second, draws it again but never lights the sky again (`TribulationLightning#flashesSky`, 2026-11-23:
B4's review found it lit the sky twice in a second, four swings of the screen's brightness in first person, past the three a
second the films keep to; the user: "Yes, fix both"). **The only lightning in
it is the strike that hits you** (the scattered bolts it once threw about for show are gone, the user's call 2026-10-19),
and the cloud brightens as each one lands. The storm grows with the realm you are breaking into (x1 at Foundation Building,
45% wider each realm after: `TribulationCloud#stormScale`), and its bolt grows as much **thicker**, a quarter of a realm's
growth more for each stage within the realm (`TribulationManager#boltScale`): vanilla's own at Foundation Building, x1.45 at
Core Formation, x1.9 to x2.24 through Nascent Soul's stages, x3.14 at Four Axis Grand Perfection, on to x5.39 at True Immortal's
(its storm some five times Foundation Building's across). Only its thickness: its
zig-zag stays vanilla's (`TribulationLightningRenderer` draws vanilla's bolt from the same seed, every layer that much wider;
scaled whole, the great tribulations' bolts sprawled across the sky). The Spatial Gap's storms are their own and unchanged.

**The Netherworld's tribulation** is the ghost path's (the user's ask, 2026-10-19; `TribulationManager#startGhost`): with the
ghost path drawn in (the Cultivation tab's Path button; the dead always), the Breakthrough button at its bottleneck brings
it. It comes at the same breakthroughs as the heavens' (every Grand Perfection, every stage from Nascent Soul) with the same
strikes, the same bolt sizes, but of **yin lightning** from a **dark teal storm**, its bolt cyan, and it comes **wherever you
stand, the Netherworld included** (it is the dead's realm's, not the heavens'). Its bolt is turned by armour as the heavens'
is, and the yin in it passes armour as magic does (`ModDamageTypes.YIN_LIGHTNING`, `YIN_TRIBULATION`); it reaches the dead
**as it does the living** (the user's ask, 2026-10-19): each strike, after their armour, takes the **same share of their
hearts** as it would of a life's body on the same paths, both whole (`GhostSystem#livingShare`: x1 for one whose ghost path
carries its body, as a life's heaven path would; less for one carried by half its heaven path). The living take it whole,
so one on the ghost path alone faces it on half a body. One of the common dead, with no hands for armour, turns the bolt
as an iron set would (`TribulationManager.GHOST_FORM_ARMOR`, what the balance table asks of the living at Core Formation,
the last tribulation the common dead meet; a ghost path of Core Formation is a Ghost King's, who wears armour as the living
do). Survived, the ghost path is through to the next stage or realm, its bar empty, its arts understood as far
at once. Failed, **the ghost path falls a stage** and its cultivation there is lost: struck down (the living
die; the dead scatter and reform at the Gate) or leaving mid-way (marked and saved at once, so you fall as you come back).
A Heavenly Thunder Body drinks in only the heavens' lightning. The HUD names it "The Netherworld's Tribulation".

**A Heaven-Defying Body** (Physiques) is struck down by neither: a killing strike leaves it one heart and the tribulation fails,
and no failed tribulation of either kind, however it failed, costs it a stage, its cultivation or its breakthrough pill
(`TribulationManager#holds`).

## Name Your Obsession

Before the tribulation out of **Nascent Soul Grand Perfection into Heavenly Being Early** (the user's ask, 2026-10-19), on either
path (the heavens' tribulation, or the Netherworld's on the ghost path), the Breakthrough button brings up **"Name Your
Obsession"**: the one thing your heart will not let go of. Pick one of four (click it, or press 1-4), then **Face the
Tribulation** (or Enter): it is kept and the tribulation begins at once. Close the screen instead and nothing happens; the
Breakthrough button asks again.

| Obsession | Its boon | And at Four Axis |
|---|---|---|
| **Longevity** | lifespan x1.2 (all of it: the body's years, the realms', the years taken from the grateful) | the Axis of Longevity fills twice as fast (250 years) |
| **Fortune** | x0.8 on every price you pay in trade, on top of what regard does | the Axis of Fortune fills twice as fast (100 stones' worth) |
| **Merit** | +10 regard with everyone (every cultivator's baseline for you) | the Axis of Merit fills twice as fast (100 hearts) |
| **Enlightenment** | cultivation x1.2, every path's (meditation's gain) | the Axis of Enlightenment fills twice as fast (3 stages) |

"Twice as fast": that axis needs half its measure (below; rounded up). It is **named once, and
for good**: one obsession for the cultivator, whichever path asked first, never named again; only a spent life loses it, with
everything else. A cultivator already past Heavenly Being Early when obsessions came in (an older save) is asked at their next
tribulation. The Stats tab shows it beside your years. Op: `/cultivation obsession` (which, and what it gives), `/cultivation
obsession set <longevity|fortune|merit|enlightenment|none>`. Code: `Obsession`, client `ObsessionScreen`,
`PlayerCultivation#obsession`; tests `ObsessionGameTests`.

## The four axes of virtue

Four Axis is not climbed on qi alone (the user's ask, 2026-10-19). Each of its stages has its **axis of virtue**, and the
breakthrough out of that stage, on either path, waits until the axis is complete. Each axis is filled by **its own measure**
(the user's ask, 2026-10-20), and every bit of it comes through the wishes of the lower realms' people:

| Stage | Axis | Its wishes | What fills it |
|---|---|---|---|
| Early | **Axis of Longevity** | the sick and fading: heal them with a quarter of your qi, then take what years they can spare | **500 years** taken from the healed (each year onto your own lifespan too) |
| Mid | **Axis of Fortune** | bare stores: bring what they lack (an item and a count), and take a share of their fortune (3-5 Mid-Grade Spirit Stones, marked as shared with you) | **200 Low-Grade Spirit Stones' worth** of those shares, absorbed |
| Late | **Axis of Merit** | something preys on them (below): take it on, and it comes out of the land 24-36 blocks off, glowing; slay all of it | **200 hearts**: each creature of a threat slain by your hand counts its hearts (max health, halved) |
| Grand Perfection | **Axis of Enlightenment** | a lesser cultivator stuck at its wall: sit in meditation within 6 blocks of it for a minute, and it breaks through a stage; or take its body (Soul Projection's possession) and meditate in it until it breaks through a stage yourself | **6 stages** guided |

The axis of your obsession (named before Heavenly Being, above) needs half: 250 years, 100 stones' worth, 100 hearts, 3 stages.
Only the axis you stand at fills, the first incomplete one, **in order**: no Fortune before Longevity is done, even at Grand
Perfection; nothing past what completes it counts. The axes are the cultivator's, shared by both paths and saved on the record;
a spent life loses them. The Cultivation tab shows the axis you stand at as a **bar** like the cultivation bar, in the axis's
colour (jade Longevity, gold Fortune, vermilion Merit, pearl Enlightenment), how far it stands written on it in its measure
("Axis of Longevity: 230 / 500 years"), framed in amber at the bottleneck with the axis incomplete; then the tab (under the
bar), meditation and the Breakthrough button say how it is filled. A save from before the measures (100 virtue an axis) comes
over as far along in each, a complete axis still complete.

**The Axis of Longevity's years.** Healed, the grateful offer what years they can spare (20-100 for a mortal, more for a
cultivator: 40 more for every realm of theirs). Take none, a quarter, half or all of them: what you take fills the axis and goes
onto your own lifespan, and only while you stand at this axis (no wish of Longevity is yours to grant otherwise). The more you
take, the less they think of you (taking none is remembered warmly, and counts for nothing).

**The Axis of Fortune's stones.** A settlement's share of its fortune is marked as shared with you (its tooltip says so).
Absorbed by you, by holding use or by meditating it away, while you stand at the Axis of Fortune, each counts its worth (a
Mid-grade stone 9), even with your qi pool full (the stone's qi goes where there is room). Stones of no wish, or a share given to
someone else, fill no one's axis; crafted into other grades they lose the mark. **No more is shared than the axis still wants**
(the user's pick, 2026-10-24: wishes were an endless spring of stones): a share is cut to what is left of the axis' need, less
what you already carry unabsorbed, and while you carry enough to complete it a settler won't take your goods ("Take it into
yourself first"). What you carry is forgotten a tenth of the axis' need a day (`Wishes#owedFortune`), so stones lost or given away
never bar you for good.

**The Axis of Merit's threats** (`Wishes.Foe`; each settler says which preys on them):

| Threat | What comes |
|---|---|
| A great beast | a ravager |
| Raiders on a beast | a ravager, a pillager riding it |
| A sorcerer | an evoker |
| Something of many faces | an illusioner |
| Raiders | two pillagers, two vindicators |
| A coven | three witches |
| The restless dead | four zombies (husks in deserts and badlands), two skeletons (strays in snow), helmed so the sun can't burn them |
| Riders of bone | three skeletons on skeleton horses (the riders are the threat) |
| A brood | three spiders, two cave spiders |
| A wolf pack | four wolves, angry at you |
| A devilish cultivator | a cultivator of the devilish path, Nascent Soul Early to Heavenly Being Late, out for you |

Each one of them that falls by your hand (your blow, arrow or spell, or your Earth Golem's) fills the Axis of Merit by its
hearts, as it stood before any Realm Suppress (a ravager 50, a pillager, vindicator or evoker 12, a wolf 4; a devilish
cultivator by its rank). The wish is granted when **every one of them is dead and at least one fell by your hand**. Slain only
by others (the sun, a fall, the settlers), or taken from the world some other way, the threat is gone but the wish stands, to be
taken on again. A threat leaves its spoils (its loot and gear, an evoker's totem) only when it falls
by your hand: slain by anything else it drops nothing, so letting it die and taking the wish on again farms nothing (the
2026-10-20 sweep). The **devilish cultivator** is out for you and you alone, whatever your path: it never
runs from your domain or a beating, never begs for its life, never goes off into seclusion or to ascend (a Heavenly Being of
the lower realms would), and never turns on the settlers. On **Peaceful**, where no monster lives, whatever preys on them comes
as a devilish cultivator (the wolves still come as wolves). A threat that dies
while its settler's land is unloaded counts when the settler is next about, even if you are offline by then. A threat left a day
lapses with its wish, and whatever of it is still about leaves too (any out of reach go when their land loads again).
Settlers don't go looking for fights, even with enemies of their path; they only defend themselves, and leave the threat to
whoever took it on. While a threat is out, **its settlement's people stay home** (the user's ask, 2026-10-20): each goes into its
hut (or to the well, with no hut standing) and keeps there, strolls, chats and meditating outdoors set aside, until all of it is
slain or the wish lapses; none of them fights the threat's creatures, or comes to your aid against them. You can still talk
with them there.

**Guidance from within.** Possess a settler who wishes for guidance and meditate in its body: when its cultivation breaks
through a stage (at the speed your soul lends it), the wish is granted, as if you had sat beside it. The settler keeps the stage
when you let go. It counts only if you could grant it (your own Four Axis, at the Axis of Enlightenment); otherwise the wish
waits for someone who can.

**Wishes** come from the settlements of the Astral Realm's worlds (below). Ask a settler under Ask, **"Their wish"**: anyone
hears it, and only a Four Axis cultivator at that wish's axis is offered the grant (anyone else is told why not). A mortal never
asks for guidance. A wish granted, the settler has another three days later. One taken on and left (a healed one's years never
taken, a threat that wandered off) lapses after a day, and a guidance after the guide leaves, and can be taken on afresh.

**The dead** fill their axes too (the user's ask, 2026-10-19): one of the dead whose **ghost path** is at Four Axis (a Ghost
King) grants wishes as the living do; the dead's heaven path counts for nothing here. A Ghost King may rise into the Astral
Realm (the common dead may not), but to the living it isn't there: the settlers (below Nascent Soul) see the dead only in a
Ghost King's **human form** (Form Shift), and one who comes to them in its true form is told so. In its human form any of the
living see it as one of their own. It heals out of its ghostly qi (none gathers in the Astral Realm, so come with a full pool),
the years it takes lengthen its lifespan as the living's do, and the beasts and the dead of the Merit threats don't fight back
against it (no mob of the living world hunts the dead), though a devilish cultivator, of Nascent Soul and above, sees it and does.

Code: `FourAxis`, `Wishes`, `SpiritStoneItem#fillsFortune`, `PlayerCultivation#axisProgress`/`isHeldByAxis`, `GhostMethods#heldByAxis`,
`Settlements#raiseAlarm`, `CultivatorGoals.ShelterGoal`; tests `FourAxisGameTests`.

## The Ritual to the Heavens

Leaving **Qi Refining Mid** takes the heavens' **permission to cultivate**, not a tribulation: at Mid the cultivation bar stops full (pills,
fruit and meditation add nothing more) until the **Ritual to the Heavens** is done. Every path performs the same ritual,
and sect cultivators perform it too (see Everyday life). Anyone already past Qi Refining Mid already has it, and an op's
`/cultivation set` (or `mortal`) back to Qi Refining Mid or below takes it away again, Heaven's Favour with it, so the ritual
is asked once more.

1. Build a **Heaven Altar** (smooth stone, jade, a Low spirit stone and copper) under open sky, and build round it.
2. Right-click it to open its screen: nine **offering** slots in a ring (anything at all may be laid there) round a dial
   showing the **chance**, which moves as you add or take items; beside it the offering's tier and worth (and what the
   next tier needs), the altar's grandeur and its points by part, the height bonus, the reward (permission to cultivate, and
   any Heaven's Favour), and whether you may begin now (`HeavenAltarMenu`, `HeavenAltarScreen`).
3. **Sneak and right-click it with empty hands** to begin. The offerings rise as smoke and are taken, whatever happens.
4. **Kneel still for fifteen seconds.** Turning your head is fine; moving a third of a block (being knocked back too),
   leaving the game, dying or losing the altar breaks the ritual, and the offering is gone.
5. The heavens answer: **permission to cultivate** (and a full Mid steps straight into Late), or **silence**, and no new ritual until
   the next dawn.

**Offerings** are valued as cultivators value things (`TalkSystem.worth`, in Low spirit stones: a Mid stone is 9, a High
81, a Supreme 729, an Immortal 6,561; herbs, pills and fruit by their age and grade; ordinary items nothing):

| Offering | Worth | Reward | Base chance |
|---|---|---|---|
| Unworthy | under 9 | counts as no offering | 0.5% (2% at most) |
| Proper | 9 - 80 | permission to cultivate | 40% |
| Generous | 81 - 728 | permission + Heaven's Favour I | 55% |
| Lavish | 729 - 6,560 | permission + Heaven's Favour II | 70% |
| Heavenly | 6,561+ | permission + Heaven's Favour III | 80% |

**Heaven's Favour** raises every cultivation bonus (health, damage, speed, armour, the qi pool and its gathering) and
cultivation speed by 5% a step, for good; the cultivation menu shows it.

**The altar** adds up to +30% and **height** up to +15% (a point for every 10 blocks above sea level); the chance never
passes 95%. The altar is judged freely, by what is built round the Heaven Altar block (`HeavenAltar#judge`), and must see
open sky:

| What | Points |
|---|---|
| A raised platform it stands in the middle of: 3x3 / 5x5 / 7x7 / 9x9 | 2 / 5 / 8 / 10 |
| Levels (terraces) stepping down from it (square or round, up to 3) | 3 each |
| Noble stone in the platform (polished, carved, tiled or bricked stone, quartz, jade, calcite, precious blocks) | up to 6 |
| Pillars 3 blocks tall on the platform | 1 each, up to 4 |
| Lit candles, lit fires, lanterns | 1 each, up to 5 |
| Treasures on Spirit Pedestals | 2 each, up to 4 |

Humble (0-9 points) +0%, Modest (10-19) +10%, Grand (20-29) +20%, Magnificent (30+) +30%. Code: `HeavenRitual`,
`HeavenAltar`, `HeavenAltarBlock(Entity)`; the gate is `PlayerCultivation#needsHeavensLeave`.

## Refining medicine and qi surges

- **Unrefined qi.** Cultivation Fruit and Cultivation Pills no longer give cultivation at once: their qi goes into an
  unrefined pool (a pale stretch past the menu's cultivation bar). Meditating refines it at 2x the meditation rate, on top
  of the meditation itself (`REFINE_RATE`). Nothing is refined at a bottleneck, so nothing is lost there either.
- **Medicinal toxicity.** Every fruit or Cultivation Pill makes the next one 25% weaker (down to 10%), fading by one dose
  every 10 minutes. Shown in the menu and on pill and fruit tooltips.
- **Qi surges.** Nothing sits on screen while you meditate. About a minute in, and every 50-80 seconds after, qi surges:
  a chime, and a short minigame appears round the crosshair (or, in the Inner Realm, on the island). Play it well for
  **Qi Harmony**: meditation (and refining) x1.5, x2 after two in a row, for 2 minutes. Fail or ignore it and it just passes.
  All screen games use **R** (Circulate Qi); three wrong taps in the Circuit or the Elements is a **qi deviation** (a
  quarter of your qi, Nausea, a little damage, and the meditation ends).
  - **Small Heavenly Circuit:** a bead of qi circles a ring of acupoints; tap as it meets each lit point, all the way round.
    More points and a faster bead at higher realms (6 points / 4 s at Qi Refining, up to 10 / 2 s).
  - **Five Elements:** the cycle (wood, fire, earth, metal, water) rings the crosshair; elements flash in the centre. Tap
    when the element the current one generates appears, five times round. Faster flashes at higher realms.
  - **Breath rhythm:** a ring swells and shrinks; hold R as it swells, let go as it shrinks, three breaths, 70% in rhythm.
  - Code: `QiSurges.java` (timing, the Inner Realm games, `FIRST_SURGE`, `INTERVAL_*`), `client/QiSurgeHud.java` (the
    screen games), `MeditationManager#harmony` / `#onCirculation` (`CIRCULATION_BONUS`, `CIRCULATION_LASTS`, `DEVIATION_*`).

## Methods: how you cultivate

The methods overhaul (the user's design, 2026-10-31, built in phases; phase 1 is the core). **A method is how you cultivate,
and without one you can't cultivate at all**: one may awaken to Qi Refining Early, but meditation gathers nothing on a path with
no method. What used to be called methods splits in two: the **method** (how a path gathers) and the **Arts** (the spells and
passives the scriptures teach).
- **Volumes.** A method comes in volumes, **one a realm**, and a path gathers only in a realm whose volume it holds
  (`HeavenMethods#canGain`, `GhostMethods#canGain`, `DemonPath#canGain`). Without one it gathers nothing: meditation, a
  teacher's guidance and the refining of pill and fruit qi all stop (the qi waits unrefined), told once a login and again in
  each new realm ("You hold no Qi Circulation volume for Core Formation..."), and the Cultivation tab's card says
  "no method: gathers nothing". Since 2026-11-16 nothing settles: an art is understood as far as its path's stage at once
  (Methods from manuals, at the end).
- **Breakthroughs don't wait on a method** on the heaven and ghost paths: without the next realm's volume you may still break
  through, and then gather nothing there until you find one (the Cultivation tab says so in grey at Grand Perfection). Only the
  Laws still hold a breakthrough, past True Immortal. **The Demon Path can't break through without its race's blood** of the
  realm ahead: the blood is its gate and its volume both.
- **Each path's orthodox method** (phase 1's only one; the others below):
  - the heaven path's **Qi Circulation**: its volumes come from its own Method Manuals, one a realm, and from steles and
    teachers (`HeavenMethods#hasVolume`; until 2026-11-16 the scriptures carried them). A heaven scripture is an **Art** now,
    taught by an Art Manual; Circulation runs by your roots' elements' share of the qi where you sit, whatever Art you know
    (since 2026-11-23; by the Art you practised before: The rate, below);
  - the ghost path's **Netherworld Breathing**: its volumes come from its own Method Manuals the same way
    (`GhostMethods#hasVolume`); the ghost foundations are Arts, taught by Art Manuals (the Netherworld Scripture);
  - the Demon Path's **Bloodline Purification**: its blood (above).
- **Four Axis** has no volume of any method: **the four axes are everyone's method there** (`FourAxis#fillBars`). Meditation
  gathers nothing at Four Axis on any path; each Four Axis stage's bar is how far its axis is filled, on every path that stands
  there (one shared set of axes: a lower path rides those its higher one completed), so the bar is full when the axis is
  complete and its tribulation waits as before. A stele carved at Four Axis teaches volumes up to Heavenly Being.
- **A first method on every path, guaranteed:** any living cultivator teaches one of the living **the basics** (a talk topic,
  "I have no method. Will you teach me the basics?"): Qi Circulation's Qi Refining volume, and, to one who knows no heaven
  scripture, the Qi Refining scripture of its own element (or the first element the learner's roots can read), free, no day's
  guidance spent (`TalkSystem#teachBasics`). The dead are taught **Netherworld Breathing**'s first volume and its art as they
  die (`GhostMethods#teachTheDead`; a world saved before, when the dead began the ghost path with none, is taught it at its next
  meditation on ghostly qi). A demon's blood is its own.
- **Old saves:** a save from before 2026-11-16 is given, once, the Qi Circulation and Netherworld Breathing volumes its known
  scriptures and foundations carried then (the `ManualsModel` mark), and its blood is read as before. A cultivator who climbed
  with no scripture under the old rules (at three quarters' pace) gathers nothing until it finds a volume of its realm.

**Terminology** (phase 2, the user's ask): in the game the spells are now **arts** (the Arts tab, the art wheel, "New art: ...",
the Codex's "Methods and Arts"); scriptures and foundations teach arts (since 2026-11-16 they carry no volumes), and "method" means
only how a path cultivates. This README and the code (`Spell`, `Spells`, `spellCooldowns`) still say spells in places: the same things.

### More methods, switching, manuals and formations (phase 2)

- **One method a path at a time** (`CultivationMethod`, `CultivationMethods`): its orthodox one, or another it knows, chosen on
  the Methods tab (each path's page lists the methods known, the one practised first and marked Practising, a Practise button
  on the others; the Demon Path has a page of its own, with its taint and its territory). A switch takes a second click to
  confirm, and **re-lays the path's foundation**: the path falls to its realm's Early, its cultivation in the realm lost, never
  the realm (`CultivationMethods#restart`: the user's rule). Free at Four Axis (the axes are the method there) and before a path
  begins; going on into the next realm with the same method is free. Saved a path (`PlayerCultivation#practising`), with each
  manual's reach (`#methodReach`). `CultivationMethods#whyNoGain` says why meditation gathers nothing (no volume, a method of its
  own way, Turtle Breath out of seclusion, Territorial Dominion out of its territory).
- **Talent acts on years** (`Lifespan#seclusionYears`): talent divides a gain's years by the method's weight, the whole
  (`FULL`), its square root (`HALF`) or not at all (`NONE`), and each method costs its own share of them
  (`CultivationMethod#yearsFactor`). A gain won a method's own way (`CultivationMethods#grant`: a rite, a strike, a body's yin, a
  phial, a core) costs years too, with no pace to price nor aid to save them (`Lifespan#methodYears`).

| Method | Path | Realms | Talent | Years | How it gathers |
|---|---|---|---|---|---|
| Qi Circulation | heaven | QR..TI | full | x1 | meditation; its volumes in the scriptures |
| Heaven-Petitioning Rites | heaven | QR..HB | none | x1/16 | a rite at a Heaven Altar: a quarter of the stage |
| Turtle Breath | heaven | FB..SV | full | x1/3, no aid's saving | meditation in deep seclusion, at half the pace |
| Thunder Tempering | heaven | CF..TI | half | x1/12 | lightning called down on oneself (Heavenly Thunder Body only) |
| Netherworld Breathing | ghost | QR..TI | full | x1 | meditation; its volumes in the foundations |
| Corpse Yin Refining | ghost | QR..HB | half | x1/12 | a body's yin drawn out, once a body |
| Bloodline Purification | demon | QR..TI | full | x1 | meditation; cleanses the blood's taint |
| Kin Blood Hoarding | demon | QR..SV | half | x1/12 | phials of its own race's blood drunk |
| Core Devouring | demon | FB..EN | half | x1/12 | demon cores eaten |
| Territorial Dominion | demon | QR..CF | half | x1/3 | meditation in a territory marked in its blood, x1.5 |

- **Heaven-Petitioning Rites** (`HeavenRites`; `HeavenRitual`'s rite): made as the Ritual to the Heavens is (offerings, a sneaking
  empty hand, kneeling still), once the heavens' leave is had: only at dawn (22,800 to 1,200), on a full moon's night or in a
  thunderstorm; one rite an altar a day (`HeavenAltarBlockEntity#riteDay`), granted or not; the offering weighed down nine times
  a realm (a Proper one is 9 Low stones' worth at Qi Refining, 59,049 at Heavenly Being); the chance x1.5 at the most righteous
  to x0.5 at the most devilish (at most 95 in a hundred). Granted, a quarter of the stage; refused, a lightning rebuke (30% of
  one's health, never a death). Granting the leave teaches its Qi Refining volume (`MSG_RITES_TAUGHT`).
- **Turtle Breath** (`TurtleBreath`): only in the Inner Realm, or where no sky light reaches the eyes and a solid block closes
  round within 6 blocks above and on all four sides. Half Qi Circulation's pace (`CultivationMethods#TURTLE_PACE`), a third of
  the years, and only denser qi saves more: mats, pedestals, clothes, a stone in hand and the Inner Realm still speed it but
  save it nothing (`MeditationManager`).
- **Thunder Tempering** (`ThunderTempering`): the Heavenly Thunder Body's, known from birth, chosen only if it will. Meditating
  under the open sky, a visual bolt strikes it every 30 s (every 10 s in a thunderstorm) for 15% of its max health (a strike
  that finds it weaker kills it), each worth 60 s of its plain meditation (x1.5 in a storm).
- **Corpse Yin Refining** (`CorpseYin`, `Corpses#use`): an empty hand to a body, once a body (`CorpseBlockEntity#yinDrawn`):
  15% of the ghost path's stage for a body of its realm, x2 a realm above and /2 a realm below, at most 50%; rotting x0.6, bones
  x0.25, a mortal's 2%. Its price: alignment -3, yin corruption +0.08 for the living, and the dead's sect (`CorpseBlockEntity`
  remembers it) within 32 blocks turns hostile on whoever it sees drain its dead.
- **Kin Blood Hoarding** (`DemonBlood#hoards`, `#kinShare`): its own race's blood, even blood held already, is 20% of the Demon
  Path's stage, x2 a realm above, /2 below, at most 75%, besides any awakening.
- **Core Devouring** (`DemonCoreItem#devour`): a core eaten is 15% of the stage, x2 a realm above, /2 below, at most 60%. A core
  of another element than the race's adds 0.04 taint (`DemonState#taint`, at most 0.6): every Demon Path gain is that share
  smaller, until Bloodline Purification's meditation cleanses it (0.5 a whole stage gathered: `DemonPath#cleanse`).
- **Territorial Dominion** (`Territories`): Mark Territory on the Demon Path page pours out a phial of its own race's blood (none
  needed in creative) and marks 24 blocks round where it stands (`DemonState#territory`; one a cultivator). Meditating within
  it gathers x1.5 for a third of the years, outside it nothing; every 4 minutes of meditation there a challenger comes, a wild
  beast of its rank at the edge, hunting it. Dying within it, or leaving it while a challenger lives, loses the territory.
- **Method Manuals** (`MethodManualItem`, `method_manual`): a method and the realm it is written to (its NBT). Read, it teaches
  the volumes from the method's first realm up to that one (`CultivationMethods#learn`); a Demon Path manual its whole method
  (the blood is the volume) and only to one with a demon core; the dead can't take up the heaven path's; never Thunder
  Tempering. Kept in sect chests (`SectPiece`, `MethodManualItem#kept`): a library one in five, a master's hall one in three
  (35%); demon clans keep Kin Blood, Core Devouring and Territorial Dominion, devilish sects Corpse Yin and Turtle Breath, the
  rest the Rites and Turtle Breath; the lower realms' sects up to Heavenly Being (Core Formation until 2026-11-16), the Upper
  Realm's Core Formation to Sacred Vessel, the Great Void's Holy Lands and Demon Palaces Heavenly Being to Entering Nirvana (since
  the same evening), the Immortal Realm's sects Entering Nirvana to True Immortal (since 2026-11-17; `MethodManualItem.World`), each
  within the method's own realms. The creative tab has one of each at its last realm.
- **Gathering formations** (`GatheringFormations`, `GatheringFormationBlock`, `GatheringFormationBlockEntity`): six blocks,
  `<low|mid|high>_<qi|yin>_gathering_formation`, x1.25 / x1.5 / x2 within 8 / 12 / 16 blocks while lit (a lit orb risen over its
  array, motes drawn in). Fed spirit stones by hand (one; sneaking, the stack): a Low stone burns 10 minutes in a Low one, a Mid
  9 in a Mid, a High 9 in a High. Only Qi Circulation (Qi kind) and Netherworld Breathing (Yin kind) gather by them, the best
  one reaching the cultivator's body counting (in the Inner Realm, the body's). **They speed the gain only**: the years it
  costs stay as they were. Recipes: a Low one from jade (yin jade), an amethyst shard, three Low stones and copper ingots
  (polished blackstone); a Mid from a Low, two Mid stones, an amethyst block, jade and gold (iron) ingots; a High from a Mid,
  two High stones, a diamond, jade stone (yin jade blocks) and gold (iron) blocks.
- **The talent retune** (scratchpad `reach.ps1`): the user's lines of 2026-10-27 hold. Qi Circulation is untouched: a Low
  talent with everything still ends in Core Formation's Grand Perfection, and a red mat in the Inner Realm still takes a High
  talent to Void Shattering, a Supreme to Sacred Vessel, an Immortal to True Immortal. A formation saving years as well would
  have taken that Low talent to Dao Integration, and Turtle Breath's third on top of every aid to Void Shattering, so the
  formations only speed and Turtle Breath's third is its own. With Longevity Pills' years: the rites take a Low or Mid talent
  into Heavenly Being's Grand Perfection; the half-weight ways a Low talent to the end of Nascent Soul, a Mid into Dao
  Integration, a High into Sacred Vessel, a Supreme into Entering Nirvana; a territory carries a Low demon through Core
  Formation and on to Heavenly Being; Turtle Breath alone a Mid into Core Formation's Grand Perfection, a High to Sacred
  Vessel; Thunder Tempering its Immortal-grade body to True Immortal.

Tests: `MethodsPhaseTwoGameTests`.

### The shrines and the methods of others (phase 3)

| Method | Path | Realms | Talent | Years | How it gathers |
|---|---|---|---|---|---|
| Five Elements Cycling | heaven | QR..EN | half | x1/12 | the five elements taken in as offerings, in the order each gives rise to the next |
| Incense and Faith | heaven | FB..TI | none | x1/16 | prayer at one's shrines (a jade statue) |
| Spirit Beast Bond | heaven | CF..TI | half | x1/12 | a demon beast bound: cores fed it, foes it slays |
| Ancestral Incense | ghost | QR..TI | none | x1/16 | prayer and incense at one's ancestral tablets |
| Haunting | ghost | QR..NS | none | x1/16 | the living's villages frightened by night |
| Soul River Feast | ghost | FB..SV | none | x1/16 | souls seized as they drift past on the Soul River |
| Court of the Dead | ghost | CF..TI | half | x1/12 | a ghost palace held, its retainers' tribute |
| Beast Deity Worship | demon | CF..TI | none | x1/16 | mortals' prayer at one's idol (its volume the blood) |

- **Five Elements Cycling** (`FiveElementsCycling`; remade 2026-11-01, the user's "it feels like qi circulation but with a
  minigame": it was meditation whose surges were all the Five Elements game, x1 to x2 by the cycles answered). Now a resource
  way that gathers nothing by meditation: an offering sneak-used into the air (`UseItemCallback`, `FiveElementsCycling#use`; the
  client only sends it on) is taken in as the next link of the generating cycle wood > fire > earth > metal > water > wood,
  beginning anywhere. Offerings (`#element`): saplings, logs, sticks and the living world's herbs (`GinsengItem`, not the
  Netherworld's two); blaze powder and rods, coal, charcoal, fire charges, magma cream; clay balls, bricks, dirt; iron, gold and
  copper ingots, iron and gold nuggets; a water bucket (an empty bucket left), prismarine shards and crystals, snowballs; a demon
  core of one of the five. Their realm (`#grade`): mortal things QR; herbs by `GinsengItem#grade` (FB, CF from 100 years, NS from
  500, HB from 1,000, DI from 5,000; the rarer kinds a realm higher); cores their own. The fifth closes the cycle: each link 0.1 of the stage x2 per realm its grade stands above the
  heaven realm (at most x4), /2 per realm below (`#worth`), granted together (`CultivationMethods#grant`, its years a twelfth
  at half weight); then `REST` 2,400 ticks the five circle the body (dust in their colours) and offerings are refused. Out of
  order: a deviation (the cycle lost, 5% of the stage, meditation's qi loss, nausea and blow); the same element twice only
  refused; refused too with the stage full (`PlayerCultivation#isStalled`). Practising it, an offering's tooltip names its
  element and realm (client `FiveElementsTooltip`). Not saved: a logout loses the cycle. The Five Elements surge game stays one
  of every meditator's screen games (its elements drawn as the Codex's element icons: a sapling, blaze powder, dirt, iron, a
  water bucket in `QiSurgeHud`).
- **The shrines** (`Shrines`, `ShrineBlock`, `ShrineBlockEntity`; `shrine` block, `incense` item): its placer its owner, its look
  (`kind` heaven/ghost/demon) by the method the placer practises (else knows). Every 600 ticks the villagers within 12 add 1 faith
  each and cultivator NPCs 2^realm (mortals 1; an idol only mortals'), times the devotion (x0.25 to x1.5); others' incense 4 x
  2^realm (the owner's own nothing). Every 1,200 ticks the faith flows to the owner, online and practising the shrine's method with
  its volume: 0.004 of the stage a faith, halved a realm, at most a quarter of the stage a flow (`CultivationMethods#grant`);
  at most 4,000 laid up. A request once a game day (bread, wheat, honey, iron, candles, gold; candles, paper, gold nuggets, bone meal,
  soul torches; beef, pork, mutton, bones, rabbit hide): brought, devotion +0.25 and 40 faith; unanswered at the next, devotion
  -0.25. Broken by another (or blown up): the owner loses a quarter of its health, told who. Recipes: a shrine from a candle, two
  jade, a gold ingot and three smooth stone; four incense from two sticks and sugar.
- **Spirit Beast Bond** (`SpiritBonds`; `DemonBeast` is an `OwnableEntity` now): a wild beast at a quarter of its health or less, of
  no higher rank, no elder/primordial/Chaos Fiend, bound with an empty hand (one at a time: `PlayerCultivation#spiritBeast`). Bound
  it follows (within 6, teleporting from past 24), takes on its owner's attacker or target, never hunts or harms its owner, never
  despawns. A core fed: 0.15 x2/realm of the core against the owner (at most 0.6) and a stage of growth if the core is of its rank
  or above (to the owner's rank, past its kind boundless). Its kills: 0.05 x2/realm of the slain (at most 0.3). Dead: the owner's
  heaven path re-laid at the realm's Early (`CultivationMethods#restart`), online or not.
  **Ridden** (2026-11-10, the user's "Build as designed"): the owner's empty main hand on it mounts it (`SpiritBonds#mount`; sneak gets
  off, vanilla) if it is at least `MOUNT_WIDTH` 0.9 wide at its size now (`DemonBeast#bearsARider`: kind width x `scale`, a twelfth
  larger a stage, so the wolf from 4 stages above its kind's least, the fox 2, viper 2, hawk and monkey 6); never a soul, one of the
  dead, or a possessed beast. `DemonBeast#getControllingPassenger` = its rider (a soul possessing it as before, SoulMobMixin); its
  mind is silent while ridden (`SoulMobMixin` cancels `serverAiStep`, `tendRidden` drops its target). The rider's client moves it
  (`travel`): on the ground as a horse (`getRiddenInput` half sideways, a quarter back; `getRiddenSpeed` its MOVEMENT_SPEED, a water
  beast's 0.1 on land; Space hops in `tickRidden`; vanilla gives a player-steered mount step height 1); in water `swimRidden` along
  the top (half under; pace x0.04 swimmer, x0.12 amphibious, x0.05 land beast); a FLYING kind off the ground or climbing flies
  (`flyRidden`: `SoulProjection#flightWish`/`#flightVelocity` at `SpiritBonds#flightPace` = kind speed x2 x(1 + 0.02/stage grown),
  a roc 0.6 a tick) unless the server says it's grounded (`DATA_GROUNDED`, `SpiritBonds#groundedFor` each half second: weighed down,
  a carrying way, a secret realm one doesn't fly freely in); a flier's wings hold it up (`setNoGravity`) so dedicated servers don't
  kick its rider for floating. The rider sits on `DemonBeast#seat` by build; one teleported more than `TORN_AWAY` 16 off is let go
  rather than dragged back (`positionRider`). The rider's jump is read through `mixin/LivingEntityAccessor`.
  **Fighting from the saddle** (2026-11-13, the user's "Build as designed"; `SaddleStrikes`): the Saddle Strike key (B,
  `ModKeybinds#SADDLE_STRIKE`; the client sends C2S `saddle_strike` only while it rides a beast whose rider it is and no strike is
  carrying it) has the owner's ridden beast strike what they look at (`#lookedAt`: their sight from `directionFromRotation(xRot, yRot)`
  short of the first collider, `AIM_SLACK` 0.6 wide, the nearest within the move's reach, never the rider, a fellow passenger, anyone
  `HeavenSpells#spared` by the rider, a spectator, invulnerable, a soul or one of the dead). Its move by signature (`#moveOf`): CHARGE /
  SPARK_CHARGE / STUN_CHARGE a charge (reach 14, pace 0.55 + 0.03/rank to 1.2, 40 ticks: x1.6, knockback 1.6, the spark's and the
  stun's effects), POUNCE a leap (9 x grown; the wild leap: x1.7, Slowness), ICE_SLAM / POUND a slam (the wild radius round it; held 14,
  down at 12: x1.3, frost or the heave, on all it may strike), BREATH 30 ticks of fire (6 x grown; x0.6 every 6, alight 3 s, a cone at
  the target), COIL (2; held 60: slowed, kept before its jaws, x0.7 every 12), SWOOP / DIVE a dive (24 x grown; pace flight pace x1.6
  in 0.8..2.0, 40 ticks: x1.4 / x1.8 and the roc's gust), THROW / WATER_JET a shot (16 / 20; `BeastShot#fromSaddle` may strike another
  beast, never its own or its rider), the rest (PACK, VENOM, DRAG, SHELL) a lunging bite (2.5, 8 ticks at 0.45: `doHurtTarget`, its
  venom or drag in it). Strength `DemonBeastGoals#attack`; spent at once for `DemonBeastGoals#restAfter` (the wild rests, now one table
  both use; a bite 20), refused with the time left. The server keeps the strike (`DemonBeast#saddleStrike`, ticked in `aiStep`, judging
  contact with the target from the client-reported position) and tells the rider's client (S2C `saddle_lunge`, 0 ticks: over) to carry
  the beast (`DemonBeast#lunge`/`#carried` in `travel`: the charge's and bite's rush, the pounce's leap, the dive at the target, never
  climbing where it can't fly with its rider; the rest held still), its rider's keys set aside meanwhile. Ridden it still takes up no
  fight of its own. Codex "Spirit Beast Bond". Tests `MountGameTests`.
- **Court of the Dead** (`CourtOfTheDead`; `GhostPalaces#claim`/`#heldBy`/`#kingOf`): a player Ghost King practising it stands within
  4 of an empty throne for 5 s: claimed; the palace's retainers are its allies (`GhostCultivatorNpc#isAlly`), their grudge dropped.
  Every 60 s within its palace, each living retainer pays max(0.0025, 0.02 x 2^(its realm - the king's)). No longer a king: the
  throne is given up.
- **Soul River Feast** (`SoulRiverFeast`; C2S `seize_soul` from the Circulate key on the river): a soul every 120 ticks, 6 to 9 blocks
  ahead near the traveller's line (lasting 100, its particles the feaster's alone), of the path's realm minus 3 (30%), 2 (30%), 1 (25%),
  0 (10%) or plus 1 (5%). Seized within 4.5: 0.05 x2/realm (at most 0.5); one above fights back: 20% of its health (ghostly), half the time it escapes,
  one in four a memory taken (since 2026-11-16 a quarter of the ghost path's stage is gone, to gather again; before, a foundation
  lost its top layer).
- **Haunting** (`Haunting`): the common dead practising it may take the Soul River down and portals (`Haunting#crosses`; SoulRiver,
  SoulEntityMixin) and come out where they died (else the world's spawn); at dawn a ruled ghost in a living world is sent back to the
  Ghost Gate. By night every 200 ticks, villagers within 12 not frightened in the last 1,200 panic: 0.02 of the stage each, halved a
  realm. Each village square (64 blocks; `Haunting.Villages`, saved) counts frights, halving every 12,000 ticks: past 20 an exorcist
  comes (a rogue two stages over the ghost, a Peach Wood Sword, tag `dth_exorcist`; one a day), whose rite burns a haunting ghost
  within 24 for 10% of its health every 2 s; past 60, one fright in four drives a villager away for good.
- **Beast Deity Worship**: the shrine as an idol; only mortal villagers and mortal NPCs count; its volume the blood, as every demon
  method's.
- Manuals (`MethodManualItem#kinds`): righteous sects the rites, Turtle Breath, Five Elements Cycling, Incense and Faith, Spirit
  Beast Bond; neutral the same but Ancestral Incense for Incense and Faith; devilish Corpse Yin, Turtle Breath, Haunting, the Soul
  River Feast, Court of the Dead, Ancestral Incense; demon clans kin blood, cores, territory, Beast Deity Worship. The dead may read
  a manual (`Incorporeal#mayUse`).

Tests: `MethodsPhaseThreeGameTests`.

### The ways of one realm, and of a few (phase 4)

| Method | Path | Realms | Talent | Years | How it gathers |
|---|---|---|---|---|---|
| Heart Demon Tempering | heaven | NS | none | x1/16 | the heart demon, called up again and again in the Inner Realm |
| Dao Field Attunement | heaven | DI | half | x1/4 | meditation in the Great Void's Dao field of the stage |
| Rift Walking | heaven | VS | half | x1/12 | Void Breaches climbed, gap storms' bolts borne |
| Vessel Nurturing | heaven | SV | half | x1/12 | qi poured into a Sacred Vessel and drawn back |
| Nirvana Rebirth | heaven | EN | none | x1/16 | a death on the Shore of Nirvana, risen from |
| Immortal Essence Refining | heaven | TI | full | x1/2 | meditation in the Immortal Realm burning immortal essence |
| Yellow Springs Immersion | ghost | NS..HB | half | x1/4 | soaking in the Yellow Springs' waters |
| Judgement Hall Service | ghost | HB..DI | half | x1/12 | wandering ghosts led to the Wheel of Reincarnation |
| Rift Haunting | ghost | VS | none | x1/16 | souls seized as they slip out of space's rifts |
| Soul Furnace Refining | ghost | EN | half | x1/12 | meditation in one's own ghost fire |
| Ten Thousand Ghosts Union | ghost | TI | half | x1/12 | ghosts slain by one's hand taken in (devilish) |
| Ancestral Communion | demon | NS..HB | half | x1/4 | meditation among the primeval dragon's bones |
| Bloodline Nirvana | demon | EN | none | x1/16 | one's race's blood of EN+ drunk, the blood remade or burnt |
| Primordial Return | demon | TI | half | x1/4 | meditation near a living primordial beast |

- **The places' meditations** (`MethodGrounds`, by where the body sits: `InnerRealm#bodyPos`): Dao Field Attunement in its stage's field
  (`QiElement#daoField`: Early wood, Mid fire, Late earth, GP metal or water), x2 a scripture in no element's lands; Ancestral Communion in
  the Primeval Beast Graveyard (`SecretRealm#at`) with 4 bone blocks within 8, x3 Purification's pace (open 20 minutes in 6 years);
  Primordial Return within 48 of a living `PrimordialBeast`, x2; Immortal Essence Refining in immortal qi (`ModDimensions#hasImmortalQi`),
  burning a 60th of the essence pool a second (`MethodGrounds#burn`; what there is of it) for x2, nothing with none. Elsewhere
  `CultivationMethods#whyNoGain` says why. (`ImmortalEssence` now fills by the body's world too: turned inward in the Immortal Realm it
  leaked before.)
- **Heart Demon Tempering** (`HeartDemonTempering`, `QiSurges`): inside the Inner Realm every surge is the heart demon, first at 400 ticks,
  then every 400 to 600, no cooldown; slain 0.1 of the stage (no bonus seconds), a defeat 0.1 lost (`CultivationMethods#lose`) on top of
  the usual.
- **Rift Walking** (`RiftWalking`): `VoidBreach#arrive` 0.1; each `SpatialStorms` bolt lived through 0.05.
- **Vessel Nurturing** (`VesselNurturing`; `SacredVesselItem#use` sneaking): half the heaven qi pool for 0.1, a 600-tick item cooldown, 1
  in 20 the vessel shrinks away (not in creative).
- **Nirvana Rebirth** (`NirvanaRebirth`, ALLOW_DEATH after spars and clones): on `SHORE_OF_NIRVANA`, not the void, /kill, old age or under
  a tribulation: 3 in 4 risen whole (health, effects, fire) with 0.5; else the death goes ahead.
- **Yellow Springs Immersion** (`YellowSpringsImmersion`, each second from `NetherworldManager#second`): in water in `YELLOW_SPRINGS`,
  0.0025 of the stage a second at NS, / 1.6 a realm past it (quietly: `CultivationMethods#grant(.., false)`); each full minute 1 in 10
  `SoulRiverFeast#forgetMemory`.
- **Judgement Hall Service** (`JudgementHallService`; `CultivatorNpc#mobInteract` sneaking, `EscortedGoal`): a wandering
  `GhostCultivatorNpc` led (2 at once; again lets it go), walking after its guide within 16 and drifting (teleporting) after it past 16;
  within 8 of a `WHEEL_OF_REINCARNATION` it is discarded, 0.08 of the stage. Past 48, another world, or the guide gone: let go.
- **Rift Haunting** (`RiftHaunting`; C2S `seize_soul` now sent on any Circulate press outside a surge, routed by the river): within 8 of a
  `SPATIAL_RIFT`/`YELLOW_SPRINGS_RIFT` block or a `SpatialTearEntity`, a soul every 400 ticks drifting off the rift (lasting 200), rolled
  and fought as the Feast's (`SoulRiverFeast#take` with its method) at half the Feast's worth.
- **Soul Furnace Refining** (`SoulFurnace`, `MeditationManager#ghostMethods`): its gain replaces the yin drawn, second n of the meditation
  0.002 x (1 + n/30) of the stage (n no further than 95 s, where the harm tops out: `SoulFurnace#HOTTEST`), the harm 1% + 0.2% x n of max
  health a second (at most 20%), taken straight off health so the meditation
  goes on (not in creative); out of health it breaks: the meditation stopped, the stage's cultivation lost, a ghost dispersed, the living
  killed (ghostly harm).
- **Ten Thousand Ghosts Union** (`TenThousandGhosts`, AFTER_DEATH): a `HungryGhost` 0.004, a `GhostCultivatorNpc` 0.02 x2 per realm above
  the path's minus 5 (at most 0.5); alignment -2 each.
- **Bloodline Nirvana** (`BloodlineNirvana`, `DemonBlood#judge`/`#drink`): own-race blood of EN+ is drunk even when held; 7 in 10 the taint
  cleared and 0.5 of the stage, else the stage's cultivation lost and 40% of max health (magic).
- **Devilish NPCs drain bodies** (`CorpseYin.DrainGoal`, `Corpses#lyingNear`): a devilish cultivator with no target looks every 2 s for a
  fresh or rotting body within 16 whose yin is undrawn (not its own sect's), walks to it and draws for 60 of its goal's ticks (some 6 s: a
  mob's goals tick every other tick), soul particles streaming, the body marked drawn.
- Manuals: `MethodManualItem#kept` takes only methods whose first realm the world's manuals reach (lower to HB since 2026-11-16, CF before; Upper to SV; the Great Void to EN
  since the same evening, and there only those reaching HB; the Immortal Realm to TI since 2026-11-17, there only those reaching EN); the EN ways come from the Great Void's
  and the Immortal Realm's sects (since then) and `MethodManualItem#ancient`, the TI ways from the Immortal Realm's sects and `#ancient`: the Fallen Holy Land's vaults
  (35% each) and the Fallen Immortal's Tomb's halls (8% each).
  Righteous sects add Heart Demon Tempering, Dao Field Attunement, Vessel Nurturing and Judgement Hall Service; neutral Heart Demon
  Tempering, Dao Field Attunement, Rift Walking, Yellow Springs Immersion and Judgement Hall Service; devilish Yellow Springs Immersion and
  Rift Haunting; demon clans Ancestral Communion.

Tests: `MethodsPhaseFourGameTests`.

### Herbs, a clone's seclusion, a life borrowed (2026-11-01)

The user's picks from the second brainstorm (methods that gather by doing something no other method does):

| Method | Path | Realms | Talent | Years | How it gathers |
|---|---|---|---|---|---|
| Spirit Herb Refining | heaven | QR..DI | half | x1/12 | herbs eaten for their essence |
| Clone Seclusion | heaven | NS..EN | half | x1/4 | one's clone left meditating, drawn back in |
| Borrowed Life | ghost | NS..VS | half | x1/12 | a living cultivator possessed, its life drawn off |

- **Spirit Herb Refining** (`SpiritHerbRefining`; "absorb cultivation from any herb ... a method for getting more out of herbs really"):
  practised, a herb (`GinsengItem`, every kind, the Netherworld's too) is eaten as food (`GinsengItem#use`, 32 ticks) and its essence
  granted: 0.1 of the stage x2 per realm its grade stands above the heaven realm (at most x4), /2 per realm below. `GinsengItem#grade`
  (shared with Five Elements Cycling's herbs): FB under 100 years, CF from 100, NS from 500, HB from 1,000, DI from 5,000; any but the
  common ginseng/lingzhi/huangjing a realm higher (FA passed over). Then every herb item rests 600 ticks (`ItemCooldowns`). Refused with
  no volume or the stage stalled. Practising it, a herb's tooltip names its realm (client `MethodTooltips`, which also has Five Elements
  Cycling's offering lines).
- **Clone Seclusion** (`CloneSeclusion`): its maker online and practising it, the clone standing unplayed (`Clones#bodyNotPlayed`) sits
  in the lotus pose (`CloneBodyEntity#isSecluding`, a synced flag, not saved; `LotusPose`) and banks each second 0.5 x the stage's own
  gain where the realm's qi is at home (`cultivationPerSecond x qiNeed / required`), at most a whole stage, in the clone tag's `Banked`
  (carried across `Clones#back`). A region ticket (radius 2) holds its chunk while it secludes. Drawn back in (`Clones#absorb`): granted
  (`CloneSeclusion#drawnIn`). Every 6,000 ticks a beast of the maker's heaven rank spawns 12 blocks off, persistent, targeting it (a
  kind whose tier holds the rank; else a rare-tier kind grown to it, `DemonBeast#setBoundlessRank`). Slain (`Clones#onStandInDied`): the
  bank is lost (told). Every tenth banked is told on the action bar; a full stage once in chat.
- **Borrowed Life** (`BorrowedLife`): a soul inhabiting a living cultivator (`Possession#inhabits`, an NPC's or a player's body; Soul
  Projection from NS, possession as ever) with its ghost path practising it draws every 100 ticks 0.012 of the ghost path's stage x2 per
  realm the host's higher rank stands above the ghost realm, /2 below (at most 0.05), the host losing the same share of its own stage on its
  mightier path (heaven or demon, never a stage: `#drain`; an NPC's borrowed record goes back to it as the body is given back). Held for
  1,200 ticks x2 per realm the host stands below (/2 above), 400 to 3,600; then thrown out (`SoulProjection#letGo`): Slowness IV and
  Nausea 5 s, an NPC host's regard at its lowest. What is drawn is granted as the soul leaves the body, however it leaves
  (`Possession#leave` calls `BorrowedLife#left`).
- Manuals: righteous and neutral sects add Spirit Herb Refining and Clone Seclusion (the latter only in the Upper Realm's, first realm
  NS); devilish sects Borrowed Life (Upper Realm's).

Tests: `MethodsHerbsClonesSoulsGameTests`.

## The Body Path (phase 1, 2026-11-01)

The user's ask: "lets begin to expand on body cultivation ... to make it an actually viable method (and you dont need shattered
meridians to practice it either)". Their calls: a separate, fourth path; phase 1 its realms and the body's strength only (no physical
techniques yet); its realms their own names.

| Beside | Body realm | | Beside | Body realm |
|---|---|---|---|---|
| Qi Refining | Copper Skin | | Dao Integration | Diamond Heart |
| Foundation Building | Iron Flesh | | Void Shattering | Star-Forged Body |
| Core Formation | Steel Sinew | | Sacred Vessel | Heaven-Bone Body |
| Nascent Soul | Jade Bone | | Entering Nirvana | Undying Body |
| Heavenly Being | Silver Marrow | | True Immortal | Indestructible Body |
| Four Axis | Golden Blood | | | |

- **State** (`BodyState`, `PlayerCultivation#body`, saved under "Body"): rank (-1 not begun), the stage's tempering, drawn in, in
  tribulation; synced at the end of the sync packet. `TwoPaths.Path.BODY` (added last), `TwoPaths#bodyRank`, `#cultivatesBody`,
  `#drawable`/`#drawnIn`/`#switchPath` with it. `TwoPaths#higherRank` and `#awakens` leave it out: it is no qi path (no pools,
  abilities, arts); possession, tethers and the like go by the qi paths.
- **Begun** (`BodyPath#begin`, C2S `begin_body_path`: the Cultivation tab's path button reads "Begin Body" while `BodyPath#available`,
  the living whose mortal body is at Peak or awakened): at Copper Skin Early, drawn in. Shattered Meridians at Peak begin it by themselves
  (`BodyPath#shatteredBegin`, on join and at Peak in `Tempering#gain`); their old body refining (8 stages) is migrated on load (stage s ->
  rank s, its tempering's share kept). `PlayerCultivation#canTemper` is a mortal below Peak only now.
- **Tempered** (`CultivationMethod#BODY_TEMPERING`, orthodox, QR..TI, full weight, years x1, the body its own volume): drawn in,
  meditation circulates blood (`MeditationManager#bodyPath`, the heaven path's own pace and boosts: `BodyPath#perSecond`, an Ancient
  Holy Body x2; mortals may meditate for it); deeds (`Tempering`, `BodyPath#deed`, each in seconds of that pace): charged hit 0.5, hostile
  kill 5 / other 1 x2^(slain realm - body realm) within x8 (`#killFactor`: cultivators, beasts, players), stone 0.2, ore 3, sprinting 0.1/s,
  harm taken 20 s for the whole health (health lost tick to tick). Years paid as meditation's (`Lifespan#seclude`).
- **Gates**: the Demon Path's: a tribulation at every Grand Perfection and every stage from Jade Bone (`TribulationManager#startBody`,
  `Trial#body`, ordinary harm; success `succeedBody`, failure a stage down, walked out of = failed on join), the lower realms' cap
  (`BodyPath#locked`), the axes at Golden Blood (`FourAxis#fillBars`), Name Your Obsession as every path's. Nothing past TI GP yet.
- **What it gives**: `TwoPaths#body` takes it where `might(rank) x pathShare x BodyPath.BODY (1.5)` beats every other path's; its years
  (`Lifespan#spanRank` = max of the qi paths' and the body's). The Cultivation tab: a bronze card, ladder diamond, status lines
  (`bodyNext`), the panel for mortals on it too; `/cultivation set body <realm> <stage>` and `addcultivation body`.
- Not yet (later phases): more body methods (baths, beast blood, weights), NPC body cultivators and sects.

Tests: `BodyPathGameTests`.

### Phase 2: body techniques (2026-11-01)

The user's "Go" to six techniques, a pool of their own (vigor) and unlocks by realm; then "Go" to five for the realms above and the pool
growing with the body. `BodyTechniques`; eleven `Ability` entries at the end of the enum (`IRON_SKIN` .. `GOLDEN_BODY`, `DIAMOND_WILL` ..
`HEAVEN_SHATTERING_FIST`), awakened by the body realm alone (`BodyTechniques#has`: the living, a mortal on the Body Path
too, an exception in `Ability#isUnlocked`), used from the wheel or the Abilities tab (`CultivationManager#toggleAbility` ->
`BodyTechniques#act`).

- **Vigor** (`BodyState#vigor`, saved "Vigor" when short of whole, synced at the end of the sync packet; a bronze thin bar at the top of
  `QiHud`'s stack, right under the health where a mortal has no qi bar): `#maxVigor` 100 at Copper Skin +10 a realm (200 at the
  Indestructible Body). Eating 3% of the pool a food point (`Tempering#onEat` -> `#ate`); rest 1%/s (no blow given or taken for 5 s, not
  sprinting: `#resting`), x3 meditating; none while Blood Frenzy burns. Each technique also leaves 0.1 exhaustion per vigor spent.
- **The techniques** (act cost / cooldown; growth per body realm past the one it awakens at, `#realmsPast`):

| Realm | Technique | Effect | Vigor | Cooldown |
|---|---|---|---|---|
| Copper Skin | Iron Skin | 8 s: blows 40% less (+3%/realm, at most 70%), knockback resistance 1 | 25 | 20 s |
| Iron Flesh | Mountain Stomp | on the ground: foes within 5 (+0.5/realm) blocks take 100% of one's attack damage (`BODY_ART`), knockback 1, Slowness II 3 s | 30 | 8 s |
| Steel Sinew | Ground-Splitting Leap | on the ground: thrown 1.4 (+0.12) forward, 0.8 (+0.04) up; no fall damage till landing; landing shockwave 3 (+0.3) blocks, 60% | 15 | 3 s |
| Jade Bone | Thousand-Pound Fist | the next blow of the hand within 5 s: x3 (+0.25), hurled 2.0 (+0.2) at the tick's end | 20 | 6 s |
| Silver Marrow | Blood Frenzy | switch: blows of the hand and `BODY_ART` +30% (+5%), speed +30%, 6 vigor/s, out at 0 | 6/s | - |
| Golden Blood | Golden Body | 3 s (+0.5 s): every blow (harm with a source entity, or an explosion) refused outright | 40 | 45 s |
| Diamond Heart | Diamond Will | 10 s (+1 s): harmful effects cleared and refused (`#allowEffect`, canBeAffected), knockback resistance 1, no Realm Suppress (`#unshaken` in `RealmSuppressSystem#canBePressed`) | 35 | 40 s |
| Star-Forged Body | Comet Charge | on the ground: thrown along it about 12 (+1) blocks (2.9 x blocks/12 forward, 0.25 up: measured in game); each foe within 1.5 struck once for 150% and thrown aside; safe fall till down | 30 | 10 s |
| Heaven-Bone Body | Rebounding Bones | 6 s (+0.5 s): 50% (+5%, at most 80%) of each blow struck back on its dealer within 32 as `BODY_ART` (never bounced again) | 35 | 30 s |
| Undying Body | Flesh Reborn | heal 30% (+5%) of max health, fire and harmful effects gone, then 50% more over 10 s | 50 | 60 s |
| Indestructible Body | Heaven-Shattering Fist | foes within 16 blocks in a 45-degree half-cone of the look (or within 2.5 before one) take 300%, hurled 2.5; sonic rings along it | 60 | 30 s |

- **Weighed by the body**: `TwoPaths#weighedRank` counts a mortal's Body Path (it read every mortal as -1, so a Golden Blood body was
  pressed as a mortal by any Qi Refining cultivator); `RealmSuppressSystem#rankOf` uses it. NPC address and sect titles keep their own
  mortal checks (no qi to read).
- **Hooks**: `HeavenSpells#incoming` (after the tribulation and Pangu checks) -> `#guard` (Golden Body 0 = warded off, Iron Skin's cut);
  `SoulLivingEntityMixin` -> `#outgoing` (Frenzy, the fist); `CultivationEvents` fall ALLOW_DAMAGE -> `#fallIsSafe` (on a leap till it
  lands: a landing counts only once the server has seen the player off the ground); `#end` on death and logout (Frenzy out, knockback and
  speed modifiers off); cooldowns outlast a logout. Acts show "on" on the wheel while they hold (`#second` turns a stale one off).
- **Damage type** `defying-the-heavens:body_art` (datagen; "was crushed by X's body technique"): not a blow of the hand, so no Sword
  Intent, Ghost Fire, venom or charged-hit tempering follows it.
- Also: the HUD's corner names the Body Path's realm where it stands highest (a mortal's too); the client's reset of the off-by-default
  abilities used an int shift (ability 32 and up wrapped onto the first ones), a long now.

Tests: `BodyTechniquesGameTests`.

### Phase 3: body methods (2026-11-01)

The user's "Go, all four". Four `CultivationMethod`s on the Body Path besides Body Tempering, all from Method Manuals (`MethodManualItem#kinds`:
the bath, weights and spars righteous; all four neutral; blood and weights devilish), half weight, a twelfth of the years, no meditation,
each tempering only while the Body Path is drawn in by it (`BodyPath#practises`, `BodyPath#temperBy`: seconds of the path's own pace
`BodyPath#perSecond` into `CultivationMethods#grant`). Worth by realm everywhere: x2 a realm above the body (at most x4), /2 below (at
least /8).

| Method | Realms | Way |
|---|---|---|
| Medicinal Bath (`MedicinalBath`) | QR..HB | a spirit herb (GinsengItem, not the Netherworld's flowers) used on a water cauldron steeps it (UseBlockCallback): +60 s, at most 600, the strongest herb's grade (`GinsengItem#grade`); standing in it: 2 s of pace a second x worth, a second of the bath spent; in memory only |
| Beast Blood Bathing (`BeastBlood`) | QR..NS | a `DemonBeast`'s death (AFTER_DEATH) spills a pool on the ground for 60 s (at most 64 pools); standing within 1.6 of one: 3 s of pace a second x worth of the richest; not used up |
| Weighted Training (`WeightedTraining`) | QR..NS | each tick's own step (horizontal, plus climbing; not riding, flying, gliding; none past 0.8 a tick) x armour load ((defence + toughness) / 15, at most 2.5; none under 0.2): 0.4 s of pace a block, granted once a second, told every 10 s |
| Hundred Battles (`HundredBattles`) | FB..HB | every blow that lands between spar partners (`Physiques#onHurt`, `SparSystem#areSparring`), given or taken: 4 s x worth (the partner's `fightingRank`: held back, an equal; it read `sustainedRank` before the NPC phase, so a held-back elder counted at its full realm); a spar won (`SparSystem#end`, the rank it fought at taken before it lets go): 60 s x worth |

Also: `BodyPath#deed` (Body Tempering's deeds) only under Body Tempering; `CultivationMethods#refusal` lets a mortal read a Body Path manual
(the Body Path begun), every other still sealed to mortals; the Methods tab has a Body Path page (`CultivationScreen#renderBodyMethods`,
`PAGE_BODY`: where it stands and its methods, Practise on them), where before no body method could be chosen anywhere; a switch's
warning names the body's own realm ("Iron Flesh - Early", it said the qi realm's). Codex page `body_methods`. Tests: `BodyMethodsGameTests`.

### Phase 4: body cultivators and body sects (2026-11-01)

The user's "Go, with body sects". `CultivatorNpc#isBodyCultivator` (synced `DATA_BODY`, saved "Body"; men only, never a ghost, demon or
mortal: `setBodyCultivator` refuses them, `setRace` to a beast clears it): its rank is the Body Path's (capped at `BodyPath#LAST_RANK`),
named so (`rankLabel`, the talk window via `TALK_OPEN`'s last boolean, the consciousness domain's labels, the Sect tab via `sect_info`'s
`body`), its body `BodyPath#BODY` x its realm's in everything (`CultivationStats#applyNpc` might with `wholeBody`: armour, toughness,
footing and speed too, as a Body Path player's share does), Heaven's Leave set (no Ritual to the Heavens). No qi:
`canFlySustainably`, `canSuppressSustainably`, the domain flag, `domainRadius`, `heavenMethod` (so no spells, Art Manuals or teaching), Qi Sense's
inflow and `CorpseYin.DrainGoal` all refuse it; it walks wherever others fly (every flight site already falls back to walking).

| Where | What |
|---|---|
| Rogues | `NpcSpawner#rollsBody`: 1 in `BODY_IN` (5) living men, lower realms and the Upper Realm (after the demon roll); also eggs/commands (`finalizeSpawn`) |
| Body sects | `SectStructure#bodySect(seed)`: 1 in `BodyCultivators#SECT_IN` (6) of the lower/Upper Realm sects of men, by the plan's seed apart from its draws (other sects lay out as before); blueprint "Body", every `SectPiece#body` (saved "Body"); `SectManager#found` sets `Sect#body` (saved), names it `SectNames#body` ("Iron Bone Hall", "Vajra Fist Gate"), `spawnMember` makes every member a body cultivator; `findOpening` matches body to body |
| Chests | library: `chests/body_sect_library` (no scriptures' Art Manuals; herbs for the bath) + 1-2 body manuals always; master's hall: one now and then (`MethodManualItem#keptBody`, `HALL_CHANCE`) |
| Fighting | `BodyCultivators.TechniqueGoal` (priority 2, no flags, like `SpellGoal`): own cooldowns (the players'), a technique every 1.5-3 s: Flesh Reborn < 35 health share, Golden Body struck < 50, Diamond Will harried/pressed, Iron Skin struck, Rebounding Bones struck within 4, Heaven-Shattering Fist foe in sight within 12.8, Comet Charge 6..blocks+2, Leap 5..reach, Stomp 2+ foes or one within 3, Fist within 4, Blood Frenzy after 8 s (15 s, rests 30 s); at the rank it fights at (`fightingRank`: a spar's hold-back) |
| Techniques | `BodyTechniques` takes any `LivingEntity` user (`#user`: the player list, else `NPCS` of those who acted; `forgetGone` each second); `#npcAct` (no vigor; leap scaled to the foe's distance by `LEAP_BLOCKS_PER_FORWARD` 5.5, measured in game; the charge thrown as a player's is for the distance, `COMET_SPEED` per `COMET_BLOCKS`, to 2 blocks past its foe; shatter faces the foe); NPC frenzy timed (`FRENZY`, `NPC_FRENZY_TICKS`); `#guard`/`#outgoing` (a body cultivator's hand blow is its `MOB_ATTACK`)/`#allowEffect`/`#unshaken` (also `RealmSuppressSystem#canBePressed` for anyone)/`#fallIsSafe` (ALLOW_DAMAGE for anyone) all generic |
| Talk | `Regard#BODY_KIN` (+15) to Body Path players; `NpcAddress#knowsTheBody`: address, `TalkSystem#standing`, `isSenior`, spars (`CultivatorNpc#weighs`: hold-back, stronger, begging) by the player's body (`TwoPaths#weighedRank`), where others see a mortal (so a Body Path mortal can spar a body cultivator); "self.body"/"self.body_rogue"/"sect.body" lines; `NpcLines` "chat.body.*" in place of "chat.progress" |
| Goods | `CultivatorNpc#bodyManual` (a body way its path keeps, by UUID, at its realm): sold by elders/rogues (`CultivatorTrades#manualPrice`), dropped as a scripture's Art Manual is (`HEAVEN_SLIP_CHANCE`/`_SECT`); a body sect's exchange sells its ways' manuals (Inner Disciple) instead of spells and another element's method |
| Joining | `SectMembership#refusal`: a body sect takes only Body Path walkers ("join.not_body"), mortals too; `#strength` (titles, too strong, the member list, `SectMissions#rankOf(player, sect)`) by the body in a body sect |
| Possession | a nascent soul in a body cultivator lives it as a mortal at Peak on the Body Path at its rank (`BodyCultivators#asBody`: no qi, its meridians never forced open); given back, its rank is the Body Path's it came to |
| Ascending | a body cultivator can't fly up into the rift at 0, 0: standing under it, it leaps in (`CultivatorGoals.JourneyGoal#ascend`) |

Codex page `body_cultivators`. Tests: `BodyCultivatorsGameTests`.

### Phase 5: the body's way up the worlds (2026-11-01)

The user's "Go, all three parts" (the way up, the ladder past True Immortal, its techniques), part one. A pure Body Path cultivator could
not leave the lower realms: the Spatial Gap is flown, and the Void Breach and the Immortal Gate read only the qi paths
(`TwoPaths#higherRank`).

- **Cloud-Treading Steps** (`Ability#CLOUD_TREADING`, Silver Marrow): a switch, off to begin with (`BodyTechniques#treadOn`, refused
  short of a second's vigor; `#treadOff`). While it is on and neither Qi Flight nor a sword carries the player, `QiFlight#fly` grants
  flight at `BodyTechniques#TREAD_SPEED` (two thirds of Qi Flight's: 5 blocks a second up; `#isOurs` knows it), never where a current
  carries one (the Soul River, a Void Breach, the Immortal Passage). `TREAD_PER_SECOND` (2) vigor a second while actually aloft
  (`QiFlight#treading`: flying this tick), paid in `BodyTechniques#second`; no rest refill aloft (eating still fills it); off when it runs
  dry ("the clouds give way"). Clouds at the feet every 3 ticks, a soft step every 18 while moving. Players only: NPC body cultivators
  still walk, so fliers stay safe from them. The gap's climb from the rift's way in (Y 128) to its crossing (360) is ~46 s; Silver
  Marrow's 140 vigor carries one 70 s (3 a second, as proposed, gave 46.7 s: no margin at all).
- **The gates count the body**: `TwoPaths#travelRank` (the higher of the qi paths' rank and the Body Path's; a ghost's body doesn't
  travel) in `VoidBreach#mayPass`/`#mightFor` (a Diamond Heart rides a breach) and `ImmortalGate#mayPass`/`#carriedShare` (an Undying
  Body passes, the climb's pressure share by its body).
- **Comet Charge tears the void**: from the Star-Forged Body, in the Upper Realm at `VoidBreach#TEAR_Y` (448) and up
  (`VoidBreach#bodyTears`), Comet Charge opens a Void Breach before one (`VoidBreach#open`) in place of the charge, ground or none, for
  the charge's vigor and cooldown.

Codex pages `body_path` (its way up) and `body_techniques`. Tests: `BodyWayUpGameTests`.

### Phase 6: the ladder past the Indestructible Body (2026-11-01)

Part two of "Go, all three parts". `BodyPath#LAST_RANK` is every path's now (`PlayerCultivation#LAST_RANK`, Heavenly Lord's Grand
Perfection); its six new realms have their own names beside the ladder's: the **Earth-Bearing Body** (Earth Immortal), **Sky-Pillar Body**,
**Imperishable Gold Body**, **Primordial Saint Body**, **Chaos-Tempered Body** and the **Body of Heaven and Earth** (Heavenly Lord).

- **Its gates**, as every path's past True Immortal: `BodyPath#heldByLaws` (a realm's Grand Perfection with the Laws short of
  `Laws#needed`: 3, 7, 12, 18, 25, 35; `#lawGateLine` names the realm the body's way through `Laws#gateLine(c, realm, name)`) in
  `#canBreakthrough`, `#tellBottleneck`, `TribulationManager#startBody` and the Cultivation tab (`CultivationScreen#bodyNext`); breakthroughs
  only in the Immortal Realm as before (`BodyPath#locked`), told by `BodyPath#lockLine` in the body's names (it named the qi realm).
- **An immortal body** (`BodyPath#immortal`: the Indestructible Body or past it, one of the living) is an immortal to `Laws#isImmortal`:
  it comprehends the Laws meditating in the Immortal Realm (`MeditationManager`'s mortal branch now calls `Laws#meditate` too) and from Dao
  Fragments, the greater ones from the Imperishable Gold Body (`Laws#greaterOpen`), the Laws page shows for it, and the Five Decays come for it
  (`FiveDecays#decays`): its judgement's strikes by the higher of its qi paths and its body, and a judgement failed costs a stage of the body
  where the body stands highest (`FiveDecays#fall`, package-private now for the tests). `Laws#isQiImmortal` (the old test) keeps what burns
  immortal essence to the qi paths: `LawDomains#unlocked`, `SmallWorlds` (refining a seed, the door), `Ability#SMALL_WORLD`.
- **The Laws' gifts**: Time cuts body techniques' cooldowns as it cuts spells' (`BodyTechniques#cooldown(c, technique)`: 3% a level; the
  Law of Time's lines say so); Life and Death's healing was every player's already (`Laws#healed`).
- **Up the ladder**: Body Tempering goes on past the Indestructible Body as every orthodox way does (`CultivationMethod#spans`: the Laws
  carry them past True Immortal; setting its last realm to Heavenly Lord would break that); vigor 100 + 10 a realm, 260 at
  the top; the body's stats are its rank's (the ladder's doubling) x1.5; its years endless from the Indestructible Body on (`Lifespan`, as
  before); tribulations of the ladder's realms (`Trial` by the body's target realm).
- **No body cultivator of the world's** climbs past the Indestructible Body: `BodyCultivators#LAST_RANK` (True Immortal's Grand
  Perfection) in `CultivatorNpc#setBodyCultivator`, its advance cap and `BodyTechniques#rankOf`.
- **Fixes**: the lower realms held a body to their cap (Heavenly Being's Grand Perfection) even past Void Shattering, where the qi paths go
  free; `PlayerCultivation#heldBelow` reads `TwoPaths#travelRank` now, so a Star-Forged Body is as free there as a Void Shattering
  cultivator. And the ladder's realm milestones ("the highest of one's paths reaching it") read the qi paths alone, so a pure body cultivator
  never opened the Codex chapters keyed to them (the worlds it now travels, the Laws and Five Decays it now meets): `Milestones#sweep` counts
  the Body Path's rank too (seen in game: an Indestructible Body's Codex said of the Laws "Only immortals know of this").

Codex pages `body_path`, `body_techniques`, `laws`, `decays`. Tests: `BodyLadderGameTests`.

### Phase 7: the ladder's techniques (2026-11-01)

Part three of "Go, all three parts": six `Ability` entries at the end (`EARTHSHAKER` .. `DHARMA_BODY`), one for each realm past the
Indestructible Body, in `BodyTechniques` like the rest (vigor, cooldowns that the Law of Time cuts, "on" on the wheel while they hold or
run, `#holding`); players' alone (no body cultivator of the world's reaches those realms).

| Realm | Technique | Effect | Vigor | Cooldown |
|---|---|---|---|---|
| Earth-Bearing Body | Earthshaker | on the ground: 3 rings 8 ticks apart out to 15 (+1/realm) blocks from where one stood (`#shakes`, `#earthRing`): every foe a ring passes under (within 3 up or down) takes 150%, tossed up 1.1; Dharma Body stamps along | 70 | 20 s |
| Sky-Pillar Body | Sky-Pillar Strike | on the ground: thrown up 1.7 and toward where one looks (within 24); 16 ticks on (`PILLAR_APEX`: a player's own motion isn't the server's to read) hurled down at 3.2 onto that place; landing (`#pillarSlam`): foes within 6 (+0.5) take 250%, flung out and tossed; safe fall till down | 60 | 12 s |
| Imperishable Gold Body | Imperishable Gold | 8 s (+0.5 s): every blow refused (`#guard`, counted in `TURNED`), harmful effects refused (`#allowEffect`), knockback resistance; at its end (`#imperishables`, `#goldBurst`) the harm turned aside (at most 10 blows) strikes every foe within 8 | 90 | 60 s |
| Primordial Saint Body | Primordial Roar | foes within 16 (+1): `#stripWards` (SpellAuras wards: Golden Bell, Vajra Body, Black Tortoise...; the body's Iron Skin, Golden Body, Diamond Will, Imperishable Gold, Rebounding Bones), `#stun` 3 s (Slowness X, Weakness III, Mining Fatigue III, a mob's path stopped), thrown back 0.6 | 70 | 40 s |
| Chaos-Tempered Body | Myriad Fists | 10 blows 4 ticks apart (`#myriads`, `#flurryBlow`): foes within 5 in a 50-degree half-cone (or 1.8 before one) take 60% (+5%) each (invulnerability frames reset per blow), the last hurled 4 | 80 | 25 s |
| Body of Heaven and Earth | Dharma Body of Heaven and Earth | 20 s: SpellConstruct `DHARMA_BODY` (Form GHOSTS, `SpellGhosts#dharma`: one's own skin in gold, 30 blocks, growing up from a man's height, halo, clouds at its feet) 6 behind one, striding after one (1.2 a tick, snaps from 40) and turning as one looks (`#dharmas`); a blow of one's hand (`#outgoing`) -> it turns, raises an arm (`strike_right`/`strike_left`) and an `AVATAR_HAND` of gold falls on the mark, landing `HeavenDemonSpells#AVATAR_FALL` ticks on: foes within 4.5 take 200% of that blow (at most one fist every 14 ticks); Mountain Stomp / Earthshaker -> it `stomp`s, 12 ticks on foes within 14 of its feet take 150%, tossed | 150 | 120 s |

The Dharma Body is drawn as the Heaven-Demon Avatar's projection is (the user had that one's GeckoLib model redone into their own body,
2026-10-25), not a model of its own. Codex page `body_techniques`. Tests: `BodyHeavenTechniquesGameTests`.

## Heaven methods

The heaven methods are the living's scriptures, cultivated on the qi of the five elements (wood, water, fire, earth and
metal, the motes Qi Sense shows). Your cultivation is **its own bar**, as it always was. Since 2026-11-16 a scripture is an
**Art**, taught whole by its Art Manual, and carries none of Qi Circulation's volumes (those come from Qi Circulation's own
Method Manuals: Methods, above, and Methods from manuals, at the end); it brings spells and a passive as your cultivation
climbs, while your roots hold its element (since 2026-11-23 one of another element is sealed, and none sets Circulation's pace any
more). There are **fifty-five**: one of each element for each realm, Qi
Refining to True Immortal (the twenty-five of the realms after Four Axis since 2026-10-22, the user's ask: their methods then;
Dao Integration's and Void Shattering's own spells since 2026-10-24, the realms after them still to come). Each has a passive that grows with your cultivation, and teaches its element's **spells** of
its realm and every realm before it. The dead can't take one up (their meridians belong to the ghost path now), nor a mortal,
nor one whose roots won't take its element (see Physiques).

| Element | Dao Integration | Void Shattering | Sacred Vessel | Entering Nirvana | True Immortal |
|---|---|---|---|---|---|
| Wood | Myriad Woods Return to Dao Scripture | Void-Rooted Divine Tree Canon | Jianmu Sacred Vessel Sutra | Withering and Flourishing Nirvana Classic | Evergreen Immortal Sovereign Canon |
| Water | Hundred Rivers Merging Dao Scripture | Abyssal Void Tide Canon | Sealed Ocean Vessel Sutra | Frozen Moon Nirvana Classic | Primordial Waters Immortal Canon |
| Fire | One Flame Dao Scripture | Void-Burning Fire Lotus Canon | Heaven Furnace Vessel Sutra | Undying Ember Nirvana Classic | Primal Flame Immortal Canon |
| Earth | Ten Thousand Mountains Return to One Scripture | World-Breaking Ground Canon | Nine Cauldrons Sacred Vessel Sutra | Buried World Nirvana Classic | Houtu Immortal Canon |
| Metal | Myriad Swords Return to the Dao Scripture | Void-Splitting Sword Canon | Immortal-Forging Vessel Sutra | Sword Heart Nirvana Classic | Heaven-Slaying Immortal Sword Canon |

Past Four Axis the element's passive grows as the realms' own might does (`HeavenPassives#PER_LAYER`: the
healing, the qi and the edge with the realms' health, gathering and strength, Void Shattering's and True Immortal's leaps with
them; the fury and the ward a little a realm), so a True Immortal scripture at True Immortal Grand Perfection heals some 1,200 a second, gathers some
10,150 qi more, swings 63% faster, turns 47.7% of a blow and edges a blow with some 6,840 more.

**Understanding.** A scripture of a realm spans **Qi Refining up to that realm**, counted inside the code in nine layers a realm
(`MethodLayers`, the same layout as the ghost foundations: a Qi Refining scripture has 9, a Four Axis one 54, a True Immortal one
99; within each realm's nine, layers 1-2 stand for Early, 3-5 Mid, 6-8 Late and 9 Grand Perfection). Since 2026-11-16 nothing
settles and the layers aren't shown: a scripture known is understood as far as your cultivation stands, at once
(`HeavenState#layer`), its spells and passive following your stage.
- **Cultivation needs a method** (since 2026-10-31: Methods, above; before, none was needed and one without cultivated at three
  quarters' pace). Meditation fills the bar, the stages step on by themselves, and the gates are the realm's: the Ritual to the
  Heavens at Qi Refining Mid, a tribulation at every Grand Perfection (and every stage from Nascent Soul), Foundation and Core
  Pills, the lower realm's cap.
- **Qi Circulation's volumes** come from its Method Manuals, steles and teachers (Learning one, below): a volume of a realm
  lets you gather there, whatever scripture you follow (`HeavenMethods#hasVolume`). Broken through into a realm without its
  volume, you gather nothing there until you find one. (Before 2026-10-31 the breakthrough itself waited on it; until
  2026-11-16 the scriptures carried the volumes.)
- **A fall** (a failed tribulation, a stage down; the nascent soul lost, back to Core Formation Grand Perfection; the Chief
  Judge's gaze, back to Qi Refining Early) leaves every scripture understood as far as the stage you fall to, its spells and
  passive with it; they come back as you climb.
- **The Cultivation tab's bar** is the cultivation bar, in the colour of the **element** of the scripture you practise (wood
  green, water blue, fire red, earth ochre, metal silver; the old cyan with none), the stage's cultivation written on it,
  unrefined pill qi a pale stretch beyond the fill. It is framed in amber while the realm is held (a tribulation's
  bottleneck, the ritual's gate, a breakthrough waiting on a method) and in gold at Four Axis Grand Perfection. Under it, the
  scripture you practise and what meditating where you are adds a second (or that your method holds no volume of the realm).

Pills and fruit are refused at a bottleneck, at the very peak, or while the realm is suppressed, as they always were. Cultivator
NPCs advance by their own reckoning. (A save from before keeps its cultivation, and every scripture it knows is understood as
far as its realm. `/cultivation set` leaves every scripture you know understood exactly as far as the stage set; `/heavenmethod
learn <id>` teaches one whatever stands in the way, understood as far as the realm.)

**The rate.** What meditation gathers, every boost to it included (Rings of Power, mats and the other surroundings, Qi
Harmony, a held spirit stone, a teacher's Insight, Heaven's Favour, the Upper Realm's dense qi, the Inner Realm), goes onto the
bar x `HeavenMethods#cultivationFactor`, your **roots'** (since 2026-11-23; the scripture you practised's until then):
- the share of the qi where you sit of the **elements your roots hold**, on average over them (`HeavenMethods#rootsShare`,
  `#elementFactor`: x0.75 where there is none of them, x1 at an even fifth, up to x1.5 where they run thick (three fifths or
  more): forests for wood, seas for water, deserts and the Nether for fire, mountains and caves for earth and metal). Roots of
  all five (Five Elements Spiritual Roots, and every physique without a root limit) have an even fifth anywhere: x1; Three
  Elements Roots about x0.86 to x1.1; a True Element Root x0.84 in the wrong lands to x1.5 in its own;
- x1.25 within 8 blocks of a **stele** that holds the method you practise (`STELE_BONUS`; until 2026-11-16, a Dao Stele of the
  scripture's element);
- and a **Qi Gathering Pill**'s and cultivator **clothing**'s boost to qi gathering.

With no Qi Circulation volume of your realm, nothing (Methods, above). Refined pill and fruit qi goes onto the bar as it is,
but only while there is a volume. While the realm is suppressed (Four Axis in the lower realms), nothing gains. The Methods
tab's **Heaven Path** page (the Ghost Path and Heaven Path buttons at its top switch pages) shows your methods, Qi
Circulation's reach among them (and that your realm gathers nothing, if it doesn't), then each scripture known, element by
element, with what it brings, its arts (all yours to wield, or how many and the next with the stage it opens at, or "Sealed"
for one whose element your roots don't hold), and a **Practise** button (which art your Mirror Reflection wields; it sets no
pace); your roots' share of the qi here at the top.

**Roots govern the elements (2026-11-23).** The user: "the element you need to cultivate should be governed by your roots and
what elements they allow you to cultivate, qi circulation can sustain all 5, however different methods cannot be accessed if
one doesn't have the correct element in their root. Arts or spells shouldn't govern cultivation speed at all, only methods and
the players physique/talent and what elements their roots possess", then "You also shouldn't be able to use arts that aren't
aligned with your elemental root either"; their picks: the roots' elements **on average** ("Average them", told the talent
ladder falls with it), and the **elemental ways get an element**:
- **The pace** is the roots' (above); no scripture known or practised changes it.
- **Arts**: one of an element your roots don't hold is neither learned (as before) nor used: known from before (a body changed
  by an op, an old save), its arts are sealed off the wheel and its passive and mastery are nothing (`Spell#isKnown`,
  `HeavenPassives#amount`, `#masters`); a Mirror Reflection takes the practised art only if it is the roots' (`HeavenMethods#practised(PlayerCultivation)`).
- **Ways of one element** want its root (`CultivationMethod#element`): Spirit Herb Refining wood, Turtle Breath water, Nirvana
  Rebirth fire, Vessel Nurturing metal (no earth way yet); **ways of all five** want all five (`#wantsAllFive`): Five Elements
  Cycling, and now Dao Field Attunement. Barred (`CultivationMethods#barredBy`, the roots' body named): not learned from a
  manual, stele or teacher, not switched to; one practised from before gathers nothing (`#whyNoGain`, `#grant`) and takes no
  offering, herb or vessel (`FiveElementsCycling#practises` and the like) until another is chosen. Qi Circulation is everyone's;
  the Demon, ghost and Body ways stay root-free.
- **The talent ladder falls** with it (`PaceRetuneGameTests`): most bodies hold all five roots, so "everything" brings x1, not
  the scripture's old x1.5: a Low talent with everything stops in Core Formation's Late stage (its Grand Perfection before), a Mid
  one in Void Shattering (Sacred Vessel before); High, Supreme and Immortal still reach True Immortal, a kitted Immortal one in
  some seven and a half hours (five before).

**Learning one.**
- **Dao Steles** stand on small worn plinths, their heart-stone of their element (moss, prismarine, red nether brick,
  granite, quartz): about one in every 240 chunks across the Overworld and one in 128 in the Upper Realm and the Great
  Void (a quarter as many as before 2026-11-23, when the user asked: "Increase the rarity of steles they are way too
  common"). The land picks the element of its look; rarity picks the realm it is carved at (`DaoSteleFeature#WEIGHTS`):

  | Where | Qi Refining | Foundation Building | Core Formation | Nascent Soul | Heavenly Being | Four Axis | Dao Integration | Void Shattering | Sacred Vessel | Entering Nirvana | True Immortal |
  |---|---|---|---|---|---|---|---|---|---|---|---|
  | The Overworld | 600 | 250 | 60 | 8 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
  | Its rare lands (cherry groves, mushroom isles, ice spikes, eroded badlands, the deep jungles) | 300 | 250 | 150 | 40 | 3 | 0 | 0 | 0 | 0 | 0 | 0 |
  | The Upper Realm | 0 | 40 | 150 | 100 | 40 | 10 | 2 | 0 | 0 | 0 | 0 |
  | Its wondrous lands (Dense Qi Peaks, Thunder Peaks, Ancient Sword Graveyard, Spirit Forest, Peach Blossom Sanctuary) | 0 | 0 | 100 | 100 | 60 | 25 | 6 | 2 | 1 | 1 | 1 |

  The realms after Four Axis are carved rarer and rarer, as the user would have their cultivators (below, Sects and
  cultivators); their few cultivators teach and sell their own realm's method too.

  Since 2026-11-16 a stele holds **one method of any path** whose volumes span its carving's realm, fixed by its place (Methods
  from manuals, at the end): right-click it to read what it holds and whether you can take it, and meditate within 4 blocks
  for 7 seconds, whichever qi you draw in, to learn its volumes up to the stele's realm. They can't be broken.
- **Art Manuals** (the scriptures' jade slips until 2026-11-16, which turn into them), read (right-click), teach their
  scripture at once and aren't used up. Every living cultivator cultivates a heaven scripture of its sect's element (or its
  own, for a rogue), of its own realm (a sect's elders and master always, others four times in ten) or one below it. One struck
  down leaves its Art Manual a quarter of the time (a tenth for a sect member), and as often, rolled apart, the Qi Circulation
  manual it cultivates by, written to its scripture's realm. Elders and the master sell both to one they are Warm to, rogues to
  one they are Courteous to: 60 stones for a Qi Refining one, three times as much for each realm deeper (180, 540, 1,620,
  4,860, 14,580).
- **Taught**: a sect's elders and master, and rogues, answer "Will you teach me your scripture and your method?" for one they
  are Warm to, once a day: the Qi Circulation they breathe by as far as their scripture's realm, and the scripture, or, if you
  know it, ten minutes of your stage's plain meditation on the bar (nothing, without a volume of your realm).

The first method learned is practised, and a deeper one of the same element takes over the practice. Methods of one element
don't stack (only the deepest counts); methods of different elements do.

**Passives.** An element's deepest scripture strengthens its passive layer by layer as your cultivation climbs, each by the
realm it stands in (`HeavenPassives#PER_LAYER`; since 2026-11-16 every layer up to your stage counts at once):

| Element | Passive | Per layer: QR / FB / CF / NS / HB / FA | At a full Four Axis method |
|---|---|---|---|
| Wood | Evergreen Vitality: health regained each second | 0.02 / 0.04 / 0.08 / 0.15 / 0.25 / 0.35 | 8.01 a second |
| Water | Ceaseless Flow: qi gathered each second | 0.02 / 0.06 / 0.15 / 0.4 / 1.1 / 3 | +42.57 a second |
| Fire | Fury of the Fanned Flame: attack speed | 0.25% / 0.3% / 0.35% / 0.4% / 0.5% / 0.6% | +21.6% |
| Earth | Unshaken Mountain Body: less harm taken | 0.2% / 0.25% / 0.3% / 0.35% / 0.4% / 0.5% | 18% less (never the void's, the soul harms', or a tribulation's) |
| Metal | Whetted Edge: melee harm | 0.05 / 0.1 / 0.25 / 0.5 / 1 / 2 | +35.1 |

**Spells.** Every element has its own spells in every realm: **three** in Qi Refining and Foundation Building (at the 2nd, 5th
and 8th layers of the realm, its Early, Mid and Late), **two** from Core Formation on (the 3rd and 7th, Mid and Late), seventy in
all. A spell belongs to its element and realm, not to one method: any heaven scripture of that element **of that realm or
deeper** teaches it, wielded once your cultivation reaches the stage its layer stands for, so a Four Axis fire scripture
carries every fire spell. The Arts tab shows each one locked until then, with the stage it opens at. (The numbers in the
tables below are those layers, nine a realm, as the realms' notes give them: since 2026-11-16 they only mark the stage.) They go on the spell
wheel (V) as they come, never the ability wheel, cost heaven qi and have cooldowns (a player's spells wait them out while the
gamerule `spellCooldowns` is on, its default: off from 2026-10-24 at the user's ask, back on from 2026-11-10, and a world saved
meanwhile has it turned on once at its next start, `ModGameRules#cooldownsBack`; cultivators always keep theirs). A cooldown is **half
as long for every realm its caster stands above the spell's own** (the user's ask, 2026-11-10: "a true immortals wouldnt have to wait
long for a 4 axis spell"), counted a stage at a time by the caster's highest path and never under a second unless the spell's own is
shorter (`Spell#cooldownFor`, `Laws#cooldown`): a True Immortal Early waits 13 s for the greatest Four Axis spell (Phoenix Nirvana,
300 s), Dao Integration half. **Six realms above a spell there is no cooldown at all** (2026-11-15, see "Spells as strong as their
casters"). The Law of Time takes its share off after; the Spells tab shows each one's cooldown as it is for you, and how many times as
hard it strikes for you; cultivators' go the same way by their realm. A spell **strikes harder the mightier its caster stands above
it** (2026-11-15, same section). A spell that needs something to take hold
of (a being looked at, the ground, earth to draw on) isn't cast without it, and nothing is paid. Their qi harm is the
element's own and passes armour; none touches its caster, spectators or its tamed creatures, and nothing of one (harm, hold,
push, drowning, burning) touches another player unless the server lets players harm each other (PvP on, teams allowing);
blessings like Life Force Gain still reach them. The spells that pick out foes in their reach (a Sword Prison, a whirlpool, the
void tree's roots, a lock on space, a quake's field, a sea of flames) take any cultivator your spells don't spare, minding its own
business or not (since 2026-10-24: a rogue took nothing from a Sword Prison), and their healing mends none of them; beasts and
village folk minding their own business are left be. Terrain a spell carves or tears up is gone for good, the ground and whatever
is built on it alike (never a chest or anything else holding something, nor obsidian or anything harder), but nothing inside a
raised barrier (protective or concealment) is touched, nor the ground its shell runs through by anyone weaker than it; and
spawn protection and Adventure mode are respected.
Every one has its own models, animation and effects (nothing is only Minecraft's own particles), and blocks a spell sets down
(walls, trees, ice) are taken up again in time; broken or blown up before then they simply vanish, dropping nothing.
Every cast blooms its element's **seal** under the caster (its character, 火 水 木 土 金, within rings of trigrams and the star
of the five), turning, motes rising off it, from Core Formation with a pillar of its light; a spell cast at something also
raises a smaller seal upright before the chest. The great spells work in their seals too (a domain's, a field's, the mark of
what will fall, the seal a beam or jet comes out of), wards turn their seal at their bearer's feet, and the light of each
element (flame, water, wood's green, earth's amber, metal's gold) glows through its missiles, fields and blows.

**The five elements' cycle.** Fire overcomes metal, metal wood, wood earth, earth water, water fire. Some spells are **wards**
(Azure Coating water; Hardened Body and Mountain Stance earth; Crimson Tempering and Flame Armour fire; Ancient Bark Skin wood;
the Golden Bell and Vajra Body metal): a ward stops a spell of the element it overcomes outright (or half of one from a deeper
realm), and a spell of the element that overcomes it comes through a quarter harder. Wooden missiles burn to ash on a fire ward;
water puts out what burns.

**Qi Refining**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Flame Bolt** (2) | Shoots a bolt of red flame from your hand at where you aim, up to 40 blocks. It strikes for 5 fire harm and sets its mark burning for 3 s. Water puts it out: a being under a water ward (Azure Coating) takes none of it. |
| Fire | **Flame Fist** (5) | For 15 s your fists burn with red and orange flame. Every blow you land sets its mark burning for 5 s and sears it for 1 more fire harm. Against a being under a water ward the flames only hiss out. |
| Fire | **Crimson Tempering** (8) | For 30 s fire and lava cannot burn you, and lava bears your weight: you can walk and run across it. A fire ward. |
| Wood | **Wood Bullet** (2) | Grows a sharp wooden stake in the air before you, then shoots it at where you aim, up to 40 blocks: 5 wood harm and a small knock back. Against a fire ward (Crimson Tempering, Flame Armour) the stake burns to ash. |
| Wood | **Emerald Healing Art** (5) | For 10 s you heal 1 health every second, fed or hungry, and glow a faint green. |
| Wood | **Verdant Growth** (8) | A tree grows up out of the ground under your feet in two seconds, lifting you 14 blocks into the air on its trunk, and spreads a blossoming crown round you at the top. It stands for 60 s, then withers away; its wood and leaves give nothing when broken. Cast it standing on the ground. |
| Earth | **Earth Spear** (2) | Raises clods of earth into the air before you, where they fuse into a podao of dried earth, then flings it at where you aim, up to 40 blocks: 6 earth harm and a heavy knock back. |
| Earth | **Hardened Body** (5) | For 30 s a thin skin of stone covers you, taking 7% off all harm you take (14% off water's). An earth ward. |
| Earth | **Dirt Tide** (8) | Raises a wave of the earth you stand on and carries you on its crest for 10 s, the way you face, faster than a sprint: forward drives it on, back reins it in, and it climbs a block at a time and rides over water. Sneak to step off. |
| Water | **Water Arrow** (2) | Forms an arrow of swirling water in the air and shoots it at where you aim, up to 40 blocks: 5 water harm, and whatever burns on its mark is put out. Strong against fire wards. |
| Water | **Azure Coating Technique** (5) | For 30 s a thin coat of water clings to you: fire cannot burn you and fire spells stop at it (a fire spell of a deeper realm than this still breaks half through). Lava boils it away. A water ward. |
| Water | **Azure Breathing Technique** (8) | For 60 s you can walk and run on water (sneak to sink into it) and breathe under it. |
| Metal | **Flying Sword** (2) | Forms a sword of metal in the air before you, shard by shard, and shoots it at where you aim, up to 48 blocks: 6 metal harm, and it flies on through its first mark to strike another. |
| Metal | **Blade Polish** (5) | For 30 s every melee blow you strike deals 1.2 times its harm, and the weapon in your hand gives off a faint white glow and wisps of white smoke. |
| Metal | **Steel Hurricane** (8) | You dash the way you look with your weapon thrust before you, spinning like a trident's riptide, for 1.6 s: every being you meet takes your weapon's blow and 3 metal harm more. No fall harm from it. |

**Foundation Building**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Remote Yang Bomb** (11) | Leaves a ball of yang fire on the surface you look at, within 16 blocks. Only you, and those with Qi Sense open, can see it. While it waits it draws 1 qi a second from you. Cast the spell again within 48 blocks to set it off: 14 fire harm to everything within 4 blocks, burning for 4 s, and a blast that throws them back. Setting it off costs nothing; the spell then rests for 15 s. It gutters out if your qi runs dry or you go far from it. |
| Fire | **Flame Armour** (14) | For 30 s you are clad in armour made of red flame, from its burning crest to its greaves. It takes 10% off all harm you take, and 20% off metal's (metal spells, and blows of iron, gold, diamond or netherite weapons). A fire ward. |
| Fire | **Fire Serpent** (17) | A serpent of fire coils out of your hand and swims through the air at where you aim, bending toward its mark as it goes, up to 48 blocks: 12 fire harm and burning for 4 s. |
| Wood | **Life Force Drain** (11) | For 6 s you draw the life out of the being you look at or a herb growing there (a ginseng), within 12 blocks, or the years out of a single Cultivation Fruit or herb you hold (a fruit on its tree can't be drawn on). A being loses 1.5 health a second, and it heals you; another cultivator (a player) loses 10 years of their lifespan a second with it, half of them yours (2026-10-21). A herb or fruit loses 60 years a second, and you heal 1 a second. A stream of emerald light runs from it to you. It breaks if you stray 16 blocks apart. Herbs in a sect's or a Ghost King's treasury can't be touched while its seal holds. |
| Wood | **Life Force Gain** (14) | For 6 s you pour your own life into the being you look at, or into an aging herb or fruit growing within 12 blocks, or a single one you hold. A being heals 2 a second for 1 of your health a second (never below 4); a herb or fruit grows on your own years (2026-10-21): 120 years a second for 10 years of your lifespan a second, never your last 10. Herbs in a sealed treasury can't be touched. |
| Wood | **Mysterious Bristle Prison** (17) | Thorny bristles burst up out of the ground round the being you look at, within 20 blocks, and close over it: it is held where it stands for 4 s, torn for 1.5 wood harm a second. Three blows on the cage break it, from outside or in; but each one the prisoner strikes from inside tears it for 2 more. |
| Earth | **Earth Wall Technique** (11) | A wall of the ground you stand on, 6 blocks long and 4 tall, rises out of the earth 3 blocks ahead of you, across your way. If you are not on the ground, it forms in mid air, from its middle block outward. It stands for 30 s, then sinks back into the ground. |
| Earth | **Boulder Throw** (14) | Tears a boulder out of the ground ahead of you, leaving a round hole two blocks deep, gathers it in the air and throws it at where you aim, up to 48 blocks: 16 earth harm and a heavy knock back. It tears it from whatever lies ahead, ground or what is built there (not inside a barrier). |
| Earth | **Cave Formation** (17) | Carves a cave fit for one into the slope or ground you look at, within 6 blocks, crumbling it away before your eyes over 3 s: into a slope, an entrance one block wide and two tall with a room three blocks wide, deep and tall behind it; into the ground, three steps down to such a room. |
| Water | **Rain Call** (11) | Calls a rain cloud of your own over where you stand, 8 blocks round, for 20 s. Everyone under it but you is slowed by a tenth, and the rain puts out fires and whatever burns. |
| Water | **Water Prison** (14) | Encases the being you look at, within 16 blocks, in a sphere of water for 4 s. The air is drawn out of it at once: it drowns from the first second (no held breath), takes 2 water harm a second besides, and is held where it is. 30 harm struck on the sphere bursts it, the prisoner's own blows from inside too. |
| Water | **Torrential Spring** (17) | Gathers a great ball of water out of the air above and ahead of you over 1.5 s, then drops it on where you look, up to 32 blocks: 8 water harm to everything within 4 blocks, a heavy wash that throws them back, and a small lake pressed into the ground where it falls. |
| Metal | **Boulder Cleave** (11) | Flings a crescent of sword qi from you the way you look. It flies 15 blocks through the ground as through air, cutting a slot 3 blocks wide and 2 tall through everything it passes (what it cuts is gone), and cleaves every being in its way for 14 metal harm. |
| Metal | **Mineral Purification** (14) | Every ore within the reach of your consciousness (your Consciousness Domain's radius) gives up its ore: it streams to you as light and is yours, as mined and unsmelted, the rock it lay in left behind. At most 256 ores, the nearest first. Ores inside a raised barrier (protective or concealment) are beyond its reach. |
| Metal | **Advanced Flying Sword Technique** (17) | Six swords form in the air round you one after another, then fly one after another at where you look: 9 metal harm each, each passing through one being to strike another. |

**Core Formation**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Crimson Swirl** (21) | A great tornado of fire rises 3 blocks ahead of you and creeps toward where you aim (up to 40 blocks away) for 10 s. It drags in and lifts whatever comes near, burns all within it for 6 fire harm a second, tears up the ground beneath it (and what is built there) and leaves fire behind. |
| Fire | **Solar Field** (25) | A small sun burns 8 blocks above you for 10 s. Everyone else within 40 blocks of you is set burning, every second, as if standing in fire (a water ward or a fire-proof body excepted). |
| Wood | **Thousand Leaf Storm** (21) | Sixteen razor leaves stream from your palm over a second, each bending a little toward a foe: 2.5 wood harm each, every one its own cut. Against a fire ward they burn to ash. |
| Wood | **Ancient Bark Skin** (25) | For 20 s ancient bark grows over you: 20% less harm taken, 40% less of earth's. A wood ward. |
| Earth | **Earth Dragon Surge** (21) | A ridge of jagged spikes of the ground's own rock bursts up along the ground from you toward where you face, 24 blocks out, running out as fast as a horse: whatever it passes over takes 20 earth harm and is thrown into the air. The spikes sink back a few seconds later. |
| Earth | **Mountain Stance** (25) | For 15 s you stand like a mountain, clad in slabs of stone: 25% less harm taken (50% less of water's), and nothing can knock you back, but you walk a fifth slower. An earth ward. |
| Water | **Tidal Lance** (21) | A jet of water bursts from your hands for 2 s, as far as 24 blocks: the first being in it takes 6 water harm every half second and is driven back along it. |
| Water | **Mist Veil** (25) | A thick mist rises 10 blocks round you for 15 s, moving with you: foes in it lose sight of you and your allies (unless within 3 blocks of them), and missiles flying into it slow to half their speed. |
| Metal | **Sword Rain** (21) | Twelve swords form in a ring high over where you look, up to 32 blocks, and plunge down round it: 6 metal harm each. |
| Metal | **Golden Bell Shield** (25) | A great golden bell comes down over you for 10 s and takes up to 40 harm for you, tolling with each blow; wood's harm costs it half as much, fire's twice. A metal ward. |

**Nascent Soul**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Karmic Fire** (30) | Sets karmic fire on the being you look at, within 32 blocks, for 8 s, burning away its sins: each second it takes 1 harm if it is guiltless, up to 11 for a devil (by its alignment), 6 for a monster, a little for a beast or a villager. A sinner's alignment burns 2 a second toward neutral. |
| Fire | **Blazing Meteor** (34) | Calls a burning meteor down out of the sky onto where you look, up to 48 blocks, its mark glowing on the ground as it falls: 45 fire harm to everything within 6 blocks, burning for 6 s, and a crater 13 blocks round blown out of the ground (or whatever is built there), its floor burnt to magma and blackstone, fires round it. |
| Wood | **Thorn Spear Forest** (30) | Spears of thorny wood burst out of the ground 6 blocks round where you look, up to 32 blocks: every foe there takes 35 wood harm and is held where it stands for 2 s. |
| Wood | **Lotus of Rebirth** (34) | A great lotus opens at your feet for 10 s: you and every friendly being within 10 blocks are cleansed of harmful effects and fire at once, and heal 3 health a second while it blooms. |
| Earth | **Summon Golem** (30) | Raises an earth golem out of the ground beside you for 90 s. It flies (at three fifths of a cultivator's flight), keeps by you and fights for you: whatever strikes you or you strike, or a monster that comes for you. 80 health, 18 earth harm a blow. Two at most: a third sends the oldest back to the earth. |
| Earth | **Earthquake** (34) | The ground shakes 20 blocks round you for 4 s and splits: fourteen fissures up to 7 blocks deep run out from near you as far as 40 blocks, and every foe on the shaking ground takes 14 earth harm a second, is slowed hard and thrown about. |
| Water | **Glacial Spears** (30) | Five spears of ice form over your head and fly in a fan at where you look: 11 water harm each, slowness for 3 s and the cold's frost. |
| Water | **Great Tide** (34) | A wave 10 blocks tall and 14 wide rolls out 30 blocks the way you face: whatever it overtakes takes 30 water harm, is swept along hard and put out. |
| Metal | **Piercing Sword Light** (30) | A beam of sword light pierces everything along your look for 64 blocks, walls and hills too: it bores a tunnel 5 blocks across through whatever stands in its way, and every being along it takes 55 metal harm. |
| Metal | **Vajra Body** (34) | For 12 s your skin turns to gold: 35% less harm taken (70% less of wood's), nothing can knock you back, and whoever strikes you in melee takes 4 metal harm. A metal ward. |

**Heavenly Being**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Phoenix Descent** (39) | A phoenix of fire takes wing from you and flies at where you aim, bending toward its mark, up to 64 blocks, and bursts there: 90 fire harm to everything within 5 blocks, burning for 6 s, and a scorched crater 7 blocks round. |
| Fire | **Sea of Flames** (43) | The ground round where you look, up to 48 blocks, becomes a sea of flame for 10 s: the land itself burns 31 blocks round (grass scorched, patches turned to magma and netherrack, fires on whatever stands there, trees catching), and every foe standing within 20 blocks of its heart takes 20 fire harm a second. |
| Wood | **Heaven-Piercing Bamboo** (39) | Giant bamboo bursts up out of the ground under as many as 6 foes within 24 blocks of where you look, breaking the ground open 4 blocks round each: 70 wood harm each, and they are thrown high into the air. |
| Wood | **Spring of Myriad Life** (43) | A green rain of life falls 32 blocks round you for 10 s: you and every friendly being in it heal 40 health at once, then 4 a second. |
| Earth | **Falling Mountain** (39) | A mountain of rock forms in the sky over where you look, up to 64 blocks, and falls on it: 140 earth harm to everything within 10 blocks, a shockwave, a crater 22 blocks round and 13 deep (its floor broken rubble), and ten fissures splitting the land out to 48 blocks. |
| Earth | **Heavy Earth Seal** (43) | Every foe within 24 blocks of you is pressed to the ground for 6 s: it cannot jump or fly (a flier is brought down), is slowed hard, and takes 20 earth harm a second. Under its weight the land 37 blocks round you sinks by up to 3 blocks, cracked and split by fourteen fissures (all but where you stand). |
| Water | **Heavenly River Torrent** (39) | A river pours out of the sky along a line from you to where you look, 32 blocks, for 2 s: everyone in its fall takes 60 water harm and is swept along it, and the river scours a channel 6 blocks across into the ground along its line. |
| Water | **Frozen Field** (43) | The cold runs out from you to 64 blocks round over two and a half seconds: open water freezes, frost lies on the ground within 32 blocks, and every being it reaches (but your allies and pets) is frozen solid for 3 s. The ice thaws over the next 20 to 40 s, and until it has, every being in the field takes 3 water harm a second. |
| Metal | **Mountain Cleave** (39) | Flings a crescent of sword qi as tall as a tower the way you look. It flies 140 blocks, cutting a slot 6 blocks wide and 23 tall through hills and mountains alike (what it cuts is gone), and cleaves every being in its way for 150 metal harm. |
| Metal | **Sword Domain** (43) | Thirty-six swords circle you 10 blocks round for 12 s: every foe within takes 20 metal harm every half second. |

**Four Axis**

| Element | Spell (layer) | What it does |
|---|---|---|
| Fire | **Nine Suns Descend** (48) | Nine suns fall out of the sky, one after another, onto where you look and round it, up to 64 blocks: each bursts for 150 fire harm 7 blocks round, burning for 6 s, and blows a scorched crater 9 blocks round out of the ground: together they leave the land a burning field of craters 19 blocks round. |
| Fire | **Phoenix Nirvana** (52) | For 60 s the phoenix's fire waits in you: if you would die, you rise again instead at full health, harmful effects burnt away, in a burst of flame that strikes everyone but your allies within 10 blocks for 200 fire harm. Once. A tribulation's killing strike it doesn't hold off. |
| Wood | **Myriad Vine Binding** (48) | Vines burst up and seize as many as 12 foes within 40 blocks of where you look, up to 64 blocks: each is held fast for 5 s and takes 22 wood harm a second. |
| Wood | **World Tree** (52) | The World Tree grows out of the ground where you look (or before you), its roots heaving the land open in twelve fissures out to 40 blocks, and towers over all for 12 s. Its vines reach from its boughs for every being but you within 32 blocks of its trunk (your pets spared), lift them into its branches and hold them there, drinking 10 of their health a second into you. |
| Earth | **Earthen Titan** (48) | Raises an earth titan three times a golem's size beside you for 60 s: it flies, keeps by you and fights for you, 400 health and 80 earth harm a blow, its fist striking the ground round its mark too. One at a time. |
| Earth | **Mountain Seal** (52) | A mountain of stone bursts up over where you look, up to 48 blocks, 7 blocks round and 9 tall, tearing the land open round its foot in fourteen fissures out to 40 blocks: everything inside is entombed, held fast for 5 s and crushed for 60 earth harm a second. The mountain crumbles away after 20 s; its stone gives nothing. |
| Water | **Absolute Zero** (48) | A beam of utter cold freezes the being you look at solid, within 48 blocks: 200 water harm, and it is held frozen for 5 s. When anything strikes it, or the cold lets go, it shatters for 60 more. |
| Water | **Boundless Sea** (52) | A sphere of the sea 16 blocks round fills the place you look at, up to 48 blocks, for 8 s: every foe inside is held in it, drowning, and takes 22 water harm a second. When it lets go, the ground under it is left crushed into a basin 18 blocks round with a lake in it. |
| Metal | **Heaven-Severing Sword** (48) | A sword of light as long as a tower forms in your hand and you swing it level across your front: a giant crescent of sword light some 110 blocks across leaves its edge and flies out level from your chest the way you face, 120 blocks, faster than anything can flee it: nothing stops it. It cuts through whatever its blade passes through, 5 blocks thick at its middle and thinner toward its tips: hills and mountains are sliced through (their tops left standing above the cut), trees felled, whatever is built in its way cut in two, and the land at its far end is cut in the crescent's curve. Every being its blade passes through takes 300 metal harm and is hurled ahead of it. |
| Metal | **Four Swords Array** (52) | Four giant swords plant themselves at the corners of a square 32 blocks across round where you look, up to 48 blocks, each driven deep into the ground in a crater 7 blocks round: for 8 s every foe inside is held in by the walls of light between them and takes 80 metal harm a second. |

**Dao Integration** (2026-10-24, the user's ask: the five elements' guardian beasts at layer 57, the realm's methods' own arts at 61)

| Element | Spell (layer) | What it does |
|---|---|---|
| Wood | **Azure Dragon** (57) | The Azure Dragon of the east, a dragon of living wood with jade light in its grain, bursts out of the ground where you look, up to 82 blocks, and coils up into the sky, 56 blocks high. Everything within 18 blocks of where it rises takes 480 wood harm and is caught in its coils, carried up with it and held there for 3 s. The land it bursts from is torn open in fourteen fissures out to 51 blocks. |
| Wood | **Myriad Woods Return to the Dao** (61) | A spirit tree of jade light grows where you stand and holds the land 41 blocks round for 15 s: every foe in it is rooted and drained of 40 health a second, all of it shared out as healing to you and your own within the woods. |
| Fire | **Vermilion Bird's Descent** (57) | The Vermilion Bird of the south, a bird of living flame, its wings 53 blocks across, stoops out of the sky behind you and sweeps low along your look for 154 blocks, over the hills in its way: everything in its 20-block path takes 450 fire harm and burns for 8 s, and the land beneath it is scorched into a burning trench. |
| Fire | **One Flame Burns the Heavens** (61) | A seed of white flame flies from your hand to where you look, up to 82 blocks, and blooms into a pillar of fire 10 blocks round that rises to the clouds, 118 blocks, for 6 s: everything in it takes 120 fire harm a second and burns (a water ward of a lower realm only halves it). The ground under it melts into a glassy pit 20 blocks round and 13 deep, it burns a shaft up through whatever stands over it to the open sky (cast underground, a tunnel of fire to the surface: its walls magma, netherrack and blackstone, fire on every ledge), and the land 33 blocks round where it breaks out is set ablaze. |
| Earth | **Qilin Tramples the Land** (57) | A qilin of rock, molten gold in its cracks, rears beside you and stamps, then gallops out along your look for 128 blocks, over the land: every stride cracks a crater in it, and everything it tramples takes 480 earth harm and is thrown high. |
| Earth | **Seal of Ten Thousand Mountains** (61) | An imperial seal of carved stone as great as a hill falls out of the sky onto where you look, up to 82 blocks: 550 earth harm to everything within 18 blocks, held pressed to the ground for 3 s, and the land 41 blocks across pressed down 4 blocks, split by twelve fissures out to 40. The seal stands there a while, then fades. |
| Water | **Black Tortoise Bastion** (57) | The Black Tortoise of the north, black water under a dome of warding light, rises round you, its serpent a stream coiled about its shell, and keeps by you for 12 s: you and your own within 10 blocks of you take 40% less harm, and fire's not at all (a fire spell of a deeper realm still breaks half through), and its serpent strikes a foe within 20 blocks every second for 200 water harm, throwing it back. A water ward. |
| Water | **Hundred Rivers Converge** (61) | A hundred streams pour together into a great whirlpool where you look, up to 82 blocks, for 5 s: every foe within 31 blocks is dragged into it and held, taking 90 water harm a second. As it turns its rivers pour in from its rim and flood the whole of it within 3 s, the land scoured into a basin as wide (8 deep at its heart) full to the brim. When it bursts it flings them out, and the lake stays. |
| Metal | **White Tiger's Pounce** (57) | The White Tiger of the west, made of steel and sword light, leaps from you onto where you look, up to 82 blocks: 500 metal harm to everything within 10 blocks where it lands. Then its claws rake out ahead of it: four gouges 102 blocks long are cut through the land, and everything in them takes 300 metal harm. |
| Metal | **Myriad Swords Return to One** (61) | Ten thousand swords gather in a turning vortex high over where you look, up to 82 blocks, and fuse into one colossal sword 53 blocks long that falls: 600 metal harm to everything within 15 blocks, a cross of slots 60 blocks out each way and a pit 19 deep where it is driven in. It stands there a while, then fades. |

**Void Shattering** (2026-10-24, the user's ask: space torn open and what comes through it, at layers 66 and 70; Jianmu Pierces the
Heavens, a tree, became Spring Thunder of the Azure Emperor, two spells already growing one)

| Element | Spell (layer) | What it does |
|---|---|---|
| Wood | **Spring Thunder of the Azure Emperor** (66) | A storm cloud of jade, the thunder trigram ☳ burning under it, gathers 40 blocks over where you look, up to 118 blocks, and calls spring thunder down in six volleys a second apart: every foe within 26 blocks of the spot is struck by a bolt of jade lightning for 220 wood harm and rooted where it stands, and two more bolts strike the land in each volley, each leaving a little crater. |
| Wood | **Void Withering** (70) | Space tears open in a slash across the sky 33 blocks over where you look, up to 118 blocks, and once it is open the roots of the Void-Rooted Divine Tree spill down out of it. For 8 s they reach out and drink: a root lashes down to each foe within 52 blocks, from a little over the rift down to 40 blocks under the land beneath it (eight at most at once; 37 round and 16 down before 2026-10-24, the user's ask for longer roots), coils round it and hauls it 9 blocks up into the air (a great beast is only held where it stands), and every foe within reach loses 200 health a second, weakened and slowed, all of it shared out as healing to you and your own within reach; the land under them withers outward from their heart (grass to coarse dirt, plants dead). Then they let go (what they held lands unharmed by the fall) and draw back up into the rift. |
| Fire | **Golden Crow Descends** (66) | The sky tears open 61 blocks over where you look, up to 118 blocks, and the Golden Crow, the three-legged crow that carries the sun, made of the sun's own fire, bursts out of it and dives: everything within 22 blocks of where it strikes takes 1,600 fire harm and burns for 10 s, and the land melts into a glassy crater 13 blocks round, burning 26 round. |
| Fire | **Sun Pulled Through the Void** (70) | Space tears open in a slash across the sky over where you look, up to 118 blocks, and a sun is dragged out of it, swelling as it comes, down clear of it to hang 29 blocks over the land; the rift shrinks away behind it. It hangs there 5 s: everything within 41 blocks beneath it takes 100 fire harm a second and burns, and the land scorches. Then it collapses and bursts: 1,200 fire harm to everything within 26 blocks, thrown out and burning, and a glassy crater 17 blocks round and 9 deep. |
| Earth | **Buzhou Falls** (66) | The sky tears open 70 blocks over where you look, up to 118 blocks, and the broken pillar of Mount Buzhou, that once held up heaven, falls out of it, 59 blocks long: everything within 22 blocks takes 1,600 earth harm and is pinned to the ground for 2 s, the land is smashed into a crater 17 blocks round and 13 deep, and fourteen fissures split it out to 70. The pillar stands in it 5 s, then fades. |
| Earth | **Earth Veins Lock the Void** (70) | The earth itself heaves up round you: nine ribs of rough rock burst out of the land and bend in to meet over you in a dome 26 blocks round, the earth's molten gold showing in their cracks, boulders torn up drifting inside it, the earth trigram ☷ burning under its keystone, and for 6 s space inside it is locked: every foe in it, or that comes in, is held where it stands (it can't walk, fly or be thrown out), crushed for 200 earth harm a second, and can't step through space (Nine Nether Step, a Spatial Tear). Then the veins sink back, and the land is left as it was. |
| Water | **Weak Water from the Void** (66) | Space tears open 41 blocks over where you look, up to 118 blocks, lying flat across the sky and open below, and the Weak Water, that bears nothing up, not even a feather, pours out of its underside onto the land for 6 s: everything within 26 blocks of where it falls sinks (nothing flies in it, the dead neither), is slowed, has its fires put out, and takes 160 water harm a second. As it pours its flood runs out from where it falls over all 26 blocks within 2.5 s, the land sinking under it into a basin (7 deep at its heart) full to the brim, and the lake stays. |
| Water | **Kun Rises from the Northern Abyss** (70) | The land where you look, up to 118 blocks, opens onto the northern abyss, 41 blocks across, and the Kun, the great fish of the north made of the abyss's black water, breaches out of it and leaps 59 blocks high across your sight: everything within 22 blocks takes 1,500 water harm and is thrown high; as it dives back in, 500 more, and the land there is crushed into a basin 18 blocks round with a lake in it. |
| Metal | **Void-Severing Sword Light** (66) | A sword of light thrusts out of your hands along your look, 147 blocks in a third of a second, through everything, and cleaves the land under it into a chasm in the shape of the rift it leaves: pointed at both ends, some 13 blocks across and 17 deep at its middle, deepest along its middle, its sides and floor ragged (and a slot through whatever stands on its line). Every being on its line or down in the chasm takes 1,500 metal harm and is hurled on along it. Behind it space stays cut open for 3 s, and whoever stands in the cut, on the line or down in the chasm, takes 400 more a second. |
| Metal | **Ten-Direction Sword Prison** (70) | Space tears open in ten places round where you look, up to 118 blocks: out of eight rifts in a ring 41 blocks up, great swords plunge into the land 13 blocks round the spot (walls of sword light between them, a crater at each), and for 6 s every foe inside is held in and takes 150 metal harm a second. Then the last two swords, out of a rift high over its heart and one torn in the ground beneath it, meet in its heart: 1,000 metal harm to everything inside, and a pit 7 blocks round where they met. |

**Sacred Vessel** (2026-10-24, the user's ask: the sacred treasures of the old tales, each called down and wielded, at layers 75 and 79)

| Element | Spell (layer) | What it does |
|---|---|---|
| Wood | **Heaven-Swallowing Gourd** (75) | A gourd of living jade wood on its vine comes down out of the sky mouth first, to hang 19 blocks over where you look, up to 136 blocks, and its stopper flies off: for 5 s it swallows. The land under it is torn up into it, a bowl 19 blocks round, and every foe within 30 blocks is dragged up toward its mouth: whatever reaches it is swallowed, held inside, weakened and drained for 450 wood harm a second (a great beast is only dragged and drained where it stands). Then it spits them out: 900 wood harm, hurled far. |
| Wood | **Seven-Treasure Bodhi Branch** (79) | A colossal branch of the bodhi tree, hung with the seven treasures, forms high at your left and sweeps down and across your front, an arc 150 degrees wide out to 85 blocks: everything it sweeps through takes 3,500 wood harm and is swept away along its stroke, and the land under it is scoured away, as much as 6 blocks deep midway out (nothing within 6 blocks of you). Then its treasures burst into their seven lights. |
| Fire | **Wind-Fire Wheels** (75) | Two great wheels of fire and whirling wind flare up before you and roll out along your look for 128 blocks, over the land, weaving 13 blocks out to either side and crossing midway: everything a wheel runs over, within 6 blocks of it, takes 1,800 fire harm and burns for 10 s, and each burns a trench into the land behind it. Where they meet again at the end they burst: 1,200 fire harm to everything within 17 blocks, thrown out, and a scorched crater 11 blocks round. |
| Fire | **Eight Trigrams Furnace** (79) | Laozi's furnace of the eight trigrams, bronze on three legs with Samadhi fire in it, falls out of the sky onto where you look, up to 136 blocks: 1,000 fire harm to everything under it, and a scorched crater 11 blocks round. For 6 s it burns: every foe within 26 blocks is drawn into its belly and held there, burning for 300 fire harm a second, and every 1.5 s jets of Samadhi fire burst out of its eight windows along the land for 51 blocks, striking whatever is in their way for 500 and burning trenches. Then it bursts open: 1,500 fire harm to everything within 26 blocks, hurled out, a glassy pit 19 blocks round and the land scorched 34 round. |
| Earth | **Xirang, the Self-Growing Soil** (75) | A clod of Xirang, the soil that grows of itself, that Gun stole from heaven to dam the flood, flies from your hands to where you look, up to 136 blocks, and swells: the land there heaves up into a mound 17 blocks round and 13 high, stone at its heart and earth and grass over it, burying whatever stands there. Every foe in it is held fast, buried, for 4 s and crushed for 500 earth harm a second; then the mound settles on them, 600 more. The mound stays. |
| Earth | **Nine Cauldrons Suppress the Land** (79) | The nine bronze cauldrons Yu the Great cast for the nine provinces fall out of the sky one after another, the first on where you look (136 blocks), the rest in a ring 30 blocks round it: each strikes everything within 11 blocks of where it lands for 1,500 earth harm and smashes a crater 9 blocks round (the first 13). Once all nine stand, for 6 s every foe inside the ring is pressed down (it can't fly or leap, slowed to a crawl, weakened) and takes 250 earth harm a second, the land within sinking 6 blocks. Then they rise away. |
| Water | **Twenty-Four Sea-Fixing Pearls** (75) | The twenty-four pearls that fix the sea unwind round you, circling 7 blocks out, and fly off one after another at the foes within 64 blocks, nearest first, round and round them (at where you look, with none): each bursts with the weight of the sea, 140 water harm to everything within 4 blocks, and leaves a little crater. |
| Water | **Ocean-Sealing Vase** (79) | A vase of white jade painted with waves, that holds an ocean, comes over where you look, up to 136 blocks, its mouth tipped down 30 blocks over the land, and drinks for 5 s: every drop of water within 42 blocks is drawn up out of the land into it, and every foe within it dragged up into its streams; whatever reaches its mouth is held there and crushed for 400 water harm a second. Then it seals itself and comes down mouth first: 1,500 water harm to everything within 21 blocks, thrown out, and the ocean it held poured back into a crater 17 blocks round, a lake in it. |
| Metal | **Immortal-Binding Golden Ropes** (75) | A ring of golden rope hung with charms and bells comes to hang 21 blocks over where you look, up to 136 blocks, and its ropes lash out to the foes within 30 blocks of the spot, eight at most, nearest first: each is bound (it can't walk, fly or strike back), hauled up to hang under the ring and held there for 5 s, constricted for 450 metal harm a second. Then the ropes cinch, 900 more, and let go; what they held lands unharmed. A great beast is bound where it stands. |
| Metal | **Golden Dragon Scissors** (79) | A pair of colossal golden scissors, each blade a dragon of gold 64 blocks long, opens 17 blocks over where you look, up to 136 blocks, lying level across your sight, and snaps shut: everything between its blades as they close takes 3,500 metal harm and is cut down to the ground. The land is cut 5 blocks wide and 15 deep where the blades meet, and scarred along where they lay open. |

**Entering Nirvana** (2026-10-24: death and rebirth, at layers 84 and 88; its two sword spells redesigned the same day at the user's ask)

| Element | Spell (layer) | What it does |
|---|---|---|
| Wood | **Seed of Withering Rebirth** (84) | A seed half withered and half alive flies from your hands to the being you look at, up to 154 blocks (to where you look, with none), and roots in it: it is bound where it stands, and for 5 s the seed's vines drink 500 of its health a second, half of it mending you. Then the flower of rebirth blooms out of it: 2,500 wood harm to what it rooted in, 1,200 to every other foe within 12 blocks, and the land 29 blocks round flourishes. |
| Wood | **Withering and Flourishing** (88) | The wheel of the seasons, spring's green and autumn's dry earth turning about a tree half in blossom and half bare, grows out of the land where you look, up to 154 blocks, 34 blocks round, and turns for 8 s: every foe on it is drained of 450 health a second and slowed, three tenths of all it drains shared out mending you and your own on it; the land to your left flourishes, to your right withers. Then its last turn: 3,000 wood harm to every foe on it, a fifth of it mending you. |
| Fire | **Undying Ember** (84) | The ember the phoenix leaves when it burns, wrapped in feathers of flame, flies to where you look, up to 154 blocks, and hangs 5 blocks over the land. It bursts three times, a second and a quarter apart, each greater than the last: everything within 10, then 13, then 17 blocks takes 1,100, then 1,500, then 2,100 fire harm, burning for 6 s, thrown out, the land blown into scorched craters 6, 8 and 11 blocks round. |
| Fire | **Pyre of the Heavens** (88) | A ring of cribs of great logs, stacked crosswise and burning, walls of fire between them, rises 29 blocks round where you look, up to 154 blocks, and burns for 8 s: no foe inside gets out through its walls of fire, and every foe within takes 150 fire harm a second, 100 more each second after. Then it collapses on its heart: 2,500 fire harm to every foe within, a scorched crater 29 blocks round and 12 deep, burning 43 round. |
| Earth | **Gravestone Falls** (84) | A colossal stele written with the names of the dead, on a stone tortoise, falls onto where you look, up to 154 blocks: 3,000 earth harm to everything within 10 blocks, pinned for 3 s, a crater 12 blocks round cracked out to 34. It stands 2 s, then sinks into the land, dragging every foe within 24 blocks to it and burying whatever is within 14: 1,500 more, and a pit 10 blocks round and 14 deep. |
| Earth | **Buried World** (88) | A ring of eight standing stones, carved with the spirals and runes of the old world, heaves up 34 blocks round where you look, up to 154 blocks. For 6 s the land within sinks, 4 blocks deeper every second, every foe within dragged down with it and crushed for 500 earth harm a second. Then the stones topple in: 3,500 earth harm to every foe within, the land left a vast pit. |
| Water | **Frozen Moon in the Well** (84) | A crescent moon of ice rises over where you look, up to 154 blocks, its reflection shining up out of a well of still black water 18 blocks round, and the land 24 blocks round freezes. For 4 s every foe in the well is held frozen in it and takes 400 water harm a second. Then the moon shatters: 3,200 water harm to every foe in the well. |
| Water | **The Frozen Moon Falls** (88) | A moon of ice, cratered and cracked with cold light, falls out of the sky from 96 blocks onto where you look, up to 154 blocks: 6,500 water harm to everything within 24 blocks, thrown out, a crater of ice 29 blocks round and 14 deep, frozen round it out to 38, every foe within chilled for 8 s. |
| Metal | **Sword Tomb Awakens** (84) | The grave of fallen swordsmen, a ring of 24 of their swords buried point-down in the earth, bursts up 12 blocks round where you look, up to 154 blocks: everything within the ring takes 1,000 metal harm, thrown up. The swords tear free, rise over the ring, points turned in on its heart, and plunge into it one after another: 160 metal harm each within 6 blocks of where it lands (3,840 from all 24), the last leaving a crater 7 blocks round and 5 deep. |
| Metal | **Nine Rebirths of the Sword** (88) | A colossal sword wreathed in white flame forms over where you look, up to 154 blocks, its hilt over the spot and its 55-block blade reaching out, and sweeps round it eight times, 210 degrees a sweep, turning the other way each time and reborn in its white flame between them, its point skimming the land, rising off it or falling onto it: everything within 53 blocks it passes over takes 600 metal harm, once a sweep. Reborn a ninth time high over the spot, point-down, it plunges into it: 2,000 metal harm within 24 blocks, a crater of glass 14 blocks round and 7 deep, cracks running out 38. |

**True Immortal** (2026-10-24: the elements as they were before heaven and earth were parted, at layers 93 and 97; the realm's leap of x10 in its harm)

| Element | Spell (layer) | What it does |
|---|---|---|
| Wood | **Primal Wind of Creation** (93) | A cyclone of the primal wind, green and gold, the leaves and seeds of creation whirled up in it, forms where you look, up to 218 blocks, and wanders on along your look for 8 s, 56 blocks: every foe within 41 blocks is drawn in to it, and those within 17 whirled up round it as high as 24 and struck for 3,000 wood harm every half second (a great beast only drawn, slowly); the land it passes over flourishes. At its end it flings them out, 12,000 each; a twentieth of all its harm mends you and your own near it. |
| Wood | **First Seed of Creation** (97) | The seed of creation comes down out of the light where you look, up to 218 blocks, and the dome of life grows over it, great vines arching up out of the land 48 blocks round to meet over it; the land within flourishes. For 6 s it drinks: every half second every foe within is drawn on for 2,500 wood harm and slowed, none can leave, and three tenths of all it draws mends you and your own within. Then the tree of creation bursts up through the dome: 45,000 wood harm to every foe within, thrown up, the same share mending your own. |
| Fire | **Samadhi True Fire** (93) | The three true fires of Samadhi, the heart's crimson, the spirit's gold and the essence's white, erupt where you look, up to 218 blocks, in three pillars braided about one another, and burn for 8 s: every foe within 34 blocks is drawn in to them, and every half second every foe within 17 takes 2,500 fire harm, true fire that burns the fire-proof too. Then the three meet in one white flare: 20,000 fire harm within 27 blocks, thrown out, a scorched crater 17 blocks round and 9 deep. |
| Fire | **First Flame Before Heaven** (97) | The flower of chaos-fire that burned before heaven, its petals of white flame and black by turns, opens where you look, up to 218 blocks, 34 blocks round, and burns for 5 s: every half second every foe within takes 3,000 fire harm. Then its petals slam shut on its heart, drawing every foe within in, and its heart bursts: 45,000 fire harm to every foe within, thrown out, a crater of glass 27 blocks round and 12 deep. |
| Earth | **Hand of Houtu** (93) | The hand of Houtu, mother of the earth, of the land's yellow jade veined with gold, rises open out of the land where you look, up to 218 blocks, and closes: every foe within 17 blocks takes 15,000 earth harm and is caught up in its fist, 15 blocks up (a great beast is only crushed, and held slowed). It holds them a moment, then brings its fist down forward onto the land, carrying them with it: they and everything within 20 blocks of where it lands take 45,000 earth harm, a crater 20 blocks round and 9 deep, cracks running out 61. |
| Earth | **Falling Continent** (97) | A land torn up whole, meadows, forests, snow-capped mountains and a lake on it, its bedrock hanging jagged under it, falls out of the sky from 136 blocks onto where you look, up to 218 blocks, in 2 s, tumbling, its weight pressing down every foe under it. It strikes: 75,000 earth harm to everything within 41 blocks, thrown out, a crater 31 blocks round and 12 deep, cracks running out 82. |
| Water | **Glacier of the First Age** (93) | A wall of ancient ice 48 blocks across, ranks of seracs taller toward its back, heaves up 14 blocks ahead of you and grinds forward along your look, 102 blocks in 5 s: every foe before its face is shoved along with it (one it overruns thrown out ahead; a great beast only ground past), struck for 2,500 water harm every quarter second and chilled, the land in its wake frozen. At its end the great slabs of its face calve forward: 10,000 water harm to everything within 20 blocks before it. |
| Water | **The Primordial Sea** (97) | The waters before heaven and earth well up where you look, up to 218 blocks, in a ring of towering waves 39 blocks round, facing in, the sea within them wheeling in a whirlpool. For 5 s every foe within is dragged round in it (a great beast only slowed), none can leave, and every half second it drowns them for 3,000 water harm. Then its waves crash in over its heart: 45,000 water harm to every foe within, the land under it left a lake 27 blocks round and 9 deep. |
| Metal | **Heaven-Slaying Sword Rises** (93) | A sword of sword-light that could slay heaven itself, 94 blocks long, its guard of gold swept up like wings and a halo round its point, rises point first out of the land where you look, up to 218 blocks: everything within 10 blocks of its blade takes 40,000 metal harm, thrown high. It stands a moment, then flares: eight cuts run out from its foot across the land, 82 blocks long, 20,000 metal harm to everything within 5 blocks of one (once), the land cut along them 4 wide and 7 deep. |
| Metal | **Primal Axe Splits Chaos** (97) | Pangu's axe, that split heaven from earth, stands behind you, 85 blocks tall, is raised back over you, and chops down forward along your look: everything within 10 blocks of its line, out to 89 blocks, takes 75,000 metal harm, thrown aside, and the land is split into a chasm along it, 9 blocks wide and 27 deep (from 10 blocks ahead of you), cracks running out 34 where its head lands. |
**The great spells' living shapes** (the user's ask: "use geckolib for animations and also use unique and well-crafted detailed
models"). Each of Dao Integration's and Void Shattering's spells comes as a living shape of its own, a GeckoLib entity (`SpellConstruct`,
its kind one of thirty: Dao Integration's seventeen, the dragon, the spirit tree, the bird, the flame's seed and its pillar, the qilin,
the seal, the tortoise, the whirlpool, the tiger, the vortex of swords and the colossal sword, the ghost foundation's procession and gate
of the dead, the Heaven-Demon Avatar of both paths and its two hands, heaven's palm and the demon's claw; Void Shattering's thirteen, the
jade storm cloud, the void tree's roots, the Golden Crow, the sun, Buzhou's broken pillar in its chains, the dome of the earth's rock,
the Weak Water's fall, the Kun, the sword of light, the sword prison, the Nine Nethers' rings of ghost fire, the Naihe Bridge's spans, and
the Heaven-Demon fist), drawn see-through and full bright with its glow (`SpellConstructRenderer`,
GeckoLib's `AutoGlowingGeoLayer`). Its spell moves and turns it tick by tick (on every watcher's screen) and calls its moves: the
dragon's roar, the bird's stoop and flare, the seed's bloom, the pillar's eruption, the qilin's rearing, the seal's stamp (its face's
four characters of seal script spreading over the ground round it), the serpent's strike, the whirlpool's burst, the tiger's pounce
and its claw, the swords' fusing, the gate's slam, the avatar's two strikes; the cloud's flash at each volley, the roots drawing back,
the crow's strike, the sun's collapse, the pillar's impact, the veins sinking, the water drying up, the prison's last two swords
meeting, the Nethers' sealing, the fist's impact. No glyph drawn on any of them makes a swastika
(`Fire#glyph` draws another in its place). A shape forms in its first pose and fades in; a spell ended lets its shape fade out over half a
second (`SpellConstruct#dissolve`), and the flame's seed and the vortex of swords fade into the pillar and the sword they become.
Every move and enter keys each bone its shape's loop moves (what it leaves out goes on with the loop's own motion) and ends where the
loop begins, so nothing snaps from one to the next; checked in game frame by frame, every bone logged (2026-10-24). They are never
saved. The five spirit beasts are made of their elements (the user's ask: "made out of the element they are cast from rather than
looking like actual animals"): the dragon of living wood, the bird of flame, the qilin of rock and molten gold, the tortoise of black
water under its dome of light, the tiger of steel and sword-light; the true beasts they first were are kept for later in
`tools/spell-art/stored` (`java SpellArt.java --stored <dir>` writes them again; their files go back into the assets as they are). The
Immortal Realm's True Dragon is made here too (`java SpellArt.java --primordial <assets>` writes it among the demon beasts'). The
models, their textures and
animations are written by code (`tools/spell-art`, run with JDK 22 or later: `java SpellArt.java <assets> [ids]`, and
`java Preview.java <assets> <out dir> <id>` to draw what it wrote), as the demon beasts' are (`tools/beast-art`); a model's every face
is painted at its own density, so a thin feather or flame takes texture only on its two broad sides. Their icons too
(`java Icons.java <assets>`).

**Sacred Vessel's, Entering Nirvana's and True Immortal's shapes** (2026-10-24) go the same way: Sacred Vessel's thirteen
treasures (the swallowing gourd on its vine, the bodhi branch hung with the seven treasures, the wind-fire wheel, Laozi's
furnace, Xirang's clod, the nine cauldrons, a sea-fixing pearl, the ocean-sealing vase, the binding ring and its golden ropes
reaching to what they bind, the dragon scissors, the karma mirror, the soul-locking pagoda, the Heaven-Demon Bell);
Entering Nirvana's fourteen of death and rebirth (the seed of withering rebirth and its flower, the wheel of the seasons, the
undying ember, the pyre's ring of burning cribs, the gravestone on its tortoise, the standing stones, the frozen moon over its
well and the moon of ice that falls, the sword grave of twenty-four buried swords, the reborn sword in its white flame, the White
and the Black Impermanence, the Book of Life and Death, the Heaven-Demon Eclipse); and True Immortal's thirteen of the beginning
(the cyclone of the primal wind, the seed of creation under its dome of living vines, the three braided pillars of Samadhi
fire, the flower of chaos-fire, Houtu's hand, the falling continent, the glacier of seracs, the ring of the first sea's waves
round its whirlpool, the heaven-slaying sword, Pangu's crescent axe, the walls of Fengdu, the helix of ten thousand souls, the
sphere of chaos). Each was checked in game, its moves frame by frame (`tools/spell-art`: `Vessel`, `Nirvana`, `Immortal`; their
icons `VesselIcons`, `NirvanaIcons`, `ImmortalIcons`).

**The spells of Four Axis and below, made over** (2026-10-25, the user's ask: "overhaul any spells you think need it (i think all the ones
4 axis and below should get looked at because they were done before geckolib and some look not great)"). Those drawn by hand out of
flat pictures and particles are living shapes now, as the great spells' are, their workings as they were (`tools/spell-art`: `Axis`
for the elements' and both paths', `Underworld` for the ghost path's):
- **Fire**: Nine Suns Descend's falling suns (fire boiling in cells, five tails of flame behind each, a burst where it lands), the phoenix of
  Nirvana (rising before you, folding its wings round you as you fall, and you reborn out of it), Phoenix Descent's bird of flame flown at
  its mark, Blazing Meteor's burning rock.
- **Wood**: Myriad Vine Binding's vines coiling up round what they bind and crushing, Heaven-Piercing Bamboo, the Lotus of Rebirth opening,
  the Thorn Spear Forest thrust up out of cracked ground.
- **Earth**: the earth golem (a GeckoLib model of its own, rising out of the ground and pounding), the Mountain Seal's talisman hung over
  its peak in chains staked round it, the Falling Mountain's peak, Earth Dragon Surge's dragon swimming through the land at the surge's
  front, its coils arching up out of the ground behind its head, the ridge of spikes bursting up in its wake.
- **Water**: Absolute Zero's coffin of ice (shattered by a blow).
- **Metal**: the Heaven-Severing Sword's stroke, Sword Domain's wheel of swords, Sword Rain's ring of swords and each sword that falls.
- **Both paths**: the palm thrust out along the twined light, the mantle's two rings, the Devouring Seal's maw biting, the claw's four
  talons of black horn raked down from over you through the place and drawn back into the sky, their gouges left burning, the vortex and
  pillar of the two made one.
- **The ghost path**: the cold fire kindled in your hands, the Ghost Fire Bolt itself flying, the wraith of mist a Soul Dash leaves, the
  wailing face over you and its cries flying out, the Yellow Springs' tide with hands of the dead reaching out of it, the Marrow Ward's
  ribcage of bone worn on you, the core's burst, the King's Decree unrolled over you with the Ghost King's seal (王 at its heart) under
  you, the pools of the Nine Nethers a step goes in and out by, Yama's tablet cast down behind the one judged, the Chains of Hell lashing
  up out of a way to hell at your feet and winding round every foe (links of black iron, ghost fire running along them, drawn by hand:
  `TendrilRenderer`), the Wheel of Samsara turning at your back, the six pillars of cold fire; Soul Rend a beam of the Nine Nethers' dark
  (`SpellField`).
They are made for the day as well as the night: GeckoLib's glow lays a shape's glowing texels over what is behind it, it adds no light,
so a pale see-through haze over a bright core reads tan or grey against a day sky; their hazes are kept faint and their fire saturated.
Each was checked in game. Two of the spells' own faults found doing it are mended: Earth Dragon Surge's spikes hid its dragon (they burst up
behind its last coil now, `EarthSpells#SURGE_WAKE`), and Nine Nether Step looked at the ground far ahead went nowhere (the body under the
eye's place sank into the ground and backing off along a level look never left it; it rises out of the ground first now). No glyph
makes a swastika, nor two opposite arms of a cross turning one way (`Fire#swastika`).
**Tears in space** (Void Shattering's, the user's ask: "make sure ... the rifts and tears/cracks in space looks cool"). What comes
through space comes through a tear in it: a `SpellConstruct` with no model, drawn by the client's own hand (`RiftRenderer`, as a
Heavenly Being's Spatial Tear is, but greater; its size its length in blocks). Its rim is ragged and crackling, white-hot at its very
edge, glowing the colour of what comes through it (`SpellConstruct#tint`: the sun's gold for the crow and the sun, the earth's amber
for Buzhou, the Weak Water's pale blue, the northern abyss's deep blue, sword light's white, ghost fire's teal, gold for the Void
Shatter; the void's own violet for the void tree's roots), and haloed; within it is the void, black, a nebula of its colour turning
slowly round its heart, stars twinkling, motes of light drawn in; round it space is cracked like glass, cracks running out from its rim
and forking, shards of space breaking off its edge and tumbling away. It opens as it forms, a slit that widens with its cracks running
out after it, and closes as its spell lets it go. Four kinds: a tear standing in the air, turned to whoever looks at it, upright or
lying across the sky as a slash (`VOID_RIFT`, its yaw turning it on the watcher's screen: the crow's, Buzhou's and the
sword prison's ten upright; the sun's and the roots' slashes across the sky, the sun's shrinking away once its sun is out, the user's
ask, 2026-10-24, the two had overlapped), or, pitched 90, lying flat in the sky open below, its shards falling out of it (the Weak
Water's, the user's ask, 2026-10-24: its water falls out of the rift's underside, not past an upright slit); an abyss lying open in the ground, its shards
rising out of it (`ABYSS_RIFT`: the Kun's, the Nine Nethers', the one under the sword prison); a cut along a line, running out as fast
as the stroke that cut it (`RIFT_LINE`: the Severing Sword Light's); and space shattered round a point like a struck pane, pieces
fallen out of it showing the void (`SHATTERED_SPACE`: the Void Shatter's).

**The void tree's grasping roots** (Void Withering's, the user's ask, 2026-10-24: "having branches actually reach out and grab things
would be cool"): each root that seizes a foe is a `SpellConstruct` of its own (`VOID_TENDRIL`) that knows whom it holds (synced to its
watchers), drawn by hand (`TendrilRenderer`): from the rift's underside down to its catch, wherever that is hauled to, aimed afresh each
frame, a tapering root of the void tree's black wood, gnarled, ridged and thorned, lashing out (a third of a second), then winding twice
round its catch from its chest to its knees, writhing as it holds; two threads of green-white life wind up it in swells running up toward
the rift, drops of the life it drinks well up it from its catch, and its catch glows where it is held. Let go, it unwinds and draws back up
into the rift as it fades.

Cultivators cast these spells too (see Sect members: Cultivators cast spells), by the same code and with the same harm, but their
spells never wound the land. Any caster, player or cultivator, goes through one kit (`HeavenSpells#level`, `#cultivation`, `#tell`,
`#carvesLand`, `#fightsWith`); a player's own (messages, inventory, the PvP rule, creative play) is asked of a player only.

Each spell's description in the Spells tab gives its numbers; the constants at the top of its element's class set them. Harm
grows by realm: about 5 at Qi Refining, 8-16 at Foundation Building, 16-30 at Core Formation, 30-60 at Nascent Soul, 60-150 at
Heavenly Being, 150-300 at Four Axis, 450-600 at Dao Integration, 1,500-1,600 a blow at Void Shattering (100-400 a second for
what lingers), up to 3,500 a blow at Sacred Vessel, some 6,500-7,000 in all at Entering Nirvana and 60,000-75,000 in all at
True Immortal (its leap of x10); qi costs likewise (8-20 at Qi Refining up to 1,000-2,000 at Four Axis, 2,600-3,800 at Dao Integration, 9,000-12,500
at Void Shattering, 20,000-27,000 at Sacred Vessel, 44,000-58,000 at Entering Nirvana and 380,000-500,000 at True Immortal).

**Wounds in the land.** From Nascent Soul up the great spells leave the land the way a walking disaster would: meteors, suns,
phoenixes and falling mountains blow out craters (burnt to magma and blackstone, or broken to rubble), quakes and seals split it
in fissures and sink it, the Heavenly River scours a channel, the Boundless Sea leaves a lake in a crushed basin, Piercing Sword
Light bores a tunnel, Mountain Cleave cuts a slot through hills, and the Heaven-Severing Sword's crescent, some 110 blocks across,
slices through whatever its blade passes through for 120 blocks: a slit cut in the land 2.5 blocks tall at its middle (it was 10,
then 5; since 2026-10-24 the lower half of its blade's height, the ground under it still scoured: `MetalSpells#SEVER_CUT_SHARE`;
what it strikes, its whole blade) and thinner toward its tips,
at the caster's chest, through hills and mountains (their tops left standing), its far end cut in the crescent's curve
(`MetalSpells#severThickness`, `#severLag`; the client draws it to the same numbers). Its way is asked to load as it is cast and
kept loading just ahead of it, since 120 blocks (and its tips) run past the usual simulation distance; land that was never made before is made
meanwhile, and the slash waits at its edge until it is. Every block goes by the same rule as the rest of the spells' terrain harm
(`HeavenSpells#carvable`: nothing that holds items, nothing harder than obsidian, nothing a raised barrier shelters, nothing the
caster couldn't dig) and is gone for good, dropping nothing; a few pieces are flung off as debris. A big wound is cut over
several ticks, nearest its heart first, 2,500 blocks a tick for all of them together, shared out evenly among the wounds
underway so a small one isn't kept waiting behind a great one (`Devastation`), so no tick has to take it all.

**How great by the realm** (the user's ask, 2026-10-23): the great spells' wounds grow with their realm as a golden core's
blast does (`Devastation#scale`: the realm's blast radius against Four Axis's, `CoreDetonation#radius`): Nascent Soul's are
0.56 of Four Axis's, Heavenly Being's 0.78, and Four Axis's own the yardstick, the Heaven-Severing Sword's scale; Dao Integration's
1.28 (the Azure Dragon's fissures to 51, the bird's burning trench 5 round and 3 deep along its 154 blocks, One Flame's glassy pit
10 round, the qilin's stride craters, the seal's land sunk 20 round and split to 40, the whirlpool's lake basin 23 round, the tiger's
four gouges 102 long and 4 deep, the colossal sword's pit 19 deep and its cross of slots 60 out each way). **Not only their
wounds** (the user's ask, 2026-10-24: "make sure the scale of spells increases with realm not just the destruction capability"):
the spells of the realms after Four Axis are greater in every way by the same measure (`HeavenSpells#greatness`, `#span`), their
reach, their areas and their living shapes' size alike (`SpellConstruct#sizedFor`): Dao Integration's reach 82 where Four Axis's
would reach 64, its dragon 54 blocks long, its bird's wings 53 across, its seal 36 blocks square, its pillar of fire 118 tall;
Void Shattering's 1.84 times Four Axis's (its reach 118, Buzhou's pillar 59 blocks long and its fissures out to 70, the sword light
147 long, the crow's glassy crater 13 round); Sacred Vessel's 2.13 times, Entering Nirvana's 2.41 and True Immortal's 3.41 (its reach 218, its continent 67 blocks across, its sword's blade 94 long). Only the
spells meant to lay the land waste go by it (craters, fissures, basins, channels, bores, cleaves; the sizes above); the small
carvings of the lower realms (a cleave's slot, a cave) stay as they were. Water and wood were brought down beside metal and earth: Frozen Field reaches 64 blocks (was 100) and holds for 3 s,
Absolute Zero holds 5 s and shatters for 60, Boundless Sea and Water Prison hold for less, the World Tree drinks 10 a second for
12 s, Myriad Vine Binding and Heaven-Piercing Bamboo strike fewer and softer, Lotus of Rebirth and the Spring of Myriad Life heal
less.

**Commands (op):** `/heavenmethod learn <id>` (known whatever stands in the way, understood as far as the realm),
`/heavenmethod forget <id>`. (The layer it once took and `/heavenmethod progress` went with the settling, 2026-11-16.)

Code: `HeavenMethod` (the fifty-five, their ids and realms), `HeavenState` (what you know, saved; how far understood, from your
stage), `HeavenMethods` (who, the gate, the rate, learning), `HeavenPassives`, `MethodLayers`, `Spell` (the ninety element spells, by element,
realm and layer), `HeavenSpells` (the kit: who is spared, targets, what lingers, temporary blocks, the elements' qi harm), `SpellAura`
and `SpellAuras` (wards and auras, synced), `FireSpells`, `WoodSpells`, `EarthSpells`, `WaterSpells`, `MetalSpells`, the spell
entities `SpellProjectile`, `SpellField`, `SpellBlock`, `EarthGolem`, `DirtTide`, `SpellFx` (passing moments) and
`Devastation` (craters, fissures, channels, the slash's canyon; budgeted); client
`SpellRender`, `SpellModels`, `SpellProjectileRenderer`, `SpellFieldRenderer`, `SpellBlockRenderer`, `SpellAuraLayer`,
`SpellAuraWorld`, `ClientSpellFx`, `HeavenLangText` (the methods' and spells' English). Tests: `HeavenMethodsGameTests`,
`ElementSpellsGameTests`.

## The Inner Realm

After **10 seconds of meditation** the screen fades to black and your soul turns inward: you open your eyes on your own
island in a void, while your body stays sitting where you were (other players see it, in your skin). Meditation inside is
**x1.25** as fruitful and its years cost x1.25 fewer (the retune of 2026-10-27: it was x1.5, and saved no years), and it still
gets the mats, pedestals, height and biome bonuses from around your body; suppression and the Upper Realm's x10 also follow the
body. The ghost path's and the Demon Path's meditation are x1.25 inside too, on the qi where the body sits. The Cultivation
tab shows it so: while you're inside, the server tells it the boost and the elements' qi about your body (`ModPackets#INNER_PLACE`,
client `ClientInnerPlace`; till 2026-10-27 the tab reckoned them from the island and showed the mats and pedestals gone, though
they counted all along).

**The dead turn inward too** (the user's call, 2026-10-19), from anywhere, the Netherworld included (the living still can't
there): their ghostly form sits on where they meditated, in the dead's light (a Ghost King's crowned, seen as the dead are),
and a heart demon reaches them and they it, as it does the living. Nothing else about the island changes.

- **Walk freely.** The island is yours to walk, and you can step off it: a step below its top an unseen floor (barrier
  blocks) runs 48 blocks out from its middle, walled 3 blocks high round its edge, so there's room to walk off into the
  distance and to fight a heart demon, and no falling off (should you get past the wall anyway, you're set back on the
  seat). No digging or building; what a creative player breaks of the island or its floor is whole again 2 seconds
  later.
- **Leaving:** press the meditate key (**H**) to stop meditating; the eyes open back in your body.
- **Your body:** anything that hits it pulls you back to take the blow; being pushed or moved does too. Hostile mobs near
  it notice it, and the chunks around it stay loaded while you're away. Logging out inside puts you back at your body.
- It's an ability (on by default) that can be switched off on the Abilities tab or the ability wheel. No tribulations from inside.

**Soul Crystal.** The island is frosted crystal tiles, see-through so the leylines and the core show beneath. A tile lights
up under your feet and fades as you move on. Its colour follows your cultivation: smoky slate at Qi Refining, through
blue, to pale white-gold at Four Axis. Unbreakable, no item. Code: `SoulCrystalBlock.java`, `client/SoulCrystalColours.java`;
textures `block/soul_crystal(_lit).png`.

**Surges on the island** (with the screen games too, see above):

- **Qi wisps:** six wisps of stray qi drift onto the island one after another; walk into them before they fade. Each is
  worth 6 seconds of meditation; gather half for Qi Harmony.
- **Leyline sequence:** tiles light gold one by one (3 at Qi Refining, up to 6); then walk onto them in the same order
  within 20 seconds. Other tiles don't count. Worth 30 seconds of meditation and Qi Harmony.
- **Heart demon** (Nascent Soul and up, at most once every 5 minutes): your own shadow rises at the island's edge and
  attacks, with 80% of your max health and blows of 10% of it. Slay it for 2 minutes of meditation and Qi Harmony. If it
  would kill you, it wins instead: you're thrown back to your body with 30% of your qi gone and Nausea. It fades after a
  minute. Fights there never break the meditation. Code: `HeartDemonEntity.java`, `client/HeartDemonRenderer.java`.

The sky is your cultivation made visible (`InnerRealmSkyRenderer.java`), drawn in place around your island:

- **Leylines** of qi 26 blocks below the island, with qi pulsing inward along them. Every stage grows more lines and
  branches, and each player's web is their own (seeded by their UUID), so it grows rather than changes.
- **Qi Refining**: almost black, a few faint threads. **Foundation Building**: a web, the first stars.
- **Core Formation**: a solid, faceted golden core beneath the island, larger each stage; gold shards orbit and fuse into
  it (8, 5, 3, then none) and qi motes spiral in.
- **Nascent Soul**: the core becomes you, in your own skin, see-through and meditating, wrapped in black mist that
  thins each stage and is gone at Grand Perfection. Nebula colours and a faint aurora appear.
- **Heavenly Being**: brighter aurora, pillars of light rising from the lines. **Four Axis**: a celestial sky, and the
  lines rise up and meet far overhead.
- The island grows with the realm: radius 3 at Qi Refining and one more each realm, 13 at True Immortal (`InnerRealm#islandRadius`;
  the README said 3 to 8, from before the realms past Heavenly Being, until 2026-10-24).

Code: `InnerRealm.java` (entering, leaving, the island, `ENTER_AFTER_TICKS`, `FADE_TICKS`, `CULTIVATION_BONUS`),
`InnerBodyEntity.java`, `client/InnerRealmFade.java` (and `client/mixin/ReceivingLevelScreenMixin.java`),
`client/InnerRealmSkyRenderer.java`, `client/InnerBodyRenderer.java`, `client/LotusPose.java`. The dimension is
`inner_realm` (at Y 128, each player's island in a slot of its own, 4096 blocks apart in a grid from the origin, handed
out the first time they need one and kept for good, so no two players share an island: `InnerRealm.Islands`).

## The ability wheel

Abilities can be switched on and off without opening the menu: **hold Z** (rebindable: "Ability Wheel (hold)") and an
eight-slot wheel opens in the middle of the screen. Point toward a slot (the direction is enough, the pointer needn't be
on it) and **click** to **select** that ability; **click it again**, **right-click**, or press the slot's **number** (1 at the
top, then clockwise, shown beside each slot) to switch it on or off now (or carry it out, for an act such as the Spatial
Tear); do as many as you like, then let go of the key to close it.
The middle names the ability under the pointer, whether it's On or Off, and "Selected" for the selected one. A slot's rim
is gold with a green lamp when its ability is on, grey and dimmed when it's off; the selected one is ringed in cyan, as the
spell wheel rings its readied spell.

**The selected ability** is switched by **X** ("Use Selected Ability", rebindable) without opening the wheel, the way C
casts the readied spell: Qi Flight on and off, the Spatial Tear opened, and so on. It's shown in a slot right of the hotbar
(its icon, "Ability" over it, its key in its corner; the frame jade and a green diamond in its corner while it's on: The
top-left corner, below), and each switch by key says "Qi Sense: On" above the hotbar once the server has done it. It's saved with
your cultivation; with none selected, X says how to select one. For a key of its own for any slot, bind the eight **Ability
Wheel Slot** keys in Controls (unbound at first). X and C are also vanilla's creative hotbar activators: Minecraft gives
each key to one binding only, so the mod's bindings are given presses on a key they share as well (`KeyMappingMixin`).

You keep moving while it's open: walk, jump (double-tap for Qi Flight), sneak and sprint all work, toggled Sneak/Sprint
included. Only the view can't turn, since the mouse is pointing at the wheel. The wheel only opens once you've awakened
an ability; a mortal pressing the key just sees "No abilities awakened yet." above the hotbar.

**Arranging it:** cultivation menu, Abilities tab, **Arrange Wheel** (the button switches back to the **Ability List**).
The wheel is on the left, your awakened abilities on the right (gold-framed if already on the wheel):

- drag an ability onto a slot to put it there; if it was already elsewhere on the wheel, it trades places with what was
  in that slot
- drag a slot onto another slot to swap them, or off the wheel to empty it (right-click a slot also empties it)

A new cultivator's wheel starts with the abilities in menu order, and saves from before the wheel get that default too.
It's saved with the rest of your cultivation and kept through death. An ability placed on the wheel that you haven't
awakened (or can't use under a lower realm's suppression) shows as an empty slot.

**Icons:** every ability has its own 32x32 icon (`textures/gui/ability/<id>.png`, drawn whole at whatever size is asked,
so the art can grow without code changes), shown on the wheel, in the editor and
beside its name in the ability list: Qi Sustenance a red rice bowl with qi rising like steam, Qi Flight the golden core
borne up on azure qi wings (it was a sword on a cloud until Sword Flight came), Qi Sense an eye ringed by the five
elements' motes, Consciousness Domain a lattice sphere around a bright soul, Realm Suppress a mountain pressing down on
red chevrons, the Inner Realm a floating island with a blossom tree, Sword Flight a sword with streaks of light behind it;
the ghost abilities' are under The Netherworld. A new ability needs a PNG of its own there.

Spells don't go on this wheel: they have their own (hold V, see The Netherworld).

Code: `client/AbilityWheelScreen.java` (the held wheel), `client/QuickAbilities.java` (the selected ability, X and the slot
keys), `client/AbilityWheel.java` (icons, slot layout and drawing),
`client/CultivationScreen.java` (the editor), `PlayerCultivation` (`WHEEL_SLOTS`, `setWheelSlot`; NBT "AbilityWheel"),
`CultivationManager#setWheelSlot` (packet `set_wheel_slot`); tests in `AbilityWheelGameTests`.

## Sword Flight

From **Foundation Building Early**, a cultivator can ride a sword. Hold any sword in your main hand (vanilla or modded:
anything that is a sword or in the `swords` item tag) and **double-tap jump**, as for Qi Flight. The sword leaves your
hand and lies flat under your feet, point first the way you look; you stand on it sideways, the leading arm raised
toward the point and the other held out behind, and a glowing azure trail streams out behind you with a few glints of
sword light left hanging in the air. Look down in first person to see the blade under you.

- **Cheaper, slower.** It costs less qi than Qi Flight and flies at **75%** of its speed (sprinting doubles both as
  usual). That speed is fixed from the day it awakens: no realm, stage or gear makes the sword faster (NPCs' swords
  neither), so Qi Flight stays the way to fly fast. Qi per second by realm: Foundation Building 7, Core Formation 18 (Qi Flight 28), Nascent Soul 45 (55),
  Heavenly Being 48 (60), Four Axis 110 (150). A full Early pool rides for about a minute at Foundation Building and Core
  Formation. Like Qi Flight it never runs out in the Upper Realm or from Heavenly Being on, and it stays finite in the
  lower realms through Core Formation even in the full Immortal set; in that set Nascent Soul Late and Grand Perfection
  ride forever there.
- **The sword takes no wear** from being ridden.
- **One flight at a time.** Only one of Sword Flight and Qi Flight can be switched on; switching one on (Abilities tab or
  the ability wheel) switches the other off, and both can be off. With Sword Flight on you need a sword in hand to fly,
  and putting it away mid-air drops you; with Qi Flight on a sword in hand is just held. When your golden core forms,
  Qi Flight comes on and Sword Flight goes off (a chat line says so); a save from before this rule with both on keeps
  Qi Flight the same way. NPCs aren't bound by this: they pick whichever suits them as they go (below).
- Running dry, falls, the Spatial Gap and Realm Suppress work as for Qi Flight: out of qi you drop (flight returns at 5%),
  falls hurt, no flight in the Gap, and pressure that holds you below Foundation Building grounds you.
- **Changing worlds.** Flight is kept when you pass into another dimension however you go (a ghost crossing into the
  Overworld, a command's teleport): vanilla's teleport between dimensions doesn't resend what a player may do, so the client
  fell back to walking until something else resent it; `QiFlight` now resends it on every change of dimension.
- A chat line marks the day it awakens; the ability is on by default. It's appended to new wheels (slot 7); a wheel saved
  before it existed has to have it dragged on.

**NPC cultivators** ride their swords too: every one from Foundation Building up carries one. They ride wherever they fly
(journeys, seclusion, returning to their grounds, chasing a flier, fleeing), except that one able to fly on qi switches
to Qi Flight while in a fight or running from danger, where speed matters more than qi.

Code: `SwordFlight.java` (rules, speed, syncing riders to nearby players: packet `sword_flight`), `QiFlight.java` (runs
both flights for players), `Realm` (the sword/sec column), `CultivatorNpc` (`isSwordFlying`, mode choice in `tickQi` /
`setQiFlying`), `client/SwordFlightClient.java` (the sword underfoot and the trail), `client/SwordStance.java` and
`client/mixin/LivingEntityRendererMixin` (the sideways stance), `client/mixin/ItemInHandLayerMixin` /
`ItemInHandRendererMixin` (the hand left empty); tests in `SwordFlightGameTests`.

## Meteor Flight

**Qi Flight's fast mode** (the user's ask, 2026-10-23, after a "Viltrumite" flight they saw in a video). Qi Flight itself, and
the free flight of the dead and of a Ghost King's form, now fly at **creative flight's own speed at every realm** (11 blocks a
second, 22 sprinting), so even a True Immortal can make fine adjustments; swiftness is this ability's. From **Core Formation**
on either path, **Meteor Flight** (Abilities tab, the wheel, X; **off by default**) switches it on and off:

- **Hold forward to fly where you look**, free of gravity, your body laid out flat along the way you go (head first diving,
  upright climbing, a fist out ahead; others see it too). Forward alone cruises (40% of your top speed, never slower than Qi
  Flight's sprint); **sprint** speeds you up over a second and a half to your realm's **top speed**: Core Formation 45 blocks a
  second, Nascent Soul 60, Heavenly Being 75, Four Axis 95, Dao Integration 115, Void Shattering 135, Sacred Vessel 155, Entering
  Nirvana 175, True Immortal 200, each stage 4% more (`MeteorFlight#topSpeed`). Let go of forward and you hover and steer as in
  normal flight, the momentum running off.
- **Sprint held, the ground doesn't land you** (the user's ask, 2026-10-23): swooping low no longer sets you walking the moment
  you touch it (vanilla ends flight on touching ground; `MeteorFlightClient#keepAloft`, from `mixin/MeteorFlightMixin`). Let go
  of sprint to land. Meeting the ground (or a ceiling) at an angle, you **slide along it at your speed** rather than losing it.
- **The bulldozer** (the user's ask, 2026-10-23: running into things at speed stopped you dead). Flying faster than Qi Flight's
  sprint with **sprint held**, at any realm, the way ahead is cleared before you reach it, so you keep your speed:
  - **What's swept:** your body's own box (a hair wider), swept along the way you go every half block, out to this tick's
    move and three ticks more (+1.5 blocks; at most 48): so the reach grows with your speed (`Bulldozer#sweep`, `#reach`). A
    swept box rather than a single ray, so nothing the feet or shoulders would hit is missed, and nothing between ticks skipped.
  - **Only obstacles:** blocks you'd collide with (grass and flowers you fly through), and **never the ground under your feet**:
    skimming low clears what stands up ahead and slides along the floor, no trench. The hole is your own size; the ablaze carve
    (below) is the big tube.
  - **On your screen at once, settled by the server** (client-side prediction and server reconciliation, as vanilla does for
    a block you mine): your client clears the blocks immediately and tells the server (`meteor_doze` C2S, with a prediction
    sequence); the server takes what may go (`MeteorFlight#bulldoze`: flying in Meteor Flight with forward and sprint held,
    going fast as the server itself sees you (a quarter of the bulldozer's speed at least, its own measure lagging a flier
    setting off), in a cone ahead of where you look near where it saw you, and the great spells' rule, `HeavenSpells#carvable`)
    and acknowledges; whatever it refused (a sect's grounds, spawn protection, a formation's shelter) reappears and stops you as
    any wall. Waiting on the server alone left the wall standing on your screen for your latency, which is what stopped you.
    (Before the bug sweep of 2026-10-23 the server took any block within 72 of a hovering flier on its client's word, 384 a
    packet: a modified client could clear the land about it.)
  - **Cheap:** at most 384 blocks a tick however many words come, gone for good and dropping nothing; a few crumble with sound
    and pieces (yours at once, others' from the server). Off with the gamerule `meteorFlightSmashes` (your client is told, so it
    doesn't predict). **The dead don't bulldoze or smash** (they touch nothing of the living world), nor predict it.
- **The land has to keep up.** Minecraft makes and sends land as you go: where it hasn't come yet within a second and a half's
  flight ahead, you're slowed to reach its edge no sooner (`MeteorFlightClient#landAhead`), so you never fly into nothing; over
  land already made you go at full speed.
- **The sound barrier.** Past 60% of your top speed (60 blocks a second at most, so the high realms break it too where the land
  holds them back) it breaks: a boom (heard by all near) and a ring of air left hanging where it broke, then a white vapour trail
  behind you. Once, until you've slowed well below it again (and at most every three seconds).
- **Ablaze (from Nascent Soul).** Hold 90% of your top speed or more for two seconds, or fly **flat out** (sprinting, as fast as the
  land ahead lets you: your client says so) no slower than 54 blocks a second, and the heat rises. (A True Immortal's 90% is 180
  blocks a second, faster than land never made before comes: held back by it, it once caught alight and went out for good, the
  user's report 2026-10-23.) Within half a second you
  are **engulfed in flames** (only a sight: nothing burns, you take no harm), as in the video: your body itself turns to glowing
  gold, your skin showing dimly through, with flame flowing back over it (`SpellAuraLayer#meteorHeat`; no little flames or glow
  thrown about you, the user's word). **In first person too** (the user's ask): your arm glows gold with the flame flowing over
  it (when your hand is empty, as Minecraft shows it then), and fire burns all the way round the screen's edge: one front of
  flames, each its own height and changing as it goes (not rows of little flames alike), flowing from the bottom's middle out,
  up both sides and over the top, deepest at the bottom's corners and lowest under the hotbar, yellow-white at the edge to red at
  the tips, under the whole HUD so the hotbar and bars stay readable; the middle is left clear to steer by. Cooling, the fire
  dies down to the edge, which glows red and fades with you (`MeteorFlightClient#renderHud`, drawn first by `mixin/GuiMixin`). While ablaze and pressing on, **you smash through what's in your way**: a tube three blocks across about
  your body, torn open a little ahead of you as you go (`MeteorFlight#carve`), gone for good and dropping nothing, a few pieces
  flung aside. It follows the great spells' rules (`HeavenSpells#carvable`): nothing harder than obsidian, nothing with things
  kept in it (chests, furnaces), no barrier, nothing a formation shelters, no ground you couldn't dig (spawn protection, Adventure
  mode, a sect's grounds); what it can't take stops you as any wall. The gamerule **`meteorFlightSmashes`** (on by default)
  turns the smashing off for the whole server. **Slowing, you cool off**: the flames go after about four seconds, then your
  body glows red, fading over about four more.
- **Seen by others** as by you: laid out, golden, cooling red. While you fly fast (and two seconds after) the server tells
  those watching where you are outright each update (`mixin/ServerEntityMixin`): vanilla tells one who starts watching a moving
  player where it is, but counts later moves from where it last told the others, so at these speeds a newcomer saw you blocks
  ahead of where you were for up to twenty seconds.
- **Qi.** Flying fast costs **three times Qi Flight's qi**; from Heavenly Being on never more than you gather, so it never runs
  you dry (Qi Flight never does there either). Hovering in it costs what Qi Flight does. The dead's free flight costs nothing.
- **Not** in space (its own flight, swifter still) or on the Soul River, nor on a sword, nor in creative. **In the Spatial Gap only
  from Void Shattering on, in a Void Breach only from Entering Nirvana on** (the user's ask, 2026-11-06; either path as wielded,
  `MeteorFlight#flownIn`): there it flies as anywhere, and a breach's current no longer carries one who has it switched on
  (`QiFlight#carried`), its pressure, shards and Vestiges all as ever; flown down out of the bottom of a breach, one comes out in
  the Jade Firmament's sky. The gap's lower layers stay thick (`LOWER_SINK`) for this flight too. Without it switched on, or
  below those realms, the gap is flown at Qi Flight's speed and a breach carries one up as ever. In the Spatial Gap, Meteor Flight
  switched on also gives Qi Flight (and the free flight) the speed it had there before, forward held or not (the user's ask,
  2026-10-23; `QiFlight#speedIn`: Void Shattering 2.4 to 3 times creative flight's, Sacred Vessel 3.2 to 3.8, Entering Nirvana 4
  to 4.9, True Immortal 6 to 7.2; creative speed below Void Shattering, as it always was); switched off, creative speed. Space
  keeps its own speeds either way, unchanged (The Astral Realm). Nobody flies on the Soul River, whose current carries the living.
- **No flying punches** (the user's call).

Code: `MeteorFlight.java` (speeds, cost, the barrier, the heat, the smashing, the bulldozer's server side, syncing: packets
`meteor_streak` and `meteor_doze` C2S, `meteor_state` and `meteor_boom` S2C), `Bulldozer.java` (the sweep, the reach, what looks
carvable), `client/mixin/ClientLevelAccessor` (vanilla's block prediction, for the bulldozer), `QiFlight.java` (normal speed for all, the cost, room on the server for a second of top
speed a packet: `#moveAllowanceSq`), `ModGameRules#METEOR_FLIGHT_SMASHES`, `client/MeteorFlightClient.java` (steering, the land
ahead, the pose, the heat at the screen's edges, trails and rings), `client/SpellAuraLayer` (the heat on the body, and on one's
arm in first person), `client/mixin/MeteorFlightMixin` (the flight, in place of `Player#travel`),
`client/mixin/LivingEntityRendererMixin` and `HumanoidModelMixin` (laid out); tests in `MeteorFlightGameTests`.

## Soul Projection

From **Nascent Soul Early** on either path, a cultivator can send their nascent soul out of the body (born of the ghost path,
it is that path's: its strength, ghost qi for its costs and the ghost path's fall; see "The two paths"). Switch **Soul
Projection** on (ability wheel or Abilities tab) while standing on steady, dry ground with at least 10% of your qi: you sit in meditation for
**5 seconds** while the soul gathers itself (moving or being hurt breaks it off), then it rises out. Switch it again to
call it home: it is drawn back along its tether for **5 seconds** and you stand up where your body sat. A chat line marks
the day the soul forms, and the ability goes into the first empty slot of your wheel.

- **The body** stays sitting cross-legged where you left it, in your skin and armor, with your health and your armor's
  protection, **in the form you set out in**: set out in a Ghost King's form (or as one of the dead) and it sits on in that
  light, crowned for a Ghost King, seen as that form is (by everyone in the Netherworld and by the dead; elsewhere only by
  those who perceive souls, as clearly as they see a soul; always by you). You're told whenever it is hurt (a warning, and its
  health on screen), monsters nearby go for it, and if it is slain your soul dies with it. Players can only hurt it where
  they could hurt you (PvP).
- **The soul** is you, flying free of gravity through stone, wood and earth: it moves the way you look (look up and press
  forward to rise), jump and sneak lift and lower it, sprint doubles its pace, and it carries its momentum. It has its own
  hearts, **by the ghost path alone** (the user's call, 2026-10-19; `PlayerCultivation#soulHearts`): **1, and 3 more for
  every stage your ghost path stands past Nascent Soul Early** (10 at its Grand Perfection, 13 at Heavenly Being Early, 34 at
  Four Axis Grand Perfection). The heaven path adds none: a soul born of the heaven path alone sets out on 1 heart however
  high it stands (its tether still grows with it). They are all its own: constitution's points and your body's health count
  for nothing there. **Out of
  every body they never heal**, and what the soul loses it keeps: coming home you have the body's health, not the soul's,
  and the soul's wounds wait for it. It **mends only while it rests in a body**: home in your own (gathering to go out too),
  or in a being it possesses, from nothing to whole in **2 minutes** (`SoulProjection.SOUL_MEND_SECONDS`), so it sets out
  next time as whole as it has mended. While it's wounded, Soul Projection's description in the Abilities tab says how
  many hearts it has. A soul lost and formed again is born whole.
- **The tether**, a thread of bright blue light from your body's chest to the soul, lets it go **32 / 48 / 64 / 96** blocks
  through Nascent Soul's stages, 128-176 through Heavenly Being, 192-256 through Four Axis; it stretches against you as you
  near its end. **From Void Shattering it has no end** (the user's ask, 2026-10-23; `PlayerCultivation#soulTetherEndless`):
  the soul goes as far as it will, at what it costs beside the body, and nothing pulls it back. Its reach goes by the highest of
  your paths (since 2026-10-31, as possession does; it was the soul's own path's), and so does how much faster a body it is in
  cultivates, and whether it opens a mortal body's meridians (`Possession#guidance`); its hearts stay the ghost path's (the user's
  call, 2026-10-19) and its qi the soul's own path's.
- **Qi**: the same at every realm (the user's ask, 2026-10-23: it was the realm's own gathering, the same share of the pool
  at every realm, which ran a True Immortal's soul as dry as a Nascent Soul's): half a Nascent Soul Early's gathering a second
  at the body (`SoulProjection.SOUL_QI_BASE`), rising to twice it at the tether's end, and that much again while possessing.
  So a Nascent Soul Early pool lasts about a minute at the tether's end, a Heavenly Being's hardly runs down, and from Four
  Axis it never does. **Run dry and the soul snaps home at once** (no 5 s, no penalty). Taking hold of a body costs 10% of
  your pool on top.
- **What a soul can't do**: touch anything (in a person's body it can do all a player can: below). No blocks, chests, items (it picks nothing up and drops nothing), plates or
  tripwires; no meditating, no Inner Realm, no breakthroughs or tribulations (and you can't send the soul out during one),
  no portals, rift or Spatial Gap; no Qi Flight, Sword Flight or Realm Suppress. Qi Sense opens as it sets out (it is how a nascent
  soul sees), and you can shut it while out; it goes back as it was when you return. Blasts, fire, lava, falls, drowning, suffocation, arrows and monsters can't harm it.
- **Barriers**: a formation's barrier is qi, as the soul is. One that doesn't let you through and is stronger than you stops
  the soul at its shell (and a soul forced across anyway is set back and loses 5% of its pool); one you could break, you may
  pass, but it drains 2% of your pool a second while you're inside.

**Who sees a soul.** Only Nascent Soul cultivators and above, and only with **Qi Sense** open: to them it is your skin as
violet light, the colour shifting through deeper and paler violets, brightest at its edges (Fresnel glow), floating upright
with its legs together trailing behind like a ghost's. To a Nascent Soul Early it is a faint violet haze; it clears with
each stage, whole at Grand Perfection and above. Heavenly Beings and above also see the tether. Everyone else's client is
never even sent the soul, so nothing on it can reveal one. A **Core Formation Grand Perfection** (or stronger) cultivator
whose Consciousness Domain is open senses a soul that comes inside the domain without seeing it: a warning that a nascent
soul is near, no outline, no name. A cultivator with the **Ghost Eye** open (a ghost method's ability, see The Netherworld)
sees souls as a Nascent Soul with Qi Sense open would, whatever their realm.

**Where it can't go.** The heavens can't see the Netherworld, and a nascent soul can't be sent out there or on the Soul
River ("The heavens cannot see you here."); a soul already out can't take a rift up to it.

**The dead send out their souls too** (the user's call, 2026-10-19): a ghost or Ghost King whose path stands at Nascent Soul
sends its soul out of its ghostly form as the living do (a Ghost King come up into the living world, say), its form sitting
on in its light. The soul's rules are a soul's; struck down out there it is back in its form, its nascent soul lost, and
scattered to reform at the Gate as the dead are. **A soul of the dead takes a person's body too** (a player or an NPC
cultivator, as a living soul does, below), and in it **it is that living body**: it breathes, burns, falls, touches and is
touched as the living do, and no rule of the dead holds it (they go by the record it plays, `CultivationManager#get`). Out
of the body it is one of the dead again; a Ghost King's crown waits for it, unannounced.

**Harming a soul.** Only those who see it, by their own hand: a Nascent Soul cultivator (Qi Sense open) lands a quarter of
a blow at Early, 40% at Mid, 55% at Late, 70% at Grand Perfection (it's a haze to them); a Heavenly Being or above lands it
all, and can strike blind without Qi Sense. A Heavenly Being or above with Qi Sense open can also **strike the tether**:
swing at the thread itself, within 5 blocks, up to 0.9 of a block off it (the server allows a little more, for the soul
having moved on). The swing is tested against the thread as it is drawn, sagging under its own length (up to 3 blocks at
its middle), and exactly along every piece of it (`SoulProjection#aimAtTether`; before 2026-10-23 it was tested at 24 points
on the straight line between the ends, blocks apart on a long tether, so it was hard to hit). It holds 20 plus the soul's
own health, mends if left alone for 10 seconds, and when it is cut the soul is lost.

**Losing the soul.** A cut tether, a slain body, a soul struck down, or **logging out within 10 seconds of harm to the soul
or the body** (fleeing a fight) kills you where your body sat (your things fall there) and costs you the nascent soul: you
fall to **Core Formation Grand Perfection** with no cultivation, and must form it again through the Nascent Soul
tribulation. Logging out at peace, the server stopping, or a crash simply bring the soul home.

**Possession.** Right-click a being at least **one realm below** your own (a Nascent Soul takes Core Formation and
below, mortals and beasts; a Heavenly Being, Nascent Soul and below; Four Axis, Heavenly Being and below; monsters and
animals count as mortals; your own is the highest of your paths, the heaven path, the ghost path or the Demon Path, since
2026-10-31: the user's ask, a Heavenly Lord ghost path couldn't take an Entering Nirvana body while the heaven path stood lower,
as a player being taken is weighed by the highest of theirs; the soul's own path still pays) to take it over, until you let go, your qi runs out, you call the soul home, or it walks too
far along the tether. If the body dies, the soul is thrown out unharmed (and exposed again). How you hold
it depends on what it is:

**A person is truly possessed** (a player, only where PvP is on, or an NPC cultivator; `Possession`): your soul takes the
body's place and **you play it as a player**, with everything a player can do: walk, sprint, swim, mine, build, fight, eat,
use and throw things, open chests and your inventory, craft, ride. You have **what it carries, wears and holds**, its
health, hunger, experience and effects, and **its look and name to everyone** (its skin and cape, the name over its head
and in chat; in an NPC's body, its nameplate with its title and path; set out in a Ghost King's form, you are drawn as the
body all the same, not in your form's light). An NPC set aside shoves nothing (it follows its body a tick behind, and its
shove used to drift you on the way you last went). You have **its cultivation**: its realm and
strength, its qi pool and gathering, its abilities and spells; meditating in it cultivates the body, not you (no
breakthrough that brings a tribulation, though: a soul away from its own body can't face one), and **faster the higher
your soul stands above it**: once more as fast for every realm between you, counted by the stage (a quarter a stage, a
mortal's body a stage below Qi Refining Early; your own path's true rank against the body's higher path's), on both
paths, on top of every other boost (`Possession#guidance`): a Heavenly Being Early in a Qi Refining Early body cultivates
it 5 times as fast, a Nascent Soul Grand Perfection in a Core Formation Early one 2.75 times. You're told by how much as
you go in. **A soul of Heavenly Being Grand Perfection or above forces a mortal body's meridians open** as it goes in,
player's or NPC's (`Possession.OPENS_MERIDIANS`): Qi Refining Early, theirs to keep, with no Marrow Cleansing Elixir and no
tempering to Peak first (shattered meridians stay shut, as they do to the elixir). Its people take you for it:
an NPC's sect lets you through its barrier and onto its grounds as its own, and NPCs think of you what they think of the
body. Your own things wait for you, put by, and your soul's upkeep comes out of **your own pool**, apart from the body's
(the **Qi** bar is the body's, what its spells and abilities draw on; under it an **Own Qi** bar, in violet, is yours, or
**Own Ghost Qi** for a soul born of the ghost path; in a mortal's body yours takes the top). **Soul Projection leaves the body** (it is put on the
body's ability wheel for that, a mortal's body too). Inside, you are the body: it is harmed as anyone is, and your soul
itself is out of sight, but **your tether still runs** from your own body to the one you're in: you see it, and Heavenly
Beings and above with Qi Sense open see it and can strike it, as ever. To those who perceive souls with **Qi Sense** open,
a possessed body wears a **violet veil**: the soul's light washed over it, breathing slowly, with a halo about it.
- **Its tear and its core**: **Spatial Tear** is the body's own if it has one; if not and your soul has one, you tear space
  with your own, from your own pool. **Core Detonation** detonates the body's core (Core Formation and up): the body dies
  as its owner, its core lost (its owner falls to Foundation Building Grand Perfection), and your soul is thrown out.
- **Other realms**: take the body through a portal, a rift, your tear, the Soul River or a fall from the Upper Realm and
  your soul goes with it. Away from the realm your own body is in, the tether reaches across the realms: no thread to see
  or strike, and it costs only what it would beside your own body (the same at every realm, as above). Let go of the body
  there and your soul goes home at once.
- **Its sect**: in a sect member's body you are that member (the user's ask, 2026-10-23): the Sect tab shows its sect and
  its title, and **Leave Sect** (or asking one of its elders to leave) takes the body out of it: an NPC cultivator goes its
  own way once its body is its own again (its seat, a Sect Master's too, passes to the strongest left), a player is a
  disciple no more. In a **Sect Master's or an elder's** body you can **banish** members below its title from the Sect tab:
  a cultivator cast out sets off as a rogue (a new one is taken in in time), a player is expelled as for violence (barred
  30 days).
- **The player** isn't killed: they **watch through their body's eyes**, a spectator held to it (no other view, no
  teleporting off, nothing touched), and get it back where it stands, with whatever was done with it, when you leave.
  **If the body dies, they die**, as their own death by that blow (their things fall as keepInventory says), and you're
  thrown out. **Logging out doesn't free them**: the body plays on under you, and when they come back they're watching it
  again. If you let go while they're away, they wake where you left it with what it carried; if it died while they were
  away, they die as they come back. You logging out, or the server stopping, gives the body back first; a crash is put
  right as each comes back.
- **The NPC** is set aside, unseen and still, and goes where its body goes. Given back, it stands there again holding and
  wearing what the body does (anything else it took up, it carries among its winnings), at the body's health and any stage
  its cultivation came to, with its way into the next. If the body dies, it dies (its sect mourns it, and whatever struck it has the kill).
- Your ender chest and spawn point stay your own. The dead have no body to take.

**A beast or monster is ridden from inside**: you look out through its eyes and move it with its own speed and strength
(it runs as fast as it would run at you, no faster, and its melee is your attack); **sneak** to let go. **A flier flies** (a bee, parrot, allay, bat, ghast, phantom, vex or blaze): forward goes where you
look, so look up to climb and down to dive, and **jump** rises straight up; let go of the keys and it hangs in the air.
Each flies at its own pace (a bee or parrot gently, a vex fast; a phantom gathers speed while it holds its line, up to
far faster than anything else, and loses it when it turns), slower in water and slower still in lava. It takes no fall
damage while you fly it, and a roosting bat is roused. (A flier you hold is weightless, or a server without flight
allowed would kick you for floating a mount; it gets its weight back when you let go. A vex can't pass through walls
while you hold it: the server checks a ridden body against the blocks it moves through.)
Not bosses, Wardens, mounts, named creatures, or another player's pets. Whatever dies in your hands dies by
your hand (a possessed sect member walked into lava counts as murdered, not replaced). A possessed cultivator talks to no
one, and breaks off any talk it was in. (Before true possession a seized player died and a body in their likeness was left
to steer, `SoulVesselEntity`; one still in a world falls the moment it loads, with all it carried.)

**NPCs.** Cultivators of Nascent Soul and above sense souls as players do; below that a soul isn't there for them at all.
Sect members who sense one go for a soul that comes onto their grounds, Nascent Souls striking for less, as players do.
NPCs don't send out souls of their own yet.

Code: `SoulProjection.java` (the rules: going out and back, the tether, qi, harm, severing, possession, who is sent a soul),
`Possession.java` (a person's body taken and given back: what moves with it, the record that answers for it
(`CultivationManager#get`), the held player's view, the NPC set aside (`CultivatorNpc#isVacant`), crashes), client
`ClientBodies.java` and mixin `AbstractClientPlayerMixin` (its look and name), `SoulBodyEntity.java` (the body left behind),
`SoulVesselEntity.java` (a seized body from before), `SoulBarriers.java`
(formation barriers), mixins `SoulPlayerMixin`, `SoulEntityMixin`, `SoulLivingEntityMixin`, `SoulMobMixin`,
`SoulServerPlayerMixin` (only perceivers are sent it), `SoulProjectileMixin`; client `ClientSoul.java` (its flight, the
tether's pull, striking tethers), `SoulRenderer.java` with core shader `shaders/core/soul.*` (drawn on the sense layer so it
keeps its colour under Qi Sense), `SoulHud.java`, `SoulBodyRenderer` / `SoulVesselRenderer`, client mixins `SoulFlightMixin`,
`SoulInputMixin`, `SoulRenderDispatcherMixin`; tests in `SoulProjectionGameTests` and `PossessionGameTests`. Resource packs that replace core shaders
fall back to a plain violet translucent soul; under an Iris shader pack souls and ghosts are drawn as ever (the sense layer
comes after the pack's own passes), and a ghost's own first-person hand as flat glowing cyan (`compat/ShaderPacks`).

## Techniques and their manuals

**Techniques** (the user's ask, 2026-10-23; `Technique`) are ways of the cultivator learned from a **Technique Manual**, not
awakened by a realm as the realm's abilities are. So far: **Clone** (Nascent Soul) and **Universe in a Sleeve** (Heavenly
Being), both below.

- **Finding them.** The sects keep them: each chest in a Sect Master's main hall holds one now and then (Clone's and Universe
  in a Sleeve's each one roll in about thirteen; `loot_tables/chests/sect_master_hall.json`, an elder's riches besides), and a
  library pagoda's chest more rarely (each one in twenty-one; `sect_library.json`). Later structures will keep them too.
- **Reading one** (use it): you learn what it holds if you stand at its realm, on either path as you wield it, and the
  manual isn't used up (pass it on). Below its realm you're told which realm it wants. A technique once learned is yours
  for good (saved with your cultivation, kept through death and rebirth), but **used only at its realm**: fall below it and
  it waits until you rise again.
- **Spell manuals** hold one spell (`TechniqueManualItem`, "Spell Manual: ..."): learned from one, it is yours apart from any
  method, and cast only at its realm (`Spell#byManual`): an element's spell by the heaven path's rank and roots that take its
  element (never by the dead), a ghost method's by the ghost path's. Spells of both paths have no manual.
- **Writing one out** (for whoever lost theirs, or never had it): craft a **Blank Manual** (a book and jade), hold it in one
  hand and the **Inscription Brush** in the other, and use the brush. A list opens of what you may write (your techniques at
  their realm, and every spell you can cast but those of both paths); pick one, and the blank (one of a stack) becomes its
  manual, "Written out by" you, the brush a use more worn. A reader still needs its realm.

Code: `Technique`, `TechniqueManualItem`, `BlankManualItem`, `InscriptionBrushItem#use` (the brush opens it), packets
`inscribe_options` / `inscribe`, client `InscribeScreen`; `PlayerCultivation` (NBT "Techniques", "ManualSpells"). Tests in
`TechniquesCloneGameTests`.

### Clone

From **Nascent Soul**, with Clone's manual read, the living can split a second body off their own (`Clones`; the ability
**Clone**, on the wheel; its switch shows On while a clone is out). It is played as yourself, not possessed: **no tether, no
upkeep**, anywhere in any realm.

- **Split it off** (use the ability): it takes **half your qi** (the clone's to begin with) and stands a step before you,
  in your likeness with your name over it, carrying nothing (only the body is split off).
- **Go into it** (use it again): your **main body sits down in meditation** where you are (its health, armour and gear
  seen on it; its land kept loaded), and you are in the clone wherever it stands. The clone is you **at your own realm and
  stage** (the user's call, 2026-10-23: half the realm would leave a True Immortal a Four Axis clone), with your methods,
  techniques, spells, physique, stat points and both wheels, but **half your strength**: half your health, the strength of
  your blows, armour, toughness and footing, and half your qi pool (`Clones.STAT_SHARE`). Your speed and flight are your own.
  **It is you**: it plays your own record, so what it learns, does and earns is yours (methods and arts from manuals and steles,
  techniques, pills and fruit, alignment, wishes granted, stat points; the bug sweep of 2026-10-23: it played a copy, and all of
  that was lost on the way back). Its pool is its own while you play it; your main body's is kept apart (its tag's "MainQi").
  It gathers nothing of itself: what it spends (flight, spells, pressing down) is **made up from your main pool**, which
  goes on gathering where your body sits. Overtaken by the Netherworld's yin, it is the clone's body that gives way (it
  dissolves as one slain does, the yin with it), not yours. It can't meditate, project its soul, break through, detonate a core or split off
  clones of its own. The HUD says "In your clone" with your body's health under it.
- **Go back** (use it again in the clone): you wake in your main body where it sat, wherever the clone has gone; **the clone
  is left standing** where it was, holding what it carried. Each body's things are its own, kept for it while you play the
  other.
- **Draw it back in**: sneak and use the ability within **8 blocks** of the other body (from either): its qi, its things and
  its experience are yours again, and you are in your main body.
- **Harm.** The body you aren't playing can be struck (by players only where they could strike you), and you're told. A
  clone slain dissolves, what it carried falling where it fell; slain while you play it, you wake in your main body. A clone
  lost so (or to the Netherworld's yin), **no other can be split off for 5 minutes** (`Clones.REFORM_TICKS`; saved, so a
  relog doesn't end it; the user's pick after the bug sweep of 2026-10-23). One drawn back in is no clone lost. **Your
  main body slain where it sits, you die** (your own death, by that blow), and the clone dissolves with you. Whenever you die,
  or your life ends whole, a clone out dissolves.
- **Both bodies have a consciousness** (the user's ask, 2026-10-23). While your Consciousness Domain is switched on, the
  body you aren't playing (your main body sitting, or the clone standing) has its own domain where it is, as well as the
  one you play: others near see its sphere and sense the body in theirs with a realm over its head, and a domain that touches
  it alerts its owner as yours would. You're told which of your bodies felt whom ("Your clone's consciousness touches
  another's", or "Your main body's"). The **clone's domain and the realm and stage it is sensed at are its effective
  cultivation**, what half your strength comes to (`TwoPaths#cloneRank`; about a realm lower: a Heavenly Being Mid's clone
  is sensed at Nascent Soul Mid, with that domain), not your true realm, whether you play it or it stands. Your main body
  keeps your true realm and domain. Switching the domain off shuts both. To you, your other body's domain, its outline and
  its realm label are **blue like your own domain**, not the red of a stranger's (it is an extension of yourself; the user's
  ask, 2026-10-23); everyone else sees both your bodies in red as any cultivator's (`TouchingDomain#own`).
- Logging out in the clone, or the server stopping, puts you back in your main body first (the clone stands on); a crash is
  put right as you come back. A soul can't take a player who is in their clone.

**Leaving the game** (every system's logout work: the clone, a held body, a soul out, a spar, a core breaking, the Inner
Realm; `CultivationEvents#leaving`) is done on the server thread before the player is saved, once a login: Fabric tells of a
logout on the network thread as the connection closes, and the save raced it (found 2026-10-23: a clone's player saved in
the clone's place). A mixin at the head of vanilla's `onDisconnect` makes sure of it (`ServerGamePacketListenerImplMixin`).

Code: `Clones` (the rules), `CloneBodyEntity` (the body not played: the clone standing or the main body sitting), the
clone's record answers for its player while they play it (`CultivationManager#get`, `Clones#record`), its strength in
`CultivationStats#apply` and `PlayerCultivation#maxQi`, its qi in `QiManager` (`Clones#feed`); client `CloneBodyRenderer`,
`ClientClone` (packet `clone_state`), `SoulHud`. Tests in `TechniquesCloneGameTests`.

### Universe in a Sleeve

From **Heavenly Being** (the first realm that tears its own way into the Spatial Gap), with its manual read, the living can carry
other players in their sleeve up through the ways between the realms, **whatever their realm** (`Sleeves`; the ability
**Universe in a Sleeve**, an act, on the wheel; its switch shows On while the sleeve holds anyone). The user's ask of 2026-10-26,
and their picks of 2026-10-27.

- **Taking someone in:** look at another player within **6 blocks** and use the ability. They're offered a place in the chat,
  with **[Accept]** and **[Refuse]** (`/sleeve accept|refuse <name>`), for 30 seconds. Accepted, they vanish into your sleeve:
  a spectator held to your eyes (they see what you see and nothing else), untouchable, still ageing. At most **4** at once. Not
  on the way between realms, and not one away from their body, held or holding one, in a clone, in a tribulation or in the Inner
  Realm (a tribulation of theirs is abandoned as they go in).
- **Carried:** they go wherever you go, through the **Spatial Gap**, the **Void Breach** and the **Immortal Gate** (the ways'
  floors and the Immortal Realm's are yours to meet, not theirs), and **the moment you come out into a world they step out
  beside you**, set down gently. Going into a small world they stay in your sleeve until you come out of it.
- **The cost:** every spatial pressure on you is **doubled for each person you carry** (one x2, two x4, three x8, four x16; the
  user's rule). A True Immortal, untouched at the Immortal Gate on its own, takes **a quarter of its body** over the 30-second
  climb while it carries anyone, doubled the same way (`ImmortalGate#carriedShare`; the user's pick).
- **Letting them out:** sneak and use the ability to let everyone out beside you (in the gap, out into it), anywhere but partway
  through the Breach's or the Gate's climb. Anyone carried may step out (`/sleeve leave`, or the [Step out] button) while you're
  out in a world.
- **You slain:** they're **cast out where you fell** (the user's pick): in the gap, into its pressure; partway through the
  Breach's climb, back at its foot; partway through the Gate's, back on the Shore of Nirvana; anywhere else, where you lay.
- **Leaving the game:** you log out and they're set down beside you (or, on a way, where you took them in). They log out and
  they're still in the sleeve when they come back; let out meanwhile, they come out where they were let out. A crash is put
  right from the record (kept with the world).
- **A small world does the same** (the user's ask of 2026-10-27): anyone inside your small world comes through the ways with
  you, at the same cost (see the small worlds).
- Art: `java tools/beast-art/BeastArt.java <assets> techniques` (the ability's icon: a silk sleeve with a sky of stars in its
  mouth).

Code: `Sleeves` (the rules and the record), `SleeveCommand`; `Technique#SLEEVE`, `Ability#SLEEVE`; the pressure in
`SpatialTrialHandler`, `VoidBreach` and `ImmortalGate#carriedShare`; the held view in `SoulServerPlayerMixin#setCamera` and
`ServerGamePacketListenerImplMixin`. Tests in `SleeveGameTests`.

## Golden Core Detonation

From **Core Formation**, the living have a last resort on the ability wheel: detonating the golden core. Used once, the core
only trembles and you are warned; used again within 5 seconds (but not in the same half second: a double click is ignored),
it breaks (those near enough to be caught in it are warned on their action bar; nothing goes to chat), swells for 3 seconds
while you can barely move, and bursts. The higher your realm, the larger the blast. Everything living within its reach (55
blocks at Core Formation, 90 at Nascent Soul, 125 at Heavenly Being, 160 at Four Axis, 205 at Dao Integration, 295 at Void
Shattering, 340 at Sacred Vessel, 385 at Entering Nirvana, 545 at True Immortal, a tenth more for each stage) takes its harm: at the heart 1.1 times the whole health of a
body of your own stage, falling off with distance to nothing at the edge; for every realm a victim stands below you the harm
grows by the whole of it again, and for every realm above it is 0.3 times as much. It is an explosion, so armour and Blast
Protection turn some of it: a cultivator of your own realm in good armour may live through it, anything weaker near the heart
won't. The ground at its heart is blown away (what a spell may carve, nothing dropped): a crater a third of the blast's reach
round up to **Heavenly Being Grand Perfection** (48 blocks round, 96 across, 38 deep); beyond it it goes on growing (the user's
ask, 2026-10-23: a True Immortal's had stopped at a Heavenly Being's), as the blast's reach to the power 2/3, shallower for its
size the greater it is, as great craters are (`CoreDetonation#craterRadius`, `#craterDepth`):

| Grand Perfection of | Heavenly Being | Four Axis | Dao Integration | Void Shattering | Sacred Vessel | Entering Nirvana | True Immortal |
|---|---|---|---|---|---|---|---|
| Crater across, deep (blocks) | 96, 38 | 114, 41 | 134, 45 | 170, 50 | 188, 53 | 204, 55 | **256, 62** |

It is carved outward from the heart like the great spells' craters, a share a tick so it never stalls the world (a True
Immortal's over some forty seconds, its land kept loaded till it's done even once you've woken elsewhere); the bigger the
blast, the further off it is heard.
**You die** (nothing saves you, a totem
neither), and the core is lost: you return at **Foundation Building Grand Perfection**, your heaven methods understood no deeper
than that. Leaving the game while it breaks doesn't escape it. A creative player's core bursts without the death. The core is
the body's it broke in: should you stand in another when it would burst (thrown out of a body you held, back in your own), its
light goes out and nothing bursts (the bug sweep of 2026-10-23: the core of whatever body you then stood in burst instead). A demon
beast takes the blast by its own realm, as a cultivator does. Code: `CoreDetonation`.

## The Spatial Gap, the Spatial Tear and floating meditation

**The Spatial Tear.** From **Heavenly Being**, the living can tear space open (on the ability wheel), for a quarter of their qi
pool going in and a tenth coming out (5 seconds between tears). The tear is a **rift that opens in front of you** (a couple of
blocks ahead, where there's room) and stands for **20 seconds**: nothing happens until you **walk into it**, and **anyone else
can walk through it too**, those who can't tear space themselves included (they come out of the gap by the crossing, the
floor, or a rift out that someone opens for them). Its rim shows where it leads: violet into the gap, green out to the
Overworld, gold out to the Upper Realm. Opening a new one closes your last.

**In the gap, everyone flies it the same way** (there are no trials any more: the 60-second trial that once carried those below
Heavenly Being up from the rift or down from the Upper Realm was removed 2026-10-18). However you come in (the rift at the
Overworld's 0, 0, falling off the Upper Realm, or a tear, yours or another's) there is no timer and no current: whoever can
fly **flies freely** there as anywhere (Qi Flight from Core Formation, Sword Flight from Foundation Building with a sword in
hand, a Ghost King's form; elytra don't open there), up and down as they like, and nothing throws them out until they rise
past the crossing or sink below the floor. Whoever can't fly falls: through the shallows, slowly through the lower layers, and
out of the floor into the Overworld's sky. **A block crossed there is 20 in the world**, both ways: you step in at a twentieth of where you stood and out at twenty
times where you are. The action bar shows where the world lies beneath you and how far the crossing (or the floor) is. Spatial
pressure still presses: **2.5 a second in the shallows** (where you come in at Y 128, between Y 60 and Y 200), and **8.2** in the
stormy layers above and below them (twice the old trial's 4.15 from 2026-10-17, eased to 8.2 on 2026-10-19). Qi Flight climbs about 7.5 blocks a second (measured 2026-10-19): the
upper layers take some 21 seconds, about 175 harm, and the whole climb from Y 128 some 31 seconds and 200 harm, before Qi
Sustenance's healing and the storms, so bring healing (a body mends at its realm's pace since 2026-10-22, in the gap too, so from
Nascent Soul up it presses the lighter: The realms after Four Axis, Mending). **Tearing out (a Heavenly Being's way) only ever leads back to the realm you came in from**; to pass
from one realm to the other you go **up or down**. Rise through the **upper layers** past **Y 360** and you are through, into
the Upper Realm, where the gap's place there lies (the arrival finds an island). Sink through the **lower layers** (under Y 60)
below **Y 12** and you fall out of the gap into the Overworld's sky (the first landing harmless); the gap is thick there, and
nothing sinks through it faster than 4 blocks a second (falling or flying down; about as fast as Qi Flight climbs), so the 48
blocks take 12 seconds: some 100 harm, before the storms (enough to kill a mortal or a weak cultivator who falls through).

**Telling the layers apart.** Flying the gap freely, its layers are plain to see: a veil of storm-light lies across each
boundary (magenta at Y 200, ember red at Y 60), the fog and sky darken and take the stormy layer's colour as you pass into it
(the shallows stay a calm deep blue), the motes there turn the layer's colour and the wind grows wilder, a storm's roar rises,
the screen's edge glows in the layer's colour, and a gauge at the left of the screen shows where you are: the shallows in the
middle, the stormy layers above and below, the crossing (gold, the Upper Realm) at its top and the floor (green, the
Overworld) at its foot.

**Arriving without a lag spike.** Coming out where nobody has been means generating the land there, and the server used to
do it on its own thread while everyone waited (an arrival in the Upper Realm could generate some 49 chunks of open sky looking
for an island). Now nothing waits on new land:
- **The island is found by numbers.** The Upper Realm's island masks (four noise samples a point) say where islands lie
  within 160 blocks of where you come out, and the generator's own heights confirm the nearest; no land is generated to look.
- **The land is loaded ahead.** Within 40 blocks of the crossing, or 20 of the floor, the land you're heading for is asked
  for, and generated on the world-generation threads while you climb or sink the rest of the way.
- **A short hold if it isn't ready.** Tearing out (or crossing) to land that hasn't loaded yet, you're held hovering where
  the tear opened while "space settles", for at most 5 seconds: no pressure and no storms meanwhile. Then you step out.
  Arriving reads only loaded land: if the Overworld's ground isn't loaded by then, you come down from its sky instead,
  the landing protected.

**Storms spread through the gap.** The physical storms (their lightning a tribulation strike; a flat 12 since 2026-11-13, their
winds dragging and carrying fliers and the upper layers' closing in on climbers: "The gap's storms that matter", above) now gather
all round everyone in the gap: everyone in it has four round them in the shallows and ten in the upper layers they must rise through
(or the lower ones they must sink through), most of them gathering in the stormy layer nearer them (doubled 2026-10-17; at most 32 in
the gap at once).

**Floating meditation.** From **Core Formation**, the living float as they meditate, as the dead always have: rising gently
once seated, a little off the ground, bobbing; NPC cultivators of those realms too.

Code: `SpatialTrialHandler` (the routes, `tear`, `homeRealm`, travel, the hold), `SpatialArrivals` (island by numbers, land asked for ahead), `SpatialStorms`, `QiFlight`, client `GapSinkMixin`; `MeditationManager#floats`, client
`ClientMeditationTracker#hover`; tests `CoreAndGapGameTests` (the game-test server has no gap, so travel itself was checked in game).

## The Great Void Realm

Above the **Jade Firmament** (the players' name since 2026-10-25 for the Upper Realm, after its jade sky; the code still says
`upper_realm`) lies the **Great Void Realm** (太虚界, `great_void`). It is floating continents, far larger than the Jade
Firmament's islands, under a black-violet void full of stars and drifting shards of broken space. This is phase 1 of the realm
plan of 2026-10-25. The Immortal Realm (below) is phase 2.

**Getting there: the Void Breach.**
- **Torn open.** From **Void Shattering** on (either path), a Spatial Tear torn high in the Jade Firmament's sky (Y 448 and up)
  opens a **Void Breach** instead of a way onto the gap. It costs half the qi pool. The opener holds it open while they stay
  within 24 blocks. Let go, it lingers 10 seconds for those who follow, and stays open a minute at most.
- **Who passes.** Void Shattering and above. **Dao Integration** only through a breach held open by someone stronger. Below that,
  no one: the void's pressure turns them back.
- **The climb.** Shattered space (`void_breach`), where no flight holds. The breach's current carries you up for 30 seconds while
  you steer. The void presses all the while (armour is no help). Shards of broken space fall where light first marks them (60
  harm). **Vestiges of the Void** come out of the dark for the climbers, each as mighty as the one it hunts but **never past
  Sacred Vessel's Grand Perfection** (`VoidVestige#MAX_MIGHT`, the user's ask of 2026-10-27: one past True Immortal met True
  Immortal Vestiges, and even an Entering Nirvana could hardly climb; old ones saved mightier come back capped). One matches the
  might of the climber it hunts as they stand now, its wounds kept (`VoidVestige#matchMight`): one left from a mightier climb, or
  come upon a weaker climber, is theirs (a climber fallen back from True Immortal was hunted by the Vestiges of their peak).
- **Out and back.** At the top you come out on the land nearest where the breach was torn. To go back down, fall off a
  continent's edge, or tear a Spatial Tear in the Great Void. Either way you land harmlessly in the Jade Firmament's sky over its
  nearest island.

**Qi ×100.** Meditation and the qi pool's refill are a hundred times the lower realms' there. The realms the Great Void alone
sustains need that many times their base cultivation: **Void Shattering** on (`PlayerCultivation#GREAT_VOID_QI_MULTIPLIER`,
`qiNeed`; the user's pick, "like the Upper Realm rule").
- Those realms take as long in the Great Void as they used to, and ten times longer in the Jade Firmament.
- **Dao Integration** stays at ×10, so one carried up races ahead.
- The years spent stay as they were (`Lifespan#placeSaving`).
- From Void Shattering on, nothing below suppresses you (the user's rule, kept).

**The lands.**
- **The void steppes.**
- **Five Dao fields**, each where one element's law runs strong. Its element is easier to gather. Spells of its element strike
  **×1.25**, and spells of the element it overcomes **×0.75** (`HeavenSpells#daoField`).
- **Ancient Battlefields** of the old war between Heaven and the demons. Their water runs red, and their **ghostly qi is x100**, ten
  times the Netherworld's (see Ghostly qi, under The Netherworld): the ghost path's place of dense qi outside the realm of the dead.
  The land is torn by the war (one remnant in every two chunks, `BattlefieldRuinFeature`; remade 2026-10-27 without the old giant swords):
  - **craters**, 5 to 25 blocks across, their rims thrown up and their floors burnt to blackstone and basalt; some glassed to
    obsidian at the heart, some with magma still smouldering, some holding a pool of dark water; the largest cracked out round
    their rims; now and then two or three small ones together where a volley fell;
  - **fissures** torn through the ground, their lips scorched, magma glowing in some;
  - **toppled spires**: a great pillar of rock blasted off at its base, the rest lying broken across the land;
  - **fields of rubble**: boulders, gravel and blackened bricks;
  - heaps of **bones**, a **broken wall** with its banner or a gate's **arch** fallen between its pillars, and a half-sunk
    **war chest** with its old weapons and Art Manuals.
- **The Shore of Nirvana** at the void sea's edge.

**Void currents** (`VoidCurrents`). Drifting rifts of streaming starlight that come out of the void near whoever is about, at
most two near anyone. Each is drawn lying along its flow, drifts slowly the way it flows, and closes after 90 seconds. Touch one
and it sweeps you off along its flow. You are blinded by its light while it bears you, for 1.5 to 5 seconds while the land ahead
loads. You come out 500 to 1,400 blocks on, onto the nearest continent there and never onto a Holy Land's barrier, and land
harmlessly. No current comes within 16 blocks of a Holy Land's or a Demon Palace's barrier: one is born only where its whole drift
keeps clear of them, and one that comes up against one all the same shuts there (the user, 2026-10-27).

**Holy Lands** (`HolyLands`, `HolyLandPlan`, `HolyLandPieces`). The sect tier above the sects, and the only sects in the Great
Void.
- **Rare:** about one in 2,000 × 2,000 blocks.
- **Grounds:** 201 × 261, laid along one great axis from the Mountain Gate to the Patriarch's Palace. The palace has triple eaves
  on three terraces. A lotus moat and its bridge, twin nine-storey pagodas, bell and drum towers, gilded guardian lions and walled
  elders' courts complete it, all in white jade and gold.
- **Barrier:** up to 136 (`Formations#HOLY_MAX_RADIUS`).
- **People:** a **Sacred Vessel Patriarch**, two Void Shattering Grand Elders, four Dao Integration Elders, and disciples of
  Heavenly Being to Four Axis.
- **Joining:** as any sect is.

**Demon Palaces** (`DemonPalaces`, `DemonPalacePlan`, `DemonPalacePieces`, `PalaceSculpt`; the user's yes, 2026-10-25). The demon
clans' counterpart of the Holy Lands: neither a Holy Land re-skinned nor a bigger den.
- **One race each, by its land:** the metal Dao field the White Tiger's, the fire field the Nine-Tailed Fox's, the earth field the
  lizard king's, the wood and water fields the Azure Dragon's. On the steppes, any race (a dragon's most often).
- **Rarity:** they share the Holy Lands' sites (structure set `holy_lands`, now tried every 20 × 20 chunks: one or the other at
  each, never on top of each other). Each comes to about one in 1,700 × 1,700 blocks (surveyed on the test seed: 20 palace sites
  and 17 Holy Land sites in 256).
- **Grounds:** 181 × 261, in dark stone in the race's colours (`SectPalette#palace`):
  - tiger: black stone and white, white ridges, iron bars, pale soul fire;
  - fox: dark nether brick and white plaster, vermilion pillars, red roofs, foxfire;
  - lizard: deepslate, green copper roofs with copper eaves, jade;
  - dragon: deepslate, azure prismarine roofs with gilt eaves, gold.
- **Laid along one way, front to back:**
  - **The great torii**, then two lesser ones. (A gate of the beast's head, its jaws open over the way, was tried and the user
    didn't like it.)
  - **The Way of Beasts:** two pairs of statues of the race's beast on plinths, facing across the road.
  - **The blood ring** round the Formation plaza at the palace's heart: the race's blood lit red from under its floor, four bridges
    over it, and eight great fangs of bone leaning in over it from its outer rim. Its land is the **Blood Ring** biome
    (`ModBiomes#BLOOD_RING`), set on the ring by its piece, whose water runs red. Water takes its colour from its land, and on the
    steppes the blood showed violet. The biome has nothing of its own and isn't in the Great Void's biome source, so worldgen lays
    nothing there. As an Ancient Battlefield, the ring took the battlefields' ruins.
  - **The Sovereign's hall** on a dais of three steps: a carpet up to the **Demon Sovereign's** throne under a screen of gold. Its
    front pillars stand every four blocks from the doors out to its corners, alike on either side (the user: "symmetrical
    pillars").
  - **The colossus** behind the hall, some fifty high, its head over the hall's roof: a crouching White Tiger, a nine-tailed fox
    sitting up with its tails fanned like a halo, a mountain-bearing lizard king lying long, or an azure dragon coiled (no legs:
    the user's notes).
  - Down the sides: six elders' houses, four disciples' halls, the vault and a sparring ground.
- **The great beasts** are hollow shells two blocks thick, their eyes and their race's fire alight. Nothing of them floats free
  (tested), and nothing in them is worth quarrying (no gold, no lapis).
- **People:** a Holy Land's twenty, all of the race: a **Sacred Vessel Demon Sovereign**, two of Void Shattering, four of Dao
  Integration, and disciples of Heavenly Being to Four Axis. Named `<word> <Race> Demon Palace`.
- **Joining:** as any clan is, by demons of its race.
- **Hoards:** its chests now and then keep a phial of its race's blood, Heavenly Being to Entering Nirvana, as often as its
  library's realms (`DemonBlood#GREAT_VOID_BLOOD`).

**The Shore of Nirvana's camp** (`NirvanaCamp`). Some twenty of **Entering Nirvana** wait on the shore for the Immortal Gate
(phase 2). They are hermits and old monsters, tradeable and rarely hostile: only the short-tempered of the devilish path go for a
player of the other path who comes within 6 blocks. One in five is of a demon race, and on the camp's ground nobody goes for a
demon at all (the user's rule). New ones come in from the south while there are fewer than twenty.

**Sacred Vessels** (`SacredVesselItem`, `SacredRelicFeature`, `SacredRelics`). One for each element:
- the Jianmu Bough Vase, the Heaven Furnace Censer, the Nine Provinces Ding, the Immortal-Forging Bell and the Sealed Ocean Gourd;
- each lies on a relic altar in the Great Void, guarded: a **Void Shattering Relic Keeper** rises when anyone comes within 24
  blocks;
- held in either hand, a vessel makes its element's spells strike ×1.25, on top of what a Dao field gives.

**Blood pools and the elder beasts** (`BloodPoolFeature`, `BloodPools`, `BeastKind` tier ELDER). On the Ancient Battlefields,
pools of blood each hold a phial of a demon race's blood of **Void Shattering to Entering Nirvana** on an altar.
- When anyone comes within 28 blocks, the race's **elder** rises out of the pool, of the blood's realm. It keeps to its pool and
  goes for whoever comes near, unless they stand a realm or more above it.
- The four elders (GeckoLib, `tools/beast-art`), never wild:
  - the **Elder White Tiger** (metal, pounces);
  - the **Nine-Tailed Fox** (fire, breathes fire);
  - the **Mountain-Bearing Lizard King** (earth, pounds);
  - the **Azure Dragon** (wood, flies and dives).
- Slain, an elder leaves its core, and half the time its race's blood of its realm.

Code: `VoidBreach`, `GreatVoidClient`, `VoidCurrents`, `SpatialArrivals`, `HolyLands`, `HolyLandPlan`, `HolyLandPieces`,
`DemonPalaces`, `DemonPalacePlan`, `DemonPalacePieces`, `PalaceSculpt`, `NirvanaCamp`, `SacredRelics`, `SacredRelicFeature`,
`BattlefieldRuinFeature`, `BloodPoolFeature`, `BloodPools`; tests `DemonPalaceGameTests` (the Holy Lands, currents, pools and
elders were checked in game).

## The Immortal Realm

Above the Great Void lies the **Immortal Realm** (`immortal_realm`): an endless sea of clouds with jade peaks rising out of it under a
golden sky, at a standing noon. Phase 2 of the realm plan (2026-10-25 and 26). **Nobody below Entering Nirvana gets in or is born
there** (the user's rule); one who falls below it inside stays.

**Getting there: the Immortal Gate** (`ImmortalGate`).
- It hangs in the Great Void's sky over the void sea, north of the Shore of Nirvana's camp. It **opens every five in-game days for
  three minutes**, told to everyone a minute before.
- Crossing it is a 30-second climb through its passage (`immortal_passage`) under its pressure: **True Immortals** cross unharmed,
  **Entering Nirvana Grand Perfection** survives with care (armour, pills), earlier Entering Nirvana is crushed, and anyone below is
  turned back.
- When it opens, a third of the camp (eight at most) rush it and are gone; new ones come in over the following days. They rise to the
  opening's height first and fly level into it, and the land between the camp and the Gate is kept running while any fly (they used to
  fly straight at it, into the underside of its cloud, and hang there out of the land the server ran: the user, 2026-10-27). Those it
  shuts on fly back the same way. Its four guards never go for a demon-race Entering Nirvana.
- **Its light** (`GatePortalRenderer`, 2026-10-27), the Immortal Realm's gold, fills both gates' openings while it stands open: clouds of
  light drifting in layers that shift against each other as you move, glints, a breathing heart and slow ripples out from it, the light
  spilling onto the threshold and the pillars' faces, golden motes. It blooms out from its middle as it opens and folds back into it as
  it shuts.
- You come out at the **Southern Heavenly Gate** on the main island. The **only way down** is back through it while the Gate stands
  open: no Spatial Tear opens in the realm, and falling below the clouds bears you back up onto the nearest land.

**The land** (noise `immortal_peaks`, biomes jade peaks, immortal gardens, celestial heights and the jade capital).
- The **sea of clouds** at Y 150 is drawn by the client (no blocks). The massifs rise out of it with terraces and ranges, and lone
  jade pinnacles stand alone out of it.
- **Qi ×1000**, and True Immortal needs a thousand times its base cultivation (the Great Void's pattern). Under Qi Sense its air
  holds ten times the Great Void's motes (some 45,000 about you).
- **No steles** (the user's rule).

**Immortal essence** (`ImmortalEssence`, an ability). A True Immortal's gold bar: 100, 150, 220 or 320 by stage. It fills only inside
the realm (in 10 minutes, four times faster meditating) and leaks away elsewhere (in 20). Lit, blows and spells strike **×1.5**, and a
full pool lasts 90 seconds. It does not make a spell bigger or longer, only harder-hitting.

**Immortal Jade.** Worth 9 Immortal Spirit Stones (59,049 Low), nine of those to one and back. True Immortals carry two to four.

**The main island.**
- The Southern Heavenly Gate at its south end (0, 0).
- The **Jade Capital** north of it, the biggest city, laid on its land as the land lies (`ImmortalCapital`, Beardifier).
- The **Celestial Court** on its pinnacle at the capital's north end (0, −440, Y 330), up twin stairs on gold-banded arcades.
- **Other immortal cities** elsewhere (`ImmortalCityStructure`), one site per 640-block cell where the land holds one, their ground
  rolled gently.

**Markets** (`CityMarkets`, `CultivatorTrades#immortalGoods`). Six merchants at the capital and four in every city, at their stalls.
- Immortal-grade pills, herbs five to ten thousand years old, Cultivation Fruit.
- A Sacred Vessel of their element, to those they are Warm to.
- Their element's **True Immortal Art Manual** (60 jade) to the courteous, and beside it Qi Circulation's True Immortal Method Manual
  (60 jade; the worlds below sell none). One merchant in five sells the Netherworld Immortal Canon instead, with Netherworld
  Breathing's.
- **A demon race's True Immortal blood** (60 jade, a race a day) to the courteous, and each realm's of the ladder past it (70 jade for
  an Earth Immortal's, ten more a realm, 120 for a Heavenly Lord's, paid in two stacks of jade; the user's ask, 2026-10-26). Past True
  Immortal the blood alone climbs no realm: the Laws are wanted too.
- The realm's immortals also teach their True Immortal methods.

**Immortal sects** (`ImmortalSects`, `ImmortalSectPlan`, `ImmortalSectPieces`). Floating **archipelagos of fourteen islands** over the
open sea of clouds, joined by thirteen white-jade bridges (the user's rules: small floating islands joined by paths, over the sea and
not above a giant island, every one of the old ground court's buildings on them). Reached only by flight.
- **The spine:** the gate island (the Mountain Gate, the Spirit Way, four lions), the core island (a plaza, the bell and drum
  towers), the arena, and the Sect Lord's main hall, highest of all.
- **The sides:** two disciples' courts, the altar and the treasury, the library and the alchemy hall, two herb gardens, two elders'
  islands of three houses each.
- **Twenty members:** an **Earth Immortal** Sect Lord (Early to Late; a True Immortal of Grand Perfection before phase 3), two True
  Immortals Late or Grand Perfection, four Early or Mid, and thirteen of Entering Nirvana. Joinable like any sect.
- Their libraries keep True Immortal and Entering Nirvana Art Manuals. Their elders and Sect Lord sell a race's True Immortal blood to those
  they are Warm to.
- Those who can fly catch themselves when they step off an island.

**The Celestial Court** (`CelestialCourt`; the user: "Yes, build the Celestial Court as you described").
- **Its people:**
  - the **Heavenly King** on the palace's throne, a **Profound Sovereign** of Grand Perfection;
  - five **Heavenly Venerables**, one per element in the Court's five halls, **Taiyi Golden Immortals** of Grand Perfection. The **Metal Venerable is a
    tiger demon and the Wood Venerable a dragon demon** (the user's ask: at least two demons among them);
  - four **Immortal Generals** at the Court's gate;
  - the **Quartermaster** on the palace terrace.
- **Their strength** is their realms' own (phase 3: the ladder past True Immortal, **each twice the last**): Earth Immortal ×2, Heaven
  Immortal ×4, Golden Immortal ×8, Taiyi Golden Immortal ×16, Profound Sovereign ×32, Heavenly Lord ×64 (of a True Immortal's). Before
  phase 3 they were True Immortals made ×32 and ×16 as strong.
- **Joining:** ask a Venerable (Entering Nirvana and up). You start as an **Officer**.
- **Merit** (Court Merit Tokens):
  - one a minute standing watch on the Southern Heavenly Gate's plaza while it is open;
  - two for a devilish Entering Nirvana slain in the realm, five for a devilish True Immortal;
  - twenty to each officer who fought a primordial beast that was slain.
- **Ranks:** Officer, **Captain** at 30, **General** at 100, shown in the Sect tab.
- **The Quartermaster** trades: a token for 3 Immortal Jade, any element's True Immortal Art Manual or Qi Circulation's True Immortal
  Method Manual for 20 (the Netherworld Immortal Canon and Breathing's for 30, to Generals; the day's way's True Immortal Method Manual
  for 20 to Captains since 2026-11-17, Incense and Faith, Spirit Beast Bond, Ancestral Incense and Court of the Dead in turn), more for
  Captains and Generals.
  Lines not yet open show the rank they want.
- **A Venerable teaches its element's True Immortal method to Captains and up**, and tells the way to the primordial beasts.

**The primordial beasts** (`PrimordialBeast`, `PrimordialBeasts`; GeckoLib: the Peng and the Phoenix from `tools/beast-art`'s
`Primordials`, the True Dragon from `tools/spell-art`'s `TrueDragon`, the Kun the spell's own). World bosses, **one of each at a time**.
- **Strength:** True Immortals of Grand Perfection, a little stronger (×1.25: the user's word).
- **Boss bar:** shown within 112 blocks.
- **Lairs:** each keeps to its lair, 1,000 to 2,000 blocks from the Gate, the three a third of the way round from each other, all
  clear of the cities and the sects. It comes when anyone is within 160 blocks. Slain, the next comes five days later.
- **Left alone** two minutes, it is whole again.
- **Speed:** they fly 1.5 times as fast as they first did, their rams and dives with them, and turn up to 8 degrees a tick
  (`PrimordialBeast#SWIFT`, `#TURN`; the user, 2026-10-27: "all the primordial beasts are a little slow"): about 0.6 blocks a tick
  round their lairs and 1 round a foe.
- **The Kun-Peng:** the **Kun**, the same Kun that Kun Rises from the Northern Abyss summons (black water, glowing wave scrolls),
  some fifty blocks long, swims the sea of clouds over the open sea, its back and sail breaking them. It throws spouts of cloud up
  under whoever is over it and rams up out of the clouds.
  - Brought to half its strength, it breaks out as the **Peng**, a white-and-azure bird whose wings span some sixty blocks: blasts
    of wind, volleys of feather blades, dives.
  - Left alone, it goes back into the clouds as the Kun.
  - It leaves a True Immortal Art Manual of its form's element (water as the Kun, metal as the Peng).
- **The True Phoenix:** crimson and gold, its wings some forty blocks across, five streamers of the five colours. It roosts high
  over a peak and fights with fire breathed in a cone, a rain of burning feathers, and the shock of its wings.
  - Slain the first time, it burns down to an **ember** for ten seconds (untouchable) and **rises again whole**. The second time it
    dies.
  - It leaves **True Immortal fox blood**.
- **The True Dragon:** some eighty blocks long, a serpent's body of gold scales with a thread of lightning down each flank, a crest
  of storm-light along its spine, a silver-white mane and beard, ivory antlers, storm-white eyes, five-clawed feet.
  - **Its head is alive** (`BeastModels.Model#gaze`; the user, 2026-10-27: "its head never moves"): it looks slowly about as it flies,
    leads into its turns, rises as it climbs and dips as it dives, turns hard to its foe, and rolls a little. Its neck carries part
    of each turn, so it bends rather than kinking at the head, and the body behind flies on as before. What is turned on top of the
    animation is taken off again before GeckoLib reads the bones each frame: GeckoLib eases into a move from a snapshot of the bones,
    and a turn left in it was counted twice (the head jerked some seventy degrees each time the Dragon roared).
  - It **rides its storm**: the sky and the fog darken as you near it, and lightning strikes about it without kindling anything.
  - Its moves: lightning called down where its foe stood (it roars, and sparks warn of it first), the sweep of its tail, its coils,
    its dive.
  - It leaves **True Immortal dragon blood**.
- **What they leave** (cores, Immortal Jade, blood or manual) **hangs glowing in the air where they fell**: over the sea of clouds it
  would be lost.
- **The fourth**, the Primordial Chaos (part 3c), keeps its lair out in the Chaos Frontier (below).

**True Immortal blood.** Demon-race immortals inside the realm drop their True Immortal blood too (`DemonBlood#carried`), and it has
its own golden phial.

Code: `ImmortalGate`, `ImmortalRealm`, `ImmortalRealmClient`, `ImmortalEssence`, `ImmortalCapital`, `CityPlanner`, `CityPieces`,
`ImmortalCityStructure`, `CityMarkets`, `ImmortalSects`, `ImmortalSectPlan`, `ImmortalSectPieces`, `CelestialCourt`,
`CourtMeritTokenItem`, `PrimordialBeast`, `PrimordialBeasts`, `PrimordialLooks`; tests `ImmortalCitiesGameTests`,
`ImmortalEssenceGameTests`, `ImmortalMarketsGameTests`, `ImmortalSectsGameTests`, `CelestialCourtGameTests`,
`PrimordialBeastsGameTests`. Everything was also checked in game.

## Past True Immortal: the Laws and the Five Decays

Phase 3 of the realm plan (2026-10-26; the user's picks: the five elements' Laws and three greater ones, a weathered Decay's Law chosen
by the player, a failed judgement a stage lost and the life kept). Built in parts: **3a** the ladder, the Laws and the Five Decays;
**3b** the Law domains (below); **3c** the Chaos Frontier (below); **3d** the small worlds (below).

**The ladder** (`Realm`). Six realms after True Immortal, four stages each: **Earth Immortal**, **Heaven Immortal**, **Golden
Immortal**, **Taiyi Golden Immortal**, **Profound Sovereign** and **Heavenly Lord**, the last (the user named the last two). Each is
**twice the last** (body, blows, qi; the table under The realms after Four Axis), wants eight times the cultivation for five times the
gain (every stage still longer than the one before), and is the Immortal Realm's to cultivate (its needs a thousand times, as True
Immortal's). Lifespan without end. Walking and flying speeds stay at True Immortal Grand Perfection's (the land loads no faster); the
core's blast grows 45 blocks a realm. **Breakthroughs into True Immortal and past it are made only in the Immortal Realm** (the user's
rule, 2026-10-26: Entering Nirvana Grand Perfection into True Immortal Early, and every stage and realm after it, on every path):
elsewhere the bar waits full and the Breakthrough button says to go up through the Immortal Gate (`PlayerCultivation#isImmortalRealmLocked`;
the realm's own cultivators are held there by the census already). Tribulations keep True Immortal's 3,200 strikes, each heavier, tuned as before (Protection IV and
a beacon's Resistance II live, Resistance I with Regeneration dies; `trib-tune-1026.ps1`). No method, foundation or blood carries one
up it: **the Laws do**. In the worlds: the immortal sects' Sect Lords are Earth Immortals, the Celestial Court's Venerables Taiyi
Golden Immortals and its King the one Profound Sovereign; a handful more may rise in the Immortal Realm; no Heavenly Lord walks any world.
The merchants sell each realm's demon blood (above).

**The Laws** (`Law`, `Laws`, `LawState`). **Metal, Wood, Water, Fire, Earth**, and the greater **Space, Time, Life and Death**, nine
levels each.
- **The way up:** breaking into each realm of the ladder wants so many levels of the Laws together: **3, 7, 12, 18, 25, 35**, on the
  heaven path, the ghost path and the Demon Path alike (the Demon Path wants its race's blood besides). Where it's shown: the
  Cultivation tab at Grand Perfection (said ahead in grey, amber at the bottleneck: `Laws#gateLine`); the Methods tab's Laws page, the
  realm ahead's want for an immortal and, since 2026-11-17, the whole ladder for anyone, before True Immortal too (`Laws#ladderLine`, the
  user: "make sure its shown somewhere that you need certain levels of law comprehension to progress to the next realm"); and the Codex's
  The Laws page, with the numbers since the same day.
- **Comprehending:** by True Immortals and those past them. **Meditating in the Immortal Realm** comprehends the Law in focus,
  whichever qi the meditation draws in, at its pace: level L wants L quarter-hours (the first fifteen minutes, the ninth two and a
  quarter hours). A foe of Entering Nirvana or above slain by an element's spell gives a **glimpse** of its Law one time in four (a
  quarter of its next level). Each **Five Decays weathered** gives a level outright, chosen by the player. The greater Laws open to
  comprehension at **Golden Immortal**.
- **What they give:** an element's Law its spells **+10% harm and +5% reach** a level (the reach of what they aim at). **Space:**
  Void Shattering's spells as much harder and farther, Nine Nether Step and Soul Dash 5% farther a level, the Spatial Tear 3% sooner
  ready. **Time:** every spell's cooldown 3% shorter a level. **Life and Death:** the ghost path's spells 10% harder and all the
  healing you take 10% greater a level. Players' alone.
- **The Methods tab's Laws page** (from True Immortal on): the levels held and what the realm ahead wants, the Law in focus, levels
  owed to choose, when the Five Decays come; each Law with Focus (and +1 when a level is owed), its pips, its insight toward the next
  level, what it gives and gives now.

**The Five Decays of Heaven and Man** (`FiveDecays`). Every True Immortal and higher player, every **ten in-game days**, warned the day
before. Five signs a minute apart, each staying till it ends: the **robes stain** (armour to 70%), the **flowers wither** (nothing
mends you), the **qi falters** (gathering halved, immortal essence draining wherever you are), the **body sweats** (blows and spells to
70%), the **mind can't rest** (no meditation). A minute later the **judgement**: a storm, thirty seconds, the strikes of the
tribulation into the stage after yours, past every ward. **Weathered:** a level of the Laws to choose. **Struck down** (by it or
anything else while it runs): you live on **a stage lower**, at half your health. The Decays wait where the heavens can't see (the
Netherworld, the Spatial Gap, the Inner Realm), for a soul away from its body or in a clone, for the dead, for creative players and
through a logout. The realm's own immortals never decay.

**Not done:** the spells don't grow in size past their own realm's (each spell's size is fixed by its realm); the ladder's might shows in
the harm (each realm twice the last) and in the Laws' reach.

**The Law domains** (`LawDomains`, part 3b, 2026-10-26). A Law comprehended to its first level, an immortal awakens its **domain**: an
ability for each Law on the Abilities tab and the wheel (Metal Domain ... Life and Death Domain), off to begin with, **one lit at a
time** (lighting one folds the other away). Lit, the Law's ground unfurls round you, a sphere that goes where you go: **8 blocks and 2
more a level** of its Law, a tenth again for each realm past True Immortal (some 42 blocks for a Heavenly Lord at level 9). It burns
**immortal essence**: a full pool in **120 s** (beside what the Immortal Essence switch burns), won't unfurl on less than 5 s of it,
and folds away when the pool runs dry, at a death or a logout, while your soul is out of your body, and in a passage. Creative play burns
none. It works on **your foes** alone: monsters, whatever attacks you, and the players and cultivators you are at odds with (blows passed
between you in the last 10 s); never your pets, your sect's fellows, a player you may not harm, nor anyone behind a barrier you couldn't
break, so a domain carried through a city falls on none of its merchants. In it **your Law's spells strike them 25% harder** (the
element's spells; for Space a spell of space, for Life and Death the ghost path's). Each second (harm a share of your blow, as its
element's qi: twice again each realm, and the Law's +10% a level besides):
- **Metal:** 15% of your blow; their armour cut 4% a level while in it.
- **Wood:** roots drain them for 15%, half of it back to you as life; Slowness (I, II from level 4, III from level 8).
- **Water:** 15% and Slowness; what burns on them goes out, and the fire they deal is 4% a level weaker.
- **Fire:** true fire, 25%, past any resistance or immunity to fire; they're set alight.
- **Earth:** 15% and Slowness; fliers dragged down out of the air (no flying in it), spared the fall; a cultivator's flight ended.
- **Space:** no harm; space locked on them (no Nine Nether Step, Soul Dash or Spatial Tear), nothing it catches leaves it (drawn back
  from its edge, put back in if thrown out), Slowness.
- **Time:** no harm; heavy Slowness (II up to V) and slower blows, their spells cooling 10% a level slower.
- **Life and Death:** no harm; nothing in it heals at all, and 3% a level of the harm you deal them comes back to you as life.

Seen by everyone near: a sphere of the Law's colour, faint and rim-lit (fainter from within), patterned with the Law's own stuff
drifting round it (blade-light, vines, water, tongues of flame, molten veins, stars, rings, black smoke), its seal turning on the ground
beneath (the five elements' seals; Space's 空 and Time's 時, new, from the rune; Life and Death's taiji) with a ring running out over it,
motes of the Law in it. Icons and seals: `java tools/beast-art/BeastArt.java <assets> domains`. The realm's own immortals have no Laws,
and so no domains.

Code: `Law`, `Laws`, `LawState`, `FiveDecays`, `LawDomains`, client `ClientLawDomains`; tests `LawsGameTests`, `LawDomainsGameTests`.

**The Chaos Frontier** (`ChaosFrontier`, part 3c, 2026-10-26). The Immortal Realm's edge, where chaos from before heaven and earth still
churns. From **4,000 blocks out from the main island's heart** the realm's land breaks up, and past **4,150** (its edge) it is all the
Frontier's: **floating shards of grey-violet land**, ten to sixty blocks across, between the sea of clouds and about Y 260, tuff and
deepslate veined with amethyst and crying obsidian; the sea of clouds below grey-violet and churning, the sky bruised violet, the sun
lost, the fog close. Further out the shards **join into one wasteland** (from **4,300 blocks out**, whole by about **5,000**): they grow,
settle toward one level and run together, first into rafts with gaps between, then one land with holes in it, then no holes at all. The
wasteland rolls in low hills some 30 to 50 blocks thick, floating over the sea of clouds: dig down through it and the clouds are below.
No city, sect, wandering immortal or other beast of the realm's comes out there. In worlds made before it, land already generated past
4,000 blocks stays as it was (a seam where the new begins).
- **Its storm:** a player out in it unsheltered loses **1% of their health a second**, through armour and every ward, and their body
  doesn't mend of itself (nor spends food on it): spells and pills still heal. Any harm breaks a meditation. **Shelter:** standing within
  a lit **Law domain**, your own or one whose owner isn't at odds with you, or in the **First Flame's light**. Creative and spectating
  players are untouched.
- **Chaos Fiends:** wraiths of its chaos (grey-violet smoke round broken stone, long clawed arms, white-fire eyes, shards circling them).
  They come out of the air round anyone in it, up to 6 near each, the stronger the deeper: **True Immortal Mid to Grand Perfection**
  within 1,000 blocks past the edge, **Earth Immortals** to 2,000, **Heaven Immortals** beyond. They fly, circle loosing chaos bolts and
  dive to claw; they leave alone anyone a realm or more above them, and anyone in the First Flame's light (where they burn away). They
  leave a **Chaos Origin Stone** 40% of the time and a **Dao Fragment** 5%: no core, blood or hide.
- **The Primordial Chaos:** Hundun's remnant, the fourth primordial beast, a faceless sack of churning chaos banded in the five colours
  fading to grey, six legs and four wings, some forty blocks across: a **Golden Immortal of Grand Perfection, ×1.25**. Its lair is
  **5,600 blocks out**, which way round chosen by the world's seed; it comes when someone nears (a purple bar), returns 5 days after it
  is slain, and the Heavenly Venerables tell its way. **The Unmaking:** it draws in on itself for two seconds (told, chaos streaming into
  it, a ring marking its reach), then bursts 30 blocks round, hurling everything out and **folding away every Law domain whose owner it
  catches**. **Devour:** everything within 40 blocks pulled in for three seconds and crushed against it. A fan of nine chaos bolts. Heaven
  Immortal fiends called out of the chaos about it. Slain: **6 Dao Fragments** of six Laws, **12 Chaos Origin Stones**, **12 Immortal
  Jade**, hanging where it fell; the Court pays its officers who fought it **40 merit**.
- **The First Flame's spring:** one in every world, on its own level island **4,600 blocks south** of the heart, open sky round it. Its
  basin is laid the first time someone comes near: a ring of quartz round a bed of the **First Flame** (a new block: white-gold, the
  brightest light, harming none, taken by no one), a gold-topped post at each quarter. Its light, **16 blocks** about the flame, shelters
  from the storm; fiends burn away in it; **meditating in it comprehends the Law in focus three times as fast**.
- **Dao Fragment:** a shard of one Law, coloured by it. Use it: **half of that Law's next level of insight**, if you may comprehend it
  (an immortal; a greater Law only from Golden Immortal). **Chaos Origin Stone:** chaos set hard, what a small world's seed is made of
  (part 3d). From the fiends, the Primordial Chaos and **Chaos Origin Ore** in its land, about as rare as diamonds (a diamond pickaxe or better;
  Fortune helps).
- Art: `java tools/beast-art/BeastArt.java <assets> chaos` (the fiend, the Primordial Chaos, the ore, the stone, the fragment, the
  flame).

Code: `ChaosFrontier`, `ChaosFiend`, `FirstFlame`, `FirstFlameBlock`, `DaoFragmentItem`, `ChaosOriginStoneItem`, the Frontier's land in
`ModNoiseSettings#immortalRealm`, the Primordial Chaos in `PrimordialBeast`/`PrimordialBeasts`, client `ImmortalRealmClient`; tests
`ChaosFrontierGameTests`.

**The small worlds** (`SmallWorlds`, part 3d, 2026-10-26; the user's pick of who comes in: you and whoever you allow). An immortal's own
world: a floating island under the stars.
- **The World Seed:** crafted from **5 Chaos Origin Stones and 4 Immortal Jade** (stones in the corners and the middle, jade on the
  sides). A **True Immortal** (or higher) holds it in use for **10 seconds** to refine it into their own small world; it is used up.
  One world each; below True Immortal the seed won't take.
- **The world:** in a dimension of its own, every world in its own slot 4,096 blocks from the next. Grass and earth over stone that
  hangs into the void, roots here and there beneath; a pool and three cherry trees about its heart; its **gate**, a sheet of starlight
  in a frame of jade, behind the way in. Always lit as by day, under a sky that is all stars. Nothing is born there, it never rains,
  and beds work (set your spawn there). Its land reaches **16 blocks out, 2 more for every level of the Laws you hold** (up to 160): new
  land is laid around its edge as your Laws grow, never over anything that stands there.
- **Its qi is the Immortal Realm's** (a thousandfold): your immortal essence fills there, and meditating there comprehends your Law in
  focus. A breakthrough into True Immortal or past it is still the Immortal Realm's alone.
- **The door** (the **Small World** ability, an act, on the Abilities tab and the wheel): a door of starlight opens before you, almost
  anywhere (not in a passage, the Inner Realm or a small world, nor with your soul out, nor in a tribulation), for **30 seconds**. Walk
  through it and you're on your island. Use the ability again inside, or walk through the gate, to come out where you went in. Fallen
  off the island, or flown far out into the nothing round it, you're set back on it unharmed.
- **Guests:** `/smallworld guest add <player>`, `/smallworld guest remove <name>`, `/smallworld guests`, `/smallworld` (its reach and
  guests). Guests on the list may walk through your open door (anyone else is turned away) and leave by the gate; one taken off the
  list while inside is sent out.
- **Carried up the ways** (the user's ask of 2026-10-27: anyone with a small world can ascend with the people in it, at the same
  cost as Universe in a Sleeve). Your world goes with you. Take the Spatial Gap, the Void Breach or the Immortal Gate and its door
  shuts behind you, and everyone inside (and anyone in their sleeves) comes through with you, whatever their realm. **Every spatial
  pressure on you doubles for each of them**, counted with any in your own sleeve, and a True Immortal takes the Gate's quarter body
  the same way. From when you come out into a world, the world's gate leads out **to you**: a step before your door if it stands
  open, else beside you, on the ground under you if you are in the air (you come out of the gap's floor high in the Overworld's sky:
  the user's report of 2026-11-06, those in it came out up there and fell to their deaths; `SmallWorlds#carriedOut`). With you away,
  slain or on a way again, it leads to where you came out, brought down to the ground. Anyone leaving a small world is set down, not
  dropped: their first fall after is harmless, in any world (on a way between the worlds it ends), as out of a sleeve. If you die
  on the way, they stay safe inside, and the gate still leads back to where they came in. Stepping out partway, a guest comes out
  where they came in.
- Art: `java tools/beast-art/BeastArt.java <assets> worlds` (the seed, the ability's icon).

Code: `SmallWorlds`, `SmallWorldDoor`, `SmallWorldGateBlock`, `WorldSeedItem`, `SmallWorldCommand`, client `SmallWorldClient`,
`SmallWorldDoorRenderer`, `SmallWorldGateRenderer`; tests `SmallWorldGameTests`.

## The Astral Realm

Beyond the Overworld's sky lies the **Astral Realm**: space, where the Overworld is one planet among **3,600**, round some
560 stars, and every other planet has land of its own to walk.

**Getting there.** A **Nascent Soul** or stronger on either path (as the realm lets them wield it), flying up past **Y 340** in the
Overworld, rises out of its sky into space, over the Overworld's lit side. Weaker cultivators are told the sky thins to nothing
above them. (Y 340: just above the build limit, so a Nascent Soul's pool can carry them there from a hill, and Mid and up from
the sea.) The **Upper Realm**'s sky is the same way out (since 2026-10-19: it is the heaven over the same world), past **Y 540**
there (since 2026-10-22, the user's ask: its islands rose past 340 and led out into space; 540 is above its build limit of 512, as
340 is above the Overworld's 320), and one who rose out of it comes home to it, down from Y 525 over its nearest island
(`AstralRealm#exitY`, `UPPER_EXIT_Y`, `UPPER_ARRIVAL_Y`). Of the dead, only a **Ghost King** may rise (since 2026-10-19, for the four axes); it flies space as
everyone there does. Space speed goes by the higher path too.

**Space** (`astral_void`). Nothing in it is a block: the stars and planets are drawn by the client where they truly are, and
you fly among them. Everyone in space is always flying, **on no qi**, **where they look** (since 2026-11-24, `client/SpaceFlight`):
forward goes along your look, up or down as it points, strafing goes level to either side, and jump and sneak still go straight up
and down, every way as fast as level flight (vanilla's flight moves across by your turn alone, and up and down at about two-thirds
of its speed across, a third of its sprint), so a star overhead is no harder to reach than one ahead. The speed is your realm's:
Nascent Soul 0.12 (vanilla
flying is 0.05), Heavenly Being 0.20, Four Axis 0.32, Dao Integration 0.44, a little more each stage; sprint for twice that. From
**Void Shattering** on, far swifter (the user's ask, 2026-10-22): Void Shattering 1.2, Sacred Vessel 2.0, Entering Nirvana 3.0, True
Immortal 6.0, more each stage (to the next star sprinting: Four Axis about two minutes, Void Shattering half a minute, True Immortal
five or six seconds, some 2,700 blocks a second). So swift a flier goes through space unswept for blocks (there are none:
`AstralRealm#passesThrough`), the client doesn't hold it while space's empty chunks load (`client/mixin/SpaceLoadingMixin`), and an
atmosphere crossed between two ticks still sets it down where its way met it (`AstralPlanets#atmosphereAlong`; the land there made
ready two seconds ahead along its way). Flying space faster than a chunk a tick loads none of its chunks meanwhile
(`AstralRealm#zooming`, `mixin/ChunkMapMixin`, as vanilla spares spectators): making, sending and saving a True Immortal's hundred
chunks a tick held the server at 60 to 100 ms a tick; they load round the flier two seconds after it slows (`ZOOM_HOLD`: its packets
come in bunched, and loading them at every lull cost as much), and no Vestige rises round it while it races. Qi gathers at **a
quarter** of the lower realms'. A star's heat burns whoever comes within 1.6 times its radius, and its fire consumes those who
reach it. Anything dropped in space (a death's things too) and any experience let loose there **floats** where it is, slowing
to a stop, rather than falling into the void below.
- **Space is a ball round home** (the user's ask and pick, 2026-11-24: "Currently all the stars and systems are spread out around
  you pretty much at eye level, so it looks a bit weird. I want them to be all around you"; `AstralPlanets#ball`). The systems lie
  all round the home system, above, below and to every side, nearest home first, on a scattered grid in three dimensions 18,400
  blocks apart with some reaches left empty and every place jittered: neighbours some 14,700 blocks apart (half nearer), as they
  were across the old flat layout, and the farthest stars about 106,000 blocks from home (they were 239,000). From home half the
  stars stand 30 degrees or more above or below the horizon, where before nearly all lay within 10 degrees of it. Each system's
  planets circle its star in a plane of its own, tilted at random; Taiyang's lies flat, as it always has. Taiyang is space's middle,
  the Overworld beside it as ever, both raised with the rest to Y 170,000, so the ball's lowest point is some 30,000 blocks above the
  void dimension's sliver (heights checked against vanilla: entities are tracked and saved by their column whatever their height,
  the server clamps heights only at 20,000,000). **A bound** 140,000 blocks out from Taiyang (some 17,000 past the farthest planet's
  air) turns a flier back, as space's floor and ceiling did; Vestiges keep inside it. From home the ball puts about twice the planets
  and four times the small star faces within drawing size, so a body well outside the view (past the screen's corners by 20 degrees
  and its own size) isn't drawn (`AstralSky#inView`): its mark, its shade on a glare and what its face hides still count.
  - **The same stars and planets.** Each system is still made from its square of the old flat grid, in the same order, then moved
    whole into the ball and turned, so every star and planet keeps its size, colour, kind, qi, rings, name and land (each planet's
    land is kept by its index, never its place). The dead sun's crater stays on the world it was raised on (`LegendSites#deadStar`
    goes by the old layout's places).
  - **Worlds from before.** Anyone found in space where the old layout had them (below the ball) is set down at home, where they
    rose from, with a line saying the heavens shifted; the jump costs no years. A thing left hanging there (a dropped item, a body, a
    beast) moves with its system to the same place by it when someone first flies over it (`AstralPlanets#fromOldLayout`); a
    Vestige there is let go, and new ones rise in the new space. Bodies whose owners' ways keep where they are (a clone's, a
    projected soul's, the inner realm's, a puppet, a soul vessel) are left where they were.
- **The stars and planets.** Star systems lie about 16,000 blocks apart, each a star with two to seven planets, some with moons
  (32%) or rings (14%). The Overworld's star,
  Taiyang, has three to five planets besides it. Each planet has a **kind** (verdant, temperate, ocean, desert, mesa, frozen,
  jungle, mushroom, volcanic, ashen, crystal, swamp, barren, blossom, savanna or taiga) and its own numbers within it (how much
  sea, how high its land and mountains, how warm and wet), so planets of one kind still differ; a few verdant ones come out
  much like the Overworld.
- **How they look.** Each planet is painted from its own land (`PlanetPainter`): the same continents, seas (shallows turquoise,
  the deep dark), ice caps, deserts, forests, mesas' bands, mountains and their relief, lava's glow on the night side, a crystal
  world's glints, under clouds and their shadows, lit by its own star from where that star lies, the terminator warm where the
  planet has air. **The planets turn** (2026-11-28, `PlanetDay`; below): each is lit by the hour of each place on its land (the
  `planet_face` shader lights its painted colours and relief as it turns; under a shader pack's own passes, its colours shaded by its
  star), so its day side sweeps across its land once a day and its night side is where its land has night. Then its air's glow round
  the rim (lit on its sun's side, all round when the sun is behind it) and its rings,
  lit on either face and dark in its shadow. Textures are painted at the size the planet is seen, up to 2048 by 1024 for the one
  you're approaching (on threads of their own, sharper ones replacing the first as they're ready).
- **The stars** (the user's ask, 2026-11-23: "The stars look a little strange, and their look changes when you get really close to
  them"; `StarDraw`). A star is one body from a speck to the edge of its heat, only growing and gaining detail as you come near.
  - **Its size.** Within 8 of its radii a star (and its planets) shows at its true size, and so does the sun of the system you're in,
    out to its outermost planet (the user's word, 2026-11-24: "no easing inside your own system"). Farther off it eases, smoothly,
    down to a speck by 40 radii; past your system's reach its sun eases back by twice that reach. The system you're in is the one you're
    deepest in (your distance from its star over its reach). Systems' reaches overlap over most of the galaxy, so near an outer planet
    that strays toward a neighbour, the neighbour can be the deeper one, and your own sun stays eased from that planet's orbit (true from
    its ground): what "your own system" means there waits for the user's word. Where two systems are about as deep, the handover
    between them is smooth. At their true size every neighbouring sun would fill the sky as a disc 20 to 135 pixels wide, because this
    realm's suns are vast beside the gaps between them (the easing kept by the user's word). A planet is its true size near it,
    wherever its star is.
  - **Speck to face.** Under 1.5 pixels across it is a steady point; up to 6 pixels the point fades as its face and corona come in,
    the point carrying the face's light so nothing jumps.
  - **Its face.** A small face is a soft disc. From about 16 pixels across it is a real sphere, drawn as the planets are, so its
    angle is exact (off the screen's middle it shows the stretch any sphere does there) (the `star_surface` shader). Its body is
    bright:
    - white-hot at its heart, warming to gold and orange over its outer part;
    - faint granulation fixed on it, crawling and growing on screen as you near;
    - brighter faculae toward the limb;
    - a slow turn.

    It has no sunspots (the user, 2026-11-23: "Remove the sun spot, make the body of the sun brighter"). A red star has a hot
    white-pink heart, its orange-red coming in gently from the middle, and fainter cells. Filling the view, a face's light is held
    under white, so its fall from heart to limb shows even up close.
  - **Its corona.** It reaches 2.6 times the face's radius at every distance: a soft rim and thin streamers of pale warm light,
    turning slowly, brighter while the face is small so they show as soon as there is one. Before the face, the point's halo is
    already in the corona's proportions, so the light round a star keeps one shape from a speck to the limb.
  - **Every soft light** (the halo, the spikes, the point's heart, the small faces, the prominences, the corona and the glare) is
    worked out per pixel by the mod's own `star_glow` shader, its faint reaches fading smoothly to nothing. Vanilla's textured shader
    throws away every pixel under a tenth, so through it each glow ended in a hard rim. The textures stay for a pack's own passes.
  - **Near it** (within 30 radii), two to four broad, soft arches of glowing gas rise and fall on its limb over 20 to 60 seconds,
    each fading to nothing at its feet.
  - **What it hides.** A nearer star's face hides the far stars' points and the planets wholly behind it.
  - **Its glare** is drawn in screen space round where it shows, never cut off. It grows as the star does and floods within 3 radii.
    It goes when the star leaves the screen, and dims by the share of its disc a planet hides (an eclipse).
  - **Its heat.** Within 3 radii the screen's edges warm and shimmer slowly; at 1.6, where its heat burns, they glow.
  - **Under a shader pack.** Space's sky is drawn again over the pack's finished frame (SkyLayer), with the face's shader. On a
    planet's ground under a pack, the face is the soft disc instead.
  - **Seen from a planet's ground,** the planet's own sun is its true size (no easing there), still capped so it never fills the sky;
    the cap shrinks the whole star.
- **The sky of space** (the user's ask, 2026-11-23: "The background is a bit much. It's hard to see where the actual stars are and to
  travel to them"; `AstralSky#backdrop`).
  - **Calm:** the nebulae at half their old strength, fewer of them with clear black between and darker lanes in them, and the
    galaxy's band narrower. The first time the sky is painted (a few seconds after you first reach space) it fades in over two
    seconds.
  - **The far stars:** 2,000 of the field's 6,500, most a pixel or less across, steady (no air to twinkle through), and none brighter
    than a sixth of white.
  - **The stars you could fly to** are steady points never smaller than 3 pixels (up to 4.5 for the nearer ones): a near-white heart
    and a soft halo in their own colour, which stays round a star's small face as it comes in and hands over to its corona. The
    nearest six, and the one you look at, wear faint diffraction spikes (four or six), fading in and out as a star joins or leaves
    them, never switching (the reach of "the nearest six" eases over half a second when a near star turns into its face or back). The
    galaxy's band lies in a plane of its own, tilted for each world (it ran along the old flat layout's plane while there was one).
  - **Measured:** the dimmest real star in view outshines the brightest painted point by nearly two times or more (1.9 at the least
    in AstralCheck's sky measure), where before the painted points outshone the real ones.
  - **Other systems' planets** come in by their size on screen as you near them, no longer all at once at 12,000 blocks.
  - **A planet's own night** keeps the rich old sky. So do the Great Void's and the small worlds' skies, which share the painter.
- **Star Sight and courses** (`StarSight`, `AstralVisits`).
  - **Star Sight.** Resting your crosshair on a star (within 3°, or on one of a system's planets when you're inside it) for 0.3 s puts
    a small gold bracket round it. Beside it, out of the middle third of the screen, in the Hall's look:
    - its name;
    - how far it is in blocks, and how long it takes at your sprint;
    - its planets as small diamonds in their kinds' colours, the habitable ones edged in jade;
    - "Been there" once you've reached its system, "Not been there yet" before.

    A planet shows its kind and qi, and "Landed here" or "Not landed here yet".
  - **A course.** The course key (**N**, rebindable) on what you're looking at sets it as your course. It keeps a jade bracket, with
    its name and how far beside it, never in the middle third of the screen (only the bracket goes there): beside the bracket where
    that's clear, else at the middle third's edge at its height, below Star Sight's panel if they'd meet. Off screen or behind you,
    a jade mark at the screen's edge points the way. N again clears it. `/astral where` gives the course's distance and the yaw and
    pitch to face it.
  - **Arriving** within 5,000 blocks of a star tells its system's name once in the action bar ("The Hanyue system · 4 planets").
  - **Saved per player:** the systems you've reached and the planets you've landed on.
- **Vestiges of the Void** hunt there (below).

**The planets' lands** (`astral_surfaces`). Fly into a planet's atmosphere and you come down in its sky, **over the very land
you flew toward** as the planet has turned by then (the land is the planet's map: once round its equator east to west, pole to pole
north to south), the first landing harmless; fly up out of it and you come out over where you stood. Each planet's land is 960,000
by 480,000 blocks, in a square of its own; the land you're heading for is made ready while you approach, by where you'll meet its air
at the speed you're closing on it (you may be held a moment at the edge if it isn't ready, as when you've hung above it a while: its
land moves on under you as it turns). On the land:
- the Overworld's own biomes where they fit (forests, plains, deserts, badlands, jungles, taiga, snowfields and ice spikes,
  swamps, cherry groves, oceans of every warmth, rivers, beaches, peaks), with their trees, flowers, animals, ores, spirit stones,
  qi veins, herbs and Dao steles, and four lands of the realm's own: **volcanic** (basalt, blackstone and magma, lava seas, lava
  rivers, cones with lava standing in their craters), **ashen** (tuff, gravel and ash dunes, dead bushes), **crystal** (calcite
  and amethyst under a violet sky, glowing crystal spires) and **barren** (grey regolith and darker maria, craters great and
  small, no air: a black sky and the stars by day);
- **worlds of the Overworld's kinds made as the Overworld is** (Phase 5): its own generator, with its caves, aquifers, ores, rivers,
  hills and biomes, shaped by the planet (its continents, mountain belts and climate, as seen from orbit), each kind leaning to its
  own: jungle worlds jungle, desert and mesa worlds hot to the poles (a mesa's all badlands), frozen worlds snowbound, taiga worlds
  cold, swamp worlds flat and wet (mangroves where it's warm), mushroom worlds low mycelium isles in a deep sea, blossom worlds cherry
  groves and flower forests, verdant, ocean and savanna worlds never so hot as to be desert. A planet whose land was walked before
  this keeps its old land for good, so nothing you've seen changes. Volcanic, ashen, crystal and barren worlds, and every moon, keep
  their own land;
- the planet's **own qi** (`AstralPlanets.Planet#qi`), from a fifth of the lower realms' on barren worlds to up to 3 times on
  crystal and blossom ones (now and then a richer one), never past 3 times (it went to 6, and a rich planet outdid everything
  short of the Upper Realm's ten);
- its own **sky**: its star rising and setting by the hour where you stand, sized by how near it is, a sunrise's and a sunset's glow
  over the east and the west where there is air (since 2026-11-28, as the Overworld's sky has them), its sister planets and moons
  where they truly hang, the stars by night (all day where there is no air), clouds only where there is air. The land lies on its
  sphere mirrored, so the sky over it is space's in a mirror, drawn with its faces wound the other way so every globe in it shows
  the side toward you (the user's word, 2026-11-28: the star looked see-through by day; `AstralClient#bodies`). Where there is air a
  planet's unlit side is the air before it, the sky's own colour there at every hour (light blue by day, dusky at twilight, dark at
  night), the stars behind it hidden, and its lit side shows on it, faintly by day, as the Moon's; where it lies on its star's face it's
  black, an eclipse (`PlanetDraw#planet`, `PlanetDraw.Airlight`).
  **Under a shader pack** the pack draws the sky and its sun its own way, and its twilight: the mod's stars and nebulae come into it
  once the night is full (its sun some 6 degrees under, the weather clear), all at once (the pack can't fade them in); the mod's sun
  isn't drawn (nor a planet standing before it), and the planets' and moons' light is added over the pack's finished sky where it's
  open (`SkyLayer`; drawn in its sky they came out as dark discs, or as its sky). By the full night each planet hides the mod's stars
  behind it there, its unlit side the sky where it stands: the dark night high up, the pack's haze and clouds low down (`PlanetDraw#
  cover`, `sky_layer_cover`); a pack cloud doesn't hide a planet's lit side. An airless world's sky is space's under a pack too: all
  of it, its sun and planets, laid over the pack's (`SkyLayer`);
- its own **day and night** (the user's word, 2026-11-28: the planets turn; `PlanetDay`). Every planet and moon turns once a Minecraft
  day, each from its own start, about an axis square to the way to its star (leaning with its system's plane; home's upright), so its
  star always stands over its equator and day and night part from pole to pole. The hour is where you stand: noon on the land under
  its star, midnight on the far side, a tick later for every 40 blocks east (a whole day round its 960,000-block equator), days and
  nights as long as the Overworld's. The star stands overhead at noon on the equator and lower toward the poles; it rises and sets at
  the same hours everywhere. Everything that goes by the hour keeps the hour where it is: the light, monsters spawning in the dark,
  undead burning, beds (sleeping only in the night there, waking with the day there), villagers' days, sect disciples' days, demon
  packs hunting by night, a haunting ghost's dawn, the heaven rites' hours, daylight detectors, bees keeping to their hives by night
  (`LevelDayMixin`, `ServerLevelDayMixin`, `ServerPlayerDayMixin`, `DaylightDetectorDayMixin`, `PlayerListDayMixin`).
  **Sleeping on a planet skips that planet's night** (the user's word, 2026-11-28; `PlanetSleep`): when enough of the players on its
  land are asleep (the `playersSleepingPercentage` rule, as the Overworld's; the deep sleep of a bed's first hundred ticks), its day goes
  on to the next sunrise where its first sleeper lies and its sleepers wake. The Overworld's clock, every other planet's day and `/time`
  are untouched; the nights slept away are the planet's own, kept with the world (`defying-the-heavens_planet_nights.dat`) and sent to
  every client. With `doDaylightCycle` off its sleepers only wake, as vanilla's. On a server the "x/y players sleeping" count is each
  planet's, shown to its own players. Rain isn't cleared by it (a planet's weather is the Overworld's), so only a night is slept away
  (rain's earlier dusk counts, as vanilla's): in a thunderstorm by day sleepers only wake, or one could sleep day after day away.
  Asked from no place on it (`/time`, the level's own tick) the hour is the Overworld's. The Overworld seen from space turns too, its
  home side at the Overworld's own hour, and rising out of it you come out over its lit side by day and its night side by night;
- **flight costs no qi** anywhere in the Astral Realm, so nobody is stranded on a world of thin qi.

Fly up past **Y 340** on a planet and you rise out into space over it; fall off a land's edge and you fall out into space below
it. Fly into the Overworld's atmosphere and you come down where you rose from (in the Upper Realm, if you rose out of it). The
Astral Realm is **no lower realm** (since 2026-10-19): no cap holds a breakthrough there and **nothing suppresses** a
cultivator, so Four Axis cultivators roam it freely after their axes. A Heavenly Being Grand Perfection may break through into
Four Axis **anywhere nothing suppresses them**, not only in the Upper Realm: the lower realms' cap holds only in the Overworld,
the Nether and the End (and never on Void Shattering or above: The realms after Four Axis). No Nether portals there.

**Settlements** (`Settlements`). The lower realms' people live on the worlds that would have them (not barren, ashen or volcanic
ones): their land is laid out in squares of 640 blocks, and about every other square has a settlement somewhere in its middle,
the same on every server of the seed. One is built when a player first comes within 96 blocks of its site: a **well**, **four
huts** round it in the world's own wood (oak, spruce on frozen and taiga worlds, acacia on dry ones, jungle, cherry on blossom
worlds, mangrove on swamps, dark oak on mushroom worlds, birch on crystal ones) with a doorway toward the well, windows, a
barrel, a workbench and a lantern, and **5-8 settlers**: mortals nearly half of them, the rest cultivators of Qi Refining (most)
to Core Formation (few), of the righteous path or none, each with a **wish** (the four axes, above) and keeping to within 18
blocks of the well. Settlers seek no fights (not even with the devilish path); they only defend themselves. A site whose ground is
water or lava stays empty. Each has a name ("Jade Spring Hamlet"), shown as you come
within 40 blocks. One with an axis to fill is shown now and then, while out of sight of any, the **smoke** of the nearest
settlement: how far, and which way. Which sites are built is saved with the Overworld.

**Kept alive** (2026-10-20, the user's ask): no monster is born within **64 blocks** of a settlement's well, and one that has
lost people takes in a **newcomer every two game days** from when it was first found short, until it has as many as it was built
with (a mortal or a cultivator as its founders were, with a wish of their own, walking in from its edge; those near are told).
Those whose time came while nobody was there arrive together. Its people are counted only while all its home ground is loaded.
Settlements from before were built with at least five, so they're kept to five.

**Life on the planets** (2026-11-28, the Astral brief's Part D). Every world people would live on (not a barren, ashen or volcanic
one; a moon by its kind) has what the Overworld has, on the biomes that would have it:
- **Vanilla's structures:** villages, pillager outposts, desert and jungle temples, igloos, swamp huts, woodland mansions,
  mineshafts, shipwrecks, ocean ruins and monuments, buried treasure, trail ruins and ancient cities (dungeons come with the
  biomes). Never strongholds (the way to the End stays the Overworld's) or ruined portals (no Nether portals here). A **crystal
  world** has only the mod's own: sects, demon clans and settlements (the user's answer, 2026-11-23).
- **Sects and demon clans**, laid out as the Overworld's, placed by structure sets of their own (`sects_planets`: one try per
  32 × 32 chunks, 16 apart; `demon_clans_planets`: 28 × 28, 14 apart; salts of their own; 10 chunks clear of villages) on the
  Overworld's sects' and clans' biomes and the crystal worlds' (a crystal world's clans are dragons). They found themselves round
  players on the planet as the Overworld's do round players there. On the Sect List, in their people's talk and on the Sect tab a
  planet's sect is "of" its planet ("the Azure Cloud Sect of Lingxu"); the list holds only sects someone has come near, so it grows
  only where people go. Players may found sects on these worlds too, and a sect's errands and letters keep to its own planet.
- **How strong, by the planet's qi** (the user's answer, 2026-11-23): at ×1 or less a planet's sects are the Overworld's; each
  0.25 above it lifts every member a stage (a new sect's master and members, and the disciples who come later), up to eight
  stages at ×3, but never past the lower realms' own (the user, 2026-11-28: no Four Axis, never a middle realm sect's strength):
  a master at most Nascent Soul Grand Perfection, new disciples at most Core Formation Early, the cultivators who wander there
  at most Heavenly Being Grand Perfection. The planets' people are held as the lower realms' are: none climbs past Heavenly Being
  Grand Perfection there, and a sect's member who becomes a Heavenly Being leaves it. Their libraries, clothing and exchanges are
  the lower realms'.
- **Wild demon beasts** by biome at the Overworld's tiers, and **wandering cultivators and mortals** as in the Overworld.
- **Settlements** stay, but none comes within 10 chunks of where a village or a planet's sect may stand, and none is built over a
  structure already there.
- **Where a structure may start:** only on a world's land, 256 blocks or more inside its edge all round (no piece over the void,
  none across the land's east–west seam), and never within 8 chunks of land made before this was built: land already made takes
  no new piece, so a village or a sect there would stand cut in two (and a settlement built before has every structure give way to
  it). Those chunks are read once from the planets' region files, at the first start with it, and kept in the world's
  `data/defying-the-heavens_planet_life.dat`; a world made afterwards keeps none.
- **The land round them** is shaped as the Overworld's is (drawn up under a building, cut away over it): on the new planets by
  vanilla's own generator, on the old land by the same shaping weighed against its ground, only where a structure stands near.
  Under a sect's or a den's buildings the planets (and the Overworld, since 2026-11-28) also bank the land up to the paving, in a 45°
  slope from each side, down to 16 blocks under it (`SectBeard#bank`): vanilla's shaping fades with depth, so a building more than some
  five blocks over the land stood on a shelf over a hollow. No crystal spire stands in a sect's or a den's grounds (a spire that touches them isn't made).
  Everywhere else the old land is made exactly as before.
- No secret realm's Seal stands on a planet (the user's call, 2026-11-21).

`PlanetLife`, `PlanetSurfaceGenerator`, `StructurePlanetMixin`, `ChunkGeneratorStructureStateMixin`, `SectSites`, `SectManager`,
`Settlements`, `MethodManualItem.Shelf`.

**Vestiges of the Void** (`VoidVestige`). Black things of the deep void, shaped like the deep sea's dragonfish: a long eel's body
that follows the path its head swims, a great fanged lower jaw jutting past its snout (snapping shut as it bites), a huge pale
eye, a lure hanging from its chin, rows of violet lights along its belly, faint starlight in its skin and a violet sheen at its
edges. They hunt whoever flies **open space**, never the planets: they turn away from a planet's air, and reaching a planet's sky
is safety.
- **Strength:** a cultivator's, from **Nascent Soul Early** to **Heavenly Being Grand Perfection** (the most a lower realm
  sustains), with health half again a cultivator's of that stage and a bite of its attack.
- **Size:** larger with every stage, from 14 blocks long at Nascent Soul Early to nearly **100** at Grand Perfection.
- **Speed:** a little faster (8%) than a cultivator of its own stage sprinting through space, so one who has only just reached
  the void can't outrun one of their own strength; a stronger cultivator can. They lunge now and then.
- **Where:** after your first 30 seconds in space, every 10 seconds there's a chance one comes for you, 100-150 blocks off (at
  most two round you, 32 in all, none on Peaceful). Near the Overworld they are of Nascent Soul Early; a stage stronger at most for
  every 14,000 blocks out in any direction, Heavenly Being Grand Perfection beyond about 98,000, among the outermost systems (since
  space became a ball, 2026-11-24: before, a stage every 30,000 across, the strongest beyond 210,000). Felt before they are seen ("Something vast
  stirs in the dark..."). Unseen by anyone for 20 seconds, they slip away.
- **Drops:** spirit stones (low, mid or high grade by its strength) and experience.

**Commands.** `/astral where` (anyone: the planet you're on, its kind and qi, where on it; or in space the nearest star and planet
and the Overworld's distance, and your course if you've set one). Op: `/astral visit <kind>` (beside the nearest planet of that kind),
`/astral planet <index>`, `/astral vestige <rank>` (12 Nascent Soul Early to 19 Heavenly Being Grand Perfection, near you in space),
`/astral life` (on a planet: its nearest sect, demon clan and village as worldgen places them, and how strong its sects are).
`/locate structure defying-the-heavens:sect_planet` (or `demon_clan_planet`, or any of vanilla's) works on the planets too; for a
structure the planet you stand on can't hold (no biome of its for it, or a crystal world and not the mod's own), it answers none at
once, as do treasure maps. `/place structure` keeps the same rules there (where a structure may start, above).

**For developers: the Astral capture runs** (2026-11-23, the Astral brief §10). In a game started with `-Ddth.dev=true`,
`/vfxcapture` hands every `astral:` spec to `AstralCapture`. Each run uses the effects' recorder, folders and records, and the subject
is made a spectator for it (spectators load no chunks meanwhile); everything is put back after.
- **`astral:star:<index|nearest> [angle=0|45|80] [hud] [perf] [secs=N] [far=<blocks>]`**: a fly-in from 20,000 blocks (or `far`) to
  1.7 radii, each tick the same share closer, one view per angle (the star straight ahead, or 45° or 80° to the side). `far=60000`
  starts it where Taiyang is a speck, so the point's change into a face is in the run; the perf runs keep 20,000, the way the old
  code's frame times were measured.
- **`... eclipse`**: one of its planets sweeps across its face.
- **`astral:sky:<orbit|deep>`**: the six cube faces, then a slow turn, from the Overworld's orbit or 200,000 blocks out.
- **`astral:sight:<index|nearest>`**: Star Sight on a star, the course key pressed (the harness's "[DTH-COURSE]"), the view turned
  25° aside (the course's bracket on screen) and then away (its mark at the edge), then Star Sight on the Overworld; the HUD on.
- **`tools/astral-check/AstralCheck.java`** measures what VfxCheck doesn't:
  - `star`: the face's radius against what its size as drawn predicts (eased, but true in one's own system), the corona's body
    (between its streamers, every other star and planet in the frame left out), their ratio and the brief's rule (every resolved frame
    within ±10% of its median), the corona's light at 1.3, 1.5 and 2 faces beside it, the light round the star in a small disc, the
    light in its spikes' arms while it is a point (a ring 8 to 22 pixels out, steps over two frames), and, where the star's middle is
    off the frame, where its limb crosses two rows against its true angle; as CSVs, charts and a sheet;
  - `sky`: the dimmest real star drawn as a point against the brightest painted point (stars behind a nearer star's face left out by
    angle, as the sky hides them), the points over set levels, the share of open sky the nebulae light; `--key` adds the four-view
    test sheet and its key;
  - `compare` and `orbit`: Part C's sheets and numbers (below).

**For developers: Part C, planets made by vanilla's generator** (the Astral brief §4; the spike 2026-11-24, every kind in Phase 5,
2026-11-28). A **new** planet (`PlanetNoise#isNew`: of a kind the Overworld has, not the Overworld, not a moon (the brief keeps the
moons' land), its land not begun before Phase 5) has its land made by vanilla's own Overworld generator (`PlanetNoise`): its router rebuilt with
four inputs, continentalness, erosion, temperature and vegetation, taken from the planet's own shape (`PlanetClimate`, from
`PlanetTerrain#climate`: the continents, mountain belts and climate seen from orbit) with vanilla's noise of each over it for the local
variety. Everything else is vanilla's: the terrain splines, caves, aquifers, ore veins, the surface rule, the carvers, the features, and
the biomes from the Overworld's own table. Each planet's noise is its own (its seed), so two forest planets differ.
- **How far inland:** a planet's land spreads over vanilla's bands of continentalness as the Overworld's land does (measured: coast,
  near, mid, far and very far inland), so each continent's heart reaches the very far band, where vanilla's dripstone caves lie.
- **The seam:** the land wraps east to west, and vanilla's local shape doesn't, so within 600 blocks of the land's east and west edges it
  is deep ocean, easing back to the planet's own by 2,400: both sides meet under the sea, a strait some 4 km wide, painted as sea.
- **From orbit:** the painter colours such a planet's land by what vanilla's table gives its shape there, the zones a pixel's ground would
  have over vanilla's local wanderings (its erosion, ridges, warmth and damp) mixed (`PlanetClimate#fromOrbit`), leant and swapped as
  the land is; its seas by the cheap `#seaFromOrbit`, the ocean the table gives at their warmth (a frozen world's seas ice, its seam's strait
  the deep ocean of its warmth). Kept by the bands of vanilla's table each of a pixel's nine points falls in (within a band every value
  gives the same biome; each kept answer worked out at its bands' middles), so a painting asks the table a few hundred times (Phase 5
  round 1: keyed by the climate rounded before the lean, deserts painted four to six times as slowly). A swamp world's painter takes its
  ridges inside vanilla's swamp slices (`#SWAMP_RIDGES`: with two of the usual three in its high and peak slices, it painted jungle); a
  taiga world's, its warmth's wanderings at half the usual spread (`#COLD_WARMTH_WANDERS`: with the usual, a third of a pixel's points
  across its middle latitudes fell snowy, and it painted pale sage).
- **From orbit, the look** (`PlanetLooks`, `PlanetPainter`): the wet worlds (ocean, jungle, swamp) at 0.36 to 0.48 cloud cover and mushroom
  worlds at 0.32 to 0.44 (they were 0.55 to 0.7 and 0.45 to 0.6: Phase 5's review found the jungle and swamp worlds all cloud), a swamp's
  clouds a murkier grey; each world's cloud belts its own: two to four from pole to pole, where, how strong, and how they wave east to west
  (every world had the same three straight belts); sea ice a paler blue than the land's snow; the snowy forests (grove, snowy taiga) a
  grey-green, as dark spruce under snow looks from above (they were near white). The ice and those colours reach old planets' paintings too.
- **Each kind's lean** (`PlanetClimate.Lean`, `#swapAt`): vanilla's table makes all its hot band desert and badlands, its jungles warm,
  its swamps only its flattest and wettest inland land, and its mushroom fields only past the deep ocean, so each kind bounds vanilla's
  temperature (after its local noise) and some move its other inputs: verdant, ocean, jungle and savanna worlds never hot; blossom
  worlds temperate at most, cherry groves in their broad regions (`PlanetTerrain#region`: two thirds of their woods and meadows) and
  flower forests for their dark forests outside them; taiga worlds cold at most and a little warmer than their shape (their snow toward
  the poles); frozen worlds all in the frozen band; desert worlds hot
  and flatter (vanilla's hot hills are all badlands); mesa worlds hot, their deserts badlands; swamp worlds in vanilla's flattest erosion
  band away from their (lowered) mountain belts, cooler than their shape, never frozen or hot; mushroom worlds' land in the mushroom
  fields' range (-1.06 to -1.2) and their sea deep ocean rising from -1.04, so low islands in a deep sea. Temperate worlds exactly as the
  spike. Measured by the capture harness's `kindbiomes` (each kind's surface biomes over four of its worlds), held by the game test
  `eachNewWorldIsItsKind`.
- **Old planets stay old** (`PlanetGenerations`; the user's answer at Checkpoint A): the first start with this code reads the tables of the
  lands' region files (`dimensions/defying-the-heavens/astral_surfaces/region/*.mca`, each chunk kept there named), lists each planet with
  any chunk on disk, and those keep the old land (`PlanetTerrain` → `PlanetSurfaceGenerator#stack`), painter and biomes for good; a world
  made afterwards has none. The list is kept twice, `data/defying-the-heavens_planet_generations.dat` and the same name in
  `dimensions/defying-the-heavens/astral_surfaces/data/`, each written beside and moved into place; read from whichever copy reads whole,
  a missing or broken one written again from the other; never worked out again while one reads (a new planet's chunks would read as old).
  A scan that can't read everything (a region file or the folder unreadable), or a whole one that can be kept in neither copy, is never
  kept: meanwhile every planet's land is made the old way (so none is made new to read as old later), and the next start tries again;
  without a catalog nothing is scanned or kept. Losing both
  copies of a world that has new land is the one way to lose it: a scan then reads that land as old. It goes to each client after the
  Astral seed (`ModPackets#ASTRAL_SEED`), for the painter.
- **Landing and settling:** a new planet's arrival height is vanilla's own (`PlanetNoise#surface`: its noise, no chunk made), and its
  settlements stand only on ground its noise makes dry (`PlanetNoise#dry`, kept per site).
- **`compare:biome:<biome> [cave]`** (`/vfxcapture`, dev): that biome in the Overworld and on the nearest new planet that has it (of 24
  new planets, the biome's own kind's first: a mesa world's badlands are its swapped ones), both places chosen by one rule: the biome over
  80% of a 128-block square with no sea, river or beach in it, the spot its deepest point, water standing over the ground at no more than
  2 of the square's 64 points (from the generator's noise; a swamp's and a mangrove swamp's water is the biome's own, so any); the
  Overworld's clear of any start chunk of a surface structure that its biome there allows (with `cave`, of any structure: the planets have
  none), searched from 36 starts on three rings; the planet's the one whose ground is nearest the Overworld's (taken at once if within 10
  blocks). The same cameras at both at noon: 64 and 20 blocks up, eye level on open ground with the clearest view (of 60 open places near
  and eight ways round, the fewest leaves, logs and solid blocks in the cone ahead), and with `cave`, in night vision, from in the rock at
  Y 0 and Y -32. Both places' chunks are made first, each one timed (and a planet still made the old way, timed the same way), its
  columns' tops kept with and without leaves (`<world>-heights.bin`), and counted over the square: each surface block's share and trees per chunk over the biome's
  own columns, ores per chunk (and per thousand blocks of stone), and the caves' open share under the ground in three bands from Y -56 to
  39. `AstralCheck compare` lays each view's last frame side by side with the numbers, naming any view of under ten frames (`--blind`:
  labelled A and B at random, each frame cut at the made land's far edge, what sky or void is left painted one flat grey in both: above
  the ground by depth, each pixel's line of sight marched through the kept heights (leaves only as a canopy under each tree's top, so a
  line can pass under it), so snow stays snow; in the rock by colour; the key
  apart); `AstralCheck orbit` sets a planet's painting (lit evenly from overhead) beside a map of the biomes its generator chose and says
  how far they agree, pixel by pixel and region by region.

Code: `AstralPlanets` (the catalog from the world's seed), `PlanetTerrain` (a planet's land, shared with the painter),
`PlanetSurfaceGenerator`, `PlanetBiomeSource`, `PlanetNoise`, `PlanetClimate` and `PlanetGenerations` (Part C), `AstralRealm` (the ways in and out, qi, heat, `spaceSpeed`, the swift's crossings
and `zooming`), `QiFlight` (space's flight), `VoidVestige`, `VestigeSpawner`, `Settlements`, `AstralCommand`, `AstralVisits` (systems
reached, planets landed on, courses), `AstralCapture` (dev), mixins `PlayerMixin` (the swift unswept), `ChunkMapMixin` (no chunks round
them); client `AstralSky`, `StarDraw` (the stars) and its shaders `star_surface` (the face) and `star_glow` (the corona and the glare),
`StarSight`, `AstralClient` (the planets' skies),
`PlanetPainter`, `PlanetTextures`, `PlanetDraw`, `PlanetLooks`, `VestigeRenderer`, `mixin/SpaceLoadingMixin`; tests `AstralGameTests`,
`FourAxisGameTests`, `SwiftAndMendingGameTests` (the game-test server has no Astral Realm, so the travel was checked in game, runs 17
and 17b of 2026-10-22 too; a settlement is built there on a floor of its own).

### The Decaying Corpse Realms (Part F, 2026-11-28)

Fragments of True Immortals who fell in the war between Heaven and the demons, drifted into the Astral Realm, each a small world under a
shield (the Astral brief's §7; the user's answers of 2026-11-22 and 11-28).

- **The catalog** (`AstralPlanets#corpses`): about one for every 28 star systems (none within 30,000 blocks of home), each past its system's
  last planet and under its own sun alone (no other star nearer, nor within 16 of its radii: `#underItsOwnSun`; one hung deep in a
  neighbour's system, that star a second sun in its night), turning about its length once a day (its land's dawn at the world's day time 0), and three adrift in the dark between the
  systems; from their own random stream after everything else, so every star and planet of a world already played is as it was (a game
  test hashes the catalog against the code from before). Seven kinds (finger, thigh bone, hand, rib cage, spine, a demon's horn, a demon's
  wing), each with a name, a law, how wet, warm and decayed it is, its True Immortal's name and a starting unrest (10 to 60).
- **In space** (client `CorpseDraw`): its body from a few smooth parts (`CorpseShape`, shared with its land: a cupped hand's flat palm,
  knuckle bar and three-boned fingers, a rib cage lying like a hull round its sunken floor, nine pairs of ribs each as wide as its sea
  where it stands, curling back in over it, bare bone from here over its sea drawn low under them (its land past the sea's shore, the
  keel's ends where its gate stands and the ribs' bulges, painted on them as ever), a wing's spars standing proud of its membranes),
  kept on the card (lit afresh only as its star turns in its frame), lit by its star, its
  bone's face (client
  `BoneFace`: grained ivory, a web of cracks, made once and tiling) and over it a coarser one that reads at the sizes it's seen
  (`BoneFace#coarse`: a few bold fissures, great dark stains of rot), the cracks' cold teal corpse-light strong on its dark side, its
  bold fissures' light seeping round them (`#coarseGlow`), its land painted on its top face in muted greens (forests darker, highlands
  greying, rot staining toward the barrens; a rib cage's sunken sea dark in the cage's shadow); its shield a glass dome over its land seen only as a cold sheen building softly toward its rim, drifting brighter and fainter as light on rippled glass, with a glint where it mirrors its star
  (nothing laid over what lies behind it; a horn's curve laid about its length's line, so its shield fits it); by night on its land's
  dark side, while its land faces you, its people's lights (warm points where its land could hold them, by its seed: not a map of its
  villages; none adrift; on a rib cage only past its sea's shore); on the sky's shell as the planets. Star Sight marks it with a bone: its name, what it was, its unrest in words, no keeper, and whether its shield
  lets you out.
- **Its land** (`corpse_realms`, `CorpseLandGenerator`, `CorpseNoise`, `CorpseLand`, `CorpseBiomeSource`): each corpse's in a 48,000-block
  square, the body's top face (its round parts' shadows drawn in by 0.4 of their half-width, so its flank curves away beneath the edge),
  every land one piece with its gate on it whatever its bays do, but for a tapering tip's last crumb (a bay can cross a horn's tip where
  it's under 24 blocks deep and leave its end standing: never where anyone is set down, and one can cross back) (game test
  `corpseLandsAreOnePieceTheirGatesOnIt` walks each from its heart, and proves the land deeper than any bay can bite is one piece with
  heart and gate on it, both gate ends; a thigh bone's shaft runs on between its condyles so neither knob hangs on a neck a bay could
  cut); vanilla's
  Overworld generator on the corpse's fields (each part's role: joints' and membranes' plains, knuckles' and spars' ridges, knobs'
  highlands, a palm's basin, a rib cage's hollow sea, a finger's ring lake; rivers down a thigh's marrow channel, a hand's creases, a spine's
  channel), temperate on the whole. The cliffs' line bitten into bays (`CorpseLand#bite`, up to some 24 blocks), each floored with a ramp
  of bare bone rising from the body's flank to the bay's own cliff (`#bayFloor`; every chunk holding any of it made: `#landOf` by the
  body's depth before the bays). Past the edge nothing (cleared again after each chunk's
  features, in every chunk they reach: no leaves or vines hung on the cliffs); within 12 blocks of it the cliffs are rock to the bottom (no
  cave, no spring; water over the ground there filled with soil and grassed). Under the ordinary stone the body from some 22 up: bands of
  bone, calcite and dripstone, then the decayed core (soul soil and packed mud, bone marrow's columns), dark red qi veins (nether wart)
  through it all. The rot barrens (`corpse_rot_barrens`: ash ground, bone piles, dead trees, no beasts, a low cold mist: the fog closes in
  over them, client `CorpseSky#fog`) and the essence hollows (`corpse_essence_hollow`: an uneven bowl, its rim wandering and eased into
  the land, its terraces broken, four to eight winding veins of dark flesh and mud with a rare glint, a dark teal heart, each its own; a
  sealed vault under it, loot `chests/essence_vault`). A structure search there (/locate, a map, a dolphin) only from a land
  with a sun, never for the sea's structures, and no farther than 12 of its placement's regions (`#findNearestMapStructure`).
- **The shield** (`CorpseRealms`; in space a capsule round the body's length, as wide round it as the body spreads, its ends rounded and
  reaching 0.62 of the length out: `Corpse#shield`, `#shieldAcross`, `#shieldStraight`, `CorpseShape#across`): fly into it from space (the swift where their way met it, the shield or a planet's air whichever came first) and you
  come down over the land under where you met it, a ripple of light spreading in space where you touched it; the first time, a line says
  what it is and how to leave. The lid at Y 300: below Four Axis pressed back with a ripple, Four Axis and up (by their true rank, either
  path's: `TwoPaths#travelRank`) out into space over the fragment. The wall at the edge holds everyone; one fallen into the void under the
  cliffs, or off them into a bay (caught before its floor of bone; one standing or flying there is let be), is set back on the land, the
  fall harmless. A mount carries no one through (they're set off it first, the fall harmless); a Homeward Talisman below
  Four Axis finds only a core on the land one stands on. The gate (a ring of bone and sea lanterns at Y 286 over one end of the land;
  open, a sheet of cold light fills it and a glow rises from it to the lid: client `CorpseGate`) opens at each dawn for three minutes, told to
  everyone inside a minute before, as it opens and as it closes; anyone flies out up through it while it's open. No Spatial Tear opens
  there below Four Axis; from it one tears straight out into space. Qi half the lower realms' (an essence hollow 1.5), the cap held
  inside (a lower realm). Vestiges of the Void turn away from the shields. Wanderers and beasts only on those with a sun.
- **Its sky** (client `CorpseSky`): the air's gradient by day (thin: a deeper blue overhead) with a faint sheen of the lid high overhead,
  its wall at the horizon all round a thin band of cold sheen, edge on (by night faint teal), and under the horizon, the ways the land has
  ended within sight, the body's own shadow, dark, the universe showing in it by day (`CorpseSky#openWays`, `AstralSky#dayFill`); the
  universe through the shield turned as the corpse lies (its own star
  its sun at its true size, no neighbour's: `AstralSky#ownStarOverride`; its own planets lost in its glare as they near it, never
  crossing its face: `#lostInGlare`), dusk's glow muted, the night's corpse-light veils (thicker the more restless it is; groaning, faint
  by day too, and the day's sky and fog soured toward a greyed teal; risen, the day darkened and soured far more, the veils whole by day,
  many and thick by night, a third of them the void's violet), the body's flank from near the edge (client `CorpseFlank`: its round
  parts near the eye smooth at the land's size, each with its land's edge at the cliffs' foot, curving away beneath, a flat one (a palm)
  falling away under its edge as a rounded rim, lit by its star, wearing the bone's face two texels a block
  (`BoneFace`: weathered as long bone weathers, fissures along its length and hairlines between in old umber; up a knob by its true
  length; filtered across as well as along; each part's shifted its own way; its stains laid by where it lies, none repeating, read at
  the same places however one moves; a finer crazing over it) with its cracks' corpse-light, faint by day, softer by night, fading far
  off, and the air's haze over it far off; drawn to one within 1,200 blocks of the land's edge (so the land far off never floats); made
  once and kept on the card, made again every 32 blocks one goes, its light again only as its star turns or the air's light changes);
  adrift, midnight always (`PlanetDay`'s hours, server and client). Under a shader pack, the backdrop
  and the stars by the full night in the pack's own pass, and the flank, the veils and the universe's light low in the sky and under the
  horizon (what the pack's own pass fades out there: `AstralSky#horizonFill`) laid over the pack's open sky (`SkyLayer`,
  `CorpseSky#packBodies`; by day the body's shadow and the universe in it under the horizon too; the wall's sheen and the realm's own
  planets are the mod's sky's alone, not drawn under a pack).
- **Unrest** (`CorpseUnrest`, saved): +2 a day while anyone's on its land, +1 for a fight of Four Axis or stronger (once a minute). 25
  restless: tremors (a jolt, dust, a rumble, a line of cold teal light some 30 blocks along the ground for a few seconds), the rot creeping
  out over natural ground as a front, in patches, from its barrens (12 columns a second at most, loaded ones; never a top with air under
  it; its ash mostly tuff's grey, coarse dirt in patches; the natural leaves over it stripped, and a plainly wild tree (its crown's leaf on
  its trunk, its logs a tree's own kind, one kind, upright, on soil, nothing on its top but its leaves and nothing built beside it:
  `#wildTree`; anything else, a wall, a post with anything on it or against it, of stripped logs or on a path or floor, never touched; a
  lone bare post of a tree's own logs touching a wild crown is block for block a tree, and taken for one; so is a tree grown from a
  sapling) dying as the barrens' own stand: felled to a stump, its top broken off, or left with a bare branch or two; it recedes as
  the unrest falls, the grass back, the dead trees still dead).
  50 stirring: outbreaks by night (two Vestiges of the Corpse, Nascent Soul to Heavenly Being by the unrest; each put down -1, so an
  outbreak -2; none on Peaceful). 75 groaning: the veils thicker, the qi x0.6, outbreaks by day too. 100 risen: the corpse's own Vestige
  (Entering Nirvana's might, a boss bar taken off whoever leaves), which never leaves; put down, the unrest falls to 30 (gone any other
  way, or the unrest set under 100, it may rise again). The rot's ash is kept on record and only that recedes. The outbreak Vestiges wear
  the Vestige of the Void's body; the risen one's fore-body is its fragment's own bone (client `VestigeRenderer#fragment`: a hand-thing
  on a hand's realm; its shafts thin and its joints knobbled, wearing the realm's weathered bone, in bone's colours by day and by
  night), rimmed in its cold teal corpse-light, the void's starry tail trailing from its wrist shaped as the limb it was (a wrist, a
  forearm, knobs at elbow and shoulder: `#limb`), outlined in the void's violet as its lesser kin are so it holds against the night,
  fading where one's eye is in it or near (it never fills the view). One no longer on its realm's
  record (let go while its chunk slept) goes as it stirs. A tremor's crack of corpse-light and its shaken dust fall on the ground.
- **Commands**: `/astral where` (in a corpse realm: its True Immortal, kind, law, unrest and gate), `/astral corpse <index>`, `/astral
  visit corpse`, `/astral unrest <value>`. Codex: "Decaying Corpse Realms", "Vestiges of the Corpses".
- **Captures** (dev): `astral:corpse:<all|kind>` (the bodies in space), `astral:corpseland:<kind|adrift>` (a land: over it, its ground
  by day, dusk and night, its edge, its cliff and flank from outside the wall, its gate shut and open, a hollow, its rot),
  `astral:unrest:<kind>` (by day over its rot barrens' edge at unrest 0 to 100, the tremor at 25 seen close, outbreaks at 50 and 75;
  its night sky at each; its risen Vestige by day and by night).

### Sacred Masters: the corpse realms' Seats (Part G, stage G1: the rules, 2026-11-29)

The rules only; the Master's Hall, the Seat's screen, the keepers' bodies, summons and the powers' looks come in G2 (the vault's
`Astral/plan-G-sacred-masters.md`). Saved with the corpse realms' unrest (`CorpseUnrest.Data`: one SavedData for both).

- **The Seat** (`RealmSeat`): every realm with a sun has one (none adrift), at its Sacred Mountain (`RealmSeat#place`: the highest
  ground of the body's knobs, at least 200 blocks in, 300 from the gate, clear of the hollows; found once by seed). One realm, one Seat,
  one keeper; one Seat a player. The hall's ring: 16 blocks round it, 12 up or down.
- **NPC keepers** (`SacredMasters`): exactly half the realms with Seats start kept (by seed). One in four a Young Keeper (Sacred Vessel
  Early), the rest at Sacred Vessel GP, each the Withered, the Two-Faced (its minds take turns, three in-game days each), the Lightless
  or the Judge; named by an id from the seed. Exile orders: 6 of the realm's people killed on its land, or its unrest driven up 10 by Four
  Axis fights one struck in (never against its own Vestiges): barred 10 in-game days; the Judge (and the dangerous mind) at 3 and 5, for
  30. The young and the withered offer their Seats to the first worthy Sacred Vessel who comes in (holding no Seat, not barred, none of
  its people killed); one leaving on succession is recorded as gone for the Great Void (G2 gives it its journey).
- **The rite** (`/astral seat take` at an empty Seat, `/astral seat accept` for one offered or handed on; within 4 blocks of the Seat;
  Sacred Vessel, any stage, any path, by one's own cultivation, never a possessed body's; none while the corpse has risen, and one it
  rises under before its end comes to nothing): a minute kneeling inside the ring (leave it, the realm or the world, or fall, and it breaks); the
  corpse resists unless the Seat was handed on: round(unrest / 16) Vestiges (0 to 6) from second 5 to 50, Void Shattering Early at unrest
  0 to Sacred Vessel GP at 100, each put down -1 unrest, none on Peaceful; then one strike from the lid as hard as a Sacred Vessel GP's
  blow (1,961; armour counts; "fell to the realm's test"). Passed: the Seat theirs; "<name> has taken the Seat of <realm>" to everyone in
  the Astral Realm and every keeper; the realm's true name (`RealmSeat#trueName`: two words of our own by seed, none alike) shown on its
  land, and the realm known by it from then on (messages, Star Sight, `/astral where`). A new term clears the old keeper's settings,
  orders and counts.
- **At home** (on its own land): health, blows and spells' harm ×4, mending ×4 (whole in the same time); the health keeps its share
  of the whole going in and out (`CultivationStats#apply`, which every change of world runs: `RealmSeat#appliedMight`). The shield open,
  closed (nobody new) or kept to a list (named players, and its sect if wished); exile orders by name till pardoned: the exiled put out into
  space over the realm (at their spawn if the void can't bear them), and turned away where they meet the shield in space; the keeper,
  creative and spectators always pass; access isn't harm (no PvP needed). The gate at its dawn, held open or sealed (each realm's gate
  lines follow its own). The comings and goings of players told to the keeper. Cultivation forbidden to a player there (their gains
  barred on every path; the place's qi kept for their pool and years). The best spot (once a day, for a day): qi 4.5 within 16 blocks.
  Offerings at the Seat: 1 unrest for every 729 Low stones' worth (a Supreme stone), taking only the stones it needs to quiet it.
- **Capacity:** each Four Axis or stronger player coming in is logged once a day; more than four of the day's still inside strain the
  realm (a tremor for each one inside about every 30 s, its qi halved) till enough leave or are turned away.
- **Unrest:** -3 a day while its keeper's at home (an NPC keeper always is), +1 with a player keeper away and others in, +2 unkept (all
  only while a player's on the land). Abandoning a Seat (`/astral seat abandon`, twice within 30 s) or an NPC keeper falling: +40.
- **The burdens:** at 100 a player keeper is drawn into the corpse: thrown from the Seat (empty; anyone may take it again), qi emptied,
  three in-game days at half health and harm (an ambient Weakness icon shows it, kept to what's left and taken off at its end; a potion's
  Weakness is left be), no cultivation lost (away, it waits for their return). While one
  holds a Seat, every gain toward Entering Nirvana (at Sacred Vessel GP, on the heaven, demon, body and ghost paths) counts half; handed
  on (`/astral seat handover <player>`, both in the hall; the successor accepts at the Seat, a calm rite), it doesn't.
- **Commands** (the Seat's screen's stand-ins, G2's to replace): `/astral seat` (the Seat here: keeper, shield, gate, unrest, its
  place; to its keeper the exiles, list and spot), `seat take|accept|offer`, and a keeper's at home: `seat shield open|closed|list`,
  `seat list add|remove <player>`, `seat list sect on|off`, `seat gate dawn|open|sealed`, `seat exile|pardon <player>`, `seat
  forbid|allow <player>`, `seat spot`, `seat handover <player>`, `seat abandon`. Op: `/astral keeper none|npc|me`. `/astral where` names
  the keeper, the Seat's place, the shield and the gate's rhythm.
- **Seen:** Star Sight on a corpse realm: its true name once known; "kept by <name>" (a keeper one knows: told of them, offered their
  Seat, barred by them, a keeper oneself), "kept", or "no keeper"; whether its shield lets one in (barred, closed, only its keeper's list)
  and out (its gate at dawn, held open or sealed). Its own people call a keeper at home "Sacred Master" (`NpcAddress`).
- **The Master's Hall** (`MasterHall`, G2a, 2026-11-29): built the first time a player stands within 160 blocks of a realm's Seat place
  with its ground loaded (once, logged `[DTH-HALL]`, some 25 ms). A level octagonal terrace 14 round at the ground's middle height (cut
  and built up: cleared 19 up, calcite under it down to the ground), a balustrade, steps down its south side; an 11 by 11 pavilion of
  pillars and lattice-windowed walls open to the south, a double hipped roof with upturned eave corners and a finial; inside a dais with
  the **Sacred Seat** (`SacredSeatBlock`, two blocks tall: each half's model inside its own block, as Sodium lights a piece standing out of
  a block black) and candles; before it the **true-name stele** (`TrueNameSteleBlock`, two tall; the client cuts the realm's true name in
  gold on its face once known: `TrueNameSteleRenderer`). Kept: candles lit, lanterns at the eaves and two inside, the Seat aglow (light 7);
  unkept: dark, vines on its corner pillars, moss on its terrace, cobwebs under its roof (only where its own pattern puts them), its look
  following its keeper within 2 s. Styles (`/astral seat style jade|vermilion|moon|ink`): its own blocks laid again, nothing the keeper put
  inside touched. Its barrier: only its keeper (and creative) breaks or places blocks, sets fire (flint and steel, fire charges) or pours or
  scoops with a bucket within 16 of its middle, 4 under its floor to 20 over it. Using the Seat: accepts an offer, takes an empty Seat (the rite), else shows the Seat's state. Kneeling is measured from the Seat
  block, and the rite's ring round the terrace's middle at its floor; the rite's Vestiges come out of its floor. Capture:
  `astral:hall:<kind>` (unkept and kept, noon and night: front, quarter, above, inside, stele).
- **The Seat's screen** (client `SeatScreen`, G2b, 2026-11-29): a player keeper using their own Seat opens it (anyone else's use is as
  above). The Hall's ink and gold, as the mission board's: the heading, the unrest in number and word, six tabs. **Realm:** the map (the land
  as painted from space: `CorpseDraw#landPainting`) with every player on it, the nearest 48 cultivators, the corpse's Vestiges (the risen
  larger), the gate, the hall and the best spot, each named when pointed at; its true name, its keeper and days kept, the unrest, the
  strain, how many are on its land, the gate's next opening. **Who enters:** the shield's three ways, the sect's toggle, the list and the
  exiles (with their days) to pick from, a name box with Add to list and Exile, Remove or Pardon. **Gate:** Dawn, Held open, Sealed.
  **Cultivation:** those forbidden (Allow), a name box with Forbid, The best spot here. **Offerings:** what the stones in hand are worth and
  how many it would take; Offer. **Hall:** its four styles, Hand the Seat on (a name), Abandon (twice). The map stands in the left column
  where a tab has no list. Every act goes to the server (C2S `seat_act`) through the commands' own rules and the page comes back (S2C
  `seat_page`) with the outcome at its foot (kept there through the refreshes, cleared when the screen opens anew); asked for again every
  2 s while open (answered once a second at most); closed once the Seat isn't theirs. A list longer than its column scrolls with the wheel
  (a bar beside it); names are cut short with "..." before an exile's days, never the days; buttons and the panes' pieces move down where
  the words over them wrap further, and the unrest goes up on the heading's line where the tabs leave it no room. Capture:
  `astral:seat:<kind>` (each tab as a screenshot by the harness client: the recorder closes screens; then Who enters crowded).
- **NPC keepers in their halls** (`SacredKeepers`, G2c, 2026-11-30): while a hall ticks, its NPC keeper sits cross-legged on the Seat
  facing south: a cultivator with the record's own id (its name, and never two bodies), its rank, titled **Sacred Master** (new
  `NpcTitle`s, appended), settled at the Seat, never wandering, journeying or ascending (`CultivatorNpc#decideRogueCourse`: the corpse
  realms count as a lower realm, and ones past Heavenly Being set off for the rift); its wounds kept on the Seat's record ("KeeperHealth");
  the Withered's wounds in its look only (held at half health it fled and begged as the wounded do). On its own land ×4 health and harm (`homeMight`, in `CultivatorNpc#refreshStats` and `RealmSeat#harmFactor`), off it
  ×1. Three **Hall Attendants** (Four Axis, Early to Late by the realm's seed) at their posts: two at the dais's foot, one by the open
  south side; all at once the first time, then one an in-game day while short; with no NPC keeper left to serve, they leave as rogues a
  day later. While the corpse's **risen Vestige** is up and loaded, the keeper steps to it (from more than 40 blocks: gone in a flash,
  there in another; told to the land), fights it, and remembers each player who strikes it meanwhile (+25 regard, once a fight, "Helped"
  on the record); then steps back to its Seat. A body away from its unloaded hall is let go; the hall gives it back. **Struck:** its
  attendants answer; the striker is barred (10 days, the Judge's 30) only once the fight is over (no blow for 30 s, or they fell), so a
  Seat can still be taken by force; its **death** runs `RealmSeat#npcKeeperFell`. A keeper no longer keeping **rises** out of its hall in
  a trail of light and is gone; one that handed its Seat on journeys on as a record, a leg an in-game day (the Astral Realm, the Jade
  Firmament's sky, the Void Breach, the Great Void, the Shore), then comes to the **Shore of Nirvana's camp** as itself (`NirvanaCamp`,
  first whenever there's room). Looks (client `KeeperLookLayer`, synced `CultivatorNpc#keeperLook`: a plain white texture, `keeper_wash.png`, tinted
  and laid over it, a body a little larger than its robes for the Withered): the Withered
  radiant gold to anyone below Void Shattering, ashen grey to a Void Shattering+; the Two-Faced's head jade (gracious) or crimson
  (dangerous). Ops: `/astral keeper summon|departed|withered|two_faced|young|lightless|judge`. Capture: `astral:keeper:<archetype>`.
- **Summons in soul** (`SeatSummons`, G2c): an NPC keeper summons, from its own land, a Void Shattering+ who comes onto it (once an
  in-game day), one whose unrest driven up reaches half its exile line (a warning, once a term), a worthy Sacred Vessel by a keeper that
  offers (the summons is G1's offer; the line in chat where none can be), and once a player breaking through to Sacred Vessel there. Never
  during a tribulation, a fight (10 s), a rite, or in a clone or projection: it waits up to 10 minutes. The body is left sitting (an
  `InnerBodyEntity`: a blow or a push snaps the soul back to take it), a moment's dark, the soul stands in the hall before the Seat, takes no
  harm, strikes and breaks nothing, uses only the Seat; the keeper speaks its words in chat (by its kind and the reason; its thanks first
  to one who helped it) and its talk opens. Ending the talk, 90 s, leaving the ring, the keeper not there in 10 s, or logging out brings
  the soul back; accepting the offer at the Seat keeps them there in the flesh.
- **A keeper's powers at home** (`KeeperPowers`, G2d, 2026-12-01): eight abilities appended (61 of the switches' 64), awakened while one
  holds a Seat (`PlayerCultivation#isSeatBound`, now sent to the client in S2C `keeper_sky`), each an act used only on one's own realm's
  land ("Only in your own realm" elsewhere), each on its cooldown. **Step** (10 s): the Seat screen opens on its map in step mode; a place
  clicked is stepped to (C2S `seat_act` STEP "x z": the first open block over that ground, under the lid; refused past the land's edge).
  Aimed at the block looked at within 64 blocks, on one's own land: **Quake** (30 s: three rings out to 12 blocks over 1.5 s, each striking
  for one's blow and tossing those the spells wouldn't spare, players only with PvP on; the corpse-light cracking; cracked stone and tuff
  under it), **Eruption** (45 s: the ground glowing 2 s, then fire 12 high for 3 s, those within 4 struck twice a second and set burning;
  magma round the vent), **Meteor shower** (90 s: seven Blazing Meteors' falls, `FireSpells#fallOn`, within 10 blocks over 6 s), **White
  strike** (60 s: a ring of white light 1.5 s, then a white bolt from the lid, `SpellFx` WHITE_BOLT, striking within 3 blocks as hard as
  the rite's test ×4 at home; the rite's own test strike now looks so too). The land changed for good only with spellGriefing on, else for
  60 s; never inside the Master's Hall's barrier. **Weather** (once an in-game day): Clear, Rain, Storm in turn over its own land only
  (the client lays it over the world's on that land: `KeeperSkyClient`); a storm flashes and thunders now and then. **Lightless night**
  (once every 7 in-game days, after dusk): no universe through the shield (`CorpseSky`), darkness (vanilla Darkness, no icon) on all on its
  land but its keeper, till dawn there. **Broadcast** (60 s): chat opens with `/astral seat broadcast `; the words (200 at most) cross the
  realm's sky in a harmless flash, in the middle of every screen on its land and in chat. **NPC keepers** fight with them at home, once
  every 4 s: stepping to a foe more than 24 blocks off, else the white strike, the quake, the eruption in turn as each cools, and a meteor
  shower once a fight on a foe of Entering Nirvana or more, or the risen one; the Lightless forbids the light one night in seven (by its
  realm's seed) at dusk while anyone's on its land, and broadcasts it. Capture: `astral:powers:<kind>`.
- **The title, the rite's look, the Codex** (G2e, 2026-12-01): a player holding a Seat has "Sacred Master of <realm>" on a line just under
  their name tag in the keepers' pale gold (the player plates, `PlayerTitles#Plate#seat`: the realm's name, worded by the client); in the
  Lists a keeper's row, player or NPC (`RealmSeat#seatRealm`), has a small gold diamond after its name and the line in its tooltip. The
  rite: a ring of pale-gold light at the hall's ring closing round as an arc as it goes (`RealmSeat#riteArc`), motes rising off the
  kneeler, chimes at its half and three quarters; the corpse-light cracking where each Vestige comes up; broken, a puff of grey smoke;
  won, after the white strike, the realm's sky flashing, "<name>" over "takes the Seat of <realm>" on every screen on its land, and a
  fountain of gold light off the Seat with a bell. Codex: Sacred Masters, Taking a Seat, A Keeper's Powers and Burdens (unlocked with
  the Astral pages). Capture: `astral:rite:<kind>`.
- **Not yet (G2):** captures of the summons; Checkpoint G's review gate (G2f).

## The Netherworld

Above the Nether lies the **Netherworld**, the realm of the dead: misty plateaus of soul soil and blackstone between about
Y 40 and 200 over a bottomless abyss, dim (the ground is seen without a torch, barely), under a sky of its own. It is a
high realm, as the Upper Realm is above the Overworld: Realm Suppression doesn't reach it, portals don't work there, and
NPC cultivators come up into it from below. But its riches are another kind of qi. Ordinary qi is as thin there as
anywhere, and though no realm lock holds a breakthrough into Four Axis here (since 2026-10-19 only the lower realms do), the
heavens' tribulation can't come to take it; what the Netherworld has is **ghostly qi**, which the
dead and those who learn the ghost methods cultivate on. And the heavens can't see it: no tribulation, Ritual to the
Heavens, Inner Realm or Soul Projection there or on the river to it ("The heavens cannot see you here."); but the dead,
whose realm it is, turn inward there as anywhere (see The Inner Realm).

There are two ways in: **die** (you wake there as a ghost), or **go up alive** from the Nether.

Code: `HighRealm` (what the two high realms share), `ModDimensions` (`netherworld`, `soul_river`, `NETHERWORLD_MIN_Y`,
`NETHERWORLD_AMBIENT_LIGHT`), `ModBiomes`, `ModNoiseSettings#netherworld`, `NetherworldManager` (the per-second tick);
client `NetherworldClient`, `NetherworldSkyRenderer`, `UpperRealmClient` (its fog). Tests in `NetherworldGameTests`,
`NetherworldQiGameTests`, `NetherworldDeadGameTests`, `NetherworldMethodsGameTests`, `NetherworldInhabitantsGameTests`.

**Shader packs.** Under an Iris shader pack the Netherworld is lit as the pack lights the Nether, and its own sky (ghost
fires and aurora) is laid over the pack's: see Shader packs (Iris) below.

### Getting there: the Soul River

The Nether's rift, the **Gate of the Yellow Springs**, stands at Nether 0, 0: placed on server start in an open pocket of
that column between Y 32 and 110 clear of lava (or, failing that, a chamber carved at Y 70), never on the bedrock roof,
with a small shrine of blackstone, soul soil and soul lanterns round it. Walk into it, at any cultivation, and you're
taken onto the **Soul River**: a glowing cyan river of streams, sparkles and wisps in a black void, with the souls of
villagers and beasts drifting down it beside you, which carries you for **60 seconds** up to the Ghost Gate. Going down
is the same river the other way: walk into the **way down** on the Ghost Gate's plaza, or fall into the abyss (below
Y 0; this takes anyone, cooldown or not), and it sets you down on safe ground in the Nether: from the way down, by the
Nether's rift, at its own height (ground near it first, never a pocket under the bedrock roof while there is any);
from a fall, under where you fell.

- The river does no harm, but it bends and sways, and its current pushes straight on: **steer** (look and move) to keep
  to its flow. Flying and gliding stop on it.
- Out of the flow for more than **¾ of a second**, or more than 3 blocks past its edge, and **your soul scatters**. Going
  up, the ascent fails: you're thrown back by the Nether's rift, hurt (60% of your max health, never your last heart,
  through armour) and dazed for 12 seconds, and the rift turns you away for a minute. Going down, it spits you out early.
- After any journey down the rifts let you be for 10 seconds, so nobody is swept straight back up.
- A relog mid-river starts the journey over; dying ends it.

**The Eye.** Off to one side of the river, square to its flow so that you must turn to see it, hangs a huge white eye in
the void: the eye of the **Chief Judge of the Netherworld**, a True Immortal. It watches the dead drift by, now and then
looks straight at the living, and blinks. **Don't meet its gaze.** Hold it within 22 degrees of where you look and the
whispers start, a heartbeat quickens, the view rolls and breathes and tears, and a crimson dark closes in; after
**10 seconds** the gaze unmakes you: you die, and your cultivation is stripped back to **Qi Refining Early**, whatever
your realm. Look away and it ebbs (from the brink to nothing in 4 seconds). Nothing below a True Immortal is spared;
creative and spectator players are untouched.

| Soul River | Value | Constant |
|---|---|---|
| Journey, either way | 60 s (480 blocks) | `SoulRiverCourse.TICKS`, `FLOW` |
| The flow's reach from its middle | 4 blocks at the start, narrowing to 3 | `SoulRiverCourse.RADIUS_START` / `RADIUS_END` |
| Grace out of the flow | 15 ticks, or 3 blocks past the edge at once | `SoulRiver.GRACE_TICKS`, `HARD_MARGIN` |
| Scattering | 60% of max health, 12 s dazed, 60 s cooldown | `SCATTER_HARM`, `DAZE_TICKS`, `SCATTER_COOLDOWN_TICKS` |
| After a journey down | 10 s before a rift takes you | `SoulRiver.COOLDOWN_TICKS` |
| The Eye's gaze | 22° cone; death at 10 s; ebbs in 4 s | `JudgeEye.LOOK_CONE`, `GAZE_SECONDS`, `RECOVER_SECONDS` |

Code: `NetherRift` (the Nether's rift and landings), `SpatialRiftBlock#leads` (a rift leads by the realm it stands in),
`SoulRiver` (the server's side: time, straying, scattering, where you come out), `SoulRiverCourse` (the river's path, a
pure function both sides share), `JudgeEye` (where it looks, when it blinks, the gaze's toll; `isImmune` is where True
Immortals will come in); client `ClientSoulRiver` (steering), `SoulRiverRenderer`, `SoulRiverSky`, `RiverSouls`,
`ClientJudgeGaze` with `mixin/GameRendererMixin` (the warping), `mixin/SoulRiverMixin`. Damage types `soul_scatter` and
`judge_gaze` (re-run `runDatagen` after changing them).

### The land and the Ghost Gate

| Biome | What it is |
|---|---|
| **Yellow Springs** | low golden riverlands of pools (held in by banks of mud and soul soil where the land beyond lies lower or a chasm opens, so none spills) and springs; the Netherworld Lotus floats on its water |
| **Fields of the Other Shore** | soul-soil meadows red with spider lilies, a dead tree here and there; the Other-Shore Flower's home |
| **Bone Wastes** | ash and bone, dead trees, soul fire burning on the ground; Hungry Ghosts gather here most |
| **Nine Nether Peaks** | dark crags of blackstone and basalt, where ghostly qi is densest and Yin Jade runs thickest |

The **Ghost Gate** is the Netherworld's hub, at 0, 0, built the first time the server starts with the Netherworld.
North to south:

- the **arrival plaza**, 21 x 21 of blackstone bricks with braziers of soul fire and soul lanterns, where the river sets
  the living down and the dead wake. The **way down** (a rift) is on its north side, and a **Method Stele** of the
  Netherworld Breathing Art faces the arrival;
- the **Gate** itself, two towering pillars of blackstone striped with bone, chains and lanterns hanging from the lintel,
  **Ox-Head** and **Horse-Face** standing guard before it;
- the **Naihe Bridge** over a channel of the Wangchuan, the river of forgetting, with **Meng Po's hall** and her pot by
  its near end, on the bank west of the Gate;
- the **Wheel of Reincarnation**, turning slowly on its dais on the far bank;
- and west of the plaza, the tall **Terrace for Gazing Homeward**, its ramp rising from the plaza's edge.

Within 32 blocks of the Gate's middle, survival players can't break or place blocks and blasts break nothing; Hungry
Ghosts and wandering ghost cultivators never spawn on its ground. The way down, the Wheel's hub and the plaza's stele
are put back on every start if something took them.

Code: `GhostGate` (the build, `GATE_RADIUS`, the fixtures' positions, its keepers), `WheelOfReincarnationBlock`(+`Entity`)
and client `WheelOfReincarnationRenderer`, `SpiderLilyBlock`, `DeadTreeFeature`, `YellowSpringsPoolFeature`. The biomes'
features are in `ModBiomes#netherworldFeatures` and `ModPlacedFeatures` (the `NW_*` features); if you change them, re-run
`runDatagen`.

### Yin corruption

A living body in the Netherworld fills with its yin. The **Yin Corruption** bar (under the qi bar, top left) climbs from
0 to 100%, its percentage written across it with an arrow (up while rising, down while ebbing, "=" while a pill holds it).
Past a quarter a cold cyan-black frost creeps in from the edges of the screen, thicker as it climbs; there are warnings
at 50, 75 and 90%. **At 100% your body gives way: you become a ghost where you stand, keeping everything you carry** for
now; none of it goes back with you when the Wheel returns you to life (see The dead, below). Outside the Netherworld it ebbs, from full to nothing in **5 minutes**; on the Soul River it holds
still. Ghosts, and players in creative or spectator, take none.

How long a stay fills it, by true realm:

| Realm | Full in | Constant (`YinCorruption`) |
|---|---|---|
| Below Nascent Soul (mortals too) | 1 minute: they have no business there | `STAY_BELOW_NASCENT_SOUL` |
| Nascent Soul | 5 minutes | `STAY_NASCENT_SOUL` |
| Heavenly Being | 10 minutes | `STAY_HEAVENLY_BEING` |
| Four Axis | 20 minutes | `STAY_FOUR_AXIS` |
| Each realm after it | twice the one before: Dao Integration 40 minutes ... True Immortal 640 | `STAY_REALM_STEP` |

times the stage's power (Early 1.0 up to Grand Perfection 1.3), times 1 + 10% for each layer of your deepest foundation
(up to 18: `BREATHING_STAY_PER_LAYER`, `STAY_LAYERS_MAX`): a Four Axis Grand Perfection stays 26 minutes, about 49 with the
ghost path at Qi Refining's Grand Perfection (9 layers deep), about 73 from Foundation Building's (18) on.

| What changes it | How | Constant |
|---|---|---|
| **Netherworld Veil** (ability, below) | yin comes in at half the rate | `YinCorruption.VEIL_FACTOR` |
| **Yang Preservation Pill** | holds it still: 3 minutes per point of potency, 15 at most | `PillItem.PRESERVATION_TICKS_PER_POTENCY`, `MAX_PRESERVATION_TICKS` |
| **Yang Fire Talisman** | burnt (right-click), drives a third of it out at once; not spent on a body with no yin | `YinCorruption.TALISMAN_CLEANSE` |
| A blow from the dead | each drives 5% more in | `YinCorruption.GHOSTLY_BLOW`, `HungryGhost.YIN_PER_BLOW` |

The **Yang Fire Talisman** is crafted from paper, blaze powder and a gold nugget with the Inscription Brush (shapeless;
the brush comes back a use more worn). It stacks to 16, and ghost cultivators sell them.

Code: `YinCorruption` (the stay, the rate, the fade, the warnings), `YangFireTalismanItem`, `NetherworldState` (saved in
the "Netherworld" compound of a player's cultivation, only when it differs from the defaults); client `NetherworldHud`
(the bars and the frost), `ClientNetherworldData`.

### Ghostly qi

The second kind of qi. Ordinary qi is the cultivator's own; ghostly qi belongs to places, and is what the ghost methods
are cultivated on and the **Ghost Qi** pool fills from. Under Qi Sense it is a sixth element, yin, its motes thick in the
Netherworld, and as thick as the Great Void's own qi over its Ancient Battlefields (about half the motes there).

| Where | Density (a Soul Sand Valley = 1) | The place adds to the pool's filling, a second | The ghost path goes |
|---|---|---|---|
| The Great Void's **Ancient Battlefields**, where the armies of Heaven and the demons fell (the user's ask, 2026-10-27: a place denser than the Netherworld) | 100 (`GhostQi.ANCIENT_BATTLEFIELD`) | 20 | x100 |
| The Netherworld | 10 (`GhostQi.NETHERWORLD`) | 2 | x10 |
| The Nine Nether Peaks | 12 (x `PEAKS_FACTOR`) | 2.4 | x12 |
| A Soul Sand Valley | 1 (`SOUL_SAND_VALLEY`) | 0.2 | x1 (the baseline) |
| The rest of the Nether | 0.5 (`NETHER`) | 0.1 | x0.5 |
| The Overworld, anywhere in it (the thinnest, the user's call 2026-10-19) | 0.25 (`OVERWORLD`) | 0.05 | x0.25 |
| Everywhere else (the Upper Realm, the Spatial Gap, the End, the Astral Realm, the rest of the Great Void) | 0 | nothing more | not at all |

On a battlefield the Cultivation tab says it is **teeming**, and a ghost-path seclusion there costs a tenth of the Netherworld's years
(`Lifespan#ghostPlaceSaving`, as the Peaks save a little). Yin corruption stays the Netherworld's alone.

The pool fills **on its own** as the qi pool does, 1 a second at Qi Refining Early wherever you are (`OWN_FILL`, Qi Refining
Early's qi gathering; since 2026-10-31, the user's pick "On its own, like qi": it had filled only from the place, never in the
worlds without yin), and the place adds density x 0.2 a second (`FILL_PER_DENSITY`, the table's numbers); the ghost path's realm
multiplies both (`realmFill`), so from Four Axis on an empty pool fills in about 40 seconds anywhere (as the qi pool does), 38 in
the Overworld, 13 in the Netherworld and 2 on a battlefield. Spirit stones and Spirit Dew don't fill it. Everyone who has one sees it as a cyan **Ghost Qi** bar: every ghost, and every living cultivator who
knows a ghost method. It holds 30 (`BASE_POOL`), plus 10 for every layer known (`POOL_PER_LAYER`: your deepest foundation's, and
the fire's and the steps'; `GhostMethods#layersKnown`), plus 20 more for every layer of your deepest foundation
(`BREATHING_POOL_PER_LAYER`). Ghost abilities and spells are paid from it, never from your qi.

**It grows with the ghost path's realm** (the user's ask, 2026-10-27: "ghost qi pool should increase with realm in ghost path similarly
to how it does with the others"; before, a Heavenly Lord's ghost path with no methods held 30 and filled at 0.05 a second in the
Overworld). On top of the methods' share the pool gets what the heaven path's qi pool gets at the same realm and stage
(`GhostQi#realmPool`, `CultivationStats#maxQi`: 100 at Qi Refining Early, 2,500,000 at True Immortal Early, 160 million at
Heavenly Lord), and it fills as many times faster as that realm gathers qi over Qi Refining Early (`GhostQi#realmFill`,
`CultivationStats#qiGather`: x62,500 at True Immortal Early), the place still its measure (the Overworld worst, the battlefields
best). As Realm Suppression and pressure leave the path; nothing from a mortal's dormant one.

Code: `GhostQi` (density, fill, pool size), `QiElement.YIN`, client `QiSenseClientHandler`, `NetherworldHud`.

### The bodies of the dead

(The user's idea, 2026-10-26; built 2026-10-31 with the user's changes: "bodies rot to bones over a few minutes, bones don't
disappear unless mined, and loot stays in the body rather than spilling out like normal. If a body is mined the loot should spill
out".) While the gamerule **`leaveCorpses`** is on (the default), a player who dies, or a cultivator, leaves its **body** where it
fell (`Corpses`, `CorpseBlock`, `CorpseBlockEntity`): a low block on the ground (on the first ground under one slain in the air,
just above a wall one fell into; none in the void or a lava lake), drawn on its back the way it faced, in its own skin (a player's
from their profile, a cultivator's own, a demon's its race's with its beast's head and tail: client `CorpseRenderer`).

- **What it carried stays in it.** Everything its death would have scattered (a player's whole pack, rings and armour; a cultivator's
  gear and loot; a demon's core) is caught as it falls (`Corpses#drops`, mixins `CorpseLivingMixin`, `CorpsePlayerMixin`,
  `CorpseLevelMixin`) and laid in the body. **Break the body** (by hand, as dirt) and it spills all it holds. Experience drops as
  ever; with keepInventory a player's body holds nothing. With nowhere to lie, what it carried drops as vanilla's does.
- **It rots.** Fresh for 2 minutes, rotting (greyed, flies about it) until 5, then **bones**: a skeleton in the same pose, which stays
  until someone breaks it (and gives 3 bones besides what it held). A dead player's things wait in their bones while they walk among
  the dead.
- **Whose it was**: shown over it when you look at it, and said when you right-click it.
- **Its blood**: a fresh cultivator's body (not a mortal's) bled once with a glass bottle gives **Cultivator's Blood** of its realm
  (`CultivatorsBloodItem`; its uses are the devilish arts', still to come), and darkens the bleeder's path by 5 (Alignment).
- **Its yin**: every body gives off ghostly qi (`Corpses#yinAt`, added by `GhostQi#densityAt`, never past the Netherworld's 10): a
  mortal's 0.5, Qi Refining's 1, half a Soul Sand Valley's more each realm (Heavenly Lord's 9.5), bones half; within 8 blocks, a
  block more for each realm. Several stack. Under Qi Sense, yin rises off it.
- **Kept few**: a cultivator leaves no body where 6 already lie within 16 blocks (a battle's dead don't pile up into lag); a player
  always does. The Netherworld's dead, a soul and a clone leave none.

The game tests leave no bodies (the kept test world would fill with them) except `CorpseGameTests`, which takes up its own.

### The dead

While the gamerule **`netherworldAfterDeath`** is on (the default), a player who dies wakes at the Ghost Gate as a
**ghost** instead of at their bed. The death itself is vanilla's (its message, keepInventory if set), its drops laid in the
body left where they fell (The bodies of the dead, above); only the respawn is the Gate's. A living visitor overtaken by yin becomes a ghost where they stand instead, and keeps all
they carry, as a ghost. With the gamerule off, death is vanilla's and there are no ghosts. A Nascent Soul on any qi path, or one
of the ghost path alone, first lingers among the living where its body lies, until the Netherworld's pull takes it down (see "The
soul after death", 2026-11-16).

A ghost:

- is drawn as cyan light in its own skin, brightest at its edges, with its name above it, and is seen by everyone in the
  Netherworld. It walks with gravity and walls, and takes no fall, drowning, fire, lava, suffocation, freezing or hunger.
  Its tread makes no sound: no footsteps on any block, no splashing, no thud when it lands (on its own client as on
  everyone else's). Ghost cultivators and Hungry Ghosts walk as silently, and none of the dead is slowed by soul sand or
  soul soil (`SoulEntityMixin`). In first person its own hand is the same cyan
  light (under a shader pack, a flat cyan glow); it swings its arm when it strikes, as the living do, and when it meditates it sits cross-legged, floating a
  quarter of a block off the ground.
- has **its body's hearts, as every stat, by the dead's share** (see "The two paths"): its ghost path's whole, as a life's
  heaven path's (a ghost path of Nascent Soul Early, 65 health), its heaven path's half (one that died on the heaven path
  alone, half its living hearts), and heals a heart every two seconds. (Before 2026-10-19: half the living's, and a heart
  more for every layer of its deepest foundation.)
- **flies freely**: the dead need no ground. Double-tap jump to fly, at every realm and as fast as Qi Flight (swifter from
  Wandering Soul Steps' fourth layer, +10% a layer; Meteor Flight's fast mode from a Core Formation path, see Meteor Flight), spending nothing (`TwoPaths#fliesFreely`; the living in a Ghost King's form fly so too, see "The two paths"); not on the Soul River,
  nor while a Ghost-Quelling Talisman binds it. Holding jump while falling, it drifts down gently.
- **touches nothing of the living world.** It can't break or place, use items or blocks (but it can use the dead's own:
  steles, Meng Po's pot, the Wheel, a ghost palace's treasury chests; and read an Art Manual, a Method Manual or a technique's
  slip, though it takes up no heaven art nor method), drop or pick up anything (but the experience that comes to it, which it
  takes as the living do, and the dead's money and writings: spirit stones, Yin Jade, the manuals and slips, a Marrow Cleansing
  Elixir: `Incorporeal#mayCarry`),
  ride, take a rift or portal, meditate on the main track, break
  through, fly on qi or a sword (it has its own flight), Realm Suppress, turn inward or project its soul. Arrows, blasts and ordinary mobs pass
  through it. It cultivates only its ghost method, half again as fast as the living do (below).
- **is struck** only by what touches the dead: another ghost's or a ghostly creature's blows, ghost fire, a Peach Wood
  Sword (in full, and twice over), a Ghost-Quelling Talisman (below), and the living who can see it, as they would a projected soul (a Nascent Soul with
  Qi Sense open lands a quarter to 70% of a blow by stage, a Heavenly Being or above all of it). A ghost's own blow on
  the living is a ghostly one, light (half a heart) but driving 5% of the Netherworld's yin into them.
- at no health **disperses** in cyan sparks and reforms at the Gate **5 seconds** later with half its health and half
  its ghostly qi. Falling into the abyss does the same (a Ghost King, below, rides the Soul River down instead). The
  scattering ends the fight: whatever fought it lets it go (`CultivatorNpc#letGoOf`), so the Gate's wardens, say, don't
  cut it down again the moment it reforms before them. A ghost that logs out scattered reforms at the Gate when it
  returns; the scattered body is marked in its own saved data (a tag), so even with the ghost's record gone (a
  development client's new random name each launch is a new player) it comes back seen and touchable, never
  untouchable for good.

**Coming back.** Use the **Wheel of Reincarnation**'s hub, on the far bank: it turns, and you return to life at your own
respawn point (your bed or anchor, as vanilla would choose it). In hardcore the Wheel refuses. **Nothing you carry goes back
with you**: whatever a ghost still holds (only one overtaken by yin holds anything, since a death drops its things and the
dead pick nothing up) falls where it stands at the Wheel, inventory, armour and rings alike, and what bears the Curse of
Vanishing is gone, just as at a death; you'll have to come back up the Soul River for it. With keepInventory on, as at a
death, you keep it all (`GhostSystem#leaveBelongings`; the same goes for `/netherworld revive`). Before that:

- **The Terrace for Gazing Homeward**: climb it, and standing at its top a ghost sees where it died (the dimension, and
  the place to within 10 blocks); a journal note keeps it.
- **Meng Po's soup**: drink from her pot or ask her for it, and when the Wheel returns you to life your medicinal
  toxicity is gone (the pills' diminishing returns start over). The living are turned away.

A creative ghost keeps the look and none of the rules.

| The dead | Value | Constant (`GhostSystem` unless named) |
|---|---|---|
| Hearts (and every stat) | the ghost path's whole, the heaven path's half | `TwoPaths#pathShare`, `HALF_PATH` |
| Healing | a heart every 2 s | `REGEN_PER_SECOND` |
| Dispersal | reforms after 5 s with half health and qi | `DISPERSE_TICKS` |
| A ghost's blow on the living | half a heart, +5% yin | `GHOSTLY_BLOW`, `YinCorruption.GHOSTLY_BLOW` |
| The Wheel's turning | 2 s | `WHEEL_TICKS` |
| The Terrace | within 3.5 blocks of its top stone; the place to 10 blocks | `GhostGate.TERRACE_REACH`, `TERRACE_ROUNDING` |

Code: `GhostSystem` (becoming a ghost, the rules, dispersal, the Wheel), `Incorporeal` (what a ghost shares with a
projected soul), `ModGameRules`, `GhostGate` (the Terrace, Meng Po's pot), mixins `SoulEntityMixin`, `SoulPlayerMixin`,
`SoulLivingEntityMixin`, `SoulServerPlayerMixin`, `SoulProjectileMixin`, `ServerGamePacketListenerImplMixin` (a hardcore
ghost isn't made a spectator); client `SoulRenderer` (ghosts drawn with the soul shader, `shaders/core/soul.*`, turned to
the dead's cyan), `ClientGhosts`, `mixin/GhostDriftMixin`, `mixin/SoulRenderDispatcherMixin`.

### Ghost methods

The ghost path is cultivated on ghostly qi, by the dead and the living alike, as the heaven path is on qi: **its own
cultivation bar**, the ghost methods riding on it as the heaven methods ride on the heaven path's (the user's ask,
2026-10-19; before, the deepest foundation's layers were the path). The foundations and the two ways of their own are
**arts** (taught by Art Manuals since 2026-11-16): each brings something as the path climbs, some abilities and spells.

**The ghost path.** A path of its own beside ordinary cultivation, and **neither builds on the other**: your ordinary realm
neither opens a ghost method nor speeds it, and a Four Axis cultivator who comes down starts the ghost path at Qi Refining
like anyone else. It **begins**, at Qi Refining Early (`GhostMethods#ghostRank`, saved as `NetherworldState`'s "PathRank"
and "PathCultivation"), with the first foundation you learn, or Netherworld Breathing itself; **the dead are taught the
first, the Netherworld Breathing Art, and Breathing's first volume as they die** (`GhostMethods#teachTheDead`, since
2026-10-31; before, the dead began the path with none at their first meditation on ghostly qi, at three quarters' pace). A
ghost path begun in death **stays yours when you are born again**: alive, the Path button draws in ghostly qi and you go on
with it. Its method is **Netherworld Breathing** (Methods, above): its volumes come from its own Method Manuals, one a realm
(the foundations carried them until 2026-11-16), and **without the volume of the path's realm it gathers nothing**; it may
break through into a realm without one, and gathers nothing there until one is found. Mortals, alive or dead, still have no ghost path until their meridians are opened. But walking both paths makes you
stronger than walking either (see **The two paths** below).

**One qi or the other.** A meditation draws in **either** the heavens' qi **or** ghostly qi, never both: on both paths, the
Cultivation tab's **Path** button (between Meditate and Breakthrough) switches which, and the path drawn in has a short rule
under its column's name (`TwoPaths#cultivatesGhost`, `#switchPath`). Switched mid-meditation, the meditation goes on with
the other from its next breath. The dead draw in only ghostly qi. Both pools fill on their own as ever; only the
cultivation follows the switch. The Breakthrough button breaks through on the path drawn in.

**The bar.** Meditating while ghostly qi flows where you sit fills the ghost path's bar, and its stages step on by
themselves, as the heaven path's do, up to the bottlenecks (below). **Every stage takes longer than the one before**, from
one realm to the next too, on both paths alike (`GhostMethods#required`: `STAGE_SECONDS` 1,150 x 1.6 a realm x the stage's
time weight, the heaven path's own x1.3 / x1.5 / x1.67 / x1.88, `Stage#timeWeight`; the next realm's Early is x2.08): the
Qi Refining stages about 25, 29, 32 and 36 minutes (2 hours in all), Foundation Building's Early 40, the whole way to Four
Axis Grand Perfection about 53 hours, at the baseline (a living ghost path in a Soul Sand Valley); ten times as fast in the
Netherworld. The heaven path steps the same way: its stages' cultivation is x1.3 / x1.65 / x2.0 / x2.45 the realm's base,
cultivated at x1.0 / x1.1 / x1.2 / x1.3 (Qi Refining Early 130 s, Grand Perfection 189 s, Foundation Building Early 208 s,
about 4.6 hours to Four Axis Grand Perfection at the bare rate). Before 2026-10-19 a new realm's Early was quicker than
the Grand Perfection before it; the paths take as long in all as they did.
The Cultivation tab's ghost column shows the bar (the stage's cultivation on it, amber at a bottleneck, gold at the top)
and what meditating here adds a second.

**The bottlenecks: the Netherworld's tribulation.** Leaving Grand Perfection, and from Nascent Soul every stage, takes the
**ghost path's tribulation** (see Tribulations), as the heaven path's take the Heavenly Tribulation: the bar stops full and
the Breakthrough button (with the ghost path drawn in) brings it on. No foundation is wanted to break into a ghost realm any
more (once, one of that realm or deeper was); past True Immortal the Laws hold the way (`GhostMethods#opensWay`).

**The arts are understood as far as the path has come** (`NetherworldState#layer`, `GhostMethods#understoodAt`), as the
heaven scriptures are: a foundation to the layer standing for the path's stage, the fire and the steps three layers a ghost
realm (up to the sixth at Foundation Building, all nine from Core Formation). Since 2026-11-16 nothing settles: learned, at
once, and as the path reaches new stages, at once too; a fall leaves them as far as the stage fallen to.

**The foundations** span the ghost path **from Qi Refining up to their own realm**, nine layers to each realm (`MethodLayers`):
the Netherworld Breathing Art has 9 layers (Qi Refining alone), the Yellow Springs Marrow Art 18 (Qi Refining, then Foundation
Building), and so on to the Six Paths Reincarnation Canon's 54 (Qi Refining all the way through Four Axis). The deeper the
foundation, the rarer it is. Each foundation's spells come in its own realm (its last nine layers). Where their Art Manuals
are found since 2026-11-16 (until then the Method Steles taught them, the deep ones on the Nine Nether Peaks):

| Foundation | Spans the ghost path | Layers | Spells (layer) | Where it is found |
|---|---|---|---|---|
| **Netherworld Breathing Art** | Qi Refining | 9 | Ghostly Wail (5); abilities Ghost Eye (3), Netherworld Veil (6) | the dead are taught it as they die (since 2026-10-31); ghost cultivators teach it and sell its Art Manual |
| **Yellow Springs Marrow Art** | to Foundation Building | 18 | Yellow Springs Tide (12), Marrow Ward (16) | Foundation Building ghosts teach it, sell its Art Manual (180 stones) and now and then drop it |
| **Ghost Core Canon** | to Core Formation | 27 | Ghost Core Burst (21), King's Decree (25) | Core Formation Ghost Kings (most palaces); the Yellow Springs Hollow's dead now and then |
| **Nine Nether Soul Sutra** | to Nascent Soul | 36 | Soul Rend (30), Nine Nether Step (34) | Nascent Soul kings (about one palace in four); the Yellow Springs Hollow |
| **Yama's Judgement Scripture** | to Heavenly Being | 45 | Yama's Verdict (39), Chains of Hell (43) | Heavenly Being kings (about one palace in eight); the Yellow Springs Hollow |
| **Six Paths Reincarnation Canon** | to Four Axis | 54 | Wheel of Samsara (48), Six Paths Annihilation (52) | Four Axis kings (one palace in twenty); the Yellow Springs Hollow |
| **Ten Thousand Ghosts Union Scripture** | to Dao Integration | 63 | Procession of Ten Thousand Ghosts (57), Gate of Ten Thousand Ghosts (61) | the Yellow Springs Hollow's vaults (6 in 100); the few Dao Integration ghosts |
| **Void-Rending Nether Canon** | to Void Shattering | 72 | Rift to the Nine Nethers (66), Bridge of No Return (70) | the Hollow's vaults (4 in 100); the handful of Void Shattering ghosts |
| **Hell-Forged Vessel Sutra** | to Sacred Vessel | 81 | Mirror of Retribution (75), Soul-Locking Pagoda (79) | the Hollow's vaults (3 in 100); the one Sacred Vessel of the dead |
| **Underworld Nirvana Scripture** | to Entering Nirvana | 90 | Black and White Impermanence (84), Book of Life and Death (88) | the Hollow's vaults (2 in 100) |
| **Netherworld Immortal Sovereign Canon** | to True Immortal | 99 | Fengdu's Walls Rise (93), Ten Thousand Souls Ascend (97) | the Immortal Realm's merchants (one in five) and the Celestial Court's Quartermaster (Generals) |

The vanilla world's deeper chests keep those of Qi Refining to Heavenly Being too (Methods from manuals, at the end). The
Hollow's two vaults are sealed anew each time it opens, and each keeps one of the four deep foundations 15 times in 100, the
chance in brackets above, with Netherworld Breathing's manual written to its realm (`SpringsHollowWorks#deepFoundation`; the
user's pick, 2026-11-16).

**The ghost path goes on to True Immortal** (the user's ask, 2026-10-22), its last five foundations those of the realms after
Four Axis (Dao Integration's and Void Shattering's spells built, 2026-10-24: `GhostSpells`; the rest still to come), every stage of them longer than the one before as below it (`GhostMethods#required`), and
its tribulation the heavens' strike counts.

A king teaches its foundation to one it is Warm to, sells its Art Manual to one it is Warm to (60 stones for the Breathing
Art, three times as much for each foundation deeper: 180, 540, 1,620, 4,860, and 14,580 for the Six Paths Reincarnation
Canon), with Netherworld Breathing's manual written to its realm, and always leaves the Art Manual when it falls.

Every layer of your deepest foundation adds +20 ghostly qi to the pool and a heart as a ghost, and (up to 18 layers) +10%
to the living's stay among the yin. Foundations don't stack: they all lay out the realms the same way, so only the deepest
counts (`GhostMethods#foundationDepth`). **A foundation found later is understood where your ghost path already stands**:
at Qi Refining Grand Perfection the Marrow Art is learned to its ninth layer; a lesser foundation you've outgrown is learned
whole, its spells in reach. (Nothing of a foundation is practised since 2026-11-16: the method practised is Netherworld
Breathing or another of the path's methods, Methods above.)

Besides the foundations, two methods of their own:

| Method | What its layers bring | Abilities | Spells |
|---|---|---|---|
| **Ghost Fire Scripture** (offence) | a ghost's blows +10% | | Ghost Fire (1), Ghost Fire Bolt (4); the fire leaps to a second foe (7) |
| **Wandering Soul Steps** (movement) | a ghost +3% swifter; from layer 4, the free flight of the dead and of a Ghost King's form +10% swifter a layer (+60% at 9; `QiFlight#freeSpeed`) | Yin Wind Steps (1) | Soul Dash (2) |

**Learning one.** First your meridians must be open (a Marrow Cleansing Elixir): a mortal, alive or dead, can't take up or
cultivate a ghost method (`GhostMethods#refusal`); anyone else can take up any of them. **Method Steles** stand on worn
plinths across the Netherworld, one in about every 96 chunks (24 before 2026-11-23), each carved at a foundation's realm: the fire's most often,
then the steps', the Marrow Art's, and now and then the Ghost Core Canon's (weights 300 / 200 / 150 / 10, of 660); on the
**Nine Nether Peaks** the deeper foundations' too (the fire 300, the steps 200, the Marrow Art 200, the Ghost Core Canon 40,
the Nine Nether Soul Sutra 20, Yama's Judgement Scripture 8, the Six Paths Reincarnation Canon 3, of 771;
`GhostMethod#steleWeight`, `#peakWeight`), and one carved as the Netherworld Breathing Art on the Ghost Gate's plaza, by where
the dead wake. Since 2026-11-16 a stele holds **one method of any path** whose volumes span its carving's realm (the fire's
and the steps' Qi Refining's), fixed by its place (Methods from manuals, at the end): right-click it to read what it holds
(the dead can too), and meditate within 4 blocks for 7 seconds, whichever qi you draw in, to learn its volumes. They're
unbreakable, and the Ghost Eye shows them through walls. An **Art Manual** of a foundation or a way (a Ghost Jade Slip until
2026-11-16, which turns into it), read (right-click), teaches it at once and isn't used up: ghost cultivators drop their
foundation's 15% of the time (a king always), and Ghost Elders sell their own, with Netherworld Breathing's manual written
to its realm. A ghost cultivator knows its own realm's foundation five times in ten (a Ghost King always), otherwise one of
the first three methods. One who is Warm to you will **teach** you its foundation once a day, whole, and Breathing as far as
its realm; if you know it, ten minutes on your ghost path's bar (`TalkSystem#teach`).

**Cultivating.** Meditate with ghostly qi drawn in (the Path button): while ghostly qi flows where you sit, the ghost path's
bar fills (a ghost cultivates only this). The **Methods** tab shows where your ghost path stands, the path's methods
(Netherworld Breathing's reach among them, a **Practise** button on each: the method practised is the one whose stele
quickens you), and every foundation and way you know with its arts (all yours to wield, or how many and the next with the
stage it opens at). (Until 2026-11-16 each layer took minutes of meditation to settle in, `GhostMethods#layerCost`: gone.)

A ghost path's stages (see The bar): each realm takes 1.6 times the one before, Qi Refining
2 hours, Foundation Building 3.2, Core Formation 5.2, Nascent Soul 8.3, Heavenly Being 13.3 and Four Axis 21.3, about 53
hours in all at the baseline: a living cultivator in a **Soul Sand Valley** (the realm's factor below is taken back out of
each stage's cultivation, so the ghost path's realm doesn't change how long a stage takes). The rate is `BASE_RATE` x the density (a Soul Sand Valley's 1 the baseline:
`GhostQi.SOUL_SAND_VALLEY`) x the ghost path's factor (`realmFactor`: -10% a realm below Nascent Soul, +10% a realm above)
x Qi Harmony x a Yin Gathering Pill's boost x 1.5 for the dead (`GHOST_FACTOR`) x 1.25 beside a stele of the method you're
practising (`STELE_BONUS`, within 8 blocks) x a possessor's guidance (Possession). Your ordinary realm doesn't come into it.

The ghost path can be cultivated **wherever ghostly qi flows**, the Overworld and the Nether included; the Netherworld is
simply the best place for it. Its qi is ten times as dense, so the bar fills **ten times as fast** there (twelve on the Nine
Nether Peaks): Qi Refining in about 12 minutes, the whole path in about 5.3 hours (the dead half as fast again). In a Soul
Sand Valley it goes at the baseline, in the rest of the Nether at half of it, and in the Overworld, the thinnest of all, at a
quarter of it.

**The foundations' layers and the path's stages.** Within each realm's nine:

| Layer within the realm | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
|---|---|---|---|---|---|---|---|---|---|
| Understood from the ghost path's | Early | Early | Mid | Mid | Mid | Late | Late | Late | Grand Perfection |

So the Six Paths Reincarnation Canon's layer 10 opens at Foundation Building Early, its 21 at Core Formation Mid, its 54 at
Four Axis Grand Perfection (`GhostMethods#opensAt`). A ghost whose ghost path reaches Core Formation is a Ghost King (below),
whatever its ordinary cultivation.

**Old worlds.** A ghost path saved before the bar (2026-10-19) starts its bar where its deepest foundation's saved layers
stood, that layer's progress the bar's (`NetherworldState#load`, once, reading the layers saved then); saves from before the
foundations spanned the realms below their own are moved over first ("MethodLayout").

Code: `GhostMethod` (the methods, their realms, layers and rarity; ids saved, add new ones at the end), `MethodLayers`
(the realm-by-realm layout, shared with the heaven methods), `GhostMethods` (the ghost path's bar, its gate and bottlenecks,
the rate, the layers understood from the path, learning, what each layer grants), `TwoPaths#cultivatesGhost` (which qi is
drawn in), `MethodSteleBlock`, `MethodSteleFeature` (`NW_STELE_CHUNKS` in `ModPlacedFeatures`), `SteleTeachings`, `GhostJadeSlipItem` (old slips into Art Manuals),
`MeditationManager#ghostMethods`, `TalkSystem#teach`, `GhostCultivatorNpc#method`; client `ClientMethods`,
`CultivationScreen` (the Cultivation tab's ghost column and Path button, the Methods tab); `/method path <realm> <stage>`
and `/method progress <seconds>` (Commands).

### Ghost Kings

One of the dead whose **ghost path** is **Core Formation or above** is a **Ghost King** (`GhostSystem#isKing`): it took
the Ghost Core Canon (or a deeper foundation) to Core Formation, in life or in death. **The heaven path makes no king**,
however high: a Four Axis cultivator with no ghost path dies one of the common dead (the user's rule, 2026-10-19; until
then dying at Core Formation on the heaven path crowned one too, and a world from before has those reigns undone as it
loads, unless the ghost path reached Core Formation as well). Never a mortal's ghost either, whose ghost path lies dormant
(below); a Ghost Devil Body is one from birth (Physiques). The dead are always drawn as the dead: a king crowned, the rest as
common ghosts. It is told so (the Journal keeps a note), and:

- **its hands are its own again.** It breaks and places, uses items and blocks, picks things up and drops them, and strikes
  the living world as the living do (its blows are ordinary ones, no longer ghostly).
- **its way is its own.** It takes rifts and portals: down the Soul River from the Netherworld's way down (or by falling
  into the abyss) to the Nether, and through a Nether portal to the Overworld.
- **it is still one of the dead** in what the living world can't do to it. Arrows, blasts, falls, lava, water and
  ordinary mobs pass through it, and only what reaches the dead strikes it. It still doesn't break through, Realm Suppress,
  fly on qi or turn inward, and its method is still its only cultivation.
- **out of the Netherworld it is seen only by those who perceive souls**: a Heavenly Being or above, a Nascent Soul with
  Qi Sense open, anyone with the Ghost Eye open, and the dead (`SoulProjection#seenOnlyBySeers`). Below that it isn't
  sent to their game at all.
- **it is crowned**: a crown of bone with ten points tipped with soul fire, cold flames rising off them, its cyan
  deeper, and its edges and halo violet. A player king keeps a man's size so it still fits through doors; its name has the
  title "[Ghost King]" above it. (A living cultivator whose ghost path has reached Core Formation can take this form
  too: see **The two paths**.)

Brought below Core Formation (the Chief Judge's gaze), it is one of the common dead again and told so. Born again at the
Wheel, it is alive, its cultivation kept, and the King's form stays its own: Form Shift takes it, ghost method or none (see
**The two paths**; `NetherworldState#reignedKing`).

Code: `GhostSystem` (`isKing`, `KING_RANK`, `watchKing`, `attack`), `Incorporeal` (`is` leaves kings out, `isGhost` and
`untouchable` keep them in), `SoulProjection#broadcastsTo`, `ModPackets#sendGhost` (the king flag); client `ClientGhosts`,
`SoulRenderer` (`drawCrown`, the shader's blue switch), `GhostKingCrown` (model layer
`defying-the-heavens:ghost_king_crown`, texture `textures/entity/ghost/king_crown.png`), `shaders/core/soul.fsh`.

### The two paths

Ordinary cultivation is the **heaven path**; the ghost methods' is the **ghost path**. Neither builds on the other, but a
cultivator who walks both is stronger than one who walks either (`TwoPaths`):

- **The body follows the mightier path, by its share** (the user's rule, 2026-10-19; `TwoPaths#body`, `#pathShare`).
  Health, attack damage, speed, armour, toughness and knockback resistance come from one path's realm and stage (the same
  table either way), and **the living have the heaven path's whole and the ghost path's half; the dead, the ghost path's
  whole and the heaven path's half**: half of every bonus, and half the **whole** of the health (the ten hearts a body
  starts with too). The body takes whichever is the mightier so. A living cultivator on the ghost path alone is the weaker
  for living: a ghost path of Nascent Soul Early gives 32.5 health alive (a heaven path's Nascent Soul Early, 65), and the
  whole 65 once dead. **Walk both and you lose nothing**, alive or dead: the path that is yours whole there carries the body
  as soon as it is the mightier for it (a heaven path of Core Formation Grand Perfection already outweighs half a Nascent
  Soul's ghost path), and harmony comes on top. The Stats tab shows the share (a red "bonus" where half the health is less
  than a body starts with), and the effective cultivation line names what it comes to. Stat points count by the higher
  path's rank, alive or dead. Realm Suppression and Realm Suppress hold the ghost path down as they do the heaven path.
  Qi and its pool are still the heaven path's.
- **Harmony.** The two paths together add to that body, the more the closer they stand: **+30%** with both at the same
  stage, **+20%** a stage apart, **+10%** two stages apart, nothing further (`TwoPaths#HARMONY`, `#stageGap`; the stages are
  counted across realms, so Four Axis Grand Perfection and Dao Integration Early are one apart), on top of Heaven's Favour.
  (By realm, within three realms, before the user's call of 2026-10-24: too generous.) Since 2026-10-24 (the user's ask: with
  every path at True Immortal Grand Perfection the health all but doubled and the qi didn't) the harmony raises the qi pool and the
  ghostly qi pool by the same share as the body. The Stats tab names the path the body follows and the harmony; on the Cultivation tab the two paths
  stand **side by side, alike** (neither a side path): each its name (a short rule under the one whose qi is drawn in), realm
  and stage, its bar (each its own cultivation, the stage's written on it; amber at a bottleneck, gold at the last), and what
  meditating here adds a second (the ghost path's by the method practised); the path whose qi isn't drawn in reads
  "Resting (not drawn in)". The **Path** button between Meditate and Breakthrough (the three then share the row) switches
  the qi drawn in (see Ghost methods), and a bottleneck on the resting path says to switch first. Words too long for a
  column are written short. Under the two, the details (pills, path, harmony, favour, the Upper Realm's qi, ghostly qi, yin)
  share rows as they fit, then across the whole width what stands next on each path (the heaven path's breakthrough, pill
  or ritual; then the ghost path's tribulation, or the foundation its way waits on), or whatever holds you (pressure, Realm
  Suppress); the lines draw closer when there is much to say, so everything fits.
- **The realm's abilities come from either path** (`TwoPaths#awakens`): Qi Sustenance at Foundation Building, Qi Sense and
  Golden Core Detonation at Core Formation, Soul Projection at Nascent Soul, the Spatial Tear at Heavenly Being. The heaven
  path awakens one if it stands at its realm; otherwise the ghost path does, and then it is the ghost path's: Soul
  Projection's upkeep, the cost of taking hold of a body and the tear's cost come out of the **ghost qi** (a ghost path
  soul's upkeep is reckoned from what the ghostly pool gathers in the Netherworld, `SoulProjection#GHOST_SOUL_BASE`: half of
  that a second at the body, twice it at the tether's end, the same again while possessing; outside the Netherworld and the
  Nether the pool doesn't refill), the soul's hearts and tether are the ghost path's, losing that soul drops the ghost path to
  Core Formation Grand Perfection (its methods held there, `GhostMethods#fallTo`), and a detonated ghost core drops it to
  Foundation Building Grand Perfection. Who perceives a projected soul, how hard one may be struck, and how strong a player is
  to be possessed go by the higher path. **Qi Flight and Sword Flight stay the heaven path's**; the ghost path's flight is
  its form's (below).
- **Others weigh you by your body**, whichever path gives it (`TwoPaths#weighedRank`, the 2026-10-20 sweep: only the heaven
  path was weighed before): Realm Suppress, yours on others and theirs on you; how cultivators size you up (who is weaker in a
  fight, whom they dare turn on, who begs, a spar's holding back, your title in a sect, "too strong to join"); a formation's
  barrier and the strength of one you raise; the realm your Consciousness Domain reaches by and the realm others sense of you;
  your standing in a talk; breaking a sect treasury's seal; striking a soul's tether. A ghost path of Heavenly Being with a heaven
  path of Qi Refining is a Heavenly Being to them all.
- **Ghostly creatures fly freely.** The dead, and the living in a Ghost King's form, fly at every realm, as fast as Qi
  Flight (and +10% a layer from Wandering Soul Steps' fourth, +60% at its ninth), spending nothing (`TwoPaths#fliesFreely`):
  double-tap jump (the Spatial Gap too). The Soul River still carries
  the living, and a Ghost-Quelling Talisman grounds whoever it binds.
- **Effective cultivation.** When the harmony (or Heaven's Favour) carries the body past its own rank, the Cultivation and
  Stats tabs say what it comes to on a single path, in gold (`TwoPaths#effective`): the rank a one-path cultivator with no
  Favour would need for a body as mighty. A body that equals a stage is named as it ("Foundation Building - Late"); one past a
  stage and short of the next is **Quasi-** the next ("Foundation Building - Quasi-Late"); one past a realm's Grand Perfection
  is Quasi- the next realm ("Quasi-Core Formation"); past Four Axis Grand Perfection, beyond it. A Quasi- name carries how far
  toward it the body has come ("Quasi-Core Formation (11%)"), since past Grand Perfection the next realm is a long way off
  (`TwoPaths#effectiveLabel`). Bodies are weighed by their
  **might** (`TwoPaths#might`, the geometric mean of the health and harm bonuses). Within a realm every bonus grows alike, x1.0
  / 1.1 / 1.2 / 1.3 from Early to Grand Perfection, so the harmony is worth whole stages there; a realm's Early is 2 to 4 times
  the realm before's, which no harmony reaches:

  | Paths | Harmony | Early body | Mid | Late | Grand Perfection |
  |---|---|---|---|---|---|
  | at the same stage | x1.3 | Grand Perfection | Quasi- next realm | Quasi- next realm | Quasi- next realm |
  | a stage apart | x1.2 | Late | Quasi- next realm | Quasi- next realm | Quasi- next realm |
  | two stages apart | x1.1 | Mid | Quasi-Grand Perfection | Quasi- next realm | Quasi- next realm |

  (The body is the higher path's, so "Mid" means the higher path at Mid.) Mid on both paths comes 5% (Qi Refining)
  to 18% (Heavenly Being) of the way to the next realm. Even Grand Perfection on both paths with full Favour (x1.3 x1.15) stops
  short of the next realm's Early: Foundation Building's comes about half way, Heavenly Being's most of it.
- **Spells of both paths**, one for each realm from Foundation Building, are the **heaven path's and the Demon Path's**
  (the user's ask, 2026-10-24: "the dual path spells are now from demon and heaven path instead of heaven and ghost"): they need
  **both of those at that realm**, are cast by the living alone, and cost **qi alone** (the Demon Path shares the qi pool; below).
  The heaven path and the ghost path have none together now: the five they had were built on the ghost path's half, so they were
  made anew. When both paths reach a realm you're told, and its spell goes on the spell wheel.
- **Two forms, while you live.** Once your ghost path reaches Core Formation (a Ghost King's might), or once you have been a
  Ghost King among the dead (kept when you are born again, even should your ghost path fall after), you have a **Ghost King form** beside your
  human one: crowned, in the dead's deeper light, as the Ghost Kings are drawn. Your **true form** is the
  form of your higher path: Four Axis on the heaven path and Nascent Soul on the ghost path, you look human; the ghost path
  higher, you look a Ghost King; level, human. The **Form Shift** ability (Abilities tab, or the ability wheel) takes the
  other form while it's on. In the Ghost King's form you are **seen as the dead are**: outside the Netherworld only by those
  who perceive souls (a Heavenly Being or above, a Nascent Soul with Qi Sense open, anyone with the Ghost Eye open, and the
  dead; `SoulProjection#seenOnlyBySeers`), so to anyone else's game you aren't there at all; in the Netherworld, by everyone.
  In all else you are still alive: you eat, mobs hunt you, arrows strike you. Without that form the living look human.
  You're told when your true form changes, and when a Ghost King born again keeps its form.
- **The dead are the dead.** Whatever the realms of their two paths, the dead are drawn as the dead: a Ghost King crowned
  (its ghost path at Core Formation; the heaven path's realm crowns no one), the rest as common ghosts. A **Ghost King has two forms**: its true
  form is the King's, and Form Shift takes its **human form**, in which it is drawn as a man and seen by everyone, as the
  living are (`TwoPaths#inHumanForm`), the living's cultivators too, who talk and trade with it as with anyone (since
  2026-10-19, `CultivatorNpc#senses`); in all else it keeps the rules of the dead. Common ghosts have no forms. Dying, or
  born again, you start in your true form (Form Shift switched off).
- **A mortal has no ghost path.** Its meridians are closed, for the ghost path as for the heaven path, until a **Marrow
  Cleansing Elixir** opens them: alive or dead, it can't take up a ghost method (steles, manuals and teachers say so) or
  cultivate one, and any it knows lie dormant (no ghost path, spells, abilities or harmony). Only the living can drink the
  elixir, so a mortal's ghost must be born again at the Wheel first.

| Spell of both paths | Heaven and Demon Paths at | Qi | Cooldown | What it does |
|---|---|---|---|---|
| **Heaven-Demon Palm** | Foundation Building | 35 | 6 s | a palm of gold light, a demon's crimson claw within it, strikes the first being within 16 blocks: 5 hearts of harm, raked and thrown back; a quarter of the harm mends you |
| **Heaven-Demon Mantle** | Core Formation | 85 | 30 s | gold light and crimson demon scales wrap you for 10 s: arrows, fireballs and anything else shot at you from within 3.5 blocks are turned back, the shooter's no longer; Resistance I |
| **Devouring Seal** | Nascent Soul | 190 | 20 s | the being you look at (32 blocks) is sealed under heaven's gold seal for 8 s while a demon's maw devours it: it loses 2 hearts a second and half of it mends you; slowed while sealed. Looking at nothing, it isn't cast (nothing paid) |
| **Heaven-Demon Claw** | Heavenly Being | 410 | 25 s | a great claw of gold light and crimson qi rakes down where you look (32 blocks): everything within 5 blocks takes 15 hearts of harm, is thrown up and weakened for 5 s |
| **Heaven and Demon as One** | Four Axis | 920 | 2 min | heaven and demon made one: everything within 16 blocks is dragged in and takes 25 hearts of harm; a tenth of all of it mends you, and Strength II for 10 s |
| **Heaven-Demon Avatar** | Dao Integration | 3,200 | 100 s | a colossal avatar of gold light and crimson demon qi, 41 blocks tall, rises behind you for 8 s (a living shape: below), turning to where you look; twice its hands come down out of the sky where you look (82 blocks), heaven's palm then the demon's claw: each strikes everything within 14 blocks for 140 harm, throws it down and slows it; a fifth of all the harm mends you. The palm crushes a crater 18 blocks round and 8 deep into the land with cracks running out 40 blocks; the claw rakes four gouges 28 blocks long and 8 deep through it, and a lesser crater where it struck |
| **Heaven-Demon Void Shatter** | Void Shattering | 11,000 | 100 s | a colossal fist forms over your shoulder, heaven's gauntlet of gold plates closed round a demon's crimson claws (a living shape), and punches out to where you look (118 blocks): where it lands space shatters like glass (Heaven methods: Tears in space): everything within 18 blocks takes 520 harm and is thrown out, and the shattered space, 37 blocks across, hangs there for 5 s, cutting whoever stays in it for 60 a second. The land under it shatters too (landing within 18 blocks of it): a crater 28 blocks round and 15 deep, twelve cracks running out of it 55 blocks like a pane's |
| **Heaven-Demon Bell** | Sacred Vessel | 24,000 | 100 s | a colossal bell, heaven's gold on one side and the demon's crimson bronze on the other, falls over where you look (136 blocks), its rim pressing a crater 19 blocks round into the land, and tolls three times a second apart: each strikes everything under it, within 19 blocks, for 500 harm through armour, and its wave runs out to 38 blocks, 200 more and thrown back, the land cracking out to 40; a fifth of all the harm mends you |
| **Heaven-Demon Eclipse** | Entering Nirvana | 52,000 | 100 s | heaven's sun and the demon's moon come together 58 blocks over where you look (154 blocks), the moon before the sun; a beam of darkness pours down and pulses three times, three quarters of a second apart: 1,200, then 600, then 600 harm through armour to everything under it within 22 blocks, held where it stands, the first burning a crater of black glass 19 blocks round and 7 deep; a fifth of all the harm mends you |
| **Primordial Chaos** | True Immortal | 450,000 | 100 s | a sphere of the chaos before heaven and earth were parted, heaven's gold and the demon's crimson swirled together, swells 24 blocks over where you look (218 blocks) and churns for 5 s: everything within 54 blocks is drawn in toward it, and every half second everything within 27 of its heart takes 1,000 harm through armour; then it bursts, 15,000 harm through armour within 34 blocks, thrown out, a crater of glass 24 blocks round and 10 deep; a fifth of all the harm mends you |
They took the places of the heaven and ghost paths' five (Yin-Yang Palm, Taiji Shield, Life and Death Seal, Heaven and Hell
Pillar, Primordial Chaos), keeping their reach and strength, their costs the two pools' added into qi. Their harm is heaven's and
a demon's qi as one (`ModDamageTypes#HEAVEN_DEMON`): through armour, as the elements' qi, no element's ward reading it; it reaches
the dead as a living blow does. Cultivators don't cast them. Icons: the Palm an open gold hand with three crimson claw-marks;
the Mantle a round mantle, gold light above and crimson scales below, an arrow turned back off it; the Seal a crimson maw in a
ring of gold; the Claw four crimson rakes edged with gold; As One two arms, gold and crimson, wound into a heart of white light;
the Avatar its split head, haloed and horned; the Void Shatter a fist, gold and crimson, struck into space, cracks running out from
where it struck; Form Shift a face half a man's and half a crowned ghost's.

Op commands for every path (the user's ask, 2026-10-24: before, only the heaven path's could be set). Without a path named they
are the heaven path's, as they always were:

```
/cultivation set [heaven|ghost|demon] <realm 1-11> <stage 1-4>   that path there, its stage's cultivation none
/cultivation addcultivation [heaven|ghost|demon] <amount>       that much on its bar (the ghost path's in seconds of meditation)
```

The ghost path's set opens a mortal's meridians (a mortal's ghost path lies dormant) and leaves its methods understood exactly as
far as it (as `/method path`; `/method learn <id>` gives one). The Demon Path is a demon race's alone: a human's refuses.

Code: `TwoPaths` (the paths, `body`, `harmony`, `bothReach`, `walksHeavenAndDemon`, the forms and `look`, and the once-a-second
watch that tells of new forms and spells), `CultivationStats#apply`, `Spell` (`isDual`, `dualRealm`, `qiCost`, `realm`),
`HeavenDemonSpells` (`palm`, `Mantle`, `Seal`, `claw`, `asOne`, `Avatar`, `Shatter`; `PALM_*`, `MANTLE_*`, `SEAL_*`, `CLAW_*`, `ONE_*`,
`AVATAR_*`, `SHATTER_*`), `Ability#FORM_SHIFT`, `ModPackets#sendGhost` (the look); client `ClientGhosts#drawnAsLight`/`crowned`,
`SoulRenderer`, `mixin/SoulRenderDispatcherMixin`, `mixin/PlayerRendererMixin`, `CultivationScreen` (Stats, Spells).

### Ghost abilities and spells

**Abilities** are switched on and left on, from the Abilities tab or the ability wheel (hold Z), like any other; these
four are paid from the ghostly qi pool, a little each second.

| Ability | From | What it does | Ghostly qi a second |
|---|---|---|---|
| **Ghost Eye** | Breathing Art 3 | ghosts, ghost cultivators, Hungry Ghosts and Method Steles glow through walls within 32 blocks; outside the Netherworld, projected souls are seen as a Nascent Soul with Qi Sense open sees them | 0.5 (`GHOST_EYE_COST`) |
| **Netherworld Veil** | Breathing Art 6 | the living take the Netherworld's yin at half the rate | 1 (`VEIL_COST`) |
| **Yin Wind Steps** | Soul Steps 1 | 20% swifter, and falls do no harm | 1 (`YIN_WIND_COST`, `YIN_WIND_SPEED`) |

(**Ghost Flight**, which once let the dead fly as fast as on qi for ghostly qi, is retired: every ghost flies so now, for
nothing, and Wandering Soul Steps' fourth layer on speeds that flight instead. The ability stays in the list, never awakened,
so the saved switches after it keep their places.)

**Spells** are cast at will, and live on a **spell wheel** of their own, never the ability wheel. **Hold V** (rebindable:
"Spell Wheel (hold)") and an eight-slot wheel opens: **click** a slot to ready its spell, **right-click** to cast it at
once. **C** ("Cast Readied Spell") casts the readied one; its icon, and the seconds left while it cools, sit in a slot right
of the hotbar, C in its corner. Each costs ghostly qi (the spells of both paths, above, cost qi instead) and has a cooldown; none can be cast on the
Soul River or while dispersed. A
spell you learn goes into the first empty slot. The cultivation menu's **Spells** tab lists every spell (cost, cooldown,
the stage it opens at, whether it's ready), and its **Arrange Wheel** button lays the wheel out as the ability wheel's
editor does. A mortal, alive or dead, can't shape one: its meridians are closed.

| Spell | From | Ghostly qi | Cooldown | What it does |
|---|---|---|---|---|
| **Ghost Fire** | Fire Scripture 1 | 3, then 3 a burning blow | 2 s | the hands take cold fire: the next 3 blows within 20 s set what they strike burning for 4 s (half a heart a second, three times that on the dead); from layer 7 the fire leaps to a second foe within 4 blocks |
| **Ghost Fire Bolt** | Fire Scripture 4 | 8 | 1.5 s | a bolt of it, thrown up to 24 blocks: 3 hearts of ghostly harm, and it sets the struck burning |
| **Soul Dash** | Soul Steps 2 | 6 | 3 s | a rush forward on the yin wind, about 8 blocks; no fall harm for 2 s after |
| **Ghostly Wail** | Breathing Art 5 | 15 | 12 s | a cry of the dead: everything within 8 blocks is driven back, slowed and weakened for 5 s, and the dead among them (ghosts, ghost cultivators, Hungry Ghosts) take 2 hearts |
| **Yellow Springs Tide** | Marrow Art 12 | 12 | 8 s | a surge of the springs' yellow water 7 blocks ahead: all it reaches is driven back and slowed (Slowness II, 4 s), and the dead take 3 hearts |
| **Marrow Ward** | Marrow Art 16 | 20 | 30 s | your bones hold like iron for 10 s: Resistance II and 4 hearts of absorption |
| **Ghost Core Burst** | Ghost Core Canon 21 | 25 | 10 s | the core flares: everything within 5 blocks takes 4 hearts of ghostly harm, is thrown back and set burning with ghost fire |
| **King's Decree** | Ghost Core Canon 25 | 30 | 40 s | every foe within 16 blocks (monsters, and whatever has you as its target) is weakened, slowed and glowing for 8 s |
| **Soul Rend** | Nine Nether Soul Sutra 30 | 35 | 6 s | a beam 32 blocks long: every being in its line takes 8 hearts of ghostly harm |
| **Nine Nether Step** | Nine Nether Soul Sutra 34 | 30 | 8 s | a step through the dark to where you look, up to 24 blocks, short of any wall; no fall harm for 5 s after |
| **Yama's Verdict** | Yama's Judgement 39 | 50 | 12 s | the being you look at (32 blocks) takes 10 hearts of ghostly harm, 20 if it is below half its health |
| **Chains of Hell** | Yama's Judgement 43 | 60 | 30 s | every foe within 12 blocks is dragged to you and held fast (Slowness VII, Weakness II) for 3 s |
| **Wheel of Samsara** | Six Paths Canon 48 | 80 | 2 min | your health made whole, harmful effects gone, and half your yin corruption with them |
| **Six Paths Annihilation** | Six Paths Canon 52 | 150 | 90 s | six pillars of cold fire rise round you: everything within 12 blocks takes 20 hearts of ghostly harm and is hurled away |
| **Procession of Ten Thousand Ghosts** | Ten Thousand Ghosts Union 57 | 200 | 45 s | a column of the dead, ghost fire and mist, pours out along your look for 61 blocks (short of a wall), 8 wide: every being it passes through takes 90 ghostly harm and is slowed and weakened for 5 s; the dead take half as much again |
| **Gate of Ten Thousand Ghosts** | Ten Thousand Ghosts Union 61 | 300 | 90 s | a gate of the dead, bone-white mist and ghost fire, rises where you look (82 blocks) facing you and opens for 8 s: every foe within 18 blocks is dragged toward its doorway and takes 30 ghostly harm a second; then it slams shut, 120 ghostly harm to everything within 18 blocks; a quarter of all its harm mends you |
| **Rift to the Nine Nethers** | Void-Rending Nether Canon 66 | 280 | 60 s | the ground where you look (118 blocks) tears open onto the Nine Nethers, nine rings of ghost fire turning down into it, each narrower and deeper: for 6 s every foe within 22 blocks is dragged toward it and down and takes 100 ghostly harm a second; then it seals, 300 ghostly harm to everything within 8 blocks of it, weakened for 8 s; the dead take half as much again |
| **Bridge of No Return** | Void-Rending Nether Canon 70 | 400 | 90 s | the Naihe Bridge, that the dead cross over the River of Forgetting, rises out of the mist along your level look, span after span, 118 blocks: every being within 6 blocks of a span as it rises takes 300 ghostly harm and forgets every blessing on it (its good effects gone); then for 5 s whoever stays on or under it is slowed and pays its toll, 50 ghostly harm a second; the dead take half as much again |
| **Mirror of Retribution** | Hell-Forged Vessel Sutra 75 | 320 | 60 s | the karma mirror of Yama's court rises over and behind your head and turns with your look for 3 s: its light pours out along your look, 64 blocks, and every being in it is shown its sins: 140 ghostly harm a second, weakened and slowed, and glowing wherever it hides for 8 s; then the mirror flashes, 500 ghostly harm to everything in its light; the dead take half as much again |
| **Soul-Locking Pagoda** | Hell-Forged Vessel Sutra 79 | 460 | 90 s | a pagoda of seven tiers, black iron and bone forged in the lowest hell, falls onto where you look (136 blocks): 300 ghostly harm to everything under it, and every foe within 15 blocks is locked in it for 6 s (brought back to its walls), 120 ghostly harm a second; then it seals, 500 ghostly harm to all locked in it and Weakness II for 10 s; the dead take half as much again |
| **Black and White Impermanence** | Underworld Nirvana Scripture 84 | 360 | 60 s | the two soul-catchers of the underworld rise out of the mist to either side of the soul you look at (72 blocks) and come for it: the White's banner, 500 ghostly harm, slowing it; the Black's chain, holding it 3 s at 300 a second; then their share of it, a tenth of its whole health (no more than 1,200); the dead take half as much again |
| **Book of Life and Death** | Underworld Nirvana Scripture 88 | 520 | 90 s | the book in which every soul's span is written opens over your head and finds the names of the foes round you, eight at most within 72 blocks: each marked, glowing, 250 ghostly harm a second for 3 s; then the brush strikes their names out, 900 each, and any below a quarter of its whole health is struck out of life (the Ender Dragon, the Wither, the Warden take 2,000 more instead); the dead take half as much again |
| **Fengdu's Walls Rise** | Netherworld Immortal Sovereign Canon 93 | 400 | 60 s | eight lengths of the walls of Fengdu, the city of the dead, rise in a ring 37 blocks round where you look (136 blocks), facing in: for 5 s no foe within gets out past them, and every half second the city's dead fall on every foe within, 800 ghostly harm, slowing them; then the walls topple in, 4,000 ghostly harm to every foe within; the dead take half as much again |
| **Ten Thousand Souls Ascend** | Netherworld Immortal Sovereign Canon 97 | 600 | 90 s | a helix of ten thousand souls rises out of the dark where you look (136 blocks) and spirals for 5 s: every foe within 34 blocks is drawn in, those within 14 carried up round it as high as 20 (a great beast only drawn), 1,000 ghostly harm every half second; then it goes back down, dragging them with it, 5,000 to each; the dead take half as much again |
None of a caster's spells touch the caster, spectators or the caster's own tamed creatures; harm to another player needs
PvP on. The numbers are the `Spell` enum (layer, cost, cooldown) and `Spells` (`GHOST_FIRE_*`, `BOLT_*`, `DASH_*`, `WAIL_*`,
`TIDE_*`, `WARD_TICKS`, `BURST_*`, `DECREE_*`, `REND_*`, `STEP_*`, `VERDICT_*`, `CHAINS_*`, `ANNIHILATION_*`); Dao Integration's
to True Immortal's, `GhostSpells` (`PROCESSION_*`, `GATE_*`, `NETHERS_*`, `BRIDGE_*`, `MIRROR_*`, `PAGODA_*`, `IMPERMANENCE_*`, `BOOK_*`,
`FENGDU_*`, `SOULS_*`): living shapes of GeckoLib's as the realms'
heaven spells' (the column of the dead, its lantern and soul-banners; the gate of bone under its roof, its doors of black lacquer
swinging in on a whirl of ghost fire, hands of the dead reaching out; the nine rings of ghost fire turning down into the rift, souls
drawn down between them and talismans round its rim; the bridge's spans of bone-white stone, lanterns of ghost fire on them, the
dark river and red lilies under them), the rift onto the Nine Nethers a tear in space as Void Shattering's heaven spells' are (Heaven
methods: Tears in space), their sizes by their realm, their harm on their own scale, below the heaven spells'; they leave the land
as it was, and ghost cultivators cast them too.

**Icons** (32x32, `textures/gui/ability/<id>.png` and `textures/gui/spell/<id>.png`): Ghost Eye a slit-pupilled cyan
eye, Netherworld Veil a dark hood with two cold eyes, Yin Wind Steps a pale footprint on curling wind, Ghost Flight (retired) a
ghost rising on trails of light; Ghost Fire a cold flame, Ghost Fire Bolt a ball of it streaking up and right, Soul Dash
a ghost darting with speed lines behind, Ghostly Wail a ghost's open-mouthed cry ringing out both sides.

Code: `Ability` (the four, appended), `Spell`, `Spells` (casting, the effects, packets), `GhostFireEffect`,
`NetherworldState` (`setSpellSlot`, `addToWheel`; NBT "Netherworld"); client `SpellWheelScreen`, `GhostEye`,
`CultivationScreen` (the Spells tab and its editor), `ModKeybinds` (`SPELL_WHEEL`, `CAST_SPELL`), `NetherworldHud`.

### Who lives there

**Ghost cultivators** are the Netherworld's rogues: cultivators in every way that matters (rank, path, regard, talk,
spars, daily life) but dead, drawn as cyan light in their cultivator skins. They turn up there instead of living rogues,
Qi Refining Early to Foundation Building Grand Perfection (`WANDERER_CAP`; the stronger dead keep palaces, below), never
mortals; they join no sect and make no journeys. They speak as the
dead do, tell you how they died if you ask about them, and from Foundation Building on know a ghost method they can teach
(their realm's foundation four times in ten, else one of the first three methods); **Ghost Elders** (Foundation Building
and up) sell its Art Manual (60 low-grade stones, 180 for the Yellow Springs Marrow Art) with Netherworld Breathing's manual
written to its realm, and one struck down leaves its foundation's Art Manual 15% of the time. The dead fight back against
whatever strikes them, Hungry Ghosts included (a king's court as one). A ghost talks with cultivators living and dead (in the
Netherworld everyone sees the dead, living NPCs too: `CultivatorNpc#senses`) and, with the spirit stones and manuals it
carries, **trades and gives gifts** as the living do, by the
same standing (one far above it greets, hears, takes a gift and trades, Ghost Kings too); it makes no demands. The dead sell Yin
Jade, Other-Shore Flowers and Yang Fire Talismans, to the living and the dead alike. Blows reach
them as they reach any of the dead. Struck down they scatter in sparks, now and then leaving an Art Manual (8%), Yin Jade
(40%) or an Other-Shore Flower (15%). An NPC cultivator who ascends from the Nether goes to its rift and comes out at
the Ghost Gate as one of them (a Ghost King, if it was Core Formation or above).

**Ghost Kings and their palaces.** The Netherworld's kings (Core Formation, Nascent Soul, Heavenly Being, now and then Four
Axis) rule from **ghost
palaces** in the Fields of the Other Shore and the Bone Wastes: one try in every 24 x 24 chunks, about one in five of which
finds land level enough, over no chasm and at least 256 blocks from the Gate. No lake, spring, pool, dead tree, bone pile,
soul fire or stele is placed on or beside one (`NoGhostPalaceFilter`). A palace is a platform of black stone 41 blocks square,
levelled into the ground (cut away above, filled below, on pillars of basalt and bone over a deep drop), walled round, with
bone towers at its corners and a gate of bone pillars hung with soul lanterns. Inside: braziers of soul fire and beds of red
spider lilies either side of the way in, and at the back the hall, on a raised floor, red columns under gold capitals,
black walls barred with iron and a double roof of deepslate tiles with upturned eaves. A red carpet runs up the middle to a
dais and the throne set in the back wall. The king stands before its throne, half again a man's height and crowned, and
keeps its realm's foundation: a Core Formation king (most palaces) the Ghost Core Canon, a Nascent Soul king (27%) the Nine
Nether Soul Sutra, a Heavenly Being king (13%) Yama's Judgement Scripture, a Four Axis king (5%: `GhostPalacePiece`
`FOUR_AXIS_KING` and the rest, decided by where the palace stands) the Six Paths Reincarnation Canon. It teaches it and
sells its Art Manual to one it is Warm to, and leaves the Art Manual when it falls. Six
**Ghost Retainers** (Foundation Building) keep the hall and the gate, all of one path with their king, and allies: a court
never turns on itself, and no blow of one of its own lands on it. The king greets the dead and warns the living out of its
palace. A court leaves passers-by alone, but strike the king or any retainer and **the whole court** (everyone within 40
blocks) turns on you. Slay the king and its throne stands empty, until a ghost cultivator who rises to Core
Formation (`GhostCultivatorNpc#rise`) goes to claim the nearest empty one within 768 blocks (`GhostPalaces`). With none in
reach, it roams, a king without a court.

**A palace's treasury** (`PalaceTreasury`, `GhostPalacePiece#treasury`) stands in the courtyard's back corner beside the hall:
a vault of black stone with red columns at its corners, iron-barred windows, a carved lintel over its door and a low tiled
roof, four chests inside of the dead's wealth (`chests/ghost_palace_treasury`: middling and high spirit stones, Yin Jade,
old Other-Shore Flowers and Netherworld Lotus, Yin Gathering Pills, gold, and Art Manuals, the first three methods'
most, now and then the Yellow Springs Marrow Art's or the Ghost Core Canon's). **The king's seal** holds the chests shut and
unbreakable while the king lives and stands in its palace, as a sect's elders keep theirs: one a full realm above the king
(by the stronger of their two paths) breaks it with a touch and opens it with the next, and it stays broken five minutes
(`SEAL_RECAST`; a Four Axis king's can't be broken); a king slain, or its throne empty, leaves it open. The dead may open it
too. Laying hands on it is **theft**, open or not: the king and its retainers turn on you, and think 60 worse of you once a
day.

**The Gate's keepers**, three ghost cultivators who never leave their posts, each **three times a man's height** (5.4
blocks tall and 1.8 across, their eyes, reach and stride to match: `GhostCultivatorNpc.KEEPER_SCALE`):

- **Ox-Head** and **Horse-Face**, Four Axis Grand Perfection, guard the Gate: they greet the dead, warn the living about
  the yin, and fight whoever attacks them. One slain comes back to its post three days later
  (`GhostGate.OFFICIAL_RETURNS_AFTER`). They wear their beasts' heads in place of a man's (below): Ox-Head a bull's,
  broad and dark, glaring under a heavy brow, a gold ring through the muzzle and great horns sweeping out, up and
  forward; Horse-Face a horse's, its long face sloping to a broad nose, a white blaze down it, ears pricked and a black
  mane down the neck. Besides the Yin Jade and herbs every ghost sells, they sell the living Yang Preservation Pills, a
  Peach Wood Sword and Ghost-Quelling Talismans (two for 12), the means to keep the restless dead in order.
- **Meng Po**, Keeper of the Naihe Bridge, stands in her hall with her pot at her side and never fights; ask her about
  the soup. Her hall, built to her height on the bank west of the Gate, is raised a step off the ground (stairs up along
  its east side from the plaza and the Gate's way, and from the north), railed over the water, with six red columns
  under gold capitals and red beams, a screen at its back, and a double roof of deepslate tiles 17 blocks high, its
  eaves turned up at the corners and a lantern on the ridge. A Gate built with one of the old pavilions (small, against
  the Gate's west pillar) has it replaced by the hall the next time the server starts: the pavilion taken away, the
  pillar made whole, and Meng Po set down at her new post.

Their plates (name, title, health and path) are 1.7 times the size of a man's, to be read from as far off as they stand,
and float clear over the beasts' horns and ears (`CultivatorNpcRenderer#plateSize`, `GhostlyRenderers#plateHeight`).

**Hungry Ghosts** are the dead who starved in life: gaunt, translucent cyan, about Qi Refining strength (8 hearts),
in packs of two to four, in any light, most of all in the Bone Wastes; never on the Gate's ground, nor on Peaceful. They go for the
living first (half a heart a blow, but each blow drives 5% yin in), then for ghosts (1½ hearts, ghostly), and with no
player about for the Netherworld's cultivators (ghost cultivators, a king's court, a cultivator newly come up the Soul
River; never the Gate's keepers), who fight back. A ghost who
disperses one takes 5 ghostly qi from it. They drop bones, and Yin Jade one time in ten.

| Hungry Ghosts | Value | Constant (`HungryGhost`) |
|---|---|---|
| Health | 16 | `HEALTH` |
| Blows | 1 on the living (+5% yin), 3 on the dead | `ON_THE_LIVING`, `YIN_PER_BLOW`, `ON_THE_DEAD` |
| Against cultivator NPCs | its blows divided by 1 + the cultivator's realm (Qi Refining 0, Foundation Building 1...); theirs on it times 1 + half that, so a Foundation Building ghost fends off a pack of three | `realmOver` |
| A ghost's reward | 5 ghostly qi | `QI_REWARD` |
| Spawning | weight 10 in every Netherworld biome; 30% of tries go ahead in the Bone Wastes, 6% elsewhere; at most 8 within 48 blocks | `ModBiomes#hungryGhosts`, `SPAWN_CHANCE_BONE_WASTES`, `SPAWN_CHANCE`, `CROWD_CAP`, `CROWD` |

Code: `GhostCultivatorNpc` (the dead as NPCs, the keepers' and the courts' roles: `becomeKing`, `becomeCourtier`, `rise`,
`rallyCourt`), `GhostPalaceStructure`, `GhostPalacePiece` (the palace, built in code; data `worldgen/structure/ghost_palace.json`,
`worldgen/structure_set/ghost_palaces.json`, biome tag `has_structure/ghost_palace`), `GhostPalaces` (the thrones, saved
data), `Ghostly` (what the dead's kind share), `HungryGhost`,
`NpcSpawner` (the dead in the Netherworld), `NpcTravel` (ascending from the Nether), `NpcLines` (the ghost voice and how
they died), `TalkSystem` (the soup, teaching), `CultivatorTrades#ghostGoods`, `CultivatorLoot`; client `GhostlyRenderers`,
`SoulRenderer#drawDead`. Loot tables `entities/ghost_cultivator.json`, `entities/hungry_ghost.json`,
`chests/ghost_cultivator.json` are hand-written in `src/main/resources`.

### Beasts' heads

A beast's head worn on a man's body is a GeckoLib model of its own, drawn in place of the human head and its hat layer:
it turns and nods with the head it replaces (its pivot is the neck), so any humanoid body can wear one. Ox-Head and
Horse-Face wear them, and the demon races (Bloodlines, below) wear theirs with a tail. Since 2026-10-23 they are animated
(the user's ask: "actual beast heads instead of the stuck on model"): the ears flick now and then, the eyes blink, a
lizard's tongue flicks, a dragon's whiskers and mane drift, Ox-Head and Horse-Face chew, and the jaw drops as one strikes;
a tail sways standing and swings as its wearer walks, a fox spirit's fanned out one for each tail it has.

- **The list** is `BeastHead` (shared by both sides, so the server can name one and sync it): `OX`, `HORSE`, `TIGER`,
  `LIZARD`, `FOX`, `DRAGON`. Saved and synced by id; add new heads at the end.
- **The models** are GeckoLib models (Blockbench's Bedrock geometry: pixels, y up, the face toward -z, about the neck; a tail
  about the top of the body): `geo/beast/<id>_head.geo.json` and `<id>_tail.geo.json`, animations
  `animations/beast/<id>.animation.json` ("idle", "strike"), textures `textures/entity/beast_head/<id>.png` (Ox-Head's,
  Horse-Face's) or `textures/entity/bloodline/<race>_<colouring>_beast.png` (a race's head and tail on one texture). Client
  `BeastHeadModels` draws them (a tail's sway in code); each head names its **brow**, where a talisman sealed to it hangs.
- **Wearing one**: hide the body model's `head` and `hat`, `on(wearer, look)` (whose animations, which colouring),
  `follow(model)` after the body's `setupAnim`, and draw it with the same transforms as the body, in its `texture()`.
  `SoulRenderer#drawBody` does so for souls and the dead, `BeastLayer` for the living.
- **Making or changing one**: the models, their animations and all the textures (the race skins too) are written by
  `tools/beast-art` (`java BeastArt.java <the mod's assets folder>`; JDK 22 or later), cube by cube with a painter for each
  (fur, stripes, scales, eyes, nose...). The .geo.json files open in Blockbench as GeckoLib models to be tuned by hand there.

### Herbs, Yin Jade and the exorcist's tools

| Thing | Where / how | What for |
|---|---|---|
| **Other-Shore Flower** (bulbs) | an aging herb, like ginseng, glowing faintly; roots in soul soil and soul sand (planted, any soil). A patch in about every 6 chunks of the Fields of the Other Shore, every 40 of the Yellow Springs and Bone Wastes, every 160 of a Soul Sand Valley | the Yin Gathering Pill |
| **Netherworld Lotus** (seeds) | an aging herb on still water, like the Spirit Lotus; a patch in about every 8 chunks of the Yellow Springs | the Yin Gathering Pill |
| **Yin Jade Ore** | veins in the Netherworld's stone, 16 a chunk on the Nine Nether Peaks and 4 in its other biomes, and one vein in about every 4 chunks of a Soul Sand Valley; an iron pickaxe, more with Fortune, the ore with Silk Touch | **Yin Jade**: the Ghost-Quelling Talisman; a trade good the dead value; 9 make a Block of Yin Jade |
| **Red Spider Lily** | an ordinary flower carpeting the Fields of the Other Shore | decoration |
| **Peach Wood Sword** | 2 cherry planks, a stick and a Peach Pit (shapeless) | a stone sword to the living; on the dead every blow lands in full, whoever swings it, and twice as hard (`PeachWoodSwordItem.ON_THE_DEAD`) |
| **Ghost-Quelling Talisman** | 2 paper, redstone (the cinnabar) and Yin Jade with the Inscription Brush (shapeless; makes 2, the brush comes back a use more worn); the Gate's wardens sell them | thrown (right-click, like a snowball): see below |
| **Yang Preservation Pill** | Alchemy Cauldron, 30 s: Ginseng, blaze powder, glowstone dust, a honey bottle | holds yin corruption still (above) |
| **Yin Gathering Pill** | Alchemy Cauldron, 30 s: an Other-Shore Flower, a Netherworld Lotus, a ghast tear | the ghost path's bar fills +25% faster per point of potency for 5 minutes (`PillItem.YIN_BOOST_PER_POTENCY`); only for one whose ghost path has begun |

**The Ghost-Quelling Talisman.** Thrown, it flies past the living (and through a projected soul) and strikes only the
dead: a player's ghost, a ghost cultivator, a Hungry Ghost. It deals **6** of the dead's own harm, which lands in full, and
binds the one it strikes where it stands for **5 seconds** (the Quelled effect): no walking, jumping, flying or Soul
Dash, and a bound creature is held still, only falling; it can still strike what is in reach. The talisman shows sealed
to its brow, yellow paper in its own colours over the dead's cyan light (on a beast's head too), and gold sparks circle
it. A ghost can't throw one (the dead use no items), and it hurts another player's ghost only where PvP is on. Its
numbers are `GhostQuellingTalismanItem.DAMAGE` and `BIND_TICKS`.

Code: `GhostQuellingTalismanItem` (the throw, the strike, `quell`), `GhostQuellingTalismanEntity` (only the dead stop it),
`QuelledEffect` / `ModEffects.QUELLED`, `SoulProjectileMixin` (lets it reach a ghost, as no other projectile does),
`SoulLivingEntityMixin` (no jumping), `QiFlight` and `Spells` (no flight or dash); packet `quelled`; client `ClientQuelled`,
`SoulRenderer#drawTalisman` (the paper on the brow is the item's own picture); recipe `recipes/ghost_quelling_talisman.json`.

Rates are the `*_CHUNKS_*` and `YIN_JADE_*` constants in `ModPlacedFeatures` (re-run `runDatagen` after changing them).
Code: `OtherShoreFlowerBlock`, `ModBlocks#NETHERWORLD_LOTUS`, `GinsengFeature` (`Ground.SOUL`), `PeachWoodSwordItem`,
`PillItem` (`YANG_PRESERVATION`, `YIN_GATHERING`), `AlchemyRecipes`, `ModEffects` (`YIN_GATHERING`, `YANG_PRESERVATION`);
the herbs' blockstates and models are hand-written in `src/main/resources`.

### Commands (op)

All act on yourself.

```
/netherworld enter          arrive alive at the Ghost Gate (skipping the river)
/netherworld gate           the same, from anywhere
/netherworld leave          down the Soul River to the Nether
/netherworld up             onto the Soul River from its start, going up (clears the rift's cooldown)
/netherworld ghost          become a ghost where you stand
/netherworld revive         return to life, as at the Wheel
/netherworld corruption <percent>   set your yin corruption
/method learn <id>          a ghost art known, whatever stands in the way (understood as far as the ghost path)
/method progress <seconds>  that many seconds of baseline meditation on the ghost path's bar
/method path <realm> <stage>   the ghost path set there (1-11, 1-4), its methods understood as far
/method forget <id>         as if it had never been learned
/cultivation set ghost <realm> <stage>        the same as /method path (a mortal's meridians opened: its ghost path would lie dormant)
/cultivation addcultivation ghost <seconds>   the same as /method progress
/gamerule netherworldAfterDeath false   death as vanilla's, no ghosts
```

Method ids: `netherworld_breathing`, `ghost_fire_scripture`, `wandering_soul_steps`. Code: `NetherworldCommand`.

## More herbs

Four more spirit herbs, for alchemy. The first three age exactly like ginseng (10 years per day up to 10,000, the same age
auras, Golden Core qi feeding, dug up into items that keep their age, seeds from a full-grown plant, can sit on a Spirit
Pedestal). Code: `GinsengBlock` (shared), `SpiritLotusBlock`, `SpiritDewGrassBlock`, `SpiritDewItem`, `GinsengFeature`
(wild placement, on soil or water).

| Herb | Grows | Rare variant | Seeds |
|---|---|---|---|
| **Lingzhi** (lacquered red shelf fungus) | Soil, in dark and old-growth forests | Purple Lingzhi | Lingzhi Spores |
| **Huangjing** (Solomon's seal; the item is its yellow root) | Soil, in forests, taiga and jungle | Ochre Huangjing | Huangjing Seeds |
| **Spirit Lotus** (golden, five-coloured petal tips) | Still water, in swamps and rivers | none | Spirit Lotus Seeds (place on water) |
| **Spirit Dew Grass** | Soil, in meadows, flower forests, cherry groves | none | shears take the grass |

- Wild herbs grow in small patches, each plant with its own age: Lingzhi, Huangjing and Spirit Lotus 2-4 plants, their
  rare variants 1-3, Spirit Dew Grass 3-6 (the sizes are in `ModFeatures.java`).
- All of them grow more often everywhere in the Upper Realm. Spawn rates (one patch per this many chunks) are the
  `*_CHUNKS_*` constants in `ModPlacedFeatures.java`: Lingzhi and Huangjing 100 / 40 (Upper Realm), their rare variants
  1000 / 250, Spirit Lotus 160 / 64, Spirit Dew Grass 40 / 16. If you change them, also change the matching
  `placed_feature/*.json` (or re-run `runDatagen`).
- The Spirit Lotus is a lily pad as a seedling, a bud from year 4 and in flower from year 10.
- Spirit Dew Grass gathers a bead of **Spirit Dew** every few minutes (at once in the Upper Realm). Right-click to collect
  it; the grass stays. Drinking Spirit Dew refills a quarter of your qi; it is also an ingredient.

## Jade Ore

Jade Ore and Deepslate Jade Ore drop **Jade** (more with Fortune, the ore itself with Silk Touch) and a little experience,
like emerald ore, and need an iron pickaxe. Jade Ore spawns in Overworld mountain biomes from Y -48 to 160 (deepslate
jade below Y 0) and through all the Upper Realm's islands, including the Dense Qi Peaks' jade stone, at about the same
rarity as diamonds (`JADE_VEINS_*` in `ModPlacedFeatures.java`). Jade goes into the Foundation Pill, the Spirit
Pedestal and the Red Silk Meditation Mat.

The Dense Qi Peaks themselves are mostly plain stone, with broad patches and veins of Jade Stone running through it
(the patches are a surface rule in `ModNoiseSettings.java`, the veins `ORE_JADE_STONE` / `JADE_STONE_BLOBS`).

## Blue Spirit Wood

Spruce-dark logs with blue qi flowing up their veins (an animated texture); the planks show faint blue grain. Log, wood
and planks work like vanilla wood.

It grows wild as the **Blue Spirit Tree**, a spruce (vanilla spruce shape and leaves) with a Blue Spirit Log trunk, in every
kind of taiga (plain, snowy, old-growth) and anywhere in the Upper Realm: one attempt per **2** chunks in each, which in a
generated taiga works out to about one Blue Spirit Tree per 4 forested chunks, or one tree in 16
(`BLUE_SPIRIT_TREE_CHUNKS_*` in `ModPlacedFeatures.java`, `blue_spirit_tree` in `ModConfiguredFeatures.java`). There is
no sapling: its leaves drop ordinary spruce saplings, so every Blue Spirit Log comes from a tree you find. In the
Overworld it takes root on the ground beneath the taiga's canopy and grows up through it.

## Sects and cultivators

### Sect grounds

**Sects** are open villages spread over wide lawns, with no wall: the barrier closes round the buildings and is their
wall, while the grounds, the ways and the gates reach on beyond it. A paifang gate stands across the paved way in, well
outside the barrier, its **gate guards** (the strongest Outer Disciples, "[Gate Guard]" on their nameplates) standing on
the road before it; the way, lined with stone lanterns, runs up the middle to the round **Formation plaza** with the
Formation Core at its centre, and on to the steps of the **main hall**; a second way crosses the plaza and leaves on
either side through a torii, guarded too. The **main hall** stands on a terrace with flag poles at its corners, stone
guardians at the foot of its steps and two great braziers sending up smoke; inside, banners hang on the pillars over a
bordered carpet to the Sect Master's mat on its dais, between lanterns. The **Meditation Hall** of mats,
where the disciples live and meditate, and the **Treasury** face the way in across lawns from either side, a **pagoda**
stands beside the main hall (every storey but the top is the sect's library, shelves and candles and lecterns, with the
library chest on the ground floor, which keeps **one or two Art Manuals** of heaven scriptures besides its books (jade slips
until 2026-11-16), and a Qi Circulation manual of its world's realms: Qi
Refining's most often, Foundation Building's now and then, Core Formation's rarely, `chests/sect_library`; in the Upper Realm, Core
Formation's to Entering Nirvana's, each realm up rarer (since 2026-10-25, see the user's calls on the third sweep's suggestions); a ladder climbs
to a meditation chamber at the top) with herb gardens (ginseng,
Spirit Ginseng, fruit trees) by it, and the **elders' houses** (pavilions with two eaves, one per elder) stand apart
round the grounds, each with an earthen footpath to its door. Out on the lawns rises the **Altar of Heaven**, round
terraces of worked stone after Beijing's Circular Mound (one, two or three by the sect's size, built Modest, Grand and
Magnificent), with a Heaven Altar on top where the members perform the Ritual to the Heavens, and stairs up the front
a step at a time. Not far off lies the **training ground**: a paved yard with a sparring ring set into the floor, straw
training dummies across the back with a drill spot before each, sharpening stones and barrels down the sides, stone
lanterns at the corners and banners at the way in; the disciples spar and practise their sword forms there. Cherry trees and clumps of
bamboo grow on the open grass between. Buildings stand on stone bases, with plain plastered walls between their pillars
(set evenly and mirrored about the door, which always stands in the middle of a bay), under tiled roofs whose
ridges, eaves and upturned corners are picked out in the trim colour; the colours go by the sect's path: grey stone, red
pillars and slate roofs trimmed in bronze for the righteous, Blue Spirit Wood and teal roofs for the neutral, black stone,
crimson pillars and dark nether-brick roofs trimmed in red with soul lanterns for the devilish.

- Three sizes, for 10-12, 13-16 and 17-20 members. They only generate on fairly level, mostly dry land (at most 20
  blocks between the highest and lowest ground under the grounds, 24 in the Upper Realm; the grounds are levelled, a
  pond or a stream filled in), never in the Nether or the End. The levelled ground keeps the land's own floor, column by
  column (podzol and coarse dirt in an old taiga, snow on the snowy slopes, sand, stone, grass on the plains), so a sect
  sits in its land rather than on a lawn; only a filled-in pond is grassed over. (Chunks generated before this keep the
  old grass.)
  - **Overworld** (`defying-the-heavens:sect`): plains, meadows, forests, taiga, snowy plains, savanna, cherry groves,
    bamboo and sparse jungle. One attempt per 32x32 chunks, at least 16 chunks apart, never within 10 chunks of a village
    (`worldgen/structure_set/sects.json`).
  - **Upper Realm** (`defying-the-heavens:sect_upper_realm`): islands of Spirit Forest, Peach Blossom Sanctuary, Dense Qi
    Peaks and Thunder Peaks wide enough to hold one. The realm is mostly open sky, so a sect doesn't need its island right
    at its site: there is one site in every 256 x 256-block cell (`worldgen/structure_set/sects_upper_realm.json`: spacing
    16, separation 15, a start chunk every 16 chunks exactly), and the sect stands wherever within 48 blocks of the
    cell's middle an island will hold it, taking a smaller size if the island is too small for the one rolled. Its
    grounds never leave its cell, so two never overlap. To keep that cheap, the island masks of the terrain
    (`ModNoiseSettings.islandMask`, four 2D noise samples) pick the two most promising spots per size before the
    generator is asked the heights (~10 ms a column, most of it empty sky): about 85 ms a site on the worldgen threads.
    Surveyed on two seeds, within 2,048 blocks of the rift: 21 and 15 sects, against 1 and 6 when a sect could only
    stand at its site. Their masters are Heavenly Beings or Four Axis cultivators.
  - The grounds are 133, 145 and 153 blocks across; the buildings stand within 52, 58 and 62 blocks of the plaza (the
    barrier reaches 2 past them, never more than 64), the gates 8 further out (`Size` in `SectStructure.java`). Halls
    stand 8 blocks back from the ways, and the elders' houses have 7-9 blocks of lawn between them.
  - The land just beyond the gates and at the far corners of the grounds may rise at most 8 blocks above them
    (`MAX_EDGE_RISE`): the grounds are levelled out to there, so higher land would stand as a cliff across the way out.
  - Tuning: `MAX_RELIEF`, `MAX_RELIEF_UPPER`, `MAX_EDGE_RISE`, `MAX_WET`, and for the Upper Realm `ISLAND_SEARCH`,
    `ISLAND_MIN` and `ISLAND_TRIES` in `SectStructure.java`; `spacing` in the structure sets (the Upper Realm's must keep a
    start chunk every 16 chunks exactly, or `ISLAND_SEARCH` could make two sects overlap: a game test checks it).
- Worldgen that runs after structures can't spoil the grounds: no lake (vanilla lava lakes, the Upper Realm's spring
  basins) forms where it would reach into a sect (`mixin/LakeFeatureMixin`), no wild tree, bamboo, huge mushroom, mossy
  boulder or jungle vine grows on the grounds or within 4 blocks of them (`mixin/SectClearingMixin`; saplings planted
  later grow as usual), no ore blob reaches into a sect's buildings or a ghost palace (`mixin/OreFeatureMixin`: with
  Terralith, which counts blackstone as Overworld stone, vanilla's gravel, dirt and ores used to come up through the devilish
  sects' blackstone walls; the open grounds and what lies under them keep their ore), and the sects build with nothing a water
  or lava spring can open in (the plaster is smooth quartz, not calcite; checked by a game test).
- The layout is planned in code (`SectStructure`, `SectLayout`, `SectPiece`), not from jigsaw templates, so it fits its
  population, every door gets a footpath, and each building adapts its height to the ground. A game test lays out
  sects of every size and facing and checks there is a house for every elder, a home (an elder's house or a meditation
  mat) for every member but the master, no two buildings overlap, all of them are inside the barrier, and the gates and
  the six gate-guard posts are outside it.
- **Gate guards** (`Sect#guardPost`): the strongest Outer Disciples, in seniority order, take the posts two at the gate,
  then one at each torii, then a second at each; the rest patrol as before. They stand on the road outside their gate
  watching it, outside the barrier, where visitors meet them (a future pass into the sect would be bought from them). One
  raised above the Outer Disciples (its seniors fallen, say, while it was fighting) is a gate guard no longer: its nameplate
  shows its new title at once, and it leaves the gate for its new station.
- **Finding the way** (`CultivatorNavigation`, `CultivatorGoals#walkToward`): vanilla's path search gives up on any walk
  longer than 32 blocks, and from the back of the meditation hall to a gate behind it, out of the door and round, is longer:
  every path it found ended in the hall's corner nearest the gate, where gate guards stood for good. When the usual search
  falls short, a cultivator searches again for a walk of up to 96 blocks (a spot that search can't reach isn't tried again
  for 10 seconds), then for whichever of the sect's way points it can walk to soonest (out of the door). A path that goes
  the whole way is kept rather than planned afresh every couple of seconds (a guard swung between a way out and a dead end),
  and a walker that gets nowhere for a second beside the next point of its path goes on to the one after, stepping down
  onto it if it hangs on an edge above it (a guard rocked on the corner of the hall's plinth for good, where its path
  stepped down across the corner). A game test walls a walker into the back of a closed hall with its goal just behind the
  back wall and checks the way it finds leads out of the door and round; in game, every gate guard of a sect set on the
  meditation mat nearest its post reached its gate within 23 seconds.
- The earlier layouts are in the git history: the first walled, fully paved compounds (up to 56206f9) and another open
  village design (ab0301b).
- The Treasury holds Spirit Pedestals bearing old Cultivation Fruit and ginseng and Spirit Ginseng, and loot chests;
  elders' houses and the library have their own (`loot_tables/chests/sect_*.json`). Taking from a sect is theft: it
  brings the sect down on you.
- Players can use the mats in the Meditation Hall.

### Protective formations

A **Formation Core** (an altar of ritual bronze, lacquer and jade with an azure crystal hovering over it) raises a
spherical **barrier** around itself. The barrier is invisible like a vanilla barrier, but lets the core's owner (or its
sect) walk through, and can be broken only by a cultivator at least as strong as the formation: at an equal rank a block
takes 5 seconds, half that for every rank stronger (`Formations.breakTicks`). Breaking the core, or the core running out
of qi, takes the whole barrier down at once.

No monster spawns inside a raised barrier, a sect's or a secluded cultivator's Concealment Barrier: zombies, skeletons,
spiders, creepers, pillager patrols and the rest pass over it (`mixin/NaturalSpawnerMixin`, `mixin/PatrolSpawnerMixin`).
Any that get in another way (a phantom, an enderman teleporting, one from a monster spawner) are swept out every half
second: a wild one vanishes in a puff of smoke, and one that has to stay in
the world (carrying something it picked up, say) is set down on the ground just outside. A monster that has been given a
name with a name tag stays where it is, so a zombie villager can be cured inside your own barrier. Bosses are left alone,
and animals and other peaceful mobs are never touched (`Formations.purge`).

The barrier's shell has no openings (`Formations.fillFor`):
- **Water and lava.** Still water or lava on the shell is closed by barrier blocks that hold it: the water still looks and
  flows as before, and comes back when the barrier comes down (`SectBarrierBlock.FLUID`). Flowing water or lava is shut out.
- **Anything that leaves a gap** (torches, fences, walls, panes, doors, trapdoors, carpets, rails, chests, flowers, sugar
  cane, kelp, crops and so on) is replaced by the barrier. Whatever was built or placed drops as an item (whole: a door, a
  bed, a chest with its contents); wild plants and snow simply give way. Solid blocks (stone, logs, leaves, stairs, slabs,
  anything filling its whole footprint at least half a block high) are kept as part of the wall, and weaker cultivators
  can't dig them, as before. A sect's own buildings are never touched where they reach the dome (a tall pagoda's spire).
- **Seals** are kept, so an array line can cross the shell, and a seal on the shell is solid to anyone the barrier keeps out.

Only chorus fruit, a Nether portal that opens inside, or a respawn point inside can still put someone past the shell. A
player too weak to break the barrier who ends up inside that way is set down just outside within half a second
(`Formations.guard`). The owner, the players they trust, anyone strong enough to break it, and players in creative or
spectator stay where they are. Rogue cultivators never spawn inside a barrier either.

**Spells stop at the barrier** (the user's pick, 2026-10-24). Whoever the barrier keeps out (too weak to break it, not let
through, not in creative) reaches nobody on its other side with a spell, just as their blows and projectiles don't. No zone,
quake, sweep, hold, push, rain or roar of theirs crosses the shell either way (`Formations#walls`, `HeavenSpells#walled`).
Anyone strong enough to break it, and those it lets through, cast across it as before. Before, a weak cultivator's area spells
cast beside a sect's barrier reached everyone inside.

**The strong break barriers** (the user's ask, 2026-10-24). The battery's stored qi is the barrier's health:
- Anyone strong enough to break it (its rank or above) wears it down with each blow on the shell, each shot that strikes it
  and each spell cast across it: 40 qi a blow from one just strong enough (a shot half, a spell twice), doubling for every two
  stages above it; once a second at most for each of them. Their spells' wounds also carve the ground it shelters and the
  cells of its shell as any land, each cell taken costing it as one broken by hand.
- One a **whole realm above it** (a True Immortal over all but the strongest barriers) empties it at once, with any blow, shot or
  spell: the whole barrier shatters, and can't rise for 2 minutes. A concealment barrier simply comes down.
- The weaker do nothing to it, as before. A sect is told its barrier was assailed either way.

**A guest pass** (the user's ask, 2026-10-24: there was no peaceful way in for one too strong to be welcomed as a guest). Every
cultivator of a sect (or clan) sells a **Guest Pass of** its sect first on its trade list: 30 Low spirit stones before regard,
one a day, to anyone at all it isn't resentful toward, weak or strong. Carried anywhere about you (the inventory or a hand), the sect's barrier lets
you through as it does its own, for a day (20 minutes) from its sale; the tooltip says how long is left. Raise the sect's
alarm and every pass of it you carry crumbles. Code: `SectPassItem`, `Formation#allows`, `CultivatorTrades#goodsFor`.

A barrier is raised, mended and watched over only while its land ticks (a player near enough, or the land held for a
moment: `NpcLedger`). Land that is merely loaded is left alone, so it can unload: reading its blocks every tick used to
hold it loaded for good, freezing the cultivators in it.

**Gaps nobody broke close for nothing** (the user, 2026-11-22: "why is there no physical barrier when im trying to enter this
sect? it just teleports me out"). A sect founded before anyone came near it (`SectSites` wakes only the land two chunks round
its core) raised its barrier over that land alone, and from its second round on every block the barrier set was billed as a
mending, 5 qi each: the walls of every sect in a new world stood mostly open for many minutes, and the weaker who walked in were
only set out again. Now only a block someone broke (by hand, or taken by a spell's wound) costs the core 5 qi to put back; any
other gap in the shell (land loaded after it rose, leaves rotted away, ground dug out of it) is closed for nothing. And each time
a barrier's land starts ticking again it goes once round its whole shell at its raising pace (about 2 seconds, against the slow
round's 10), so its walls are shut almost as soon as anyone comes near. Code: `Formation#breached`, `Formations#build`,
`#onBroken`, `#yields`, `#tick`; test `BarrierPassGameTests#aBarrierClosesAGapNobodyBrokeForNothing`.

- **Power.** The core holds a battery of 2,000 qi. The barrier costs `0.5 + radius² / 80` qi per second (1.3 at radius 8,
  13 at 32, 52 at 64); each **Qi Vein** joined to the core gathers 8 qi per second. A raised barrier stays up while the
  veins and battery can carry it. Each barrier block broken drains 40 qi and each one mended costs 5, so a sustained
  assault can empty the battery and shatter the barrier, which then can't rise for 2 minutes (blows and spells of the strong
  drain it too: above).
- **Qi Veins** are an ore about as rare as diamond (1-4 to a vein; many more in the Upper Realm), mined with a diamond
  pickaxe. With Qi Sense you can see them breathing qi.
- **Seals.** The **Inscription Brush** paints seals of qi ink on floors and walls (sneak to wipe one away). Seals that
  touch, like redstone dust, form one line; a line from the core to a vein, within 64 blocks of the core, carries its
  qi. The ink is invisible without Qi Sense, which shows it as glowing azure lines.
- **The core's screen** (right-click your own core): switch the barrier on or off and set its radius (4-64), and see the
  battery, upkeep and supply. The core starts as strong as whoever placed it and rises with them by itself, once a second
  while it is loaded, by their own record, online or not (`FormationCoreBlockEntity#followOwner`). It never falls with them
  (the user, 2026-11-06: "its power shouldnt fall with the owners in case of core detonation or something"). Its barrier and
  concealment share that strength. Sect cores answer only to their sect; a sect's barrier is as strong as its master.
- **Trusted cultivators.** The screen's **Trusted...** page lists up to 16 players who pass the barrier as
  its owner does (and may dig the ground it runs through). Type a name and press **Trust** (or Enter) to add one: anyone
  online, or anyone who has played on the server before. Press the cross beside a name to strike them off.
- **A fallen sect's core.** When a sect's last member dies, its core answers to no one: the first player to right-click
  it claims it, as if they had placed it. Its barrier stands until then, as strong as the last Sect Master.
- Recipes: Formation Core (gold ingot, amethyst shard, gold ingot / lapis block, diamond, lapis block / 3 polished
  deepslate); Inscription Brush (string top right, lapis in the middle, bamboo bottom left).
- Code: `Formation`, `Formations`, `FormationData`, `FormationCoreBlock(Entity)`, `SectBarrierBlock`, `SealBlock(Entity)`,
  `InscriptionBrushItem`, `QiVeinBlock`, `QiVeinFeature`; client `FormationCoreScreen`, `FormationCoreRenderer`,
  `SealRenderer`, `ClientFormations` (under Qi Sense a barrier shows as a continuous purple membrane, brighter at its
  edges, with soft light drifting over it, and tints everything strongly purple while you stand inside it; a
  Concealment Barrier looks the same in green).

### Concealment: the core's second function

Since 2026-10-28 (the user's ask: "the formation core now acts as a core for all types of formations except the storage one")
a Formation Core's screen has two tabs, **Barrier** and **Concealment**, each with its own radius (4 to the barrier's
greatest) and switch, both paid from the same veins and battery. A concealment costs three quarters of a barrier's upkeep
(`0.75 × (0.5 + radius² / 80)` qi per second); short of qi, it falls first, and the barrier only if the veins still can't
carry it. Its owner's mastery of formations (CraftMastery) takes 5% off both upkeeps for each rank past Apprentice, and every
ten minutes a function stands, its owner (if about) gains a point of practice for each. Sect cores keep no concealment.

Inside a raised concealment's sphere, anyone who can't see through it is shown **the land as it was before players changed
it**: houses, walls, digging, farms, the core and its seals, the barrier's cells (as the air or water they stand in), and
**the players inside** (with their sounds, particles and the cracks of the blocks they break) are all hidden. Its owner, the
players they trust, an operator in creative or spectator, and **anyone stronger than its owner** (the user's pick) see it as it
is. Walking in reveals nothing. **It hides; it doesn't block** (the user, 2026-10-28: "concealment barriers should no longer
provide an invisible wall that blocks people", it takes both "to be unseen and not able to enter"): the server reckons the
movement of those it hides from by what they are shown (`mixin/BlockStateBaseVeilMixin`, `Concealments#illusoryShape`), so they
walk through hidden work and over the ground they see over a hidden pit, are not smothered inside or at the edge of a hidden wall
(`mixin/EntityVeilMixin`, `Concealments#breathesInHidden`: the same little square at the eyes vanilla looks through, each block as
they are shown it), and feel nothing hidden (fire, thorns, a pressure plate); they can't mine or use the hidden blocks.
Only the barrier, raised as well, keeps them out: its cells keep their own rule though hidden. Both can stand at once if the
veins carry both.

**It keeps the land: a stranger's destruction is for strangers' eyes alone** (the user, 2026-11-06: "the owner shouldnt see the
changed ground, it should look like a spell never happened, and if the concealment falls, the ground should look like it does for
the owner, not destroyed. although area outside the barrier that gets destroyed should still have terrain destruction. it should
look destroyed for the stranger though"). What anyone but its owner and the players they trust does to the land under a raised
concealment, by hand (mined, hoed), by a blast of theirs, or by a spell or Meteor Flight (`HeavenSpells#carvable`,
`Devastation#mayChange`), never reaches it: one who merely sees through it (the stronger, an operator) counts as a stranger here.
The change stops at `LevelChunk#setBlockState` (`LandLedger#setting`, `Concealments#wreck`) and goes into the veil
(`Veil#wrecked`, saved with it, by chunk): everyone but the owner and those they trust is shown it, walks, falls and is smothered
by it, and the owner and those they trust, with the land as it was, have nothing to do but live on it, their machines, chests and
beasts undisturbed. Even a block of the owner's hidden work a stranger's spell cuts through stands, a hole only to strangers' eyes.
When the concealment falls or its core is broken there is nothing to mend: `Veil#wrecked` is forgotten, strangers are shown the land
as it stands, and anyone standing in a hole only it showed them is put back on top (`Concealments#bringUp`). Outside the sphere,
destruction is real, as anywhere.
What a stranger mined still drops what it would, so the veil doesn't give itself away. Water and fire they set go the same way, so
nothing runs or burns on past them; a fire is seen a few seconds and goes out. A stranger goes on digging through and building on
what they made of plain ground (`Concealments#reachesHidden`); they can't set a block into a hole only they see, where the land
truly stands (one spot holds one block). The same block changed, a door swung or a fence joining a block set beside it, is simply
there for everyone, and a block of the owner's hidden work that shifts this way stays hidden. A spell's passing char on the ground
is seen by strangers alone and fades on time (`Concealments#stain`). A spell's own short-lived blocks (an Earth Wall, a tame fire)
stand for everyone until they go by themselves.

**A new block a stranger places is theirs to see, and doesn't exist for the owner** (the user, 2026-11-06: "a block a stranger places
should not be hidden to the stranger, it shouldnt exist for the owner though"). That means a solid block set down into air or something
that gives way to one (grass, water). It is a real block, whole and working for everyone else; the veil keeps what stood there
before (`Veil#strangers`, saved with it), and its owner and the players they trust are shown that instead, walk through it and can't
touch it, by the same rewriting that shows strangers the land as it was (`Concealments#shown`). What a stranger then does to their
own block stays theirs. The owner building on the spot pops it off
(`Concealments#clearFor`) rather than meet something they can't see, and they are then shown what stood there before. A stranger
can't place where a hidden block of the owner's truly stands: one spot holds one block, and theirs is refused, kept in hand. When the
veil comes down or its core is broken, a stranger's blocks are simply there for everyone, for good.

How (`Concealments`): the world keeps a **land ledger** (`LandLedger`): for every block a player's hands (break, place, use an
item on a block or in the air: `mixin/ServerPlayerGameModeLedgerMixin`), a player's blast (`mixin/ExplosionMixin`) or a
player's spell (`HeavenSpells#carvable`) changes, the state that stood there first; a block set back to it is struck off. What the
world itself then changes at or beside such a block is noted too (the user's catch: the grass under a hut's walls died to dirt
and showed its outline): grass dying under a wall, a planted tree growing, poured water running on, fire spreading, a felled
tree's leaves falling. The weather's snow and ice count only lying on players' work (snow on a hidden roof), or a bare strip
round hidden walls would show them. It is written only where players have worked (one counter's and one field's check on every
other block change, `mixin/LevelChunkLedgerMixin`) and kept on each chunk, saved in the chunk's own file entry
(`mixin/ChunkAccessLedgerMixin`, `mixin/ChunkSerializerMixin`), so only loaded chunks hold theirs and a concealment raised long
after a base was built still hides it all. When a chunk goes to a player a
veil hides it from, its changed blocks and barrier cells are put right at once after it (`mixin/ChunkMapMixin`); every block
change, a hidden block's own data (a sign's words) and the light changes of such a chunk are rewritten or kept back as they
go out to each player (`mixin/ServerGamePacketListenerImplMixin`, `Concealments#shownPacket`); sounds and block events
(`mixin/PlayerListVeilMixin`), particles and breaking cracks (`mixin/ServerLevelVeilMixin`) reach only those it doesn't hide
from; the players inside are never tracked for them (`mixin/SoulServerPlayerMixin`). Once a second those near a veil are
weighed again, shown again if their seeing changed, and re-tracked when their standing among the veils changes. Where no
concealment stands, every check stops at an empty array. Veils are kept per world (`Concealments.Data`, as barriers are).
Tests: `ConcealmentGameTests`.

### Sect members

A sect is founded with 10-20 members the first time its core ticks (`SectManager.found`), and it needn't wait for a
player to come by (see **Sects come into being unseen** below). Titles go by strength and are
recalculated whenever someone dies, leaves or breaks through: the strongest is **Sect Master**, then about 10% **Grand
Elders** (from 6 members), 20% **Elders**, 30% **Inner Disciples**, and the rest **Outer Disciples**. In the lower realms
the master is between Core Formation and Nascent Soul Grand Perfection and most members sit near Qi Refining; in the Upper
Realm, rich in qi, the master is a Heavenly Being or Four Axis and the members run from Core Formation up, leaning toward
the top.

| Title | Duty |
| --- | --- |
| Outer Disciple | The strongest (up to six) keep the gates as gate guards (by day; the next strongest by night, where there are enough); the rest patrol the grounds and up to 30 blocks outside the barrier |
| Inner Disciple | Meditates in the hall, walks the courtyards (not in the rain) |
| Elder, Grand Elder | Guards the Treasury and the Formation Core; otherwise fights only when disciples nearby are in a fight or someone breaks into the Treasury or at the core |
| Sect Master | Meditates on the dais; otherwise fights only when the barrier is shattered or an elder is killed |

- **The treasury is sealed while its elders keep it.** As long as an Elder or a Grand Elder stands anywhere in the
  territory, the treasury's chests and pedestals won't open, nothing in it can be broken (a chest broken would spill all
  it holds), and no blast breaks into it ("A seal of Core Formation holds it shut..."). Trying still raises the cry of
  thief, and the whole sect comes. Its keepers must be beaten, or drawn out of the territory, first; then it's anyone's
  (`SectManager.treasurySeal`). Or it can be broken: the seal is of its strongest keeper's realm, and a cultivator a full
  realm above that (a Nascent Soul against Core Formation keepers, say; never a mortal) right-clicks a chest or pedestal
  to shatter it, and right-clicks again to open it. A broken seal stays broken for 5 minutes, then its keepers, if any
  are still about, cast it anew.
- A barrier block broken (or landed on) shows pale shards of light-blue glass, not the red barrier sign.
- **A struck barrier ripples and rings.** What stops you is a shell of invisible barrier blocks round the core, but
  what's struck is the true sphere they stand for, as Qi Sense shows it: a blow, an arrow or anything else thrown at
  it (a snowball, a trident, a fireball), or a cell broken, and for a moment the whole sphere shows faintly while bright
  rings run out over its surface from where it was hit and fade (a core's barrier purple, a concealment green), seen
  by everyone within 160 blocks, Qi Sense or not, with a deep crystal resonance and a chime (a breach the louder and
  wider) (`Formations.struck`, `BarrierRipples` on the client).

- **The whole sect turns out** (every member in its territory, the elders and the Sect Master too) when a player or a
  cultivator attacks any member anywhere in the territory (the barrier plus 30 blocks, so the gate guards too), or when
  someone breaks a block of the barrier to force a way in. Striking the barrier without breaking it, trespassing, and
  monsters only rouse the members near by, as above (`SectManager.alert`). **Trespass** is breaking anything on a sect's
  grounds, by hand, or by a spell or Meteor Flight (the user's pick, 2026-10-24: wrecking them with a spell or a streak
  from outside the barrier, or anywhere with it down, went unanswered; `SectManager#spoiled`). A spell that takes or burns
  their ground, floods it, or strips its ores is answered as a pick would be, once a second however much it takes
  (theft, in the treasury). Its own disciples, and creative players, are no trespassers.
- **Cultivators cast spells** (the user's ask, 2026-10-24; `CultivatorSpells`, `Spells#castBy`).
  - **What they know:** a living cultivator knows its heaven method's element's spells, up to its method's realm and as far as its
    rank has come, as a player who knew that method would. That element is its sect's, its blood's, or its own. One of the dead
    knows its ghost foundation's spells.
  - **When they cast:** in a fight, every three to six seconds, out of their own qi and on their own cooldowns. They face their
    foe to cast. Badly hurt, they ward or mend themselves first; with a foe close, they cast a spell about themselves; otherwise
    one at their foe, the deepest the most often. Flying, they keep ten seconds of their flight's qi back.
  - **Whom they hit:** only whom they fight: their foe, whoever struck them, monsters, anything set on them, and their enemies.
    Their sect, their pupils, villagers and passers-by are spared, and their blessings are for their own.
  - **No terrain:** their spells leave the land as it was. No crater, cut, tunnel, fissure, lake or lasting fire, even where a
    player's spell would carve; walls, trees and ice set down for a while still come and go.
  - **In a spar** they cast nothing deeper than the realm they hold back to.
  - **Not theirs:** the spells that carry the caster (dashes, waves, a tree's lift, water walking), the yang bomb, those that take
    the land or its ore, and Life Force Gain stay a player's.
- Members below Heavenly Being stay within the barrier plus 30 blocks, leaving only to chase someone (anywhere in the
  territory and up to 48 blocks past it). One you strike keeps after you just as far (not only while you are within 32
  blocks or in its sight). Chasing a flier, a member takes off only under the open sky (from inside a hall, or under
  thick leaves, it walks out first), climbs over whatever it flies into, and drops out of the air when its qi runs dry;
  it can't take off again until its qi is back over 40%.
- A member killed by a player is never replaced, and the sect is smaller for good. One who dies otherwise, or leaves, is
  replaced after 2-4 days by a new Outer Disciple at the realm's lowest rank (Qi Refining Early below, Core Formation
  Early in the Upper Realm), unless a newcomer from below has taken the slot (see **Coming up**). When the last member
  dies, the sect is extinct and never comes back.
- Cultivators cultivate ten times slower than players, and break through without tribulations (they never pass Heavenly
  Being Grand Perfection in the lower realms).
- **Leaving the sect.** A lower-realm member who reaches Heavenly Being leaves: flies 200-1,000 blocks away, finds a cave
  or a mountainside, sets down a mat and goes into seclusion behind a **Concealment Barrier** that hides their presence
  from Qi Sense and pushes back (and slows) anyone who comes close. They fight only if attacked or the barrier is struck.
  At Heavenly Being Grand Perfection they set out for the rift at 0, 0 and try to ascend to the Upper Realm (7 in 10
  succeed).
- **Journeys follow a real way** (`NpcTravel`). While the land round a traveller runs (within a player's simulation
  distance), it flies in the world. Out of every player's reach (or its land no longer running: a fast flight, a
  teleport or a logout left it behind) it goes on unseen, in a straight line from where it was to where it's bound at
  about flying speed (8 blocks a second), so at any moment it is somewhere on that line. It can be found there: as soon
  as a player's running land reaches where it has got to, it is back in the world right there, in the air on its way,
  as far off as it can be and still move: about 164 blocks at simulation distance 10 (tested), beyond the 160 blocks a
  game shows cultivators from, so it is first seen flying nearer rather than appearing; at a lower simulation distance,
  at its edge (100 blocks at 6), the nearest anything moves. It can be followed, talked to, traded with or fought (a
  fight or a talk stops it; it goes on after). Lower realms and
  the Upper Realm alike: a sect member leaving, a rogue let go, a Heavenly Being on its way to the rift (from the Nether
  or the End it rises out of sight and goes on from the matching place in the Overworld), a newcomer coming out on the
  Upper Realm side of the rift and flying on to the sect it chose. Nobody pops out of thin air where they're bound:
  with a player waiting there, a traveller is put back along its way to fly in in their sight. What a journey comes to
  is settled at its end: there an ascension is tried (unseen, 7 in 10 come through, out near the rift on the Upper
  Realm side), a newcomer joins its sect, one leaving becomes a rogue or seeks seclusion. A destination nobody has
  loaded is loaded for a moment so the traveller can arrive. It sets down on dry ground near the spot (within 64
  blocks, not out at sea), and in the Upper Realm on the nearest island, as a player arriving does (a small platform if
  the abyss is empty there), never over the void; one flying in the world bound for open sky between islands goes on
  to the nearest island, and one held up over open sky (talking, say) hovers rather than sink into the abyss.
- **Coming up.** A cultivator who makes it through to the Upper Realm looks once for the nearest sect of its path
  (righteous, neutral or devilish) that will take it, as far as 8,192 blocks off (nearest first, so it goes further only
  when there's none nearer; that far takes it about 17 minutes unseen): one with a free slot (a member it lost, dying to
  anything but a player, whose replacement hasn't come yet), or a full one with a member weaker than the newcomer, and no
  other newcomer already on the way. Only sects already founded are known: those within 2,048 blocks of the rift are
  founded early in a world's life without anyone going up (see below), so a newcomer has a dozen or more to choose from,
  and further out those near wherever players have been. It holds its
  place at once (the disciple on the way is called off, and nobody else can take it), goes there (unseen, if nobody is
  near, and to be met on the way like any traveller) and joins as it gets there, titled by strength: the Sect Master's
  seat if it is the strongest. A full sect lets its weakest member
  go (never the master) to make room: that one sets off 200-1,000 blocks to make its own way, and no replacement is sent
  for. It goes at once even if nobody is near: every member's place is kept (each second it ticks, and as its land
  unloads, when it can't move), so the sect wakes its land there (failing that, round its home, then the whole
  territory) until it is loaded, and it sets off the moment it is, ticking or not, on its way unseen straight away with
  nobody within 160 blocks. Tested with nobody in the Upper Realm: gone 4 seconds after it was let go. Should it somehow
  be in none of those places, it still sets off the instant its land next loads, before anyone could reach it. If the
  newcomer dies on the way or hasn't come in 3 days, its place goes back to a new disciple. With no sect to
  take it, it finds a high or sheltered spot and goes into seclusion in the Upper Realm, cultivating toward Four Axis.
- **Lives go on unseen** (`NpcLedger`). A cultivator whose land is unloaded catches up when it is next loaded, however
  long it was away: half of every second counts as meditation, stage by stage, and one held at Qi Refining Mid's gate
  asks the heavens once for each day it was away (sect members from the sect's store, rogues from what they carry). The
  steps of a life don't wait for a player either: when a cultivator's land unloads, the ledger reckons the same way when
  its next step falls due (a sect member or rogue reaching Heavenly Being, a secluded one reaching Grand Perfection; one
  held at the gate every 3 days), and then loads its land for 15 seconds (keeping that dimension ticking meanwhile, even
  with no player in it: a level nobody is in stops ticking its creatures after 15 seconds). It catches up, takes the step (leaves its sect,
  goes into seclusion on the best spot to hand, or sets off to ascend), and its journey goes on off-screen. Roughly, at
  that pace: Qi Refining takes 10 days, Foundation Building 17, Core Formation 27, Nascent Soul 43, and a Heavenly Being
  needs 44 more to reach Grand Perfection. Mortals and the Upper Realm's cultivators have no such steps.
- **Sects come into being unseen** (`SectSites`). A sect used to be founded only when a player came near enough for its
  core to tick. Now the server asks the world generator where sects stand (as `/locate` does, generating nothing to find
  out) within 2,048 blocks of the world spawn, 2,048 blocks of the rift in the Upper Realm, and 1,024 blocks of every
  player in either, and loads each one's heart for a moment so it founds itself: its middle generated, its members born,
  and their lives going on from then on like any other sect's, unseen. One site at a time, nearest first, taking spawn,
  rift and players in turn, about two a second; the ground is sampled off the server thread (10-100 ms a site), so it
  doesn't stall the game. Each site is decided once (founded, or no sect there) and remembered across restarts. A new
  world works through what's round spawn and the rift in its first two or three minutes, at the cost of generating each
  sect's middle in the background; a player travelling has the sects ahead founded before they get there. Overworld
  sects are rare (they need wide, flat, dry ground away from villages), so how many stand near spawn depends on the seed
  (none within 2,048 on one test seed, 4 on another); the Upper Realm has a dozen or more round the rift (see above). A
  world made without structures has none. Rogues and hermits wait for a site near them to be settled (`unsettled`)
  instead of asking the generator themselves.
- **Hermits.** Each 1,024 x 1,024-block region of the Overworld has, 4 times in 5, a Heavenly Being (Early, Mid or
  Late) who was in seclusion before anyone came, in a cave (above the deep dark, clear of lava) or high on a mountain in
  the chunk the world's seed picks. They are seated the first time that chunk loads (`HermitSites`; worldgen itself can't
  raise a Concealment Barrier) and live like any secluded cultivator from then on, rumours included. A region with no
  cave or mountain there has none, nor one near a sect's grounds (it waits while a sect site near by is still to be
  looked at). Never where someone has been at work: no spot lit by a
  torch or lantern, or within 4 blocks of a chest, bed, furnace, sign, rails or any other block with a block entity (a
  dark corner of a mine or a cellar looks like a cave otherwise), and never with a player within 80 blocks to see one
  appear (it waits until they've gone). When a region's hermit leaves (sets off to ascend, or dies), a new one takes its
  place two weeks of game days later, seated as the land next loads; one killed by a player is never replaced, as with a
  sect.
- **Rogue cultivators** turn up now and then near a player, out of close sight: 40-80 blocks off around a player who stays
  about (an attempt every 30 seconds, 35% of the time), or 64-128 blocks ahead along the way of one travelling faster than
  7 blocks a second (flying, riding: an attempt every 5 seconds). Each attempt rolls a rank: a mortal 10% of the time,
  falling evenly with every stage to 0.1% for Heavenly Being Grand Perfection; in the Upper Realm the curve runs from Qi
  Refining Early to Four Axis Grand Perfection, and a quarter of those at its peak are of Dao Integration instead
  (`NpcSpawner#DAO_INTEGRATION_SHARE`). **Cultivators never despawn**, so rogues are kept rare by
  placement instead: there is never more than one wandering rogue within 160 blocks (sideways) of a player, because a new
  one keeps 352 blocks (twice that, plus room for strolling) from every other, loaded or not. Mortal wanderers are kept
  the same way among themselves, apart from the rogues, so you may meet one of each. `RogueIndex` remembers where each
  one is, saved with the Overworld. Sect members, and those seeking seclusion, in seclusion or on a journey don't count;
  a rogue a player has named (a name tag) still does, so naming one doesn't make room for another. Neither kind turns up
  within 160 blocks of a sect's grounds, nor near a sect site not settled yet (`SectSites.unsettled`: the sites round a
  player are looked at within seconds of their coming, so this only holds a spawn back a little).
  None turns up while 40 rogues and wanderers are loaded in the level (sect members don't count). Flying over land you
  meet one every 350-650 blocks or so; over water, none.
- **The few past Four Axis** (the user's lore, 2026-10-22; `HighRealms`): in a realm (a world of its own: the Upper Realm, the
  Netherworld among the dead) cultivators of **Dao Integration are rare** (24 at most), of **Void Shattering a handful** (5), of
  **Sacred Vessel one**; the many of **Entering Nirvana live elsewhere**, waiting for the way into the immortal realm to show itself,
  and no True Immortal walks the realms below it. A cultivator rises into one of those realms (by its own cultivation, as
  cultivators of the Upper Realm and the Netherworld do: no tribulation for them) only while its world has room in it, else it
  waits at the Grand Perfection below; and it holds its place there until it dies or is taken out of the world (one unseen for
  a hundred game days is given up as gone). Players are never held back, nor a body a player's soul cultivated (Possession). The
  census is saved with the Overworld. They carry the stones of their realms (Supreme and Immortal spirit stones) and wield
  netherite, and teach and sell their own realm's method.
- **In a fight** cultivators use what their realm gives them: a Consciousness Domain (rogues always, sect members only
  in combat), Realm Suppression and Qi Flight or Sword Flight, but only while their qi can sustain them. They flee below a quarter of their
  health (all but the Sect Master, who makes a last stand), and rogues and disciples also flee from a hostile domain four or more stages stronger once their own domain
  senses it. The Sect Master and the elders never flee a stronger domain: they stand and fight for their sect. A
  cultivator fleeing a stronger domain runs (or flies) to a refuge about 200 blocks away (160-240), on the far side from
  what it fears, and only then comes home; it gives up after 3 minutes. The refuge is kept within the area the world is
  simulating around players (so it doesn't freeze out there): fleeing from you, it ends up near the edge of your
  simulation distance if that is closer than 200 blocks (10-12 chunks by default, about 160-190 blocks). Badly hurt, a
  cultivator only backs away, and keeps backing away **for as long as whoever last struck it is within 32 blocks**
  (`CultivatorNpc#getPursuer`, `PURSUER_LOST`): not only for the five seconds vanilla remembers a blow, after which one
  that kept ahead of a Hungry Ghost used to stop with it right behind (fixed 2026-10-19). Struck by its pursuer at close
  quarters, a fleeing cultivator strikes back
  (`FLEE_DISTANCE`, `FLEE_SPREAD`, `FLEE_TIMEOUT` in `CultivatorNpc.java`). A fleeing cultivator is a little slower than a
  sprinting player of its own realm, and a badly hurt one well slower, on foot or in the air, so it can be run down
  (`RUN_SPEED`, `FLY_SPEED` in `CultivatorGoals.FleeGoal`).
- Every cultivator has a nameplate: their name ("Mo Lian", or what a name tag called them), title, a red health bar with
  numbers, and alignment, for example "Righteous (+120)". Under Qi Sense, meditating cultivators draw qi motes into themselves.

### Joining a sect

Players can join a sect and become one of its disciples (`SectMembership`).
- **Asking.** Talk to one of its members and Ask "to join the sect". A disciple sends you to an elder, and you are the sect's
  **guest**: its barrier lets you through for 10 minutes, and for as long as you stay on its grounds after (so it never shuts
  you in), until you turn on the sect (an alarm raised over you). An Elder, a Grand Elder
  or the Sect Master judges you. They turn away the dead, mortals, a disciple of another sect (who must leave it first), one
  the sect cast out or who just left it (see below), one it loathes (its standing with you, or the elder's regard, Hostile or
  worse), and anyone stronger than its Sect Master.
- **The entrance trial.** Otherwise the elder sets you a trial: Ask again, "take the entrance trial", within 5 minutes, and you
  spar with them, holding back to your own realm (fought as any spar is: blows pulled to half, lost at half your health),
  on the sect's sparring ground (they lead you there first: see Spar below).
  Win it, or stand your ground to the end, and you are taken in. Lose it and
  that sect won't try you again until tomorrow. A body of **High grade or better** (Physiques), or an elder **Warm** to you,
  takes you in without the trial.
- **Your title** is your strength among its members as they are: Outer Disciple, Inner Disciple, Elder or Grand Elder (the
  Sect Master's seat is always a cultivator's), changing as you break through or its members change; you're told when it
  does.
- **The Sect tab** (in the cultivation menu): your sect's name and path, your title, its regard for you, where its grounds
  lie (on them: the quarter faster), whether its barrier is raised, what the treasury's rule is for you (and whether you've
  been warned), how many cultivators and players it has, how long you've been a disciple, then every member by seniority,
  each with their title and realm (players after, "away" when not online), scrolling. Without a sect it says how to join
  one and names the nearest sect known within 4,000 blocks, how far and which way (and how many days it won't hear you, if
  it has barred you). The page is asked of the server as the tab opens (`SectMembership#sendInfo`, client `ClientSect`).
  In another's body (Possession) it is that body's sect and title (`SectMembership#seat`), with a **Leave Sect** button for
  the body. In the body of a Sect Master or an elder (only so: a player's own Elder or Grand Elder title casts out no one,
  the user's pick after the bug sweep of 2026-10-23), each member below its title has a **Banish** button (click it twice
  to be sure): a cultivator is cast out to wander as a rogue (`SectManager#banish`), a player expelled and barred **30
  days** (C2S `sect_act`).
- **Belonging.** Its barrier lets you through. Its members are your fellows: never hostile to you, they come to your aid when
  you are struck near them, and your spells spare them. On its grounds you cultivate **a quarter faster**. Its elders teach
  you its method once Courteous (others need Warm).
- **Its rules.** The treasury belongs to its elders. Below Elder, the first hand you lay on it (opening or breaking) is stopped
  with a warning; the second casts you out, and after that you are an outsider there like anyone (the seal, theft). Striking a
  fellow member outside a spar also casts you out. Cast out, the sect won't hear you for **30 days**. No hopper (or hopper
  minecart) draws anything out of a treasury's chests, a sect's or a ghost palace's (`HopperBlockEntityMixin`,
  `SectManager#treasuryAt`): one set under a chest emptied it with no hand laid on it.
- **Leaving.** Ask an elder to "leave the sect". It takes you back after **3 days**.
- Commands (op): `/sect join <player>` joins the nearest sect, `/sect leave <player>`; `/sect info` lists its disciples too.

### The sect mission board

Every sect keeps a **mission board** on its plaza (`SectMissions`; the user's "A sect mission board is a great idea", 2026-10-28:
the missions are the players' alone, and the sect's people only talk of them in passing; the rest is the plan they approved).
- **The board** (`MissionBoardBlock`): two red-lacquered posts, the board between them under a little tiled roof, its missions
  pinned up on slips. A sect sets it up itself (`SectMissions#layBoards`), old sects too, the first time a player comes within
  128 blocks of its Formation Core: 4-9 blocks out from the core toward its gate, on firm ground with room above it, two blocks
  clear of every post, its face to the gate. Nothing breaks it; one found gone is set up again the next day. Its item is the
  creative menu's alone. Its art is `tools/beast-art/MissionArt.java` (`java BeastArt.java <assets> missions`), its model
  `models/block/mission_board.json`.
- **Its page** (`MissionBoardScreen`, S2C `mission_board`, C2S `mission_act`), in the Codex's lacquer and gold: the sect's name, your
  title and Contribution (all you have earned, pointed at), and two halves. **Missions**: those you hold, then the day's postings,
  the one chosen in full beside them with what may be done with it (Take it; Hand in, A new slip, Abandon). **Exchange**: its
  wares, the one chosen beside them with its own description. What came of what you did shows at its foot. Not a disciple of it,
  the page only tells you so (and to ask to join).
- **Postings** are each disciple's own: five a game day, fitted to your realm (as cultivators weigh it): one **Easy** (a stage
  below you), two **Fitting**, one **Hard** (a stage or two above) and one more of either. Hold **three** at once. Six kinds,
  each the next round that can be had there:

| Kind | What | Pay (before realm and grade) | Stands |
| --- | --- | --- | --- |
| Hunt | A beast troubling the sect's lands, 100-400 blocks out: a wild demon beast of the mission's rank (Qi Refining to Core Formation; a pack of three Shadow Wolves), or for a sect of the Immortal Realm a Chaos fiend in the Frontier, as deep past its edge as its strength. No beast that strong (or Peaceful): the next kind | 20 | 2 days |
| Purge | A cultivator of the path that preys on the sect (the devilish on a righteous or neutral sect's people, a righteous zealot on a devilish sect's), named on its posting, of the mission's rank, 100-400 blocks out | 24 | 2 days |
| Gather | What the stores want, by realm: herbs of at least so many years (10 at Qi Refining up to 1,000 past Entering Nirvana), demon cores of a realm, jade, metal; the Immortal Realm's own past True Immortal. Easy asks three quarters as many, Hard half again | 12 | 3 days |
| Craft | Pills to brew (by realm, of a least grade: Low to Supreme, a grade less if Easy, more if Hard) or an artifact to forge (its grade by realm; a Hard one the weapon made of the sect's element) | 16 | 3 days |
| Deliver | A sealed letter to another sect of its world 300-3,000 blocks off, not of the other path (a clan's to a clan), handed to any of its people (talk: Ask, "I carry a sealed letter for your sect"); its sect thinks the better of the courier (+2) | 10, and more every 100 blocks | 2 days, a day more every 1,000 blocks |
| Guard | The gate watch: 3 minutes within 12 blocks of the gate, two waves (Easy) or three coming at it from 20 blocks out past it (1, 2 or 3 foes each by grade, a stage below the mission: wild beasts, or cultivators of the path that preys on it). Begun and left for 20 seconds, it is lost (-1 regard) | 20 | 1 day |

- **The pay** is Contribution: the kind's, half as much again for each realm, times 0.75 / 1 / 1.5 by grade; and the sect's regard
  (+1, +2 for a Hard one), so missions open the elders' Courteous and Warm talk too.
- **In the field.** Taking a mission gives a **Mission Slip** (a delivery's is the **Sealed Letter** itself: `MissionSlipItem`):
  its tooltip names it; held (either hand), it shows the way over the hotbar (to the quarry once it is out, the gate, the
  letter's sect; the watch's time left); its mission over, it crumbles. A lost slip: "A new slip" at the board. A hunt's or a
  purge's quarry comes out of the land, glowing, when its taker draws within 48 blocks of its ground (the land there running),
  and goes for its taker alone (`DemonBeast#hunts`, `CultivatorNpc#isEnemy`, the targeting goal); a cultivator never runs or
  begs. It is theirs when it falls by their hand (its spoils too: `ThreatLootMixin`); slain by another, no spoils, and it comes
  out again a minute later. A quarry come back with its land after its mission is over slips away.
- **Lapses.** A taken mission stands its days; past them it lapses (the sect thinks a little less of you: -1). Abandoning costs
  nothing, but its posting is gone for the day.
- **Contribution** is a number on your record in the sect, never an item (nothing to drop, steal or trade). The Sect tab shows
  it, what you have earned all told, and the missions you hold. **Leave the sect and it stays behind**, with your missions.
- **The exchange** (`SectExchange`): wares of the sect's world (the lower realms', the Jade Firmament's, the Great Void's, the
  Immortal Realm's: a grade up each time, prices x1, x2, x4, x6), each kept for a title and above, so many a day:
  - Outer Disciples: Qi Gathering (8) and Cultivation Pills (12), Ginseng (6) and Spirit Ginseng (10), Yang Fire Talismans (6), and
    a few spirit stones at a poor rate (4 Low for 10; 2 Mid, 2 High or an Immortal Jade higher up).
  - Inner Disciples: a Foundation Pill (40), a Core Pill (80), the day's two manuals of the sect's element's spells up to your
    realm (30, and 30 more for each realm of the spell's), the day's artifact (60), a storage formation (50).
  - Elders: the weapon made of the sect's element (150), the day's method of another element at your realm (120; never past what
    the worlds teach outside the Immortal Realm), the techniques' manuals you stand at the realm of (Clone 300, Universe in a
    Sleeve 500), a Longevity Pill (200).
- **The sect's talk** (`NpcLife`, `NpcLines`): a fellow disciple passing you speaks now and then of your deed of the day ("They
  say you slew the Bloodfang Tiger"), of the gate watch you have taken and not begun, or of the day's postings you haven't looked
  at; two of its people talk over a deed one of its disciples did today, or a mission one has taken on. Asked about the sect,
  its people mention the board.
- **Advancements**: Duty to the Sect (a mission seen through), Of Every Service (one of every kind), Pillar of the Sect (1,000
  Contribution earned in one sect). Codex: "The Mission Board" (Sects and Cultivators).
- Game tests: `SectMissionGameTests`.

### Everyday life

Around their duties, cultivators live a day (`NpcLife`), and say things aloud of their own accord: a line over their head,
above the name, in quotes, for as long as it takes to read, seen by anyone within 20 blocks (`NpcSpeech`; every line,
in each path's voice, is in `NpcLines`).

| Time of day | In a sect |
| --- | --- |
| Dawn (0) | A bell rings three times from the main hall; the disciples get up |
| Morning (1,000-4,000) | An Elder (they take turns by the day; with none, the Sect Master) teaches in the main hall, standing before the dais, the disciples seated in rows before it; a listener now and then answers or asks a question. They bow when it ends. With no room in the hall, the lecture is on the plaza |
| Day (4,000-11,000) and evening | Duties, and between them: two disciples stop to talk, two on neighbouring mats whisper, elders talk quietly at their posts; disciples practise sword forms before the training ground's dummies, or spar in pairs in its ring (lunge, parry, a clash of blades, then a bow, and the stronger usually wins), and others stop to watch; a sect laid out before it had a training ground uses the plaza |
| Dusk (12,000) | A drum sounds three times |
| Night (13,000-24,000) | Disciples sleep on their mats (from Core Formation they meditate through the night instead). With outer disciples enough for two watches the gates have a night watch, who sleep in through the next morning; the watch hands over with a word |

- **Talk** is about real things: their cultivation, their duties, the Sect Master and elders by name, the last visitor to
  the grounds (by name, or by their title), and the rumours going round (`Rumours`: herbs, caves, killings). Rogues who meet
  on the road pass a few words too.
- **Juniors bow** to a passing Elder or the Sect Master, who may nod back.
- **Passing a cultivator** (within 6 blocks, 2.5 sneaking; once every few minutes each), it calls you as it would in talk
  (**What they call you**, under Talking to cultivators). One realm beneath you it bows; two or three, a deep bow; from
  four it **kneels** as you pass (within 5 blocks, rising once you are 8 away), its forehead to the ground from six. One who
  likes you greets you warmly, one who doesn't says so (stiffly, to a senior), one above you has a word for a junior, a
  mortal is warned, one of your own sect welcomes you home; a gate guard welcomes a friend and halts a stranger (with
  deference, a senior). One who needn't bow low to you speaks its mind of what it sees: a Supreme or Immortal spirit stone
  or a Cultivation Fruit in your hand, your wounds, your flight, your meditating in the open, a demon's head (its kin's, to
  a demon), the Five Decays on you, your Law domain lit, you wandering its grounds after dark.
- They remark on the rain and the thunder, dusk and dawn; grumble patrolling in the rain (nobody practises or strolls in
  it); mumble in their sleep; shout when the sect is attacked, its barrier struck or its treasury robbed; cheer a
  breakthrough (theirs, or a fellow's); cry out at a player's tribulation within 40 blocks.
- **When a member falls**, those near cry out its name, and for half a day after its fellows go and stand where it fell.
- **The Ritual to the Heavens.** A member whose cultivation fills at Qi Refining Mid goes, by day, to the sect's Altar of
  Heaven (one at a time; a sect from before the altar existed kneels by its Formation Core), kneels fifteen seconds on an
  offering from the sect's store (the cheapest that counts, a Proper one: the store holds one for each member it can house
  and gains one a day), and the heavens answer as for a player, light or thunder; denied, it tries again the next day. One
  away while it waited, and rogues on the road, ask off-screen.
- Talk and practice start only where a player is near enough to see them; the routine (sleep, the lecture) goes on
  regardless. Anything more pressing (a fight, your talk with them) interrupts what they're doing, and they take it up
  again after. Nothing of it is saved: it is worked out again from the time of day.

### Alignment

Alignment runs from -200 to +200: **Devilish** below -50 (red on black), **Neutral** from -50 to 50 (blue), **Righteous**
above 50 (white). A sect shares one alignment (40% righteous, 30% neutral, 30% devilish); rogues are random.

- Neutral cultivators are peaceful unless provoked. Righteous and devilish cultivators attack each other on sight, and a
  sect treats players the same way by alignment.
- Killing a cultivator who hadn't provoked you costs 10 alignment, plus 2 for each realm of theirs; killing a devilish one
  gains 6, plus 2 per realm (`Alignment.killShift`).

### Talking to cultivators

Right-click a cultivator to talk, from up to 6 blocks away. The **talk wheel** opens round the crosshair with what you
can mean by it (click one, or press its number): **Greet**, **Ask**, **Spar**, **Trade**, **Gift** and **Provoke**, and
in some talks **Demand**, **Release**, **Spare** or **Leave**. Greet, Gift, Provoke and the rest are answered in a line
over the hotbar; Trade opens the trading screen; Ask and Spar open the **dialogue box**, with their portrait and name
plate (personal name, title, sect, realm), what they say, your regard, and numbered replies (the box grows taller to hold
them all: an elder's Join, after its teachings, used to fall off the bottom). The wheel folds into tabs
on the box, so you can turn to a gift without leaving; Esc goes back to the wheel, and again ends the talk. They stop and
face you while you talk; walking away (8 blocks), a fight, or being struck yourself ends it, and if they break it off the
window closes with a line over the hotbar saying why (`TalkSystem`, `TalkWheelScreen`, `DialogueScreen`).

- **Names.** Every cultivator has a personal name ("Mo Lian", "Gu Hanyu"), worked out from its UUID (`NpcNames`).
- **Standing.** Their realm against yours, as each side shows it (so Realm Suppression and concealment change it), sets
  how they speak to you and what they entertain. Their path sets the tone: the righteous are formal, the neutral terse,
  the devilish mocking. A mortal player is spoken to as a mortal (Greet, Ask, Trade, Gift).

| Their realm against yours | How they treat you | What the wheel offers |
| --- | --- | --- |
| 2+ realms above | Dismissive | Greet, Ask (the basics: no rumours, nor their elders), Gift |
| 1 realm above | A senior, courteous but distant | All but Spar, until they are Courteous to you |
| The same realm | "Fellow Daoist", and they offer tea | All six |
| 1 realm below | They answer freely: how far along their stage they are, their elders' realms | All six |
| 2+ realms below | As below; pressed down by your Realm Suppress, they kneel | All six, and Demand and Release while you press them |

- **What they call you** (`NpcAddress`; the user's ask, 2026-10-27: a Qi Refiner shouldn't call a Four Axis or a Sacred Vessel
  just "Senior"). By how many realms you stand above them, as each shows itself (below Void Shattering the lower realms hold
  everyone to Heavenly Being, them and you alike, so there Ancestor is for Void Shattering and on):

| You stand | They call you | And |
| --- | --- | --- |
| 2+ realms below them | little friend, junior, ant, little soul (righteous, neutral, devilish, the dead) | |
| 1 realm below | young friend, junior, brat, young soul | |
| The same realm | Fellow Daoist | |
| 1 realm above | Senior | bow |
| 2 or 3 above | Esteemed Senior | bow deeply |
| 4 or 5 above | Revered Senior | kneel to you (`NpcAddress#KNEEL_GAP`), in talk and as you pass |
| 6 or more above | Ancestor; **Lord Immortal** from True Immortal on | kneel |

  A mortal calls any cultivator "Immortal" and their name (Lord Immortal from True Immortal on), another mortal "friend". A
  title you have taken (from Void Shattering on) is what they call you in place of all of those, bare ("young" it, or
  "little" it, from one above you); an Elder, Grand Elder or Sect Master of their own sect over them is called by that title.
  Nobody is called a Venerable or a Patriarch: those are ranks the Court and the sects' NPCs hold. Their greetings and
  answers in talk are written for every rung in every voice (`NpcLines` `talk.greet.*`, `talk.ask.*`, and a friend's own).

- **Greeting.** You bow to a senior and cup your fist to an equal or a junior; they answer in kind (`GesturePose`).
- **Regard** (-100 to 100, five pips: Polite from 20, Courteous 40, Warm 60, Trusted 80, Sworn friend 90) is what they
  think of you: their paths' baseline (+10 between two of the same strong path, -10 when you lean the other way; +10 more
  from everyone for an obsession with Merit), plus their own regard, plus their sect's standing with you. At -50 or lower they attack you if they think they can win
  (`Regard`). Courteous opens rumours (and Spar with a senior), Warm a senior's guidance, Trusted the best trades; a
  Sworn friend gives you something now and then when you greet them, and comes to your aid when something attacks you
  within 24 blocks of them.

| What you do | Regard |
| --- | --- |
| Greet them | +2, once a day |
| Give them something (old herbs, pills, Cultivation Fruit, spirit stones; worth less to the stronger, and less each time the same kind of gift comes again that day, until a trifle is worth nothing more and they hand it back) | +1 to +25 (the day's first of a kind); the same again can be 0 |
| Win a spar | +8; +15 over a higher realm; +25 when they didn't hold back (once a day) |
| Lose a spar | +3; -3 to someone a realm or more below you, or for walking off (once a day) |
| Spare one who begs for their life | +10 (and +2 alignment) |
| Kill someone who was attacking them | +20 (+5 to their sect) |
| Wake them from meditation (elders and the master on duty don't mind) | -2 |
| Press up against a secluded cultivator's barrier to talk | -5, once a day |
| Provoke them | -15, and they may attack: likelier on the devilish path or if they are stronger, never if a realm below you |
| Demand tribute | -20 (and -5 alignment), once a day |
| Strike them | -30, once a fight |
| Kill one of their sect | -40 to the whole sect |
| Rob their treasury | -60 to the whole sect, once a day |

- A cultivator's own regard drifts a point a day back toward zero; a sect's grudges don't fade.
- Provoking counts as starting the fight: killing them afterwards still costs alignment as murder.
- They won't talk in a fight, in seclusion, while leaving for the sky, while turned on you, while talking to someone else,
  or with another's soul inside them (Soul Projection: they just don't seem to hear you). If one of these comes about
  mid-talk, they break it off. **An enemy of their path** doesn't talk at all: its wheel offers only Provoke (it fights)
  and Leave, unless you are two realms above it, when it throws itself down and begs: Spare or Leave.

**Ask** answers from the world as it is:

| Topic | Needs | What they tell you |
| --- | --- | --- |
| Themselves | Anyone | Their name, title, sect and realm, how long they have cultivated, a line about their path |
| Their sect | A sect member | Its size, path, master (by name and realm), and the nearest sect of the enemy path |
| Its people | A sect member, not far above you | Its elders and master by name, and who keeps the gates |
| Nearby | Anyone | The nearest other sect within 2,000 blocks: its name, path, direction and rough distance |
| Rumours | Courteous, not far above you | One or two real things they have heard of (see below) |
| Guidance | Warm, a realm or more above you | Their Insight: +25% cultivation from meditation for 10 minutes, once a day from each teacher |
| Their wish | A settler of the Astral Realm with a wish waiting | What they wish for; a Four Axis cultivator at its axis may grant it (see the four axes of virtue) |

Topics not open yet still show, greyed, with the regard they need.

- **Rumours** (`Rumours`): old herbs (a hundred years and more), Cultivation Fruit and Spirit Peach Trees, a secluded
  Heavenly Being's cave, a fallen sect's unclaimed Formation Core, a cultivator killed in the last three days (and by
  whom). Never coordinates: a direction, a rough distance, the country it's in, and for herbs a guess at the age ("five
  hundred and fifty to six hundred and fifty years"); the stronger the teller, the closer their guesses. Each cultivator
  tells you a thing once; rogues have heard of things up to 2,500 blocks away, sect members only within 400. The index is
  fed as those things come and go (their block entities loading, a sect falling, a killing), never by scanning chunks.
  Everything you are told goes into the **Journal** tab of the cultivation menu, newest first.
- **Spar** (`SparSystem`): a bout of several exchanges. Pick terms in the box: **friendly**, **a wager** (hold a herb, pill,
  fruit or spirit stones: you stake one, they stake something of like worth of their own, the winner takes both; lost,
  forfeit or left unsettled, theirs is never theirs to keep: it was only put up to be won (the bug sweep of 2026-10-23: they
  kept it too, richer for every wager, dropping it all when slain); one wager a day with each; never with one a realm or more
  beneath you, who couldn't win your stake: friendly only, the wager greyed out), and, with someone stronger, **don't hold
  back**. Who is senior goes by your body's realm on any path. A clan's other people leave a man sparring with one of them be. Neither of you starts below three quarters of
  your health. **One of a sect's people on its own grounds leads you to its sparring ground first** (the user's ask,
  2026-10-23; an entrance trial too): its training ground's ring, or the plaza for a sect without one ("Follow me to the
  sparring ground"). It walks to its place there and you to yours across from it (within 3 blocks); not followed within
  **90 seconds**, the bout is called off, and if it can't reach its place in a minute it begins wherever it stands, once
  you are by it. A rogue, or one off its grounds, spars where it stands. Three breaths, then it begins. Blows between you land at half strength (pulled), and it ends when either
  of you has lost half your health since it began, when you walk 16 blocks off from them (a forfeit), or after three
  minutes (a draw). (At a quarter's line, without pulled blows, one blow from an equal ended it at every realm up to
  Nascent Soul: such a blow takes 28-39% of one's health.) Nobody dies: a blow from the other that would go past the line stops at it. A stronger cultivator
  holds back to your realm unless told not to. Blows in a spar are no attack on their sect, and blows between you in the
  three seconds after it ends are pulled (one far stronger often ends it with the first blow, and the next swing came a
  moment later; it was taken for an attack, the whole sect turned out and the barrier put you outside), as are your stray
  blows on its sect's other members, in the bout or just after (a sweep or a spell's spread raises no alarm). Losing to a senior who is
  Warm to you can teach you their Insight. A weaker cultivator never runs from the one it is sparring with, however far
  above it they are (it would run from such a domain in a real fight); if it runs from someone else mid-bout, the spar ends
  with no result rather than as your forfeit. **A spar may go into the air** (the user's call, 2026-10-24: fine for you, and
  for them too). A cultivator that can fly (Core Formation and up, or Foundation Building on a sword) takes off after you as in
  a real fight. With its qi too low to stay up much longer, it comes down gently instead of dropping out of the sky, and rests
  ten seconds before flying again. One of your own sect fights a spar too: before, it stood there and was beaten.
- **Trade** (`CultivatorTrades`): barter on the trading screen, in spirit stones. They sell by station: Outer Disciples
  and commoners seeds and young herbs, Inner Disciples rarer seeds and Qi Gathering Pills, Elders pills and old herbs, the
  Sect Master the best of both; rogues odd things from far away. The stock changes each day. **Everyone trades, however
  far above you** (a Ghost King too; before 2026-10-19 one two realms up wouldn't). Regard opens better offers
  (one more at each of Polite, Courteous, Warm and Trusted) and lowers prices (x1.3 when Resentful down to x0.75 when
  Sworn; an obsession with Fortune, x0.8 more on top); **the offers not open to you yet are shown all the same, crossed out**, "Locked: sold to those it regards as
  Warm (you: Indifferent)" on the item (`CultivatorTrades#locked`), so you can see early what they have. They also buy
  what you carry that a cultivator has use for (herbs, pills, fruit), for half to four-fifths of its worth by regard.
- **Pressure**: two realms below you with your Realm Suppress on them, they talk on one knee. **Demand** takes tribute
  (something of what they keep, and spirit stones); **Release** lifts your pressure off them for five minutes, or until you
  switch Realm Suppress off (switched on again, it bears down on them like anyone else).
- **Mercy**: a fleeing cultivator you outclass by two realms, run down and struck, throws itself down and begs for 15
  seconds; right-click it to answer. **Spare** it, and it owes you its life: it won't raise a hand against you for a day.

### Spirit stones

Heaven and earth's qi condensed into small, smooth oval stones with a pearl's sheen: the cultivators' money (prices,
wagers, gifts) and a store of qi. Five grades, each worth nine of the one below: **Low, Mid, High, Supreme, Immortal**.
Nine of a grade craft into one of the next, and one breaks back into nine (`SpiritStoneItem`). They glow, more with
each grade: a soft halo in the grade's colour around the stone (in slots, in hand, on the ground, in item frames), and
the stone lit from within so it still shows in the dark. A Low stone barely gleams; Supreme and Immortal stones shine
and slowly breathe (`SpiritStoneGlow`).

- **Absorb**: hold right-click for a second and a half to draw a stone's qi into your pool, 25 qi for every Low stone's
  worth (225 for a Mid, and so on); the stone is used up. A stone part spent by meditation gives only the qi left in it
  (it gave all of it before the bug sweep of 2026-10-23), and the next of its stack starts whole.
- **Meditate** with one in either hand to cultivate 50% faster while its qi lasts: 30 seconds for every Low stone's
  worth (a Mid 4.5 minutes, a High 40, a Supreme 6 hours), then it is spent and the next of the stack begins. A bar under the
  stone, in its grade's colour, shows what is left of its qi (since 2026-10-27; before, only its tooltip did). In creative a
  stack is never used up, as with any item.
- **Where they come from**: Spirit Stone Veins (Low stones) through Overworld stone, the deepslate kind with the odd Mid;
  Rich Spirit Stone Veins (Mid, a chance of High, rarely Supreme, very rarely Immortal) at the bottom of the Overworld
  and all through the Upper Realm (iron pickaxe for the common veins, diamond for the rich); sect chests (most in the
  treasury); slain cultivators, who carry them by realm; and selling herbs, pills and fruit to cultivators.

### Cultivator clothing

Robes, guan (hair crowns), trousers and boots, worn in place of armour, in five grades: **Mortal, Spirit, Earth, Heaven,
Immortal**. Protection matches vanilla armour grade for grade (leather, iron, diamond, netherite, netherite) because the
tribulations are balanced against vanilla gear. What sets clothing apart is what it does for cultivation:

| Grade | Qi gathering / piece | Meditation / piece | Boots speed |
| --- | --- | --- | --- |
| Mortal | +3% | +2% | +3% |
| Spirit | +5% | +4% | +5% |
| Earth | +8% | +6% | +7% |
| Heaven | +11% | +9% | +9% |
| Immortal | +15% | +12% | +12% |

- Crafted from wool and string at Mortal grade. **Upgrade** a piece one grade in the crafting grid, keeping its colours,
  enchantments, name and wear: Mortal to Spirit 2 Spirit Dew + a gold ingot; Spirit to Earth a Qi Vein + a diamond;
  Earth to Heaven 2 Qi Veins + netherite scrap; Heaven to Immortal 2 Qi Veins + a netherite ingot + Spirit Ginseng.
- **Dye** a piece: white dye for righteous white and blue-grey, blue or light blue for neutral blue, red and black dye
  together for devilish black and crimson.
- Cultivators wear it too, better grades for higher titles, and drop each piece 12% of the time; sect chests hold it.
- Code: `ClothingTier`, `ClothingItem`, `ClothingStyle`, `ClothingRecipes`; client `ClothingModels` (the robe's skirt,
  sleeves and the guan's crown), `ClothingArmorRenderer`.

### Commands (op)

```
/locate structure defying-the-heavens:sect        the nearest sect (sect_upper_realm in the Upper Realm)
/place structure defying-the-heavens:sect         a sect where you stand (on level enough ground)
/sect info                                        the nearest sect: path, barrier, members with titles and realms
/cultivator spawn <realm 0-6> <stage 1-4> <alignment>   a rogue where you stand (realm 0: a mortal)
/cultivator secluded [count]                      the secluded cultivators nearest you (this world first), click one to go there
/alignment get [player]
/alignment set <player> <value>
```

`/place` builds into land that is already generated, so it knocks loose some grass and flowers there (vanilla
structures do the same); sects that generate with the world don't.

`/cultivator secluded` lists every cultivator known to sit in seclusion or to be seeking a place for it: those loaded (with
their realm), then the rumoured caves of those whose land isn't loaded, nearest first (default 10, up to 100). Each one's
coordinates are a link that teleports you there (`/execute in <world> run tp`). After them come up to five spots nearby where
a hermit will be seated once someone first loads the land (if it holds a cave or a high peak); clicking one puts a teleport
to it in the chat.

Sects and cultivators' off-screen journeys are saved in the Overworld's `data/defying-the-heavens_sects.dat` and
`defying-the-heavens_npc_travel.dat`; formations in each dimension's `defying-the-heavens_formations.dat`.

The Netherworld's own commands (`/netherworld`, `/method`) are listed under The Netherworld. Its Ghost Gate is remembered
as built in the Netherworld's `data/defying-the-heavens_ghost_gate.dat`.

## The second bug sweep (2026-10-23, night)

A sweep of the whole mod for bugs and holes (the user's ask: "Sweep the code for any bugs and gameplay loopholes or fall
throughs"). Besides what is told above where it belongs (the Demon Path, the races' gifts, the bulldozer, a breaking core, the
wager, the beasts, rings, qi feeding, the clans), it put right:

- **Spells:** a Vajra Body's thorns answer only blows of the hand (two Vajra Bodies' qi blows bounced off each other until the
  server crashed); an Earth spell's wall is raised from natural ground only (it copied a floor's planks, ores or anything built);
  Mineral Purification finding no ore pays nothing (its qi given back, its cooldown lifted), never takes a spell's own ore or what
  the caster couldn't dig by hand, nor anything in a sealed treasury or the Ghost Gate; no spell's terrain, fire, lake or
  devastation touches a sealed treasury, a palace's under its king's seal (an explosion neither) or the Ghost Gate; a container a
  great spell destroys spills what it held; spells spare the bodies of souls, clones and those turned inward as they spare their
  owners; spell cooldowns are kept on the record (a relog made them ready at once); a projected soul casts nothing; the Ghost
  Fire Bolt sets only what it harmed burning, and spares whom spells spare; Phoenix Nirvana holds off no death that nothing holds
  off (/kill, old age, one's own core), nor a soul's out of its body; the Remote Yang Bomb's setting off costs nothing; a melee
  blow's element touch comes after the blow, not inside it; Realm Suppress weighs no body left sitting.
- **The Chief Judge's eye** spares a True Immortal (it spared no one), and strips every path back, the Demon Path's and the
  ghost path's (a Ghost King kept its crown).
- **The dead and souls:** the Spatial Gap's pressure reaches the dead; a ghost's blow lays on its yin only if it lands at full
  strength; the Wheel's turn stops if the ghost is scattered meanwhile; one of the dead beaten by its heart demon is sent back to
  its body as the living are; the cursor's and crafting grid's things are left behind at the Wheel with the rest; a soul out of
  its body pays a barrier from its own path's pool, and is set back however fast it crossed the shell; a soul's sitting body is
  carried off by no portal, piston or current; the land held loaded about a soul's or a clone's body is let go where it was held.
- **Possession:** Burn Lifespan goes out going into a body and coming out of it; a soul spends no body's stat points; a
  possessed beast's half-done move ends, and its blows (the soul's) strike no player it may not harm.
- **The rest:** coming down from space into the Upper Realm is fall-protected until one lands; a clone can't sit to meditate
  or turn inward by any way; a cultivator slain of a blow's after-effects (a fall, fire, poison) within half a minute answers to
  whoever struck it; leaves on a formation's shell are displaced (they decayed into holes); a dragon clan's third hoard guard
  stands on the alcove's floor (it stood in a pedestal); a site lived in a while with no sect is decided at once.

What it left alone, for the user to decide, is listed in the session's report. Tests: `SweepGameTests`.

### The user's picks (2026-10-24)

Of what the sweep left for the user to decide, these were closed. The rest stand as they were, at the user's word.

- **Every ward gives way to a tribulation's strike.** No aura or bell takes anything from it, and no rebirth (Phoenix Nirvana, a
  lingering spell) holds off a killing one (`TribulationManager#isStriking`). Before, Vajra, Mountain Stance, Ancient Bark and the
  Golden Bell stacked against the heavens' strikes.
- **A Jade Poison Body's pills cost their years.** What it refines the moment it is taken (a pill, a fruit) costs the years
  meditating it would have, by its talent and savers (`Physiques#refinedAtOnce`). It cost none.
- **Fortune wishes give no more than the axis wants** (see The four axes of virtue). They were an endless spring of spirit stones.
- **The server's movement allowance.** A move may carry a flier only as far as their speed covers since the server last took
  their position (five seconds at most), plus two ticks' slack (`QiFlight#moveAllowanceSq`). Every packet was allowed a second's
  flight, so a client sending five a tick flew twenty times as fast.
- **Long steps through space pay their years.** A step longer than a tick's flight is free only when the server itself moved you
  (a command, a pearl, a rift: `AstralRealm#teleported`). Every long step was free.
- **The void and the gap reach the dead.** The Vestiges of the Void hunt ghosts and bite them in full. The Spatial Gap's storms strike
  the dead as the Netherworld's tribulation does (`SpatialStorms#hurt`): their ghost-form share of it, the bolt turned by ghost
  armour. A heart demon's blows land on the dead (they landed as nothing). A storm's strength goes by the higher of your paths.
- **The Inner Realm's island** is now told at its true size (above).
- **Spells stop at barriers** (see Protective formations).
- **Spars may go into the air** (see Talking to cultivators). Every cultivator's gentle landing no longer strikes it with the whole
  way down as a fall: its flight ends a little above the ground.
- **Wrecking a sect's grounds with a spell or Meteor Flight is trespass**, as digging there by hand is (see Sect members).
- **A Four Axis Ghost King's seal** stays breakable from Dao Integration, a full realm above it, as every seal is (the user's call).

Tests: `LoopholePicksGameTests`.

## The third bug sweep (2026-10-24, night)

A sweep after the spells of the realms past Four Axis were all in (the user's ask: "go through the entire code fixing any bugs that need
fixing and giving suggestions"). It put right:

- **A barrier is worn down only by harm that lands across it.** Asking whom a spell spares battered every barrier between caster and
  being: a heal, a golem choosing its foe, a Black Tortoise warding its own, a dragon's passive might, even an aim wore a sect's barrier
  down and raised its alarm against the player, though no one was harmed. Now only a spell's blow landing across a barrier its caster
  is strong enough for batters it (`Formations#harmedAcross`); the question itself is only asked.
- **Weighing a cut costs nothing.** Boulder Throw and Cave Formation weigh the ground before they take it; the weighing breached a
  barrier's cells and told the trespass, and the taking did it again (`HeavenSpells#mayCarve`).
- **A spell's mending goes to its caster's own.** The share of what Withering and Flourishing, Primal Wind and the First Seed of
  Creation drink went to everyone they spared: a monster walled off behind a barrier took a cut, the dead and spectators thinned it,
  and a cultivator's went to every passer-by. Now a player's goes to those its spells spare that are alive, present and not walled
  off, a cultivator's to its own (`HeavenSpells#own`).
- **The great cultivators tell their own years.** Every cultivator past Four Axis said it had cultivated Four Axis's 1,000 to 3,000
  years; they now say thousands (Dao Integration), hundreds of thousands, millions, tens of millions, and a True Immortal ages.
- **Nothing left to grow for good:** a cultivator's golems are no longer remembered after they crumble (a cultivator never logs out to
  have them forgotten), nor the barriers each being battered, nor a cultivator's lapsed debts to those who spared it, nor an elder's
  lapsed offers of the trial; and the Nine Cauldrons can't fail on a cauldron that never came.

Tests: `SweepThreeGameTests` (and `BarrierPassGameTests`, which now takes its sect cores down again: the test world is kept between
runs).

### The user's calls on its suggestions (2026-10-25)

- **Demon blood in the clans' chests** (the user: "demons should be able to loot the blood (although rarely, as rare as getting a heaven
  method or ghost method at that level from a library) from chests and stuff in the demon clans"). Each chest of a demon clan's den
  keeps, now and then, one phial of the clan's own race's blood, laid in it as the den is made (its loot fills in round it when it is
  opened): a hoard's chest 12%, the head's hall's 12%, an elder's 8% (`DemonBlood#hoarded`, `SectPiece#chest`). Its realms are a sect
  library's slips' in the same world, as often (below): a clan of the lower realms keeps Qi Refining's 60%, Foundation Building's 30%,
  Core Formation's 10%; one of the Upper Realm Core Formation's 20%, Nascent Soul's 20%, Heavenly Being's 18%, Four Axis's 15%, Dao
  Integration's 11%, Void Shattering's 7%, Sacred Vessel's 5% and Entering Nirvana's 4%: the Demon Path's way past Sacred Vessel, whose
  blood nothing else left. A sect of men's chests keep none.
- **The Upper Realm's sect libraries keep the Upper Realm's slips** (the user, the same day: "you can get EN phials from clans but you
  can't get EN methods from sects"). A library chest still keeps one or two Jade Slips, its element any of the five alike; in the Upper
  Realm they are now of the realms its clans' chests keep blood of, as often: Core Formation 20%, Nascent Soul 20%, Heavenly Being 18%,
  Four Axis 15%, Dao Integration 11%, Void Shattering 7%, Sacred Vessel 5%, Entering Nirvana 4% (before, the lower realms' Qi Refining to
  Core Formation). The library's chest takes its world's slips when it is first opened (`chests/sect_library`: a pool for the Upper
  Realm, by a location check, and one for everywhere else), so the unopened libraries of sects already standing take them too. The lower
  realms' clans keep blood of a library's realms there, Qi Refining to Core Formation (they kept Nascent Soul's 7% of the time, which no
  library there matched).
- **A great beast is judged against its caster** (the user: "Judge it relative to the caster"). Too great for a spell to hold, carry,
  swap or swallow is now a being of more than three times its caster's whole health (`HeavenSpells#greatBeast`, `#GREAT_BEYOND`), or
  one of the old world's great beasts (the Ender Dragon, the Wither, the Warden, an Elder Guardian: their fights are their own). Before,
  it was anything of 300 health or more, which made every cultivator from Dao Integration up too great for the very spells meant for them.
- **One caster's wounds in the land waiting to be cut are held to 250,000 blocks, everyone's to 2,000,000** (left to my judgement): a
  wound past it is cut short, what lies nearest its heart kept, or not cut at all; a burst golden core's goes whole (`Devastation#allowance`).
- **A guest pass is made out to its buyer** (the user: "Bind guest passes to the buyer"): sold made out to the one buying it (its
  tooltip names them), it lets them alone through its sect's barrier (`SectPassItem#boundTo`). One made out to no one (a command's) lets
  anyone through.
- **Nothing of True Immortal's is to be had in the worlds** (the user: "Make sure you can't get true immortal slips or methods in lower or
  upper realms, the highest you should be able to get is entering nirvana"; `Realm#taughtInTheWorld`). No Dao Stele carves a True
  Immortal heaven method (the Upper Realm's wondrous lands carved one in 296), no Method Stele the ghost path's True Immortal foundation
  (the Nine Nether Peaks carved one in 777), no cultivator drops, sells or teaches one, and a demon's blood beyond Entering Nirvana's
  (a cultivator's, a slain demon player's) leaves Entering Nirvana's. A stele carved with one before stays unreadable. They are kept for
  the Immortal Realm.
- Left as they are: spell cooldowns off by default (the user: "Leave it off for now"), Book of Life and Death's execute ("fine for now").
  For when the Immortal Realm is made: Entering Nirvana cultivators gathered about the way into it, waiting for a chance to ascend (the
  user's plan; no Entering Nirvana or True Immortal cultivator is born in the worlds until then).

Tests: `SuggestionPicksGameTests` (its wounds' test in a batch of its own); the realms' hardy husks in the spell tests are now more than
three times their caster's health, great beasts to them as every hardy husk was before.

## The spell overhaul (2026-10-25)

Two passes over the spells, from the user's lists (the first: "polish and quality over quantity ... spells need weight ... reuse the mod's
ghosts"; the second, after playing it: what still looked wrong, and "look over and polish all the skills again old and new").

### Switches

- **Spell grief** (the gamerule `spellGriefing`, on by default; a **Grief: On/Off** button at the foot of the cultivation menu's Spells tab,
  that an operator or the world's host may turn, every player told). Off, a player's spells leave the land as it was: no craters, cuts,
  fissures, lakes or ice for good, their fire only a moment's (it catches nothing and puts itself out), the water they pour draining away.
  What a spell sets down for a while (walls, trees, ice, cages) comes and goes either way. Meteor Flight keeps its own `meteorFlightSmashes`.
- **Life Force's mode** (Life Force Drain and Gain; a switch beside them in the Spells tab, kept): what they move between a being and their
  caster: its **health** (as before), its **qi** (another player's pool, or a being's life burnt into qi; given, the caster's own qi), or its
  **years** of life (a player's only). A herb or a fruit is drawn on, or given, its years whatever the mode. The stream runs green, blue or gold.

### Masteries

From the 19th layer of a method (Core Formation's last), its element is mastered (`HeavenPassives#masters`): **fire's** own fire (the flames its
spells set, the land they scorch, the burning they leave) does its caster no harm; **water's** caster walks on water (sneak to go in), takes no
harm falling onto it, swims as anyone under it, and is borne up onto it as their head nears its face.

### What spells are made of

- **Of the world's own blocks** (`SpellConstruct.Form.BLOCKS`: laid out block by block, the same on every screen, meshed off the render thread
  as the land is, drawn moving; `BlockMasses`, `EarthMasses`, `SpellMasses`): Falling Continent's land; Falling Mountain's peak; Buzhou's
  pillar; the Seal of Ten Thousand Mountains; Gravestone Falls' stele and tortoise; the Nine Cauldrons; the Buried World's standing stones;
  Xirang's clod; the Earth Veins' dome; the Hand of Houtu (its fingers curling joint by joint); Seven-Treasure Bodhi Branch's tree; the
  falling ice moon and the crescent over the well (each shattering into pieces); Blazing Meteor's rock; the Soul-Locking Pagoda; Fengdu's
  walls; the Naihe Bridge; the World Tree; the earth Xirang heaves up round those it buries.
- **Real blocks set down for a while:** the frost Glacier of the First Age leaves on its way (snow over the land, ice over its water), and
  the land a spell chars or withers with the spells' griefing off (`HeavenSpells#stainTemporary`), each given back as it was after a while.
- **Drawn by hand** (`Form.DRAWN`: `SpellDrawn`, `SoulVortex`, `ImpermanenceFigures`): the Heaven-Demon Eclipse (sun and moon as discs from any
  side, its beam poured from the moon's face as wide as its harm reaches and down to the ground), Ten Thousand Souls Ascend (Minecraft's own
  soul faces up a whirlwind of ghost fire), the two Impermanences (painted figures, `models/figure/*.json`, `tools/spell-tex/figures.py`),
  the Sea-Fixing Pearls and their columns of sea water, the Ocean-Sealing Vase's streams and whirlpool, the Nine Suns, the sun pulled through
  the void, Glacier of the First Age's surge of crystals, the Primordial Sea's waves and storm, Xirang's soil growing out over the land.
- **The mod's ghosts** (`Form.GHOSTS`: `SpellGhosts`, the spirit and soul shaders): Soul Dash's afterimages and Ghostly Wail's giant (the
  caster's own ghost), the Procession, the Nine Nethers, and the Heaven-Demon Avatar: a colossal projection of the caster's own body, gold on
  its side of heaven and crimson on the demon's, whose own arm comes down out of the sky for each strike.
- **GeckoLib, where a model serves** (creatures, vessels, weapons): the Azure Dragon now flies off along a path worked out alike on both sides
  (`DragonFlight`), its twenty body segments laid along where its head has been each frame (`DragonPose`), rather than turned about whole.
  Every modelled shape is drawn once unseen as a world is joined (`SpellConstructRenderer#warm`), so none is first made as its spell comes.

### Feel

- **Sounds** a lingering spell plays are its own voices (`SpellSounds`, `ClientSpellSounds`): they follow what they belong to and fade out as
  the spell ends, never playing on after it.
- **Shapes worn on a body** (a tortoise's shell, a mirror, a domain) are drawn where the body is drawn each frame, never a step behind it.
- **Ground-running spells set off from the ground under their caster** however high they fly (`HeavenSpells#footing`).
- **Ghost Fire** clothes the forearms and hands in moving blue flame (Flame Armour's fire, cold), in first person too.
- **A lake's water** is poured into its crater over a while (`Devastation` job rate), not thousands of sources in one tick.
- **Meteor Flight's bulldozer** clears the way on its flier's screen only once the server, going by what it sees, will take it too, and
  never again a block the server put back (`MeteorFlightClient#watchTheWay`): set off at full tilt from a jump, the way was cleared, put back
  on the flier, and cleared again, over and over.

### New

- **Return to the Bough** (wood, Four Axis, 400 qi): the Cultivation Fruit held fly up into the tree looked at and hang there again under its
  leaves (six at most), each as old as when it was picked: on the bough a fruit ripens on with the years again.
- **Seed of Withering Rebirth** is shot, plants only on the ground, and seals a being it strikes in a pod of roots and blossom.

### The third pass (2026-10-26)

From the user's list after playing the second (with screenshots), and "a lot of the horns ... are angled inward":

- **Fixes.** A spell's missile cast at a being closer than it forms (Wood Bullet point-blank, and every missile alike) strikes it: one that
  formed inside or past a being flew out of it unseen (`SpellProjectile#firstIn`). Boulder Throw works with the spells' griefing off: the
  boulder is torn up out of ground left whole. The Gate of Ten Thousand Ghosts is closed between its pillars over the doors (the sky showed
  through either side of its plaque). Falling Mountain's purple mist is gone (the Slowness it lays on all under it, given anew each tick, was
  shown in swirls), and it falls from 100 blocks over 64 ticks (46 over 34), no faster. Earth Dragon Surge's spikes are closed spires of rock
  faced at the rock's own scale (they were cones missing a sliver between every two faces, their texture smeared).
- **Smoothness.** A missile on a watcher's screen goes where the server says a tick behind it, never flying on by itself between (it leapt back
  and forth every tick), and its trail is laid from where it is drawn: Fire Serpent's body no longer jerks, and its fire flows along it.
- **No more seeing through suns.** A sun's body is solid light (`SpellRender#core`, drawn first, writing depth): what is behind it or in it is
  hidden by it, not laid over it (Solar Field, the Nine Suns; the eclipse's sun stays see-through, its moon passing before it).
- **Remade.** Sun Pulled Through the Void is a sun of the sky as Solar Field's is, vast: boiling, its corona and rays wheeling, prominences
  looping off it, a shaft of heat poured onto the land under it with the fire's seal burning there, collapsing white-hot. The World Tree is
  built of the world's own wood and leaves: a fluted trunk, buttress roots running out over the land, eight great boughs and three leaders
  crowned in leaves, glow-berry vines hanging. Glacier of the First Age surges out as rows of colossal faceted crystals of ice bursting up as
  its front comes, frosting the land it passes, and shatters at its end. The Primordial Sea's waves curl in, its sea churns round a whirlpool
  under a storm, lightning striking into it, rain over all of it and heavy all round one who stands within. Xirang shows what it does: its
  clod sinks into the land, roots of gold and shoots run out from it to its edge, and the earth heaves up round each being it buries.
- **Polished.** The Sea-Fixing Pearls are true pearls in a skin of sea with currents wheeling round them (two squares of water turned on
  each before). Flame Armour: a white-hot skin under its flame, its fire flowing up it unbroken, a cape of fire, a crest, flames round the
  feet, embers; on one's own arm in first person too. Tidal Lance: a whirlpool at the hands, surges running down the torrent, strands
  twisting round it, spray, a crown of water bursting off what it strikes. Torrential Spring's seals wheeling round its ball are rings of
  water; the water seals on Rain Call and Heavenly River Torrent are faint. Black and White Impermanence rise turning out of a whirl of the
  underworld, float and look about, lunge as they strike, haul on the chain, tear the soul away, spirit paper and ghost fire about them.
- **The land charred and withered by a gradient.** Fire leaves blackstone and basalt at its heart, burnt earth about it, dry and browned at its
  edge (`Devastation#charred`); withering leaves coarse and rooted earth and a little mud at its heart, podzol and some grass at its edge
  (`Devastation#withered`). With the spells' griefing off both are only for a while (`Devastation#charFor`, `#witherFor`): the land given back
  as it was after about 18 s (36 s at the heart). Even small fire spells (Flame Bolt, Fire Serpent, a yang bomb) leave a scorch mark for a while.
- **After playing it (the same day).** Glacier of the First Age follows the land as it goes, down off a cliff and over a river (its mist, its
  reach and its crystals all kept to the height it rose at), and freezes the land the whole way as its end did (`Devastation#freezeAt`: water to
  ice, packed toward its middle, snow over the land, deepest along its middle; for good with the spells' griefing on, else thawing). The
  Sea-Fixing Pearls seek only foes before their caster, those nearest their aim first (they took the nearest all round, and the first flew
  off behind them). The Gate of Ten Thousand Ghosts' dark doorway stands within its frame, tucked into its pillars and up into its frieze (set
  a little behind them, the sky showed through above it). The World Tree, which was never made (its trunk's heights one too few), grows.
- **Horns.** The Lightning Antelope's horns, the Azure Dragon's antlers and the dragon race's lean out (a bone's z turn outward is `side * +`,
  as the ears'; they leant in and crossed); Ox-Head's horns curve up.

Previews (no game needed): `run/previews/animals` (the beasts' gaits), `run/previews/figures` (the two Impermanences turning and striking).

## The overhauls (2026-10-27)

The user's batch after the fourth bug sweep:

- **Game tests in the mod's own worlds.** The test server is given the mod's dimensions as a played world has them (the Great Void,
  the Immortal Realm, the Netherworld, the Spatial Gap and the rest: `test/mixin/GameTestServerMixin`, gametest source set only), so
  tests can go there; `OverhaulsGameTests` does (a battlefield found in the Great Void, a tear into the gap, a small world entered).
- **The spells' land kept across a crash** (`HeavenSpells.Land`). Every block a spell sets for a while (walls, ice, tame fire, the water
  poured, the charred and frozen ground) is kept in its level's own record as it is set and struck off as it is taken up, written out
  every 10 seconds while it changes. A server stopping takes them all up as before; one that crashed or was killed left them standing,
  and they are taken up as it next starts (only where the spell's own block still stands).
- **The Great Void's battlefields** have craters and ruin in place of the giant swords, and **ghostly qi x100** with its cyan yin
  motes under Qi Sense (The Great Void Realm; Under Qi Sense).
- **The Immortal Realm's qi motes** are ten times the Great Void's, as its qi is (Under Qi Sense).
- **The camp rushes the Gate**, and **the Gate's light** is golden (The Immortal Realm).
- **Titles** from Void Shattering on (The realms after Four Axis), and **what cultivators call you**, kneeling from four realms beneath
  you, with many more lines in passing and in talk (Sects and cultivators: Everyday life, Talking to cultivators).

### The evening's fixes (2026-10-27)

From the user's play at Heavenly Lord:

- **The ghostly qi pool grows with the ghost path's realm**, and fills as much faster (Ghostly qi, under The Netherworld).
- **King of the Dead** says what it asks: to be among the dead with a ghost path of Core Formation or higher (a living cultivator's ghost
  path gives the Ghost King's form, not the crown).
- **The Cultivation tab's bars** shorten their numbers past a million when the whole figures won't fit ("174.14T / 56.29Q"), and draw
  the text smaller if even that won't (`CultivationScreen#big`, `#barText`): a Heavenly Lord's seventeen figures ran off the column.
- **Release pressure** lets a cultivator stand for its five minutes even four realms or more beneath you (`TalkSystem#kneelsTo`,
  `RealmSuppressSystem#spares`): the Patriarch went straight back down on one knee.
- **A Holy Land's walkers go round the Hall of the Great Dao** (`HolyLandPlan#ways`): its ways joined the front of the grounds to the
  Patriarch's Palace only down the axis, through the hall, which has no back door, so the Patriarch (on its way to its seat in the
  palace) ran round in circles before it. Walkers now go by way points down the lawns either side of the hall, and none inside it;
  worked out from the core and the seat, so the Holy Lands already founded have them too. More way points lead over the moat's
  bridge and up the palace's terraces to its door and in to the seat. The palace's first stair stood two blocks above the lawn, too
  high to step; a Patriarch now sets one more step beneath it, once, when it goes to its seat (`HolyLandPlan#mendPalaceSteps`).
  Checked in game: at the Holy Land founded earlier and at a fresh one, the Patriarch sits on its seat.
- **Sect members sit at their posts again** (the user: "none of the NPCs are cultivating"; `CultivatorGoals.SectDutyGoal`). The
  duty's stuck check counted its walk in the same clock as its stay at the post, and a seat's stay (1,200 ticks for an elder, 2,400
  and more for a disciple's mat) was already past the 900-tick limit at the first step. So every seat not already reached was dropped
  at once and chosen again the next tick, with a path planned each time (much of a great sect's server time). An Inner Disciple,
  given a different mat each time, zigzagged and never sat; only short strolls survived. The walk now has its own count.
  - A spot to stand at (a stroll's, a patrol's) is reached standing there on whatever ground is there: a Holy Land's spots round its
    plaza were set at the plaza's floor, three blocks over the lawn, and are now set on the lawn. A seat is reached standing at it
    within a block and a half of its height, and a post over open air is taken down to the mat (or the ground) under it: some of a
    Holy Land's elders' mats are set a block too high.
  - A walker's step toward a goal near it (within 64 blocks) no longer lands on a building's roof: the ground there well above both
    the walker and the goal is a roof, and the step is set on the way between their heights instead, so the path is looked for in at
    the door. A Holy Land's disciples planned for their meditation halls' roofs and stood before them for good.
  - **The land meets every sect and city building's paving** (`SectBeard`, through `NoiseBasedChunkGeneratorMixin`). Their structures
    shape the land round each building (`beard_thin`), and vanilla's Beardifier draws the land up to a piece's floor only for a
    village's pieces; every other piece's land it left a block under its floor. A building's floor is its paving, so the land lay a
    block under every door. A meditation hall's one step stood a block and a half over the lawn (two and a half at one), and the
    palace's first stair two: no walker could climb in. Land generated now is drawn up to the paving, as the Immortal Realm's capital
    already had it. In a Holy Land founded before, the Patriarch lays the missing steps before the four meditation halls' doors as it
    does the palace's (`HolyLandPlan#mendPalaceSteps`).
    In the Overworld and on the new planets the land is also **banked** under each sect and den building (`SectBeard#bank`, the user's
    word of 2026-11-28 for the Overworld: "Overworld sects should get the same ground banking fix"): vanilla's shaping fades with depth,
    so a building standing eight or so blocks over its land stood on a shelf over a hollow; now the land rises in a 45° slope from each
    side up to its paving, down to 16 blocks under it, kept 3 blocks off a lower building's walls. Only land made from now on: a sect
    already generated keeps its ground. The other realms' sects (the Upper Realm's, the Great Void's, the Immortal Realm's) as before.
    The same drop let the side courts' pools spill: in a Holy Land generated before, some 400 blocks of water flood its courts and stand
    on the footpaths beside them; one generated now keeps its water in its pools.
  - **No lake is dug on a sect's grounds** (water or lava; `SectClearingMixin`, as trees and springs already were not): dug before the
    sect is built, a Void Steppes or Dao Field of Water basin, or the Dao Field of Fire's lava, stood through the grounds with the ways
    laid over it as causeways.
  - A seat is reached from a block away (paths are planned to within a block of their end): a Holy Land's disciples, in their halls at
    last, stood beside their mats for good. Checked in game: at a Holy Land founded before and at two fresh ones, all six Inner
    Disciples sit on their mats, the elders on theirs and the Patriarch on its seat.
  - **A Holy Land's great round plaza lies level** with its dais (`SectPiece#plazaLevel`): 26 across round the dais's own 12, it was laid
    on the land as it lies, stepping down in rings, and at one sank eight deep in a hollow before the great hall. Now it is level with
    the dais's paving out to 20 from the core, then eases a block a step to its rim, filled with its stone under it or cut down to it
    (no more than 12: past a cliff it follows the land).
  - **The sects' trees stand three clear of the ways** (`SectLayout#plant`, two before): as far as a crown spreads, so none hangs over a
    way (a mangrove's bough hung low over a Holy Land's Spirit Way).
  - The Formation Core, the Heaven Altar, the Spirit Pedestal and the steles are no longer taken for open ground by walkers' paths
    (not whole blocks, vanilla let paths cross them): an Inner Disciple whose path led across its sect's core pushed against it for
    good.
- **Strike one of the Shore of Nirvana's camp and the whole camp answers** (`NirvanaCamp#rally`; the user: "if you attack one of the
  EN campers they all should retaliate"): every camper about the camp takes the striker for its foe, as if struck itself, and goes for
  them if it fights no one else. Not those flying for the Gate, and a quarrel between two of the camp stays theirs.
- **From Entering Nirvana up, cultivators stand their ground** (`CultivatorNpc#holdsGround`, `#standsAsImmortal`; the user: they
  "shouldnt run from people with opposing alignment or higher strength than them"): no stronger domain of the other path sends them
  running, as it does those below. Badly hurt, with their foe on them, they still back away.
- **The Immortal Realm is above the quarrel of the two paths** (`CultivatorNpc#abovePathQuarrels`; the user: "make everyone in the
  immortal realm not attack on sight actually, they treat those righteous vs devilish quarrels as beneath them"): there, the righteous
  and the devilish are not each other's enemies. Nobody goes for you on sight for your path, nobody runs from you for it, and they talk
  and trade with you whatever it is (`TalkSystem#isPathEnemy`). A grudge of its own still counts, and struck, it fights back.
- **Long tooltips wrap** (`TooltipWrap`): the mod's items' lines wider than 220 GUI pixels break onto lines of their own, keeping
  their colours (the Court Merit Token's ran off the screen).
- **Lag at the great sects** (the user: "entering holy lands and stuff causes massive lag spikes"; found by sampling the server's and the
  client's threads in game, slow ticks of 1 to 2.6 seconds):
  - A Holy Land's, a Demon Palace's or an immortal sect's barrier (a radius up to 136 or 176) asks some 232 (or 388) qi a second, and
    its plaza's eight veins give 64: it ran its battery dry in seconds, fell all at once (some 230,000 blocks cleared in one tick, every
    client near taking them in too) and rose again, over and over. Now a sect's people make up what its barrier asks beyond its eight
    veins, with 32 a second over to mend it (`FormationCoreBlockEntity#supply`, `SECT_SURPLUS`); a lesser sect's barrier is its veins'
    alone as before, and a great sect's veins mined, it runs short as before.
  - Barriers (and walkers' looks at the ground ahead, a patrol's round, a seclusion site, a Holy Land's way points) touch only land
    loaded whole (`Formations#ready`): `Level#hasChunkAt` says yes as soon as land is meant to load, and reading a block there held the
    whole server until it was generated.
  - A barrier rises at 1,024 cells a tick (was 2,048), a Holy Land's in some eleven seconds. A cell that held something (leaves, a
    plant, water) costs 8 of those (`Formations#HEAVY_CELL`): its neighbours hear of it and what was there drops.
  - A barrier cell set in open air (or cleared back to it) no longer asks its neighbours to change their shape: looking at a
    neighbour across the edge of a chunk still loading held the server until that chunk was done. A cell is also set only when the
    land on every side of it is loaded whole. Checked in game: at the Holy Land founded earlier, none of the server's slow ticks were
    the barrier's.
  - What is left at 32 chunks of view and simulation distance is mostly Minecraft's own: saving and generating chunks.

### Ghostly qi and possession (2026-10-31)

The user's asks after the Hall look:

- **Ghostly qi refills on its own** (the user: "ghostly qi doesnt regen anywhere really once you reach high enough levels of it";
  their pick, "On its own, like qi"): the pool fills by itself everywhere at the qi pool's pace, the place's ghostly qi adding to it
  as before (Ghostly qi, under The Netherworld). It had filled only from the place: some 13 minutes from empty in the Overworld and
  never in the Jade Firmament, the rest of the Great Void, the Immortal Realm or the Chaos Frontier.
- **Possession weighs the highest of your paths** (the user: "change the possession conditions to include the other paths as well"):
  a ghost path at Heavenly Lord takes an Entering Nirvana body though the heaven path, the soul's, stands lower (Soul Projection:
  Possession). `GhostRefillPossessionGameTests`. Then the rest of the soul: the tether's reach (and its having no end from Void
  Shattering) and what a soul brings a body it is in go by the highest path too (Soul Projection).
- **The bodies of the dead** (The Netherworld: The bodies of the dead): what a death drops lies in its body until the body is broken;
  it rots to bones in five minutes, and the bones stay. `CorpseGameTests`.
- **The UI's polish**: the font's 2, 5 and Z redrawn (Drawn as the mockups are), the old narrow cultivation menu gone (the Hall's
  frame always has room for the Hall), and the words in the mod's screens flat, without Minecraft's drop shadow.
- **The secret realms**, their first phase: the whole frame and the Verdant Herb Valley (The secret realms, below).
  `SecretRealmGameTests`.
- **The secret realms' second phase**: the Sunken Sword Tomb and the Ancient Battlefield, their guardians, events, trials and
  inheritances (the Sleeping Sword and Sword Intent; the War General's Banner and Blood Battle), each realm its own biome and mist,
  the Seals kept 400 blocks apart, and those who come for a realm going at its own trials. `SecretRealmPhaseTwoGameTests`.
- **The secret realms' third phase**: the Primeval Beast Graveyard, the Cave Abode of a Heavenly Being and the Yellow Springs Hollow
  (the first realm of the dead, its Seal in the Netherworld), their guardians, events, trials and inheritances (the Primeval Blood
  Essence; the master's method and the Marrow-Washing Fruit; the Six Paths Reincarnation Canon), and the devilish lying in wait at a
  Seal for whoever comes out laden. `SecretRealmPhaseThreeGameTests`.
- **The secret realms' fourth phase**: the Jade Lake Mirage (its Seal in the Jade Firmament), the Ruins of a Fallen Holy Land (in the
  Great Void) and the Tomb of a Fallen Immortal (in the Immortal Realm), the last two floating over the void, their guardians, events,
  trials and inheritances (the Jade Lake Mirror; the holy land's ancestral sword; the immortal's glaive and Dao Fragments): false
  bridges and mirages, a reflection of oneself, void currents, a formation's four eyes, a hall sealed for each Law, the spreading
  decays. Seals stand on land in the floating worlds; over a floating realm's void the sky's hold counts from its land's level.
  `SecretRealmPhaseFourGameTests`.
- **The Azure Dragon holds whatever it catches over the place it rose from** until the part of its body they're held on comes up out
  of the land (`WoodSpells.Dragon`): it had drawn them down toward its body while that was still underground, and thin ground or a
  cave's roof pinned them under it. Found by `DaoIntegrationSpellsGameTests` once the new tests moved it to other ground.
- **Every settler raises its alarm again after a restart** (the Astral Realm's settlements): the check is asked every other tick (as
  a creature's goals are chosen) and waited on every fortieth of its own ticks, which for one settler in two never fell on it
  (`CultivatorGoals.ShelterGoal`). The same slip, found in the tour of the secret realms, would have kept one guardian in two from
  going back to its post or noticing anyone, and one visitor in two from setting out for anything.

## The secret realms

(Designed 2026-10-31 and approved by the user with two changes: "no upper limit for who can enter, just a lower limit so people too
weak can't enter"; "flight should be allowed for anyone vastly powerful compared to the secret realm's recommended level". The rest
as designed. Phase 1: the frame and the Verdant Herb Valley; phase 2: the Sunken Sword Tomb and the Ancient Battlefield; phase 3: the
Primeval Beast Graveyard, the Cave Abode of a Heavenly Being, the Yellow Springs Hollow and the ambushes at the Seals; phase 4: the
Jade Lake Mirage, the Ruins of a Fallen Holy Land and the Tomb of a Fallen Immortal.)

Sealed worlds the ancients left (`SecretRealm`, `SecretRealms`), each under a **Seal** in its own world: a floor of old paving on the
land's own level, eight pillars round it, and in its middle a gate of dark stone whose keystone is carved with the realm's seal
(`SecretRealmSealBlock`). The Overworld's lie 600 to 2,500 blocks from its spawn, on dry, level land, clear of the sects and at
least 400 blocks from one another; the Netherworld's (the Yellow Springs Hollow's) 160 to 640 blocks from the Ghost Gate; in the
floating worlds (the Jade Firmament, the Great Void, the Immortal Realm) on an island's or a continent's land, never over the void;
each is built the first time the server starts. Each realm has its own biome over its land (its
sky, grass and drifting motes: `SecretRealmBiomeSource`) and its own mist. Right-click its keystone or its gate: when the realm next opens, whom it admits and is meant
for, and who took its Great Inheritance.

- **The cycle**, by the world's clock. Every few years (in-game days: the valley every three) a realm opens. Half a day before (ten
  minutes) it **stirs**: a pillar of light rises from its Seal (a beacon's beam, seen from afar), and everyone in its world strong
  enough to enter is told which way it lies and roughly how far, never where. Its land is made ready meanwhile, a little each tick.
  Then its **gate fills with light** for the first quarter of its time; walk into it to go in. Inside, a row on the HUD counts down.
  Two minutes before the end it **quakes**: the view shakes, thunder rolls, dust falls, the land splits here and there (never under
  anyone). At the end everyone still inside is **cast out beside its Seal** with what they carry.
- **Who may enter**: its **lowest realm** and above, by one's highest path's true realm; **no upper limit**. Only the living (but a
  realm of the dead, the Yellow Springs Hollow, lets the dead in too), in their own bodies (not a projected soul, a possessed body or a
  clone), bearing no one in a sleeve or a small world, and not in a tribulation. Too weak, the gate pushes one back and says why.
- **The law inside.** The law of the world its Seal stands in still holds (`SecretRealms#lawOf`: Realm Suppression in the lower
  realms' realms, for players and cultivators alike), its **qi three times** that world's. The sky presses down: one flies no higher
  than **6 blocks over the ground** unless one stands **two whole realms above the realm it is meant for** (the valley: Nascent Soul
  and up), who fly freely. Space is sealed: no Spatial Tear, no small world's door, no sleeve. One leaves early only by holding up a
  **Departure Jade** for five seconds (a blow breaks its light). Strayed past its edge, or fallen off its land, one is set back on its
  nearest arrival terrace. Logging out inside, one comes back beside its Seal; a server stopped while a realm stood open ends that
  opening. The gamerule **`secretRealms`** stops them all.
- **The dead stay inside.** A body (The bodies of the dead) lies where it fell with all it carried until someone finds it; nothing the
  realm mends takes it up. Finding your own and breaking it open is an advancement.
- **Mended each time it stirs** (`RealmLedger`): whatever anyone or anything changed in it (a visitor's hands, blasts, spells, the
  quake's cracks) is set back as the realm laid it, chunk by chunk, before it opens again.

### The Verdant Herb Valley

From **Qi Refining Late**, meant for **Foundation Building**; every three years, a quarter of an hour inside. A misty valley ringed by
peaks (`HerbValley`, laid by its own generator, `SecretRealmGenerator`, from the world's seed: every world's its own), its works
`HerbValleyWorks`:

- **Its land**: an island at its heart in a still lake; meadows round the lake, where the ruins of an alchemists' sect stand; terraced
  herb gardens climbing its sides behind walls of old stone; grey peaks round its rim, stone pillars crowned with pines standing out of
  them; eight paths of stone steps down from the **arrival terraces** at the rim's foot (one comes in on the least crowded), and three
  brooks falling from terrace to terrace into the lake.
- **Its herbs**: 24 beds on the terraces, Ginseng, Lingzhi and Huangjing of 100 to 1,000 years and more, the rare kinds higher up;
  the Medicine Garden's Spirit Ginseng, Purple Lingzhi and Ochre Huangjing; Spirit Lotus on the lake. A herb left unpicked ages a
  **century for every year** the valley sleeps; one picked grows again by the next opening.
- **Its guardians** (`RealmGuardian`), made of its matter: a **Vine Keeper** of old wood and living vines beside each bed, waking
  when a herb is taken from it; **Bronze Puppets** of green-rusted bronze in the ruins, waking when anyone comes close or their vault is
  forced; the **Elder Keeper** by the heart's bloom. Of Foundation Building's stages; raised as visitors first come near in an opening,
  and a guardian slain stays slain until the next.
- **Its vaults**: sealed storage formations of the ancients' in five of the ruins (the Pill Hall's Mid, the rest Low), forced as any
  stranger's are (Storage formations) by one of their seal's realm; their puppets wake. Pills of old herbs, spirit stones, Spirit- and
  Earth-grade artifacts, technique manuals, jade, and now and then a Departure Jade, **Ancient Essence** (one more stat point, for
  good) or the **Spring of the Ancients** (meditation gathers half as much again for a day).
- **Its killing formations** (`KillingFormationBlock`): qi blades at the Stele Court, fire in the Furnace Court, a weight before the
  bridge that grounds fliers, a fog on the terraces that blinds and turns one about. Their harm is a share of one's own body. Faint to
  the eye; plain under Qi Sense, a ring on the land. Break the formation's eye to undo it (it is set again before the next opening).
- **The remains of earlier visitors**: a few bodies, long bones, with what they carried, about the ruins and terraces.
- **Its event**: some time into each opening the **heart blooms**: a ten-thousand-year Spirit Ginseng flowers on the island for a
  minute, told to everyone inside, and the Elder Keeper wakes; untaken, it withers.
- **The Pill Sage's trials** on the island: defeat the **Gatekeeper** before his hall, a puppet that fights its challenger alone, at
  the challenger's own strength; it kneels, and the hall's barrier lets them in. Then brew a **Foundation Pill of Mid-Grade or better**
  in the master's cauldron (his fire under it, its water kept full; a jade on his altar for the recipe). The first in the world to pass
  both takes the **Great Inheritance**: the **Pill Sage's Cauldron** (its own fire, brews a quarter quicker, half the failures, pills a
  grade better where the herbs allow) and **his Notes** (a whole rank of alchemy). After that, the first to pass each opening takes a
  lesser legacy: a **page of his Notes** (a fifth of a rank) and the Spring of the Ancients.

### The Sunken Sword Tomb

From **Foundation Building Late**, meant for **Core Formation**; every four years, twenty minutes inside. A gorge sunk deep into grey
stone (`SwordTomb`, `SwordTombLand`), its works `SwordTombWorks`:

- **Its land**: a high plateau of grey stone laid in level strata of andesite and tuff; four branch canyons cut down from the **arrival
  ledges** at their heads (old paving, lanterns, a sword set in a stone) by stairs to the gorge's floor, which rings a spire of the same
  rock at the heart. The floor is strewn with the swords of a sect that fell there (`BuriedSwordBlock`: whole ones standing a block and
  a half, broken ones, leaning ones), and the ruins of that sect stand on it between the canyons: its Sword Hall, Forge, Hall of Graves
  and Quarters, each with a vault (the Hall's Mid, the rest Low).
- **Its old swords**: each opening 18 of the floor's swords glint again. Right-click one to draw it: what it kept is yours (a forged
  blade, Spirit grade or now and then Earth; a manual of a sword spell; spirit stones), the sword left broken, and the wraiths about it
  wake.
- **Its guardians**: **Sword Wraiths** (a fallen sword's spirit, hovering over its blade) about the floor and in the ruins, a larger
  one at the Sword Path's foot.
- **Lingering sword intent**: sixteen patches of it on the floor, glinting faintly (plain under Qi Sense). Walk or sneak through and
  it leaves you be; **run, fly or fight** in it and it cuts you (a twentieth of your body, twice as much if you stand well below Core
  Formation, a quarter as much far above it). One whose Sword Intent is lit is spared.
- **Its event**: some time into each opening the **swords wake** for a minute: blades rise from the gorge and fall like rain about
  everyone inside, a glint marking where each lands a moment before (an eighth of your body where one lands).
- **Its trials**: walk the **Sword Path** up the spire's face from its foot to the summit, on foot (its intent bears down harder the
  higher you climb, slows you, cuts now and then and drags fliers down onto its steps; step off it and you begin again). Then the
  **sword's spirit** meets you before the shrine, alone and at your own strength. Bested, the **Sleeping Sword** answers your hand:
  right-click it in its stone. The first in the world takes the **Great Inheritance**: the **Sleeping Sword** (a master's jian of
  Perfect work whose grade follows its bearer's realm: Spirit, Earth from Nascent Soul, Heaven from Four Axis, Immortal from Void
  Shattering; ridden, it saves its grade's share of a sword flight's qi) and the manual of **Sword Intent** (Core Formation: a switch
  on the Abilities tab; every blow you land with a sword is followed by a second cut of lingering intent half as strong, for a little
  qi a second). After that, a lesser legacy each opening: a Fine Earth-grade jian or a sword spell's manual, and spirit stones.

### The Ancient Battlefield

From **Core Formation Late**, meant for **Nascent Soul**; every five years, twenty minutes inside. The red plain an old war was fought
over (`Battlefield`, `BattlefieldLand`), its works `BattlefieldWorks`:

- **Its land**: coarse earth, terracotta and blood-dark red earth in broad patches, soul soil where the dead lie thickest, three rings of
  trenches with earthworks round the **General's hill** at its heart, craters, bones half buried and broken blades driven in; an **arrival camp** at the end of each way in (trampled earth, a banner, a cold brazier);
  war banners and broken palisades all over it; a **general's tent** (a ridge of red cloth, its door toward the hill between two
  banners) on each diagonal between the first trenches, its war chest a sealed vault (the first Mid, the rest Low). A killing
  formation's fog lies across the main way before the hill. Its yin is thick: its ghostly qi is three times the Netherworld's.
- **The fallen**: 24 old soldiers' bones about the plain each opening, each with what it died with (an old blade or spear, a piece of
  armour, spirit stones, now and then a manual of war); a fresh death's body is left as it lies.
- **Its guardians**: **Bone Soldiers** kneeling where they fell about the trenches, the tents and the hill's foot, rising for whoever
  comes close.
- **Its event**: some time into each opening the **dead rise** for a minute and a half: old soldiers claw up out of the earth about
  everyone inside (sixteen at most at once).
- **Its trial**: hold the **General's hill**. Step into the ring of banners on its top and the war drum sounds; **five waves** of
  **Battle Spirits** (soldiers of the old war in light) come up the hill at you, two more each time and stronger, the last led by the
  **General's Spirit**. Out of the ring for three seconds, or fallen, and you have lost it. Held, the **General's tomb** in the hill's
  far side lets you through its barrier: at his bier, the first in the world takes the **Great Inheritance**: the **War General's
  Banner** (held in either hand, your side within 16 blocks strikes harder and is harder to harm: you, your sect's fellows and players,
  and those it calls; raised, it calls **four soldiers of the old army** to fight beside you for 40 seconds, for a fifth of your qi,
  then rests five minutes, kept on the banner) and the manual of **Blood Battle** (Nascent Soul: every blow you land heals you a tenth
  of it, and with more than one foe set on you each one past the first takes a tenth off their blows' harm, at most half; a little qi a
  second). After that, a lesser legacy each opening: a Fine Earth-grade spear or a manual of war, and spirit stones.

### The Primeval Beast Graveyard

From **Core Formation Late**, meant for **Nascent Soul**; every six years, twenty minutes inside. A jungle basin walled by cliffs
(`BeastGraveyard`, `BeastGraveyardLand`), its works `BeastGraveyardWorks`:

- **Its land**: jungle floor in broad patches of grass, podzol, moss and rooted earth, thick with ferns and tall grass; still green
  ponds in its hollows; cliffs of stone in level strata stepping up to a jungle rim. Across its heart the **bones of a primeval
  dragon** in a great curve: its skull open-jawed and hollow (walk in by its jaws), fangs hanging from its snout, horns sweeping back;
  its spine of vertebrae and spikes, ribs arching over the jungle floor, its legs' claws gripping the earth, its tail thinning away.
  Jungle trees great and small off the bones, a hunters' camp at each arrival, two beast tamers' lodges fallen in, each with a vault.
- **Its herbs**: twelve in the dragon's shadow, Spirit Ginseng, Purple Lingzhi, Ochre Huangjing and the commoner kinds, a century
  older for every year it slept.
- **Its beasts**: wild demon beasts of eight kinds gather on its floor and grow past their kind on the dragon's bones (a beast of the
  Graveyard holds the rank it was raised at, beyond its kind's own top), of Nascent Soul's ranks, each kept to its own ground; three
  great ones at Nascent Soul Late about its ribs. They belong to one opening: gone when it closes, or as they load after.
- **Its event**: some time into each opening the **bones roar** for a minute: every beast in it goes wild, swifter and stronger, and
  rushes the nearest visitor.
- **Its trial**: before the skull the **Dragon's Echo** (the dead dragon risen as a shade, made of its own green light) rises for
  whoever challenges it, at their own strength. Bested, it sinks back into its bones and its blood essence gathers in the skull's
  hollow: step in to take it. The first in the world takes the **Primeval Blood Essence**: a demon's blood wakes a realm further (to
  Entering Nirvana at most); a half-blood's own race's blood grows purer, as by blood a realm above its other paths; a human wakes a
  dragon's blood in them and becomes a Dragon half-blood, warned first and drunk only sneaking. After that, a lesser legacy each
  opening: Nascent Soul's dragon blood, a great beast's core and spirit stones.

### The Cave Abode of a Heavenly Being

From **Nascent Soul Late**, meant for **Heavenly Being**; every seven years, twenty-five minutes inside. A lone mountain in a basin of
pines round a still lake (`CaveAbode`, `CaveAbodeLand`), its works `CaveAbodeWorks`:

- **Its land**: the peak rising steep out of a meadow basin, grey stone in level strata, moss on its lower slopes, snow on its crown;
  the lake on the main way before its foot, a paved causeway across it; grey crags round the rim; pines in the basin; a terrace at each
  arrival.
- **The abode**, hollowed out of the mountain in a frame of its own: its gate at the mountain's foot set into the slope (a porch of
  white jade pillars under dark tiles); a tunnel to a long hall of white jade pillars, a **library** on one side (shelves of books,
  lecterns, a High vault of Art Manuals) and a hall of **spirit springs** on the other (a pool lit from beneath that mends
  whoever bathes in it, a Mid vault of the Spring of the Ancients, old pills and now and then an Earth-grade artifact); the **lecture
  hall** with its red pillars and the master's dais; at the heart the **garden court** under a shaft of sky cut down through the peak
  (its pond of spirit lotuses, four beds of rare herbs a thousand years old and more, a Vine Keeper among them); off the garden the
  hall of the five elements, the maze, and behind a trial's barrier the master's chamber. **Bronze Puppets** guard the gate, the
  causeway's far end, the halls and the maze.
- **Its event**: some time into each opening **the master's lecture**, two minutes: the master's voice from his seat on the dais.
  Whoever is in the lecture hall has **The Master's Lecture** on them: meditation gathers **five times** as much. One who sat through
  half a minute of it in meditation keeps an **Insight** after.
- **Its trials**: in the hall of the five elements, light its **five pillars** (`ElementPillarBlock`, right-click) in the order each
  element gives rise to the next, wood, fire, earth, metal, water and round, beginning where one will; they stand in the world's own
  order round their ring. One out of turn strikes its toucher back (an eighth of the body) and all five go dark. All five lit, all who
  lit them pass. Then walk the **maze** (seven cells a side, the world's own, its way to the heart long) to its heart; its walls,
  floor and roof hold against every hand and spell (`CaveAbodeWorks#holds`). Then the **Master's Puppet** (white jade and gold) before
  the chamber meets you at your own strength. Bested, the chamber's barrier lets you through: at the master's altar, the first in the
  world takes the **Great Inheritance**: **his own method** (the Four Axis heaven method of the world's own element) and the
  **Marrow-Washing Fruit** (once in a life, one's physique a grade higher: its talent and its pace that grade's, its gifts and roots
  as they were; an Eternal Reincarnation Body keeps it). After that, a lesser legacy each opening: his Heavenly Being method, spirit
  stones and a Spring of the Ancients.

### The Yellow Springs Hollow

From **Nascent Soul Late**, meant for **Heavenly Being**; every five years, twenty minutes inside. A **realm of the dead**: its Seal
stands in the Netherworld, and it lets the dead in as well as the living; inside, the dead lay hands on things as the living do, its
guardians see and strike them and are struck by them. A drowned city (`SpringsHollow`, `SpringsHollowLand`), its works
`SpringsHollowWorks`:

- **Its land**: murky golden water over the city's sunken streets (mud, gravel and soul sand, broken walls and pillars of black stone
  rising from them, some breaking the water); its islands of soul soil standing out of it, dead bushes and red spider lilies on them,
  joined by **bridges** of black stone lit by soul lanterns; the ruins of its houses on them (two with Mid vaults: Yin Jade, spirit
  stones, the dead's pills, now and then a ghost art's Art Manual, and 15 times in 100 one of the deep foundations, Dao Integration's to
  Entering Nirvana's, with Breathing's manual of its realm: Ghost methods); dark cliffs round it all. At the heart, ringed by the deep water of
  **the Yellow Springs** themselves, the tomb's island: whoever swims the springs is dragged down and withered.
- **Its flowers**: Other Shore Flowers on its islands, older for every year it slept.
- **Its guardians**: **Drowned Shades** (soldiers of the city's garrison risen in the springs' light) before its houses, on its
  bridges and before the tomb; **the Ferryman** at his landing.
- **Its event**: some time into each opening **the lantern night**, two minutes: lanterns of the dead rise from the water, every Other
  Shore Flower blooms **three centuries** older, six more shades rise on the islands' shores, and the Ferryman carries everyone who
  asks.
- **Its trial**: **the Ferryman's judgement** at the end of his jetty (right-click him). The righteous he takes for nothing, the
  neutral for his toll (three Yin Jade, or two Mid spirit stones), the devilish must best him, at their own strength. Judged,
  right-click him again: his boat poles you across in the yellow mist to the tomb's island (ring the bell on the far jetty to be taken
  back). The tomb's door lets the judged by: at the **Ghost King's coffin** the first in the world takes the **Great Inheritance**: his
  own foundation method, the **Six Paths Reincarnation Canon**, and sixteen Yin Jade. After that, a lesser legacy each opening:
  **Yama's Judgement Scripture** and spirit stones.

### The Jade Lake Mirage

From **Four Axis Late**, meant for **Dao Integration**; every eight years, twenty-five minutes inside; its Seal in the **Jade
Firmament**. A still lake of pale jade (`MirageLake`, `MirageLakeLand`), its works `MirageLakeWorks`:

- **Its land**: clear water over a bed of clay and sand, lily pads in the shallows; white isles of calcite and diorite standing out of
  it, grass and white flowers on them; a pale shore and white hills round it all. **Bridges of jade** join the isles to one another and
  to the heart isle (the shortest tree of them), white rails along them; **about a third are false**: their middle span a mirage of
  jade (`MirageBlock`) that stops no foot, so one walks onto it and falls into the lake (never the landing's bridge to the heart).
  Willows hang over the water and blossom trees stand on the isles and the hills.
- **Its mirages**: spirit lotuses by the isles (older for every year it slept), and mirage lotuses among them; two High vaults on the
  isles (spirit stones, now and then an Earth-grade artifact or a Departure Jade), and two **mirage caskets** in their look. Which is
  which is rolled each opening. A mirage dissolves into mist at a touch; under Qi Sense it shimmers, plain for what it is. A rival that
  goes for one gets nothing but mist.
- **Its guardians**: **Mirror Shades** (soldiers of the lake's sect in glassy silver light) on the isles, on the real bridges and before
  the pavilion.
- **Its event**: some time into each opening **the mirror wakes**, a minute: each visitor's reflection rises from the water beside
  them, at **half their strength**, and fights them.
- **Its trial**: the **Mirror Pavilion** on the heart isle, its great mirror (`JadeMirrorBlock`) across its middle in a frame of gold.
  Touch it and **your reflection** steps out (`MirrorReflection`): your rank, your own heaven method and so your spells, your armour and
  your weapon (never a legend's), drawn in your own skin, glassy. Only your blows touch it; it never flees or begs. Best it and the mirror
  is a **door** to you: walk through it to the hall behind (whose walls hold). At its altar the first in the world takes the **Great
  Inheritance**: the **Jade Lake Mirror** (`JadeLakeMirrorItem`: raised, the next three blows or spells that strike you are turned back,
  whole, on whoever struck them, for ten seconds; then it rests a minute) and three Supreme spirit stones. After that, a lesser legacy
  each opening: a Heaven-grade artifact and spirit stones.

### The Ruins of a Fallen Holy Land

From **Sacred Vessel Late**, meant for **Entering Nirvana**; every ten years, half an hour inside; its Seal in the **Great Void**. The
shards of a holy land broken in some war of the ancients, **floating in the void** (`FallenHolyLand`, `FallenHolyLandLand`), its works
`FallenHolyLandWorks`:

- **Its land**: the greatest shard at the heart, four eye shards about it, a shard at each arrival and the broken land's own between,
  each level grass and old white paving on top, its underside a jagged cone of rock torn from the land below, crying obsidian and
  amethyst in its veins. Between them nothing: one who falls is caught and set back at an arrival. Over the void the sky's hold counts
  from the shards' level (`SecretRealm#holdFloor`), so one held low still crosses between them.
- **The void currents**: two between each pair of shards joined (there and back): step into one and it **carries you** to its far end.
- **Its guardians**: **the holy land's remnants** (in armour of white jade laced with gold) on the shards, before the ancestral hall,
  and one by each formation eye. Two broken halls keep High vaults (Supreme spirit stones, now and then an immortal one or a
  Heaven-grade artifact).
- **Its event**: some time into each opening **the void tide**, a minute: the currents surge, and whoever stands near a shard's edge is
  flung off it.
- **Its trial**: **the ancestral formation**. The ancestral hall on the heart shard stands under it, its walls holding against every hand
  and spell, its door barred. Its **four eyes** (`FormationEyeBlock`) stand on the eye shards, each kept by a guard: while a guard stands
  near its eye nothing touches the eye; the guard down, a hand breaks it. **All four broken, the formation falls** for the rest of the
  opening and the hall stands open to everyone (the realm sets them whole before it next opens). At its ancestral altar the first in
  the world takes the **Great Inheritance**: the **Ancestral Sword of the Fallen Holy Land**, a flying sword of **Heaven grade and
  Perfect quality**, and four Supreme spirit stones. After that, a lesser legacy each opening.

### The Tomb of a Fallen Immortal

From **Entering Nirvana Late**, meant for **True Immortal**; every twelve years, half an hour inside; its Seal in the **Immortal
Realm**. A fallen immortal's palace on a **floating base** over a sea of golden cloud (`ImmortalTomb`, `ImmortalTombLand`), its works
`ImmortalTombWorks`:

- **Its land**: a broad rounded square of white stone, its top pale grass gone yellow with decay, dead bushes in its bare patches, its
  underside a great dome of rock hung over the void; islets broken from it float about it.
- **The palace**: in the middle **the court**, paved and cracked, a withered tree at its heart; round it **eight halls, one for each Law**
  (`ImmortalTombWorks#lawOf`), each door sealed by its Law (`LawSealBlock`: solid but to one who holds that Law, tinted its colour), its
  Law's stele within and a vault of **that Law's Dao Fragments** and immortal spirit stones; beyond the court, up its steps, **the
  sanctum**; behind the court, his gate. Its walls hold: it is gone into by its doors.
- **Its guardians**: **decayed celestial guards** (gold gone dull and green with old bronze) before the halls, about the court and on
  the sanctum's steps; **the immortal's decayed spirit** before the sanctum's door.
- **Its event**: some time into each opening **the Five Decays spread**, a minute: everyone's blows and armour weaken as the decays'
  signs weaken an immortal (`ModEffects.DECAYING`).
- **Its trial**: the sanctum's door lets by one who **holds three Laws** (it feels them as one comes to it), or one who **bests his
  decayed spirit**, at their own strength. At his coffin the first in the world takes the **Great Inheritance**: his **glaive**, of
  **Immortal grade and Perfect quality**, and **Dao Fragments of three Laws**. After that, a lesser legacy each opening: a Dao Fragment
  and immortal spirit stones.

### Those who come for it

`SecretRealmRivals`. As a realm stirs its roll is made: the sects of its world nearest its Seal (three at most, within 3,000 blocks)
send two to four disciples each, of its ranks (its lowest to a realm past what it is meant for), and rogues of either path fill it out,
16 at most. While it stirs they camp round its Seal, seen whenever someone is near; as it opens they go in. Inside they are raised as
the first player comes in, as far in as they would have got by then (`RealmWorks#rivalStart`). They take what lies about (the
Valley's herbs, the Tomb's old swords, the fallen's things on the Battlefield: the guardians near wake), force the vaults their realm
can, and later go at the realm's own trials, a step at a time (`RealmWorks#rivalTrial`): the Gatekeeper and the cauldron; the Sword
Path walked on foot, the sword's spirit and the Sleeping Sword; the General's hill held against its waves (they may hold it as a player
does) and his tomb; the dragon's echo and the skull's hollow; the Cave Abode's pillars lit in their order, its maze walked cell by cell,
its puppet and the master's altar; the Ferryman's judgement, his boat and the Ghost King's coffin; their own reflections in the
Mirage's mirror (bested or not, by their strength) and its altar; the formation's eyes (their guards first), the ancestral hall; the
fallen immortal's spirit and his coffin. So they may take the inheritance.
The righteous and the devilish fight as anywhere; one of the devilish goes for anyone near it **badly hurt**; a sect's disciples stand
with that sect's own, players among them, and the realm's sky holds them low as everyone. Unseen (no player went in), the opening goes
on in its tales: a few of them die there, now and then one takes a legacy. Cast out, they linger at the Seal and go their way once
nobody watches; one who took the Great Inheritance stays in the world as a rogue, carrying it.

**Lying in wait.** As a realm quakes, the strongest two of the devilish still inside (not an heir) slip out early with what they took,
to wait at its Seal (raised there in the shadows round its floor when anyone is near). Whoever is cast out carrying more than they took
in is their prey: they come for them, and wait two minutes after the realm shuts before going their way.

### Ties

- **Rumours** tell of a realm stirring (which way, how far), of those who fell in it, and of who took its inheritance.
- **The mission board**: while a realm near the sect stirs or stands open, a posting for two Spirit Ginseng of 300 years or more
  (twice a Hard gathering's pay); the exchange sells Departure Jade to Inner Disciples and up.
- **The Codex**: a chapter of its own (Secret Realms, the Verdant Herb Valley, the Sunken Sword Tomb, the Ancient Battlefield, the
  Primeval Beast Graveyard, the Cave Abode, the Yellow Springs Hollow, the Jade Lake Mirage, the Ruins of a Fallen Holy Land, the Tomb
  of a Fallen Immortal; Sword Intent and Blood Battle under Abilities, Marrow Washing
  under Treasures and Alchemy, the Primeval Blood Essence under Beasts and Bloodlines); the Map of the Worlds marks them beside the
  Overworld. **Advancements** (Worlds Beyond): into one, out alive with more than one took in, one's own body found again, the
  inheritance taken.
- **`/secretrealm info [realm]`**; an operator's **`stir`**, **`open`**, **`close`**, **`go`** (into it, as through its gate) and
  **`seal`** (to its Seal).

## Shader packs (Iris)

The mod runs with Iris shader packs (checked with Iris 1.7.6, Sodium 0.5.13 and Complementary Reimagined r5.9.3 at its
highest settings). Iris is never required: everything below is looked up by name and does nothing without it.

- **The realms' skies.** A pack draws the sky with its own programs and keeps nothing a realm's sky renderer draws, so in
  space, the Netherworld, the Soul River and the Inner Realm the realm's own sky is drawn again into a layer of its own at the
  end of the world's drawing and laid over the pack's finished frame wherever the world's depth shows open sky (`SkyLayer`,
  core shader `sky_layer`): space keeps its nebulae, stars, suns and planets, the Netherworld its ghost fires and aurora. The
  land stays the pack's, lit its way; Qi Sense greys the sky as before, and the senses' layer (souls, ghosts, motes) still goes
  on top. The Spatial Gap keeps the pack's own sky (its haze and stars, with the gap's storms in it): its own near-black void
  looked bare laid over a pack.
- **The Netherworld's light.** A pack gives a dimension it doesn't know its Overworld programs (Complementary:
  `dimension.world0=*`), an Overworld night of moonlight and clouds; the Netherworld is named the Nether to Iris instead
  (`compat/mixin/IrisDimensionMixin`, its own optional mixin config `defying-the-heavens.iris.mixins.json`, applied only with
  Iris), so it is lit as the Nether, by the fog's dark teal.
- **The Upper Realm** keeps the pack's sky (its sun, clouds, shadows and day), which a pack paints from the sky's colour alone;
  while a pack is on, that colour is turned toward the jade the realm's own sky shows (`compat/ShaderPacks#skyColour`).
- **A tribulation's storm and bolts** look as they do without a pack (2026-11-22).
  - **What went wrong.** The pack drew the storm through its glowing-eyes program, which Iris blends added onto whatever is behind
    it, so the dark cells came out as pale, see-through boxes against a bright sky. It took a bolt for no lightning of its own and
    drew it as a faint pane before its clouds and water: the water and clouds behind a bolt were cut away, and the bolt cast a long
    shadow on the ground.
  - **How they're drawn now.** While a pack is on, the storm's and the bolts' renderers only note what they would draw, and nothing
    in the pack's shadow pass, so neither casts a shadow. At the end of the world's drawing they're drawn with the game's own shaders
    into a layer of their own that holds the world's depth (hills, trees, water in front and the hand still hide them), and laid over
    the pack's finished frame (`TribulationLayer`, core shader `tribulation_layer`).
  - **The overcast.** Near a storm, the open sky (with the pack's own sunlit clouds and the sun's glare) is pulled 70% of the way to
    the grey the sky has without a pack. The ground keeps the pack's light.
  - **What the pack doesn't touch.** Its own fog, bloom and grading don't reach the storm and the bolts.
- **A ghost's own hand** in first person is drawn as a flat cyan glow (the pack discards the soul shader's draw in its hand
  pass); ghosts and souls in the world are drawn as ever.
- Planet surfaces in the Astral Realm keep the pack's own sky, day and night.

## JEI and the other mods of a modpack (2026-11-13)

Checked against the user's CurseForge instance "Xiao 2" (JEI 15.56, Jade 11.13, Iris 1.7.6, Sodium 0.5.13, Entity Culling 1.11.3,
Mouse Tweaks 2.26, Essential, AppleSkin, Controlling, Searchables, Terralith). None is required: each is used only when installed.

- **JEI beside the mod's screens.** The Heaven Altar's, a storage formation's and a seized body's screens are laid out in the Hall's
  frame (`HallFrame`: the mockups' size at every GUI scale), and JEI draws its list from Fabric's after-render event, which came after
  the frame was left: laid out in the frame's pixels and drawn in the GUI's, it landed over the screen or not at all, and hovering,
  clicking and R/U missed. Now a framed screen's before- and after-render events are wrapped in the frame (event phases,
  `HallFrame#frameEvents`), the mouse they are told of is the frame's (`HallFrameGameRendererMixin`: the first GUI size the game's
  render reads), and so is JEI's own reading of it (`compat/jei/mixin/JeiMouseUtilMixin`, its own optional mixin config
  `defying-the-heavens.jei.mixins.json`, applied only with JEI). Another mod's words over a framed screen keep their shadow
  (`HallFrame#flat`). The altar's screen, 300 of the frame's 427 across on a 16:9 window, left JEI room for two columns centred: with
  a recipe viewer installed it steps left (never nearer the edge than 8) until the list has five, as a storage formation's has; a wider
  window keeps it centred (`HeavenAltarScreen#init`). JEI's two bookmark buttons, laid out from the altar's left edge alone at their
  own size, then sit over the altar's empty bottom-left corner (three columns would leave them room).
- **JEI's pages for the crafts** (`client/compat/jei/DthJeiPlugin`, the `jei_mod_plugin` entrypoint). JEI finds the 43 crafting-table
  recipes by itself; the plugin adds what it can't:
  - **Alchemy Cauldron**: every brew, its ingredients and how many, the rarer herbs that stand in (Purple Lingzhi, Ochre Huangjing),
    the time over the fire and the rank of Alchemy from which it never fails; an aged ingredient says its years set the pill's grade.
  - **Artifact Forge**: all 55 workings with the demon core (the grade's realm or above; a weapon of an element, that element's) or
    the element's token they want, the time, the qi drawn each second and the rank of Forging; and the 31 refinings of a natal
    treasure (the blade and the next grade's materials of its kind).
  - **Talismans**: the 13 patterns, the brush, paper, cinnabar and the pattern's extras, the share of one's qi and the rank.
  - Over each page's arrow, how its station is worked. The cauldron, the forge, the brush and the paper are each page's stations.
  - The clothing's two special recipes (dyeing, raising a grade: `ClothingRecipes`) by example in JEI's crafting pages, 76 of them,
    where JEI's button lays them in the grid (`ClothingRecipes#dyeIngredients`, `#upgradeIngredients`: one list for the grid's
    matching and the examples).
- **The bauble panel** beside the inventory is kept clear of JEI's bookmarks (`BaublePanel#shownArea`).
- **Entity Culling** skips drawing an entity whose box it can't see, and stops its ticking on the client. A spell's missile reaches
  far past its box (a meteor's trail, a falling mountain): it is never culled now (`noCulling`, which Entity Culling reads), as the
  spell fields, constructs, blocks and the spatial tear already were; a qi-ink seal's lines and a legend stone's sword are drawn
  whatever their own block (`shouldRenderOffScreen`). The colossus, the primordial beasts, the vestiges and the tribulation clouds
  already give it their whole size.
- **Mouse Tweaks** doesn't clash: the storage formation's grid is drawn, not made of slots, so the wheel only scrolls it; in the
  framed screens it gets the frame's mouse like everything else.
- **Building**: JEI's jar is in `libs/` (`modCompileOnly files(...)`, `jei_version` in gradle.properties), so no download is needed.

## Spells as strong as their casters (2026-11-15)

The user's ask: "make it so that damage scales with realm so that heavenly lords can use lower tier spells and still do damage to true
immortals with them ... balance it so low tier spells arent always good and there is still a need for high tier spells", and "make it so
even true immortals have ZERO cooldown for the basic ones, with heavenly lords have ZERO cooldown for the later spells". Before it a
spell struck as hard whoever cast it, while bodies doubled with every realm past True Immortal: a Heavenly Lord's greatest spell took a
hundredth of another's health, which mends whole in 30 seconds, so the immortals could hardly kill each other with spells.

- **Harm.** Every spell (the elements', the ghost path's, both paths'; a player's or a cultivator's) strikes **the square root of how much
  mightier its caster stands than the spell** as hard (`Spell#harmFor`, `Spells#harm`). Might is a rank's blow, its realm's at its stage
  and the bare hand's one (`Spell#might`); a player's by its highest qi path as the land and any pressure let it wield it, a cultivator's
  by its realm as the land holds it. Cast at its own realm and stage, a spell strikes as it always did; never weaker.
  - A Heavenly Lord Early: True Immortal spells x7.3 (x8.3 at Grand Perfection), Entering Nirvana x23, Four Axis x135, Flame Bolt x826.
    Three or four Four Axis spells or about fifteen Flame Bolts kill a True Immortal; about fifteen True Immortal spells another
    Heavenly Lord.
  - A True Immortal: Flame Bolt x103 (one kills a Four Axis), Heavenly Being spells x24, Entering Nirvana x2.9. A Four Axis: Flame Bolt
    x5.8.
  - Why the great spells stay needed: a spell's harm is made to its own realm's might, so against one's peers a spell loses some 30%
    for each realm it lies below one, and an immortal's spells below True Immortal two thirds at once (that realm's leap is tenfold).
    A Heavenly Lord's True Immortal spell is about three times its Entering Nirvana one and twenty times its Four Axis one, and a
    body mends whole in 30 s: against a peer only the greatest spells outpace it.
  - Where it reaches: every strike of a spell (`HeavenSpells#strike`, `GhostSpells#strike`, `HeavenDemonSpells#strike`), the dead's arts
    (`Spells`), a summoned golem's or titan's blows (`EarthGolem`), Flame Fist's and Vajra Body's thorns (`SpellAuras`). Not the fire,
    frost, drowning or falls a spell leaves to the world (Solar Field's burning, a Water Prison's drowning: as fire and water do), nor a
    Law domain's harm (it already goes by its owner's blow), talismans or weapons.
- **Cooldowns.** Still half as long for each realm above a spell, a stage at a time, never under a second while there is any; and **six
  realms above a spell, none at all** (`Spell#COOLDOWN_GONE_REALMS`, `#cooldownGone`): ready again the next tick. A True Immortal
  casts every spell up to Nascent Soul's at will, Heavenly Being's from its Mid and Late stages; then each realm frees the next realm's
  (Earth Immortal Four Axis's, Heaven Immortal Dao Integration's, Golden Immortal Void Shattering's, Taiyi Sacred Vessel's, Profound
  Sovereign Entering Nirvana's) and a Heavenly Lord every spell there is, True Immortal's from its Mid and Late stages. Cultivators go
  the same way. **My call:** Phoenix Nirvana (a death undone) and the Wheel of Samsara (made whole) keep their wait however high one
  stands, to their floor (`Spell#keepsItsWait`): with none they would be cast again the moment they had saved one.
- **The cast key casts once a press** (`DefyingTheHeavensClient#castLetGo`): a key held down repeats its press some thirty times a second,
  and with no cooldown a True Immortal spell would go off every tick. Press again to cast again; the spell wheel's right click is as
  before. A second cast in the same tick is let fall without a word.
- **The Spells tab** shows "no cooldown" for those, and each known spell's "strikes xN as hard" as you stand: only for the spells that
  strike, not the 30 wards, mendings, ways of moving and works on the land (`Spell#harms`).
- Tests: `SpellMightGameTests` (the numbers above, the waits, a True Immortal cultivator's Flame Bolt on a creature, the next-tick cast),
  `SpellCooldownGameTests` (the top now none at all).

## The soul after death (2026-11-16)

The user's ask: "if u are past nascent soul and you die not in the netherworld you should be able to fly around as a nascent soul and be
able to possess someone to not get sent to the netherworld as fast ... you should feel the 'pull of the netherworld' (a timer). possessing
someone or something just extends it (make sure it cant be infinitely extended). the higher your ghost cultivation path the longer you can
resist the pull." (`Lingering`)

- **Who.** While `netherworldAfterDeath` is on: one whose heaven, ghost or Demon path stands at Nascent Soul Early or above, dying anywhere
  but the Netherworld, its passages (the Soul River, the Spatial Gap, a Void Breach, the Immortal Gate's climb) and the Inner Realm, of
  anything but what takes the soul with the body: a tribulation's strike or the Five Decays' judgement, the Chief Judge's gaze, old age, a
  soul scattered, severed or seized, the Chaos storm (`Lingering#mayLinger`, `#destroysTheSoul`; a core detonated leaves the nascent soul
  to flee). A clone's death is the clone's. Mortals and everyone below Nascent Soul go down to the Gate as before.
- **Rising.** After the death screen you rise where your body lies (the body keeps your things, as ever) as your **nascent soul**, drawn
  in a soul's violet: one of the dead (you fly freely and touch nothing, seen only by those who see souls: a Nascent Soul with Qi Sense
  open, a Heavenly Being and up, a Ghost Eye), with no Ghost King's crown or hands while you linger.
- **Anyone can strike it.** Every blow that finds it lands whole, a mortal's too, seeing it or not, and arrows and spells' bolts find
  it where they pass through the dead (`SoulProjectileMixin`, `SpellProjectile#canHitEntity`); the world's own (a fall, fire, a blast)
  passes through it as through the dead. Hostile cultivators of Nascent Soul and up may hunt it (`CultivatorNpc#canAttack`). Struck
  down, it is torn away and reforms at the Gate as the dead do.
- **Possessing.** Right-click a person (a player or a cultivator) at least a realm below your highest path, or a body of the dead (your
  own too), or use Ghostly Possession: free of ghostly qi, no upkeep; in it you are that body, as any possessor is. A lingering soul's
  right-click is for this alone (no talk from a few steps off). It can't project a soul: it is one.
- **The pull**, a HUD bar ("Netherworld's Pull", with the time left): **90 s and 6 s more for each stage of your ghost path**. The dead
  are taught Netherworld Breathing as they rise if they have no ghost foundation, so a heaven path Nascent Soul has 96 s, a Nascent Soul
  Early ghost path 168 s, a Heavenly Lord Grand Perfection one 498 s. **In a body it fills at a third of its pace**: three times as long,
  never for good. You're told in its last quarter. Full, it tears you out of any body (given back where it stands) and takes you down to
  the Ghost Gate, one of the dead as any death leaves one (a Ghost King crowned there). Logging out, it takes you: you reform at the Gate
  on your return (a crash too).
- **My call, the ghost path alone** (`Lingering#pureGhost`: its ghost path begun, no heaven scripture or heaven method from a manual, no
  Demon Path): it is half the Netherworld's already, so at any realm it rises as a **ghost** (the dead's cyan and protection: only what
  reaches the dead harms it; a Ghost King keeps its crown and its hands), and its pull lasts **twice** as long.
- Code: `Lingering`, `NetherworldState` (Lingering and Pull, saved), `GhostSystem#onDeath`/`#onRespawn`, `GhostPossession` (free for a
  lingering soul), client `NetherworldHud`, `ClientGhosts` (the soul bit of `GHOST`, the violet edge of the screen), `SoulRenderer`.

### Two fixes with it

- **A right-click in a possessed body** (the user's report: "During possession (ghost and human) if u right click to interact it attempts
  to interact with the person your are possessing"): talking from a few steps off (`TalkReach`) found the body one was in, set aside and
  standing where one stands, at once, and spent every right-click on it ("doesn't seem to hear you"), so no block or item was ever used.
  It now takes only what the crosshair could pick (`CultivatorNpc#isPickable`), and the server refuses such a talk too (`TalkSystem#request`).
- **"Still warm"** (the user's report: "Gate guardians in the netherworld and meng po describe me as 'still warm' even when I'm very
  dead"): the dead spoke to a dead mortal (no qi: the "mortal" rung) with their lines for a living mortal visitor. They now have their own
  words for the dead (`NpcLines#lineTo`, the `*.ghost_dead` lines: greetings, questions, passing remarks) and call a dead mortal "little
  shade" (`NpcAddress`).
- Tests: `LingeringGameTests` (who lingers, the pull's length, a real death risen as a soul and taken down, a body holding the pull back but
  not for good, blows and the hunt, struck down and logging out, the dead's words to the dead).

## Methods from manuals (2026-11-16)

The user's asks: "remove all method jade slips from the game entirely and have all methods come from method manuals, and replace technique
manuals with technique jade slips"; "end cities and all the other stuff to have loot from the mod in it, and village chests to have stuff
like low-grade spirit stones"; "Steles should instead now tell you what method they give you upon right clicking them (also what path that
method belongs to and the realms it cultivates and stuff) and provide you with a method to cultivate from one of the method manuals"; "the
method that steles have should be random"; "arts can still be found from art manuals"; "being born with certain physiques limits what
methods you can cultivate and what arts you can learn"; "you dont need to be drawing in from that path for steles to work. change the
meditation time from 15 seconds to 7 seconds"; and "get rid of the whole layer system besides laws ... (i want you to learn spells
immediately upon using the arts manual)".

- **No method jade slips.** The Jade Slip and the Ghost Jade Slip are made nowhere now: no loot table, trade, drop or teacher gives one.
  One left in an old world turns into the Art Manual of its scripture or foundation the moment it is carried or read (`JadeSlipItem`,
  `GhostJadeSlipItem`).
- **Every method from its Method Manual.** Qi Circulation and Netherworld Breathing are Method Manuals now, one a realm, like every other
  method; the scriptures and the ghost foundations carry none of their volumes. Where they are: every sect library but the body sects'
  and the beasts' keeps a Qi Circulation volume of its world's realms (Qi Refining to Heavenly Being below, the lower volumes the likelier,
  Core Formation to Sacred Vessel in the Jade Firmament, Heavenly Being to Entering Nirvana in the Great Void's Holy Lands, Entering
  Nirvana to True Immortal in the Immortal Realm's sects: `MethodManualItem#circulation`); cultivators sell and drop one beside their scripture (rolled apart), ghost elders
  and kings Breathing's beside their foundation; the Celestial Court, the cave abodes and the Yellow Springs Hollow keep them; any cultivator
  teaches the basics (Qi Circulation's first volume and a Qi Refining scripture), a teacher the Qi Circulation it breathes by to its
  scripture's realm, a ghost Breathing to its foundation's; death teaches every soul Breathing's first volume. Bloodline Purification, Body
  Tempering, the Four Axes and Thunder Tempering stay as they were (`CultivationMethod#fromManual`).
- **Art Manuals** (the item that was the Technique Manual): a heaven scripture, a ghost foundation or art, or one art. A scripture's or a
  foundation's teaches it whole at once, every art with it, **each wielded once its path reaches the stage it stands at** (the heaven
  path's realm for a scripture's, the ghost path's for a foundation's: the Methods tab says where each opens; "New arts to wield" in the
  chat as they do). A scripture keeps its element's passive (for roots of its element: since 2026-11-23 it no longer quickens Qi
  Circulation, the roots set the pace: Roots govern the elements).
- **No layers but the Laws'.** A scripture or foundation known is understood as far as its path stands, at once (`HeavenState#layer`,
  `NetherworldState#layer`): nothing settles, nothing to meditate in, and a fall leaves it as far as the stage fallen to. The Methods tab
  shows each one's arts (all of them, or how many and the next with its stage) instead of layers and bars; the ghost foundations have no
  Practise button any more (nothing of theirs is practised). Soul River Feast's and the Yellow Springs' "memory" now takes a quarter of the
  ghost path's stage instead of a layer.
- **Technique Jade Slips** (`TechniqueSlipItem`): Clone, Universe in a Sleeve, Sword Intent and Blood Battle come on jade slips; an old
  Technique Manual of one turns into its slip; the Inscription Brush writes a technique out on a slip, an art on an Art Manual.
- **Steles** (`SteleTeachings`). A Dao Stele and a Method Stele alike hold one method: any a manual holds, of any path, whose volumes span
  the stele's realm (its carving's: a Dao Stele's scripture's realm, a Method Stele's foundation's, the fire's and the steps' Qi
  Refining's; a Four Axis carving teaches Heavenly Being's volumes; a True Immortal one stays sealed), drawn by the stele's place and the
  world's seed, so it never changes. **Right-click**: its method and path, its volumes, what it is, and whether you can take it (or why not).
  **Meditate within 4 blocks for 7 seconds, whichever qi you draw in**, and its volumes up to the stele's realm are yours. Practising its
  method within 8 blocks, a quarter faster. The dead's rumours of a Method Stele name the method it holds.
- **The deep ghost foundations** (Dao Integration's to Entering Nirvana's), which the Nine Nether Peaks' steles taught until steles held
  methods, keep to the **Yellow Springs Hollow's vaults** (the user's pick, the same evening): each vault, sealed anew at every opening,
  keeps one 15 times in 100 (Dao Integration's 6, Void Shattering's 4, Sacred Vessel's 3, Entering Nirvana's 2), with Netherworld
  Breathing's manual written to its realm (`SpringsHollowWorks#deepFoundation`; test `ManualsGameTests#theDeepGhostFoundationsKeepToTheHollowsVaults`).
- **The lower libraries to Heavenly Being** (the user, later the same evening: "in lower realm the qi circulation manual should up to
  heavenly being no?", then "Yes, both"). The lower realms run to Heavenly Being, but their sects' chests wrote Method Manuals only to Core
  Formation (as their libraries' scriptures stop there), so no lower library held a Nascent Soul or Heavenly Being volume. Now
  (`MethodManualItem.World.LOWER`): a lower library's Qi Circulation volume is Qi Refining's to Heavenly Being's, the lower of two draws (of a
  hundred: Qi Refining's 36, Foundation Building's 28, Core Formation's 20, Nascent Soul's 12, Heavenly Being's 4); the methods a lower sect,
  a body sect or a demon clan keeps (`#kept`, `#keptBody`) are written to any of their realms to Heavenly Being, and the ways that begin at
  Nascent Soul or Heavenly Being (Heart Demon Tempering, the clone's seclusion, the Yellow Springs, a life borrowed, the ancestors' bones,
  the Judgement Hall's errand) are kept below now too. The Upper Realm's stay Core Formation to Sacred Vessel; the scriptures in the
  libraries are as they were. Tests: `ManualsGameTests`, `MethodsPhaseTwoGameTests#sectsKeepTheManualsOfTheirKind`,
  `MethodsPhaseFourGameTests#eachWorldKeepsItsOwnRealmsWays`.
- **The Great Void's to Entering Nirvana** (the user, the same evening: "also make it so up to entering nirvana method manuals spawn in
  the great void", then "remember not all methods go all the way to true immortal or whatever, some are only for certain realms"). Its
  sects, the Holy Lands and the Demon Palaces, kept Method Manuals before, but written as the Upper Realm's are, Core Formation to Sacred
  Vessel, so no manual held a volume past Sacred Vessel of the ways that run on (Five Elements Cycling and Clone Seclusion to Entering
  Nirvana; Incense and Faith, Spirit Beast Bond, Ancestral Incense and Court of the Dead to True Immortal): their Entering Nirvana volumes
  came from a rare stele alone. Now (`MethodManualItem.World.GREAT_VOID`): a Holy Land library's Qi Circulation volume is Heavenly Being's
  to Entering Nirvana's, the lower of two draws (of a hundred: Heavenly Being's 56, Dao Integration's 19, Void Shattering's 14, Sacred
  Vessel's 8, Entering Nirvana's 3); the methods a Holy Land or a Demon Palace keeps are written to any of their realms from Heavenly Being
  to Entering Nirvana, **each within its own** (Turtle Breath's never past Sacred Vessel, Corpse Yin Refining's at Heavenly Being, its
  last); the ways that begin at Entering Nirvana (Nirvana Rebirth, Soul Furnace Refining, Bloodline Nirvana) are kept there too; the ways
  that end before Heavenly Being (Heart Demon Tempering, Haunting, Weighted Training, Beast Blood Bathing, Territorial Dominion) are kept
  there no more. Nothing past Entering Nirvana there (True Immortal's: the next). Tests: the same three.
- **The Immortal Realm's to True Immortal** (the user, 2026-11-17, to my proposal for the True Immortal volumes nobody kept: "Also the
  Court sales"). The Immortal Realm's island sects wrote the Upper Realm's manuals before, Core Formation to Sacred Vessel. Now
  (`MethodManualItem.World.IMMORTAL`): their libraries' Qi Circulation volume is Entering Nirvana's 3 times in 4, True Immortal's 1 in 4;
  they keep only the ways with an Entering Nirvana or a True Immortal volume, each written within its own realms (righteous: Five Elements
  Cycling, Clone Seclusion, Incense and Faith, Spirit Beast Bond, Nirvana Rebirth, Immortal Essence Refining; neutral: Five Elements
  Cycling, Clone Seclusion, Spirit Beast Bond, Ancestral Incense; devilish: Court of the Dead, Ancestral Incense, Soul Furnace Refining,
  Ten Thousand Ghosts Union). And the Celestial Court's Quartermaster sells Captains one way's True Immortal Method Manual a day, for 20
  tokens like Qi Circulation's: Incense and Faith, Spirit Beast Bond, Ancestral Incense and Court of the Dead in turn
  (`CelestialCourt#TRUE_IMMORTAL_WAYS`). True Immortal's volumes stay the Immortal Realm's alone (`Realm#taughtInTheWorld`), and every way's
  deepest volume is now kept somewhere (`MethodsPhaseFourGameTests#eachWorldKeepsItsOwnRealmsWays` checks both, with the Court's turns).
  No method has a volume past True Immortal: from Earth Immortal to Heavenly Lord the Laws carry the four orthodox ways (Qi Circulation,
  Netherworld Breathing, Bloodline Purification, Body Tempering: `CultivationMethod#spans`), and every other way stops at True Immortal.
- **Bodies born against methods** (`Physique#bars`, `CultivationMethods#barredBy`; a manual, a stele or a teacher refuses and says why):

  | Body | Can't take |
  | --- | --- |
  | True Element Root, Three Elements Roots | Five Elements Cycling |
  | Heaven Sacred Body | Corpse Yin Refining, Haunting, Soul River Feast, Rift Haunting, Soul Furnace Refining, Ten Thousand Ghosts Union, Borrowed Life |
  | Blood Demon Body, Soul-Devouring Body | Heaven-Petitioning Rites, Incense and Faith, Judgement Hall Service |
  | Heaven-Defying Body | Heaven-Petitioning Rites, Incense and Faith |
  | Nine Yang Body | Corpse Yin Refining, Yellow Springs Immersion, Soul Furnace Refining |
  | Ghost Devil Body | Heaven-Petitioning Rites |
  | Shattered Meridians | every qi method and art (a mortal's meridians, as before) |

  The arts: element roots take only their elements' scriptures, as before. A Myriad Form Body's forms bar as their own bodies do.
- **The vanilla world's chests** (`VanillaLoot`, Fabric's loot table events, the vanilla tables only):

  | Where | The mod's goods | Writings |
  | --- | --- | --- |
  | Villages' houses and shops | 6 in 10: low-grade spirit stones, young ginseng, a low Qi Gathering Pill | none |
  | Dungeons, mineshafts, desert and jungle temples, shipwrecks, ruined portals, outposts, igloos, buried treasure, ocean ruins | low and mid stones, herbs, Qi Gathering and Cultivation Pills | a third: a Method Manual or an Art Manual of Qi Refining to Foundation Building |
  | Strongholds, woodland mansions, ancient cities, bastions, Nether fortresses | mid and high stones, older herbs, Foundation and Core Pills | nearly half: Core Formation to Nascent Soul |
  | End cities | high stones, the oldest herbs, Core Pills | most: Nascent Soul to Heavenly Being; a quarter a Technique Jade Slip |

  A Method Manual's method is any a manual holds, of any path, written to one of those realms its volumes span; an Art Manual a scripture or
  a ghost art of them.
- **Old worlds.** Saved before (no `ManualsModel` in the record): Qi Circulation's volumes reach as far as the deepest scripture known did,
  Breathing's as far as the deepest foundation's (`PlayerCultivation#keepOrthodoxReach`), so nobody loses a realm's gathering.
- **My calls** (to confirm): the scriptures and ghost foundations themselves are the "arts" the Art Manuals hold; arts are learned at once but
  wielded from their stage, as every art always was; a stele of the method practised near gives the old x1.25; a Four Axis carving
  teaches Heavenly Being's volumes; the stele's random method is any path's (a Demon Path one wants a demon core, a Body Path one the Body
  Path begun; Netherworld Breathing, like a ghost foundation, begins the ghost path, the ghost path's other ways don't, as before); the old
  jade slips convert rather than vanish.
- Code: `SteleTeachings`, `CultivationMethods` (`teach`, `barredBy`, `refusal`), `MethodManualItem`, `TechniqueManualItem` (the Art
  Manual), `TechniqueSlipItem`, `JadeSlipItem`/`GhostJadeSlipItem` (conversion), `VanillaLoot`, `HeavenState`/`NetherworldState` (layers
  from the path), `MeditationManager#readSteles`, client `CultivationScreen` (the Methods tab's arts lines), the loot tables.
- Tests: `ManualsGameTests` (a stele's method fixed by its place and random between places, learned in seven seconds on the heavens' qi, an
  Art Manual teaching a whole scripture with its arts by the realm, Qi Circulation and Breathing from their manuals, the bodies' bars, old
  worlds' volumes kept, the Soul River's memory, the vanilla chests, no slip in any table), and the method tests rewritten for it.

## The bug sweep of 2026-11-18

The user's ask: "do a huge bug sweep of the whole mod and a check of all grammar and punctuation of sentences and check all screens and
stuff". Every line of English (the lang file and the Codex) was read through, every screen opened in game and looked at, and the newest
code read again. It put right:

- **Words.** The spirit stones are Low-, Mid-, High-, Supreme- and Immortal-Grade Spirit Stones, as the pills, storage formations and the
  Codex have them (a storage formation's screen says "Mid-Grade Storage Formation" too, and the Jade Lake's mirage vault mimics the
  "High-Grade" one). Techniques are learned from their jade slips, not "manuals". The journal's demon blood entries are in the first person
  like the rest. About thirty slips of grammar and punctuation besides (a missing space, "a Fine one one", "which feels" of a person, "a
  working in progress", nested brackets, a sentence with no full stop, the spear's reach by grade).
- **Screens.** The Formation Core's how-to hint was cut off after "Only Qi Sense": its lines sit higher, the hint is drawn whole or not at
  all (then shown on hovering the Qi Veins line), and an empty store "is dry" rather than "runs dry in 0 s". The Command Seal's disabled
  Offer button fits ("Offer (no one near)"), and its scores line hides the scores one's Puppetry can't read yet, as the board does. The
  journal heads one's own entries "Day 11: A method of cultivation" (it said "Day 11, from Of the ghost path"). A live puppet's board says
  "It stands at Core Formation Late" (not "its puppet will stand").
- **Code.** Three of the puppets' per-player records (an open board, a seizing, a body's watchers) are cleared when a server stops: their
  cleanup on leaving ran as a queued task, which a closing single-player world never runs.
- **Territories.** A challenger stands on ground near the territory's own height (`Territories#standAt`), not on the top of its column: a
  territory in a cave was challenged from the surface above it, one on a plain from a rooftop or a cliff, where it might never come down.
  And a challenge is looked for in the territory's own world: a holder who stepped through a portal while challenged was looked for where
  they had gone, no challenger was found there, and the territory counted as held; now it is lost, as fleeing it on foot is. (Found as
  `aTerritoryIsMarkedHeldAndLost` failing now and then: its challenger, stood on a neighbouring test's roof, was out of the box it was
  looked for in.)

Read through and found sound: every lang key has its English and the arguments it is given; every item, block, entity, effect, sound and
biome has its name, model and texture (`AssetsGameTests`, new); the packets players send (all on the server thread, their numbers
checked); the storage formation's take-out (it hands back what is stored, never what the client describes); the puppets' saved data, the
factory's and the Overseer Core's shift-clicks, the workbench's take-back; a soul's death going into a puppet (no totem saves it); no
client code reached from the server's.

## The effects capture tool (developers only, 2026-11-21)

The visual-effects work (the breakthrough cinematics and the meditation aura) is judged from captures, not from memory. `/vfxcapture`
records what the game really shows and `tools/vfx-check/VfxCheck.java` turns it into sheets and checks. **It exists only in a game
started with `-Ddth.dev=true`** (`DevTools`): without that flag there is no command, no recorder and no hook, so a player's game never
has any of it. It sets its player's cultivation the way `/cultivation set` does, so use it in a test world.

```
/vfxcapture breakthrough:<realm>[:<stage>[:<path>]] [seed] [full|short]   the breakthrough into that realm: its tribulation, run to the end
/vfxcapture meditation:<path>:<realm>[:<stage>] [harmony|surge|ready]      6 s of meditation from three views
/vfxcapture matrix:realms:<path>[:<stage>]                                 one meditating frame per realm (17 cells)
/vfxcapture matrix:paths:<realm>[:<stage>]                                 one per path (4 cells)
/vfxcapture wall:<path>:<realm>[:<stage>]                                  meditating behind a wall of stone, seen through it
/vfxcapture perf:breakthrough:...  /  perf:meditation:...                  the same spot without the effect and with it, nothing saved
/vfxcapture stop                                                           ends a run; everything it changed is put back
```

Realms are written `qr fb cf ns hb fa di vs sv en ti ei hi gi tgi ps hl`, stages `early mid late gp`, paths `heaven ghost demon body`.
Options: `views=` (breakthrough: `player`, `third`, `observer`; meditation: `side`, `first`, `observer`), `observer=<name>` (the
watching player; else the nearest), `label=`, `time=noon|night|dusk|keep`, `weather=clear|rain|keep`, `secs=`, `after=`,
`pitch=<degrees>` (where the player looks, up negative), `obshud` (the observer recorded with their own HUD, in creative mode) and
`others=keep`. Without that last, every other path the player walks is first set back to its first stage, so nothing left over
decides how they look (the body is drawn from the higher path, and the HUD names its realm).

- **The views.** A breakthrough is recorded from the player's own eyes (with the HUD), from behind them (third person) and by an
  observer 24 blocks off at eye height (no HUD); a meditation from the side at 5 blocks, from the player's own eyes (with the HUD) and
  by an observer at 16. The observer is a second player, put in spectator mode where the camera stands (the nearest angle that sees the
  player clearly), and put back after.
- **The frames** are read at the very end of each frame, after the post effects, a shader pack and the HUD (`VfxFrameMixin`, at the
  frame's last step before it is shown), one a tick, named by the server's game time, and written on worker threads. Every frame's
  time is logged. While a view records, no screen, chat line or toast covers it, and a line left in the action bar from before it is
  cleared as it begins.
- **The world untouched.** Every block state within 48 blocks is hashed before the effect and after it; the record lists any that
  changed. Random ticks are stilled while a run lasts (grass creeping onto earth and vines growing would change blocks by themselves).
- **The same player every time.** For the run the player has the ordinary Five-Element Spiritual Roots, and Qi Sense (its grey), the
  Consciousness Domain (its lattice of lines) and the Inner Realm (a long sitting carries the soul off) are switched off; all of it is
  put back after. Their health is topped up once their path is set, and nothing is recorded for two seconds after the scene is set, so
  every client has caught up (a domain switched off is still drawn on others' screens until their next domain packet, up to 1.5 s).
- **The time and the weather** asked for are put back after the run, as the day-light rule and random ticks are.
- **A run cut short** (`/vfxcapture stop`, the player or the observer leaving the game or the world the run began in, or the server
  closing) ends the same way as one that went through: a tribulation still running is called off first (no reward, no fall:
  `TribulationManager#abandon`), so no strike lands once the player's guard is gone, then everything above is put back and the record
  written (the view being recorded marked cut short), the world checked in the world the run began in. As the server closes, this runs
  ahead of the mod's own clean-up (an earlier phase of `SERVER_STOPPING`, before `TribulationManager#clear`). A player who leaves the game
  mid-tribulation has the trial's mark taken off their own record too (the mod would fail it when they next join: a fall), and gets their
  guard (invulnerability) back as soon as they're on again, while the server runs; an observer who left comes back as they left, in
  spectator mode. The record says so.
- **A server killed mid-run** (no `SERVER_STOPPING`): the run's game rules (random ticks, the day-light rule) are written down while it
  lasts (`unfinished-run.json` in the captures folder) and put back as that world's server next starts. The player's own state is not.
- **Where it goes.** `-Ddth.vfx.dir` (else `vfx-captures` beside the game): one folder per run, holding the server's record
  (`server.json`) and a folder per view (`frames/`, `frames.csv`, `frametimes.csv`, `client.json`).
- **The checker.** `java tools/vfx-check/VfxCheck.java build <run folder> --out <folder> --ref <reference csv> --ffmpeg <ffmpeg.exe>`
  writes a sheet per act at 4 frames a second (each frame labelled with its tick), every beat's frame full size, the brightness and
  saturation curve at 20 frames a second (CSV and a chart against the reference's), an MP4, the matrix sheets, `report.md` (every
  check) and `packet.md` (the files the review gate needs). Its checks: the run went through, the palette, at most 3 flashes a second
  (with the counter itself checked on the reference's known flashes, and each of ours set against the reference's nearest), the world untouched,
  the frame time (perf runs: what the effect adds; a breakthrough's heaviest second at most 4 ms, one meditating cultivator under 1 ms),
  the live particles (at most 2,000; every frame's count is logged), the curves against the reference, the first person's middle third
  kept clear through the breath, and nothing seen through a wall.
  - **t0 is each camera's own:** the first frame its client drew after hearing of the event (its mark's `seenAt` + 1). The server's own
    tick, set against each client's clock, put the same moment a tick apart from one camera to the next.
  - **The strikes on screen** are found in the frames (a patch of the picture turned far brighter and blue-white within three ticks;
    blue, because under a shader pack a strike darkens the scene and the light coming back is as sudden) and replace the server's
    estimate among the beats; `<view>-timing.json` beside each report gives t0, the strikes in game time and how much of the screen
    each lit.
  - **`review <out.jpg> <title> <rows file>`** lays out the reviewers' sheets: one row a camera and state (`label | frame@caption | ...`).
    A label may start `crop=0.3@0.5,0.61;` (30% of each frame round that point: a far camera's player) and `size=2;` (frames twice as
    large, the row wrapping onto as many lines).

Code: `DevTools`, `VfxCapture`; client `VfxRecorder`, `dev/DevMixinPlugin`, `dev/mixin/VfxFrameMixin`
(`defying-the-heavens.dev.mixins.json`); `tools/vfx-check/VfxCheck.java`. The classes are in every jar, asleep: without the flag nothing
registers them (`DevToolsGameTests` checks the command is there exactly when the flag is).

## Breakthrough cinematics (step B1, the grey box, 2026-11-21)

A survived tribulation into a realm's first stage, by any path, plays that realm's cinematic once the rank-up is saved: after the last
strike, so nothing of it ever plays during the strikes. Only Heavenly Being has one so far. **It plays in every game since the end of
step B2 (2026-11-22)**; before, only in a game started with `-Ddth.dev=true`, everyone else keeping the old burst of sounds and
particles (as the realms without a film still do). The chat line and the milestones are the same either way.

- **The player's own screen:** the camera blends from their own view (wherever they were looking, first or third person) into the
  film's 25 shots and back out to the view they had (third person is forced in between, and their own setting comes back after), black
  bars make a 2.35:1 picture, the HUD and the music go, and the realm's title ends it. A shot that frames the pillar, the star or the
  sky is scaled by how tall the pillar is there (to the clouds, a ceiling, or 100 blocks), so it frames them anywhere. Plain
  placeholder shapes stand in for the art: a disc for the array, lines for the threads, a column for the pillar, discs for the vortex, a
  figure for the soul, a sphere for the star, a ring for the shockwave, a white screen for the white-out.
- **Everyone else** who sees the player gets the shapes in the world, from wherever they stand; their own camera and HUD are untouched.
  Someone who comes into sight mid-way joins it where it is; someone who goes to another world drops it.
- **The hold:** the player sits in the lotus pose where they were (in the air if they were, never kicked for floating by a server
  that allows no flight), empty-handed (anything in use let go of, not loosed), kept there, harmed by
  nothing that can be warded off (the void and `/kill` still can). They act on nothing either: their keys and mouse are taken (Sneak
  to skip, chat and commands, the player list, screenshots and Esc stay), and the server refuses their blows, uses and block breaks
  and drops the mod's acts they send (casts, abilities, strikes, a breakthrough, orders to puppets), whatever their client does. At
  the blast (film tick 528: the world's 792) hostile mobs within 12 blocks are thrown back, unharmed. No block is ever touched.
- **The pace (the user, 2026-11-21):** every film plays 1.5 times slower than it is written (`CinematicTimes.PACE`). Every tick in the
  films and in `CinematicTimes` is a film tick, and each lasts 1.5 of the world's: the hero's 790 film ticks last 1,185 (59¼ seconds),
  and the short version's 240 will last 360 (18 seconds). The camera, the shapes, the HUD and the hand-back all run on the film's clock
  (`CinematicClient.Playing#elapsed`); the tribulation's strikes before it, and holding Sneak to skip, keep the world's.
- **It ends** when its length is up (the server's own clock: 1,185 world ticks, the film's 790 at the pace, and two to spare, so the
  player's own screen has finished handing back first), on a skip (hold Sneak for a second; a ring fills), if the
  player leaves the game or the world they sat in, or dies, or on any error on their client; every end puts the camera, the HUD and the
  controls back. **Since step B3** the server also waits for the player's client to say its film ran out and handed back
  (`CINEMATIC_DONE`), so a client a little behind the server is never cut off mid-hand-back. It waits at most two seconds more
  (`Cinematics.END_CAP`), and never lets go before the film's length.
- **Seen once:** each player's record keeps which realms they have seen by which path (`CinematicsSeen`, so a new life sees them anew).
  Later breakthroughs into the same realm get the short version (made in step B4: "The short version" below).
- **Settings:** `config/defying-the-heavens-client.json`: `cinematics` (`full`, `short`, `off`; sent to the server as you join),
  `shake` (percent), `flashes` (`full`, or `reduced`: a warm glow in place of the white-out) and `reduceMotion` (no whips, no roll).
- **The films are data:** `assets/defying-the-heavens/breakthroughs/<realm>.json`, laid over `_skeleton.json`: the shots (keyframed
  places and look targets, or an orbit, in the frame of where the player sat and faced, eased), the shapes, the screen overlays, the
  FOV, the shake and the title, at whole film ticks (see the pace). F3+T reloads them. A mistake is logged (`[DTH-CINEMATIC]`, with the file and the
  place) and that film left out: its breakthrough then hands straight back. Each is checked against the server's `CinematicTimes`
  (its length, blast and white-out), its shots for gaps, its shapes and overlays for what the HUD and the renderer read. Anything of
  a film that fails as it plays (its camera, shapes or HUD) ends it on that client and puts everything back.

```
/breakthroughfx <realm> [stage] [path] [seed] [full|observer]   plays one without a tribulation (dev flag only); observer: your own
                                                                camera kept, the shapes only, as others see it
/breakthroughfx stop                                            ends yours at once
```

`/vfxcapture breakthrough:hb views=player,observer` records the tribulation and then the cinematic to its hand-back, every view with
the same seed; the sheets are cut by its acts, each of its shots is a beat (named as the client played it), and the reference's curve is
lined up on its white-out. Acts and beats are written down in the world's ticks (the film's times the pace, with `"pace"` beside them),
and the checker stretches the reference's curve by the pace so the two still line up.

Code: `Cinematics`, `CinematicTimes`, `ModPackets#unlessHeld`; client `cinematic/CinematicClient`, `CinematicCamera`, `CinematicHud`,
`GreyBox`, `Sequence`, `Ease`, `CinematicSettings`, `mixin/CinematicCameraMixin` (the camera), `mixin/CinematicMouseMixin` (the
mouse), and the existing `GameRendererMixin` (roll, FOV), `GuiMixin` (the HUD), `SoulInputMixin` (the movement keys),
`ItemInHandLayerMixin` (empty hands) and `LotusPose`. Tests: `CinematicsGameTests`.

### The hero's art, Acts 1 to 3 (step B2a, 2026-11-21)

The hero's first 330 ticks are drawn for real; from tick 330 on it is still the grey box until step B2's second half (the film says
so: `"placeholderFrom": 330`; step B2b drew the rest). The ticks in this section are film ticks: at the pace, the 330 last 495 of the
world's (about 25 seconds).

- **Darkness first:** a dark storm deck closes over the sky in the first four ticks (two cloud layers drifting apart, as wide as the
  eye reaches; vanilla's own white clouds are left out while it's there), and the breakthrough player's world is graded down with it:
  darker, less saturated, cooler after the eyes close, lit warm for a moment as the pillar strikes (the film's `grade` keys). Only the
  gold is bright. No one's name tag is drawn in the player's own film.
- **Act 1:** warm embers and red wisps rise off the ground; the runic array opens under the player on a warm pool of light (flame
  swirling between its rings, its rings and runes turning one way and its small circles the other, an eight-pointed star, a red heart
  glowing round the seated body), and a band of orange flame races out over the ground, walls of flame about a block and a half high
  swirling at its edge, the grass behind it still warm.
- **Act 2:** qi threads rain from under the storm (white-hot cores, orange edges, curving into the player), many hair-thin streaks with
  them; the ground glows warm, cracks of light run out across it and real blocks tear loose round the player (copies: no block is
  ever changed) and rise, turning, lit by the fire with its light round their edges (none parks between the camera and the player);
  ribbons of gold arc in from both sides, rising off the ground and bowing up three to five blocks, to a white-hot point, spilling gold
  over the grass; then everything rushes in (dense streaks and sparks, broad flame between them, two long slashes of light across the
  frame), the push and the whip blurred outward from the player, the whip's flare a gold glow with the player still in it.
- **Act 3:** the soul's violet light shows at the body's edges, three pulses on the heartbeat; the pillar strikes up to the clouds
  (or the ceiling) in six ticks, a cream-white core in a gold body of streaming flame, flaring as it rises, tongues of flame climbing it
  and licking out past its edge, specks of debris carried up, rays and a ring of dust at its foot; where it meets the cloud base a great
  mushroom of fire billows out (pale gold at its middle to deep orange, dark smoke at its rim), the cloud base round it lit orange from
  below, and gold veins crawl out over it, each at its own pace.
- **Seen by everyone near** (their own view and HUD untouched, never dimmed, never over their own hand): the storm, the array, the
  threads, the blocks, the pillar and the rest, in the world, the small ones drawn larger for someone far off. The grade, the bloom's
  strength and the blurs are the breakthrough player's alone.
- **Flashes: Reduced** (config `flashes`) holds the whip's flare and the pillar's strike to a warm glow, as it does the white-out.
- **With a shader pack:** the effects are drawn into a layer of their own and laid over the frame after the pack has finished it, so
  they look the same with Iris or without. (The pack's own clouds aren't left out: under a pack they can show past the deck's edge.)
- **Render distance:** the deck shrinks to what the camera draws (four times the render distance); at two or three chunks the pillar's
  top, at the clouds 128 blocks up, is past it and cut off.
- **Never a stall or a crash:** the textures, the layer and the post chain are made ready over the first ticks in a world (and again
  after F3+T), so the first film seen never waits on them; they are let go on leaving the world. Anything in the drawing that fails
  ends every film, puts the frame and the render state back and is logged; the game plays on.

How it's drawn (client `fx/`, the toolkit the later realms and meditation reuse): `Fx` (sprites, streaks, ribbons facing the camera or
lying on a plane, rings, squares and walls laid over the ground's heights, beams; one core shader, `fx`, in three modes: light, light
through a heat ramp that runs its cores white, and cover), `FxLayer` (the layer: half-float colour, the world's depth),
`FxPost` (the frame: grade, bloom from the layer alone, vignette, radial blur; programs `dth_fx_down`, `dth_fx_blur`,
`dth_cine_composite`, `dth_cine_radial`), `FxTextures` (mipmapped), `HeightField`; the hero's elements in `cinematic/HeroFx`;
`mixin/CinematicCloudsMixin`. The textures (`textures/fx`) are generated by `java tools/fx-tex/FxTex.java <out>`.

### The hero's art, Acts 4 to 7 (step B2b, 2026-11-22)

The rest of the film drawn for real (`cinematic/HeroFxLate`); nothing of the grey box is drawn in it any more (`GreyBox` keeps its shapes
for films not built yet). Ticks are film ticks (the pace: each lasts 1.5 of the world's).

- **The soul sea (330-450):**
  - Where the pillar meets the storm, a crimson and plum vortex turns round a pink-white core. Eight golden tendrils arc from it down
    to the ground about 12 blocks round the player, waving, lighting the ground where they land, and a thin red thread runs from the
    player's head to the core.
  - The soul is born in a white-hot star at the head: small and violet, sitting there in red flame wisps. It climbs into the pillar,
    grows to life size, and golden fire takes it. It burns to gold: **the player's own model and skin as light** (their skin's
    brightness through the heat ramp: the `fx` shader's fourth mode, `Fx#beginSkin`), runes flowing inside it, red-gold streaks
    rising behind it, embers. Its eyes are shut. (Its mane of light, streaming up from the head, was taken off at the user's word on
    2026-11-22.)
- **Ignition (450-590):**
  - It collapses into a white-hot orb with a rainbow rim, which bursts into split-colour rays and rainbow streaks, then a ring of white.
  - The orb rises into the vortex as a star of eight rays with a long level flare, growing and lighting the land, its rays turning
    restlessly; everything is drawn in toward it.
  - **The blast (528):** the star bursts in whipping tendrils with a pink-violet fringe. A ring races out over the land to 80 blocks,
    a wall of dust behind it, and a wall of fire sweeps outward lighting the ground ahead. The storm deck is blown open into a ring of
    cloud round a hole of clear sky, its rim lit gold. Then the white-out, and the torn-up blocks hang in the air round the player (in the
    aftermath's shot, more of them hung in its own view, for the film's own camera), gold-lit and then grey as the world's colour
    drains to near grey (the grade). The soul, reformed and standing, stays vivid.
- **Awakening (590-650):** the aftermath's slow drift runs on to 600. Then the soul stands above the body as the camera pushes slowly
  in, and runes gather on its chest into the **sign of the obsession the player named** (Longevity: an endless loop; Fortune: a gem;
  Merit: a balance; Enlightenment: an eye opening in a sun; none: a plain seal), drawn shapes, not writing. Its gold cools to the
  soul's violet, and its shut eyes open, glowing violet. The start packet carries the obsession, so watchers see the right sign too.
  (B2b had an extreme close-up of the eye opening here, shot 17, cut at the user's word after watching the film on 2026-11-22.)
- **Return and renewal (650-790):** the soul sinks into the head in a soft swell of light; a violet aura bursts outward in crackling
  rings; a violet-white pillar rises from the crown of the head into a sky of swirling violet, pink and blue where the vortex was,
  sparks drifting down it, and a low shot at its foot (20b) shows the player lit violet under it; a
  ring of golden fire sweeps out across the land under a still-dark sky (a band of flame with a low wall of it, the land just passed
  glowing warm, petals and leaves lifting), crossing the field near the player before it dashes to the horizon, the colour flooding
  back behind it; then the ring of cloud and the dark sky clear in two ticks. Last, the hero shot, lit violet: a violet aura flowing
  round the seated player, and the title, the grade easing back to the player's own as it hands back.
- **The world's grade after the blast:** drained to near grey and kept dark (the soul's light the brightest thing in it) until the
  renewal floods the colour back.
- **Smoother at low frame rates:** the film's camera, effects and HUD read one clock (`CinematicClient.Playing#shown`): it runs on
  evenly by the frames' real time, pulled toward the world's each frame and never back, so a 30 fps client no longer sees it step a
  tick back and on. When the server stalls, it holds until the ticks come, then catches up over a few frames (at once, forward, only
  after a freeze of over 40 film ticks). The capture tool records it in each frame's row (`filmClock`), and the checker fails a run in
  which it goes back.
- **Clear of the senses:** while one's own film plays, Qi Sense's grey and marks, the Consciousness Domain's sphere, lattice and
  outlines and the Ghost Eye's sight are not drawn over it (the abilities stay on; their marks come back with the camera).
  `/vfxcapture ... senses` records a run with both switched on.
- **The Particles setting** thins B2b's swarms as it does B2a's (half at Decreased, a quarter at Minimal).
- **Watchers aren't washed:** for a watcher, the blast's wall of fire and the renewal's ring are drawn at half, and fade out from 12
  blocks off them as they pass through.
- **Close-ups keep their colour:** a close-up filled by the soul's body halves the frame's bloom, the eye's close-up holds it to a
  quarter (`FxPost#bloomAtMost`): a big body of light would otherwise bloom to twice its brightness and wash out to cream.
- **Flashes: Reduced** halves the white-hot orb, the prism's second flash, the star the soul is born in and the blast's burst.
- **For everyone:** with B2b the dev flag's gate came off (the user's word, 2026-11-21: "After B2b"). Every game plays the Heavenly
  Being film, and every client makes the textures, layer and post chain ready on joining. `/breakthroughfx` and `/vfxcapture` stay
  dev-flag tools. The Codex has a page for it (The Way of Cultivation: Breakthrough Films, after Tribulations, opened at Nascent
  Soul): the skip, what watchers see, and the settings file.

### Its sound (step B3, 2026-11-22)

**The soundtrack.** The film has its own score: the "dark epic" the user chose from the versions made for it on 2026-11-22.
- Its character: 59¼ seconds, B-flat minor to the end at 133 beats a minute, steady and never silent, with a driving pulse and deep
  drums and booms.
- How it was made: composed for the mod and rendered with the GeneralUser GS soundfont, which is free for any use. It is the mod's own.
- How it plays: in three pieces, `assets/defying-the-heavens/sounds/cinematic/heavenly_being_1..3.ogg` (streamed, in the mod's
  `sounds.json`). Each starts on the film's clock at a big hit: the start, the pillar (film tick 240) and the blast (528). So a stutter
  can never carry the music more than one piece out of step with the picture.
- **Volume:** it plays at the player's **Music** volume, so the Music slider sets it and turns it off.
  - The film keeps vanilla's music silent by stopping the Music channel every tick. So the score itself plays on the Master channel,
    scaled by the Music volume.
- **Who hears it:** only the player's own film; watchers never hear it.

**Under it, the effects that suit a score.** These are vanilla sounds, pitched:
- whooshes as the threads gather, and the cracking ground;
- the pillar's boom;
- the blast's sonic boom, explosion and thunder;
- the white-out's fire.

The vanilla tones that would clash with the music (the beacon's hum and strike, the power select) are kept for watchers only, as are
the violet pillar's. **A watcher** hears the pillar, the blast and the violet pillar from where they happen, fading out within about 80
blocks. Skipping, ending, leaving the world or a failure silences everything at once.
- **A watcher's fall-off is worked out each tick** (a straight line to nothing at 80 blocks), not left to the sound engine. The engine
  fixes a sound's reach from its loudness as it starts, so a cue easing in from nothing (the beacon's hum over the pillar's top) carried
  only 16 blocks. B3's review gate found it, round 1.
- **The pillar's hum is heard down the pillar's whole length.** It sounds from the pillar's top, from above, but its fall-off is
  measured to the nearest point of the pillar between its foot and its top. Measured from the top (the cloud height, some 130 blocks
  over a watcher on the ground), nobody heard it. B3's review gate found it, round 2. About 0.7 of each watcher's cue reaches someone
  24 blocks off.
- **A watcher's cue isn't begun while it would reach them as nothing** (past 80 blocks): silent, it would still put a subtitle on
  their screen. A loop begins once they come within reach.
- **A single sound begun more than 4 film ticks late is left out.** That covers someone who came into sight mid-film, or a stall.
  Heard from its start out of its moment, it would be wrong. Loops begin whenever.
- **A piece of music the sound engine drops is begun again once, easing in** (`CinematicTimes#musicBegunAgain`). F3+T reloads the
  engine and stops every sound. The engine can't start a piece part-way, so it plays from its start until the next piece takes over on
  its hit. Before, the film stayed silent until the next piece. Only:
  - a piece the engine was seen to hold, and holds no more. With the volume at nothing the engine keeps no sound, and that is no drop:
    on the muted test clients of B3's round 2 every piece was begun again on its second tick;
  - while more than 40 film ticks of its cue remain, or a quarter of a short version's cut cue where that is less
    (`CinematicTimes#musicAgainLeft`; B4's gate, round 1: 40 left the short's 66-tick second piece under two seconds in which it could
    be begun again, less than a reload takes);
  - while its own length hasn't played by the real clock. Each piece fills its cue, so a film running behind (a slow server) never
    takes a piece's own end for a drop.

**The cue sheet** is the film's `"sounds"`, in film ticks: `sound`, `from`, `to`, `volume`, `pitch`, `fadeIn`, `fadeOut`, `follows`
(player, soul, star or top), `loop`, `outside` (watchers hear it too), `own` (false: watchers only) and `music` (the score: at the
Music volume, own film only).
- A sound is either a game sound event or one of the mod's own in its `sounds.json`.
- The 8 ticks before the blast stay free of effects. The music plays through them: the user wants the score to calm, never to stop.

Code: client `cinematic/CinematicSound`, `Sequence#sounds`.

### The tribulation's storm (step B3, 2026-11-22)

**Its look.** Every tribulation's storm now has the film's rolling-cloud look (the user's word: "i like the rolling clouds rather than
the blocky ones we had before ... make them the new tribulation clouds"):
- two layers of dark cloud rolling past each other;
- billows: the underside's lumps hanging low, and a wall of them at the rim, low and high, the rings turning opposite ways, each
  breathing.

So it reads as a dark mass from below, from the side and from afar.
- **Kept from the old storm:** its size by realm, a lifespan tribulation's growth, the Netherworld's dark teal, and gathering from its
  middle out as it forms.
- **Lightning** lights its underside a soft blue-white (cyan in the Netherworld).
- **Drawn into the effects' layer,** so it is the same with a shader pack or without. The old blocky storm is only its stand-in if that
  layer can't be drawn.
- **The layer finds the storms itself:** every storm entity of the level near enough and in view by its whole bounds. It no longer
  waits for the world to draw the storm's entity, because vanilla draws an entity only once its own chunk section is built on that
  client. A storm stands some fifty blocks over its cultivator, out of the view of a watcher looking level at them, so with no shader
  pack a watcher never saw it. Sodium, under a pack, has no such rule. B3's review gate found it, round 1.

**Carried into the film.** A survived tribulation's storm is let go to clear, not taken away at once:
- **With a breakthrough film to follow:** it holds 90 ticks into the film's stillness, then thins away over 150. It is gone 12 seconds
  in, well before the pillar. Meanwhile the film's own storm forms above it (film ticks 8 to 70, instead of closing over the sky in
  four), so the one storm carries over.
- **With the short version to follow** (step B4): it holds 15 ticks and thins away over 45, gone 3 seconds in, before the short's
  pillar at 6 (B4's gate, round 1: held as for the full film, it lingered through the whole short, still thinning at its blast).
- **Without a film:** it thins away in two seconds.

Code: `TribulationCloud#clear`, `#presence`, `TribulationManager.Trial#releaseCloud`, `Cinematics#filmFor`; client
`TribulationStorm`, `cinematic/HeroFx#stormDeck`. Test: `TribulationCloudGameTests#aLetGoStormHoldsThinsAndIsGone`.

### Breaking through to the sky (step B3, 2026-11-22)

**Under a roof or in a cave, the pillar carves its way out** (the user's word: "allow the breakthrough to break actual blocks, this
way, when under a roof or in a cave, the pillar goes up to the sky and breaks through actual blocks to get to it"):
- **Planned as the film begins.** The server looks over the player's head, from two blocks above their feet up to the surface. If
  there is something there to break and the middle can reach the sky, it plans a round shaft five blocks across (21 columns).
- **Carved as the pillar strikes** (film tick 240, 18 seconds in; the short film's 80). It goes from the bottom up, 12 layers a tick,
  so a shaft 120 blocks tall opens in half a second.
  - The blocks drop nothing and leave only their dust.
  - No neighbour is stirred, so no sand falls and no water is let loose.
  - Once begun, it is carved whole however the film ends, so a skip in the moment it opens in never leaves it half-open.
- **The film plays as under open sky.** Every client is told the shaft's top as the film begins, and the film's sky sits at least 24
  blocks above it. Until the shaft opens, the rock hides the sky's effects, and the camera already pulls in out of rock.
- **The strike is filmed from under the roof.** From a little before it (film tick 234) to the end of its shot (270), the camera stands
  under the roof in front of the player and tilts up from them to the roof over them, as the pillar goes up through it. Shots made for
  open ground showed the shaft only from inside it. B3's review gate found this, round 1. Code: `CinematicCamera#roofStrike`; the
  client reads the roof's height as the film begins (`CinematicClient.Probe#roof`).
- **Its ground is the floor.** The film's ground effects lie on the floor the player sits on: the pillar's foot and its light, the
  rings, the cracks, and the torn-up blocks. Before, under a roof or in a cave, they lay on the roof's top or inside the rock, because
  the ground's heights (`fx/HeightField`) took the highest solid block within 8 blocks. Now each column follows rising ground (a slope,
  a wall) up from the player's height, but never takes what stands over open air.

**What it spares.** It goes by the mod's carve rule for what takes the land by a rule of its own (`HeavenSpells#couldCarve` to plan,
`#carvableAnyway` to take). It is gentler still, since a breakthrough is no blow aimed at anyone. It never breaks:
- what is unbreakable or harder than obsidian, or a spell's own block;
- ground a barrier shelters from the player, guarded ground (the Ghost Gate, a secret realm's walls, a sealed treasury), or what they
  couldn't dig by hand (Adventure mode, the server's spawn protection);
- a sect's grounds other than the player's own, so it is never trespass;
- a liquid, or a block a liquid touches from above or a side, so nothing floods.

Chests and every other block entity, and a barrier's cells, are left standing and the light passes them. Nothing is lost, and no
barrier is battered as an aimed spell would batter it.

If the middle can't reach the sky (bedrock, water or protected ground over it), or there is nothing over the player to break, nothing
is carved and the pillar strikes the ceiling as before. Only a roof within 48 blocks over their head counts: an island floating higher
(the Upper Realm's) is the sky's, never bored through. **The gamerule `breakthroughCarves`** (on by default) turns it off. The Codex's
Breakthrough Films page says so. Under a roof with no shaft, the server's log says why ("under a roof, no shaft: the middle stops under
..." and what stops it: a liquid, a sect's grounds, a barrier's shelter, guarded ground, and so on).

Code: `BreakthroughShaft`, `Cinematics#start`, `#tick`, `#end`, `#sendStart`, `#shaftOver`, `CinematicTimes.Times#pillar`,
`ModGameRules#BREAKTHROUGH_CARVES`; client `cinematic/CinematicClient.Probe#of`, `fx/HeightField#of`. Tests:
`CinematicsGameTests#underARoofThePillarCarvesAShaftToTheSky`, `#aShaftBegunIsCarvedWholeWhenItsFilmEnds`. The capture tool's
`roof` option builds a roof of stone over the subject for it (`/vfxcapture breakthrough:hb roof`; `roof=deep`, 40 thick, for a deep
shaft's cost). The server's log gives the time it took to plan a shaft and to carve it.

### Where it plays (step B3, 2026-11-22)

As the film begins, each client reads where it plays (`CinematicClient.Probe`): which realm, and whether the player sits in water.
- **Over water:** the ground neither cracks nor throws up dust; the water answers instead.
  - While the qi gathers, ripples run out from the player, one every 18 film ticks.
  - At the pillar's strike and again at the blast, three rings race out across the water, to about 40 and 90 blocks.
  - Spray is thrown up round the pillar's foot and falls back, under a mist.
  - The rings are foam covering the water, so they read by day, with the light's gold along each crest.
- **The Netherworld:** the ghost path's palette. Every light the film draws turns from gold, orange and fire to yin cyan and teal, and
  its white-hot cores turn a cold white. The storm's charcoal takes the Netherworld's teal, and the grade's warm moment at the strike
  turns cold. The soul's violet and the nebula's blue are kept. (`Fx.cold`, the effects shader's `FxCold`.)
- **The Upper Realm:** under its jade sky, the storm (the deck, and its ring of cloud after the blast) takes a jade cast.
- **Space, the Astral Realm's airless worlds, the Great Void and the breach up to it:** there are no clouds, so there's no storm deck,
  no ring of cloud after the blast, no fire spreading on a cloud base and no veins across it. The pillar runs 180 blocks up instead of to
  the clouds, its light thinning away to nothing as it rises, into the stars. The grade leaves that sky as it is: the world about the
  player darkens as everywhere, but never the stars.
- **The camera never stands in water:** a shot that would (shot 9, low at the feet of one sitting in a lake) rises to just over the
  surface. Before, it filmed the dark inside the water.

**A shot that would stand in rock** picks another angle (the brief §6.7: "pick the ones with a clear line of sight"). As the film begins,
each shot is tried at its start, middle and end. One that sees what it looks at keeps its own angle, so in the open nothing changes. One
standing in rock or behind it is turned round its subject 45 degrees at a time, nearest first, to the angle that sees it most. Where
none sees it better (deep in a cave), it keeps its own and the camera is pulled in out of the rock as before. Shot 16's hanging blocks
turn with that shot.

Code: client `cinematic/CinematicClient.Place`, `.Probe`, `HeroFx#here`, `#water`, `#storm`, `#pillar`, `cinematic/CinematicCamera#turnOf`,
`fx/Fx.cold` and `fx.fsh`'s `palette`. The capture tool stages a run in each place: `/vfxcapture ... place=water|netherworld|upper|space`
(a pool where the subject stands, or a floor in that world, with every living body's yin held in the Netherworld), and `frontwall`
builds a wall 5 blocks before the subject, a cliff they sit facing, so the film's shots (all made from in front of them) must turn.
Each turn is logged: "shot ... stood in rock".

### The soul's eyes, from the player's skin (step B3, 2026-11-22)

The golden soul's eyes (shut as it forms, opening at film tick 630, and the light that shines from them) now sit where the player's own
skin has its eyes (the brief §6.3: "Find the eyes from the player's skin ... If you can't, use the standard spots"). Until B3 every soul
had them at the standard spots, a classic skin's irises.
- **Found once a film**, the first time the soul is drawn: each client reads the player's skin back from the texture the game draws it
  with (a high-resolution skin is read at the classic 64 by 64), and reads it again only if the skin changes (a downloaded skin arriving
  after the default one).
- **How:** the face's skin colour is the middle of its rows 4 to 6 (the forehead may be all hair). An eye is a pixel in rows 3 to 5
  darker or more saturated than that skin, the more so with an eye's white beside it (lighter than the skin and nearly grey, so light
  hair is no white). The eyes are the pair that stands out most, mirrored on one row, never in the two middle columns (a nose, a mouth);
  for a face drawn looking aside, the pixel that stands out most in each half.
- **The standard spots** (columns 2 and 5 of row 4) when nothing stands out enough (a face with no eyes drawn, or only one), or the skin
  can't be read. The log says what was found: "the soul's eyes, from the skin ...".
- **Checked** on the game's nine default faces (Steve, Alex, Ari, Efe, Kai, Makena, Noor, Sunny, Zuri): all found, at the standard
  spots, which is where all nine have them. A first try took Steve's whites and Sunny's cheeks for eyes. Checked too on faces drawn
  otherwise: eyes set wide and high, looking aside, under dark brows, under a light fringe, with no whites. **One it can't tell:** eyes
  drawn with no whites under brows as dark as them are taken a row high, at the brows.

Code: `SkinEyes` (the search, pure), client `cinematic/HeroFxLate#eyes`, `#readEyes`. Test: `SkinEyesGameTests` (a classic face, set
wide and high, looking aside, under dark brows, under a light fringe, no eyes, one eye, no skin).

### Its settings, in the Hall (step B3, 2026-11-22)

**The Hall's Settings tab** is the last of its tabs, over the Codex at the column's foot. The user chose the place: "In the hall."
It holds the films' settings (`CinematicSettings`), one row each, with its choices at the right and a line under it saying what it does:
- **Breakthrough films:** Full or Off. Short is shown faded, with the tip "The short films are still to come", until the short films
  are made (`Cinematics.SHORT_READY`, step B4).
- **Camera shake:** a slider from 0 to 100% in steps of 5. Drag it, click along it, or turn the mouse wheel over it.
- **Flashes:** Full or Reduced (the white-out a warm glow).
- **Reduce motion:** Off or On (no whips, no roll).

Each choice takes hold at once: it is written to `config/defying-the-heavens-client.json` (named at the panel's foot), and a change of
the films' setting is sent to the server, which picks the version to play from it (`CinematicClient#sendPref`). The file is still read
as the game starts, so a hand edit holds too. The Codex's Breakthrough Films page now points to the tab.

Code: client `CultivationScreen#renderSettings` (its `Tab.SETTINGS`), `cinematic/CinematicSettings#changed`. Checked in game with the
screens harness (bug sweep 10's, a copy given a `[DTH-SETTINGS]` hook):
- each choice was clicked as the mouse would, and the slider at 40%;
- after each, what the client held, the file and the server's record of the films' setting all agreed (Off, then Full again);
- shots were taken of the tab, of its Short tip, and of the Codex page.

**Since step B4** the Short choice is open (the short films are made): Full plays the whole film the first time and the short one after,
Short always the short one, Off neither (a stage flourish still shows).

### The short version (step B4, 2026-11-23)

A breakthrough into Heavenly Being plays the whole film the first time by a path. After that (the realm reached again after falling
back), or always for a player who set Breakthrough films to Short, it plays **the short version: 240 film ticks, 18 seconds** at the
pace (`Cinematics#versionFor`, `SHORT_READY`).

**It is a cut of the full film,** so every moment of it looks exactly as the full film does there (`heavenly_being_short.json`,
`"from": "full"` and its `"story"`). Ten stretches of the full film are joined by cuts:

| Short (film ticks) | The full film's | What |
|---|---|---|
| 0–15 | 55–70 | The blink: the face from its shot's first tick, the eyes closing |
| 15–80 | 125–190 | The threads' last pull, then the push-in as the qi floods in |
| 80–110 | 240–270 | The pillar's strike, low and wide (a roof is carved open here) |
| 110–132 | 403–425 | The small soul burning to gold |
| 132–140 | 520–528 | The star at its fullest, the suck-in, the silence |
| 140–178 | 528–566 | The blast and the white-out to the end of its clearing (the blast throws hostiles back here) |
| 178–190 | 626–638 | The soul above the body, its eyes opening at 630, the obsession's sign |
| 190–205 | 655–670 | The soul coming home: the merge's glow and the aura's rings |
| 205–215 | 710–720 | The renewal racing out, at its brightest |
| 215–240 | 735–760 | The hero shot and the title, handed back over its last 10 ticks |

B4's gate, round 1, moved two cuts: the short opened 5 ticks before the full film's cut from its second shot to the face, so the
takeover's blend aimed at one shot and then the other; and it cut away from the white-out one tick before it had cleared. Round 2's
working session moved the renewal 5 ticks later: it had shown only the ring's first dim ticks, and under a roof the ring still beneath it.
- **What follows the full film's clock** (each client's `Playing#story`): the camera's shots, every effect, the overlays (the blink and
  the white-out), the grade, the FOV and the shake, the title.
- **What keeps the short's own clock:** the takeover and the hand-back, the letterbox, the sounds, and the server's moments (the
  pillar's strike at 80, the blast at 140, the end).
- **Its whole picture** (the grade, the radial blur and everything drawn in the world: the storm's deck, the array, the strands) is
  eased in from the world as it is over the takeover and back to it over the hand-back, on its own clock (`HeroFx#storyFade`,
  `Fx#fade`). The short opens partway into the full film's darkness and ends before its light is the world's again, so without this
  it would start and end on a jump (B4's gate, round 1: only the grade was eased, and the deck stood three-quarters formed in the first
  frame, the strands vanished in the last).
- **Its title** goes out with the letterbox.
- **Its sound is the full film's soundtrack re-cut.** The three pieces each still begin on their big hit (the start, the pillar at 80,
  the blast at 140). Each fades out as the next one's hit lands, and the last fades over the hand-back. The effects are the ones its
  stretches have, and nothing sounds in the 8 ticks before the blast. The thunder, which runs on past the full film's cut, fades out
  by the end of the white-out's stretch.
- **The eye's close-up was cut by the user** (2026-11-22). The eyes open on the soul standing above the body, as in the full film.

Code: client `cinematic/Sequence` (`story`, a file that is a cut of another, `#story`), `CinematicClient.Playing#story`, and their
readers: `CinematicCamera#view`, `CinematicHud`, `HeroFx#paint` and `#look`, `GreyBox`, `CinematicSound`. `CinematicTimes` (the
short's white-out at 144, 4 ticks after its blast as the full film's). The capture tool: `/vfxcapture breakthrough:hb short`; the dev
command `/breakthroughfx hb short`.

### Stage flourishes (step B4, 2026-11-23)

A new stage within a realm that has a film (in Heavenly Being: Mid, Late and Grand Perfection) no longer plays the old burst of
particles. It plays **the stage flourish** (the brief §7.18): about six seconds (80 film ticks), nothing held and no camera taken. The
player keeps their view, controls and HUD.
- **It goes with the player:** drawn at their feet each frame while a client sees them, so one who walks or flies on takes it along.
  Its ground is read again once they have moved a block and a half, and in the air (flying, on a mount) its ring and pillar stand at
  their feet.
- **Threads of light** race in from round about and above to the chest. Near the camera they fade, so none crosses the player's own
  first-person view close up.
- At film tick 30, **a ring pulses out** at the feet to about 10 blocks, a fainter second just behind it, over a warm glow on the ground
  round them; gold, and wide enough to read from 24 blocks by day. **A short pillar of light** flashes up about 20 blocks, gold with a
  gold-white core, and thins away. A player standing in it (their own first person) sees instead a wall of light round them that
  brightens only well above their eyes, so their view ahead stays clear; a camera crossing its edge sees one ease into the other.
- **A chord** at the same moment: a bell's root, third and fifth, with an amethyst chime over them and a quiet beacon's rise under
  them. Everyone near hears it from where it rings.
- **Heavenly Being's motif:** the brief's is the golden soul's mane flaring over the head, but the user cut the mane (2026-11-22). So
  it is the gold strands from the film's end, the user's own change ("gold ... and bright like the pillar light not see through"),
  flaring up from round the player's feet and settling away, with a warm glow at the chest. Seen from inside (their own first
  person), the ten stand in a ring two blocks round, with the way they faced between two of them; seen from afar, they and the glow
  are drawn larger, so a watcher 24 blocks off sees more than a glint.
- **On their own screen,** a small gold title at the top with a dark edge, so it reads over a bright sky: "Heavenly Being · Mid" (the
  stage reached; every path's the same way since 2026-11-23, the Body Path's with its own realm names, "Silver Marrow · Mid", where the
  ghost, demon and body paths read "... - Mid" and never split before, B4's round 3 note). It keeps clear of the rest of the mod's HUD, as that
  HUD keeps clear of vanilla's boss bars: under the boss bars when any show (`HudCorner#bossBottom`), and clear of the top-left stack
  (`HudCorner#rightOver`). On one line where it fits beside the stack; else the realm over the stage, each line centred; else under
  the stack's foot. B4's gate, round 2: on the smallest usual GUI (427 wide) "Heavenly Being · Grand Perfection" ran over the Health
  bar.
- **If a watcher loses sight of the player** (out of its tracking range), the flourish stays where it last saw them.
- **Everyone near** sees it in the world from where they stand. In the Netherworld it burns in the ghost path's palette, as the film
  does.

It plays whatever the films' setting (Off shows a flourish at most, as the brief says). A new stage reached while a film of theirs
still plays is marked by that film: neither a flourish nor the old burst is drawn over it. A realm with no film yet keeps its old
burst. Code: `Cinematics#onBreakthrough` and `#flourish` (the packet `CINEMATIC_FLOURISH` to the player and all who see them), client
`cinematic/StageFlourish`. Tests: `CinematicsGameTests#aStageFlourishPlaysWithFilmsOffAndNeverOverAFilm`. The dev command
`/breakthroughfx flourish [stage]` plays one with no tribulation.

B4's gate, round 1, changed the flourish: it followed no one (it stayed where it began); its ring, out to 7 blocks and faint, was seen
by nobody; its pillar read white by day and, from inside, veiled the player's whole view; a thread crossed that view; its strands
jumped between their two forms at a hard edge and stood on the ground under a player in the air; its title lay over the boss bars,
pale on a pale sky.

### The films' light (step L, 2026-11-23)

The user, 2026-11-23: "yes I do want it to light the players face and the effects like the pillar and stuff should light up the area
too if that's possible". So a breakthrough film's lights and a stage flourish's light the world, as the game's own block light, on every
client that sees them, from where each stands.
- **Nothing is placed in the world.** The light is added as the game reads its block light:
  - for the land as it is built, through the build's own region (`RenderChunkRegionMixin`, on `getBrightness`). Fabric's renderer
    (Indigo, on by default for every block) draws whole blocks itself and reads their light through its own copy of
    `LevelRenderer#getLightColor`. A hook there lit only plants and water (found 2026-11-23 with every block lit at 15 in a test run);
  - for particles and block entities (`LevelRenderer#getLightColor`, the world's own reads);
  - for every body as it is drawn: faces, the first-person hand, mobs (`EntityRenderer#getBlockLightLevel`).

  Solid blocks keep their own light (none), for every reader. Smooth lighting reads a solid corner's nothing as "take the middle's", and
  a film's light there would dim the sky's light at every step and wall. Sodium builds the land its own way, so its reading is joined
  too (`compat/mixin/SodiumLightDataMixin`, on `LightDataAccess#compute`, 0.5.13, sparing a word marked full and solid). That hook is
  named by its class, applies only with Sodium 0.5 installed (the line whose packed word it writes), and is not required: a Sodium whose
  code differs only leaves the land unlit by films, and bodies keep their light. Under a shader pack, the pack lights what it reads, as
  it does any block light.
- **The light's own clock never goes back.** It is the world's, read once a client tick, but held where the server sets a client's clock
  back. A light read straight from it once stepped the land 9, 6, 9 (step L's technical review, round 1).
- **Each light** is a point or an upright line (a pillar), at a level from 0 to 15, as the game's.
  - Its level holds across its own width (a big fire, the pillar's or the blast's, is as bright across it as at its middle), then
    falls by one a block beyond it.
  - Why the width: from a point, the game's fall-off left the land round the pillar barely lit from 24 blocks at night. The levels that
    show at night, 6 and up, reached only 7 blocks round, and the pillar's own glow covered most of them (step L's first final set).
  - It passes through blocks, as every drawn light does.
  - Its strength follows its effect's own moment, so no light outlives its moment. A short version's light eases in and out with the
    rest of its picture.
- **The hero film's lights** (story ticks, level, width; `FilmLight#film`):
  - the runic array under the player, 33 to 125, level 15, 3 blocks: it lights the blink's face from below, under a roof too (at 10 the
    face read barely above a silhouette under the film's opening darkness; at 13, a third of full brightness);
  - the body as the threads and streaks pour in, 110 to 214, 12, 1 block (at 9 the seated body stayed a black shape in the gold);
  - the violet heartbeat, 208 to 242, 8;
  - the pillar of fire, a line from the feet 24 blocks up, 240 to 385, 15 at the strike, 5 blocks: the land is lit about 14 blocks
    round at night. It burns as the drawn pillar does: whole to 332, narrowing to a fifth of itself by 352 (the ghost of a beam), gone
    with it by 385 (out by 345, it left the grass dark under a column still burning whole: step L's visual review, round 2);
  - the small soul burning to gold, at its head, 368 to 454, 9;
  - the orb and the star's birth where the soul collapsed, 450 to 528, 12, 2 blocks;
  - the blast, 527 to 562, 15, 6 blocks;
  - the golden soul standing above the body, 558 to 668, 10, 1 block;
  - the merge and the aura's rings, 654 to 693, 12, 2 blocks;
  - the violet pillar, 675 to 705, 13, 3 blocks;
  - the renewal setting out, 700 to 735, 8, 3 blocks;
  - the gold strands at the end, 735 to 790, 11, 2 blocks (the face in the hero shot).
- **The stage flourish's:** its pillar, a line 16 blocks up from the feet at the strike, thinning with it, 15, 3 blocks; then the
  strands' glow round the body, 9, 1 block. They go with the player as the flourish does.
- **The land is built again round a light as it changes**, at most every 3 ticks while any change, at once when the last one goes, so
  the land is never left lit after its film. Its sections within a light's reach, before and after, inside the world's height and
  within the render distance of the player (whom the game's view is centred on; a film's camera stands up to 150 blocks off), are
  marked for building (vanilla's and Sodium's renderers both rebuild them; a section out of view is built when it comes into view,
  with the light as it is then). When the last light goes, every section the old lights reached is marked, with no limit, so a film
  skipped, stopped or dropped leaves no land lit (step L's technical review, round 3, found the limit centred on the camera). With
  vanilla's Chunk Builder option set to "Fully Blocking", the game builds the sections near the camera on the render thread itself,
  those included.

Code: client `cinematic/FilmLight` (the lights, their table, the rebuilding), `StageFlourish#lights`; `mixin/RenderChunkRegionMixin`,
`mixin/LevelRendererMixin`, `mixin/EntityRendererMixin`; `compat/SodiumMixinPlugin`, `compat/mixin/SodiumLightDataMixin`
(`defying-the-heavens.sodium.mixins.json`).

Found with it, in the short's hand-back in the Netherworld: a ghost-path player's own body of light was drawn round the film's camera as
it came into their eyes, so its last ticks showed a violet flash. A detached camera inside one's own body no longer draws it
(`SoulRenderer#render`).

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
