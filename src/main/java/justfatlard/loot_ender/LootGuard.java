package justfatlard.loot_ender;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Loot chests stand until an op takes one down.
 *
 * <p>Each player's loot is a copy kept against the chest, so breaking the chest was the one way to
 * reach the real contents: the table rolled once, onto the ground, for whoever swung first, and
 * everyone else's copy went with the block. Blasts are refused too, since a creeper or a TNT trap
 * is the same break at arm's length. A chest minecart carrying loot is the same chest on wheels.
 */
public final class LootGuard {
	private LootGuard() {}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register(LootGuard::mayBreak);
	}

	private static boolean mayBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) return true;
		if (isOp(serverPlayer) || !LootOpening.isLootContainer(serverLevel, pos)) return true;

		serverPlayer.sendSystemMessage(Component.translatable("loot-ender.unbreakable"), true);
		return false;
	}

	/** Whether a blast leaves this block standing. */
	public static boolean spares(ServerLevel level, BlockPos pos) {
		return LootOpening.isLootContainer(level, pos);
	}

	/** Whether this hit on a vehicle is refused: loot on board, and not an op's hand. */
	public static boolean spares(Entity vehicle, DamageSource source) {
		if (!(vehicle instanceof ContainerEntity container) || container.getContainerLootTable() == null) return false;
		return !(source.getEntity() instanceof ServerPlayer player && isOp(player));
	}

	/**
	 * Whether a block's loot table stands for its contents when it is saved or loaded, as in the game.
	 * Not for a loot chest: its table is never rolled, so whatever has been put in beside it, through a
	 * chest joined to it or by a golem, has to be saved as well or it goes with the chunk.
	 */
	public static boolean tableStandsForContents(Object container, boolean hasTable) {
		return hasTable && !LootOpening.handsOutCopies(container);
	}

	/**
	 * Drops what was put into the loot chest here, which nobody opening it would be shown: they get their
	 * own copy. Its loot stays.
	 */
	public static void letGo(ServerLevel level, BlockPos pos) {
		if (!LootOpening.isLootContainer(level, pos) || !(level.getBlockEntity(pos) instanceof Container chest) || chest.isEmpty()) return;
		Containers.dropContents(level, pos, chest);
		chest.clearContent();
		chest.setChanged();
	}

	/** Whether hoppers and golems find no container here: a loot chest, or either half of a double with one in it. */
	public static boolean hides(ServerLevel level, BlockPos pos, BlockState state) {
		return LootOpening.isLootContainer(level, pos)
			|| state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
				&& LootOpening.isLootContainer(level, ChestBlock.getConnectedBlockPos(pos, state));
	}

	private static boolean isOp(ServerPlayer player) {
		return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}
}
