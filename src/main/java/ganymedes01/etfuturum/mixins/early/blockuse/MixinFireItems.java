package ganymedes01.etfuturum.mixins.early.blockuse;

import net.minecraft.block.BlockPortal;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fire charges aren't used up, and flint and steel isn't damaged, where there can't be fire.
 */
@Mixin({ItemFireball.class, ItemFlintAndSteel.class})
public class MixinFireItems {

	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void keepWithoutFire(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		ForgeDirection direction = ForgeDirection.getOrientation(side);
		int fireX = x + direction.offsetX;
		int fireY = y + direction.offsetY;
		int fireZ = z + direction.offsetZ;
		if (world.getBlock(fireX, fireY, fireZ).getMaterial() != Material.air
				|| !Blocks.fire.canPlaceBlockAt(world, fireX, fireY, fireZ) && !etfuturum$isInFrame(world, fireX, fireY, fireZ)) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * Portals can be lit at all sides of their frame.
	 */
	@Unique
	private static boolean etfuturum$isInFrame(World world, int x, int y, int z) {
		return new BlockPortal.Size(world, x, y, z, 1).func_150860_b() || new BlockPortal.Size(world, x, y, z, 2).func_150860_b();
	}
}
