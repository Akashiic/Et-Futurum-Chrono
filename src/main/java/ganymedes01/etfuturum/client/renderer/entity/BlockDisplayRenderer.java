package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.entities.EntityBlockDisplay;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class BlockDisplayRenderer extends DisplayRenderer<EntityBlockDisplay> {

	private static final int RENDER_PASSES = 2;
	private static final int CROSS = 1;
	private static final int WHITE = 0xFFFFFF;

	private final SingleBlock access = new SingleBlock();
	private final RenderBlocks renderer = new RenderBlocks(access);

	@Override
	protected void renderContent(EntityBlockDisplay display, float progress, float partialTicks) {
		Block block = display.getBlock();
		if (block == Blocks.air) {
			return;
		}
		access.block = block;
		access.metadata = display.getMetadata();
		access.brightness = display.getBrightnessForRender(partialTicks);

		if (block.getRenderType() == CROSS && block.getRenderColor(display.getMetadata()) == WHITE) {
			renderPlant(block, display.getMetadata());
		} else if (!renderBlock(block)) {
			renderAsItem(block, display.getMetadata());
		}
	}

	private void renderPlant(Block block, int metadata) {
		bindTexture(TextureMap.locationBlocksTexture);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPushMatrix();
		GL11.glTranslatef(0.5F, 0.5F, 0.5F);
		EntityBlocks.render(renderer, block, metadata);
		GL11.glPopMatrix();
	}

	private boolean renderBlock(Block block) {
		boolean isDrawn = false;
		int previousPass = MinecraftForgeClient.getRenderPass();
		bindTexture(TextureMap.locationBlocksTexture);
		RenderHelper.disableStandardItemLighting();
		GL11.glColor4f(1, 1, 1, 1);
		Tessellator tessellator = Tessellator.instance;
		try {
			for (int pass = 0; pass < RENDER_PASSES; pass++) {
				if (!block.canRenderInPass(pass)) {
					continue;
				}
				if (pass > 0) {
					GL11.glEnable(GL11.GL_BLEND);
					OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
				}
				ForgeHooksClient.setRenderPass(pass);
				tessellator.startDrawingQuads();
				tessellator.setTranslation(-SingleBlock.X, -SingleBlock.Y, -SingleBlock.Z);
				renderer.renderAllFaces = true;
				isDrawn |= renderer.renderBlockByRenderType(block, SingleBlock.X, SingleBlock.Y, SingleBlock.Z);
				tessellator.setTranslation(0, 0, 0);
				tessellator.draw();
			}
		} finally {
			renderer.clearOverrideBlockTexture();
			ForgeHooksClient.setRenderPass(previousPass);
		}
		GL11.glDisable(GL11.GL_BLEND);
		enableLighting();
		return isDrawn;
	}

	/**
	 * Chests and some blocks of mods are only drawn by their tile entity, which doesn't exist here.
	 */
	private static void renderAsItem(Block block, int metadata) {
		Item item = Item.getItemFromBlock(block);
		if (item == null || !ItemDisplayRenderer.isBlock(new ItemStack(item))) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslatef(0.5F, 0.5F, 0.5F);
		boolean isChest = block instanceof BlockChest || block instanceof BlockEnderChest || block instanceof BlockCopperChest;
		if (isChest) {
			GL11.glRotatef(block instanceof BlockCopperChest ? (2 - BlockCopperChest.getFacing(metadata)) * 90 : getChestAngle(metadata), 0, 1, 0);
		}
		ItemDisplayRenderer.render(new ItemStack(item, 1, isChest ? 0 : metadata), "none", 1, 1, 1);
		GL11.glPopMatrix();
	}

	private static float getChestAngle(int metadata) {
		return switch (ForgeDirection.getOrientation(metadata)) {
			case NORTH -> 180;
			case WEST -> 270;
			case EAST -> 90;
			default -> 0;
		};
	}

	/**
	 * A world with nothing but one block.
	 */
	private static class SingleBlock implements IBlockAccess {

		/** Displays have the colors that items have, wherever they are. */
		private static final BiomeGenBase NO_BIOME = new BiomeGenBase(0, false) {
			@Override
			public int getBiomeGrassColor(int x, int y, int z) {
				return ColorizerGrass.getGrassColor(0.5, 1);
			}

			@Override
			public int getBiomeFoliageColor(int x, int y, int z) {
				return ColorizerFoliage.getFoliageColorBasic();
			}
		};

		/** Plants are moved a bit depending on where they are. Here they are almost in the middle. */
		private static final int X = 4;
		private static final int Y = 143;
		private static final int Z = 19;

		private Block block = Blocks.air;
		private int metadata;
		private int brightness;

		private static boolean isPlace(int x, int y, int z) {
			return x == X && y == Y && z == Z;
		}

		@Override
		public Block getBlock(int x, int y, int z) {
			if (isPlace(x, y, z)) {
				return block;
			}
			//Fire only burns on something
			return block == Blocks.fire && isPlace(x, y + 1, z) ? Blocks.stone : Blocks.air;
		}

		@Override
		public TileEntity getTileEntity(int x, int y, int z) {
			return null;
		}

		@Override
		public int getLightBrightnessForSkyBlocks(int x, int y, int z, int blockLight) {
			return Math.max(brightness & 0xFFFF, blockLight << 4) | brightness & 0xFFFF0000;
		}

		@Override
		public int getBlockMetadata(int x, int y, int z) {
			return isPlace(x, y, z) ? metadata : 0;
		}

		@Override
		public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
			return 0;
		}

		@Override
		public boolean isAirBlock(int x, int y, int z) {
			return getBlock(x, y, z) == Blocks.air;
		}

		@Override
		public BiomeGenBase getBiomeGenForCoords(int x, int z) {
			return NO_BIOME;
		}

		@Override
		public int getHeight() {
			return 256;
		}

		@Override
		public boolean extendedLevelsInChunkCache() {
			return false;
		}

		@Override
		public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean fallback) {
			return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
		}
	}
}
