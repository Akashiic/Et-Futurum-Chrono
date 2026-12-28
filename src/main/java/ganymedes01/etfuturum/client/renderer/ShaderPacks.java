package ganymedes01.etfuturum.client.renderer;

import java.lang.reflect.Method;

/**
 * Asks Angelica if a shader pack draws the world.
 */
public final class ShaderPacks {

	private static Object api;
	private static Method inUse;

	static {
		try {
			Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			api = apiClass.getMethod("getInstance").invoke(null);
			inUse = apiClass.getMethod("isShaderPackInUse");
		} catch (ReflectiveOperationException | LinkageError e) {
			inUse = null;
		}
	}

	private ShaderPacks() {
	}

	public static boolean isInUse() {
		try {
			return inUse != null && (Boolean) inUse.invoke(api);
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}
}
