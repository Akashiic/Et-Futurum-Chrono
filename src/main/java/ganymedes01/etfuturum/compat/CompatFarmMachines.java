package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Map;

/**
 * Lets the planters, harvesters and farms of MineFactory Reloaded and Forestry work with our plants, which they only do with
 * the plants they know. Uses their classes by name, as there is no message for all of it.
 */
class CompatFarmMachines {

	private static final String MFR = "powercrystals.minefactoryreloaded.";
	private static final int RIPE = 7;
	private static final int RIPE_PITCHER = 4;

	static void registerMineFactoryReloaded() {
		try {
			Class<?> registry = Class.forName(MFR + "MFRRegistry");
			for (ModBlocks log : new ModBlocks[]{ModBlocks.CRIMSON_STEM, ModBlocks.WARPED_STEM, ModBlocks.MANGROVE_LOG, ModBlocks.CHERRY_LOG, ModBlocks.PALE_OAK_LOG, ModBlocks.POPLAR_LOG}) {
				register(registry, "Harvestable", log, "harvestables.HarvestableWood");
			}
			register(registry, "Harvestable", ModBlocks.MANGROVE_ROOTS, "harvestables.HarvestableWood"); //The trunk starts above them
			for (ModBlocks leaves : new ModBlocks[]{ModBlocks.LEAVES, ModBlocks.AZALEA_LEAVES, ModBlocks.POPLAR_LEAVES}) {
				register(registry, "Harvestable", leaves, "harvestables.HarvestableTreeLeaves");
			}
			register(registry, "Harvestable", ModBlocks.BEETROOTS, "harvestables.HarvestableCropPlant", RIPE);
			register(registry, "Harvestable", ModBlocks.PITCHER_CROP, "harvestables.HarvestableCropPlant", RIPE_PITCHER);
			register(registry, "Harvestable", ModBlocks.TORCHFLOWER, "harvestables.HarvestableStandard");
			register(registry, "Harvestable", ModBlocks.PUMPKIN, "harvestables.HarvestableGourd");
			register(registry, "Harvestable", ModBlocks.BAMBOO, "harvestables.HarvestableStandard", getConstant(MFR + "api.HarvestType", "LeaveBottom"));

			register(registry, "Plantable", ModBlocks.SAPLING, "plantables.PlantableSapling");
			register(registry, "Plantable", ModBlocks.AZALEA, "plantables.PlantableSapling");
			registerSeeds(registry, ModItems.BEETROOT_SEEDS, ModBlocks.BEETROOTS, "plantables.PlantableCropPlant");
			registerSeeds(registry, ModItems.TORCHFLOWER_SEEDS, ModBlocks.TORCHFLOWER_CROP, "plantables.PlantableCropPlant");
			registerSeeds(registry, ModItems.PITCHER_POD, ModBlocks.PITCHER_CROP, "plantables.PlantableCropPlant");
			registerSeeds(registry, ModItems.BAMBOO, ModBlocks.BAMBOO_SAPLING, "plantables.PlantableStandard");

			for (ModBlocks plant : new ModBlocks[]{ModBlocks.SAPLING, ModBlocks.AZALEA, ModBlocks.BEETROOTS, ModBlocks.TORCHFLOWER_CROP, ModBlocks.PITCHER_CROP, ModBlocks.SWEET_BERRY_BUSH,
					ModBlocks.BAMBOO_SAPLING, ModBlocks.BAMBOO}) {
				register(registry, "Fertilizable", plant, "fertilizables.FertilizableIGrowable");
			}
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("MineFactory Reloaded can't be told about our plants: " + e);
		}
	}

	private static void register(Class<?> registry, String kind, ModBlocks plant, String type, Object... settings) throws ReflectiveOperationException {
		if (plant.isEnabled()) {
			Object[] arguments = new Object[settings.length + 1];
			arguments[0] = plant.get();
			System.arraycopy(settings, 0, arguments, 1, settings.length);
			add(registry, kind, create(MFR + "farmables." + type, arguments));
		}
	}

	private static void registerSeeds(Class<?> registry, ModItems seeds, ModBlocks plant, String type) throws ReflectiveOperationException {
		if (seeds.isEnabled() && plant.isEnabled()) {
			add(registry, "Plantable", create(MFR + "farmables." + type, seeds.get(), plant.get()));
		}
	}

	private static void add(Class<?> registry, String kind, Object entry) throws ReflectiveOperationException {
		registry.getMethod("register" + kind, Class.forName(MFR + "api.IFactory" + kind)).invoke(null, entry);
	}

	static void registerForestry() {
		try {
			Map<?, ?> farms = (Map<?, ?>) Class.forName("forestry.api.farming.Farmables").getField("farmables").get(null);
			//No mangroves: the farms only cut a tree whose trunk starts at the ground
			for (int type = 1; type <= BlockModernSapling.POPLAR; type++) {
				addSapling(farms, ModBlocks.SAPLING, type);
			}
			addSapling(farms, ModBlocks.AZALEA, 0);
			addSapling(farms, ModBlocks.AZALEA, 1);
			if (ModBlocks.BEETROOTS.isEnabled()) {
				addFarmable(farms, "farmVegetables", "FarmableGenericCrop", ModItems.BEETROOT_SEEDS.newItemStack(), ModBlocks.BEETROOTS.get(), RIPE,
						new ItemStack[]{ModItems.BEETROOT_SEEDS.newItemStack(), ModItems.BEETROOT.newItemStack()});
			}
			if (ModBlocks.PUMPKIN.isEnabled()) {
				addFarmable(farms, "farmGourd", "FarmableGourd", new ItemStack(Items.pumpkin_seeds), new ItemStack(Blocks.pumpkin_stem), ModBlocks.PUMPKIN.newItemStack());
			}
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("Forestry can't be told about our plants: " + e);
		}
	}

	private static void addSapling(Map<?, ?> farms, ModBlocks sapling, int type) throws ReflectiveOperationException {
		if (sapling.isEnabled()) {
			addFarmable(farms, "farmArboreal", "FarmableGenericSapling", sapling.get(), type, new ItemStack[]{sapling.newItemStack(1, type)});
		}
	}

	@SuppressWarnings("unchecked")
	private static void addFarmable(Map<?, ?> farms, String farm, String type, Object... arguments) throws ReflectiveOperationException {
		Collection<Object> plants = (Collection<Object>) farms.get(farm);
		if (plants != null) {
			plants.add(create("forestry.farming.logic." + type, arguments));
		}
	}

	private static Object getConstant(String type, String name) throws ReflectiveOperationException {
		return Class.forName(type).getField(name).get(null);
	}

	/**
	 * With the first constructor that takes these arguments.
	 */
	private static Object create(String type, Object... arguments) throws ReflectiveOperationException {
		for (Constructor<?> constructor : Class.forName(type).getConstructors()) {
			if (accepts(constructor.getParameterTypes(), arguments)) {
				try {
					return constructor.newInstance(arguments);
				} catch (InvocationTargetException e) {
					throw new ReflectiveOperationException(type, e.getCause());
				}
			}
		}
		throw new NoSuchMethodException(type);
	}

	private static boolean accepts(Class<?>[] parameters, Object[] arguments) {
		if (parameters.length != arguments.length) {
			return false;
		}
		for (int i = 0; i < parameters.length; i++) {
			if (!parameters[i].isInstance(arguments[i]) && !(parameters[i] == int.class && arguments[i] instanceof Integer)) {
				return false;
			}
		}
		return true;
	}

}
