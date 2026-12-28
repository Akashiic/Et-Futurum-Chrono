package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemLilyPad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemLilyPad.class)
public class MixinItemLilyPad {

	@WrapOperation(method = "onItemRightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"))
	private Material etfuturum$placeOnIce(Block ground, Operation<Material> original) {
		return BlockSupport.isThinIce(ground) ? Material.water : original.call(ground);
	}
}
