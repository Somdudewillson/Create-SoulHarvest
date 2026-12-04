package somdudewillson.create_soul_harvest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.compat.jei.SoulHarvestJeiHelper;
import somdudewillson.create_soul_harvest.content.recipe.RecipeSoulTracker;
import somdudewillson.create_soul_harvest.content.soul.SoulData;
import somdudewillson.create_soul_harvest.content.soul.SoulDataManager;
import somdudewillson.create_soul_harvest.registry.ModCreativeTabs;

import java.util.Map;

public class SoulDataClientHelper {

	public static void handleSyncedSoulData(Map<ResourceLocation, SoulData> syncedData) {
		Minecraft mc = Minecraft.getInstance();
		if (mc != null) {
			mc.execute(() -> {
				if (!mc.isLocalServer()) {
					SoulDataManager.applySyncedData(syncedData);
				}
				onSoulDataUpdated();
			});
		}
	}

	public static void onSoulDataUpdated() {
		Minecraft mc = Minecraft.getInstance();
		if (mc != null) {
			mc.execute(() -> {
				if (mc.getConnection() != null && mc.level != null) {
					CreativeModeTabs.tryRebuildTabContents(
							mc.getConnection().enabledFeatures(),
							mc.options.operatorItemsTab().get(),
							mc.level.registryAccess()
					);
					rebuildModCreativeTabs(mc);
				}
				if (SoulHarvestMod.xplat().isModLoaded("jei")) {
					SoulHarvestJeiHelper.refreshSoulBooks();
				}
			});
		}
	}

	public static void onClientLoggingOut(@Nullable Connection connection) {
		if (connection == null || connection.isMemoryConnection()) {
			return;
		}
		SoulDataManager.clear();
		RecipeSoulTracker.clear();
	}

	public static void refreshCreativeTabs() {
		try {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level != null && mc.getConnection() != null) {
				mc.execute(() -> rebuildModCreativeTabs(mc));
			}
		} catch (Throwable ignored) {
		}
	}

	private static void rebuildModCreativeTabs(Minecraft mc) {
		try {
			if (mc.level == null || mc.getConnection() == null) {
				return;
			}
			CreativeModeTab.ItemDisplayParameters params = new CreativeModeTab.ItemDisplayParameters(
					mc.getConnection().enabledFeatures(),
					mc.options.operatorItemsTab().get(),
					mc.level.registryAccess()
			);
			if (ModCreativeTabs.MAIN_TAB != null && ModCreativeTabs.MAIN_TAB.get() != null) {
				ModCreativeTabs.MAIN_TAB.get().buildContents(params);
			}
			if (ModCreativeTabs.SOUL_ITEMS_TAB != null && ModCreativeTabs.SOUL_ITEMS_TAB.get() != null) {
				ModCreativeTabs.SOUL_ITEMS_TAB.get().buildContents(params);
			}
		} catch (Throwable ignored) {
		}
	}
}
