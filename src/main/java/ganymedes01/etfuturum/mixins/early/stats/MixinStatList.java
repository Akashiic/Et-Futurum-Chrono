package ganymedes01.etfuturum.mixins.early.stats;

import net.minecraft.entity.EntityList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A mod can add a spawn egg for a mob that already has its statistics, like NotEnoughItems when a world is opened. A second statistic with the
 * same name would stop the game.
 */
@Mixin(StatList.class)
public class MixinStatList {

	@Inject(method = "func_151182_a", at = @At("HEAD"), cancellable = true)
	private static void etfuturum$keepKilled(EntityList.EntityEggInfo egg, CallbackInfoReturnable<StatBase> cir) {
		etfuturum$keep("stat.killEntity.", egg, cir);
	}

	@Inject(method = "func_151176_b", at = @At("HEAD"), cancellable = true)
	private static void etfuturum$keepKilledBy(EntityList.EntityEggInfo egg, CallbackInfoReturnable<StatBase> cir) {
		etfuturum$keep("stat.entityKilledBy.", egg, cir);
	}

	private static void etfuturum$keep(String id, EntityList.EntityEggInfo egg, CallbackInfoReturnable<StatBase> cir) {
		StatBase stat = StatList.func_151177_a(id + EntityList.getStringFromID(egg.spawnedID));
		if (stat != null) {
			cir.setReturnValue(stat);
		}
	}
}
