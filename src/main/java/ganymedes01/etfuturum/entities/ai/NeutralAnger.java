package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Neutral mobs stay angry at who they attack for a while, also after they have lost them.
 */
public final class NeutralAnger {

	private static final int MIN_TIME = 20 * 20;
	private static final int MAX_TIME = 39 * 20;
	private static final String END_TAG = "anger_end_time";
	private static final String TARGET_TAG = "angry_at";

	private final EntityCreature mob;
	private long endTime;
	private UUID target;

	public NeutralAnger(EntityCreature mob) {
		this.mob = mob;
	}

	private static boolean getRule(World world, String name, boolean normal) {
		return world.getGameRules().hasRule(name) ? world.getGameRules().getGameRuleBooleanValue(name) : normal;
	}

	public static boolean isUniversal(World world) {
		return getRule(world, "universalAnger", false);
	}

	public boolean isAngry() {
		return endTime > mob.worldObj.getTotalWorldTime();
	}

	public boolean isAngryAt(EntityPlayer player) {
		return player.getUniqueID().equals(target) || target == null && isAngry() && isUniversal(mob.worldObj);
	}

	private void restartTimer() {
		endTime = mob.worldObj.getTotalWorldTime() + MIN_TIME + mob.getRNG().nextInt(MAX_TIME - MIN_TIME + 1);
	}

	/**
	 * Has to be called in each tick.
	 */
	public void update() {
		EntityLivingBase attacked = mob.getAttackTarget();
		if (attacked != null && !attacked.isEntityAlive()) {
			if (!(attacked instanceof EntityPlayer) || getRule(mob.worldObj, "forgiveDeadPlayers", true)) {
				calmDown();
			} else {
				mob.setAttackTarget(null);
			}
			return;
		}
		if (attacked != null) {
			target = attacked.getUniqueID();
			restartTimer();
		} else if (target != null && !isAngry()) {
			calmDown();
		}
		if (target != null && isTargetSafe(attacked)) {
			calmDown();
		}
	}

	private boolean isTargetSafe(EntityLivingBase attacked) {
		EntityPlayer player = attacked instanceof EntityPlayer attackedPlayer ? attackedPlayer : attacked == null ? mob.worldObj.func_152378_a/*getPlayerByUUID*/(target) : null;
		return player != null && (player.capabilities.disableDamage || mob.worldObj.difficultySetting == EnumDifficulty.PEACEFUL);
	}

	private void calmDown() {
		target = null;
		endTime = 0;
		mob.setRevengeTarget(null);
		mob.setAttackTarget(null);
	}

	/**
	 * Makes it angry at every player.
	 */
	public void makeUniversal() {
		calmDown();
		restartTimer();
	}

	public void writeToNBT(NBTTagCompound nbt) {
		nbt.setLong(END_TAG, endTime);
		if (target != null) {
			nbt.setString(TARGET_TAG, target.toString());
		}
	}

	public void readFromNBT(NBTTagCompound nbt) {
		endTime = nbt.getLong(END_TAG);
		target = null;
		if (nbt.hasKey(TARGET_TAG)) {
			try {
				target = UUID.fromString(nbt.getString(TARGET_TAG));
			} catch (IllegalArgumentException ignored) {
				endTime = 0;
			}
		}
	}
}
