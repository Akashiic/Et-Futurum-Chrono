package ganymedes01.etfuturum.storage;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.common.util.Constants;

public final class EtFuturumPlayer implements IExtendedEntityProperties {
	private static final String PROPERTIES_NAME = Reference.MOD_ID;

	private static final String TAG_ENCHANTMENT_SEED = "EnchantmentSeed";
	private static final String TAG_TIME_SINCE_REST = "TimeSinceRest";
	private static final String TAG_WARDEN_WARNINGS = "WardenWarnings";
	private static final String[] TAG_SHOULDER_PARROTS = {"ShoulderParrotLeft", "ShoulderParrotRight"};

	public static final int LEFT_SHOULDER = 0;
	public static final int RIGHT_SHOULDER = 1;
	public static final int SHOULDERS = 2;
	public static final int NO_PARROT = -1;

	private int enchantmentSeed = 0;
	/** In ticks. */
	private int timeSinceRest;
	private final WardenWarnings wardenWarnings = new WardenWarnings();
	/** The world time, it is not saved. */
	private long goatHornReadyTime;
	/** The parrots that sit on the player, only on the server. */
	private final NBTTagCompound[] shoulderParrots = new NBTTagCompound[SHOULDERS];
	/** When a parrot has sat down, it is not saved. */
	private long shoulderTime;
	/** What a client knows about the parrots. */
	private final int[] shoulderVariants = {NO_PARROT, NO_PARROT};

	/** Riptide, it is not saved. */
	private int spinAttackTicks;
	private double spinAttackX;
	private double spinAttackY;
	private double spinAttackZ;

	private EtFuturumPlayer() {
		// NO-OP
	}

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		NBTTagCompound tag = new NBTTagCompound();

		if (ConfigBlocksItems.enableEnchantingTable) {
			tag.setInteger(TAG_ENCHANTMENT_SEED, enchantmentSeed);
		}

		if (timeSinceRest > 0) {
			tag.setInteger(TAG_TIME_SINCE_REST, timeSinceRest);
		}

		if (!wardenWarnings.isEmpty()) {
			tag.setTag(TAG_WARDEN_WARNINGS, wardenWarnings.write());
		}

		for (int i = 0; i < SHOULDERS; i++) {
			if (shoulderParrots[i] != null) {
				tag.setTag(TAG_SHOULDER_PARROTS[i], shoulderParrots[i].copy());
			}
		}

		if (!tag.hasNoTags()) {
			compound.setTag(PROPERTIES_NAME, tag);
		}
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		if (!compound.hasKey(PROPERTIES_NAME, Constants.NBT.TAG_COMPOUND)) return;
		NBTTagCompound tag = compound.getCompoundTag(PROPERTIES_NAME);

		if (tag.hasKey(TAG_ENCHANTMENT_SEED, Constants.NBT.TAG_INT)) {
			enchantmentSeed = tag.getInteger(TAG_ENCHANTMENT_SEED);
		}
		timeSinceRest = tag.getInteger(TAG_TIME_SINCE_REST);
		wardenWarnings.read(tag.getCompoundTag(TAG_WARDEN_WARNINGS));
		for (int i = 0; i < SHOULDERS; i++) {
			shoulderParrots[i] = tag.hasKey(TAG_SHOULDER_PARROTS[i], Constants.NBT.TAG_COMPOUND) ? (NBTTagCompound) tag.getCompoundTag(TAG_SHOULDER_PARROTS[i]).copy() : null;
		}
	}

	@Override
	public void init(Entity entity, World world) {
		enchantmentSeed = world.rand.nextInt();
	}

	public static EtFuturumPlayer get(EntityPlayer player) {
		EtFuturumPlayer data = (EtFuturumPlayer) player.getExtendedProperties(PROPERTIES_NAME);
		return data == null ? register(player) : data;
	}

	public static EtFuturumPlayer register(EntityPlayer player) {
		EtFuturumPlayer data = new EtFuturumPlayer();
		player.registerExtendedProperties(PROPERTIES_NAME, data);
		return data;
	}

	public static void clone(EntityPlayer original, EntityPlayer current) {
		if (original != null && current != null) {
			NBTTagCompound nbt = new NBTTagCompound();
			get(original).saveNBTData(nbt);
			get(current).loadNBTData(nbt);
		}
	}

	/**
	 * @return false if the last goat horn was played too recently
	 */
	public boolean startGoatHornCooldown(long time, int duration) {
		//A time too far ahead comes from another world
		if (time < goatHornReadyTime && goatHornReadyTime - time <= duration) {
			return false;
		}
		goatHornReadyTime = time + duration;
		return true;
	}

	public boolean hasShoulderParrots() {
		return shoulderParrots[LEFT_SHOULDER] != null || shoulderParrots[RIGHT_SHOULDER] != null;
	}

	public NBTTagCompound getShoulderParrot(int shoulder) {
		return shoulderParrots[shoulder];
	}

	public void setShoulderParrot(int shoulder, NBTTagCompound parrot) {
		shoulderParrots[shoulder] = parrot;
	}

	public long getShoulderTime() {
		return shoulderTime;
	}

	public void setShoulderTime(long shoulderTime) {
		this.shoulderTime = shoulderTime;
	}

	public int getShoulderVariant(int shoulder) {
		return shoulderVariants[shoulder];
	}

	public void setShoulderVariant(int shoulder, int variant) {
		shoulderVariants[shoulder] = variant;
	}

	public WardenWarnings getWardenWarnings() {
		return wardenWarnings;
	}

	public boolean isSpinAttacking() {
		return spinAttackTicks > 0;
	}

	public void startSpinAttack(EntityPlayer player, int ticks) {
		spinAttackTicks = ticks;
		updateSpinAttackPosition(player);
	}

	public void stopSpinAttack() {
		spinAttackTicks = 0;
	}

	/**
	 * @return Where the player was since the last time
	 */
	public AxisAlignedBB updateSpinAttack(EntityPlayer player) {
		spinAttackTicks--;
		AxisAlignedBB path = player.boundingBox.addCoord(spinAttackX - player.posX, spinAttackY - player.posY, spinAttackZ - player.posZ);
		updateSpinAttackPosition(player);
		return path;
	}

	private void updateSpinAttackPosition(EntityPlayer player) {
		spinAttackX = player.posX;
		spinAttackY = player.posY;
		spinAttackZ = player.posZ;
	}

	// Generated shit...
	public int getEnchantmentSeed() {
		return enchantmentSeed;
	}

	public void setEnchantmentSeed(int enchantmentSeed) {
		this.enchantmentSeed = enchantmentSeed;
	}

	public int getTimeSinceRest() {
		return timeSinceRest;
	}

	public void setTimeSinceRest(int timeSinceRest) {
		this.timeSinceRest = timeSinceRest;
	}
}
