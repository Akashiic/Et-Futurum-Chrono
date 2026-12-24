package ganymedes01.etfuturum.mixins.early.gamerules;

import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic {

	@Shadow
	public abstract World getSpawnerWorld();

	@Inject(method = "updateSpawner", at = @At("HEAD"), cancellable = true)
	private void stopSpawner(CallbackInfo ci) {
		World world = getSpawnerWorld();
		if (!world.isRemote && !ModernGameRule.SPAWNER_BLOCKS.isEnabled(world)) {
			ci.cancel();
		}
	}
}
