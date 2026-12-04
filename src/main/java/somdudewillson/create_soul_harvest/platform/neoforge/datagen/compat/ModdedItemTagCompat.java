package somdudewillson.create_soul_harvest.platform.neoforge.datagen.compat;

//? neoforge {

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static somdudewillson.create_soul_harvest.registry.ModTags.Items.*;

public class ModdedItemTagCompat {

	public record CompatEntry(ResourceLocation id, boolean isTag) {}

	private final Map<TagKey<Item>, List<CompatEntry>> tagEntries = new LinkedHashMap<>();

	public ModdedItemTagCompat() {
		registerCreate();
		registerArtifacts();
		registerIceAndFire();
		registerMowziesMobs();
		registerAlexsCaves();
	}

	private void registerCreate() {
		ModItemRegistrar mod = forMod("create");
		mod.add("cardboard",               BOOK_COVER_INGREDIENTS);
		mod.add("copper_diving_helmet",    BIOCIDE_GAS_PROTECTION);
		mod.add("netherite_diving_helmet", BIOCIDE_GAS_PROTECTION);
	}

	private void registerArtifacts() {
		ModItemRegistrar mod = forMod("artifacts");
		mod.addTag("artifacts", LOOT_TOKEN_ONLY);
	}

	private void registerIceAndFire() {
		ModItemRegistrar mod = forMod("iceandfire");
		mod.add("gorgon_head", STANDARD_GRIND_DROP_FORBIDDEN);
		mod.add("cyclops_eye", LOOT_TOKEN_ONLY);
		mod.add("hydra_heart", LOOT_TOKEN_ONLY);
	}

	private void registerMowziesMobs() {
		ModItemRegistrar mod = forMod("mowziesmobs");
		mod.add("wrought_helmet", 		LOOT_TOKEN_ONLY);
		mod.add("wrought_axe", 			LOOT_TOKEN_ONLY);
		mod.add("sol_visage", 			LOOT_TOKEN_ONLY);
		mod.add("ice_crystal", 			LOOT_TOKEN_ONLY);

		mod.add("geomancer_beads", 		LOOT_TOKEN_ONLY);
		mod.add("sculptor_staff",		LOOT_TOKEN_ONLY);
		mod.add("geomancer_robe", 		LOOT_TOKEN_ONLY);
		mod.add("geomancer_sandals",	LOOT_TOKEN_ONLY);
		mod.add("geomancer_belt", 		LOOT_TOKEN_ONLY);
	}

	private void registerAlexsCaves() {
		ModItemRegistrar mod = forMod("alexscaves");
		mod.add("tectonic_shard", STANDARD_GRIND_DROP_FORBIDDEN);
		
		mod.add("fissile_core", STANDARD_GRIND_DROP_FORBIDDEN);
		
		mod.add("immortal_embryo", LOOT_TOKEN_ONLY);
		
		mod.add("sweet_tooth", STANDARD_GRIND_DROP_FORBIDDEN);
	}

	public List<CompatEntry> getEntries(TagKey<Item> tag) {
		return Collections.unmodifiableList(tagEntries.getOrDefault(tag, List.of()));
	}

	public Map<TagKey<Item>, List<CompatEntry>> getAllEntries() {
		return Collections.unmodifiableMap(tagEntries);
	}

	private ModItemRegistrar forMod(String modId) {
		return new ModItemRegistrar(modId);
	}

	private void register(ResourceLocation id, boolean isTag, TagKey<Item> tag) {
		tagEntries.computeIfAbsent(tag, k -> new ArrayList<>()).add(new CompatEntry(id, isTag));
	}

	private final class ModItemRegistrar {
		private final String modId;

		private ModItemRegistrar(String modId) {
			this.modId = modId;
		}

		/** Registers a modded item to one or more item tags. */
		@SafeVarargs
		private void add(String itemPath, TagKey<Item>... tags) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, itemPath);
			for (TagKey<Item> tag : tags) {
				register(id, false, tag);
			}
		}

		/** Registers a modded item tag (e.g. #artifacts:artifacts) to one or more item tags. */
		@SafeVarargs
		private void addTag(String tagPath, TagKey<Item>... tags) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, tagPath);
			for (TagKey<Item> tag : tags) {
				register(id, true, tag);
			}
		}
	}
}
//?}
