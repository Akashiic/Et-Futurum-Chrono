package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.WolfPupModel;
import ganymedes01.etfuturum.storage.AnimalVariant;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws wolves in the fur of their variant. Grown wolves without one keep the textures they always had.
 */
public class WolfVariantRenderer extends RenderWolf {

	private static final ResourceLocation COLLAR = new ResourceLocation("textures/entity/wolf/wolf_collar.png");
	private static final ResourceLocation PUP_COLLAR = new ResourceLocation("textures/entity/wolf_collar_baby.png");
	private static final int SHAKING_PASS = 0;

	private final ModelBase wolfModel;
	private final ModelBase wolfPassModel;
	private final ModelBase pupModel = new WolfPupModel();
	private final ModelBase pupPassModel = new WolfPupModel();
	private final Map<String, ResourceLocation> textures = new HashMap<>();
	private boolean isDrawingPup;

	public WolfVariantRenderer() {
		super(new ModelWolf(), new ModelWolf(), 0.5F);
		wolfModel = mainModel;
		wolfPassModel = renderPassModel;
	}

	private static boolean isPup(EntityWolf wolf) {
		return wolf.isChild() && AnimalVariant.get(wolf) != null;
	}

	@Override
	public void doRender(EntityLiving wolf, double x, double y, double z, float yaw, float partialTicks) {
		boolean isPup = isPup((EntityWolf) wolf);
		mainModel = isPup ? pupModel : wolfModel;
		setRenderPassModel(isPup ? pupPassModel : wolfPassModel);
		super.doRender(wolf, x, y, z, yaw, partialTicks);
	}

	@Override
	protected int shouldRenderPass(EntityWolf wolf, int pass, float partialTicks) {
		isDrawingPup = isPup(wolf);
		int result = super.shouldRenderPass(wolf, pass, partialTicks);
		isDrawingPup = false;
		if (result > 0 && pass == SHAKING_PASS) {
			bindTexture(getEntityTexture(wolf));
		}
		return result;
	}

	/**
	 * The texture has to be there before it is dyed.
	 */
	@Override
	protected void bindTexture(ResourceLocation texture) {
		super.bindTexture(isDrawingPup && texture.equals(COLLAR) ? PUP_COLLAR : texture);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityWolf wolf) {
		AnimalVariant data = AnimalVariant.get(wolf);
		String variant = data != null && AnimalVariant.WOLVES.contains(data.getName()) ? data.getName() : AnimalVariant.DEFAULT;
		if (data == null || !wolf.isChild() && variant.equals(AnimalVariant.DEFAULT)) {
			return super.getEntityTexture(wolf);
		}
		String mood = wolf.isTamed() ? "_tame" : wolf.isAngry() ? "_angry" : "";
		return textures.computeIfAbsent((variant.isEmpty() ? "" : "_") + variant + mood + (wolf.isChild() ? "_baby" : ""),
				name -> new ResourceLocation("textures/entity/wolf" + name + ".png"));
	}
}
