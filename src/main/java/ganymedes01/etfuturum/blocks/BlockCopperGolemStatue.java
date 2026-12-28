package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityCopperGolemStatue;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Random;

/**
 * The metadata is the direction plus 4 times the pose, a click changes the pose. The tile entity has the name.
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

	/**
	 * Puts a statue of an oxidized golem there.
	 */
	public static boolean placeStatue(EntityCopperGolem golem, int x, int y, int z) {
		World world = golem.worldObj;
		int facing = HorizontalFacing.getFacingTowards(golem) + 2 & 3;
		if (!world.setBlock(x, y, z, ModBlocks.OXIDIZED_COPPER_GOLEM_STATUE.get(), facing + POSE_STEP * golem.getRNG().nextInt(METADATA_COUNT / POSE_STEP), 3)) {
			return false;
		}
		if (golem.hasCustomNameTag()) {
			setName(world, x, y, z, golem.getCustomNameTag());
		}
		return true;
	}

	private static boolean wakeUp(World world, int x, int y, int z, EntityPlayer player, ItemStack axe) {
		if (!world.isRemote) {
			EntityCopperGolem golem = new EntityCopperGolem(world);
			float yaw = MathHelper.wrapAngleTo180_float((world.getBlockMetadata(x, y, z) % POSE_STEP + 2) * 90);
			golem.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0);
			golem.rotationYawHead = golem.renderYawOffset = yaw;
			golem.setCustomNameTag(getName(world, x, y, z));
			world.setBlockToAir(x, y, z);
			world.spawnEntityInWorld(golem);
			golem.playSpawnSound();
			axe.damageItem(1, player);
		}
		return true;
	}

	private static String getName(World world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityCopperGolemStatue statue ? statue.getName() : "";
	}

	private static void setName(World world, int x, int y, int z, String name) {
		if (world.getTileEntity(x, y, z) instanceof TileEntityCopperGolemStatue statue) {
			statue.setName(name);
		}
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityCopperGolemStatue();
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
		if (stack.hasDisplayName()) {
			setName(world, x, y, z, stack.getDisplayName());
		}
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = super.getDrops(world, x, y, z, meta, fortune);
		String name = getName(world, x, y, z);
		if (!name.isEmpty()) {
			drops.forEach(drop -> drop.setStackDisplayName(name));
		}
		return drops;
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false); //The drops depend on the tile entity, the block is removed after they are known
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}

	@Override
	protected boolean canSilkHarvest() {
		return false;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (tryWaxOnWaxOff(world, x, y, z, player)) {
			return true;
		}
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem().getToolClasses(held).contains("axe")) {
			return stage == EntityCopperGolem.UNAFFECTED && ConfigEntities.enableCopperGolems && wakeUp(world, x, y, z, player, held);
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
		if (!(world.getBlock(x, y, z) instanceof BlockCopperGolemStatue)) { //The name stays when the stage changes
			super.breakBlock(world, x, y, z, block, meta);
		}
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

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}
}
