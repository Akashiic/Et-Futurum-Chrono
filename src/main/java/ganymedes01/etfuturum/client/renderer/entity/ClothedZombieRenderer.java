package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBabyDrowned;
import ganymedes01.etfuturum.client.model.ModelDrowned;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * For zombies with a second layer, whose babies have a model of their own.
 */
public abstract class ClothedZombieRenderer extends RenderBiped {

	private static final float CLOTHES_SIZE = 0.25F;
	private static final int CHEST_PASS = 1;

	private final ResourceLocation texture;
	private final ResourceLocation babyTexture;
	private final ResourceLocation clothesTexture;
	private final ResourceLocation babyClothesTexture;
	private final ModelDrowned model = new ModelDrowned(0, false);
	private final ModelDrowned babyModel = new ModelBabyDrowned(0, false);
	private final ModelDrowned clothes = new ModelDrowned(CLOTHES_SIZE, false);
	private final ModelDrowned babyClothes = new ModelBabyDrowned(CLOTHES_SIZE, false);
	private final ModelDrowned armor = new ModelDrowned(1, true);
	private final ModelDrowned babyArmor = new ModelBabyDrowned(1, true);
	private final ModelDrowned leggings = new ModelDrowned(0.5F, true);
	private final ModelDrowned babyLeggings = new ModelBabyDrowned(0.5F, true);

	protected ClothedZombieRenderer(String name, boolean haveBabiesClothes) {
		super(new ModelDrowned(0, false), 0.5F);
		texture = new ResourceLocation("textures/entity/" + name + ".png");
		babyTexture = new ResourceLocation("textures/entity/" + name + "_baby.png");
		clothesTexture = new ResourceLocation("textures/entity/" + name + "_overlay.png");
		babyClothesTexture = haveBabiesClothes ? new ResourceLocation("textures/entity/" + name + "_baby_overlay.png") : null;
	}

	protected abstract boolean isShaking(EntityLivingBase entity);

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		boolean isBaby = entity.isChild();
		mainModel = modelBipedMain = isBaby ? babyModel : model;
		field_82423_g = isBaby ? babyArmor : armor;
		field_82425_h = isBaby ? babyLeggings : leggings;
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	private boolean hasClothes(EntityLivingBase entity) {
		return !entity.isInvisible() && (babyClothesTexture != null || !entity.isChild());
	}

	private ModelDrowned getClothes(EntityLivingBase entity) {
		ModelDrowned layer = entity.isChild() ? babyClothes : clothes;
		layer.onGround = mainModel.onGround;
		layer.isRiding = mainModel.isRiding;
		layer.isChild = mainModel.isChild;
		layer.isSneak = modelBipedMain.isSneak;
		layer.heldItemRight = modelBipedMain.heldItemRight;
		return layer;
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		if (hasClothes(entity)) {
			ModelDrowned layer = getClothes(entity);
			layer.setLivingAnimations(entity, limbSwing, limbSwingAmount, age - entity.ticksExisted);
			bindTexture(entity.isChild() ? babyClothesTexture : clothesTexture);
			layer.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		}
	}

	/**
	 * Draws the clothes in red too when it is hurt.
	 */
	@Override
	protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		int result = super.inheritRenderPass(entity, pass, partialTicks);
		if (result < 0 && pass == CHEST_PASS && hasClothes(entity)) {
			setRenderPassModel(getClothes(entity));
			return 1;
		}
		return result;
	}

	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		// The model of babies is not a smaller one, so the item doesn't have to follow that
		mainModel.isChild = false;
		super.renderEquippedItems(entity, partialTicks);
		mainModel.isChild = entity.isChild();
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (isShaking(entity)) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return ((EntityLivingBase) entity).isChild() ? babyTexture : texture;
	}
}
