package com.example.defyingtheheavens;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.TreeSet;

/**
 * The planets whose land was begun before the planets' lands were made by vanilla's own generator (the Astral brief's Part C, Phase 5;
 * the user's answer: "old planets stay old"). Those keep the old generator ({@link PlanetTerrain}), painter and biomes for good, so no
 * seam ever runs through land already made; every other planet of a kind the Overworld has is new ({@link PlanetNoise#isNew}).
 * <p>
 * Kept twice in the world's folder, {@code data/defying-the-heavens_planet_generations.dat} and the same name in the planets' lands' own
 * {@code dimensions/defying-the-heavens/astral_surfaces/data/} (each written beside and moved into place): read as the server starts,
 * before any land is made, from whichever copy reads whole, and a missing or broken copy written again from the other. With neither, the
 * old planets are found from the lands' region files on disk ({@code dimensions/defying-the-heavens/astral_surfaces/region/r.X.Z.mca}:
 * each file's table names the chunks it holds, and each planet's square of land is its own) and kept; a world made afterwards keeps none.
 * Never worked out again while a copy reads: a new planet's land on disk would read as old.
 * <p>
 * A scan that can't read everything (a region file or the folder unreadable) is never kept: while it can't be, every planet's land is made
 * the old way, so no old planet is lost and none is made new to be read as old later, and the next start tries again. So too when a whole
 * scan can be kept in neither copy. Without a catalog nothing is scanned or kept.
 * <p>
 * The client is told the list with the Astral seed (AstralRealm#sendSeed), so its painter paints each planet the way its land is made.
 */
public final class PlanetGenerations {
	static final String FILE = "defying-the-heavens_planet_generations.dat";
	static final String REGIONS = "dimensions/defying-the-heavens/astral_surfaces/region";
	/** The second copy's folder: the planets' lands' own. */
	static final String SECOND = "dimensions/defying-the-heavens/astral_surfaces/data";
	/** The old planets' indices: the server's while it runs; on a client, the server's it has joined. */
	private static volatile Set<Integer> old = Set.of();

	static void register() {
		// After the catalog is made (AstralRealm registers that first), before any level or chunk is.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> old = load(server.getWorldPath(LevelResource.ROOT), AstralPlanets.get()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> old = Set.of());
	}

	/** Whether planet {@code index}'s land is made the old way (PlanetTerrain), its land begun before Phase 5. */
	public static boolean isOld(int index) {
		return old.contains(index);
	}

	/** The old planets' indices (AstralRealm#sendSeed; PlanetNoise#isNew). */
	public static Set<Integer> old() {
		return old;
	}

	/** On a client: the list the server sent with the Astral seed. */
	public static void setFromServer(Set<Integer> indices) {
		old = Set.copyOf(indices);
	}

	/**
	 * The old planets of the world whose folder is {@code root}: as kept (either copy), else found from its region files and kept in
	 * both; while a scan isn't whole, or can be kept in neither copy, every planet, and nothing kept.
	 */
	static Set<Integer> load(Path root, AstralPlanets planets) {
		Path first = root.resolve("data").resolve(FILE), second = root.resolve(SECOND).resolve(FILE);
		Set<Integer> fromFirst = read(first), fromSecond = read(second);
		Set<Integer> kept = fromFirst != null ? fromFirst : fromSecond;
		if (kept != null) {
			// A copy missing, broken or behind: both written again from the one that read (the first, if both did).
			if (!kept.equals(fromFirst) || !kept.equals(fromSecond)) write(first, second, kept);
			return kept;
		}
		if (planets == null) {
			DefyingTheHeavens.LOGGER.error("No catalog of the planets as the server starts: which planets stay old can't be found, and nothing is kept");
			return Set.of();
		}
		Scan scan = scan(root.resolve(REGIONS), planets);
		if (!scan.whole()) {
			// Every planet old until a start reads them all: land made new meanwhile would read as old at that start, a seam (Phase 5's
			// technical review, round 2).
			DefyingTheHeavens.LOGGER.error("The planets' lands' region files couldn't all be read: every planet's land is made the old way for now, "
					+ "and nothing is kept until a start reads them all");
			return every(planets);
		}
		if (write(first, second, scan.found()) == 0) {
			// Kept nowhere, the next start scans again: land made new meanwhile would read as old then, the same seam (round 3's review).
			DefyingTheHeavens.LOGGER.error("The planets' generations list could be kept in neither copy: every planet's land is made the old way "
					+ "for now, until a start can keep it");
			return every(planets);
		}
		if (!scan.found().isEmpty()) DefyingTheHeavens.LOGGER.info("Planets with land made before Phase 5, kept as they were: {}", scan.found());
		return Set.copyOf(scan.found());
	}

