package ganymedes01.etfuturum.mixins.early.itemframes;

import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHangingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemHangingEntity.class)
public class MixinItemHangingEntity {

	@Shadow
	@Final
	private Class<?> hangingEntityClass;

	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void placeOnFloorOrCeiling(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (side > 1 || hangingEntityClass != (Class<?>) EntityItemFrame.class || !player.canPlayerEdit(x, y, z, side, stack)) {
			return;
		}
		EntityItemFrame frame = new EntityItemFrame(world, x, y, z, side == 1 ? ItemFrames.UP : ItemFrames.DOWN);
		if (frame.onValidSurface()) {
			if (!world.isRemote) {
				world.spawnEntityInWorld(frame);
			}
			stack.stackSize--;
		}
		cir.setReturnValue(true);
	}
}
