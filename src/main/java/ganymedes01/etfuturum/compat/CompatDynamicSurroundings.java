package ganymedes01.etfuturum.compat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import net.minecraft.world.biome.BiomeGenBase;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

/**
 * Dynamic Surroundings recognizes biomes by their name, so it plays birds and crickets in the forests of the Nether and puts coyotes and a
 * sandstorm in soul sand valleys. Uses reflection because the fields are in classes that differ between its versions.
 */
@SideOnly(Side.CLIENT)
public final class CompatDynamicSurroundings {

	private static final String REGISTRY = "org.blockartistry.mod.DynSurround.data.BiomeRegistry";

	private static Method getEntry;
	private static boolean failed;

	private CompatDynamicSurroundings() {
	}

	/**
	 * Has to be repeated, because its config can be reloaded in the game.
	 */
	public static void silenceNether() {
		if (failed || !ConfigModCompat.dynamicSurroundingsNether || !ModsList.DYNAMIC_SURROUNDINGS.isLoaded()) {
			return;
		}
		try {
			if (getEntry == null) {
				getEntry = Class.forName(REGISTRY).getDeclaredMethod("get", BiomeGenBase.class);
				getEntry.setAccessible(true);
			}
			silence(BiomeGenBase.hell);
			silence(NetherBiomeManager.crimsonForest);
			silence(NetherBiomeManager.warpedForest);
			silence(NetherBiomeManager.soulSandValley);
			silence(NetherBiomeManager.basaltDeltas);
		} catch (ReflectiveOperationException | RuntimeException e) {
			failed = true;
			Logger.warn("Could not remove the sounds of Dynamic Surroundings from the Nether: " + e);
		}
	}

	private static void silence(BiomeGenBase biome) throws ReflectiveOperationException {
		if (biome == null) {
			return;
		}
		Object entry = getEntry.invoke(null, biome);
		((Collection<?>) getField(entry, "sounds").get(entry)).clear();
		((Collection<?>) getField(entry, "spotSounds").get(entry)).clear();
		getField(entry, "hasDust").setBoolean(entry, false);
	}

	private static Field getField(Object entry, String name) throws ReflectiveOperationException {
		Field field = entry.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field;
	}
}
