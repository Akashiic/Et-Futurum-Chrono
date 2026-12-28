package ganymedes01.etfuturum.client.renderer.block;

import ganymedes01.etfuturum.client.model.quad.MobBlockModels;
import ganymedes01.etfuturum.client.model.quad.ModernModels;
import ganymedes01.etfuturum.client.model.quad.ModernModels.ModernModel;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.IOException;
import java.util.function.Function;

/**
 * Renders some blocks of this version with the models of the newer version, because their shape or their shades are different. All methods return
 * false if that is not possible, so that the old shape has to be rendered.
 */
public final class ModernModelRenderer {

	private static final int[] NORTH_EAST_SOUTH_WEST = {0, 90, 180, 270};
	private static final int[] SOUTH_WEST_NORTH_EAST = {180, 270, 0, 90};
	/** The horizontal sides in the order of the bits and digits in the models of the panes. */
	private static final ForgeDirection[] SIDES = {ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};

	private static final Models MODELS = loadModels();

	private ModernModelRenderer() {
	}

	private static Models loadModels() {
		try {
			return new Models();
		} catch (IOException | RuntimeException | LinkageError e) {
			ModernModels.logFailure(e);
			return null;
		}
	}

	public static boolean renderPane(RenderBlocks renderer, Block block, int x, int y, int z) {
		if (MODELS == null || !(block instanceof BlockPane pane)) {
			return false;
		}
		IBlockAccess world = renderer.blockAccess;
		int index = 0;
		for (int i = SIDES.length - 1; i >= 0; i--) {
			ForgeDirection side = SIDES[i];
			int sideX = x + side.offsetX;
			int sideZ = z + side.offsetZ;
			int connection = 0;
			if (pane.canPaneConnectTo(world, sideX, y, sideZ, side)) {
				Block neighbor = world.getBlock(sideX, y, sideZ);
				boolean endHidden = neighbor.isOpaqueCube() || neighbor == block && world.getBlockMetadata(sideX, y, sideZ) == world.getBlockMetadata(x, y, z)
						|| block.getMaterial() == Material.iron && neighbor instanceof BlockPane && neighbor.getMaterial() == Material.iron;
				connection = endHidden ? 2 : 1;
			}
			index = index * 3 + connection;
		}
		int meta = world.getBlockMetadata(x, y, z);
		IIcon front = renderer.getBlockIconFromSideAndMetadata(block, 0, meta);
		IIcon edge = pane instanceof BlockStainedGlassPane stained ? stained.func_150104_b(meta) : pane.func_150097_e();
		boolean bars = block.getMaterial() != Material.glass;
		for (ModernModel model : (bars ? MODELS.bars : MODELS.panes)[index]) {
			render(renderer, block, x, y, z, model, texture -> texture.equals("block/glass_pane_top") ? edge : front);
		}
		return true;
	}

