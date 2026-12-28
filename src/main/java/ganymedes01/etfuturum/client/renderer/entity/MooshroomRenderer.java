package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.QuadrupedVariantModel;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Mooshrooms, whose babies have a model of their own.
 */
public class MooshroomRenderer extends RenderMooshroom {

	private static final float MODEL_SCALE = 0.0625F;

	private final ModelBase adultModel = mainModel;
	private final ModelBase babyModel = QuadrupedVariantModel.createCalf();
	private final ResourceLocation babyTexture;

	public MooshroomRenderer(String color) {
		super(new ModelCow(), 0.7F);
		babyTexture = new ResourceLocation("textures/entity/mooshroom_" + color + "_baby.png");
	}

	private static boolean isModernBaby(EntityMooshroom mooshroom) {
		return ConfigEntities.enableModernBabies && mooshroom.isChild();
	}

	@Override
	public void doRender(EntityMooshroom mooshroom, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = isModernBaby(mooshroom) ? babyModel : adultModel;
		super.doRender(mooshroom, x, y, z, yaw, partialTicks);
	}

	protected ResourceLocation getAdultTexture(EntityMooshroom mooshroom) {
		return super.getEntityTexture(mooshroom);
	}

	@Override
	protected final ResourceLocation getEntityTexture(EntityMooshroom mooshroom) {
		return isModernBaby(mooshroom) ? babyTexture : getAdultTexture(mooshroom);
	}

	protected Block getMushroom() {
		return Blocks.red_mushroom;
	}

	@Override
	protected void renderEquippedItems(EntityMooshroom mooshroom, float partialTicks) {
		if (mooshroom.isChild()) {
			return;
		}
		bindTexture(TextureMap.locationBlocksTexture);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPushMatrix();
		GL11.glTranslatef(0.2F, -0.35F, 0.5F);
		GL11.glRotatef(42, 0, 1, 0);
		renderMushroom();
		GL11.glTranslatef(0.1F, 0, -0.6F);
		GL11.glRotatef(42, 0, 1, 0);
		renderMushroom();
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		((ModelQuadruped) mainModel).head.postRender(MODEL_SCALE);
		GL11.glTranslatef(0, -0.7F, -0.2F);
		GL11.glRotatef(12, 0, 1, 0);
		renderMushroom();
		GL11.glPopMatrix();
	}

	private void renderMushroom() {
		GL11.glPushMatrix();
		GL11.glRotatef(-90, 0, 1, 0);
		GL11.glScalef(-1, -1, 1);
		EntityBlocks.render(field_147909_c, getMushroom(), 0);
		GL11.glPopMatrix();
	}
}
