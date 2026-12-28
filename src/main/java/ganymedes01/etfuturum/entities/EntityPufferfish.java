package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishFood;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * A fish that puffs up when something comes near, and poisons what touches it then.
 */
public class EntityPufferfish extends EntityFish {

	public static final int SMALL = 0;
	public static final int HALF_PUFFED = 1;
	public static final int PUFFED = 2;

	private static final int PUFF_STATE = 16;
	private static final String PUFF_STATE_TAG = "PuffState";
	private static final float SIZE = 0.7F;
	private static final float[] SCALES = {0.5F, 0.7F, 1};
	private static final double SCARE_RANGE = 2;
	private static final double STING_RANGE = 0.3D;
	private static final int FULL_PUFF_TIME = 40;
	private static final int FIRST_DEFLATE_TIME = 60;
	private static final int LAST_DEFLATE_TIME = 100;
	private static final int POISON_TIME = 60;

	private int inflateTime;
	private int deflateTime;

	public EntityPufferfish(World world) {
		super(world);
		setSize(SIZE * SCALES[SMALL], SIZE * SCALES[SMALL]);
		tasks.addTask(1, new PuffTask());
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(PUFF_STATE, (byte) SMALL);
	}

	public int getPuffState() {
		return MathHelper.clamp_int(dataWatcher.getWatchableObjectByte(PUFF_STATE), SMALL, PUFFED);
	}

	public void setPuffState(int state) {
		dataWatcher.updateObject(PUFF_STATE, (byte) MathHelper.clamp_int(state, SMALL, PUFFED));
		updateSize();
	}

	private void updateSize() {
		float size = SIZE * SCALES[getPuffState()];
		resize(size, size);
	}

	@Override
	public void func_145781_i/*onDataChanged*/(int id) {
		if (id == PUFF_STATE && worldObj.isRemote) {
			updateSize();
		}
	}

	private void puff(int state) {
		if (state > getPuffState()) {
			makeSpace(SIZE * SCALES[state] - width);
			playSound(getSound("blow_up"), getSoundVolume(), getSoundPitch());
		} else {
			playSound(getSound("blow_out"), getSoundVolume(), getSoundPitch());
		}
		setPuffState(state);
	}

	/**
	 * Moves the fish away from walls, so it isn't inside of them after it has grown.
	 */
	private void makeSpace(float growth) {
		double side = growth / 2;
		moveEntity(side, growth, side);
		moveEntity(-growth, -growth, -growth);
		moveEntity(side, 0, side);
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		int state = getPuffState();
		if (inflateTime > 0) {
			if (state == SMALL) {
				puff(HALF_PUFFED);
			} else if (inflateTime > FULL_PUFF_TIME && state == HALF_PUFFED) {
				puff(PUFFED);
			}
			inflateTime++;
		} else if (state != SMALL) {
			if (deflateTime > FIRST_DEFLATE_TIME && state == PUFFED) {
				puff(HALF_PUFFED);
			} else if (deflateTime > LAST_DEFLATE_TIME && state == HALF_PUFFED) {
				puff(SMALL);
			}
			deflateTime++;
		}
	}

	private static boolean isScary(EntityLivingBase entity) {
		return entity.isEntityAlive() && !(entity instanceof EntityFish) && !(entity instanceof EntityWaterMob) && !(entity instanceof EntityTurtle)
				&& !(entity instanceof EntityDolphin) && !(entity instanceof EntityGuardian) && !(entity instanceof EntityAbstractNautilus) && !(entity instanceof EntitySulfurCube)
				&& !(entity instanceof EntityPlayer player && (player.capabilities.isCreativeMode || SpectatorMode.isSpectator(player)));
	}

	@SuppressWarnings("unchecked")
	private <T extends EntityLivingBase> List<T> findScaryMobs(Class<T> type, double range) {
		return worldObj.selectEntitiesWithinAABB(type, boundingBox.expand(range, range, range), entity -> isScary((EntityLivingBase) entity));
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (!worldObj.isRemote && isEntityAlive() && getPuffState() != SMALL) {
			for (EntityLiving mob : findScaryMobs(EntityLiving.class, STING_RANGE)) {
				sting(mob);
			}
		}
	}

	@Override
	public void onCollideWithPlayer(EntityPlayer player) {
		if (!worldObj.isRemote && isEntityAlive() && getPuffState() != SMALL) {
			sting(player);
		}
	}

	private void sting(EntityLivingBase entity) {
		int state = getPuffState();
		if (entity.attackEntityFrom(DamageSource.causeMobDamage(this), 1 + state)) {
			entity.addPotionEffect(new PotionEffect(Potion.poison.id, POISON_TIME * state));
			playSound(getSound("sting"), 1, 1);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger(PUFF_STATE_TAG, getPuffState());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setPuffState(nbt.getInteger(PUFF_STATE_TAG));
	}

	@Override
	protected ModItems getBucket() {
		return ModItems.PUFFERFISH_BUCKET;
	}

	@Override
	protected ItemFishFood.FishType getFishType() {
		return ItemFishFood.FishType.PUFFERFISH;
	}

	@Override
	protected String getSoundName() {
		return "puffer_fish";
	}

	private class PuffTask extends EntityAIBase {

		@Override
		public boolean shouldExecute() {
			return !findScaryMobs(EntityLivingBase.class, SCARE_RANGE).isEmpty();
		}

		@Override
		public void startExecuting() {
			inflateTime = 1;
			deflateTime = 0;
		}

		@Override
		public void resetTask() {
			inflateTime = 0;
		}
	}
}
