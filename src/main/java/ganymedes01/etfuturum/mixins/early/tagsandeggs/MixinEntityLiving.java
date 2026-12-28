package ganymedes01.etfuturum.mixins.early.tagsandeggs;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.SpawnEggOffspring;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Name tags and spawn eggs come before anything else that a click on a mob does, like trading or getting on it.
 */
@Mixin(EntityLiving.class)
public class MixinEntityLiving {

	@Inject(method = "interactFirst", at = @At("HEAD"), cancellable = true)
	private void useTagOrEgg(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		EntityLiving mob = (EntityLiving) (Object) this;
		ItemStack held = player.inventory.getCurrentItem();
		if (held == null || !mob.isEntityAlive() || !ModernMobs.isKnown(mob)) {
			return;
		}
		if (held.getItem() == Items.name_tag ? held.interactWithEntity(player, mob) : held.getItem() == Items.spawn_egg && SpawnEggOffspring.use(mob, player, held)) {
			cir.setReturnValue(true);
		}
	}
}
