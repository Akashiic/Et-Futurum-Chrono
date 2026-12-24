package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourSpectralArrow;
import net.minecraft.block.BlockDispenser;

public class ItemSpectralArrow extends BaseItem {

	public ItemSpectralArrow() {
		super("spectral_arrow");
		if (ConfigBlocksItems.enableSpectralArrows) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourSpectralArrow());
		}
	}
}
