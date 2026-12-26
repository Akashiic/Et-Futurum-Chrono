package ganymedes01.etfuturum.mixins.early.netherlicious;

import ganymedes01.etfuturum.compat.netherlicious.LegacyEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityList.class)
public class MixinEntityList {

	@Inject(method = "createEntityFromNBT", at = @At("HEAD"), cancellable = true)
	private static void convertSavedEntity(NBTTagCompound nbt, World world, CallbackInfoReturnable<Entity> cir) {
		if (!LegacyEntities.convertEntity(nbt, world)) {
			cir.setReturnValue(null);
		}
	}

	@ModifyVariable(method = "createEntityByName", at = @At("HEAD"), argsOnly = true)
	private static String convertName(String name) {
		return LegacyEntities.convertName(name);
	}
}
