package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.entities.HatchedMob;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Lies on water until the tadpoles hatch.
 */
public class BlockFrogspawn extends BlockQuadModel {

	private static final float[][] BOX = {{0, 0, 0, 16, 1.5F, 16}};
	private static final float[][] NO_COLLISION = {};
	private static final int MIN_HATCH_TIME = 3600;
	private static final int MAX_HATCH_TIME = 12000;
	private static final int MIN_TADPOLES = 2;
	private static final int MAX_TADPOLES = 5;

	public BlockFrogspawn() {
		super(Material.plants, "frogspawn", "frogspawn");
		setHardness(0);
		setBlockSound(ModSounds.soundFrogspawn);
	}

	private void scheduleHatching(World world, int x, int y, int z) {
		world.scheduleBlockUpdate(x, y, z, this, MIN_HATCH_TIME + world.rand.nextInt(MAX_HATCH_TIME - MIN_HATCH_TIME));
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.isAirBlock(x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z).getMaterial() == Material.water && world.getBlockMetadata(x, y - 1, z) == 0;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		scheduleHatching(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!canBlockStay(world, x, y, z)) {
			world.setBlockToAir(x, y, z);
		} else if (HatchedMob.TADPOLE.isAvailable()) {
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.frogspawn.hatch", 1, 1);
			int tadpoles = MIN_TADPOLES + random.nextInt(MAX_TADPOLES - MIN_TADPOLES + 1);
			for (int i = 0; i < tadpoles; i++) {
				HatchedMob.TADPOLE.spawn(world, x + 0.2D + random.nextDouble() * 0.6D, y - 0.5D, z + 0.2D + random.nextDouble() * 0.6D, random.nextInt(360));
			}
		} else {
			scheduleHatching(world, x, y, z);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityFallingBlock) {
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
		}
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		return NO_COLLISION;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return MobBlockModels.FROGSPAWN;
	}
}
