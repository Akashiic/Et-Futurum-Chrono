package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;

/**
 * Item frames can be on floors and ceilings as well, for which the game has no hanging direction.
 */
public final class ItemFrames {

	/** Hanging direction of a frame on the floor. */
	public static final int UP = 4;
	/** Hanging direction of a frame on the ceiling. */
	public static final int DOWN = 5;
	public static final int ROTATIONS = 8;

	private static final int ROTATION_DATA = 3;
	private static final double DROP_DISTANCE = 0.15D;

	private ItemFrames() {
	}

	/**
	 * What renderers of the client are told, on the frame itself because servers have their own frames.
	 */
	public interface Rendered {

		/**
		 * @param rotation  In quarter turns, or -1 for the one it has
		 * @param direction The one it has while it is drawn as one on a wall, or -1
		 */
		void etfuturum$setRendered(int rotation, int direction);

		int etfuturum$getRenderedDirection();
	}

	public static boolean isVertical(EntityHanging entity) {
		return entity.hangingDirection >= UP;
	}

	public static int getOffsetX(EntityHanging entity) {
		return isVertical(entity) ? 0 : Direction.offsetX[entity.hangingDirection];
	}

	public static int getOffsetY(EntityHanging entity) {
		return entity.hangingDirection == UP ? 1 : entity.hangingDirection == DOWN ? -1 : 0;
	}

	public static int getOffsetZ(EntityHanging entity) {
		return isVertical(entity) ? 0 : Direction.offsetZ[entity.hangingDirection];
	}

	/**
	 * Maps only have four rotations.
	 */
	public static boolean isMap(ItemStack stack) {
		return stack != null && stack.getItem() == Items.filled_map;
	}

	/**
	 * In eighths of a turn.
	 */
	public static int getRotation(EntityItemFrame frame) {
		return frame.getDataWatcher().getWatchableObjectByte(ROTATION_DATA);
	}

	/**
	 * Where the top of the item points to, in degrees. Compasses need it.
	 */
	public static int getVisualRotation(EntityItemFrame frame) {
		if (!ConfigFunctions.enableModernItemFrames) {
			return 180 + frame.hangingDirection * 90;
		}
		int rendered = ((Rendered) frame).etfuturum$getRenderedDirection();
		int direction = rendered < 0 ? frame.hangingDirection : rendered;
		return (direction == UP ? 180 : direction == DOWN ? 0 : 180 + direction * 90) + getRotation(frame) * 45;
	}

	public static void drop(EntityItemFrame frame, ItemStack stack) {
		moveInFront(frame, frame.entityDropItem(stack, frame.hangingDirection == DOWN ? -0.25F : 0));
	}

	/**
	 * @param item What it drops, or null
	 */
	public static void moveInFront(EntityItemFrame frame, EntityItem item) {
		if (item != null && ConfigFunctions.enableModernItemFrames) {
			item.setPosition(item.posX + getOffsetX(frame) * DROP_DISTANCE, item.posY, item.posZ + getOffsetZ(frame) * DROP_DISTANCE);
		}
	}
}
