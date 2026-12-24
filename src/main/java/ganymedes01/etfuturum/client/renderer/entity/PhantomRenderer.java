package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelPhantom;
import ganymedes01.etfuturum.entities.EntityPhantom;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class PhantomRenderer extends AnimatedMobRenderer<EntityPhantom> {

	private static final ResourceLocation TEXTURE = getTexture("phantom");
	private static final ResourceLocation EYES_TEXTURE = getTexture("phantom_eyes");

	public PhantomRenderer() {
		super(new ModelPhantom(), 0.75F);
		setRenderPassModel(new ModelPhantom());
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		super.rotateCorpse(entity, age, yaw, partialTicks);
		GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 1, 0, 0);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		float scale = ((EntityPhantom) entity).getSizeFactor();
		GL11.glScalef(scale, scale, scale);
		GL11.glTranslatef(0, 1.3125F, 0.1875F);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (pass != 0) {
			return -1;
		}
		bindTexture(EYES_TEXTURE);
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
	protected ResourceLocation getMobTexture(EntityPhantom phantom) {
		return TEXTURE;
	}
}
