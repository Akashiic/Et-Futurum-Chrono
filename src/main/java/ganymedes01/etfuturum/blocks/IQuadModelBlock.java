package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * A block with the render type {@link ganymedes01.etfuturum.lib.RenderIDs#QUAD_MODEL} or {@link ganymedes01.etfuturum.lib.RenderIDs#QUAD_MODEL_2D_ITEM}.
 */
public interface IQuadModelBlock {

	/**
	 * Can be called from other threads, so the model can not be changed after it was returned.
	 */
	QuadModel getModel(IBlockAccess world, int x, int y, int z);

	/**
	 * Only used by {@link ganymedes01.etfuturum.lib.RenderIDs#QUAD_MODEL}.
	 */
	default QuadModel getItemModel() {
		return null;
	}

	/**
	 * For items that don't all look the same.
	 */
	default QuadModel getItemModel(int damage) {
		return getItemModel();
	}

	/**
	 * @param icon The number of the icon in the quads of the model
	 */
	@SideOnly(Side.CLIENT)
	IIcon getModelIcon(int icon, int meta);

	/**
	 * @return How far the model is moved away from the center of the block at most, in a direction that depends on its position
	 */
	default double getMaxModelOffset() {
		return 0;
	}
}
