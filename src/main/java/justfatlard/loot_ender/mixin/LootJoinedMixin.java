package justfatlard.loot_ender.mixin;

import justfatlard.loot_ender.LootGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An ordinary chest joined to a loot chest takes what was kept in both halves with it when it goes. */
@Mixin(BlockEntity.class)
public abstract class LootJoinedMixin {
	@Shadow
	protected Level level;

	@Inject(method = "preRemoveSideEffects", at = @At("HEAD"), require = 1)
	private void lootender$letGoOfBothHalves(BlockPos pos, BlockState state, CallbackInfo ci) {
		if (this.level instanceof ServerLevel serverLevel && state.getBlock() instanceof ChestBlock
				&& state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
			LootGuard.letGo(serverLevel, ChestBlock.getConnectedBlockPos(pos, state));
		}
	}
}
