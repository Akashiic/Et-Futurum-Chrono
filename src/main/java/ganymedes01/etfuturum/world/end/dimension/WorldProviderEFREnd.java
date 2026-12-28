package ganymedes01.etfuturum.world.end.dimension;

import ganymedes01.etfuturum.world.end.BiomeDecoratorEFREnd;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;

public class WorldProviderEFREnd extends WorldProviderEnd {
	@Override
	public void registerWorldChunkManager() {
		BiomeGenBase.sky.theBiomeDecorator = new BiomeDecoratorEFREnd();
		//Clients get the biomes with the chunks, and don't know the seed. The world doesn't know yet if it is remote.
		this.worldChunkMgr = this.worldObj instanceof WorldServer && DimensionProviderEFREnd.hasGenerator() ? DimensionProviderEFREnd.createChunkManager(this.worldObj)
				: new WorldChunkManagerHell(BiomeGenBase.sky, 0.0F);
		this.dimensionId = 1;
		this.hasNoSky = true;
	}

	@Override
	public IChunkProvider createChunkGenerator() {
		return DimensionProviderEFREnd.hasGenerator() ? new ChunkProviderEFREnd(this.worldObj, DimensionProviderEFREnd.createGenerator(this.worldObj))
				: new ChunkProviderEFREnd(this.worldObj, this.worldObj.getSeed());
	}

}