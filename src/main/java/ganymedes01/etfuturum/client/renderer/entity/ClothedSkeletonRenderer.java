package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * For skeletons with a second layer. It is not one of the render passes because the armor needs all of them.
 */
public abstract class ClothedSkeletonRenderer extends RenderSkeleton {

	private static final int CHEST_PASS = 1;

	private final ResourceLocation texture;
	private final ResourceLocation clothesTexture;
	private final ModelBiped clothes;

	protected ClothedSkeletonRenderer(ModelBiped model, String name, float clothesSize) {
		mainModel = modelBipedMain = model;
		texture = new ResourceLocation("textures/entity/" + name + ".png");
		clothesTexture = new ResourceLocation("textures/entity/" + name + "_overlay.png");
		clothes = new ModelZombie(clothesSize, true);
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		if (!entity.isInvisible()) {
			clothes.onGround = mainModel.onGround;
			clothes.isRiding = mainModel.isRiding;
			clothes.isChild = mainModel.isChild;
			clothes.isSneak = modelBipedMain.isSneak;
			clothes.aimedBow = modelBipedMain.aimedBow;
			clothes.heldItemRight = modelBipedMain.heldItemRight;
			bindTexture(clothesTexture);
			clothes.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		}
	}

	/**
	 * Draws the clothes in red too when the skeleton is hurt.
	 */
	@Override
	protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		int result = super.inheritRenderPass(entity, pass, partialTicks);
		if (result < 0 && pass == CHEST_PASS && !entity.isInvisible()) {
			setRenderPassModel(clothes);
			return 1;
		}
		return result;
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return texture;
	}
}
