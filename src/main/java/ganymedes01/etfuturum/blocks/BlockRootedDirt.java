package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemHoe;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockRootedDirt extends BaseBlock {

	public BlockRootedDirt() {
		super(Material.ground);
		setNames("rooted_dirt");
		setBlockSound(ModSounds.soundRootedDirt);
		setHardness(0.5F);
		setHarvestLevel("shovel", 0);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		if (!ConfigFunctions.enableModernToolUse && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() instanceof ItemHoe) {
			world.setBlock(x, y, z, Blocks.dirt);
			if (!world.isRemote && ModBlocks.HANGING_ROOTS.isEnabled()) {
				ForgeDirection direction = ForgeDirection.getOrientation(side);
				dropBlockAsItem(world, x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, ModBlocks.HANGING_ROOTS.newItemStack());
			}
			world.playSoundEffect(x + 0.5F, y + 0.5F, z + 0.5F, Blocks.dirt.stepSound.getStepResourcePath(), 1.0F, 0.8F);
			player.getCurrentEquippedItem().damageItem(1, player);
			return true;
		}
		return false;
	}

	@Override
	public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plant) {
		return Blocks.dirt.canSustainPlant(world, x, y, z, direction, plant);
	}
}
