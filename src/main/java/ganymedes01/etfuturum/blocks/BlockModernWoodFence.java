package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.BambooFenceModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

public class BlockModernWoodFence extends BlockFence implements ISubBlocksBlock, IQuadModelBlock {

	private static final int BAMBOO = 4;

	@SideOnly(Side.CLIENT)
	private IIcon bambooIcon;
	@SideOnly(Side.CLIENT)
	private IIcon bambooParticleIcon;

	final BlockModernWoodPlanks basePlanks;
	final String[] types;

	public BlockModernWoodFence() {
		super(null, Material.wood);
		setHardness(2.0F);
		setResistance(5.0F);
		setStepSound(Block.soundTypeWood);
		basePlanks = (BlockModernWoodPlanks) ModBlocks.WOOD_PLANKS.get();
		types = ArrayUtils.clone(basePlanks.getTypes()); //We need to clone it to not ruin the regular plank type icons
		for (int i = 0; i < types.length; i++) {
			types[i] = types[i].replace("planks", "fence");
		}
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list) {
		ModBlocks.WOOD_PLANKS.get().getSubBlocks(itemIn, tab, list);
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return isBamboo(meta) ? bambooParticleIcon : basePlanks.getIcon(side, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if (ConfigBlocksItems.enableBambooBlocks) {
			bambooIcon = reg.registerIcon("bamboo_fence");
			bambooParticleIcon = reg.registerIcon("bamboo_fence_particle");
		}
	}

	/**
	 * It has its own texture and shape.
	 */
	public boolean isBamboo(int meta) {
		return ConfigBlocksItems.enableBambooBlocks && meta % types.length == BAMBOO;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int sides = 0;
		if (canConnectFenceTo(world, x, y, z - 1)) {
			sides |= 1;
		}
		if (canConnectFenceTo(world, x + 1, y, z)) {
			sides |= 2;
		}
		if (canConnectFenceTo(world, x, y, z + 1)) {
			sides |= 4;
		}
		if (canConnectFenceTo(world, x - 1, y, z)) {
			sides |= 8;
		}
		return BambooFenceModels.FENCE[sides];
	}

	@Override
	public QuadModel getItemModel() {
		return BambooFenceModels.FENCE_ITEM;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return bambooIcon;
	}

	@Override
	public int getDamageValue(World worldIn, int x, int y, int z) {
		return damageDropped(worldIn.getBlockMetadata(x, y, z));
	}

	@Override
	public int damageDropped(int meta) {
		return meta % getTypes().length;
	}

	@Override
	public boolean canPlaceTorchOnTop(World world, int x, int y, int z) {
		return true;
	}

	@Override
	public boolean canConnectFenceTo(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block instanceof BlockWoodFence || block instanceof BlockModernWoodFence || block instanceof BlockWoodFenceGate || super.canConnectFenceTo(world, x, y, z);
	}

	@Override
	public IIcon[] getIcons() {
		return basePlanks.getIcons();
	}

	@Override
	public String[] getTypes() {
		return types;
	}

	@Override
	public String getNameFor(ItemStack stack) {
		return types[stack.getItemDamage() % types.length];
	}

	@Override
	public int getRenderType() {
		//We need to do this because some things stupidly check if there's a fence by checking if the render type is 11 and not if it's instance of Fence!!!
		if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
			return RenderIDs.FENCE;
		}
		return super.getRenderType();
	}

	@Override
	public boolean isFlammable(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		if (ConfigFunctions.enableExtraBurnableBlocks) {
			int meta = aWorld.getBlockMetadata(aX, aY, aZ) % getTypes().length;
			return meta > 1;
		}
		return false;
	}

	@Override
	public int getFlammability(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		return isFlammable(aWorld, aX, aY, aZ, aSide) ? 20 : 0;
	}

	@Override
	public int getFireSpreadSpeed(IBlockAccess aWorld, int aX, int aY, int aZ, ForgeDirection aSide) {
		return isFlammable(aWorld, aX, aY, aZ, aSide) ? 5 : 0;
	}
}
