package ganymedes01.etfuturum.mixins.early.villagers;

import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Village.class)
public abstract class MixinVillage {

	@Shadow
	private World worldObj;
	@Shadow
	@Final
	private ChunkCoordinates center;
	@Shadow
	private int villageRadius;

	/** Where villagers have beds they call golems themselves. Old villages without beds still get theirs like before. */
	@Inject(method = "tryGetIronGolemSpawningLocation", at = @At("HEAD"), cancellable = true)
	private void leaveGolemsToVillagers(int x, int y, int z, int width, int height, int depth, CallbackInfoReturnable<Object> cir) {
		if (!VillagePlaces.get(worldObj).getUsed(VillagePlaces.Kind.HOME, center.posX, center.posY, center.posZ, villageRadius).isEmpty()) {
			cir.setReturnValue(null);
		}
	}
}
