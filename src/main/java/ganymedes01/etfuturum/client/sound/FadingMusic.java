package ganymedes01.etfuturum.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

/**
 * Music that gets quieter until it ends when the player goes to a place without any, and comes back if they leave it before that.
 */
public class FadingMusic extends MovingSound {

	private static final float SILENT = 1.0E-4F;

	public FadingMusic(ResourceLocation sound) {
		super(sound);
		volume = 1;
		field_147663_c/*pitch*/ = 1;
		field_147666_i = AttenuationType.NONE;
	}

	@Override
	public void update() {
		if (BiomeMusic.isPlayerInSilence()) {
			volume *= 0.97F;
			donePlaying = volume < SILENT;
		} else if (volume < 1) {
			volume = Math.min(1, volume + MathHelper.clamp_float(volume, 5.0E-4F, 0.005F));
		}
	}
}
