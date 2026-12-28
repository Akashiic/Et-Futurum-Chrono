package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.BlockSupport;
import ganymedes01.etfuturum.shapes.WallAttachment;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import static net.minecraftforge.common.util.ForgeDirection.getOrientation;

/**
 * A flat block that can be on several sides of the same position. The sides are saved in a {@link TileEntityGlowLichen}.
 */
public abstract class BlockMultiface extends BlockContainer {
    protected BlockMultiface(Material material, String name) {
        super(material);
        this.setCreativeTab(EtFuturum.creativeTabBlocks)
                .setBlockTextureName(name)
                .setBlockName(Utils.getUnlocalisedName(name));
    }

    @Override
    public boolean isOpaqueCube()
    {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock()
    {
        return false;
    }

    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side)
    {
        return true;
    }

    @Override
    public int getRenderType()
    {
        return RenderIDs.GLOW_LICHEN;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta)
    {
        return this.blockIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon(getTextureName());
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityGlowLichen();
    }
    

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side)
    {
        return isDirectionSolid(world, x, y, z, ForgeDirection.getOrientation(ForgeDirection.OPPOSITES[side])) || WallAttachment.canAttachAnywhere(this, world, x, y, z);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityGlowLichen glowLichen) {
            int sidePlaced = world.getBlockMetadata(x, y, z);
            int sideBit = 1 << sidePlaced;
            glowLichen.setSideMap(glowLichen.getSideMap() | sideBit);
        }
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata) {
        return ForgeDirection.OPPOSITES[side];
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z)
    {
        return null;
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 startVec, Vec3 endVec)
    {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityGlowLichen)) {
            return super.collisionRayTrace(world, x, y, z, startVec, endVec);
        }

        int sideGrowth = ((TileEntityGlowLichen) te).getSideMap(); // Get bitmask for which sides exist

        MovingObjectPosition closestHit = null;
        double closestDistance = Double.MAX_VALUE;

        // Define small bounding boxes for each possible face
        AxisAlignedBB[] boxes = new AxisAlignedBB[6];
        if ((sideGrowth & (1)) != 0) boxes[0] = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 0.0625, z + 1); // Down
        if ((sideGrowth & (1 << 1)) != 0) boxes[1] = AxisAlignedBB.getBoundingBox(x, y + 0.9375, z, x + 1, y + 1, z + 1); // Up
        if ((sideGrowth & (1 << 2)) != 0) boxes[2] = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 0.0625); // North
        if ((sideGrowth & (1 << 3)) != 0) boxes[3] = AxisAlignedBB.getBoundingBox(x, y, z + 0.9375, x + 1, y + 1, z + 1); // South
        if ((sideGrowth & (1 << 4)) != 0) boxes[4] = AxisAlignedBB.getBoundingBox(x, y, z, x + 0.0625, y + 1, z + 1); // West
        if ((sideGrowth & (1 << 5)) != 0) boxes[5] = AxisAlignedBB.getBoundingBox(x + 0.9375, y, z, x + 1, y + 1, z + 1); // East

        for (AxisAlignedBB box : boxes) {
            if (box != null) {
                MovingObjectPosition hit = box.calculateIntercept(startVec, endVec);
                if (hit != null) {
                    double distance = hit.hitVec.squareDistanceTo(startVec);
                    if (distance < closestDistance) {
                        closestDistance = distance;
                        closestHit = hit;
                    }
                }
            }
        }
        if (closestHit!= null)
        {
            closestHit.blockX = x;
            closestHit.blockY = y;
            closestHit.blockZ = z;
        }
        return closestHit;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
    {
        if (!world.isRemote) {
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TileEntityGlowLichen teLichen)
            {
                int sideMap = teLichen.getSideMap();
                for (int i = 0; i < ForgeDirection.VALID_DIRECTIONS.length; i ++)
                {
                    if ((sideMap & (1 << i)) != 0)
                    {
                        if (!isDirectionSolid(world, x, y, z, getOrientation(i)))
                        {
                            teLichen.setSideMap((sideMap &= ~(1 << i)));
                        }
                    }
                }
            }
        }
    }

    protected static boolean isDirectionSolid(World world, int x, int y, int z, ForgeDirection direction)
    {
        return switch (direction) {
            case DOWN -> BlockSupport.canHoldVines(world, x, y - 1, z, ForgeDirection.UP);
            case UP -> BlockSupport.canHoldVines(world, x, y + 1, z, ForgeDirection.DOWN);
            case NORTH -> BlockSupport.canHoldVines(world, x, y, z - 1, ForgeDirection.SOUTH);
            case SOUTH -> BlockSupport.canHoldVines(world, x, y, z + 1, ForgeDirection.NORTH);
            case WEST -> BlockSupport.canHoldVines(world, x - 1, y, z, ForgeDirection.EAST);
            case EAST -> BlockSupport.canHoldVines(world, x + 1, y, z, ForgeDirection.WEST);
            default -> false;
        };
    }
}
