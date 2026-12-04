package somdudewillson.create_soul_harvest.content.soul;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.storage.loot.LootParams;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.config.SoulHarvestConfig;
import somdudewillson.create_soul_harvest.content.event.SoulHarvestDataEvents;
import somdudewillson.create_soul_harvest.content.recipe.RecipeSoulTracker;
import somdudewillson.create_soul_harvest.content.recipe.grinding.MobGrindingDynamicData;
import somdudewillson.create_soul_harvest.content.soul.sampling.DropSamplingPass;
import somdudewillson.create_soul_harvest.content.soul.sampling.PlayerKillDropSamplingPass;
import somdudewillson.create_soul_harvest.content.soul.sampling.StandardDropSamplingPass;

//? >= 1.21 {
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.Tags;
//?} forge {
/*import net.minecraftforge.common.Tags;
*///?}

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Sets;

import static somdudewillson.create_soul_harvest.registry.ModTags.EntityTypes.*;

public class SoulDataManager {
	private static final int[] SLIME_SAMPLE_SIZES = {1, 2, 3, 4};
	private static final SoulDropCache DROP_CACHE = new SoulDropCache();
	private static final List<DropSamplingPass> SAMPLING_PASSES = new ArrayList<>(List.of(
			new StandardDropSamplingPass(),
			new PlayerKillDropSamplingPass()
	));

	public static void registerSamplingPass(DropSamplingPass pass) {
		SAMPLING_PASSES.add(pass);
	}

	private static Map<ResourceLocation, SoulData> rawFullData = Collections.emptyMap();
	private static Map<ResourceLocation, List<PartialSoulData>> rawPartialData = Collections.emptyMap();
	private static Map<ResourceLocation, SoulDropCache.CachedSoulData> rawFallbackData = Collections.emptyMap();

	private static volatile boolean rawDataLoaded = false;
	private static volatile int dataVersion = 0;
	private static volatile boolean samplingChanged = false;

	private static final Map<ResourceLocation, SoulData> resolvedData = new ConcurrentHashMap<>();
	private static final Queue<ResourceLocation> pendingSamplingQueue = new ConcurrentLinkedQueue<>();
	private static volatile int totalBatchQueued = 0;

	public static boolean isLoaded() {
		return rawDataLoaded;
	}

	public static boolean hasSoulData() {
		return !resolvedData.isEmpty();
	}

	public static int getDataVersion() {
		return dataVersion;
	}

	public static synchronized void setRawData(
			Map<ResourceLocation, SoulData> full,
			Map<ResourceLocation, List<PartialSoulData>> partial,
			Map<ResourceLocation, SoulDropCache.CachedSoulData> fallback
	) {
		rawFullData = full != null ? full : Collections.emptyMap();
		rawPartialData = partial != null ? partial : Collections.emptyMap();
		rawFallbackData = fallback != null ? fallback : Collections.emptyMap();
		rawDataLoaded = true;
	}

	public static synchronized void setRawData(
			Map<ResourceLocation, SoulData> full,
			Map<ResourceLocation, List<PartialSoulData>> partial
	) {
		setRawData(full, partial, Collections.emptyMap());
	}

	public static boolean queueForSampling(ResourceLocation entityId) {
		if (entityId == null) return false;
		if (!pendingSamplingQueue.contains(entityId)) {
			pendingSamplingQueue.add(entityId);
			return true;
		}
		return false;
	}

	public record HeuristicOpinions(float t1, float t2, float t3) {}

	public static String determineTierSource(EntityType<?> entityType, ResourceLocation entityId) {
		if (rawFullData.containsKey(entityId)) {
			return "full_data";
		}
		List<PartialSoulData> partials = rawPartialData.get(entityId);
		if (partials != null) {
			for (PartialSoulData p : partials) {
				if (p.tier().isPresent()) {
					return "partial_data";
				}
			}
		}
		if (entityType.is(T1_MOB) || entityType.is(T2_MOB) || entityType.is(T3_MOB)) {
			return "tag";
		}
		return "heuristic";
	}

