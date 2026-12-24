package ganymedes01.etfuturum.client.particle;

import ganymedes01.etfuturum.client.model.ModelGuardian;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * The ghost of an elder guardian that swims through the view of the player.
 */
public class ElderGuardianFX extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/guardian_elder.png");
	private static final int LIFETIME = 30;
	private static final float MODEL_HEIGHT = 1.5078125F;
	/** The layer of particles that don't share a texture. */
	private static final int OWN_TEXTURE_LAYER = 3;

	private final ModelGuardian model = new ModelGuardian();

	public ElderGuardianFX(World world, double x, double y, double z) {
		super(world, x, y, z);
		motionX = motionY = motionZ = 0;
		particleGravity = 0;
		particleMaxAge = LIFETIME;
	}

	@Override
	public int getFXLayer() {
		return OWN_TEXTURE_LAYER;
	}

	@Override
	public void onUpdate() {
		if (particleAge++ >= particleMaxAge) {
			setDead();
		}
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rotationX, float rotationXZ, float rotationZ, float rotationYZ, float rotationXY) {
		float progress = (particleAge + partialTicks) / particleMaxAge;
		float alpha = 0.05F + 0.5F * MathHelper.sin(progress * (float) Math.PI);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glColor4f(1, 1, 1, alpha);
		GL11.glTranslatef(0, 0.18F, 0);
		GL11.glRotatef(180 - RenderManager.instance.playerViewY, 0, 1, 0);
		GL11.glRotatef(60 - 150 * progress - RenderManager.instance.playerViewX, 1, 0, 0);
		GL11.glTranslatef(0, -0.4F, -1.5F);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glScalef(-1, -1, 1);
		GL11.glTranslatef(0, -MODEL_HEIGHT, 0);
		model.pose(particleAge + partialTicks, 0, 0);
		model.root.render(0.0625F);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPopMatrix();
	}
}
