package justfatlard.loot_ender.mixin;

import justfatlard.loot_ender.LootGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A copper golem puts nothing into a loot chest, for the reason a hopper does not (see {@link LootHopperMixin}). */
@Mixin(TransportItemsBetweenContainers.TransportItemTarget.class)
public abstract class LootGolemMixin {

	@Inject(method = "isPossibleTarget", at = @At("HEAD"), cancellable = true, require = 1)
	private static void lootender$hideLoot(BlockEntity blockEntity, BlockState state, Level level, BlockPos pos,
			CallbackInfoReturnable<Boolean> cir) {
		if (level instanceof ServerLevel serverLevel && LootGuard.hides(serverLevel, pos, state)) cir.setReturnValue(false);
	}
}
