package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.blocks.IDegradableStages;
import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelCopperGolem;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CopperGolemRenderer extends AnimatedMobRenderer<EntityCopperGolem> {

	private static final ResourceLocation[] TEXTURES = getTextures("copper_golem");
	private static final ResourceLocation[] EYES_TEXTURES = getTextures("copper_golem_eyes");
	private static final float MODEL_SCALE = 0.0625F;

	private final ModelCopperGolem model;

	public CopperGolemRenderer() {
		this(new ModelCopperGolem());
	}

	private CopperGolemRenderer(ModelCopperGolem model) {
		super(model, 0.5F);
		this.model = model;
		setRenderPassModel(new ModelCopperGolem());
	}

	private static ResourceLocation[] getTextures(String name) {
		ResourceLocation[] textures = new ResourceLocation[IDegradableStages.STAGE_PREFIXES.length];
		for (int stage = 0; stage < textures.length; stage++) {
			textures[stage] = getTexture(IDegradableStages.getTextureName(stage, name));
		}
		return textures;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCopperGolem golem) {
		return TEXTURES[golem.getStage()];
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (pass != 0) {
			return -1;
		}
		bindTexture(EYES_TEXTURES[((EntityCopperGolem) entity).getStage()]);
		OpenGLHelper.enableBlend();
		GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
		GL11.glDepthMask(!entity.isInvisible());
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0);
		GL11.glColor4f(1, 1, 1, 1);
		return 1;
	}

	@Override
	protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		return -1;
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		// The eyes glow, the items don't
		int light = entity.getBrightnessForRender(partialTicks);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
		ItemStack held = entity.getHeldItem();
		if (held != null) {
			GL11.glPushMatrix();
			model.moveToHand(((EntityCopperGolem) entity).getState() != EntityCopperGolem.IDLE, MODEL_SCALE);
			MobEquipmentRenderer.renderInHand(entity, held);
			GL11.glPopMatrix();
		}
		ItemStack antenna = entity.getEquipmentInSlot(EntityCopperGolem.ANTENNA_SLOT);
		if (antenna != null && antenna.getItem() instanceof ItemBlock) {
			GL11.glPushMatrix();
			model.moveToHead(MODEL_SCALE);
			GL11.glTranslatef(0, -1.25F, 0);
			GL11.glRotatef(180, 0, 0, 1);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glColor4f(1, 1, 1, 1);
			bindTexture(TextureMap.locationBlocksTexture);
			field_147909_c.renderBlockAsItem(Block.getBlockFromItem(antenna.getItem()), antenna.getItemDamage(), 1);
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glPopMatrix();
		}
	}
}
