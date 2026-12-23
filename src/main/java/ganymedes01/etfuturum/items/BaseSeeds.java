package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;

public class BaseSeeds extends ItemSeeds {

	public BaseSeeds(String name, Block crop) {
		super(crop, Blocks.farmland);
		setTextureName(name);
		setUnlocalizedName(Utils.getUnlocalisedName(name));
		setCreativeTab(EtFuturum.creativeTabItems);
	}
}
