package ganymedes01.etfuturum.mixins.early.advancements;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIMate.class)
public class MixinEntityAIMate {

	@Shadow
	private EntityAnimal theAnimal;
	@Shadow
	private EntityAnimal targetMate;

	@ModifyExpressionValue(method = "spawnBaby", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityAnimal;createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/EntityAgeable;"))
	private EntityAgeable awardBreeding(EntityAgeable child) {
		if (child != null) {
			EntityPlayer player = theAnimal.func_146083_cb();
			OverworldAdvancementHandler.onBred(player == null ? targetMate.func_146083_cb() : player, theAnimal, child);
		}
		return child;
	}
}
