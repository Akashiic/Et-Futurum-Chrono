package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import ganymedes01.etfuturum.items.ItemLingeringPotion;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The cloud of a lingering potion, or of a creeper that had effects.
 */
public class EntityLingeringEffect extends Entity implements IEntityAdditionalSpawnData {

	private static final int RADIUS_WATCHER = 16;
	private static final int WAITING_WATCHER = 17;
	private static final String TAG_AGE = "Ticks";
	private static final String TAG_RADIUS = "Radius";
	private static final String TAG_DURATION = "Duration";
	private static final String TAG_SHRINKING = "RadiusPerTick";
	private static final String TAG_COLOR = "colorOverride";
	private static final String TAG_POTION = "Potion";

	private static final float START_RADIUS = 3;
	private static final float MINIMUM_RADIUS = 0.5F;
	private static final float RADIUS_ON_USE = 0.5F;
	private static final float HEIGHT = 0.5F;
	private static final float WAITING_RADIUS = 0.2F;
	private static final int DURATION = 600;
	private static final int WAITING_TIME = 10;
	private static final int CHECK_INTERVAL = 5;
	private static final int REAPPLICATION_DELAY = 20;
	private static final int WHITE = 0xFFFFFF;

	private final Map<Entity, Integer> victims = new HashMap<>();
	private EntityLivingBase thrower;
	private ItemStack stack;
	private int colorOverride;
	private int age;
	private int duration;
	private float radiusPerTick;

	public EntityLingeringEffect(World world) {
		super(world);
		noClip = true;
		setSpread(START_RADIUS, DURATION);
	}

	public EntityLingeringEffect(World world, EntityLingeringPotion potion) {
		this(world, potion.getStack(), potion.getThrower());
		setPosition(potion.posX, potion.posY, potion.posZ);
	}

	public EntityLingeringEffect(World world, ItemStack stack, EntityLivingBase thrower) {
		this(world);
		this.stack = stack;
		this.thrower = thrower;
	}

	public void setColorOverride(int color) {
		colorOverride = color;
	}

	/**
	 * @param radius   At the start, it gets smaller until the time is over
	 * @param duration In ticks
	 */
	public final void setSpread(float radius, int duration) {
		setRadius(radius);
		this.duration = duration;
		radiusPerTick = radius / duration;
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(RADIUS_WATCHER, START_RADIUS);
		dataWatcher.addObject(WAITING_WATCHER, (byte) 1);
	}

	public float getRadius() {
		return dataWatcher.getWatchableObjectFloat(RADIUS_WATCHER);
	}

	private void setRadius(float radius) {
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

	private boolean isWaiting() {
		return dataWatcher.getWatchableObjectByte(WAITING_WATCHER) != 0;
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
		if (stack == null || age - WAITING_TIME >= duration) {
			setDead();
			return;
		}
		if (age < WAITING_TIME) {
			return;
		}
		dataWatcher.updateObject(WAITING_WATCHER, (byte) 0);
		if (shrink(radiusPerTick) && age % CHECK_INTERVAL == 0) {
			affectVictims();
		}
	}

	/**
	 * @return If there is something left of it
	 */
	private boolean shrink(float amount) {
		float radius = getRadius() - amount;
		if (radius < MINIMUM_RADIUS) {
			setDead();
			return false;
		}
		setRadius(radius);
		return true;
	}

	private void affectVictims() {
		victims.values().removeIf(time -> age >= time);
		List<PotionEffect> effects = getEffects();
		if (effects.isEmpty()) {
			return;
		}
		for (EntityLivingBase entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox)) {
			double x = entity.posX - posX;
			double z = entity.posZ - posZ;
			if (victims.containsKey(entity) || !entity.isEntityAlive() || x * x + z * z > getRadius() * getRadius() || effects.stream().noneMatch(entity::isPotionApplicable)) {
				continue;
			}
			victims.put(entity, age + REAPPLICATION_DELAY);
			for (PotionEffect effect : effects) {
				Potion potion = Potion.potionTypes[effect.getPotionID()];
				if (potion.isInstant()) {
					potion.affectEntity(thrower, entity, effect.getAmplifier(), 0.5D);
				} else {
					entity.addPotionEffect(new PotionEffect(effect));
				}
			}
			if (!shrink(RADIUS_ON_USE)) {
				return;
			}
		}
	}

	private List<PotionEffect> getEffects() {
		return ItemLingeringPotion.getCloudEffects(stack);
	}

	private void spawnParticles() {
		boolean waits = isWaiting();
		if (stack == null || waits && rand.nextBoolean()) {
			return;
		}
		int color = colorOverride > 0 ? colorOverride : PotionHelper.calcPotionLiquidColor(getEffects());
		float radius = waits ? WAITING_RADIUS : getRadius();
		int count = waits ? 2 : MathHelper.ceiling_float_int((float) Math.PI * radius * radius);
		for (int i = 0; i < count; i++) {
			double angle = rand.nextDouble() * Math.PI * 2;
			double distance = Math.sqrt(rand.nextDouble()) * radius;
			int shown = waits && rand.nextBoolean() ? WHITE : color;
			worldObj.spawnParticle("mobSpell", posX + Math.cos(angle) * distance, posY, posZ + Math.sin(angle) * distance, (shown >> 16 & 255) / 255D, (shown >> 8 & 255) / 255D, (shown & 255) / 255D);
		}
	}

	@Override
	public void moveEntity(double x, double y, double z) {
	}

	@Override
	public void addVelocity(double x, double y, double z) {
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		ByteBufUtils.writeItemStack(buffer, stack);
		buffer.writeInt(colorOverride);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		stack = ByteBufUtils.readItemStack(buffer);
		colorOverride = buffer.readInt();
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(TAG_POTION));
		if (stack == null) {
			setDead();
			return;
		}
		age = nbt.getInteger(TAG_AGE);
		colorOverride = nbt.getInteger(TAG_COLOR);
		if (nbt.hasKey(TAG_RADIUS)) {
			duration = nbt.getInteger(TAG_DURATION);
			radiusPerTick = nbt.getFloat(TAG_SHRINKING);
			setRadius(nbt.getFloat(TAG_RADIUS));
		} else {
			//Saved by an older version, where the age told the size
			setRadius(START_RADIUS * Math.max(DURATION - age, 0) / DURATION);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		if (stack != null) {
			nbt.setTag(TAG_POTION, stack.writeToNBT(new NBTTagCompound()));
			nbt.setInteger(TAG_AGE, age);
			nbt.setInteger(TAG_DURATION, duration);
			nbt.setFloat(TAG_RADIUS, getRadius());
			nbt.setFloat(TAG_SHRINKING, radiusPerTick);
			if (colorOverride > 0) {
				nbt.setInteger(TAG_COLOR, colorOverride);
			}
		}
	}

	public ItemStack getStack() {
		return stack;
	}

	public EntityLivingBase getThrower() {
		return thrower;
	}
}
