package ganymedes01.etfuturum.mixins.early.spawneggs;

import net.minecraft.entity.EntityList;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Newer versions name every spawn egg on its own ("Cow Spawn Egg" instead of "Spawn Cow"). Mobs without such a name keep the old one.
 */
@Mixin(ItemMonsterPlacer.class)
public abstract class MixinItemMonsterPlacer_Name extends Item {

	@Inject(method = "getItemStackDisplayName", at = @At("HEAD"), cancellable = true)
	private void etfuturum$useModernName(ItemStack stack, CallbackInfoReturnable<String> cir) {
		if (this != Items.spawn_egg) {
			return;
		}
		String mob = EntityList.getStringFromID(stack.getItemDamage());
		if (mob != null) {
			String key = "item.etfuturum.spawn_egg." + mob + ".name";
			if (StatCollector.canTranslate(key)) {
				cir.setReturnValue(StatCollector.translateToLocal(key));
			}
		}
	}
}
