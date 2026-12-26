package ganymedes01.etfuturum.compat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Changes locations and vectors of Bukkit, which isn't there to compile the mod.
 */
public final class BukkitLocation {

	private static final Class<?> LOCATION = find("org.bukkit.Location");
	private static final Class<?> VECTOR = find("org.bukkit.util.Vector");
	private static final MethodHandle[] SET_POSITION = {
			getSetter(LOCATION, "setX", void.class, double.class),
			getSetter(LOCATION, "setY", void.class, double.class),
			getSetter(LOCATION, "setZ", void.class, double.class)
	};
	private static final MethodHandle SET_YAW = getSetter(LOCATION, "setYaw", void.class, float.class);
	private static final MethodHandle[] SET_VECTOR = {
			getSetter(VECTOR, "setX", VECTOR, double.class),
			getSetter(VECTOR, "setY", VECTOR, double.class),
			getSetter(VECTOR, "setZ", VECTOR, double.class)
	};

	private BukkitLocation() {
	}

	private static Class<?> find(String name) {
		try {
			return Class.forName(name);
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException(e);
		}
	}

	private static MethodHandle getSetter(Class<?> type, String name, Class<?> result, Class<?> value) {
		try {
			return MethodHandles.publicLookup().findVirtual(type, name, MethodType.methodType(result, value)).asType(MethodType.methodType(void.class, Object.class, value));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	/**
	 * @param location An org.bukkit.Location
	 */
	public static void set(Object location, double x, double y, double z, float yaw) {
		setAll(SET_POSITION, location, x, y, z);
		try {
			SET_YAW.invokeExact(location, yaw);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}

	/**
	 * @param vector An org.bukkit.util.Vector
	 */
	public static void setVelocity(Object vector, double x, double y, double z) {
		setAll(SET_VECTOR, vector, x, y, z);
	}

	private static void setAll(MethodHandle[] setters, Object object, double x, double y, double z) {
		try {
			setters[0].invokeExact(object, x);
			setters[1].invokeExact(object, y);
			setters[2].invokeExact(object, z);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}
}
