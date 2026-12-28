package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelArmorStand;
import ganymedes01.etfuturum.client.model.ModelArmorStandArmor;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class ArmourStandRenderer extends RenderBiped {

	private static final float WOBBLE_TIME = 5;
	private static final ResourceLocation TEXTURE_ARMOUR_STAND = new ResourceLocation("textures/entity/armorstand/wood.png");

	public ArmourStandRenderer() {
		super(new ModelArmorStand(), 0.0F);
		modelBipedMain = (ModelBiped) mainModel;
		field_82423_g = new ModelArmorStandArmor(1.0F); // modelArmourChestplate
		field_82425_h = new ModelArmorStandArmor(0.5F);
	}

	@Override
	protected void func_82421_b() {
		field_82423_g = new ModelArmorStandArmor(1.0F); // modelArmourChestplate
		field_82425_h = new ModelArmorStandArmor(0.5F);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float x, float y, float z) {
		OpenGLHelper.rotate(180.0F - y, 0.0F, 1.0F, 0.0F);
		float time = ((EntityArmourStand) entity).getTimeSinceHit(z);
		if (time < WOBBLE_TIME) {
			OpenGLHelper.rotate(MathHelper.sin(time / 1.5F * (float) Math.PI) * 3, 0, 1, 0);
		}
	}

	/**
	 * Unlike those of mobs, the name does not appear when someone looks at it.
	 */
	@Override
	protected boolean func_110813_b(EntityLiving entity) {
		return super.func_110813_b(entity) && entity.getAlwaysRenderNameTagForRender();
	}

	/**
	 * Things are held where the arm would be, also if the stand doesn't show its arms.
	 */
	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		boolean showsArm = modelBipedMain.bipedRightArm.showModel;
		modelBipedMain.bipedRightArm.showModel = true;
		super.renderEquippedItems(entity, partialTicks);
		modelBipedMain.bipedRightArm.showModel = showsArm;
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE_ARMOUR_STAND;
	}
}