package ganymedes01.etfuturum.world;

import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/**
 * How dangerous a place is in newer versions. It depends on the difficulty, the age of the world, the time that players spent in the
 * chunk and the moon.
 */
public final class LocalDifficulty {

	private static final float BASE_SCALE = 0.75F;
	private static final float TIME_BEFORE_GROWTH = 72000;
	private static final float TIME_OF_GROWTH = 1440000;
	private static final float LONGEST_STAY = 3600000;

	private LocalDifficulty() {
	}

	/**
	 * @return 0 in peaceful, 0.75 to 1.5 in easy, 1.5 to 4 in normal and 2.25 to 6.75 in hard
	 */
	public static float getEffective(World world, int x, int y, int z) {
		EnumDifficulty difficulty = world.difficultySetting;
		if (difficulty == EnumDifficulty.PEACEFUL) {
			return 0;
		}
		float age = MathHelper.clamp_float((world.getWorldTime() - TIME_BEFORE_GROWTH) / TIME_OF_GROWTH, 0, 1) * 0.25F;
		float local = 0;
		if (world.blockExists(x, y, z)) {
			local += MathHelper.clamp_float(world.getChunkFromBlockCoords(x, z).inhabitedTime / LONGEST_STAY, 0, 1) * (difficulty == EnumDifficulty.HARD ? 1 : 0.75F);
			local += MathHelper.clamp_float(world.getCurrentMoonPhaseFactor() * 0.25F, 0, age);
		}
		if (difficulty == EnumDifficulty.EASY) {
			local *= 0.5F;
		}
		return difficulty.getDifficultyId() * (BASE_SCALE + age + local);
	}

	/**
	 * @return 0 to 1, what the chances of equipment and other abilities of monsters are multiplied with
	 */
	public static float getSpecialMultiplier(World world, int x, int y, int z) {
		return MathHelper.clamp_float((getEffective(world, x, y, z) - 2) / 2, 0, 1);
	}
}
