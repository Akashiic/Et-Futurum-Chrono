package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenHugeFungus;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.List;
import java.util.Random;

public class BlockNetherFungus extends BlockNetherPlant implements ISubBlocksBlock, IGrowable {

	private IIcon[] icons;
	private final String[] types = new String[]{"crimson_fungus", "warped_fungus"};
	private static final String name = "roots"; //Bypass stupid MC dev warning for no translation key

	public BlockNetherFungus() {
		super(ModSounds.soundFungus, 0.5F, 0.5625F);
		setBlockName(name);
		setBlockTextureName(name);
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta % icons.length];
	}

	@Override
	public int getDamageValue(World worldIn, int x, int y, int z) {
		return damageDropped(worldIn.getBlockMetadata(x, y, z));
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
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
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[2];

		blockIcon = icons[0] = reg.registerIcon("crimson_fungus");
		icons[1] = reg.registerIcon("warped_fungus");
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
		return getTypes()[stack.getItemDamage() % types.length];
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return world.getBlock(x, y - 1, z) == ModBlocks.NYLIUM.get() && world.getBlockMetadata(x, y, z) == world.getBlockMetadata(x, y - 1, z);
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	public boolean func_149852_a(World worldIn, Random random, int x, int y, int z) {
		return (double) worldIn.rand.nextFloat() < 0.40D;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		boolean crimson = world.getBlockMetadata(x, y, z) == 0;
		WorldGenAbstractTree fungus = new WorldGenHugeFungus(true, 0, crimson ? 0 : 1,
				crimson ? ModBlocks.CRIMSON_STEM.get() : ModBlocks.WARPED_STEM.get(), ModBlocks.NETHER_WART.get(), true);
		fungus.generate(world, rand, x, y, z);
	}
}
