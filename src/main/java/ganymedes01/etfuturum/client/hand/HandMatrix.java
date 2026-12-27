package ganymedes01.etfuturum.client.hand;

/**
 * A transform that is built with the same calls as the one of OpenGL, each applied before those that are already there, so that it can be
 * undone and tested. Angles are in degrees.
 */
public final class HandMatrix {

	private static final int COLUMNS = 4;
	private static final int SIZE = 12;

	/** Three rows of four, the last row is always 0 0 0 1. */
	private final double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};

	public HandMatrix translate(double x, double y, double z) {
		for (int row = 0; row < SIZE; row += COLUMNS) {
			m[row + 3] += m[row] * x + m[row + 1] * y + m[row + 2] * z;
		}
		return this;
	}

	public HandMatrix scale(double x, double y, double z) {
		for (int row = 0; row < SIZE; row += COLUMNS) {
			m[row] *= x;
			m[row + 1] *= y;
			m[row + 2] *= z;
		}
		return this;
	}

	public HandMatrix scale(double scale) {
		return scale(scale, scale, scale);
	}

	public HandMatrix rotateX(double degrees) {
		return rotate(1, 2, degrees);
	}

	public HandMatrix rotateY(double degrees) {
		return rotate(2, 0, degrees);
	}

	public HandMatrix rotateZ(double degrees) {
		return rotate(0, 1, degrees);
	}

	/**
	 * Turns the first axis toward the second one.
	 */
	private HandMatrix rotate(int from, int to, double degrees) {
		double cos = Math.cos(Math.toRadians(degrees));
		double sin = Math.sin(Math.toRadians(degrees));
		for (int row = 0; row < SIZE; row += COLUMNS) {
			double x = m[row + from];
			double y = m[row + to];
			m[row + from] = x * cos + y * sin;
			m[row + to] = y * cos - x * sin;
		}
		return this;
	}

	public HandMatrix multiply(HandMatrix other) {
		double[] o = other.m;
		for (int row = 0; row < SIZE; row += COLUMNS) {
			double x = m[row];
			double y = m[row + 1];
			double z = m[row + 2];
			for (int column = 0; column < COLUMNS; column++) {
				m[row + column] = x * o[column] + y * o[COLUMNS + column] + z * o[2 * COLUMNS + column] + (column == 3 ? m[row + 3] : 0);
			}
		}
		return this;
	}

	/**
	 * @return A new one that undoes this one
	 */
	public HandMatrix inverse() {
		double c0 = m[5] * m[10] - m[6] * m[9];
		double c1 = m[6] * m[8] - m[4] * m[10];
		double c2 = m[4] * m[9] - m[5] * m[8];
		double determinant = m[0] * c0 + m[1] * c1 + m[2] * c2;
		HandMatrix result = new HandMatrix();
		double[] o = result.m;
		o[0] = c0 / determinant;
		o[1] = (m[2] * m[9] - m[1] * m[10]) / determinant;
		o[2] = (m[1] * m[6] - m[2] * m[5]) / determinant;
		o[4] = c1 / determinant;
		o[5] = (m[0] * m[10] - m[2] * m[8]) / determinant;
		o[6] = (m[2] * m[4] - m[0] * m[6]) / determinant;
		o[8] = c2 / determinant;
		o[9] = (m[1] * m[8] - m[0] * m[9]) / determinant;
		o[10] = (m[0] * m[5] - m[1] * m[4]) / determinant;
		for (int row = 0; row < SIZE; row += COLUMNS) {
			o[row + 3] = -(o[row] * m[3] + o[row + 1] * m[7] + o[row + 2] * m[11]);
		}
		return result;
	}

	/**
	 * @return Where the point goes
	 */
	public double[] apply(double x, double y, double z) {
		double[] point = new double[3];
		for (int i = 0; i < point.length; i++) {
			int row = i * COLUMNS;
			point[i] = m[row] * x + m[row + 1] * y + m[row + 2] * z + m[row + 3];
		}
		return point;
	}

	/**
	 * @return The numbers in the order in which OpenGL wants them
	 */
	public float[] toColumns() {
		float[] columns = new float[COLUMNS * COLUMNS];
		for (int i = 0; i < SIZE; i++) {
			columns[i % COLUMNS * COLUMNS + i / COLUMNS] = (float) m[i];
		}
		columns[columns.length - 1] = 1;
		return columns;
	}
}
