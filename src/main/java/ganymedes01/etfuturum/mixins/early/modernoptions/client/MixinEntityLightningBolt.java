package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLightningBolt.class)
public class MixinEntityLightningBolt {

	@WrapOperation(method = "onUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;lastLightningBolt:I", opcode = Opcodes.PUTFIELD))
	private void hideFlash(World world, int time, Operation<Void> original) {
		if (!world.isRemote || !ModernOption.HIDE_SKY_FLASHES.isOn()) {
			original.call(world, time);
		}
	}
}
