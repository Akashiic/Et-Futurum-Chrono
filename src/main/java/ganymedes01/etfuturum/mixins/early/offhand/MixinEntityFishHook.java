package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityFishHook.class)
public class MixinEntityFishHook {

	@Shadow
	public EntityPlayer field_146042_b; //The one who fishes

	/**
	 * It disappears if its owner doesn't hold a rod, and looks for the enchantments of what is held.
	 */
	@WrapMethod(method = "onUpdate")
	private void fishWithOffhand(Operation<Void> original) {
		if (field_146042_b != null && !Offhand.isSwapped(field_146042_b) && Offhand.isOnlyInOffhand(field_146042_b, Items.fishing_rod)) {
			Offhand.run(field_146042_b, original::call);
		} else {
			original.call();
		}
	}
}
