package ganymedes01.etfuturum.mixins.early.itemframes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(BlockRedstoneComparator.class)
public class MixinBlockRedstoneComparator {

	/**
	 * The frame is on the other side of the block that the comparator looks at.
	 */
	@ModifyReturnValue(method = "getInputStrength", at = @At("RETURN"))
	private int measureItemFrame(int input, World world, int x, int y, int z, int meta) {
		int direction = BlockDirectional.getDirection(meta);
		int frameX = x + Direction.offsetX[direction] * 2;
		int frameZ = z + Direction.offsetZ[direction] * 2;
		Block block = world.getBlock(x + Direction.offsetX[direction], y, z + Direction.offsetZ[direction]);
		if (block.hasComparatorInputOverride() || !block.isNormalCube()) {
			return input;
		}
		boolean isMeasured = world.getBlock(frameX, y, frameZ).hasComparatorInputOverride();
		if (input >= 15 && !isMeasured) {
			return input;
		}
		EntityItemFrame frame = etfuturum$getFrame(world, frameX, y, frameZ, direction);
		if (frame == null) {
			return input;
		}
		int signal = frame.getDisplayedItem() == null ? 0 : ItemFrames.getRotation(frame) + 1;
		return isMeasured ? Math.max(input, signal) : signal;
	}

	@Unique
	@SuppressWarnings("unchecked")
	private static EntityItemFrame etfuturum$getFrame(World world, int x, int y, int z, int direction) {
		EntityItemFrame found = null;
		for (EntityItemFrame frame : (List<EntityItemFrame>) world.getEntitiesWithinAABB(EntityItemFrame.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (!frame.isDead && frame.hangingDirection == direction) {
				if (found != null) {
					return null;
				}
				found = frame;
			}
		}
		return found;
	}
}
