package ganymedes01.etfuturum.mixins.early.blockshapes;

import ganymedes01.etfuturum.shapes.BlockShapes;
import ganymedes01.etfuturum.shapes.IBlockShape;
import ganymedes01.etfuturum.shapes.IShapedBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Block.class)
public class MixinBlock implements IShapedBlock {

	@Unique
	private IBlockShape etfuturum$outlineShape;
	@Unique
	private IBlockShape etfuturum$collisionShape;
	@Unique
	private float[][] etfuturum$interactionBoxes;

	@Override
	public IBlockShape etfuturum$getOutlineShape() {
		return etfuturum$outlineShape;
	}

	@Override
	public void etfuturum$setOutlineShape(IBlockShape shape) {
		etfuturum$outlineShape = shape;
	}

	@Override
	public IBlockShape etfuturum$getCollisionShape() {
		return etfuturum$collisionShape;
	}

	@Override
	public void etfuturum$setCollisionShape(IBlockShape shape) {
		etfuturum$collisionShape = shape;
	}

	@Override
	public float[][] etfuturum$getInteractionBoxes() {
		return etfuturum$interactionBoxes;
	}

	@Override
	public void etfuturum$setInteractionBoxes(float[][] boxes) {
		etfuturum$interactionBoxes = boxes;
	}

	@Inject(method = "collisionRayTrace", at = @At("HEAD"), cancellable = true)
	private void etfuturum$rayTraceShape(World world, int x, int y, int z, Vec3 start, Vec3 end, CallbackInfoReturnable<MovingObjectPosition> cir) {
		if (etfuturum$outlineShape != null) {
			float[][] boxes = etfuturum$outlineShape.getBoxes(world, x, y, z);
			if (boxes != null) {
				MovingObjectPosition hit = BlockShapes.rayTrace(boxes, x, y, z, start, end);
				cir.setReturnValue(etfuturum$interactionBoxes == null ? hit : BlockShapes.changeSide(hit, etfuturum$interactionBoxes, start, end));
			}
		}
	}

	@Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
	private void etfuturum$addShape(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity, CallbackInfo ci) {
		if (etfuturum$collisionShape != null && BlockShapes.addCollisionBoxes(etfuturum$collisionShape, world, x, y, z, mask, list)) {
			ci.cancel();
		}
	}
}
