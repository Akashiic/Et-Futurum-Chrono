package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;

public class BrownMooshroomRenderer extends MooshroomRenderer {

	private static final ResourceLocation mooshroomTextures = new ResourceLocation("textures/entity/cow/brown_mooshroom.png");

	public BrownMooshroomRenderer() {
		super("brown");
	}

	@Override
	protected ResourceLocation getAdultTexture(EntityMooshroom p_110775_1_) {
		return mooshroomTextures;
	}

	@Override
	protected Block getMushroom() {
		return Blocks.brown_mushroom;
	}
}
