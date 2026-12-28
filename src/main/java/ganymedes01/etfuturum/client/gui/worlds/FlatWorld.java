package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The superflat worlds in the way that newer versions write them, with the names of the blocks and of the biome instead of their numbers.
 * The numbers are still what a world keeps.
 */
final class FlatWorld {

	private static final int MAX_HEIGHT = 256;
	private static final int VANILLA_BIOMES = 40;
	/** Of the ones that have a different name now, by their number. */
	private static final Map<Integer, String> NEW_BIOME_NAMES = new HashMap<>();
	private static final Pattern OLD_FORMAT = Pattern.compile("\\d+(;.*|x\\d+.*|:\\d+.*|,.*)?");
	private static final String[] OLD_NAMES = {"minecraft:grass_block", "minecraft:grass", "minecraft:snow", "minecraft:snow_layer", "minecraft:snow_block", "minecraft:snow"};

	static {
		NEW_BIOME_NAMES.put(BiomeGenBase.extremeHills.biomeID, "windswept_hills");
		NEW_BIOME_NAMES.put(BiomeGenBase.swampland.biomeID, "swamp");
		NEW_BIOME_NAMES.put(BiomeGenBase.hell.biomeID, "nether_wastes");
		NEW_BIOME_NAMES.put(BiomeGenBase.sky.biomeID, "the_end");
		NEW_BIOME_NAMES.put(BiomeGenBase.icePlains.biomeID, "snowy_plains");
		NEW_BIOME_NAMES.put(BiomeGenBase.mushroomIsland.biomeID, "mushroom_fields");
		NEW_BIOME_NAMES.put(BiomeGenBase.jungleEdge.biomeID, "sparse_jungle");
		NEW_BIOME_NAMES.put(BiomeGenBase.stoneBeach.biomeID, "stony_shore");
		NEW_BIOME_NAMES.put(BiomeGenBase.coldBeach.biomeID, "snowy_beach");
		NEW_BIOME_NAMES.put(BiomeGenBase.roofedForest.biomeID, "dark_forest");
		NEW_BIOME_NAMES.put(BiomeGenBase.coldTaiga.biomeID, "snowy_taiga");
		NEW_BIOME_NAMES.put(BiomeGenBase.megaTaiga.biomeID, "old_growth_pine_taiga");
		NEW_BIOME_NAMES.put(BiomeGenBase.extremeHillsPlus.biomeID, "windswept_forest");
		NEW_BIOME_NAMES.put(BiomeGenBase.mesa.biomeID, "badlands");
		NEW_BIOME_NAMES.put(BiomeGenBase.mesaPlateau_F.biomeID, "wooded_badlands");
	}

	private FlatWorld() {
	}

	/**
	 * What newer versions have in the list. The features are the ones of 1.7.10.
	 */
	static List<Preset> getPresets() {
		List<Preset> presets = new ArrayList<>();
		Block deepslate = ModBlocks.DEEPSLATE.isEnabled() ? ModBlocks.DEEPSLATE.get() : Blocks.stone;
		add(presets, "classic_flat", new ItemStack(Blocks.grass), BiomeGenBase.plains, "village", 1, Blocks.bedrock, 2, Blocks.dirt, 1, Blocks.grass);
		add(presets, "tunnelers_dream", new ItemStack(Blocks.stone), BiomeGenBase.extremeHills, "biome_1,dungeon,decoration,stronghold,mineshaft",
				1, Blocks.bedrock, 230, Blocks.stone, 5, Blocks.dirt, 1, Blocks.grass);
		add(presets, "water_world", new ItemStack(Items.water_bucket), BiomeGenBase.deepOcean, "biome_1",
				1, Blocks.bedrock, 64, deepslate, 5, Blocks.stone, 5, Blocks.dirt, 5, Blocks.gravel, 90, Blocks.water);
		add(presets, "overworld", new ItemStack(Blocks.tallgrass, 1, 1), BiomeGenBase.plains, "village,biome_1,decoration,stronghold,mineshaft,dungeon,lake,lava_lake",
				1, Blocks.bedrock, 59, Blocks.stone, 3, Blocks.dirt, 1, Blocks.grass);
		add(presets, "snowy_kingdom", new ItemStack(Blocks.snow_layer), BiomeGenBase.icePlains, "village,biome_1",
				1, Blocks.bedrock, 59, Blocks.stone, 3, Blocks.dirt, 1, Blocks.grass, 1, Blocks.snow_layer);
		add(presets, "bottomless_pit", new ItemStack(Items.feather), BiomeGenBase.plains, "village,biome_1", 2, Blocks.cobblestone, 3, Blocks.dirt, 1, Blocks.grass);
		add(presets, "desert", new ItemStack(Blocks.sand), BiomeGenBase.desert, "village,biome_1,decoration,stronghold,mineshaft,dungeon",
				1, Blocks.bedrock, 3, Blocks.stone, 52, Blocks.sandstone, 8, Blocks.sand);
		add(presets, "redstone_ready", new ItemStack(Items.redstone), BiomeGenBase.desert, "", 1, Blocks.bedrock, 3, Blocks.stone, 116, Blocks.sandstone);
		return presets;
	}

	private static void add(List<Preset> presets, String name, ItemStack icon, BiomeGenBase biome, String features, Object... layers) {
		FlatGeneratorInfo info = new FlatGeneratorInfo();
		info.setBiome(biome.biomeID);
		for (int i = 0; i < layers.length; i += 2) {
			info.getFlatLayers().add(new FlatLayerInfo((Integer) layers[i], (Block) layers[i + 1]));
		}
		for (String feature : features.split(",")) {
			if (!feature.isEmpty()) {
				info.getWorldFeatures().put(feature, new HashMap<>());
			}
		}
		info.func_82645_d/*updateLayers*/();
		presets.add(new Preset("flat_world_preset.minecraft." + name, icon, info));
	}

