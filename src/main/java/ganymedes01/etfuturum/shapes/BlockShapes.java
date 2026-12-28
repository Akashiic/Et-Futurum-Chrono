package ganymedes01.etfuturum.shapes;

import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.blocks.BlockAzalea;
import ganymedes01.etfuturum.blocks.BlockBambooShoot;
import ganymedes01.etfuturum.blocks.BlockBerryBush;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockCauldronTileEntity;
import ganymedes01.etfuturum.blocks.BlockComposter;
import ganymedes01.etfuturum.blocks.BlockHoney;
import ganymedes01.etfuturum.blocks.BlockLantern;
import ganymedes01.etfuturum.blocks.BlockLeafLitter;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import ganymedes01.etfuturum.blocks.BlockMossCarpet;
import ganymedes01.etfuturum.blocks.BlockMultiface;
import ganymedes01.etfuturum.blocks.BlockPaleMossCarpet;
import ganymedes01.etfuturum.blocks.BlockPinkPetals;
import ganymedes01.etfuturum.blocks.BlockQuadModel;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import ganymedes01.etfuturum.blocks.BlockShelfMushroom;
import ganymedes01.etfuturum.blocks.BlockStrawBed;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.PlantRules;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.block.BlockWall;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The shapes blocks have in the newest version. 1.7.10 has a single box for most of them, which for some is larger or smaller than what they look
 * like.
 */
public final class BlockShapes {

	private static final float[] BED_CORNER_1 = {0, 0, 0, 3, 9, 3};
	private static final float[] BED_CORNER_2 = {13, 0, 0, 16, 9, 3};

	/** The first index is the direction the legs are at */
	private static final float[][][] BED = HorizontalFacing.turnBoxes(BED_CORNER_1, BED_CORNER_2, box(0, 3, 0, 16, 9, 16));
	/** For the metadata of beds, which counts clockwise from south */
	private static final int[] BED_FACING = {2, 3, 0, 1};

	private static final float[] STRAW_BED_BASE = {0, 0, 0, 16, 4, 16};
	private static final float[][] STRAW_BED_FOOT = {STRAW_BED_BASE};
	/** The first index is the direction to the end of the bed */
	private static final float[][][] STRAW_BED_HEAD = HorizontalFacing.turnBoxes(STRAW_BED_BASE, box(0, 4, 0, 16, 5, 8));

	/** The index is the side it points to. The arm reaches into the piston. */
	private static final float[][][] PISTON_HEAD = {
			{box(0, 0, 0, 16, 4, 16), box(6, 4, 6, 10, 20, 10)}, {box(0, 12, 0, 16, 16, 16), box(6, -4, 6, 10, 12, 10)},
			{box(0, 0, 0, 16, 16, 4), box(6, 6, 4, 10, 10, 20)}, {box(0, 0, 12, 16, 16, 16), box(6, 6, -4, 10, 10, 12)},
			{box(0, 0, 0, 4, 16, 16), box(4, 6, 6, 20, 10, 10)}, {box(12, 0, 0, 16, 16, 16), box(-4, 6, 6, 12, 10, 10)}
	};

	private static final float[][][] ANVIL = HorizontalFacing.turnBoxes(box(2, 0, 2, 14, 4, 14), box(4, 4, 3, 12, 5, 13), box(6, 5, 4, 10, 10, 12), box(3, 10, 0, 13, 16, 16));

	private static final float[] HOPPER_RIM = {0, 10, 0, 16, 11, 16};
	private static final float[] HOPPER_BOWL = {4, 4, 4, 12, 10, 12};
	private static final float[] HOPPER_WALL_NORTH = {0, 11, 0, 16, 16, 2};
	private static final float[] HOPPER_WALL_SOUTH = {0, 11, 14, 16, 16, 16};
	private static final float[] HOPPER_WALL_WEST = {0, 11, 2, 2, 16, 14};
	private static final float[] HOPPER_WALL_EAST = {14, 11, 2, 16, 16, 14};
	private static final float[][] HOPPER_DOWN = hopper(box(6, 0, 6, 10, 4, 10));
	private static final float[][] HOPPER_NORTH = hopper(box(6, 4, 0, 10, 8, 4));
	private static final float[][] HOPPER_SOUTH = hopper(box(6, 4, 12, 10, 8, 16));
	private static final float[][] HOPPER_WEST = hopper(box(0, 4, 6, 4, 8, 10));
	private static final float[][] HOPPER_EAST = hopper(box(12, 4, 6, 16, 8, 10));

