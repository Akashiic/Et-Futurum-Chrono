package ganymedes01.etfuturum.mixins.early.books;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * CraftBukkit cuts the pages of a book when the player closes it.
 */
@Pseudo
@Mixin(targets = "org.bukkit.craftbukkit.v1_7_R4.inventory.CraftMetaBook", remap = false)
public class MixinCraftMetaBook {

	@ModifyConstant(method = {"addPage", "setPage"}, constant = @Constant(intValue = 256), require = 0)
	private int allowLongPages(int length) {
		return 1024;
	}
}
