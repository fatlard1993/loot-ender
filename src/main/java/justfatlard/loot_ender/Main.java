package justfatlard.loot_ender;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main implements ModInitializer {
	public static final String MOD_ID = "loot-ender";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		justfatlard.pandorical.api.PandoricalApi.commandHelp().describe("/lockpicking", "Says how hard locks are here, and for you");
		LootKey.register();
		justfatlard.loot_ender.lock.LockDifficulty.init();
		LootEnderConfig.load();
		// A Pandorical from before the blast hook has no such call, and is left to run without it
		try {
			justfatlard.pandorical.api.PandoricalApi.blasts().protect(LootGuard::spares);
		} catch (LinkageError older) {
			LOGGER.warn("Pandorical is older than 15.37.0, so explosions can break loot chests");
		}
		if (justfatlard.pandorical.api.PandoricalApi.isAvailable()) LootEnderConfig.menu();
		LootEnderItems.register();
		justfatlard.loot_ender.lock.LockpickingOn.register();

		// Registered whatever the config says, so that turning lockpicking on does not need a
		// restart to make the screen answer, and turning it off leaves no half-wired handler.
		justfatlard.loot_ender.lock.Lockpicking.registerHandlers();
		justfatlard.loot_ender.lock.LockpickLoot.register();
		LootGuard.register();
		net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register(
			(dispatcher, registry, environment) -> justfatlard.loot_ender.lock.LockCommands.register(dispatcher));

		// The clasps are this mod's own art, and this mod is not on anybody's client. Pandorical
		// carries them over on connect and reloads resources afterwards, which is what gets them
		// into the chest atlas the renderer samples.
		justfatlard.pandorical.api.PandoricalApi.content().registerModAssets(MOD_ID);

      // Guarded class load: the tip registration names block-tip types.
      if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("block-tip")) {
         justfatlard.loot_ender.LootTips.register();
      }

		// The client keeps no marks across a reconnect, so state them all - on Pandorical's
		// ready moment, not Fabric's JOIN, which fires before the capability handshake and
		// had every one of these silently dropped.
		justfatlard.pandorical.api.PandoricalApi.onPlayerReady(LootMarks::restate);

		// A client is told only of the world its player is in, so what changed in this one while
		// they were away is stated as they arrive.
		ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(
			(player, origin, destination) -> LootMarks.restate(player));

		justfatlard.loot_ender.integration.ChestUtilsPaint.register();
		ServerLifecycleEvents.SERVER_STARTED.register(LootMarks::keepSeason);
		// Again as it runs, for a server still up when the date turns.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 100 == 0) LootMarks.keepSeason(server);
		});

		// A lid is held open by a tally that lives in this process, so both ways of leaving
		// without shutting one have to be swept: the player who disconnects mid-screen, and
		// the process itself. A barrel is the one that cannot forgive being missed - its open
		// state is written to the world and outlives the tally that set it.
		// Shutting a lid writes a block, and the networking DISCONNECT event can come on the network's thread.
		ServerPlayerEvents.LEAVE.register(player -> LootLid.left(player.level().getServer(), player.getUUID()));

		ServerLifecycleEvents.SERVER_STOPPING.register(LootLid::shutDown);
		// Singleplayer opens the next world in this same process, and its dimensions have the same names
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LootIndex.clear());

		// A broken chest takes everyone's copy with it. Without this the copies
		// would outlive the block and hand their contents back to whatever got
		// built on the spot.
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel) {
				LootVault vault = LootVault.get(serverLevel);
				long chest = LootKey.of(blockEntity, pos);
				vault.forget(chest);
				justfatlard.loot_ender.lock.LockVault.get(serverLevel).forget(chest);
				LootIndex.forget(serverLevel, pos);
				for (ServerPlayer online : serverLevel.players()) {
					// Unmarked, not marked unopened: there is no chest here to open.
					LootMarks.gone(online, pos);
				}
			}
		});

		// A loot chest has to be recognisable before anybody opens it, and until its chunk
		// arrives nothing on the server knows it exists. This is the moment it becomes
		// knowable, so it is the moment both clasps are handed out - the dark one included,
		// because a chest this player already emptied is still a thing they need told.
		ServerChunkEvents.CHUNK_LOAD.register((serverLevel, chunk, newlyGenerated) -> {
			List<BlockPos> fresh = LootIndex.noticed(serverLevel, chunk);
			if (fresh.isEmpty()) return;

			// Asked of the index, not the world: this chunk is still loading, and reading a block
			// from it now waits on the very load that is running.
			for (ServerPlayer online : serverLevel.players()) {
				LootMarks.noticed(online,
					fresh.stream().filter(pos -> LootIndex.isSpent(serverLevel, online, pos)).toList(),
					fresh.stream().filter(pos -> !LootIndex.isSpent(serverLevel, online, pos)).toList());
			}
		});

		LOGGER.info("[{}] Loaded (server-side with Pandorical)", MOD_ID);
	}
}