	private static final float[][] CAULDRON = {
			box(0, 0, 0, 4, 3, 2), box(0, 0, 2, 2, 3, 4), box(12, 0, 0, 16, 3, 2), box(14, 0, 2, 16, 3, 4),
			box(0, 0, 14, 4, 3, 16), box(0, 0, 12, 2, 3, 14), box(12, 0, 14, 16, 3, 16), box(14, 0, 12, 16, 3, 14),
			box(0, 3, 0, 16, 4, 16), box(0, 4, 0, 16, 16, 2), box(0, 4, 14, 16, 16, 16), box(0, 4, 2, 2, 16, 14), box(14, 4, 2, 16, 16, 14)
	};
	private static final float[][] COMPOSTER_COLLISION = {box(0, 0, 0, 16, 2, 16), box(0, 2, 0, 16, 16, 2), box(0, 2, 14, 16, 16, 16), box(0, 2, 2, 2, 16, 14), box(14, 2, 2, 16, 16, 14)};
	private static final float[][] BREWING_STAND = {box(1, 0, 1, 15, 2, 15), box(7, 2, 7, 9, 14, 9)};
	private static final float[][] AZALEA = {box(6, 0, 6, 10, 8, 10), box(0, 8, 0, 16, 16, 16)};
	private static final float[][] LANTERN = {box(5, 0, 5, 11, 7, 11), box(6, 7, 6, 10, 9, 10)};
	private static final float[][] HANGING_LANTERN = {box(5, 1, 5, 11, 8, 11), box(6, 8, 6, 10, 10, 10)};
	private static final float[][] END_PORTAL_FRAME = {box(0, 0, 0, 16, 13, 16)};
	private static final float[][] END_PORTAL_FRAME_WITH_EYE = {box(0, 0, 0, 16, 13, 16), box(4, 13, 4, 12, 16, 12)};

	private static final float[][] FULL = {box(0, 0, 0, 16, 16, 16)};
	private static final float[][] CARPET = {box(0, 0, 0, 16, 1, 16)};
	private static final float[][] FARMLAND = {box(0, 0, 0, 16, 15, 16)};
	private static final float[][] CACTUS = {box(1, 0, 1, 15, 16, 15)};
	private static final float[][] TRIPWIRE = {box(0, 0, 0, 16, 8, 16)};
	private static final float[][] ATTACHED_TRIPWIRE = {box(0, 1, 0, 16, 2.5F, 16)};
	private static final float[][] LILY_PAD = {box(1, 0, 1, 15, 1.5F, 15)};
	private static final float[][] HONEY = {box(1, 0, 1, 15, 15, 15)};

	private static final float[][] FLAT_RAIL = {box(0, 0, 0, 16, 2, 16)};
	private static final float[][] ASCENDING_RAIL = {box(0, 0, 0, 16, 8, 16)};
	private static final float[][] TORCH = {box(6, 0, 6, 10, 10, 10)};
	/** Attached to the block in the direction of the index */
	private static final float[][][] WALL_TORCH = HorizontalFacing.turnBoxes(box(5.5F, 3, 0, 10.5F, 13, 5));
	private static final float[][][] WALL_LEVER = HorizontalFacing.turnBoxes(box(5, 4, 0, 11, 12, 6));
	private static final float[][][] FLOOR_LEVER = HorizontalFacing.turnBoxes(box(5, 0, 4, 11, 6, 12));
	private static final float[][][] CEILING_LEVER = HorizontalFacing.turnBoxes(box(5, 10, 4, 11, 16, 12));
	private static final float[][][] TRIPWIRE_HOOK = HorizontalFacing.turnBoxes(box(5, 0, 0, 11, 10, 6));
	private static final float[][][] LADDER = HorizontalFacing.turnBoxes(box(0, 0, 0, 16, 16, 3));
	/** The direction of the block that something is attached to, for the metadata of torches, levers and buttons from 1 to 4 */
	private static final int[] ATTACHED_TO = {0, 3, 1, 0, 2};

