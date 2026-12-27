package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	/**
	 * A bow in the hand that isn't used doesn't look drawn.
	 */
	@ModifyExpressionValue(method = "getItemIcon", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;itemInUse:Lnet/minecraft/item/ItemStack;", opcode = Opcodes.GETFIELD))
	private ItemStack getItemInUseOfHand(ItemStack itemInUse) {
		EntityPlayer player = etfuturum$self();
		return itemInUse != null && Offhand.isUsing(player) != Offhand.isSwapped(player) ? null : itemInUse;
	}

	/**
	 * The hook belongs to the main hand if both have a rod.
	 */
	@ModifyExpressionValue(method = "getItemIcon", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;fishEntity:Lnet/minecraft/entity/projectile/EntityFishHook;", opcode = Opcodes.GETFIELD))
	private EntityFishHook getHookOfHand(EntityFishHook hook) {
		EntityPlayer player = etfuturum$self();
		if (hook == null || !Offhand.isSwapped(player)) {
			return hook;
		}
		ItemStack main = Offhand.getOther(player);
		return main != null && main.getItem() == Items.fishing_rod ? null : hook;
	}

	@Unique
	private EntityPlayer etfuturum$self() {
		return (EntityPlayer) (Object) this;
	}
}
