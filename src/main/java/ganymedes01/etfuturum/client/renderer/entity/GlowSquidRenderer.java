package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelSquid;
import ganymedes01.etfuturum.entities.EntityGlowSquid;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GlowSquidRenderer extends AnimatedMobRenderer<EntityGlowSquid> {

	private static final ResourceLocation TEXTURE = getTexture("glow_squid_adult");
	private static final ResourceLocation BABY_TEXTURE = getTexture("glow_squid_baby");

	public GlowSquidRenderer() {
		super(new ModelSquid<>(false), new ModelSquid<>(true), 0.7F);
	}

	static void rotateSquid(boolean baby, float yaw, float pitch, float roll) {
		GL11.glTranslatef(0, baby ? 0.25F : 0.5F, 0);
		GL11.glRotatef(180 - yaw, 0, 1, 0);
		GL11.glRotatef(pitch, 1, 0, 0);
		GL11.glRotatef(roll, 0, 1, 0);
		GL11.glTranslatef(0, baby ? -0.6F : -1.2F, 0);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float tentacleAngle, float yaw, float partialTicks) {
		EntityGlowSquid squid = (EntityGlowSquid) entity;
		rotateSquid(squid.isChild(), yaw, squid.prevBodyPitch + (squid.bodyPitch - squid.prevBodyPitch) * partialTicks,
				squid.prevBodyRoll + (squid.bodyRoll - squid.prevBodyRoll) * partialTicks);
	}

	@Override
	protected float handleRotationFloat(EntityLivingBase entity, float partialTicks) {
		EntityGlowSquid squid = (EntityGlowSquid) entity;
		return squid.prevTentacleAngle + (squid.tentacleAngle - squid.prevTentacleAngle) * partialTicks;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityGlowSquid squid) {
		return squid.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
