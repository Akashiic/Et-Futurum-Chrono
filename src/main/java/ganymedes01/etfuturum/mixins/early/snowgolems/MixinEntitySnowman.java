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

	/**
	 * Where it is asked if the snow can lie there, because servers with Bukkit place it in another way.
	 */
	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;canPlaceBlockAt(Lnet/minecraft/world/World;III)Z"))
	private boolean obeyGameRule(Block snow, World world, int x, int y, int z, Operation<Boolean> original) {
		if (ModernMobs.isKnown(this) && (world.isRemote || !world.getGameRules().getGameRuleBooleanValue("mobGriefing"))) {
			return false;
		}
		return original.call(snow, world, x, y, z);
	}
}
