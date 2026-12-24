package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/**
 * The cloud that a dragon fireball leaves. It grows for half a minute, and hurts who stands in it once a second.
 */
public class EntityDragonBreath extends Entity {

	private static final int RADIUS_WATCHER = 16;
	private static final String TAG_AGE = "Age";
	private static final String TAG_RADIUS = "Radius";
	private static final String TAG_DURATION = "Duration";

	private static final float START_RADIUS = 3;
	private static final float END_RADIUS = 7;
	private static final float MINIMUM_RADIUS = 0.5F;
	private static final float HEIGHT = 0.5F;
	private static final int DURATION = 600;
	private static final int WAITING_TIME = 20;
	private static final int CHECK_INTERVAL = 5;
	private static final int HURT_INTERVAL = 20;
	private static final int BURST_PARTICLES = 200;
	private static final float WAITING_RADIUS = 0.2F;

	private final Map<Entity, Integer> victims = new HashMap<>();
	private EntityLivingBase owner;
	private int age;
	/** How long it hurts. */
	private int duration = DURATION;
	private boolean isFlame;

	public EntityDragonBreath(World world) {
		super(world);
		noClip = true;
		setRadius(START_RADIUS);
	}

	public EntityDragonBreath(World world, EntityLivingBase owner) {
		this(world);
		this.owner = owner;
	}

	/**
	 * What a dragon breathes on the ground, which doesn't grow and is weaker.
	 */
	public static EntityDragonBreath createFlame(World world, EntityLivingBase owner, float radius, int duration) {
		EntityDragonBreath flame = new EntityDragonBreath(world, owner);
		flame.setRadius(radius);
		flame.duration = duration;
		flame.isFlame = true;
		return flame;
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(RADIUS_WATCHER, START_RADIUS);
	}

	public float getRadius() {
		return dataWatcher.getWatchableObjectFloat(RADIUS_WATCHER);
	}

	public void setRadius(float radius) {
		dataWatcher.updateObject(RADIUS_WATCHER, radius);
		updateSize();
	}

	private void updateSize() {
		float size = getRadius() * 2;
		if (size != width) {
			//Entity#setSize would push it around
			width = size;
			height = HEIGHT;
			setPosition(posX, posY, posZ);
		}
	}

	/** When a bottle is filled with it. */
	public void takeBreath() {
		setRadius(getRadius() - MINIMUM_RADIUS);
	}

	@Override
	public void onUpdate() {
		onEntityUpdate();
		if (worldObj.isRemote) {
			updateSize();
			spawnParticles();
			return;
		}
		age++;
		if (age >= WAITING_TIME + duration || getRadius() < MINIMUM_RADIUS) {
			setDead();
			return;
		}
		if (age < WAITING_TIME) {
			return;
		}
		if (!isFlame) {
			setRadius(getRadius() + (END_RADIUS - START_RADIUS) / DURATION);
		}
		if (age % CHECK_INTERVAL == 0) {
			hurtVictims();
		}
	}

	private void hurtVictims() {
		victims.values().removeIf(time -> age >= time);
		for (EntityLivingBase entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox)) {
			double x = entity.posX - posX;
			double z = entity.posZ - posZ;
			if (entity.isEntityAlive() && !(entity instanceof EntityDragon) && x * x + z * z <= getRadius() * getRadius() && !victims.containsKey(entity)) {
				victims.put(entity, age + HURT_INTERVAL);
				Potion.harm.affectEntity(owner, entity, isFlame ? 0 : 1, 0.5D);
			}
		}
	}

	private void spawnParticles() {
		//It only grows after the time it waits
		boolean waits = getRadius() == START_RADIUS;
		if (waits && ticksExisted == 1) {
			for (int i = 0; i < BURST_PARTICLES; i++) {
				double angle = rand.nextDouble() * Math.PI * 2;
				double speed = rand.nextDouble() * 4;
				double x = Math.cos(angle) * speed;
				double z = Math.sin(angle) * speed;
				//The faster it flies to the sides, the faster it rises too
				double y = (0.01D + rand.nextDouble() * 0.5D - 0.1D) * speed + 0.1D;
				CustomParticles.spawnDragonBreath(worldObj, posX + x * 0.1D, posY + 0.3D, posZ + z * 0.1D, x * speed, y, z * speed);
			}
		}
		if (waits && rand.nextBoolean()) {
			return;
		}
		float radius = waits ? WAITING_RADIUS : getRadius();
		int count = waits ? 2 : MathHelper.ceiling_float_int((float) Math.PI * radius * radius);
		for (int i = 0; i < count; i++) {
			double angle = rand.nextDouble() * Math.PI * 2;
			double distance = Math.sqrt(rand.nextDouble()) * radius;
			double x = waits ? 0 : (0.5D - rand.nextDouble()) * 0.15D;
			double z = waits ? 0 : (0.5D - rand.nextDouble()) * 0.15D;
			CustomParticles.spawnDragonBreath(worldObj, posX + Math.cos(angle) * distance, posY, posZ + Math.sin(angle) * distance, x, waits ? 0 : 0.01D, z);
		}
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		//Stays where it is
	}

	@Override
	public void addVelocity(double x, double y, double z) {
		//Stays where it is
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		age = compound.getInteger(TAG_AGE);
		isFlame = compound.hasKey(TAG_DURATION);
		duration = isFlame ? compound.getInteger(TAG_DURATION) : DURATION;
		if (compound.hasKey(TAG_RADIUS)) {
			setRadius(compound.getFloat(TAG_RADIUS));
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		compound.setInteger(TAG_AGE, age);
		if (isFlame) {
			compound.setInteger(TAG_DURATION, duration);
		}
		compound.setFloat(TAG_RADIUS, getRadius());
	}
}
