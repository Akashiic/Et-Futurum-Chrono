package ganymedes01.etfuturum.mixins.early.loot;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySpider.class)
public abstract class MixinEntitySpider extends EntityMob {

	public MixinEntitySpider(World world) {
		super(world);
	}

	@Inject(method = "dropFewItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityMob;dropFewItems(ZI)V", shift = At.Shift.AFTER), cancellable = true)
	private void etfuturum$dropMoreEyes(boolean hitByPlayer, int looting, CallbackInfo ci) {
		if (!ModernMobs.isKnown(this)) {
			return;
		}
		int count = rand.nextInt(3) - 1 + Math.round(rand.nextFloat() * looting);
		if (hitByPlayer && count > 0) {
			dropItem(Items.spider_eye, count);
		}
		ci.cancel();
	}
}
