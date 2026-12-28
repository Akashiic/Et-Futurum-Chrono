package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Does not burn in the sun. Water and powder snow turn it into a zombie.
 */
public class EntityHusk extends EntityZombie {

	private static final int CONVERTING = 16;
	private static final int HUNGER_TIME = 140;
	/** Newer versions try it once for each group, with a chance of 10%. */
	private static final float CAMEL_CHANCE = 0.04F;

	/*
	 * We set this to true to force the brightness to be 0 in onLivingUpdate so the husk does not burn.
	 * It is set back to false after onLivingUpdate, which is nested in onUpdate, so it will not affect
	 * what other code sees when it gets the entity brightness.
	 */
	private boolean ignoreSunlight;
	private boolean spawnsNaturally;

	public EntityHusk(World world) {
		super(world);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(CONVERTING, (byte) 0);
	}

	/**
	 * @return If it is about to become a zombie
	 */
	public boolean isTurningIntoZombie() {
		return dataWatcher.getWatchableObjectByte(CONVERTING) != 0;
	}

	/**
	 * It would die before the water can change it.
	 */
	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	/**
	 * Called before {@link #onSpawnWithEgg}, only these can come with a camel.
	 */
	public void setSpawnsNaturally() {
		spawnsNaturally = true;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		setVillager(false);
		if (spawnsNaturally && ConfigEntities.enableCamels && !isChild() && ridingEntity == null && rand.nextFloat() < CAMEL_CHANCE) {
			EntityCamelHusk.spawnWithRiders(this);
		}
		spawnsNaturally = false;
		return data;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		super.dropFewItems(hitByPlayer, looting);
		if (ridingEntity instanceof EntityCamelHusk && ModItems.RABBIT_FOOT.isEnabled()) {
			int count = rand.nextInt(2) + rand.nextInt(looting + 1);
			if (count > 0) {
				entityDropItem(ModItems.RABBIT_FOOT.newItemStack(count), 0);
			}
		}
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			return;
		}
		boolean converting = false;
		for (MobConversion conversion : MobConversion.values()) {
			if (conversion.tick(this)) {
				MobConversion.convert(this, new EntityZombie(worldObj), "entity.husk.converted_to_zombie");
				return;
			}
			converting |= conversion.isConverting(this);
		}
		dataWatcher.updateObject(CONVERTING, (byte) (converting ? 1 : 0));
	}

	@Override
	public boolean attackEntityAsMob(Entity entity) {
		boolean hurt = super.attackEntityAsMob(entity);
		if (hurt && getHeldItem() == null && entity instanceof EntityLivingBase living) {
			int difficulty = (int) RegionalDifficulty.get(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
			if (difficulty > 0) {
				living.addPotionEffect(new PotionEffect(Potion.hunger.id, HUNGER_TIME * difficulty));
			}
		}
		return hurt;
	}

	@Override
	public void onLivingUpdate() {
		ignoreSunlight = true;
		super.onLivingUpdate();
		ignoreSunlight = false;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return ignoreSunlight ? 0F : super.getBrightness(partialTicks);
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.husk.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.husk.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.husk.death";
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(Reference.MCAssetVer + ":entity.husk.step", 0.15F, 1);
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}
}
