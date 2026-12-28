package ganymedes01.etfuturum.mixins.early.placement;

import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockNewDoor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemDoor.class)
public class MixinItemDoor {

	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void etfuturum$placeLikeOtherBlocks(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Items.wooden_door || (Object) this == Items.iron_door) {
			cir.setReturnValue(ItemBlockNewDoor.placeDoor((Object) this == Items.wooden_door ? Blocks.wooden_door : Blocks.iron_door, stack, player, world, x, y, z, side, hitX, hitZ));
		}
	}
}
