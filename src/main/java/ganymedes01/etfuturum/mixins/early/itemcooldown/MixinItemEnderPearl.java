package ganymedes01.etfuturum.mixins.early.itemcooldown;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEnderPearl.class)
public class MixinItemEnderPearl {

	@Unique
	private static final int ETFUTURUM$COOLDOWN = 20;

	@Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
	private void waitForNextPearl(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		//Without that, pearls can't be thrown in creative mode
		if (player.capabilities.isCreativeMode && !ConfigFunctions.enableModernToolUse) {
			return;
		}
		if (ItemCooldowns.isActive(player, stack.getItem())) {
			cir.setReturnValue(stack);
		} else {
			ItemCooldowns.start(player, stack.getItem(), ETFUTURUM$COOLDOWN);
		}
	}
}
