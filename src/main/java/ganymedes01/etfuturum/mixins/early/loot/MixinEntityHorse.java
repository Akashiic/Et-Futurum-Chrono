package ganymedes01.etfuturum.mixins.early.loot;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Zombie horses always drop two or three pieces of rotten flesh.
 */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends EntityAnimal {

	@Shadow
	public abstract int getHorseType();

	public MixinEntityHorse(World world) {
		super(world);
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (getHorseType() == 3 && ModernMobs.isKnown(this)) {
			dropItem(Items.rotten_flesh, 2 + rand.nextInt(2) + Math.round(rand.nextFloat() * looting));
		} else {
			super.dropFewItems(hitByPlayer, looting);
		}
	}
}
