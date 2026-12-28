package ganymedes01.etfuturum.mixins.early.plants.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockStem.class)
public class MixinBlockStem {

	@WrapOperation(method = "getState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/IBlockAccess;getBlock(III)Lnet/minecraft/block/Block;"))
	private Block bendToPumpkinWithoutFace(IBlockAccess world, int x, int y, int z, Operation<Block> original) {
		return PlantRules.getFruitForStem(original.call(world, x, y, z));
	}
}
