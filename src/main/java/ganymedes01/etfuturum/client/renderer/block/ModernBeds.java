package ganymedes01.etfuturum.client.renderer.block;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.ModernModels;
import ganymedes01.etfuturum.client.model.quad.ModernModels.ModernModel;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.io.IOException;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The beds with the models of the newer version. Their left and right sides are different, and the legs have their own inner sides.
 */
@SideOnly(Side.CLIENT)
public final class ModernBeds {

	private static final String TEXTURE_FOLDER = "block/";
	private static final int DIRECTIONS = 4;

	private static final Map<Block, Bed> BEDS = new IdentityHashMap<>();

	private ModernBeds() {
	}

	public static void load() {
		try {
			BEDS.put(Blocks.bed, new Bed("red"));
			for (ModBlocks bed : ModBlocks.BEDS) {
				if (bed.isEnabled()) {
					String name = bed.name().toLowerCase(Locale.ROOT);
					BEDS.put(bed.get(), new Bed(name.substring(0, name.length() - "_bed".length())));
				}
			}
		} catch (IOException | RuntimeException e) {
			BEDS.clear();
			ModernModels.logFailure(e);
		}
	}

	/**
	 * @return false if the bed has no new model
	 */
	public static boolean renderInWorld(RenderBlocks renderer, Block block, int x, int y, int z) {
		Bed bed = BEDS.get(block);
		if (bed == null) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		//The first direction is south, and the models look to the north
		Half half = (BlockBed.isBlockHeadOfBed(meta) ? bed.heads : bed.feet)[BlockDirectional.getDirection(meta) + 2 & 3];
		BlockQuadModelRenderer.addModel(Tessellator.instance, half.model.getQuads(), icon -> renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : half.icons[icon],
				block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z), 1, 1, 1, x, y, z);
		return true;
	}

	/**
	 * Draws both halves, the head is in the space of the block and the foot is to the south of it. The texture of the blocks has to be bound.
	 *
	 * @return false if the bed has no new model
	 */
	public static boolean renderItem(Block block) {
		Bed bed = BEDS.get(block);
		if (bed == null) {
			return false;
		}
		Tessellator tessellator = Tessellator.instance;
		BlockQuadModelRenderer.drawModel(bed.heads[0].model.getQuads(), icon -> bed.heads[0].icons[icon]);
		tessellator.setTranslation(0, 0, 1);
		BlockQuadModelRenderer.drawModel(bed.feet[0].model.getQuads(), icon -> bed.feet[0].icons[icon]);
		tessellator.setTranslation(0, 0, 0);
		return true;
	}

	public static class Textures {

		@SubscribeEvent
		public void onTextureStitch(TextureStitchEvent.Pre event) {
			if (event.map.getTextureType() == 0) {
				for (Bed bed : BEDS.values()) {
					for (int i = 0; i < DIRECTIONS; i++) {
						bed.heads[i].registerIcons(event.map);
						bed.feet[i].registerIcons(event.map);
					}
				}
			}
		}
	}

	private static final class Bed {
		private final Half[] heads = new Half[DIRECTIONS];
		private final Half[] feet = new Half[DIRECTIONS];

		private Bed(String color) throws IOException {
			for (int i = 0; i < DIRECTIONS; i++) {
				heads[i] = new Half(ModernModels.load(color + "_bed_head", 0, i * 90));
				feet[i] = new Half(ModernModels.load(color + "_bed_foot", 0, i * 90));
			}
		}
	}

	private static final class Half {
		private final ModernModel model;
		private final IIcon[] icons;

		private Half(ModernModel model) {
			this.model = model;
			icons = new IIcon[model.getTextures().size()];
		}

		private void registerIcons(TextureMap map) {
			List<String> textures = model.getTextures();
			for (int i = 0; i < icons.length; i++) {
				icons[i] = map.registerIcon(textures.get(i).substring(TEXTURE_FOLDER.length()));
			}
		}
	}
}
