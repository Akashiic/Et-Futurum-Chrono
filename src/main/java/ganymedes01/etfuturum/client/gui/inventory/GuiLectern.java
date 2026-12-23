package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.LecternMessage;
import ganymedes01.etfuturum.tileentities.TileEntityLectern;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Everyone who reads the same lectern sees the same page.
 */
public class GuiLectern extends GuiScreenBook {

	private static final int DONE_BUTTON = 0;
	private static final int TAKE_BUTTON = 10;
	private static final int BUTTON_Y = 196;

	private final TileEntityLectern lectern;
	private final EntityPlayer player;
	/** The page the lectern had the last time. */
	private int lastPage;

	public GuiLectern(EntityPlayer player, TileEntityLectern lectern) {
		super(player, lectern.getBook(), false);
		this.lectern = lectern;
		this.player = player;
		lastPage = lectern.getPage();
		currPage = lastPage;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		super.initGui();
		if (player.capabilities.allowEdit) {
			for (GuiButton button : (Iterable<GuiButton>) buttonList) {
				if (button.id == DONE_BUTTON) {
					button.width = 98;
				}
			}
			buttonList.add(new GuiButton(TAKE_BUTTON, width / 2 + 2, BUTTON_Y, 98, 20, I18n.format("lectern.take_book")));
		}
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (lectern.isInvalid() || lectern.getBook() == null || player.getDistanceSq(lectern.xCoord + 0.5D, lectern.yCoord + 0.5D, lectern.zCoord + 0.5D) > 64) {
			mc.displayGuiScreen(null);
		} else if (lectern.getPage() != lastPage) {
			lastPage = lectern.getPage();
			currPage = lastPage;
			setWorldAndResolution(mc, width, height); //Shows or hides the buttons for the pages
		}
	}

	private void send(int page) {
		EtFuturum.networkWrapper.sendToServer(new LecternMessage(lectern.xCoord, lectern.yCoord, lectern.zCoord, page));
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		switch (button.id) {
			case DONE_BUTTON -> mc.displayGuiScreen(null);
			case TAKE_BUTTON -> {
				send(LecternMessage.TAKE_BOOK);
				mc.displayGuiScreen(null);
			}
			default -> {
				int page = currPage;
				super.actionPerformed(button);
				if (currPage != page) {
					send(currPage);
				}
			}
		}
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
