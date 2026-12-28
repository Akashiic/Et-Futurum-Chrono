package ganymedes01.etfuturum.mixins.early.placement;

import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockDyedBed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBed.class)
public class MixinItemBed {

	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void etfuturum$placeAnywhere(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Items.bed) {
			cir.setReturnValue(ItemBlockDyedBed.placeBed(Blocks.bed, stack, player, world, x, y, z, side));
		}
	}
}
