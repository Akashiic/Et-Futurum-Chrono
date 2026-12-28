package ganymedes01.etfuturum.compat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * The connected glass panes of MCPatcher Forge, which hide the edges between panes that stand on each other. Newer versions of Angelica
 * draw on several threads and keep one renderer for each of them; before, everything was static.
 */
@SideOnly(Side.CLIENT)
public final class CompatGlassPaneRenderer {
	public static final int SKIP_TOP = 1;
	public static final int SKIP_BOTTOM = 2;

	private static final CompatGlassPaneRenderer INSTANCE = create();

	/** Null if there is only one renderer. */
	private final ThreadLocal<?> renderers;
	private final Method setupIcons;
	private final Method setupPaneEdges;
	private final Field skipTop;
	private final Field skipBottom;
	private volatile boolean failed;

	private CompatGlassPaneRenderer() throws ReflectiveOperationException {
		Class<?> renderer = Class.forName("com.prupe.mcpatcher.ctm.GlassPaneRenderer");
		skipTop = getField(renderer, "skipTopEdgeRendering");
		skipBottom = getField(renderer, "skipBottomEdgeRendering");
		setupIcons = getMethod(renderer, "setupIcons", RenderBlocks.class, Block.class, IIcon.class, int.class, int.class, int.class);
		if (Modifier.isStatic(setupIcons.getModifiers())) {
			renderers = null;
			setupPaneEdges = getMethod(renderer, "setupPaneEdges", RenderBlocks.class, Block.class, int.class, int.class, int.class);
		} else {
			renderers = (ThreadLocal<?>) getField(renderer, "STATE").get(null);
			setupPaneEdges = getMethod(renderer, "setupPaneEdges", IBlockAccess.class, Block.class, int.class, int.class, int.class);
		}
	}

	private static CompatGlassPaneRenderer create() {
		if (ModsList.MC_PATCHER_FORGE.isLoaded()) {
			try {
				return new CompatGlassPaneRenderer();
			} catch (ReflectiveOperationException | RuntimeException e) {
				Logger.warn("The connected glass panes of MCPatcher Forge have changed, the edges of single panes are always drawn: " + e);
			}
		}
		return null;
	}

	/**
	 * @return {@link #SKIP_TOP} and {@link #SKIP_BOTTOM}, for the edges that aren't to be drawn
	 */
	public static int getSkippedEdges(RenderBlocks renderBlocks, Block block, IIcon icon, int x, int y, int z, boolean stained) {
		return INSTANCE == null || INSTANCE.failed ? 0 : INSTANCE.get(renderBlocks, block, icon, x, y, z, stained);
	}

	private int get(RenderBlocks renderBlocks, Block block, IIcon icon, int x, int y, int z, boolean stained) {
		try {
			Object renderer = renderers == null ? null : renderers.get();
			if (!(boolean) setupIcons.invoke(renderer, renderBlocks, block, icon, x, y, z)) {
				return 0;
			}
			if (stained) {
				setupPaneEdges.invoke(renderer, renderers == null ? renderBlocks : renderBlocks.blockAccess, block, x, y, z);
			}
			return (skipTop.getBoolean(renderer) ? SKIP_TOP : 0) | (skipBottom.getBoolean(renderer) ? SKIP_BOTTOM : 0);
		} catch (ReflectiveOperationException e) {
			failed = true;
			Logger.warn("The connected glass panes of MCPatcher Forge failed, the edges of single panes are always drawn: " + e.getCause());
			return 0;
		}
	}

	private static Field getField(Class<?> owner, String name) throws ReflectiveOperationException {
		Field field = owner.getDeclaredField(name);
		field.setAccessible(true);
		return field;
	}

	private static Method getMethod(Class<?> owner, String name, Class<?>... parameters) throws ReflectiveOperationException {
		Method method = owner.getDeclaredMethod(name, parameters);
		method.setAccessible(true);
		return method;
	}
}
