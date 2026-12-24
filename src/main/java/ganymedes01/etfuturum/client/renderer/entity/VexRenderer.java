package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelVex;
import ganymedes01.etfuturum.entities.EntityVex;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class VexRenderer extends AnimatedMobRenderer<EntityVex> {

	private static final ResourceLocation TEXTURE = getTexture("vex");
	private static final ResourceLocation CHARGING_TEXTURE = getTexture("vex_charging");
	private static final float MODEL_SCALE = 0.0625F;
	private static final float ITEM_SCALE = 0.55F;

	private final ModelVex model;

	public VexRenderer() {
		this(new ModelVex());
	}

	private VexRenderer(ModelVex model) {
		super(model, 0.3F);
		this.model = model;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityVex vex) {
		return vex.isCharging() ? CHARGING_TEXTURE : TEXTURE;
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		OpenGLHelper.disableBlend();
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		ItemStack stack = entity.getHeldItem();
		if (stack != null) {
			GL11.glPushMatrix();
			model.moveToHand(MODEL_SCALE);
			GL11.glScalef(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
			GL11.glTranslatef(0.046875F, -0.15625F, 0.078125F);
			MobEquipmentRenderer.renderInHand(entity, stack);
			GL11.glPopMatrix();
		}
	}
}
