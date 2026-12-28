package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * An illager that raises its arms and stands still while it casts a spell. The first spell task that can be used is the one it casts.
 */
public abstract class EntitySpellcasterIllager extends EntityIllager {

	private static final int SPELL = NEXT_DATA_ID;
	private static final int LOOK_SPEED = 75;
	private static final int PITCH_SPEED = 40;

	private int spellTicks;

	public enum Spell {
		NONE(0, 0, 0),
		SUMMON_VEX(0.7F, 0.7F, 0.8F),
		FANGS(0.4F, 0.3F, 0.35F),
		WOLOLO(0.7F, 0.5F, 0.2F),
		DISAPPEAR(0.3F, 0.3F, 0.8F),
		BLINDNESS(0.1F, 0.1F, 0.2F);

		private static final Spell[] VALUES = values();

		private final float red, green, blue;

		Spell(float red, float green, float blue) {
			this.red = red;
			this.green = green;
			this.blue = blue;
		}
	}

	public EntitySpellcasterIllager(World world) {
		super(world);
		tasks.addTask(1, new CastingTask());
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(SPELL, (byte) 0);
	}

	public Spell getSpell() {
		int spell = dataWatcher.getWatchableObjectByte(SPELL);
		return spell >= 0 && spell < Spell.VALUES.length ? Spell.VALUES[spell] : Spell.NONE;
	}

	private void setSpell(Spell spell) {
		dataWatcher.updateObject(SPELL, (byte) spell.ordinal());
	}

	public boolean isCastingSpell() {
		return worldObj.isRemote ? getSpell() != Spell.NONE : spellTicks > 0;
	}

	@Override
	public ArmPose getArmPose() {
		return isCastingSpell() ? ArmPose.SPELLCASTING : isCelebrating() ? ArmPose.CELEBRATING : ArmPose.CROSSED;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("SpellTicks", spellTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		spellTicks = nbt.getInteger("SpellTicks");
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		if (spellTicks > 0) {
			spellTicks--;
		}
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote && isCastingSpell()) {
			Spell spell = getSpell();
			float angle = (float) Math.toRadians(renderYawOffset) + MathHelper.cos(ticksExisted * 0.6662F) * 0.25F;
			double x = MathHelper.cos(angle) * 0.6D;
			double z = MathHelper.sin(angle) * 0.6D;
			worldObj.spawnParticle("mobSpell", posX + x, posY + 1.8D, posZ + z, spell.red, spell.green, spell.blue);
			worldObj.spawnParticle("mobSpell", posX - x, posY + 1.8D, posZ - z, spell.red, spell.green, spell.blue);
		}
	}

	protected abstract String getCastingSound();

	/**
	 * @return What it looks at while it casts a spell
	 */
	protected Entity getSpellTarget() {
		return getAttackTarget();
	}

	private class CastingTask extends EntityAIBase {

		private CastingTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return isCastingSpell();
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void resetTask() {
			setSpell(Spell.NONE);
		}

		@Override
		public void updateTask() {
			Entity target = getSpellTarget();
			if (target != null) {
				getLookHelper().setLookPositionWithEntity(target, LOOK_SPEED, PITCH_SPEED);
			}
		}
	}

	/**
	 * Casts a spell if it has a target. It runs besides all other tasks, so it has no mutex bits.
	 */
	protected abstract class SpellTask extends EntityAIBase {

		private final Spell spell;
		private final String prepareSound;
		private final int warmupTime;
		private final int castingTime;
		private final int interval;
		private int warmup;
		private int nextUse;

		/**
		 * @param warmupTime  After how many ticks {@link #cast} is called
		 * @param castingTime For how long it raises its arms
		 * @param interval    How long it has to wait before it uses this spell again
		 */
		protected SpellTask(Spell spell, String prepareSound, int warmupTime, int castingTime, int interval) {
			this.spell = spell;
			this.prepareSound = prepareSound;
			this.warmupTime = warmupTime;
			this.castingTime = castingTime;
			this.interval = interval;
		}

		protected abstract void cast();

		protected final boolean isReady() {
			return !isCastingSpell() && ticksExisted >= nextUse;
		}

		protected boolean hasTarget() {
			return getAttackTarget() != null && getAttackTarget().isEntityAlive();
		}

		protected boolean canCast() {
			return isReady() && hasTarget();
		}

		/**
		 * All tasks are asked before the first one starts, so the spell has to be known here for the others to wait.
		 */
		@Override
		public final boolean shouldExecute() {
			if (!canCast()) {
				return false;
			}
			spellTicks = castingTime;
			setSpell(spell);
			return true;
		}

		@Override
		public boolean continueExecuting() {
			return warmup > 0 && hasTarget();
		}

		@Override
		public void startExecuting() {
			warmup = warmupTime;
			nextUse = ticksExisted + interval;
			playSound(prepareSound, 1, 1);
		}

		@Override
		public void updateTask() {
			if (--warmup == 0 && hasTarget()) {
				cast();
				playSound(getCastingSound(), 1, 1);
			}
		}
	}
}
