package ganymedes01.etfuturum.mixins.early.creepers;

import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityCreeper.class)
public abstract class MixinEntityCreeper extends EntityMob {

	protected MixinEntityCreeper(World world) {
		super(world);
	}

	@Shadow
	public abstract void func_146079_cb/*ignite*/();

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void useFireCharge(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack stack = player.inventory.getCurrentItem();
		if (stack == null || stack.getItem() != Items.fire_charge) {
			return;
		}
		player.swingItem();
		if (!worldObj.isRemote) {
			playSound(Reference.MCAssetVer + ":item.firecharge.use", 1, rand.nextFloat() * 0.4F + 0.8F);
			func_146079_cb/*ignite*/();
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
		}
		cir.setReturnValue(true);
	}

	/**
	 * Goats that ram them have nothing to fear.
	 */
	@Override
	public void setAttackTarget(EntityLivingBase target) {
		if (!(target instanceof EntityGoat)) {
			super.setAttackTarget(target);
		}
	}
}
