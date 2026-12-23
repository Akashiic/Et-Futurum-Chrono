package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.core.utils.helpers.OperatorBlocks;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Base for full blocks with settings that only operators can change. Each metadata can have its own texture.
 */
public abstract class BlockOperator extends BaseBlock implements IOperatorBlock {

	private final String[] textures;
	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	/**
	 * @param textures The textures for each metadata. The first one is used if there are too few, and for the item.
	 */
	protected BlockOperator(String name, String... textures) {
		super(Material.iron);
		this.textures = textures;
		setBlockUnbreakable();
		setResistance(6000000);
		setNames(name);
	}

	/**
	 * Opens the GUI if the player is an operator.
	 */
	public static boolean openEditor(World world, int x, int y, int z, EntityPlayer player) {
		if (world.isRemote) {
			return player.capabilities.isCreativeMode;
		}
		if (!OperatorBlocks.canUse(player)) {
			return false;
		}
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof IEditableTile && player instanceof EntityPlayerMP playerMP) {
			EtFuturum.networkWrapper.sendTo(createMessage(tile), playerMP);
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	private static <T extends TileEntity & IEditableTile> BlockEditorOpenMessage createMessage(TileEntity tile) {
		return new BlockEditorOpenMessage((T) tile);
	}

	@Override
	public abstract TileEntity createTileEntity(World world, int meta);

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return openEditor(world, x, y, z, player);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		BlockEntityData.apply(world, x, y, z, placer, stack);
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
	public MapColor getMapColor(int meta) {
		return MapColor.silverColor;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[meta < icons.length ? meta : 0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[textures.length];
		for (int i = 0; i < textures.length; i++) {
			icons[i] = reg.registerIcon(textures[i]);
		}
		blockIcon = icons[0];
	}
}
