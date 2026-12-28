package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/**
 * Renders the stingers that bees have left in players.
 */
public class BeeStingerRenderer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/bee_stinger.png");
	private static final float SCALE = 0.0625F;
	private static final float DEGREES = 180F / (float) Math.PI;
	/** Half the size of the stinger, and where it is in the texture. */
	private static final float HALF_LENGTH = SCALE;
	private static final float HALF_WIDTH = SCALE / 2;
	private static final float MAX_U = 2 / 16F;
	private static final float MAX_V = 1 / 16F;

	@SubscribeEvent
	public void onRenderPlayer(RenderPlayerEvent.Specials.Post event) {
		int stingers = EtFuturumPlayer.get(event.entityPlayer).getStingers();
		if (stingers <= 0) {
			return;
		}
		ModelBiped model = event.renderer.modelBipedMain;
		ModelRenderer[] parts = {model.bipedHead, model.bipedBody, model.bipedLeftArm, model.bipedRightArm, model.bipedLeftLeg, model.bipedRightLeg};
		Random random = new Random(event.entityPlayer.getEntityId());
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
		GL11.glDisable(GL11.GL_CULL_FACE);
		for (int i = 0; i < stingers; i++) {
			ModelRenderer part = parts[random.nextInt(parts.length)];
			if (part.cubeList.isEmpty()) {
				continue;
			}
			ModelBox box = (ModelBox) part.cubeList.get(random.nextInt(part.cubeList.size()));
			float x = random.nextFloat();
			float y = random.nextFloat();
			float z = random.nextFloat();
			switch (random.nextInt(3)) {
				case 0 -> x = snapToFace(x);
				case 1 -> y = snapToFace(y);
				default -> z = snapToFace(z);
			}
			renderStinger(part, box, x, y, z);
		}
		GL11.glPopAttrib();
	}

	private static float snapToFace(float position) {
		return position > 0.5F ? 1 : 0.5F;
	}

	private static void renderStinger(ModelRenderer part, ModelBox box, float x, float y, float z) {
		GL11.glPushMatrix();
		part.postRender(SCALE);
		GL11.glTranslatef((box.posX1 + (box.posX2 - box.posX1) * x) * SCALE, (box.posY1 + (box.posY2 - box.posY1) * y) * SCALE, (box.posZ1 + (box.posZ2 - box.posZ1) * z) * SCALE);
		float directionX = 1 - x * 2;
		float directionY = 1 - y * 2;
		float directionZ = 1 - z * 2;
		float horizontal = (float) Math.sqrt(directionX * directionX + directionZ * directionZ);
		GL11.glRotatef((float) Math.atan2(directionX, directionZ) * DEGREES - 90, 0, 1, 0);
		GL11.glRotatef((float) Math.atan2(directionY, horizontal) * DEGREES, 0, 0, 1);
		GL11.glRotatef(45, 1, 0, 0);
		for (int side = 0; side < 2; side++) {
			renderSide();
			GL11.glRotatef(90, 1, 0, 0);
		}
		GL11.glPopMatrix();
	}

	private static void renderSide() {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setNormal(0, 0, -1);
		tessellator.addVertexWithUV(HALF_LENGTH, -HALF_WIDTH, 0, MAX_U, 0);
		tessellator.addVertexWithUV(-HALF_LENGTH, -HALF_WIDTH, 0, 0, 0);
		tessellator.addVertexWithUV(-HALF_LENGTH, HALF_WIDTH, 0, 0, MAX_V);
		tessellator.addVertexWithUV(HALF_LENGTH, HALF_WIDTH, 0, MAX_U, MAX_V);
		tessellator.draw();
	}
}
