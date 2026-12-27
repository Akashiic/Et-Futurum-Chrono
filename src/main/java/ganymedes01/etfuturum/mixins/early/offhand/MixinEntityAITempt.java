package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAITempt.class)
public class MixinEntityAITempt {

	@Shadow
	private EntityPlayer temptingPlayer;
	@Shadow
	private Item field_151484_k; //What the entity follows

	@ModifyExpressionValue(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;getCurrentEquippedItem()Lnet/minecraft/item/ItemStack;"))
	private ItemStack lookAtOffhand(ItemStack held) {
		return Offhand.isOnlyInOffhand(temptingPlayer, field_151484_k) ? Offhand.get(temptingPlayer) : held;
	}
}