	public static int determineTier(EntityType<?> entityType, ResourceLocation entityId, @Nullable ServerLevel level) {
		List<PartialSoulData> partials = rawPartialData.get(entityId);
		if (partials != null) {
			for (PartialSoulData p : partials) {
				if (p.tier().isPresent()) {
					return p.tier().getAsInt();
				}
			}
		}

		if (entityType.is(T1_MOB)) {
			return 1;
		} else if (entityType.is(T2_MOB)) {
			return 2;
		} else if (entityType.is(T3_MOB)) {
			return 3;
		}

		HeuristicOpinions opinions = computeHeuristicOpinions(entityType, entityId, level);
		if (opinions == null) {
			return 0;
		}

		float maxOpinion = Math.max(opinions.t1(), Math.max(opinions.t2(), opinions.t3()));
		if (maxOpinion == opinions.t3() && opinions.t3() > 0.0f) return 3;
		if (maxOpinion == opinions.t2() && opinions.t2() > 0.0f) return 2;
		if (maxOpinion == opinions.t1() && opinions.t1() > 0.0f) return 1;

		return 0;
	}

	@SuppressWarnings("unchecked")
	@Nullable
	public static HeuristicOpinions computeHeuristicOpinions(EntityType<?> entityType, ResourceLocation entityId, @Nullable ServerLevel level) {
		// --- Heuristic time! Values calibrated from vanilla mob properties.
		if (entityType == EntityType.PLAYER) return null;
		if (!DefaultAttributes.hasSupplier(entityType)) return null;
		AttributeSupplier defaultAttributes = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) entityType);
		if (defaultAttributes == null) return null;

		if (SoulHarvestConfig.SCANNING_HAS_EGG_ONLY.get() && SpawnEggItem.byId(entityType) == null) {
			return null;
		}

		boolean isMonster = false;
		boolean isAnimal = false;
		boolean isEnemy = false;
		if (level != null) {
			Entity entity = null;
			try {
				entity = entityType.create(level);
				if (entity != null) {
					if (!(entity instanceof LivingEntity)) {
						return null;
					}
					isMonster = entity instanceof Monster;
					isAnimal = entity instanceof Animal;
					isEnemy = entity instanceof Enemy;
				}
			} catch (Exception e) {
				SoulHarvestMod.LOGGER.debug("Failed to instantiate entity {} for tier heuristic: {}", entityId, e.getMessage());
			} finally {
				if (entity != null) {
					entity.discard();
				}
			}
		}

		double health = defaultAttributes.hasAttribute(Attributes.MAX_HEALTH)
				? defaultAttributes.getBaseValue(Attributes.MAX_HEALTH)
				: 0.0;
		double damage = defaultAttributes.hasAttribute(Attributes.ATTACK_DAMAGE)
				? defaultAttributes.getBaseValue(Attributes.ATTACK_DAMAGE)
				: 0.0;

		float opinionT1 = 1.431f;
		float opinionT2 = -0.112f;
		float opinionT3 = -1.724f;
		if (entityType.getCategory().isFriendly()) { opinionT1 += +1.717f; opinionT2 += -0.672f; opinionT3 += -1.036f; }
		if (entityType.getCategory() == MobCategory.MONSTER) { opinionT1 += -1.694f; opinionT2 += +0.522f; }
		if (entityType.getCategory() == MobCategory.AXOLOTLS || entityType.getCategory() == MobCategory.UNDERGROUND_WATER_CREATURE || entityType.getCategory() == MobCategory.WATER_CREATURE || entityType.getCategory() == MobCategory.WATER_AMBIENT) { opinionT2 += -0.013f; }
		if (isMonster) { opinionT1 += -0.086f; opinionT3 += +0.016f; }
		if (isAnimal) { opinionT1 += +0.813f; }
		if (isEnemy) { opinionT1 += -1.403f; opinionT2 += +0.379f; }
		if (entityType.is(Tags.EntityTypes.BOSSES)) { opinionT2 += -1.873f; opinionT3 += +1.542f; }
		if (entityType.fireImmune()) { opinionT1 += -0.011f; }
		if (defaultAttributes.hasAttribute(Attributes.ATTACK_DAMAGE)) { opinionT1 += -0.513f; opinionT2 += +0.409f; }
		if (defaultAttributes.hasAttribute(Attributes.KNOCKBACK_RESISTANCE) && defaultAttributes.getBaseValue(Attributes.KNOCKBACK_RESISTANCE) > 0) { opinionT2 += +0.879f; }
		if (health >= 15.0) { opinionT1 += -0.248f; }
		if (health >= 20.0) { opinionT1 += -0.465f; }
		if (health >= 50.0) { opinionT3 += +1.365f; }
		if (health >= 100.0) { opinionT1 += -0.014f; opinionT3 += +0.428f; }
		if (damage >= 5.0) { opinionT1 += -1.652f; opinionT2 += +0.485f; }
		if (damage >= 20.0) { opinionT2 += -1.167f; opinionT3 += +0.989f; }
		if ((entityType.getWidth() * entityType.getWidth() * entityType.getHeight()) >= 1.5f) { opinionT1 += -0.283f; }
		// ---

		return new HeuristicOpinions(opinionT1, opinionT2, opinionT3);
	}

	public static int determineProgressPerKill(EntityType<?> entityType, ResourceLocation entityId, int tier) {
		List<PartialSoulData> partials = rawPartialData.get(entityId);
		if (partials != null) {
			for (PartialSoulData p : partials) {
				if (p.progressPerKill().isPresent()) {
					return p.progressPerKill().getAsInt();
				}
			}
		}

		if (entityType.is(REQUIRES_LOW)) {
			return 100;
		} else if (entityType.is(REQUIRES_MEDIUM)) {
			return 10;
		} else if (entityType.is(REQUIRES_HIGH)) {
			return 4;
		}

		return switch (tier) {
			case 1 -> 10;
			case 2 -> 4;
			case 3 -> 100;
			default -> 10;
		};
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	@Nullable
	public static SoulData loadEntityData(EntityType<?> entityType, @Nullable RegistryAccess registryAccess, boolean queueForSampling, @Nullable ServerLevel level) {
		ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
		if (entityId == null) return null;

		SoulData soulData;
		boolean wasFullData = false;
		boolean queuedForSampling = false;

		if (rawFullData.containsKey(entityId)) {
			SoulData full = rawFullData.get(entityId);
			soulData = new SoulData(full.tier(), full.progressPerKill(), full.xp(), full.pools().values());
			wasFullData = true;
		} else {
			int tier = determineTier(entityType, entityId, level);
			if (tier <= 0) {
				return null;
			}

			int progress = determineProgressPerKill(entityType, entityId, tier);

			List<SoulDropPool> pools;
			int xp = 0;
			List<PartialSoulData> partials = rawPartialData.get(entityId);
			if (partials != null) {
				for (PartialSoulData p : partials) {
					if (p.xp().isPresent()) {
						xp = p.xp().getAsInt();
						break;
					}
				}
			}

			if (DROP_CACHE.contains(entityId)) {
				SoulDropCache.CachedSoulData cached = DROP_CACHE.get(entityId);
				pools = cached != null ? cached.pools() : Collections.emptyList();
				if (xp <= 0 && cached != null) {
					xp = cached.xp();
				}
			} else if (rawFallbackData.containsKey(entityId)) {
				SoulDropCache.CachedSoulData fallback = rawFallbackData.get(entityId);
				pools = new ArrayList<>(fallback.pools());
				if (xp <= 0) {
					xp = fallback.xp();
				}
				if (queueForSampling) {
					queueForSampling(entityId);
					queuedForSampling = true;
				}
			} else {
				pools = Collections.emptyList();
				if (queueForSampling) {
					queueForSampling(entityId);
					queuedForSampling = true;
				}
			}

			soulData = new SoulData(tier, progress, xp, pools);
		}

		if (rawPartialData.containsKey(entityId)) {
			for (PartialSoulData partial : rawPartialData.get(entityId)) {
				if (!wasFullData) {
					if (partial.tier().isPresent()) {
						soulData.tier(partial.tier().getAsInt());
					}
					if (partial.progressPerKill().isPresent()) {
						soulData.progressPerKill(partial.progressPerKill().getAsInt());
					}
					if (partial.xp().isPresent()) {
						soulData.xp(partial.xp().getAsInt());
					}
				}
				for (SoulDropPool partialPool : partial.pools()) {
					soulData.mergePool(partialPool);
				}
			}
		}

		if (!queuedForSampling 
				&& soulData.xp() <= 0 
				&& !soulData.hasLootTokenDrops(registryAccess) 
				&& !soulData.hasDrops(registryAccess, true)
				&& !RecipeSoulTracker.isSoulUsedInRecipes(entityId)) {
				return null;
		}

		return soulData;
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	public static synchronized boolean recalculate(@Nullable MinecraftServer server) {
		if (!rawDataLoaded) {
			return false;
		}
		boolean changed = false;

		RegistryAccess nullableRegistryAccess = null;
		ServerLevel overworld = null;
		if (server != null) {
			DROP_CACHE.load(server);
			nullableRegistryAccess = server.registryAccess();
			overworld = server.overworld();
		}
		pendingSamplingQueue.clear();

		Map<ResourceLocation, SoulData> newResolved = new ConcurrentHashMap<>();

		for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
			if (entityType.is(SOUL_CAPTURE_FORBIDDEN)) continue;
			ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
			if (entityId == null) continue;

			try {
				SoulData soulData = loadEntityData(entityType, nullableRegistryAccess, true, overworld);
				if (soulData != null) {
					changed |= !soulData.equals(resolvedData.get(entityId));
					newResolved.put(entityId, soulData);
				}
			} catch (Exception e) {
				SoulHarvestMod.LOGGER.warn("Failed to resolve soul data for entity {}: {}", entityId, e.getMessage());
			}
		}
		
		changed |= resolvedData.size() != newResolved.size();
		changed |= resolvedData.size() != Sets.intersection(resolvedData.keySet(), newResolved.keySet()).size();

		if (changed) {
			resolvedData.clear();
			resolvedData.putAll(newResolved);
			dataVersion++;
			MobGrindingDynamicData.invalidateCache();
			totalBatchQueued = pendingSamplingQueue.size();

			SoulHarvestMod.LOGGER.info("Resolved soul data for {} entities ({} queued for background drop computation)",
					resolvedData.size(), pendingSamplingQueue.size());
			return true;
		} else {
			totalBatchQueued = Math.max(totalBatchQueued, pendingSamplingQueue.size());
			return false;
		}
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	public static void tick(MinecraftServer server) {
		if (server == null || pendingSamplingQueue.isEmpty()) {
			return;
		}

		ResourceLocation entityId = pendingSamplingQueue.poll();
		if (entityId == null) {
			return;
		}

		EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(entityId);
		if (entityType == null) {
			return;
		}

		SoulDropCache.CachedSoulData sampled = sampleEntityData(server, entityType);
		DROP_CACHE.put(entityId, sampled.xp(), sampled.pools(), server);

		SoulData current = resolvedData.get(entityId);
		if (current != null) {
			if (current.xp() <= 0 && sampled.xp() > 0) {
				current.xp(sampled.xp());
				samplingChanged = true;
			}
			for (SoulDropPool pool : sampled.pools()) {
				SoulDropPool existing = current.pools().get(pool.name());
				int prevSize = existing != null ? existing.entries().size() : 0;
				current.mergePool(pool);
				SoulDropPool updated = current.pools().get(pool.name());
				int newSize = updated != null ? updated.entries().size() : 0;
				if (newSize != prevSize) {
					samplingChanged = true;
				}
			}
		}

		if (pendingSamplingQueue.isEmpty()) {
			if (samplingChanged) {
				dataVersion++;
				MobGrindingDynamicData.invalidateCache();
				MobGrindingDynamicData.updateRecipeManager(server);
				MobGrindingDynamicData.updateLootTables(server);
				SoulHarvestDataEvents.onSoulDataUpdated();
				samplingChanged = false;
			}
		}
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	private static SoulDropCache.CachedSoulData sampleEntityData(MinecraftServer server, EntityType<?> entityType) {
		ServerLevel level = server.overworld();
		if (level == null || entityType.is(SOUL_SAMPLING_FORBIDDEN)) {
			return new SoulDropCache.CachedSoulData(0, Collections.emptyList());
		}

		try {
			//? >= 1.21 {
			ResourceKey<net.minecraft.world.level.storage.loot.LootTable> lootTableKey = entityType.getDefaultLootTable();
			if (lootTableKey == null) {
				return new SoulDropCache.CachedSoulData(0, Collections.emptyList());
			}
			net.minecraft.world.level.storage.loot.LootTable lootTable = server.reloadableRegistries().getLootTable(lootTableKey);
			//?} else {
			/*ResourceLocation lootTableId = entityType.getDefaultLootTable();
			if (lootTableId == null) {
				return new SoulDropCache.CachedSoulData(0, Collections.emptyList());
			}
			net.minecraft.world.level.storage.loot.LootTable lootTable = server.getLootData().getLootTable(lootTableId);
			*///?}

			Entity entity = entityType.create(level);
			if (entity == null) {
				return new SoulDropCache.CachedSoulData(0, Collections.emptyList());
			}

			boolean isSlime = entity instanceof Slime;

			int xp = 0;
			try {
				if (isSlime) {
					Slime slime = (Slime) entity;
					for (int size : SLIME_SAMPLE_SIZES) {
						slime.setSize(size, true);
						int sizeXp = 0;
						//? >= 1.21 {
						sizeXp = slime.getExperienceReward(level, null);
						//?} else {
						/*sizeXp = slime.getExperienceReward();
						*///?}
						xp = Math.max(xp, sizeXp);
					}
				} else {
					//? >= 1.21 {
					if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
						xp = living.getExperienceReward(level, null);
					}
					//?} else {
					/*if (entity instanceof net.minecraft.world.entity.Mob mob) {
						xp = mob.getExperienceReward();
					}
					*///?}
				}
			} catch (Exception e) {
				SoulHarvestMod.LOGGER.debug("Failed to calculate experience reward for {}: {}",
						BuiltInRegistries.ENTITY_TYPE.getKey(entityType), e.getMessage());
			}
			xp = Math.max(0, xp);

			if (lootTable == null || lootTable == net.minecraft.world.level.storage.loot.LootTable.EMPTY) {
				entity.discard();
				return new SoulDropCache.CachedSoulData(xp, Collections.emptyList());
			}

			Map<ResourceLocation, SoulDropEntry> resolvedEntries = new LinkedHashMap<>();

			for (DropSamplingPass pass : SAMPLING_PASSES) {
				try {
					Map<ResourceLocation, DropStats> passStats = new HashMap<>();
					int totalRolls = pass.rolls();

					if (isSlime) {
						Slime slime = (Slime) entity;
						for (int size : SLIME_SAMPLE_SIZES) {
							slime.setSize(size, true);
							LootParams params = pass.createLootParams(level, entity);
							Map<ResourceLocation, DropStats> sizeStats = new HashMap<>();

							for (int i = 0; i < totalRolls; i++) {
								List<ItemStack> drops = lootTable.getRandomItems(params);
								for (ItemStack stack : drops) {
									if (stack.isEmpty()) continue;
									ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
									sizeStats.computeIfAbsent(itemId, k -> new DropStats()).record(stack.getCount());
								}
							}

							mergeDropStats(passStats, sizeStats);
						}
					} else {
						LootParams params = pass.createLootParams(level, entity);
						for (int i = 0; i < totalRolls; i++) {
							List<ItemStack> drops = lootTable.getRandomItems(params);
							for (ItemStack stack : drops) {
								if (stack.isEmpty()) continue;
								ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
								passStats.computeIfAbsent(itemId, k -> new DropStats()).record(stack.getCount());
							}
						}
					}

					for (Map.Entry<ResourceLocation, DropStats> entry : passStats.entrySet()) {
						ResourceLocation itemId = entry.getKey();
						DropStats stats = entry.getValue();
						if (!resolvedEntries.containsKey(itemId)) {
							resolvedEntries.put(itemId, new SoulDropEntry(
									itemId,
									stats.occurrences,
									stats.minCount,
									stats.maxCount,
									pass.restriction()
							));
						}
					}
				} catch (Exception e) {
					SoulHarvestMod.LOGGER.debug("Failed sampling pass '{}' for {}: {}",
							pass.name(), BuiltInRegistries.ENTITY_TYPE.getKey(entityType), e.getMessage());
				}
			}

			entity.discard();

			List<SoulDropEntry> entries = new ArrayList<>(resolvedEntries.values());
			List<SoulDropPool> pools = entries.isEmpty()
					? Collections.emptyList()
					: List.of(new SoulDropPool("main", 1, entries));

			return new SoulDropCache.CachedSoulData(xp, pools);
		} catch (Exception e) {
			SoulHarvestMod.LOGGER.debug("Failed to simulate loot table for {}: {}",
					BuiltInRegistries.ENTITY_TYPE.getKey(entityType), e.getMessage());
			return new SoulDropCache.CachedSoulData(0, Collections.emptyList());
		}
	}

	public static synchronized int flushDropCache(MinecraftServer server) {
		DROP_CACHE.clear(server);
		recalculate(server);
		return pendingSamplingQueue.size();
	}

	//? forge {
	/*@SuppressWarnings("deprecation")
	*///?}
	public static SoulData get(EntityType<?> type) {
		if (type == null) return null;
		ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		return get(id);
	}

	public static SoulData get(ResourceLocation id) {
		if (id == null) return null;
		return resolvedData.get(id);
	}

	public static boolean canCapture(EntityType<?> type) {
		return get(type) != null;
	}

	public static Map<ResourceLocation, SoulData> getAllResolvedData() {
		return Collections.unmodifiableMap(resolvedData);
	}

	public static Map<ResourceLocation, SoulData> getKnownSoulData() {
		return Collections.unmodifiableMap(resolvedData);
	}

	public static void clear() {
		resolvedData.clear();
		pendingSamplingQueue.clear();
		totalBatchQueued = 0;
		rawDataLoaded = false;
		samplingChanged = false;
		dataVersion = 0;
	}

	public record ScanProgress(int remaining, int totalBatch, int cachedCount, int resolvedCount) {
		public int completed() {
			return Math.max(0, totalBatch - remaining);
		}

		public boolean isComplete() {
			return remaining == 0;
		}

		public double percentage() {
			if (totalBatch <= 0) return 100.0;
			return (completed() * 100.0) / totalBatch;
		}
	}

	public static ScanProgress getScanProgress() {
		int remaining = pendingSamplingQueue.size();
		int total = Math.max(totalBatchQueued, remaining);
		return new ScanProgress(remaining, total, DROP_CACHE.size(), resolvedData.size());
	}

	static void mergeDropStats(Map<ResourceLocation, DropStats> target, Map<ResourceLocation, DropStats> incoming) {
		for (Map.Entry<ResourceLocation, DropStats> entry : incoming.entrySet()) {
			target.compute(entry.getKey(), (key, existing) -> {
				if (existing == null) {
					return new DropStats(entry.getValue().occurrences, entry.getValue().minCount, entry.getValue().maxCount);
				}
				existing.occurrences = Math.max(existing.occurrences, entry.getValue().occurrences);
				existing.minCount = Math.min(existing.minCount, entry.getValue().minCount);
				existing.maxCount = Math.max(existing.maxCount, entry.getValue().maxCount);
				return existing;
			});
		}
	}

	static class DropStats {
		int occurrences = 0;
		int minCount = Integer.MAX_VALUE;
		int maxCount = 0;

		DropStats() {}

		DropStats(int occurrences, int minCount, int maxCount) {
			this.occurrences = occurrences;
			this.minCount = minCount;
			this.maxCount = maxCount;
		}

		void record(int count) {
			occurrences++;
			if (count < minCount) minCount = count;
			if (count > maxCount) maxCount = count;
		}
	}
}
