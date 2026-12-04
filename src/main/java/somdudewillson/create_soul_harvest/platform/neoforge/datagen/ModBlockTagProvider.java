package somdudewillson.create_soul_harvest.platform.neoforge.datagen;

//? neoforge {

import com.simibubi.create.AllTags;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.AllBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.registry.ModBlocks;
import somdudewillson.create_soul_harvest.registry.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

	public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
		super(output, lookupProvider, SoulHarvestMod.MOD_ID, existingFileHelper);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		// Soul Bud and growth tags
		tag(ModTags.Blocks.SOUL_BUD_GROWTH_BLOCKS)
				.add(Blocks.SPAWNER);

		tag(ModTags.Blocks.FAN_PROCESSING_CATALYSTS_SOUL_INFUSION)
				.add(ModBlocks.SOUL_CLUSTER.get());

		tag(ModTags.Blocks.SOUL_BUD_BLOCKS)
				.add(ModBlocks.SOUL_BUD_SMALL.get())
				.add(ModBlocks.SOUL_BUD_MEDIUM.get())
				.add(ModBlocks.SOUL_BUD_LARGE.get())
				.add(ModBlocks.SOUL_CLUSTER.get());

		tag(ModTags.Blocks.CRYSTAL_BLOCKS)
				.addTag(ModTags.Blocks.SOUL_BUD_BLOCKS)
				.add(
						ModBlocks.ABSOLUTE_ICE.get(),
						ModBlocks.MAGIC_GLASS.get(),
						Blocks.GLOWSTONE,
						Blocks.SEA_LANTERN,
						Blocks.AMETHYST_CLUSTER,
						Blocks.SMALL_AMETHYST_BUD,
						Blocks.MEDIUM_AMETHYST_BUD,
						Blocks.LARGE_AMETHYST_BUD,
						Blocks.ICE,
						Blocks.PACKED_ICE,
						Blocks.BLUE_ICE,
						Blocks.GLASS,
						Blocks.TINTED_GLASS,
						Blocks.GLASS_PANE,
						Blocks.WHITE_STAINED_GLASS,
						Blocks.ORANGE_STAINED_GLASS,
						Blocks.MAGENTA_STAINED_GLASS,
						Blocks.LIGHT_BLUE_STAINED_GLASS,
						Blocks.YELLOW_STAINED_GLASS,
						Blocks.LIME_STAINED_GLASS,
						Blocks.PINK_STAINED_GLASS,
						Blocks.GRAY_STAINED_GLASS,
						Blocks.LIGHT_GRAY_STAINED_GLASS,
						Blocks.CYAN_STAINED_GLASS,
						Blocks.PURPLE_STAINED_GLASS,
						Blocks.BLUE_STAINED_GLASS,
						Blocks.BROWN_STAINED_GLASS,
						Blocks.GREEN_STAINED_GLASS,
						Blocks.RED_STAINED_GLASS,
						Blocks.BLACK_STAINED_GLASS,
						Blocks.WHITE_STAINED_GLASS_PANE,
						Blocks.ORANGE_STAINED_GLASS_PANE,
						Blocks.MAGENTA_STAINED_GLASS_PANE,
						Blocks.LIGHT_BLUE_STAINED_GLASS_PANE,
						Blocks.YELLOW_STAINED_GLASS_PANE,
						Blocks.LIME_STAINED_GLASS_PANE,
						Blocks.PINK_STAINED_GLASS_PANE,
						Blocks.GRAY_STAINED_GLASS_PANE,
						Blocks.LIGHT_GRAY_STAINED_GLASS_PANE,
						Blocks.CYAN_STAINED_GLASS_PANE,
						Blocks.PURPLE_STAINED_GLASS_PANE,
						Blocks.BLUE_STAINED_GLASS_PANE,
						Blocks.BROWN_STAINED_GLASS_PANE,
						Blocks.GREEN_STAINED_GLASS_PANE,
						Blocks.RED_STAINED_GLASS_PANE,
						Blocks.BLACK_STAINED_GLASS_PANE
				)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "glass_panes"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "glass"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "glass_panes"));
		
		tag(ModTags.Blocks.C_INHIBITS_SPAWNERS)
				.replace(false)
				.addTag(ModTags.Blocks.FORGE_INHIBITS_SPAWNERS);
		tag(ModTags.Blocks.FORGE_INHIBITS_SPAWNERS)
				.replace(false)
				.add(ModBlocks.POTENTIA_EXTRACTOR.get())
				.addTag(ModTags.Blocks.SOUL_BUD_BLOCKS);
		
		// Create tags
		tag(AllBlockTags.NON_BREAKABLE.tag).add(
				ModBlocks.SOUL_BUD_SMALL.get(),
				ModBlocks.SOUL_BUD_MEDIUM.get(),
				ModBlocks.SOUL_BUD_LARGE.get()
		);
		
		tag(AllTags.AllBlockTags.FAN_TRANSPARENT.tag).add(
				ModBlocks.SOUL_BUD_SMALL.get(),
				ModBlocks.SOUL_BUD_MEDIUM.get(),
				ModBlocks.SOUL_BUD_LARGE.get(),
				ModBlocks.SOUL_CLUSTER.get()
		);

		// Biocide tags
		tag(ModTags.Blocks.BIOCIDE_CONVERT_TO_DIRT).add(
				Blocks.GRASS_BLOCK,
				Blocks.MYCELIUM,
				Blocks.PODZOL,
				Blocks.ROOTED_DIRT
		);

		tag(ModTags.Blocks.BIOCIDE_LOW_CONSUME)
				.add(Blocks.TALL_GRASS, Blocks.FERN)
				.add(Blocks.LILY_PAD)
				.add(Blocks.MOSS_CARPET)
				.add(Blocks.HANGING_ROOTS)
				.add(Blocks.CRIMSON_ROOTS)
				.add(Blocks.WARPED_ROOTS)
				.add(Blocks.VINE)
				.add(Blocks.CAVE_VINES)
				.addTag(BlockTags.FLOWERS)
				.addTag(BlockTags.SAPLINGS)
				.addOptional(ResourceLocation.withDefaultNamespace("short_grass"))
				.addOptional(ResourceLocation.withDefaultNamespace("grass"));

		tag(ModTags.Blocks.BIOCIDE_MEDIUM_CONSUME)
				.addTag(BlockTags.LEAVES)
				.addTag(BlockTags.CROPS)
				.add(Blocks.SWEET_BERRY_BUSH)
				.add(Blocks.SUGAR_CANE)
				.add(Blocks.BAMBOO)
				.add(Blocks.BAMBOO_BLOCK)
				.add(Blocks.MOSS_BLOCK)
				.add(Blocks.MANGROVE_ROOTS)
				.add(Blocks.MUDDY_MANGROVE_ROOTS);

		tag(ModTags.Blocks.BIOCIDE_HIGH_CONSUME)
				.add(Blocks.PUMPKIN)
				.add(Blocks.CARVED_PUMPKIN)
				.add(Blocks.BEE_NEST)
				.addTag(BlockTags.LOGS_THAT_BURN);

		// Spell interaction tags
		tag(ModTags.Blocks.CONSIDER_REPLACEABLE)
				.add(Blocks.SWEET_BERRY_BUSH, Blocks.TALL_GRASS, Blocks.FERN, Blocks.SNOW, Blocks.SUGAR_CANE)
				.addTag(BlockTags.PRESSURE_PLATES)
				.addTag(BlockTags.BUTTONS)
				.addTag(BlockTags.FLOWERS)
				.addOptional(ResourceLocation.withDefaultNamespace("short_grass"))
				.addOptional(ResourceLocation.withDefaultNamespace("grass"));

		tag(ModTags.Blocks.FLATTEN_CAN_CRUSH)
				.add(Blocks.GRAVEL, Blocks.STONE, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.SNOW, Blocks.SNOW_BLOCK, Blocks.ICE, Blocks.PACKED_ICE)
				.addTag(BlockTags.DIRT)
				.addTag(BlockTags.SAND)
				.addTag(BlockTags.TERRACOTTA)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "gravels"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "gravel"));

		tag(ModTags.Blocks.FLATTEN_CAN_GENERATE)
				.add(Blocks.GRAVEL, Blocks.STONE, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.SNOW_BLOCK, Blocks.ICE, Blocks.PACKED_ICE)
				.addTag(BlockTags.DIRT)
				.addTag(BlockTags.SAND)
				.addTag(BlockTags.TERRACOTTA)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "gravels"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "gravel"));

		tag(ModTags.Blocks.FLATTEN_CAN_DISPLACE)
				.add(Blocks.DIRT_PATH, Blocks.TORCH, Blocks.SOUL_TORCH, Blocks.TALL_GRASS, Blocks.FERN, Blocks.SWEET_BERRY_BUSH, Blocks.SUGAR_CANE)
				.addTag(ModTags.Blocks.FLATTEN_CAN_CRUSH)
				.addTag(BlockTags.PRESSURE_PLATES)
				.addTag(BlockTags.FLOWERS)
				.addOptional(ResourceLocation.withDefaultNamespace("short_grass"))
				.addOptional(ResourceLocation.withDefaultNamespace("grass"));

		tag(ModTags.Blocks.MIDAS_CAN_CONVERT)
				.add(Blocks.COBBLESTONE, Blocks.STONE, Blocks.GRAVEL, Blocks.SANDSTONE, Blocks.RED_SANDSTONE)
				.addTag(BlockTags.DIRT)
				.addTag(BlockTags.SAND)
				.addTag(BlockTags.STONE_BRICKS)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "stones"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "stone"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "gravels"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "gravel"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "sandstone/blocks"))
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "sandstone"));
		
		// Absolute Ice tags
		tag(ModTags.Blocks.C_SMALL_PLANTS_THAT_FREEZE)
				.replace(false)
				.addTag(ModTags.Blocks.FORGE_SMALL_PLANTS_THAT_FREEZE);
		tag(ModTags.Blocks.FORGE_SMALL_PLANTS_THAT_FREEZE)
				.replace(false)
				.add(Blocks.BAMBOO)
				.add(Blocks.DEAD_BUSH)
				.add(Blocks.FERN, Blocks.LARGE_FERN)
				.add(Blocks.TALL_GRASS)
				.addOptional(ResourceLocation.withDefaultNamespace("short_grass"))
				.addOptional(ResourceLocation.withDefaultNamespace("grass"))
				.addTag(BlockTags.FLOWERS);
		
		// Planetoid tags
		tag(ModTags.Blocks.PLANETOID_STONE_VARIANTS)
				.add(Blocks.GRANITE)
				.add(Blocks.ANDESITE)
				.add(Blocks.DIORITE);
		
		tag(ModTags.Blocks.PLANETOID_STONE_ORES_COMMON)
				.add(Blocks.COAL_ORE)
				.add(Blocks.COPPER_ORE)
				.add(Blocks.IRON_ORE)
				.add(AllBlocks.ZINC_ORE.get());
		
		tag(ModTags.Blocks.PLANETOID_STONE_ORES_UNCOMMON)
				.add(Blocks.GOLD_ORE)
				.add(Blocks.REDSTONE_ORE)
				.add(Blocks.LAPIS_ORE);
		
		tag(ModTags.Blocks.PLANETOID_STONE_ORES_RARE)
				.add(Blocks.DIAMOND_ORE)
				.add(Blocks.EMERALD_ORE);
		
		tag(ModTags.Blocks.PLANETOID_DEEPSLATE_ORES_COMMON)
				.add(Blocks.DEEPSLATE_COAL_ORE)
				.add(Blocks.DEEPSLATE_COPPER_ORE)
				.add(Blocks.DEEPSLATE_IRON_ORE)
				.add(AllBlocks.DEEPSLATE_ZINC_ORE.get());

		tag(ModTags.Blocks.PLANETOID_DEEPSLATE_ORES_UNCOMMON)
				.add(Blocks.DEEPSLATE_GOLD_ORE)
				.add(Blocks.DEEPSLATE_REDSTONE_ORE)
				.add(Blocks.DEEPSLATE_LAPIS_ORE);
		
		tag(ModTags.Blocks.PLANETOID_DEEPSLATE_ORES_RARE)
				.add(Blocks.DEEPSLATE_DIAMOND_ORE)
				.add(Blocks.DEEPSLATE_EMERALD_ORE);

		// Mineable tags
		tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
				ModBlocks.SOUL_CRYSTAL_BLOCK.get(),
				ModBlocks.CARVED_BONE_BLOCK.get(),
				ModBlocks.ABSOLUTE_ICE.get(),
				ModBlocks.MIDAS_CORE.get(),
				ModBlocks.GOLD_FOAM.get(),
				ModBlocks.SOUL_BUD_SMALL.get(),
				ModBlocks.SOUL_BUD_MEDIUM.get(),
				ModBlocks.SOUL_BUD_LARGE.get(),
				ModBlocks.SOUL_CLUSTER.get()
		);

		tag(BlockTags.MINEABLE_WITH_SHOVEL).add(
				ModBlocks.BIOFUEL_BLOCK.get()
		);

		tag(BlockTags.NEEDS_IRON_TOOL).add(
				ModBlocks.MIDAS_CORE.get()
		);
	}

	@Override
	public @NotNull String getName() {
		return "Create Soul Harvest Block Tags";
	}
}
//?}
