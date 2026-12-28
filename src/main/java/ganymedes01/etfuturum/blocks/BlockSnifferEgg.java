package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.entities.HatchedMob;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Cracks two times before the sniffer hatches, faster on moss. The metadata is how far it is cracked.
 */
public class BlockSnifferEgg extends BlockQuadModel {

	private static final float[][] BOX = {{1, 0, 2, 15, 16, 14}};
	private static final int MAX_CRACKS = 2;
	private static final int STAGES = 3;
	private static final int HATCH_TIME = 24000;
	private static final int HATCH_TIME_ON_MOSS = 12000;
	private static final int RANDOM_TIME = 300;
	private static final int MOSS_PARTICLES = 10;

	public BlockSnifferEgg() {
		super(Material.dragonEgg, "sniffer_egg", getTextures());
		setHardness(0.5F);
		setBlockSound(Block.soundTypeMetal);
	}

	private static String[] getTextures() {
		String[] stages = {"not", "slightly", "very"};
		String[] sides = {"bottom", "top", "north", "south", "west", "east"};
		String[] textures = new String[stages.length * sides.length];
		for (int i = 0; i < textures.length; i++) {
			textures[i] = "sniffer_egg_" + stages[i / sides.length] + "_cracked_" + sides[i % sides.length];
		}
		return textures;
	}

	private static boolean isOnMoss(World world, int x, int y, int z) {
		return ModBlocks.MOSS_BLOCK.isEnabled() && world.getBlock(x, y - 1, z) == ModBlocks.MOSS_BLOCK.get();
	}

	private void scheduleNextStage(World world, int x, int y, int z) {
		int time = isOnMoss(world, x, y, z) ? HATCH_TIME_ON_MOSS : HATCH_TIME;
		world.scheduleBlockUpdate(x, y, z, this, time / STAGES + world.rand.nextInt(RANDOM_TIME));
	}

	private static void playSound(World world, int x, int y, int z, String name) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sniffer_egg." + name, 0.7F, 0.9F + world.rand.nextFloat() * 0.2F);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		scheduleNextStage(world, x, y, z);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		if (world.isRemote && isOnMoss(world, x, y, z)) {
			for (int i = 0; i < MOSS_PARTICLES; i++) {
				world.spawnParticle("happyVillager", x + world.rand.nextDouble(), y + world.rand.nextDouble(), z + world.rand.nextDouble(), 0, 0, 0);
			}
		}
		return 0;
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int cracks = world.getBlockMetadata(x, y, z);
		if (cracks < MAX_CRACKS) {
			playSound(world, x, y, z, "crack");
			world.setBlockMetadataWithNotify(x, y, z, cracks + 1, 2);
		} else if (HatchedMob.SNIFFER.isAvailable()) {
			playSound(world, x, y, z, "hatch");
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
			HatchedMob.SNIFFER.spawn(world, x + 0.5D, y, z + 0.5D, random.nextInt(360));
			return;
		}
		scheduleNextStage(world, x, y, z);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return MobBlockModels.SNIFFER_EGG[Math.min(world.getBlockMetadata(x, y, z), MAX_CRACKS)];
	}

	@Override
	public int getMobilityFlag() {
		return 0; //Pistons move it
	}
}
