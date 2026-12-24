package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * An effect that does nothing by itself, others look if someone has it.
 */
public class PotionMarker extends ModPotions {

	private final boolean synced;

	/**
	 * @param synced If the players around have to know who has it
	 */
	protected PotionMarker(String name, int id, boolean isBad, int color, boolean synced) {
		super(name + "_icon", id, isBad, color);
		setPotionName("potion." + name);
		this.synced = synced;
	}

	@Override
	public boolean hasPacket() {
		return synced;
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
	}

	@Override
	public boolean isReady(int duration, int level) {
		return false;
	}
}
