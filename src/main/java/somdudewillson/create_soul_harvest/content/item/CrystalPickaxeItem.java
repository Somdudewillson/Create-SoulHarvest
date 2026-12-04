package somdudewillson.create_soul_harvest.content.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import somdudewillson.create_soul_harvest.registry.ModItemTiers;
import somdudewillson.create_soul_harvest.registry.ModItems;
import somdudewillson.create_soul_harvest.registry.ModTags;

//? >= 1.21 {
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
//?} else {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.TierSortingRegistry;
*///?}

/**
 * Crystal Pickaxe: non-enchantable, automatically infused with Mending I,
 * acts as Diamond-tier speed/harvest with Silk Touch on {@link ModTags.Blocks#CRYSTAL_BLOCKS},
 * and acts as Stone-tier on all other pickaxe-mineable blocks.
 */
public class CrystalPickaxeItem extends PickaxeItem {

	public static final float CRYSTAL_MINING_SPEED = 8.0F;

	//? >= 1.21 {
	public CrystalPickaxeItem(Item.Properties properties) {
		super(ModItemTiers.SOUL_CRYSTAL, properties.attributes(PickaxeItem.createAttributes(ModItemTiers.SOUL_CRYSTAL, 1.0F, -2.8F)));
	}
	//?} else {
	/*public CrystalPickaxeItem(Item.Properties properties) {
		super(ModItemTiers.SOUL_CRYSTAL, 1, -2.8F, properties);
	}
	*///?}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		if (state.is(ModTags.Blocks.CRYSTAL_BLOCKS)) {
			return CRYSTAL_MINING_SPEED;
		}
		return super.getDestroySpeed(stack, state);
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
		if (state.is(ModTags.Blocks.CRYSTAL_BLOCKS)) {
			//? >= 1.21 {
			return !state.is(BlockTags.INCORRECT_FOR_DIAMOND_TOOL);
			//?} else {
			/*return TierSortingRegistry.isCorrectTierForDrops(Tiers.DIAMOND, state);
			*///?}
		}
		return super.isCorrectToolForDrops(stack, state);
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		return false;
	}

	//? >= 1.21 {
	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		// Allow combining two Crystal Pickaxes in an Anvil without stripping Mending,
		// while blocking all other enchantments.
		return enchantment.is(Enchantments.MENDING);
	}
	//?} else {
	/*@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
		return false;
	}
	*///?}

	//? >= 1.21 {
	@Override
	public void onCraftedPostProcess(ItemStack stack, Level level) {
		super.onCraftedPostProcess(stack, level);
		if (!level.isClientSide()) {
			ensureMending(stack, level.registryAccess());
		}
	}
	//?}

	@Override
	public void onCraftedBy(ItemStack stack, Level level, Player player) {
		super.onCraftedBy(stack, level, player);
		if (!level.isClientSide()) {
			//? >= 1.21 {
			ensureMending(stack, level.registryAccess());
			//?} else {
			/*ensureMending(stack);
			*///?}
		}
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
		super.inventoryTick(stack, level, entity, slotId, isSelected);
		if (!level.isClientSide()) {
			//? >= 1.21 {
			ensureMending(stack, level.registryAccess());
			//?} else {
			/*ensureMending(stack);
			*///?}
		}
	}

	public static ItemStack createWithMending(HolderLookup.Provider registries) {
		ItemStack stack = new ItemStack(ModItems.CRYSTAL_PICKAXE.get());
		//? >= 1.21 {
		ensureMending(stack, registries);
		//?} else {
		/*ensureMending(stack);
		*///?}
		return stack;
	}

	//? >= 1.21 {
	public static void ensureMending(ItemStack stack, HolderLookup.Provider registries) {
		if (stack.isEmpty()) return;
		registries.lookup(Registries.ENCHANTMENT)
				.flatMap(registry -> registry.get(Enchantments.MENDING))
				.ifPresent(mending -> {
					if (stack.getEnchantmentLevel(mending) < 1) {
						stack.enchant(mending, 1);
					}
				});
	}
	//?} else {
	/*public static void ensureMending(ItemStack stack) {
		if (stack.isEmpty()) return;
		if (stack.getEnchantmentLevel(Enchantments.MENDING) < 1) {
			stack.enchant(Enchantments.MENDING, 1);
		}
	}
	*///?}

	public static boolean hasCrystalSilkTouch(ItemStack tool, BlockState state) {
		return !tool.isEmpty() && tool.getItem() instanceof CrystalPickaxeItem && state.is(ModTags.Blocks.CRYSTAL_BLOCKS);
	}

	/**
	 * Returns a temporary copy of {@code tool} augmented with Silk Touch I when breaking
	 * a {@link ModTags.Blocks#CRYSTAL_BLOCKS} block, without mutating the original stack.
	 */
	public static ItemStack withSilkTouchIfCrystal(ItemStack tool, BlockState state, Level level) {
		if (!hasCrystalSilkTouch(tool, state) || level == null) {
			return tool;
		}

		//? >= 1.21 {
		ItemStack copy = tool.copy();
		level.registryAccess()
				.lookup(Registries.ENCHANTMENT)
				.flatMap(registry -> registry.get(Enchantments.SILK_TOUCH))
				.ifPresent(silkTouch -> {
					if (copy.getEnchantmentLevel(silkTouch) < 1) {
						copy.enchant(silkTouch, 1);
					}
				});
		return copy;
		//?} else {
		/*ItemStack copy = tool.copy();
		if (copy.getEnchantmentLevel(Enchantments.SILK_TOUCH) < 1) {
			copy.enchant(Enchantments.SILK_TOUCH, 1);
		}
		return copy;
		*///?}
	}
}
