package com.Tropfen_33.yungs_structure_spacing_tuner.config;

import com.Tropfen_33.yungs_structure_spacing_tuner.YungsStructureSpacingTuner;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Spawn rarity of structures (Yung's Better ... mods and any other structure set).
 * Values are DISTANCE multipliers: 2 = structures are twice as far apart (1/4 as many), 0.5 = half as far apart.
 */
public final class StructureConfig {
	public static final ModConfigSpec SPEC;

	/** namespace -> structure set names (as in data/<namespace>/worldgen/structure_set/<name>.json). */
	private static final Map<String, List<String>> KNOWN_STRUCTURE_SETS = new LinkedHashMap<>();
	private static final Map<ResourceLocation, ModConfigSpec.DoubleValue> STRUCTURE_SET_VALUES = new LinkedHashMap<>();

	static {
		KNOWN_STRUCTURE_SETS.put("minecraft", List.of(
				"villages", "desert_pyramids", "jungle_temples", "swamp_huts", "igloos", "pillager_outposts",
				"woodland_mansions", "ocean_monuments", "ocean_ruins", "shipwrecks", "buried_treasures",
				"mineshafts", "strongholds", "ancient_cities", "ruined_portals", "trail_ruins", "trial_chambers",
				"nether_complexes", "nether_fossils", "end_cities"));
		KNOWN_STRUCTURE_SETS.put("betterdungeons", List.of(
				"small_dungeons", "zombie_dungeons", "skeleton_dungeons", "spider_dungeons", "small_nether_dungeons"));
		KNOWN_STRUCTURE_SETS.put("betterdeserttemples", List.of("desert_temples"));
		KNOWN_STRUCTURE_SETS.put("betterjungletemples", List.of("jungle_temples"));
		KNOWN_STRUCTURE_SETS.put("bettermineshafts", List.of("mineshafts"));
		KNOWN_STRUCTURE_SETS.put("betteroceanmonuments", List.of("ocean_monument"));
		KNOWN_STRUCTURE_SETS.put("betterstrongholds", List.of("stronghold"));
		KNOWN_STRUCTURE_SETS.put("betterwitchhuts", List.of("witch_hut", "witch_circle"));
	}

	private static final ModConfigSpec.DoubleValue STRUCTURE_DISTANCE;
	private static final ModConfigSpec.ConfigValue<List<? extends String>> STRUCTURE_NAMESPACES;
	private static final ModConfigSpec.ConfigValue<List<? extends String>> STRUCTURE_OVERRIDES;
	private static final ModConfigSpec.BooleanValue STRUCTURE_LOG_ALL;
	private static final ModConfigSpec.BooleanValue STRUCTURE_LOG_CHANGES;

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		STRUCTURE_DISTANCE = builder
				.comment(
						"Distance multiplier applied to every structure set whose namespace is listed in 'affectedNamespaces'.",
						"2 = structures are twice as far apart (1/4 as many), 0.5 = half as far apart.",
						"Only affects chunks generated AFTER the change. Only structure sets with 'random_spread' placement are scaled",
						"(Yung's mods, villages, temples ...). Sets with a 1-chunk grid (e.g. mineshafts) are thinned out by chance instead.",
						"Yung's Better Strongholds additionally has its ring distances scaled.")
				.defineInRange("distanceMultiplier", 1.0, 0.05, Double.MAX_VALUE);

		STRUCTURE_NAMESPACES = builder
				.comment(
						"Namespaces (mod ids) whose structure sets use 'distanceMultiplier'.",
						"The defaults are a best guess for Yung's Better mods; check the real names with logAllStructureSets.")
				.defineListAllowEmpty("affectedNamespaces", List.of(
						"betterdungeons", "betterstrongholds", "bettermineshafts", "betterfortresses",
						"betterdesertvillages", "betterwitchhuts", "betteroceanmonuments", "betterjungletemples"
				), () -> "betterdungeons", o -> o instanceof String s && !s.isBlank());

		STRUCTURE_OVERRIDES = builder
				.comment(
						"Individual multipliers, format \"namespace=factor\" or \"namespace:structure_set=factor\".",
						"A single structure set entry wins over a namespace entry, which wins over distanceMultiplier.",
						"Example: [\"betterdungeons=2\", \"betterdungeons:small_dungeon=3\", \"minecraft:villages=1.5\"]")
				.defineListAllowEmpty("overrides", List.of(), () -> "betterdungeons=2", StructureConfig::isValidFactorEntry);

		STRUCTURE_LOG_ALL = builder
				.comment("If true, logs every structure set (id, placement type) when a world loads, so you can find the right names.")
				.define("logAllStructureSets", false);

		STRUCTURE_LOG_CHANGES = builder
				.comment("If true, logs every structure set whose spacing was changed, with the old and new values.")
				.define("logStructureChanges", true);

		builder.comment(
				"One distance multiplier per structure (1 = unchanged, 2 = twice as far apart = 1/4 as many, 0.5 = half as far apart).",
				"No upper limit. Multiplied with distanceMultiplier / overrides above. Entries of mods that are not installed do nothing.",
				"Structures of other mods: use 'overrides' above, with the names printed by logAllStructureSets."
		).push("perStructure");
		for (Map.Entry<String, List<String>> ns : KNOWN_STRUCTURE_SETS.entrySet()) {
			builder.push(ns.getKey());
			for (String name : ns.getValue()) {
				STRUCTURE_SET_VALUES.put(ResourceLocation.fromNamespaceAndPath(ns.getKey(), name), builder
						.comment("Distance multiplier for " + ns.getKey() + ":" + name)
						.defineInRange(name, 1.0, 0.05, Double.MAX_VALUE));
			}
			builder.pop();
		}
		builder.pop();

		SPEC = builder.build();
	}

	/** Parsed copies, rebuilt whenever the config loads or reloads. */
	private static volatile Map<String, Double> structureNamespaceOverrides = Map.of();
	private static volatile Map<ResourceLocation, Double> structureSetOverrides = Map.of();

	private StructureConfig() {
	}

	public static void onConfigEvent(ModConfigEvent event) {
		if (event.getConfig().getSpec() == SPEC) {
			parseStructureOverrides(STRUCTURE_OVERRIDES.get());
		}
	}

	public static boolean isLoaded() {
		return SPEC.isLoaded();
	}

	public static boolean shouldLogStructureSetIds() {
		return SPEC.isLoaded() && STRUCTURE_LOG_ALL.get();
	}

	public static boolean shouldLogStructureChanges() {
		return SPEC.isLoaded() && STRUCTURE_LOG_CHANGES.get();
	}

	/** Distance multiplier for a structure set id; 1.0 = unchanged. */
	public static double getStructureDistanceFactor(ResourceLocation setId) {
		double factor = getStructureDistance(setId);
		ModConfigSpec.DoubleValue own = SPEC.isLoaded() ? STRUCTURE_SET_VALUES.get(setId) : null;
		return own == null ? factor : factor * own.get();
	}

	/** Distance multiplier from distanceMultiplier / namespace / overrides; 1.0 = unchanged. */
	public static double getStructureDistance(ResourceLocation setId) {
		if (!SPEC.isLoaded()) {
			return 1.0;
		}
		Double exact = structureSetOverrides.get(setId);
		if (exact != null) {
			return exact;
		}
		Double namespace = structureNamespaceOverrides.get(setId.getNamespace());
		if (namespace != null) {
			return namespace;
		}
		if (STRUCTURE_NAMESPACES.get().contains(setId.getNamespace())) {
			return STRUCTURE_DISTANCE.get();
		}
		return 1.0;
	}

	private static boolean isValidFactorEntry(Object o) {
		if (!(o instanceof String s)) {
			return false;
		}
		int eq = s.lastIndexOf('=');
		if (eq <= 0 || eq == s.length() - 1) {
			return false;
		}
		try {
			return Double.parseDouble(s.substring(eq + 1).trim()) > 0.0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private static void parseStructureOverrides(List<? extends String> raw) {
		Map<String, Double> namespaces = new HashMap<>();
		Map<ResourceLocation, Double> sets = new HashMap<>();
		for (String entry : raw) {
			if (!isValidFactorEntry(entry)) {
				YungsStructureSpacingTuner.LOGGER.warn("Ignoring invalid overrides entry '{}'", entry);
				continue;
			}
			int eq = entry.lastIndexOf('=');
			String key = entry.substring(0, eq).trim();
			double factor = Double.parseDouble(entry.substring(eq + 1).trim());
			if (key.contains(":")) {
				ResourceLocation id = ResourceLocation.tryParse(key);
				if (id == null) {
					YungsStructureSpacingTuner.LOGGER.warn("Ignoring invalid overrides entry '{}'", entry);
				} else {
					sets.put(id, factor);
				}
			} else {
				namespaces.put(key, factor);
			}
		}
		structureNamespaceOverrides = Map.copyOf(namespaces);
		structureSetOverrides = Map.copyOf(sets);
	}
}
