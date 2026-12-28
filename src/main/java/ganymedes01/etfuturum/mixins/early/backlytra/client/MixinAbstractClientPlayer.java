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
}
