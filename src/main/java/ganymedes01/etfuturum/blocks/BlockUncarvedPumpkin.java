package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The pumpkin of newer versions. The one 1.7.10 calls a pumpkin already has a face, and became the carved pumpkin.
 */
public class BlockUncarvedPumpkin extends BaseColumnBlock {

	public BlockUncarvedPumpkin() {
		super(Material.gourd, "pumpkin", "pumpkin_side", "pumpkin_top", "pumpkin_top");
		setStepSound(soundTypeWood);
		setHardness(1.0F);
		setHarvestLevel("axe", 0);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		ItemStack held = player.getCurrentEquippedItem();
		if (held == null || !(held.getItem() instanceof ItemShears)) {
			return false;
		}
		if (!world.isRemote) {
			//The face goes on the side that was clicked, or towards the player if it was the top or the bottom
			int facing = switch (side) {
				case 2 -> 2;
				case 3 -> 0;
				case 4 -> 1;
				case 5 -> 3;
				default -> MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 2.5D) & 3;
			};
			world.setBlock(x, y, z, Blocks.pumpkin, facing, 3);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.pumpkin.carve", 1.0F, 1.0F);
			dropBlockAsItem(world, x, y, z, new ItemStack(Items.pumpkin_seeds, 4));
			held.damageItem(1, player);
			VibrationManager.emit(world, VibrationEvent.SHEAR, x, y, z, player, null);
		}
		return true;
	}
}
