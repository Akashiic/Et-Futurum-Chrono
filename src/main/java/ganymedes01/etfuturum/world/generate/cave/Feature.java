package ganymedes01.etfuturum.world.generate.cave;

import ganymedes01.etfuturum.world.generate.GenerationWindow;
import net.minecraft.world.World;

/**
 * Something inside a {@link CaveZone}. It is generated once for each chunk it reaches, and has to give the same result for each of them.
 */
interface Feature {

	/**
	 * Only changes blocks inside the window.
	 */
	void generate(World world, CaveZone zone, GenerationWindow window);
}
