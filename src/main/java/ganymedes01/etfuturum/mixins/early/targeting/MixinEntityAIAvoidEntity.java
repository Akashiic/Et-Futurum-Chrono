package ganymedes01.etfuturum.mixins.early.targeting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.PlayerSearch;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIAvoidEntity.class)
public class MixinEntityAIAvoidEntity {

	@Shadow
	private EntityCreature theEntity;

	/**
	 * Only flees from players that it sees and that could hurt it, not in creative mode.
	 */
	@WrapOperation(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getClosestPlayerToEntity(Lnet/minecraft/entity/Entity;D)Lnet/minecraft/entity/player/EntityPlayer;"))
	private EntityPlayer findVisiblePlayer(World world, Entity entity, double range, Operation<EntityPlayer> original) {
		if (ModernMobs.isKnown(theEntity)) {
			return PlayerSearch.findNearest(theEntity, range, theEntity.getEntitySenses()::canSee);
		}
		return original.call(world, entity, range);
	}
}
