package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/**
 * Follows its target along the axes, one at a time.
 */
public class EntityShulkerBullet extends Entity {

	private static final double SPEED = 0.15D;
	private static final double GRAVITY = 0.04D;
	private static final double RENDER_DISTANCE = 128;
	private static final int LEVITATION_TIME = 200;

	private final OwnerReference owner = new OwnerReference();
	private final OwnerReference target = new OwnerReference();
	private ForgeDirection direction;
	private int steps;
	private double targetMotionX;
	private double targetMotionY;
	private double targetMotionZ;
	/** It can not hit its owner before that. */
	private boolean leftOwner;

	public EntityShulkerBullet(World world) {
		super(world);
		setSize(0.3125F, 0.3125F);
		noClip = true;
	}

	/**
	 * @param side It does not begin along the axis of this one
	 */
	public EntityShulkerBullet(World world, EntityLivingBase owner, EntityLivingBase target, ForgeDirection side) {
		this(world);
		this.owner.set(owner);
		this.target.set(target);
		setLocationAndAngles((owner.boundingBox.minX + owner.boundingBox.maxX) / 2, (owner.boundingBox.minY + owner.boundingBox.maxY) / 2,
				(owner.boundingBox.minZ + owner.boundingBox.maxZ) / 2, rotationYaw, rotationPitch);
		selectDirection(side, target);
	}

	@Override
	protected void entityInit() {
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		owner.writeToNBT(nbt);
		NBTTagCompound targetTag = new NBTTagCompound();
		target.writeToNBT(targetTag);
		if (targetTag.hasKey("Owner")) {
			nbt.setTag("Target", targetTag.getTag("Owner"));
		}
		if (direction != null) {
			nbt.setInteger("Dir", direction.ordinal());
		}
		nbt.setInteger("Steps", steps);
		nbt.setDouble("TXD", targetMotionX);
		nbt.setDouble("TYD", targetMotionY);
		nbt.setDouble("TZD", targetMotionZ);
		nbt.setBoolean("LeftOwner", leftOwner);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		owner.readFromNBT(nbt);
		NBTTagCompound targetTag = new NBTTagCompound();
		if (nbt.hasKey("Target")) {
			targetTag.setTag("Owner", nbt.getTag("Target"));
		}
		target.readFromNBT(targetTag);
		direction = nbt.hasKey("Dir") ? ForgeDirection.getOrientation(nbt.getInteger("Dir")) : null;
		steps = nbt.getInteger("Steps");
		targetMotionX = nbt.getDouble("TXD");
		targetMotionY = nbt.getDouble("TYD");
		targetMotionZ = nbt.getDouble("TZD");
		leftOwner = nbt.getBoolean("LeftOwner");
	}

	private static boolean isOnAxisOf(ForgeDirection side, ForgeDirection other) {
		return side != null && (side == other || side == other.getOpposite());
	}

	private boolean isFree(int x, int y, int z, ForgeDirection side) {
		return worldObj.isAirBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
	}

	/**
	 * @param last Its axis is not chosen again
	 */
	private void selectDirection(ForgeDirection last, Entity target) {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		int targetX = x;
		int targetY = y - 1;
		int targetZ = z;
		double height = 0.5D;
		if (target != null) {
			height = target.height * 0.5D;
			targetX = MathHelper.floor_double(target.posX);
			targetY = MathHelper.floor_double(target.boundingBox.minY + height);
			targetZ = MathHelper.floor_double(target.posZ);
		}
		ForgeDirection selected = null;
		double dx = targetX + 0.5D - posX;
		double dy = targetY + height - posY;
		double dz = targetZ + 0.5D - posZ;
		if (getDistanceSq(targetX + 0.5D, targetY + 0.5D, targetZ + 0.5D) >= 4) {
			List<ForgeDirection> options = new ArrayList<>();
			addOption(options, last, x, y, z, targetX - x, ForgeDirection.EAST);
			addOption(options, last, x, y, z, targetY - y, ForgeDirection.UP);
			addOption(options, last, x, y, z, targetZ - z, ForgeDirection.SOUTH);
			if (options.isEmpty()) {
				selected = getRandomDirection();
				for (int i = 5; i > 0 && !isFree(x, y, z, selected); i--) {
					selected = getRandomDirection();
				}
			} else {
				selected = options.get(rand.nextInt(options.size()));
			}
			dx = selected.offsetX;
			dy = selected.offsetY;
			dz = selected.offsetZ;
		}
		direction = selected;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		double factor = distance == 0 ? 0 : SPEED / distance;
		targetMotionX = dx * factor;
		targetMotionY = dy * factor;
		targetMotionZ = dz * factor;
		isAirBorne = true;
		steps = 10 + rand.nextInt(5) * 10;
	}

	private void addOption(List<ForgeDirection> options, ForgeDirection last, int x, int y, int z, int distance, ForgeDirection positive) {
		if (distance == 0 || isOnAxisOf(last, positive)) {
			return;
		}
		ForgeDirection side = distance > 0 ? positive : positive.getOpposite();
		if (isFree(x, y, z, side)) {
			options.add(side);
		}
	}

