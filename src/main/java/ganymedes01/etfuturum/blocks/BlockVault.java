package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.tileentities.TileEntityVault;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Gives each player a reward once for a trial key. The metadata is the direction, plus 4 for each number of the {@link TileEntityVault.State}. Items
 * with the damage 1 are ominous.
 */
public class BlockVault extends BlockQuadModel {

	private static final int STATE_STEP = 4;
	private static final int LIGHT_INACTIVE = 6;
	private static final int LIGHT_ACTIVE = 12;

	public BlockVault() {
		super(Material.rock, "vault", "vault_bottom", "vault_front_off", "vault_front_on", "vault_front_ejecting", "vault_side_off", "vault_side_on", "vault_top", "vault_top_ejecting",
				"vault_bottom_ominous", "vault_front_off_ominous", "vault_front_on_ominous", "vault_front_ejecting_ominous", "vault_side_off_ominous", "vault_side_on_ominous", "vault_top_ominous",
				"vault_top_ejecting_ominous");
		setHardness(50);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(ModSounds.soundVault);
	}

	private static TileEntityVault getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityVault vault ? vault : null;
	}

	public static TileEntityVault.State getState(int meta) {
		return TileEntityVault.State.VALUES[meta / STATE_STEP];
	}

	public static void setState(World world, int x, int y, int z, TileEntityVault.State state) {
		setMetadataAndLight(world, x, y, z, world.getBlockMetadata(x, y, z) & 3 | state.ordinal() * STATE_STEP);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
		TileEntityVault vault = getTile(world, x, y, z);
		if (vault != null) {
			vault.setOminous(stack.getItemDamage() == 1);
		}
		BlockEntityData.apply(world, x, y, z, placer, stack);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		TileEntityVault vault = getTile(world, x, y, z);
		if (vault == null || player.getHeldItem() == null || getState(world.getBlockMetadata(x, y, z)) != TileEntityVault.State.ACTIVE) {
			return false;
		}
		if (!world.isRemote) {
			vault.insertKey(player);
		}
		return true;
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int data) {
		TileEntityVault vault = getTile(world, x, y, z);
		return vault != null && vault.receiveClientEvent(id, data);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return getLightValue();
		}
		return getState(world.getBlockMetadata(x, y, z)) == TileEntityVault.State.INACTIVE ? LIGHT_INACTIVE : LIGHT_ACTIVE;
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
		return new TileEntityVault();
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
		list.add(new ItemStack(item));
		list.add(new ItemStack(item, 1, 1));
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		TileEntityVault vault = getTile(world, x, y, z);
		return new ItemStack(this, 1, vault != null && vault.isOminous() ? 1 : 0);
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		TileEntityVault vault = getTile(world, x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		return MobBlockModels.VAULT[vault != null && vault.isOminous() ? 1 : 0][meta / STATE_STEP][meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return getItemModel(0);
	}

	@Override
	public QuadModel getItemModel(int damage) {
		return MobBlockModels.VAULT[damage == 1 ? 1 : 0][0][0];
	}
}
