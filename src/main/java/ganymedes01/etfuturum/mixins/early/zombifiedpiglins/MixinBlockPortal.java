package ganymedes01.etfuturum.mixins.early.zombifiedpiglins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockPortal.class)
public class MixinBlockPortal {

	@Unique
	private static final int etfuturum$PLAYER_RANGE = 128;

	/**
	 * Portals of loaded chunks would fill up with them while nobody is there.
	 */
	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemMonsterPlacer;spawnCreature(Lnet/minecraft/world/World;IDDD)Lnet/minecraft/entity/Entity;"))
	private Entity spawnOnlyNearPlayers(World world, int id, double x, double y, double z, Operation<Entity> original) {
		return world.getClosestPlayer(x, y, z, etfuturum$PLAYER_RANGE) == null ? null : original.call(world, id, x, y, z);
	}
}
