package ganymedes01.etfuturum.mixins.early.advancements;

import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityFishHook.class)
public class MixinEntityFishHook {

	@Shadow
	public EntityPlayer field_146042_b; //The one who fishes

	/**
	 * What comes out of the water.
	 */
	@Inject(method = "func_146033_f", at = @At("RETURN"))
	private void awardFish(CallbackInfoReturnable<ItemStack> cir) {
		ItemStack stack = cir.getReturnValue();
		if (stack != null && stack.getItem() == Items.fish && field_146042_b != null) {
			OverworldAdvancement.FISHY_BUSINESS.award(field_146042_b);
		}
	}
}
