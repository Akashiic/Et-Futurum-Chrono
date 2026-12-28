package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.renderer.item.ItemLight;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGrass;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Blocks that mobs hold or wear, lit like in the newer version. In 1.7.10, all sides of plants are as dark as if they were seen from below,
 * and grass is too bright.
 */
public final class EntityBlocks {

	private static final int CUBE = 0;
	private static final int CROSS = 1;
	private static final int WHITE = 0xFFFFFF;

	/** Where the leaves of plants begin and end */
	private static final float EDGE = 0.45F;
	/** Puts the colored part of the sides of grass before the dirt */
	private static final double OVERLAY = 0.001D;

	private EntityBlocks() {
	}

	/**
	 * Draws a block with its middle in the origin. The texture of the blocks has to be bound, and the matrix must not be mirrored.
	 */
	public static void render(RenderBlocks renderer, Block block, int metadata) {
		if (ConfigFunctions.enableNewTextures && !renderer.hasOverrideBlockTexture()) {
			if (block.getRenderType() == CROSS) {
				renderPlant(block.getIcon(0, metadata), block.getRenderColor(metadata));
				return;
			}
			if (block.getRenderType() == CUBE && block.getRenderColor(metadata) != WHITE) {
				renderColoredCube(renderer, block, metadata);
				return;
			}
		}
		renderer.renderBlockAsItem(block, metadata, 1);
	}

	/**
	 * Turned sides have the light of the direction that is closest to them.
	 */
	private static void renderPlant(IIcon icon, int color) {
		boolean isCulled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
		boolean isRescaled = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		setColor(tessellator, color, ItemLight.getLimit(0, 0, 1));
		tessellator.setNormal(0, 0, 1);
		addLeaf(tessellator, icon, -EDGE, EDGE, EDGE, -EDGE);
		addLeaf(tessellator, icon, -EDGE, -EDGE, EDGE, EDGE);
		setColor(tessellator, color, ItemLight.getLimit(0, 0, -1));
		tessellator.setNormal(0, 0, -1);
		addLeaf(tessellator, icon, EDGE, -EDGE, -EDGE, EDGE);
		addLeaf(tessellator, icon, EDGE, EDGE, -EDGE, -EDGE);
		tessellator.draw();
		if (!isRescaled) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
		if (!isCulled) {
			GL11.glDisable(GL11.GL_CULL_FACE);
		}
	}

	/**
	 * @param left Of the one who sees this side
	 */
	private static void addLeaf(Tessellator tessellator, IIcon icon, float leftX, float leftZ, float rightX, float rightZ) {
		tessellator.addVertexWithUV(leftX, 0.5F, leftZ, icon.getMinU(), icon.getMinV());
		tessellator.addVertexWithUV(leftX, -0.5F, leftZ, icon.getMinU(), icon.getMaxV());
		tessellator.addVertexWithUV(rightX, -0.5F, rightZ, icon.getMaxU(), icon.getMaxV());
		tessellator.addVertexWithUV(rightX, 0.5F, rightZ, icon.getMaxU(), icon.getMinV());
	}

	private static void renderColoredCube(RenderBlocks renderer, Block block, int metadata) {
		int color = block.getRenderColor(metadata);
		boolean isGrass = block == Blocks.grass;
		block.setBlockBoundsForItemRender();
		renderer.setRenderBoundsFromBlock(block);
		GL11.glPushMatrix();
		GL11.glRotatef(90, 0, 1, 0);
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			renderSide(renderer, block, side, block.getIcon(side.ordinal(), metadata), isGrass && side != ForgeDirection.UP ? WHITE : color, 0);
			if (isGrass && side.offsetY == 0) {
				renderSide(renderer, block, side, BlockGrass.getIconSideOverlay(), color, OVERLAY);
			}
		}
		GL11.glPopMatrix();
		GL11.glColor4f(1, 1, 1, 1);
	}

	private static void renderSide(RenderBlocks renderer, Block block, ForgeDirection side, IIcon icon, int color, double distance) {
		double x = side.offsetX * distance;
		double y = side.offsetY * distance;
		double z = side.offsetZ * distance;
		Tessellator tessellator = Tessellator.instance;
		float limit = ItemLight.getLimit(side.offsetX, side.offsetY, side.offsetZ);
		tessellator.startDrawingQuads();
		setColor(tessellator, color, limit);
		tessellator.setNormal(side.offsetX, side.offsetY, side.offsetZ);
		switch (side) {
			case DOWN -> renderer.renderFaceYNeg(block, x, y, z, icon);
			case UP -> renderer.renderFaceYPos(block, x, y, z, icon);
			case NORTH -> renderer.renderFaceZNeg(block, x, y, z, icon);
			case SOUTH -> renderer.renderFaceZPos(block, x, y, z, icon);
			case WEST -> renderer.renderFaceXNeg(block, x, y, z, icon);
			default -> renderer.renderFaceXPos(block, x, y, z, icon);
		}
		tessellator.draw();
	}

	private static void setColor(Tessellator tessellator, int color, float limit) {
		tessellator.setColorOpaque_F((color >> 16 & 255) / 255.0F * limit, (color >> 8 & 255) / 255.0F * limit, (color & 255) / 255.0F * limit);
	}
}
