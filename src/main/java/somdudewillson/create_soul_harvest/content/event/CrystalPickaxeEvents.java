package somdudewillson.create_soul_harvest.content.event;

//? neoforge {
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
//?} forge {
/*import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import somdudewillson.create_soul_harvest.content.item.CrystalPickaxeItem;

public class CrystalPickaxeEvents {

	@SubscribeEvent
	public static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
		if (event.getTopItem().getItem() instanceof CrystalPickaxeItem
				|| event.getBottomItem().getItem() instanceof CrystalPickaxeItem) {
			event.setCanceled(true);
		}
	}

	//? forge {
	/*@SubscribeEvent
	public static void onBlockBreak(BlockEvent.BreakEvent event) {
		if (event.getPlayer() != null
				&& CrystalPickaxeItem.hasCrystalSilkTouch(event.getPlayer().getMainHandItem(), event.getState())) {
			event.setExpToDrop(0);
		}
	}
	*///?}
}
