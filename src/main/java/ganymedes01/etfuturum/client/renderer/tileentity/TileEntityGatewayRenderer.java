package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.EndPortalEffect;
import ganymedes01.etfuturum.client.renderer.ShaderPacks;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.tileentities.TileEntityGateway;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityGatewayRenderer extends TileEntitySpecialRenderer {
	private static final ResourceLocation END_GATEWAY_BEAM_TEXTURE = new ResourceLocation("textures/entity/end_gateway_beam.png");
	private static final ResourceLocation END_PORTAL_TEXTURE = new ResourceLocation("textures/entity/end_portal.png");
	/** Of the texture, on each face. */
	private static final double TEXTURE_PART = 0.2D;
	/** Milliseconds until the texture is at the same place again. */
	private static final long TEXTURE_PERIOD = 100000L;
	private static final int FULL_BRIGHTNESS = 0xF000F0;

	public void renderTileEntityAt(TileEntityGateway te, double x, double y, double z, float destroyStage) {
		if (te.isSpawning() || te.isCoolingDown()) {
			GL11.glDisable(GL11.GL_FOG);
			GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
			this.bindTexture(END_GATEWAY_BEAM_TEXTURE);
			float f = te.isSpawning() ? te.getSpawnPercent(destroyStage) : te.getCooldownPercent(destroyStage);
			double d0 = te.isSpawning() ? 255.0D : 50.0D;
			f = MathHelper.sin(f * (float) Math.PI);
			int j = MathHelper.floor_double((double) f * d0);
			float[] afloat = EntitySheep.fleeceColorTable[te.isSpawning() ? ConfigBlocksItems.endGatewaySpawnColor : ConfigBlocksItems.endGatewayEntryColor];
			TileEntityNewBeaconRenderer.renderBeamSegment(x, y, z, destroyStage, f, (double) te.getWorldObj().getTotalWorldTime(), 0, j, afloat, 0.15D, 0.175D);
			TileEntityNewBeaconRenderer.renderBeamSegment(x, y, z, destroyStage, f, (double) te.getWorldObj().getTotalWorldTime(), 0, -j, afloat, 0.15D, 0.175D);
			GL11.glEnable(GL11.GL_FOG);
		}

		if (ShaderPacks.isInUse()) {
			drawForShaders(te, x, y, z);
		} else {
			EndPortalEffect.draw(EndPortalEffect.GATEWAY_LAYERS, EndPortalEffect.getTime(te.getWorldObj(), destroyStage), () -> addFaces(te, x, y, z, false));
		}
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	/**
	 * Shader packs can't have the layers, so it looks like the portals that Angelica draws for them.
	 */
	private void drawForShaders(TileEntityGateway te, double x, double y, double z) {
		bindTexture(END_PORTAL_TEXTURE);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_F(0.075F, 0.15F, 0.2F, 1F);
		tessellator.setBrightness(FULL_BRIGHTNESS);
		addFaces(te, x, y, z, true);
		tessellator.draw();
	}

	private static void addFaces(TileEntityGateway te, double x, double y, double z, boolean hasTexture) {
		if (te.shouldRenderFace(EnumFacing.SOUTH)) {
			addFace(hasTexture, x, y, z, 0, 0, 1, new int[][]{{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}});
		}
		if (te.shouldRenderFace(EnumFacing.NORTH)) {
			addFace(hasTexture, x, y, z, 0, 0, -1, new int[][]{{0, 1, 0}, {1, 1, 0}, {1, 0, 0}, {0, 0, 0}});
		}
		//TODO: Swapped east and west since their X value is wrong. Maybe I'll find a better way to fix it, hopefully.
		if (te.shouldRenderFace(EnumFacing.WEST)) {
			addFace(hasTexture, x, y, z, 1, 0, 0, new int[][]{{1, 1, 0}, {1, 1, 1}, {1, 0, 1}, {1, 0, 0}});
		}
		if (te.shouldRenderFace(EnumFacing.EAST)) {
			addFace(hasTexture, x, y, z, -1, 0, 0, new int[][]{{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}});
		}
		if (te.shouldRenderFace(EnumFacing.DOWN)) {
			addFace(hasTexture, x, y, z, 0, -1, 0, new int[][]{{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}});
		}
		if (te.shouldRenderFace(EnumFacing.UP)) {
			addFace(hasTexture, x, y, z, 0, 1, 0, new int[][]{{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}});
		}
	}

	private static void addFace(boolean hasTexture, double x, double y, double z, int normalX, int normalY, int normalZ, int[][] corners) {
		Tessellator tessellator = Tessellator.instance;
		if (!hasTexture) {
			for (int[] corner : corners) {
				tessellator.addVertex(x + corner[0], y + corner[1], z + corner[2]);
			}
			return;
		}
		double shift = Minecraft.getSystemTime() % TEXTURE_PERIOD / (double) TEXTURE_PERIOD;
		tessellator.setNormal(normalX, normalY, normalZ);
		for (int i = 0; i < corners.length; i++) {
			int[] corner = corners[i];
			tessellator.addVertexWithUV(x + corner[0], y + corner[1], z + corner[2],
					shift + (i == 1 || i == 2 ? TEXTURE_PART : 0), shift + (i >= 2 ? TEXTURE_PART : 0));
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity p_147500_1_, double p_147500_2_, double p_147500_4_, double p_147500_6_, float p_147500_8_) {
		this.renderTileEntityAt((TileEntityGateway) p_147500_1_, p_147500_2_, p_147500_4_, p_147500_6_, p_147500_8_);
	}
}
