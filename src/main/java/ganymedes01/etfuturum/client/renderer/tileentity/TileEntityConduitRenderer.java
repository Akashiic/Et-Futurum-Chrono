package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.tileentities.TileEntityConduit;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Renders the shell, or the open cage with the eye and the wind around it if the conduit is active.
 */
public class TileEntityConduitRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

	private static final ResourceLocation SHELL = getTexture("base");
	private static final ResourceLocation CAGE = getTexture("cage");
	private static final ResourceLocation WIND = getTexture("wind");
	private static final ResourceLocation VERTICAL_WIND = getTexture("wind_vertical");
	private static final ResourceLocation OPEN_EYE = getTexture("open_eye");
	private static final ResourceLocation CLOSED_EYE = getTexture("closed_eye");

	private static final float PIXEL = 1 / 16F;
	private static final float ROTATION_SPEED = 0.0375F;
	private static final int WIND_FRAMES = 22;
	private static final int WIND_FRAME_TIME = 3;
	private static final int WIND_AXIS_TIME = 66;
	private static final float INNER_WIND_SCALE = 0.875F;
	private static final float EYE_SIZE = 1 / 6F;

	private final ModelRenderer shell = createBox(6, 32, 16);
	private final ModelRenderer cage = createBox(8, 32, 16);
	private final ModelRenderer wind = createBox(16, 64, 32);

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/entity/conduit_" + name + ".png");
	}

	private static ModelRenderer createBox(int size, int textureWidth, int textureHeight) {
		ModelRenderer box = new ModelRenderer(new ModelBase() {
		}, 0, 0).setTextureSize(textureWidth, textureHeight);
		box.addBox(-size / 2F, -size / 2F, -size / 2F, size, size, size);
		return box;
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityConduit conduit = (TileEntityConduit) tile;
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		if (conduit.isActive()) {
			renderActive(conduit, partialTicks);
		} else {
			renderShell(-conduit.getActiveTicks() * ROTATION_SPEED);
		}
		GL11.glPopMatrix();
	}

	private void renderShell(float degrees) {
		bindTexture(SHELL);
		GL11.glRotatef(degrees, 0, 1, 0);
		shell.render(PIXEL);
	}

	private void renderActive(TileEntityConduit conduit, float partialTicks) {
		float time = conduit.getTicks() + partialTicks;
		float height = MathHelper.sin(time * 0.1F) / 2 + 0.5F;
		height = (height * height + height) * 0.2F - 0.2F;
		GL11.glDisable(GL11.GL_CULL_FACE);

		GL11.glPushMatrix();
		GL11.glTranslatef(0, height, 0);
		GL11.glRotatef((float) -Math.toDegrees((conduit.getActiveTicks() + partialTicks) * ROTATION_SPEED), 0.5F, 1, 0.5F);
		bindTexture(CAGE);
		cage.render(PIXEL);
		GL11.glPopMatrix();

		renderWind(conduit.getTicks());

		GL11.glPushMatrix();
		GL11.glTranslatef(0, height, 0);
		renderEye(conduit.isHunting());
		GL11.glPopMatrix();
		GL11.glEnable(GL11.GL_CULL_FACE);
	}

	/**
	 * The texture has all frames of the animation below each other.
	 */
	private void renderWind(int ticks) {
		int axis = ticks / WIND_AXIS_TIME % 3;
		bindTexture(axis == 1 ? VERTICAL_WIND : WIND);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glScalef(1, 1F / WIND_FRAMES, 1);
		GL11.glTranslatef(0, ticks / WIND_FRAME_TIME % WIND_FRAMES, 0);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);

		GL11.glPushMatrix();
		if (axis == 1) {
			GL11.glRotatef(90, 1, 0, 0);
		} else if (axis == 2) {
			GL11.glRotatef(90, 0, 0, 1);
		}
		wind.render(PIXEL);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glScalef(INNER_WIND_SCALE, INNER_WIND_SCALE, INNER_WIND_SCALE);
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glRotatef(180, 0, 0, 1);
		wind.render(PIXEL);
		GL11.glPopMatrix();

		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}

	/**
	 * The eye always looks at the player. It is in the upper left quarter of the texture.
	 */
	private void renderEye(boolean open) {
		bindTexture(open ? OPEN_EYE : CLOSED_EYE);
		GL11.glRotatef(180 - RenderManager.instance.playerViewY, 0, 1, 0);
		GL11.glRotatef(-RenderManager.instance.playerViewX, 1, 0, 0);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setNormal(0, 1, 0);
		tessellator.addVertexWithUV(-EYE_SIZE, -EYE_SIZE, 0, 0, 0.5D);
		tessellator.addVertexWithUV(EYE_SIZE, -EYE_SIZE, 0, 0.5D, 0.5D);
		tessellator.addVertexWithUV(EYE_SIZE, EYE_SIZE, 0, 0.5D, 0);
		tessellator.addVertexWithUV(-EYE_SIZE, EYE_SIZE, 0, 0, 0);
		tessellator.draw();
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return true;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			GL11.glTranslatef(0.5F, 0.5F, 0.5F);
		} else if (type == ItemRenderType.INVENTORY) {
			GL11.glRotatef(90, 0, 1, 0);
			GL11.glScalef(1.6F, 1.6F, 1.6F); //As large as in newer versions, where it isn't made smaller like other blocks
		}
		renderShell(0);
		GL11.glPopMatrix();
	}
}
