package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelWarden;
import ganymedes01.etfuturum.client.model.ModelWarden.Parts;
import ganymedes01.etfuturum.entities.EntityWarden;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Some parts of it always glow, its spots pulsate, and the tendrils and the heart light up when it hears something and when its heart beats.
 */
public class WardenRenderer extends AnimatedMobRenderer<EntityWarden> {

	private static final ResourceLocation TEXTURE = getTexture("warden");
	private static final ResourceLocation GLOW_TEXTURE = getTexture("warden_bioluminescent_layer");
	private static final ResourceLocation[] SPOTS_TEXTURES = {getTexture("warden_pulsating_spots_1"), getTexture("warden_pulsating_spots_2")};
	private static final ResourceLocation HEART_TEXTURE = getTexture("warden_heart");

	private static final float DEFAULT_ALPHA_LIMIT = 0.1F;
	private static final float GLOW_ALPHA_LIMIT = 0.004F;

	private final ModelWarden glowModel = new ModelWarden(Parts.LIMBS);
	private final ModelWarden spotsModel = new ModelWarden(Parts.WITHOUT_RIBS);
	private final ModelWarden tendrilsModel = new ModelWarden(Parts.TENDRILS);
	private final ModelWarden heartModel = new ModelWarden(Parts.BODY);

	public WardenRenderer() {
		super(new ModelWarden(Parts.ALL), 0.9F);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityWarden warden = (EntityWarden) entity;
		if (warden.isInvisible()) {
			return -1;
		}
		GL11.glAlphaFunc(GL11.GL_GREATER, DEFAULT_ALPHA_LIMIT);
		return switch (pass) {
			case 0 -> glow(glowModel, GLOW_TEXTURE, 1);
			case 1 -> {
				//The two textures take turns
				float pulse = MathHelper.cos((entity.ticksExisted + partialTicks) * 0.045F) * 0.25F;
				yield glow(spotsModel, SPOTS_TEXTURES[pulse > 0 ? 0 : 1], Math.abs(pulse));
			}
			case 2 -> glow(tendrilsModel, TEXTURE, warden.getTendrilGlow(partialTicks));
			case 3 -> glow(heartModel, HEART_TEXTURE, warden.getHeartGlow(partialTicks));
			default -> -1;
		};
	}

	private int glow(ModelWarden model, ResourceLocation texture, float alpha) {
		if (alpha <= GLOW_ALPHA_LIMIT) {
			return -1;
		}
		setRenderPassModel(model);
		bindTexture(texture);
		OpenGLHelper.enableBlend();
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glAlphaFunc(GL11.GL_GREATER, GLOW_ALPHA_LIMIT);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0xF0);
		GL11.glColor4f(1, 1, 1, alpha);
		return 1;
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		GL11.glAlphaFunc(GL11.GL_GREATER, DEFAULT_ALPHA_LIMIT);
		GL11.glColor4f(1, 1, 1, 1);
		super.renderEquippedItems(entity, partialTicks);
	}

	@Override
	protected int inheritRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		return -1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityWarden warden) {
		return TEXTURE;
	}
}
