package ganymedes01.etfuturum.mixins.early.pose;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//Before depth strider, which makes the drag of the water weaker
@Mixin(value = EntityLivingBase.class, priority = 900)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final double ETFUTURUM$SPRINTING_DRAG = 0.9D;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean isPotionActive(Potion potion);

	@Unique
	private boolean etfuturum$isSprintingPlayer() {
		return isSprinting() && (Object) this instanceof EntityPlayer;
	}

	//The first constants are those of water
	@ModifyExpressionValue(method = "moveEntityWithHeading", at = {@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 0),
			@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 2)})
	private double sprintThroughWater(double drag) {
		//The potion changes the drag itself
		if (!etfuturum$isSprintingPlayer() || ModPotions.dolphinsGrace != null && isPotionActive(ModPotions.dolphinsGrace)) {
			return drag;
		}
		return ETFUTURUM$SPRINTING_DRAG;
	}

	@ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "CONSTANT", args = "doubleValue=0.02D", ordinal = 0))
	private double floatWhileSprinting(double gravity) {
		return etfuturum$isSprintingPlayer() ? 0 : gravity;
	}
}
