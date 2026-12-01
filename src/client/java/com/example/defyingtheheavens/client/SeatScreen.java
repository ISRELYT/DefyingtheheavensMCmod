package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.AstralPlanets;
import com.example.defyingtheheavens.CorpseLand;
import com.example.defyingtheheavens.ModLang;
import com.example.defyingtheheavens.RealmSeat;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Seat's screen (the Astral brief's Part G, §8.4: "the settings on a Seat screen in the Hall look"; the vault's plan-G-sacred-masters,
 * G2b): its keeper's, opened at their own Seat (RealmSeat#useSeat). The Hall's ink and gold, as the mission board's: the heading, the unrest
 * at the tabs' right, six tabs (Realm, Who enters, Gate, Cultivation, Offerings, Hall), a list on the left and a pane on the right, and what
 * came of the last thing done at its foot. Every act is sent (C2S seat_act) and done by the server's own rules; the page comes back
 * (S2C seat_page), and is asked for again every two seconds while open (the map's marks move).
 */
public class SeatScreen extends Screen implements HallFrame.Framed {
	private static final int W = 400, H = 230, TABS_Y = 25, BODY_TOP = 42, BODY_BOTTOM = H - 22, LIST_X = 8, LIST_W = 170,
			PANE_X = 186, PANE_W = W - PANE_X - 8, ROW_H = 12, LINE_H = 10, BUTTON_H = 14;
	private static final int REALM = 0, ENTER = 1, GATE = 2, CULTIVATION = 3, OFFERINGS = 4, HALL = 5;
	private static final String[] TABS = {"tab_realm", "tab_enter", "tab_gate", "tab_cultivation", "tab_offerings", "tab_hall"};
	/** The map's marks' colours: a player, a cultivator, a Vestige, the gate (teal), the best spot. */
	private static final int PLAYER = 0xFFF4E6C0, CULTIVATOR = 0xFF9A958A, VESTIGE = 0xFF9457E0, GATE_RING = 0xFF2FB5B0;

	/** A mark on the map: where (blocks of the realms), what it is, its name (a player's). */
	record Mark(int x, int z, int kind, String name) {}

	/** An exile: their name, and the days left of it (-1: till pardoned). */
	record Exile(String name, int days) {}

	/** The page as the server sent it (RealmSeat#sendPage). */
	record Page(int corpse, String name, String trueName, String keeper, int days, int unrest, boolean strained, int gate, long gateWait,
			int shield, boolean sect, List<String> list, List<Exile> exiles, List<String> forbidden, boolean spotOn, int spotX, int spotZ,
			long spotLeft, long spotNext, int style, int worth, int stones, @Nullable Component said, List<Mark> marks) {}

	static final int MARK_PLAYER = 0, MARK_CULTIVATOR = 1, MARK_VESTIGE = 2, MARK_RISEN = 3, MARK_GATE = 4, MARK_HALL = 5, MARK_SPOT = 6;

	/** The page from S2C seat_page (its first two flags read by the receiver: AstralClient). */
	static Page read(FriendlyByteBuf buf) {
		int corpse = buf.readVarInt();
		String name = buf.readUtf(64), trueName = buf.readUtf(64), keeper = buf.readUtf(64);
		int days = buf.readVarInt(), unrest = buf.readVarInt();
		boolean strained = buf.readBoolean();
		int gate = buf.readByte();
		long gateWait = buf.readVarLong();
		int shield = buf.readByte();
		boolean sect = buf.readBoolean();
		List<String> list = new ArrayList<>();
		for (int i = buf.readVarInt(); i > 0; i--) list.add(buf.readUtf(64));
		List<Exile> exiles = new ArrayList<>();
		for (int i = buf.readVarInt(); i > 0; i--) exiles.add(new Exile(buf.readUtf(64), buf.readVarInt()));
		List<String> forbidden = new ArrayList<>();
		for (int i = buf.readVarInt(); i > 0; i--) forbidden.add(buf.readUtf(64));
		boolean spotOn = buf.readBoolean();
		int spotX = 0, spotZ = 0;
		long spotLeft = 0;
		if (spotOn) {
			spotX = buf.readVarInt();
			spotZ = buf.readVarInt();
			spotLeft = buf.readVarLong();
		}
		long spotNext = buf.readVarLong();
		int style = buf.readByte(), worth = buf.readVarInt(), stones = buf.readVarInt();
		Component said = buf.readBoolean() ? buf.readComponent() : null;
		List<Mark> marks = new ArrayList<>();
		for (int i = buf.readVarInt(); i > 0; i--) {
			String who = buf.readUtf(64);
			marks.add(new Mark(buf.readVarInt(), buf.readVarInt(), MARK_PLAYER, who));
		}
		for (int i = buf.readVarInt(); i > 0; i--) marks.add(new Mark(buf.readVarInt(), buf.readVarInt(), MARK_CULTIVATOR, ""));
		for (int i = buf.readVarInt(); i > 0; i--) {
			int x = buf.readVarInt(), z = buf.readVarInt();
			marks.add(new Mark(x, z, buf.readBoolean() ? MARK_RISEN : MARK_VESTIGE, ""));
		}
		marks.add(new Mark(buf.readVarInt(), buf.readVarInt(), MARK_GATE, ""));
		marks.add(new Mark(buf.readVarInt(), buf.readVarInt(), MARK_HALL, ""));
		if (spotOn) marks.add(new Mark(spotX, spotZ, MARK_SPOT, ""));
		return new Page(corpse, name, trueName, keeper, days, unrest, strained, gate, gateWait, shield, sect, list, exiles, forbidden, spotOn,
				spotX, spotZ, spotLeft, spotNext, style, worth, stones, said, marks);
	}

	/** A button of the pane: where, its words, what it sends, whether it can be pressed now, whether it's the one in force (lit). */
	private record Button(int x, int y, int w, Component label, int act, String word, boolean enabled, boolean on) {}

	private Page page;
	private int tab = REALM, left, top, ticks;
	/** The row picked on a list (a name), and which list it's of (ENTER: the list or the exiles; CULTIVATION: the forbidden). */
	private String picked = "";
	private boolean pickedExile;
	private EditBox nameBox;

	SeatScreen(Page page) {
		super(Component.translatable(ModLang.seatScreen("title"), page.name()));
		this.page = page;
	}

	/** A new page from the server (an act's outcome, the two-second refresh). */
	void update(Page page) {
		this.page = page;
		placeBox(); // the box follows the words over it (a new shield's words may run a line longer)
	}

	/** The map in step mode (a keeper's Step, KeeperPowers: G2d): a place clicked on it is stepped to, and the screen closes. */
	private boolean stepping;

	/** Turned to the Realm tab, its map in step mode (S2C keeper_open). */
	void stepMode() {
		turnTo(REALM);
		stepping = true;
	}

	/** Turned to tab {@code t} (the capture tool's: AstralCapture#planSeat). */
	void turnTo(int t) {
		tab = Math.max(0, Math.min(TABS.length - 1, t));
		picked = "";
		scroll = 0;
		placeBox();
	}

	@Override
	protected void init() {
		left = (width - W) / 2;
		top = (height - H) / 2;
		String kept = nameBox == null ? "" : nameBox.getValue();
		nameBox = addRenderableWidget(new EditBox(font, left + PANE_X + 3, top + BODY_TOP + 70, BOX_W - 6, 10, Component.translatable(ModLang.seatScreen("name_hint"))));
		nameBox.setMaxLength(16);
		nameBox.setBordered(false); // in a Hall card of its own (#render), not vanilla's black box
		nameBox.setValue(kept);
		nameBox.setHint(Component.translatable(ModLang.seatScreen("name_hint")));
		placeBox();
	}

	/** The name box's card: its width, and its top by tab (its words 3 in from its edges). */
	private static final int BOX_W = 80;

	private int boxTop() {
		return tab == ENTER ? sectY() + BUTTON_H + 7 : tab == CULTIVATION ? BODY_TOP + 11 : BODY_TOP + Math.max(81, 46 + paneHeight(List.of(t("handover_help"))) + 2);
	}

	// --- Where the panes' pieces stand: as laid out, unless the words over them wrap further (the G2 sweep's text-overfill pass: the
	// shield's "List" words in two lines ran under the sect's button, a longer abandon note under its button) ---

	/** How tall {@code lines} run in the pane (#paneText's lines and gaps). */
	private int paneHeight(List<Component> lines) {
		int h = 0;
		for (Component line : lines) h += font.split(line, PANE_W - 4).size() * LINE_H + 3;
		return h;
	}

	/** Who enters: the shield's way in words (under its three buttons). */
	private Component shieldHelp() {
		String way = page.shield() == 1 ? "shield_closed" : page.shield() == 2 ? "shield_listed" : "shield_open";
		return t(way).withStyle(s -> s.withColor(TalkUi.MUTED));
	}

	/** Who enters: the sect's button's top (under the shield's words). */
	private int sectY() {
		return BODY_TOP + Math.max(46, 29 + paneHeight(List.of(shieldHelp())));
	}

	/** Hall: the abandon heading's top (under the name box). */
	private int abandonY() {
		return Math.max(BODY_TOP + 104, boxTop() + BUTTON_H + 9);
	}

	/** Hall: the abandon button's top (under its note). */
	private int abandonButtonY() {
		return Math.max(BODY_TOP + 128, abandonY() + 11 + paneHeight(List.of(t("abandon_help"))));
	}

	/** Offerings: the pane's words. */
	private List<Component> offeringLines() {
		List<Component> lines = new ArrayList<>();
		lines.add(t("unrest_line", page.unrest(), Component.translatable(ModLang.unrestWord(page.unrest()))));
		lines.add(t("offer_help").withStyle(s -> s.withColor(TalkUi.MUTED)));
		if (page.worth() <= 0 || page.stones() <= 0) lines.add(t("nothing_in_hand"));
		else {
			lines.add(t("in_hand", page.worth(), page.stones()));
			int each = page.worth() / page.stones();
			long needed = Math.max(1, (long) Math.ceil(page.unrest() * (double) RealmSeat.OFFERING_WORTH / each));
			lines.add(t("would_take", Math.min(needed, page.stones())));
		}
		return lines;
	}

	/** {@code text} cut short with "..." to fit {@code w}. */
	private String fit(String text, int w) {
		return font.width(text) <= w ? text : font.plainSubstrByWidth(text, Math.max(0, w - font.width("..."))) + "...";
	}

	/** The name box where the open tab wants it (Who enters, Cultivation, Hall), hidden on the others. */
	private void placeBox() {
		if (nameBox == null) return;
		nameBox.visible = tab == ENTER || tab == CULTIVATION || tab == HALL;
		nameBox.setX(left + PANE_X + 4);
		nameBox.setY(top + boxTop() + 3);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		if (nameBox != null) nameBox.tick();
		if (++ticks % 40 == 0) send(RealmSeat.ACT_REFRESH, "");
	}

	/** {@code act} with {@code word} to the server (C2S seat_act). */
	private static void send(int act, String word) {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeByte(act);
		buf.writeUtf(word, 64);
		ClientPlayNetworking.send(RealmSeat.SEAT_ACT, buf);
	}

	private static boolean in(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static net.minecraft.network.chat.MutableComponent t(String id, Object... args) {
		return Component.translatable(ModLang.seatScreen(id), args);
	}

	private int tabX(int t) {
		int x = left + 8;
		for (int i = 0; i < t; i++) x += tabW(i) + 3;
		return x;
	}

	private int tabW(int t) {
		return font.width(t(TABS[t])) + 12;
	}

	// --- Drawing ---

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		renderBackground(g);
		TalkUi.panel(g, left, top, left + W, top + H, TalkUi.GOLD);
		// Its unrest at the tabs' right, in words and number; up on the heading's line where the tabs leave it no room (the G2 sweep: a
		// longer word, or a wider font, ran it into the Hall tab), the heading's words then cut short of it.
		Component unrest = t("unrest", page.unrest(), Component.translatable(ModLang.unrestWord(page.unrest())));
		int unrestX = left + W - 10 - font.width(unrest);
		boolean up = unrestX < tabX(TABS.length - 1) + tabW(TABS.length - 1) + 6;
		Component heading = up ? Component.literal(fit(title.getString(), unrestX - left - 8 - 9 - 8)) : title;
		HallHud.heading(g, font, heading, left + 8, top + 8, W - 16);
		g.drawString(font, unrest, unrestX, up ? top + 8 : top + TABS_Y + 3, page.unrest() >= 50 ? TalkUi.WARNING : TalkUi.GOLD_TEXT, false);
		for (int t = 0; t < TABS.length; t++) {
			boolean on = t == tab, hover = in(mouseX, mouseY, tabX(t), top + TABS_Y, tabW(t), 13);
			HallHud.panel(g, tabX(t), top + TABS_Y, tabX(t) + tabW(t), top + TABS_Y + 13, on || hover ? HallHud.FRAME_LIT : HallHud.FRAME,
					on ? HallHud.ROW_OPEN : hover ? HallHud.ROW_LIT : HallHud.CARD);
			g.drawString(font, t(TABS[t]), tabX(t) + 6, top + TABS_Y + 3, on ? TalkUi.GOLD_TEXT : TalkUi.CREAM, false);
		}
		g.fill(left + PANE_X - 5, top + BODY_TOP, left + PANE_X - 4, top + BODY_BOTTOM, TalkUi.GOLD_DIM);
		Component tip = switch (tab) {
			case REALM -> renderRealm(g, mouseX, mouseY);
			case ENTER -> renderEnter(g, mouseX, mouseY);
			case GATE -> renderGate(g, mouseX, mouseY);
			case CULTIVATION -> renderCultivation(g, mouseX, mouseY);
			case OFFERINGS -> renderOfferings(g, mouseX, mouseY);
			default -> renderHall(g, mouseX, mouseY);
		};
		// The map in the left column too where the tab has no list of its own.
		if (tab == GATE || tab == OFFERINGS || tab == HALL) {
			Component mapTip = renderMap(g, mouseX, mouseY);
			if (tip == null) tip = mapTip;
		}
		// The name box's card, in the Hall's look (lit while it's being written in).
		if (nameBox != null && nameBox.visible) {
			HallHud.panel(g, left + PANE_X, top + boxTop(), left + PANE_X + BOX_W, top + boxTop() + BUTTON_H, nameBox.isFocused() ? HallHud.FRAME_LIT : HallHud.FRAME, HallHud.CARD);
		}
		g.fill(left + 6, top + H - 19, left + W - 6, top + H - 18, TalkUi.GOLD_DIM);
		if (page.said() != null) {
			Component said = page.said();
			String text = said.getString();
			if (font.width(text) > W - 20) text = font.plainSubstrByWidth(text, W - 20 - font.width("...")) + "...";
			g.drawString(font, Component.literal(text).withStyle(said.getStyle()), left + 10, top + H - 14, TalkUi.CREAM, false);
		}
		super.render(g, mouseX, mouseY, partialTick);
		if (tip != null) g.renderTooltip(font, tip, mouseX, mouseY);
	}

	/** {@code lines} wrapped into the pane from {@code y}; where they end. */
	private int paneText(GuiGraphics g, List<Component> lines, int y) {
		for (Component line : lines) {
			for (FormattedCharSequence part : font.split(line, PANE_W - 4)) {
				g.drawString(font, part, left + PANE_X, top + y, TalkUi.CREAM, false);
				y += LINE_H;
			}
			y += 3;
		}
		return y;
	}

	private void renderButtons(GuiGraphics g, List<Button> buttons, int mouseX, int mouseY) {
		for (Button b : buttons) {
			boolean hover = b.enabled() && in(mouseX, mouseY, b.x(), b.y(), b.w(), BUTTON_H);
			if (b.on()) {
				HallHud.panel(g, b.x(), b.y(), b.x() + b.w(), b.y() + BUTTON_H, HallHud.FRAME_LIT, HallHud.ROW_OPEN);
				String words = fit(b.label().getString(), b.w() - 6); // as HallHud#button cuts its own
				g.drawString(font, words, b.x() + (b.w() - font.width(words) + 1) / 2, b.y() + 3, TalkUi.GOLD_TEXT, false);
			} else {
				HallHud.button(g, font, b.x(), b.y(), b.w(), BUTTON_H, b.label(), b.enabled(), hover);
			}
		}
	}

	/** The map's square: the left column's width, as tall as it is wide, at the body's top. */
	private int mapSize() {
		return Math.min(LIST_W, BODY_BOTTOM - BODY_TOP);
	}

	/** Where (blocks) falls on the map, in the screen's pixels ({x, y}); null off it. */
	private int[] onMap(AstralPlanets.Corpse c, int x, int z) {
		int size = mapSize();
		double u = (x - CorpseLand.landX(c.index())) / (double) c.landLength() + 0.5, v = (z - CorpseLand.landZ(c.index())) / (double) c.landLength() + 0.5;
		if (u < 0 || u > 1 || v < 0 || v > 1) return null;
		return new int[] {left + LIST_X + (int) Math.round(u * (size - 1)), top + BODY_TOP + (int) Math.round(v * (size - 1))};
	}

	private Component renderRealm(GuiGraphics g, int mouseX, int mouseY) {
		Component tip = renderMap(g, mouseX, mouseY);
		List<Component> lines = new ArrayList<>();
		lines.add(page.trueName().isEmpty() ? t("true_name_unknown") : t("true_name", page.trueName()));
		lines.add(t("kept_for", page.keeper(), page.days()));
		lines.add(t("unrest_line", page.unrest(), Component.translatable(ModLang.unrestWord(page.unrest()))));
		if (page.strained()) lines.add(t("strained").withStyle(s -> s.withColor(TalkUi.WARNING)));
		long people = page.marks().stream().filter(m -> m.kind() == MARK_PLAYER).count();
		lines.add(t("on_land", people));
		lines.add(page.gate() == 1 ? t("gate_held") : page.gate() == 2 ? t("gate_sealed")
				: page.gateWait() == 0 ? t("gate_open_now") : t("gate_dawn_in", (page.gateWait() + 1199) / 1200));
		lines.add(t("map_hint").withStyle(s -> s.withColor(TalkUi.MUTED)));
		if (stepping) lines.add(0, Component.translatable(ModLang.MSG_POWER_STEP_HINT).withStyle(s -> s.withColor(TalkUi.GOLD_TEXT)));
		paneText(g, lines, BODY_TOP);
		// In step mode, where a click would go: a small gold ring under the mouse on the map.
		int size = mapSize();
		if (stepping && in(mouseX, mouseY, left + LIST_X, top + BODY_TOP, size, size)) {
			HallHud.panel(g, mouseX - 2, mouseY - 2, mouseX + 3, mouseY + 3, HallHud.GOLD, 0x00000000);
		}
		return tip;
	}

	/** The map in the left column (the Realm, Gate, Offerings and Hall tabs): the land as painted, its marks; what's pointed at, or null. */
	private Component renderMap(GuiGraphics g, int mouseX, int mouseY) {
		AstralPlanets planets = AstralPlanets.get();
		AstralPlanets.Corpse c = planets == null ? null : planets.corpse(page.corpse());
		Component tip = null;
		int size = mapSize(), mx = left + LIST_X, my = top + BODY_TOP;
		HallHud.panel(g, mx - 1, my - 1, mx + size + 1, my + size + 1, HallHud.FRAME, HallHud.INK);
		if (c != null) {
			int paint = CorpseDraw.paintingSize();
			g.blit(CorpseDraw.landPainting(c), mx, my, size, size, 0, 0, paint, paint, paint, paint);
			// The marks, the lesser first: cultivators, then Vestiges, the gate and the hall, the best spot, players last (on top).
			int nearest = Integer.MAX_VALUE;
			for (int order : new int[] {MARK_CULTIVATOR, MARK_VESTIGE, MARK_RISEN, MARK_GATE, MARK_HALL, MARK_SPOT, MARK_PLAYER}) {
				for (Mark m : page.marks()) {
					if (m.kind() != order) continue;
					int[] at = onMap(c, m.x(), m.z());
					if (at == null) continue;
					int x = at[0], y = at[1];
					switch (m.kind()) {
						case MARK_CULTIVATOR -> g.fill(x, y, x + 2, y + 2, CULTIVATOR);
						case MARK_VESTIGE -> g.fill(x - 1, y - 1, x + 2, y + 2, VESTIGE);
						case MARK_RISEN -> {
							g.fill(x - 3, y - 3, x + 4, y + 4, 0xFF000000);
							g.fill(x - 2, y - 2, x + 3, y + 3, VESTIGE);
						}
						case MARK_GATE -> HallHud.panel(g, x - 3, y - 3, x + 4, y + 4, GATE_RING, 0x00000000);
						case MARK_HALL -> HallHud.diamond(g, x - 3, y - 3, 7, HallHud.GOLD);
						case MARK_SPOT -> HallHud.panel(g, x - 2, y - 2, x + 3, y + 3, HallHud.GOLD, 0x00000000);
						default -> {
							g.fill(x - 2, y - 2, x + 3, y + 3, 0xFF000000);
							g.fill(x - 1, y - 1, x + 2, y + 2, PLAYER);
						}
					}
					int d = Math.max(Math.abs(mouseX - x), Math.abs(mouseY - y));
					if (d <= 3 && d < nearest) {
						nearest = d;
						tip = switch (m.kind()) {
							case MARK_PLAYER -> Component.literal(m.name());
							case MARK_CULTIVATOR -> t("map_cultivator");
							case MARK_VESTIGE -> t("map_vestige");
							case MARK_RISEN -> t("map_risen");
							case MARK_GATE -> t("map_gate");
							case MARK_HALL -> t("map_hall");
							default -> t("map_spot");
						};
					}
				}
			}
		}
		return tip;
	}

	/** The list's rows (Who enters: the list then the exiles; Cultivation: the forbidden): a label, or a name (an exile's with its days). */
	private record Row(@Nullable Component label, String name, boolean exile, int days) {}

	private List<Row> rows() {
		List<Row> rows = new ArrayList<>();
		if (tab == ENTER) {
			rows.add(new Row(t("list"), "", false, 0));
			if (page.list().isEmpty()) rows.add(new Row(t("nobody").withStyle(s -> s.withColor(TalkUi.MUTED)), "", false, 0));
			for (String n : page.list()) rows.add(new Row(null, n, false, 0));
			rows.add(new Row(t("exiles"), "", false, 0));
			if (page.exiles().isEmpty()) rows.add(new Row(t("nobody").withStyle(s -> s.withColor(TalkUi.MUTED)), "", false, 0));
			for (Exile e : page.exiles()) rows.add(new Row(null, e.name(), true, e.days()));
		} else if (tab == CULTIVATION) {
			rows.add(new Row(t("forbidden"), "", false, 0));
			if (page.forbidden().isEmpty()) rows.add(new Row(t("nobody").withStyle(s -> s.withColor(TalkUi.MUTED)), "", false, 0));
			for (String n : page.forbidden()) rows.add(new Row(null, n, false, 0));
		}
		return rows;
	}

	/** How many rows the list shows at once; the first shown (scrolled by the wheel: the G2 sweep, a list longer than the column had its last
	 * names out of sight and past removing). */
	private static final int ROWS_SHOWN = (BODY_BOTTOM - BODY_TOP) / ROW_H;
	private int scroll;

	/** The list's scroll kept within its rows. */
	private int scrolled(int rows) {
		scroll = Math.max(0, Math.min(scroll, rows - ROWS_SHOWN));
		return scroll;
	}

	private void renderRows(GuiGraphics g, int mouseX, int mouseY) {
		List<Row> rows = rows();
		int first = scrolled(rows.size()), y = top + BODY_TOP;
		for (int i = first; i < rows.size() && i < first + ROWS_SHOWN; i++, y += ROW_H) {
			Row r = rows.get(i);
			if (r.label() != null) {
				g.drawString(font, r.label(), left + LIST_X, y + 2, r.name().isEmpty() && r.label().getStyle().getColor() == null ? TalkUi.GOLD_TEXT : TalkUi.MUTED, false);
			} else {
				boolean open = r.name().equals(picked) && r.exile() == pickedExile, hover = in(mouseX, mouseY, left + LIST_X, y, LIST_W, ROW_H);
				HallHud.row(g, left + LIST_X, y, LIST_W, ROW_H, open, hover);
				// The name cut short before an exile's days, never the days (the G2 sweep's text pass).
				String days = r.exile() ? " (" + (r.days() < 0 ? t("till_pardoned").getString() : t("days", r.days()).getString()) + ")" : "";
				String text = fit(r.name(), LIST_W - 12 - font.width(days)) + days;
				g.drawString(font, text, left + LIST_X + 8, y + 2, open ? TalkUi.GOLD_TEXT : TalkUi.CREAM, false);
			}
		}
		// Its scroll bar, where the rows run past the column.
		if (rows.size() > ROWS_SHOWN) {
			int h = BODY_BOTTOM - BODY_TOP, barH = Math.max(8, h * ROWS_SHOWN / rows.size()), barY = (h - barH) * first / (rows.size() - ROWS_SHOWN);
			g.fill(left + LIST_X + LIST_W + 1, top + BODY_TOP, left + LIST_X + LIST_W + 3, top + BODY_BOTTOM, HallHud.CARD);
			g.fill(left + LIST_X + LIST_W + 1, top + BODY_TOP + barY, left + LIST_X + LIST_W + 3, top + BODY_TOP + barY + barH, TalkUi.GOLD_DIM);
		}
	}

	/** The row under the mouse on the list, or null. */
	private Row rowAt(double mouseX, double mouseY) {
		List<Row> rows = rows();
		int first = scrolled(rows.size()), y = top + BODY_TOP;
		for (int i = first; i < rows.size() && i < first + ROWS_SHOWN; i++, y += ROW_H) {
			Row r = rows.get(i);
			if (r.label() == null && in(mouseX, mouseY, left + LIST_X, y, LIST_W, ROW_H)) return r;
		}
		return null;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		if ((tab == ENTER || tab == CULTIVATION) && in(mouseX, mouseY, left + LIST_X, top + BODY_TOP, LIST_W + 4, BODY_BOTTOM - BODY_TOP)) {
			scroll -= (int) Math.signum(delta);
			scrolled(rows().size());
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, delta);
	}

	private List<Button> enterButtons() {
		List<Button> out = new ArrayList<>();
		int x = left + PANE_X, y = top + BODY_TOP + 12, w = (PANE_W - 8) / 3;
		String[] ways = {"open", "closed", "list"}, words = {"open", "closed", "listed"};
		for (int i = 0; i < 3; i++) out.add(new Button(x + i * (w + 4), y, w, t(words[i]), RealmSeat.ACT_SHIELD, ways[i], true, page.shield() == i));
		out.add(new Button(x, top + sectY(), PANE_W, t(page.sect() ? "sect_on" : "sect_off"), RealmSeat.ACT_SECT, page.sect() ? "off" : "on", true, page.sect()));
		String name = nameBox == null ? "" : nameBox.getValue().trim();
		int by = top + boxTop(), rest = PANE_W - BOX_W - 4;
		out.add(new Button(x + BOX_W + 4, by, rest / 2 + 6, t("add"), RealmSeat.ACT_LIST_ADD, name, !name.isEmpty(), false));
		out.add(new Button(x + BOX_W + 4 + rest / 2 + 10, by, rest - rest / 2 - 10, t("exile"), RealmSeat.ACT_EXILE, name, !name.isEmpty(), false));
		if (!picked.isEmpty()) {
			out.add(new Button(x, by + 23, PANE_W, pickedExile ? t("pardon", picked) : t("remove", picked),
					pickedExile ? RealmSeat.ACT_PARDON : RealmSeat.ACT_LIST_REMOVE, picked, true, false));
		}
		return out;
	}

	private Component renderEnter(GuiGraphics g, int mouseX, int mouseY) {
		renderRows(g, mouseX, mouseY);
		g.drawString(font, t("shield"), left + PANE_X, top + BODY_TOP, TalkUi.GOLD_TEXT, false);
		paneText(g, List.of(shieldHelp()), BODY_TOP + 29);
		renderButtons(g, enterButtons(), mouseX, mouseY);
		return null;
	}

	private List<Button> gateButtons() {
		List<Button> out = new ArrayList<>();
		int x = left + PANE_X, y = top + BODY_TOP + 12, w = (PANE_W - 8) / 3;
		String[] ways = {"dawn", "open", "sealed"}, words = {"dawn", "held", "sealed"};
		for (int i = 0; i < 3; i++) out.add(new Button(x + i * (w + 4), y, w, t(words[i]), RealmSeat.ACT_GATE, ways[i], true, page.gate() == i));
		return out;
	}

	private Component renderGate(GuiGraphics g, int mouseX, int mouseY) {
		g.drawString(font, t("gate_title"), left + PANE_X, top + BODY_TOP, TalkUi.GOLD_TEXT, false);
		renderButtons(g, gateButtons(), mouseX, mouseY);
		List<Component> lines = new ArrayList<>();
		lines.add(page.gate() == 1 ? t("gate_held") : page.gate() == 2 ? t("gate_sealed")
				: page.gateWait() == 0 ? t("gate_open_now") : t("gate_dawn_in", (page.gateWait() + 1199) / 1200));
		lines.add(t("gate_help").withStyle(s -> s.withColor(TalkUi.MUTED)));
		paneText(g, lines, BODY_TOP + 34);
		return null;
	}

	private List<Button> cultivationButtons() {
		List<Button> out = new ArrayList<>();
		int x = left + PANE_X;
		String name = nameBox == null ? "" : nameBox.getValue().trim();
		out.add(new Button(x + BOX_W + 4, top + boxTop(), PANE_W - BOX_W - 4, t("forbid"), RealmSeat.ACT_FORBID, name, !name.isEmpty(), false));
		if (!picked.isEmpty() && !pickedExile) out.add(new Button(x, top + BODY_TOP + 34, PANE_W, t("allow", picked), RealmSeat.ACT_ALLOW, picked, true, false));
		out.add(new Button(x, top + BODY_TOP + 62, PANE_W, t("spot"), RealmSeat.ACT_SPOT, "", page.spotNext() == 0, false));
		return out;
	}

	private Component renderCultivation(GuiGraphics g, int mouseX, int mouseY) {
		renderRows(g, mouseX, mouseY);
		g.drawString(font, t("forbid"), left + PANE_X, top + BODY_TOP, TalkUi.GOLD_TEXT, false);
		renderButtons(g, cultivationButtons(), mouseX, mouseY);
		List<Component> lines = new ArrayList<>();
		if (page.spotOn()) lines.add(t("spot_on", page.spotX(), page.spotZ(), (page.spotLeft() + 1199) / 1200));
		lines.add(page.spotNext() == 0 ? t("spot_ready") : t("spot_wait", (page.spotNext() + 1199) / 1200));
		paneText(g, lines, BODY_TOP + 80);
		return null;
	}

	private List<Button> offeringButtons() {
		int y = BODY_TOP + Math.max(84, paneHeight(offeringLines()) + 2);
		return List.of(new Button(left + PANE_X, top + y, PANE_W, t("offer"), RealmSeat.ACT_OFFER, "", page.worth() > 0 && page.unrest() > 0, false));
	}

	private Component renderOfferings(GuiGraphics g, int mouseX, int mouseY) {
		paneText(g, offeringLines(), BODY_TOP);
		renderButtons(g, offeringButtons(), mouseX, mouseY);
		return null;
	}

	private List<Button> hallButtons() {
		List<Button> out = new ArrayList<>();
		int x = left + PANE_X, y = top + BODY_TOP + 12, w = (PANE_W - 12) / 4;
		String[] styles = {"jade", "vermilion", "moon", "ink"};
		for (int i = 0; i < 4; i++) out.add(new Button(x + i * (w + 4), y, w, t("style_" + styles[i]), RealmSeat.ACT_STYLE, styles[i], true, page.style() == i));
		String name = nameBox == null ? "" : nameBox.getValue().trim();
		out.add(new Button(x + BOX_W + 4, top + boxTop(), PANE_W - BOX_W - 4, t("handover"), RealmSeat.ACT_HANDOVER, name, !name.isEmpty(), false));
		out.add(new Button(x, top + abandonButtonY(), PANE_W, t("abandon"), RealmSeat.ACT_ABANDON, "", true, false));
		return out;
	}

	private Component renderHall(GuiGraphics g, int mouseX, int mouseY) {
		g.drawString(font, t("style"), left + PANE_X, top + BODY_TOP, TalkUi.GOLD_TEXT, false);
		g.drawString(font, t("handover"), left + PANE_X, top + BODY_TOP + 34, TalkUi.GOLD_TEXT, false);
		paneText(g, List.of(t("handover_help").withStyle(s -> s.withColor(TalkUi.MUTED))), BODY_TOP + 46);
		g.drawString(font, t("abandon"), left + PANE_X, top + abandonY(), TalkUi.WARNING, false);
		paneText(g, List.of(t("abandon_help").withStyle(s -> s.withColor(TalkUi.MUTED))), abandonY() + 11);
		renderButtons(g, hallButtons(), mouseX, mouseY);
		return null;
	}

	private List<Button> buttons() {
		return switch (tab) {
			case ENTER -> enterButtons();
			case GATE -> gateButtons();
			case CULTIVATION -> cultivationButtons();
			case OFFERINGS -> offeringButtons();
			case HALL -> hallButtons();
			default -> List.of();
		};
	}

	// --- The mouse ---

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Step mode: a place on the map clicked is stepped to (C2S seat_act STEP "x z"; the server's rules: KeeperPowers#stepTo).
		int size = mapSize();
		if (button == 0 && stepping && tab == REALM && in(mouseX, mouseY, left + LIST_X, top + BODY_TOP, size, size)) {
			AstralPlanets planets = AstralPlanets.get();
			AstralPlanets.Corpse c = planets == null ? null : planets.corpse(page.corpse());
			if (c != null) {
				double u = (mouseX - left - LIST_X) / (size - 1), v = (mouseY - top - BODY_TOP) / (size - 1);
				int x = (int) Math.floor(CorpseLand.landX(c.index()) + (u - 0.5) * c.landLength());
				int z = (int) Math.floor(CorpseLand.landZ(c.index()) + (v - 0.5) * c.landLength());
				send(RealmSeat.ACT_STEP, x + " " + z);
				onClose();
				return true;
			}
		}
		if (button == 0) {
			for (int t = 0; t < TABS.length; t++) {
				if (in(mouseX, mouseY, tabX(t), top + TABS_Y, tabW(t), 13)) {
					if (tab != t) {
						picked = "";
						scroll = 0;
					}
					tab = t;
					placeBox();
					return true;
				}
			}
			for (Button b : buttons()) {
				if (b.enabled() && in(mouseX, mouseY, b.x(), b.y(), b.w(), BUTTON_H)) {
					send(b.act(), b.word());
					if (b.act() == RealmSeat.ACT_LIST_REMOVE || b.act() == RealmSeat.ACT_PARDON || b.act() == RealmSeat.ACT_ALLOW) picked = "";
					if ((b.act() == RealmSeat.ACT_LIST_ADD || b.act() == RealmSeat.ACT_EXILE || b.act() == RealmSeat.ACT_FORBID) && nameBox != null) nameBox.setValue("");
					minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
					return true;
				}
			}
			Row row = rowAt(mouseX, mouseY);
			if (row != null) {
				picked = row.name();
				pickedExile = row.exile();
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}
}
