package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.handlers.FallImpulseHandler;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.List;

/**
 * The one of players and dispensers.
 */
public class EntityWindCharge extends EntityAbstractWindCharge {

	private static final float RADIUS = 1.2F;
	private static final double KNOCKBACK = 1.22D;
	private static final int TICKS_WITHOUT_DEFLECTION = 5;
	private static final double MIN_CAMERA_DISTANCE = 3.5D;

	public EntityWindCharge(World world) {
		super(world);
	}

	public EntityWindCharge(World world, double x, double y, double z) {
		super(world);
		setPosition(x, y, z);
	}

	public EntityWindCharge(World world, EntityLivingBase owner) {
		super(world, owner, owner.posX, owner.boundingBox.minY + owner.getEyeHeight(), owner.posZ);
	}

	@Override
	protected List<Entity> burst(double x, double y, double z) {
		List<Entity> pushed = WindBurst.create(worldObj, this, x, y, z, RADIUS, KNOCKBACK, true, false, Reference.MCAssetVer + ":entity.wind_charge.wind_burst");
		for (Entity entity : pushed) {
			if (entity instanceof EntityPlayer player) {
				FallImpulseHandler.start(player, false);
			}
		}
		return pushed;
	}

	@Override
	protected boolean canBeDeflected() {
		return ticksExisted > TICKS_WITHOUT_DEFLECTION;
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return (ticksExisted >= 2 || distance >= MIN_CAMERA_DISTANCE * MIN_CAMERA_DISTANCE) && super.isInRangeToRenderDist(distance);
	}
}
