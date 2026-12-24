package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelLamb;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSheep1;
import net.minecraft.client.model.ModelSheep2;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;

/**
 * Renders the sheep of Minecraft, whose babies have a model of their own.
 */
public class ModernSheepRenderer extends RenderSheep {

	private static final ResourceLocation BABY_TEXTURE = new ResourceLocation("textures/entity/sheep_baby.png");
	private static final ResourceLocation BABY_WOOL_TEXTURE = new ResourceLocation("textures/entity/sheep_wool_baby.png");

	private final ModelBase adultModel = mainModel;
	private final ModelBase adultWoolModel = renderPassModel;
	private final ModelBase babyModel = new ModelLamb();

	public ModernSheepRenderer() {
		super(new ModelSheep2(), new ModelSheep1(), 0.7F);
	}

	@Override
	public void doRender(EntityLiving sheep, double x, double y, double z, float yaw, float partialTicks) {
		boolean isBaby = sheep.isChild();
		mainModel = isBaby ? babyModel : adultModel;
		setRenderPassModel(isBaby ? babyModel : adultWoolModel);
		super.doRender(sheep, x, y, z, yaw, partialTicks);
	}

	@Override
	protected int shouldRenderPass(EntitySheep sheep, int pass, float partialTicks) {
		int result = super.shouldRenderPass(sheep, pass, partialTicks);
		if (result > 0 && sheep.isChild()) {
			bindTexture(BABY_WOOL_TEXTURE);
		}
		return result;
	}

	@Override
	protected ResourceLocation getEntityTexture(EntitySheep sheep) {
		return sheep.isChild() ? BABY_TEXTURE : super.getEntityTexture(sheep);
	}
}
