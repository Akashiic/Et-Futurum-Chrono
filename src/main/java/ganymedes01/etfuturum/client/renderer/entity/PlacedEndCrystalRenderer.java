package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class PlacedEndCrystalRenderer extends RenderEnderCrystal {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/endercrystal/endercrystal.png");
	private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
	private static final ModelBase MODEL = new ModelEnderCrystal(0.0F, false);
	private static final int BEAM_SIDES = 8;

	@Override
	public void doRender(EntityEnderCrystal crystal, double x, double y, double z, float yaw, float partialTickTime) {
		EntityPlacedEndCrystal placed = (EntityPlacedEndCrystal) crystal;
		float rotation = crystal.innerRotation + partialTickTime;
		float height = MathHelper.sin(rotation * 0.2F) / 2.0F + 0.5F;
		height += height * height;
		if (placed.showsBottom()) {
			super.doRender(crystal, x, y, z, yaw, partialTickTime);
		} else {
			OpenGLHelper.pushMatrix();
			OpenGLHelper.translate(x, y, z);
			bindTexture(TEXTURE);
			GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_TRUE);
			OpenGLHelper.enableRescaleNormal();
			OpenGLHelper.disableCull();
			MODEL.render(crystal, 0.0F, rotation * 3.0F, height * 0.2F, 0.0F, 0.0F, 0.0625F);
			OpenGLHelper.enableCull();
			OpenGLHelper.disableRescaleNormal();
			GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_FALSE);
			OpenGLHelper.popMatrix();
		}
		ChunkCoordinates target = placed.getBeamTarget();
		if (target != null) {
			double toX = target.posX + 0.5D - crystal.posX;
			double toY = target.posY + 0.5D - crystal.posY;
			double toZ = target.posZ + 0.5D - crystal.posZ;
			OpenGLHelper.pushMatrix();
			OpenGLHelper.translate(x + toX, y + toY + 2, z + toZ);
			renderBeam((float) -toX, (float) -toY + height * 0.4F - 1.4F, (float) -toZ, rotation);
			OpenGLHelper.popMatrix();
		}
	}

	/**
	 * Like the one from a crystal to the dragon.
	 *
	 * @param x Where the crystal is, seen from the start of the beam
	 */
	public static void renderBeam(float x, float y, float z, float age) {
		float distance = MathHelper.sqrt_float(x * x + z * z);
		float length = MathHelper.sqrt_float(x * x + y * y + z * z);
		OpenGLHelper.rotate((float) Math.toDegrees(-Math.atan2(z, x)) - 90, 0, 1, 0);
		OpenGLHelper.rotate((float) Math.toDegrees(-Math.atan2(distance, y)) - 90, 1, 0, 0);
		RenderHelper.disableStandardItemLighting();
		OpenGLHelper.disableCull();
		RenderManager.instance.renderEngine.bindTexture(BEAM_TEXTURE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		float startV = -age * 0.01F;
		float endV = length / 32 - age * 0.01F;
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_TRIANGLE_STRIP);
		for (int i = 0; i <= BEAM_SIDES; i++) {
			float angle = i % BEAM_SIDES * (float) Math.PI * 2 / BEAM_SIDES;
			float sideX = MathHelper.sin(angle) * 0.75F;
			float sideY = MathHelper.cos(angle) * 0.75F;
			float u = i / (float) BEAM_SIDES;
			tessellator.setColorOpaque_I(0);
			tessellator.addVertexWithUV(sideX * 0.2F, sideY * 0.2F, 0, u, startV);
			tessellator.setColorOpaque_I(0xFFFFFF);
			tessellator.addVertexWithUV(sideX, sideY, length, u, endV);
		}
		tessellator.draw();
		OpenGLHelper.enableCull();
		GL11.glShadeModel(GL11.GL_FLAT);
		RenderHelper.enableStandardItemLighting();
	}
}
