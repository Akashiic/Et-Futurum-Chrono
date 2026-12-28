package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockAzaleaLeaves extends BaseLeaves {

	private static final int PARTICLE_COLOR = 0x70922D;

	public BlockAzaleaLeaves() {
		super("azalea", "flowering_azalea");
		Utils.setBlockSound(this, ModSounds.soundAzaleaLeaves);
	}

	@Override
	public int getRange(int meta) {
		return MODERN_RANGE;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return ModBlocks.AZALEA.getItem();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
		return 0xFFFFFF;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		super.randomDisplayTick(world, x, y, z, random);
		CustomParticles.spawnFallingLeaf(world, x, y, z, random, 0.01F, "leaf", 0, 12, PARTICLE_COLOR);
	}

	@Override
	public int getRenderColor(int meta) {
		return 0xFFFFFF;
	}
}
