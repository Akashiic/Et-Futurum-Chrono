package ganymedes01.etfuturum.world;

import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public final class RegionalDifficulty {

	private RegionalDifficulty() {
	}

	/**
	 * The effective difficulty of newer versions, which grows with the age of the world and the time that players were in the chunk.
	 *
	 * @return From 0 to 6.75
	 */
	public static float get(World world, int x, int z) {
		if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
			return 0;
		}
		boolean hard = world.difficultySetting == EnumDifficulty.HARD;
		float age = MathHelper.clamp_float((world.getWorldTime() - 72000L) / 1440000F, 0, 1) * 0.25F;
		float local = 0;
		if (world.blockExists(x, 0, z)) {
			local = MathHelper.clamp_float(world.getChunkFromBlockCoords(x, z).inhabitedTime / 3600000F, 0, 1) * (hard ? 1 : 0.75F)
					+ MathHelper.clamp_float(world.getCurrentMoonPhaseFactor() * 0.25F, 0, age);
		}
		if (world.difficultySetting == EnumDifficulty.EASY) {
			local *= 0.5F;
		}
		return world.difficultySetting.getDifficultyId() * (0.75F + age + local);
	}

	/**
	 * @return 0 to 1, what the chances of equipment and other abilities of monsters are multiplied with
	 */
	public static float getSpecialMultiplier(World world, int x, int z) {
		return MathHelper.clamp_float((get(world, x, z) - 2) / 2, 0, 1);
	}
}