	private static final float[][][] FLAT_PLANT_1 = HorizontalFacing.turnBoxes(box(0, 0, 0, 8, 3, 8));
	private static final float[][][] FLAT_PLANT_2 = HorizontalFacing.turnBoxes(box(0, 0, 0, 8, 3, 16));
	private static final float[][] FLAT_PLANT = {box(0, 0, 0, 16, 3, 16)};
	private static final float[][][] LEAF_LITTER_1 = HorizontalFacing.turnBoxes(box(0, 0, 0, 8, 1, 8));
	private static final float[][][] LEAF_LITTER_2 = HorizontalFacing.turnBoxes(box(0, 0, 0, 8, 1, 16));
	private static final float[][][] ATTACHED_STEM = HorizontalFacing.turnBoxes(box(6, 0, 0, 10, 10, 10));

	private static final float[][] SAPLING = {box(2, 0, 2, 14, 12, 14)};
	private static final float[][] GRASS = {box(2, 0, 2, 14, 13, 14)};
	private static final float[][] MUSHROOM = {box(5, 0, 5, 11, 6, 11)};
	private static final float[][] SMALL_BERRY_BUSH = {box(3, 0, 3, 13, 8, 13)};
	private static final float[][] BERRY_BUSH = {box(1, 0, 1, 15, 16, 15)};

	private static final float[][] CROSS_WIRE = {box(0, 0, 3, 16, 1, 13), box(3, 0, 0, 13, 1, 3), box(3, 0, 13, 13, 1, 16)};

	private static final float[][][] WIRE_SIDE = HorizontalFacing.turnBoxes(box(3, 0, 0, 13, 1, 3));
	private static final float[][][] WIRE_UP = HorizontalFacing.turnBoxes(box(3, 1, 0, 13, 16, 1));
	private static final float[] WALL_POST = {4, 0, 4, 12, 16, 12};
	private static final float[][][] WALL_ARM = HorizontalFacing.turnBoxes(box(5, 0, 0, 11, 14, 11));
	private static final float[][][] TALL_WALL_ARM = HorizontalFacing.turnBoxes(box(5, 0, 0, 11, 16, 11));
	private static final float[] WALL_POST_COLLISION = {4, 0, 4, 12, 24, 12};
	private static final float[][][] WALL_ARM_COLLISION = HorizontalFacing.turnBoxes(box(5, 0, 0, 11, 24, 11));

	private static final float[][] PANE_POST = {box(7, 0, 7, 9, 16, 9)};
	private static final float[][][] PANE_ARM = HorizontalFacing.turnBoxes(box(7, 0, 0, 9, 16, 9));

	private static final float[][] GATE_ALONG_X = {box(0, 0, 6, 16, 16, 10)};
	private static final float[][] GATE_ALONG_Z = {box(6, 0, 0, 10, 16, 16)};
	private static final float[][] LOW_GATE_ALONG_X = {box(0, 0, 6, 16, 13, 10)};
	private static final float[][] LOW_GATE_ALONG_Z = {box(6, 0, 0, 10, 13, 16)};

	/** In the order of the bits of the side map */
	private static final float[][] SIDES = {box(0, 0, 0, 16, 1, 16), box(0, 15, 0, 16, 16, 16), box(0, 0, 0, 16, 16, 1), box(0, 0, 15, 16, 16, 16), box(0, 0, 0, 1, 16, 16), box(15, 0, 0, 16, 16, 16)};

	/** The one of all walls that are drawn like those of the game */
	private static final int WALL_RENDER_TYPE = 32;

	private BlockShapes() {
	}

	private static float[] box(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
		return new float[]{minX, minY, minZ, maxX, maxY, maxZ};
	}

	private static float[][] hopper(float[] spout) {
		return new float[][]{HOPPER_RIM, HOPPER_BOWL, HOPPER_WALL_NORTH, HOPPER_WALL_SOUTH, HOPPER_WALL_WEST, HOPPER_WALL_EAST, spout};
	}

	private static IBlockShape fixed(float[][] boxes) {
		return (world, x, y, z) -> boxes;
	}

	/** EndlessIDs allows more than 15, for example from an anvil item of any damage. */
	private static IBlockShape byMeta(IntFunction<float[][]> shape) {
		float[][][] boxes = new float[16][][];
		for (int meta = 0; meta < boxes.length; meta++) {
			boxes[meta] = shape.apply(meta);
		}
		return (world, x, y, z) -> boxes[world.getBlockMetadata(x, y, z) & 15];
	}

