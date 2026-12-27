package ganymedes01.etfuturum.mixins.early.overworldbiomes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends EntityAnimal {

	protected MixinEntityHorse(World world) {
		super(world);
	}

	/**
	 * One of ten groups are donkeys in vanilla, but meadows only have donkeys. Spawn eggs call this before the horse is in the world, and still give any of them.
	 */
	@ModifyExpressionValue(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 1))
	private int spawnDonkeysInMeadows(int original) {
		return addedToChunk && worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)) instanceof OverworldBiome biome
				&& biome.name.equals("meadow") ? 0 : original;
	}
}
