package ganymedes01.etfuturum.mixins.early.doorpaths;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.BaseDoor;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.pathfinding.PathFinder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PathFinder.class)
public class MixinPathFinder {

	/**
	 * It only knows the doors of oak, so those who can open or break doors would never walk to others.
	 */
	@ModifyExpressionValue(method = "func_82565_a", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Blocks;wooden_door:Lnet/minecraft/block/Block;"))
	private static Block includeOtherWood(Block oak, @Local(ordinal = 0) Block block) {
		return block instanceof BaseDoor && block.getMaterial() == Material.wood ? block : oak;
	}
}