	/** Every planet (the Overworld not one): what's made the old way while the list can't be read whole or kept. */
	private static Set<Integer> every(AstralPlanets planets) {
		Set<Integer> all = new TreeSet<>();
		for (AstralPlanets.Planet p : planets.planets()) if (p.index() >= 0) all.add(p.index());
		return Set.copyOf(all);
	}

	/** The list in {@code file}, or null if it's missing or doesn't read whole (any error: a cut-short file throws as it's read). */
	private static Set<Integer> read(Path file) {
		if (!Files.isRegularFile(file)) return null;
		try {
			CompoundTag tag = NbtIo.readCompressed(file.toFile());
			if (!tag.contains("Old", Tag.TAG_INT_ARRAY)) throw new IOException("no list of old planets in it");
			Set<Integer> read = new TreeSet<>();
			for (int i : tag.getIntArray("Old")) read.add(i);
			return Set.copyOf(read);
		} catch (Exception e) {
			DefyingTheHeavens.LOGGER.error("The planets' generations list {} could not be read", file, e);
			return null;
		}
	}

	/** {@code old} kept in both copies, each written beside and moved into place: how many copies were written. */
	private static int write(Path first, Path second, Set<Integer> found) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("Version", 1);
		tag.putIntArray("Old", found.stream().mapToInt(Integer::intValue).toArray());
		int written = 0;
		for (Path file : new Path[] {first, second}) {
			try {
				Files.createDirectories(file.getParent());
				Path beside = file.resolveSibling(file.getFileName() + ".tmp");
				NbtIo.writeCompressed(tag, beside.toFile());
				try {
					Files.move(beside, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException e) {
					Files.move(beside, file, StandardCopyOption.REPLACE_EXISTING);
				}
				written++;
			} catch (IOException e) {
				DefyingTheHeavens.LOGGER.error("The planets' generations list {} could not be written", file, e);
			}
		}
		return written;
	}

	/** What a scan found: the planets with land on disk (and any a file it couldn't read might hold), and whether it read everything. */
	record Scan(Set<Integer> found, boolean whole) {}

	/**
	 * The planets with any chunk in the region files of {@code regions} (each file's location table: 1,024 entries of 4 bytes, one per
	 * chunk of its 32 by 32, none zero where a chunk is kept), each chunk's planet the one whose land holds its middle. A file that can't
	 * be read, or whose table is cut short, counts every planet under its middle and corners; a folder that can't be listed, every planet.
	 */
	static Scan scan(Path regions, AstralPlanets planets) {
		Set<Integer> found = new TreeSet<>();
		// No land yet only when the folder surely isn't there (isDirectory is false too when it can't be read).
		if (Files.notExists(regions)) return new Scan(found, true);
		boolean whole = true;
		try (DirectoryStream<Path> files = Files.newDirectoryStream(regions, "r.*.*.mca")) {
			for (Path f : files) {
				String[] parts = f.getFileName().toString().split("\\.");
				if (parts.length != 4) continue;
				int rx, rz;
				try {
					rx = Integer.parseInt(parts[1]);
					rz = Integer.parseInt(parts[2]);
				} catch (NumberFormatException e) {
					continue;
				}
				byte[] table = new byte[4096];
				int read = 0;
				boolean readable = true;
				try (InputStream in = Files.newInputStream(f)) {
					while (read < table.length) {
						int n = in.read(table, read, table.length - read);
						if (n < 0) break;
						read += n;
					}
				} catch (IOException e) {
					readable = false;
					DefyingTheHeavens.LOGGER.error("Reading the planets' region file {}", f, e);
				}
				// An empty file holds nothing (vanilla's own reading of one); a table cut short can't be trusted.
				if (readable && read != 0 && read < table.length) readable = false;
				if (!readable) {
					whole = false;
					int x0 = rx * 512, z0 = rz * 512;
					for (int[] at : new int[][] {{256, 256}, {0, 0}, {511, 0}, {0, 511}, {511, 511}}) {
						AstralPlanets.Planet p = planets.planetAt(x0 + at[0], z0 + at[1]);
						if (p != null && p.index() >= 0) found.add(p.index());
					}
					continue;
				}
				for (int i = 0; i + 3 < read; i += 4) {
					if ((table[i] | table[i + 1] | table[i + 2] | table[i + 3]) == 0) continue;
					int chunk = i / 4;
					int x = (rx * 32 + chunk % 32) * 16 + 8, z = (rz * 32 + chunk / 32) * 16 + 8;
					AstralPlanets.Planet p = planets.planetAt(x, z);
					if (p != null && p.index() >= 0) found.add(p.index());
				}
			}
		} catch (IOException | RuntimeException e) {
			DefyingTheHeavens.LOGGER.error("Listing the planets' region files in {}", regions, e);
			whole = false;
			for (AstralPlanets.Planet p : planets.planets()) if (p.index() >= 0) found.add(p.index());
		}
		return new Scan(found, whole);
	}

	private PlanetGenerations() {}
}
