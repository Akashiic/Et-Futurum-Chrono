package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelAllay;
import ganymedes01.etfuturum.entities.EntityAllay;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class AllayRenderer extends AnimatedMobRenderer<EntityAllay> {

	private static final ResourceLocation TEXTURE = getTexture("allay");
	private static final float MODEL_SCALE = 0.0625F;

	private final ModelAllay model;

	public AllayRenderer() {
		this(new ModelAllay());
	}

	private AllayRenderer(ModelAllay model) {
		super(model, 0.4F);
		this.model = model;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityAllay allay) {
		return TEXTURE;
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
			model.moveToHands(MODEL_SCALE);
			MobEquipmentRenderer.renderInHand(entity, stack);
			GL11.glPopMatrix();
		}
	}
}
