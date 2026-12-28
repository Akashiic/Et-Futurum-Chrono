package ganymedes01.etfuturum.client.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A model part that has a name, a resting pose to go back to, and a scale, so a {@link KeyframeAnimation} can move it.
 */
public class AnimatedPart extends ModelRenderer {

	private static final float DEGREES = 180F / (float) Math.PI;

	public float scaleX = 1, scaleY = 1, scaleZ = 1;
	/** Only draws the children, not its own boxes. */
	public boolean skipDraw;

	private final ModelBase model;
	private final Map<String, AnimatedPart> parts;
	private final float restX, restY, restZ, restAngleX, restAngleY, restAngleZ;

	/**
	 * Creates the root of a model.
	 */
	public AnimatedPart(ModelBase model) {
		this(model, new LinkedHashMap<>(), 0, 0, 0, 0, 0, 0);
	}

	private AnimatedPart(ModelBase model, Map<String, AnimatedPart> parts, float x, float y, float z, float angleX, float angleY, float angleZ) {
		super(model);
		this.model = model;
		this.parts = parts;
		restX = x;
		restY = y;
		restZ = z;
		restAngleX = angleX;
		restAngleY = angleY;
		restAngleZ = angleZ;
		resetPose();
	}

	public AnimatedPart child(String name, float x, float y, float z) {
		return child(name, x, y, z, 0);
	}

	public AnimatedPart child(String name, float x, float y, float z, float angleX) {
		return child(name, x, y, z, angleX, 0, 0);
	}

	public AnimatedPart child(String name, float x, float y, float z, float angleX, float angleY, float angleZ) {
		AnimatedPart part = new AnimatedPart(model, parts, x, y, z, angleX, angleY, angleZ);
		addChild(part);
		parts.put(name, part);
		return part;
	}

	public AnimatedPart box(int u, int v, float x, float y, float z, int width, int height, int depth) {
		return box(u, v, x, y, z, width, height, depth, 0);
	}

	public AnimatedPart box(int u, int v, float x, float y, float z, int width, int height, int depth, float grow) {
		setTextureOffset(u, v).addBox(x, y, z, width, height, depth, grow);
		return this;
	}

	/**
	 * Adds a box whose texture is flipped.
	 */
	public AnimatedPart mirroredBox(int u, int v, float x, float y, float z, int width, int height, int depth, float grow) {
		mirror = true;
		box(u, v, x, y, z, width, height, depth, grow);
		mirror = false;
		return this;
	}

	/**
	 * @return The part of this model with that name, no matter how deep it is
	 */
	public AnimatedPart get(String name) {
		AnimatedPart part = parts.get(name);
		if (part == null) {
			throw new IllegalArgumentException("Model part " + name + " does not exist");
		}
		return part;
	}

	/**
	 * @return How far it was moved from its resting pose
	 */
	public float getMovedX() {
		return rotationPointX - restX;
	}

	public float getMovedY() {
		return rotationPointY - restY;
	}

	public float getMovedZ() {
		return rotationPointZ - restZ;
	}

	/**
	 * Puts every part of the model back in its resting pose.
	 */
	public void resetAll() {
		resetPose();
		parts.values().forEach(AnimatedPart::resetPose);
	}

	private void resetPose() {
		setRotationPoint(restX, restY, restZ);
		rotateAngleX = restAngleX;
		rotateAngleY = restAngleY;
		rotateAngleZ = restAngleZ;
		scaleX = scaleY = scaleZ = 1;
	}

	@Override
	public void render(float scale) {
		if (isHidden || !showModel || skipDraw && childModels == null || scaleX == 0 || scaleY == 0 || scaleZ == 0) {
			return;
		}
		float x = rotationPointX;
		float y = rotationPointY;
		float z = rotationPointZ;
		float angleX = rotateAngleX;
		float angleY = rotateAngleY;
		float angleZ = rotateAngleZ;
		GL11.glPushMatrix();
		GL11.glTranslatef(x * scale, y * scale, z * scale);
		if (angleZ != 0) {
			GL11.glRotatef(angleZ * DEGREES, 0, 0, 1);
		}
		if (angleY != 0) {
			GL11.glRotatef(angleY * DEGREES, 0, 1, 0);
		}
		if (angleX != 0) {
			GL11.glRotatef(angleX * DEGREES, 1, 0, 0);
		}
		if (scaleX != 1 || scaleY != 1 || scaleZ != 1) {
			GL11.glScalef(scaleX, scaleY, scaleZ);
		}
		// The transform is already applied, super only has to draw the boxes and the children.
		setRotationPoint(0, 0, 0);
		rotateAngleX = rotateAngleY = rotateAngleZ = 0;
		if (skipDraw) {
			for (Object child : childModels) {
				((ModelRenderer) child).render(scale);
			}
		} else {
			super.render(scale);
		}
		setRotationPoint(x, y, z);
		rotateAngleX = angleX;
		rotateAngleY = angleY;
		rotateAngleZ = angleZ;
		GL11.glPopMatrix();
	}
}
