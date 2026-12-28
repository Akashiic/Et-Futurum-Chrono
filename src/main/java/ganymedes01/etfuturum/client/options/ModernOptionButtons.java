package ganymedes01.etfuturum.client.options;

import ganymedes01.etfuturum.client.gui.modern.SliderButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

/**
 * The buttons and sliders of the {@link ModernOption}s. They change the options on their own, because the screens of the game only know its options.
 */
public final class ModernOptionButtons {

	private static final int ID = 0x4B4F50;
	private static final int WIDTH = 150;
	private static final int HEIGHT = 20;

	private ModernOptionButtons() {
	}

	public static GuiButton create(ModernOption option) {
		return option.isSlider() ? new Slider(option) : new CycleButton(option);
	}

	/**
	 * @return What the button does, or null if there is nothing to say about it
	 */
	public static String getTooltip(GuiButton button) {
		return button instanceof OptionWidget ? ((OptionWidget) button).getOption().getTooltip() : null;
	}

	private interface OptionWidget {

		ModernOption getOption();
	}

	private static final class CycleButton extends GuiButton implements OptionWidget {

		private final ModernOption option;

		private CycleButton(ModernOption option) {
			super(ID, 0, 0, WIDTH, HEIGHT, option.getText());
			this.option = option;
		}

		@Override
		public ModernOption getOption() {
			return option;
		}

		@Override
		public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
			if (!super.mousePressed(mc, mouseX, mouseY)) {
				return false;
			}
			option.set(option.get() == option.max ? option.min : option.get() + 1);
			displayString = option.getText();
			ModernOptions.save();
			return true;
		}
	}

	private static final class Slider extends SliderButton implements OptionWidget {

		private final ModernOption option;

		private Slider(ModernOption option) {
			super(ID, 0, 0, WIDTH, HEIGHT, option.getPosition());
			this.option = option;
			displayString = option.getText();
		}

		@Override
		public ModernOption getOption() {
			return option;
		}

		@Override
		protected String getText(float value) {
			if (option == null) {
				return ""; //Still in the constructor
			}
			option.setPosition(value);
			return option.getText();
		}

		@Override
		protected void onChanged(float value) {
			//Already done, the text needs it
		}

		@Override
		protected void onReleased() {
			setValue(option.getPosition());
			ModernOptions.save();
		}
	}
}
