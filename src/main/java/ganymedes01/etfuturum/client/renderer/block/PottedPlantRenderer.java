package ganymedes01.etfuturum.client.renderer.block;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockAzalea;
import ganymedes01.etfuturum.blocks.BlockBamboo;
import ganymedes01.etfuturum.blocks.BlockEyeblossom;
import ganymedes01.etfuturum.client.model.quad.PottedPlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

import java.util.function.IntFunction;

/**
 * Renders the plants in flower pots that are not just the crossed squares of the plant.
 */
public final class PottedPlantRenderer {

	private static final int MANGROVE_PROPAGULE = 0;

	private PottedPlantRenderer() {
	}

	/**
	 * @return If the plant has its own shape, so that the default one must not be rendered
	 */
	public static boolean hasOwnShape(Block block, int meta) {
		return block == Blocks.cactus || block instanceof BlockAzalea || ModBlocks.SAPLING.isEnabled() && block == ModBlocks.SAPLING.get() && meta == MANGROVE_PROPAGULE;
	}

	public static void render(RenderBlocks renderer, Block pot, int x, int y, int z, Item plant, int meta) {
		Block block = Block.getBlockFromItem(plant);
		if (block instanceof BlockAzalea azalea) {
			IIcon[] icons = azalea.getPottedIcons(meta);
			draw(renderer, pot, x, y, z, PottedPlantModels.AZALEA, icon -> icons[icon]);
		} else if (block instanceof BlockEyeblossom eyeblossom) {
			IIcon glow = eyeblossom.getModelIcon(1, 0);
			if (glow != null) {
				draw(renderer, pot, x, y, z, PottedPlantModels.GLOW, icon -> glow);
			}
		} else if (ModItems.BAMBOO.isEnabled() && plant == ModItems.BAMBOO.get()) {
			if (ModBlocks.BAMBOO.get() instanceof BlockBamboo bamboo) {
				draw(renderer, pot, x, y, z, PottedPlantModels.BAMBOO, icon -> icon == 0 ? bamboo.getIcon(2, 0) : bamboo.leaves[0]);
			}
		} else if (hasOwnShape(block, meta)) {
			QuadModel model = block == Blocks.cactus ? PottedPlantModels.CACTUS : PottedPlantModels.MANGROVE_PROPAGULE;
			draw(renderer, pot, x, y, z, model, icon -> block.getIcon(icon == 0 ? 2 : 1, meta));
		}
	}

	private static void draw(RenderBlocks renderer, Block pot, int x, int y, int z, QuadModel model, IntFunction<IIcon> icons) {
		BlockQuadModelRenderer.addModel(Tessellator.instance, model, renderer.hasOverrideBlockTexture() ? icon -> renderer.overrideBlockTexture : icons,
				pot.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z), 1, 1, 1, x, y, z);
	}
}
