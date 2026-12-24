package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.nio.FloatBuffer;

/**
 * Where the content of a display entity is, compared with the entity: rotated to the right, scaled, rotated to the left and moved, in this order.
 */
public final class DisplayTransformation {

	private static final float LIMIT = 100000;
	private static final int MATRIX_SIZE = 16;
	private static final int SWEEPS = 24;
	private static final double EPSILON = 1.0E-12D;

	public static final DisplayTransformation IDENTITY = new DisplayTransformation(new float[3], new float[]{0, 0, 0, 1}, new float[]{1, 1, 1}, new float[]{0, 0, 0, 1});

	public final float[] translation;
	/** x, y, z, w */
	public final float[] leftRotation;
	public final float[] scale;
	/** x, y, z, w */
	public final float[] rightRotation;

	public DisplayTransformation(float[] translation, float[] leftRotation, float[] scale, float[] rightRotation) {
		this.translation = translation;
		this.leftRotation = leftRotation;
		this.scale = scale;
		this.rightRotation = rightRotation;
	}

	/**
	 * @param tag Either a compound with translation, left_rotation, scale and right_rotation, or the 16 numbers of a matrix, row by row
	 */
	public static DisplayTransformation read(@Nullable NBTBase tag) {
		if (tag instanceof NBTTagCompound nbt) {
			float[] translation = nbt.hasKey("translation") ? NbtValues.getFloats(nbt.getTag("translation"), 3) : IDENTITY.translation;
			float[] left = nbt.hasKey("left_rotation") ? readRotation(nbt.getTag("left_rotation")) : IDENTITY.leftRotation;
			float[] scale = nbt.hasKey("scale") ? NbtValues.getFloats(nbt.getTag("scale"), 3) : IDENTITY.scale;
			float[] right = nbt.hasKey("right_rotation") ? readRotation(nbt.getTag("right_rotation")) : IDENTITY.rightRotation;
			if (translation != null && left != null && scale != null && right != null) {
				return new DisplayTransformation(limit(translation), left, limit(scale), right);
			}
			return IDENTITY;
		}
		float[] matrix = NbtValues.getFloats(tag, MATRIX_SIZE);
		return matrix == null ? IDENTITY : decompose(matrix);
	}

	private static float[] limit(float[] values) {
		float[] result = new float[values.length];
		for (int i = 0; i < values.length; i++) {
			result[i] = Math.max(-LIMIT, Math.min(values[i], LIMIT));
		}
		return result;
	}

	/**
	 * Either the four numbers of a quaternion, or an axis and an angle in radians.
	 */
	@Nullable
	private static float[] readRotation(NBTBase tag) {
		if (tag instanceof NBTTagCompound nbt) {
			float[] axis = NbtValues.getFloats(nbt.getTag("axis"), 3);
			if (axis == null || !nbt.hasKey("angle", 99) || !NbtValues.isFinite(nbt.getFloat("angle"))) {
				return null;
			}
			double angle = nbt.getFloat("angle") / 2D;
			double length = Math.sqrt((double) axis[0] * axis[0] + (double) axis[1] * axis[1] + (double) axis[2] * axis[2]);
			if (length < EPSILON) {
				return null;
			}
			double sin = Math.sin(angle) / length;
			return normalize(axis[0] * sin, axis[1] * sin, axis[2] * sin, Math.cos(angle));
		}
		float[] values = NbtValues.getFloats(tag, 4);
		return values == null ? null : normalize(values[0], values[1], values[2], values[3]);
	}

	@Nullable
	private static float[] normalize(double x, double y, double z, double w) {
		double length = Math.sqrt(x * x + y * y + z * z + w * w);
		return length < EPSILON ? null : new float[]{(float) (x / length), (float) (y / length), (float) (z / length), (float) (w / length)};
	}

