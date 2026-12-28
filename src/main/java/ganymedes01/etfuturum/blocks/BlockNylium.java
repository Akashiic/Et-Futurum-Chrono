package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.world.generate.decorate.NyliumVegetation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

public class BlockNylium extends BaseSubtypesBlock implements IGrowable {

	private IIcon[] topIcons;

	public BlockNylium() {
		super(Material.rock, "crimson_nylium", "warped_nylium");
		setHardness(0.4F);
		setNames("nylium");
		setCreativeTab(EtFuturum.creativeTabBlocks);
		setBlockSound(ModSounds.soundNylium);
		setTickRandomly(true);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		super.updateTick(world, x, y, z, rand);
		if (isCovered(world, x, y + 1, z)) {
			world.setBlock(x, y, z, Blocks.netherrack, 0, 3);
		}
	}

	/**
	 * @return If the block closes the whole top of the nylium below it
	 */
	private static boolean isCovered(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.isOpaqueCube() && block.getMaterial() != Material.leaves || block.getMaterial() == Material.snow || block.getMaterial() == Material.craftedSnow) {
			return true;
		}
		int meta = world.getBlockMetadata(x, y, z);
		return block instanceof BlockSlab && (meta & 8) == 0 || block instanceof BlockStairs && (meta & 4) == 0;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(Blocks.netherrack);
	}

	/**
	 * It drops netherrack, which has no subtypes.
	 */
	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return world.getBlockMetadata(x, y, z) % getTypes().length;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plantable) {
		Block plant = plantable.getPlant(world, x, y, z);
		return plant != Blocks.nether_wart && plant != ModBlocks.WITHER_ROSE.get() && plantable.getPlantType(world, x, y, z) == EnumPlantType.Nether || plant instanceof BlockMushroom;
	}

	@Override
	public void onPlantGrow(World world, int x, int y, int z, int sourceX, int sourceY, int sourceZ) {
		if (world.rand.nextBoolean()) {
			world.setBlock(x, y, z, Blocks.netherrack, 0, 2);
		}
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
		if (ConfigExperiments.enableCrimsonBlocks) {
			list.add(new ItemStack(item, 1, 0));
		}
		if (ConfigExperiments.enableWarpedBlocks) {
			list.add(new ItemStack(item, 1, 1));
		}
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		switch (side) {
			case 1:
				return topIcons[meta % topIcons.length];
			case 0:
				return blockIcon;
			default:
				return getIcons()[meta % getIcons().length];
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		setIcons(new IIcon[getTypes().length]);
		topIcons = new IIcon[getTypes().length];
		for (int i = 0; i < getIcons().length; i++) {
			getIcons()[i] = reg.registerIcon(getTypes()[i] + "_side");
			topIcons[i] = reg.registerIcon(getTypes()[i]);
		}
		blockIcon = Blocks.netherrack.getIcon(0, 0);
	}

	/**
	 * Turns netherrack into the type of nylium next to it, or a random one if there are both.
	 *
	 * @return Whether there was any nylium
	 */
	public boolean spreadToNetherrack(World world, int x, int y, int z) {
		Block above = world.getBlock(x, y + 1, z);
		if (above.isOpaqueCube() || above.getMaterial().isLiquid() || above.getMaterial() == Material.leaves) {
			return false;
		}
		boolean crimson = false;
		boolean warped = false;
		for (int offX = -1; offX <= 1; offX++) {
			for (int offY = -1; offY <= 1; offY++) {
				for (int offZ = -1; offZ <= 1; offZ++) {
					if (world.getBlock(x + offX, y + offY, z + offZ) == this) {
						if (world.getBlockMetadata(x + offX, y + offY, z + offZ) == 0) {
							crimson = true;
						} else {
							warped = true;
						}
					}
				}
			}
		}
		if (!crimson && !warped) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlock(x, y, z, this, crimson && (!warped || world.rand.nextBoolean()) ? 0 : 1, 3);
		}
		return true;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return world.isAirBlock(x, y + 1, z) && (world.getBlockMetadata(x, y, z) == 0 ? WoodVariant.CRIMSON : WoodVariant.WARPED).isEnabled();
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World worldIn, Random random, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		NyliumVegetation.grow(world, rand, x, y + 1, z, world.getBlockMetadata(x, y, z) == 0);
	}
}
