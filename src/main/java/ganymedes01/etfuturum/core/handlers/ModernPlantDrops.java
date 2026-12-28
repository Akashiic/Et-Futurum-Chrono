package ganymedes01.etfuturum.core.handlers;

import ganymedes01.etfuturum.blocks.BaseLeaves;
import ganymedes01.etfuturum.core.utils.LootBonus;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.world.BlockEvent;

/**
 * What leaves, grass and snow layers drop in the newest version.
 */
final class ModernPlantDrops {

	/** One in this many leaves drops sticks, for each level of fortune. */
	private static final int[] STICK_CHANCES = {50, 45, 40, 30, 10};
	private static final int MAX_STICKS = 2;
	private static final int SEED_CHANCE = 8;
	private static final int SEEDS_PER_FORTUNE = 2;
	private static final int FULL_LAYERS = 8;
	private static final int TALL_GRASS = 2;
	private static final int LARGE_FERN = 3;

	private ModernPlantDrops() {
	}

	static void change(BlockEvent.HarvestDropsEvent event) {
		Block block = event.block;
		World world = event.world;
		boolean leaves = isLeaves(block);
		if (leaves || block == Blocks.tallgrass) {
			if (hasShears(event.harvester)) {
				event.drops.clear(); //The shears have already dropped the block itself
			} else if (leaves && !event.isSilkTouching && world.rand.nextInt(STICK_CHANCES[Math.max(0, Math.min(event.fortuneLevel, STICK_CHANCES.length - 1))]) == 0) {
				event.drops.add(new ItemStack(Items.stick, 1 + world.rand.nextInt(MAX_STICKS)));
			} else if (!leaves) {
				for (ItemStack seed : event.drops) {
					seed.stackSize = LootBonus.uniform(world.rand, seed.stackSize, event.fortuneLevel, SEEDS_PER_FORTUNE);
				}
			}
		} else if (block == Blocks.double_plant) {
			if (isGrass(event.blockMetadata) && !hasShears(event.harvester)) {
				addSeeds(event);
			}
		} else if (block == Blocks.snow_layer && event.harvester != null && EnchantmentHelper.getSilkTouchModifier(event.harvester)) {
			event.drops.clear();
			int layers = (event.blockMetadata & 7) + 1;
			event.drops.add(layers == FULL_LAYERS ? new ItemStack(Blocks.snow) : new ItemStack(Blocks.snow_layer, layers));
		}
	}

	private static void addSeeds(BlockEvent.HarvestDropsEvent event) {
		if (event.world.rand.nextInt(SEED_CHANCE) == 0) {
			ItemStack seed = ForgeHooks.getGrassSeed(event.world);
			if (seed != null) {
				event.drops.add(seed);
			}
		}
	}

	/**
	 * The upper half does not know what kind of plant it is, and the lower half goes away without any drops.
	 */
	static void onUpperHalfBroken(BlockEvent.BreakEvent event) {
		World world = event.world;
		if (event.isCanceled() || world.isRemote || event.block != Blocks.double_plant || !BlockDoublePlant.func_149887_c(event.blockMetadata)
				|| world.getBlock(event.x, event.y - 1, event.z) != Blocks.double_plant || !isGrass(world.getBlockMetadata(event.x, event.y - 1, event.z))) {
			return;
		}
		EntityPlayer player = event.getPlayer();
		if (!player.capabilities.isCreativeMode && !hasShears(player) && world.rand.nextInt(SEED_CHANCE) == 0) {
			ItemStack seed = ForgeHooks.getGrassSeed(world);
			if (seed != null) {
				world.spawnEntityInWorld(new EntityItem(world, event.x + 0.5D, event.y + 0.5D, event.z + 0.5D, seed));
			}
		}
	}

	private static boolean isGrass(int lowerMeta) {
		return lowerMeta == TALL_GRASS || lowerMeta == LARGE_FERN;
	}

	private static boolean isLeaves(Block block) {
		return block == Blocks.leaves || block == Blocks.leaves2 || block instanceof BaseLeaves;
	}

	private static boolean hasShears(EntityPlayer player) {
		return player != null && player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemShears;
	}
}
