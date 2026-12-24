package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelCat;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.ResourceLocation;

/**
 * Renders the ocelots of Minecraft and the cats they become in this version, whose babies have a model of their own.
 */
public class ModernOcelotRenderer extends RenderOcelot {

	private static final ResourceLocation[] BABY_TEXTURES = {getTexture("ocelot_baby"), getTexture("cat_baby_all_black"), getTexture("cat_baby_red"), getTexture("cat_baby_siamese")};

	private final ModelBase adultModel = mainModel;
	private final ModelBase babyModel = new ModelCat<EntityOcelot>(true, false);

	public ModernOcelotRenderer() {
		super(new ModelOcelot(), 0.4F);
	}

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/entity/" + name + ".png");
	}

	@Override
	public void doRender(EntityOcelot ocelot, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = ocelot.isChild() ? babyModel : adultModel;
		super.doRender(ocelot, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityOcelot ocelot, float partialTicks) {
		if (!ocelot.isChild()) {
			super.preRenderCallback(ocelot, partialTicks);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityOcelot ocelot) {
		if (!ocelot.isChild()) {
			return super.getEntityTexture(ocelot);
		}
		int skin = ocelot.getTameSkin();
		return BABY_TEXTURES[skin > 0 && skin < BABY_TEXTURES.length ? skin : 0];
	}
}
