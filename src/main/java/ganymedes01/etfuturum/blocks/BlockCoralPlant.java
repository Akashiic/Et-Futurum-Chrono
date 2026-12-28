package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Base for corals and coral fans. They only drop with silk touch and die if there is no water in the block or next to it.
 */
public abstract class BlockCoralPlant extends BlockQuadModel {

	private static final float[][] NO_COLLISION = {};

	protected final boolean dead;

	protected BlockCoralPlant(boolean dead, String name, String... textures) {
		super(dead ? Material.coral : MaterialNotSolid.CORAL, name, textures);
		this.dead = dead;
		setHardness(0);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(dead ? Block.soundTypePiston : ModSounds.soundWetGrass);
	}

	/**
	 * @return The dead variant of a living coral
	 */
	protected abstract Block getDeadBlock();

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (!dead) {
			CoralTypes.dieLaterWithoutWater(world, x, y, z, this);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canStay(world, x, y, z)) {
			world.setBlockToAir(x, y, z);
		} else if (!dead) {
			CoralTypes.dieLaterWithoutWater(world, x, y, z, this);
		}
	}

	/**
	 * @return If the block that is there still has something to grow on
	 */
	protected abstract boolean canStay(World world, int x, int y, int z);

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!dead) {
			CoralTypes.dieWithoutWater(world, x, y, z, getDeadBlock());
		}
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public boolean canHarvestBlock(EntityPlayer player, int meta) {
		if (!dead) {
			return true;
		}
		ItemStack tool = player.getHeldItem();
		return tool != null && tool.getItem().getHarvestLevel(tool, "pickaxe") >= 0;
	}

	@Override
	public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
		return true;
	}

	@Override
	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		return NO_COLLISION;
	}

	@Override
	public int getMobilityFlag() {
		return dead ? 0 : 1; //Pistons only move the dead ones
	}
}
