package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelSquid;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderSquid;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.ResourceLocation;

/**
 * Renders vanilla squids, which only look different while they are babies.
 */
public class SquidRenderer extends RenderSquid {

	private static final ResourceLocation BABY_TEXTURE = AnimatedMobRenderer.getTexture("squid_baby");

	private final ModelBase adultModel;
	private final ModelBase babyModel = new ModelSquid<EntitySquid>(true);

	public SquidRenderer() {
		super(new net.minecraft.client.model.ModelSquid(), 0.7F);
		adultModel = mainModel;
	}

	@Override
	public void doRender(EntitySquid squid, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = squid.isChild() ? babyModel : adultModel;
		super.doRender(squid, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void rotateCorpse(EntitySquid squid, float tentacleAngle, float yaw, float partialTicks) {
		GlowSquidRenderer.rotateSquid(squid.isChild(), yaw, squid.prevSquidPitch + (squid.squidPitch - squid.prevSquidPitch) * partialTicks,
				squid.prevSquidYaw + (squid.squidYaw - squid.prevSquidYaw) * partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntitySquid squid) {
		return squid.isChild() ? BABY_TEXTURE : super.getEntityTexture(squid);
	}
}
