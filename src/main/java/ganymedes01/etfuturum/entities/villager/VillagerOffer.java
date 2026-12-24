package ganymedes01.etfuturum.entities.villager;

/**
 * What trades of newer versions know in addition. Every {@link net.minecraft.village.MerchantRecipe} is one, and saves it as long as it is in use.
 */
public interface VillagerOffer {

	int DEFAULT_EXPERIENCE = 1;
	float LOW_DISCOUNT = 0.05F;

	/**
	 * Turns a trade into one whose price changes and that villagers learn from.
	 *
	 * @param isExact If it only takes items with the same metadata
	 */
	void etfuturum$init(int experience, float discount, boolean isExact);

	/**
	 * @return false for trades of this version and of other mods, before a villager took them over
	 */
	boolean etfuturum$isModern();

	boolean etfuturum$isExact();

	int etfuturum$getExperience();

	int etfuturum$getUses();

	int etfuturum$getUsesLeft();

	/** The price without demand and reputation. */
	int etfuturum$getBasePrice();

	/**
	 * Raises the price after many uses and lowers it after few.
	 */
	void etfuturum$updateDemand();

	void etfuturum$resetUses();

	/**
	 * @param reputation How much the villager likes the customer
	 * @param heroDiscount The part of the price that a hero of the village doesn't pay
	 */
	void etfuturum$updatePrice(int reputation, double heroDiscount);
}
