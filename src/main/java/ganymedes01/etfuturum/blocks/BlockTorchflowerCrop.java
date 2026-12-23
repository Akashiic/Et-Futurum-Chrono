package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.BlockCrops;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Has two stages, after them it turns into a torchflower.
 */
public class BlockTorchflowerCrop extends BlockCrops {

	private static final int STAGES = 2;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockTorchflowerCrop() {
		setCreativeTab(null);
		setBlockName(Utils.getUnlocalisedName("torchflower_crop"));
		setBlockTextureName("torchflower_crop");
		Utils.setBlockSound(this, ModSounds.soundCrops);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(3) != 0) {
			super.updateTick(world, x, y, z, random);
			if (world.getBlock(x, y, z) == this) {
				setStage(world, x, y, z, world.getBlockMetadata(x, y, z));
			}
		}
	}

	private void setStage(World world, int x, int y, int z, int stage) {
		if (stage >= STAGES) {
			world.setBlock(x, y, z, ModBlocks.TORCHFLOWER.get());
		} else {
			world.setBlockMetadataWithNotify(x, y, z, stage, 2);
		}
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random random, int x, int y, int z) {
		setStage(world, x, y, z, world.getBlockMetadata(x, y, z) + 1);
	}

	/**
	 * MCP name: {@code getSeed}
	 */
	@Override
	protected Item func_149866_i() {
		return ModItems.TORCHFLOWER_SEEDS.get();
	}

	/**
	 * MCP name: {@code getCrop}
	 */
	@Override
	protected Item func_149865_P() {
		return ModItems.TORCHFLOWER_SEEDS.get();
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds(0.3125F, 0, 0.3125F, 0.6875F, world.getBlockMetadata(x, y, z) == 0 ? 0.375F : 0.625F, 0.6875F);
	}

	@Override
	public int getRenderType() {
		return 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[Math.min(meta, STAGES - 1)];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[STAGES];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_stage" + i);
		}
	}
}
