package ganymedes01.etfuturum.world;

import net.minecraft.world.chunk.IChunkProvider;

import java.lang.reflect.Method;

/**
 * Crucible and the other servers that come from Cauldron put the chunk generator of a world into one of Bukkit, which
 * only passes everything on. An instanceof check has to look at the one inside.
 */
public final class ChunkGenerators {

	private static final ClassValue<Method[]> INNER = new ClassValue<Method[]>() {
		@Override
		protected Method[] computeValue(Class<?> type) {
			try {
				return new Method[]{type.getMethod("getForgeChunkProvider")};
			} catch (NoSuchMethodException e) {
				return new Method[0];
			}
		}
	};

	private ChunkGenerators() {
	}

	/**
	 * @return the generator itself; null if there is none, or if it is one of a plugin
	 */
	public static IChunkProvider unwrap(IChunkProvider provider) {
		if (provider == null) {
			return null;
		}
		Method[] inner = INNER.get(provider.getClass());
		if (inner.length == 0) {
			return provider;
		}
		try {
			return (IChunkProvider) inner[0].invoke(provider);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
