package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.AstralVisits;
import com.example.defyingtheheavens.ModDimensions;
import com.example.defyingtheheavens.ModLang;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;

/**
 * Star Sight and courses (the user's ask, 2026-11-23, the Astral brief's Part B), in space only:
 * <ul>
 *   <li><b>Star Sight.</b> The crosshair resting within {@link #CONE} of a real star (within {@link #SYSTEM_REACH} of a star, of one of its
 *   planets too) for {@link #DWELL} ticks puts a small bracket round it and, beside it, its name, how far, how long at one's sprint, its
 *   planets as small marks of their kinds (the habitable ones ringed in jade) and whether one has been there; a planet shows its kind
 *   and qi and whether one has landed; a corpse realm (Part F; at any distance since 2026-12-01) its own mark (a bone over the bracket), what
 *   it was, its unrest in words and that nobody keeps it. Looking away fades it; one at a time; nothing in the first person's middle
 *   third but the bracket.</li>
 *   <li><b>A course.</b> The course key (N, ModKeybinds#COURSE) on what's sighted sets it as one's course (again on it, or on nothing,
 *   clears it): a bracket stays on it, an arrow at the screen's edge points to it when it's off screen or behind, and its distance and
 *   time count down. The server is told (AstralVisits#COURSE), for /astral where. No autopilot: a compass.</li>
 * </ul>
 * Where the target and the course stand on screen is noted by the sky itself as it draws them ({@link #drawn}), so the marker sits exactly
 * on what is drawn. Drawn in the Hall's look (HallArt: Pixelify Sans, ink, dark gold), in the HUD's artifact pixels.
 */
public final class StarSight {
	/** How near the crosshair a star must be to be sighted (radians). */
	private static final double CONE = Math.toRadians(3);
	/** How long the crosshair rests on it before its marker shows (ticks: 0.3 s). */
	private static final int DWELL = 6;
	/** Within this of a star (blocks), its planets can be sighted too. */
	private static final double SYSTEM_REACH = 20_000;
	/** Ticks for the marker to fade in or out. */
	private static final float FADE_TICKS = 5;

	/** What can be sighted: a star, a planet (the Overworld is planet -1) or a corpse realm (Part F), by its index. */
	record Target(int kind, int index) {}

	private static Target looked, shown, course;
	private static int dwell;
	private static float fade, fadeBefore;
	private static final BitSet REACHED = new BitSet(), LANDED = new BitSet();

