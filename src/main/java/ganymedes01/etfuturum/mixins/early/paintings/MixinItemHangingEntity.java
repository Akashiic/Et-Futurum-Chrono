package ganymedes01.etfuturum.mixins.early.paintings;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.items.ModernPaintings;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.item.ItemHangingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemHangingEntity.class)
public class MixinItemHangingEntity {

	@ModifyExpressionValue(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemHangingEntity;createHangingEntity(Lnet/minecraft/world/World;IIII)Lnet/minecraft/entity/EntityHanging;"))
	private EntityHanging usePaintingOfItem(EntityHanging entity, @Local(argsOnly = true) ItemStack stack) {
		EntityPainting.EnumArt art = ModernPaintings.getArt(stack);
		if (art != null && entity instanceof EntityPainting painting) {
			painting.art = art;
			painting.setDirection(painting.hangingDirection);
		}
		return entity;
	}
}
