package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.lwjgl.opengl.GL11;

/**
 * Draws what other mods put on the arm of the player in the first person view.
 */
@SideOnly(Side.CLIENT)
public final class Gloves {

	/**
	 * Implemented by AetherItemRenderer.
	 */
	public interface Drawer {

		/**
		 * Draws what is on the right arm, but not the arm.
		 */
		void etfuturum$drawGloves(RenderPlayer renderPlayer, EntityClientPlayerMP player);
	}

	private static Drawer drawer;

	private Gloves() {
	}

	public static void setDrawer(Object drawer) {
		Gloves.drawer = drawer instanceof Drawer gloves ? gloves : null;
	}

	/**
	 * To be called after the arm has been drawn.
	 */
	public static void draw(RenderPlayer renderPlayer, EntityClientPlayerMP player) {
		if (drawer != null) {
			//They have the size of the arm, so without this the two flicker through each other
			GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
			GL11.glPolygonOffset(-1, -8);
			drawer.etfuturum$drawGloves(renderPlayer, player);
			GL11.glPolygonOffset(0, 0);
			GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
		}
	}
}
