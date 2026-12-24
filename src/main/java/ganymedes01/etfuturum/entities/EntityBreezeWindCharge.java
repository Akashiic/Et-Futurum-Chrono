package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import java.util.List;

/**
 * What breezes shoot. The burst is larger, and does not move blocks if mobs must not change them.
 */
public class EntityBreezeWindCharge extends EntityAbstractWindCharge {

	private static final float RADIUS = 3;

	public EntityBreezeWindCharge(World world) {
		super(world);
	}

	public EntityBreezeWindCharge(World world, EntityLivingBase owner, double x, double y, double z) {
		super(world, owner, x, y, z);
	}

	@Override
	protected List<Entity> burst(double x, double y, double z) {
		boolean movesBlocks = worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
		return WindBurst.create(worldObj, this, x, y, z, RADIUS, 1, movesBlocks, false, Reference.MCAssetVer + ":entity.breeze.wind_burst");
	}
}
