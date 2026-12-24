package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.configuration.ConfigBase;

import java.io.File;

public class ConfigMechanics extends ConfigBase {

	public static boolean enableModernStrength;
	public static boolean enableSweepAttack;

	private static final String catCombat = "combat";

	public ConfigMechanics(File file) {
		super(file);
		setCategoryComment(catCombat, "How fights work in newer versions.");

		configCats.add(getCategory(catCombat));
	}

	@Override
	protected void syncConfigOptions() {
		enableModernStrength = getBoolean("enableModernStrength", catCombat, true, "Strength adds 3 damage for each level and weakness takes 4 away, like in newer versions, instead of +130% and -0.5.");
		enableSweepAttack = getBoolean("enableSweepAttack", catCombat, true, "Swords also hit what stands next to the target, if the one who attacks stands on the ground, doesn't sprint and hasn't attacked for half a second. There is no attack cooldown otherwise.");
	}
}
