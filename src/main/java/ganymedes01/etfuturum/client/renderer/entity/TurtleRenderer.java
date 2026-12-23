package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelTurtle;
import ganymedes01.etfuturum.entities.EntityTurtle;
import net.minecraft.util.ResourceLocation;

public class TurtleRenderer extends AnimatedMobRenderer<EntityTurtle> {

	private static final ResourceLocation TEXTURE = getTexture("turtle_adult");
	private static final ResourceLocation BABY_TEXTURE = getTexture("turtle_baby");

	public TurtleRenderer() {
		super(ModelTurtle.createAdult(), ModelTurtle.createBaby(), 0.7F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityTurtle turtle) {
		return turtle.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
