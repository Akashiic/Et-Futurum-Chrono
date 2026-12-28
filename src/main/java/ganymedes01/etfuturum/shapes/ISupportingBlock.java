package ganymedes01.etfuturum.shapes;

/**
 * Added to all blocks by a mixin.
 */
public interface ISupportingBlock {

	/**
	 * @return What the block can hold, or null if the game decides that like in 1.7.10
	 */
	IBlockSupport etfuturum$getSupport();

	void etfuturum$setSupport(IBlockSupport support);
}
