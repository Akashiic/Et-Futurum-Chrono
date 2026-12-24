package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourHarness;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.block.BlockDispenser;

import java.util.Arrays;

/**
 * Happy ghasts with a harness carry players. The metadata is the color, as for wool.
 */
public class ItemHarness extends BaseSubtypesItem {

	public ItemHarness() {
		super(Arrays.stream(ModRecipes.dye_names).map(color -> color + "_harness").toArray(String[]::new));
		setMaxStackSize(1);
		if (ConfigEntities.enableHappyGhasts) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourHarness());
		}
	}
}
