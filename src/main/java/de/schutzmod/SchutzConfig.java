package de.schutzmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class SchutzConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Master-Schalter: Schutz an/aus. */
	public static boolean enabled = true;
	/** Schloss im Inventar anzeigen? Wenn aus, geht Entsperren nur ueber das Menue. */
	public static boolean showLock = true;
	public static String theme = "GALAXY";
	public static final Set<String> locked = new HashSet<>();
	/** Nur waehrend der Sitzung: per Schloss-Klick entsperrte Items. */
	public static final Set<Protectable> tempUnlocked = EnumSet.noneOf(Protectable.class);

	private static class Data {
		boolean enabled = true;
		boolean showLock = true;
		String theme = "GALAXY";
		Set<String> locked = new HashSet<>();
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("schutzmod.json");
	}

	public static void load() {
		locked.clear();
		try {
			if (Files.exists(file())) {
				Data d = GSON.fromJson(Files.readString(file()), Data.class);
				if (d != null) {
					enabled = d.enabled;
					showLock = d.showLock;
					if (d.theme != null) theme = d.theme;
					if (d.locked != null) locked.addAll(d.locked);
					return;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		for (Protectable p : Protectable.values()) locked.add(p.name());
		save();
	}

	public static void save() {
		try {
			Data d = new Data();
			d.enabled = enabled;
			d.showLock = showLock;
			d.theme = theme;
			d.locked = new HashSet<>(locked);
			Files.writeString(file(), GSON.toJson(d));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static boolean isSelected(Protectable p) {
		return locked.contains(p.name());
	}

	public static void toggleSelected(Protectable p) {
		if (!locked.remove(p.name())) locked.add(p.name());
		tempUnlocked.remove(p);
		save();
	}

	/** Darf dieses Item gerade NICHT gedroppt werden? */
	public static boolean isBlocked(ItemStack stack) {
		if (!enabled) return false;
		Protectable p = Protectable.of(stack);
		if (p == null || !isSelected(p)) return false;
		if (showLock && tempUnlocked.contains(p)) return false;
		return true;
	}

	/** Soll auf diesem Item ein Schloss gezeichnet werden? */
	public static Protectable lockIconFor(ItemStack stack) {
		if (!enabled || !showLock) return null;
		Protectable p = Protectable.of(stack);
		if (p == null || !isSelected(p)) return null;
		return p;
	}

	public static void toggleTempUnlock(Protectable p) {
		if (!tempUnlocked.remove(p)) tempUnlocked.add(p);
	}
}
