package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(EntitySquid.class)
public abstract class MixinEntitySquid extends EntityWaterMob {

	@Unique
	private static final double etfuturum$FLEE_RANGE = 10;
	@Unique
	private static final double etfuturum$FULL_SPEED_RANGE = 5;
	@Unique
	private static final double etfuturum$FLEE_SPEED = 3;
	@Unique
	private static final int etfuturum$SPAWN_DEPTH = 13;
	@Unique
	private static final int etfuturum$SEA_LEVEL = 63;
	@Unique
	private static final byte etfuturum$STATE_SYNC_TENTACLES = 19;

	@Shadow
	public float squidRotation;
	@Shadow
	private float randomMotionVecX;
	@Shadow
	private float randomMotionVecY;
	@Shadow
	private float randomMotionVecZ;

	protected MixinEntitySquid(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntitySquid.class;
	}

	/**
	 * Clients wait for the server after each stroke, so that the tentacles move when the squid does.
	 */
	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"))
	private int syncTentacles(Random random, int bound, Operation<Integer> original) {
		if (etfuturum$isModern()) {
			if (worldObj.isRemote) {
				squidRotation = (float) Math.PI * 2;
				return 1;
			}
			worldObj.setEntityState(this, etfuturum$STATE_SYNC_TENTACLES);
		}
		return original.call(random, bound);
	}

	@Inject(method = "updateEntityActionState", at = @At("RETURN"))
	private void flee(CallbackInfo ci) {
		EntityLivingBase attacker = getAITarget();
		if (attacker == null || !inWater || !etfuturum$isModern()) {
			return;
		}
		double x = posX - attacker.posX;
		double y = posY - attacker.posY;
		double z = posZ - attacker.posZ;
		double distance = Math.sqrt(x * x + y * y + z * z);
		if (distance >= etfuturum$FLEE_RANGE || distance == 0) {
			return;
		}
		Material there = worldObj.getBlock(MathHelper.floor_double(posX + x), MathHelper.floor_double(posY + y), MathHelper.floor_double(posZ + z)).getMaterial();
		if (there != Material.water && there != Material.air) {
			return;
		}
		double speed = etfuturum$FLEE_SPEED - Math.max(0, distance - etfuturum$FULL_SPEED_RANGE) / etfuturum$FULL_SPEED_RANGE;
		randomMotionVecX = (float) (x * speed / 20);
		randomMotionVecY = there == Material.air ? 0 : (float) (y * speed / 20);
		randomMotionVecZ = (float) (z * speed / 20);
	}

	@Inject(method = "getCanSpawnHere", at = @At("HEAD"), cancellable = true)
	private void spawnInDeeperWater(CallbackInfoReturnable<Boolean> cir) {
		if (!etfuturum$isModern()) {
			return;
		}
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		cir.setReturnValue(y >= etfuturum$SEA_LEVEL - etfuturum$SPAWN_DEPTH && y <= etfuturum$SEA_LEVEL && worldObj.getBlock(x, y - 1, z).getMaterial() == Material.water
				&& worldObj.getBlock(x, y + 1, z).getMaterial() == Material.water && super.getCanSpawnHere());
	}
}
