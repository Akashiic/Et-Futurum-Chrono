package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * How a sulfur cube moves, depending on the block it has absorbed.
 */
public enum SulfurCubeArchetype {
	REGULAR(-1, 0.5F, 0.3F, 0.1F, true, 0.4125F, 0.09F, "regular", 10, 0.2F),
	BOUNCY(-2, 0.9F, 0.3F, 0.01F, true, 0.4125F, 0.105F, "bouncy", 14, 0.3F),
	SLOW_BOUNCY(0.4F, 0.6F, 0.3F, 0.05F, false, 0.4125F, 0.24F, "slow_bouncy", 10, 0.05F),
	SLOW_FLAT(0.5F, 0.4F, 0.4F, 0.1F, false, 0.4125F, 0.105F, "slow_flat", 18, 0.03F),
	FAST_FLAT(-1, 0.5F, 0.2F, 0.01F, false, 0.9125F, 0.09F, "fast_flat", 18, 0.03F),
	LIGHT(-1, 1, 0.3F, 1.8F, true, 0.4125F, 0.18F, "light", 14, 0.2F),
	FAST_SLIDING(0.5F, 0.1F, 0.05F, 0.01F, false, 0.6625F, 0.09F, "fast_sliding", 20, 0.05F),
	SLOW_SLIDING(0.8F, 0.1F, 0.05F, 0.01F, false, 0.4125F, 0.09F, "slow_sliding", 20, 0.02F),
	STICKY(-2, 0, 2, 0.01F, false, 0.4125F, 0.09F, "sticky", 10, 0.05F),
	HIGH_RESISTANCE(0.7F, 0.2F, 1, 0.01F, false, 0.4125F, 0.09F, "high_resistance", 14, 0.03F),
	/**
	 * Explodes like TNT.
	 */
	EXPLOSIVE(-1, 0.5F, 0.3F, 0.3F, true, 0.4125F, 0.09F, "explosive", 14, 0.1F),
	/**
	 * Burns what it touches.
	 */
	HOT(-1, 0.5F, 0.3F, 0.1F, true, 0.4125F, 0.09F, "hot", 14, 0.2F),
	/**
	 * Freezes water below it.
	 */
	COLD(0.5F, 0.1F, 0.05F, 0.01F, false, 0.6625F, 0.09F, "fast_sliding", 20, 0.05F);

	/**
	 * Less than 0 is more knockback than usual.
	 */
	public final float knockbackResistance;
	public final float bounciness;
	private final float friction;
	/**
	 * What remains of the speed after each tick.
	 */
	public final float airDrag;
	public final boolean buoyant;
	public final float horizontalPower;
	public final float verticalPower;
	public final String hitSound;
	public final String pushSound;
	public final int pushSoundCooldown;
	public final float pushSoundThreshold;

	SulfurCubeArchetype(float knockbackResistance, float bounciness, float friction, float airDrag, boolean buoyant, float horizontalPower, float verticalPower, String sound,
						int pushSoundCooldown, float pushSoundThreshold) {
		this.knockbackResistance = knockbackResistance;
		this.bounciness = bounciness;
		this.friction = friction;
		this.airDrag = 1 - 0.09F * airDrag;
		this.buoyant = buoyant;
		this.horizontalPower = horizontalPower;
		this.verticalPower = verticalPower;
		hitSound = "entity.sulfur_cube." + sound + ".hit";
		pushSound = "entity.sulfur_cube." + sound + ".push";
		this.pushSoundCooldown = pushSoundCooldown;
		this.pushSoundThreshold = pushSoundThreshold;
	}

	/**
	 * @return What remains of the speed after each tick on such a block
	 */
	public float getFriction(float slipperiness) {
		return Math.min(Math.max(1 - (1 - slipperiness) * friction, 0), 1);
	}

	/**
	 * @return How a cube with this item moves, or null if cubes don't absorb it
	 */
	public static SulfurCubeArchetype of(ItemStack stack) {
		if (stack == null || !(stack.getItem() instanceof ItemBlock item)) {
			return null;
		}
		return Lookup.CACHE.computeIfAbsent(item, key -> new ConcurrentHashMap<>()).computeIfAbsent(stack.getItemDamage(), key -> Optional.ofNullable(Lookup.find(stack, item)))
				.orElse(null);
	}

