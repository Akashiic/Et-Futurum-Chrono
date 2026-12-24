package ganymedes01.etfuturum.mixins.early.depthstrider;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.enchantment.DepthStrider;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final double ETFUTURUM$LAND_DRAG = 0.546D;

	@Unique
	private float etfuturum$waterEfficiency;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract float getAIMoveSpeed();

	@Shadow
	public abstract boolean isPotionActive(Potion potion);

	//The first call and the first constants are those of water
	@ModifyArg(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;moveFlying(FFF)V", ordinal = 0), index = 2)
	private float moveFasterInWater(float speed) {
		etfuturum$waterEfficiency = DepthStrider.getEfficiency((EntityLivingBase) (Object) this);
		return speed + (getAIMoveSpeed() - speed) * etfuturum$waterEfficiency;
	}

	@ModifyExpressionValue(method = "moveEntityWithHeading", at = {@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 0),
			@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 2)})
	private double changeWaterDrag(double drag) {
		//Which changes the drag itself, whatever the boots are
		if (ModPotions.dolphinsGrace != null && isPotionActive(ModPotions.dolphinsGrace)) {
			return drag;
		}
		return drag + (ETFUTURUM$LAND_DRAG - drag) * etfuturum$waterEfficiency;
	}
}
