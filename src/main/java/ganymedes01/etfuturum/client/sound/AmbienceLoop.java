package ganymedes01.etfuturum.client.sound;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

/**
 * Plays everywhere until it is faded out.
 */
public class AmbienceLoop extends MovingSound {

	private static final int FADE_TICKS = 40;
	private static final float MIN_VOLUME = 0.01F; //Sounds that start at 0 don't play

	private int fade;
	private int fadeDirection = 1;

	public AmbienceLoop(ResourceLocation sound) {
		super(sound);
		repeat = true;
		field_147666_i = ISound.AttenuationType.NONE; // attenuationType
		field_147665_h = 0; // repeatDelay
		volume = MIN_VOLUME;
	}

	public void fadeIn() {
		fade = Math.max(fade, 0);
		fadeDirection = 1;
	}

	public void fadeOut() {
		fade = Math.min(fade, FADE_TICKS);
		fadeDirection = -1;
	}

	@Override
	public void update() {
		if (fade < 0) {
			donePlaying = true;
			return;
		}
		fade = Math.min(fade + fadeDirection, FADE_TICKS);
		volume = MathHelper.clamp_float((float) fade / FADE_TICKS, MIN_VOLUME, 1);
	}
}
