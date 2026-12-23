package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The metadata is the direction plus 4 times the pose, a click changes the pose.
 */
public class BlockCopperGolemStatue extends BlockQuadModel implements IDegradableStages {

	private static final int POSE_STEP = 4;
	private static final int METADATA_COUNT = 16;
	private static final float[][] BOXES = {{3, 0, 3, 13, 14, 13}};

	private final int stage;

	public BlockCopperGolemStatue(int stage) {
		super(Material.iron, IDegradableStages.getName(stage, "copper_golem_statue"), IDegradableStages.getTextureName(stage, "copper_golem"));
		this.stage = stage;
		setHardness(3.0F);
		setResistance(10.0F);
		setHarvestLevel("pickaxe", 1);
		setBlockSound(ModSounds.soundCopperGolemStatue);
		setTickRandomly(IDegradableStages.canDegrade(stage));
	}

	private static int getPose(int meta) {
		return meta / POSE_STEP;
	}

	@Override
	public ModBlocks[] getStages() {
		return ModBlocks.COPPER_GOLEM_STATUE_STAGES;
	}

	@Override
	public int getStage() {
		return stage;
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		tickDegradation(world, x, y, z, random);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (tryWaxOnWaxOff(world, x, y, z, player)) {
			return true;
		}
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem().getToolClasses(held).contains("axe")) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlockMetadataWithNotify(x, y, z, (world.getBlockMetadata(x, y, z) + POSE_STEP) % METADATA_COUNT, 3);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":entity.copper_golem_become_statue", 1, 1);
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, this);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		}
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, block);
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return getPose(world.getBlockMetadata(x, y, z)) + 1;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return FurnitureModels.COPPER_GOLEM_STATUE[getPose(meta)][meta % POSE_STEP];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.COPPER_GOLEM_STATUE[0][0];
	}
}
