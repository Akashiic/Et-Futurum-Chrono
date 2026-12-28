package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.renderer.block.BlockQuadModelRenderer;
import ganymedes01.etfuturum.client.renderer.item.HandTransforms;
import ganymedes01.etfuturum.client.renderer.item.ItemLight;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * Renders the pot in the world and as an item.
 */
public class TileEntityDecoratedPotRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

	private static final int BASE_ICON = 1;
	private static final float TILT = 1 / 64.0F;
	private static final float TURN = 0.125F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityDecoratedPot pot = (TileEntityDecoratedPot) tile;
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glRotatef(-90 * (pot.getBlockMetadata() & 3), 0, 1, 0);
		float progress = pot.getWobbleProgress(partialTicks);
		if (progress >= 0) {
			wobble(progress, pot.isPositiveWobble());
		}
		GL11.glTranslatef(-0.5F, 0, -0.5F);
		bindTexture(TextureMap.locationBlocksTexture);
		render(pot.getSherds());
		GL11.glPopMatrix();
	}

	private static void wobble(float progress, boolean positive) {
		if (positive) {
			float time = progress * 2 * (float) Math.PI;
			float tiltX = 1.5F * (MathHelper.cos(time) + 0.5F) * MathHelper.sin(time / 2) * TILT;
			GL11.glRotated(Math.toDegrees(tiltX), 1, 0, 0);
			GL11.glRotated(Math.toDegrees(MathHelper.sin(time) * TILT), 0, 0, 1);
		} else {
			GL11.glRotated(Math.toDegrees(MathHelper.sin(progress * 3 * (float) Math.PI) * TURN * (1 - progress)), 0, 1, 0);
		}
	}

	private static void render(String[] sherds) {
		BlockDecoratedPot block = (BlockDecoratedPot) ModBlocks.DECORATED_POT.get();
		GL11.glColor4f(1, 1, 1, 1);
		BlockQuadModelRenderer.drawModel(FurnitureModels.DECORATED_POT_BASE, icon -> block.getModelIcon(BASE_ICON, 0));
		BlockQuadModelRenderer.drawModel(FurnitureModels.DECORATED_POT_SIDES, side -> block.getPatternIcon(sherds[side]));
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return type != ItemRenderType.INVENTORY;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		if (type == ItemRenderType.ENTITY) {
			GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		} else if (type == ItemRenderType.INVENTORY) {
			ItemLight.FRONT.moveLights();
			HandTransforms.startSlot(30, 45, 0, 0, 0, 0, 0.6F);
		}
		render(TileEntityDecoratedPot.readSherds(stack.getTagCompound()));
		GL11.glPopMatrix();
		if (type == ItemRenderType.INVENTORY) {
			HandTransforms.endSlot();
			ItemLight.BLOCK.moveLights();
		}
	}
}
