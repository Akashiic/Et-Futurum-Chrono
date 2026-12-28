package ganymedes01.etfuturum.mixins.early.tagsandeggs;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EntityAgeable.class, EntityHorse.class, EntityVillager.class})
public class MixinEggInteraction {

	/**
	 * Eggs of other mobs are like any other item.
	 */
	@ModifyExpressionValue(method = "interact", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;spawn_egg:Lnet/minecraft/item/Item;"))
	private Item ignoreOtherEggs(Item egg) {
		return ModernMobs.isKnown((Entity) (Object) this) ? null : egg;
	}
}
