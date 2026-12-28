package ganymedes01.etfuturum.mixins.early.blockuse;

import net.minecraft.block.BlockTNT;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockTNT.class)
public abstract class MixinBlockTNT {

	@Shadow
	public abstract void func_150114_a/*prime*/(World world, int x, int y, int z, int meta, EntityLivingBase igniter);

	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void lightWithFireCharge(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() == Items.fire_charge) {
			func_150114_a(world, x, y, z, 1, player);
			world.setBlockToAir(x, y, z);
			if (!player.capabilities.isCreativeMode) {
				held.stackSize--;
			}
			cir.setReturnValue(true);
		}
	}
}
