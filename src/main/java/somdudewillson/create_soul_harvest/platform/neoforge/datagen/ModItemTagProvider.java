package somdudewillson.create_soul_harvest.platform.neoforge.datagen;

import com.simibubi.create.AllItems;

//? neoforge {

import com.simibubi.create.AllTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.platform.neoforge.datagen.compat.ModdedItemTagCompat;
import somdudewillson.create_soul_harvest.registry.ModItems;
import somdudewillson.create_soul_harvest.registry.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {

	public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
		super(output, lookupProvider, blockTags, SoulHarvestMod.MOD_ID, existingFileHelper);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		tag(AllTags.AllItemTags.UPRIGHT_ON_BELT.tag).add(
				ModItems.POLYCLAY.get(),
				ModItems.POLYCLAY_INCOMPLETE.get(),
				ModItems.POLYCLAY_ATTUNED.get(),
				ModItems.POLYCLAY_ANDESITE.get(),
				ModItems.POLYCLAY_ANDESITE_INCOMPLETE.get(),
				ModItems.POLYCLAY_ANDESITE_ATTUNED.get(),
				ModItems.POLYCLAY_BRASS.get(),
				ModItems.POLYCLAY_BRASS_INCOMPLETE.get(),
				ModItems.POLYCLAY_BRASS_ATTUNED.get(),
				ModItems.EXPERIENCE_EFFIGY.get(),
				ModItems.EXPERIENCE_EFFIGY_INCOMPLETE.get(),
				ModItems.EXPERIENCE_EFFIGY_ATTUNED.get()
		);

		tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("create", "blaze_burner_fuel/special")))
				.add(ModItems.MOLTEN_LAPIS_CORE.get());

		// Glyph pages
		tag(ModTags.Items.GLYPH_PAGES).add(
				ModItems.GLYPH_1.get(),
				ModItems.GLYPH_2.get(),
				ModItems.GLYPH_3.get(),
				ModItems.GLYPH_4.get(),
				ModItems.GLYPH_5.get(),
				ModItems.GLYPH_6.get(),
				ModItems.GLYPH_7.get(),
				ModItems.GLYPH_8.get()
		);

		// Glyph scrolls
		tag(ModTags.Items.GLYPH_SCROLLS_T1).add(
				ModItems.GLYPH_SCROLL_1.get(),
				ModItems.GLYPH_SCROLL_2.get(),
				ModItems.GLYPH_SCROLL_3.get(),
				ModItems.GLYPH_SCROLL_4.get(),
				ModItems.GLYPH_SCROLL_5.get(),
				ModItems.GLYPH_SCROLL_6.get(),
				ModItems.GLYPH_SCROLL_7.get(),
				ModItems.GLYPH_SCROLL_8.get()
		);
		
		tag(ModTags.Items.GLYPH_SCROLLS_T2).add(
				ModItems.GLYPH_SCROLL_ENHANCED_1.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_2.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_3.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_4.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_5.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_6.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_7.get(),
				ModItems.GLYPH_SCROLL_ENHANCED_8.get()
		);
		
		tag(ModTags.Items.GLYPH_SCROLLS)
			.addTag(ModTags.Items.GLYPH_SCROLLS_T1)
			.addTag(ModTags.Items.GLYPH_SCROLLS_T2);

		// Soul books & covers
		tag(ModTags.Items.SOUL_BOOKS).add(
				ModItems.SOUL_BOOK_SIMPLE.get(),
				ModItems.SOUL_BOOK_STANDARD.get(),
				ModItems.SOUL_BOOK_SUPERIOR.get()
		);

		tag(ModTags.Items.SOUL_BOOK_COVERS).add(
				ModItems.SOUL_BOOK_COVER_SIMPLE.get(),
				ModItems.SOUL_BOOK_COVER_STANDARD.get(),
				ModItems.SOUL_BOOK_COVER_SUPERIOR.get()
		);

		// Book cover ingredients
		tag(ModTags.Items.BOOK_COVER_INGREDIENTS)
				.add(Items.LEATHER);

		// Biocide gas protection
		tag(ModTags.Items.BIOCIDE_GAS_PROTECTION);
		
		// Soul Yield Enhancers
		tag(ModTags.Items.ENHANCES_SOUL_YIELD)
				.add(ModItems.NECRONIUM_SCYTHE.get());
		
		// Mob drop tags
		tag(ModTags.Items.GRIND_DROP_FORBIDDEN);
		
		tag(ModTags.Items.LOOT_TOKEN_ONLY)
				.add(Items.NETHER_STAR)
				.add(Items.SCULK_CATALYST)
				.add(Items.DRAGON_EGG)
				.add(Items.TOTEM_OF_UNDYING);
		
		tag(ModTags.Items.STANDARD_GRIND_DROP_FORBIDDEN)
				.addTag(ModTags.Items.LOOT_TOKEN_ONLY)
				.addTag(ModTags.Items.GRIND_DROP_FORBIDDEN)
				.addTag(ItemTags.TRIM_TEMPLATES);
		
		tag(ModTags.Items.ENHANCED_GRIND_DROP_FORBIDDEN)
				.addTag(ModTags.Items.LOOT_TOKEN_ONLY)
				.addTag(ModTags.Items.GRIND_DROP_FORBIDDEN);

		// Convention tags
		tag(Tags.Items.DYES_BLUE)
				.replace(false)
				.add(Items.BLUE_DYE)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "dyes/blue"));

		tag(Tags.Items.STRINGS)
				.replace(false)
				.add(Items.STRING)
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "strings"));

		tag(ModTags.Items.C_DUSTS_OBSIDIAN)
				.replace(false)
				.addTag(ModTags.Items.FORGE_DUSTS_OBSIDIAN);
		tag(ModTags.Items.FORGE_DUSTS_OBSIDIAN)
				.replace(false)
				.add(AllItems.POWDERED_OBSIDIAN.get())
				.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "obsidian_dust"));

		tag(ModTags.Items.C_INGOTS_BRASS)
				.replace(false)
				.addTag(ModTags.Items.FORGE_INGOTS_BRASS);
		tag(ModTags.Items.FORGE_INGOTS_BRASS)
				.replace(false)
				.add(AllItems.BRASS_INGOT.get());

		tag(Tags.Items.HIDDEN_FROM_RECIPE_VIEWERS)
				.replace(false)
				.add(ModItems.CONTAGION_CHARGE.get());

		tag(ModTags.Items.FORGE_NECRONIUM_INGOTS)
				.replace(false)
				.add(ModItems.NECRONIUM_INGOT.get());
		tag(ModTags.Items.C_NECRONIUM_INGOTS)
				.replace(false)
				.addTag(ModTags.Items.FORGE_NECRONIUM_INGOTS);

		tag(ModTags.Items.FORGE_NECRONIUM_RODS)
				.replace(false)
				.add(ModItems.NECRONIUM_ROD.get());
		tag(ModTags.Items.C_NECRONIUM_RODS)
				.replace(false)
				.addTag(ModTags.Items.FORGE_NECRONIUM_RODS);

		tag(ModTags.Items.FORGE_NECRONIUM_PLATES)
				.replace(false)
				.add(ModItems.NECRONIUM_PLATE.get());
		tag(ModTags.Items.C_NECRONIUM_PLATES)
				.replace(false)
				.addTag(ModTags.Items.FORGE_NECRONIUM_PLATES);

		tag(ModTags.Items.FORGE_MAGIC_WOOD_RODS)
				.replace(false)
				.add(ModItems.SPELL_ROD_WOOD.get());
		tag(ModTags.Items.C_MAGIC_WOOD_RODS)
				.replace(false)
				.addTag(ModTags.Items.FORGE_MAGIC_WOOD_RODS);

		tag(ModTags.Items.FORGE_MAGIC_NECRONIUM_RODS)
				.replace(false)
				.add(ModItems.SPELL_ROD_NECRONIUM.get());
		tag(ModTags.Items.C_MAGIC_NECRONIUM_RODS)
				.replace(false)
				.addTag(ModTags.Items.FORGE_MAGIC_NECRONIUM_RODS);

		tag(ModTags.Items.C_DYES_YELLOW)
				.replace(false)
				.addTag(ModTags.Items.FORGE_DYES_YELLOW);
		tag(ModTags.Items.FORGE_DYES_YELLOW)
				.replace(false)
				.add(Items.YELLOW_DYE);

		tag(ModTags.Items.C_DYES_LIME)
				.replace(false)
				.addTag(ModTags.Items.FORGE_DYES_LIME);
		tag(ModTags.Items.FORGE_DYES_LIME)
				.replace(false)
				.add(Items.LIME_DYE);

		tag(ModTags.Items.C_DYES_PURPLE)
				.replace(false)
				.addTag(ModTags.Items.FORGE_DYES_PURPLE);
		tag(ModTags.Items.FORGE_DYES_PURPLE)
				.replace(false)
				.add(Items.PURPLE_DYE);
		
		tag(ModTags.Items.SCUTES)
				.addOptional(ResourceLocation.withDefaultNamespace("turtle_scute"))
				.addOptional(ResourceLocation.withDefaultNamespace("scute"));
		
		// Curio tags
		tag(ModTags.Items.CURIO_CHARM)
			.replace(false)
			.add(ModItems.NECRONIUM_CHARM.get());
		
		tag(ModTags.Items.CURIO_BELT)
			.replace(false)
			.add(ModItems.NECRONIUM_CHARM.get());
		
		// Enchantment tags
		tag(ItemTags.DURABILITY_ENCHANTABLE)
			.add(ModItems.NECRONIUM_CHARM.get())
			.add(ModItems.NECRONIUM_SCYTHE.get());
		
		tag(ItemTags.SWORD_ENCHANTABLE)
			.add(ModItems.NECRONIUM_SCYTHE.get());
		
		tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
			.add(ModItems.NECRONIUM_SCYTHE.get());
		
		tag(ItemTags.WEAPON_ENCHANTABLE)
			.add(ModItems.NECRONIUM_SCYTHE.get());

		tag(ItemTags.PICKAXES)
			.add(ModItems.CRYSTAL_PICKAXE.get());

		// Modded item compatibility
		ModdedItemTagCompat moddedItemCompat = new ModdedItemTagCompat();
		moddedItemCompat.getAllEntries().forEach((tagKey, entries) -> {
			IntrinsicTagAppender<Item> builder = tag(tagKey);
			for (ModdedItemTagCompat.CompatEntry entry : entries) {
				if (entry.isTag()) {
					builder.addOptionalTag(entry.id());
				} else {
					builder.addOptional(entry.id());
				}
			}
		});
	}

	@Override
	public @NotNull String getName() {
		return "Create Soul Harvest Item Tags";
	}
}
//?}
