package ganymedes01.etfuturum.blocks.sculk;

import net.minecraft.world.World;

import java.util.Random;

/**
 * Implemented by the blocks a sculk charge can travel through.
 */
public interface ISculkSpreadable {

	/**
	 * Called every time a charge that sits on this block is updated and found nothing around it to convert.
	 *
	 * @return The charge that is left.
	 */
	int useSculkCharge(World world, SculkSpreader.Charge charge, int originX, int originY, int originZ, Random rand);
}
