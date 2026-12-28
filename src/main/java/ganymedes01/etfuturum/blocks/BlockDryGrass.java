package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Bone meal turns short dry grass into tall dry grass, which spreads more of the short one.
 */
public class BlockDryGrass extends BlockSpreadingPlant {

	private static final int SOUND_CHANCE = 200;

	private final boolean tall;

	public BlockDryGrass(boolean tall) {
		super(tall ? "tall_dry_grass" : "short_dry_grass", soundTypeGrass, true, tall ? 14 : 12, tall ? 16 : 10);
		this.tall = tall;
		setGrowsOnDryGround();
		setNeedsShears();
		setOffset(PlantOffset.GRASS);
	}

	@Override
	protected Block getSpreadingBlock() {
		return ModBlocks.SHORT_DRY_GRASS.get();
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return !tall || super.func_149851_a(world, x, y, z, isClient);
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random random, int x, int y, int z) {
		if (tall) {
			super.func_149853_b(world, random, x, y, z);
		} else {
			world.setBlock(x, y, z, ModBlocks.TALL_DRY_GRASS.get());
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(SOUND_CHANCE) == 0 && isOnDryGround(world, x, y, z)) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.dry_grass.ambient", 1.0F, 1.0F, false);
		}
	}

	/**
	 * Plants of the desert only make sounds with two blocks of dry ground below them.
	 */
	public static boolean isOnDryGround(World world, int x, int y, int z) {
		return isDryGround(world.getBlock(x, y - 1, z)) && isDryGround(world.getBlock(x, y - 2, z));
	}
}
