package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Lives in oceans and dries out on land.
 */
public class EntityNautilus extends EntityAbstractNautilus {

	private static final DamageSource DRY_OUT = new DamageSource("dryout").setDamageBypassesArmor();
	private static final int FULL_AIR = 300;
	private static final float SHELL_CHANCE = 0.05F;
	private static final float SHELL_LOOTING_CHANCE = 0.01F;

	public EntityNautilus(World world) {
		super(world);
		tasks.addTask(1, new EntityAIMate(this, 0.4D));
		tasks.addTask(4, new EntityAISwim.Panic(this, 1.6D));
	}

	@Override
	protected String getSoundName() {
		return isChild() ? "baby_nautilus" : "nautilus";
	}

	@Override
	protected double getTemptSpeed() {
		return 1.3D;
	}

	@Override
	protected double getChargeSpeed() {
		return 0.6D;
	}

	@Override
	public void onEntityUpdate() {
		int air = getAir();
		super.onEntityUpdate();
		if (!worldObj.isRemote) {
			AquaticMovement.updateAir(this, air, FULL_AIR, isInWater(), DRY_OUT);
		}
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityNautilus child = new EntityNautilus(worldObj);
		if (isTamed()) {
			child.setTamed(true);
			child.getOwnerReference().copyFrom(getOwnerReference());
		}
		return child;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (hitByPlayer && ModItems.NAUTILUS_SHELL.isEnabled() && rand.nextFloat() < SHELL_CHANCE + looting * SHELL_LOOTING_CHANCE) {
			dropItem(ModItems.NAUTILUS_SHELL.get(), 1);
		}
	}
}
