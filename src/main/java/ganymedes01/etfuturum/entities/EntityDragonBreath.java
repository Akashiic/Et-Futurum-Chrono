package ganymedes01.etfuturum.entities;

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

	private static final float START_RADIUS = 3;
	private static final float END_RADIUS = 7;
	private static final float MINIMUM_RADIUS = 0.5F;
	private static final float HEIGHT = 0.5F;
	private static final int DURATION = 600;
	private static final int WAITING_TIME = 20;
	private static final int CHECK_INTERVAL = 5;
	private static final int HURT_INTERVAL = 20;
	private static final int BURST_PARTICLES = 100;

	private final Map<Entity, Integer> victims = new HashMap<>();
	private EntityLivingBase owner;
	private int age;

	public EntityDragonBreath(World world) {
		super(world);
		noClip = true;
		setRadius(START_RADIUS);
	}

	public EntityDragonBreath(World world, EntityLivingBase owner) {
		this(world);
		this.owner = owner;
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
		if (age >= WAITING_TIME + DURATION || getRadius() < MINIMUM_RADIUS) {
			setDead();
			return;
		}
		if (age < WAITING_TIME) {
			return;
		}
		setRadius(getRadius() + (END_RADIUS - START_RADIUS) / DURATION);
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
				Potion.harm.affectEntity(owner, entity, 1, 0.5D);
			}
		}
	}

	private void spawnParticles() {
		if (ticksExisted == 1) {
			for (int i = 0; i < BURST_PARTICLES; i++) {
				spawnParticle(worldObj, posX + rand.nextGaussian(), posY + rand.nextDouble(), posZ + rand.nextGaussian());
			}
		}
		int count = MathHelper.ceiling_float_int((float) Math.PI * getRadius() * getRadius() / 5);
		for (int i = 0; i < count; i++) {
			double angle = rand.nextDouble() * Math.PI * 2;
			double distance = Math.sqrt(rand.nextDouble()) * getRadius();
			spawnParticle(worldObj, posX + Math.cos(angle) * distance, posY, posZ + Math.sin(angle) * distance);
		}
	}

	static void spawnParticle(World world, double x, double y, double z) {
		//The numbers are the color
		world.spawnParticle("mobSpell", x, y, z, 0.72D + world.rand.nextDouble() * 0.15D, 0, 0.82D + world.rand.nextDouble() * 0.15D);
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
		if (compound.hasKey(TAG_RADIUS)) {
			setRadius(compound.getFloat(TAG_RADIUS));
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		compound.setInteger(TAG_AGE, age);
		compound.setFloat(TAG_RADIUS, getRadius());
	}
}
