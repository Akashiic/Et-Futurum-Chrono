package ganymedes01.etfuturum.entities.villager;

import net.minecraft.village.MerchantRecipeList;

/**
 * What villagers don't show to others.
 */
public interface VillagerAccess {

	/**
	 * @return null if nobody asked for them yet
	 */
	MerchantRecipeList etfuturum$getOffers();

	void etfuturum$setOffers(MerchantRecipeList offers);

	/**
	 * Adds the trades that other mods have for the profession.
	 */
	void etfuturum$collectOtherOffers(MerchantRecipeList list);

	/**
	 * Lets it lie down or stand up, clients are told too.
	 */
	void etfuturum$setSleeping(boolean isSleeping);

	boolean etfuturum$isSleeping();
}
