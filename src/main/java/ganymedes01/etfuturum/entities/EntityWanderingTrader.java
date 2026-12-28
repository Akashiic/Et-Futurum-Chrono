package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAICustomAvoidEntity;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import java.util.function.BooleanSupplier;

/**
 * Not a villager for the game, because it belongs to no village, has no profession and doesn't turn into a zombie.
 */
public class EntityWanderingTrader extends EntityCreature implements IMerchant, INpc {

	private static final double WALK_SPEED = 0.35D;
	private static final double FLEE_SPEED = 0.5D;
	private static final double MAX_TRADE_DISTANCE = 16;
	private static final int INVISIBILITY_POTION = 8206;
	private static final int INVISIBILITY_TICKS = 3600;
	private static final int MIN_EXPERIENCE = 3;
	private static final int EXPERIENCE_RANGE = 4;

	private EntityPlayer customer;
	private MerchantRecipeList offers;
	private int despawnDelay;
	private BlockPos wanderTarget;

	public EntityWanderingTrader(World world) {
		super(world);
		setSize(0.6F, 1.95F);
		getNavigator().setAvoidsWater(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(0, new DrinkTask(new ItemStack(Items.potionitem, 1, INVISIBILITY_POTION), "drink_potion", "disappeared", () -> !worldObj.isDaytime() && !isInvisible()));
		tasks.addTask(0, new DrinkTask(new ItemStack(Items.milk_bucket), "drink_milk", "reappeared", () -> worldObj.isDaytime() && isInvisible()));
		tasks.addTask(1, new TradeTask());
		addFear(EntityZombie.class, 8);
		//Not from ravagers, and vindicators have to come closer than to villagers
		if (ConfigEntities.enableEvokers) {
			addFear(EntityEvoker.class, 12);
			addFear(EntityVex.class, 8);
		}
		if (ConfigEntities.enableVindicators) {
			addFear(EntityVindicator.class, 8);
		}
		if (ConfigEntities.enablePillagers) {
			addFear(EntityPillager.class, 15);
		}
		if (ConfigEntities.enableIllusioners) {
			addFear(EntityIllusioner.class, 12);
		}
		if (ConfigEntities.enableHoglins) {
			addFear(EntityZoglin.class, 10);
		}
		tasks.addTask(1, new EntityAIPanic(this, FLEE_SPEED));
		tasks.addTask(2, new WanderToTargetTask());
		tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, WALK_SPEED));
		tasks.addTask(8, new EntityAIWander(this, WALK_SPEED));
		tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, 3, 1));
		tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8));
	}

	private void addFear(Class<? extends Entity> type, float distance) {
		tasks.addTask(1, new EntityAICustomAvoidEntity(this, type, distance, FLEE_SPEED, FLEE_SPEED, enemy -> true));
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public boolean allowLeashing() {
		return false;
	}

	public int getDespawnDelay() {
		return despawnDelay;
	}

	/**
	 * @param ticks How long it stays, 0 for always
	 */
	public void setDespawnDelay(int ticks) {
		despawnDelay = ticks;
	}

	/**
	 * @param target Where it goes first
	 */
	public void setWanderTarget(BlockPos target) {
		wanderTarget = target;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("DespawnDelay", despawnDelay);
		if (wanderTarget != null) {
			nbt.setIntArray("wander_target", new int[]{wanderTarget.getX(), wanderTarget.getY(), wanderTarget.getZ()});
		}
		if (hasHome()) {
			ChunkCoordinates home = getHomePosition();
			nbt.setIntArray("home_pos", new int[]{home.posX, home.posY, home.posZ});
			nbt.setInteger("home_radius", (int) func_110174_bM/*getMaximumHomeDistance*/());
		}
		if (offers != null) {
			nbt.setTag("Offers", offers.getRecipiesAsTags());
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		//It was drinking
		setCurrentItemOrArmor(0, null);
		despawnDelay = nbt.getInteger("DespawnDelay");
		int[] target = nbt.getIntArray("wander_target");
		wanderTarget = target.length == 3 ? new BlockPos(target[0], target[1], target[2]) : null;
		int[] home = nbt.getIntArray("home_pos");
		if (home.length == 3) {
			setHomeArea(home[0], home[1], home[2], nbt.getInteger("home_radius"));
		}
		if (nbt.hasKey("Offers", 10)) {
			offers = new MerchantRecipeList(nbt.getCompoundTag("Offers"));
			//Their items may be gone
			offers.removeIf(offer -> ((MerchantRecipe) offer).getItemToBuy() == null || ((MerchantRecipe) offer).getItemToSell() == null);
		}
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		//The container is not opened if a plugin forbids it, and nobody tells the trader
		if (customer != null && !worldObj.isRemote && (!customer.isEntityAlive() || customer.worldObj != worldObj || !(customer.openContainer instanceof ContainerMerchant))) {
			setCustomer(null);
		}
		if (!worldObj.isRemote && despawnDelay > 0 && !isTrading() && --despawnDelay == 0) {
			setDead();
		}
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		setCustomer(null);
	}

	/* Trading */

	private boolean isTrading() {
		return customer != null;
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() == Items.name_tag && held.hasDisplayName() || !isEntityAlive() || isTrading() || player instanceof FakePlayer) {
			return super.interact(player);
		}
		if (!worldObj.isRemote && !getRecipes(player).isEmpty()) {
			setCustomer(player);
			player.displayGUIMerchant(this, getCommandSenderName());
		}
		return true;
	}

	@Override
	public void setCustomer(EntityPlayer player) {
		customer = player;
	}

	@Override
	public EntityPlayer getCustomer() {
		return customer;
	}

	@Override
	public MerchantRecipeList getRecipes(EntityPlayer player) {
		if (offers == null) {
			offers = WanderingTraderOffers.create(rand);
		}
		return offers;
	}

	/**
	 * Only for the merchant that the screen uses.
	 */
	@Override
	public void setRecipes(MerchantRecipeList list) {
	}

	@Override
	public void useRecipe(MerchantRecipe offer) {
		offer.incrementToolUses();
		livingSoundTime = -getTalkInterval();
		playSound(getSound("yes"), getSoundVolume(), getSoundPitch());
		worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY + 0.5D, posZ, MIN_EXPERIENCE + rand.nextInt(EXPERIENCE_RANGE)));
	}

	/**
	 * Tells if it likes what the player offers.
	 */
	@Override
	public void func_110297_a_(ItemStack sold) {
		if (!worldObj.isRemote && livingSoundTime > 20 - getTalkInterval()) {
			livingSoundTime = -getTalkInterval();
			playSound(getSound(sold != null ? "yes" : "no"), getSoundVolume(), getSoundPitch());
		}
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.wandering_trader." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound(isTrading() ? "trade" : "ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	/**
	 * Drinks something and gets its effect.
	 */
	private class DrinkTask extends EntityAIBase {

		private static final int DURATION = 32;
		private static final int FIRST_SOUND = 7;
		private static final int SOUND_INTERVAL = 4;

		private final ItemStack drink;
		private final String drinkSound;
		private final String finalSound;
		private final BooleanSupplier condition;
		private int ticks;

		private DrinkTask(ItemStack drink, String drinkSound, String finalSound, BooleanSupplier condition) {
			this.drink = drink;
			this.drinkSound = drinkSound;
			this.finalSound = finalSound;
			this.condition = condition;
		}

		@Override
		public boolean shouldExecute() {
			return condition.getAsBoolean();
		}

		@Override
		public boolean continueExecuting() {
			return ticks < DURATION;
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			setCurrentItemOrArmor(0, drink.copy());
		}

		@Override
		public void updateTask() {
			ticks++;
			if (ticks >= FIRST_SOUND && ticks % SOUND_INTERVAL == 0) {
				playSound(getSound(drinkSound), 0.5F, 0.9F + rand.nextFloat() * 0.1F);
			}
			if (ticks == DURATION) {
				if (drink.getItem() == Items.milk_bucket) {
					curePotionEffects(drink);
				} else {
					addPotionEffect(new PotionEffect(Potion.invisibility.id, INVISIBILITY_TICKS));
				}
			}
		}

		@Override
		public void resetTask() {
			setCurrentItemOrArmor(0, null);
			playSound(getSound(finalSound), 1, rand.nextFloat() * 0.2F + 0.9F);
		}
	}

	/**
	 * Stands still and looks at its customer, who can't go far away.
	 */
	private class TradeTask extends EntityAIBase {

		private TradeTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			return isEntityAlive() && !isInWater() && onGround && !velocityChanged && customer != null && getDistanceSqToEntity(customer) <= MAX_TRADE_DISTANCE
					&& customer.openContainer instanceof ContainerMerchant;
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPosition(customer.posX, customer.posY + customer.getEyeHeight(), customer.posZ, 10, getVerticalFaceSpeed());
		}

		@Override
		public void resetTask() {
			setCustomer(null);
		}
	}

	private class WanderToTargetTask extends EntityAIBase {

		private static final double STOP_DISTANCE = 2;
		private static final double STEP_DISTANCE = 10;
		private static final int PATH_INTERVAL = 10;

		private int nextPath;

		private WanderToTargetTask() {
			setMutexBits(1);
		}

		private double getTargetDistance() {
			return getDistance(wanderTarget.getX() + 0.5D, wanderTarget.getY() + 0.5D, wanderTarget.getZ() + 0.5D);
		}

		@Override
		public boolean shouldExecute() {
			return wanderTarget != null && getTargetDistance() > STOP_DISTANCE;
		}

		@Override
		public void updateTask() {
			if (!getNavigator().noPath() || --nextPath > 0) {
				return;
			}
			nextPath = PATH_INTERVAL;
			double x = wanderTarget.getX();
			double y = wanderTarget.getY();
			double z = wanderTarget.getZ();
			double distance = getDistance(x, y, z);
			if (getTargetDistance() > STEP_DISTANCE) {
				x = posX + (x - posX) / distance * STEP_DISTANCE;
				y = posY + (y - posY) / distance * STEP_DISTANCE;
				z = posZ + (z - posZ) / distance * STEP_DISTANCE;
			}
			getNavigator().tryMoveToXYZ(x, y, z, WALK_SPEED);
		}

		@Override
		public void resetTask() {
			wanderTarget = null;
			getNavigator().clearPathEntity();
		}
	}
}
