package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.mixins.early.moblayers.client.RenderAccessor;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderCaveSpider;
import net.minecraft.client.renderer.entity.RenderGhast;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.client.renderer.entity.RenderMinecartMobSpawner;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.client.renderer.entity.RenderTntMinecart;

import java.util.HashMap;
import java.util.Map;

/**
 * The shadows of some entities of 1.7.10 have another size in newer versions.
 */
@SideOnly(Side.CLIENT)
public final class ModernShadows {

	private static final Map<Class<?>, Float> SIZES = new HashMap<>();

	static {
		SIZES.put(RenderMinecart.class, 0.7F);
		SIZES.put(RenderTntMinecart.class, 0.7F);
		SIZES.put(RenderMinecartMobSpawner.class, 0.7F);
		SIZES.put(RenderBoat.class, 0.8F);
		SIZES.put(RenderSpider.class, 0.8F);
		SIZES.put(RenderCaveSpider.class, 0.56F);
		SIZES.put(RenderGhast.class, 1.5F);
		SIZES.put(RenderIronGolem.class, 0.7F);
	}

	private ModernShadows() {
	}

	/**
	 * Renderers of other mods are left alone.
	 */
	public static void apply() {
		for (Object renderer : RenderManager.instance.entityRenderMap.values()) {
			Float size = SIZES.get(renderer.getClass());
			if (size != null) {
				((RenderAccessor) (Render) renderer).etfuturum$setShadowSize(size);
			}
		}
	}
}
