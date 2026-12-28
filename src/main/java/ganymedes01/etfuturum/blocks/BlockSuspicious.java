package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.tileentities.TileEntitySuspicious;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Sand or gravel with an item in it that a brush can get out. The metadata is how much of the item can be seen. It breaks when it falls.
 */
public class BlockSuspicious extends BlockFalling {

	private static final int STAGES = 4;

	private final String type;
	private final Block finished;
	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	/**
	 * @param type     sand or gravel
	 * @param finished The block without an item
	 */
	public BlockSuspicious(String type, Block finished, SoundType sound) {
		super(Material.sand);
		this.type = type;
		this.finished = finished;
		setBlockName(Utils.getUnlocalisedName("suspicious_" + type));
		setBlockTextureName("suspicious_" + type);
		setHardness(0.25F);
		setHarvestLevel("shovel", 0);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		Utils.setBlockSound(this, sound);
	}

	/**
	 * @return The sound of the brush, without the version and the ending for the last stroke
	 */
	public String getBrushSound() {
		return "item.brush.brushing." + type;
	}

	/**
	 * Called for each stroke of a brush.
	 *
	 * @return If the item came out
	 */
	public boolean brush(World world, int x, int y, int z, int side) {
		return world.getTileEntity(x, y, z) instanceof TileEntitySuspicious tile && tile.brush(side, finished, getBrushSound());
	}

	@Override
	public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plant) {
		return finished.canSustainPlant(world, x, y, z, direction, plant) || super.canSustainPlant(world, x, y, z, direction, plant);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (world.getTileEntity(x, y, z) instanceof TileEntitySuspicious tile) {
			tile.checkReset();
		}
		super.updateTick(world, x, y, z, random);
	}

	@Override
	protected void func_149829_a/*onStartFalling*/(EntityFallingBlock entity) {
		entity.field_145813_c/*shouldDropItem*/ = false;
	}

	@Override
	public void func_149828_a/*onFinishFalling*/(World world, int x, int y, int z, int meta) {
		world.func_147480_a/*destroyBlock*/(x, y, z, false);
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
	protected boolean canSilkHarvest() {
		return false;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntitySuspicious();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[meta % STAGES];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[STAGES];
		for (int i = 0; i < STAGES; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_" + i);
		}
		blockIcon = icons[0];
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}
}
