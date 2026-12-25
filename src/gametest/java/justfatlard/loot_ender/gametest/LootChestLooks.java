package justfatlard.loot_ender.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import justfatlard.chest_utils.block.DyedChests;
import justfatlard.loot_ender.LootEnderConfig;
import justfatlard.loot_ender.LootMarks;
import justfatlard.loot_ender.LootVault;
import justfatlard.loot_ender.PlayerLootContainer;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.client.renderer.ChestOverlayStore;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A loot chest is wrapped at Christmas, takes paint and a pattern from Chest Utils, and keeps the
 * clasp that fits the player through all of it; and every look has its texture in all three shapes.
 */
public final class LootChestLooks implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		float chance = LootEnderConfig.commonLockChance();
		LootEnderConfig.setCommonLockChance(0F);
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			server.waitFor(s -> PandoricalApi.isAvailable(connection.getServerPlayer()));
			server.runCommand("gamemode creative @a");
			BlockPos here = server.computeOnServer(s -> connection.getServerPlayer().blockPosition());
			BlockPos single = here.offset(-2, 0, -3);
			BlockPos right = here.offset(1, 0, -3);
			BlockPos left = here.offset(2, 0, -3);
			BlockPos emptied = here.offset(-4, 0, -3);
			BlockPos ordinary = here.offset(4, 0, -3);

			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
				loot(level, single, chest);
				loot(level, emptied, chest);
				loot(level, right, chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
				loot(level, left, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
				level.setBlock(ordinary, chest, 18);
				for (BlockPos pos : List.of(single, left, right, emptied)) check(LootMarks.draws(level, pos), "a loot chest is not ours to draw");
				check(!LootMarks.draws(level, ordinary), "an ordinary chest is taken for loot");

				PlayerLootContainer copy = LootVault.get(level).copyFor(level, connection.getServerPlayer(), emptied,
					BuiltInLootTables.SHIPWRECK_SUPPLY, 7L);
				copy.clearContent();
				copy.stopOpen(connection.getServerPlayer());
			});

			dress(server, false);
			wears(context, "sealed", single, left, right);
			wears(context, "looted", emptied);
			shoot(context, server, here, "loot-plain");
			dress(server, true);
			wears(context, "christmas_sealed", single, left, right);
			wears(context, "christmas_looted", emptied);
			shoot(context, server, here, "loot-christmas");

			server.runOnServer(s -> {
				DyedChests chests = DyedChests.get(s.overworld());
				for (BlockPos pos : List.of(single, left, right, emptied, ordinary)) chests.paint(s.overworld(), pos, "blue");
			});
			wears(context, "blue_christmas_sealed", single, left, right);
			wears(context, "blue_christmas_looted", emptied);
			check("chest-utils:entity/chest/blue".equals(worn(context, ordinary).replace("_christmas", "")),
				"Chest Utils no longer draws an ordinary painted chest: " + worn(context, ordinary));
			shoot(context, server, here, "loot-blue-christmas");
			dress(server, false);
			wears(context, "blue_sealed", single, left, right);
			wears(context, "blue_looted", emptied);
			shoot(context, server, here, "loot-blue");

			// Chest Utils states its own marks again on a join and as its date turns.
			server.runOnServer(s -> DyedChests.get(s.overworld()).restate(connection.getServerPlayer()));
			wears(context, "blue_sealed", single, left, right);

			server.runOnServer(s -> s.overworld().getBlockState(left).useWithoutItem(s.overworld(),
				connection.getServerPlayer(), new BlockHitResult(Vec3.atCenterOf(left), Direction.SOUTH, left, false)));
			context.waitFor(client -> client.gui.screen() != null);
			context.waitTicks(10);
			for (int i = 0; i < 12 && !focused(context).startsWith("Automatic pattern"); i++) {
				context.getInput().pressKey(InputConstants.KEY_TAB);
				context.waitTicks(2);
			}
			check(focused(context).startsWith("Automatic pattern"), "Tab never reached the pattern button on a loot chest");
			context.takeScreenshot("loot-pattern-button");
			context.getInput().pressKey(InputConstants.KEY_SPACE);
			wears(context, "blue_christmas_sealed", left, right);
			context.getInput().pressKey(InputConstants.KEY_SPACE);
			dress(server, true);
			wears(context, "blue_sealed", left, right);
			wears(context, "blue_christmas_sealed", single);

			context.runOnClient(client -> {
				for (int dye = -1; dye < DyeColor.values().length; dye++) {
					String paint = dye < 0 ? "" : DyeColor.values()[dye].getName() + "_";
					for (String look : List.of("sealed", "looted", "christmas_sealed", "christmas_looted")) {
						for (ChestType shape : ChestType.values()) {
							Identifier file = ChestOverlayStore.sprite(Identifier.fromNamespaceAndPath("loot-ender",
								"entity/chest/" + paint + look), shape).texture().withPath(path -> "textures/" + path + ".png");
							check(client.getResourceManager().getResource(file).isPresent(), "no texture " + file);
						}
					}
				}
			});
		} finally {
			LootEnderConfig.setCommonLockChance(chance);
		}
	}

	/** Shipwreck supplies are among the chests the lock chance covers, set to nothing here; a dungeon's always locks. */
	private static void loot(ServerLevel level, BlockPos pos, BlockState chest) {
		level.setBlock(pos, chest, 18);
		((ChestBlockEntity) level.getBlockEntity(pos)).setLootTable(BuiltInLootTables.SHIPWRECK_SUPPLY, 7L);
	}

	/** The check for a turned date runs on every hundredth tick; just after one, there is time to look. */
	private static void dress(TestServerContext server, boolean christmas) {
		server.waitFor(s -> s.getTickCount() % 100 == 1);
		server.runOnServer(s -> LootMarks.dress(s, christmas));
	}

	private static void shoot(ClientGameTestContext context, TestServerContext server, BlockPos here, String name) {
		server.runCommand("tp @a %.1f %d %.1f 180 25".formatted(here.getX() + 0.5, here.getY(), here.getZ() + 0.5));
		context.waitTicks(8);
		context.takeScreenshot(name);
	}

	private static void wears(ClientGameTestContext context, String look, BlockPos... chests) {
		context.waitTicks(8);
		for (BlockPos chest : chests) {
			String worn = worn(context, chest);
			check(worn.equals("loot-ender:entity/chest/" + look), "the chest at " + chest + " wears " + worn + ", not " + look);
		}
	}

	private static String worn(ClientGameTestContext context, BlockPos chest) {
		return context.computeOnClient(client -> String.valueOf(ChestOverlayStore.get(chest)));
	}

	private static String focused(ClientGameTestContext context) {
		return context.computeOnClient(client -> client.gui.screen() != null
			&& client.gui.screen().getFocused() instanceof AbstractWidget widget ? widget.getMessage().getString() : "nothing");
	}

	private static void check(boolean ok, String complaint) {
		if (!ok) throw new AssertionError(complaint);
	}
}
