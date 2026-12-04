package somdudewillson.create_soul_harvest.content.command;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.SpawnEggItem;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.content.soul.SoulData;
import somdudewillson.create_soul_harvest.content.soul.SoulDataManager;
import somdudewillson.create_soul_harvest.content.soul.SoulHeuristics;
import somdudewillson.create_soul_harvest.registry.ModTags;

//? >= 1.21 {
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.Tags;
//?} else {
/*import net.minecraftforge.common.Tags;
*///?}

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Exports comprehensive feature datasets for all currently capturable mobs to JSON
 * for evaluating and refining the tier-guessing heuristic against modded entities.
 */
public final class MobDataDumper {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
	private static final DateTimeFormatter FILE_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

	private MobDataDumper() {}

	public record DumpResult(Path outputFile, int entityCount, boolean scanComplete, int remainingScan) {}

	public static Path getOutputDirectory(MinecraftServer server) {
		//? >= 1.21 {
		Path baseDir = server.getServerDirectory();
		//?} else {
		/*Path baseDir = server.getServerDirectory().toPath();
		*///?}
		return baseDir.resolve("create_soul_harvest_dumps");
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	public static DumpResult dumpCapturableMobs(MinecraftServer server, @Nullable String namespaceFilter) throws IOException {
		Map<ResourceLocation, SoulData> resolved = SoulDataManager.getAllResolvedData();
		SoulDataManager.ScanProgress scanProgress = SoulDataManager.getScanProgress();
		ServerLevel level = server.overworld();

		List<Map.Entry<ResourceLocation, SoulData>> entries = resolved.entrySet().stream()
				.filter(e -> namespaceFilter == null || namespaceFilter.isBlank() || e.getKey().getNamespace().equals(namespaceFilter))
				.sorted(Comparator.comparing(e -> e.getKey().toString()))
				.toList();

		Map<Integer, Integer> tierCounts = new TreeMap<>();
		Map<String, Integer> killReqCounts = new TreeMap<>();
		Map<String, Integer> categoryCounts = new TreeMap<>();
		Map<String, Integer> namespaceCounts = new TreeMap<>();
		int monsterSubclassCount = 0;
		int fireImmuneCount = 0;
		int bossCount = 0;

		JsonArray entitiesArray = new JsonArray();

		for (Map.Entry<ResourceLocation, SoulData> entry : entries) {
			ResourceLocation entityId = entry.getKey();
			SoulData soulData = entry.getValue();
			Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId);
			if (typeOpt.isEmpty()) {
				continue;
			}
			EntityType<?> entityType = typeOpt.get();

			EntityDataStats stats = new EntityDataStats();
			JsonObject entityJson = buildEntityJson(entityId, entityType, soulData, level, stats);
			entitiesArray.add(entityJson);

			tierCounts.merge(soulData.tier(), 1, Integer::sum);
			killReqCounts.merge(classifyKillRequirement(soulData.progressPerKill()), 1, Integer::sum);
			categoryCounts.merge(entityType.getCategory().getName(), 1, Integer::sum);
			namespaceCounts.merge(entityId.getNamespace(), 1, Integer::sum);
			if (stats.isMonster) monsterSubclassCount++;
			if (entityType.fireImmune()) fireImmuneCount++;
			if (stats.isBoss) bossCount++;
		}

		JsonObject root = new JsonObject();
		root.addProperty("schema_version", "1.1.0");
		root.addProperty("description", "Runtime EntityType feature dataset for capturable mobs in Create: Soul Harvest, for refining the tier-guessing heuristic with modded mob data.");
		root.addProperty("generated_at", LocalDateTime.now().toString());

		JsonObject scope = new JsonObject();
		scope.addProperty("minecraft_version", SharedConstants.getCurrentVersion().getName());
		scope.addProperty("mod_id", SoulHarvestMod.MOD_ID);
		if (namespaceFilter != null && !namespaceFilter.isBlank()) {
			scope.addProperty("namespace_filter", namespaceFilter);
		} else {
			scope.add("namespace_filter", JsonNull.INSTANCE);
		}
		scope.addProperty("total_entities", entitiesArray.size());
		scope.addProperty("scan_complete", scanProgress.isComplete());
		scope.addProperty("remaining_scan", scanProgress.remaining());
		root.add("dataset_scope", scope);

		JsonObject summary = new JsonObject();
		JsonObject tierDist = new JsonObject();
		tierDist.addProperty("tier_1", tierCounts.getOrDefault(1, 0));
		tierDist.addProperty("tier_2", tierCounts.getOrDefault(2, 0));
		tierDist.addProperty("tier_3", tierCounts.getOrDefault(3, 0));
		summary.add("tier_distribution", tierDist);

		JsonObject killDist = new JsonObject();
		for (Map.Entry<String, Integer> k : killReqCounts.entrySet()) {
			killDist.addProperty(k.getKey(), k.getValue());
		}
		summary.add("kill_requirement_distribution", killDist);

		JsonObject catDist = new JsonObject();
		for (Map.Entry<String, Integer> c : categoryCounts.entrySet()) {
			catDist.addProperty(c.getKey(), c.getValue());
		}
		summary.add("category_distribution", catDist);

		JsonObject nsDist = new JsonObject();
		for (Map.Entry<String, Integer> n : namespaceCounts.entrySet()) {
			nsDist.addProperty(n.getKey(), n.getValue());
		}
		summary.add("namespace_distribution", nsDist);

		summary.addProperty("monster_subclass_count", monsterSubclassCount);
		summary.addProperty("fire_immune_count", fireImmuneCount);
		summary.addProperty("boss_count", bossCount);
		root.add("summary", summary);

		root.add("entities", entitiesArray);

		Path outputDir = getOutputDirectory(server);
		Files.createDirectories(outputDir);
		String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP_FORMAT);
		String prefix = (namespaceFilter != null && !namespaceFilter.isBlank())
				? "capturable_mobs_dataset_" + sanitizeFilename(namespaceFilter) + "_"
				: "capturable_mobs_dataset_";
		Path outputFile = outputDir.resolve(prefix + timestamp + ".json");