	public NBTTagCompound write() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("translation", NbtValues.toList(translation));
		nbt.setTag("left_rotation", NbtValues.toList(leftRotation));
		nbt.setTag("scale", NbtValues.toList(scale));
		nbt.setTag("right_rotation", NbtValues.toList(rightRotation));
		return nbt;
	}

	public DisplayTransformation interpolate(DisplayTransformation next, float progress) {
		if (progress >= 1 || this == next) {
			return next;
		}
		return new DisplayTransformation(lerp(translation, next.translation, progress), slerp(leftRotation, next.leftRotation, progress), lerp(scale, next.scale, progress),
				slerp(rightRotation, next.rightRotation, progress));
	}

	private static float[] lerp(float[] from, float[] to, float progress) {
		float[] result = new float[from.length];
		for (int i = 0; i < from.length; i++) {
			result[i] = from[i] + (to[i] - from[i]) * progress;
		}
		return result;
	}

	private static float[] slerp(float[] from, float[] to, float progress) {
		double dot = (double) from[0] * to[0] + (double) from[1] * to[1] + (double) from[2] * to[2] + (double) from[3] * to[3];
		double sign = dot < 0 ? -1 : 1;
		double angle = Math.acos(Math.min(1, Math.abs(dot)));
		double fromPart = 1 - progress;
		double toPart = progress;
		if (angle > 1.0E-4D) {
			fromPart = Math.sin(angle * fromPart) / Math.sin(angle);
			toPart = Math.sin(angle * toPart) / Math.sin(angle);
		}
		toPart *= sign;
		float[] result = normalize(from[0] * fromPart + to[0] * toPart, from[1] * fromPart + to[1] * toPart, from[2] * fromPart + to[2] * toPart, from[3] * fromPart + to[3] * toPart);
		return result == null ? to : result;
	}

	/**
	 * Writes the matrix column by column, as OpenGL wants it.
	 */
	public void toMatrix(FloatBuffer buffer) {
		double[][] left = toMatrix(leftRotation);
		double[][] right = toMatrix(rightRotation);
		buffer.clear();
		for (int column = 0; column < 3; column++) {
			for (int row = 0; row < 3; row++) {
				double value = 0;
				for (int i = 0; i < 3; i++) {
					value += left[row][i] * scale[i] * right[i][column];
				}
				buffer.put((float) value);
			}
			buffer.put(0);
		}
		buffer.put(translation[0]).put(translation[1]).put(translation[2]).put(1);
		buffer.flip();
	}

	private static double[][] toMatrix(float[] rotation) {
		double x = rotation[0];
		double y = rotation[1];
		double z = rotation[2];
		double w = rotation[3];
		return new double[][]{{1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)}, {2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)},
				{2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)}};
	}

	/**
	 * Splits a matrix into two rotations and a scale (singular value decomposition).
	 */
	private static DisplayTransformation decompose(float[] matrix) {
		double divisor = matrix[15];
		if (Math.abs(divisor) < EPSILON) {
			return IDENTITY;
		}
		double[][] a = new double[3][3];
		float[] translation = new float[3];
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 3; column++) {
				a[row][column] = Math.max(-LIMIT, Math.min(matrix[row * 4 + column] / divisor, LIMIT));
			}
			translation[row] = (float) Math.max(-LIMIT, Math.min(matrix[row * 4 + 3] / divisor, LIMIT));
		}

		double[][] v = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		//Rotates pairs of columns until all of them are at right angles to each other
		for (int sweep = 0; sweep < SWEEPS; sweep++) {
			boolean changed = false;
			for (int p = 0; p < 2; p++) {
				for (int q = p + 1; q < 3; q++) {
					changed |= rotateColumns(a, v, p, q);
				}
			}
			if (!changed) {
				break;
			}
		}

		double[] sizes = new double[3];
		double largest = 0;
		for (int column = 0; column < 3; column++) {
			sizes[column] = Math.sqrt(a[0][column] * a[0][column] + a[1][column] * a[1][column] + a[2][column] * a[2][column]);
			largest = Math.max(largest, sizes[column]);
		}
		if (largest < EPSILON) {
			return new DisplayTransformation(translation, IDENTITY.leftRotation, new float[3], IDENTITY.rightRotation);
		}
		double[][] u = new double[3][3];
		boolean[] known = new boolean[3];
		for (int column = 0; column < 3; column++) {
			if (sizes[column] > largest * 1.0E-9D) {
				known[column] = true;
				for (int row = 0; row < 3; row++) {
					u[row][column] = a[row][column] / sizes[column];
				}
			} else {
				sizes[column] = 0;
			}
		}
		completeAxes(u, known);
		if (determinant(u) < 0) {
			//A mirrored matrix. If one of the axes already points backwards then that is the mirrored one
			int mirrored = 0;
			for (int column = 1; column < 3; column++) {
				if (u[column][column] < u[mirrored][mirrored]) {
					mirrored = column;
				}
			}
			sizes[mirrored] = -sizes[mirrored];
			for (int row = 0; row < 3; row++) {
				u[row][mirrored] = -u[row][mirrored];
			}
		}
		double[][] right = new double[3][3];
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 3; column++) {
				right[row][column] = v[column][row];
			}
		}
		return new DisplayTransformation(translation, toRotation(u), limit(new float[]{(float) sizes[0], (float) sizes[1], (float) sizes[2]}), toRotation(right));
	}

	private static boolean rotateColumns(double[][] a, double[][] v, int p, int q) {
		double pp = 0;
		double qq = 0;
		double pq = 0;
		for (int row = 0; row < 3; row++) {
			pp += a[row][p] * a[row][p];
			qq += a[row][q] * a[row][q];
			pq += a[row][p] * a[row][q];
		}
		if (Math.abs(pq) <= 1.0E-10D * Math.sqrt(pp * qq) || pq == 0) {
			return false;
		}
		double tau = (qq - pp) / (2 * pq);
		double tan = (tau < 0 ? -1 : 1) / (Math.abs(tau) + Math.sqrt(1 + tau * tau));
		double cos = 1 / Math.sqrt(1 + tan * tan);
		double sin = cos * tan;
		for (double[][] m : new double[][][]{a, v}) {
			for (int row = 0; row < 3; row++) {
				double first = m[row][p];
				double second = m[row][q];
				m[row][p] = cos * first - sin * second;
				m[row][q] = sin * first + cos * second;
			}
		}
		return true;
	}

	/**
	 * Flat matrices leave axes open.
	 */
	private static void completeAxes(double[][] u, boolean[] known) {
		for (int column = 0; column < 3; column++) {
			if (known[column]) {
				continue;
			}
			double[] best = null;
			double bestLength = 0;
			for (int axis = 0; axis < 3; axis++) {
				double[] candidate = new double[3];
				candidate[axis] = 1;
				for (int other = 0; other < 3; other++) {
					if (known[other]) {
						double dot = u[axis][other];
						for (int row = 0; row < 3; row++) {
							candidate[row] -= dot * u[row][other];
						}
					}
				}
				double length = Math.sqrt(candidate[0] * candidate[0] + candidate[1] * candidate[1] + candidate[2] * candidate[2]);
				if (length > bestLength + 1.0E-9D || axis == column && length > bestLength - 1.0E-9D) {
					best = candidate;
					bestLength = length;
				}
			}
			for (int row = 0; row < 3; row++) {
				u[row][column] = best[row] / bestLength;
			}
			known[column] = true;
		}
	}

	private static double determinant(double[][] m) {
		return m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);
	}

	private static float[] toRotation(double[][] m) {
		double trace = m[0][0] + m[1][1] + m[2][2];
		float[] result;
		if (trace > 0) {
			result = normalize(m[2][1] - m[1][2], m[0][2] - m[2][0], m[1][0] - m[0][1], trace + 1);
		} else if (m[0][0] >= m[1][1] && m[0][0] >= m[2][2]) {
			result = normalize(1 + m[0][0] - m[1][1] - m[2][2], m[0][1] + m[1][0], m[0][2] + m[2][0], m[2][1] - m[1][2]);
		} else if (m[1][1] >= m[2][2]) {
			result = normalize(m[0][1] + m[1][0], 1 + m[1][1] - m[0][0] - m[2][2], m[1][2] + m[2][1], m[0][2] - m[2][0]);
		} else {
			result = normalize(m[0][2] + m[2][0], m[1][2] + m[2][1], 1 + m[2][2] - m[0][0] - m[1][1], m[1][0] - m[0][1]);
		}
		return result == null ? IDENTITY.leftRotation : result;
	}
}
