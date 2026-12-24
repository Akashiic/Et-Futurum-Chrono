package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityElderGuardian;
import ganymedes01.etfuturum.entities.EntityGuardian;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ElderGuardianRenderer extends GuardianRenderer {

	private static final ResourceLocation TEXTURE = getTexture("guardian_elder");

	public ElderGuardianRenderer() {
		super(1.2F);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		GL11.glScalef(EntityElderGuardian.SCALE, EntityElderGuardian.SCALE, EntityElderGuardian.SCALE);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityGuardian guardian) {
		return TEXTURE;
	}
}
