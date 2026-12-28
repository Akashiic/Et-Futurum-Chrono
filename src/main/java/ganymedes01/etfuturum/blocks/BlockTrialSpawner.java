package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.items.ItemMobSpawnEgg;
import ganymedes01.etfuturum.tileentities.TileEntityTrialSpawner;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Spawns mobs for the players that come close and gives them a reward when all are dead. The metadata is the number of the
 * {@link TileEntityTrialSpawner.State}, plus 8 if it is ominous. Items with the damage 1 are ominous.
 */
public class BlockTrialSpawner extends BlockQuadModel {

	private static final int OMINOUS = 8;

	public BlockTrialSpawner() {
		super(Material.rock, "trial_spawner", "trial_spawner_side_inactive", "trial_spawner_side_active", "trial_spawner_top_inactive", "trial_spawner_top_active", "trial_spawner_top_ejecting_reward",
				"trial_spawner_side_inactive_ominous", "trial_spawner_side_active_ominous", "trial_spawner_top_inactive_ominous", "trial_spawner_top_active_ominous", "trial_spawner_top_ejecting_reward_ominous",
				"trial_spawner_bottom");
		setHardness(50);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(ModSounds.soundTrialSpawner);
	}

	private static TileEntityTrialSpawner getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityTrialSpawner spawner ? spawner : null;
	}

	public static TileEntityTrialSpawner.State getState(int meta) {
		return TileEntityTrialSpawner.State.VALUES[(meta & OMINOUS - 1) % TileEntityTrialSpawner.State.VALUES.length];
	}

	public static boolean isOminous(int meta) {
		return (meta & OMINOUS) != 0;
	}

	public static void setState(World world, int x, int y, int z, TileEntityTrialSpawner.State state, boolean ominous) {
		setMetadataAndLight(world, x, y, z, state.ordinal() | (ominous ? OMINOUS : 0));
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		setState(world, x, y, z, TileEntityTrialSpawner.State.INACTIVE, stack.getItemDamage() == 1);
		BlockEntityData.apply(world, x, y, z, placer, stack);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		TileEntityTrialSpawner spawner = getTile(world, x, y, z);
		if (spawner == null || stack == null || stack.getItem() != Items.spawn_egg && !(stack.getItem() instanceof ItemMobSpawnEgg) || !player.canPlayerEdit(x, y, z, side, stack)) {
			return false;
		}
		String entity = stack.getItem() == Items.spawn_egg ? EntityList.getStringFromID(stack.getItemDamage()) : ItemMobSpawnEgg.getEntityName(stack);
		if (entity == null) {
			return false;
		}
		if (!world.isRemote) {
			spawner.setEntity(entity);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
		}
		return true;
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int data) {
		TileEntityTrialSpawner spawner = getTile(world, x, y, z);
		return spawner != null && spawner.receiveClientEvent(id, data);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y, z) == this ? getState(world.getBlockMetadata(x, y, z)).getLight() : getLightValue();
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	public int getMobilityFlag() {
		return 2; //Pistons can't move it
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityTrialSpawner();
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
		list.add(new ItemStack(item));
		list.add(new ItemStack(item, 1, 1));
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(this, 1, isOminous(world.getBlockMetadata(x, y, z)) ? 1 : 0);
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return MobBlockModels.TRIAL_SPAWNER[isOminous(meta) ? 1 : 0][getState(meta).getModel()];
	}

	@Override
	public QuadModel getItemModel() {
		return getItemModel(0);
	}

	@Override
	public QuadModel getItemModel(int damage) {
		return MobBlockModels.TRIAL_SPAWNER[damage == 1 ? 1 : 0][0];
	}
}
