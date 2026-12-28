package ganymedes01.etfuturum.mixins.early.containernames;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartContainer;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Newer versions show which minecart it is.
 */
@Mixin(EntityMinecartContainer.class)
public abstract class MixinEntityMinecartContainer extends EntityMinecart {

	private MixinEntityMinecartContainer(World world) {
		super(world);
	}

	@ModifyReturnValue(method = "getInventoryName", at = @At("RETURN"))
	private String getModernName(String name) {
		if (hasCustomInventoryName()) {
			return name;
		}
		Class<?> type = getClass(); //Those of other mods are not one of these
		if (type == EntityMinecartChest.class) {
			return "item.minecartChest.name";
		}
		return type == EntityMinecartHopper.class ? "item.minecartHopper.name" : name;
	}
}
