package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.BlockCrops;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSeedFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Crops cannot be planted where they would not stay because it is too dark.
 */
@Mixin({ItemSeeds.class, ItemSeedFood.class})
public abstract class MixinItemSeeds extends Item implements IPlantable {

	@WrapOperation(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isAirBlock(III)Z"))
	private boolean needLight(World world, int x, int y, int z, Operation<Boolean> original) {
		return original.call(world, x, y, z) && (!(getPlant(world, x, y, z) instanceof BlockCrops crop) || PlantRules.hasLightToStay(world, x, y, z) || crop.canBlockStay(world, x, y, z));
	}
}