	private static class Lookup {

		private static final String[] COLORS = {"WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK", "GRAY", "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN",
				"RED", "BLACK"};
		private static final Map<Block, SulfurCubeArchetype> BLOCKS = new HashMap<>();
		/**
		 * For the blocks of other mods.
		 */
		private static final Map<String, SulfurCubeArchetype> ORES = new HashMap<>();
		/**
		 * The server and the client both ask.
		 */
		private static final Map<Item, Map<Integer, Optional<SulfurCubeArchetype>>> CACHE = new ConcurrentHashMap<>();

		static {
			add(BOUNCY, Blocks.planks, Blocks.log, Blocks.log2);
			add(BOUNCY, ModBlocks.WOOD_PLANKS, ModBlocks.CRIMSON_STEM, ModBlocks.WARPED_STEM, ModBlocks.MANGROVE_LOG, ModBlocks.CHERRY_LOG, ModBlocks.PALE_OAK_LOG, ModBlocks.POPLAR_LOG,
					ModBlocks.BAMBOO_BLOCK, ModBlocks.BAMBOO_MOSAIC);
			add(FAST_FLAT, Blocks.sponge, Blocks.melon_block, Blocks.hay_block, Blocks.pumpkin, Blocks.lit_pumpkin);
			add(FAST_FLAT, ModBlocks.SPONGE, ModBlocks.PUMPKIN, ModBlocks.CORAL_BLOCK, ModBlocks.DEAD_CORAL_BLOCK, ModBlocks.DRIED_KELP_BLOCK, ModBlocks.MOSS_BLOCK,
					ModBlocks.PALE_MOSS_BLOCK, ModBlocks.RESIN_BLOCK, ModBlocks.RESIN_BRICKS, ModBlocks.FROGLIGHT);
			add(FAST_SLIDING, Blocks.packed_ice, Blocks.snow);
			add(FAST_SLIDING, ModBlocks.PACKED_ICE_BRICKS, ModBlocks.SNOW_BRICKS);
			add(HIGH_RESISTANCE, Blocks.soul_sand);
			add(HIGH_RESISTANCE, ModBlocks.SOUL_SOIL);
			add(HOT, ModBlocks.MAGMA);
			add(COLD, ModBlocks.BLUE_ICE);
			add(LIGHT, Blocks.wool);
			add(STICKY, ModBlocks.HONEYCOMB_BLOCK);
			add(EXPLOSIVE, Blocks.tnt);
			add(REGULAR, Blocks.coal_block, Blocks.dirt, Blocks.grass, Blocks.clay);
			add(REGULAR, ModBlocks.CONCRETE_POWDER, ModBlocks.MUD, ModBlocks.MUDDY_MANGROVE_ROOTS, ModBlocks.PACKED_MUD, ModBlocks.COARSE_DIRT, ModBlocks.ROOTED_DIRT, ModBlocks.BONE);
			add(SLOW_SLIDING, Blocks.brown_mushroom_block, Blocks.red_mushroom_block, Blocks.mycelium);
			add(SLOW_SLIDING, ModBlocks.BROWN_MUSHROOM, ModBlocks.RED_MUSHROOM, ModBlocks.NETHER_WART, ModBlocks.SHROOMLIGHT);
			add(SLOW_FLAT, Blocks.iron_block, Blocks.gold_block, Blocks.iron_ore, Blocks.gold_ore);
			add(SLOW_FLAT, ModBlocks.RAW_ORE_BLOCK, ModBlocks.COPPER_ORE, ModBlocks.DEEPSLATE_COPPER_ORE, ModBlocks.DEEPSLATE_IRON_ORE, ModBlocks.DEEPSLATE_GOLD_ORE,
					ModBlocks.NETHER_GOLD_ORE, ModBlocks.NETHERITE_BLOCK, ModBlocks.ANCIENT_DEBRIS, ModBlocks.COPPER_BLOCK, ModBlocks.CHISELED_COPPER, ModBlocks.COPPER_BULB,
					ModBlocks.POWERED_COPPER_BULB);
			add(SLOW_BOUNCY, Blocks.stone, Blocks.cobblestone, Blocks.mossy_cobblestone, Blocks.stonebrick, Blocks.brick_block, Blocks.sandstone, Blocks.quartz_block, Blocks.nether_brick,
					Blocks.netherrack, Blocks.obsidian, Blocks.diamond_block, Blocks.emerald_block, Blocks.lapis_block, Blocks.end_stone, Blocks.glowstone, Blocks.redstone_lamp,
					Blocks.hardened_clay, Blocks.stained_hardened_clay, Blocks.coal_ore, Blocks.lapis_ore, Blocks.redstone_ore, Blocks.diamond_ore, Blocks.emerald_ore,
					Blocks.quartz_ore);
			add(SLOW_BOUNCY, ModBlocks.STONE, ModBlocks.PRISMARINE_BLOCK, ModBlocks.SEA_LANTERN, ModBlocks.RED_SANDSTONE, ModBlocks.PURPUR_BLOCK, ModBlocks.PURPUR_PILLAR,
					ModBlocks.END_BRICKS, ModBlocks.RED_NETHERBRICK, ModBlocks.SMOOTH_STONE, ModBlocks.SMOOTH_SANDSTONE, ModBlocks.SMOOTH_RED_SANDSTONE, ModBlocks.SMOOTH_QUARTZ,
					ModBlocks.QUARTZ_BRICKS, ModBlocks.CONCRETE, ModBlocks.DEEPSLATE, ModBlocks.COBBLED_DEEPSLATE, ModBlocks.POLISHED_DEEPSLATE, ModBlocks.DEEPSLATE_BRICKS, ModBlocks.TUFF,
					ModBlocks.BASALT, ModBlocks.SMOOTH_BASALT, ModBlocks.CALCITE, ModBlocks.POLISHED_CALCITE, ModBlocks.CALCITE_PILLAR, ModBlocks.SULFUR, ModBlocks.CINNABAR,
					ModBlocks.CHISELED_SOULSHALE, ModBlocks.AMETHYST_BLOCK, ModBlocks.DEEPSLATE_COAL_ORE, ModBlocks.DEEPSLATE_LAPIS_ORE, ModBlocks.DEEPSLATE_REDSTONE_ORE,
					ModBlocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.DEEPSLATE_EMERALD_ORE, ModBlocks.OBSERVER, ModBlocks.DRIPSTONE_BLOCK, ModBlocks.BLACKSTONE, ModBlocks.GILDED_BLACKSTONE,
					ModBlocks.NYLIUM, ModBlocks.CRYING_OBSIDIAN);
			for (String color : COLORS) {
				add(SLOW_BOUNCY, ModBlocks.valueOf(color + "_GLAZED_TERRACOTTA"));
			}
			ORES.put("plankWood", BOUNCY);
			ORES.put("logWood", BOUNCY);
			for (String ore : new String[]{"oreIron", "oreGold", "oreCopper"}) {
				ORES.put(ore, SLOW_FLAT);
			}
			for (String ore : new String[]{"oreCoal", "oreLapis", "oreRedstone", "oreDiamond", "oreEmerald", "oreQuartz"}) {
				ORES.put(ore, SLOW_BOUNCY);
			}
		}

		private static void add(SulfurCubeArchetype archetype, Block... blocks) {
			for (Block block : blocks) {
				BLOCKS.put(block, archetype);
			}
		}

		private static void add(SulfurCubeArchetype archetype, ModBlocks... blocks) {
			for (ModBlocks block : blocks) {
				if (block.isEnabled()) {
					BLOCKS.put(block.get(), archetype);
				}
			}
		}

		private static SulfurCubeArchetype find(ItemStack stack, ItemBlock item) {
			Block block = item.field_150939_a;
			if (block == ModBlocks.PACKED_MUD.get() && stack.getItemDamage() == 1/*mud bricks*/) {
				return SLOW_BOUNCY;
			}
			SulfurCubeArchetype archetype = BLOCKS.get(block);
			if (archetype == null && block.renderAsNormalBlock()) {
				for (int id : OreDictionary.getOreIDs(stack)) {
					archetype = ORES.get(OreDictionary.getOreName(id));
					if (archetype != null) {
						break;
					}
				}
			}
			return archetype;
		}
	}
}
