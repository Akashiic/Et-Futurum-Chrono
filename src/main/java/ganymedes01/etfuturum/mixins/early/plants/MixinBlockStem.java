package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockStem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStem.class)
public class MixinBlockStem extends BlockBush {

	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockLightValue(III)I"))
	private int growAtNight(World world, int x, int y, int z, Operation<Integer> original) {
		return PlantRules.getLightForCrops(world, x, y, z);
	}

	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"))
	private boolean growPumpkinWithoutFace(World world, int x, int y, int z, Block fruit, Operation<Boolean> original) {
		return original.call(world, x, y, z, PlantRules.getFruit(fruit));
	}

	@Dynamic("Servers with Bukkit grow both the stem and the fruit with it")
	@ModifyArg(method = "updateTick", at = @At(value = "INVOKE", target = "Lorg/bukkit/craftbukkit/v1_7_R4/event/CraftEventFactory;handleBlockGrowEvent(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;I)V", remap = false), index = 4, require = 0, expect = 0)
	private Block growPumpkinWithoutFaceWithBukkit(Block grown) {
		return PlantRules.getFruit(grown);
	}

	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
	private Block findPumpkinWithoutFace(World world, int x, int y, int z, Operation<Block> original) {
		return PlantRules.getFruitForStem(original.call(world, x, y, z));
	}

	/**
	 * Bone meal can grow the fruit too if it finishes the stem.
	 */
	@Inject(method = "func_149874_m", at = @At("TAIL"))
	private void tickGrownStem(World world, int x, int y, int z, CallbackInfo ci) {
		if (world.getBlock(x, y, z) == (Block) this && world.getBlockMetadata(x, y, z) == 7) {
			updateTick(world, x, y, z, world.rand);
		}
	}
}
