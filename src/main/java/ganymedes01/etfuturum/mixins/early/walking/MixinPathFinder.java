package ganymedes01.etfuturum.mixins.early.walking;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PathFinder.class)
public class MixinPathFinder {

	@Shadow
	private boolean isWoddenDoorAllowed;
	@Shadow
	private boolean isMovementBlockAllowed;
	@Shadow
	private boolean canEntityDrown;

	/**
	 * Those that extend it look for ways that aren't on the ground.
	 */
	@WrapMethod(method = "createEntityPathTo(Lnet/minecraft/entity/Entity;DDDF)Lnet/minecraft/pathfinding/PathEntity;")
	private PathEntity findModernPath(Entity entity, double x, double y, double z, float range, Operation<PathEntity> original) {
		if ((Class<?>) getClass() != PathFinder.class || !WalkingPathFinder.isUsedBy(entity)) {
			return original.call(entity, x, y, z, range);
		}
		ChunkCoordinates target = new ChunkCoordinates(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
		WalkingPathFinder.Result result = WalkingPathFinder.find((EntityLiving) entity, target, range, isWoddenDoorAllowed, isMovementBlockAllowed, canEntityDrown);
		//Vanilla has none if it is there already
		return result == null || result.path().getCurrentPathLength() <= 1 ? null : result.path();
	}
}
