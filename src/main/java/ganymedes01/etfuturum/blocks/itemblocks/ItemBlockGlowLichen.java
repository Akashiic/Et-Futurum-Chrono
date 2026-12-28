package ganymedes01.etfuturum.blocks.itemblocks;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.shapes.WallAttachment;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockGlowLichen extends ItemBlock 
{
    public ItemBlockGlowLichen(Block block) {
        super(block);
    }
    
    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata) 
    {
        Block existingBlock = world.getBlock(x, y, z);

        if (existingBlock == field_150939_a) 
        {
            TileEntity tileEntity = world.getTileEntity(x, y, z);
            if (tileEntity instanceof TileEntityGlowLichen glowLichen) 
            {
                int sideBit = ConfigFunctions.enableModernBlockPlacement ? WallAttachment.getFreeSide(field_150939_a, glowLichen.getSideMap(), world, x, y, z, player) : 1 << ForgeDirection.OPPOSITES[side];
                if (sideBit == 0)
                {
                    return false;
                }
                if ((glowLichen.getSideMap() & sideBit) != 0)
                {
                    return false;
                }
                glowLichen.setSideMap(glowLichen.getSideMap() | sideBit);
            }
            return true;
        }
        
        if (ConfigFunctions.enableModernBlockPlacement)
        {
            metadata = WallAttachment.getMetadata(field_150939_a, world, x, y, z, side, metadata, player);
        }

        if (!world.setBlock(x, y, z, field_150939_a, metadata, 3)) 
        {
            return false;
        }

        if (world.getBlock(x, y, z) == field_150939_a) 
        {
            field_150939_a.onBlockPlacedBy(world, x, y, z, player, stack);
            field_150939_a.onPostBlockPlaced(world, x, y, z, metadata);
        }

        return true;
    }
}
