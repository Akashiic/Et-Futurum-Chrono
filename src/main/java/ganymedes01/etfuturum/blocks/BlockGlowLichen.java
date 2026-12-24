package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Random;

import static net.minecraftforge.common.util.ForgeDirection.getOrientation;

public class BlockGlowLichen extends BlockMultiface implements IShearable, IGrowable {
    public BlockGlowLichen() {
        super(Material.vine, "glow_lichen");
        this.lightValue = 7;
        Utils.setBlockSound(this, ModSounds.soundGlowLichen);
        this.setHardness(0.2F);
    }

    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        if (player != null && isHoldingShears(player.getHeldItem())) {
            return 0.1F / this.getBlockHardness(world, x, y, z); // Must divide by base hardness
        }
        return super.getPlayerRelativeBlockHardness(player, world, x, y, z);
    }

    private boolean isHoldingShears(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        Item item = itemStack.getItem();
        if (item == Items.shears) {
            return true;
        }
        return item instanceof ItemShears;
    }

    @Override
    public String getHarvestTool(int metadata) {
        return "shears";
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune)
    {
        return null;
    }

    @Override
    public String getItemIconName() {
        return "glow_lichen";
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune)
    {
        ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
        ret.add(new ItemStack(ModBlocks.GLOW_LICHEN.getItem()));
        return ret;
    }

    /**
     * MCP name: {@code canFertilize}
     */
    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean unused) 
    {
        return !findValidSpots(world, x, y, z).isEmpty();
    }

    /**
     * MCP name: {@code shouldFertilize}
     */
    @Override
    public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
        return true;
    }

    /**
     * MCP name: {@code fertilize}
     */
    @Override
    public void func_149853_b(World world, Random rand, int x, int y, int z) {
        ArrayList<Pair<BlockPos, ForgeDirection>> validSpots = findValidSpots(world, x, y, z);
        if (!validSpots.isEmpty())
        {
            Pair<BlockPos, ForgeDirection> chosenSpot = validSpots.get(rand.nextInt(validSpots.size()));
            if (world.getBlock(chosenSpot.getLeft().getX(), chosenSpot.getLeft().getY(), chosenSpot.getLeft().getZ()) instanceof BlockGlowLichen)
            {
                if (world.getTileEntity(chosenSpot.getLeft().getX(), chosenSpot.getLeft().getY(), chosenSpot.getLeft().getZ()) instanceof TileEntityGlowLichen teToGrowOn)
                {
                    teToGrowOn.setSideMap(teToGrowOn.getSideMap() | (1 << chosenSpot.getRight().ordinal()));
                }
            }
            else
            {
                world.setBlock(chosenSpot.getLeft().getX(), chosenSpot.getLeft().getY(), chosenSpot.getLeft().getZ(), ModBlocks.GLOW_LICHEN.get());
                if (world.getTileEntity(chosenSpot.getLeft().getX(), chosenSpot.getLeft().getY(), chosenSpot.getLeft().getZ()) instanceof TileEntityGlowLichen teToMake)
                {
                    teToMake.setSideMap((1 << chosenSpot.getRight().ordinal()));
                }
            }
        }
    }

    private ArrayList<Pair<BlockPos, ForgeDirection>> findValidSpots(World world, int x, int y, int z)
    {
        ArrayList<Pair<BlockPos, ForgeDirection>> validSpots = new ArrayList<>();
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityGlowLichen glowLichen))
        {
            return validSpots;
        }
        int sideMap = glowLichen.getSideMap();
        for (int i = 0; i < ForgeDirection.values().length; i++) {
            if ((sideMap & (1 << i)) != 0)
            {
                // directions that aren't valid are the current side and the opposite
                int validMap = TileEntityGlowLichen.fullSideMap & ~((1 << i) | (1 << ForgeDirection.OPPOSITES[i]));
                for (int j = 0; j < ForgeDirection.values().length; j++)
                {
                    if ((validMap & (1 << j)) != 0)
                    {
                        BlockPos loc = new BlockPos(x, y, z);
                        loc = loc.offset(ForgeDirection.getOrientation(j));
                        if (world.isAirBlock(loc.getX(), loc.getY(), loc.getZ()))
                        {
                            if (isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(i)))
                            {
                                validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(i)));
                            }
                            else
                            {
                                loc = loc.offset(ForgeDirection.getOrientation(i));
                                if (world.isAirBlock(loc.getX(), loc.getY(), loc.getZ()) && isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])))
                                {
                                    validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])));
                                }
                                else if (world.getBlock(loc.getX(), loc.getY(), loc.getZ()) instanceof BlockGlowLichen && isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])))
                                {
                                    if (world.getTileEntity(loc.getX(), loc.getY(), loc.getZ()) instanceof TileEntityGlowLichen offsetTE)
                                    {
                                        int offsetSideMap = offsetTE.getSideMap();
                                        if ((offsetSideMap & (1 << ForgeDirection.OPPOSITES[j])) == 0)
                                        {
                                            validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])));
                                        }
                                    }
                                }
                            }
                        }
                        else if (world.getBlock(loc.getX(), loc.getY(), loc.getZ()) instanceof BlockGlowLichen)
                        {
                            if (isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(i)))
                            {
                                if (world.getTileEntity(loc.getX(), loc.getY(), loc.getZ()) instanceof TileEntityGlowLichen offsetTE)
                                {
                                    int offsetSideMap = offsetTE.getSideMap();
                                    if ((offsetSideMap & (1 << i)) == 0) {
                                        validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(i)));
                                    }
                                }
                            }
                            else
                            {
                                loc = loc.offset(ForgeDirection.getOrientation(i));
                                if (world.isAirBlock(loc.getX(), loc.getY(), loc.getZ()) && isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])))
                                {
                                    validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])));
                                }
                                else if (world.getBlock(loc.getX(), loc.getY(), loc.getZ()) instanceof BlockGlowLichen && isDirectionSolid(world, loc.getX(), loc.getY(), loc.getZ(), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])))
                                {
                                    if (world.getTileEntity(loc.getX(), loc.getY(), loc.getZ()) instanceof TileEntityGlowLichen offsetTE)
                                    {
                                        int offsetSideMap = offsetTE.getSideMap();
                                        if ((offsetSideMap & (1 << ForgeDirection.OPPOSITES[j])) == 0)
                                        {
                                            validSpots.add(Pair.of(new BlockPos(loc.getX(), loc.getY(), loc.getZ()), ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[j])));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else
            {
                int cardinalDirMap = sideMap & ~(1 << ForgeDirection.OPPOSITES[i]);
                if (isDirectionSolid(world, x, y, z, ForgeDirection.getOrientation(i)))
                {
                    for (int k = 0; k < ForgeDirection.values().length; k++)
                    {
                        if ((cardinalDirMap & (1 << k)) != 0)
                        {
                            validSpots.add(Pair.of(new BlockPos(x, y, z), ForgeDirection.getOrientation(i)));
                            break;
                        }
                    }
                }
            }
        }
        return validSpots;
    }
}