package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.model.ModelBabyDrowned;
import ganymedes01.etfuturum.client.model.ModelDrowned;
import ganymedes01.etfuturum.entities.EntityDrowned;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DrownedRenderer extends RenderBiped {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/drowned.png");
	private static final ResourceLocation BABY_TEXTURE = new ResourceLocation("textures/entity/drowned_baby.png");
	private static final ResourceLocation CLOTHES_TEXTURE = new ResourceLocation("textures/entity/drowned_overlay.png");
	private static final ResourceLocation BABY_CLOTHES_TEXTURE = new ResourceLocation("textures/entity/drowned_baby_overlay.png");
	private static final float CLOTHES_SIZE = 0.25F;
	private static final int CHEST_PASS = 1;

	private final ModelDrowned model = new ModelDrowned(0, false);
	private final ModelDrowned babyModel = new ModelBabyDrowned(0, false);
	private final ModelDrowned clothes = new ModelDrowned(CLOTHES_SIZE, false);
	private final ModelDrowned babyClothes = new ModelBabyDrowned(CLOTHES_SIZE, false);
	private final ModelDrowned armor = new ModelDrowned(1, true);
	private final ModelDrowned babyArmor = new ModelBabyDrowned(1, true);
	private final ModelDrowned leggings = new ModelDrowned(0.5F, true);
	private final ModelDrowned babyLeggings = new ModelBabyDrowned(0.5F, true);
	private ItemStack nautilusShell;

	public DrownedRenderer() {
		super(new ModelDrowned(0, false), 0.5F);
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		boolean isBaby = entity.isChild();
		mainModel = modelBipedMain = isBaby ? babyModel : model;
		field_82423_g = isBaby ? babyArmor : armor;
		field_82425_h = isBaby ? babyLeggings : leggings;
		super.doRender(entity, x, y, z, yaw, partialTicks);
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
		if (!entity.isInvisible()) {
			ModelDrowned layer = getClothes(entity);
			layer.setLivingAnimations(entity, limbSwing, limbSwingAmount, age - entity.ticksExisted);
			bindTexture(entity.isChild() ? BABY_CLOTHES_TEXTURE : CLOTHES_TEXTURE);
			layer.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		}
	}

	/**
	 * Draws the clothes in red too when it is hurt.
	 */
	@Override
	protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		int result = super.inheritRenderPass(entity, pass, partialTicks);
		if (result < 0 && pass == CHEST_PASS && !entity.isInvisible()) {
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
		if (((EntityDrowned) entity).hasNautilusShell() && ModItems.NAUTILUS_SHELL.isEnabled()) {
			renderNautilusShell(entity);
		}
	}

	private void renderNautilusShell(EntityLiving entity) {
		if (nautilusShell == null) {
			nautilusShell = ModItems.NAUTILUS_SHELL.newItemStack();
		}
		GL11.glPushMatrix();
		modelBipedMain.bipedLeftArm.postRender(0.0625F);
		GL11.glTranslatef(entity.isChild() ? -0.0625F : 0.0625F, 0.4375F, 0.0625F);
		GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
		GL11.glScalef(0.375F, 0.375F, 0.375F);
		GL11.glRotatef(60, 0, 0, 1);
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(20, 0, 0, 1);
		renderManager.itemRenderer.renderItem(entity, nautilusShell, 0);
		GL11.glPopMatrix();
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		EntityDrowned drowned = (EntityDrowned) entity;
		if (drowned.isTurningIntoZombie()) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
		float swimAmount = drowned.getSwimAmount(partialTicks);
		if (swimAmount > 0) {
			float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
			GL11.glTranslatef(0, entity.height / 2, 0);
			GL11.glRotatef((-10 - pitch) * swimAmount, 1, 0, 0);
			GL11.glTranslatef(0, -entity.height / 2, 0);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return ((EntityLivingBase) entity).isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
