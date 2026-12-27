package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.ai.EntityAIBeg;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityAIBeg.class)
public class MixinEntityAIBeg {

	@WrapMethod(method = "hasPlayerGotBoneInHand")
	private boolean lookAtOffhand(EntityPlayer player, Operation<Boolean> original) {
		return original.call(player) || Offhand.get(player) != null && Offhand.test(player, () -> original.call(player));
	}
}
