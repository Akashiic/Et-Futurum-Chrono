package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelIllager;
import ganymedes01.etfuturum.entities.EntityIllager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * For all illagers, with what they have in their hand and on their head.
 */
public class IllagerRenderer<T extends EntityIllager> extends AnimatedMobRenderer<T> {

	private static final float SCALE = 0.9375F;

	protected final ModelIllager<T> model;
	private final ResourceLocation texture;

	/**
	 * @param texture What its texture is called
	 */
	public IllagerRenderer(String texture) {
		this(new ModelIllager<>(), texture);
	}

	private IllagerRenderer(ModelIllager<T> model, String texture) {
		super(model, 0.5F);
		this.model = model;
		this.texture = getTexture(texture);
	}

	@Override
	protected ResourceLocation getMobTexture(T entity) {
		return texture;
	}

	protected boolean showsHeldItem(T entity) {
		EntityIllager.ArmPose pose = entity.getArmPose();
		return pose != EntityIllager.ArmPose.CROSSED && pose != EntityIllager.ArmPose.CELEBRATING;
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		GL11.glScalef(SCALE, SCALE, SCALE);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		T illager = (T) entity;
		MobEquipmentRenderer.renderOnHead(illager, illager.func_130225_q/*getCurrentArmor*/(3), model.head);
		if (showsHeldItem(illager)) {
			MobEquipmentRenderer.renderInHand(illager, illager.getHeldItem(), model.rightArm);
		}
	}
}
