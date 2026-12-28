package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.items.ItemTrident;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Stays an item: it can be picked up again after it has hit something, and Loyalty brings it back.
 */
public class EntityThrownTrident extends EntityArrow {

	private static final int LOYALTY = 17;
	private static final int FLAGS = 18;
	private static final int OWNER = 19;
	private static final byte FOIL_FLAG = 1;
	private static final byte RETURNING_FLAG = 2;

	private static final float WATER_DRAG = 0.8F;
	private static final float DRAG = 0.99F;
	private static final float GRAVITY = 0.05F;
	private static final int GROUND_TICKS_BEFORE_RETURN = 4;
	private static final int TICKS_WITHOUT_HITTING_OWNER = 5;

	private final OwnerReference owner = new OwnerReference();
	private ItemStack stack;
	/** It can not hit anything else then. */
	private boolean dealtDamage;

	public EntityThrownTrident(World world) {
		super(world);
		setSize(0.5F, 0.5F);
		setStack(new ItemStack(ModItems.TRIDENT.get()));
	}

	public EntityThrownTrident(World world, EntityLivingBase thrower, ItemStack stack, float speed) {
		super(world, thrower, speed / 1.5F);
		setStack(stack);
		owner.set(thrower);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(LOYALTY, (byte) 0);
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(OWNER, -1);
	}

	public ItemStack getStack() {
		return stack;
	}

	private void setStack(ItemStack stack) {
		this.stack = stack;
		dataWatcher.updateObject(LOYALTY, (byte) Math.min(ItemTrident.getLevel(ModEnchantments.loyalty, stack), Byte.MAX_VALUE));
		setFlag(FOIL_FLAG, stack.isItemEnchanted());
	}

