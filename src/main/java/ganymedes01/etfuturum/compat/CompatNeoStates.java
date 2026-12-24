package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Neo States keeps water in the same place as a block. It is only used by reflection, so it isn't needed to compile the mod. If something
 * has changed there, our blocks just don't hold water.
 */
final class CompatNeoStates {

	private static final String API = "com.akashic.neostates.api.NeoStates";
	private static final String HOLDER_FLAG = "com.akashic.neostates.water.HolderFlag";
	private static final byte MAY_HOLD_WATER = 2;

	private static final MethodHandle IS_WATER_AT = find("isWaterAt", MethodType.methodType(boolean.class, IBlockAccess.class, int.class, int.class, int.class));
	private static final MethodHandle CAN_HOLD_WATER = find("canHoldWater", MethodType.methodType(boolean.class, Block.class));
	private static final MethodHandle SET_WATERLOGGED = find("setWaterlogged", MethodType.methodType(boolean.class, World.class, int.class, int.class, int.class, boolean.class));

	private CompatNeoStates() {
	}

	private static MethodHandle find(String name, MethodType type) {
		try {
			return MethodHandles.publicLookup().findStatic(Class.forName(API), name, type);
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("Could not find " + name + " of Neo States, blocks can't be filled with water: " + e);
			return null;
		}
	}

	static void init() {
		MethodHandle register;
		try {
			register = MethodHandles.publicLookup().findStatic(Class.forName(API), "registerWaterHolder", MethodType.methodType(boolean.class, Block.class, int[].class));
		} catch (ReflectiveOperationException | LinkageError e) {
			initWithoutRegistry();
			return;
		}
		CompatWater.forEachWaterloggable(block -> {
			try {
				boolean registered = (boolean) register.invokeExact(block, CompatWater.getClosedFaces(block));
			} catch (Throwable t) {
				throw new IllegalStateException(t);
			}
		});
	}

	/**
	 * Before version 5 of its API, Neo States only decides by the class of a block if it can hold water, and remembers the answer in the
	 * block. So the answer is set before it is asked for the first time.
	 */
	private static void initWithoutRegistry() {
		MethodHandle setHolder;
		try {
			setHolder = MethodHandles.publicLookup().findVirtual(Class.forName(HOLDER_FLAG), "neostates$holder", MethodType.methodType(void.class, byte.class))
					.asType(MethodType.methodType(void.class, Object.class, byte.class));
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("Could not tell Neo States which blocks can be filled with water: " + e);
			return;
		}
		CompatWater.forEachWaterloggable(block -> {
			try {
				setHolder.invokeExact((Object) block, MAY_HOLD_WATER);
			} catch (Throwable t) {
				throw new IllegalStateException(t);
			}
		});
	}

	/**
	 * @return False if it is turned off in the config of Neo States
	 */
	static boolean isWaterloggingEnabled() {
		return IS_WATER_AT != null && canHoldWater(Blocks.oak_stairs);
	}

	private static boolean canHoldWater(Block block) {
		if (CAN_HOLD_WATER == null) {
			return false;
		}
		try {
			return (boolean) CAN_HOLD_WATER.invokeExact(block);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}

	static boolean isWaterAt(IBlockAccess world, int x, int y, int z) {
		if (IS_WATER_AT == null) {
			return false;
		}
		try {
			return (boolean) IS_WATER_AT.invokeExact(world, x, y, z);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}

	/**
	 * @return If anything has changed
	 */
	static boolean setWater(World world, int x, int y, int z, boolean water) {
		if (SET_WATERLOGGED == null) {
			return false;
		}
		try {
			return (boolean) SET_WATERLOGGED.invokeExact(world, x, y, z, water);
		} catch (Throwable t) {
			throw new IllegalStateException(t);
		}
	}
}
