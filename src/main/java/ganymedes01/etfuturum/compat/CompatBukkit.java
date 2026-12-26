package ganymedes01.etfuturum.compat;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;

import java.lang.reflect.Method;

/**
 * Lets plugins of hybrid servers protect blocks from mobs that change them.
 */
public final class CompatBukkit {

	private static final String EVENT_FACTORY = "org.bukkit.craftbukkit.v1_7_R4.event.CraftEventFactory";
	private static final Method CALL_CHANGE_BLOCK = findMethod("callEntityChangeBlockEvent", Entity.class, int.class, int.class, int.class, Block.class, int.class);

	private CompatBukkit() {
	}

	private static Method findMethod(String name, Class<?>... parameters) {
		try {
			return Class.forName(EVENT_FACTORY).getMethod(name, parameters);
		} catch (ReflectiveOperationException | LinkageError e) {
			return null;
		}
	}

	/**
	 * @param block What the block turns into
	 * @return False if a plugin does not want it. Always true on normal servers.
	 */
	public static boolean canChangeBlock(Entity entity, int x, int y, int z, Block block, int meta) {
		if (CALL_CHANGE_BLOCK == null) {
			return true;
		}
		try {
			Object event = CALL_CHANGE_BLOCK.invoke(null, entity, x, y, z, block, meta);
			return !(Boolean) event.getClass().getMethod("isCancelled").invoke(event);
		} catch (ReflectiveOperationException e) {
			return true;
		}
	}
}
