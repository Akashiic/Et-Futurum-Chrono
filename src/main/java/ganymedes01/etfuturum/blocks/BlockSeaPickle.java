package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The metadata is the number of pickles minus 1, plus 4 if they are in water and glow.
 */
public class BlockSeaPickle extends BlockQuadModel implements IGrowable {

	private static final int GLOWING = 4;
	private static final int MAX_COUNT = 4;
	private static final int BASE_LIGHT = 3;
	private static final int LIGHT_PER_PICKLE = 3;
	private static final int SPREAD_CHANCE = 6;
	private static final float[][][] BOXES = {{{6, 0, 6, 10, 6, 10}}, {{3, 0, 3, 13, 6, 13}}, {{2, 0, 2, 14, 6, 14}}, {{2, 0, 2, 14, 7, 14}}};

	public BlockSeaPickle() {
		super(MaterialNotSolid.CORAL, "sea_pickle", "sea_pickle");
		setHardness(0);
		setTickRandomly(true);
		setBlockSound(ModSounds.soundSlime);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		if (ground.isSideSolid(world, x, y - 1, z, ForgeDirection.UP) || ground.canPlaceTorchOnTop(world, x, y - 1, z)) {
			return true;
		}
		//Any part of the block that reaches the top is enough
		List<AxisAlignedBB> boxes = new ArrayList<>();
		ground.addCollisionBoxesToList(world, x, y - 1, z, AxisAlignedBB.getBoundingBox(x, y - 0.001D, z, x + 1, y, z + 1), boxes, null);
		return !boxes.isEmpty();
	}

	private void updateGlow(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		int newMeta = CompatWater.isSubmerged(world, x, y, z) ? meta | GLOWING : meta & ~GLOWING;
		if (!world.isRemote && meta != newMeta) {
			setMetadataAndLight(world, x, y, z, newMeta);
		}
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		updateGlow(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		} else {
			updateGlow(world, x, y, z);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		updateGlow(world, x, y, z); //The water in the block can change without an update
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		int meta = world.getBlockMetadata(x, y, z);
		if (stack == null || Block.getBlockFromItem(stack.getItem()) != this || (meta & 3) + 1 >= MAX_COUNT || !player.capabilities.allowEdit) {
			return false;
		}
		if (!world.isRemote) {
			setMetadataAndLight(world, x, y, z, meta + 1);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, stepSound.func_150496_b()/*getPlaceSound*/, (stepSound.getVolume() + 1) / 2, stepSound.getPitch() * 0.8F);
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
		}
		return true;
	}

	private static boolean isLivingCoral(World world, int x, int y, int z) {
		return ModBlocks.CORAL_BLOCK.isEnabled() && world.getBlock(x, y, z) == ModBlocks.CORAL_BLOCK.get();
	}

	@Override
	public boolean func_149851_a/*canFertilize*/(World world, int x, int y, int z, boolean isClient) {
		return CompatWater.isSubmerged(world, x, y, z) && isLivingCoral(world, x, y - 1, z);
	}

	@Override
	public boolean func_149852_a/*shouldFertilize*/(World world, Random random, int x, int y, int z) {
		return true;
	}

	/**
	 * Spreads to the living coral around it, in the shape of a diamond.
	 */
	@Override
	public void func_149853_b/*fertilize*/(World world, Random random, int x, int y, int z) {
		for (int offsetX = -2; offsetX <= 2; offsetX++) {
			int width = 2 - Math.abs(offsetX);
			for (int offsetZ = -width; offsetZ <= width; offsetZ++) {
				for (int offsetY = -1; offsetY <= 0; offsetY++) {
					int newX = x + offsetX;
					int newY = y + offsetY;
					int newZ = z + offsetZ;
					if ((offsetX != 0 || offsetZ != 0) && random.nextInt(SPREAD_CHANCE) == 0 && CompatWater.isFullWater(world, newX, newY, newZ) && isLivingCoral(world, newX, newY - 1, newZ)) {
						world.setBlock(newX, newY, newZ, this, random.nextInt(MAX_COUNT), 3);
						CompatWater.fillWater(world, newX, newY, newZ);
						updateGlow(world, newX, newY, newZ);
					}
				}
			}
		}
		setMetadataAndLight(world, x, y, z, world.getBlockMetadata(x, y, z) | MAX_COUNT - 1);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return getLightValue();
		}
		int meta = world.getBlockMetadata(x, y, z);
		return (meta & GLOWING) == 0 ? 0 : BASE_LIGHT + LIGHT_PER_PICKLE * ((meta & 3) + 1);
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return (meta & 3) + 1;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return ((meta & GLOWING) == 0 ? SeaModels.DRY_SEA_PICKLES : SeaModels.SEA_PICKLES)[meta & 3];
	}
}