	private static IBlockShape withOffset(float[] box) {
		return (world, x, y, z) -> {
			float offsetX = (float) PlantOffset.HORIZONTAL.getX(x, z) * 16;
			float offsetZ = (float) PlantOffset.HORIZONTAL.getZ(x, z) * 16;
			return new float[][]{{box[0] + offsetX, box[1], box[2] + offsetZ, box[3] + offsetX, box[4], box[5] + offsetZ}};
		};
	}

	/**
	 * Has to be called after all mods have added their blocks.
	 */
	public static void init() {
		for (Object object : GameData.getBlockRegistry()) {
			Block block = (Block) object;
			String name = GameData.getBlockRegistry().getNameForObject(block);
			if (!(block instanceof IShapedBlock shaped)) {
				return;
			}
			if (name != null && (name.startsWith("minecraft:") || name.startsWith("etfuturum:"))) {
				register(block, shaped);
			}
			if (block instanceof BlockWall wall && block.getRenderType() == WALL_RENDER_TYPE) { //Of all mods, because they are drawn like that
				shaped.etfuturum$setOutlineShape((world, x, y, z) -> getWallBoxes(wall, world, x, y, z, WALL_POST, WALL_ARM, TALL_WALL_ARM));
				shaped.etfuturum$setCollisionShape((world, x, y, z) -> getWallBoxes(wall, world, x, y, z, WALL_POST_COLLISION, WALL_ARM_COLLISION, WALL_ARM_COLLISION));
			}
			if (shaped.etfuturum$getOutlineShape() == null && isMadeOfCollisionBoxes(block)) {
				shaped.etfuturum$setOutlineShape(new CollisionOutline(block));
			}
		}
	}

	private static boolean isMadeOfCollisionBoxes(Block block) {
		return block instanceof BlockStairs || block instanceof BlockFence || block instanceof BlockPane;
	}

	private static void register(Block block, IShapedBlock shaped) {
		shaped.etfuturum$setInteractionBoxes(getInteractionBoxes(block));
		IBlockShape both = getSolidShape(block);
		if (both != null) {
			shaped.etfuturum$setOutlineShape(both);
			shaped.etfuturum$setCollisionShape(both);
			return;
		}
		shaped.etfuturum$setOutlineShape(getOutline(block));
		if (block instanceof BlockCarpet || block instanceof BlockMossCarpet) {
			shaped.etfuturum$setCollisionShape(fixed(CARPET));
		} else if (block instanceof BlockFarmland) {
			shaped.etfuturum$setCollisionShape(fixed(FARMLAND));
		} else if (block instanceof BlockComposter) {
			shaped.etfuturum$setCollisionShape(fixed(COMPOSTER_COLLISION));
		} else if (block instanceof BlockHoney) {
			shaped.etfuturum$setCollisionShape(fixed(HONEY));
		} else if (block == Blocks.cake) {
			shaped.etfuturum$setCollisionShape(getBounds(block));
		} else if (block instanceof BlockChest) {
			//1.7.10 uses the bounds of the last one that someone looked at
			shaped.etfuturum$setCollisionShape(getBounds(block));
		}
	}

	private static IBlockShape getBounds(Block block) {
		return (world, x, y, z) -> {
			block.setBlockBoundsBasedOnState(world, x, y, z);
			return new float[][]{{(float) block.getBlockBoundsMinX() * 16, (float) block.getBlockBoundsMinY() * 16, (float) block.getBlockBoundsMinZ() * 16,
					(float) block.getBlockBoundsMaxX() * 16, (float) block.getBlockBoundsMaxY() * 16, (float) block.getBlockBoundsMaxZ() * 16}};
		};
	}

