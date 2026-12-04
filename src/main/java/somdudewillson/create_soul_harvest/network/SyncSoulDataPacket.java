package somdudewillson.create_soul_harvest.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.client.SoulDataClientHelper;
import somdudewillson.create_soul_harvest.content.soul.DropRestriction;
import somdudewillson.create_soul_harvest.content.soul.SoulData;
import somdudewillson.create_soul_harvest.content.soul.SoulDropEntry;
import somdudewillson.create_soul_harvest.content.soul.SoulDropPool;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//? >= 1.21 {
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

//? >= 1.21 {
public record SyncSoulDataPacket(Map<ResourceLocation, SoulData> soulData) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<SyncSoulDataPacket> TYPE =
			new CustomPacketPayload.Type<>(SoulHarvestMod.id("sync_soul_data"));

	public static final StreamCodec<FriendlyByteBuf, SyncSoulDataPacket> STREAM_CODEC =
			StreamCodec.ofMember(SyncSoulDataPacket::write, SyncSoulDataPacket::read);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
//?} else {
/*public record SyncSoulDataPacket(Map<ResourceLocation, SoulData> soulData) {
*///?}

	public void write(FriendlyByteBuf buf) {
		Map<ResourceLocation, SoulData> map = soulData != null ? soulData : Map.of();
		buf.writeVarInt(map.size());
		for (Map.Entry<ResourceLocation, SoulData> entry : map.entrySet()) {
			buf.writeResourceLocation(entry.getKey());
			SoulData data = entry.getValue();
			buf.writeVarInt(data.tier());
			buf.writeVarInt(data.progressPerKill());
			buf.writeVarInt(data.xp());

			Collection<SoulDropPool> pools = data.pools().values();
			buf.writeVarInt(pools.size());
			for (SoulDropPool pool : pools) {
				buf.writeUtf(pool.name());
				buf.writeVarInt(pool.rolls());

				List<SoulDropEntry> entries = pool.entries();
				buf.writeVarInt(entries.size());
				for (SoulDropEntry dropEntry : entries) {
					buf.writeResourceLocation(dropEntry.item());
					buf.writeVarInt(dropEntry.weight());
					buf.writeVarInt(dropEntry.min());
					buf.writeVarInt(dropEntry.max());
					buf.writeEnum(dropEntry.restriction());
				}
			}
		}
	}

	public static SyncSoulDataPacket read(FriendlyByteBuf buf) {
		int count = buf.readVarInt();
		Map<ResourceLocation, SoulData> map = new LinkedHashMap<>(count);
		for (int i = 0; i < count; i++) {
			ResourceLocation entityId = buf.readResourceLocation();
			int tier = buf.readVarInt();
			int progressPerKill = buf.readVarInt();
			int xp = buf.readVarInt();

			int poolCount = buf.readVarInt();
			List<SoulDropPool> pools = new ArrayList<>(poolCount);
			for (int p = 0; p < poolCount; p++) {
				String poolName = buf.readUtf();
				int rolls = buf.readVarInt();
				int entryCount = buf.readVarInt();
				List<SoulDropEntry> entries = new ArrayList<>(entryCount);
				for (int e = 0; e < entryCount; e++) {
					ResourceLocation item = buf.readResourceLocation();
					int weight = buf.readVarInt();
					int min = buf.readVarInt();
					int max = buf.readVarInt();
					DropRestriction restriction = buf.readEnum(DropRestriction.class);
					entries.add(new SoulDropEntry(item, weight, min, max, restriction));
				}
				pools.add(new SoulDropPool(poolName, rolls, entries));
			}

			map.put(entityId, new SoulData(tier, progressPerKill, xp, pools));
		}
		return new SyncSoulDataPacket(map);
	}

	public void handleOnClient() {
		ClientHandler.handle(soulData);
	}

	private static class ClientHandler {
		private static void handle(Map<ResourceLocation, SoulData> data) {
			SoulDataClientHelper.handleSyncedSoulData(data);
		}
	}
}
