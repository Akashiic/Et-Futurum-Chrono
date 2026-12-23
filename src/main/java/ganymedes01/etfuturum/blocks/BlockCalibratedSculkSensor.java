package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.tileentities.TileEntityCalibratedSculkSensor;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A sculk sensor with a larger range that can be told what to listen to by the redstone signal at its back.
 * Metadata bits 2 and 3 are the direction the player looked in when it was placed, the input is on the opposite side.
 */
public class BlockCalibratedSculkSensor extends BlockSculkSensor {
	private static final ForgeDirection[] FACINGS = {ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH, ForgeDirection.EAST};

	private IIcon inputIcon;
	private IIcon amethystIcon;

	public BlockCalibratedSculkSensor() {
		setNames("calibrated_sculk_sensor");
	}

	public static ForgeDirection getFacing(int meta) {
		return FACINGS[meta >> 2 & 3];
	}

	@Override
	protected int getActiveTicks() {
		return 10;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int facing = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		world.setBlockMetadataWithNotify(x, y, z, facing << 2, 2);
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return side == getFacing(world.getBlockMetadata(x, y, z)).ordinal() ? 0 : super.isProvidingWeakPower(world, x, y, z, side); //No output at the input side
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntityCalibratedSculkSensor();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		topIcon = reg.registerIcon("calibrated_sculk_sensor_top");
		inputIcon = reg.registerIcon("calibrated_sculk_sensor_input_side");
		amethystIcon = reg.registerIcon("calibrated_sculk_sensor_amethyst");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == getFacing(meta).getOpposite().ordinal() ? inputIcon : super.getIcon(side, meta);
	}

	@SideOnly(Side.CLIENT)
	public IIcon getAmethystIcon() {
		return amethystIcon;
	}
}
