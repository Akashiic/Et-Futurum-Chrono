package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.entities.EntityItemDisplay;
import ganymedes01.etfuturum.entities.EntityItemDisplay.Context;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

public class ItemDisplayEntityRenderer extends DisplayRenderer<EntityItemDisplay> {

	/** Movement in 1/16 of a block, rotation and scale of the item models of newer versions. */
	private enum Pose {
		NONE(0, 0, 0, 0, 0, 0, 1),
		BLOCK_GUI(0, 0, 0, 30, 225, 0, 0.625F),
		BLOCK_GROUND(0, 3, 0, 0, 0, 0, 0.25F),
		BLOCK_FIXED(0, 0, 0, 0, 0, 0, 0.5F),
		BLOCK_SHELF(0, 0, 0, 0, 180, 0, 1),
		BLOCK_THIRD_PERSON(0, 2.5F, 0, 75, 45, 0, 0.375F),
		BLOCK_FIRST_PERSON(0, 0, 0, 0, 45, 0, 0.4F),
		BLOCK_FIRST_PERSON_LEFT(0, 0, 0, 0, 225, 0, 0.4F),
		FLAT_GROUND(0, 2, 0, 0, 0, 0, 0.5F),
		FLAT_HEAD(0, 13, 7, 0, 180, 0, 1),
		FLAT_FIXED(0, 0, 0, 0, 180, 0, 1),
		FLAT_THIRD_PERSON(0, 3, 1, 0, 0, 0, 0.55F),
		FLAT_FIRST_PERSON(1.13F, 3.2F, 1.13F, 0, -90, 25, 0.68F),
		TOOL_THIRD_PERSON(0, 4, 0.5F, 0, -90, 55, 0.85F),
		TOOL_THIRD_PERSON_LEFT(0, 4, 0.5F, 0, 90, -55, 0.85F),
		TOOL_FIRST_PERSON_LEFT(1.13F, 3.2F, 1.13F, 0, 90, -25, 0.68F);

		private final float x;
		private final float y;
		private final float z;
		private final float pitch;
		private final float yaw;
		private final float roll;
		private final float scale;

		Pose(float x, float y, float z, float pitch, float yaw, float roll, float scale) {
			this.x = x / 16;
			this.y = y / 16;
			this.z = z / 16;
			this.pitch = pitch;
			this.yaw = yaw;
			this.roll = roll;
			this.scale = scale;
		}

		private void apply(boolean isLeft) {
			int side = isLeft ? -1 : 1;
			GL11.glTranslatef(side * x, y, z);
			GL11.glRotatef(pitch, 1, 0, 0);
			GL11.glRotatef(side * yaw, 0, 1, 0);
			GL11.glRotatef(side * roll, 0, 0, 1);
			GL11.glScalef(scale, scale, scale);
		}
	}

	@Override
	protected void renderContent(EntityItemDisplay display, float progress, float partialTicks) {
		ItemStack item = display.getItem();
		if (item == null) {
			return;
		}
		Context context = display.getContext();
		boolean isLeft = context == Context.THIRDPERSON_LEFTHAND || context == Context.FIRSTPERSON_LEFTHAND;
		GL11.glRotatef(180, 0, 1, 0);
		if (ItemDisplayRenderer.renderModel(item, context.name().toLowerCase(Locale.ROOT))) {
			return;
		}
		(ItemDisplayRenderer.isBlock(item) ? getBlockPose(context) : getFlatPose(context, item.getItem().isFull3D())).apply(isLeft);
		ItemDisplayRenderer.render(item, 1, 1);
	}

	private static Pose getBlockPose(Context context) {
		return switch (context) {
			case GUI -> Pose.BLOCK_GUI;
			case GROUND -> Pose.BLOCK_GROUND;
			case FIXED -> Pose.BLOCK_FIXED;
			case ON_SHELF -> Pose.BLOCK_SHELF;
			case THIRDPERSON_LEFTHAND, THIRDPERSON_RIGHTHAND -> Pose.BLOCK_THIRD_PERSON;
			case FIRSTPERSON_RIGHTHAND -> Pose.BLOCK_FIRST_PERSON;
			case FIRSTPERSON_LEFTHAND -> Pose.BLOCK_FIRST_PERSON_LEFT;
			default -> Pose.NONE;
		};
	}

	private static Pose getFlatPose(Context context, boolean isTool) {
		return switch (context) {
			case GROUND -> Pose.FLAT_GROUND;
			case HEAD -> Pose.FLAT_HEAD;
			case FIXED -> Pose.FLAT_FIXED;
			case THIRDPERSON_RIGHTHAND -> isTool ? Pose.TOOL_THIRD_PERSON : Pose.FLAT_THIRD_PERSON;
			case THIRDPERSON_LEFTHAND -> isTool ? Pose.TOOL_THIRD_PERSON_LEFT : Pose.FLAT_THIRD_PERSON;
			case FIRSTPERSON_RIGHTHAND -> Pose.FLAT_FIRST_PERSON;
			case FIRSTPERSON_LEFTHAND -> isTool ? Pose.TOOL_FIRST_PERSON_LEFT : Pose.FLAT_FIRST_PERSON;
			default -> Pose.NONE;
		};
	}
}
