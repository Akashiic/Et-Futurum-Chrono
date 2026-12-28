package ganymedes01.etfuturum.client.model.quad;

import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/**
 * A model made of textured quads, with everything measured in pixels like in the JSON models of newer versions. It only has the numbers, so it
 * can be used on both sides. The faces, UVs and rotations work the same way as in the JSON models.
 */
public class QuadModel {

	private static final int VERTICES = 4;

	private final List<Quad> quads = new ArrayList<>();

	public List<Quad> getQuads() {
		return quads;
	}

	/**
	 * Adds one side of a box.
	 *
	 * @param icon     The number given to {@link ganymedes01.etfuturum.blocks.IQuadModelBlock#getModelIcon(int, int)}
	 * @param rotation Rotates the texture clockwise, in steps of 90 degrees
	 */
	public QuadModel face(ForgeDirection side, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int icon, double u1, double v1, double u2, double v2, int rotation) {
		double[] positions = switch (side) {
			case DOWN -> new double[]{minX, minY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ};
			case UP -> new double[]{minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ};
			case NORTH -> new double[]{maxX, maxY, minZ, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ};
			case SOUTH -> new double[]{minX, maxY, maxZ, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ};
			case WEST -> new double[]{minX, maxY, minZ, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ};
			case EAST -> new double[]{maxX, maxY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ};
			default -> throw new IllegalArgumentException("Not a side: " + side);
		};
		double[] uvs = new double[VERTICES * 2];
		for (int i = 0; i < VERTICES; i++) {
			int corner = (i + rotation) % VERTICES;
			uvs[i * 2] = corner == 0 || corner == 1 ? u1 : u2;
			uvs[i * 2 + 1] = corner == 0 || corner == 3 ? v1 : v2;
		}
		quads.add(new Quad(positions, uvs, icon));
		return this;
	}

	public QuadModel face(ForgeDirection side, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int icon, double u1, double v1, double u2, double v2) {
		return face(side, minX, minY, minZ, maxX, maxY, maxZ, icon, u1, v1, u2, v2, 0);
	}

