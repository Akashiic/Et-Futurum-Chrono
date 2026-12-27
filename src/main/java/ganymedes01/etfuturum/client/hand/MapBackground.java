package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Maps have another paper behind what has been drawn on them.
 */
@SideOnly(Side.CLIENT)
public final class MapBackground {

	private static final ResourceLocation CHECKERBOARD = new ResourceLocation("textures/map/map_background_checkerboard.png");

	private MapBackground() {
	}

	/**
	 * @param empty The one for a map without data
	 */
	public static ResourceLocation get(ItemStack map, ResourceLocation empty) {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(map.getItem() instanceof ItemMap item) || item.getMapData(map, mc.theWorld) == null) {
			return empty;
		}
		mc.getTextureManager().bindTexture(CHECKERBOARD);
		//It comes from a newer version of the game, which can't always be downloaded
		return mc.getTextureManager().getTexture(CHECKERBOARD) == TextureUtil.missingTexture ? empty : CHECKERBOARD;
	}
}
