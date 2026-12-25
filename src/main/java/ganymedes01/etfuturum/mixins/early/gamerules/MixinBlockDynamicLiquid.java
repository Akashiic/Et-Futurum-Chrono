package ganymedes01.etfuturum.mixins.early.gamerules;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Two source blocks next to each other make a third one if the rule of the liquid says so.
 */
@Mixin(BlockDynamicLiquid.class)
public abstract class MixinBlockDynamicLiquid extends BlockLiquid {

	private MixinBlockDynamicLiquid(Material material) {
		super(material);
	}

	@ModifyExpressionValue(method = "updateTick", at = @At(value = "FIELD", target = "Lnet/minecraft/block/material/Material;water:Lnet/minecraft/block/material/Material;", opcode = Opcodes.GETSTATIC, ordinal = 0), require = 0)
	private Material checkRule(Material water, @Local(argsOnly = true) World world) {
		if (blockMaterial == Material.lava) {
			return ModernGameRule.LAVA_SOURCES.isEnabled(world) ? blockMaterial : water;
		}
		return blockMaterial != water || ModernGameRule.WATER_SOURCES.isEnabled(world) ? water : null;
	}
}
