package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.world.SurvivalSources;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenCherryTrees;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenMangroveTree;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenPaleOakTrees;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenPoplarTrees;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.event.terraingen.TerrainGen;

import java.util.List;
import java.util.Random;

public class BlockModernSapling extends BlockSapling implements ISubBlocksBlock {
	public static final int PALE_OAK = 2;
	public static final int POPLAR = 3;

	private final String[] types = new String[]{"mangrove_propagule", "cherry_sapling", "pale_oak_sapling", "poplar_sapling"};
	private final IIcon[] icons = new IIcon[types.length];
	private IIcon propaguleItemIcon;

	public BlockModernSapling() {
		setStepSound(Block.soundTypeGrass);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list) {
		if (ConfigExperiments.enableMangroveBlocks) {
			list.add(new ItemStack(itemIn, 1, 0));
		}
		if (ConfigBlocksItems.enableCherryBlocks) {
			list.add(new ItemStack(itemIn, 1, 1));
		}
		if (ConfigBlocksItems.enablePaleOakBlocks) {
			list.add(new ItemStack(itemIn, 1, PALE_OAK));
		}
		if (ConfigBlocksItems.enablePoplarBlocks) {
			list.add(new ItemStack(itemIn, 1, POPLAR));
		}
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		int type = (meta & 7) % icons.length;
		//The item asks for another side than the block in the world
		return type == 0 && side != 0 ? propaguleItemIcon : icons[type];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		for (int i = 0; i < icons.length; ++i) {
			icons[i] = reg.registerIcon(types[i]);
		}
		propaguleItemIcon = reg.registerIcon(types[0] + "_item");
	}

	private static final WorldGenAbstractTree cherry = new WorldGenCherryTrees(true);
	private static final WorldGenAbstractTree mangrove = new WorldGenMangroveTree(true);
	private static final WorldGenAbstractTree paleOak = new WorldGenPaleOakTrees(true);
	private static final WorldGenAbstractTree poplar = new WorldGenPoplarTrees(true);

	/**
	 * MCP name: {@code growTree}
	 */
	@Override
	public void func_149878_d(World p_149878_1_, int p_149878_2_, int p_149878_3_, int p_149878_4_, Random p_149878_5_) {
		if (!TerrainGen.saplingGrowTree(p_149878_1_, p_149878_5_, p_149878_2_, p_149878_3_, p_149878_4_)) {
			return;
		}

		int l = p_149878_1_.getBlockMetadata(p_149878_2_, p_149878_3_, p_149878_4_) & 7;
		WorldGenAbstractTree tree = null;

		switch (l) {
			case 0:
				if (ConfigExperiments.enableMangroveBlocks) {
					tree = mangrove;
				}
				break;
			case 1:
				if (ConfigBlocksItems.enableCherryBlocks) {
					tree = cherry;
				}
				break;
			case PALE_OAK:
				if (ConfigBlocksItems.enablePaleOakBlocks) {
					growPaleOak(p_149878_1_, p_149878_2_, p_149878_3_, p_149878_4_, p_149878_5_);
				}
				return;
			case POPLAR:
				if (ConfigBlocksItems.enablePoplarBlocks) {
					tree = poplar;
				}
				break;
		}

		if (tree != null) {
			Block block = p_149878_1_.getBlock(p_149878_2_, p_149878_3_, p_149878_4_);
			int meta = p_149878_1_.getBlockMetadata(p_149878_2_, p_149878_3_, p_149878_4_);
			p_149878_1_.setBlock(p_149878_2_, p_149878_3_, p_149878_4_, Blocks.air);
			boolean success = tree.generate(p_149878_1_, p_149878_5_, p_149878_2_, p_149878_3_, p_149878_4_);
			if (!success) {
				p_149878_1_.setBlock(p_149878_2_, p_149878_3_, p_149878_4_, block, meta, 2);
			}
		}
	}

	/**
	 * Like dark oak, it only grows from 4 saplings in a square.
	 */
	private void growPaleOak(World world, int x, int y, int z, Random random) {
		for (int cornerX = x; cornerX >= x - 1; cornerX--) {
			for (int cornerZ = z; cornerZ >= z - 1; cornerZ--) {
				if (!isPaleOakSquare(world, cornerX, y, cornerZ)) {
					continue;
				}
				setSquare(world, cornerX, y, cornerZ, Blocks.air, 0);
				if (paleOak.generate(world, random, cornerX, y, cornerZ)) {
					SurvivalSources.growResin(world, random, cornerX, y, cornerZ);
				} else {
					setSquare(world, cornerX, y, cornerZ, this, PALE_OAK);
				}
				return;
			}
		}
	}

	private boolean isPaleOakSquare(World world, int x, int y, int z) {
		return func_149880_a(world, x, y, z, PALE_OAK) && func_149880_a(world, x + 1, y, z, PALE_OAK)
				&& func_149880_a(world, x, y, z + 1, PALE_OAK) && func_149880_a(world, x + 1, y, z + 1, PALE_OAK);
	}

	private static void setSquare(World world, int x, int y, int z, Block block, int meta) {
		for (int i = 0; i < 4; i++) {
			world.setBlock(x + (i & 1), y, z + (i >> 1), block, meta, 4);
		}
	}

	@Override
	public IIcon[] getIcons() {
		return icons;
	}

	@Override
	public String[] getTypes() {
		return types;
	}

	@Override
	public String getNameFor(ItemStack stack) {
		return types[stack.getItemDamage() % types.length];
	}
}
