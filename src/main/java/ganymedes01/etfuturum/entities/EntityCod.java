package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.item.ItemFishFood;
import net.minecraft.world.World;

public class EntityCod extends EntitySchoolingFish {

	public EntityCod(World world) {
		super(world);
		setSize(0.5F, 0.3F);
	}

	@Override
	protected ModItems getBucket() {
		return ModItems.COD_BUCKET;
	}

	@Override
	protected ItemFishFood.FishType getFishType() {
		return ItemFishFood.FishType.COD;
	}

	@Override
	protected String getSoundName() {
		return "cod";
	}
}