	private ForgeDirection getRandomDirection() {
		return ForgeDirection.getOrientation(rand.nextInt(6));
	}

	@Override
	public void onUpdate() {
		if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
			setDead();
			return;
		}
		super.onUpdate();
		if (worldObj.isRemote) {
			CustomParticles.spawnEndRodParticle(worldObj, posX, posY + 0.15D, posZ);
			setPosition(posX + motionX, posY + motionY, posZ + motionZ);
			Utils.rotateTowardsMovement(this, 0.5F);
			return;
		}
		EntityLivingBase shooter = owner.get(worldObj);
		if (!leftOwner) {
			leftOwner = shooter == null || !shooter.boundingBox.intersectsWith(boundingBox.addCoord(motionX, motionY, motionZ).expand(1, 1, 1));
		}
		EntityLivingBase prey = target.get(worldObj);
		boolean follows = prey != null && prey.isEntityAlive() && !(prey instanceof EntityPlayer player && SpectatorMode.isSpectator(player));
		if (follows) {
			targetMotionX = accelerate(targetMotionX);
			targetMotionY = accelerate(targetMotionY);
			targetMotionZ = accelerate(targetMotionZ);
			motionX += (targetMotionX - motionX) * 0.2D;
			motionY += (targetMotionY - motionY) * 0.2D;
			motionZ += (targetMotionZ - motionZ) * 0.2D;
		} else {
			motionY -= GRAVITY;
		}
		if (hitSomething()) {
			return;
		}
		setPosition(posX + motionX, posY + motionY, posZ + motionZ);
		func_145775_I/*doBlockCollisions*/();
		Utils.rotateTowardsMovement(this, 0.5F);
		if (prey != null) {
			updateDirection(prey);
		}
	}

	private static double accelerate(double motion) {
		return MathHelper.clamp_double(motion * 1.025D, -1, 1);
	}

	private void updateDirection(Entity prey) {
		if (steps > 0 && --steps == 0) {
			selectDirection(direction, prey);
		}
		if (direction == null) {
			return;
		}
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		if (worldObj.isSideSolid(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, ForgeDirection.UP, false)
				|| direction.offsetX != 0 && x == MathHelper.floor_double(prey.posX)
				|| direction.offsetY != 0 && y == MathHelper.floor_double(prey.boundingBox.minY)
				|| direction.offsetZ != 0 && z == MathHelper.floor_double(prey.posZ)) {
			selectDirection(direction, prey);
		}
	}

	private boolean canHit(Entity entity) {
		if (entity.noClip || !entity.isEntityAlive() || entity instanceof EntityPlayer player && SpectatorMode.isSpectator(player)) {
			return false;
		}
		Entity shooter = owner.get(worldObj);
		return leftOwner || shooter == null || entity != shooter && entity != shooter.ridingEntity && entity != shooter.riddenByEntity;
	}

	private void destroy() {
		setDead();
		VibrationManager.emit(VibrationEvent.ENTITY_DAMAGE, this);
	}

	private boolean hitSomething() {
		List<Entity> targets = Utils.getEntitiesInPath(this, MathHelper.clamp_float((ticksExisted - 2) / 20F, 0, 0.3F), this::canHit);
		if (!targets.isEmpty()) {
			VibrationManager.emit(VibrationEvent.PROJECTILE_LAND, this);
			hitEntity(targets.get(0));
			destroy();
			return true;
		}
		Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
		if (worldObj.func_147447_a/*rayTraceBlocks*/(start, start.addVector(motionX, motionY, motionZ), false, true, false) == null) {
			return false;
		}
		setPosition(posX + motionX, posY + motionY, posZ + motionZ);
		VibrationManager.emit(VibrationEvent.PROJECTILE_LAND, this);
		((WorldServer) worldObj).func_147487_a/*spawnParticles*/("largeexplode", posX, posY, posZ, 2, 0.2D, 0.2D, 0.2D, 0);
		playSound(Reference.MCAssetVer + ":entity.shulker_bullet.hit", 1, 1);
		destroy();
		return true;
	}

	private void hitEntity(Entity entity) {
		EntityLivingBase shooter = owner.get(worldObj);
		DamageSource source = new EntityDamageSourceIndirect("mob", this, shooter).setProjectile();
		if (entity.attackEntityFrom(source, 4) && entity instanceof EntityLivingBase living) {
			living.addPotionEffect(new PotionEffect(ModPotions.levitation.getId(), LEVITATION_TIME));
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!worldObj.isRemote && !isDead) {
			playSound(Reference.MCAssetVer + ":entity.shulker_bullet.hurt", 1, 1);
			((WorldServer) worldObj).func_147487_a/*spawnParticles*/("crit", posX, posY, posZ, 15, 0.2D, 0.2D, 0.2D, 0);
			destroy();
		}
		return true;
	}

	/**
	 * Unlike normal ones it does not get moved out of blocks.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
		setPosition(x, y, z);
		setRotation(yaw, pitch);
	}

	@Override
	public boolean canBeCollidedWith() {
		return true;
	}

	@Override
	public boolean isBurning() {
		return false;
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return distance < RENDER_DISTANCE * RENDER_DISTANCE;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return 1;
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 15728880;
	}
}
