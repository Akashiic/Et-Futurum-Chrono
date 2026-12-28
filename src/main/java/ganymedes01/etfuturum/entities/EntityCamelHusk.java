package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ai.EntityAIRiddenByMob;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * The camel of a husk and a parched. Whoever defeats them can keep it, but it has no children.
 */
public class EntityCamelHusk extends EntityCamel {

	private static final double CHARGE_SPEED = 4;
	private static final double WALK_SPEED = 2;
	private static final int MIN_FLESH = 2;

	public EntityCamelHusk(World world) {
		super(world);
		tasks.addTask(0, new EntityAIRiddenByMob(this, CHARGE_SPEED, WALK_SPEED));
	}

	/**
	 * Puts a husk that has just been spawned on a camel, with a parched behind it.
	 *
	 * @return The camel, or null if there is no space for it
	 */
	public static EntityCamelHusk spawnWithRiders(EntityHusk husk) {
		World world = husk.worldObj;
		EntityCamelHusk camel = new EntityCamelHusk(world);
		camel.setLocationAndAngles(husk.posX, husk.posY, husk.posZ, husk.rotationYaw, 0);
		if (!world.getCollidingBoundingBoxes(camel, camel.boundingBox).isEmpty() || world.isAnyLiquid(camel.boundingBox)) {
			return null;
		}
		camel.onSpawnWithEgg(null);
		if (!world.spawnEntityInWorld(camel)) {
			return null;
		}
		husk.setCurrentItemOrArmor(0, ModItems.IRON_SPEAR.isEnabled() ? ModItems.IRON_SPEAR.newItemStack() : new ItemStack(Items.iron_sword));
		husk.mountEntity(camel);
		if (ConfigEntities.enableParched) {
			EntityParched parched = new EntityParched(world);
			parched.setLocationAndAngles(husk.posX, husk.posY, husk.posZ, husk.rotationYaw, 0);
			parched.onSpawnWithEgg(null);
			if (world.spawnEntityInWorld(parched)) {
				camel.addRider(parched);
			}
		}
		return camel;
	}

	/**
	 * @return If both of them sit on the same camel
	 */
	public static boolean rideTogether(Entity first, Entity second) {
		return first.ridingEntity instanceof EntityMobSeat seat && seat.getMount() instanceof EntityCamel camel && (second == camel || camel.isRider(second))
				|| first.ridingEntity instanceof EntityCamel other && (second == other || other.isRider(second));
	}

	@Override
	protected String getMobName() {
		return "camel_husk";
	}

	@Override
	protected float getStepVolume() {
		return 0.4F;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.UNDEAD;
	}

	private boolean isRiddenByMob() {
		return riddenByEntity instanceof EntityLiving;
	}

	@Override
	protected boolean canRest() {
		return !isRiddenByMob();
	}

	@Override
	public boolean allowLeashing() {
		return !isRiddenByMob() && super.allowLeashing();
	}

	@Override
	protected boolean canDespawn() {
		return true;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		func_110163_bv/*enablePersistence*/();
		return super.interact(player);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return ModItems.RABBIT_FOOT.isEnabled() && stack.getItem() == ModItems.RABBIT_FOOT.get();
	}

	@Override
	protected boolean canFallInLove() {
		return false;
	}

	@Override
	public boolean canMateWith(EntityAnimal mate) {
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return null;
	}

	@Override
	public void setGrowingAge(int age) {
		super.setGrowingAge(Math.max(0, age));
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(Items.rotten_flesh, MIN_FLESH + rand.nextInt(2) + rand.nextInt(looting + 1));
	}

	@Override
	public boolean shouldDismountInWater(Entity rider) {
		return false;
	}
}
