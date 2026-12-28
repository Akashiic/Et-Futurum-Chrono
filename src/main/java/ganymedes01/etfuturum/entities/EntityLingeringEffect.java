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
 * The cloud of lingering potions, and of creepers with effects.
 */
public class EntityLingeringEffect extends Entity implements IEntityAdditionalSpawnData {

	private static final int RADIUS = 10;
	private static final int WAITING = 11;

	private static final int NORMAL_DURATION = 600;
	private static final float NORMAL_RADIUS = 3;
	/** It gets that much smaller for each one that it affects. */
	private static final float RADIUS_ON_USE = 0.5F;
	private static final float MINIMUM_RADIUS = 0.5F;
	private static final float HEIGHT = 0.5F;
	private static final int WAITING_TIME = 10;
	private static final float WAITING_RADIUS = 0.2F;
	private static final int CHECK_INTERVAL = 5;
	private static final int REAPPLICATION_DELAY = 20;
	private static final int WHITE = 0xFFFFFF;

	private final OwnerReference owner = new OwnerReference();
	private final Map<Entity, Integer> victims = new HashMap<>();
	private ItemStack stack;
	/** Only until the first tick. Immersive Engineering finds this and the stack by their names. */
	private EntityLivingBase thrower;
	private int age;
	private int duration = NORMAL_DURATION;
	private float radiusPerTick = NORMAL_RADIUS / NORMAL_DURATION;
	private int colorOverride;

	public EntityLingeringEffect(World world) {
		super(world);
		yOffset = 0;
		noClip = true;
		setRadius(NORMAL_RADIUS);
	}

	public EntityLingeringEffect(World world, ItemStack stack, EntityLivingBase thrower) {
		this(world);
		this.stack = stack;
		owner.set(thrower);
	}

	public void setSize(float radius, int ticks) {
		duration = ticks;
		radiusPerTick = radius / ticks;
		setRadius(radius);
	}

	public void setColorOverride(int color) {
		colorOverride = color;
	}

	public ItemStack getStack() {
		return stack;
	}

	public EntityLivingBase getThrower() {
		return owner.get(worldObj);
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(RADIUS, NORMAL_RADIUS);
		dataWatcher.addObject(WAITING, (byte) 1);
	}

	public float getRadius() {
		return dataWatcher.getWatchableObjectFloat(RADIUS);
	}

	private void setRadius(float radius) {
		dataWatcher.updateObject(RADIUS, radius);
		updateSize();
	}

	private void updateSize() {
		float size = getRadius() * 2;
		if (size != width || height != HEIGHT) {
			//Entity#setSize would push it around
			width = size;
			height = HEIGHT;
			setPosition(posX, posY, posZ);
		}
	}

	@Override
	public void onUpdate() {
		if (thrower != null) {
			owner.set(thrower);
			thrower = null;
		}
		onEntityUpdate();
		if (worldObj.isRemote) {
			updateSize();
			spawnParticles();
			return;
		}
		age++;
		if (stack == null || age >= WAITING_TIME + duration) {
			setDead();
			return;
		}
		if (age < WAITING_TIME) {
			return;
		}
		dataWatcher.updateObject(WAITING, (byte) 0);
		if (shrink(radiusPerTick) && age % CHECK_INTERVAL == 0) {
			affectVictims();
		}
	}

	/**
	 * @return false if it is gone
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

	@SuppressWarnings("unchecked")
	private void affectVictims() {
		victims.values().removeIf(time -> age >= time);
		List<PotionEffect> effects = ItemLingeringPotion.getCloudEffects(stack);
		if (effects.isEmpty()) {
			return;
		}
		for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox)) {
			double x = entity.posX - posX;
			double z = entity.posZ - posZ;
			if (!entity.isEntityAlive() || victims.containsKey(entity) || x * x + z * z > getRadius() * getRadius() || !canAffect(entity, effects)) {
				continue;
			}
			victims.put(entity, age + REAPPLICATION_DELAY);
			for (PotionEffect effect : effects) {
				Potion potion = Potion.potionTypes[effect.getPotionID()];
				if (potion.isInstant()) {
					potion.affectEntity(getThrower(), entity, effect.getAmplifier(), 0.5D);
				} else {
					entity.addPotionEffect(new PotionEffect(effect));
				}
			}
			if (!shrink(RADIUS_ON_USE)) {
				return;
			}
		}
	}

	private static boolean canAffect(EntityLivingBase entity, List<PotionEffect> effects) {
		for (PotionEffect effect : effects) {
			if (entity.isPotionApplicable(effect)) {
				return true;
			}
		}
		return false;
	}

	private void spawnParticles() {
		boolean waits = dataWatcher.getWatchableObjectByte(WAITING) != 0;
		if (stack == null || waits && rand.nextBoolean()) {
			return;
		}
		float radius = waits ? WAITING_RADIUS : getRadius();
		int count = waits ? 2 : MathHelper.ceiling_float_int((float) Math.PI * radius * radius);
		int color = colorOverride > 0 ? colorOverride : PotionHelper.calcPotionLiquidColor(ItemLingeringPotion.getCloudEffects(stack));
		for (int i = 0; i < count; i++) {
			double angle = rand.nextDouble() * Math.PI * 2;
			double distance = Math.sqrt(rand.nextDouble()) * radius;
			int own = waits && rand.nextBoolean() ? WHITE : color;
			worldObj.spawnParticle("mobSpell", posX + Math.cos(angle) * distance, posY, posZ + Math.sin(angle) * distance,
					(own >> 16 & 255) / 255D, (own >> 8 & 255) / 255D, (own & 255) / 255D);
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
		stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Potion"));
		if (stack == null) {
			setDead();
			return;
		}
		owner.readFromNBT(nbt);
		duration = nbt.hasKey("Duration") ? Math.max(1, nbt.getInteger("Duration")) : NORMAL_DURATION;
		float radius = nbt.hasKey("Radius") ? nbt.getFloat("Radius") : NORMAL_RADIUS;
		colorOverride = nbt.getInteger("colorOverride");
		if (nbt.hasKey("Ticks")) {
			//It used to save the first radius
			age = nbt.getInteger("Ticks");
			radiusPerTick = radius / duration;
			setRadius(radius * (duration - age) / duration);
		} else {
			age = nbt.getInteger("Age");
			radiusPerTick = nbt.hasKey("RadiusPerTick") ? -nbt.getFloat("RadiusPerTick") : radius / duration;
			setRadius(radius);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		if (stack != null) {
			nbt.setTag("Potion", stack.writeToNBT(new NBTTagCompound()));
			owner.writeToNBT(nbt);
			nbt.setInteger("Duration", duration);
			nbt.setFloat("Radius", getRadius());
			nbt.setFloat("RadiusPerTick", -radiusPerTick);
			nbt.setInteger("Age", age);
			if (colorOverride > 0) {
				nbt.setInteger("colorOverride", colorOverride);
			}
		}
	}
}
