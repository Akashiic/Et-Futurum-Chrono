package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelPiglin;
import ganymedes01.etfuturum.entities.EntityAbstractPiglin;
import ganymedes01.etfuturum.entities.EntityPiglin;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Renders everything that looks like a piglin.
 */
public class PiglinRenderer extends RenderBiped {

	private static final float PIXEL = 0.0625F;
	private static final float BABY_ITEM_SCALE = 0.5F;

	private final ResourceLocation adultTexture;
	private final ResourceLocation babyTexture;
	private final ModelPiglin[] skins = {ModelPiglin.createSkin(false), ModelPiglin.createSkin(true)};
	private final ModelPiglin[] outerArmor = {ModelPiglin.createArmor(false, 1), ModelPiglin.createArmor(true, 1)};
	private final ModelPiglin[] innerArmor = {ModelPiglin.createArmor(false, 0.5F), ModelPiglin.createArmor(true, 0.5F)};
	private final BabyArmorRenderer babyArmor = BabyArmorRenderer.createPiglin(outerArmor[1], innerArmor[1]);

	/**
	 * @param babyTexture Can be null if there are no babies
	 */
	public PiglinRenderer(String adultTexture, String babyTexture) {
		super(new ModelBiped(), 0.5F);
		this.adultTexture = AnimatedMobRenderer.getTexture(adultTexture);
		this.babyTexture = babyTexture == null ? this.adultTexture : AnimatedMobRenderer.getTexture(babyTexture);
		setModels(false);
	}

	private void setModels(boolean isBaby) {
		int index = isBaby ? 1 : 0;
		mainModel = modelBipedMain = skins[index];
		field_82423_g/*modelArmorChestplate*/ = outerArmor[index];
		field_82425_h/*modelArmor*/ = innerArmor[index];
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		setModels(entity.isChild());
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (entity instanceof EntityAbstractPiglin piglin && piglin.isConverting()) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	protected int shouldRenderPass(EntityLiving entity, int pass, float partialTicks) {
		int result = super.shouldRenderPass(entity, pass, partialTicks);
		if (result > 0 && entity.isChild()) {
			setRenderPassModel(babyArmor.bind(entity, pass, renderPassModel));
		}
		return result;
	}

	/**
	 * MCP name: {@code bindSecondArmorLayer}
	 */
	@Override
	protected void func_82408_c(EntityLiving entity, int pass, float partialTicks) {
		super.func_82408_c(entity, pass, partialTicks);
		babyArmor.bindOverlay(entity, pass, renderPassModel);
	}

	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		GL11.glColor3f(1, 1, 1);
		ItemStack helmet = entity.func_130225_q/*getCurrentArmor*/(3);
		if (helmet != null && !(helmet.getItem() instanceof ItemArmor)) {
			MobEquipmentRenderer.renderOnHead(entity, helmet, modelBipedMain.bipedHead);
		}
		renderInHand(entity, entity.getHeldItem(), modelBipedMain.bipedRightArm, false);
		if (entity instanceof EntityPiglin piglin) {
			renderInHand(entity, piglin.getOffhandItem(), modelBipedMain.bipedLeftArm, true);
		}
	}

	private static void renderInHand(EntityLiving entity, ItemStack stack, ModelRenderer arm, boolean isLeft) {
		if (stack == null) {
			return;
		}
		GL11.glPushMatrix();
		arm.postRender(PIXEL);
		if (isLeft) {
			GL11.glScalef(-1, 1, 1);
		}
		if (entity.isChild()) {
			GL11.glScalef(BABY_ITEM_SCALE, BABY_ITEM_SCALE, BABY_ITEM_SCALE);
		}
		MobEquipmentRenderer.renderInHand(entity, stack);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityLiving entity) {
		return entity.isChild() ? babyTexture : adultTexture;
	}
}
