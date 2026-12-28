package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.AmbientBlockSounds;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * These don't fit in {@link BlockModernLeaves}, as leaves can only have 4 types.
 */
public class BlockPoplarLeaves extends BaseLeaves {

	private static final String[] PARTICLES = {"orange_poplar", "red_poplar", "yellow_poplar"};

	public BlockPoplarLeaves() {
		super(PARTICLES);
		Utils.setBlockSound(this, ModSounds.soundPoplarLeaves);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public int getRange(int meta) {
		return MODERN_RANGE;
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
	public int getDamageValue(World world, int x, int y, int z) {
		return world.getBlockMetadata(x, y, z) % 4;
	}

	@Override
	public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
		return 0xFFFFFF;
	}

	@Override
	public int getRenderColor(int meta) {
		return 0xFFFFFF;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		super.randomDisplayTick(world, x, y, z, random);
		int type = Math.min(world.getBlockMetadata(x, y, z) % 4, PARTICLES.length - 1);
		CustomParticles.spawnFallingLeaf(world, x, y, z, random, 0.01F, PARTICLES[type], 1, 4, 0xFFFFFF);
		AmbientBlockSounds.playPoplarLeaves(this, world, x, y, z, random);
	}
}
