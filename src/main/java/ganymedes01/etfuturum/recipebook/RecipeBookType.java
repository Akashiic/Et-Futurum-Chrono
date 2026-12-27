package ganymedes01.etfuturum.recipebook;

/**
 * Each one remembers on its own whether the book is open and whether it only shows what can be made. The order is saved in the players.
 */
public enum RecipeBookType {
	CRAFTING, FURNACE, BLAST_FURNACE, SMOKER;

	public static final RecipeBookType[] VALUES = values();

	public int getOpenFlag() {
		return 1 << ordinal() * 2;
	}

	public int getFilterFlag() {
		return 2 << ordinal() * 2;
	}
}