	/**
	 * @return The shape of blocks that collide with everything that can be selected
	 */
	private static IBlockShape getSolidShape(Block block) {
		if (block instanceof BlockAnvil) {
			return byMeta(meta -> ANVIL[meta & 1]);
		} else if (block instanceof BlockHopper) {
			return byMeta(meta -> switch (meta & 7) {
				case 2 -> HOPPER_NORTH;
				case 3 -> HOPPER_SOUTH;
				case 4 -> HOPPER_WEST;
				case 5 -> HOPPER_EAST;
				default -> HOPPER_DOWN;
			});
		} else if (block instanceof BlockCauldron || block instanceof BlockCauldronTileEntity) {
			return fixed(CAULDRON);
		} else if (block instanceof BlockBrewingStand) {
			return fixed(BREWING_STAND);
		} else if (block instanceof BlockEndPortalFrame) {
			return byMeta(meta -> BlockEndPortalFrame.isEnderEyeInserted(meta) ? END_PORTAL_FRAME_WITH_EYE : END_PORTAL_FRAME);
		} else if (block instanceof BlockLilyPad) {
			return fixed(LILY_PAD);
		} else if (block instanceof BlockLadder) {
			return byMeta(meta -> LADDER[switch (meta) {
				case 3 -> 0;
				case 4 -> 1;
				case 5 -> 3;
				default -> 2;
			}]);
		} else if (block instanceof BlockPistonExtension) {
			return byMeta(meta -> PISTON_HEAD[Math.min(meta & 7, 5)]);
		} else if (block instanceof BlockStrawBed) {
			return byMeta(meta -> BlockBed.isBlockHeadOfBed(meta) ? STRAW_BED_HEAD[BED_FACING[meta & 3]] : STRAW_BED_FOOT);
		} else if (block instanceof BlockBed) {
			//The metadata is the direction from the foot to the head
			return byMeta(meta -> BED[BED_FACING[meta & 3] + (BlockBed.isBlockHeadOfBed(meta) ? 0 : 2) & 3]);
		} else if (block instanceof BlockAzalea) {
			return fixed(AZALEA);
		} else if (block instanceof BlockPane pane) {
			return (world, x, y, z) -> getPaneBoxes(pane, world, x, y, z);
		} else if (block instanceof BlockLantern) {
			return byMeta(meta -> meta == 0 ? LANTERN : HANGING_LANTERN);
		}
		return null;
	}

	private static IBlockShape getOutline(Block block) {
		if (block instanceof BlockQuadModel modelBlock) {
			return modelBlock::getOutlineBoxes;
		} else if (block instanceof BlockPaleMossCarpet carpet) {
			return carpet::getOutlineBoxes;
		} else if (block instanceof BlockShelfMushroom) {
			return byMeta(BlockShelfMushroom::getBoxes);
		} else if (block instanceof BlockCactus) {
			return fixed(CACTUS);
		} else if (block instanceof BlockTripWire) {
			return byMeta(meta -> (meta & 4) == 0 ? TRIPWIRE : ATTACHED_TRIPWIRE);
		} else if (block instanceof BlockTorch) {
			return byMeta(meta -> (meta & 7) >= 1 && (meta & 7) <= 4 ? WALL_TORCH[ATTACHED_TO[meta & 7]] : TORCH);
		} else if (block instanceof BlockRailBase rail) {
			return (world, x, y, z) -> {
				int shape = rail.getBasicRailMetadata(world, null, x, y, z);
				return shape >= 2 && shape <= 5 ? ASCENDING_RAIL : FLAT_RAIL;
			};
		} else if (block instanceof BlockLever) {
			return byMeta(meta -> switch (meta & 7) {
				case 0 -> CEILING_LEVER[1];
				case 5 -> FLOOR_LEVER[0];
				case 6 -> FLOOR_LEVER[1];
				case 7 -> CEILING_LEVER[0];
				default -> WALL_LEVER[ATTACHED_TO[meta & 7]];
			});
		} else if (block instanceof BlockTripWireHook) {
			//The metadata is the direction it faces, clockwise from south
			return byMeta(meta -> TRIPWIRE_HOOK[meta & 3]);
		} else if (block instanceof BlockRedstoneWire) {
			return BlockShapes::getWireBoxes;
		} else if (block instanceof BlockFire) {
			return BlockShapes::getFireBoxes;
		} else if (block instanceof BlockVine) {
			return BlockShapes::getVineBoxes;
		} else if (block instanceof BlockFenceGate) {
			return (world, x, y, z) -> {
				boolean alongX = (world.getBlockMetadata(x, y, z) & 1) == 0;
				if (BlockConnections.isGateInWall(world, x, y, z)) {
					return alongX ? LOW_GATE_ALONG_X : LOW_GATE_ALONG_Z;
				}
				return alongX ? GATE_ALONG_X : GATE_ALONG_Z;
			};
		} else if (block instanceof BlockMultiface) {
			return BlockShapes::getMultifaceBoxes;
		} else if (block instanceof BlockComposter) {
			return byMeta(BlockShapes::getComposterBoxes);
		} else if (block instanceof BlockBigDripleaf) {
			return byMeta(BlockShapes::getBigDripleafBoxes);
		} else if (block instanceof BlockStem stem) {
			return (world, x, y, z) -> getStemBoxes(stem, world, x, y, z);
		} else if (block == Blocks.wheat) {
			return byMeta(meta -> new float[][]{box(0, 0, 0, 16, 2 + (meta & 7) * 2, 16)});
		} else if (block == Blocks.carrots || block == Blocks.potatoes) {
			return byMeta(meta -> new float[][]{box(0, 0, 0, 16, 2 + (meta & 7), 16)});
		} else if (block == Blocks.nether_wart) {
			return byMeta(meta -> new float[][]{box(0, 0, 0, 16, 5 + Math.min(meta, 3) * 3, 16)});
		}
		return getPlantOutline(block);
	}

