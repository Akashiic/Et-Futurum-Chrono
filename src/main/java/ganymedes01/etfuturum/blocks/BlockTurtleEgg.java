package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.entities.HatchedMob;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Up to four eggs that hatch on sand at night and break if something walks on them. The metadata is the number of eggs minus 1, plus 4 for each
 * step they are cracked.
 */
public class BlockTurtleEgg extends BlockQuadModel {

	private static final int COUNT_MASK = 3;
	private static final int CRACK_STEP = 4;
	private static final int MAX_CRACKS = 2;
	/** Newer versions test this in each tick, but this version only in each step, which takes around 8 ticks. */
	private static final int STEP_BREAK_CHANCE = 13;
	private static final int FALL_BREAK_CHANCE = 3;
	private static final int DAY_HATCH_CHANCE = 500;
	private static final float DAWN_START = 0.65F;
	private static final float DAWN_END = 0.69F;
	private static final float[][] SINGLE_BOX = {{3, 0, 3, 12, 7, 12}};
	private static final float[][] MULTIPLE_BOX = {{1, 0, 1, 15, 7, 15}};

	public BlockTurtleEgg() {
		super(Material.dragonEgg, "turtle_egg", "turtle_egg", "turtle_egg_slightly_cracked", "turtle_egg_very_cracked");
		setHardness(0.5F);
		setTickRandomly(true);
		setBlockSound(Block.soundTypeMetal);
	}

	private static int getCracks(int meta) {
		return Math.min(meta / CRACK_STEP, MAX_CRACKS);
	}

	private static boolean isOnSand(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z).getMaterial() == Material.sand;
	}

	private static void playSound(World world, int x, int y, int z, String name) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":entity.turtle.egg_" + name, 0.7F, 0.9F + world.rand.nextFloat() * 0.2F);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		float time = world.getCelestialAngle(1);
		if (!isOnSand(world, x, y, z) || !(time > DAWN_START && time < DAWN_END) && random.nextInt(DAY_HATCH_CHANCE) != 0) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (getCracks(meta) < MAX_CRACKS) {
			playSound(world, x, y, z, "crack");
			world.setBlockMetadataWithNotify(x, y, z, meta + CRACK_STEP, 2);
		} else if (HatchedMob.TURTLE.isAvailable()) {
			playSound(world, x, y, z, "hatch");
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
			for (int i = 0; i <= (meta & COUNT_MASK); i++) {
				HatchedMob.TURTLE.spawn(world, x + 0.3D + i * 0.2D, y, z + 0.3D, 0);
			}
		}
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		tryToBreak(world, x, y, z, entity, STEP_BREAK_CHANCE);
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
		if (!(entity instanceof EntityZombie)) {
			tryToBreak(world, x, y, z, entity, FALL_BREAK_CHANCE);
		}
	}

	private void tryToBreak(World world, int x, int y, int z, Entity entity, int chance) {
		if (!world.isRemote && canBreak(world, entity) && world.rand.nextInt(chance) == 0 && world.getBlock(x, y, z) == this) {
			playSound(world, x, y, z, "break");
			removeEgg(world, x, y, z, world.getBlockMetadata(x, y, z));
			VibrationManager.emit(world, VibrationEvent.BLOCK_DESTROY, x + 0.5D, y + 0.5D, z + 0.5D, entity instanceof EntityPlayer player ? player : null, this);
		}
	}

	private static boolean canBreak(World world, Entity entity) {
		return entity instanceof EntityLivingBase && !(entity instanceof EntityBat) && !HatchedMob.TURTLE.isInstance(entity)
				&& (entity instanceof EntityPlayer || world.getGameRules().getGameRuleBooleanValue("mobGriefing"));
	}

	private void removeEgg(World world, int x, int y, int z, int meta) {
		if ((meta & COUNT_MASK) == 0) {
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
		} else {
			world.setBlock(x, y, z, this, meta - 1, 2);
		}
	}

	/**
	 * Only one egg is broken at a time, except in creative mode.
	 */
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		playSound(world, x, y, z, "break");
		if ((meta & COUNT_MASK) > 0) {
			world.setBlock(x, y, z, this, meta - 1, 2);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		int meta = world.getBlockMetadata(x, y, z);
		if (stack == null || Block.getBlockFromItem(stack.getItem()) != this || (meta & COUNT_MASK) == COUNT_MASK || !player.capabilities.allowEdit) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlockMetadataWithNotify(x, y, z, meta + 1, 2);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, stepSound.func_150496_b()/*getPlaceSound*/, (stepSound.getVolume() + 1) / 2, stepSound.getPitch() * 0.8F);
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
		}
		return true;
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
		return true;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return (world.getBlockMetadata(x, y, z) & COUNT_MASK) == 0 ? SINGLE_BOX : MULTIPLE_BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return MobBlockModels.TURTLE_EGGS[getCracks(meta)][meta & COUNT_MASK];
	}
}
