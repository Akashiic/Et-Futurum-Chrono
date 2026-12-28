package ganymedes01.etfuturum.mixins.early.books.client;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Sounds like a page.
 */
@Mixin(targets = "net.minecraft.client.gui.GuiScreenBook$NextPageButton")
public abstract class MixinGuiScreenBook_NextPageButton extends GuiButton {

	private MixinGuiScreenBook_NextPageButton(int id, int x, int y, String text) {
		super(id, x, y, text);
	}

	@Override
	public void func_146113_a/*playPressSound*/(SoundHandler sounds) {
		sounds.playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation(Reference.MCAssetVer + ":item.book.page_turn"), 1));
	}
}
