package ganymedes01.etfuturum.client.renderer.boundingbox;

import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.shapes.IBlockShape;
import ganymedes01.etfuturum.shapes.IShapedBlock;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;

/**
 * Draws the outline of blocks that are made of several boxes, without the lines between boxes that touch each other.
 */
public final class BlockOutlineRenderer {

	/** Moves the lines a bit towards the camera, so they are not inside the block */
	private static final double DISTANCE = 0.999D;
	private static final float EPSILON = 0.001F;
	private static final float MIN_WIDTH = 2.5F;
	private static final float REFERENCE_WIDTH = 1920.0F;
	private static final float HIGH_CONTRAST_WIDTH = 7.0F;
	private static final float HIGH_CONTRAST_RED = 0x57 / 255.0F;
	private static final float HIGH_CONTRAST_BLUE = 0xE1 / 255.0F;

	private BlockOutlineRenderer() {
	}

	/**
	 * @param drawing Has to draw the same lines each time, with the color and the width that are set
	 */
	public static void renderLines(Runnable drawing) {
		if (ModernOption.HIGH_CONTRAST_OUTLINE.isOn()) {
			GL11.glColor4f(0, 0, 0, 1);
			GL11.glLineWidth(HIGH_CONTRAST_WIDTH);
			drawing.run();
			GL11.glColor4f(HIGH_CONTRAST_RED, 1, HIGH_CONTRAST_BLUE, 1);
		}
		GL11.glLineWidth(getLineWidth());
		drawing.run();
	}

	/**
	 * @return The width that lines in the world have, which depends on the size of the window
	 */
	public static float getLineWidth() {
		return Math.max(MIN_WIDTH, Minecraft.getMinecraft().displayWidth / REFERENCE_WIDTH * MIN_WIDTH);
	}

	/**
	 * @return false if the block has a single box like in 1.7.10
	 */
	public static boolean render(EntityPlayer player, MovingObjectPosition target, float partialTicks) {
		int x = target.blockX;
		int y = target.blockY;
		int z = target.blockZ;
		Block block = player.worldObj.getBlock(x, y, z);
		IBlockShape shape = ((IShapedBlock) block).etfuturum$getOutlineShape();
		float[][] boxes = shape == null ? null : shape.getBoxes(player.worldObj, x, y, z);
		if (boxes == null || boxes.length == 0) {
			return false;
		}
		double cameraX = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
		double cameraY = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
		double cameraZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_LINES);
		new Grid(boxes).addEdges(tessellator, x - cameraX, y - cameraY, z - cameraZ);
		tessellator.draw();
		return true;
	}

	/**
	 * The space of the block, cut at every side of every box.
	 */
	private static final class Grid {

		private final float[][] cuts = new float[3][];
		private final boolean[][][] filled;

		private Grid(float[][] boxes) {
			for (int axis = 0; axis < 3; axis++) {
				cuts[axis] = getCuts(boxes, axis);
			}
			filled = new boolean[cuts[0].length + 1][cuts[1].length + 1][cuts[2].length + 1];
			for (float[] box : boxes) {
				for (int i = indexOf(0, box[0]); i < indexOf(0, box[3]); i++) {
					for (int j = indexOf(1, box[1]); j < indexOf(1, box[4]); j++) {
						for (int k = indexOf(2, box[2]); k < indexOf(2, box[5]); k++) {
							filled[i + 1][j + 1][k + 1] = true;
						}
					}
				}
			}
		}

		private static float[] getCuts(float[][] boxes, int axis) {
			float[] positions = new float[boxes.length * 2];
			for (int i = 0; i < boxes.length; i++) {
				positions[i * 2] = boxes[i][axis];
				positions[i * 2 + 1] = boxes[i][axis + 3];
			}
			Arrays.sort(positions);
			int count = 0;
			for (float position : positions) {
				if (count == 0 || position - positions[count - 1] > EPSILON) {
					positions[count++] = position;
				}
			}
			return Arrays.copyOf(positions, count);
		}

		private int indexOf(int axis, float position) {
			int index = 0;
			while (index < cuts[axis].length - 1 && cuts[axis][index] < position - EPSILON) {
				index++;
			}
			return index;
		}

		private boolean isFilled(int axis, int along, int first, int second) {
			//The spaces start at 1 so that there always is an empty one on the outside
			return switch (axis) {
				case 0 -> filled[along + 1][first][second];
				case 1 -> filled[second][along + 1][first];
				default -> filled[first][second][along + 1];
			};
		}

		/**
		 * There is an edge where the four spaces around it don't form a flat surface.
		 */
		private boolean isEdge(int axis, int along, int first, int second) {
			boolean a = isFilled(axis, along, first, second);
			boolean b = isFilled(axis, along, first + 1, second);
			boolean c = isFilled(axis, along, first, second + 1);
			boolean d = isFilled(axis, along, first + 1, second + 1);
			return (a ^ b ^ c ^ d) || a == d && b == c && a != b;
		}

		private void addEdges(Tessellator tessellator, double x, double y, double z) {
			for (int axis = 0; axis < 3; axis++) {
				int firstAxis = (axis + 1) % 3;
				int secondAxis = (axis + 2) % 3;
				for (int first = 0; first < cuts[firstAxis].length; first++) {
					for (int second = 0; second < cuts[secondAxis].length; second++) {
						int start = -1;
						for (int along = 0; along < cuts[axis].length; along++) {
							boolean edge = along < cuts[axis].length - 1 && isEdge(axis, along, first, second);
							if (edge && start < 0) {
								start = along;
							} else if (!edge && start >= 0) {
								float[] position = new float[3];
								position[firstAxis] = cuts[firstAxis][first];
								position[secondAxis] = cuts[secondAxis][second];
								position[axis] = cuts[axis][start];
								addVertex(tessellator, position, x, y, z);
								position[axis] = cuts[axis][along];
								addVertex(tessellator, position, x, y, z);
								start = -1;
							}
						}
					}
				}
			}
		}

		private static void addVertex(Tessellator tessellator, float[] position, double x, double y, double z) {
			tessellator.addVertex((x + position[0] / 16) * DISTANCE, (y + position[1] / 16) * DISTANCE, (z + position[2] / 16) * DISTANCE);
		}
	}
}
