package ganymedes01.etfuturum.compat.backhand;

import com.google.common.collect.ListMultimap;
import com.google.common.eventbus.EventBus;
import cpw.mods.fml.common.DummyModContainer;
import cpw.mods.fml.common.LoadController;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.ModMetadata;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;

/**
 * Makes Loader.isModLoaded("backhand") true, so that other mods turn on what they have for an off hand.
 */
public class BackhandContainer extends DummyModContainer {

	/** Mods look for features by version. This is the one whose methods are there. */
	private static final String VERSION = "1.9.2";

	public BackhandContainer() {
		super(createMetadata());
	}

	private static ModMetadata createMetadata() {
		ModMetadata metadata = new ModMetadata();
		metadata.modId = "backhand";
		metadata.name = "Off hand of " + Reference.MOD_NAME;
		metadata.version = VERSION;
		metadata.description = "Not the mod Backhand. Tells mods that support Backhand to use the off hand of " + Reference.MOD_NAME + " (backhandCompat in mechanics.cfg).";
		metadata.parent = Reference.MOD_ID;
		return metadata;
	}

	@Override
	public boolean registerBus(EventBus bus, LoadController controller) {
		try {
			//FML leaves out containers like this one, but Angelica looks for the version of Backhand through its classes
			ListMultimap<String, ModContainer> packageOwners = ReflectionHelper.getPrivateValue(LoadController.class, controller, "packageOwners");
			for (String name : BackhandShim.PACKAGES) {
				packageOwners.put(name, this);
			}
		} catch (RuntimeException e) {
			Logger.warn("Some mods may not find out which version of Backhand they should support: " + e);
		}
		return true;
	}
}
