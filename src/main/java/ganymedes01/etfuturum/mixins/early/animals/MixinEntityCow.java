package ganymedes01.etfuturum.mixins.early.animals;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityCow.class)
public abstract class MixinEntityCow extends EntityAnimal {

	protected MixinEntityCow(World world) {
		super(world);
	}

	/**
	 * Calves have no milk, and players in creative mode get a bucket of it once.
	 */
	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void changeMilking(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.getHeldItem();
		if (held == null || held.getItem() != Items.bucket || !ModernMobs.isKnown(this)) {
			return;
		}
		if (isChild()) {
			cir.setReturnValue(super.interact(player));
		} else if (player.capabilities.isCreativeMode) {
			if (!player.inventory.hasItem(Items.milk_bucket)) {
				player.inventory.addItemStackToInventory(new ItemStack(Items.milk_bucket));
			}
			cir.setReturnValue(true);
		}
	}
}
