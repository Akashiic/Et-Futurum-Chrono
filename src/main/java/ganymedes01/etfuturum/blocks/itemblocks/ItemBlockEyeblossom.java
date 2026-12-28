package ganymedes01.etfuturum.blocks.itemblocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.blocks.BlockEyeblossom;
import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

/**
 * The part of the open flower that glows is another texture.
 */
public class ItemBlockEyeblossom extends BasePotableItemBlock {

	public ItemBlockEyeblossom(Block block) {
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderPasses(int damage) {
		return 2;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
		return ((BlockEyeblossom) field_150939_a/*blockInstance*/).getModelIcon(pass, damage);
	}
}
