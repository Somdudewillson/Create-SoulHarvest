package somdudewillson.create_soul_harvest.content.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;
import somdudewillson.create_soul_harvest.SoulHarvestMod;
import somdudewillson.create_soul_harvest.content.soul.SoulDataManager;

public class SoulHarvestCommands {

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("create_soul_harvest")
						.requires(source -> source.hasPermission(2))
						.then(Commands.literal("drop_cache_flush")
								.executes(context -> {
									MinecraftServer server = context.getSource().getServer();
									int queued = SoulDataManager.flushDropCache(server);
									context.getSource().sendSuccess(
											() -> Component.literal("Flushed Soul Harvest computed drop cache (" + queued + " entities queued for computation)."),
											true
									);
									return 1;
								})
						)
						.then(Commands.literal("drop_cache_progress")
								.executes(context -> {
									SoulDataManager.ScanProgress progress = SoulDataManager.getScanProgress();
									if (progress.isComplete()) {
										context.getSource().sendSuccess(
												() -> Component.literal(String.format(
														"Drop Scan Status: Complete (0 remaining). %d cached tables, %d active capturable entities.",
														progress.cachedCount(), progress.resolvedCount()
												)),
												false
										);
									} else {
										context.getSource().sendSuccess(
												() -> Component.literal(String.format(
														"Drop Scan Status: In Progress — %d/%d completed (%.1f%%, %d remaining). %d cached tables, %d active capturable entities.",
														progress.completed(), progress.totalBatch(), progress.percentage(), progress.remaining(),
														progress.cachedCount(), progress.resolvedCount()
												)),
												false
										);
									}
									return 1;
								})
						)
						.then(Commands.literal("dump_mob_data")
								.executes(context -> executeDumpMobData(context.getSource(), null))
								.then(Commands.argument("namespace", StringArgumentType.word())
										.executes(context -> executeDumpMobData(
												context.getSource(),
												StringArgumentType.getString(context, "namespace")
										))
								)
						)
		);
	}

	private static int executeDumpMobData(CommandSourceStack source, @Nullable String namespaceFilter) {
		MinecraftServer server = source.getServer();
		try {
			MobDataDumper.DumpResult result = MobDataDumper.dumpCapturableMobs(server, namespaceFilter);
			if (result.entityCount() == 0) {
				String filterNote = (namespaceFilter != null && !namespaceFilter.isBlank())
						? " matching namespace '" + namespaceFilter + "'"
						: "";
				source.sendFailure(Component.literal("No capturable mobs found" + filterNote + "."));
				return 0;
			}

			Component link = Component.literal("[Open File]")
					.withStyle(style -> style
							.withColor(ChatFormatting.GREEN)
							.withUnderlined(true)
							.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, result.outputFile().toAbsolutePath().toString()))
							.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to open exported JSON file")))
					);

			String scanNote = result.scanComplete()
					? ""
					: String.format(" (note: drop scan still has %d entities remaining)", result.remainingScan());

			source.sendSuccess(
					() -> Component.literal(String.format(
							"Dumped data for %d capturable mobs to %s%s ",
							result.entityCount(),
							result.outputFile().getFileName(),
							scanNote
					)).append(link),
					true
			);
			return result.entityCount();
		} catch (Exception e) {
			SoulHarvestMod.LOGGER.error("Failed to dump capturable mob data", e);
			source.sendFailure(Component.literal("Error dumping capturable mob data: " + e.getMessage()));
			return 0;
		}
	}
}
