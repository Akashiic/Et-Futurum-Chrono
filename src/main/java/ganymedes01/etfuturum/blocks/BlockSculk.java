package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.blocks.sculk.ISculkSpreadable;
import ganymedes01.etfuturum.blocks.sculk.SculkSpreader;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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
		return SculkSpreader.decay(charge, originX, originY, originZ, rand);
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		if (world.isRemote) {
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				if (!world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ).isOpaqueCube()) {
					double posX = x + 0.5D + dir.offsetX * 0.6D + (dir.offsetX == 0 ? world.rand.nextDouble() - 0.5D : 0);
					double posY = y + 0.5D + dir.offsetY * 0.6D + (dir.offsetY == 0 ? world.rand.nextDouble() - 0.5D : 0);
					double posZ = z + 0.5D + dir.offsetZ * 0.6D + (dir.offsetZ == 0 ? world.rand.nextDouble() - 0.5D : 0);
					CustomParticles.spawnSculkChargePop(world, posX, posY, posZ);
				}
			}
		}
		return true;
	}
}