	/**
	 * What is inside can be selected too.
	 */
	private static float[][] getComposterBoxes(int level) {
		float bottom = Math.max(2, 1 + Math.min(level, 7) * 2);
		return new float[][]{box(0, 0, 0, 16, bottom, 16), box(0, bottom, 0, 16, 16, 2), box(0, bottom, 14, 16, 16, 16), box(0, bottom, 2, 2, 16, 14), box(14, bottom, 2, 16, 16, 14)};
	}

	private static float[][] getInteractionBoxes(Block block) {
		if (block instanceof BlockCauldron || block instanceof BlockCauldronTileEntity) {
			return new float[][]{box(2, 4, 2, 14, 16, 14)};
		} else if (block instanceof BlockHopper) {
			return new float[][]{box(2, 11, 2, 14, 16, 14)};
		}
		return block instanceof BlockComposter || block instanceof BlockScaffolding ? new float[][]{box(0, 0, 0, 16, 16, 16)} : null;
	}

	private static IBlockShape getPlantOutline(Block block) {
		if (block instanceof BlockPinkPetals) {
			return byMeta(meta -> switch (meta & 3) {
				case 0 -> FLAT_PLANT_1[BlockPinkPetals.getFacing(meta)];
				case 1 -> FLAT_PLANT_2[BlockPinkPetals.getFacing(meta)];
				default -> FLAT_PLANT;
			});
		} else if (block instanceof BlockLeafLitter) {
			return byMeta(meta -> switch (meta & 3) {
				case 0 -> LEAF_LITTER_1[meta >> 2];
				case 1 -> LEAF_LITTER_2[meta >> 2];
				default -> CARPET;
			});
		} else if (block instanceof BlockBerryBush) {
			return byMeta(meta -> meta == 0 ? SMALL_BERRY_BUSH : meta >= 3 ? FULL : BERRY_BUSH);
		} else if (block instanceof BlockFlower) {
			return withOffset(box(5, 0, 5, 11, 10, 11));
		} else if (block instanceof BlockModernSapling) {
			IBlockShape propagule = withOffset(box(7, 0, 7, 9, 16, 9));
			return (world, x, y, z) -> (world.getBlockMetadata(x, y, z) & 7) == 0 ? propagule.getBoxes(world, x, y, z) : SAPLING;
		} else if (block instanceof BlockBambooShoot) {
			return withOffset(box(4, 0, 4, 12, 12, 12));
		} else if (block instanceof BlockSapling) {
			return fixed(SAPLING);
		} else if (block instanceof BlockTallGrass || block instanceof BlockDeadBush) {
			return fixed(GRASS);
		} else if (block == Blocks.brown_mushroom || block == Blocks.red_mushroom) {
			return fixed(MUSHROOM);
		}
		return null;
	}

	private static float[][] getBigDripleafBoxes(int meta) {
		int tilt = BlockBigDripleaf.getTilt(meta);
		float top = tilt >= BlockBigDripleaf.TILT_PARTIAL ? 13 : 15;
		float[] stem = HorizontalFacing.turnBoxes(box(5, 0, 9, 11, tilt == BlockBigDripleaf.TILT_FULL ? top : 11, 15))[meta & 3][0];
		return tilt == BlockBigDripleaf.TILT_FULL ? new float[][]{stem} : new float[][]{stem, box(0, 11, 0, 16, top, 16)};
	}

	private static float[][] getStemBoxes(BlockStem stem, IBlockAccess world, int x, int y, int z) {
		return switch (getStemDirection(stem, world, x, y, z)) {
			case WEST -> ATTACHED_STEM[3];
			case EAST -> ATTACHED_STEM[1];
			case NORTH -> ATTACHED_STEM[0];
			case SOUTH -> ATTACHED_STEM[2];
			default -> new float[][]{box(7, 0, 7, 9, 2 + (world.getBlockMetadata(x, y, z) & 7) * 2, 9)};
		};
	}

