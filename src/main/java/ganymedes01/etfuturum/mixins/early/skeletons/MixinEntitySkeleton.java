package ganymedes01.etfuturum.mixins.early.skeletons;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.EntityTippedArrowSkeleton;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIBowAttack;
import ganymedes01.etfuturum.entities.ai.ExtendedEntityMoveHelper;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.init.Items;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySkeleton.class)
public abstract class MixinEntitySkeleton extends EntityMob implements IRangedAttackMob {

	@Shadow
	private EntityAIArrowAttack aiArrowAttack;

	@Unique
	private EntityAIBowAttack<?> etfuturum$bowAttack;

	protected MixinEntitySkeleton(World world) {
		super(world);
	}

	/**
	 * Not for skeletons of other mods, which may have a fight of their own.
	 */
	@Inject(method = "setCombatTask", at = @At("RETURN"))
	private void walkWhileShooting(CallbackInfo ci) {
		EntitySkeleton skeleton = (EntitySkeleton) (Object) this;
		if (ModernMobs.getType(skeleton) != EntitySkeleton.class && !(skeleton instanceof EntityTippedArrowSkeleton)) {
			return;
		}
		if (etfuturum$bowAttack == null) {
			etfuturum$bowAttack = new EntityAIBowAttack<>(skeleton, 1, () -> etfuturum$getRestTime(skeleton), 15);
			moveHelper = new ExtendedEntityMoveHelper(this);
		}
		tasks.removeTask(etfuturum$bowAttack);
		if (getHeldItem() != null && getHeldItem().getItem() == Items.bow) {
			tasks.removeTask(aiArrowAttack);
			tasks.addTask(4, etfuturum$bowAttack);
		}
	}

	/**
	 * Water, rain and powder snow protect them.
	 */
	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;canBlockSeeTheSky(III)Z"))
	private boolean stayWet(boolean seesSky) {
		return seesSky && !(ModernMobs.isKnown(this) && isWet());
	}

	@Unique
	private static int etfuturum$getRestTime(EntitySkeleton skeleton) {
		int interval = skeleton instanceof EntityTippedArrowSkeleton tipped ? tipped.getShotInterval() : 0;
		if (interval > 0) {
			return interval - EntityAIBowAttack.DRAW_TIME;
		}
		return skeleton.worldObj.difficultySetting == EnumDifficulty.HARD ? 20 : 40;
	}
}
