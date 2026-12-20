package justfatlard.loot_ender.gametest;

import justfatlard.loot_ender.LootEnderConfig;
import justfatlard.pandorical.gametest.Pictures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The picture for the Chest Utils section of the other-mods page: a player's own copy of a loot
 * chest open on Chest Utils' screen, with the two buttons a chest you can only take from gets.
 *
 * <p>Opened the way a player's click opens it, so the screen is the one the mod's own bridge to
 * Chest Utils picks. Shipwreck supplies, an ordinary table, with the chance of a lock on one set to
 * nothing for the shot and put back after, so the copy opens rather than the lock.
 */
public final class TakeOnlyShowcase implements FabricClientGameTest {
	private static final long SEED = 20261220L;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!Pictures.wanted()) return;
		if (!FabricLoader.getInstance().isModLoaded("chest-utils")) {
			throw new AssertionError("chest-utils is not loaded beside the game tests, so there is no take-only screen to show");
		}
		float chance = LootEnderConfig.commonLockChance();
		LootEnderConfig.setCommonLockChance(0F);
		try (TestSingleplayerContext world = Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			Pictures.stage(context, server, Pictures.MORNING);

			BlockPos chest = server.computeOnServer(s -> {
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				return Pictures.dryGround(s.overworld(), spawn.getX(), spawn.getZ(), 16);
			});
			if (chest == null) throw new AssertionError("no dry ground near spawn");
			server.runCommand("setblock %d %d %d minecraft:chest[facing=south]{LootTable:\"minecraft:chests/shipwreck_supply\",LootTableSeed:7L}"
				.formatted(chest.getX(), chest.getY(), chest.getZ()));

			// Part-used stacks of what a shipwreck holds, so topping off has something to do.
			Pictures.carry(server, connection,
				new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.TORCH, 21),
				new ItemStack(Items.BREAD, 3), new ItemStack(Items.COAL, 9), new ItemStack(Items.PAPER, 4),
				new ItemStack(Items.OAK_PLANKS, 30), new ItemStack(Items.COMPASS), new ItemStack(Items.WATER_BUCKET));
			Pictures.open(context, server, connection, chest);
			Pictures.shootScreen(context, connection, "take-only");
		} finally {
			LootEnderConfig.setCommonLockChance(chance);
		}
	}
}