	/**
	 * Adds the sides of a box that have a texture.
	 *
	 * @param sides In the order down, up, north, south, west and east, made with {@link #uv(double...)}. A side is left out if it is null.
	 */
	public QuadModel box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, double[]... sides) {
		for (int i = 0; i < sides.length; i++) {
			double[] uv = sides[i];
			if (uv != null) {
				face(ForgeDirection.getOrientation(i), minX, minY, minZ, maxX, maxY, maxZ, (int) uv[0], uv[1], uv[2], uv[3], uv[4], uv.length > 5 ? (int) uv[5] : 0);
			}
		}
		return this;
	}

	/**
	 * @param iconAndPosition The number of the icon, u1, v1, u2 and v2, and optionally how often the texture is rotated clockwise
	 */
	public static double[] uv(double... iconAndPosition) {
		return iconAndPosition;
	}

	/**
	 * Adds a box in the way entity models have them, with the texture of all sides next to each other.
	 *
	 * @param u           Position in the texture, in pixels of the texture
	 * @param inflate     How far each side is moved outwards, without a change to the texture
	 * @param textureSize Width and height of the texture
	 */
	public QuadModel entityBox(int icon, int textureSize, double u, double v, double x, double y, double z, double width, double height, double depth, double inflate) {
		double x0 = x - inflate;
		double y0 = y - inflate;
		double z0 = z - inflate;
		double x1 = x + width + inflate;
		double y1 = y + height + inflate;
		double z1 = z + depth + inflate;
		double scale = 16.0D / textureSize;
		double u1 = u + depth;
		double u2 = u1 + width;
		double u3 = u2 + depth;
		double v1 = v + depth;
		double v2 = v1 + height;
		entityFace(new double[]{x1, y0, z1, x0, y0, z1, x0, y0, z0, x1, y0, z0}, icon, scale, u1, v, u2, v1);
		entityFace(new double[]{x1, y1, z0, x0, y1, z0, x0, y1, z1, x1, y1, z1}, icon, scale, u2, v1, u2 + width, v);
		entityFace(new double[]{x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, icon, scale, u, v1, u1, v2);
		entityFace(new double[]{x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0}, icon, scale, u1, v1, u2, v2);
		entityFace(new double[]{x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1}, icon, scale, u2, v1, u3, v2);
		entityFace(new double[]{x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, icon, scale, u3, v1, u3 + width, v2);
		return this;
	}

	private void entityFace(double[] positions, int icon, double scale, double u1, double v1, double u2, double v2) {
		quads.add(new Quad(positions, new double[]{u2 * scale, v1 * scale, u1 * scale, v1 * scale, u1 * scale, v2 * scale, u2 * scale, v2 * scale}, icon));
	}

	/**
	 * Adds a plane along the X axis that can be seen from both sides.
	 */
	public QuadModel planeX(double minX, double minY, double maxX, double maxY, double z, int icon, double u1, double v1, double u2, double v2) {
		return face(ForgeDirection.NORTH, minX, minY, z, maxX, maxY, z, icon, u1, v1, u2, v2).face(ForgeDirection.SOUTH, minX, minY, z, maxX, maxY, z, icon, u1, v1, u2, v2);
	}

	/**
	 * Adds two diagonal planes that cross at the given position.
	 */
	public QuadModel cross(double centerX, double centerZ, double width, double minY, double maxY, int icon, double u1, double v1, double u2, double v2) {
		for (int angle = -45; angle <= 45; angle += 90) {
			add(new QuadModel().planeX(centerX - width / 2, minY, centerX + width / 2, maxY, centerZ, icon, u1, v1, u2, v2).rotateY(angle, centerX, centerZ, false).unshaded());
		}
		return this;
	}

	/**
	 * Adds the usual shape of a flower.
	 */
	public QuadModel cross(double minY, int icon) {
		return cross(8, 8, 14.4D * Math.sqrt(2), minY, minY + 16, icon, 0, 0, 16, 16);
	}

	/**
	 * Adds a face of another model, the face is not copied.
	 */
	public QuadModel add(Quad quad) {
		quads.add(quad);
		return this;
	}

	public QuadModel add(QuadModel other) {
		quads.addAll(other.quads);
		return this;
	}

	/**
	 * Lights all sides the same way.
	 */
	public QuadModel unshaded() {
		return replaceAll(quad -> quad.unshaded = true);
	}

	/**
	 * Lights everything that is in the model so far like an entity, for blocks that newer versions render that way.
	 */
	public QuadModel entityShaded() {
		return replaceAll(quad -> quad.entityShaded = true);
	}

	/**
	 * Renders everything that is in the model so far with the color of the block.
	 */
	public QuadModel tinted() {
		return replaceAll(quad -> quad.tinted = true);
	}

	/**
	 * Renders everything that is in the model so far with full brightness.
	 */
	public QuadModel emissive() {
		return replaceAll(quad -> quad.emissive = true);
	}

	/**
	 * Rotates everything that is in the model so far.
	 *
	 * @param rescale Stretches the model so that it is as wide as before
	 */
	public QuadModel rotateY(double degrees, double originX, double originZ, boolean rescale) {
		double sin = Math.sin(Math.toRadians(degrees));
		double cos = Math.cos(Math.toRadians(degrees));
		double scale = rescale ? 1 / Math.cos(Math.toRadians(degrees)) : 1;
		return transform((x, y, z) -> new double[]{
				originX + ((x - originX) * cos + (z - originZ) * sin) * scale,
				y,
				originZ + ((z - originZ) * cos - (x - originX) * sin) * scale});
	}

	public QuadModel rotateX(double degrees, double originY, double originZ) {
		double sin = Math.sin(Math.toRadians(degrees));
		double cos = Math.cos(Math.toRadians(degrees));
		return transform((x, y, z) -> new double[]{
				x,
				originY + (y - originY) * cos - (z - originZ) * sin,
				originZ + (y - originY) * sin + (z - originZ) * cos});
	}

	public QuadModel rotateZ(double degrees, double originX, double originY) {
		double sin = Math.sin(Math.toRadians(degrees));
		double cos = Math.cos(Math.toRadians(degrees));
		return transform((x, y, z) -> new double[]{
				originX + (x - originX) * cos - (y - originY) * sin,
				originY + (x - originX) * sin + (y - originY) * cos,
				z});
	}

	public QuadModel translate(double offsetX, double offsetY, double offsetZ) {
		return transform((x, y, z) -> new double[]{x + offsetX, y + offsetY, z + offsetZ});
	}

	/**
	 * Makes it larger or smaller, the middle of the block stays where it is.
	 */
	public QuadModel scale(double scale) {
		return transform((x, y, z) -> new double[]{(x - 8) * scale + 8, (y - 8) * scale + 8, (z - 8) * scale + 8});
	}

	public QuadModel stretch(double scaleX, double scaleY, double scaleZ, double originX, double originY, double originZ) {
		return transform((x, y, z) -> new double[]{(x - originX) * scaleX + originX, (y - originY) * scaleY + originY, (z - originZ) * scaleZ + originZ});
	}

	/**
	 * Moves everything that is in the model so far like a part of an entity model.
	 *
	 * @param xRot Rotation in radians, applied before the others
	 */
	public QuadModel pose(double x, double y, double z, double xRot, double yRot, double zRot) {
		return rotateX(Math.toDegrees(xRot), 0, 0).rotateY(Math.toDegrees(yRot), 0, 0, false).rotateZ(Math.toDegrees(zRot), 0, 0).translate(x, y, z);
	}

	/**
	 * @return A copy that is rotated clockwise when looked at from above, from north to east for each step
	 */
	public QuadModel turned(int steps) {
		QuadModel model = new QuadModel();
		for (Quad quad : quads) {
			model.quads.add(quad.copy());
		}
		for (int i = 0; i < (steps & 3); i++) {
			model.transform((x, y, z) -> new double[]{16 - z, y, x});
		}
		return model;
	}

	/**
	 * @return A copy for each horizontal direction, starting with the model as it is
	 */
	public QuadModel[] inAllDirections() {
		return new QuadModel[]{this, turned(1), turned(2), turned(3)};
	}

	private QuadModel transform(Transformation transformation) {
		return replaceAll(quad -> {
			for (int i = 0; i < VERTICES; i++) {
				double[] position = transformation.apply(quad.positions[i * 3], quad.positions[i * 3 + 1], quad.positions[i * 3 + 2]);
				System.arraycopy(position, 0, quad.positions, i * 3, 3);
			}
			quad.updateNormal();
		});
	}

	private QuadModel replaceAll(QuadAction action) {
		quads.forEach(action::apply);
		return this;
	}

	private interface Transformation {
		double[] apply(double x, double y, double z);
	}

	private interface QuadAction {
		void apply(Quad quad);
	}

	public static class Quad {
		/** Two directions of a quad are the same if the difference is less than this. */
		private static final float SAME_ANGLE = 0.0001F;

		private final double[] positions;
		private final double[] uvs;
		private final int icon;
		private final float[] normal = new float[3];
		private float shade;
		private float entityShade;
		private boolean unshaded;
		private boolean entityShaded;
		private boolean tinted;
		private boolean emissive;

		private Quad(double[] positions, double[] uvs, int icon) {
			this.positions = positions;
			this.uvs = uvs;
			this.icon = icon;
			updateNormal();
		}

		private Quad copy() {
			Quad quad = new Quad(positions.clone(), uvs, icon);
			quad.unshaded = unshaded;
			quad.entityShaded = entityShaded;
			quad.tinted = tinted;
			quad.emissive = emissive;
			return quad;
		}

		/**
		 * The shade depends on the direction the quad mostly points in. Up and down come first if it is between two of them, then north and south.
		 */
		private void updateNormal() {
			double ax = positions[3] - positions[0];
			double ay = positions[4] - positions[1];
			double az = positions[5] - positions[2];
			double bx = positions[6] - positions[3];
			double by = positions[7] - positions[4];
			double bz = positions[8] - positions[5];
			double nx = ay * bz - az * by;
			double ny = az * bx - ax * bz;
			double nz = ax * by - ay * bx;
			double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
			normal[0] = (float) (nx / length);
			normal[1] = (float) (ny / length);
			normal[2] = (float) (nz / length);
			float x = Math.abs(normal[0]);
			float y = Math.abs(normal[1]);
			float z = Math.abs(normal[2]);
			if (y > Math.max(x, z) - SAME_ANGLE) {
				shade = ny > 0 ? 1.0F : 0.5F;
			} else {
				shade = z > x - SAME_ANGLE ? 0.8F : 0.6F;
			}
			entityShade = Math.min(1, 0.4F + 0.6F * (getEntityLight(1) + getEntityLight(-1)));
		}

		/**
		 * The light that comes from one of the two sources, which are above and on opposite sides.
		 */
		private float getEntityLight(int side) {
			return Math.max(0, (0.2F * side * normal[0] + normal[1] - 0.7F * side * normal[2]) / 1.2369F);
		}

		public double getX(int vertex) {
			return positions[vertex * 3];
		}

		public double getY(int vertex) {
			return positions[vertex * 3 + 1];
		}

		public double getZ(int vertex) {
			return positions[vertex * 3 + 2];
		}

		public double getU(int vertex) {
			return uvs[vertex * 2];
		}

		public double getV(int vertex) {
			return uvs[vertex * 2 + 1];
		}

		public int getIcon() {
			return icon;
		}

		public float getNormalX() {
			return normal[0];
		}

		public float getNormalY() {
			return normal[1];
		}

		public float getNormalZ() {
			return normal[2];
		}

		public float getShade() {
			return unshaded ? 1 : entityShaded ? entityShade : shade;
		}

		public boolean isTinted() {
			return tinted;
		}

		public boolean isEmissive() {
			return emissive;
		}
	}
}
