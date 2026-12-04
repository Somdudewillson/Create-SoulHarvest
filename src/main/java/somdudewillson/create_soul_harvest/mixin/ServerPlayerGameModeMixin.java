package somdudewillson.create_soul_harvest.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import somdudewillson.create_soul_harvest.content.item.CrystalPickaxeItem;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

	@Shadow
	protected ServerLevel level;

	@Unique
	private BlockState create_soul_harvest$breakingState;

	@Inject(method = "destroyBlock", at = @At("HEAD"))
	private void create_soul_harvest$captureBreakingState(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		this.create_soul_harvest$breakingState = this.level.getBlockState(pos);
	}

	@ModifyArg(
			method = "destroyBlock",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/Block;playerDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/item/ItemStack;)V"
			),
			index = 5
	)
	private ItemStack create_soul_harvest$crystalPickaxeSilkTouch(ItemStack tool) {
		BlockState state = this.create_soul_harvest$breakingState;
		if (state == null) {
			return tool;
		}
		return CrystalPickaxeItem.withSilkTouchIfCrystal(tool, state, this.level);
	}

	@Inject(method = "destroyBlock", at = @At("RETURN"))
	private void create_soul_harvest$clearBreakingState(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		this.create_soul_harvest$breakingState = null;
	}
}
