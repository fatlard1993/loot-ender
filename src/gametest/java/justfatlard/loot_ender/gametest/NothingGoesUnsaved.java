package justfatlard.loot_ender.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Whatever a player puts into a block that came with loot is still there once the block has
 * been saved and loaded, and can be had back. A world without commands, so its player is no op.
 */
public final class NothingGoesUnsaved implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(settings -> settings.setAllowCommands(false)).create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				ServerPlayer player = world.getConnection().getServerPlayer();
				player.setGameMode(GameType.SURVIVAL);
				BlockPos feet = player.blockPosition();

				pot(level, player, feet.offset(2, 0, 0));
				dispenser(level, player, feet.offset(-2, 0, 0));
			});
			context.waitTicks(2);
		}
	}

	private static void pot(ServerLevel level, ServerPlayer player, BlockPos at) {
		place(level, at, Blocks.DECORATED_POT.defaultBlockState());
		((RandomizableContainer) level.getBlockEntity(at)).setLootTable(BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR_POT, 7);

		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
		player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
		reload(level, at);

		check(player.gameMode.destroyBlock(at), "a trial chamber's pot cannot be broken by hand");
		int swords = player.getInventory().countItem(Items.DIAMOND_SWORD) + dropped(level, at, Items.DIAMOND_SWORD);
		check(swords == 1, "of one sword offered to a pot there are now " + swords);
		check(level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(2),
			item -> !item.getItem().is(Items.DIAMOND_SWORD)).size() > 0, "a trial chamber's pot broke with no loot in it");
	}

	private static void dispenser(ServerLevel level, ServerPlayer player, BlockPos at) {
		place(level, at, Blocks.DISPENSER.defaultBlockState());
		((RandomizableContainer) level.getBlockEntity(at)).setLootTable(BuiltInLootTables.TRIAL_CHAMBERS_CHAMBER_DISPENSER, 7);
		Container trap = (Container) level.getBlockEntity(at);
		check(!trap.isEmpty(), "a trap's dispenser has nothing to fire");

		int free = 0;
		while (!trap.getItem(free).isEmpty()) free++;
		trap.setItem(free, new ItemStack(Items.DIAMOND));
		reload(level, at);
		check(((Container) level.getBlockEntity(at)).countItem(Items.DIAMOND) == 1, "what was put into a trap's dispenser was not saved");
		check(player.gameMode.destroyBlock(at), "a trap's dispenser cannot be broken by hand");
	}

	private static void place(ServerLevel level, BlockPos at, BlockState state) {
		level.setBlockAndUpdate(at, state);
	}

	/** As a chunk let go and loaded again leaves it: only what was saved. */
	private static void reload(ServerLevel level, BlockPos at) {
		BlockState state = level.getBlockState(at);
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		level.getBlockEntity(at).saveWithId(output);
		CompoundTag saved = output.buildResult();
		level.removeBlockEntity(at);
		BlockEntity restored = BlockEntity.loadStatic(at, state, saved, level.registryAccess());
		check(restored != null, "the block could not be loaded from its data");
		level.setBlockEntity(restored);
	}

	private static int dropped(ServerLevel level, BlockPos at, Item what) {
		return level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(2), item -> item.getItem().is(what))
			.stream().mapToInt(item -> item.getItem().getCount()).sum();
	}

	private static void check(boolean ok, String complaint) {
		if (!ok) throw new AssertionError(complaint);
	}
}