	private static ForgeDirection getStemDirection(BlockStem stem, IBlockAccess world, int x, int y, int z) {
		if (world.getBlockMetadata(x, y, z) >= 7) {
			Block fruit = stem == Blocks.melon_stem ? Blocks.melon_block : stem == Blocks.pumpkin_stem ? Blocks.pumpkin : null;
			for (int side = 2; side < 6 && fruit != null; side++) {
				ForgeDirection direction = ForgeDirection.getOrientation(side);
				if (PlantRules.getFruitForStem(world.getBlock(x + direction.offsetX, y, z + direction.offsetZ)) == fruit) {
					return direction;
				}
			}
		}
		return ForgeDirection.UNKNOWN;
	}

	private static float[][] getVineBoxes(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		List<float[]> boxes = new ArrayList<>(5);
		if ((meta & 1) != 0) {
			boxes.add(box(0, 0, 15, 16, 16, 16));
		}
		if ((meta & 2) != 0) {
			boxes.add(box(0, 0, 0, 1, 16, 16));
		}
		if ((meta & 4) != 0) {
			boxes.add(box(0, 0, 0, 16, 16, 1));
		}
		if ((meta & 8) != 0) {
			boxes.add(box(15, 0, 0, 16, 16, 16));
		}
		if (meta == 0 || world.getBlock(x, y + 1, z).isNormalCube()) {
			boxes.add(box(0, 15, 0, 16, 16, 16));
		}
		return boxes.toArray(new float[0][]);
	}

