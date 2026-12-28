package ganymedes01.etfuturum.mixins.early.backlytra.client;

import ganymedes01.etfuturum.client.renderer.entity.elytra.ElytraAnimation;
import ganymedes01.etfuturum.client.renderer.entity.elytra.IElytraAnimated;
import net.minecraft.client.entity.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AbstractClientPlayer.class)
public class MixinAbstractClientPlayer implements IElytraAnimated {

	@Unique
	private final ElytraAnimation etfuturum$elytraAnimation = new ElytraAnimation();

	@Override
	public ElytraAnimation etfuturum$getElytraAnimation() {
		return etfuturum$elytraAnimation;
	}

	@Unique
	private ElytraAnimation etfuturum$getUpdatedElytraAnimation() {
		etfuturum$elytraAnimation.update((AbstractClientPlayer) (Object) this);
		return etfuturum$elytraAnimation;
	}

	/**
	 * Futura 3D finds this one and the next two by their names, for the wings of its models.
	 */
	@SuppressWarnings("unused")
	public float getRotateElytraX() {
		return etfuturum$getUpdatedElytraAnimation().getPitch(1);
	}

	@SuppressWarnings("unused")
	public float getRotateElytraY() {
		return etfuturum$getUpdatedElytraAnimation().getYaw(1);
	}

	@SuppressWarnings("unused")
	public float getRotateElytraZ() {
		return etfuturum$getUpdatedElytraAnimation().getRoll(1);
	}
}
