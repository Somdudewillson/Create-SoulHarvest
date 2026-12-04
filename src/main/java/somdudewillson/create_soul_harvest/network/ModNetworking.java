package somdudewillson.create_soul_harvest.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.content.soul.SoulData;
import somdudewillson.create_soul_harvest.content.soul.SoulDataManager;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//? neoforge {
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//?} forge {
/*import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
*///?}

public class ModNetworking {

	private static final String PROTOCOL_VERSION = "1";

	//? neoforge {
	public static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
		registrar.playToClient(
				SyncSoulDataPacket.TYPE,
				SyncSoulDataPacket.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(payload::handleOnClient)
		);
	}

	private static void sendToPlayer(ServerPlayer player, SyncSoulDataPacket packet) {
		PacketDistributor.sendToPlayer(player, packet);
	}
	//?} forge {
	/*private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			SoulHarvestMod.id("main"),
			() -> PROTOCOL_VERSION,
			PROTOCOL_VERSION::equals,
			PROTOCOL_VERSION::equals
	);
	private static boolean registered = false;

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;

		CHANNEL.messageBuilder(SyncSoulDataPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(SyncSoulDataPacket::write)
				.decoder(SyncSoulDataPacket::read)
				.consumerMainThread((packet, contextSupplier) -> {
					packet.handleOnClient();
					contextSupplier.get().setPacketHandled(true);
				})
				.add();
	}

	private static void sendToPlayer(ServerPlayer player, SyncSoulDataPacket packet) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
	}
	*///?}

	private static boolean isLocalHostPlayer(ServerPlayer player) {
		MinecraftServer server = player.getServer();
		return server != null && server.isSingleplayerOwner(player.getGameProfile());
	}

	public static void sendSoulDataToPlayer(@Nullable ServerPlayer player) {
		if (player == null || player.connection == null || isLocalHostPlayer(player)) {
			return;
		}
		Map<ResourceLocation, SoulData> snapshot = new LinkedHashMap<>(SoulDataManager.getAllResolvedData());
		sendToPlayer(player, new SyncSoulDataPacket(snapshot));
	}

	public static void sendSoulDataToAllPlayers(@Nullable MinecraftServer server) {
		if (server == null || server.getPlayerList() == null) {
			return;
		}
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		if (players.isEmpty()) {
			return;
		}
		SyncSoulDataPacket packet = new SyncSoulDataPacket(new LinkedHashMap<>(SoulDataManager.getAllResolvedData()));
		for (ServerPlayer player : players) {
			if (player != null && player.connection != null && !isLocalHostPlayer(player)) {
				sendToPlayer(player, packet);
			}
		}
	}
}
