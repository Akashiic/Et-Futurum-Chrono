package ganymedes01.etfuturum.world.generate.structure;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.core.utils.structurenbt.BlockStateContainer;
import ganymedes01.etfuturum.core.utils.structurenbt.EFRBlockStateConverter;
import ganymedes01.etfuturum.core.utils.structurenbt.NBTStructure;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WorldGenShipwreck extends WorldGenerator {

    public static final String SHIPWRECK_SUPPLY = "shipwreck_supply";
    public static final String SHIPWRECK_TREASURE = "shipwreck_treasure";
    public static final String SHIPWRECK_MAP = "shipwreck_map";

    private static final String[] VARIANTS = {
        "rightsideup_backhalf", "rightsideup_backhalf_degraded",
        "rightsideup_fronthalf", "rightsideup_fronthalf_degraded",
        "rightsideup_full", "rightsideup_full_degraded",
        "sideways_backhalf", "sideways_backhalf_degraded",
        "sideways_fronthalf", "sideways_fronthalf_degraded",
        "sideways_full", "sideways_full_degraded",
        "upsidedown_backhalf", "upsidedown_backhalf_degraded",
        "upsidedown_fronthalf", "upsidedown_fronthalf_degraded",
        "upsidedown_full", "upsidedown_full_degraded",
        "with_mast", "with_mast_degraded"
    };

    private final List<ShipwreckStructure> structures = new ArrayList<>();

    public WorldGenShipwreck() {
        for (String variant : VARIANTS) {
            structures.add(new ShipwreckStructure("/data/structure/shipwreck/" + variant + ".nbt"));
        }
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        ShipwreckStructure structure = structures.get(rand.nextInt(structures.size()));
        ForgeDirection dir = ForgeDirection.getOrientation(rand.nextInt(4) + 2);

        // The ship stays inside of the four chunks around the place, so that it does not generate more of them
        BlockPos size = structure.getSize(dir);
        x = Math.min(x, (x - 8 & ~15) + 32 - size.getX());
        z = Math.min(z, (z - 8 & ~15) + 32 - size.getZ());

        // The mean height of the seabed below the whole ship, like in newer versions
        int sum = 0;
        for (int i = 0; i < size.getX(); i++) {
            for (int k = 0; k < size.getZ(); k++) {
                sum += getSeafloor(world, x + i, z + k);
            }
        }
        int placeY = sum / (size.getX() * size.getZ());
        // Ensure we're not clipping into bedrock
        if (placeY < 5) return false;

        structure.placeStructure(world, rand, x, placeY, z, dir);
        return true;
    }

    /**
     * @return The height above the highest block that is not water or ice
     */
    private static int getSeafloor(World world, int x, int z) {
        int y = world.getTopSolidOrLiquidBlock(x, z);
        while (y > 1 && isWaterOrIce(world.getBlock(x, y - 1, z).getMaterial())) {
            y--;
        }
        return y;
    }

    private static boolean isWaterOrIce(Material material) {
        return material == Material.water || material == Material.ice || material == Material.packedIce;
    }

    private static class ShipwreckStructure extends NBTStructure {

        public ShipwreckStructure(String loc) {
            super(loc, EFRBlockStateConverter.INSTANCE);
        }

        @Override
        protected void setBlockState(World world, Random rand, int x, int y, int z, BlockStateContainer state, float integrity) {
            Block block = state.getBlock();
            // MalisisDoors replaces vanilla doors and trapdoors with tile entity blocks. Reading the empty NBT into them
            // wipes their descriptor, which removes collision and selection, so place them without touching the tile entity.
            if (block instanceof BlockTrapDoor || block instanceof BlockDoor) {
                boolean wasWater = isWaterSource(world, x, y, z);
                world.setBlock(x, y, z, block, state.getMeta(), 2);
                fillWaterIfNeeded(world, x, y, z, wasWater);
                return;
            }
            super.setBlockState(world, rand, x, y, z, state, integrity);
        }

        @Override
        protected void onInventoryFilled(Random rand, IInventory inventory, ChestGenHooks loot) {
            if (loot != ChestGenHooks.getInfo(SHIPWRECK_MAP) || !ConfigBlocksItems.enableExplorationMaps || !ExplorationMaps.hasLocator()) {
                return;
            }
            // The first free slot after a random one
            int slot = rand.nextInt(inventory.getSizeInventory());
            for (int i = 0; i < inventory.getSizeInventory() && inventory.getStackInSlot(slot) != null; i++) {
                slot = (slot + 1) % inventory.getSizeInventory();
            }
            inventory.setInventorySlotContents(slot, ExplorationMaps.create("buried_treasure_map", "#minecraft:on_treasure_maps", "red_x", 1, 50, false, null));
        }

        // Structure blocks are placed directly above chests and contain the loot table identifier
        @Override
        public BlockStateContainer setStructureBlockAction(BlockPos pos, BlockStateContainer below, String data, ForgeDirection dir) {
            if (below == null) return null;
            ChestGenHooks hooks = null;
            switch (data) {
                case "supply_chest":
                    hooks = ChestGenHooks.getInfo(SHIPWRECK_SUPPLY);
                    break;
                case "treasure_chest":
                    hooks = ChestGenHooks.getInfo(SHIPWRECK_TREASURE);
                    break;
                case "map_chest":
                    hooks = ChestGenHooks.getInfo(SHIPWRECK_MAP);
                    break;
            }
            if (hooks != null) {
                below.setLootTable(hooks);
            }
            return null; // structure block itself should not be placed
        }
    }
}
