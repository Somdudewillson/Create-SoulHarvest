package somdudewillson.create_soul_harvest.config;

import java.util.function.BooleanSupplier;

//? neoforge {
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import static net.neoforged.neoforge.common.ModConfigSpec.*;
//?} forge {
/*import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import static net.minecraftforge.common.ForgeConfigSpec.*;
*///?}

import somdudewillson.create_soul_harvest.compat.jei.SoulHarvestJeiHelper;
import somdudewillson.create_soul_harvest.config.graph.ItemDependencyGraph;
import somdudewillson.create_soul_harvest.config.graph.ModDependencyGraph;
import somdudewillson.create_soul_harvest.content.soul.SoulHeuristics.HeuristicMode;
import somdudewillson.create_soul_harvest.registry.ModBlocks;
import somdudewillson.create_soul_harvest.registry.ModCreativeTabs;

public class SoulHarvestConfig {
	//? neoforge {
	public static ModConfigSpec COMMON_SPEC;
	//?} forge {
	/*public static ForgeConfigSpec COMMON_SPEC;
	*///?}
	
	public static BooleanValue ENABLE_SPELLS;
	public static BooleanValue ENABLE_ENHANCED_SPELLS;
	public static BooleanValue ENABLE_ABSOLUTE_ICE;
	
	public static BooleanValue SCANNING_HAS_EGG_ONLY;
	public static EnumValue<HeuristicMode> SCANNING_TIER_HEURISTIC;
	public static IntValue SCANNING_DEFAULT_ROLLS;
	public static DoubleValue SCANNING_ROLLS_MULT;
	
	public static DoubleValue ENHANCED_ONLY_DROPS_MULT;
	public static DoubleValue XP_DROP_MULT;

	public static LongValue CATALYST_GROWTH_CONSUMPTION;
	public static DoubleValue CATALYST_CAPACITY_GROWTH_TICKS;
	public static LongValue CATALYST_PASSIVE_DEPLETION_PER_TICK;
	public static final double CATALYST_THRESHOLD_MULT = 0.5;

	public static DoubleValue EXTRACTOR_STRESS_IMPACT;

	public static void register(ItemDependencyGraph graph) {
		//? neoforge {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
		//?} forge {
		/*ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		*///?}

		builder.comment("Item & Feature Toggles").push("features");

		ENABLE_SPELLS = builder
				.comment("Enable spell scroll items")
				.define("enableSpells", true);

		ENABLE_ENHANCED_SPELLS = builder
				.comment("Enable enhanced spell scroll items (requires spell scrolls in general to be enabled)")
				.define("enableEnhancedSpells", true);

		ENABLE_ABSOLUTE_ICE = builder
				.comment("Enable Absolute Ice block")
				.define("enableAbsoluteIce", true);

		builder.pop();

		
		builder.comment("Entity Scanning").push("entityScanning");

		SCANNING_HAS_EGG_ONLY = builder
				.comment("Only scan mobs with spawn eggs")
				.define("scanHasEggOnly", false);

		SCANNING_TIER_HEURISTIC = builder
				.comment("Heuristic used to guess tiers for mobs without explicit soul data or tags (DECISION_TREE = more advanced decision-tree heuristic, LINEAR = legacy linear model)")
				.defineEnum("scanTierHeuristic", HeuristicMode.DECISION_TREE);

		SCANNING_DEFAULT_ROLLS = builder
				.comment("Default number of sampling rolls per entity")
				.defineInRange("scanDefaultRolls", 100, 1, 10000);

		SCANNING_ROLLS_MULT = builder
				.comment("Multiplier on number of entity sampling rolls")
				.defineInRange("scanRollsMult", 1., 0.1, 100.);

		builder.pop();

		
		builder.comment("Mob Drop Values").push("mobDrops");
		
		builder.comment("Item Drop Values").push("mobDropsItems");

		ENHANCED_ONLY_DROPS_MULT = builder
				.comment("Multiplier on number of player-only drops")
				.defineInRange("enhancedDropsMult", 0.25, 0., 10.);

		builder.pop();
		
		builder.comment("XP Drop Values").push("mobDropsExperience");

		XP_DROP_MULT = builder
				.comment("Multiplier on amount of xp produced")
				.defineInRange("experienceDropsMult", 1., 0., 10.);

		builder.pop();

		builder.comment("Potentia Growth Catalyst").push("growthCatalyst");

		CATALYST_GROWTH_CONSUMPTION = builder
				.comment("Potentia consumed (in mB) per soul bud stage advancement")
				.defineInRange("growthConsumption", 4700L, 1L, 100000L);

		CATALYST_CAPACITY_GROWTH_TICKS = builder
				.comment("Catalyst tank capacity in terms of growth ticks")
				.defineInRange("capacityGrowthTicks", 2.5, 0.1, 100.0);

		CATALYST_PASSIVE_DEPLETION_PER_TICK = builder
				.comment("Passive potentia depletion per tick per attached soul bud block (mB/t)")
				.defineInRange("passiveDepletionPerTick", 1L, 0L, 100L);

		builder.pop();

		builder.pop();

		builder.comment("Potentia Extractor").push("potentiaExtractor");

		EXTRACTOR_STRESS_IMPACT = builder
				.comment("Stress impact of the Potentia Extractor at 1 RPM (in Stress Units)")
				.defineInRange("stressImpact", 8.0, 0.0, 1024.0);

		builder.pop();

		COMMON_SPEC = builder.build();

		// Bind config options to items and groups
		graph.bindConfigToGroup(safe(ENABLE_SPELLS), "spells");
		graph.bindConfigToGroup(safe(ENABLE_ENHANCED_SPELLS), "spells_t2");
		graph.bindConfig(safe(ENABLE_ABSOLUTE_ICE), ModBlocks.ABSOLUTE_ICE.getId());
	}