	/**
	 * Adds the inner sides of the spawner, the outer ones are the same as before.
	 */
	public static void renderSpawnerInside(RenderBlocks renderer, Block block, int x, int y, int z) {
		IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, 0);
		if (!renderer.hasOverrideBlockTexture()) {
			BlockQuadModelRenderer.addModel(Tessellator.instance, MobBlockModels.SPAWNER_INSIDE, index -> icon, block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z), 1, 1, 1, x, y, z);
		}
	}

	public static boolean renderLever(RenderBlocks renderer, Block block, int x, int y, int z) {
		if (MODELS == null || block != Blocks.lever) {
			return false;
		}
		return render(renderer, block, x, y, z, MODELS.levers[renderer.blockAccess.getBlockMetadata(x, y, z)], ModernModelRenderer::getIcon);
	}

	public static boolean renderTripwireHook(RenderBlocks renderer, Block block, int x, int y, int z) {
		if (MODELS == null || block != Blocks.tripwire_hook) {
			return false;
		}
		return render(renderer, block, x, y, z, MODELS.tripwireHooks[renderer.blockAccess.getBlockMetadata(x, y, z)], ModernModelRenderer::getIcon);
	}

	public static boolean renderRail(RenderBlocks renderer, BlockRailBase block, int x, int y, int z) {
		if (MODELS == null) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, meta);
		int shape = block.isPowered() ? meta & 7 : meta;
		return shape < MODELS.rails.length && render(renderer, block, x, y, z, MODELS.rails[shape], texture -> icon);
	}

	public static boolean renderCocoa(RenderBlocks renderer, BlockCocoa block, int x, int y, int z) {
		if (MODELS == null) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		int age = Math.min(BlockCocoa.func_149987_c(meta), 2);
		IIcon icon = block.getCocoaIcon(age);
		return render(renderer, block, x, y, z, MODELS.cocoa[age * 4 + (meta & 3)], texture -> icon);
	}

	/**
	 * The back is only visible in the newer version.
	 */
	public static boolean renderLadder(RenderBlocks renderer, Block block, int x, int y, int z) {
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		if (MODELS == null || meta < 2 || meta > 5) {
			return false;
		}
		IIcon icon = renderer.getBlockIconFromSide(block, 0);
		return render(renderer, block, x, y, z, MODELS.ladders[meta - 2], texture -> icon);
	}

	/**
	 * The redstone torch has a glow around it.
	 */
	public static boolean renderRedstoneTorch(RenderBlocks renderer, Block block, int x, int y, int z) {
		if (MODELS == null || block != Blocks.redstone_torch) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		return render(renderer, block, x, y, z, MODELS.redstoneTorches[meta < MODELS.redstoneTorches.length ? meta : 0], ModernModelRenderer::getIcon);
	}

	public static boolean renderRepeater(RenderBlocks renderer, BlockRedstoneRepeater block, int x, int y, int z) {
		if (MODELS == null || block != Blocks.powered_repeater && block != Blocks.unpowered_repeater) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		int index = (block == Blocks.powered_repeater ? 16 : 0) + (block.func_149910_g/*isLocked*/(renderer.blockAccess, x, y, z, meta) ? 32 : 0) + meta;
		return render(renderer, block, x, y, z, MODELS.repeaters[index], ModernModelRenderer::getIcon);
	}

	public static boolean renderComparator(RenderBlocks renderer, Block block, int x, int y, int z) {
		if (MODELS == null || block != Blocks.powered_comparator && block != Blocks.unpowered_comparator) {
			return false;
		}
		int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
		return render(renderer, block, x, y, z, MODELS.comparators[block == Blocks.powered_comparator ? meta | 8 : meta], ModernModelRenderer::getIcon);
	}

	private static boolean render(RenderBlocks renderer, Block block, int x, int y, int z, ModernModel model, Function<String, IIcon> icons) {
		int color = block.colorMultiplier(renderer.blockAccess, x, y, z);
		QuadModel quads = model.getQuads();
		BlockQuadModelRenderer.addModel(Tessellator.instance, quads, icon -> renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : icons.apply(model.getTextures().get(icon)),
				block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z), (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, x, y, z);
		return true;
	}

	/**
	 * The icons are the ones the blocks have, so that everything that changes them still works.
	 */
	private static IIcon getIcon(String texture) {
		return switch (texture) {
			case "block/lever" -> Blocks.lever.getIcon(0, 0);
			case "block/cobblestone" -> Blocks.cobblestone.getIcon(0, 0);
			case "block/tripwire_hook" -> Blocks.tripwire_hook.getIcon(0, 0);
			case "block/oak_planks" -> Blocks.planks.getIcon(0, 0);
			case "block/tripwire" -> Blocks.tripwire.getIcon(0, 0);
			case "block/smooth_stone" -> Blocks.stone_slab.getIcon(1, 0);
			case "block/repeater" -> Blocks.unpowered_repeater.getIcon(1, 0);
			case "block/repeater_on" -> Blocks.powered_repeater.getIcon(1, 0);
			case "block/comparator" -> Blocks.unpowered_comparator.getIcon(1, 0);
			case "block/comparator_on" -> Blocks.powered_comparator.getIcon(1, 0);
			case "block/redstone_torch" -> Blocks.redstone_torch.getIcon(0, 0);
			case "block/redstone_torch_off" -> Blocks.unlit_redstone_torch.getIcon(0, 0);
			case "block/bedrock" -> Blocks.bedrock.getIcon(0, 0);
			default -> throw new IllegalArgumentException("Unexpected texture: " + texture);
		};
	}

	private static class Models {

		/** The index has a digit in base 3 for each side: 0 if it is not connected, 1 if the end is visible and 2 if it is not. */
		private final ModernModel[][] panes = new ModernModel[81][];
		private final ModernModel[][] bars = new ModernModel[81][];
		/** The index of all these is the metadata, except where something else is written. */
		private final ModernModel[] levers = new ModernModel[16];
		private final ModernModel[] tripwireHooks = new ModernModel[16];
		private final ModernModel[] rails = new ModernModel[10];
		private final ModernModel[] cocoa = new ModernModel[12];
		/** Starts with metadata 2. */
		private final ModernModel[] ladders = {ModernModels.load("ladder", 0, 0), ModernModels.load("ladder", 0, 180), ModernModels.load("ladder", 0, 270), ModernModels.load("ladder", 0, 90)};
		private final ModernModel[] redstoneTorches = {ModernModels.load("redstone_torch", 0, 0), ModernModels.load("redstone_wall_torch", 0, 0),
				ModernModels.load("redstone_wall_torch", 0, 180), ModernModels.load("redstone_wall_torch", 0, 90), ModernModels.load("redstone_wall_torch", 0, 270)};
		/** 16 is added if it has power, and 32 if it is locked. */
		private final ModernModel[] repeaters = new ModernModel[64];
		private final ModernModel[] comparators = new ModernModel[16];

		private Models() throws IOException {
			loadPanes();
			loadLevers();
			loadRails();
			for (int i = 0; i < tripwireHooks.length; i++) {
				String name = "tripwire_hook" + ((i & 4) != 0 ? "_attached" : "") + ((i & 8) != 0 ? "_on" : "");
				tripwireHooks[i] = ModernModels.load(name, 0, SOUTH_WEST_NORTH_EAST[i & 3]);
			}
			for (int i = 0; i < cocoa.length; i++) {
				cocoa[i] = ModernModels.load("cocoa_stage" + i / 4, 0, NORTH_EAST_SOUTH_WEST[i & 3]);
			}
			for (int i = 0; i < repeaters.length; i++) {
				String name = "repeater_" + ((i >> 2 & 3) + 1) + "tick" + ((i & 16) != 0 ? "_on" : "") + ((i & 32) != 0 ? "_locked" : "");
				repeaters[i] = ModernModels.load(name, 0, NORTH_EAST_SOUTH_WEST[i & 3]);
			}
			for (int i = 0; i < comparators.length; i++) {
				String name = "comparator" + ((i & 8) != 0 ? "_on" : "") + ((i & 4) != 0 ? "_subtract" : "");
				comparators[i] = ModernModels.load(name, 0, NORTH_EAST_SOUTH_WEST[i & 3]);
			}
		}

		private void loadPanes() throws IOException {
			ModernModel post = ModernModels.load("glass_pane_post", 0, 0);
			ModernModel barsPost = ModernModels.load("iron_bars_post", 0, 0);
			ModernModel barsEnds = ModernModels.load("iron_bars_post_ends", 0, 0);
			ModernModel[] noSide = {ModernModels.load("glass_pane_noside", 0, 0), ModernModels.load("glass_pane_noside_alt", 0, 0),
					ModernModels.load("glass_pane_noside_alt", 0, 90), ModernModels.load("glass_pane_noside", 0, 270)};
			ModernModel[] caps = {ModernModels.load("iron_bars_cap", 0, 0), ModernModels.load("iron_bars_cap", 0, 90),
					ModernModels.load("iron_bars_cap_alt", 0, 0), ModernModels.load("iron_bars_cap_alt", 0, 90)};
			ModernModel[][] sides = loadPaneSides("glass_pane");
			ModernModel[][] barsSides = loadPaneSides("iron_bars");
			for (int i = 0; i < panes.length; i++) {
				panes[i] = new ModernModel[1 + SIDES.length];
				panes[i][0] = post;
				int connections = 0;
				int lastSide = 0;
				int[] digits = new int[SIDES.length];
				for (int side = 0, rest = i; side < SIDES.length; side++, rest /= 3) {
					digits[side] = rest % 3;
					panes[i][1 + side] = digits[side] == 0 ? noSide[side] : sides[side][digits[side] - 1];
					if (digits[side] != 0) {
						connections++;
						lastSide = side;
					}
				}

				boolean hasMiddle = connections < 2;
				bars[i] = new ModernModel[1 + connections + (hasMiddle ? 1 : 0)];
				int part = 0;
				bars[i][part++] = barsEnds;
				if (hasMiddle) {
					bars[i][part++] = connections == 0 ? barsPost : caps[lastSide];
				}
				for (int side = 0; side < SIDES.length; side++) {
					if (digits[side] != 0) {
						bars[i][part++] = barsSides[side][digits[side] - 1];
					}
				}
			}
		}

		/**
		 * @return For each side the model with the end and the one without it
		 */
		private static ModernModel[][] loadPaneSides(String name) throws IOException {
			ModernModel[][] sides = new ModernModel[SIDES.length][];
			for (int i = 0; i < sides.length; i++) {
				String file = name + (i < 2 ? "_side" : "_side_alt");
				sides[i] = new ModernModel[]{ModernModels.load(file, 0, i % 2 * 90, true), ModernModels.load(file, 0, i % 2 * 90, false)};
			}
			return sides;
		}

		private void loadLevers() throws IOException {
			for (int i = 0; i < levers.length; i++) {
				String name = (i & 8) != 0 ? "lever" : "lever_on"; //The names in the newer version are the wrong way around
				levers[i] = switch (i & 7) {
					case 1 -> ModernModels.load(name, 90, 90);
					case 2 -> ModernModels.load(name, 90, 270);
					case 3 -> ModernModels.load(name, 90, 180);
					case 4 -> ModernModels.load(name, 90, 0);
					case 5 -> ModernModels.load(name, 0, 0);
					case 6 -> ModernModels.load(name, 0, 270);
					case 7 -> ModernModels.load(name, 180, 180);
					default -> ModernModels.load(name, 180, 90);
				};
			}
		}

		private void loadRails() throws IOException {
			String[] names = {"rail", "rail", "rail_raised_ne", "rail_raised_sw", "rail_raised_ne", "rail_raised_sw", "rail_corner", "rail_corner", "rail_corner", "rail_corner"};
			int[] rotations = {0, 90, 90, 90, 0, 0, 0, 90, 180, 270};
			for (int i = 0; i < rails.length; i++) {
				rails[i] = ModernModels.load(names[i], 0, rotations[i]);
			}
		}
	}
}
