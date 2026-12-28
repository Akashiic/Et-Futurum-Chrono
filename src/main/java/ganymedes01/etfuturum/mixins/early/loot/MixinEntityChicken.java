package ganymedes01.etfuturum.mixins.early.loot;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityChicken.class)
public abstract class MixinEntityChicken extends EntityAnimal {

	public MixinEntityChicken(World world) {
		super(world);
	}

	@Inject(method = "dropFewItems", at = @At("TAIL"))
	private void etfuturum$dropMoreMeat(boolean hitByPlayer, int looting, CallbackInfo ci) {
		int count = Math.round(rand.nextFloat() * looting);
		if (count > 0 && ModernMobs.isKnown(this)) {
			dropItem(isBurning() ? Items.cooked_chicken : Items.chicken, count);
		}
	}
}
