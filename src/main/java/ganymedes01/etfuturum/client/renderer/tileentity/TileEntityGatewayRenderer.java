package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.EndPortalEffect;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.tileentities.TileEntityGateway;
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

		EndPortalEffect.draw(EndPortalEffect.GATEWAY_LAYERS, EndPortalEffect.getTime(te.getWorldObj(), destroyStage), () -> addFaces(te, x, y, z));
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	private static void addFaces(TileEntityGateway te, double x, double y, double z) {
		Tessellator tessellator = Tessellator.instance;
		if (te.shouldRenderFace(EnumFacing.SOUTH)) {
			tessellator.addVertex(x, y, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y + 1.0D, z + 1.0D);
			tessellator.addVertex(x, y + 1.0D, z + 1.0D);
		}

		if (te.shouldRenderFace(EnumFacing.NORTH)) {
			tessellator.addVertex(x, y + 1.0D, z);
			tessellator.addVertex(x + 1.0D, y + 1.0D, z);
			tessellator.addVertex(x + 1.0D, y, z);
			tessellator.addVertex(x, y, z);
		}

		//TODO: Swapped east and west since their X value is wrong. Maybe I'll find a better way to fix it, hopefully.
		if (te.shouldRenderFace(EnumFacing.WEST)) {
			tessellator.addVertex(x + 1.0D, y + 1.0D, z);
			tessellator.addVertex(x + 1.0D, y + 1.0D, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y, z);
		}

		if (te.shouldRenderFace(EnumFacing.EAST)) {
			tessellator.addVertex(x, y, z);
			tessellator.addVertex(x, y, z + 1.0D);
			tessellator.addVertex(x, y + 1.0D, z + 1.0D);
			tessellator.addVertex(x, y + 1.0D, z);
		}

		if (te.shouldRenderFace(EnumFacing.DOWN)) {
			tessellator.addVertex(x, y, z);
			tessellator.addVertex(x + 1.0D, y, z);
			tessellator.addVertex(x + 1.0D, y, z + 1.0D);
			tessellator.addVertex(x, y, z + 1.0D);
		}

		if (te.shouldRenderFace(EnumFacing.UP)) {
			tessellator.addVertex(x, y + 1.0D, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y + 1.0D, z + 1.0D);
			tessellator.addVertex(x + 1.0D, y + 1.0D, z);
			tessellator.addVertex(x, y + 1.0D, z);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity p_147500_1_, double p_147500_2_, double p_147500_4_, double p_147500_6_, float p_147500_8_) {
		this.renderTileEntityAt((TileEntityGateway) p_147500_1_, p_147500_2_, p_147500_4_, p_147500_6_, p_147500_8_);
	}
}
