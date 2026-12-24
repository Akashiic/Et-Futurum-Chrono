package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import ganymedes01.etfuturum.client.model.ModelTropicalFish;
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TropicalFishRenderer extends FishRenderer<EntityTropicalFish> {

	private static final ResourceLocation SMALL_TEXTURE = getTexture("tropical_a");
	private static final ResourceLocation LARGE_TEXTURE = getTexture("tropical_b");
	private static final ResourceLocation[] PATTERN_TEXTURES = new ResourceLocation[EntityTropicalFish.Pattern.values().length];
	private static final float PATTERN_GROW = 0.008F;

	/** Of the dyes, in the order of the metadata of wool. */
	private static final int[] COLORS = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432,
			0x5E7C16, 0xB02E26, 0x1D1D21};

	static {
		for (EntityTropicalFish.Pattern pattern : EntityTropicalFish.Pattern.values()) {
			PATTERN_TEXTURES[pattern.ordinal()] = getTexture("tropical_" + (pattern.large ? 'b' : 'a') + "_pattern_" + (pattern.index + 1));
		}
	}

	private final ModelTropicalFish largeModel = new ModelTropicalFish(true, 0);
	private final ModelTropicalFish smallPattern = new ModelTropicalFish(false, PATTERN_GROW);
	private final ModelTropicalFish largePattern = new ModelTropicalFish(true, PATTERN_GROW);

	public TropicalFishRenderer() {
		super(new ModelTropicalFish(false, 0), 0.15F, 0.2F, 0);
	}

	private static EntityTropicalFish.Pattern getPattern(EntityLivingBase entity) {
		return EntityTropicalFish.getPattern(((EntityTropicalFish) entity).getVariant());
	}

	private static void setColor(int color) {
		GL11.glColor3ub((byte) (COLORS[color] >> 16), (byte) (COLORS[color] >> 8), (byte) COLORS[color]);
	}

	@Override
	protected AnimatedModel<EntityTropicalFish> getModel(EntityTropicalFish fish) {
		return getPattern(fish).large ? largeModel : adultModel;
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		setRenderPassModel(getPattern(entity).large ? largePattern : smallPattern);
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		setColor(EntityTropicalFish.getBaseColor(((EntityTropicalFish) entity).getVariant()));
		super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		GL11.glColor3f(1, 1, 1);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (pass != 0 || entity.isInvisible()) {
			GL11.glColor3f(1, 1, 1);
			return -1;
		}
		bindTexture(PATTERN_TEXTURES[getPattern(entity).ordinal()]);
		setColor(EntityTropicalFish.getPatternColor(((EntityTropicalFish) entity).getVariant()));
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityTropicalFish fish) {
		return getPattern(fish).large ? LARGE_TEXTURE : SMALL_TEXTURE;
	}
}