	static String write(FlatGeneratorInfo info) {
		StringBuilder text = new StringBuilder();
		for (FlatLayerInfo layer : info.getFlatLayers()) {
			if (text.length() > 0) {
				text.append(',');
			}
			if (layer.getLayerCount() != 1) {
				text.append(layer.getLayerCount()).append('*');
			}
			text.append(rename(String.valueOf(Block.blockRegistry.getNameForObject(layer.func_151536_b/*getBlock*/())), 1));
			if (layer.getFillBlockMeta() != 0) {
				text.append(':').append(layer.getFillBlockMeta());
			}
		}
		BiomeGenBase biome = BiomeGenBase.getBiome(info.getBiome());
		//Those of other mods can have the same names
		boolean hasName = biome != null && biome.biomeID < VANILLA_BIOMES && biome.biomeName != null;
		return text.append(';').append(hasName ? getName(biome) : String.valueOf(info.getBiome())).toString();
	}

	private static String getName(BiomeGenBase biome) {
		String name = NEW_BIOME_NAMES.get(biome.biomeID);
		return name == null ? getOldName(biome) : "minecraft:" + name;
	}

	private static String getOldName(BiomeGenBase biome) {
		return "minecraft:" + biome.biomeName.toLowerCase(Locale.ROOT).replace(' ', '_');
	}

	/**
	 * @param side 0 to find the name in 1.7.10, 1 to find the new one
	 */
	private static String rename(String name, int side) {
		for (int i = 0; i < OLD_NAMES.length; i += 2) {
			if (OLD_NAMES[i + side].equals(name)) {
				return OLD_NAMES[i + 1 - side];
			}
		}
		return name;
	}

	/**
	 * Reads both the new and the old format.
	 *
	 * @param base Where the features come from, which are not in the text of the new format
	 */
	static FlatGeneratorInfo read(String text, FlatGeneratorInfo base) {
		String trimmed = text.trim();
		if (OLD_FORMAT.matcher(trimmed).matches()) {
			return FlatGeneratorInfo.createFlatGeneratorFromString(trimmed);
		}
		String[] parts = trimmed.split(";");
		List<FlatLayerInfo> layers = readLayers(parts[0]);
		if (layers.isEmpty()) {
			return FlatGeneratorInfo.getDefaultFlatGenerator();
		}
		FlatGeneratorInfo info = new FlatGeneratorInfo();
		info.getFlatLayers().addAll(layers);
		info.getWorldFeatures().putAll(base.getWorldFeatures());
		info.setBiome(parts.length > 1 ? readBiome(parts[1].trim()) : BiomeGenBase.plains.biomeID);
		info.func_82645_d/*updateLayers*/();
		return info;
	}

	private static List<FlatLayerInfo> readLayers(String text) {
		List<FlatLayerInfo> layers = new ArrayList<>();
		int height = 0;
		for (String part : text.split(",")) {
			String name = part.trim();
			int count = 1;
			int meta = 0;
			try {
				int star = name.indexOf('*');
				if (star >= 0) {
					count = Math.max(Integer.parseInt(name.substring(0, star)), 0);
					name = name.substring(star + 1);
				}
				String[] names = name.split(":");
				if (names.length > 2) {
					meta = Integer.parseInt(names[2]) & 15;
					name = names[0] + ':' + names[1];
				}
			} catch (NumberFormatException e) {
				return Collections.emptyList();
			}
			name = rename(name.indexOf(':') < 0 ? "minecraft:" + name : name, 0);
			if (!Block.blockRegistry.containsKey(name)) {
				return Collections.emptyList();
			}
			count = Math.min(count, MAX_HEIGHT - height);
			if (count > 0) {
				layers.add(new FlatLayerInfo(count, Block.getBlockFromName(name), meta));
				height += count;
			}
		}
		return layers;
	}

	private static int readBiome(String name) {
		try {
			int id = Integer.parseInt(name);
			return id >= 0 && id < BiomeGenBase.getBiomeGenArray().length && BiomeGenBase.getBiomeGenArray()[id] != null ? id : BiomeGenBase.plains.biomeID;
		} catch (NumberFormatException e) {
			String fullName = name.indexOf(':') < 0 ? "minecraft:" + name : name;
			for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
				if (biome != null && biome.biomeName != null && (getName(biome).equals(fullName) || getOldName(biome).equals(fullName))) {
					return biome.biomeID;
				}
			}
			return BiomeGenBase.plains.biomeID;
		}
	}

	/**
	 * @return What is shown for the layer. Null when the block has no item.
	 */
	static ItemStack getIcon(FlatLayerInfo layer) {
		Block block = layer.func_151536_b/*getBlock*/();
		if (block == Blocks.water || block == Blocks.flowing_water) {
			return new ItemStack(Items.water_bucket);
		}
		if (block == Blocks.lava || block == Blocks.flowing_lava) {
			return new ItemStack(Items.lava_bucket);
		}
		Item item = Item.getItemFromBlock(block);
		return item == null ? null : new ItemStack(item, 1, item.getHasSubtypes() ? layer.getFillBlockMeta() : 0);
	}

	static FlatGeneratorInfo copy(FlatGeneratorInfo info) {
		return FlatGeneratorInfo.createFlatGeneratorFromString(info.toString());
	}

	static final class Preset {

		final String name;
		final ItemStack icon;
		final FlatGeneratorInfo info;

		private Preset(String name, ItemStack icon, FlatGeneratorInfo info) {
			this.name = name;
			this.icon = icon;
			this.info = info;
		}
	}
}
