package ganymedes01.etfuturum.entities;

import com.google.common.collect.ImmutableSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockFrostedIce;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.handlers.EffectHandler;
import ganymedes01.etfuturum.core.handlers.GoldenDandelionHandler;
import ganymedes01.etfuturum.entities.ai.CubeMoveHelper;
import ganymedes01.etfuturum.entities.ai.CubeTasks;
import ganymedes01.etfuturum.items.ItemMobBucket;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import java.util.Set;

/**
 * Hops around like a slime. An adult absorbs a block, then it lies still like a ball that players can push and hit, see {@link SulfurCubeArchetype}.
 */
public class EntitySulfurCube extends EntityAgeable implements IBucketable {

	private static final int BLOCK_ID = 16;
	private static final int FUSE_ID = 17;

	private static final String BLOCK_TAG = "AbsorbedBlock";
	private static final String AGE_TAG = "Age";
	private static final String AGE_LOCKED_TAG = "AgeLocked";

	private static final float SIZE = 0.98F;
	private static final int BABY_AGE = -24000;
	private static final int FUSE = 120;
	private static final float EXPLOSION_POWER = 3;
	private static final int PICKUP_DELAY = 100;
	private static final int FREEZE_RADIUS = 3;

	private static final double PUSH_RANGE = 1.3D;
	private static final double MAX_PUSH_SPEED = 0.5D;

	private static final double GRAVITY = 0.08D;
	/**
	 * Cubes with a block sink slower in liquids than other mobs.
	 */
	private static final double LESS_GRAVITY_IN_LIQUID = 0.015D;
	private static final double BUOYANCY = 0.04D;

	private static final DamageSource HOT = new DamageSource("sulfurCubeHot").setFireDamage();
	/**
	 * What doesn't hurt a cube with a block, besides mobs, projectiles and explosions.
	 */
	private static final Set<String> HARMLESS = ImmutableSet.of("fall", "cactus", "anvil", "fallingBlock", "stalactite", "stalagmite", "sweetBerryBush", "dryout", "etfuturum.freeze",
			"hotFloor", "sulfurCubeHot");

	private int pickupTimer;
	private int fuse = -1;

	private int pushSoundTimer;
	private int pusherId;
	private int pusherTick;
	private Vec3 pusherPosition;
	private Entity lastAttacker;
	private float lastAttackDamage;
	private int lastAttackTick = -1;
	private int frozenX;
	private int frozenY;
	private int frozenZ;
	private boolean hasFrozen;

	private boolean wasOnGround;
	private float targetSquish;
	public float squish;
	public float prevSquish;

	public EntitySulfurCube(World world) {
		super(world);
		setSize(SIZE, SIZE);
		moveHelper = new CubeMoveHelper(this);
		CubeTasks.addTo(this);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObjectByDataType(BLOCK_ID, 5);
		dataWatcher.addObject(FUSE_ID, -1);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		updateAttributes(false);
	}

	private void updateAttributes(boolean child) {
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(child ? 4 : 8);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(child ? 0.3D : 0.4D);
	}

	public CubeMoveHelper getCubeMoveHelper() {
		return (CubeMoveHelper) moveHelper;
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	public void setGrowingAge(int age) {
		boolean wasChild = isChild();
		super.setGrowingAge(age);
		if (worldObj.isRemote || wasChild == isChild()) {
			return;
		}
		updateAttributes(!wasChild);
		setHealth(wasChild ? getMaxHealth() : Math.min(getHealth(), getMaxHealth()));
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntitySulfurCube(worldObj);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		return AgeableGroupData.join(this, super.onSpawnWithEgg(data), 0.05F);
	}

	/**
	 * They count as monsters, but they also live in peaceful worlds.
	 */
	@Override
	public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
		return type == EnumCreatureType.monster && !(forSpawnCount && (hasBlock() || isNoDespawnRequired()));
	}

	@Override
	protected boolean canDespawn() {
		return !hasBlock();
	}

	public ItemStack getBlock() {
		return dataWatcher.getWatchableObjectItemStack(BLOCK_ID);
	}

