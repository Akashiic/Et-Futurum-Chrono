package ganymedes01.etfuturum.shapes;

/**
 * Added to all blocks by a mixin, because looking for them in a map each time an entity moves would be slow.
 */
public interface IShapedBlock {

	/**
	 * @return What can be selected and gets an outline, or null if the block has none of its own
	 */
	IBlockShape etfuturum$getOutlineShape();

	void etfuturum$setOutlineShape(IBlockShape shape);

	/**
	 * @return What entities collide with, or null if the block has none of its own
	 */
	IBlockShape etfuturum$getCollisionShape();

	void etfuturum$setCollisionShape(IBlockShape shape);
}
