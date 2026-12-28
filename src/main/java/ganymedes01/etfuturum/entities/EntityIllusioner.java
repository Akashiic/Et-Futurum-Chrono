package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIBowAttack;
import ganymedes01.etfuturum.entities.ai.ExtendedEntityMoveHelper;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Shoots with a bow, makes its enemies blind, and hides between images of itself while it is invisible. Newer versions never spawn it either.
 */
public class EntityIllusioner extends EntitySpellcasterIllager implements IRangedAttackMob {

	public static final int IMAGES = 4;

	private static final int MOVE_TIME = 3;
	private static final int MOVE_INTERVAL = 1200;
	private static final int PARTICLES = 16;
	private static final Vec3 CENTER = Vec3.createVectorHelper(0, 0, 0);

	/** Where the images were, and where they are now, on the client. */
	private Vec3[] oldImages = createImages();
	private Vec3[] images = createImages();
	private int moveTicks;

	public EntityIllusioner(World world) {
		super(world);
		moveHelper = new ExtendedEntityMoveHelper(this);
		tasks.addTask(4, new MirrorTask());
		tasks.addTask(5, new BlindnessTask());
		tasks.addTask(6, new EntityAIBowAttack<>(this, 0.5D, 20, 15) {
			@Override
			public void startExecuting() {
				super.startExecuting();
				setAggressive(true);
			}

			@Override
			public void resetTask() {
				super.resetTask();
				setAggressive(false);
			}
		});
		addIdleTasks(3, 8);
		addTarget(2, EntityPlayer.class, LONG_MEMORY);
		addVillagerTargets(3, false);
		addTarget(3, EntityIronGolem.class, false);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(32);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(18);
	}

	@Override
	protected void avoidCreakings() {
		tasks.addTask(3, new EntityAIAvoidEntity(this, EntityCreaking.class, 8, 1, 1.2D));
	}

	@Override
	protected void addEquipment() {
		setCurrentItemOrArmor(0, new ItemStack(Items.bow));
	}

	@Override
	public ArmPose getArmPose() {
		return isCastingSpell() ? ArmPose.SPELLCASTING : isAggressive() ? ArmPose.BOW_AND_ARROW : ArmPose.CROSSED;
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
		EntityArrow arrow = new EntityArrow(worldObj, this, target, 1.6F, 14 - worldObj.difficultySetting.getDifficultyId() * 4);
		MobArrows.applyBow(arrow, this, power);
		playSound("random.bow", 1, 1 / (rand.nextFloat() * 0.4F + 0.8F));
		worldObj.spawnEntityInWorld(arrow);
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	/* Images */

	private static Vec3[] createImages() {
		Vec3[] positions = new Vec3[IMAGES];
		for (int i = 0; i < IMAGES; i++) {
			positions[i] = CENTER;
		}
		return positions;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (!worldObj.isRemote) {
			return;
		}
		ignoreFrustumCheck = isInvisible();
		if (!isInvisible()) {
			return;
		}
		if (moveTicks > 0) {
			moveTicks--;
		}
		if (hurtTime == 1 || ticksExisted % MOVE_INTERVAL == 0) {
			Vec3[] positions = createImages();
			for (int i = 0; i < IMAGES; i++) {
				positions[i] = Vec3.createVectorHelper((rand.nextInt(13) - 6) * 0.5D, Math.max(0, rand.nextInt(6) - 4), (rand.nextInt(13) - 6) * 0.5D);
			}
			moveImages(positions);
			for (int i = 0; i < PARTICLES; i++) {
				worldObj.spawnParticle("cloud", posX + (rand.nextDouble() - 0.5D) * width, posY + rand.nextDouble() * height, posZ + (rand.nextDouble() - 0.5D) * width, 0, 0, 0);
			}
			worldObj.playSound(posX, posY, posZ, getSound("mirror_move"), 1, 1, false);
		} else if (hurtTime > 0 && hurtTime == maxHurtTime - 1) {
			moveImages(createImages());
		}
	}

	private void moveImages(Vec3[] positions) {
		oldImages = images;
		images = positions;
		moveTicks = MOVE_TIME;
	}

	/**
	 * @return How far the image is from where it really is. Is called on the client.
	 */
	public Vec3 getImageOffset(int image, float partialTicks) {
		Vec3 now = images[image];
		if (moveTicks <= 0) {
			return now;
		}
		Vec3 old = oldImages[image];
		double rest = Math.pow(MathHelper.clamp_float((moveTicks - partialTicks) / MOVE_TIME, 0, 1), 0.25D);
		return Vec3.createVectorHelper(now.xCoord + (old.xCoord - now.xCoord) * rest, now.yCoord + (old.yCoord - now.yCoord) * rest, now.zCoord + (old.zCoord - now.zCoord) * rest);
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.illusioner." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected String getCastingSound() {
		return getSound("cast_spell");
	}

	/* Spells */

	private class MirrorTask extends SpellTask {

		private static final int DURATION = 1200;

		private MirrorTask() {
			super(Spell.DISAPPEAR, getSound("prepare_mirror"), 20, 20, 340);
		}

		@Override
		public boolean shouldExecute() {
			return super.shouldExecute() && !isPotionActive(Potion.invisibility);
		}

		@Override
		protected void cast() {
			addPotionEffect(new PotionEffect(Potion.invisibility.id, DURATION));
		}
	}

	/**
	 * Only once for each target, and only if the game is difficult enough.
	 */
	private class BlindnessTask extends SpellTask {

		private static final int DURATION = 400;
		private static final float MIN_DIFFICULTY = 2;

		private int lastTarget;

		private BlindnessTask() {
			super(Spell.BLINDNESS, getSound("prepare_blindness"), 20, 20, 180);
		}

		@Override
		public boolean shouldExecute() {
			return super.shouldExecute() && getAttackTarget().getEntityId() != lastTarget
					&& RegionalDifficulty.get(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ)) > MIN_DIFFICULTY;
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			lastTarget = getAttackTarget().getEntityId();
		}

		@Override
		protected void cast() {
			getAttackTarget().addPotionEffect(new PotionEffect(Potion.blindness.id, DURATION));
		}
	}
}