	private void setBlock(ItemStack stack) {
		dataWatcher.updateObject(BLOCK_ID, stack);
		dataWatcher.setObjectWatched(BLOCK_ID);
		hasFrozen = false;
	}

	public boolean hasBlock() {
		return getBlock() != null;
	}

	/**
	 * @return How it moves, or null without a block
	 */
	public SulfurCubeArchetype getArchetype() {
		ItemStack block = getBlock();
		if (block == null) {
			return null;
		}
		SulfurCubeArchetype archetype = SulfurCubeArchetype.of(block);
		return archetype == null ? SulfurCubeArchetype.REGULAR : archetype;
	}

	public boolean canPickUpBlocks() {
		return !isChild() && !hasBlock() && pickupTimer <= 0 && isEntityAlive();
	}

	/**
	 * Lets an adult absorb one of these blocks, it spits out the one it had.
	 *
	 * @return If it did, then the caller takes the item away
	 */
	public boolean absorb(ItemStack stack) {
		if (isChild() || isPrimed() || !isEntityAlive() || SulfurCubeArchetype.of(stack) == null) {
			return false;
		}
		ItemStack old = getBlock();
		if (old != null && old.isItemEqual(stack)) {
			return false;
		}
		if (!worldObj.isRemote) {
			if (old != null) {
				entityDropItem(old, height);
			}
			absorbOne(stack);
		}
		return true;
	}

	private void absorbOne(ItemStack stack) {
		ItemStack block = stack.copy();
		block.stackSize = 1;
		setBlock(block);
		playSound("absorb");
	}

	public boolean canBeSheared() {
		return hasBlock() && !isPrimed() && isEntityAlive();
	}

	public void shear() {
		ItemStack block = getBlock();
		setBlock(null);
		entityDropItem(block, height);
		playSound("eject");
		pickupTimer = PICKUP_DELAY;
	}

	public boolean isPrimed() {
		return dataWatcher.getWatchableObjectInt(FUSE_ID) >= 0;
	}

	/**
	 * @return The ticks until it explodes
	 */
	public int getFuse() {
		return fuse;
	}

	public boolean canExplode() {
		return getArchetype() == SulfurCubeArchetype.EXPLOSIVE && !isPrimed() && isEntityAlive();
	}

	/**
	 * @param soon If another explosion lit it
	 */
	public void prime(boolean soon) {
		if (!ModernGameRule.TNT_EXPLODES.isEnabled(worldObj)) {
			return;
		}
		setFuse(soon ? rand.nextInt(FUSE / 4) + FUSE / 8 : FUSE);
		playSound("game.tnt.primed", 1, 1);
	}

	private void setFuse(int fuse) {
		this.fuse = fuse;
		dataWatcher.updateObject(FUSE_ID, fuse);
	}

	private void explode() {
		clearLeashed(true, true);
		if (!worldObj.isRemote) {
			EffectHandler.onRemoved(this);
		}
		setDead();
		if (!ModernGameRule.TNT_EXPLODES.isEnabled(worldObj)) {
			return;
		}
		worldObj.newExplosion(this, posX, posY + height / 16, posZ, EXPLOSION_POWER, false, worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
	}

	private void playSound(String name) {
		playSound(Reference.MCAssetVer + ":entity.sulfur_cube." + name, getSoundVolume(), getSoundPitch());
	}

	private String getSound(String name) {
		return Reference.MCAssetVer + (isChild() ? ":entity.small_sulfur_cube." : ":entity.sulfur_cube.") + name;
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	public void playJumpSound() {
		playSound(getSound("jump"), getSoundVolume(), getSoundPitch());
	}

	@Override
	protected float getSoundVolume() {
		return isChild() ? 0.4F : 0.8F;
	}

	@Override
	protected float getSoundPitch() {
		return ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1) * (isChild() ? 1.4F : 0.8F);
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		if (!hasBlock()) {
			super.func_145780_a(x, y, z, block);
		}
	}

	@Override
	public float getEyeHeight() {
		return height * 0.357F;
	}

	@Override
	public boolean allowLeashing() {
		return hasBlock() && super.allowLeashing();
	}

	@Override
	public boolean canBreatheUnderwater() {
		return hasBlock();
	}

	@Override
	public void onUpdate() {
		tickFuse();
		if (isDead) {
			return;
		}
		stepHeight = hasBlock() ? 0 : 0.5F;
		prevSquish = squish;
		squish += (targetSquish - squish) * 0.5F;
		super.onUpdate();
		if (onGround && !wasOnGround) {
			land();
			targetSquish = -0.5F;
		} else if (!onGround && wasOnGround) {
			targetSquish = 1;
		}
		wasOnGround = onGround;
		targetSquish *= 0.6F;
	}

	private void land() {
		if (worldObj.isRemote) {
			spawnGoo();
			return;
		}
		String sound = isChild() || !hasBlock() ? getSound("squish") : getSound("bounce");
		playSound(sound, getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1) / 0.8F);
	}

