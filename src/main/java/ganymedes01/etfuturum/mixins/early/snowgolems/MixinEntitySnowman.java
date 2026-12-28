package ganymedes01.etfuturum.mixins.early.snowgolems;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntitySnowman.class)
public abstract class MixinEntitySnowman extends EntityGolem {

	protected MixinEntitySnowman(World world) {
		super(world);
	}

	/**
	 * They leave snow in all biomes where they don't melt.
	 */
	@ModifyConstant(method = "onLivingUpdate", constant = @Constant(floatValue = 0.8F))
	private float leaveSnowEverywhere(float temperature) {
		return ModernMobs.isKnown(this) ? Float.MAX_VALUE : temperature;
	}

	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"))
	private boolean obeyGameRule(World world, int x, int y, int z, Block snow, Operation<Boolean> original) {
		if (ModernMobs.isKnown(this) && (world.isRemote || !world.getGameRules().getGameRuleBooleanValue("mobGriefing"))) {
			return false;
		}
		return original.call(world, x, y, z, snow);
	}
}
