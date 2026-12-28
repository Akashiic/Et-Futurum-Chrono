package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import net.minecraft.block.Block;
import net.minecraft.item.ItemColored;
import net.minecraft.item.ItemLilyPad;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The item is not as dark as the block any more.
 */
@Mixin(ItemLilyPad.class)
public abstract class MixinItemLilyPad extends ItemColored {

	@Unique
	private static final int etfuturum$COLOR = 0x71C35C;

	public MixinItemLilyPad(Block block, boolean hasSubtypes) {
		super(block, hasSubtypes);
	}

	@Override
	public int getColorFromItemStack(ItemStack stack, int pass) {
		return etfuturum$COLOR;
	}
}
