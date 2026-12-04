package somdudewillson.create_soul_harvest.content.soul;

import org.jetbrains.annotations.Nullable;

import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.item.SpawnEggItem;
//? >= 1.21 {
import net.neoforged.neoforge.common.Tags;
//?} forge {
/*import net.minecraftforge.common.Tags;
*///?}
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.config.SoulHarvestConfig;

@SuppressWarnings("unused")
public class SoulHeuristics {
	public enum HeuristicMode { LINEAR, DECISION_TREE }

	public record HeuristicOpinions(float t1, float t2, float t3) {}

	@Nullable
	public static HeuristicOpinions computeHeuristicOpinions(EntityType<?> entityType, ResourceLocation entityId, @Nullable ServerLevel level) {
		return switch (SoulHarvestConfig.getTierHeuristicMode()) {
			case LINEAR -> computeBasicHeuristicOpinions(entityType, entityId, level);
			case DECISION_TREE -> computeAdvancedHeuristicOpinions(entityType, entityId, level);
		};
	}

	@SuppressWarnings("unchecked")
	@Nullable
	public static HeuristicOpinions computeBasicHeuristicOpinions(EntityType<?> entityType, ResourceLocation entityId, @Nullable ServerLevel level) {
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

	@SuppressWarnings("unchecked")
	@Nullable
	public static HeuristicOpinions computeAdvancedHeuristicOpinions(EntityType<?> entityType, ResourceLocation entityId, @Nullable ServerLevel level) {
		// --- Auto-calibrated GBDT Tier Heuristic ---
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
		int baseXp = 0;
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
					//? >= 1.21 {
					if (entity instanceof LivingEntity living) {
						baseXp = Math.max(0, living.getExperienceReward(level, null));
					}
					//?} else {
					/*if (entity instanceof net.minecraft.world.entity.Mob mob) {
						baseXp = Math.max(0, mob.getExperienceReward());
					}
					*///?}
				}
			} catch (Exception e) {
				SoulHarvestMod.LOGGER.debug("Failed to instantiate entity {} for tier heuristic: {}", entityId, e.getMessage());
			} finally {
				if (entity != null) {
					entity.discard();
				}
			}
		}

		MobCategory category = entityType.getCategory();
		boolean isFriendlyCategory = category.isFriendly();
		boolean isMonsterCategory = category == MobCategory.MONSTER;
		boolean isAmbientCategory = category == MobCategory.AMBIENT;
		boolean isWaterCategory = category == MobCategory.AXOLOTLS
				|| category == MobCategory.UNDERGROUND_WATER_CREATURE
				|| category == MobCategory.WATER_CREATURE
				|| category == MobCategory.WATER_AMBIENT;
		boolean isBoss = entityType.is(Tags.EntityTypes.BOSSES);
		boolean fireImmune = entityType.fireImmune();

		boolean hasAttackDamage = defaultAttributes.hasAttribute(Attributes.ATTACK_DAMAGE);
		double health = defaultAttributes.hasAttribute(Attributes.MAX_HEALTH)
				? defaultAttributes.getBaseValue(Attributes.MAX_HEALTH)
				: 0.0;
		double damage = hasAttackDamage
				? defaultAttributes.getBaseValue(Attributes.ATTACK_DAMAGE)
				: 0.0;
		double armor = defaultAttributes.hasAttribute(Attributes.ARMOR)
				? defaultAttributes.getBaseValue(Attributes.ARMOR)
				: 0.0;
		double knockbackResistance = defaultAttributes.hasAttribute(Attributes.KNOCKBACK_RESISTANCE)
				? defaultAttributes.getBaseValue(Attributes.KNOCKBACK_RESISTANCE)
				: 0.0;
		boolean hasArmor = armor > 0.0;
		boolean hasKnockbackResistance = knockbackResistance > 0.0;
		double volume = entityType.getWidth() * entityType.getWidth() * entityType.getHeight();

		float opinionT1 = 0.1495f;
		float opinionT2 = 0.5729f;
		float opinionT3 = -0.7224f;

		// opinionT1 boosted trees
		if (baseXp <= 4) {
			if (isFriendlyCategory) {
				opinionT1 += (damage <= 3.5) ? +0.3699f : +0.0360f;
			} else {
				opinionT1 += -0.2019f;
			}
		} else {
			if (volume <= 7.5063) {
				opinionT1 += -0.2019f;
			} else {
				opinionT1 += (isEnemy) ? -0.2019f : -0.0532f;
			}
		}
		if (baseXp <= 4) {
			if (isFriendlyCategory) {
				opinionT1 += (health <= 34.0) ? +0.2626f : +0.0523f;
			} else {
				opinionT1 += -0.1801f;
			}
		} else {
			if (volume <= 7.5063) {
				opinionT1 += (isAnimal) ? -0.1902f : -0.1806f;
			} else {
				opinionT1 += (damage <= 7.5) ? -0.0165f : -0.1893f;
			}
		}
		if (baseXp <= 4) {
			if (isFriendlyCategory) {
				opinionT1 += (health <= 34.0) ? +0.2117f : +0.0349f;
			} else {
				opinionT1 += -0.1663f;
			}
		} else {
			if (armor <= 2.5) {
				opinionT1 += (isAnimal) ? -0.0358f : -0.1686f;
			} else {
				opinionT1 += (isAnimal) ? -0.1817f : -0.1673f;
			}
		}
		if (baseXp <= 4) {
			if (isMonsterCategory) {
				opinionT1 += -0.1572f;
			} else {
				opinionT1 += (health <= 34.0) ? +0.1805f : +0.0210f;
			}
		} else {
			if (volume <= 109.76) {
				opinionT1 += (volume <= 7.5063) ? -0.1611f : -0.0909f;
			} else {
				opinionT1 += -0.1750f;
			}
		}
		if (baseXp <= 4) {
			if (isFriendlyCategory) {
				opinionT1 += (volume <= 2.3177) ? +0.1703f : +0.0331f;
			} else {
				opinionT1 += -0.1510f;
			}
		} else {
			if (volume <= 7.8913) {
				opinionT1 += (volume <= 4.832) ? -0.1555f : +0.0630f;
			} else {
				opinionT1 += (volume <= 109.76) ? -0.1589f : -0.1663f;
			}
		}
		if (baseXp <= 4) {
			if (isFriendlyCategory) {
				opinionT1 += (health <= 34.0) ? +0.1471f : -0.0036f;
			} else {
				opinionT1 += -0.1467f;
			}
		} else {
			if (armor <= 2.5) {
				opinionT1 += (isAnimal) ? +0.0186f : -0.1501f;
			} else {
				opinionT1 += (isEnemy) ? -0.1500f : -0.1634f;
			}
		}
		if (baseXp <= 4) {
			if (volume <= 2.3177) {
				opinionT1 += (isMonster) ? -0.1436f : +0.1455f;
			} else {
				opinionT1 += (hasAttackDamage) ? -0.0932f : +0.1638f;
			}
		} else {
			if (armor <= 2.5) {
				opinionT1 += (isAnimal) ? +0.0268f : -0.1470f;
			} else {
				opinionT1 += (isEnemy) ? -0.1465f : -0.1595f;
			}
		}
		if (baseXp <= 2) {
			if (volume <= 3.3663) {
				opinionT1 += (damage <= 2.5) ? +0.1458f : +0.1934f;
			} else {
				opinionT1 += -0.0765f;
			}
		} else {
			if (health <= 6.0) {
				opinionT1 += +0.1546f;
			} else {
				opinionT1 += (volume <= 0.1765) ? -0.4033f : -0.0870f;
			}
		}
		// opinionT2 boosted trees
		if (isMonsterCategory) {
			if (health <= 70.0) {
				opinionT2 += (baseXp <= 9) ? +0.2479f : +0.1600f;
			} else {
				opinionT2 += (health <= 125.0) ? -0.0099f : -0.2769f;
			}
		} else {
			if (damage <= 3.5) {
				opinionT2 += (volume <= 3.3663) ? -0.2670f : -0.1701f;
			} else {
				opinionT2 += (volume <= 26.1005) ? +0.1088f : -0.1701f;
			}
		}
		if (isFriendlyCategory) {
			if (damage <= 3.5) {
				opinionT2 += (volume <= 3.3663) ? -0.2121f : -0.1176f;
			} else {
				opinionT2 += (volume <= 26.1005) ? +0.0905f : -0.1274f;
			}
		} else {
			if (health <= 70.0) {
				opinionT2 += (health <= 47.5) ? +0.2002f : +0.0808f;
			} else {
				opinionT2 += (health <= 125.0) ? -0.0308f : -0.2190f;
			}
		}
		if (isMonsterCategory) {
			if (health <= 70.0) {
				opinionT2 += (health <= 39.0) ? +0.1813f : +0.1083f;
			} else {
				opinionT2 += (volume <= 19.9328) ? -0.0522f : -0.2154f;
			}
		} else {
			if (damage <= 3.5) {
				opinionT2 += (volume <= 3.3663) ? -0.1832f : -0.0854f;
			} else {
				opinionT2 += (hasArmor) ? +0.1362f : -0.0329f;
			}
		}
		if (isMonsterCategory) {
			if (volume <= 15.4375) {
				opinionT2 += (health <= 47.5) ? +0.1659f : -0.0110f;
			} else {
				opinionT2 += -0.1810f;
			}
		} else {
			if (damage <= 3.5) {
				opinionT2 += (volume <= 0.1453) ? -0.0811f : -0.1663f;
			} else {
				opinionT2 += (volume <= 26.1005) ? +0.0744f : -0.0999f;
			}
		}
		if (isMonsterCategory) {
			if (baseXp <= 25) {
				opinionT2 += (health <= 47.5) ? +0.1535f : -0.0317f;
			} else {
				opinionT2 += -0.2179f;
			}
		} else {
			if (damage <= 3.5) {
				opinionT2 += (baseXp <= 4) ? -0.1338f : -0.1893f;
			} else {
				opinionT2 += (armor <= 1.0) ? -0.0192f : +0.1189f;
			}
		}
		if (isFriendlyCategory) {
			if (damage <= 3.5) {
				opinionT2 += (armor <= 2.0) ? -0.1219f : -0.1845f;
			} else {
				opinionT2 += (damage <= 9.5) ? +0.0891f : -0.0298f;
			}
		} else {
			if (volume <= 15.4375) {
				opinionT2 += (health <= 47.5) ? +0.1432f : -0.0127f;
			} else {
				opinionT2 += -0.1470f;
			}
		}
		if (isMonsterCategory) {
			if (baseXp <= 25) {
				opinionT2 += (health <= 47.5) ? +0.1356f : -0.0313f;
			} else {
				opinionT2 += -0.1871f;
			}
		} else {
			if (health <= 22.0) {
				opinionT2 += (hasAttackDamage) ? -0.1680f : -0.0915f;
			} else {
				opinionT2 += (damage <= 0.5) ? -0.1658f : +0.0630f;
			}
		}
		if (isMonsterCategory) {
			if (health <= 47.5) {
				opinionT2 += (baseXp <= 9) ? +0.1491f : -0.0341f;
			} else {
				opinionT2 += (baseXp <= 6) ? -0.2541f : +0.0338f;
			}
		} else {
			if (hasKnockbackResistance) {
				opinionT2 += +0.1117f;
			} else {
				opinionT2 += (baseXp <= 1) ? -0.1694f : -0.0365f;
			}
		}
		// opinionT3 boosted trees
		if (health <= 130.0) {
			if (baseXp <= 9) {
				opinionT3 += (armor <= 1.5) ? -0.1448f : +0.0350f;
			} else {
				opinionT3 += (damage <= 3.5) ? +0.5743f : -0.0186f;
			}
		} else {
			opinionT3 += (isAnimal) ? +0.3919f : +0.9391f;
		}
		if (health <= 70.0) {
			if (armor <= 2.5) {
				opinionT3 += (damage <= 7.5) ? -0.1307f : +0.1503f;
			} else {
				opinionT3 += (damage <= 1.5) ? +0.5392f : -0.0934f;
			}
		} else {
			if (isEnemy) {
				opinionT3 += (knockbackResistance <= 0.675) ? +0.4847f : +0.3435f;
			} else {
				opinionT3 += (health <= 130.0) ? -0.1533f : +0.2579f;
			}
		}
		if (health <= 70.0) {
			if (armor <= 1.5) {
				opinionT3 += (baseXp <= 9) ? -0.1480f : +0.0578f;
			} else {
				opinionT3 += (damage <= 1.5) ? +0.3816f : -0.1044f;
			}
		} else {
			if (isEnemy) {
				opinionT3 += (knockbackResistance <= 0.3) ? +0.3452f : +0.2357f;
			} else {
				opinionT3 += (health <= 130.0) ? -0.1509f : +0.1861f;
			}
		}
		if (baseXp <= 25) {
			if (health <= 200.0) {
				opinionT3 += (volume <= 28.5688) ? -0.0751f : +0.1866f;
			} else {
				opinionT3 += +0.2473f;
			}
		} else {
			opinionT3 += (damage <= 9.0) ? +0.1274f : +0.3529f;
		}
		if (baseXp <= 25) {
			if (health <= 200.0) {
				opinionT3 += (baseXp <= 4) ? -0.1456f : +0.0041f;
			} else {
				opinionT3 += +0.2172f;
			}
		} else {
			opinionT3 += (damage <= 9.0) ? +0.0983f : +0.2867f;
		}
		if (damage <= 24.0) {
			if (health <= 130.0) {
				opinionT3 += (armor <= 0.5) ? -0.1076f : +0.0530f;
			} else {
				opinionT3 += (isEnemy) ? +0.1831f : +0.0394f;
			}
		} else {
			opinionT3 += +0.2977f;
		}
		if (damage <= 24.0) {
			if (health <= 130.0) {
				opinionT3 += (volume <= 0.749) ? +0.0246f : -0.1079f;
			} else {
				opinionT3 += (knockbackResistance <= 0.75) ? +0.1840f : +0.0539f;
			}
		} else {
			opinionT3 += +0.2464f;
		}
		if (damage <= 24.0) {
			if (health <= 70.0) {
				opinionT3 += (volume <= 0.749) ? +0.0265f : -0.1421f;
			} else {
				opinionT3 += (isAnimal) ? -0.1118f : +0.1532f;
			}
		} else {
			opinionT3 += +0.2159f;
		}
		// ---

		return new HeuristicOpinions(opinionT1, opinionT2, opinionT3);
	}
}
