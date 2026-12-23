package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.blocks.sculk.ISculkSpreadable;
import ganymedes01.etfuturum.blocks.sculk.SculkSpreader;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSculk extends BaseBlock implements ISculkSpreadable {
	public BlockSculk() {
		super(Material.ground);
		setNames("sculk");
		setHardness(.6F);
		setResistance(.2F);
		setBlockSound(ModSounds.soundSculk);
	}

	@Override
	public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
		return 1;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public int useSculkCharge(World world, SculkSpreader.Charge charge, int originX, int originY, int originZ, Random rand) {
		return SculkSpreader.growOrDecay(world, charge, originX, originY, originZ, rand);
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		SculkSpreader.onBlockEvent(world, x, y, z, id, param);
		return true;
	}
}
