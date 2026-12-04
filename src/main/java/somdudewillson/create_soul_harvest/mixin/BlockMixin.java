package somdudewillson.create_soul_harvest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import somdudewillson.create_soul_harvest.content.item.CrystalPickaxeItem;

@Mixin(Block.class)
public abstract class BlockMixin {

	@ModifyVariable(
			method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
			at = @At("HEAD"),
			argsOnly = true
	)
	private static ItemStack create_soul_harvest$crystalPickaxeSilkTouch(
			ItemStack tool,
			BlockState state,
			ServerLevel level,
			BlockPos pos,
			@Nullable BlockEntity blockEntity,
			@Nullable Entity entity
	) {
		return CrystalPickaxeItem.withSilkTouchIfCrystal(tool, state, level);
	}
}
