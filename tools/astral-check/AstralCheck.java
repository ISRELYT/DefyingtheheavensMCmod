import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The Astral Realm's checker (the Astral brief §2.6, §3.6 and §10, 2026-11-23): what VfxCheck doesn't measure in the runs of
 * {@code /vfxcapture astral:...} (the mod's AstralCapture). One file, no libraries, like VfxCheck; run from the repository's root:
 * <pre>
 *   java tools/astral-check/AstralCheck.java star &lt;run folder&gt; --out &lt;folder&gt;
 *   java tools/astral-check/AstralCheck.java sky &lt;run folder&gt; --out &lt;folder&gt; [--key]
 *   java tools/astral-check/AstralCheck.java compare &lt;run folder&gt; --out &lt;folder&gt;
 *   java tools/astral-check/AstralCheck.java orbit &lt;maps folder&gt; --out &lt;folder&gt;
 * </pre>
 * <b>star</b>: in every frame of every view, the star's face (its radius on screen: where its light falls off most steeply), its corona's
 * body's outer radius (where the light comes down to a tenth of the face's edge above the black, read in 16 sectors, the lower quarter's
 * taken: between its turning streamers), their ratio, and the light above the black in a disc round the star (3.2 of its faces, at least
 * 7 px); against what the star's size as drawn predicts from where the eye was (the record's way). Checks: the ratio holds within ±10%
 * of its median in every resolved frame (the brief's rule; the 95th percentile and the median by distance band beside it); the face grows
 * smoothly (no step over 1.5 times what the distance change predicts), its middle in the frame; the light has no step. Writes
 * {@code <view>-star.csv}, a chart and a sheet of twelve frames.
 * <p>
 * <b>sky</b>: in each cube face's middle frame, every real star drawn as a point (the record's stars, projected and sized as the client
 * draws them; none behind a drawn planet or a nearer star's face) and every point of the backdrop (the frame's local peaks away from the
 * real stars and the drawn planets): the dimmest real star against the brightest backdrop point (it must be over 1; "n/a" with no real
 * star or under 5% of the frame open), how many points stand above set levels, and the share of the open sky the nebulae lift above
 * black. With {@code --key}, the four-view test sheet too: four views plain, and the same with the counted real stars circled.
 * <p>
 * <b>compare</b> (Part C): a {@code compare:biome} run's two places side by side (the Overworld left, the planet right), each
 * camera's last frame, and the brief's numbers (§4.4) for both, the planet's against the Overworld's (within ±20% the target): each
 * surface block's share, the caves' open share, ores and trees per chunk, and the chunks' making times.
 * <p>
 * <b>orbit</b> (Part C): a new planet's painting from orbit beside a map of its land's biomes as its generator chose them (the
 * harness's maps: {@code painting.png}, {@code map-ground.png}, {@code map-painter.png} and {@code maps.json}), and how far they agree.
 * <p>
 * Luma is Rec. 709 (0 black, 1 white), as VfxCheck's. The camera is the client's: vertical field of view 70 degrees (the test clients'),
 * the frame's own size, Minecraft's yaw and pitch.
 */
public final class AstralCheck {
	static final double FOV = 70;
	/** The corona's edge is read in this many sectors round the star, and their median taken. */
	static final int SECTORS = 16;
	/**
	 * A step in the spikes' arms' light (log, two frames on against the trend either side) over this counts, the star still a point
	 * (round 4's technical review's figure: round 3's fly-ins, whose spikes did switch, read 0.08 at worst by it; the fixes' 0.03 to 0.04).
	 */
	static final double ARM_STEP = 0.05;
	static final Color INK = new Color(0x15171C), TEXT = new Color(0xE8E6E1), DIM = new Color(0x8A8F98), GOLD = new Color(0xE6A23C),
			GREEN = new Color(0x3E8C72), RED = new Color(0xE05A5A), VIOLET = new Color(0xA77BFF);

	public static void main(String[] args) throws Exception {
		List<String> pos = new ArrayList<>();
		Map<String, String> opt = new LinkedHashMap<>();
		for (int i = 0; i < args.length; i++) {
			if (args[i].startsWith("--")) {
				String k = args[i].substring(2);
				boolean flag = i + 1 >= args.length || args[i + 1].startsWith("--");
				opt.put(k, flag ? "true" : args[++i]);
			} else pos.add(args[i]);
		}
		if (pos.size() < 2) {
			System.out.println("usage: AstralCheck star|sky|compare <run folder> --out <folder> [--key], or orbit <maps folder> --out <folder>");
			return;
		}
		Path runDir = Path.of(pos.get(1));
		Path out = Path.of(opt.getOrDefault("out", runDir.resolve("astral-check").toString())).resolve(runDir.getFileName().toString());
		Files.createDirectories(out);
		if (pos.get(0).equals("orbit")) {
			StringBuilder report = new StringBuilder("# AstralCheck: ").append(runDir.getFileName()).append(" (from orbit and on the ground)\n\n");
			orbit(runDir, out, report);
			Files.writeString(out.resolve("astral-report.md"), report, StandardCharsets.UTF_8);
			System.out.println("wrote " + out.resolve("astral-report.md"));
			return;
		}
		@SuppressWarnings("unchecked") Map<String, Object> server = (Map<String, Object>) Json.parse(Files.readString(runDir.resolve("server.json"), StandardCharsets.UTF_8));
		StringBuilder report = new StringBuilder();
		report.append("# AstralCheck: ").append(runDir.getFileName()).append("\n\n").append("Spec: `").append(server.get("spec")).append("`\n\n");
		switch (pos.get(0)) {
			case "star" -> star(runDir, out, server, report);
			case "sky" -> sky(runDir, out, server, report, opt.containsKey("key"));
			case "compare" -> compare(runDir, out, server, report, opt.containsKey("blind"));
			case "life" -> life(runDir, out, server, report, opt.containsKey("blind"));
			default -> throw new IllegalArgumentException("star, sky, compare, life or orbit");
		}
		Files.writeString(out.resolve("astral-report.md"), report, StandardCharsets.UTF_8);
		System.out.println("wrote " + out.resolve("astral-report.md"));
	}

	// --- star ---

	/**
	 * One frame's readings. Beside round 3's: {@code arms}, the light above the black in a ring 8 to 22 px from the star's middle, other
	 * bodies left out (its spikes' arms; round 4's technical review: a 30 px disc held too much else to see their steps);
	 * {@code at13}, {@code at15}, {@code at20}, the corona's light between its rays at 1.3, 1.5 and 2 faces out over the face edge's (both
	 * above the sky beyond); {@code limb1}, {@code limb2}, where the face's edge crosses the frame's rows at a quarter and three quarters
	 * down, as a share of the true angle (an off-centre view, its middle off the frame; NaN where not read).
	 */
	record Row(long tick, double d, double predicted, double face, double corona, double ratio, double total, double cx, double cy, boolean onScreen,
			double coronaMean, boolean centreOn, double coronaRays, double arms, double at13, double at15, double at20, double limb1, double limb2) {}

	/**
	 * Every other body in the frame that could lie in the measure round the star, as {x, y, radius} on screen (px): the record's other
	 * stars (their face and corona, or their point's halo and spikes, at least 14 px) and planets (their disc and air), sized as the sky
	 * draws them. The corona's reading leaves them out (Checkpoint B, round 3: at faces of 12 to 20 px a neighbour's halo, a far sun over
	 * the limb and a planet 1.5 to 3 faces out lifted it; the user's word, 2026-11-24: keep the rule, leave other bodies out).
	 */
	@SuppressWarnings("unchecked")
	static List<double[]> others(List<Object> stars, List<Object> planets, int target, double[] eye, double yaw, double pitch, int w, int h, double[] own) {
		List<double[]> out = new ArrayList<>();
		if (stars == null) return out;
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		Map<Integer, List<Object>> byIndex = new HashMap<>();
		for (Object o : stars) {
			List<Object> s = (List<Object>) o;
			int i = (int) num(s.get(0));
			byIndex.put(i, s);
			if (i == target) continue;
			double[] rel = {num(s.get(1)) - eye[0], num(s.get(2)) - eye[1], num(s.get(3)) - eye[2]};
			double[] p = project(rel, yaw, pitch, w, h);
			if (p == null) continue;
			double d = Math.sqrt(dot(rel, rel)), r = num(s.get(4)) * drawnShare(i, d, num(s.get(4)), own);
			double rpx = Math.tan(Math.min(Math.asin(Math.min(1, r / Math.max(d, r))), 1.45)) * focal;
			out.add(new double[] {p[0], p[1], Math.max(14, 2.8 * rpx + 8)});
		}
		if (planets == null) return out;
		for (Object o : planets) {
			List<Object> pl = (List<Object>) o;
			double[] rel = {num(pl.get(1)) - eye[0], num(pl.get(2)) - eye[1], num(pl.get(3)) - eye[2]};
			double d = Math.sqrt(dot(rel, rel));
			double share = 1;
			List<Object> sun = pl.size() > 6 ? byIndex.get((int) num(pl.get(6))) : null;
			if (sun != null) {
				double sr = num(sun.get(4)), eyeToSun = dist(new double[] {num(sun.get(1)), num(sun.get(2)), num(sun.get(3))}, eye);
				share = Math.max(drawnShare((int) num(sun.get(0)), eyeToSun, sr, own), sizeShare(d / sr));
			}
			double r = num(pl.get(4)) * share;
			double rpx = Math.atan(r / d) * focal;
			if (rpx * 2 < 0.35) continue;
			double[] p = project(rel, yaw, pitch, w, h);
			if (p == null) continue;
			out.add(new double[] {p[0], p[1], rpx * 1.3 + 4});
		}
		return out;
	}

	@SuppressWarnings("unchecked")
	static void star(Path runDir, Path out, Map<String, Object> server, StringBuilder rep) throws IOException {
		Map<String, Object> astral = (Map<String, Object>) server.get("astral");
		Map<String, Object> star = (Map<String, Object>) astral.get("star");
		double[] sp = vec(star.get("pos"));
		double radius = num(star.get("radius"));
		rep.append("Star ").append(star.get("name")).append(" (index ").append(fmt0(num(star.get("index")))).append("), radius ").append(fmt0(radius))
				.append(", from ").append(fmt0(num(star.get("far")))).append(" blocks to ").append(fmt0(num(star.get("near")))).append(" (")
				.append(String.format(Locale.ROOT, "%.2f", num(star.get("near")) / radius)).append(" radii).\n\n");
		rep.append("| View | Frames | Ratio median | Ratio spread (resolved) | With the streamers (median sector) | Whole-ring ratio (first measure) | Steps in growth | Steps in light | Verdict |\n|---|---|---|---|---|---|---|---|---|\n");
		List<Object> ways = (List<Object>) astral.get("ways");
		List<Object> stars = (List<Object>) astral.get("stars"), planets = (List<Object>) astral.get("planets");
		int targetIndex = (int) num(star.get("index"));
		StringBuilder notes = new StringBuilder();
		for (Object w : ways) {
			Map<String, Object> way = (Map<String, Object>) w;
			String view = (String) way.get("view");
			Path frames = runDir.resolve(view).resolve("frames");
			if (!Files.isDirectory(frames)) {
				rep.append("| ").append(view).append(" | none | | | | | **FAIL** (no frames) |\n");
				continue;
			}
			TreeMap<Long, Path> byTick = framesByTick(frames);
			List<Object> rows = (List<Object>) way.get("way");
			// Each row's tick is the frame that shows it (AstralCapture sets a place the tick before its frame). Flying straight at the
			// star, its place on screen never moves, so no lag can be read from the frames; a tick either way is 1% of the distance.
			int lag = 0;
			List<Row> result = new ArrayList<>();
			for (Object o : rows) {
				List<Object> row = (List<Object>) o;
				long tick = (long) num(row.get(0)) + lag;
				Path f = byTick.get(tick);
				if (f == null) continue;
				BufferedImage img = ImageIO.read(f.toFile());
				double[] eye = {num(row.get(1)), num(row.get(2)), num(row.get(3))};
				double yaw = num(row.get(4)), pitch = num(row.get(5)), d = num(row.get(6));
				// Its size as the sky draws it: eased, but true in one's own system (AstralSky#ownSystem).
				double[] own = stars == null ? new double[] {-1, 0} : ownSystem(stars, planets, eye);
				double share = drawnShare(targetIndex, dist(sp, eye), radius, own);
				result.add(measureStar(img, eye, yaw, pitch, sp, radius, d, tick, share,
						others(stars, planets, targetIndex, eye, yaw, pitch, img.getWidth(), img.getHeight(), own)));
			}
			writeStarCsv(out.resolve(view + "-star.csv"), result);
			chart(out.resolve(view + "-star-chart.png"), view, result);
			sheet(out.resolve(view + "-star-sheet.png"), view, byTick, result);
			// The checks.
			// Resolved: a face 12 px or more in radius (smaller, a pixel either way is a tenth or more of the ratio), its corona on screen.
			List<Row> resolved = result.stream().filter(r -> r.face >= 12 && r.onScreen && r.corona > r.face).toList();
			double median = median(resolved.stream().mapToDouble(Row::ratio).toArray());
			double spread = 0;
			for (Row r : resolved) spread = Math.max(spread, Math.abs(r.ratio / median - 1));
			// The pass is the brief's (§2.6): every resolved frame within ±10% of the median. (Round 2 loosened it to 95% of frames after
			// seeing the runs: fitting the yardstick to the work, round 2's technical review; put back.) Beside it, for the user's word on a
			// rule: the 95th percentile, and the median by distance band (ten frames each), which is what drifts if the proportion does.
			double[] deviations = resolved.stream().mapToDouble(r -> Math.abs(r.ratio / median - 1)).sorted().toArray();
			double spread95 = deviations.length == 0 ? 0 : deviations[Math.min(deviations.length - 1, (int) Math.ceil(deviations.length * 0.95) - 1)];
			double bandSpread = 0;
			for (int from = 0; from + 10 <= resolved.size(); from += 10) {
				double band = median(resolved.subList(from, from + 10).stream().mapToDouble(Row::ratio).toArray());
				bandSpread = Math.max(bandSpread, Math.abs(band / median - 1));
			}
			// The old measure beside it (the whole ring's mean), for the record.
			double wholeMedian = median(resolved.stream().mapToDouble(r -> r.coronaMean / r.face).toArray());
			double wholeSpread = 0;
			for (Row r : resolved) wholeSpread = Math.max(wholeSpread, Math.abs(r.coronaMean / r.face / wholeMedian - 1));
			int within = 0;
			for (Row r : resolved) if (Math.abs(r.ratio / median - 1) <= 0.10) within++;
			// The median sector beside it, the streamers and all.
			double raysMedian = median(resolved.stream().mapToDouble(r -> r.coronaRays / r.face).toArray());
			double raysSpread = 0;
			for (Row r : resolved) raysSpread = Math.max(raysSpread, Math.abs(r.coronaRays / r.face / raysMedian - 1));
			int growthSteps = 0, lightSteps = 0, growthPairs = 0, lightPairs = 0, armSteps = 0, armPairs = 0;
			double armWorst = 0;
			for (int i = 1; i < result.size(); i++) {
				Row a = result.get(i - 1), b = result.get(i);
				// Only while its middle is in the frame (2026-11-24): at 80 degrees off the view its centre lies 2,000 px off the frame's
				// edge, and the "face" read there is the frame's own light.
				if (a.centreOn && b.centreOn && a.face >= 3 && b.face >= 3 && a.predicted > 0 && b.predicted > 0) {
					growthPairs++;
					double want = b.predicted / a.predicted, got = b.face / a.face;
					if (got > want * 1.5 || got < want / 1.5) growthSteps++;
				}
				// The light round the star (its own region of the frame: round 1's technical review, the whole frame's hid the star's own).
				if (i >= 2 && i + 1 < result.size() && a.centreOn && b.centreOn && result.get(i - 2).centreOn && result.get(i + 1).centreOn) {
					Row before = result.get(i - 2), after = result.get(i + 1);
					if (a.total > 0 && b.total > 0 && before.total > 0 && after.total > 0) {
						lightPairs++;
						double step = Math.log(b.total / a.total) - (Math.log(a.total / before.total) + Math.log(after.total / b.total)) / 2;
						if (Math.abs(step) > 0.2) lightSteps++;
					}
				}
				// The spikes' arms while the star is a point (its face predicted under 3 px): their light two frames on against the trend
				// of the two-frame steps either side (the client is moved every second tick, which alone swings a frame against the next:
				// round 4's technical review), a step over ARM_STEP in log counted.
				if (i >= 4 && i + 4 < result.size() && b.predicted < 3) {
					Row r0 = result.get(i - 4), r1 = result.get(i - 2), r3 = result.get(i + 2), r4 = result.get(i + 4);
					boolean in = r0.centreOn && r1.centreOn && b.centreOn && r3.centreOn && r4.centreOn;
					if (in && r0.arms > 0 && r1.arms > 0 && b.arms > 0 && r3.arms > 0 && r4.arms > 0) {
						armPairs++;
						double step = Math.log(b.arms / r1.arms) - (Math.log(r1.arms / r0.arms) + Math.log(r3.arms / b.arms)) / 2;
						armWorst = Math.max(armWorst, Math.abs(step));
						if (Math.abs(step) > ARM_STEP) armSteps++;
					}
				}
			}
			// The corona's light at set shares of the face (beside the rule, round 3's technical review): each reading's median over the
			// resolved frames, and how far the frames stray from it.
			StringBuilder at = new StringBuilder();
			String[] atNames = {"1.3", "1.5", "2.0"};
			for (int k = 0; k < 3; k++) {
				final int kk = k;
				double[] v = resolved.stream().mapToDouble(r -> kk == 0 ? r.at13 : kk == 1 ? r.at15 : r.at20).filter(x -> !Double.isNaN(x)).toArray();
				if (v.length == 0) continue;
				double m = median(v), lo = Arrays.stream(v).min().orElse(0), hi = Arrays.stream(v).max().orElse(0);
				at.append(at.length() == 0 ? "" : "; ").append(atNames[k]).append(String.format(Locale.ROOT, " faces %.3f (%.3f to %.3f)", m, lo, hi));
			}
			if (at.length() > 0) notes.append("- `").append(view).append("`: the corona's light between its rays over the face edge's, ").append(at).append(".\n");
			// Where the face's edge crosses the rows of a view whose middle is off the frame (the 80-degree view: round 3's technical
			// review, no measure), as a share of its true angle.
			double[] limbs = result.stream().flatMapToDouble(r -> java.util.stream.DoubleStream.of(r.limb1, r.limb2)).filter(x -> !Double.isNaN(x)).toArray();
			if (limbs.length > 0) {
				notes.append("- `").append(view).append(String.format(Locale.ROOT, "`: the limb off the frame's middle, %d readings in %d frames: %.3f to %.3f of the true angle (median %.3f).\n",
						limbs.length, result.stream().filter(r -> !Double.isNaN(r.limb1) || !Double.isNaN(r.limb2)).count(),
						Arrays.stream(limbs).min().orElse(0), Arrays.stream(limbs).max().orElse(0), median(limbs)));
			}
			// Nothing measured (the star's middle never in the frame): "n/a", never "pass" (round 1's technical review).
			boolean measured = !resolved.isEmpty() || growthPairs > 0 || lightPairs > 0;
			boolean pass = (resolved.isEmpty() || spread <= 0.10) && growthSteps == 0 && lightSteps == 0 && armSteps == 0;
			rep.append("| ").append(view).append(" | ").append(result.size()).append(" (lag ").append(lag).append(") | ")
					.append(resolved.isEmpty() ? "n/a" : String.format(Locale.ROOT, "%.2f", median)).append(" | ")
					.append(resolved.isEmpty() ? "n/a" : String.format(Locale.ROOT, "±%.0f%% over %d (%d within ±10%%; 95%% within ±%.0f%%; by distance band ±%.0f%%)",
							spread * 100, resolved.size(), within, spread95 * 100, bandSpread * 100)).append(" | ")
					.append(resolved.isEmpty() ? "n/a" : String.format(Locale.ROOT, "%.2f, ±%.0f%%", raysMedian, raysSpread * 100)).append(" | ")
					.append(resolved.isEmpty() ? "n/a" : String.format(Locale.ROOT, "%.2f, ±%.0f%%", wholeMedian, wholeSpread * 100)).append(" | ")
					.append(growthSteps).append(" of ").append(growthPairs).append(" | ").append(lightSteps).append(" of ").append(lightPairs)
					.append("; arms: ").append(armSteps).append(" of ").append(armPairs).append(String.format(Locale.ROOT, " (worst %.2f)", armWorst)).append(" | ")
					.append(!measured ? "n/a (its middle never in the frame)" : pass ? "pass" : "**FAIL**").append(" |\n");
		}
		if (notes.length() > 0) rep.append("\n").append(notes);
		rep.append("\nA frame counts as resolved once the face is 12 px in radius and the corona ends on screen. The ratio is the corona's ")
				.append("body's outer radius over the face's: its edge read in each of ").append(SECTORS).append(" sectors round the star, the lower quarter's ")
				.append("taken (the corona between its turning streamers), every other star and planet in the frame left out (its face and corona or ")
				.append("its point's halo, a planet's disc and air, as the sky draws them: the user's word, 2026-11-24). Beside it, the median sector ")
				.append("(streamers and all: a ray's reach or a gap's as they turn) and the whole ring's mean (a planet or star crossing the rings lifted ")
				.append("it in a frame or two). A growth step: a frame whose face grows (or shrinks) more than 1.5 times what the distance predicts, the ")
				.append("star's middle in the frame; the size predicted as the sky draws it, eased from afar but true in one's own system. ")
				.append("A light step: the light above the black round the star (a disc 3.2 of its faces in radius, at least 7 px) jumping by more ")
				.append("than 0.2 in log against its neighbours' trend, its middle in the frame. An arms step: while the star is a point, the light in a ")
				.append("ring 8 to 22 px from its middle (its spikes' arms, other bodies left out) two frames on, against the two-frame steps either ")
				.append("side, by more than ").append(ARM_STEP).append(" in log (the client is moved every second tick). Steps are counted \"of\" the ")
				.append("pairs of frames measured.\n");
	}

	/**
	 * One frame: where the star should be and how large ({@code share} of its true size, as the sky draws it), and what the frame shows
	 * round there, the {@code others} (other bodies, {x, y, radius} on screen) left out of the corona's reading.
	 */
	static Row measureStar(BufferedImage img, double[] eye, double yaw, double pitch, double[] sp, double radius, double d, long tick, double share,
			List<double[]> others) {
		int w = img.getWidth(), h = img.getHeight();
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		double[] rel = {sp[0] - eye[0], sp[1] - eye[1], sp[2] - eye[2]};
		double[] p = project(rel, yaw, pitch, w, h);
		// The size it is drawn at (StarDraw#sizeShare and AstralSky#ownSystem: true within 8 radii and in one's own system, easing to a
		// speck's share by 40 radii elsewhere).
		double far = dist(sp, eye);
		double drawn = radius * share;
		double ang = Math.asin(Math.min(1, drawn / Math.max(drawn, far)));
		double predicted = Math.tan(Math.min(ang, Math.toRadians(85))) * focal;
		float[] luma = luma(img);
		double bg = percentile(luma, 0.05);
		boolean[] out = new boolean[w * h];
		for (double[] o : others) mask(out, w, h, o[0], o[1], o[2]);
		// Never the star itself: a body lying over it on screen (its own system's planets, from afar) took its heart out of the profile,
		// and the face was read at the mask's edge (13 to 16 px for a point under one).
		if (p != null) {
			double keep = Math.max(5, predicted + 3);
			for (int y = (int) Math.max(0, p[1] - keep); y <= Math.min(h - 1, p[1] + keep); y++)
				for (int x = (int) Math.max(0, p[0] - keep); x <= Math.min(w - 1, p[0] + keep); x++)
					if (sq(x - p[0]) + sq(y - p[1]) <= keep * keep) out[y * w + x] = false;
		}
		// Where the face's edge crosses the rows a quarter and three quarters down, as a share of its true angle, when its middle is off
		// the frame (the 80-degree view): along each row, the steepest fall of the light within 60 px of where the angle to its middle
		// passes the face's.
		double[] limbs = {Double.NaN, Double.NaN};
		boolean centreIn = p != null && p[0] >= 0 && p[1] >= 0 && p[0] < w && p[1] < h;
		if (!centreIn && ang > 0.02) {
			double rn = Math.sqrt(dot(rel, rel));
			double[] dir = {rel[0] / rn, rel[1] / rn, rel[2] / rn};
			for (int k = 0; k < 2; k++) {
				int row = k == 0 ? h / 4 : 3 * h / 4;
				int cross = -1;
				double prev = rayAngle(0, row, w, h, yaw, pitch, dir);
				for (int x = 1; x < w && cross < 0; x++) {
					double a = rayAngle(x, row, w, h, yaw, pitch, dir);
					if ((prev - ang) * (a - ang) <= 0) cross = x;
					prev = a;
				}
				if (cross < 0) continue;
				double steepest = 0;
				int at = -1;
				for (int x = Math.max(2, cross - 60); x < Math.min(w - 2, cross + 60); x++) {
					double fall = Math.abs((luma[row * w + x - 2] + luma[row * w + x - 1]) - (luma[row * w + x + 1] + luma[row * w + x + 2]));
					if (fall > steepest) {
						steepest = fall;
						at = x;
					}
				}
				if (at > 0 && steepest > 0.05) limbs[k] = rayAngle(at, row, w, h, yaw, pitch, dir) / ang;
			}
		}
		double cx = p == null ? w / 2.0 : p[0], cy = p == null ? h / 2.0 : p[1];
		// The centre refined: the light's centroid near the prediction (the brightest 20% within the face's predicted reach).
		int reach = (int) Math.max(6, Math.min(Math.max(w, h), predicted * 1.2));
		double peak = 0;
		for (int y = (int) Math.max(0, cy - reach); y < Math.min(h, cy + reach); y++)
			for (int x = (int) Math.max(0, cx - reach); x < Math.min(w, cx + reach); x++) peak = Math.max(peak, luma[y * w + x]);
		double sx = 0, sy = 0, sw = 0;
		for (int y = (int) Math.max(0, cy - reach); y < Math.min(h, cy + reach); y++)
			for (int x = (int) Math.max(0, cx - reach); x < Math.min(w, cx + reach); x++) {
				double v = luma[y * w + x];
				if (v >= peak * 0.8) {
					sx += x * v;
					sy += y * v;
					sw += v;
				}
			}
		if (sw > 0 && p != null && Math.hypot(sx / sw - cx, sy / sw - cy) < Math.max(8, predicted)) {
			cx = sx / sw;
			cy = sy / sw;
		}
		boolean onScreen = cx >= 0 && cy >= 0 && cx < w && cy < h;
		// The radial profile from the centre, a pixel a ring, out to the far corner (the other bodies left out).
		int maxR = (int) Math.ceil(Math.hypot(Math.max(cx, w - cx), Math.max(cy, h - cy)));
		double[] sum = new double[maxR + 2];
		int[] count = new int[maxR + 2];
		for (int y = 0; y < h; y++)
			for (int x = 0; x < w; x++) {
				if (out[y * w + x]) continue;
				int r = (int) Math.round(Math.hypot(x - cx, y - cy));
				if (r <= maxR) {
					sum[r] += luma[y * w + x];
					count[r]++;
				}
			}
		double[] prof = new double[maxR + 1];
		for (int r = 0; r <= maxR; r++) prof[r] = count[r] == 0 ? (r > 0 ? prof[r - 1] : 0) : sum[r] / count[r];
		// The face's edge: the steepest fall of the profile (smoothed), past its first pixel, within three times its predicted size and
		// 12 px (round 3, 2026-11-24: searched out to the frame's far corner, near the frame's edge at 45° it caught a fall 1,146 px out
		// every other frame, the face read 41, 1146, 44, 1146, 50 px; the frames show no such thing).
		double face = 0, steep = 0;
		int reachFace = (int) Math.min(maxR - 1, Math.ceil(3 * predicted + 12));
		for (int r = 1; r < reachFace; r++) {
			double fall = (prof[r - 1] - prof[r + 1]) / 2;
			if (fall > steep) {
				steep = fall;
				face = r;
			}
		}
		double edge = face < prof.length ? prof[(int) face] : 0;
		double corona = face;
		// The sky round the star just past where its corona ends (StarDraw#CORONA, 2.6 faces): the profile's darker rings from 2.8 to 3.6
		// faces out, the glare's broad light in it too, so the corona's edge is read against what lies beyond it; else the frame's black.
		double local = bg;
		int from = (int) Math.max(face * 2.8, face + 8), to = (int) Math.min(maxR, Math.max(face * 3.6, from + 8));
		if (to > from + 4) {
			double[] ring = Arrays.copyOfRange(prof, from, to);
			Arrays.sort(ring);
			local = ring[ring.length / 4];
		}
		double level = local + 0.1 * Math.max(0, edge - local);
		for (int r = (int) face; r <= maxR; r++) {
			corona = r;
			if (prof[r] <= level) break;
		}
		double coronaMean = corona;
		// The same edge read in each of SECTORS sectors round the star, and the median of them taken (2026-11-24): the whole ring's mean
		// rose wherever a planet or another star crossed the rings past the corona's edge in a frame or two (the ratio jumping from 1.22 to
		// 1.9 and back as the face grew smoothly); one body crosses a sector or two, not the median.
		double[][] sectorSum = new double[SECTORS][maxR + 2];
		int[][] sectorCount = new int[SECTORS][maxR + 2];
		for (int y = 0; y < h; y++)
			for (int x = 0; x < w; x++) {
				if (out[y * w + x]) continue;
				int r = (int) Math.round(Math.hypot(x - cx, y - cy));
				if (r > maxR) continue;
				int s = (int) Math.floor((Math.atan2(y - cy, x - cx) + Math.PI) / (2 * Math.PI) * SECTORS) % SECTORS;
				sectorSum[s][r] += luma[y * w + x];
				sectorCount[s][r]++;
			}
		List<Double> edges = new ArrayList<>();
		for (int s = 0; s < SECTORS; s++) {
			double reached = -1, last = 0;
			for (int r = (int) face; r <= maxR; r++) {
				if (sectorCount[s][r] == 0) continue; // off the frame in this sector
				last = r;
				if (sectorSum[s][r] / sectorCount[s][r] <= level) {
					reached = r;
					break;
				}
			}
			if (reached > 0) edges.add(reached);
			else if (last > 0 && last >= maxR) edges.add(last);
		}
		double coronaRays = corona;
		if (edges.size() >= SECTORS / 2) {
			Collections.sort(edges);
			// The corona's body: the edge in its lower quarter of sectors, between its streamers (round 2, 2026-11-24: with streamers turning,
			// two layers opposite ways, the median sector flipped between a ray's reach and a gap's, the ratio moving ±20% frame to frame at
			// any distance; the body's edge holds). The median, rays and all, goes beside it in the report.
			corona = edges.get(edges.size() / 4);
			coronaRays = edges.get(edges.size() / 2);
		}
		// The corona ends on screen, or the measure is cut by the frame.
		boolean coronaOnScreen = cx - coronaRays >= 0 && cy - coronaRays >= 0 && cx + coronaRays < w && cy + coronaRays < h;
		// The corona's light between its rays at 1.3, 1.5 and 2 faces out (each ring's lower quarter of sectors), over the face edge's,
		// both above the sky beyond it: what the rule's edge reads, at set shares of the face (round 3's technical review, beside the rule).
		double[] at = new double[3];
		double[] shares = {1.3, 1.5, 2.0};
		for (int k = 0; k < 3; k++) {
			int r = (int) Math.round(shares[k] * face);
			List<Double> ring = new ArrayList<>();
			for (int s = 0; s < SECTORS; s++) if (r <= maxR && sectorCount[s][r] > 0) ring.add(sectorSum[s][r] / sectorCount[s][r]);
			if (face < 12 || ring.size() < SECTORS / 2 || edge - local <= 1e-6) {
				at[k] = Double.NaN;
				continue;
			}
			Collections.sort(ring);
			at[k] = (ring.get(ring.size() / 4) - local) / (edge - local);
		}
		// The light round the star, in a disc 3.2 faces (at least 7 px) in radius: small enough that a few frames' dip in the star's own
		// light shows (round 2's technical review: a box at least 96 px across hid a 22% dip); sized by the prediction alone (round 3: sized
		// by the measured face too, which flips between 1 and 4 px while the star is a point, the disc itself changed from frame to frame
		// and read as light steps). And the spikes' arms: a ring 8 to 22 px out, other bodies left out (round 4's technical review: a
		// 30 px disc, round 3's suggestion, held too much else and missed round 3's own spike steps).
		double total = 0, arms = 0;
		double disc = Math.max(7, 3.2 * predicted);
		int box = (int) Math.ceil(Math.max(disc, 22));
		for (int y = (int) Math.max(0, cy - box); y < Math.min(h, cy + box); y++)
			for (int x = (int) Math.max(0, cx - box); x < Math.min(w, cx + box); x++) {
				double r = Math.hypot(x - cx, y - cy), v = Math.max(0, luma[y * w + x] - bg);
				if (r <= disc) total += v;
				if (r >= 8 && r <= 22 && !out[y * w + x]) arms += v;
			}
		return new Row(tick, d, predicted, face, corona, face > 0 ? corona / face : 0, total, cx, cy, onScreen && coronaOnScreen, coronaMean, onScreen,
				coronaRays, arms, at[0], at[1], at[2], limbs[0], limbs[1]);
	}

	static void writeStarCsv(Path file, List<Row> rows) throws IOException {
		StringBuilder sb = new StringBuilder("tick,distance,predicted_px,face_px,corona_px,ratio,light,cx,cy,resolved_on_screen,corona_px_whole_ring,"
				+ "corona_px_with_rays,arms_light_8_22px,corona_light_1_3,corona_light_1_5,corona_light_2_0,limb_row_quarter,limb_row_three_quarters\n");
		for (Row r : rows) {
			sb.append(r.tick).append(',').append(fmt(r.d)).append(',').append(fmt(r.predicted)).append(',').append(fmt(r.face)).append(',')
					.append(fmt(r.corona)).append(',').append(fmt(r.ratio)).append(',').append(fmt(r.total)).append(',').append(fmt(r.cx)).append(',')
					.append(fmt(r.cy)).append(',').append(r.onScreen).append(',').append(fmt(r.coronaMean)).append(',').append(fmt(r.coronaRays)).append(',')
					.append(fmt(r.arms)).append(',').append(fmt(r.at13)).append(',').append(fmt(r.at15)).append(',').append(fmt(r.at20)).append(',')
					.append(fmt(r.limb1)).append(',').append(fmt(r.limb2)).append('\n');
		}
		Files.writeString(file, sb, StandardCharsets.UTF_8);
	}

	/** Three panels against distance (log, far at the left): the face's radius (and what's predicted), the ratio, the light. */
	static void chart(Path file, String view, List<Row> rows) throws IOException {
		int W = 1200, H = 900, pad = 70;
		BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(INK);
		g.fillRect(0, 0, W, H);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
		g.setColor(TEXT);
		g.drawString("astral:star " + view + ": the face, the ratio and the light as the eye comes in", pad, 34);
		if (rows.isEmpty()) {
			g.dispose();
			ImageIO.write(img, "png", file.toFile());
			return;
		}
		double dMax = rows.get(0).d, dMin = rows.get(rows.size() - 1).d;
		String[] titles = {"face radius (px): measured gold, predicted grey", "corona / face", "light above black (log)"};
		for (int panel = 0; panel < 3; panel++) {
			int top = 60 + panel * 275, bottom = top + 230;
			g.setColor(new Color(0x1E2128));
			g.fillRect(pad, top, W - 2 * pad, bottom - top);
			g.setColor(DIM);
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
			g.drawString(titles[panel], pad + 8, top + 18);
			double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
			for (Row r : rows) {
				double[] v = panelValues(panel, r);
				for (double x : v) if (x > 0 && !Double.isNaN(x)) {
					double y = panel == 1 ? x : Math.log10(x);
					lo = Math.min(lo, y);
					hi = Math.max(hi, y);
				}
			}
			if (lo >= hi) hi = lo + 1;
			for (int series = 0; series < (panel == 0 ? 2 : 1); series++) {
				g.setColor(series == 1 ? GREY_LINE : panel == 1 ? VIOLET : GOLD);
				g.setStroke(new BasicStroke(2f));
				int px = -1, py = -1;
				for (Row r : rows) {
					double v = panelValues(panel, r)[series];
					if (!(v > 0)) {
						px = -1;
						continue;
					}
					double y = panel == 1 ? v : Math.log10(v);
					int x = pad + (int) ((Math.log(dMax / r.d) / Math.log(dMax / dMin)) * (W - 2 * pad));
					int yy = bottom - 6 - (int) ((y - lo) / (hi - lo) * (bottom - top - 30));
					if (px >= 0) g.drawLine(px, py, x, yy);
					px = x;
					py = yy;
				}
			}
			g.setColor(DIM);
			g.drawString(panel == 1 ? String.format(Locale.ROOT, "%.2f to %.2f", lo, hi) : String.format(Locale.ROOT, "10^%.1f to 10^%.1f", lo, hi), W - pad - 170, top + 18);
		}
		g.setColor(DIM);
		g.drawString(String.format(Locale.ROOT, "distance %.0f blocks (left) to %.0f (right), log", dMax, dMin), pad, H - 20);
		g.dispose();
		ImageIO.write(img, "png", file.toFile());
	}

	static final Color GREY_LINE = new Color(0xB8BCC4);

	static double[] panelValues(int panel, Row r) {
		return switch (panel) {
			case 0 -> new double[] {r.face, r.predicted};
			case 1 -> new double[] {r.face >= 4 && r.onScreen ? r.ratio : Double.NaN};
			default -> new double[] {r.total};
		};
	}

	/** Twelve frames of the approach, log-spaced in distance, labelled with their distance and measures. */
	static void sheet(Path file, String view, TreeMap<Long, Path> byTick, List<Row> rows) throws IOException {
		if (rows.isEmpty()) return;
		int cols = 4, n = 12, tw = 384, th = 216, gap = 8, labelH = 34;
		BufferedImage img = new BufferedImage(cols * (tw + gap) + gap, 40 + (n / cols) * (th + labelH + gap) + gap, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setColor(INK);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setColor(TEXT);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		g.drawString("astral:star " + view + ": the approach, far to near (log-spaced)", gap, 26);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		for (int i = 0; i < n; i++) {
			Row r = rows.get((int) Math.round(i * (rows.size() - 1) / (double) (n - 1)));
			Path f = byTick.get(r.tick);
			if (f == null) continue;
			BufferedImage frame = ImageIO.read(f.toFile());
			int x = gap + (i % cols) * (tw + gap), y = 40 + (i / cols) * (th + labelH + gap);
			g.drawImage(frame, x, y, tw, th, null);
			g.setColor(TEXT);
			g.drawString(String.format(Locale.ROOT, "t%d  %.0f blocks from its middle", r.tick, r.d), x, y + th + 14);
			g.setColor(DIM);
			g.drawString(String.format(Locale.ROOT, "face %.0f px (predicted %.0f)  corona/face %.2f", r.face, r.predicted, r.ratio), x, y + th + 28);
		}
		g.dispose();
		ImageIO.write(img, "png", file.toFile());
	}

	// --- sky ---

	@SuppressWarnings("unchecked")
	static void sky(Path runDir, Path out, Map<String, Object> server, StringBuilder rep, boolean key) throws IOException {
		Map<String, Object> astral = (Map<String, Object>) server.get("astral");
		List<Object> stars = (List<Object>) astral.get("stars"), planets = (List<Object>) astral.get("planets");
		List<Object> ways = (List<Object>) astral.get("ways");
		rep.append("| View | Real stars in view | Dimmest real star | Brightest backdrop point | Contrast | Points > 0.25 | Points > 0.5 | Nebula above black | Open sky | Verdict |\n|---|---|---|---|---|---|---|---|---|---|\n");
		List<String[]> keyViews = new ArrayList<>();
		double worst = Double.MAX_VALUE;
		for (Object entry : ways) {
			Map<String, Object> way = (Map<String, Object>) entry;
			String view = (String) way.get("view");
			if (!view.startsWith("face-")) continue;
			List<Object> row = (List<Object>) ((List<Object>) way.get("way")).get(0);
			double[] eye = {num(row.get(1)), num(row.get(2)), num(row.get(3))};
			double yaw = num(row.get(4)), pitch = num(row.get(5));
			TreeMap<Long, Path> byTick = framesByTick(runDir.resolve(view).resolve("frames"));
			if (byTick.isEmpty()) {
				rep.append("| ").append(view).append(" | no frames | | | | | | | | **FAIL** |\n");
				continue;
			}
			Path middle = new ArrayList<>(byTick.values()).get(byTick.size() / 2);
			BufferedImage img = ImageIO.read(middle.toFile());
			int w = img.getWidth(), h = img.getHeight();
			float[] luma = luma(img);
			boolean[] masked = new boolean[w * h];
			List<double[]> real = new ArrayList<>();
			double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
			// The nearest star to the eye: its system's planets show from a third of a pixel, the others' from 2.5 (AstralSky's rule).
			int ownStar = -1;
			double ownD = Double.MAX_VALUE;
			for (Object o : stars) {
				List<Object> s = (List<Object>) o;
				double d = Math.sqrt(sq(num(s.get(1)) - eye[0]) + sq(num(s.get(2)) - eye[1]) + sq(num(s.get(3)) - eye[2]));
				if (d < ownD) {
					ownD = d;
					ownStar = (int) num(s.get(0));
				}
			}
			// The system the eye is in shows true (AstralSky#ownSystem).
			double[] ownSys = ownSystem(stars, planets, eye);
			for (Object o : stars) {
				List<Object> s = (List<Object>) o;
				double[] rel = {num(s.get(1)) - eye[0], num(s.get(2)) - eye[1], num(s.get(3)) - eye[2]};
				double[] p = project(rel, yaw, pitch, w, h);
				if (p == null || p[0] < 3 || p[1] < 3 || p[0] >= w - 3 || p[1] >= h - 3) continue;
				double d = Math.sqrt(dot(rel, rel));
				// Its size as drawn (StarDraw#sizeShare), not its true one (2026-11-24, Checkpoint B round 1's technical review: by the true
				// size most near stars counted as faces and went unmeasured though they are drawn as points).
				double r = num(s.get(4)) * drawnShare((int) num(s.get(0)), d, num(s.get(4)), ownSys);
				double rpx = Math.atan(r / d) * focal;
				// Its way and its face's half-angle, for what it hides (by angle, as the sky does: round 3's technical review, an off-centre
				// face is stretched on screen, and a circle of its on-axis size missed stars it hid).
				real.add(new double[] {p[0], p[1], rpx, num(s.get(0)), d, rel[0] / d, rel[1] / d, rel[2] / d, Math.asin(Math.min(1, r / d))});
				mask(masked, w, h, p[0], p[1], Math.max(6, rpx * 3 + 6));
			}
			// The planets drawn (shrunk as their system is: AstralSky; those too small to be drawn left out), their discs, their air and
			// their rings (out to some 2.5 radii): real bodies, never the backdrop.
			boolean[] bodies = new boolean[w * h];
			for (Object o : planets) {
				List<Object> s = (List<Object>) o;
				double[] rel = {num(s.get(1)) - eye[0], num(s.get(2)) - eye[1], num(s.get(3)) - eye[2]};
				double d = Math.sqrt(dot(rel, rel));
				// Its star: the record's (its 7th field, from 2026-11-24 02:55), else the nearest to it (not always its own: a planet far out
				// on its orbit can lie nearer another star).
				List<Object> sun = null;
				if (s.size() > 6) {
					int system = (int) num(s.get(6));
					for (Object so : stars) if ((int) num(((List<Object>) so).get(0)) == system) sun = (List<Object>) so;
				}
				double sunD = Double.MAX_VALUE;
				for (Object so : stars) {
					if (sun != null && s.size() > 6) break;
					List<Object> st = (List<Object>) so;
					double sd = Math.sqrt(sq(num(st.get(1)) - num(s.get(1))) + sq(num(st.get(2)) - num(s.get(2))) + sq(num(st.get(3)) - num(s.get(3))));
					if (sd < sunD) {
						sunD = sd;
						sun = st;
					}
				}
				double share = 1;
				boolean own = true;
				if (sun != null) {
					double sr = num(sun.get(4));
					double eyeToSun = Math.sqrt(sq(num(sun.get(1)) - eye[0]) + sq(num(sun.get(2)) - eye[1]) + sq(num(sun.get(3)) - eye[2]));
					share = Math.max(drawnShare((int) num(sun.get(0)), eyeToSun, sr, ownSys), sizeShare(d / sr));
					own = (int) num(sun.get(0)) == ownStar;
				}
				double r = num(s.get(4)) * share;
				if (2 * Math.atan(r / d) * focal < (own ? 0.35 : 2.5)) continue; // not drawn
				double beta = Math.asin(Math.min(1, r * 1.15 / Math.max(d, r * 1.15)));
				if (beta > 0.05) {
					// A large near body (its middle may be off screen or behind): every pixel whose ray lies within its disc (and its air,
					// its rings) is its, not the sky's (the Overworld's night side from its orbit hid stars the check counted dark).
					angleMask(masked, bodies, w, h, yaw, pitch, rel, beta, Math.asin(Math.min(1, r * 2.6 / Math.max(d, r * 2.6))));
					continue;
				}
				double[] p = project(rel, yaw, pitch, w, h);
				if (p == null) continue;
				double rpx = Math.atan(r * 2.6 / d) * focal;
				mask(masked, w, h, p[0], p[1], rpx + 6);
				mask(bodies, w, h, p[0], p[1], Math.atan(r * 1.15 / d) * focal + 2);
			}
			// The real stars' light: the brightest pixel within 3 of where each is drawn (none behind a planet, none a near star's face).
			double dimmest = Double.MAX_VALUE;
			int counted = 0;
			String dimWhere = "";
			List<String> countedAt = new ArrayList<>();
			for (double[] s : real) {
				if (s[2] > 3) continue; // a star showing its face (over 6 px across as drawn) is no point
				int ix = (int) s[0], iy = (int) s[1];
				if (ix >= 0 && iy >= 0 && ix < w && iy < h && bodies[iy * w + ix]) continue; // hidden behind a planet
				// ...or behind a nearer star's face (the sky hides it there: round 2's technical review found some 35 counted and circled on
				// Taiyang's face).
				boolean behind = false;
				for (double[] f : real) {
					if (f[2] <= 3 || f[4] >= s[4]) continue;
					double cos = s[5] * f[5] + s[6] * f[6] + s[7] * f[7];
					if (Math.acos(Math.max(-1, Math.min(1, cos))) < f[8]) behind = true;
				}
				if (behind) continue;
				double peak = 0;
				for (int y = (int) s[1] - 3; y <= (int) s[1] + 3; y++)
					for (int x = (int) s[0] - 3; x <= (int) s[0] + 3; x++) if (x >= 0 && y >= 0 && x < w && y < h) peak = Math.max(peak, luma[y * w + x]);
				if (peak < dimmest) dimWhere = String.format(Locale.ROOT, "star %d at (%.0f, %.0f)", (int) s[3], s[0], s[1]);
				dimmest = Math.min(dimmest, peak);
				counted++;
				countedAt.add(fmt(s[0]) + "," + fmt(s[1]));
			}
			if (counted > 0) System.out.println(view + ": dimmest real star " + fmt3(dimmest) + ", " + dimWhere);
			// The backdrop's points: local peaks (5x5) over their surroundings, away from the real stars and the planets.
			double brightest = 0;
			int over25 = 0, over50 = 0, lifted = 0, open = 0;
			for (int y = 2; y < h - 2; y++)
				for (int x = 2; x < w - 2; x++) {
					int i = y * w + x;
					if (masked[i]) continue;
					open++;
					float v = luma[i];
					if (v > 0.03f) lifted++;
					boolean peak = v > 0.06f;
					for (int dy = -2; dy <= 2 && peak; dy++) for (int dx = -2; dx <= 2 && peak; dx++) if ((dx != 0 || dy != 0) && luma[i + dy * w + dx] > v) peak = false;
					if (!peak) continue;
					brightest = Math.max(brightest, v);
					if (v > 0.25f) over25++;
					if (v > 0.5f) over50++;
				}
			double openShare = 100.0 * open / Math.max(1, (w - 4) * (h - 4));
			// With no real star counted, or under 5% of the frame open sky (a planet filling the view), there's nothing to judge: "n/a",
			// never "pass" (round 1's and round 2's technical reviews).
			double contrast = counted == 0 || brightest <= 0 || openShare < 5 ? Double.NaN : dimmest / brightest;
			if (!Double.isNaN(contrast)) worst = Math.min(worst, contrast);
			String verdict = Double.isNaN(contrast) ? "n/a" : contrast > 1 ? "pass" : "**FAIL**";
			rep.append("| ").append(view).append(" | ").append(counted).append(" | ").append(counted == 0 ? "n/a" : fmt3(dimmest)).append(" | ").append(fmt3(brightest))
					.append(" | ").append(Double.isNaN(contrast) ? "n/a" : fmt3(contrast)).append(" | ").append(over25).append(" | ").append(over50).append(" | ")
					.append(String.format(Locale.ROOT, "%.1f%%", open == 0 ? 0 : 100.0 * lifted / open)).append(" | ")
					.append(String.format(Locale.ROOT, "%.0f%%", openShare)).append(" | ").append(verdict).append(" |\n");
			keyViews.add(new String[] {view, middle.toString(), String.join(";", countedAt)});
		}
		rep.append("\nThe worst contrast over the faces: ").append(worst == Double.MAX_VALUE ? "n/a" : fmt3(worst))
				.append(" (the dimmest real point star in a face over the brightest backdrop point in it; over 1 means every real star outshines the backdrop).\n");
		rep.append("A real star is counted where it's drawn as a point (6 px across or less, its size eased as the sky eases it) and not behind a drawn planet. ")
				.append("\"Nebula above black\": the share of the open sky (away from the stars and the drawn planets) brighter than 0.03; \"Open sky\": that open share of the frame.\n");
		if (key) keySheets(out, keyViews);
	}

	/** The four-view test: four faces plain (circle the real stars), and the key with them circled. */
	static void keySheets(Path out, List<String[]> views) throws IOException {
		if (views.isEmpty()) return;
		List<String[]> pick = new ArrayList<>(views);
		java.util.Collections.shuffle(pick, new Random(7));
		pick = pick.subList(0, Math.min(4, pick.size()));
		for (boolean circled : new boolean[] {false, true}) {
			int tw = 640, th = 360, gap = 8;
			BufferedImage img = new BufferedImage(2 * (tw + gap) + gap, 36 + 2 * (th + gap) + gap, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(INK);
			g.fillRect(0, 0, img.getWidth(), img.getHeight());
			g.setColor(TEXT);
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
			g.drawString(circled ? "The key: the real stars circled" : "Circle the stars you could fly to", gap, 24);
			for (int i = 0; i < pick.size(); i++) {
				BufferedImage frame = ImageIO.read(Path.of(pick.get(i)[1]).toFile());
				int x = gap + (i % 2) * (tw + gap), y = 36 + (i / 2) * (th + gap);
				g.drawImage(frame, x, y, tw, th, null);
				if (circled && !pick.get(i)[2].isEmpty()) {
					g.setColor(GREEN);
					g.setStroke(new BasicStroke(2f));
					double sx = tw / (double) frame.getWidth(), sy = th / (double) frame.getHeight();
					for (String s : pick.get(i)[2].split(";")) {
						String[] xy = s.split(",");
						int cx = x + (int) (Double.parseDouble(xy[0]) * sx), cy = y + (int) (Double.parseDouble(xy[1]) * sy);
						g.drawOval(cx - 9, cy - 9, 18, 18);
					}
				}
			}
			g.dispose();
			ImageIO.write(img, "png", out.resolve(circled ? "sky-test-key.png" : "sky-test.png").toFile());
		}
	}

	/** Marks every pixel whose ray (yaw, pitch camera) lies within {@code body} of the way {@code rel} as the body's, and within {@code reach} as masked. */
	static void angleMask(boolean[] masked, boolean[] bodies, int w, int h, double yaw, double pitch, double[] rel, double body, double reach) {
		double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
		double[] f = {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
		double[] right = cross(f, new double[] {0, 1, 0});
		double rl = Math.sqrt(dot(right, right));
		right = rl < 1e-9 ? new double[] {-Math.cos(y), 0, -Math.sin(y)} : new double[] {right[0] / rl, right[1] / rl, right[2] / rl};
		double[] up = cross(right, f);
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		double rn = Math.sqrt(dot(rel, rel));
		double[] dirTo = {rel[0] / rn, rel[1] / rn, rel[2] / rn};
		double cosBody = Math.cos(body), cosReach = Math.cos(reach);
		for (int py = 0; py < h; py++) {
			for (int px = 0; px < w; px++) {
				double sx = (px + 0.5 - w / 2.0) / focal, sy = (h / 2.0 - py - 0.5) / focal;
				double[] ray = {f[0] + right[0] * sx + up[0] * sy, f[1] + right[1] * sx + up[1] * sy, f[2] + right[2] * sx + up[2] * sy};
				double c = dot(ray, dirTo) / Math.sqrt(dot(ray, ray));
				if (c >= cosReach) masked[py * w + px] = true;
				if (c >= cosBody) bodies[py * w + px] = true;
			}
		}
	}

	static void mask(boolean[] masked, int w, int h, double cx, double cy, double r) {
		for (int y = (int) Math.max(0, cy - r); y <= Math.min(h - 1, cy + r); y++)
			for (int x = (int) Math.max(0, cx - r); x <= Math.min(w - 1, cx + r); x++) if (sq(x - cx) + sq(y - cy) <= r * r) masked[y * w + x] = true;
	}

	// --- The camera ---

	/**
	 * Where a point {@code rel} (from the eye, in the world's axes) falls in a frame w by h seen with Minecraft's (yaw, pitch); null behind.
	 * Forward is (-sin yaw cos pitch, -sin pitch, cos yaw cos pitch), the screen's right forward x up.
	 */
	static double[] project(double[] rel, double yaw, double pitch, int w, int h) {
		double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
		double[] f = {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
		double[] up = {0, 1, 0};
		double[] right = cross(f, up);
		double rl = Math.sqrt(dot(right, right));
		if (rl < 1e-9) right = new double[] {-Math.cos(y), 0, -Math.sin(y)};
		else right = new double[] {right[0] / rl, right[1] / rl, right[2] / rl};
		double[] camUp = cross(right, f);
		double z = dot(rel, f);
		if (z <= 1e-6) return null;
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		return new double[] {w / 2.0 + dot(rel, right) / z * focal, h / 2.0 - dot(rel, camUp) / z * focal};
	}

	static double[] cross(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}

	// --- Frames and numbers ---

	static TreeMap<Long, Path> framesByTick(Path frames) throws IOException {
		TreeMap<Long, Path> out = new TreeMap<>();
		if (!Files.isDirectory(frames)) return out;
		try (Stream<Path> s = Files.list(frames)) {
			s.filter(p -> p.getFileName().toString().matches("t\\d+\\.png")).forEach(p -> {
				String n = p.getFileName().toString();
				out.put(Long.parseLong(n.substring(1, n.length() - 4)), p);
			});
		}
		return out;
	}

	static float[] luma(BufferedImage img) {
		int w = img.getWidth(), h = img.getHeight();
		int[] px = img.getRGB(0, 0, w, h, null, 0, w);
		float[] out = new float[w * h];
		for (int i = 0; i < px.length; i++) {
			int c = px[i];
			out[i] = (float) ((0.2126 * (c >> 16 & 255) + 0.7152 * (c >> 8 & 255) + 0.0722 * (c & 255)) / 255.0);
		}
		return out;
	}

	static double percentile(float[] v, double q) {
		float[] c = v.clone();
		Arrays.sort(c);
		return c[(int) Math.min(c.length - 1, Math.max(0, q * (c.length - 1)))];
	}

	static double median(double[] v) {
		if (v.length == 0) return Double.NaN;
		double[] c = v.clone();
		Arrays.sort(c);
		return c[c.length / 2];
	}

	/** As the mod's StarDraw#sizeShare: the share of its true size a star shows at, seen from rho of its radii off it. */
	static double sizeShare(double rho) {
		double t = Math.max(0, Math.min(1, (Math.log(Math.max(1, rho)) - Math.log(8)) / (Math.log(40) - Math.log(8))));
		t = t * t * (3 - 2 * t);
		return Math.exp(Math.log(0.06) * t);
	}

	static double smooth(double from, double to, double x) {
		double t = Math.max(0, Math.min(1, (x - from) / (to - from)));
		return t * t * (3 - 2 * t);
	}

	/**
	 * As the mod's AstralSky#ownSystem (2026-11-24, the user's "no easing inside your own system"), from the record's stars and planets:
	 * {index, weight} of the system the eye is deepest in (its distance from the star over the star's reach: its outermost planet's orbit
	 * and air, at least 8 radii), the weight 1 within the reach, 0 by twice it (in log), and 0 where two systems are about as deep.
	 */
	@SuppressWarnings("unchecked")
	static double[] ownSystem(List<Object> stars, List<Object> planets, double[] eye) {
		Map<Integer, Double> reach = new HashMap<>();
		Map<Integer, double[]> at = new HashMap<>();
		for (Object o : stars) {
			List<Object> s = (List<Object>) o;
			int i = (int) num(s.get(0));
			at.put(i, new double[] {num(s.get(1)), num(s.get(2)), num(s.get(3))});
			reach.put(i, num(s.get(4)) * 8);
		}
		if (planets != null) {
			for (Object o : planets) {
				List<Object> p = (List<Object>) o;
				if (p.size() < 7) continue;
				int system = (int) num(p.get(6));
				double[] sp = at.get(system);
				if (sp == null) continue;
				double d = dist(sp, new double[] {num(p.get(1)), num(p.get(2)), num(p.get(3))}) + num(p.get(4)) * 1.12;
				reach.put(system, Math.max(reach.get(system), d));
			}
		}
		double q1 = Double.MAX_VALUE, q2 = Double.MAX_VALUE;
		int best = -1;
		for (Map.Entry<Integer, double[]> e : at.entrySet()) {
			double q = dist(e.getValue(), eye) / reach.get(e.getKey());
			if (q < q1) {
				q2 = q1;
				q1 = q;
				best = e.getKey();
			} else if (q < q2) {
				q2 = q;
			}
		}
		if (best < 0 || q1 >= 2) return new double[] {-1, 0};
		return new double[] {best, (1 - smooth(0, Math.log(2), Math.log(Math.max(1, q1)))) * smooth(0, 0.15, q2 - q1)};
	}

	/** The share of its true size star {@code index} shows at from {@code d} away ({@code radius} its own): eased, but in one's own system. */
	static double drawnShare(int index, double d, double radius, double[] own) {
		double eased = sizeShare(d / radius);
		if ((int) own[0] == index && own[1] > 0 && eased < 1) eased = Math.exp(Math.log(eased) * (1 - own[1]));
		return eased;
	}

	/** The angle (radians) between the ray through pixel ({@code px}, {@code py}) of a w by h frame seen with (yaw, pitch) and the way {@code dir} (a unit vector). */
	static double rayAngle(double px, double py, int w, int h, double yaw, double pitch, double[] dir) {
		double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
		double[] f = {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
		double[] right = cross(f, new double[] {0, 1, 0});
		double rl = Math.sqrt(dot(right, right));
		right = rl < 1e-9 ? new double[] {-Math.cos(y), 0, -Math.sin(y)} : new double[] {right[0] / rl, right[1] / rl, right[2] / rl};
		double[] up = cross(right, f);
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		double sx = (px + 0.5 - w / 2.0) / focal, sy = (h / 2.0 - py - 0.5) / focal;
		double[] ray = {f[0] + right[0] * sx + up[0] * sy, f[1] + right[1] * sx + up[1] * sy, f[2] + right[2] * sx + up[2] * sy};
		return Math.acos(Math.max(-1, Math.min(1, dot(ray, dir) / Math.sqrt(dot(ray, ray)))));
	}

	static double dist(double[] a, double[] b) {
		return Math.sqrt(sq(a[0] - b[0]) + sq(a[1] - b[1]) + sq(a[2] - b[2]));
	}

	// --- compare (Part C) ---

	/** The compare runs' cameras, in the sheet's order (AstralCapture#comparePlace). */
	static final String[] COMPARE_CAMERAS = {"64", "20", "eye", "cave", "cave2"};

	/**
	 * {@code compare}: a {@code compare:biome} run's two places side by side, the Overworld left and the planet right, each camera's middle
	 * frame; and the brief's numbers (§4.4) for both, the planet's against the Overworld's (within ±20% the target, judged where either
	 * share or count is large enough to judge: 2% of the surface, half a percent of the cave, half an ore or a tree a chunk): each
	 * surface block's share, the caves' open share, ores and trees per chunk; and how long each place's chunks took to make.
	 */
	@SuppressWarnings("unchecked")
	static void compare(Path runDir, Path out, Map<String, Object> server, StringBuilder rep, boolean blind) throws IOException {
		Map<String, Object> compare = (Map<String, Object>) ((Map<String, Object>) server.get("astral")).get("compare");
		Map<String, Object> ow = (Map<String, Object>) compare.get("overworld"), pl = (Map<String, Object>) compare.get("planet");
		rep.append("Biome `").append(compare.get("biome")).append("`: the Overworld's at (").append(fmt0(num(ow.get("x")))).append(", ")
				.append(fmt0(num(ow.get("z")))).append("), ground ").append(fmt0(num(ow.get("ground")))).append(" (`").append(ow.get("biomeThere"))
				.append("`); the planet's on ").append(pl.get("name")).append(" (").append(pl.get("kind")).append(", index ")
				.append(fmt0(num(pl.get("planet")))).append(") at (").append(fmt0(num(pl.get("x")))).append(", ").append(fmt0(num(pl.get("z"))))
				.append("), ground ").append(fmt0(num(pl.get("ground")))).append(" (`").append(pl.get("biomeThere")).append("`).\n");
		Map<String, Object> os = (Map<String, Object>) ow.get("stats"), ps = (Map<String, Object>) pl.get("stats");
		int[] judged = {0, 0};
		if (os.containsKey("biomeSharePercent")) {
			rep.append("\nThe 128-block squares: the biome over ").append(fmt2(num(os.get("biomeSharePercent")))).append("% of the Overworld's (")
					.append(fmt0(num(os.get("structureChunks")))).append(" chunks with a structure, left out) and ")
					.append(fmt2(num(ps.get("biomeSharePercent")))).append("% of the planet's (").append(fmt0(num(ps.get("structureChunks")))).append(").");
			if (ow.containsKey("placesWithStandingWater")) {
				// Round 3's rule: round 2's, with standing water counted, and with the caves no structure of any kind by the Overworld's place.
				boolean any = ow.containsKey("placesNearAnyStructure");
				rep.append(" Both chosen by one rule (the biome over 80% of the square, no sea, river or beach, water standing over the ground "
						+ "at no more than 2 of its 64 points; the Overworld's clear of ").append(any ? "any structure" : "surface structures")
						.append("; the planet's ground nearest the Overworld's): in the Overworld ").append(fmt0(num(ow.getOrDefault("placesTried", 0.0))))
						.append(" places tried (").append(fmt0(num(ow.getOrDefault("placesUnder80Percent", 0.0)))).append(" under 80% or by water, ")
						.append(fmt0(num(ow.getOrDefault("placesWithStandingWater", 0.0)))).append(" with standing water, ")
						.append(fmt0(num(ow.getOrDefault(any ? "placesNearAnyStructure" : "placesNearASurfaceStructure", 0.0)))).append(" by a structure); on the planets ")
						.append(fmt0(num(pl.getOrDefault("placesTried", 0.0)))).append(" (").append(fmt0(num(pl.getOrDefault("placesUnder80Percent", 0.0))))
						.append(" under 80% or by water, ").append(fmt0(num(pl.getOrDefault("placesWithStandingWater", 0.0)))).append(" with standing water); the planet's ground ")
						.append(fmt0(num(pl.getOrDefault("groundGapFromOverworld", 0.0)))).append(" blocks from the Overworld's as the noise has it.\n");
			} else if (ow.containsKey("spotChoice")) {
				// Round 2's rule: both places chosen the same way (the biome over 80%, no water, no surface structure, grounds within 10).
				rep.append(" Both chosen by one rule (the biome over 80% of the square, no sea, river or beach, the Overworld's clear of surface "
						+ "structures, the grounds within 10 blocks): ").append(fmt0(num(ow.getOrDefault("placesTried", 0.0))))
						.append(" places tried in the Overworld, ").append(fmt0(num(pl.getOrDefault("placesTried", 0.0))))
						.append(" on the planets; the planet's ground ").append(fmt0(num(pl.getOrDefault("groundGapFromOverworld", 0.0))))
						.append(" blocks from the Overworld's as the noise has it.\n");
			} else {
				rep.append(" Each spot was moved inside its biome from where it was first found: ").append(fmt2(num(ow.getOrDefault("spotBiomeSharePercent", 0.0))))
						.append("% and ").append(fmt2(num(pl.getOrDefault("spotBiomeSharePercent", 0.0)))).append("% of the grid round each in the biome.\n");
			}
		}

		rep.append("\n## The surface (each block's share of the biome's own columns, %)\n\n| Block | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
		compareRows(rep, (Map<String, Object>) os.get("surfacePercent"), (Map<String, Object>) ps.get("surfacePercent"), 2, judged);
		if (os.containsKey("cavePercent")) {
			rep.append("\n## The caves (the share open under the ground over the square, by band, %)\n\n| | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
			compareRows(rep, (Map<String, Object>) os.get("cavePercent"), (Map<String, Object>) ps.get("cavePercent"), 0.5, judged);
		} else {
			rep.append("\n## The caves (a 64-block cube round Y 0, the share open under the ground, %)\n\n| | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
			Map<String, Object> oc = new LinkedHashMap<>(), pc = new LinkedHashMap<>();
			oc.put("air", os.get("caveAirPercent"));
			oc.put("water or lava", os.get("caveFluidPercent"));
			pc.put("air", ps.get("caveAirPercent"));
			pc.put("water or lava", ps.get("caveFluidPercent"));
			compareRows(rep, oc, pc, 0.5, judged);
		}
		if (os.containsKey("oresPerThousandStone")) {
			rep.append("\n## Ores per chunk (deepslate's with stone's; the brief's measure)\n\n| Ore | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
			compareRows(rep, (Map<String, Object>) os.get("oresPerChunk"), (Map<String, Object>) ps.get("oresPerChunk"), 0.5, judged);
			rep.append("\nPer thousand blocks of stone, beside it (not judged: a higher land has more stone, so more ore a chunk; but coal and emerald "
					+ "lie high, in the mountains, and the deep ores low, so neither measure is the land's height left out):\n\n"
					+ "| Ore | Overworld | Planet |\n|---|---|---|\n");
			Map<String, Object> oc = (Map<String, Object>) os.get("oresPerThousandStone"), pc = (Map<String, Object>) ps.get("oresPerThousandStone");
			for (String k : oc.keySet()) rep.append("| ").append(k).append(" | ").append(fmt2(num(oc.get(k)))).append(" | ").append(fmt2(num(pc.getOrDefault(k, 0.0)))).append(" |\n");
		} else {
			rep.append("\n## Ores per chunk (deepslate's with stone's)\n\n| Ore | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
			compareRows(rep, (Map<String, Object>) os.get("oresPerChunk"), (Map<String, Object>) ps.get("oresPerChunk"), 0.5, judged);
		}
		rep.append("\n## Trees per chunk (a log standing on dirt or grass)\n\n| | Overworld | Planet | Planet / Overworld |\n|---|---|---|---|\n");
		Map<String, Object> ot = new LinkedHashMap<>(), pt = new LinkedHashMap<>();
		ot.put("trees", os.get("treesPerChunk"));
		pt.put("trees", ps.get("treesPerChunk"));
		compareRows(rep, ot, pt, 0.5, judged);
		rep.append("\n**Within ±20% of the Overworld's:** ").append(judged[0]).append(" of ").append(judged[1]).append(" judged rows.\n");

		rep.append("\n## Making the chunks (ms, one by one on the server thread, the same way in both)\n\n| | Chunks | All | Mean | Median | 95th | Longest |\n|---|---|---|---|---|---|---|\n");
		List<Map<String, Object>> places = new ArrayList<>(List.of(ow, pl));
		Map<String, Object> old = (Map<String, Object>) compare.get("oldPlanet");
		if (old != null && old.containsKey("timings")) places.add(old);
		for (Map<String, Object> place : places) {
			Map<String, Object> t = (Map<String, Object>) place.get("timings");
			String who = place == ow ? "Overworld" : place == pl ? "Planet (vanilla's generator)" : "Planet " + place.get("name") + " (the old generator)";
			rep.append("| ").append(who).append(" | ").append(fmt0(num(t.get("chunks")))).append(" | ")
					.append(fmt0(num(t.get("totalMs")))).append(" | ").append(fmt2(num(t.getOrDefault("meanMs", 0.0)))).append(" | ")
					.append(fmt2(num(t.getOrDefault("medianMs", 0.0)))).append(" | ").append(fmt2(num(t.getOrDefault("p95Ms", 0.0)))).append(" | ")
					.append(fmt2(num(t.getOrDefault("maxMs", 0.0)))).append(" |\n");
		}

		// The sheet: a row a camera, the Overworld left, the planet right.
		List<String> cameras = new ArrayList<>();
		for (String c : COMPARE_CAMERAS) if (Files.isDirectory(runDir.resolve("overworld-" + c).resolve("frames"))) cameras.add(c);
		int fw = 640, fh = 360, pad = 8, head = 22;
		BufferedImage img = new BufferedImage(pad + 2 * (fw + pad), pad + Math.max(1, cameras.size()) * (fh + head + pad), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(INK);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		int y = pad;
		for (String c : cameras) {
			for (int side = 0; side < 2; side++) {
				String view = (side == 0 ? "overworld-" : "planet-") + c;
				Path frames = runDir.resolve(view).resolve("frames");
				List<Path> list = new ArrayList<>();
				if (Files.isDirectory(frames)) try (Stream<Path> s = Files.list(frames)) {
					s.filter(p -> p.getFileName().toString().endsWith(".png")).sorted().forEach(list::add);
				}
				int x = pad + side * (fw + pad);
				g.setColor(TEXT);
				String label = (side == 0 ? "Overworld" : "Planet " + pl.get("name")) + ", " + cameraLabel(c);
				if (list.isEmpty()) {
					g.drawString(label + " (no frames)", x, y + 15);
					continue;
				}
				// The view's last frame (round 2: the middle one of a view the client was still drawing came out empty); a view of under
				// ten frames is named in the report.
				Path last = list.get(list.size() - 1);
				if (list.size() < 10) rep.append("**Thin view:** `").append(view).append("` holds ").append(list.size()).append(" frames.\n");
				g.drawString(label + ", " + last.getFileName().toString().replace(".png", "") + " (of " + list.size() + ")", x, y + 15);
				g.drawImage(ImageIO.read(last.toFile()), x, y + head, fw, fh, null);
			}
			y += fh + head + pad;
		}
		g.dispose();
		ImageIO.write(img, "png", out.resolve("compare-sheet.png").toFile());
		rep.append("\nSheet: `compare-sheet.png` (each camera's last frame, the Overworld left).\n");
		if (blind) compareBlind(runDir, out, cameras, server, rep);
	}

	// --- life (Part D) ---

	/** The life run's cameras (AstralCapture#lifePlace): from 200 blocks up, from 64 up, at eye level; each south of the structure looking at it. */
	static final List<String> LIFE_CAMERAS = List.of("top", "high", "low");

	/**
	 * Part D's {@code astral:life} runs: what was found and made at each place (the structure, its sect and people once founded, the chunks'
	 * times), the labelled sheet ({@code life-sheet.png}: a row a camera, each view's last frame, the Overworld left, the planet right), with
	 * {@code --blind} the blind one (compareBlind: A and B at random by row, the sky masked by depth), and the planet's flyover as a strip of
	 * five frames from first to last ({@code life-fly-strip.png}).
	 */
	@SuppressWarnings("unchecked")
	static void life(Path runDir, Path out, Map<String, Object> server, StringBuilder rep, boolean blind) throws IOException {
		Map<String, Object> compare = (Map<String, Object>) ((Map<String, Object>) server.get("astral")).get("compare");
		Map<String, Object> ow = (Map<String, Object>) compare.get("overworld"), pl = (Map<String, Object>) compare.get("planet");
		rep.append("A ").append(compare.get("life")).append(": the Overworld's `").append(ow.get("structure")).append("` at (").append(fmt0(num(ow.get("x"))))
				.append(", ").append(fmt0(num(ow.get("z")))).append("), ground ").append(fmt0(num(ow.get("ground")))).append(" (`").append(ow.get("biomeThere"))
				.append("`); the planet's `").append(pl.get("structure")).append("` on ").append(pl.get("name")).append(" (").append(pl.get("kind"))
				.append(", index ").append(fmt0(num(pl.get("planet")))).append(", qi x").append(fmt2(num(pl.get("qi")))).append(", lifted ")
				.append(fmt0(num(pl.get("lift")))).append(" stages, its land made ").append(Boolean.TRUE.equals(pl.get("madeNew")) ? "by vanilla's generator" : "the old way")
				.append(") at (").append(fmt0(num(pl.get("x")))).append(", ").append(fmt0(num(pl.get("z")))).append("), ground ").append(fmt0(num(pl.get("ground"))))
				.append(" (`").append(pl.get("biomeThere")).append("`).\n\n");
		rep.append("| | Overworld | Planet |\n|---|---|---|\n");
		for (String k : new String[] {"sect", "members", "strongestRank", "floorRank"}) {
			if (!ow.containsKey(k) && !pl.containsKey(k)) continue;
			rep.append("| ").append(k).append(" | ").append(cell(ow.get(k))).append(" | ").append(cell(pl.get(k))).append(" |\n");
		}
		for (Map<String, Object> place : List.of(ow, pl)) {
			Map<String, Object> t = (Map<String, Object>) place.get("timings");
			if (t == null) continue;
			rep.append("\nMaking the ").append(place == ow ? "Overworld's" : "planet's").append(" chunks: ").append(fmt0(num(t.get("chunks")))).append(" made, ")
					.append(fmt0(num(t.get("totalMs")))).append(" ms in all");
			if (t.containsKey("meanMs")) rep.append(", ").append(fmt2(num(t.get("meanMs")))).append(" mean, ").append(fmt2(num(t.get("p95Ms")))).append(" 95th, ")
					.append(fmt2(num(t.get("maxMs")))).append(" longest");
			rep.append(".");
		}
		rep.append("\n");
		List<String> cameras = new ArrayList<>();
		for (String c : LIFE_CAMERAS) if (Files.isDirectory(runDir.resolve("overworld-" + c).resolve("frames"))) cameras.add(c);
		int fw = 640, fh = 360, pad = 8, head = 22;
		BufferedImage img = new BufferedImage(pad + 2 * (fw + pad), pad + Math.max(1, cameras.size()) * (fh + head + pad), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(INK);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		int y = pad;
		for (String c : cameras) {
			for (int side = 0; side < 2; side++) {
				String view = (side == 0 ? "overworld-" : "planet-") + c;
				List<Path> list = frames(runDir.resolve(view).resolve("frames"));
				int x = pad + side * (fw + pad);
				g.setColor(TEXT);
				String label = (side == 0 ? "Overworld" : "Planet " + pl.get("name")) + ", " + lifeLabel(c);
				if (list.isEmpty()) {
					g.drawString(label + " (no frames)", x, y + 15);
					continue;
				}
				Path last = list.get(list.size() - 1);
				if (list.size() < 10) rep.append("**Thin view:** `").append(view).append("` holds ").append(list.size()).append(" frames.\n");
				g.drawString(label + ", " + last.getFileName().toString().replace(".png", "") + " (of " + list.size() + ")", x, y + 15);
				g.drawImage(ImageIO.read(last.toFile()), x, y + head, fw, fh, null);
			}
			y += fh + head + pad;
		}
		g.dispose();
		ImageIO.write(img, "png", out.resolve("life-sheet.png").toFile());
		rep.append("\nSheet: `life-sheet.png` (each camera's last frame, the Overworld left).\n");
		// The flyover: five frames, first to last.
		List<Path> fly = frames(runDir.resolve("planet-fly").resolve("frames"));
		if (!fly.isEmpty()) {
			int sw = 512, sh = 288;
			BufferedImage strip = new BufferedImage(pad + sw + pad, pad + 5 * (sh + head + pad), BufferedImage.TYPE_INT_RGB);
			Graphics2D s = strip.createGraphics();
			s.setColor(INK);
			s.fillRect(0, 0, strip.getWidth(), strip.getHeight());
			s.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			s.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			// The last three left out: the view ends as the run puts its subject back (round 1: its last frame, elsewhere, no land).
			int last = Math.max(0, fly.size() - 4);
			for (int i = 0; i < 5; i++) {
				Path f = fly.get(Math.min(last, i * last / 4));
				int sy = pad + i * (sh + head + pad);
				s.setColor(TEXT);
				s.drawString("Flyover, " + lifeLabel("top") + ", " + f.getFileName().toString().replace(".png", "") + " of " + fly.size(), pad, sy + 15);
				s.drawImage(ImageIO.read(f.toFile()), pad, sy + head, sw, sh, null);
			}
			s.dispose();
			ImageIO.write(strip, "png", out.resolve("life-fly-strip.png").toFile());
			rep.append("Flyover: `life-fly-strip.png` (five of ").append(fly.size()).append(" frames, first to last).\n");
		}
		// The planet's alone (no Overworld beside it: round 1, the crystal sheet's Overworld column was a blind sheet's): its three cameras, and
		// its ways from each of its gates.
		List<String> planetViews = new ArrayList<>();
		for (String c : LIFE_CAMERAS) if (Files.isDirectory(runDir.resolve("planet-" + c).resolve("frames"))) planetViews.add(c);
		for (int i = 1; i <= 4; i++) if (Files.isDirectory(runDir.resolve("planet-gate" + i).resolve("frames"))) planetViews.add("gate" + i);
		if (!planetViews.isEmpty()) {
			int cols = 2, rows = (planetViews.size() + cols - 1) / cols;
			BufferedImage sheet = new BufferedImage(pad + cols * (fw + pad), pad + rows * (fh + head + pad), BufferedImage.TYPE_INT_RGB);
			Graphics2D p = sheet.createGraphics();
			p.setColor(INK);
			p.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
			p.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			p.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			for (int i = 0; i < planetViews.size(); i++) {
				String c = planetViews.get(i);
				List<Path> list = frames(runDir.resolve("planet-" + c).resolve("frames"));
				int px = pad + (i % cols) * (fw + pad), py = pad + (i / cols) * (fh + head + pad);
				p.setColor(TEXT);
				// A way's camera stands on it just inside a gate the structure laid (AstralCapture#gateStand: the run keeps which, way<n>From,
				// and how far from the plaza, way<n>Out); older runs, 64 out along the n-th of north, south, east and west.
				Object wayOut = c.startsWith("gate") ? pl.get("way" + c.substring(4) + "Out") : null, wayFrom = c.startsWith("gate") ? pl.get("way" + c.substring(4) + "From") : null;
				String label = "Planet " + pl.get("name") + " (" + pl.get("kind") + "), " + (!c.startsWith("gate") ? lifeLabel(c)
						: wayFrom != null ? "on the way in from " + wayFrom + ", " + (int) num(wayOut) + " from its plaza, 6 up, looking in"
						: (wayOut == null ? "64" : String.valueOf((int) num(wayOut))) + " out along its "
								+ new String[] {"north", "south", "east", "west"}[Integer.parseInt(c.substring(4)) - 1] + " way, 6 up, looking in");
				if (list.isEmpty()) {
					p.drawString(label + " (no frames)", px, py + 15);
					continue;
				}
				p.drawString(label, px, py + 15);
				p.drawImage(ImageIO.read(list.get(list.size() - 1).toFile()), px, py + head, fw, fh, null);
			}
			p.dispose();
			ImageIO.write(sheet, "png", out.resolve("life-planet-sheet.png").toFile());
			rep.append("The planet's alone: `life-planet-sheet.png` (its cameras and its ways from each gate).\n");
		}
		if (blind) compareBlind(runDir, out, cameras, server, rep);
	}

	/** A table cell: a number without its decimals, else the text, else a dash. */
	private static String cell(Object o) {
		if (o == null) return "-";
		return o instanceof Number n ? fmt0(n.doubleValue()) : o.toString();
	}

	/** A life camera's name in the sheets. */
	static String lifeLabel(String c) {
		return switch (c) {
			case "top" -> "150-200 blocks up";
			case "high" -> "64 blocks up";
			case "low" -> "near and low";
			default -> c;
		};
	}

	/** The frames of a view, in order (none if it has none). */
	private static List<Path> frames(Path dir) throws IOException {
		List<Path> list = new ArrayList<>();
		if (Files.isDirectory(dir)) try (Stream<Path> s = Files.list(dir)) {
			s.filter(p -> p.getFileName().toString().endsWith(".png")).sorted().forEach(list::add);
		}
		return list;
	}

	/** The blind sheets' flat colour for any sky or void left in a frame. */
	static final int MASK = 0x707070;

	/**
	 * {@code frame} with its sky and void one flat grey (Checkpoint C round 2's reviews: the Overworld's sky is pale and the planets' a
	 * deeper blue, from #B5D0FE to #6689E1, and through the rock the Overworld's void below the horizon is black): every pixel that is
	 * smooth (within 4 of its right and lower neighbours in each channel: a sky's gradient, not a block's texture) and sky-blue (blue over
	 * 200, over red by 30 and green by 15), cloud-light (every channel over 200) or void-black (every channel under 15); or, within 10 of
	 * its neighbours, of a sky's tint at any strength (red 0.38 to 0.82 of blue, green 0.58 to 0.92 of it and not under red: through the
	 * rock, the Overworld's band where its fog fades steeply into the black below the horizon; stone and deepslate are well outside it).
	 * Then the mask grows three pixels into any pixel of a looser sky, light or dark colour with three masked neighbours or more: a cloud's
	 * rim, the sky's blend into a hill's edge and the band's steepest rows are of the sky's colours without being smooth, and left alone
	 * they stand out as lines on the grey. With {@code islands} (the views above ground), anything the mask closes round that touches no
	 * edge of the frame and is under 20,000 pixels goes too: what hangs in the sky (round 2: a sister planet's dark disc low in a planet's
	 * sky) isn't land. Not for the cave views, where the rock seen through is itself islands against the background.
	 * <p>
	 * It masks by colour, so it isn't exact. Water close up keeps its texture's grain and mostly stays, but shallow or far water whose
	 * blue is a sky's goes grey too (round 3: 3 to 10% of the Overworld's frames from 64 up, its rivers; 0.2 to 4% of the planets'), and
	 * where water meets the made land's edge a planet's deeper sky can show through it as a small blue wedge. Ice and shaded snow fall
	 * inside the tint: a frozen biome's land would go grey. Before comparing those, mask by what is drawn (a flat sky, or the depth).
	 */
	static BufferedImage maskSky(BufferedImage frame, boolean islands) {
		int w = frame.getWidth(), h = frame.getHeight();
		int[] px = frame.getRGB(0, 0, w, h, null, 0, w);
		boolean[] mask = new boolean[w * h];
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int i = y * w + x, p = px[i] & 0xFFFFFF, right = px[y * w + Math.min(w - 1, x + 1)], below = px[Math.min(h - 1, y + 1) * w + x];
				int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
				boolean sky = b > 200 && b > r + 30 && b > g + 15, light = r > 200 && g > 200 && b > 200, black = r < 15 && g < 15 && b < 15;
				boolean tint = b >= 8 && r >= 0.38 * b && r <= 0.82 * b && g >= 0.58 * b && g <= 0.92 * b && g >= r;
				mask[i] = (sky || light || black) && near(p, right, 4) && near(p, below, 4) || tint && near(p, right, 10) && near(p, below, 10);
			}
		}
		for (int pass = 0; pass < 3; pass++) {
			boolean[] grown = mask.clone();
			for (int y = 1; y < h - 1; y++) {
				for (int x = 1; x < w - 1; x++) {
					int i = y * w + x, p = px[i];
					int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
					if (mask[i] || !(b > 150 && b > r + 20 || r > 180 && g > 180 && b > 180 || r < 30 && g < 30 && b < 30)) continue;
					int masked = 0;
					for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) if (mask[i + dy * w + dx]) masked++;
					if (masked >= 3) grown[i] = true;
				}
			}
			mask = grown;
		}
		if (islands) {
			boolean[] seen = new boolean[w * h];
			int[] queue = new int[w * h];
			for (int s = 0; s < w * h; s++) {
				if (mask[s] || seen[s]) continue;
				int head = 0, tail = 0;
				boolean edge = false;
				queue[tail++] = s;
				seen[s] = true;
				while (head < tail) {
					int i = queue[head++], x = i % w, y = i / w;
					if (x == 0 || y == 0 || x == w - 1 || y == h - 1) edge = true;
					for (int dy = -1; dy <= 1; dy++) {
						for (int dx = -1; dx <= 1; dx++) {
							int nx = x + dx, ny = y + dy;
							if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
							int j = ny * w + nx;
							if (!mask[j] && !seen[j]) {
								seen[j] = true;
								queue[tail++] = j;
							}
						}
					}
				}
				if (!edge && tail < 20_000) for (int k = 0; k < tail; k++) mask[queue[k]] = true;
			}
		}
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < px.length; i++) px[i] = mask[i] ? MASK : px[i] & 0xFFFFFF;
		out.setRGB(0, 0, w, h, px, 0, w);
		return out;
	}

	/** Whether two colours are within {@code by} of each other in every channel. */
	static boolean near(int a, int b, int by) {
		for (int s = 0; s < 24; s += 8) if (Math.abs((a >> s & 255) - (b >> s & 255)) > by) return false;
		return true;
	}

	/** A compare camera's name in the sheets. */
	static String cameraLabel(String c) {
		return switch (c) {
			case "eye" -> "eye level";
			case "cave" -> "Y 0";
			case "cave2" -> "Y -32";
			case "top", "high", "low" -> lifeLabel(c);
			default -> c + " blocks up";
		};
	}

	/**
	 * Each compare camera's height over the ground and pitch (degrees down; AstralCapture#comparePlace), for where the made land's far
	 * edge falls in its frame; the caves' none (all kept).
	 */
	static final Map<String, double[]> COMPARE_EYE = Map.of("64", new double[] {64, 30}, "20", new double[] {20, 15}, "eye", new double[] {1.62, 10});
	/** How far the made land reaches from a compare camera (blocks: AstralCapture#COMPARE_REACH chunks and a half). */
	static final double COMPARE_LAND = 8.5 * 16;

	/**
	 * {@code --blind}: the same frames with the two places labelled A and B, which is which drawn at random for each row (seeded by the
	 * run's name, so it's the same each time), for a reviewer asked whether the planet can be told from the Overworld by its land; the
	 * key in {@code compare-blind-key.txt}, kept from them. Each frame is cut at the made land's far edge (from the camera's height and
	 * pitch and the 70° view: what's above it is the sky and the void past the made chunks): the planets' skies are their own on purpose
	 * (their own sun and sister planets), and the brief's test is the land. (Round 1 cut at the true horizon, and half of each frame
	 * from above stayed sky.) What sky or void is left is painted one flat grey in both: above the ground by depth, where the run kept
	 * its places' heights ({@link #maskByDepth}; Phase 5 round 2: by colour, a frozen biome's sunlit snow went grey too), else by colour
	 * ({@link #maskSky}: the views from in the rock, and older runs). Each view's last frame (round 2: a middle one came out empty).
	 */
	@SuppressWarnings("unchecked")
	static void compareBlind(Path runDir, Path out, List<String> cameras, Map<String, Object> server, StringBuilder rep) throws IOException {
		Map<String, Object> astral = (Map<String, Object>) server.get("astral");
		Map<String, Object> places = astral == null ? Map.of() : (Map<String, Object>) astral.getOrDefault("compare", Map.of());
		Map<String, double[]> eyes = new HashMap<>();
		if (astral != null && astral.get("ways") instanceof List<?> ways) {
			for (Object w : ways) {
				Map<String, Object> way = (Map<String, Object>) w;
				List<Object> rows = (List<Object>) way.get("way");
				if (rows == null || rows.isEmpty()) continue;
				List<Object> row = (List<Object>) rows.get(0);
				eyes.put((String) way.get("view"), new double[] {num(row.get(1)), num(row.get(2)), num(row.get(3)), num(row.get(4)), num(row.get(5))});
			}
		}
		Map<String, Heights> heights = new HashMap<>();
		for (String world : new String[] {"overworld", "planet"}) {
			if (places.get(world) instanceof Map<?, ?> place) {
				Heights h = Heights.read(runDir, (Map<String, Object>) place);
				if (h != null) heights.put(world, h);
			}
		}
		int byDepth = 0, byColour = 0;
		Random random = new Random(runDir.getFileName().toString().hashCode());
		int fw = 640, fh = 360, pad = 8, head = 22;
		int[] tops = new int[cameras.size()];
		int height = pad;
		double focal = 360 / Math.tan(Math.toRadians(FOV / 2));
		for (int i = 0; i < cameras.size(); i++) {
			double[] eye = COMPARE_EYE.get(cameras.get(i));
			// The far edge's angle below the horizontal, and its row in a 720-high frame (below the middle by tan(angle - pitch)).
			int edge = eye == null ? 0 : (int) Math.round(360 + Math.tan(Math.atan(eye[0] / COMPARE_LAND) - Math.toRadians(eye[1])) * focal);
			tops[i] = Math.max(0, Math.min(600, edge));
			height += (720 - tops[i]) / 2 + head + pad;
		}
		BufferedImage img = new BufferedImage(pad + 2 * (fw + pad), height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(INK);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		StringBuilder key = new StringBuilder("Which is which on compare-blind-sheet.png (row by row):\n");
		int y = pad;
		for (int row = 0; row < cameras.size(); row++) {
			String c = cameras.get(row);
			int top = tops[row], rowHeight = (720 - top) / 2;
			boolean swap = random.nextBoolean();
			String label = cameraLabel(c);
			key.append(label).append(": A is the ").append(swap ? "planet" : "Overworld").append(", B the ").append(swap ? "Overworld" : "planet").append('\n');
			for (int side = 0; side < 2; side++) {
				boolean planetHere = (side == 0) == swap;
				Path frames = runDir.resolve((planetHere ? "planet-" : "overworld-") + c).resolve("frames");
				List<Path> list = new ArrayList<>();
				if (Files.isDirectory(frames)) try (Stream<Path> s = Files.list(frames)) {
					s.filter(p -> p.getFileName().toString().endsWith(".png")).sorted().forEach(list::add);
				}
				int x = pad + side * (fw + pad);
				g.setColor(TEXT);
				g.drawString((side == 0 ? "A" : "B") + ", " + label, x, y + 15);
				if (!list.isEmpty()) {
					// The view's last frame (round 2: the middle one of a view the client was still drawing came out empty).
					BufferedImage raw = ImageIO.read(list.get(list.size() - 1).toFile());
					String world = planetHere ? "planet" : "overworld";
					double[] eye = eyes.get(world + "-" + c);
					Heights h = heights.get(world);
					BufferedImage frame;
					if (!c.startsWith("cave") && eye != null && h != null) {
						frame = maskByDepth(raw, eye, h);
						byDepth++;
					} else {
						frame = maskSky(raw, !c.startsWith("cave"));
						byColour++;
					}
					// The frame from its cut down, at half size (the frames are 1280 by 720).
					g.drawImage(frame, x, y + head, x + fw, y + head + rowHeight, 0, top * frame.getHeight() / 720, frame.getWidth(), frame.getHeight(), null);
				}
			}
			y += rowHeight + head + pad;
		}
		g.dispose();
		ImageIO.write(img, "png", out.resolve("compare-blind-sheet.png").toFile());
		Files.writeString(out.resolve("compare-blind-key.txt"), key, StandardCharsets.UTF_8);
		rep.append("Blind: `compare-blind-sheet.png` (A and B at random by row; the key in `compare-blind-key.txt`; the sky masked by depth in ")
				.append(byDepth).append(" frames, by colour in ").append(byColour).append(").\n");
	}

	/**
	 * A compare place's made land (AstralCapture#writeHeights): the tops of its columns, leaves and all, and (from Phase 5 round 3's runs)
	 * the tops without leaves, the ground and trunks; its first column's block and the width.
	 */
	record Heights(short[] top, short[] ground, int x0, int z0, int size, int highest) {
		/** The first free block over column (x, z), leaves and all, or {@link Integer#MIN_VALUE} outside the made land. */
		int at(int x, int z) {
			int i = x - x0, j = z - z0;
			return i < 0 || j < 0 || i >= size || j >= size ? Integer.MIN_VALUE : top[j * size + i];
		}

		/** The first free block over column (x, z) without its leaves (inside the made land only). */
		int groundAt(int x, int z) {
			return ground[(z - z0) * size + x - x0];
		}

		/**
		 * Whether column (x, z) lies at least {@code margin} inside the made land's edge. The client draws no chunk whose neighbours it lacks,
		 * so the made land's outer ring of chunks, made but bordered by none, is never drawn (Part D round 1: the sky showed through it in a
		 * half-disc the mask took for land).
		 */
		boolean inside(int x, int z, int margin) {
			int i = x - x0, j = z - z0;
			return i >= margin && j >= margin && i < size - margin && j < size - margin;
		}

		@SuppressWarnings("unchecked")
		static Heights read(Path runDir, Map<String, Object> place) throws IOException {
			if (!(place.get("heights") instanceof Map<?, ?> h)) return null;
			Map<String, Object> m = (Map<String, Object>) h;
			Path file = runDir.resolve((String) m.get("file"));
			if (!Files.isRegularFile(file)) return null;
			int size = (int) num(m.get("size"));
			short[] top = new short[size * size], ground = top;
			java.nio.ShortBuffer shorts = java.nio.ByteBuffer.wrap(Files.readAllBytes(file)).asShortBuffer();
			shorts.get(top);
			if (m.get("layers") != null && num(m.get("layers")) >= 2) {
				ground = new short[size * size];
				shorts.get(ground);
			}
			int highest = Integer.MIN_VALUE;
			for (short s : top) highest = Math.max(highest, s);
			return new Heights(top, ground, (int) num(m.get("x0")), (int) num(m.get("z0")), size, highest);
		}
	}

	/** How deep a canopy is taken to hang under its column's top (blocks): a line of sight under it passes, as under a tree. */
	static final int CANOPY = 5;
	/**
	 * How far off (blocks along the line of sight) land is taken to show: past it the terrain's fog (spherical; at render distance 20, the
	 * life runs', it begins at 288 and is whole at 320) leaves it the sky's colour, so it's masked as sky. (The compare runs, at render
	 * distance 12, see no land that far: their made land ends nearer.)
	 */
	static final double FOG_LAND = 280;

	/**
	 * {@code frame} with its sky and void one flat grey by depth (Phase 5 round 2: by colour, a frozen biome's sunlit snow went grey with
	 * the sky): each pixel's line of sight from the camera ({@code eye}: x, y, z, yaw, pitch, as the run placed it; the 70° view) marched
	 * through the made land's columns ({@code heights}) half a block at a time; a line that leaves the made land, or climbs past its highest
	 * column, without meeting land is sky (or the void past the made chunks). Land: under a column's ground (its top without leaves), or
	 * within {@link #CANOPY} blocks under its top where leaves stand over the ground (round 2's runs kept the tops only, and an eye between
	 * cherry trees read their whole height as solid: its sky stayed unmasked). Worked out at half size, each line for its four pixels;
	 * overhangs count as their column's top.
	 */
	static BufferedImage maskByDepth(BufferedImage frame, double[] eye, Heights heights) {
		int w = frame.getWidth(), h = frame.getHeight();
		double focal = (h / 2.0) / Math.tan(Math.toRadians(FOV / 2));
		double yaw = Math.toRadians(eye[3]), pitch = Math.toRadians(eye[4]);
		double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		// Minecraft's: yaw 0 faces south (+z), pitch down is positive; screen right is the facing's right hand.
		double fx = -sy * cp, fy = -sp, fz = cy * cp, rx = -cy, rz = -sy, ux = -sy * sp, uy = cp, uz = cy * sp;
		int[] px = frame.getRGB(0, 0, w, h, null, 0, w), seen = px.clone();
		int cw = (w + 1) / 2, ch = (h + 1) / 2;
		boolean[] masked = new boolean[cw * ch], up = new boolean[cw * ch];
		for (int y = 0; y < h; y += 2) {
			for (int x = 0; x < w; x += 2) {
				double a = (x + 1 - w / 2.0) / focal, b = (h / 2.0 - (y + 1)) / focal;
				double dx = fx + rx * a + ux * b, dy = fy + uy * b, dz = fz + rz * a + uz * b;
				double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
				dx /= len;
				dy /= len;
				dz /= len;
				up[y / 2 * cw + x / 2] = dy > 0;
				boolean sky = true;
				// From 3 blocks out (Part D round 1: a camera among a gate's trees stood inside their canopy by the heights, and every ray from it
				// "hit" at once, so no sky was painted).
				for (double s = 3; s < 800; s += 0.5) {
					double qx = eye[0] + dx * s, qy = eye[1] + dy * s, qz = eye[2] + dz * s;
					int cx = (int) Math.floor(qx), cz = (int) Math.floor(qz);
					int top = heights.at(cx, cz);
					if (top == Integer.MIN_VALUE || !heights.inside(cx, cz, 16) || dy > 0 && qy > heights.highest()) break;
					int ground = heights.groundAt(cx, cz);
					if (qy < ground || qy < top && qy >= Math.max(ground, top - CANOPY)) {
						// Land, unless it lies in the terrain's fog, which fades it to the sky's colour (spherical, from some 290 blocks at render
						// distance 20: Part D round 2, the far corners of a view from 64 up showed through as a half-disc of sky).
						sky = s > FOG_LAND;
						break;
					}
				}
				if (!sky) continue;
				masked[y / 2 * cw + x / 2] = true;
				for (int j = y; j < Math.min(h, y + 2); j++) for (int i = x; i < Math.min(w, x + 2); i++) px[j * w + i] = MASK;
			}
		}
		// The sky left at the edges of what stands against it (a roof's eaves, a crown's round edge, bamboo: the heights are whole columns),
		// grown from the masked sky into the sky-blue beside it, a cell at a time while the colour runs on smoothly (Part D round 2: slivers
		// of sky stayed beside the near row's roofs and trees). Below the horizon only into the horizon's pale blue: there a lake meets the
		// made land's edge in the same blue as the water masked past it, and must stay.
		// And sky the heights can't see past (seen under an eave, which counts as its column's top), closed off from the rest: a cell of the
		// blue of its own row's masked sky (the sky's blue runs by height, so a row's is one), where the row has enough of it; above the
		// horizon, or below it where it's the pale blue at the horizon, which no water is (Part D round 2: sky over a sea, seen under an eave).
		for (int gy = 0; gy < ch; gy++) {
			long r = 0, g = 0, b = 0;
			int n = 0;
			for (int gx = 0; gx < cw; gx++) {
				int c = gy * cw + gx, rgb = seen[gy * 2 * w + gx * 2];
				if (!masked[c] || !(up[c] ? skyBlue(rgb) : paleSky(rgb))) continue;
				r += rgb >> 16 & 0xFF;
				g += rgb >> 8 & 0xFF;
				b += rgb & 0xFF;
				n++;
			}
			if (n < 16) continue;
			int rowSky = (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
			for (int gx = 0; gx < cw; gx++) {
				int c = gy * cw + gx, rgb = seen[gy * 2 * w + gx * 2];
				if (masked[c] || !(up[c] ? skyBlue(rgb) : paleSky(rgb)) || !alike(rgb, rowSky, SKY_STEP)) continue;
				masked[c] = true;
				for (int j = gy * 2; j < Math.min(h, gy * 2 + 2); j++) for (int i = gx * 2; i < Math.min(w, gx * 2 + 2); i++) px[j * w + i] = MASK;
			}
		}
		java.util.ArrayDeque<Integer> grow = new java.util.ArrayDeque<>();
		for (int c = 0; c < masked.length; c++) if (masked[c]) grow.add(c);
		while (!grow.isEmpty()) {
			int c = grow.poll(), gx = c % cw, gy = c / cw, from = seen[gy * 2 * w + gx * 2];
			for (int k = 0; k < 4; k++) {
				int nx = gx + (k == 0 ? 1 : k == 1 ? -1 : 0), ny = gy + (k == 2 ? 1 : k == 3 ? -1 : 0);
				if (nx < 0 || ny < 0 || nx >= cw || ny >= ch) continue;
				int n = ny * cw + nx, to = seen[ny * 2 * w + nx * 2];
				if (masked[n] || !(up[n] ? skyBlue(to) : paleSky(to)) || !alike(from, to, SKY_STEP)) continue;
				masked[n] = true;
				for (int j = ny * 2; j < Math.min(h, ny * 2 + 2); j++) for (int i = nx * 2; i < Math.min(w, nx * 2 + 2); i++) px[j * w + i] = MASK;
				grow.add(n);
			}
		}
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < px.length; i++) px[i] &= 0xFFFFFF;
		out.setRGB(0, 0, w, h, px, 0, w);
		return out;
	}

	/** How far apart (each channel, out of 255) two neighbouring cells of sky may be for the mask to grow from one to the other. */
	static final int SKY_STEP = 12;

	/** Whether {@code rgb} is the sky's blue, by day or in the pale band at the horizon: blue well over red, over green. */
	static boolean skyBlue(int rgb) {
		int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
		return b >= r + 24 && b >= g + 8;
	}

	/** Whether {@code rgb} is the sky's pale blue at the horizon: sky blue, and lighter than any water (red at least 120, green 150). */
	static boolean paleSky(int rgb) {
		return skyBlue(rgb) && (rgb >> 16 & 0xFF) >= 120 && (rgb >> 8 & 0xFF) >= 150;
	}

	/** Whether two colours differ by at most {@code step} in every channel. */
	static boolean alike(int p, int q, int step) {
		return Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) <= step && Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) <= step
				&& Math.abs((p & 0xFF) - (q & 0xFF)) <= step;
	}

	/** Rows of both places' numbers, the larger first; judged (±20%) where either is at least {@code floor}. */
	static void compareRows(StringBuilder rep, Map<String, Object> ow, Map<String, Object> pl, double floor, int[] judged) {
		List<String> keys = new ArrayList<>(ow.keySet());
		for (String k : pl.keySet()) if (!keys.contains(k)) keys.add(k);
		keys.sort((a, b) -> Double.compare(Math.max(num(ow.getOrDefault(b, 0.0)), num(pl.getOrDefault(b, 0.0))),
				Math.max(num(ow.getOrDefault(a, 0.0)), num(pl.getOrDefault(a, 0.0)))));
		for (String k : keys) {
			double o = num(ow.getOrDefault(k, 0.0)), p = num(pl.getOrDefault(k, 0.0));
			String ratio;
			if (Math.max(o, p) < floor) ratio = "(too few to judge)";
			else if (o <= 0) {
				ratio = "only on the planet";
				judged[1]++;
			} else {
				double q = p / o;
				boolean within = Math.abs(q - 1) <= 0.2;
				judged[1]++;
				if (within) judged[0]++;
				ratio = String.format(Locale.ROOT, "%.2f%s", q, within ? "" : " **off**");
			}
			rep.append("| ").append(k).append(" | ").append(fmt2(o)).append(" | ").append(fmt2(p)).append(" | ").append(ratio).append(" |\n");
		}
	}

	// --- orbit (Part C) ---

	/**
	 * {@code orbit}: the harness's maps of a new planet (SelfTest's "planetmap"): its painting as the client paints it ({@code painting.png},
	 * lit evenly from overhead), the biome its generator chose at each point of its land ({@code map-ground.png}, each a zone's colour) and the
	 * zone the painter takes there from orbit ({@code map-painter.png}, the same colours), one above another, and how far the two maps
	 * agree ({@code maps.json}: land and sea over the whole map, and the zone over the land both call land).
	 */
	@SuppressWarnings("unchecked")
	static void orbit(Path dir, Path out, StringBuilder rep) throws IOException {
		Map<String, Object> maps = (Map<String, Object>) Json.parse(Files.readString(dir.resolve("maps.json"), StandardCharsets.UTF_8));
		rep.append("Planet ").append(maps.get("name")).append(" (index ").append(fmt0(num(maps.get("planet")))).append(", ").append(maps.get("kind"))
				.append("), its land sampled every ").append(fmt0(num(maps.get("blocksPerPixel")))).append(" blocks.\n\n")
				.append("- **Land and sea** agree over ").append(fmt2(num(maps.get("landSeaAgreePercent")))).append("% of the map.\n")
				.append("- **The zone,** over the land both call land, agrees over ").append(fmt2(num(maps.get("zoneAgreePercent"))))
				.append("% pixel by pixel (the painter has the planet's shape alone; the ground has vanilla's own noise over it).\n");
		if (maps.containsKey("regionAgreePercent")) {
			rep.append("- **The big regions:** the kind of land most of each square ").append(fmt0(num(maps.get("regionKm"))))
					.append(" km a side has (water, snow, rock, sand, badlands, savanna, grass or forest) agrees over ")
					.append(fmt2(num(maps.get("regionAgreePercent")))).append("% of the squares");
			if (maps.containsKey("regionLandAgreePercent")) {
				rep.append("; over the ").append(fmt0(num(maps.get("regionsWithLand")))).append(" squares with land in either map (the sea agreeing ")
						.append("with the sea left out), ").append(fmt2(num(maps.get("regionLandAgreePercent")))).append("%");
			}
			if (maps.containsKey("regionHalfLandAgreePercent")) {
				rep.append("; over the ").append(fmt0(num(maps.get("regionsHalfLand")))).append(" squares half land or more in either map, **")
						.append(fmt2(num(maps.get("regionHalfLandAgreePercent")))).append("%**");
			}
			rep.append(".\n");
		}
		Path times = dir.resolve("paint-times.txt");
		if (Files.exists(times)) {
			rep.append("- **The painter's time** (1024 wide, the same machine; the first painting of a session builds vanilla's table and the cache):\n");
			for (String line : Files.readAllLines(times, StandardCharsets.UTF_8)) rep.append("  - ").append(line).append('\n');
		}
		List<String> names = List.of("painting.png", "map-ground.png", "map-painter.png");
		List<String> labels = List.of("From orbit: the painting (lit evenly from overhead)", "On the ground: the biomes its generator chose",
				"From orbit: the zones the painter took");
		int w = 1024, h = 512, pad = 8, head = 22;
		BufferedImage img = new BufferedImage(pad + w + pad, pad + names.size() * (h + head + pad), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(INK);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		int y = pad;
		for (int i = 0; i < names.size(); i++) {
			g.setColor(TEXT);
			Path p = dir.resolve(names.get(i));
			g.drawString(labels.get(i) + (Files.exists(p) ? "" : " (missing)"), pad, y + 15);
			if (Files.exists(p)) g.drawImage(ImageIO.read(p.toFile()), pad, y + head, w, h, null);
			y += h + head + pad;
		}
		g.dispose();
		ImageIO.write(img, "png", out.resolve("orbit-sheet.png").toFile());
		rep.append("\nSheet: `orbit-sheet.png` (top to bottom: the painting, the ground's biomes, the painter's zones; west to east across, "
				+ "north at the top).\n");
	}

	static String fmt2(double v) {
		return String.format(Locale.ROOT, "%.2f", v);
	}

	static double sq(double v) {
		return v * v;
	}

	static double num(Object o) {
		return o instanceof Number n ? n.doubleValue() : Double.parseDouble(String.valueOf(o));
	}

	@SuppressWarnings("unchecked")
	static double[] vec(Object o) {
		List<Object> l = (List<Object>) o;
		return new double[] {num(l.get(0)), num(l.get(1)), num(l.get(2))};
	}

	static String fmt(double v) {
		return String.format(Locale.ROOT, "%.3f", v);
	}

	static String fmt3(double v) {
		return String.format(Locale.ROOT, "%.3f", v);
	}

	static String fmt0(double v) {
		return String.format(Locale.ROOT, "%.0f", v);
	}

	/** A small JSON reader: objects as maps, arrays as lists, numbers as doubles. */
	static final class Json {
		private final String s;
		private int i;

		private Json(String s) {
			this.s = s;
		}

		static Object parse(String s) {
			Json j = new Json(s);
			j.ws();
			return j.value();
		}

		private void ws() {
			while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
		}

		private Object value() {
			ws();
			char c = s.charAt(i);
			if (c == '{') {
				i++;
				Map<String, Object> m = new LinkedHashMap<>();
				ws();
				if (s.charAt(i) == '}') {
					i++;
					return m;
				}
				while (true) {
					ws();
					String k = string();
					ws();
					i++; // :
					m.put(k, value());
					ws();
					if (s.charAt(i++) == '}') return m;
				}
			}
			if (c == '[') {
				i++;
				List<Object> l = new ArrayList<>();
				ws();
				if (s.charAt(i) == ']') {
					i++;
					return l;
				}
				while (true) {
					l.add(value());
					ws();
					if (s.charAt(i++) == ']') return l;
				}
			}
			if (c == '"') return string();
			if (s.startsWith("true", i)) {
				i += 4;
				return Boolean.TRUE;
			}
			if (s.startsWith("false", i)) {
				i += 5;
				return Boolean.FALSE;
			}
			if (s.startsWith("null", i)) {
				i += 4;
				return null;
			}
			int start = i;
			while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
			return Double.parseDouble(s.substring(start, i));
		}

		private String string() {
			StringBuilder b = new StringBuilder();
			i++; // "
			while (s.charAt(i) != '"') {
				char c = s.charAt(i++);
				if (c == '\\') {
					char e = s.charAt(i++);
					switch (e) {
						case 'n' -> b.append('\n');
						case 't' -> b.append('\t');
						case 'r' -> b.append('\r');
						case 'u' -> {
							b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
							i += 4;
						}
						default -> b.append(e);
					}
				} else b.append(c);
			}
			i++;
			return b.toString();
		}
	}
}
