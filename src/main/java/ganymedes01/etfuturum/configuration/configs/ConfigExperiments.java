package ganymedes01.etfuturum.configuration.configs;

import com.google.common.collect.Lists;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.lib.Reference;

import java.io.File;
import java.util.List;

public class ConfigExperiments extends ConfigBase {

	private static final String catExperiments = "EXPERIMENTAL FEATURES -- TREAD CAREFULLY";
	private static final List<String> enabledFeatures = Lists.newLinkedList();
	public static boolean enableSculk;
	public static boolean enableCrimsonBlocks;
	public static boolean enableWarpedBlocks;
	public static boolean enableMangroveBlocks;
	public static boolean enableMossAzalea;
	public static boolean enableDripstone;
	public static boolean enableLightningRod;

	public static boolean netherDimensionProvider;
	public static boolean endDimensionProvider;

	public ConfigExperiments(File file) {
		super(file);
		setCategoryComment(catExperiments,
                """
                        Features that are new or unfinished. The options that are on by default work, but had less testing than the rest of the mod.
                        The options that are off by default are unfinished. Handle with care! To automatically enable all of these at once, use "-Detfuturum.testing=true" in your program arguments.
                        For the safety of people playing any packs that include these features, a chat message will be issued when any of the unfinished ones are enabled.
                        The unfinished features may cause breakages and are subject to receive major changes at any time.
                        This can also include breaking changes, and even changed IDs.
                        
                        Note that when a config option has no comment at all, not even saying what the default value is, that means the option was removed.
                        In that case check the regular configs as it was likely moved there.
                        """);

		configCats.add(getCategory(catExperiments));
	}

	@Override
	protected void syncConfigOptions() {
		enableCrimsonBlocks = getBoolean("enableCrimsonBlocks", catExperiments, true, "Enables the crimson nylium, wood, and plants. This must be on for the crimson forest biome to generate unless Netherlicious is installed.\nThe nether wart block is still a separate toggle, both this and the wart toggle must be turned off to disable the nether wart block, because crimson trees need the wart blocks.");
		enableWarpedBlocks = getBoolean("enableWarpedBlocks", catExperiments, true, "Enables the warped nylium, wood, and plants. This must be on for the warped forest biome to generate unless Netherlicious is installed. Requires newNether to be enabled without Netherlicious.");
		enableMangroveBlocks = getBoolean("enableMangroveBlocks", catExperiments, true, "Enables mangrove wood and all of its wood subtypes, and the roots (+ muddy versions). Propagules grow into mangrove trees, which also generate in swamps (see mangroveTreeRarity).");
		enableSculk = getBoolean("enableSculk", catExperiments, true, "Enables sculk, sculk veins, sculk sensors, calibrated sculk sensors, sculk shriekers and the sculk catalyst, which turns the experience of mobs that die near it into more sculk. Sensors react to vibrations like steps or placed blocks. Shriekers only summon wardens if world generation or a command made them able to (see enableWardenSummoning). They do not generate naturally.");
		enableDripstone = getBoolean("enableDripstone", catExperiments, true, "Enables dripstone blocks and pointed dripstone, which grows, falls and fills cauldrons. Generates in caves (see dripstoneClusterRarity).");
		enableMossAzalea = getBoolean("enableMossAzalea", catExperiments, true, "Enables moss and azalea. Bonemeal spreads moss and grows azaleas into trees. They do not generate naturally.");
		enableLightningRod = getBoolean("enableLightningRod", catExperiments, true, "Enables the lightning rod. It attracts lightning in a radius of 128 blocks and emits a redstone signal when it is struck.");

		netherDimensionProvider = getBoolean("netherDimensionProvider", catExperiments, false, "Enables the Nether dimension provider override needed for supplying custom biomes. This is partially ignored if Netherlicious is installed. Netherlicious has compat to generate Et Futurum Requiem biomes with Netherlicious blocks.\nThis is so you can have vanilla-style biomes in Netherlicious while Requiem is installed. Turning this off or setting each individual biome ID to -1 will prevent my version of Nether biomes from generating. Don't forget to turn off my Nether blocks in blocksitems.cfg since my biomes will generate with Netherlicious blocks if available. [not implemented yet]");
		endDimensionProvider = getBoolean("endDimensionProvider", catExperiments, false, "Enables outer end island generation from 1.9. A gateway to the outer islands appears each time a dragon is killed, up to 20. The new dragon fight is currently not implemented.");
	}

	@Override
	public boolean getBoolean(String name, String category, boolean defaultValue, String comment) {
		boolean value = super.getBoolean(name, category, defaultValue, comment) || Reference.TESTING;
		//Options that are on by default are finished enough to not need a warning
		if (value && !defaultValue) {
			enabledFeatures.add(name);
		}
		return value;
	}

	public static List<String> getEnabledElements() {
		return enabledFeatures;
	}

	public static String buildLoadedExperimentsList(boolean color) {
		StringBuilder elements = new StringBuilder();
		for (int i = 0; i < getEnabledElements().size(); i++) {
			if (color) {
				elements.append("\u00a7e");
			}
			elements.append(getEnabledElements().get(i));
			if (color) {
				elements.append("\u00a7r");
			}
			if (i != getEnabledElements().size() - 1) {
				elements.append(", ");
			}
		}
		return elements.toString();
	}
}
