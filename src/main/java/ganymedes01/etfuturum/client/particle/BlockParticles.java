package ganymedes01.etfuturum.client.particle;

import com.google.common.primitives.Floats;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.BlockBarrier;
import ganymedes01.etfuturum.blocks.BlockLight;
import ganymedes01.etfuturum.blocks.BlockStructureVoid;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.shapes.IBlockShape;
import ganymedes01.etfuturum.shapes.IShapedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The particles of blocks that are broken, hit or walked on. In 1.7.10 each one shows a random side of the block, newer versions have one texture for all of
 * them, and they come from the shape that can be selected.
 */
public final class BlockParticles {

	private static final String FILE = "/assets/etfuturum/block_particles.txt";
	private static final int WATER_COLOR = 0x3F76E4;
	/** Only used by these particles */
	private static final String[] EXTRA_ICONS = {"bell_bottom", "straw_bed_particle", "redstone_dust_dot"};

	/** The names of the icons for each metadata. More than one means that the block must have the icon. */
	private static final Map<Block, String[][]> NAMES = new IdentityHashMap<>();
	/** What was found for the names, until the textures are loaded again */
	private static final Map<Block, IIcon[]> ICONS = new IdentityHashMap<>();

	private BlockParticles() {
	}

	/**
	 * Has to be called after all blocks have been added.
	 */
	public static void load() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split(" = ");
				String[] key = parts[0].split(":");
				String name = key[0] + ":" + key[1];
				if (!GameData.getBlockRegistry().containsKey(name)) { // Turned off in the config
					continue;
				}
				String[] icons = parts[1].split(" ");
				String[][] names = NAMES.computeIfAbsent(GameData.getBlockRegistry().getObject(name), block -> new String[16][]);
				if (key.length == 2) {
					Arrays.fill(names, icons);
				} else {
					for (String meta : key[2].split(",")) {
						names[Integer.parseInt(meta)] = icons;
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
	}

	/**
	 * @return null if the particle should keep the side of the block that it has
	 */
	public static IIcon getIcon(World world, double x, double y, double z, Block block, int meta) {
		if (block instanceof BlockDoublePlant plant && BlockDoublePlant.func_149887_c(meta)) {
			//The upper half does not know what plant it is
			int blockX = MathHelper.floor_double(x);
			int blockY = MathHelper.floor_double(y);
			int blockZ = MathHelper.floor_double(z);
			for (int below = 0; below <= 1; below++) {
				if (world.getBlock(blockX, blockY - below, blockZ) == block) {
					int lowerMeta = world.getBlockMetadata(blockX, blockY - below, blockZ);
					if (!BlockDoublePlant.func_149887_c(lowerMeta)) {
						int type = BlockDoublePlant.func_149890_d(lowerMeta);
						return type == 0 ? plant.sunflowerIcons[0] : plant.func_149888_a(true, type);
					}
				}
			}
		}
		String[][] names = NAMES.get(block);
		if (names == null || meta < 0 || meta >= names.length || names[meta] == null) {
			return null;
		}
		IIcon[] icons = ICONS.computeIfAbsent(block, key -> new IIcon[names.length]);
		if (icons[meta] == null) {
			icons[meta] = find(block, meta, names[meta]);
		}
		return icons[meta];
	}

	private static IIcon find(Block block, int meta, String[] names) {
		IIcon[] sides = new IIcon[6];
		for (int side = 0; side < sides.length; side++) {
			sides[side] = block.getIcon(side, meta);
		}
		for (String name : names) {
			for (IIcon side : sides) {
				if (side != null && name.equals(side.getIconName())) {
					return side;
				}
			}
		}
		if (names.length == 1) {
			IIcon icon = Minecraft.getMinecraft().getTextureMapBlocks().getTextureExtry(names[0]);
			if (icon != null) {
				return icon;
			}
		}
		return sides[0];
	}

	/**
	 * @return The color of the particle, for blocks that have another one than what 1.7.10 gives them
	 */
	public static int getColor(World world, int x, int y, int z, Block block, int meta, int color) {
		if (block instanceof BlockRedstoneWire) {
			float power = Math.min(meta, 15) / 15F;
			int red = (int) ((power * 0.6F + (power > 0 ? 0.4F : 0.3F)) * 255);
			int green = (int) (MathHelper.clamp_float(power * power * 0.7F - 0.5F, 0, 1) * 255);
			int blue = (int) (MathHelper.clamp_float(power * power * 0.6F - 0.7F, 0, 1) * 255);
			return red << 16 | green << 8 | blue;
		} else if (block instanceof BlockCauldron && meta > 0) {
			return multiply(WATER_COLOR, world.getBiomeGenForCoords(x, z).getWaterColorMultiplier());
		}
		return color;
	}

	/** Biomes of 1.7.10 only have a tint for the blue texture of water */
	private static int multiply(int color, int tint) {
		int red = (color >> 16 & 255) * (tint >> 16 & 255) / 255;
		int green = (color >> 8 & 255) * (tint >> 8 & 255) / 255;
		int blue = (color & 255) * (tint & 255) / 255;
		return red << 16 | green << 8 | blue;
	}

	/**
	 * @return Whether the block never has particles
	 */
	public static boolean hasNone(Block block) {
		return block instanceof BlockFire || block instanceof BlockBarrier && !(block instanceof BlockLight) || block instanceof BlockStructureVoid;
	}

	/**
	 * @return The color of what is walked on. 1.7.10 uses the one of the item, but newer versions the one of the biome.
	 */
	public static int getGroundColor(World world, double x, double y, double z, Block block, int meta, int color) {
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		if (color == ColorizerFoliage.getFoliageColorBasic()) {
			return world.getBiomeGenForCoords(blockX, blockZ).getBiomeFoliageColor(blockX, blockY, blockZ);
		}
		return getColor(world, blockX, blockY, blockZ, block, meta, color);
	}

	/**
	 * @return The boxes that the particles of a broken block come from, relative to the block. null if only its collision boxes are known.
	 */
	public static List<AxisAlignedBB> getBoxes(World world, int x, int y, int z, Block block) {
		if (!ConfigFunctions.enableModernBlockShapes) {
			return null;
		}
		List<AxisAlignedBB> list = new ArrayList<>();
		IBlockShape shape = ((IShapedBlock) block).etfuturum$getOutlineShape();
		float[][] boxes = shape == null ? null : shape.getBoxes(world, x, y, z);
		if (boxes != null) {
			for (float[] box : split(boxes)) {
				list.add(AxisAlignedBB.getBoundingBox(box[0] / 16, box[1] / 16, box[2] / 16, box[3] / 16, box[4] / 16, box[5] / 16));
			}
		} else {
			String name = GameData.getBlockRegistry().getNameForObject(block);
			if (name == null || !name.startsWith("minecraft:") && !name.startsWith(Reference.MOD_ID + ":")) {
				return null;
			}
			block.setBlockBoundsBasedOnState(world, x, y, z);
			AxisAlignedBB box = block.getSelectedBoundingBoxFromPool(world, x, y, z);
			if (box == null) {
				return null;
			}
			list.add(box.getOffsetBoundingBox(-x, -y, -z));
		}
		return list.isEmpty() ? null : list;
	}

	/**
	 * Newer versions cut a shape made of several boxes into others that don't overlap, first along z, then x, then y. Each of them has its own particles.
	 */
	private static List<float[]> split(float[][] boxes) {
		float[] xs = getEdges(boxes, 0);
		float[] ys = getEdges(boxes, 1);
		float[] zs = getEdges(boxes, 2);
		boolean[][][] full = new boolean[xs.length][ys.length][zs.length]; // The last ones are always empty
		for (float[] box : boxes) {
			for (int x = 0; x < xs.length; x++) {
				for (int y = 0; y < ys.length; y++) {
					for (int z = 0; z < zs.length; z++) {
						full[x][y][z] |= xs[x] >= box[0] && xs[x] < box[3] && ys[y] >= box[1] && ys[y] < box[4] && zs[z] >= box[2] && zs[z] < box[5];
					}
				}
			}
		}
		List<float[]> list = new ArrayList<>();
		for (int y = 0; y < ys.length; y++) {
			for (int x = 0; x < xs.length; x++) {
				for (int z = 0; z < zs.length; z++) {
					if (!full[x][y][z]) {
						continue;
					}
					int endZ = z + 1;
					while (full[x][y][endZ]) {
						endZ++;
					}
					int endX = x + 1;
					while (isFull(full, endX, endX + 1, y, z, endZ)) {
						endX++;
					}
					int endY = y + 1;
					while (isFull(full, x, endX, endY, z, endZ)) {
						endY++;
					}
					for (int takenX = x; takenX < endX; takenX++) {
						for (int takenY = y; takenY < endY; takenY++) {
							Arrays.fill(full[takenX][takenY], z, endZ, false);
						}
					}
					list.add(new float[]{xs[x], ys[y], zs[z], xs[endX], ys[endY], zs[endZ]});
				}
			}
		}
		return list;
	}

	private static boolean isFull(boolean[][][] full, int minX, int maxX, int y, int minZ, int maxZ) {
		for (int x = minX; x < maxX; x++) {
			for (int z = minZ; z < maxZ; z++) {
				if (!full[x][y][z]) {
					return false;
				}
			}
		}
		return true;
	}

	private static float[] getEdges(float[][] boxes, int axis) {
		TreeSet<Float> edges = new TreeSet<>();
		for (float[] box : boxes) {
			edges.add(box[axis]);
			edges.add(box[axis + 3]);
		}
		return Floats.toArray(edges);
	}

	public static class Textures {

		@SubscribeEvent
		public void onTextureStitch(TextureStitchEvent.Pre event) {
			if (event.map.getTextureType() == 0) {
				ICONS.clear();
				for (String icon : EXTRA_ICONS) {
					if (hasTexture(event.map, icon)) {
						event.map.registerIcon(icon);
					}
				}
			}
		}

		private static boolean hasTexture(TextureMap map, String icon) {
			try {
				Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("textures/blocks/" + icon + ".png")).getInputStream().close();
				return true;
			} catch (IOException e) { // Not downloaded
				return false;
			}
		}
	}
}
