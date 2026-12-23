package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;

import java.util.Random;

/**
 * These don't fit in {@link BlockModernLeaves}, as leaves can only have 4 types.
 */
public class BlockPoplarLeaves extends BaseLeaves {

	public BlockPoplarLeaves() {
		super("orange_poplar", "red_poplar", "yellow_poplar");
		Utils.setBlockSound(this, ModSounds.soundPoplarLeaves);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public int getRange(int meta) {
		return 7;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return ModBlocks.SAPLING.getItem();
	}

	@Override
	public int damageDropped(int meta) {
		return BlockModernSapling.POPLAR;
	}

	@Override
	public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
		return 0xFFFFFF;
	}

	@Override
	public int getRenderColor(int meta) {
		return 0xFFFFFF;
	}
}
