package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

import java.util.Random;

public class BlockSilkedMushroom extends Block {

	/** Shows the same side on all of them */
	public static final int CAP = 14;
	public static final int STEM = 15;

	private final Block block;
	private final int metadata;

	public BlockSilkedMushroom(Block block, String name, int metadata) {
		super(Material.wood);
		this.block = block;
		this.metadata = metadata;
		setHardness(0.2F);
		setStepSound(soundTypeWood);
		setBlockName(Utils.getUnlocalisedName(name));
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public int quantityDropped(Random rand) {
		return metadata == STEM ? 0 : Math.max(0, rand.nextInt(10) - 7);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return block.getItemDropped(meta, rand, fortune);
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return block.getIcon(side, metadata);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		// Icons taken from original Block
	}
}