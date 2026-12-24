package ganymedes01.etfuturum.mixins.early.armadillos;

import ganymedes01.etfuturum.entities.EntityArmadillo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Spiders run from armadillos that are not rolled up. They don't have tasks yet, so this replaces what they do for a while.
 */
@Mixin(EntitySpider.class)
public abstract class MixinEntitySpider extends EntityMob {

	@Unique
	private static final int ETFUTURUM$CHECK_INTERVAL = 10;
	@Unique
	private static final double ETFUTURUM$AVOID_DISTANCE = 6;

	@Unique
	private int etfuturum$avoidTicks;

	public MixinEntitySpider(World world) {
		super(world);
	}

	@Override
	protected void updateEntityActionState() {
		if (etfuturum$avoidTicks > 0) {
			etfuturum$avoidTicks--;
		}
		if ((ticksExisted + getEntityId()) % ETFUTURUM$CHECK_INTERVAL == 0) {
			etfuturum$avoidArmadillos();
		}
		super.updateEntityActionState();
	}

	@Unique
	@SuppressWarnings("unchecked")
	private void etfuturum$avoidArmadillos() {
		for (EntityArmadillo armadillo : (List<EntityArmadillo>) worldObj.getEntitiesWithinAABB(EntityArmadillo.class, boundingBox.expand(ETFUTURUM$AVOID_DISTANCE, 3, ETFUTURUM$AVOID_DISTANCE))) {
			if (armadillo.isScared() || !armadillo.isEntityAlive() || !canEntityBeSeen(armadillo)) {
				continue;
			}
			boolean isAvoiding = etfuturum$avoidTicks > 0 && hasPath();
			etfuturum$avoidTicks = ETFUTURUM$CHECK_INTERVAL * 2;
			entityToAttack = null;
			if (!isAvoiding) {
				Vec3 target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this, 16, 7, Vec3.createVectorHelper(armadillo.posX, armadillo.posY, armadillo.posZ));
				if (target != null && armadillo.getDistanceSq(target.xCoord, target.yCoord, target.zCoord) > armadillo.getDistanceSqToEntity(this)) {
					setPathToEntity(worldObj.getEntityPathToXYZ(this, MathHelper.floor_double(target.xCoord), MathHelper.floor_double(target.yCoord), MathHelper.floor_double(target.zCoord), 16, true, false, false, true));
				}
			}
			return;
		}
	}

	@Inject(method = "findPlayerToAttack", at = @At("HEAD"), cancellable = true)
	private void ignorePlayersWhileAvoiding(CallbackInfoReturnable<Entity> cir) {
		if (etfuturum$avoidTicks > 0) {
			cir.setReturnValue(null);
		}
	}
}
