package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.world.World;

/**
 * What all illagers have in common. ModelIllager and IllagerRenderer are for them, they show the {@link ArmPose}.
 */
public abstract class EntityIllager extends EntityRaider {

	private static final double WANDER_SPEED = 0.6D;
	private static final double RIDING_OFFSET = -0.6D;

	public enum ArmPose {
		CROSSED,
		ATTACKING,
		SPELLCASTING,
		BOW_AND_ARROW,
		CROSSBOW_HOLD,
		CROSSBOW_CHARGE,
		CELEBRATING,
		NEUTRAL
	}

	public EntityIllager(World world) {
		super(world);
		setSize(0.6F, 1.95F);
		if (ConfigEntities.enableCreakings) {
			tasks.addTask(1, new EntityAIAvoidEntity(this, EntityCreaking.class, 8, 1, 1.2D));
		}
	}

	/**
	 * Adds the tasks for when it has nothing to do.
	 */
	protected final void addIdleTasks(float playerRange, float mobRange) {
		tasks.addTask(8, new EntityAIWander(this, WANDER_SPEED));
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, playerRange, 1));
		tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, mobRange));
	}

	/**
	 * Is called on the client.
	 */
	public ArmPose getArmPose() {
		return ArmPose.CROSSED;
	}

	/**
	 * @return How far it has drawn its crossbow, from 0 to 1. Is called on the client.
	 */
	public float getCrossbowCharge(float partialTicks) {
		return 0;
	}

	@Override
	public boolean canAttack(EntityLivingBase target) {
		return super.canAttack(target) && !(target instanceof EntityVillager && target.isChild());
	}

	/**
	 * All illagers are friends, unless there is a team.
	 */
	@Override
	public boolean isOnSameTeam(EntityLivingBase other) {
		return super.isOnSameTeam(other) || other instanceof EntityIllager && getTeam() == null && other.getTeam() == null;
	}

	protected final void dropEmeralds(int looting) {
		int count = rand.nextInt(2) + Math.round(rand.nextFloat() * looting);
		if (count > 0) {
			dropItem(Items.emerald, count);
		}
	}

	@Override
	public double getYOffset() {
		return super.getYOffset() + RIDING_OFFSET;
	}
}
