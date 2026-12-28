package ganymedes01.etfuturum.mixins.early.despawning;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving extends EntityLivingBase {

	protected MixinEntityLiving(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean getLeashed();

	@ModifyExpressionValue(method = "despawnEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;canDespawn()Z"))
	private boolean keepRiders(boolean canDespawn) {
		return canDespawn && (ridingEntity == null && !getLeashed() || !ModernMobs.isKnown(this));
	}

	@ModifyReturnValue(method = "allowLeashing", at = @At("RETURN"))
	private boolean leaveVillagers(boolean allowsLeashing) {
		return allowsLeashing && !((Object) this instanceof EntityVillager && ModernMobs.isKnown(this));
	}
}
