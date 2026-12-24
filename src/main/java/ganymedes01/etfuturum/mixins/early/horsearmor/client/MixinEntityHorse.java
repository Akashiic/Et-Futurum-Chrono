package ganymedes01.etfuturum.mixins.early.horsearmor.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.items.ItemHorseArmor;
import net.minecraft.entity.passive.EntityHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The arrays of names and textures only know the armor of Minecraft.
 */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse {

	@Shadow
	private String field_110286_bQ;
	@Shadow
	private String[] field_110280_bR;

	@Shadow
	public abstract int func_110241_cb();

	@ModifyExpressionValue(method = "setHorseTexturePaths", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;func_110241_cb()I"))
	private int skipNewArmor(int index) {
		return ItemHorseArmor.Type.fromIndex(index) == null ? index : 0;
	}

	@Inject(method = "setHorseTexturePaths", at = @At("TAIL"))
	private void addNewArmor(CallbackInfo ci) {
		ItemHorseArmor.Type type = ItemHorseArmor.Type.fromIndex(func_110241_cb());
		if (type != null) {
			field_110280_bR[2] = type.oldTexture;
			field_110286_bQ += type.getName();
		}
	}
}
