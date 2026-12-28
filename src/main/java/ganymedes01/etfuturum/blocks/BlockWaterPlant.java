package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A plant that only exists in water. The game sees the block itself as water, with the metadata 0 for a source and 8 for a full block that isn't
 * one, so it works without a mod for waterlogging. When it breaks the water stays.
 */
public abstract class BlockWaterPlant extends BlockQuadModel {

	private static final float[][] NO_COLLISION = {};
	private static final float WATER_RESISTANCE = 100;

	protected BlockWaterPlant(String name, String... textures) {
		super(Material.water, name, textures);
		setHardness(0);
		setResistance(WATER_RESISTANCE);
		setBlockSound(ModSounds.soundWetGrass);
	}

	/**
	 * @return If a plant can grow on the block at this position
	 */
	public static boolean isGround(World world, int x, int y, int z) {
		return world.isSideSolid(x, y, z, ForgeDirection.UP) && (!ModBlocks.MAGMA.isEnabled() || world.getBlock(x, y, z) != ModBlocks.MAGMA.get());
	}

	protected static void leaveWater(World world, int x, int y, int z) {
		world.setBlock(x, y, z, Blocks.flowing_water, 0, 3);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return (CompatWater.isFullWater(world, x, y, z) || world.getBlock(x, y, z) instanceof BlockSeagrass) && canBlockStay(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (world.isRemote) {
			return;
		}
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			leaveWater(world, x, y, z);
			return;
		}
		for (int side = 2; side < 6; side++) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if (world.isAirBlock(x + direction.offsetX, y, z + direction.offsetZ)) {
				world.setBlock(x + direction.offsetX, y, z + direction.offsetZ, Blocks.flowing_water, 1, 3);
			}
		}
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		return world.setBlock(x, y, z, Blocks.flowing_water, 0, 3);
	}

	@Override
	public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
		leaveWater(world, x, y, z);
	}

	/**
	 * Water has a different opacity with some mods.
	 */
	@Override
	public int getLightOpacity() {
		return Blocks.water.getLightOpacity();
	}

	@Override
	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		return NO_COLLISION;
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.WATER_PLANT;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass() {
		return 1;
	}

	@Override
	public boolean canRenderInPass(int pass) {
		return pass == 0 || pass == 1;
	}
}
