package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.core.utils.RandomXoshiro256StarStar;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Scary sounds after a while in the dark.
 */
public class MoodSounds {

	private static final int DELAY = 6000;
	private static final int RANGE = 8;
	private static final double OFFSET = 2;
	private static final double EYE_HEIGHT = 1.62D;
	private static final float SKY_RECOVERY = 0.001F;

	private final Random rand = new RandomXoshiro256StarStar();
	private final boolean hasSky;
	private float moodiness;

	/**
	 * @param hasSky If the open sky is bright. The light of this version isn't asked, because the End has none.
	 */
	public MoodSounds(boolean hasSky) {
		this.hasSky = hasSky;
	}

	public void reset() {
		moodiness = 0;
	}

	/**
	 * Looks at a random block nearby. The more of them are dark, the sooner the next sound comes from the direction of one.
	 */
	public void tick(SoundHandler sounds, World world, EntityPlayer player, ResourceLocation sound) {
		double eyeY = player.boundingBox.minY + EYE_HEIGHT;
		int x = MathHelper.floor_double(player.posX) + rand.nextInt(RANGE * 2 + 1) - RANGE;
		int y = MathHelper.floor_double(eyeY) + rand.nextInt(RANGE * 2 + 1) - RANGE;
		int z = MathHelper.floor_double(player.posZ) + rand.nextInt(RANGE * 2 + 1) - RANGE;
		float change = hasSky && world.canBlockSeeTheSky(x, y, z) ? -SKY_RECOVERY : -(float) (world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) - 1) / DELAY;
		moodiness = Math.max(moodiness + change, 0);
		if (moodiness < 1) {
			return;
		}
		moodiness = 0;
		double directionX = x + 0.5D - player.posX;
		double directionY = y + 0.5D - eyeY;
		double directionZ = z + 0.5D - player.posZ;
		double distance = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
		double scale = distance == 0 ? 0 : (distance + OFFSET) / distance;
		sounds.playSound(new MoodSound(sound, (float) (player.posX + directionX * scale), (float) (eyeY + directionY * scale), (float) (player.posZ + directionZ * scale)));
	}

	/**
	 * Has its own class to tell it from the same sound of the server.
	 */
	public static final class MoodSound extends PositionedSoundRecord {

		private MoodSound(ResourceLocation sound, float x, float y, float z) {
			super(sound, 1, 1, x, y, z);
		}
	}
}
