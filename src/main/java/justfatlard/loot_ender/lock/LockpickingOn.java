package justfatlard.loot_ender.lock;

import com.mojang.serialization.MapCodec;
import justfatlard.loot_ender.LootEnderConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

/** {@code loot-ender:lockpicking}: whether locks are on, so nobody is sold a pick with nothing to open. */
public record LockpickingOn() implements LootItemCondition {
	private static final MapCodec<LockpickingOn> CODEC = MapCodec.unit(new LockpickingOn());

	public static void register() {
		Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, Identifier.fromNamespaceAndPath("loot-ender", "lockpicking"), CODEC);
	}

	@Override
	public MapCodec<LockpickingOn> codec() {
		return CODEC;
	}

	@Override
	public boolean test(LootContext context) {
		return LootEnderConfig.lockpicking();
	}

	/** Never constant: an op can switch locks while the server runs. */
	@Override
	public @Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
		return null;
	}

	@Override
	public void validate(ValidationContext context) {}
}
