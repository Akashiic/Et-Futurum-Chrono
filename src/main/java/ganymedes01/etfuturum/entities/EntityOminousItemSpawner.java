package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.dispenser.EntityBlockSource;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * An item that turns in the air above a player or mob until it falls or, if it is a projectile, is shot down. Ominous trial spawners make them.
 */
public class EntityOminousItemSpawner extends Entity {

	private static final int WATCHER_ITEM = 16;
	private static final int MIN_DELAY = 60;
	private static final int MAX_DELAY = 120;
	private static final int WARNING_TICKS = 36;
	private static final int PARTICLE_INTERVAL = 5;
	private static final int SPAWN_PARTICLES = 20;
	private static final byte STATUS_SPAWN = 1;

	private long spawnTicks;

	public EntityOminousItemSpawner(World world) {
		super(world);
		setSize(0.25F, 0.25F);
		noClip = true;
	}

	public EntityOminousItemSpawner(World world, double x, double y, double z, ItemStack item) {
		this(world);
		setPosition(x, y, z);
		setItem(item);
		spawnTicks = MathHelper.getRandomIntegerInRange(rand, MIN_DELAY, MAX_DELAY);
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObjectByDataType(WATCHER_ITEM, 5);
	}

	/**
	 * @return Can be null
	 */
	public ItemStack getItem() {
		return dataWatcher.getWatchableObjectItemStack(WATCHER_ITEM);
	}

	private void setItem(ItemStack item) {
		dataWatcher.updateObject(WATCHER_ITEM, item);
		dataWatcher.setObjectWatched(WATCHER_ITEM);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			if (worldObj.getTotalWorldTime() % PARTICLE_INTERVAL == 0) {
				spawnParticles();
			}
			return;
		}
		if (ticksExisted == spawnTicks - WARNING_TICKS) {
			playSound("about_to_spawn_item");
		}
		if (ticksExisted >= spawnTicks) {
			if (getItem() != null) {
				spawnItem(getItem().copy());
			}
			setDead();
		}
	}

	private void playSound(String sound) {
		worldObj.playSoundAtEntity(this, Reference.MCAssetVer + ":block.trial_spawner." + sound, 1, 1);
	}

	private void spawnItem(ItemStack item) {
		if (isProjectile(item)) {
			((IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item.getItem())).dispense(new EntityBlockSource(this), item);
		} else {
			EntityItem entity = new EntityItem(worldObj, posX, posY, posZ, item);
			entity.delayBeforeCanPickup = 10;
			worldObj.spawnEntityInWorld(entity);
		}
		playSound("spawn_item");
		worldObj.setEntityState(this, STATUS_SPAWN);
		VibrationManager.emit(worldObj, VibrationEvent.ENTITY_PLACE, posX, posY, posZ, this, null);
	}

	/**
	 * Dispensers do other things with many items, so only those that they shoot are left to them.
	 */
	private static boolean isProjectile(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.potionitem && ItemPotion.isSplash(stack.getItemDamage()) || item == Items.fire_charge || isOwnProjectile(item)
				|| BlockDispenser.dispenseBehaviorRegistry.getObject(item) instanceof BehaviorProjectileDispense;
	}

	private static boolean isOwnProjectile(Item item) {
		return item == ModItems.LINGERING_POTION.get() && ModItems.LINGERING_POTION.isEnabled() || item == ModItems.TIPPED_ARROW.get() && ModItems.TIPPED_ARROW.isEnabled()
				|| item == ModItems.WIND_CHARGE.get() && ModItems.WIND_CHARGE.isEnabled();
	}

	@SideOnly(Side.CLIENT)
	private void spawnParticles() {
		for (int i = 1 + rand.nextInt(3); i > 0; i--) {
			CustomParticles.spawnOminousTrail(worldObj, posX, posY, posZ, getOffset(), getOffset(), getOffset());
		}
	}

	private double getOffset() {
		return 0.4D * (rand.nextGaussian() - rand.nextGaussian());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handleHealthUpdate(byte status) {
		if (status != STATUS_SPAWN) {
			super.handleHealthUpdate(status);
			return;
		}
		for (int i = 0; i < SPAWN_PARTICLES; i++) {
			double x = posX + (rand.nextDouble() - 0.5D) * 2;
			double y = posY + (rand.nextDouble() - 0.5D) * 2;
			double z = posZ + (rand.nextDouble() - 0.5D) * 2;
			worldObj.spawnParticle("smoke", x, y, z, 0, 0, 0);
			CustomParticles.spawnSoulFlame(worldObj, x, y, z, 0, 0, 0);
		}
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public boolean doesEntityNotTriggerPressurePlate() {
		return true;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		setItem(ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("item")));
		spawnTicks = nbt.getLong("spawn_item_after_ticks");
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		if (getItem() != null) {
			nbt.setTag("item", getItem().writeToNBT(new NBTTagCompound()));
		}
		nbt.setLong("spawn_item_after_ticks", spawnTicks);
	}
}