	@SideOnly(Side.CLIENT)
	private void spawnGoo() {
		for (int i = 0; i < width * 32; i++) {
			float angle = rand.nextFloat() * (float) Math.PI * 2;
			float distance = width * (rand.nextFloat() * 0.5F + 0.5F);
			CustomParticles.spawnSulfurCubeGoo(worldObj, posX + MathHelper.sin(angle) * distance, boundingBox.minY, posZ + MathHelper.cos(angle) * distance);
		}
	}

	private void tickFuse() {
		if (worldObj.isRemote) {
			if (fuse > 0) {
				fuse--;
			} else if (fuse < 0) {
				fuse = dataWatcher.getWatchableObjectInt(FUSE_ID);
			}
			return;
		}
		if (fuse > 0) {
			fuse--;
		}
		if (fuse == 0) {
			explode();
		} else if (canExplode() && worldObj.isBlockIndirectlyGettingPowered(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ))) {
			prime(false);
		}
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote || !isEntityAlive()) {
			return;
		}
		if (pushSoundTimer > 0) {
			pushSoundTimer--;
		}
		if (pickupTimer > 0) {
			pickupTimer--;
		} else if (ticksExisted % 3 == 0 && canPickUpBlocks() && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			pickUpBlock();
		}
		if (getArchetype() == SulfurCubeArchetype.COLD) {
			freezeWater();
		}
	}

	private void pickUpBlock() {
		for (Object entity : worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 0, 1))) {
			EntityItem item = (EntityItem) entity;
			if (canAbsorb(item)) {
				absorbOne(item.getEntityItem());
				if (item.getEntityItem().getItem() == Item.getItemFromBlock(Blocks.tnt) && item.func_145800_j/*getThrower*/() != null) {
					EntityPlayer thrower = worldObj.getPlayerEntityByName(item.func_145800_j/*getThrower*/());
					if (thrower != null) {
						OverworldAdvancement.UH_OH.award(thrower);
					}
				}
				onItemPickup(item, 1);
				ItemStack rest = item.getEntityItem().copy();
				if (--rest.stackSize <= 0) {
					item.setDead();
				} else {
					item.setEntityItemStack(rest);
				}
				return;
			}
		}
	}

	public static boolean canAbsorb(EntityItem item) {
		return item.isEntityAlive() && item.delayBeforeCanPickup <= 0 && SulfurCubeArchetype.of(item.getEntityItem()) != null;
	}

	/**
	 * Freezes the water below it when it comes to another block.
	 */
	private void freezeWater() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		if (!onGround || ridingEntity != null || hasFrozen && x == frozenX && y == frozenY && z == frozenZ || !ModBlocks.FROSTED_ICE.isEnabled()) {
			return;
		}
		hasFrozen = true;
		frozenX = x;
		frozenY = y;
		frozenZ = z;
		BlockFrostedIce.freezeWater(this, FREEZE_RADIUS);
	}

	@Override
	protected void updateAITasks() {
		if (!hasBlock()) {
			super.updateAITasks();
			return;
		}
		entityAge = 0;
		setJumping(false);
		setAIMoveSpeed(0);
		rotationYaw = rotationYawHead = Math.round(rotationYaw / 90) * 90;
	}

	/**
	 * The body always looks where the head does.
	 */
	@Override
	protected float func_110146_f/*updateDistance*/(float yaw, float distance) {
		renderYawOffset = rotationYaw;
		return distance;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		SulfurCubeArchetype archetype = getArchetype();
		if (archetype == null) {
			super.moveEntityWithHeading(strafe, forward);
			return;
		}
		if (isInWater() || handleLavaMovement()) {
			moveInLiquid(archetype);
			return;
		}
		float friction = 1;
		if (onGround) {
			friction = archetype.getFriction(worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ)).slipperiness);
		}
		moveEntity(motionX, motionY, motionZ);
		if (!worldObj.isRemote || worldObj.blockExists(MathHelper.floor_double(posX), 0, MathHelper.floor_double(posZ))) {
			motionY -= GRAVITY;
		}
		motionX *= friction * archetype.airDrag;
		motionY *= archetype.airDrag;
		motionZ *= friction * archetype.airDrag;
		prevLimbSwingAmount = limbSwingAmount = 0;
	}

	private void moveInLiquid(SulfurCubeArchetype archetype) {
		Material liquid = isInWater() ? Material.water : Material.lava;
		super.moveEntityWithHeading(0, 0);
		if (liquid == Material.lava || !ConfigEntities.enableModernMobSwimming) {
			motionY += LESS_GRAVITY_IN_LIQUID;
		}
		if (archetype.buoyant) {
			double immersion = getLiquidHeight(liquid) - height * 0.2D + 0.2D * MathHelper.sin(ticksExisted * 0.4F);
			if (immersion > 0) {
				motionY += Math.min(1, immersion) * BUOYANCY;
			}
		}
	}

	/**
	 * @return How far the liquid reaches above the bottom of the cube
	 */
	private double getLiquidHeight(Material liquid) {
		double top = boundingBox.minY;
		int maxY = MathHelper.floor_double(boundingBox.maxY);
		for (int x = MathHelper.floor_double(boundingBox.minX); x <= MathHelper.floor_double(boundingBox.maxX); x++) {
			for (int z = MathHelper.floor_double(boundingBox.minZ); z <= MathHelper.floor_double(boundingBox.maxZ); z++) {
				for (int y = maxY; y >= MathHelper.floor_double(boundingBox.minY); y--) {
					if (worldObj.getBlock(x, y, z).getMaterial() == liquid) {
						boolean full = worldObj.getBlock(x, y + 1, z).getMaterial() == liquid;
						top = Math.max(top, full ? y + 1 : y + 1 - BlockLiquid.getLiquidHeightPercent(worldObj.getBlockMetadata(x, y, z)));
						break;
					}
				}
			}
		}
		return top - boundingBox.minY;
	}

	/**
	 * With a block it bounces off what it hits.
	 */
	@Override
	public void moveEntity(double x, double y, double z) {
		SulfurCubeArchetype archetype = getArchetype();
		double speedX = motionX;
		double speedY = motionY;
		double speedZ = motionZ;
		double oldY = boundingBox.minY;
		boolean inWeb = isInWeb;
		super.moveEntity(x, y, z);
		if (archetype == null || inWeb) {
			return;
		}
		if (isCollidedHorizontally) {
			if (motionX == 0) {
				motionX = -speedX * archetype.bounciness;
			}
			if (motionZ == 0) {
				motionZ = -speedZ * archetype.bounciness;
			}
		}
		if (isCollidedVertically && motionY == 0 && (speedY > 0 || -speedY > GRAVITY)) {
			double moved = (boundingBox.minY - oldY) / speedY;
			motionY = (moved * GRAVITY - speedY) * (1 - moved + moved * archetype.airDrag) * archetype.bounciness;
		}
	}

	@Override
	protected void fall(float distance) {
		if (!hasBlock()) {
			super.fall(distance);
		}
	}

	private static boolean isHarmless(DamageSource source) {
		if (source.isExplosion() || HARMLESS.contains(source.damageType)) {
			return true;
		}
		return source instanceof EntityDamageSource && source.getEntity() != null && !source.isMagicDamage() && !source.isFireDamage() && !source.isDamageAbsolute();
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!hasBlock() || worldObj.isRemote || !isEntityAlive()) {
			return super.attackEntityFrom(source, amount);
		}
		boolean harmless = isHarmless(source);
		if (harmless && (isEntityInvulnerable() || ForgeHooks.onLivingAttack(this, source, amount))) {
			return false;
		}
		if (canExplode()) {
			if (source.isFireDamage() || source.getSourceOfDamage() instanceof EntityArrow && source.getSourceOfDamage().isBurning()) {
				prime(false);
			} else if (source.isExplosion()) {
				prime(true);
			}
		}
		if (!harmless) {
			return (!isPrimed() || source == DamageSource.outOfWorld) && super.attackEntityFrom(source, amount);
		}
		if (!source.isExplosion() && source.getEntity() != null) {
			hit(source, amount);
		}
		return true;
	}

	private void hit(DamageSource source, float damage) {
		Entity attacker = source.getEntity();
		Entity direct = source.getSourceOfDamage() == null ? attacker : source.getSourceOfDamage();
		double x = direct.posX - posX;
		double z = direct.posZ - posZ;
		if (direct instanceof IProjectile || direct != attacker && direct.motionX * direct.motionX + direct.motionZ * direct.motionZ > 0) {
			x = -direct.motionX;
			z = -direct.motionZ;
		}
		lastAttacker = attacker;
		lastAttackDamage = damage;
		lastAttackTick = ticksExisted;
		if (attacker instanceof EntityLivingBase) {
			hit((EntityLivingBase) attacker, x, z, MathHelper.sqrt_float(damage));
		} else {
			knockBack(attacker, damage, x, z);
		}
	}

	/**
	 * Where the cube flies depends on where the attacker looks, and on where they stand.
	 *
	 * @param x Where the hit comes from
	 */
	private void hit(EntityLivingBase attacker, double x, double z, float strength) {
		SulfurCubeArchetype archetype = getArchetype();
		Vec3 look = attacker.getLookVec();
		if (look == null) {
			look = attacker.getLook(1);
		}
		double eyeY = attacker.boundingBox.minY + attacker.getEyeHeight();
		double toX = posX - attacker.posX;
		double toZ = posZ - attacker.posZ;

		double angle = Math.atan2(look.xCoord * toZ - look.zCoord * toX, look.xCoord * toX + look.zCoord * toZ) * 1.6D;
		double directionX = x * Math.cos(angle) - z * Math.sin(angle);
		double directionZ = z * Math.cos(angle) + x * Math.sin(angle);

		double distance = Math.sqrt(toX * toX + toZ * toZ);
		double top = getSlope(distance, boundingBox.maxY - eyeY);
		double bottom = getSlope(distance, boundingBox.minY - eyeY);
		double transfer = (MathHelper.clamp_double((look.yCoord - top) / (bottom - top), 0, 1) * 2 - 1) * 0.5D;
		double horizontal = archetype.horizontalPower * (1 - transfer);
		double vertical = archetype.verticalPower * (1 + transfer);

		double tilt = 0.8D * Math.atan2(attacker.boundingBox.minY - boundingBox.minY, distance);
		double tiltedHorizontal = horizontal * Math.cos(tilt) + vertical * Math.sin(tilt);
		double tiltedVertical = vertical * Math.cos(tilt) - horizontal * Math.sin(tilt);
		double ratio = Math.max(1, Math.max(Math.abs(tiltedHorizontal) / archetype.horizontalPower, Math.abs(tiltedVertical) / archetype.verticalPower));

		double factor = strength * (1 - archetype.knockbackResistance) / ratio;
		horizontal = tiltedHorizontal * factor * 0.4D;
		double length = Math.sqrt(directionX * directionX + directionZ * directionZ);
		if (length > 1.0E-4D) {
			motionX -= directionX / length * horizontal;
			motionZ -= directionZ / length * horizontal;
		}
		motionY += tiltedVertical * factor * 1.2D;
		isAirBorne = true;
		playSound(Reference.MCAssetVer + ":" + archetype.hitSound, getSoundVolume(), getSoundPitch());
	}

	private static double getSlope(double horizontal, double vertical) {
		return vertical / Math.max(Math.sqrt(horizontal * horizontal + vertical * vertical), 1.0E-4D);
	}

	/**
	 * Right after a hit it is called for sprinting and for enchantments, these make the hit stronger.
	 */
	@Override
	public void addVelocity(double x, double y, double z) {
		if (!worldObj.isRemote && y > 0 && lastAttackTick == ticksExisted && hasBlock() && lastAttacker instanceof EntityLivingBase) {
			hit((EntityLivingBase) lastAttacker, -x, -z, MathHelper.sqrt_float(lastAttackDamage) * MathHelper.sqrt_double(x * x + z * z) * 0.25F);
			return;
		}
		super.addVelocity(x, y, z);
	}

	/**
	 * Players push it with a block, the faster they are the more.
	 */
	@Override
	public void onCollideWithPlayer(EntityPlayer player) {
		SulfurCubeArchetype archetype = getArchetype();
		if (worldObj.isRemote || archetype == null || !isEntityAlive()) {
			return;
		}
		Entity pusher = player;
		while (pusher.ridingEntity != null) {
			pusher = pusher.ridingEntity;
		}
		double speed = getPusherSpeed(pusher);
		double x = posX - pusher.posX;
		double z = posZ - pusher.posZ;
		double distance = Math.sqrt(x * x + z * z);
		if (distance >= PUSH_RANGE || pusher.boundingBox.minY > boundingBox.maxY || pusher.boundingBox.maxY <= boundingBox.minY) {
			return;
		}
		double strength = Math.max(0, 1 - archetype.knockbackResistance);
		speed = Math.min(speed * 2 * (pusher == player ? 0.3D : 0.16D), MAX_PUSH_SPEED) * strength;
		if (speed > 0 && distance > 1.0E-4D) {
			double pushX = x / distance * speed;
			double pushY = onGround ? 0.3D * speed : 0;
			double pushZ = z / distance * speed;
			motionX += pushX;
			motionY += pushY;
			motionZ += pushZ;
			isAirBorne = true;
			if (pushSoundTimer <= 0 && pushX * pushX + pushY * pushY + pushZ * pushZ > archetype.pushSoundThreshold * archetype.pushSoundThreshold) {
				pushSoundTimer = archetype.pushSoundCooldown;
				playSound(Reference.MCAssetVer + ":" + archetype.pushSound, 1, 1);
			}
		}
		burn(player);
	}

	/**
	 * The server doesn't know the motion of players, so it is how far they came since the last tick.
	 */
	private double getPusherSpeed(Entity pusher) {
		int ticks = ticksExisted - pusherTick;
		if (pusherId == pusher.getEntityId() && ticks == 0) {
			return 0;
		}
		double speed = 0;
		if (pusherId == pusher.getEntityId() && pusherPosition != null && ticks < 5) {
			speed = pusherPosition.distanceTo(Vec3.createVectorHelper(pusher.posX, pusher.posY, pusher.posZ)) / ticks;
		}
		pusherId = pusher.getEntityId();
		pusherTick = ticksExisted;
		pusherPosition = Vec3.createVectorHelper(pusher.posX, pusher.posY, pusher.posZ);
		return speed;
	}

	private void burn(Entity entity) {
		if (getArchetype() == SulfurCubeArchetype.HOT) {
			entity.attackEntityFrom(HOT, 1);
		}
	}

	@Override
	protected void collideWithEntity(Entity entity) {
		super.collideWithEntity(entity);
		if (!worldObj.isRemote) {
			burn(entity);
		}
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held == null || !isEntityAlive()) {
			return super.interact(player);
		}
		if (isChild()) {
			return feed(player, held) || super.interact(player);
		}
		if (isPrimed()) {
			return false;
		}
		if (canExplode() && (held.getItem() == Items.flint_and_steel || held.getItem() == Items.fire_charge)) {
			if (!worldObj.isRemote) {
				if (!ModernGameRule.TNT_EXPLODES.isEnabled(worldObj)) {
					return false;
				}
				prime(false);
				if (held.getItem() == Items.flint_and_steel) {
					worldObj.playSoundAtEntity(this, "fire.ignite", 1, rand.nextFloat() * 0.4F + 0.8F);
					held.damageItem(1, player);
				} else {
					worldObj.playSoundAtEntity(this, "mob.ghast.fireball", 1, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
					useUp(player, held);
				}
			}
			return true;
		}
		if (held.getItem() == Items.shears && canBeSheared()) {
			if (!worldObj.isRemote) {
				shear();
				held.damageItem(1, player);
			}
			return true;
		}
		if (SulfurCubeArchetype.of(held) != null) {
			if (!absorb(held)) {
				return false;
			}
			if (!worldObj.isRemote) {
				if (held.getItem() == Item.getItemFromBlock(Blocks.tnt)) {
					OverworldAdvancement.UH_OH.award(player);
				}
				useUp(player, held);
			}
			return true;
		}
		return ItemMobBucket.catchMob(player, this, ModItems.SULFUR_CUBE_BUCKET) || super.interact(player);
	}

	private boolean feed(EntityPlayer player, ItemStack held) {
		if (!isFood(held) || GoldenDandelionHandler.isLocked(this)) {
			return false;
		}
		if (!worldObj.isRemote) {
			useUp(player, held);
			playSound(getSound("eat"), getSoundVolume(), getSoundPitch());
			addGrowth((int) (-getGrowingAge() / 20 * 0.1F));
		}
		return true;
	}

	/**
	 * @return If it follows players with this item
	 */
	public boolean isTemptedBy(ItemStack stack) {
		return isChild() ? isFood(stack) : SulfurCubeArchetype.of(stack) != null;
	}

	private static boolean isFood(ItemStack stack) {
		return stack.getItem() == Items.slime_ball;
	}

	private static void useUp(EntityPlayer player, ItemStack held) {
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	@Override
	protected void dropEquipment(boolean recentlyHit, int looting) {
		super.dropEquipment(recentlyHit, looting);
		if (hasBlock()) {
			entityDropItem(getBlock(), 0);
			setBlock(null);
		}
	}

	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return isChild() ? 0 : 1 + rand.nextInt(2);
	}

	/**
	 * Splits an adult when it is gone after its death.
	 */
	@Override
	public void setDead() {
		if (!worldObj.isRemote && !isDead && getHealth() <= 0 && !isChild() && !isPrimed()) {
			for (int i = 0; i < 2; i++) {
				EntitySulfurCube child = new EntitySulfurCube(worldObj);
				child.setGrowingAge(BABY_AGE);
				if (hasCustomNameTag()) {
					child.setCustomNameTag(getCustomNameTag());
				}
				if (isNoDespawnRequired()) {
					child.func_110163_bv/*enablePersistence*/();
				}
				child.setLocationAndAngles(posX + (i - 0.5F) * width / 2, posY + 0.5D, posZ - width / 4, rand.nextFloat() * 360, 0);
				worldObj.spawnEntityInWorld(child);
			}
		}
		super.setDead();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		writeBlock(nbt);
		nbt.setInteger("PickupTimer", pickupTimer);
		nbt.setInteger("Fuse", fuse);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		readBlock(nbt);
		pickupTimer = nbt.getInteger("PickupTimer");
		setFuse(nbt.hasKey("Fuse") ? nbt.getInteger("Fuse") : -1);
		wasOnGround = onGround;
	}

	private void writeBlock(NBTTagCompound nbt) {
		if (hasBlock()) {
			nbt.setTag(BLOCK_TAG, getBlock().writeToNBT(new NBTTagCompound()));
		}
	}

	private void readBlock(NBTTagCompound nbt) {
		setBlock(readContent(nbt));
	}

	/**
	 * @param nbt Of a cube, or of a bucket
	 * @return Its block, or null
	 */
	public static ItemStack readContent(NBTTagCompound nbt) {
		return nbt.hasKey(BLOCK_TAG) ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(BLOCK_TAG)) : null;
	}

	@Override
	public void writeToBucket(NBTTagCompound nbt) {
		writeBlock(nbt);
		nbt.setInteger(AGE_TAG, getGrowingAge());
		nbt.setBoolean(AGE_LOCKED_TAG, GoldenDandelionHandler.isLocked(this));
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
		readBlock(nbt);
		setGrowingAge(nbt.getInteger(AGE_TAG));
		GoldenDandelionHandler.setLocked(this, nbt.getBoolean(AGE_LOCKED_TAG));
	}
}
