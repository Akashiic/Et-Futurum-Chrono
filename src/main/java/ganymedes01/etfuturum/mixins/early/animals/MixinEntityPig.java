package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPig.class)
public abstract class MixinEntityPig extends EntityAnimal {

	protected MixinEntityPig(World world) {
		super(world);
	}

	/**
	 * Players who sneak don't mount it.
	 */
	@ModifyExpressionValue(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityPig;getSaddled()Z"))
	private boolean stayOnGround(boolean isSaddled, EntityPlayer player) {
		return isSaddled && !(player.isSneaking() && ModernMobs.isKnown(this));
	}
}
