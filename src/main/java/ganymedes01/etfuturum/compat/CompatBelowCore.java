package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Below Core adds blocks below y = 0. It is only used by reflection, so it isn't needed to compile the mod.
 */
public final class CompatBelowCore {

	private static final String API = "com.akashiic.bellow.api.BellowAPI";
	private static final MethodHandle GET_MIN_Y = ModsList.BELOW_CORE.isLoaded() ? find("getMinY", int.class, World.class) : null;
	private static final MethodHandle GET_DEEP_SECTION = ModsList.BELOW_CORE.isLoaded() ? find("getDeepSection", ExtendedBlockStorage.class, Chunk.class, int.class) : null;

	private CompatBelowCore() {
	}

	private static MethodHandle find(String method, Class<?> result, Class<?>... parameters) {
		try {
			return MethodHandles.publicLookup().findStatic(Class.forName(API), method, MethodType.methodType(result, parameters));
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("Could not find " + method + " of Below Core, some things will not work below y = 0: " + e);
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

	/**
	 * @param section The height of the lowest blocks of the section divided by 16, which is negative
	 * @return The section, or null if it is empty or doesn't exist
	 */
	public static ExtendedBlockStorage getDeepSection(Chunk chunk, int section) {
		if (GET_DEEP_SECTION == null) {
			return null;
		}
		try {
			return (ExtendedBlockStorage) GET_DEEP_SECTION.invokeExact(chunk, section);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}
}