	public static long getCatalystGrowthConsumption() {
		return isLoaded() && CATALYST_GROWTH_CONSUMPTION != null ? CATALYST_GROWTH_CONSUMPTION.get() : 4700L;
	}

	public static long getCatalystCapacity() {
		double mult = isLoaded() && CATALYST_CAPACITY_GROWTH_TICKS != null ? CATALYST_CAPACITY_GROWTH_TICKS.get() : 2.5;
		return (long) Math.round(getCatalystGrowthConsumption() * mult);
	}

	public static long getCatalystThreshold() {
		return (long) Math.round(getCatalystGrowthConsumption() * CATALYST_THRESHOLD_MULT);
	}

	public static long getCatalystPassiveDepletionPerTick() {
		return isLoaded() && CATALYST_PASSIVE_DEPLETION_PER_TICK != null ? CATALYST_PASSIVE_DEPLETION_PER_TICK.get() : 1L;
	}

	public static double getExtractorStressImpact() {
		return isLoaded() && EXTRACTOR_STRESS_IMPACT != null ? EXTRACTOR_STRESS_IMPACT.get() : 8.0;
	}

	public static HeuristicMode getTierHeuristicMode() {
		return isLoaded() && SCANNING_TIER_HEURISTIC != null ? SCANNING_TIER_HEURISTIC.get() : HeuristicMode.DECISION_TREE;
	}

	//? neoforge {
	private static BooleanSupplier safe(ModConfigSpec.BooleanValue configValue) {
		return () -> isLoaded() ? configValue.get() : true;
	}
	//?} forge {
	/*private static BooleanSupplier safe(ForgeConfigSpec.BooleanValue configValue) {
		return () -> isLoaded() ? configValue.get() : true;
	}
	*///?}

	public static void onLoad(ModConfigEvent.Loading event) {
		if (event.getConfig().getSpec() == COMMON_SPEC) {
			onConfigChanged();
		}
	}

	public static void onReload(ModConfigEvent.Reloading event) {
		if (event.getConfig().getSpec() == COMMON_SPEC) {
			onConfigChanged();
		}
	}

	public static void onConfigChanged() {
		ModDependencyGraph.get().invalidateCache();
		try {
			SoulHarvestJeiHelper.updateHiddenIngredients();
		} catch (Throwable ignored) {
		}
		try {
			ModCreativeTabs.refreshCreativeTabs();
		} catch (Throwable ignored) {
		}
	}
	
	public static boolean isLoaded() {
		return SoulHarvestConfig.COMMON_SPEC != null && SoulHarvestConfig.COMMON_SPEC.isLoaded();
	}
}
