package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelHappyGhast;
import ganymedes01.etfuturum.client.model.ModelHappyGhastHarness;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class HappyGhastRenderer extends AnimatedMobRenderer<EntityHappyGhast> {

	private static final ResourceLocation TEXTURE = getTexture("happy_ghast");
	private static final ResourceLocation BABY_TEXTURE = getTexture("happy_ghast_baby");
	private static final ResourceLocation[] HARNESS_TEXTURES = new ResourceLocation[ModRecipes.dye_names.length];

	private static final ResourceLocation ROPES_TEXTURE = getTexture("happy_ghast_ropes");
	private static final float ROPES_SIZE = 0.2F;

	private static final float SCALE = 4;
	private static final float BABY_SCALE = SCALE * 0.2375F;

	static {
		for (int i = 0; i < HARNESS_TEXTURES.length; i++) {
			HARNESS_TEXTURES[i] = getTexture("happy_ghast_" + ModRecipes.dye_names[i] + "_harness");
		}
	}

	private final ModelBase harnessModel = new ModelHappyGhastHarness();
	private final ModelBase ropesModel = new ModelHappyGhast(false, ROPES_SIZE);

	public HappyGhastRenderer() {
		super(new ModelHappyGhast(false), new ModelHappyGhast(true), 2);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		float scale = entity.isChild() ? BABY_SCALE : SCALE;
		GL11.glScalef(scale, scale, scale);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityHappyGhast ghast = (EntityHappyGhast) entity;
		if (ghast.isChild() || !ghast.hasHarness()) {
			return -1;
		}
		if (pass == 0) {
			setRenderPassModel(harnessModel);
			bindTexture(HARNESS_TEXTURES[ghast.getHarnessColor()]);
			return 1;
		}
		if (pass == 1 && ghast.isHoldingLeash()) {
			setRenderPassModel(ropesModel);
			bindTexture(ROPES_TEXTURE);
			return 1;
		}
		return -1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityHappyGhast ghast) {
		return ghast.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
