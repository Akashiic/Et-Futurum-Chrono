package ganymedes01.etfuturum.client.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.nio.FloatBuffer;

/**
 * The glint of newer versions is drawn once, in the colors of its texture, and there is another texture for armor. The one of 1.7.10 is gray,
 * and drawn twice in purple.
 */
@SideOnly(Side.CLIENT)
public enum ModernGlint {

	/** Items that are drawn with their icon. The size is the one of an icon in the texture of all items of newer versions. */
	ITEM("item", 0.125F, 0.25F),
	/** Items that have a model, like shields. */
	MODEL("item", 0.5F, 0.5F),
	ARMOR("armor", 0.16F, 0.16F);

	private static final double MAX_SPEED = 8;
	private static final long PERIOD_X = 110000;
	private static final long PERIOD_Y = 30000;
	private static final float ANGLE = 10;

	private static final int COLOR_SIZE = 4;
	/** Bigger, because LWJGL asks for it. */
	private static final FloatBuffer FOG_COLOR = BufferUtils.createFloatBuffer(16);
	private static final FloatBuffer BLACK = BufferUtils.createFloatBuffer(COLOR_SIZE);

	private static boolean isAvailable;
	private static boolean isFogBlack;

	private final ResourceLocation texture;
	private final float scaleX;
	private final float scaleY;

	ModernGlint(String texture, float scaleX, float scaleY) {
		this.texture = new ResourceLocation("textures/misc/enchanted_glint_" + texture + ".png");
		this.scaleX = scaleX;
		this.scaleY = scaleY;
	}

	/**
	 * @return False if the glint of 1.7.10 has to be drawn
	 */
	public static boolean isEnabled() {
		return isAvailable;
	}

	/**
	 * Items with more than one icon get their glint after the last one, so that the parts that are not covered don't get it twice.
	 *
	 * @param hasEffect What the item says about the pass
	 */
	public static boolean hasEffect(ItemStack stack, int pass, boolean hasEffect) {
		if (!isAvailable || !stack.getItem().requiresMultipleRenderPasses()) {
			return hasEffect;
		}
		int last = stack.getItem().getRenderPasses(stack.getItemDamage()) - 1;
		if (pass != last) {
			return false;
		}
		for (int i = 0; i < last && !hasEffect; i++) {
			hasEffect = stack.hasEffect(i);
		}
		return hasEffect;
	}

	/**
	 * Binds the texture and sets the color. The blending has to be {@link GL11#GL_SRC_COLOR} and {@link GL11#GL_ONE}.
	 */
	public void bind() {
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		float strength = ModernOption.GLINT_STRENGTH.getScale();
		GL11.glColor4f(strength, strength, strength, 1);
	}

	/**
	 * Moves the texture, use it while the texture matrix is active.
	 */
	public void move() {
		long time = (long) (Minecraft.getSystemTime() * MAX_SPEED * ModernOption.GLINT_SPEED.getScale());
		GL11.glTranslatef(-(time % PERIOD_X) / (float) PERIOD_X, time % PERIOD_Y / (float) PERIOD_Y, 0);
		GL11.glRotatef(ANGLE, 0, 0, 1);
		GL11.glScalef(scaleX, scaleY, 1);
	}

	/**
	 * Light that is added has to become darker in the fog, not have its color.
	 */
	public static void startFog() {
		if (!isFogBlack && GL11.glIsEnabled(GL11.GL_FOG)) {
			FOG_COLOR.clear();
			GL11.glGetFloat(GL11.GL_FOG_COLOR, FOG_COLOR);
			GL11.glFog(GL11.GL_FOG_COLOR, BLACK);
			isFogBlack = true;
		}
	}

	public static void endFog() {
		if (isFogBlack) {
			FOG_COLOR.position(0).limit(COLOR_SIZE);
			GL11.glFog(GL11.GL_FOG_COLOR, FOG_COLOR);
			isFogBlack = false;
		}
	}

	/**
	 * Draws the glint over a model that was just drawn.
	 */
	public void render(Runnable model) {
		startFog();
		bind();
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDepthFunc(GL11.GL_EQUAL);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_LIGHTING);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		move();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		model.run();
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glColor4f(1, 1, 1, 1);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthMask(true);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glDisable(GL11.GL_BLEND);
		endFog();
	}

	/**
	 * Finds out if the textures are there, they may not have been downloaded.
	 */
	public static final class Loader implements IResourceManagerReloadListener {

		@Override
		public void onResourceManagerReload(IResourceManager manager) {
			isAvailable = ConfigFunctions.enableNewTextures;
			for (ModernGlint glint : values()) {
				isAvailable &= exists(manager, glint.texture);
			}
		}

		private static boolean exists(IResourceManager manager, ResourceLocation texture) {
			try {
				manager.getResource(texture).getInputStream().close();
				return true;
			} catch (IOException e) {
				return false;
			}
		}
	}
}
