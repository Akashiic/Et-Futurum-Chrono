package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.ducks.IMovingPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP extends EntityPlayer implements IMovingPlayer {

	/** Who moves farther at once was teleported. */
	@Unique
	private static final double ETFUTURUM$MAX_MOVEMENT = 10;

	@Unique
	private boolean etfuturum$hasPosition;
	@Unique
	private double etfuturum$oldX;
	@Unique
	private double etfuturum$oldY;
	@Unique
	private double etfuturum$oldZ;

	private MixinEntityPlayerMP(World world, GameProfile profile) {
		super(world, profile);
	}

	@Override
	public void etfuturum$rememberPosition() {
		etfuturum$hasPosition = true;
		etfuturum$oldX = posX;
		etfuturum$oldY = posY;
		etfuturum$oldZ = posZ;
	}

	@Unique
	private double etfuturum$getMovement(double movement) {
		return etfuturum$hasPosition && getDistanceSq(etfuturum$oldX, etfuturum$oldY, etfuturum$oldZ) <= ETFUTURUM$MAX_MOVEMENT * ETFUTURUM$MAX_MOVEMENT ? movement : 0;
	}

	@Override
	public double etfuturum$getMovementX() {
		return etfuturum$getMovement(posX - etfuturum$oldX);
	}

	@Override
	public double etfuturum$getMovementY() {
		return etfuturum$getMovement(posY - etfuturum$oldY);
	}

	@Override
	public double etfuturum$getMovementZ() {
		return etfuturum$getMovement(posZ - etfuturum$oldZ);
	}
}
