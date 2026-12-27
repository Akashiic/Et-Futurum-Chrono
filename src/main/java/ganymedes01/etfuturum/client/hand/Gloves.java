package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.entity.RenderPlayer;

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
			drawer.etfuturum$drawGloves(renderPlayer, player);
		}
	}
}
