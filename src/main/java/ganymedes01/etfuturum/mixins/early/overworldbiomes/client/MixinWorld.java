package ganymedes01.etfuturum.mixins.early.overworldbiomes.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.OverworldFog;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public class MixinWorld {

	@ModifyReturnValue(method = "getFogColor", at = @At("RETURN"))
	private Vec3 applyBiomeFog(Vec3 original, float partialTicks) {
		return OverworldFog.INSTANCE.apply((World) (Object) this, original, partialTicks);
	}
}
