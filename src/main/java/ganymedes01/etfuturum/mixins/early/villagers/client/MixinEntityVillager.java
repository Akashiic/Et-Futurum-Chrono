package ganymedes01.etfuturum.mixins.early.villagers.client;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager extends EntityAgeable {

	/** As far away as other mobs of the size that it has when it is awake. */
	@Unique
	private static final double SLEEPER_RENDER_DISTANCE = 64;

	private MixinEntityVillager(World world) {
		super(world);
	}

	/** The small box of a sleeping one would make it vanish a few blocks away. */
	@Override
	public boolean isInRangeToRenderDist(double distanceSq) {
		if (isPlayerSleeping()) {
			double range = SLEEPER_RENDER_DISTANCE * renderDistanceWeight;
			return distanceSq < range * range;
		}
		return super.isInRangeToRenderDist(distanceSq);
	}

	@Shadow
	private void generateRandomParticles(String name) {
	}

	/** Villagers sweat during raids. */
	@Inject(method = "handleHealthUpdate", at = @At("HEAD"), cancellable = true)
	private void showSweat(byte state, CallbackInfo ci) {
		if (state == 42) {
			generateRandomParticles("splash");
			ci.cancel();
		}
	}
}
