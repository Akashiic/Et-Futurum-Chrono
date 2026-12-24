package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEmptyMap;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEmptyMap.class)
public class MixinItemEmptyMap {

	@Inject(method = "onItemRightClick", at = @At("HEAD"))
	private void playMapSound(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if (!world.isRemote) {
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":ui.cartography_table.take_result", 1.0F, 1.0F);
		}
	}
}