	/** Where each was drawn this frame (window pixels), its face's radius there (px), and whether in front of the eye; NaN: not drawn. */
	private static double shownX = Double.NaN, shownY, shownR, courseX = Double.NaN, courseY, courseR;
	private static boolean courseInFront;
	/** The way to the course on screen when it's off it (radians, 0 to the right, clockwise down). */
	private static double courseWay;

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(StarSight::tick);
		HudRenderCallback.EVENT.register(StarSight::hud);
		ClientPlayNetworking.registerGlobalReceiver(AstralVisits.VISITS, (client, handler, buf, sender) -> {
			BitSet stars = read(buf), planets = read(buf);
			client.execute(() -> {
				REACHED.clear();
				REACHED.or(stars);
				LANDED.clear();
				LANDED.or(planets);
			});
		});
		// Every corpse realm's unrest (Part F, CorpseUnrest): Star Sight's words, the night's veils (CorpseSky).
		ClientPlayNetworking.registerGlobalReceiver(com.example.defyingtheheavens.CorpseUnrest.UNREST, (client, handler, buf, sender) -> {
			int n = buf.readVarInt();
			java.util.Map<Integer, Integer> told = new java.util.HashMap<>();
			for (int i = 0; i < n; i++) told.put(buf.readVarInt(), buf.readVarInt());
			client.execute(() -> {
				UNREST.clear();
				UNREST.putAll(told);
			});
		});
		// Every corpse realm's Seat as the server says this player knows it (Part G, RealmSeat#send).
		ClientPlayNetworking.registerGlobalReceiver(com.example.defyingtheheavens.RealmSeat.SEATS, (client, handler, buf, sender) -> {
			int n = buf.readVarInt();
			java.util.Map<Integer, SeatView> told = new java.util.HashMap<>();
			for (int i = 0; i < n; i++) {
				int index = buf.readVarInt();
				told.put(index, new SeatView(buf.readByte(), buf.readUtf(64), buf.readUtf(64), buf.readByte(), buf.readByte()));
			}
			client.execute(() -> {
				SEATS.clear();
				SEATS.putAll(told);
			});
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
			UNREST.clear();
			SEATS.clear();
			REACHED.clear();
			LANDED.clear();
			looked = shown = course = null;
			fade = fadeBefore = 0;
		}));
	}

	private static BitSet read(FriendlyByteBuf buf) {
		BitSet set = new BitSet();
		int n = buf.readVarInt();
		for (int i = 0; i < n; i++) set.set(buf.readVarInt());
		return set;
	}

	/** Whether Star Sight is about (in space). */
	static boolean active() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level != null && ModDimensions.isSpace(mc.level.dimension());
	}

	/** The star sighted now (its marker showing or coming), or -1. */
	static int sightedStar() {
		return shown != null && shown.kind == AstralVisits.STAR ? shown.index : -1;
	}

	/** The star whose marker last went (its spikes fading out after it), and their share then. */
	private static int lastStar = -1;
	private static float lastFade, lastFadeBefore;

	/**
	 * How much of its spikes Star Sight gives star {@code index} this frame: its marker's own fade for the sighted star, the fading out
	 * for the one sighted before it, else 0 (whole at once, they came on in a frame: Checkpoint B, round 3's technical review).
	 */
	static float spikes(int index) {
		float partial = Minecraft.getInstance().getFrameTime();
		if (shown != null && shown.kind == AstralVisits.STAR && shown.index == index) return Mth.lerp(partial, fadeBefore, fade);
		return index == lastStar ? Mth.lerp(partial, lastFadeBefore, lastFade) : 0;
	}

	// --- Each tick ---

	private static void tick(Minecraft mc) {
		fadeBefore = fade;
		lastFadeBefore = lastFade;
		lastFade = Math.max(0, lastFade - 1 / FADE_TICKS);
		int wasStar = sightedStar();
		float wasFade = fade;
		try {
			tickSight(mc);
		} finally {
			// A star whose marker went (another sighted at once, or none): its spikes fade out from where they were.
			if (wasStar >= 0 && sightedStar() != wasStar) {
				lastStar = wasStar;
				lastFade = lastFadeBefore = wasFade;
			}
		}
	}

	private static void tickSight(Minecraft mc) {
		boolean space = active();
		while (ModKeybinds.COURSE != null && ModKeybinds.COURSE.consumeClick()) {
			if (space) toggleCourse(mc);
		}
		if (!space || mc.player == null) {
			looked = shown = null;
			dwell = 0;
			fade = Math.max(0, fade - 1 / FADE_TICKS);
			if (!space && course != null) {
				course = null;
				// The server's goes too (it kept a course the HUD no longer had, and /astral where told of it: Checkpoint B, round 1's
				// technical review).
				if (mc.getConnection() != null && ClientPlayNetworking.canSend(AstralVisits.COURSE)) sendCourse();
			}
			return;
		}
		Target now = sight(mc);
		if (now != null && now.equals(looked)) dwell++;
		else dwell = 0;
		looked = now;
		if (looked != null && dwell >= DWELL) {
			if (!looked.equals(shown)) fade = 0;
			shown = looked;
			fade = Math.min(1, fade + 1 / FADE_TICKS);
		} else {
			fade = Math.max(0, fade - 1 / FADE_TICKS);
			if (fade <= 0) shown = null;
		}
	}

	/** What the crosshair rests on: the star (or, within a system, the planet) nearest its middle within the cone, or null. */
	private static Target sight(Minecraft mc) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null || mc.gameRenderer.getMainCamera() == null) return null;
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		Vec3 look = new Vec3(mc.gameRenderer.getMainCamera().getLookVector());
		Target best = null;
		double bestAngle = Double.MAX_VALUE;
		for (AstralPlanets.Star star : planets.stars()) {
			Vec3 to = star.pos().subtract(eye);
			double d = to.length();
			double cone = Math.max(CONE, Math.asin(Math.min(1, star.radius() / Math.max(d, star.radius()))) * 0.9);
			double angle = Math.acos(Mth.clamp(to.scale(1 / d).dot(look), -1, 1));
			if (angle < cone && angle < bestAngle) {
				bestAngle = angle;
				best = new Target(AstralVisits.STAR, star.index());
			}
		}
		AstralPlanets.Star near = planets.nearestStar(eye);
		if (near.pos().distanceTo(eye) < SYSTEM_REACH) {
			List<AstralPlanets.Planet> mine = new ArrayList<>();
			if (near.index() == 0) mine.add(planets.overworld());
			for (AstralPlanets.Planet p : planets.planets()) if (p.system() == near.index()) mine.add(p);
			for (AstralPlanets.Planet p : mine) {
				Vec3 to = p.pos().subtract(eye);
				double d = to.length();
				double cone = Math.max(CONE, Math.asin(Math.min(1, p.radius() / Math.max(d, p.radius()))) + Math.toRadians(1));
				double angle = Math.acos(Mth.clamp(to.scale(1 / d).dot(look), -1, 1));
				// A planet before its star wins the tie (it is the nearer thing under the crosshair).
				if (angle < cone && angle < bestAngle + Math.toRadians(0.5)) {
					bestAngle = angle;
					best = new Target(AstralVisits.PLANET, p.index());
				}
			}
		}
		// A corpse realm at any distance (the user's ask, 2026-12-01: it shows there's one there from anywhere; within reach only before
		// that). Within reach, as a planet: before a star it wins the tie. Farther, only when it lies nearer the crosshair than any star (so
		// a far one never takes a star's sighting from it).
		for (AstralPlanets.Corpse c : planets.corpses()) {
			Vec3 to = c.pos().subtract(eye);
			double d = to.length();
			double half = c.length() / 2;
			double cone = Math.max(CONE, Math.asin(Math.min(1, half / Math.max(d, half))) + Math.toRadians(1));
			double angle = Math.acos(Mth.clamp(to.scale(1 / d).dot(look), -1, 1));
			double tie = d > SYSTEM_REACH ? 0 : Math.toRadians(0.5);
			if (angle < cone && angle < bestAngle + tie) {
				bestAngle = angle;
				best = new Target(AstralVisits.CORPSE, c.index());
			}
		}
		return best;
	}

	/** The course key, pressed by the capture harness (dev only: a game started with -Ddth.dev=true). */
	public static void devToggleCourse() {
		if (com.example.defyingtheheavens.DevTools.ENABLED && active()) toggleCourse(Minecraft.getInstance());
	}

	private static void toggleCourse(Minecraft mc) {
		Target target = shown != null ? shown : looked;
		course = target != null && !target.equals(course) ? target : null;
		sendCourse();
		if (mc.player != null) {
			// In the course's own jade (white centred text read as a generic UI: Checkpoint B, round 1's visual review).
			Component said = course == null ? Component.translatable(ModLang.ASTRAL_COURSE_CLEARED) : Component.translatable(ModLang.ASTRAL_COURSE_SET, name(course));
			mc.player.displayClientMessage(said.copy().withStyle(s -> s.withColor(0x6FC2A4)), true);
		}
	}

	/** The course as it stands now, to the server (AstralVisits: /astral where's course line). */
	private static void sendCourse() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeByte(course == null ? AstralVisits.NONE : course.kind);
		buf.writeVarInt(course == null ? 0 : course.index);
		ClientPlayNetworking.send(AstralVisits.COURSE, buf);
	}

	// --- Noted by the sky as it draws ---

	/** Begins the sky's frame: nothing noted yet. */
	static void beginFrame() {
		shownX = Double.NaN;
		courseX = Double.NaN;
	}

	/**
	 * The course's body noted from where it is, whether or not the sky drew it this frame (a far planet too small to draw, or wholly behind
	 * a star, left its edge mark pointing the way it last was: Checkpoint B, round 2's technical review). Its size on screen kept from the
	 * sky's own noting when it was drawn.
	 */
	static void noteCourse(AstralPlanets planets, Vec3 eye, Matrix4f pose) {
		// The course; and the sighted one too (a corpse realm sighted from afar is too small for the sky to draw: 2026-12-01).
		if (course != null && Double.isNaN(courseX)) noteAt(planets, course, eye, pose);
		if (shown != null && Double.isNaN(shownX)) noteAt(planets, shown, eye, pose);
	}

	/** {@code target} noted where it truly is from {@code eye}, with a small face. */
	private static void noteAt(AstralPlanets planets, Target target, Vec3 eye, Matrix4f pose) {
		Vec3 at = null;
		if (target.kind == AstralVisits.STAR) {
			AstralPlanets.Star star = planets.star(target.index);
			if (star != null) at = star.pos();
		} else if (target.kind == AstralVisits.PLANET) {
			AstralPlanets.Planet planet = planets.planet(target.index);
			if (planet != null) at = planet.pos();
		} else if (target.kind == AstralVisits.CORPSE) {
			AstralPlanets.Corpse corpse = planets.corpse(target.index);
			if (corpse != null) at = corpse.pos();
		}
		if (at == null) return;
		Vec3 offset = at.subtract(eye);
		if (offset.lengthSqr() < 1e-6) return;
		drawn(target.kind, target.index, offset, 3, pose);
	}

	/**
	 * The sky has drawn a body ({@code kind}, {@code index}) at {@code offset} from the eye (true blocks) with a face of {@code radiusPx}
	 * on screen: noted where it fell, if it's the sighted one or the course.
	 */
	static void drawn(int kind, int index, Vec3 offset, double radiusPx, Matrix4f pose) {
		boolean isShown = shown != null && shown.kind == kind && shown.index == index;
		boolean isCourse = course != null && course.kind == kind && course.index == index;
		if (!isShown && !isCourse) return;
		Minecraft mc = Minecraft.getInstance();
		int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
		double distance = offset.length();
		Vector4f view = new Vector4f((float) (offset.x / distance * PlanetDraw.SHELL), (float) (offset.y / distance * PlanetDraw.SHELL),
				(float) (offset.z / distance * PlanetDraw.SHELL), 1);
		pose.transform(view);
		Vector4f clip = new Vector4f(view);
		new Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix()).transform(clip);
		boolean front = clip.w > 0;
		double sx = front ? (clip.x / clip.w * 0.5 + 0.5) * w : Double.NaN, sy = front ? (0.5 - clip.y / clip.w * 0.5) * h : Double.NaN;
		if (isShown) {
			shownX = sx;
			shownY = sy;
			shownR = radiusPx;
		}
		if (isCourse) {
			courseX = sx;
			courseY = sy;
			courseR = radiusPx;
			courseInFront = front;
			// The way to it on screen: from the camera's own axes (x right, y up), the way to turn even when it's behind (view is already
			// the camera's: mirrored for "behind", the mark pointed the wrong way, Checkpoint B, round 1's technical review).
			courseWay = Math.atan2(-view.y, view.x);
			if (!front && Math.abs(view.x) < 1e-4 && Math.abs(view.y) < 1e-4) courseWay = Math.PI / 2;
		}
	}

	// --- The HUD ---

	private static final int GOLD = 0xFFD54F, PALE = 0xE6D3A3, FRAME = 0xFF6E5214, INK = 0x990B0E12, JADE = 0xFF3E8C72, DIM = 0xFF8A8F98;
	/** A corpse realm's name and mark in old bone, its corpse-light's cold teal (the Style Bible's ghost colours). */
	private static final int BONE = 0xDCD2BC, TEAL = 0x6FC9BA;

	private static void hud(GuiGraphics g, float tickDelta) {
		Minecraft mc = Minecraft.getInstance();
		if (!active() || mc.options.hideGui && !com.example.defyingtheheavens.DevTools.ENABLED) return;
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return;
		double unit = HallArt.unit();
		HallArt.beginHud(g);
		panel = null;
		try {
			float alpha = Mth.lerp(tickDelta, fadeBefore, fade);
			if (shown != null && alpha > 0.01f && !Double.isNaN(shownX)) {
				marker(g, planets, shown, (float) (shownX / unit), (float) (shownY / unit), (float) (shownR / unit), alpha, false);
			}
			if (course != null && !(course.equals(shown) && alpha > 0.5f)) {
				if (courseInFront && !Double.isNaN(courseX) && courseX >= 0 && courseY >= 0 && courseX < mc.getWindow().getWidth() && courseY < mc.getWindow().getHeight()) {
					marker(g, planets, course, (float) (courseX / unit), (float) (courseY / unit), (float) (courseR / unit), 1, true);
				} else {
					edgeArrow(g, planets, course);
				}
			}
		} finally {
			HallArt.end(g);
		}
	}

	/** A bracket round the target at (x, y) (artifact pixels), its face {@code r} across in radius, and the words beside it. */
	private static void marker(GuiGraphics g, AstralPlanets planets, Target t, float x, float y, float r, float alpha, boolean courseOnly) {
		float half = Math.max(12, r + 8);
		int a = Math.round(alpha * 255) << 24;
		int corner = Math.max(5, Math.round(half * 0.4f));
		// Four corners in gold (the course's in jade), each outlined in ink.
		int colour = courseOnly ? (a | 0x3E8C72) : (a | GOLD);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				float cx = x + sx * half, cy = y + sy * half;
				HallArt.rect(g, Math.min(cx, cx - sx * corner) - 1, cy - 1.5f, Math.max(cx, cx - sx * corner) + 1, cy + 1.5f, a | 0x0B0E12);
				HallArt.rect(g, cx - 1.5f, Math.min(cy, cy - sy * corner) - 1, cx + 1.5f, Math.max(cy, cy - sy * corner) + 1, a | 0x0B0E12);
				HallArt.rect(g, Math.min(cx, cx - sx * corner), cy - 0.5f, Math.max(cx, cx - sx * corner), cy + 0.5f, colour);
				HallArt.rect(g, cx - 0.5f, Math.min(cy, cy - sy * corner), cx + 0.5f, Math.max(cy, cy - sy * corner), colour);
			}
		}
		if (courseOnly) {
			courseLabel(g, Component.translatable(ModLang.ASTRAL_SIGHT_COURSE).getString() + ": " + name(t) + " · " + away(t), x, y, half, a | 0x6FC2A4);
			return;
		}
		// The words to the right of the bracket (or its left, near the screen's right edge), in a small ink panel.
		List<String> lines = new ArrayList<>();
		List<Integer> colours = new ArrayList<>();
		lines.add(name(t));
		colours.add(GOLD);
		lines.add(away(t));
		colours.add(PALE);
		Minecraft mc = Minecraft.getInstance();
		if (t.kind == AstralVisits.STAR) {
			lines.add(Component.translatable(ModLang.ASTRAL_SIGHT_PLANETS, AstralVisits.planetsOf(planets, t.index)).getString());
			colours.add(PALE);
			// Been there or not, in words either way (round 1's visual review: only the visited said so).
			if (REACHED.get(t.index)) {
				lines.add("✓ " + Component.translatable(ModLang.ASTRAL_SIGHT_REACHED).getString());
				colours.add(0x6FC2A4);
			} else {
				lines.add(Component.translatable(ModLang.ASTRAL_SIGHT_UNREACHED).getString());
				colours.add(DIM & 0xFFFFFF);
			}
		} else if (t.kind == AstralVisits.CORPSE) {
			// A corpse realm (Part F): what it was, its unrest in words and who keeps it (Part G: by name if one knows the keeper); whether its
			// shield lets one in (its keeper's say) and out; its own icon above the bracket (a bone, in bone and teal), its name in bone.
			AstralPlanets.Corpse c = planets.corpse(t.index);
			if (c != null) {
				colours.set(0, BONE);
				lines.add(Component.translatable(ModLang.ASTRAL_SIGHT_CORPSE).getString());
				colours.add(BONE);
				lines.add(Component.translatable(ModLang.corpseKind(c.kind())).getString());
				colours.add(PALE);
				SeatView seat = SEATS.get(c.index());
				Component word = Component.translatable(ModLang.unrestWord(unrest(c)));
				Component kept = seat == null || seat.keeper() == 0 ? Component.translatable(ModLang.ASTRAL_SIGHT_UNKEPT, word)
						: seat.keeperName().isEmpty() ? Component.translatable(ModLang.ASTRAL_SIGHT_KEPT, word)
						: Component.translatable(ModLang.ASTRAL_SIGHT_KEPT_BY, word, seat.keeperName());
				lines.add(kept.getString());
				colours.add(unrest(c) >= 50 ? 0xC98A8A : TEAL);
				// Whether its shield lets one in (barred, closed, only its keeper's list), and out: below Four Axis only by its gate, at dawn,
				// held open or sealed by its keeper (CorpseRealms#passesTheLid, RealmSeat.Gate).
				boolean free = mc.player != null && (mc.player.isCreative() || mc.player.isSpectator()
						|| com.example.defyingtheheavens.TwoPaths.travelRank(ClientCultivationData.get())
						>= com.example.defyingtheheavens.PlayerCultivation.rank(com.example.defyingtheheavens.Realm.FOUR_AXIS, com.example.defyingtheheavens.Stage.EARLY));
				int access = seat == null ? 0 : seat.access();
				int gate = seat == null ? 0 : seat.gate();
				String shield = access == 1 ? ModLang.ASTRAL_SIGHT_SHIELD_BARRED : access == 2 ? ModLang.ASTRAL_SIGHT_SHIELD_CLOSED
						: access == 3 ? ModLang.ASTRAL_SIGHT_SHIELD_LISTED : free ? ModLang.ASTRAL_SIGHT_SHIELD_FREE
						: gate == com.example.defyingtheheavens.RealmSeat.Gate.SEALED.ordinal() ? ModLang.ASTRAL_SIGHT_SHIELD_SEALED
						: gate == com.example.defyingtheheavens.RealmSeat.Gate.OPEN.ordinal() ? ModLang.ASTRAL_SIGHT_SHIELD_HELD : ModLang.ASTRAL_SIGHT_SHIELD_GATE;
				lines.add(Component.translatable(shield).getString());
				colours.add(access != 0 ? 0xC98A8A : PALE);
				boneIcon(g, x, y - half - 9, a);
			}
		} else {
			AstralPlanets.Planet p = planets.planet(t.index);
			if (p != null) {
				lines.add(Component.translatable(ModLang.ASTRAL_SIGHT_KIND, p.kind().getId()).getString() + " · "
						+ Component.translatable(ModLang.ASTRAL_SIGHT_QI, String.format(Locale.ROOT, "%.1f", p.qi())).getString());
				colours.add(PALE);
				if (t.index >= 0 && LANDED.get(t.index)) {
					lines.add("✓ " + Component.translatable(ModLang.ASTRAL_SIGHT_LANDED).getString());
					colours.add(0x6FC2A4);
				} else if (t.index >= 0) {
					lines.add(Component.translatable(ModLang.ASTRAL_SIGHT_UNLANDED).getString());
					colours.add(DIM & 0xFFFFFF);
				}
			}
		}
		float size = 15, line = 19, pad = 7;
		float width = 0;
		for (String s : lines) width = Math.max(width, HallArt.width(s, size));
		boolean kinds = t.kind == AstralVisits.STAR;
		float kindsRow = kinds ? 14 : 0;
		float panelW = width + pad * 2, panelH = lines.size() * line + pad * 2 + kindsRow;
		// Beside the bracket, but never in the first person's middle third (the brief: nothing there but the bracket): past it to the
		// right (or the left, near the screen's right edge), at the target's height.
		float w = HallArt.width(), third = w / 3;
		float px = Math.max(x + half + 10, x > third - half && x < 2 * third + half ? 2 * third + 24 : x + half + 10);
		if (px + panelW > w - 8) px = Math.min(x - half - 10, third - 24) - panelW;
		// Never off the screen's edge (a panel too wide for either side, as raw untranslated words were: Part F's first take).
		px = Math.max(8, Math.min(px, w - panelW - 8));
		float py = Mth.clamp(y - panelH / 2, 8, HallArt.height() - panelH - 8);
		panel = new float[] {px, py, px + panelW, py + panelH};
		HallArt.box(g, px, py, panelW, panelH, 1, (Math.round(alpha * 255) << 24) | 0x6E5214, (Math.round(alpha * 0x99) << 24) | 0x0B0E12);
		for (int i = 0; i < lines.size(); i++) HallArt.text(g, lines.get(i), px + pad, py + pad + i * line, size, line, a | colours.get(i), false);
		if (kinds) {
			// Its planets: a small diamond each in its kind's colour, the habitable ones edged in jade.
			float kx = px + pad, ky = py + pad + lines.size() * line + 2;
			for (AstralPlanets.Planet p : systemPlanets(planets, t.index)) {
				int c = PlanetDraw.dotColour(p.kind());
				boolean habitable = p.kind() != AstralPlanets.Kind.BARREN && p.kind() != AstralPlanets.Kind.ASHEN && p.kind() != AstralPlanets.Kind.VOLCANIC;
				HallArt.diamond(g, kx, ky, 9, 1.5f, habitable ? (a | 0x3E8C72) : (a | 0x3A3326), a | c);
				kx += 13;
				if (kx > px + panelW - pad - 9) break;
			}
		}
	}

	/** A corpse realm's own mark: a small bone (a bar, two knobs at each end) in bone, outlined in ink, centred on (x, y). */
	private static void boneIcon(GuiGraphics g, float x, float y, int a) {
		int ink = a | 0x0B0E12, bone = a | BONE;
		HallArt.rect(g, x - 6, y - 1.5f, x + 6, y + 1.5f, ink);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) HallArt.rect(g, x + sx * 7 - 2.5f, y + sy * 1.8f - 2.5f, x + sx * 7 + 2.5f, y + sy * 1.8f + 2.5f, ink);
		}
		HallArt.rect(g, x - 6, y - 0.5f, x + 6, y + 0.5f, bone);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) HallArt.rect(g, x + sx * 7 - 1.5f, y + sy * 1.8f - 1.5f, x + sx * 7 + 1.5f, y + sy * 1.8f + 1.5f, bone);
		}
		// A glint of its corpse-light at the middle.
		HallArt.rect(g, x - 1, y - 0.5f, x + 1, y + 0.5f, a | TEAL);
	}

	/** Corpse realms' unrest as the server last told it (Part F's fourth stage), by index; the catalog's starting unrest till then. */
	private static final java.util.Map<Integer, Integer> UNREST = new java.util.HashMap<>();

	static int unrest(AstralPlanets.Corpse c) {
		return UNREST.getOrDefault(c.index(), c.unrest());
	}

	/**
	 * A corpse realm's Seat as this player knows it (Part G): who keeps it (RealmSeat: 0 none, 1 an NPC, 2 a player), its keeper's name ("" not
	 * known), its true name ("" not known), what its shield does for this player (0 lets them in, 1 barred, 2 closed, 3 not on its list), and
	 * its gate's rhythm (RealmSeat.Gate's ordinal).
	 */
	record SeatView(byte keeper, String keeperName, String trueName, byte access, byte gate) {}

	private static final java.util.Map<Integer, SeatView> SEATS = new java.util.HashMap<>();

	/** Corpse realm {@code index}'s true name once it's known ("" before): what its hall's stele shows (TrueNameSteleRenderer). */
	static String trueNameOf(int index) {
		SeatView s = SEATS.get(index);
		return s == null ? "" : s.trueName();
	}

	/** Corpse realm {@code c}'s name as this player knows it: its true name once known, else its own. */
	static String corpseName(AstralPlanets.Corpse c) {
		SeatView s = SEATS.get(c.index());
		return s != null && !s.trueName().isEmpty() ? s.trueName() : c.name();
	}

	/** Star Sight's panel as drawn this frame (artifact pixels: left, top, right, bottom), or null. */
	private static float[] panel;

	/**
	 * The course's words for its target on screen at ({@code x}, {@code y}), its bracket {@code half} round: never in the first person's
	 * middle third, where the brief allows only the bracket (Checkpoint B, round 3's reviews: beside the bracket whatever its place, they ran
	 * across the crosshair and through Star Sight's own bracket). Beside the bracket where that keeps them out of it (to its right, else
	 * its left); else at the middle third's edge on the target's side, at its height; else the other edge; else not at all (the target's
	 * bracket and Star Sight's panel say it). Below Star Sight's panel if they would meet.
	 */
	private static void courseLabel(GuiGraphics g, String text, float x, float y, float half, int colour) {
		float size = 15, line = 18;
		float tw = HallArt.width(text, size), w = HallArt.width(), third = w / 3;
		float right = x + half + 8, left = x - half - 8 - tw, nearEdge = x >= w / 2 ? 2 * third + 24 : third - 24 - tw,
				farEdge = x >= w / 2 ? third - 24 - tw : 2 * third + 24;
		float tx = Float.NaN;
		for (float c : new float[] {right, left, nearEdge, farEdge}) {
			if ((c >= 2 * third || c + tw <= third) && c >= 6 && c + tw <= w - 6) {
				tx = c;
				break;
			}
		}
		if (Float.isNaN(tx)) return;
		float ty = y - 9;
		// Off its own bracket (at the middle third's edge, a target near it put the words across its corners): below it.
		if (tx < x + half + 2 && tx + tw > x - half - 2) ty = y + half + 6;
		if (panel != null && tx < panel[2] && tx + tw > panel[0] && ty < panel[3] && ty + line > panel[1]) {
			ty = panel[3] + 6 + line <= HallArt.height() - 6 ? panel[3] + 6 : panel[1] - 6 - line;
		}
		HallArt.text(g, text, tx, ty, size, line, colour, true);
	}

	/** The course, off screen or behind: a gold diamond at the screen's edge, toward it, with its name and distance. */
	private static void edgeArrow(GuiGraphics g, AstralPlanets planets, Target t) {
		float w = HallArt.width(), h = HallArt.height();
		double c = Math.cos(courseWay), s = Math.sin(courseWay);
		float margin = 26;
		// Where the ray from the middle along the way meets the edge, kept inside by the margin.
		double sx = c == 0 ? Double.MAX_VALUE : (w / 2 - margin) / Math.abs(c), sy = s == 0 ? Double.MAX_VALUE : (h / 2 - margin) / Math.abs(s);
		double k = Math.min(sx, sy);
		float x = (float) (w / 2 + c * k), y = (float) (h / 2 + s * k);
		HallArt.diamond(g, x - 8, y - 8, 16, 2, 0xFF0B0E12, 0xFF000000 | 0x3E8C72);
		String text = name(t) + " · " + away(t);
		float tw = HallArt.width(text, 14);
		float tx = Mth.clamp(x - tw / 2, 6, w - tw - 6), ty = y + (s > 0.5 ? -30 : 12);
		HallArt.text(g, text, tx, ty, 14, 16, 0xFF6FC2A4, true);
	}

	private static List<AstralPlanets.Planet> systemPlanets(AstralPlanets planets, int system) {
		List<AstralPlanets.Planet> out = new ArrayList<>();
		if (system == 0) out.add(planets.overworld());
		for (AstralPlanets.Planet p : planets.planets()) if (p.system() == system && p.parent() < 0) out.add(p);
		return out;
	}

	/** The target's name: a star's, or a planet's. */
	static String name(Target t) {
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null) return "?";
		if (t.kind == AstralVisits.STAR) {
			AstralPlanets.Star s = planets.star(t.index);
			return s == null ? "?" : s.name();
		}
		if (t.kind == AstralVisits.CORPSE) {
			AstralPlanets.Corpse c = planets.corpse(t.index);
			return c == null ? "?" : corpseName(c);
		}
		AstralPlanets.Planet p = planets.planet(t.index);
		return p == null ? "?" : p.name();
	}

	/** How far it is, and how long at one's sprint through space ("16.2k blocks · 41 s at your sprint"). */
	private static String away(Target t) {
		Minecraft mc = Minecraft.getInstance();
		AstralPlanets planets = AstralPlanets.get();
		if (planets == null || mc.player == null || mc.gameRenderer.getMainCamera() == null) return "";
		Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
		Vec3 at;
		double radius;
		if (t.kind == AstralVisits.STAR) {
			AstralPlanets.Star s = planets.star(t.index);
			if (s == null) return "";
			at = s.pos();
			radius = s.radius();
		} else if (t.kind == AstralVisits.CORPSE) {
			AstralPlanets.Corpse c = planets.corpse(t.index);
			if (c == null) return "";
			at = c.pos();
			radius = c.shieldTowards(eye.subtract(at).lengthSqr() < 1 ? c.axis() : eye.subtract(at).normalize());
		} else {
			AstralPlanets.Planet p = planets.planet(t.index);
			if (p == null) return "";
			at = p.pos();
			radius = p.atmosphere();
		}
		double distance = Math.max(0, at.distanceTo(eye) - radius);
		// Space's flight is creative flight's at the realm's speed (AstralRealm#spaceSpeed): sprinting, some 444 blocks a second per unit.
		double perSecond = Math.max(1, mc.player.getAbilities().getFlyingSpeed() * 444);
		return Component.translatable(ModLang.ASTRAL_SIGHT_AWAY, blocks(distance), duration(distance / perSecond)).getString();
	}

	static String blocks(double distance) {
		String n = distance < 1000 ? String.format(Locale.ROOT, "%.0f", distance)
				: distance < 1_000_000 ? String.format(Locale.ROOT, "%.1fk", distance / 1000) : String.format(Locale.ROOT, "%.1fM", distance / 1_000_000);
		return Component.translatable(ModLang.ASTRAL_SIGHT_BLOCKS, n).getString();
	}

	private static String duration(double seconds) {
		if (seconds < 90) return Component.translatable(ModLang.ASTRAL_SIGHT_SECONDS, String.format(Locale.ROOT, "%.0f", seconds)).getString();
		if (seconds < 5400) return Component.translatable(ModLang.ASTRAL_SIGHT_MINUTES, String.format(Locale.ROOT, "%.0f", seconds / 60)).getString();
		return Component.translatable(ModLang.ASTRAL_SIGHT_HOURS, String.format(Locale.ROOT, "%.1f", seconds / 3600)).getString();
	}

	private StarSight() {}
}
