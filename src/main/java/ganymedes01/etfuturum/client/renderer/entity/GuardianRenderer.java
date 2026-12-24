package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelGuardian;
import ganymedes01.etfuturum.entities.EntityGuardian;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuardianRenderer extends AnimatedMobRenderer<EntityGuardian> {

	private static final ResourceLocation TEXTURE = getTexture("guardian");
	private static final ResourceLocation BEAM_TEXTURE = getTexture("guardian_beam");
	private static final float BEAM_RADIUS = 0.2F;
	private static final float END_RADIUS = 0.282F;
	private static final float BEAM_WIDTH = 0.4999F;
	private static final float PI = (float) Math.PI;
	private static final float DEGREES = 180F / PI;

	public GuardianRenderer() {
		this(0.5F);
	}

	protected GuardianRenderer(float shadowSize) {
		super(new ModelGuardian(), shadowSize);
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		super.doRender(entity, x, y, z, yaw, partialTicks);
		EntityGuardian guardian = (EntityGuardian) entity;
		EntityLivingBase target = guardian.getBeamTarget();
		if (target != null) {
			renderBeam(guardian, target, x, y + guardian.getEyeHeight(), z, partialTicks);
		}
	}

	private static double interpolate(double last, double now, float partialTicks) {
		return last + (now - last) * partialTicks;
	}

	private void renderBeam(EntityGuardian guardian, EntityLivingBase target, double x, double y, double z, float partialTicks) {
		double beamX = interpolate(target.lastTickPosX, target.posX, partialTicks) - interpolate(guardian.lastTickPosX, guardian.posX, partialTicks);
		double beamY = interpolate(target.lastTickPosY, target.posY, partialTicks) - target.yOffset + target.height / 2
				- interpolate(guardian.lastTickPosY, guardian.posY, partialTicks) - guardian.getEyeHeight();
		double beamZ = interpolate(target.lastTickPosZ, target.posZ, partialTicks) - interpolate(guardian.lastTickPosZ, guardian.posZ, partialTicks);
		double distance = Math.sqrt(beamX * beamX + beamY * beamY + beamZ * beamZ);
		if (distance < 1.0E-4D) {
			return;
		}
		float length = (float) distance + 1;
		float ticks = guardian.getBeamTicks(partialTicks);
		float strength = guardian.getBeamProgress(partialTicks);
		strength *= strength;

		bindTexture(BEAM_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glRotatef(90 - (float) Math.atan2(beamZ, beamX) * DEGREES, 0, 1, 0);
		GL11.glRotatef((float) Math.acos(beamY / distance) * DEGREES, 1, 0, 0);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_BLEND);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA(64 + (int) (strength * 191), 32 + (int) (strength * 191), 128 - (int) (strength * 64), 255);
		float angle = ticks * -0.075F;
		float minV = -1 + ticks * 0.5F % 1;
		float maxV = minV + length * 2.5F;
		addSide(tessellator, angle + PI, length, minV, maxV);
		addSide(tessellator, angle + PI / 2, length, minV, maxV);
		float endV = MathHelper.floor_float(ticks) % 2 == 0 ? 0.5F : 0;
		addEndCorner(tessellator, angle + PI * 0.75F, length, 0.5F, endV + 0.5F);
		addEndCorner(tessellator, angle + PI * 0.25F, length, 1, endV + 0.5F);
		addEndCorner(tessellator, angle + PI * 1.75F, length, 1, endV);
		addEndCorner(tessellator, angle + PI * 1.25F, length, 0.5F, endV);
		tessellator.draw();

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();
	}

	/**
	 * The beam is made of two quads that cross each other.
	 */
	private static void addSide(Tessellator tessellator, float angle, float length, float minV, float maxV) {
		float x = MathHelper.cos(angle) * BEAM_RADIUS;
		float z = MathHelper.sin(angle) * BEAM_RADIUS;
		tessellator.addVertexWithUV(x, length, z, BEAM_WIDTH, maxV);
		tessellator.addVertexWithUV(x, 0, z, BEAM_WIDTH, minV);
		tessellator.addVertexWithUV(-x, 0, -z, 0, minV);
		tessellator.addVertexWithUV(-x, length, -z, 0, maxV);
	}

	private static void addEndCorner(Tessellator tessellator, float angle, float length, float u, float v) {
		tessellator.addVertexWithUV(MathHelper.cos(angle) * END_RADIUS, length, MathHelper.sin(angle) * END_RADIUS, u, v);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityGuardian guardian) {
		return TEXTURE;
	}
}
