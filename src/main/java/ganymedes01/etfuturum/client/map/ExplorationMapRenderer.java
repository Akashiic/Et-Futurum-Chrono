package ganymedes01.etfuturum.client.map;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ducks.IExplorationMap;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import ganymedes01.etfuturum.world.map.MapMark;
import ganymedes01.etfuturum.world.map.MapTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * The icons of exploration maps, and what is drawn on them.
 */
@SideOnly(Side.CLIENT)
public final class ExplorationMapRenderer {

	private static final Map<String, IIcon> ICONS = new HashMap<>();
	private static final Map<MapTarget, ResourceLocation> TEXTURES = new EnumMap<>(MapTarget.class);
	private static final float CENTER = 64;
	private static final float ANGLE = 360 / 16F;

	static {
		for (MapTarget target : MapTarget.values()) {
			TEXTURES.put(target, new ResourceLocation(target.texture));
		}
	}

	private ExplorationMapRenderer() {
	}

	public static void registerIcons(IIconRegister register) {
		for (String map : ExplorationMaps.NAMES) {
			ICONS.put(map, register.registerIcon(map));
		}
	}

	/**
	 * @return null if it isn't an exploration map
	 */
	public static IIcon getIcon(ItemStack stack) {
		String map = ExplorationMaps.getMap(stack);
		return map == null ? null : ICONS.get(map);
	}

	/**
	 * Like the game does for its own ones. They cover the players.
	 */
	public static void drawMarks(MapData data, boolean withoutPlayers) {
		float depth = -0.03F;
		for (MapMark mark : ((IExplorationMap) data).etfuturum$getMarks()) {
			if (withoutPlayers && mark.target() == MapTarget.PLAYER_OFF_LIMITS) {
				continue;
			}
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURES.get(mark.target()));
			GL11.glPushMatrix();
			GL11.glTranslatef(CENTER + mark.x() / 2F, CENTER + mark.z() / 2F, depth);
			GL11.glRotatef(mark.rotation() * ANGLE, 0, 0, 1);
			GL11.glScalef(4, 4, 3);
			GL11.glTranslatef(-0.125F, 0.125F, 0);
			Tessellator tessellator = Tessellator.instance;
			tessellator.startDrawingQuads();
			tessellator.addVertexWithUV(-1, 1, 0, 0, 0);
			tessellator.addVertexWithUV(1, 1, 0, 1, 0);
			tessellator.addVertexWithUV(1, -1, 0, 1, 1);
			tessellator.addVertexWithUV(-1, -1, 0, 0, 1);
			tessellator.draw();
			GL11.glPopMatrix();
			depth -= 0.003F;
		}
	}
}
