package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import ganymedes01.etfuturum.entities.EntityFish;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Renders a fish that sways while it swims and lies on its side on land.
 */
public abstract class FishRenderer<T extends EntityFish> extends AnimatedMobRenderer<T> {

	private static final float SWAY_ANGLE = 4.3F;
	private static final float SWAY_SPEED = 0.6F;

	private final float landOffsetX;
	private final float landOffsetZ;

	/**
	 * @param landOffsetX How far a fish on land is moved, so it lies in the middle of its hitbox
	 */
	protected FishRenderer(AnimatedModel<T> model, float shadowSize, float landOffsetX, float landOffsetZ) {
		super(model, shadowSize);
		this.landOffsetX = landOffsetX;
		this.landOffsetZ = landOffsetZ;
	}

	protected float getSway(boolean inWater, float age) {
		return SWAY_ANGLE * MathHelper.sin(SWAY_SPEED * age);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		super.rotateCorpse(entity, age, yaw, partialTicks);
		boolean inWater = entity.isInWater();
		GL11.glRotatef(getSway(inWater, age), 0, 1, 0);
		if (!inWater) {
			GL11.glTranslatef(landOffsetX, 0.1F, landOffsetZ);
			GL11.glRotatef(90, 0, 0, 1);
		}
	}
}