	private boolean getFlag(byte flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setFlag(byte flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean isEnchanted() {
		return getFlag(FOIL_FLAG);
	}

	public boolean isReturning() {
		return getFlag(RETURNING_FLAG);
	}

	private int getLoyalty() {
		return dataWatcher.getWatchableObjectByte(LOYALTY);
	}

	@Override
	public void onUpdate() {
		if (!worldObj.isRemote) {
			updateReturning();
			if (isDead) {
				return;
			}
		}
		if (isReturning()) {
			super.onEntityUpdate();
			flyToOwner();
			return;
		}
		if (getLoyalty() > 0 && canBePickedUp == 1) {
			//It does not disappear
			ticksInGround = Math.min(ticksInGround, 100);
		}
		boolean flying = !inGround;
		double lastMotionX = motionX;
		double lastMotionY = motionY;
		double lastMotionZ = motionZ;
		super.onUpdate();
		if (!flying) {
			return;
		}
		setPosition(posX, posY, posZ);
		if (inGround) {
			if (!worldObj.isRemote) {
				onHitBlock(lastMotionX, lastMotionY, lastMotionZ);
			}
		} else if (isInWater() && !ConfigFunctions.enableModernEntityPhysics) {
			//Water slows arrows down much more
			motionX *= DRAG / WATER_DRAG;
			motionY = (motionY + GRAVITY) * DRAG / WATER_DRAG - GRAVITY;
			motionZ *= DRAG / WATER_DRAG;
		}
	}

	/**
	 * Arrows hit the first entity they find around their bounding box, and disappear. So this one looks for entities here, and hides
	 * the box from the arrow for the rest of the tick.
	 */
	@Override
	public void onEntityUpdate() {
		super.onEntityUpdate();
		if (!inGround) {
			if (!worldObj.isRemote && !dealtDamage) {
				List<Entity> targets = Utils.getEntitiesInPath(this, 0.3D, this::canHit);
				if (!targets.isEmpty()) {
					hit(targets.get(0));
				}
			}
			boundingBox.offset(0, -4096, 0);
		}
	}

	private boolean canHit(Entity entity) {
		boolean isOwnerOrMount = owner.isOwner(entity) || entity.riddenByEntity != null && owner.isOwner(entity.riddenByEntity);
		if (isOwnerOrMount && ticksExisted < TICKS_WITHOUT_HITTING_OWNER) {
			return false;
		}
		return !(entity instanceof EntityPlayer player) || !player.capabilities.disableDamage && !(shootingEntity instanceof EntityPlayer thrower && !thrower.canAttackPlayer(player));
	}

	private void hit(Entity target) {
		dealtDamage = true;
		float damage = ItemTrident.THROWN_DAMAGE;
		if (target instanceof EntityLivingBase living) {
			damage += ItemTrident.getImpalingDamage(stack, living);
		}
		DamageSource source = new EntityDamageSourceIndirect("trident", this, shootingEntity == null ? this : shootingEntity).setProjectile();
		boolean hurt = target.attackEntityFrom(source, damage);
		if (hurt) {
			if (target instanceof EntityLivingBase living && shootingEntity instanceof EntityLivingBase thrower) {
				EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, thrower);
			}
			boolean struck = strikeWithLightning(MathHelper.floor_double(target.posX), MathHelper.floor_double(target.boundingBox.minY + 0.01D), MathHelper.floor_double(target.posZ));
			if (struck && target instanceof EntityVillager && shootingEntity instanceof EntityPlayer player) {
				OverworldAdvancement.VERY_VERY_FRIGHTENING.award(player);
			}
		}
		if (hurt || !(target instanceof EntityEnderman)) {
			playSound(Reference.MCAssetVer + ":item.trident.hit", 1, 1);
			motionX *= -0.01D;
			motionY *= -0.1D;
			motionZ *= -0.01D;
			velocityChanged = true;
			isAirBorne = true;
		}
	}

	/**
	 * The tip is right in front of the block.
	 */
	private void onHitBlock(double directionX, double directionY, double directionZ) {
		double length = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
		if (length == 0) {
			return;
		}
		int x = MathHelper.floor_double(posX + directionX / length * 0.1D);
		int y = MathHelper.floor_double(posY + directionY / length * 0.1D);
		int z = MathHelper.floor_double(posZ + directionZ / length * 0.1D);
		if (worldObj.getBlock(x, y, z) instanceof BlockLightningRod) {
			strikeWithLightning(x, y + 1, z);
		}
	}

	private boolean strikeWithLightning(int x, int y, int z) {
		if (ItemTrident.getLevel(ModEnchantments.channeling, stack) == 0 || !worldObj.isThundering() || !worldObj.canBlockSeeTheSky(x, y, z)) {
			return false;
		}
		worldObj.addWeatherEffect(new EntityLightningBolt(worldObj, x + 0.5D, y, z + 0.5D));
		playSound(Reference.MCAssetVer + ":item.trident.thunder", 5, 1);
		return true;
	}

	/**
	 * Decides if it has to go back to its owner.
	 */
	private void updateReturning() {
		if (inGround && ticksInGround > GROUND_TICKS_BEFORE_RETURN) {
			dealtDamage = true;
		}
		boolean ownerDied = shootingEntity instanceof EntityLivingBase living && living.getHealth() <= 0;
		EntityLivingBase thrower = owner.get(worldObj);
		if (thrower != null && thrower.worldObj == worldObj) {
			shootingEntity = thrower;
			dataWatcher.updateObject(OWNER, thrower.getEntityId());
		} else {
			thrower = null;
		}
		if (getLoyalty() == 0 || !dealtDamage && !isReturning()) {
			return;
		}
		if (ownerDied || thrower instanceof EntityPlayer player && SpectatorMode.isSpectator(player)) {
			if (canBePickedUp == 1) {
				entityDropItem(stack.copy(), 0.1F);
			}
			setDead();
			return;
		}
		if (thrower == null) {
			stopReturning();
			return;
		}
		if (!isReturning()) {
			setFlag(RETURNING_FLAG, true);
			inGround = false;
			isAirBorne = true;
			playSound(Reference.MCAssetVer + ":item.trident.return", 10, 1);
		} else if (!(thrower instanceof EntityPlayer) && getEyes(thrower).distanceTo(Vec3.createVectorHelper(posX, posY, posZ)) < thrower.width + 1) {
			setDead();
		}
	}

	private void stopReturning() {
		if (isReturning()) {
			setFlag(RETURNING_FLAG, false);
			noClip = false;
			isAirBorne = true;
		}
	}

	private static Vec3 getEyes(Entity entity) {
		//The position of the player on its own client is already that of the eyes
		return Vec3.createVectorHelper(entity.posX, entity.boundingBox.minY + (entity instanceof EntityPlayer ? 1.62D : entity.getEyeHeight()), entity.posZ);
	}

	/**
	 * Through everything. Runs on both sides, because the server does not send the position often.
	 */
	private void flyToOwner() {
		Entity thrower = worldObj.isRemote ? worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(OWNER)) : shootingEntity;
		noClip = true;
		inGround = false;
		if (thrower != null) {
			int loyalty = getLoyalty();
			Vec3 way = Vec3.createVectorHelper(posX, posY, posZ).subtract(getEyes(thrower));
			posY += way.yCoord * 0.015D * loyalty;
			way = way.normalize();
			double acceleration = 0.05D * loyalty;
			motionX = motionX * 0.95D + way.xCoord * acceleration;
			motionY = motionY * 0.95D + way.yCoord * acceleration;
			motionZ = motionZ * 0.95D + way.zCoord * acceleration;
		}
		setPosition(posX + motionX, posY + motionY, posZ + motionZ);
		float yaw = (float) Math.toDegrees(Math.atan2(-motionX, -motionZ));
		float pitch = (float) Math.toDegrees(Math.atan2(motionY, MathHelper.sqrt_double(motionX * motionX + motionZ * motionZ)));
		rotationYaw = prevRotationYaw + MathHelper.wrapAngleTo180_float(yaw - prevRotationYaw) * 0.2F;
		rotationPitch = prevRotationPitch + MathHelper.wrapAngleTo180_float(pitch - prevRotationPitch) * 0.2F;
		motionX *= DRAG;
		motionY *= DRAG;
		motionZ *= DRAG;
	}

	/**
	 * Only who has thrown it can take it.
	 */
	@Override
	public void onCollideWithPlayer(EntityPlayer player) {
		if (worldObj.isRemote || isDead || !inGround && !isReturning() || arrowShake > 0 && !isReturning() || !owner.isEmpty() && !owner.isOwner(player)) {
			return;
		}
		if (canBePickedUp == 1 ? player.inventory.addItemStackToInventory(stack.copy()) : canBePickedUp == 2 && player.capabilities.isCreativeMode) {
			super.playSound("random.pop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1) * 2);
			player.onItemPickup(this, 1);
			setDead();
		}
	}

	@Override
	public void playSound(String name, float volume, float pitch) {
		super.playSound(name.equals("random.bowhit") ? Reference.MCAssetVer + ":item.trident.hit_ground" : name, volume, pitch);
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return true;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setTag("Trident", stack.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("DealtDamage", dealtDamage);
		owner.writeToNBT(nbt);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		ItemStack saved = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Trident"));
		if (saved != null) {
			setStack(saved);
		}
		dealtDamage = nbt.getBoolean("DealtDamage");
		owner.readFromNBT(nbt);
	}
}