	private static float[][] getFireBoxes(IBlockAccess world, int x, int y, int z) {
		if (World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) || Blocks.fire.canCatchFire(world, x, y - 1, z, ForgeDirection.UP)) {
			return CARPET;
		}
		List<float[]> boxes = new ArrayList<>(5);
		if (Blocks.fire.canCatchFire(world, x, y, z - 1, ForgeDirection.SOUTH)) {
			boxes.add(box(0, 0, 0, 16, 16, 1));
		}
		if (Blocks.fire.canCatchFire(world, x, y, z + 1, ForgeDirection.NORTH)) {
			boxes.add(box(0, 0, 15, 16, 16, 16));
		}
		if (Blocks.fire.canCatchFire(world, x - 1, y, z, ForgeDirection.EAST)) {
			boxes.add(box(0, 0, 0, 1, 16, 16));
		}
		if (Blocks.fire.canCatchFire(world, x + 1, y, z, ForgeDirection.WEST)) {
			boxes.add(box(15, 0, 0, 16, 16, 16));
		}
		if (Blocks.fire.canCatchFire(world, x, y + 1, z, ForgeDirection.DOWN)) {
			boxes.add(box(0, 15, 0, 16, 16, 16));
		}
		return boxes.isEmpty() ? CARPET : boxes.toArray(new float[0][]);
	}

	private static float[][] getWireBoxes(IBlockAccess world, int x, int y, int z) {
		int sides = WireConnections.get(world, x, y, z);
		int connections = Integer.bitCount(sides & 15);
		if (connections == 0) {
			return CROSS_WIRE;
		}
		List<float[]> boxes = new ArrayList<>(9);
		boxes.add(box(3, 0, 3, 13, 1, 13));
		for (int facing = 0; facing < 4; facing++) {
			//A line that ends here goes on to the other side of the block
			if ((sides & 1 << facing) != 0 || connections == 1 && (sides & 1 << (facing + 2 & 3)) != 0) {
				boxes.add(WIRE_SIDE[facing][0]);
			}
			if ((sides & 1 << facing + 4) != 0) {
				boxes.add(WIRE_UP[facing][0]);
			}
		}
		return boxes.toArray(new float[0][]);
	}

	private static float[][] getWallBoxes(BlockWall wall, IBlockAccess world, int x, int y, int z, float[] post, float[][][] arms, float[][][] tallArms) {
		int state = BlockConnections.getWall(wall, world, x, y, z);
		List<float[]> boxes = new ArrayList<>(5);
		if (BlockConnections.hasPost(state)) {
			boxes.add(post);
		}
		for (int facing = 0; facing < 4; facing++) {
			if (BlockConnections.hasArm(state, facing)) {
				boxes.add((BlockConnections.hasTallArm(state, facing) ? tallArms : arms)[facing][0]);
			}
		}
		return boxes.toArray(new float[0][]);
	}

	private static float[][] getPaneBoxes(BlockPane pane, IBlockAccess world, int x, int y, int z) {
		List<float[]> boxes = new ArrayList<>(4);
		for (int facing = 0; facing < 4; facing++) {
			ForgeDirection direction = HorizontalFacing.getDirection(facing);
			if (pane.canPaneConnectTo(world, x + direction.offsetX, y, z + direction.offsetZ, direction)) {
				boxes.add(PANE_ARM[facing][0]);
			}
		}
		if (boxes.isEmpty()) {
			return ConfigMixins.thinPanes ? PANE_POST : null;
		}
		return boxes.toArray(new float[0][]);
	}

	private static float[][] getMultifaceBoxes(IBlockAccess world, int x, int y, int z) {
		int sides = world.getTileEntity(x, y, z) instanceof TileEntityGlowLichen lichen ? lichen.getSideMap() : 0;
		if (sides == 0) {
			return null;
		}
		float[][] boxes = new float[Integer.bitCount(sides)][];
		int i = 0;
		for (int side = 0; side < SIDES.length; side++) {
			if ((sides & 1 << side) != 0) {
				boxes[i++] = SIDES[side];
			}
		}
		return boxes;
	}


	private static AxisAlignedBB getBox(float[] box, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x + box[0] / 16.0D, y + box[1] / 16.0D, z + box[2] / 16.0D, x + box[3] / 16.0D, y + box[4] / 16.0D, z + box[5] / 16.0D);
	}

	/**
	 * @return false if the block has the shape of 1.7.10
	 */
	public static boolean addCollisionBoxes(IBlockShape shape, World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list) {
		float[][] boxes = shape.getBoxes(world, x, y, z);
		if (boxes == null) {
			return false;
		}
		for (float[] box : boxes) {
			AxisAlignedBB bounds = getBox(box, x, y, z);
			if (mask.intersectsWith(bounds)) {
				list.add(bounds);
			}
		}
		return true;
	}

	/**
	 * Changes the side that is hit to the one of the interaction boxes if they are in front.
	 */
	public static MovingObjectPosition changeSide(MovingObjectPosition hit, float[][] interactionBoxes, Vec3 start, Vec3 end) {
		if (hit != null) {
			MovingObjectPosition interaction = rayTrace(interactionBoxes, hit.blockX, hit.blockY, hit.blockZ, start, end);
			if (interaction != null && interaction.hitVec.squareDistanceTo(start) < hit.hitVec.squareDistanceTo(start)) {
				hit.sideHit = interaction.sideHit;
			}
		}
		return hit;
	}

	/**
	 * @return The box that is hit first, or null
	 */
	public static MovingObjectPosition rayTrace(float[][] boxes, int x, int y, int z, Vec3 start, Vec3 end) {
		MovingObjectPosition closest = null;
		double closestDistance = 0;
		for (float[] box : boxes) {
			MovingObjectPosition hit = getBox(box, x, y, z).calculateIntercept(start, end);
			if (hit != null) {
				double distance = hit.hitVec.squareDistanceTo(start);
				if (closest == null || distance < closestDistance) {
					closest = new MovingObjectPosition(x, y, z, hit.sideHit, hit.hitVec);
					closestDistance = distance;
				}
			}
		}
		return closest;
	}

	/**
	 * For blocks that already are made of several boxes in 1.7.10, but only when something collides with them.
	 */
	private static final class CollisionOutline implements IBlockShape {

		private final Block block;

		private CollisionOutline(Block block) {
			this.block = block;
		}

		@Override
		public float[][] getBoxes(IBlockAccess access, int x, int y, int z) {
			if (!(access instanceof World world)) {
				return null;
			}
			List<AxisAlignedBB> list = new ArrayList<>();
			block.addCollisionBoxesToList(world, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1), list, null);
			float[][] boxes = new float[list.size()][];
			for (int i = 0; i < boxes.length; i++) {
				AxisAlignedBB box = list.get(i);
				boxes[i] = box(clamp(box.minX - x), clamp(box.minY - y), clamp(box.minZ - z), clamp(box.maxX - x), clamp(box.maxY - y), clamp(box.maxZ - z));
			}
			return boxes.length == 0 ? null : boxes;
		}

		private static float clamp(double position) {
			return (float) Math.max(0, Math.min(1, position)) * 16;
		}
	}
}
