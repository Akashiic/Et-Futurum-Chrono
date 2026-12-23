package ganymedes01.etfuturum.api.mappings;

import com.google.common.collect.Maps;
import ganymedes01.etfuturum.api.MultiBlockSoundRegistry;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Map;

public class BasicMultiBlockSound extends MultiBlockSoundContainer {

	private final Map<Integer, Block.SoundType> types = Maps.newHashMap();

	public BasicMultiBlockSound setTypes(Block.SoundType type, int... metas) {
		for (int meta : metas) {
			types.put(meta, type);
		}
		return this;
	}

	/**
	 * @return null if the block doesn't have a different sound there
	 */
	public Block.SoundType getSoundType(World world, int x, int y, int z) {
		return types.get(world.getBlockMetadata(x, y, z));
	}

	@Override
	public String getSound(World world, int x, int y, int z, String oldSoundIn, MultiBlockSoundRegistry.BlockSoundType type) {
		Block.SoundType soundType = getSoundType(world, x, y, z);

		if (soundType == null) return null;

		return switch (type) {
			case WALK -> soundType.getStepResourcePath();
			case HIT -> ModSounds.getHitSound(soundType);
			case PLACE -> soundType.func_150496_b(); // getPlaceSound
			default -> soundType.getBreakSound();
		};
	}
}