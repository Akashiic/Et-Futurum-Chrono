package ganymedes01.etfuturum.mixins.early.blockuse;

import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockMobHead;
import net.minecraft.block.BlockNote;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockNote.class)
public class MixinBlockNote {

	/**
	 * A head is placed on the block, which then sounds like the mob.
	 */
	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void placeHead(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.getHeldItem();
		if (side == 1 && held != null && (held.getItem() instanceof ItemSkull || held.getItem() instanceof ItemBlockMobHead)) {
			cir.setReturnValue(false);
		}
	}
}
