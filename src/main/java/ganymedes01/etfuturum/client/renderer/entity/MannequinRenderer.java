package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelPlayer;
import ganymedes01.etfuturum.client.renderer.entity.elytra.ModelElytra;
import ganymedes01.etfuturum.client.skins.MannequinSkins;
import ganymedes01.etfuturum.core.utils.helpers.TextComponents;
import ganymedes01.etfuturum.entities.EntityMannequin;
import ganymedes01.etfuturum.entities.EntityMannequin.Layer;
import ganymedes01.etfuturum.entities.EntityMannequin.Pose;
import ganymedes01.etfuturum.items.equipment.ItemArmorElytra;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class MannequinRenderer extends RenderBiped {

	private static final float PI = (float) Math.PI;
	private static final float PLAYER_SCALE = 0.9375F;
	private static final float PIXEL = 0.0625F;
	private static final float SHADOW_SIZE = 0.5F;
	private static final int DESCRIPTION_RANGE = 10;
	private static final float DESCRIPTION_HEIGHT = 9 * 1.15F * 0.025F;
	/** Swimmers stretch their arms, turn them around and pull them back again. */
	private static final float SWIM_CYCLE = 26;
	private static final float SWIM_TURN = 14;
	private static final float SWIM_PULL = 22;
	private static final float SWIM_WIDTH = 1.8707964F;
	private static final ResourceLocation ELYTRA = new ResourceLocation("textures/entity/elytra.png");

	private final ModelPlayer wideModel = new Body(false);
	private final ModelPlayer slimModel = new Body(true);
	private final ModelElytra elytraModel = new ModelElytra();

	public MannequinRenderer() {
		super(new Body(false), SHADOW_SIZE);
	}

	private static class Body extends ModelPlayer {

		private Body(boolean slim) {
			super(0, slim);
		}

		@Override
		public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
			super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
			pose(this, limbSwing, limbSwingAmount, entity);
		}
	}

	private static class Armor extends ModelBiped {

		private Armor(float size) {
			super(size);
		}

		@Override
		public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
			super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
			pose(this, limbSwing, limbSwingAmount, entity);
		}
	}

	private static void pose(ModelBiped model, float limbSwing, float limbSwingAmount, Entity entity) {
		Pose pose = entity instanceof EntityMannequin mannequin ? mannequin.getPose() : Pose.STANDING;
		if (pose != Pose.SWIMMING && pose != Pose.FALL_FLYING) {
			return;
		}
		model.bipedHead.rotateAngleX = model.bipedHeadwear.rotateAngleX = -PI / 4;
		if (pose == Pose.FALL_FLYING) {
			return;
		}
		float time = limbSwing % SWIM_CYCLE;
		float raise = 0;
		float spread = 0;
		if (time < SWIM_TURN) {
			spread = SWIM_WIDTH * (65 * time - time * time) / (65 * SWIM_TURN - SWIM_TURN * SWIM_TURN);
		} else if (time < SWIM_PULL) {
			float progress = (time - SWIM_TURN) / (SWIM_PULL - SWIM_TURN);
			raise = PI / 2 * progress;
			spread = SWIM_WIDTH * (1 - progress);
		} else {
			raise = PI / 2 * (1 - (time - SWIM_PULL) / (SWIM_CYCLE - SWIM_PULL));
		}
		model.bipedLeftArm.rotateAngleX = model.bipedRightArm.rotateAngleX = raise;
		model.bipedLeftArm.rotateAngleY = model.bipedRightArm.rotateAngleY = PI;
		model.bipedLeftArm.rotateAngleZ = PI + spread;
		model.bipedRightArm.rotateAngleZ = PI - spread;
		model.bipedLeftLeg.rotateAngleX = 0.3F * MathHelper.cos(limbSwing / 3 + PI);
		model.bipedRightLeg.rotateAngleX = 0.3F * MathHelper.cos(limbSwing / 3);
	}

	@Override
	protected void func_82421_b() {
		field_82423_g = new Armor(1);
		field_82425_h = new Armor(0.5F);
	}

	private static MannequinSkins.Skin getSkin(EntityMannequin entity) {
		if (entity.getSkin() == null) {
			entity.setSkin(MannequinSkins.get(entity.getProfile()));
		}
		return (MannequinSkins.Skin) entity.getSkin();
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		EntityMannequin mannequin = (EntityMannequin) entity;
		ModelPlayer model = getSkin(mannequin).isSlim() ? slimModel : wideModel;
		mainModel = modelBipedMain = model;
		model.isChild = false;
		model.bipedHeadwear.showModel = mannequin.isLayerVisible(Layer.HAT);
		model.bipedBodyWear.showModel = mannequin.isLayerVisible(Layer.JACKET);
		model.bipedLeftArmwear.showModel = mannequin.isLayerVisible(Layer.LEFT_SLEEVE);
		model.bipedRightArmwear.showModel = mannequin.isLayerVisible(Layer.RIGHT_SLEEVE);
		model.bipedLeftLegwear.showModel = mannequin.isLayerVisible(Layer.LEFT_PANTS_LEG);
		model.bipedRightLegwear.showModel = mannequin.isLayerVisible(Layer.RIGHT_PANTS_LEG);
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void func_82420_a(EntityLiving entity, ItemStack stack) {
		super.func_82420_a(entity, stack);
		EntityMannequin mannequin = (EntityMannequin) entity;
		int main = stack == null ? 0 : 1;
		int off = mannequin.getOffhandItem() == null ? 0 : 1;
		for (ModelBiped model : new ModelBiped[]{modelBipedMain, field_82423_g, field_82425_h}) {
			model.heldItemRight = mannequin.isLeftHanded() ? off : main;
			model.heldItemLeft = mannequin.isLeftHanded() ? main : off;
		}
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		GL11.glScalef(PLAYER_SCALE, PLAYER_SCALE, PLAYER_SCALE);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		Pose pose = ((EntityMannequin) entity).getPose();
		if (pose == Pose.SLEEPING && entity.deathTime == 0) {
			GL11.glRotatef(yaw, 0, 1, 0);
			GL11.glRotatef(90, 0, 0, 1);
			GL11.glRotatef(270, 0, 1, 0);
			return;
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
		if (pose == Pose.SWIMMING) {
			GL11.glRotatef(entity.isInWater() ? -90 - entity.rotationPitch : -90, 1, 0, 0);
			GL11.glTranslatef(0, -1, 0.3F);
		} else if (pose == Pose.FALL_FLYING) {
			GL11.glRotatef(-90 - entity.rotationPitch, 1, 0, 0);
		}
	}

	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		EntityMannequin mannequin = (EntityMannequin) entity;
		GL11.glColor3f(1, 1, 1);
		GL11.glPushMatrix();
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		try {
			renderBack(mannequin);
			MobEquipmentRenderer.renderOnHead(entity, entity.getEquipmentInSlot(4), modelBipedMain.bipedHead);
			ItemStack main = entity.getHeldItem();
			ItemStack off = mannequin.getOffhandItem();
			MobEquipmentRenderer.renderInHand(entity, mannequin.isLeftHanded() ? off : main, modelBipedMain.bipedRightArm);
			modelBipedMain.bipedLeftArm.postRender(PIXEL);
			GL11.glScalef(-1, 1, 1);
			MobEquipmentRenderer.renderInHand(entity, mannequin.isLeftHanded() ? main : off);
		} catch (RuntimeException e) {
			//Items can have data that nothing but a command gives them
			DisplayRenderer.recover(depth);
			GL11.glDisable(GL11.GL_CULL_FACE);
		}
		GL11.glPopMatrix();
		GL11.glColor3f(1, 1, 1);
	}

	private void renderBack(EntityMannequin entity) {
		MannequinSkins.Skin skin = getSkin(entity);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, 0.125F);
		if (ItemArmorElytra.getElytra(entity) != null) {
			ResourceLocation cape = entity.isLayerVisible(Layer.CAPE) ? skin.getCape() : null;
			bindTexture(skin.getElytra() != null ? skin.getElytra() : cape != null ? cape : ELYTRA);
			elytraModel.setRotationAngles(0, 0, 0, 0, 0, PIXEL, entity);
			elytraModel.render(entity, 0, 0, 0, 0, 0, PIXEL);
		} else if (skin.getCape() != null && entity.isLayerVisible(Layer.CAPE)) {
			bindTexture(skin.getCape());
			GL11.glRotatef(entity.isSneaking() ? 31 : 6, 1, 0, 0);
			GL11.glRotatef(180, 0, 1, 0);
			modelBipedMain.renderCloak(PIXEL);
		}
		GL11.glPopMatrix();
	}

	/**
	 * The description is below the name, so it is not visible without one.
	 */
	@Override
	protected void passSpecialRender(EntityLivingBase entity, double x, double y, double z) {
		if (func_110813_b/*canRenderName*/(entity) && entity.getDistanceSqToEntity(renderManager.livingPlayer) < DESCRIPTION_RANGE * DESCRIPTION_RANGE) {
			String description = TextComponents.format(((EntityMannequin) entity).getDescription());
			if (!description.isEmpty()) {
				func_147906_a/*renderLivingLabel*/(entity, description, x, y, z, DESCRIPTION_RANGE);
				super.passSpecialRender(entity, x, y + DESCRIPTION_HEIGHT, z);
				return;
			}
		}
		super.passSpecialRender(entity, x, y, z);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityLiving entity) {
		return getSkin((EntityMannequin) entity).getBody();
	}
}
