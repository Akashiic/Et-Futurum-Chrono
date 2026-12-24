package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.entities.EntityGuardian;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.ResourceLocation;

/**
 * Gets louder and higher until the beam of the guardian does damage.
 */
public class GuardianAttackSound extends MovingSound {

	/** Sounds that start without any volume are never played. */
	private static final float MIN_VOLUME = 0.001F;

	private final EntityGuardian guardian;

	public GuardianAttackSound(EntityGuardian guardian) {
		super(new ResourceLocation(Reference.MCAssetVer + ":entity.guardian.attack"));
		this.guardian = guardian;
		repeat = true;
		field_147666_i/*attenuationType*/ = ISound.AttenuationType.NONE;
		follow();
	}

	private void follow() {
		float progress = guardian.getBeamProgress(0);
		xPosF = (float) guardian.posX;
		yPosF = (float) guardian.posY;
		zPosF = (float) guardian.posZ;
		volume = Math.max(progress * progress, MIN_VOLUME);
		field_147663_c/*pitch*/ = 0.7F + 0.5F * progress;
	}

	@Override
	public void update() {
		if (guardian.isDead || !guardian.isEntityAlive() || !guardian.hasBeam()) {
			donePlaying = true;
		} else {
			follow();
		}
	}
}
