package somdudewillson.create_soul_harvest.platform.neoforge.datagen.compat;

//? neoforge {

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import somdudewillson.create_soul_harvest.registry.ModTags;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static somdudewillson.create_soul_harvest.registry.ModTags.EntityTypes.*;

public class ModdedMobTagCompat {

	private final Map<TagKey<EntityType<?>>, List<ResourceLocation>> tagEntries = new LinkedHashMap<>();

	public ModdedMobTagCompat() {
		registerFriendsAndFoes();
		registerSupplementaries();
		registerArtifacts();
		registerIceAndFire();
		registerMowziesMobs();
		registerAlexsCaves();
	}

	private void registerFriendsAndFoes() {
		ModMobRegistrar mod = forMod("friendsandfoes");
		mod.add("moobloom",     T1_MOB, REQUIRES_MEDIUM);
		mod.add("glare",        T1_MOB, REQUIRES_MEDIUM);
		mod.add("copper_golem", T1_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("tuff_golem",   T1_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("wildfire",     T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("rascal",       T1_MOB, REQUIRES_MEDIUM);
		mod.add("crab",         T1_MOB, REQUIRES_MEDIUM);
		mod.add("mauler",       T2_MOB, REQUIRES_HIGH);
		mod.add("illusioner",   T3_MOB, REQUIRES_MEDIUM);
		mod.add("iceologer",    T3_MOB, REQUIRES_MEDIUM);
	}

	private void registerSupplementaries() {
		ModMobRegistrar mod = forMod("supplementaries");
		mod.add("red_merchant", T1_MOB, REQUIRES_MEDIUM);
	}

	private void registerArtifacts() {
		ModMobRegistrar mod = forMod("artifacts");
		mod.add("mimic",        T3_MOB, REQUIRES_MEDIUM);
	}

	private void registerIceAndFire() {
		ModMobRegistrar mod = forMod("iceandfire");
		mod.inanimate("dragon_skull");

		mod.add("myrmex_worker",	T1_MOB, REQUIRES_HIGH);
		mod.add("myrmex_soldier",	T2_MOB, REQUIRES_HIGH);
		mod.add("myrmex_sentinel",	T2_MOB, REQUIRES_HIGH);
		mod.add("myrmex_royal",		T2_MOB, REQUIRES_MEDIUM);
		mod.add("myrmex_queen",		T2_MOB, REQUIRES_MEDIUM);
		
		mod.add("pixie",			T2_MOB, REQUIRES_MEDIUM);
		mod.add("hippocampus",		T2_MOB, REQUIRES_MEDIUM);
		mod.add("hippogryph",		T2_MOB, REQUIRES_MEDIUM);
		mod.add("cockatrice",		T2_MOB, REQUIRES_HIGH, CONTAGION_IMMUNE);
		mod.add("cyclops",			T3_MOB, REQUIRES_MEDIUM);
		mod.add("deathworm",		T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE);
		mod.add("sea_serpent",		T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE);
		mod.add("gorgon",			T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("fire_dragon",		T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("ice_dragon",		T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("lightning_dragon",	T3_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("hydra",			T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("dread_lich",		T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
	}

	private void registerMowziesMobs() {
		ModMobRegistrar mod = forMod("mowziesmobs");
		mod.add("frostmaw",				T3_MOB, REQUIRES_LOW);
		mod.add("umvuthi",				T3_MOB, REQUIRES_LOW);
		mod.add("ferrous_wroughtnaut",	T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("sculptor",				T3_MOB, REQUIRES_LOW);
	}

	private void registerAlexsCaves() {
		ModMobRegistrar mod = forMod("alexscaves");
		mod.inanimate("boundroid_winch");
		mod.addTags("teletor", 		CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.addTags("magnetron", 	CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.addTags("boundroid", 	CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.addTags("ferrouslime", 	CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.addTags("notor", 		CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		
		mod.add("raycat",			T1_MOB, REQUIRES_MEDIUM);
		mod.add("tremorzilla",		T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		
		mod.add("hullbreaker",		T3_MOB, REQUIRES_LOW);
		mod.add("mine_guardian",	T2_MOB, REQUIRES_HIGH, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		
		mod.add("forsaken",			T3_MOB, REQUIRES_LOW);
		
		mod.add("gum_worm",			T3_MOB, REQUIRES_LOW);
		mod.add("gummy_bear",		T2_MOB, REQUIRES_MEDIUM);
	}

	public List<ResourceLocation> getEntities(TagKey<EntityType<?>> tag) {
		return Collections.unmodifiableList(tagEntries.getOrDefault(tag, List.of()));
	}

	public Map<TagKey<EntityType<?>>, List<ResourceLocation>> getAllTagEntries() {
		return Collections.unmodifiableMap(tagEntries);
	}

	private ModMobRegistrar forMod(String modId) {
		return new ModMobRegistrar(modId);
	}

	private void register(ResourceLocation entityId, TagKey<EntityType<?>> tag) {
		tagEntries.computeIfAbsent(tag, k -> new ArrayList<>()).add(entityId);
	}

	private final class ModMobRegistrar {
		private final String modId;

		private ModMobRegistrar(String modId) {
			this.modId = modId;
		}

		/** Registers a capturable modded mob with its tier, kill requirement, and any extra tags. */
		@SafeVarargs
		private void add(String entityPath,
						 TagKey<EntityType<?>> tierTag,
						 TagKey<EntityType<?>> killReqTag,
						 TagKey<EntityType<?>>... extraTags) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, entityPath);
			register(id, tierTag);
			register(id, killReqTag);
			for (TagKey<EntityType<?>> extra : extraTags) {
				register(id, extra);
			}
		}

		/** Registers a modded mob as forbidden to capture, plus any extra tags. */
		@SafeVarargs
		private void forbid(String entityPath, TagKey<EntityType<?>>... extraTags) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, entityPath);
			register(id, ModTags.EntityTypes.SOUL_CAPTURE_FORBIDDEN);
			for (TagKey<EntityType<?>> extra : extraTags) {
				register(id, extra);
			}
		}
		
		/** Registers a modded mob as functionally inanimate. */
		private void inanimate(String entityPath) {
			forbid(entityPath, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		}

		/** Registers a modded mob to arbitrary tags (e.g. immunity or forbidden tags without tiering). */
		@SafeVarargs
		@SuppressWarnings("unused")
		private void addTags(String entityPath, TagKey<EntityType<?>>... tags) {
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, entityPath);
			for (TagKey<EntityType<?>> tag : tags) {
				register(id, tag);
			}
		}
	}
}
//?}
