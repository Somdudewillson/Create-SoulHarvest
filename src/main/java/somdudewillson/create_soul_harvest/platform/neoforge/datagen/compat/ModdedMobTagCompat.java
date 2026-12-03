package somdudewillson.create_soul_harvest.platform.neoforge.datagen.compat;

//? neoforge {

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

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
	}

	private void registerFriendsAndFoes() {
		ModMobRegistrar mod = forMod("friendsandfoes");
		mod.add("moobloom",     T1_MOB, REQUIRES_MEDIUM);
		mod.add("glare",        T1_MOB, REQUIRES_MEDIUM);
		mod.add("copper_golem", T1_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("rascal",       T1_MOB, REQUIRES_MEDIUM);
		mod.add("crab",         T1_MOB, REQUIRES_MEDIUM);
		mod.add("tuff_golem",   T1_MOB, REQUIRES_MEDIUM, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
		mod.add("mauler",       T2_MOB, REQUIRES_HIGH);
		mod.add("illusioner",   T3_MOB, REQUIRES_MEDIUM);
		mod.add("iceologer",    T3_MOB, REQUIRES_MEDIUM);
		mod.add("wildfire",     T3_MOB, REQUIRES_LOW, CONTAGION_IMMUNE, BIOCIDE_IMMUNE);
	}

	private void registerSupplementaries() {
		ModMobRegistrar mod = forMod("supplementaries");
		mod.add("red_merchant", T1_MOB, REQUIRES_MEDIUM);
	}

	private void registerArtifacts() {
		ModMobRegistrar mod = forMod("artifacts");
		mod.add("mimic",        T3_MOB, REQUIRES_MEDIUM);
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
