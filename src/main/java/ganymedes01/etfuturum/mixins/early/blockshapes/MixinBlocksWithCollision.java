package ganymedes01.etfuturum.mixins.early.blockshapes;

import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.shapes.BlockShapes;
import ganymedes01.etfuturum.shapes.IBlockShape;
import ganymedes01.etfuturum.shapes.IShapedBlock;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * For the blocks that have their own version of the method.
 */
@Mixin({BlockHopper.class, BlockBrewingStand.class, BlockCauldron.class, BlockEndPortalFrame.class, BlockLilyPad.class})
public class MixinBlocksWithCollision {

	@Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
	private void etfuturum$addShape(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityBoat || entity instanceof EntityNewBoat) {
			return;
		}
		IBlockShape shape = ((IShapedBlock) this).etfuturum$getCollisionShape();
		if (shape != null && BlockShapes.addCollisionBoxes(shape, world, x, y, z, mask, list)) {
			ci.cancel();
		}
	}
}
