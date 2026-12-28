package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.BlockCrops;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

public class BlockBeetroot extends BlockCrops {

	/** The first metadata of each stage */
	private static final int[] STAGES = {0, 2, 4, 7};

	private IIcon[] icons;

	public BlockBeetroot() {
		setCreativeTab(null);
		setBlockTextureName("beetroots");
		setBlockName(Utils.getUnlocalisedName("beetroots"));
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		if (meta < 7) {
			if (meta == 6)
				meta = 5;
			return icons[meta >> 1];
		}
		return icons[3];
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(3) == 0) {
			checkAndDropBlock(world, x, y, z);
			return;
		}
		int oldMeta = world.getBlockMetadata(x, y, z);
		super.updateTick(world, x, y, z, random);
		if (world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) > oldMeta) {
			growTo(world, x, y, z, getStage(oldMeta) + 1);
		}
	}

	/**
	 * MCP name: {@code growCrops}
	 */
	@Override
	public void func_149863_m(World world, int x, int y, int z) {
		growTo(world, x, y, z, getStage(world.getBlockMetadata(x, y, z)) + MathHelper.getRandomIntegerInRange(world.rand, 2, 5) / 3);
	}

	private static int getStage(int meta) {
		return meta >= 7 ? 3 : Math.min(meta >> 1, 2);
	}

	private static void growTo(World world, int x, int y, int z, int stage) {
		world.setBlockMetadataWithNotify(x, y, z, STAGES[Math.min(stage, STAGES.length - 1)], 2);
	}

	/**
	 * MCP name: {@code getSeed}
	 */
	@Override
	protected Item func_149866_i() {
		return ModItems.BEETROOT_SEEDS.get();
	}

	/**
	 * MCP name: {@code getCrop}
	 */
	@Override
	protected Item func_149865_P() {
		return ModItems.BEETROOT.get();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[4];
		for (int i = 0; i < icons.length; i++)
			icons[i] = reg.registerIcon(getTextureName() + "_stage" + i);
	}
}