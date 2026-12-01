package com.example.defyingtheheavens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A sect: its grounds (the posts its members keep, from the structure's blueprint), its shared alignment, and its members,
 * kept here (in {@link SectData}) whether or not their chunks are loaded, so titles and repopulation always see everyone.
 * <p>
 * <b>Titles</b> follow cultivation within the sect ({@link #recalculateTitles}), recalculated whenever a member advances,
 * dies or leaves: the strongest is the Sect Master, then the next tenth Grand Elders, the next fifth Elders, the next
 * three tenths Inner Disciples, and the rest Outer Disciples.
 * <p>
 * <b>Population.</b> A member killed by a player is never replaced (the sect's {@link #capacity} drops for good, so a sect can't
 * be farmed). One who dies otherwise, or leaves (reaching Heavenly Being), is replaced after a few days by an Outer Disciple
 * at the realm's lowest rank (Qi Refining below, Core Formation in the Upper Realm), unless a cultivator newly ascended to the
 * Upper Realm has {@link #reserved} the slot: then that disciple is called off and the newcomer comes instead. A full sect
 * takes such a newcomer too, letting its weakest member go to make room (see {@link #canTakeIn}). A sect whose last member
 * dies is {@link #extinct} and never repopulates.
 */
public final class Sect {
	/** A replacement disciple arrives this many ticks (2-4 Minecraft days) after a member is lost to anything but a player. */
	public static final long REPLACEMENT_MIN = 48_000;
	public static final long REPLACEMENT_SPREAD = 48_000;

	public static final class Member {
		public final UUID id;
		public int rank;
		public double cultivation;
		public NpcTitle title = NpcTitle.OUTER_DISCIPLE;
		public int home;
		/**
		 * Where it stands, kept up every second it ticks and set as its land unloads (it can't move while unloaded, so this
		 * is where it is): where to wake it if it is let go meanwhile (see {@link LetGo}). Null until first known.
		 */
		public BlockPos lastAt;

		Member(UUID id, int rank, int home) {
			this.id = id;
			this.rank = rank;
			this.home = home;
		}
	}

	/**
	 * A member let go for a newcomer while its land was unloaded (SectManager#admit), still standing in the grounds: its
	 * land is woken until it has set off (SectManager#rouse). Where it last stood, its home, and how many looks so far.
	 */
	public static final class LetGo {
		public final BlockPos lastAt;
		public final int home;
		public int looks;

		public LetGo(BlockPos lastAt, int home) {
			this.lastAt = lastAt;
			this.home = home;
		}
	}

	/**
	 * Where things are. ALTAR: the Altar of Heaven's Heaven Altar block, then where one kneels before it (see NpcLife). WAY:
	 * points along the paved ways, to walk by (see {@link #waypoints}). TRAINING: the training ground's sparring ring, then its
	 * drill spots.
	 */
	public enum Post { MASTER_SEAT, MEDITATION, TREASURY, CORE, DWELLING, COURTYARD, GATE, GATE_GUARD, ALTAR, WAY, TRAINING }

	/**
	 * A player of the sect (SectMembership): their last known name, when they joined (game time), and how often they have laid
	 * hands on the treasury below Elder (a warning, then cast out).
	 */
	public static final class Disciple {
		public final UUID id;
		public String name;
		public long joined;
		public int treasuryTries;
		/** What the sect owes them for its missions (SectMissions), to spend at its board's exchange (SectExchange); and all they ever earned of it. */
		public int contribution, earned;
		/** The game day their postings on the board went up, the postings, the missions they have taken, and the next mission's number. */
		public long postedDay = -1;
		public final List<SectMissions.Mission> postings = new ArrayList<>();
		public final List<SectMissions.Mission> taken = new ArrayList<>();
		public int nextMission = 1;
		/** The kinds of mission they have seen through (a bit for each SectMissions.Kind). */
		public int kindsDone;
		/** The game day of their last exchange at the board, and how many of each ware they had that day (SectExchange). */
		public long boughtDay = -1;
		public final Map<String, Integer> bought = new HashMap<>();

		public Disciple(UUID id, String name, long joined) {
			this.id = id;
			this.name = name;
			this.joined = joined;
		}
	}

	public final UUID id;
	public String name = "";
	public ResourceKey<Level> dimension = Level.OVERWORLD;
	public BlockPos core = BlockPos.ZERO;
	public int barrierRadius = 48;
	public int alignment;
	/**
	 * Its people's race: a sect of men (HUMAN), or a demon clan (one of the demon races, all its members of it: the user's design,
	 * 2026-10-23), in its den (DenStructure), cultivating the Demon Path, its element its race's.
	 */
	public Bloodline race = Bloodline.HUMAN;
	/**
	 * A body sect (the user's "Go, with body sects", 2026-11-01: one new sect of men in BodyCultivators#SECT_IN): every member of it a body
	 * cultivator (CultivatorNpc#isBodyCultivator), its library and master's hall keeping the body's manuals, its door open only to those who walk
	 * the Body Path (SectMembership#refusal). Decided with its plan (SectStructure), never after.
	 */
	public boolean body;
	public int capacity;
	public boolean extinct;
	/** The barrier is down against the sect's will (out of qi, shattered or its core destroyed) since this game time; -1 if up. */
	public long barrierDownSince = -1;
	/** The last time an Elder or Grand Elder fell: the Sect Master takes the field for a while after. */
	public long elderFellAt = -1;
	public BoundingBox bounds = new BoundingBox(BlockPos.ZERO);
	public BoundingBox treasury = new BoundingBox(BlockPos.ZERO);
	public final Map<UUID, Member> members = new LinkedHashMap<>();
	/** Its players (SectMembership), kept apart from the cultivators: they hold no post and take no member's slot. */
	public final Map<UUID, Disciple> disciples = new LinkedHashMap<>();
	/** Players who left it, or were cast out, and until when (game time) it won't take them back. */
	public final Map<UUID, Long> barredUntil = new HashMap<>();
	public final List<Long> replacements = new ArrayList<>();
	/** Slots held for cultivators on their way to join (see SectManager#reserve), and until when (game time). */
	public final Map<UUID, Long> reserved = new HashMap<>();
	/** Members let go for a newcomer while unloaded, to be woken so they set off now (see {@link LetGo}). */
	public final Map<UUID, LetGo> letGo = new HashMap<>();
	public final Map<Post, List<BlockPos>> posts = new EnumMap<>(Post.class);
	/** What the sect as a whole thinks of each player, added to every member's own regard (see {@link Regard}); never fades. */
	public final Map<UUID, Integer> standing = new HashMap<>();
	/** The treasury's seal (SectManager#treasurySeal) is broken until this game time, when its elders cast it anew; -1 if whole. */
	public long sealBrokenUntil = -1;
	/** The game day each player last robbed the treasury (today's only): it counts against them once a day, not per block. */
	public final Map<UUID, Long> robbedDay = new HashMap<>();
	/**
	 * Spirit stones (in Low stones) the sect keeps for its members' Rituals to the Heavens (see NpcLife): stocked for each
	 * member to make one Proper offering, and topped up by one a day. -1 until first stocked.
	 */
	public int offerings = -1;
	public long offeringsDay = -1;
	/**
	 * Its mission board (SectMissions#layBoards), set on its plaza by its Formation Core; null until laid. Found gone, the game day it was
	 * missed: it is set up again the day after.
	 */
	public BlockPos board;
	public long boardGoneDay = -1;
	/** Its Ranking Stele beside its board (SectMissions#laySteles, Rankings): null until looked for, BlockPos.ZERO when there was no room. */
	public BlockPos stele;
	/**
	 * A sect founded by a player (PlayerSects: the user's "Build as designed", 2026-11-10): its founder, the Sect Master (no cultivator holds the
	 * seat), and their name. Null for the world's own sects.
	 */
	public UUID founder;
	public String founderName = "";
	/** A player's sect: the tribute its disciples have paid (Low stones' worth) and the game day it was last reckoned; when its next aspirant comes. */
	public long tribute, tributeDay = -1, nextArrival = -1;
	/** A player's sect: players its founder has invited, and until when (game time) each invitation stands. */
	public final Map<UUID, Long> invited = new HashMap<>();
	/** A player's sect: its people sent out on errands by its founder (SectErrands), by the member's id. */
	public final Map<UUID, SectErrands.Errand> errands = new HashMap<>();
	/** ...the spoils they brought back, waiting at its core (collected with the tribute: PlayerSects#collect). */
	public final List<net.minecraft.world.item.ItemStack> spoils = new ArrayList<>();
	/** ...those resting from wounds taken on an errand, and until when (game time). */
	public final Map<UUID, Long> resting = new HashMap<>();

	/** Founded by a player (PlayerSects), its Sect Master that player. */
	public boolean isPlayers() { return founder != null; }

	/**
	 * The element the sect cultivates (QiElement, one of the five): its heaven methods are that element's, its elders teach them
	 * (CultivatorNpc#heavenMethod). Picked from who the sect is, so it never changes and needs no saving.
	 */
	public QiElement element() {
		if (isClan()) return DemonPath.element(race); // a clan's blood's (Tiger Metal, Lizard Earth, Fox Fire, Dragon Wood)
		return QiElement.five()[(int) Math.floorMod(id.getMostSignificantBits() ^ id.getLeastSignificantBits(), 5L)];
	}

	/** A demon clan: its people of one demon race ({@link #race}). */
	public boolean isClan() { return race.isBeast(); }

	/** One of the Great Void's Holy Lands (HolyLands): its master its Patriarch. */
	public boolean isHoly() { return dimension != null && HolyLands.isHolyLand(dimension); }

	/** One of the Immortal Realm's immortal sects (ImmortalSects): its master its Sect Lord. */
	public boolean isImmortal() { return dimension != null && ImmortalSects.isImmortalSect(dimension); }

	public Sect(UUID id) {
		this.id = id;
		for (Post post : Post.values()) posts.put(post, new ArrayList<>());
	}

	public List<BlockPos> posts(Post post) { return posts.get(post); }

	public int standing(UUID player) { return standing.getOrDefault(player, 0); }

	public void changeStanding(UUID player, int delta) {
		int value = Regard.clamp(standing(player) + delta);
		if (value == 0) standing.remove(player);
		else standing.put(player, value);
	}

	public BlockPos post(Post post, int index) {
		List<BlockPos> list = posts.get(post);
		return list.isEmpty() ? core : list.get(Math.floorMod(index, list.size()));
	}

	/**
	 * Member {@code index}'s home: an elder's house, or for a disciple a mat in the meditation hall (the master's is the seat
	 * in the main hall; see SectStructure).
	 */
	public BlockPos dwelling(int index) {
		if (index < 0) return post(Post.MASTER_SEAT, 0);
		return post(Post.DWELLING, index);
	}

	public int territoryRadius() { return barrierRadius + CultivatorNpc.TERRITORY_MARGIN; }

	/** Within the sect's territory (sideways from the core; height doesn't matter). */
	public boolean inTerritory(BlockPos pos) {
		double dx = pos.getX() - core.getX(), dz = pos.getZ() - core.getZ();
		return dx * dx + dz * dz <= (double) territoryRadius() * territoryRadius();
	}

	public boolean isBarrierDown() { return barrierDownSince >= 0; }

	/** Member slots nobody fills or has reserved: room for a newcomer. */
	public int openSlots() { return capacity - members.size() - reserved.size(); }

	/**
	 * Whether the sect would take in a newcomer of {@code rank}: into a free slot, or, full but with no one else on the way,
	 * by letting its weakest member go, if that one is weaker than the newcomer (see {@link #weakestBelow}).
	 */
	public boolean canTakeIn(int rank) {
		return openSlots() > 0 || members.size() >= capacity && reserved.isEmpty() && weakestBelow(rank) != null;
	}

	/** The least senior member weaker than {@code rank}, never the Sect Master; null if there is none. */
	public Member weakestBelow(int rank) {
		Member weakest = null;
		for (Member member : members.values()) {
			if (member.rank >= rank || member.title == NpcTitle.SECT_MASTER) continue;
			if (weakest == null || SENIORITY.compare(member, weakest) > 0) weakest = member;
		}
		return weakest;
	}

	/** The lowest dwelling index no member holds (or a shared one when they are all taken). */
	public int freeHome() {
		int count = Math.max(1, posts(Post.DWELLING).size());
		for (int i = 0; i < count; i++) {
			final int index = i;
			if (members.values().stream().noneMatch(m -> m.home == index)) return i;
		}
		return members.size() % count;
	}

	// --- Titles ---

	/** How many of {@code n} members hold each title, strongest first. */
	public static EnumMap<NpcTitle, Integer> titleCounts(int n) {
		EnumMap<NpcTitle, Integer> counts = new EnumMap<>(NpcTitle.class);
		if (n <= 0) return counts;
		int left = n - 1;
		counts.put(NpcTitle.SECT_MASTER, 1);
		int grand = n >= 6 ? Math.max(1, (int) Math.round(n * 0.1)) : 0;
		grand = Math.min(grand, left);
		left -= grand;
		int elders = Math.min(left, (int) Math.round(n * 0.2));
		left -= elders;
		int inner = Math.min(left, (int) Math.round(n * 0.3));
		left -= inner;
		counts.put(NpcTitle.GRAND_ELDER, grand);
		counts.put(NpcTitle.ELDER, elders);
		counts.put(NpcTitle.INNER_DISCIPLE, inner);
		counts.put(NpcTitle.OUTER_DISCIPLE, left);
		return counts;
	}

	/** The order of seniority: higher rank first, then more cultivation, then a fixed tiebreak. */
	public static final Comparator<Member> SENIORITY = Comparator.comparingInt((Member m) -> m.rank).reversed()
			.thenComparing(Comparator.comparingDouble((Member m) -> m.cultivation).reversed())
			.thenComparing(m -> m.id);

	/**
	 * Hands out the titles by seniority. @return true if anyone's title changed
	 */
	public boolean recalculateTitles() {
		List<Member> ordered = new ArrayList<>(members.values());
		ordered.sort(SENIORITY);
		// A player's sect (PlayerSects): its founder holds the master's seat, counted among them, and its cultivators share out the rest (a Grand
		// Elder at most).
		EnumMap<NpcTitle, Integer> counts = titleCounts(ordered.size() + (isPlayers() ? 1 : 0));
		if (isPlayers()) counts.remove(NpcTitle.SECT_MASTER);
		boolean changed = false;
		int i = 0;
		for (NpcTitle title : new NpcTitle[] {NpcTitle.SECT_MASTER, NpcTitle.GRAND_ELDER, NpcTitle.ELDER, NpcTitle.INNER_DISCIPLE, NpcTitle.OUTER_DISCIPLE}) {
			int count = counts.getOrDefault(title, 0);
			for (int k = 0; k < count && i < ordered.size(); k++, i++) {
				Member member = ordered.get(i);
				if (member.title != title) {
					member.title = title;
					changed = true;
				}
			}
		}
		return changed;
	}

	/**
	 * The title one of {@code rank} and {@code cultivation} would hold among the members (by seniority, the members as they are
	 * and one more): a player's (SectMembership). Never the Sect Master's, whose seat is a cultivator's: the strongest player is
	 * a Grand Elder (an Elder, in a sect too small for Grand Elders).
	 */
	public NpcTitle titleAmong(int rank, double cultivation) {
		int above = 0;
		for (Member member : members.values()) {
			if (member.rank > rank || member.rank == rank && member.cultivation > cultivation) above++;
		}
		// In a player's sect its founder sits above everyone in the master's seat (SectMembership#titleOf gives them that seat).
		if (isPlayers()) above++;
		EnumMap<NpcTitle, Integer> counts = titleCounts(members.size() + 1 + (isPlayers() ? 1 : 0));
		int reached = 0;
		for (NpcTitle title : new NpcTitle[] {NpcTitle.SECT_MASTER, NpcTitle.GRAND_ELDER, NpcTitle.ELDER, NpcTitle.INNER_DISCIPLE, NpcTitle.OUTER_DISCIPLE}) {
			reached += counts.getOrDefault(title, 0);
			if (above >= reached) continue;
			if (title != NpcTitle.SECT_MASTER) return title;
			return counts.getOrDefault(NpcTitle.GRAND_ELDER, 0) > 0 ? NpcTitle.GRAND_ELDER : NpcTitle.ELDER;
		}
		return NpcTitle.OUTER_DISCIPLE;
	}

	/** The current Sect Master, or null for an empty sect. */
	public Member master() {
		return members.values().stream().filter(m -> m.title == NpcTitle.SECT_MASTER).findFirst().orElse(null);
	}

	/**
	 * Where this member stands guard or sits, by title: elders spread over the treasury and the core, in seniority order; the
	 * gate guards at the gates (see {@link #guardPost}); anyone else at home.
	 */
	public BlockPos dutyPost(Member member) {
		if (member.title == NpcTitle.SECT_MASTER) return post(Post.MASTER_SEAT, 0);
		if (member.title == NpcTitle.GRAND_ELDER || member.title == NpcTitle.ELDER) {
			List<Member> elders = new ArrayList<>(members.values().stream().filter(m -> m.title == NpcTitle.GRAND_ELDER || m.title == NpcTitle.ELDER).toList());
			elders.sort(SENIORITY);
			int index = elders.indexOf(member);
			return index % 2 == 0 ? post(Post.TREASURY, index / 2) : post(Post.CORE, index / 2);
		}
		BlockPos guard = guardPost(member);
		return guard != null ? guard : dwelling(member.home);
	}

	/**
	 * Where this member stands as a gate guard, or null if it is not one: the strongest Outer Disciples, in seniority order,
	 * take the gate-guard posts (two at the gate, then one at each torii, then the second at each; see SectStructure) for as
	 * many posts as there are. Sects laid out before gate guards existed have none.
	 */
	public BlockPos guardPost(Member member) {
		return guardPost(member, false);
	}

	/**
	 * Where this member stands on the day watch, or ({@code night}) the night watch. With outer disciples enough for two watches
	 * the next ones in seniority keep the night (see NpcLife: they sleep through the morning after); otherwise the day's guards
	 * keep the gates all night too.
	 */
	public BlockPos guardPost(Member member, boolean night) {
		if (member.title != NpcTitle.OUTER_DISCIPLE) return null;
		List<BlockPos> guards = posts(Post.GATE_GUARD);
		if (guards.isEmpty()) return null;
		List<Member> outer = new ArrayList<>(members.values().stream().filter(m -> m.title == NpcTitle.OUTER_DISCIPLE).toList());
		outer.sort(SENIORITY);
		int index = outer.indexOf(member);
		if (night && outer.size() >= 2 * guards.size()) index -= guards.size();
		return index >= 0 && index < guards.size() ? outsideBarrier(guards.get(index)) : null;
	}

	/**
	 * A gate guard's post kept outside the barrier, where those who come to the gate can reach the guard (to buy a pass, say): in the Great
	 * Void a Holy Land's or Demon Palace's barrier, a circle about its core round every building, runs past its front gate (the palace
	 * behind the core reaches as far), so its guards' posts before the gate lay inside it (the user, 2026-12-01: "i cant get to the main gate
	 * to buy a pass"). Moved out along the way from the core to 3 past the barrier; the guard finds the ground there. Elsewhere as laid
	 * (a sect's gates stand outside its barrier already; an immortal sect's islands leave nowhere farther out to stand).
	 */
	private BlockPos outsideBarrier(BlockPos post) {
		if (barrierRadius <= 0 || !ModDimensions.isGreatVoid(dimension)) return post;
		double dx = post.getX() - core.getX(), dz = post.getZ() - core.getZ(), d = Math.sqrt(dx * dx + dz * dz);
		if (d < 0.5 || d >= barrierRadius + 2) return post;
		double k = (barrierRadius + 3) / d;
		return new BlockPos(core.getX() + (int) Math.round(dx * k), post.getY(), core.getZ() + (int) Math.round(dz * k));
	}

	// --- Saving ---

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putUUID("Id", id);
		tag.putString("Name", name);
		tag.putString("Dimension", dimension.location().toString());
		tag.putLong("Core", core.asLong());
		tag.putInt("BarrierRadius", barrierRadius);
		tag.putInt("Alignment", alignment);
		if (isClan()) tag.putString("Race", race.getId());
		if (body) tag.putBoolean("Body", true);
		tag.putInt("Capacity", capacity);
		tag.putBoolean("Extinct", extinct);
		tag.putLong("BarrierDownSince", barrierDownSince);
		tag.putLong("ElderFellAt", elderFellAt);
		tag.putIntArray("Bounds", new int[] {bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ()});
		tag.putIntArray("Treasury", new int[] {treasury.minX(), treasury.minY(), treasury.minZ(), treasury.maxX(), treasury.maxY(), treasury.maxZ()});
		ListTag list = new ListTag();
		for (Member member : members.values()) {
			CompoundTag m = new CompoundTag();
			m.putUUID("Id", member.id);
			m.putInt("Rank", member.rank);
			m.putDouble("Cultivation", member.cultivation);
			m.putInt("Title", member.title.ordinal());
			m.putInt("Home", member.home);
			if (member.lastAt != null) m.putLong("LastAt", member.lastAt.asLong());
			list.add(m);
		}
		tag.put("Members", list);
		ListTag letGoList = new ListTag();
		for (Map.Entry<UUID, LetGo> entry : letGo.entrySet()) {
			CompoundTag g = new CompoundTag();
			g.putUUID("Cultivator", entry.getKey());
			if (entry.getValue().lastAt != null) g.putLong("LastAt", entry.getValue().lastAt.asLong());
			g.putInt("Home", entry.getValue().home);
			g.putInt("Looks", entry.getValue().looks);
			letGoList.add(g);
		}
		tag.put("LetGo", letGoList);
		tag.put("Replacements", new LongArrayTag(replacements.stream().mapToLong(Long::longValue).toArray()));
		ListTag reservedList = new ListTag();
		for (Map.Entry<UUID, Long> entry : reserved.entrySet()) {
			CompoundTag r = new CompoundTag();
			r.putUUID("Cultivator", entry.getKey());
			r.putLong("Until", entry.getValue());
			reservedList.add(r);
		}
		tag.put("Reserved", reservedList);
		CompoundTag postTag = new CompoundTag();
		for (Map.Entry<Post, List<BlockPos>> entry : posts.entrySet()) {
			postTag.put(entry.getKey().name(), new LongArrayTag(entry.getValue().stream().mapToLong(BlockPos::asLong).toArray()));
		}
		tag.put("Posts", postTag);
		ListTag standingList = new ListTag();
		for (Map.Entry<UUID, Integer> entry : standing.entrySet()) {
			CompoundTag s = new CompoundTag();
			s.putUUID("Player", entry.getKey());
			s.putInt("Value", entry.getValue());
			standingList.add(s);
		}
		tag.put("Standing", standingList);
		ListTag robbedList = new ListTag();
		for (Map.Entry<UUID, Long> entry : robbedDay.entrySet()) {
			CompoundTag r = new CompoundTag();
			r.putUUID("Player", entry.getKey());
			r.putLong("Day", entry.getValue());
			robbedList.add(r);
		}
		tag.put("Robbed", robbedList);
		tag.putLong("SealBrokenUntil", sealBrokenUntil);
		tag.putInt("Offerings", offerings);
		tag.putLong("OfferingsDay", offeringsDay);
		ListTag discipleList = new ListTag();
		for (Disciple disciple : disciples.values()) {
			CompoundTag d = new CompoundTag();
			d.putUUID("Player", disciple.id);
			d.putString("Name", disciple.name);
			d.putLong("Joined", disciple.joined);
			d.putInt("TreasuryTries", disciple.treasuryTries);
			SectMissions.save(disciple, d);
			discipleList.add(d);
		}
		tag.put("Disciples", discipleList);
		ListTag barredList = new ListTag();
		for (Map.Entry<UUID, Long> entry : barredUntil.entrySet()) {
			CompoundTag b = new CompoundTag();
			b.putUUID("Player", entry.getKey());
			b.putLong("Until", entry.getValue());
			barredList.add(b);
		}
		tag.put("Barred", barredList);
		if (board != null) tag.putLong("Board", board.asLong());
		tag.putLong("BoardGoneDay", boardGoneDay);
		if (stele != null) tag.putLong("Stele", stele.asLong());
		if (founder != null) {
			tag.putUUID("Founder", founder);
			tag.putString("FounderName", founderName);
			tag.putLong("Tribute", tribute);
			tag.putLong("TributeDay", tributeDay);
			tag.putLong("NextArrival", nextArrival);
			ListTag invitedList = new ListTag();
			for (Map.Entry<UUID, Long> entry : invited.entrySet()) {
				CompoundTag i = new CompoundTag();
				i.putUUID("Player", entry.getKey());
				i.putLong("Until", entry.getValue());
				invitedList.add(i);
			}
			tag.put("Invited", invitedList);
			// Its people sent out (SectErrands), the spoils they brought back, those resting from wounds.
			ListTag errandList = new ListTag();
			for (Map.Entry<UUID, SectErrands.Errand> entry : errands.entrySet()) {
				CompoundTag e = entry.getValue().save();
				e.putUUID("Member", entry.getKey());
				errandList.add(e);
			}
			tag.put("Errands", errandList);
			ListTag spoilList = new ListTag();
			for (net.minecraft.world.item.ItemStack stack : spoils) spoilList.add(stack.save(new CompoundTag()));
			tag.put("Spoils", spoilList);
			ListTag restingList = new ListTag();
			for (Map.Entry<UUID, Long> entry : resting.entrySet()) {
				CompoundTag r = new CompoundTag();
				r.putUUID("Member", entry.getKey());
				r.putLong("Until", entry.getValue());
				restingList.add(r);
			}
			tag.put("Resting", restingList);
		}
		return tag;
	}

	public static Sect load(CompoundTag tag) {
		Sect sect = new Sect(tag.getUUID("Id"));
		sect.name = tag.getString("Name");
		ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("Dimension"));
		sect.dimension = dimension == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, dimension);
		sect.core = BlockPos.of(tag.getLong("Core"));
		sect.barrierRadius = tag.getInt("BarrierRadius");
		sect.alignment = tag.getInt("Alignment");
		if (tag.contains("Race")) sect.race = Bloodline.byId(tag.getString("Race"));
		sect.body = tag.getBoolean("Body") && !sect.isClan();
		sect.capacity = tag.getInt("Capacity");
		sect.extinct = tag.getBoolean("Extinct");
		sect.barrierDownSince = tag.getLong("BarrierDownSince");
		sect.elderFellAt = tag.getLong("ElderFellAt");
		sect.bounds = box(tag.getIntArray("Bounds"), sect.core);
		sect.treasury = box(tag.getIntArray("Treasury"), sect.core);
		ListTag list = tag.getList("Members", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag m = list.getCompound(i);
			Member member = new Member(m.getUUID("Id"), m.getInt("Rank"), m.getInt("Home"));
			member.cultivation = m.getDouble("Cultivation");
			member.title = NpcTitle.byIndex(m.getInt("Title"));
			if (m.contains("LastAt")) member.lastAt = BlockPos.of(m.getLong("LastAt"));
			sect.members.put(member.id, member);
		}
		ListTag letGoList = tag.getList("LetGo", Tag.TAG_COMPOUND);
		for (int i = 0; i < letGoList.size(); i++) {
			CompoundTag g = letGoList.getCompound(i);
			if (!g.hasUUID("Cultivator")) continue;
			LetGo gone = new LetGo(g.contains("LastAt") ? BlockPos.of(g.getLong("LastAt")) : null, g.getInt("Home"));
			gone.looks = g.getInt("Looks");
			sect.letGo.put(g.getUUID("Cultivator"), gone);
		}
		for (long time : tag.getLongArray("Replacements")) sect.replacements.add(time);
		ListTag reservedList = tag.getList("Reserved", Tag.TAG_COMPOUND);
		for (int i = 0; i < reservedList.size(); i++) {
			CompoundTag r = reservedList.getCompound(i);
			if (r.hasUUID("Cultivator")) sect.reserved.put(r.getUUID("Cultivator"), r.getLong("Until"));
		}
		CompoundTag postTag = tag.getCompound("Posts");
		for (Post post : Post.values()) {
			for (long pos : postTag.getLongArray(post.name())) sect.posts.get(post).add(BlockPos.of(pos));
		}
		ListTag standingList = tag.getList("Standing", Tag.TAG_COMPOUND);
		for (int i = 0; i < standingList.size(); i++) {
			CompoundTag s = standingList.getCompound(i);
			if (s.hasUUID("Player")) sect.standing.put(s.getUUID("Player"), s.getInt("Value"));
		}
		ListTag robbedList = tag.getList("Robbed", Tag.TAG_COMPOUND);
		for (int i = 0; i < robbedList.size(); i++) {
			CompoundTag r = robbedList.getCompound(i);
			if (r.hasUUID("Player")) sect.robbedDay.put(r.getUUID("Player"), r.getLong("Day"));
		}
		sect.sealBrokenUntil = tag.contains("SealBrokenUntil") ? tag.getLong("SealBrokenUntil") : -1;
		// Sects from before the ritual are stocked when first asked (see takeOffering).
		sect.offerings = tag.contains("Offerings") ? tag.getInt("Offerings") : -1;
		sect.offeringsDay = tag.contains("OfferingsDay") ? tag.getLong("OfferingsDay") : -1;
		ListTag discipleList = tag.getList("Disciples", Tag.TAG_COMPOUND);
		for (int i = 0; i < discipleList.size(); i++) {
			CompoundTag d = discipleList.getCompound(i);
			if (!d.hasUUID("Player")) continue;
			Disciple disciple = new Disciple(d.getUUID("Player"), d.getString("Name"), d.getLong("Joined"));
			disciple.treasuryTries = d.getInt("TreasuryTries");
			SectMissions.load(disciple, d);
			sect.disciples.put(disciple.id, disciple);
		}
		ListTag barredList = tag.getList("Barred", Tag.TAG_COMPOUND);
		for (int i = 0; i < barredList.size(); i++) {
			CompoundTag b = barredList.getCompound(i);
			if (b.hasUUID("Player")) sect.barredUntil.put(b.getUUID("Player"), b.getLong("Until"));
		}
		if (tag.contains("Board")) sect.board = BlockPos.of(tag.getLong("Board"));
		sect.boardGoneDay = tag.contains("BoardGoneDay") ? tag.getLong("BoardGoneDay") : -1;
		if (tag.contains("Stele")) sect.stele = BlockPos.of(tag.getLong("Stele"));
		if (tag.hasUUID("Founder")) {
			sect.founder = tag.getUUID("Founder");
			sect.founderName = tag.getString("FounderName");
			sect.tribute = tag.getLong("Tribute");
			sect.tributeDay = tag.getLong("TributeDay");
			sect.nextArrival = tag.getLong("NextArrival");
			ListTag invitedList = tag.getList("Invited", Tag.TAG_COMPOUND);
			for (int i = 0; i < invitedList.size(); i++) {
				CompoundTag inv = invitedList.getCompound(i);
				if (inv.hasUUID("Player")) sect.invited.put(inv.getUUID("Player"), inv.getLong("Until"));
			}
			ListTag errandList = tag.getList("Errands", Tag.TAG_COMPOUND);
			for (int i = 0; i < errandList.size(); i++) {
				CompoundTag e = errandList.getCompound(i);
				SectErrands.Errand errand = SectErrands.Errand.load(e);
				if (errand != null && e.hasUUID("Member")) sect.errands.put(e.getUUID("Member"), errand);
			}
			ListTag spoilList = tag.getList("Spoils", Tag.TAG_COMPOUND);
			for (int i = 0; i < spoilList.size(); i++) {
				net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.of(spoilList.getCompound(i));
				if (!stack.isEmpty()) sect.spoils.add(stack);
			}
			ListTag restingList = tag.getList("Resting", Tag.TAG_COMPOUND);
			for (int i = 0; i < restingList.size(); i++) {
				CompoundTag r = restingList.getCompound(i);
				if (r.hasUUID("Member")) sect.resting.put(r.getUUID("Member"), r.getLong("Until"));
			}
		}
		return sect;
	}

	// --- The Ritual to the Heavens ---

	/**
	 * The offering a member makes at the Ritual to the Heavens, from the sect's store: the cheapest that counts (a Proper
	 * one, a Mid stone's worth), or nothing if the store has run dry. The store starts with one for each member it can hold and
	 * gains one a day (on {@code today}, a game day), up to twice that. @return the worth offered (Low stones)
	 */
	public double takeOffering(long today) {
		double proper = HeavenAltar.Offering.PROPER.minWorth;
		int stock = (int) proper * Math.max(1, capacity);
		if (offerings < 0) {
			offerings = stock;
			offeringsDay = today;
		}
		if (today > offeringsDay) {
			offerings = (int) Math.min(2L * stock, offerings + (today - offeringsDay) * (long) proper);
			offeringsDay = today;
		}
		if (offerings < proper) return 0;
		offerings -= (int) proper;
		return proper;
	}

	/** The sect's Altar of Heaven (its Heaven Altar block), or null for a sect laid out before it had one. */
	public BlockPos altar() {
		List<BlockPos> list = posts(Post.ALTAR);
		return list.isEmpty() ? null : list.get(0);
	}

	/** Where a member kneels for the ritual: before the altar, or (with none) by the core on the plaza. */
	public BlockPos altarKneel() {
		List<BlockPos> list = posts(Post.ALTAR);
		return list.size() >= 2 ? list.get(1) : null;
	}

	/**
	 * Points to walk by: along the paved ways (sects laid out since they were recorded), the courtyards, the gate and the
	 * plaza. A walker that can't make its way straight goes by these (CultivatorGoals#walkToward).
	 */
	public List<BlockPos> waypoints() {
		List<BlockPos> points = new ArrayList<>(posts(Post.WAY));
		points.addAll(posts(Post.COURTYARD));
		points.addAll(posts(Post.GATE));
		points.add(core);
		return points;
	}

	/** The training ground's sparring ring, or null for a sect laid out before it had one. */
	public BlockPos sparringRing() {
		List<BlockPos> list = posts(Post.TRAINING);
		return list.isEmpty() ? null : list.get(0);
	}

	/** The training ground's drill spots (empty for a sect laid out before it had one). */
	public List<BlockPos> drillSpots() {
		List<BlockPos> list = posts(Post.TRAINING);
		return list.size() <= 1 ? List.of() : list.subList(1, list.size());
	}

	/** How grand the sect's altar was built (by the size of the sect), for rituals worked out off-screen. */
	public HeavenAltar.Grandeur altarGrandeur() {
		if (altar() == null) return HeavenAltar.Grandeur.HUMBLE;
		return capacity <= 12 ? HeavenAltar.Grandeur.MODEST : capacity <= 16 ? HeavenAltar.Grandeur.GRAND : HeavenAltar.Grandeur.MAGNIFICENT;
	}

	private static BoundingBox box(int[] values, BlockPos fallback) {
		return values.length == 6 ? new BoundingBox(values[0], values[1], values[2], values[3], values[4], values[5]) : new BoundingBox(fallback);
	}
}
