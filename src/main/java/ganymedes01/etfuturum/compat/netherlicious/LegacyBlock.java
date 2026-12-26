package ganymedes01.etfuturum.compat.netherlicious;

import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Rule;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import java.util.Random;

/**
 * A block that only exists until the migration finds it. {@link NetherliciousMigration} explains why it is needed.
 * Most are converted when their chunk is loaded. This does the same for the ones that are placed later, for example by falling blocks or other mods.
 */
class LegacyBlock extends Block {

	private final String legacyName;
	private final Rule rule;
	private final Rule itemRule;
	private final boolean hasTile;

	LegacyBlock(String legacyName, Rule rule, Rule itemRule, boolean hasTile) {
		super(Material.rock);
		this.legacyName = legacyName;
		this.rule = rule;
		this.itemRule = itemRule;
		this.hasTile = hasTile;
		setHardness(1);
		setBlockTextureName("minecraft:stone");
		setTickRandomly(true);
	}

	String getLegacyName() {
		return legacyName;
	}

	Rule getRule() {
		return rule;
	}

	Rule getItemRule() {
		return itemRule;
	}

	/**
	 * Has to be right for the chunk to keep the contents until the block is converted. They already have the new type then.
	 */
	@Override
	public boolean hasTileEntity(int meta) {
		return hasTile;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		convert(world, x, y, z);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		convert(world, x, y, z);
	}

	private void convert(World world, int x, int y, int z) {
		if (world.isRemote || !NetherliciousMigration.isResolved()) {
			return;
		}
		int legacyMeta = Rule.limitMeta(world.getBlockMetadata(x, y, z));
		world.setBlock(x, y, z, NetherliciousMigration.getBlock(rule.getTarget(legacyMeta)), LegacyChunks.getNewMeta(world, this, legacyMeta), 3);
		if (LegacyChunks.isPot(this)) {
			world.setTileEntity(x, y, z, LegacyChunks.createPot(legacyMeta));
		}
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}
}
