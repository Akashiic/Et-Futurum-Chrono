package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.FishingHooks;

import java.util.Random;

/**
 * What fishing gives and where treasure is found, like in 26.4.1.
 */
public final class FishingRules {

	/** The chances that Forge has without enchantments: under the first number it's junk, under the second one treasure. */
	private static final float JUNK_ROLL = 0.05F;
	private static final float TREASURE_ROLL = 0.12F;
	private static final float FISH_ROLL = 0.5F;
	private static final int JUNK_WEIGHT = 10;
	private static final int TREASURE_WEIGHT = 5;
	private static final int FISH_WEIGHT = 85;
	private static final int LILY_PAD_WEIGHT = 17;
	private static final int BAMBOO_WEIGHT = 10;
	private static final int OTHER_JUNK_WEIGHT = 100;
	private static final int OPEN_WATER_RADIUS = 2;

	private enum Layer { ABOVE_WATER, INSIDE_WATER, INVALID }

	private FishingRules() {
	}

	/** Lily pads are junk and not treasure. */
	public static void changeLoot() {
		Item lilyPad = Item.getItemFromBlock(Blocks.waterlily);
		Random random = new Random();
		//Forge keeps what matches
		FishingHooks.removeTreasure(fishable -> fishable.func_150708_a(random).getItem() != lilyPad);
		FishingHooks.addJunk(new WeightedRandomFishable(new ItemStack(lilyPad), LILY_PAD_WEIGHT));
	}

	public static int getLuck(EntityPlayer angler) {
		return EnchantmentHelper.func_151386_g(angler) + ModPotions.getLuck(angler);
	}

	/**
	 * @return A number that makes Forge choose junk, treasure or fish with the chances of the newest version
	 */
	public static float roll(Random random, int luck, boolean openWater) {
		int junk = Math.max(JUNK_WEIGHT - 2 * luck, 0);
		int treasure = openWater ? Math.max(TREASURE_WEIGHT + 2 * luck, 0) : 0;
		int fish = Math.max(FISH_WEIGHT - luck, 0);
		int chosen = random.nextInt(Math.max(junk + treasure + fish, 1));
		if (chosen < junk) {
			return JUNK_ROLL;
		}
		return chosen < junk + treasure ? TREASURE_ROLL : FISH_ROLL;
	}

	/** Some of the junk is bamboo in jungles. */
	public static ItemStack replaceJunk(ItemStack caught, float roll, World world, int x, int z, Random random) {
		if (roll == JUNK_ROLL && ModItems.BAMBOO.isEnabled() && BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), BiomeDictionary.Type.JUNGLE)
				&& random.nextInt(OTHER_JUNK_WEIGHT + BAMBOO_WEIGHT) < BAMBOO_WEIGHT) {
			return ModItems.BAMBOO.newItemStack();
		}
		return caught;
	}

	/**
	 * Treasure needs a layer of water or more, five blocks wide, with nothing but air and lily pads above it.
	 */
	public static boolean isOpenWater(World world, int x, int y, int z) {
		Layer below = Layer.INVALID;
		for (int layerY = y - 1; layerY <= y + 2; layerY++) {
			Layer layer = getLayer(world, x, layerY, z);
			if (layer == Layer.INVALID || layer == Layer.ABOVE_WATER && below == Layer.INVALID || layer == Layer.INSIDE_WATER && below == Layer.ABOVE_WATER) {
				return false;
			}
			below = layer;
		}
		return true;
	}

	private static Layer getLayer(World world, int centerX, int y, int centerZ) {
		Layer layer = null;
		for (int x = centerX - OPEN_WATER_RADIUS; x <= centerX + OPEN_WATER_RADIUS; x++) {
			for (int z = centerZ - OPEN_WATER_RADIUS; z <= centerZ + OPEN_WATER_RADIUS; z++) {
				Layer here = getLayerOfBlock(world, x, y, z);
				if (here == Layer.INVALID || layer != null && here != layer) {
					return Layer.INVALID;
				}
				layer = here;
			}
		}
		return layer;
	}

	private static Layer getLayerOfBlock(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.isAir(world, x, y, z) || block == Blocks.waterlily) {
			return Layer.ABOVE_WATER;
		}
		if (block.getMaterial() != Material.water || block.getCollisionBoundingBoxFromPool(world, x, y, z) != null) {
			return Layer.INVALID;
		}
		//Plants that stand in water have their own metadata
		return block != Blocks.water && block != Blocks.flowing_water || world.getBlockMetadata(x, y, z) == 0 ? Layer.INSIDE_WATER : Layer.INVALID;
	}

	public static boolean holdsRod(EntityPlayer angler) {
		ItemStack held = angler.getCurrentEquippedItem();
		return held != null && held.getItem() == Items.fishing_rod;
	}
}
