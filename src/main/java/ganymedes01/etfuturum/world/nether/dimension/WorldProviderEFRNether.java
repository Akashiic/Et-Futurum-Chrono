package ganymedes01.etfuturum.world.nether.dimension;

import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Everything that is not about the terrain is vanilla, many mods depend on that.
 */
public class WorldProviderEFRNether extends WorldProviderHell {
	@Override
	public void registerWorldChunkManager() {
		super.registerWorldChunkManager();
		//Clients get the biomes with the chunks, and don't know the seed. The world doesn't know yet if it is remote.
		if (worldObj instanceof WorldServer && DimensionProviderEFRNether.hasGenerator()) {
			worldChunkMgr = DimensionProviderEFRNether.createChunkManager(worldObj);
		}
	}

	@Override
	public IChunkProvider createChunkGenerator() {
		return DimensionProviderEFRNether.hasGenerator() ? DimensionProviderEFRNether.createGenerator(worldObj) : super.createChunkGenerator();
	}
}
