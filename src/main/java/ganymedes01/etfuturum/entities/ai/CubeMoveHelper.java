package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntitySulfurCube;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

/**
 * Moves a cube by jumping, always forwards.
 */
public class CubeMoveHelper extends EntityMoveHelper {

	private static final float MAX_TURN = 90;

	private final EntitySulfurCube cube;
	private float yaw;
	private boolean hurried;
	private boolean moving;
	private int jumpDelay;

	public CubeMoveHelper(EntitySulfurCube cube) {
		super(cube);
		this.cube = cube;
	}

	/**
	 * @param hurried If it jumps three times as often
	 */
	public void setDirection(float yaw, boolean hurried) {
		this.yaw = yaw;
		this.hurried = hurried;
	}

	/**
	 * Lets it move in this tick.
	 */
	public void setMoving(double speed) {
		this.speed = speed;
		moving = true;
	}

	@Override
	public boolean isUpdating() {
		return moving;
	}

	@Override
	public void onUpdateMoveHelper() {
		cube.rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - cube.rotationYaw), -MAX_TURN, MAX_TURN);
		cube.rotationYawHead = cube.renderYawOffset = cube.rotationYaw;
		cube.setAIMoveSpeed(0);
		if (!moving) {
			return;
		}
		moving = false;
		if (cube.onGround) {
			if (jumpDelay-- > 0) {
				return;
			}
			jumpDelay = cube.getRNG().nextInt(20) + 10;
			if (hurried) {
				jumpDelay /= 3;
			}
			cube.getJumpHelper().setJumping();
			cube.playJumpSound();
		}
		cube.setAIMoveSpeed((float) (speed * cube.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
	}
}