		try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
			GSON.toJson(root, writer);
		}

		return new DumpResult(outputFile, entitiesArray.size(), scanProgress.isComplete(), scanProgress.remaining());
	}

	//? forge {
	/*@SuppressWarnings({"deprecation", "unchecked"})
	*///?} else {
	@SuppressWarnings("unchecked")
	//?}
	private static JsonObject buildEntityJson(
			ResourceLocation entityId,
			EntityType<?> entityType,
			SoulData soulData,
			@Nullable ServerLevel level,
			EntityDataStats stats
	) {
		JsonObject obj = new JsonObject();
		obj.addProperty("id", entityId.toString());
		obj.addProperty("namespace", entityId.getNamespace());
		obj.addProperty("name", entityType.getDescription().getString());
		obj.addProperty("translation_key", entityType.getDescriptionId());
		obj.addProperty("assigned_tier", soulData.tier());
		obj.addProperty("tier_source", SoulDataManager.determineTierSource(entityType, entityId));
		obj.addProperty("kill_requirement", classifyKillRequirement(soulData.progressPerKill()));
		obj.addProperty("progress_per_kill", soulData.progressPerKill());
		obj.addProperty("xp", soulData.xp());
		obj.addProperty("has_spawn_egg", SpawnEggItem.byId(entityType) != null);

		SoulHeuristics.HeuristicOpinions opinions = SoulHeuristics.computeHeuristicOpinions(entityType, entityId, level);
		if (opinions != null) {
			JsonObject opObj = new JsonObject();
			opObj.addProperty("tier_1", opinions.t1());
			opObj.addProperty("tier_2", opinions.t2());
			opObj.addProperty("tier_3", opinions.t3());
			obj.add("heuristic_opinions", opObj);
		} else {
			obj.add("heuristic_opinions", JsonNull.INSTANCE);
		}

		// Create: Soul Harvest tags
		JsonObject cshTags = new JsonObject();
		String tierTag = entityType.is(ModTags.EntityTypes.T1_MOB) ? ModTags.EntityTypes.T1_MOB.location().toString()
				: entityType.is(ModTags.EntityTypes.T2_MOB) ? ModTags.EntityTypes.T2_MOB.location().toString()
				: entityType.is(ModTags.EntityTypes.T3_MOB) ? ModTags.EntityTypes.T3_MOB.location().toString()
				: null;
		if (tierTag != null) cshTags.addProperty("tier_tag", tierTag);
		else cshTags.add("tier_tag", JsonNull.INSTANCE);

		String killReqTag = entityType.is(ModTags.EntityTypes.REQUIRES_LOW) ? ModTags.EntityTypes.REQUIRES_LOW.location().toString()
				: entityType.is(ModTags.EntityTypes.REQUIRES_MEDIUM) ? ModTags.EntityTypes.REQUIRES_MEDIUM.location().toString()
				: entityType.is(ModTags.EntityTypes.REQUIRES_HIGH) ? ModTags.EntityTypes.REQUIRES_HIGH.location().toString()
				: null;
		if (killReqTag != null) cshTags.addProperty("kill_requirement_tag", killReqTag);
		else cshTags.add("kill_requirement_tag", JsonNull.INSTANCE);

		cshTags.addProperty("soul_can_be_captured", entityType.is(ModTags.EntityTypes.SOUL_CAN_BE_CAPTURED));
		cshTags.addProperty("soul_capture_forbidden", entityType.is(ModTags.EntityTypes.SOUL_CAPTURE_FORBIDDEN));
		cshTags.addProperty("soul_sampling_forbidden", entityType.is(ModTags.EntityTypes.SOUL_SAMPLING_FORBIDDEN));
		cshTags.addProperty("contagion_immune", entityType.is(ModTags.EntityTypes.CONTAGION_IMMUNE));
		cshTags.addProperty("biocide_immune", entityType.is(ModTags.EntityTypes.BIOCIDE_IMMUNE));
		obj.add("create_soul_harvest_tags", cshTags);

		// MobCategory
		MobCategory category = entityType.getCategory();
		JsonObject catObj = new JsonObject();
		catObj.addProperty("name", category.getName());
		catObj.addProperty("is_friendly", category.isFriendly());
		catObj.addProperty("is_persistent", category.isPersistent());
		catObj.addProperty("max_instances_per_chunk", category.getMaxInstancesPerChunk());
		catObj.addProperty("despawn_distance", category.getDespawnDistance());
		obj.add("mob_category", catObj);

		// Spawning and lifecycle
		JsonObject spawnObj = new JsonObject();
		spawnObj.addProperty("fire_immune", entityType.fireImmune());
		spawnObj.addProperty("can_summon", entityType.canSummon());
		spawnObj.addProperty("can_serialize", entityType.canSerialize());
		spawnObj.addProperty("can_spawn_far_from_player", entityType.canSpawnFarFromPlayer());
		obj.add("spawning_and_lifecycle", spawnObj);

		// Network sync
		JsonObject netObj = new JsonObject();
		netObj.addProperty("client_tracking_range", entityType.clientTrackingRange());
		netObj.addProperty("update_interval", entityType.updateInterval());
		netObj.addProperty("track_deltas", entityType.trackDeltas());
		obj.add("network_sync", netObj);

		// Instantiate once for class hierarchy, eye height, and base xp reward
		Float eyeHeight = null;
		Integer baseXpReward = null;
		JsonObject classInfoObj = new JsonObject();
		boolean isBossTag = entityType.is(Tags.EntityTypes.BOSSES);
		stats.isBoss = isBossTag;

		if (level != null) {
			Entity entity = null;
			try {
				entity = entityType.create(level);
				if (entity != null) {
					eyeHeight = entity.getEyeHeight();
					stats.isMonster = entity instanceof Monster;

					//? >= 1.21 {
					if (entity instanceof LivingEntity living) {
						baseXpReward = living.getExperienceReward(level, null);
					}
					//?} else {
					/*if (entity instanceof Mob mob) {
						baseXpReward = mob.getExperienceReward();
					}
					*///?}

					populateClassInfo(classInfoObj, entity, isBossTag);
				}
			} catch (Exception e) {
				SoulHarvestMod.LOGGER.debug("Failed to instantiate {} during mob data dump: {}", entityId, e.getMessage());
			} finally {
				if (entity != null) {
					entity.discard();
				}
			}
		}

		// Dimensions
		float width = entityType.getWidth();
		float height = entityType.getHeight();
		EntityDimensions dims = entityType.getDimensions();
		//? >= 1.21 {
		boolean fixedDimensions = dims.fixed();
		//?} else {
		/*boolean fixedDimensions = dims.fixed;
		*///?}
		JsonObject dimObj = new JsonObject();
		dimObj.addProperty("width", width);
		dimObj.addProperty("height", height);
		if (eyeHeight != null) {
			dimObj.addProperty("eye_height", eyeHeight);
			dimObj.addProperty("eye_height_ratio", height > 0 ? eyeHeight / height : 0.0f);
		} else {
			dimObj.add("eye_height", JsonNull.INSTANCE);
			dimObj.add("eye_height_ratio", JsonNull.INSTANCE);
		}
		dimObj.addProperty("volume", width * width * height);
		dimObj.addProperty("fixed_dimensions", fixedDimensions);
		obj.add("dimensions", dimObj);

		obj.add("class_info", classInfoObj);

		// Loot
		JsonObject lootObj = new JsonObject();
		//? >= 1.21 {
		ResourceKey<net.minecraft.world.level.storage.loot.LootTable> lootKey = entityType.getDefaultLootTable();
		if (lootKey != null) lootObj.addProperty("default_loot_table", lootKey.location().toString());
		else lootObj.add("default_loot_table", JsonNull.INSTANCE);
		//?} else {
		/*ResourceLocation lootId = entityType.getDefaultLootTable();
		if (lootId != null) lootObj.addProperty("default_loot_table", lootId.toString());
		else lootObj.add("default_loot_table", JsonNull.INSTANCE);
		*///?}
		if (baseXpReward != null) lootObj.addProperty("base_experience_reward", baseXpReward);
		else lootObj.add("base_experience_reward", JsonNull.INSTANCE);
		obj.add("loot", lootObj);

		// Default attributes
		JsonObject attrsObj = new JsonObject();
		if (DefaultAttributes.hasSupplier(entityType)) {
			AttributeSupplier supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) entityType);
			if (supplier != null) {
				addNamedAttribute(attrsObj, "max_health", supplier, Attributes.MAX_HEALTH);
				addNamedAttribute(attrsObj, "attack_damage", supplier, Attributes.ATTACK_DAMAGE);
				addNamedAttribute(attrsObj, "movement_speed", supplier, Attributes.MOVEMENT_SPEED);
				addNamedAttribute(attrsObj, "armor", supplier, Attributes.ARMOR);
				addNamedAttribute(attrsObj, "armor_toughness", supplier, Attributes.ARMOR_TOUGHNESS);
				addNamedAttribute(attrsObj, "knockback_resistance", supplier, Attributes.KNOCKBACK_RESISTANCE);
				addNamedAttribute(attrsObj, "follow_range", supplier, Attributes.FOLLOW_RANGE);
				addNamedAttribute(attrsObj, "attack_knockback", supplier, Attributes.ATTACK_KNOCKBACK);
				addNamedAttribute(attrsObj, "flying_speed", supplier, Attributes.FLYING_SPEED);
				addNamedAttribute(attrsObj, "spawn_reinforcements", supplier, Attributes.SPAWN_REINFORCEMENTS_CHANCE);

				JsonObject allAttrs = new JsonObject();
				//? >= 1.21 {
				for (Holder.Reference<Attribute> holder : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
					if (supplier.hasAttribute(holder)) {
						allAttrs.addProperty(holder.key().location().toString(), supplier.getBaseValue(holder));
					}
				}
				//?} else {
				/*for (Attribute attr : BuiltInRegistries.ATTRIBUTE) {
					if (supplier.hasAttribute(attr)) {
						ResourceLocation attrId = BuiltInRegistries.ATTRIBUTE.getKey(attr);
						if (attrId != null) {
							allAttrs.addProperty(attrId.toString(), supplier.getBaseValue(attr));
						}
					}
				}
				*///?}
				attrsObj.add("all_attributes", allAttrs);
			}
		}
		obj.add("default_attributes", attrsObj);

		// Entity tags grouped
		JsonArray vanillaTags = new JsonArray();
		JsonArray commonTags = new JsonArray();
		JsonArray otherTags = new JsonArray();
		entityType.builtInRegistryHolder().tags()
				.map(TagKey::location)
				.sorted(Comparator.comparing(ResourceLocation::toString))
				.forEach(tagLoc -> {
					String ns = tagLoc.getNamespace();
					if ("minecraft".equals(ns)) {
						vanillaTags.add(tagLoc.toString());
					} else if ("c".equals(ns) || "forge".equals(ns) || "neoforge".equals(ns)) {
						commonTags.add(tagLoc.toString());
					} else {
						otherTags.add(tagLoc.toString());
					}
				});
		obj.add("vanilla_tags", vanillaTags);
		obj.add("common_tags", commonTags);
		obj.add("other_tags", otherTags);

		return obj;
	}

	private static void populateClassInfo(JsonObject classInfoObj, Entity entity, boolean isBossTag) {
		Class<?> clazz = entity.getClass();
		classInfoObj.addProperty("class_name", clazz.getSimpleName());
		classInfoObj.addProperty("full_class_name", clazz.getName());

		JsonArray inheritanceChain = new JsonArray();
		Set<String> interfaces = new TreeSet<>();
		Class<?> current = clazz;
		while (current != null && current != Object.class) {
			inheritanceChain.add(current.getSimpleName());
			collectInterfaces(current, interfaces);
			current = current.getSuperclass();
		}
		classInfoObj.add("inheritance_chain", inheritanceChain);

		JsonArray interfacesArray = new JsonArray();
		for (String iface : interfaces) {
			interfacesArray.add(iface);
		}
		classInfoObj.add("implemented_interfaces", interfacesArray);

		classInfoObj.addProperty("is_living", entity instanceof LivingEntity);
		classInfoObj.addProperty("is_mob", entity instanceof Mob);
		classInfoObj.addProperty("is_monster", entity instanceof Monster);
		classInfoObj.addProperty("is_animal", entity instanceof Animal);
		classInfoObj.addProperty("is_pathfinder_mob", entity instanceof PathfinderMob);
		classInfoObj.addProperty("is_flying_mob", entity instanceof FlyingMob);
		classInfoObj.addProperty("is_ambient", entity instanceof AmbientCreature);
		classInfoObj.addProperty("is_water_animal", entity instanceof WaterAnimal);
		classInfoObj.addProperty("is_abstract_fish", entity instanceof AbstractFish);
		classInfoObj.addProperty("is_abstract_horse", entity instanceof AbstractHorse);
		classInfoObj.addProperty("is_raider", entity instanceof Raider);
		classInfoObj.addProperty("is_golem", entity instanceof AbstractGolem);
		classInfoObj.addProperty("is_ageable", entity instanceof AgeableMob);
		classInfoObj.addProperty("is_neutral_mob", entity instanceof NeutralMob);
		classInfoObj.addProperty("is_enemy", entity instanceof Enemy);
		classInfoObj.addProperty("is_boss", isBossTag);
	}

	private static void collectInterfaces(Class<?> clazz, Set<String> out) {
		for (Class<?> iface : clazz.getInterfaces()) {
			out.add(iface.getSimpleName());
			collectInterfaces(iface, out);
		}
	}

	//? >= 1.21 {
	private static void addNamedAttribute(JsonObject obj, String key, AttributeSupplier supplier, Holder<Attribute> attribute) {
		if (supplier.hasAttribute(attribute)) {
			obj.addProperty(key, supplier.getBaseValue(attribute));
		} else {
			obj.add(key, JsonNull.INSTANCE);
		}
	}
	//?} else {
	/*private static void addNamedAttribute(JsonObject obj, String key, AttributeSupplier supplier, Attribute attribute) {
		if (supplier.hasAttribute(attribute)) {
			obj.addProperty(key, supplier.getBaseValue(attribute));
		} else {
			obj.add(key, JsonNull.INSTANCE);
		}
	}
	*///?}

	private static String classifyKillRequirement(int progressPerKill) {
		if (progressPerKill >= 100) return "low";
		if (progressPerKill >= 10) return "medium";
		return "high";
	}

	private static String sanitizeFilename(String input) {
		return input.replaceAll("[^a-zA-Z0-9._-]", "_");
	}

	private static final class EntityDataStats {
		boolean isMonster;
		boolean isBoss;
	}
}
