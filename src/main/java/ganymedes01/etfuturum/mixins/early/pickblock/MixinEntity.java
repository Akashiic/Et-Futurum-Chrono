package ganymedes01.etfuturum.mixins.early.pickblock;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.ModEntityList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Forge only finds the eggs of entities that have one of the few IDs of 1.7.10.
 */
@Mixin(Entity.class)
public class MixinEntity {

	@ModifyReturnValue(method = "getPickedResult", at = @At("RETURN"), remap = false)
	private ItemStack pickOwnItem(ItemStack picked, MovingObjectPosition target) {
		if (picked != null) {
			return picked;
		}
		Entity entity = (Entity) (Object) this;
		if (entity instanceof EntityNewBoat) {
			return ((EntityNewBoat) entity).getBoatDrop();
		}
		if (entity instanceof EntityEnderCrystal && ModItems.END_CRYSTAL.isEnabled()) {
			return ModItems.END_CRYSTAL.newItemStack();
		}
		return ModEntityList.eggIds.containsKey(entity.getClass()) ? ModEntityList.getEggFromEntity(entity) : null;
	}
}
