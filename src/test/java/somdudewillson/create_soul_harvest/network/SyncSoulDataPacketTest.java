package somdudewillson.create_soul_harvest.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import somdudewillson.create_soul_harvest.content.soul.DropRestriction;
import somdudewillson.create_soul_harvest.content.soul.SoulData;
import somdudewillson.create_soul_harvest.content.soul.SoulDataManager;
import somdudewillson.create_soul_harvest.content.soul.SoulDropEntry;
import somdudewillson.create_soul_harvest.content.soul.SoulDropPool;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SyncSoulDataPacketTest {

	private static final ResourceLocation ZOMBIE = ResourceLocation.fromNamespaceAndPath("minecraft", "zombie");
	private static final ResourceLocation WITHER = ResourceLocation.fromNamespaceAndPath("minecraft", "wither");
	private static final ResourceLocation COW = ResourceLocation.fromNamespaceAndPath("minecraft", "cow");

	private static final ResourceLocation ROTTEN_FLESH = ResourceLocation.fromNamespaceAndPath("minecraft", "rotten_flesh");
	private static final ResourceLocation IRON_INGOT = ResourceLocation.fromNamespaceAndPath("minecraft", "iron_ingot");
	private static final ResourceLocation NETHER_STAR = ResourceLocation.fromNamespaceAndPath("minecraft", "nether_star");
	private static final ResourceLocation LEATHER = ResourceLocation.fromNamespaceAndPath("minecraft", "leather");

	@BeforeEach
	@AfterEach
	public void resetSoulDataManager() {
		SoulDataManager.clear();
	}

	@Test
	public void testEmptyMapRoundTrip() {
		SyncSoulDataPacket original = new SyncSoulDataPacket(Map.of());
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		try {
			original.write(buf);
			SyncSoulDataPacket decoded = SyncSoulDataPacket.read(buf);

			assertNotNull(decoded.soulData());
			assertTrue(decoded.soulData().isEmpty());
			assertEquals(0, buf.readableBytes());
		} finally {
			buf.release();
		}
	}

	@Test
	public void testPopulatedMapRoundTrip() {
		SoulData zombieData = new SoulData(1, 10, 5, List.of(
				new SoulDropPool("main", 1, List.of(
						new SoulDropEntry(ROTTEN_FLESH, 80, 1, 2, DropRestriction.STANDARD),
						new SoulDropEntry(IRON_INGOT, 5, 1, 1, DropRestriction.ENHANCED)
				))
		));
		SoulData witherData = new SoulData(3, 100, 50, List.of(
				new SoulDropPool("boss", 2, List.of(
						new SoulDropEntry(NETHER_STAR, 10, 1, 1, DropRestriction.LOOT_TOKEN)
				)),
				new SoulDropPool("extra", 1, List.of())
		));
		SoulData cowData = new SoulData(1, 10, 0);

		Map<ResourceLocation, SoulData> input = new LinkedHashMap<>();
		input.put(ZOMBIE, zombieData);
		input.put(WITHER, witherData);
		input.put(COW, cowData);

		SyncSoulDataPacket original = new SyncSoulDataPacket(input);
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		try {
			original.write(buf);
			SyncSoulDataPacket decoded = SyncSoulDataPacket.read(buf);

			assertEquals(input, decoded.soulData());
			assertEquals(0, buf.readableBytes());
		} finally {
			buf.release();
		}
	}

	@Test
	public void testApplySyncedDataReplacesStateAndIncrementsVersion() {
		assertFalse(SoulDataManager.hasSoulData());
		assertEquals(0, SoulDataManager.getDataVersion());

		SoulData zombieData = new SoulData(1, 10, 5, List.of(
				new SoulDropPool("main", 1, List.of(
						new SoulDropEntry(ROTTEN_FLESH, 10, 1, 2, DropRestriction.STANDARD)
				))
		));
		SoulDataManager.applySyncedData(Map.of(ZOMBIE, zombieData));

		assertTrue(SoulDataManager.hasSoulData());
		assertEquals(1, SoulDataManager.getDataVersion());
		assertEquals(zombieData, SoulDataManager.get(ZOMBIE));
		assertEquals(Map.of(ZOMBIE, zombieData), SoulDataManager.getAllResolvedData());
		assertEquals(Map.of(ZOMBIE, zombieData), SoulDataManager.getKnownSoulData());

		SoulData witherData = new SoulData(3, 100, 50, List.of(
				new SoulDropPool("boss", 1, List.of(
						new SoulDropEntry(NETHER_STAR, 1, 1, 1, DropRestriction.LOOT_TOKEN)
				))
		));
		SoulDataManager.applySyncedData(Map.of(WITHER, witherData));

		assertEquals(2, SoulDataManager.getDataVersion());
		assertNull(SoulDataManager.get(ZOMBIE));
		assertEquals(witherData, SoulDataManager.get(WITHER));
		assertEquals(1, SoulDataManager.getAllResolvedData().size());

		SoulDataManager.applySyncedData(Map.of(COW, new SoulData(1, 10, 3, List.of(
				new SoulDropPool("main", 1, List.of(
						new SoulDropEntry(LEATHER, 5, 1, 2, DropRestriction.STANDARD)
				))
		))));
		assertEquals(3, SoulDataManager.getDataVersion());
		assertNull(SoulDataManager.get(WITHER));
		assertNotNull(SoulDataManager.get(COW));
	}
}
