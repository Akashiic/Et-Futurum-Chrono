package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.SheepColors;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

@Mixin(EntitySheep.class)
public abstract class MixinEntitySheep extends EntityAnimal {

	protected MixinEntitySheep(World world) {
		super(world);
	}

	@WrapOperation(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntitySheep;getRandomFleeceColor(Ljava/util/Random;)I"))
	private int chooseByBiome(Random random, Operation<Integer> original) {
		return ModernMobs.isKnown(this) ? SheepColors.getForBiome(this, random) : original.call(random);
	}
}
