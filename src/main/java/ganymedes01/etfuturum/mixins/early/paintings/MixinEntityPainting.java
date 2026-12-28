package ganymedes01.etfuturum.mixins.early.paintings;

import ganymedes01.etfuturum.items.ModernPaintings;
import net.minecraft.entity.item.EntityPainting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;

@Mixin(EntityPainting.class)
public class MixinEntityPainting {

	@Redirect(method = "<init>(Lnet/minecraft/world/World;IIII)V", at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;isEmpty()Z", remap = false))
	private boolean keepBiggestPaintings(ArrayList<EntityPainting.EnumArt> fitting) {
		ModernPaintings.keepChoices(fitting);
		return fitting.isEmpty();
	}
}
