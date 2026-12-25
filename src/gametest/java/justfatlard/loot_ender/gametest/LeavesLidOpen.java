package justfatlard.loot_ender.gametest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

import justfatlard.loot_ender.LootLid;
import justfatlard.loot_ender.LootVault;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.jspecify.annotations.Nullable;

/**
 * A loot barrel shuts behind a player whose connection drops with it open. Shutting it writes a block,
 * which is the server's own thread's to do, so nothing of it is touched while that thread is held.
 */
public final class LeavesLidOpen implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestDedicatedServerContext server = context.worldBuilder().createServer(onFreePort())) {
			TestDedicatedServerConnection connection = server.connect();
			connection.waitForChunksRender();
			ServerPlayer player = server.computeOnServer(s -> connection.getServerPlayer());
			BlockPos at = server.computeOnServer(s -> player.blockPosition().offset(2, 0, 0));
			// Nobody is on for a while, and the barrel is still to be looked at.
			server.runCommand("forceload add %d %d".formatted(at.getX(), at.getZ()));
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				level.setBlockAndUpdate(at, Blocks.BARREL.defaultBlockState());
				BarrelBlockEntity barrel = (BarrelBlockEntity) level.getBlockEntity(at);
				barrel.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, 1);
				LootVault.get(level).copyFor(level, player, at, barrel.getLootTable(), barrel.getLootTableSeed()).startOpen(player);
				check(open(level, at), "the barrel did not open: the scene is wrong");
			});
			String wrong = dropHeld(context, server, player, () -> held() == 1 ? null : "the lid was let go off the server's thread");
			server.runOnServer(s -> {
				check(!open(s.overworld(), at), "the barrel is still open with nobody at it");
				check(held() == 0, "the lid is still counted as held");
			});
			check(wrong == null, wrong);
		}
		System.out.println("[loot-ender test] PASSED LeavesLidOpen");
	}

	private static boolean open(ServerLevel level, BlockPos at) {
		return level.getBlockState(at).getValue(BarrelBlock.OPEN);
	}

	/** How many lids are held open. Read from the tally itself: a block written off the thread waits for it, and shows nothing until too late. */
	private static int held() {
		try {
			var tally = LootLid.class.getDeclaredField("open");
			tally.setAccessible(true);
			return ((Map<?, ?>) tally.get(null)).size();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	/**
	 * Cuts the player's connection while the server's own thread is held, and gives what was wrong by the
	 * end of the hold, or null. What the drop does off that thread is done by then; what waits for it is not.
	 */
	private static @Nullable String dropHeld(ClientGameTestContext context, TestDedicatedServerContext server,
			ServerPlayer player, Supplier<@Nullable String> undone) {
		String wrong = server.computeOnServer(s -> {
			Minecraft.getInstance().getConnection().getConnection().disconnect(Component.literal("cut"));
			for (int i = 0; i < 100 && player.connection.isAcceptingMessages(); i++) sleep(50);
			check(!player.connection.isAcceptingMessages(), "the server never saw the connection drop: the scene is wrong");
			sleep(500);
			return undone.get();
		});
		context.waitFor(client -> client.level == null);
		context.waitTicks(20);
		context.setScreen(TitleScreen::new);
		server.runOnServer(s -> check(s.getPlayerList().getPlayers().isEmpty(), "the player is still on"));
		return wrong;
	}

	private static void sleep(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			throw new AssertionError(e);
		}
	}

	/** Not the default port: a real server may be running beside the test. */
	private static Properties onFreePort() {
		Properties properties = new Properties();
		try (ServerSocket socket = new ServerSocket(0)) {
			properties.setProperty("server-port", String.valueOf(socket.getLocalPort()));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return properties;
	}

	private static void check(boolean ok, String complaint) {
		if (!ok) throw new AssertionError(complaint);
	}
}
