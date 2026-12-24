package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.world.World;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Below Core adds blocks below y = 0. It is only used by reflection, so it isn't needed to compile the mod.
 */
public final class CompatBelowCore {

	private static final String API = "com.akashiic.bellow.api.BellowAPI";
	private static final MethodHandle GET_MIN_Y = ModsList.BELOW_CORE.isLoaded() ? find() : null;

	private CompatBelowCore() {
	}

	private static MethodHandle find() {
		try {
			return MethodHandles.publicLookup().findStatic(Class.forName(API), "getMinY", MethodType.methodType(int.class, World.class));
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("Could not find getMinY of Below Core, some mobs will not spawn below y = 0: " + e);
			return null;
		}
	}

	/**
	 * @return The height of the lowest blocks in this world
	 */
	public static int getMinY(World world) {
		if (GET_MIN_Y == null) {
			return 0;
		}
		try {
			return (int) GET_MIN_Y.invokeExact(world);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}
}
