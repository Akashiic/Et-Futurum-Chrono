package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelArmadillo;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import net.minecraft.util.ResourceLocation;

public class ArmadilloRenderer extends AnimatedMobRenderer<EntityArmadillo> {

	private static final ResourceLocation TEXTURE = getTexture("armadillo");
	private static final ResourceLocation BABY_TEXTURE = getTexture("armadillo_baby");

	public ArmadilloRenderer() {
		super(ModelArmadillo.createAdult(), ModelArmadillo.createBaby(), 0.4F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityArmadillo armadillo) {
		return armadillo.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
