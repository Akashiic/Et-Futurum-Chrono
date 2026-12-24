package ganymedes01.etfuturum.mixins.early.spear;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie extends EntityMob {

	protected MixinEntityZombie(World world) {
		super(world);
	}

	/**
	 * Half of the ones that would have a sword.
	 */
	@Inject(method = "addRandomArmor", at = @At("TAIL"))
	private void giveSpear(CallbackInfo ci) {
		if (getHeldItem() != null && getHeldItem().getItem() == Items.iron_sword && rand.nextBoolean()) {
			setCurrentItemOrArmor(0, ModItems.IRON_SPEAR.newItemStack());
		}
	}
}
