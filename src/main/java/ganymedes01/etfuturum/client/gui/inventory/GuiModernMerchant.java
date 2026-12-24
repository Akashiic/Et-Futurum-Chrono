package ganymedes01.etfuturum.client.gui.inventory;

import com.google.common.collect.ImmutableList;
import ganymedes01.etfuturum.entities.villager.ContainerModernMerchant;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.network.MerchantOffersMessage;
import ganymedes01.etfuturum.network.MerchantOffersMessage.Offer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.NpcMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.village.MerchantRecipeList;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.List;

/**
 * Lists all trades, how much the villager knows and what it takes to learn more.
 */
public class GuiModernMerchant extends GuiContainer {

	private static final ResourceLocation TEXTURE = texture("gui/villager_trades");
	private static final ResourceLocation EXPERIENCE_BACKGROUND = texture("gui/villager_experience_background");
	private static final ResourceLocation EXPERIENCE_CURRENT = texture("gui/villager_experience_current");
	private static final ResourceLocation EXPERIENCE_RESULT = texture("gui/villager_experience_result");
	private static final ResourceLocation OUT_OF_STOCK = texture("gui/villager_out_of_stock");
	private static final ResourceLocation SCROLLER = texture("gui/villager_scroller");
	private static final ResourceLocation SCROLLER_DISABLED = texture("gui/villager_scroller_disabled");
	private static final ResourceLocation ARROW = texture("gui/villager_trade_arrow");
	private static final ResourceLocation ARROW_OUT_OF_STOCK = texture("gui/villager_trade_arrow_out_of_stock");
	private static final ResourceLocation STRIKETHROUGH = texture("gui/villager_discount_strikethrough");

	private static final int TEXT_COLOR = 0x404040;
	private static final int TEXTURE_WIDTH = 512;
	private static final int TEXTURE_HEIGHT = 256;
	private static final int VISIBLE_TRADES = 7;
	private static final int TRADE_X = 5;
	private static final int TRADE_Y = 18;
	private static final int TRADE_WIDTH = 88;
	private static final int TRADE_HEIGHT = 20;
	private static final int SCROLLER_X = 94;
	private static final int SCROLLER_WIDTH = 6;
	private static final int SCROLLER_HEIGHT = 27;
	private static final int SCROLL_HEIGHT = 139;
	private static final int BAR_X = 136;
	private static final int BAR_Y = 16;
	private static final int BAR_WIDTH = 102;
	private static final int BAR_HEIGHT = 5;
	private static final int RESULT_SLOT = 2;

	private final ContainerModernMerchant container;
	private final IMerchant merchant;
	private MerchantOffersMessage trades;
	private int selected;
	private int scroll;
	private boolean isDragging;

	public GuiModernMerchant(EntityPlayer player, MerchantOffersMessage trades) {
		this(player, new NpcMerchant(player));
		show(trades);
	}

	private GuiModernMerchant(EntityPlayer player, IMerchant merchant) {
		super(new ContainerModernMerchant(player.inventory, merchant));
		this.merchant = merchant;
		container = (ContainerModernMerchant) inventorySlots;
		xSize = 276;
	}

	/** The container needs to know the trades too, to do the same as the one of the server. */
	@SuppressWarnings("unchecked")
	private void show(MerchantOffersMessage newTrades) {
		trades = newTrades;
		MerchantRecipeList recipes = new MerchantRecipeList();
		for (Offer offer : trades.offers) {
			recipes.add(offer.recipe);
		}
		merchant.setRecipes(recipes);
		container.getMerchantInventory().resetRecipeAndSlots();
	}

	private static ResourceLocation texture(String name) {
		return new ResourceLocation("textures/" + name + ".png");
	}

	public void update(MerchantOffersMessage newTrades) {
		String title = trades.title;
		newTrades.title = title;
		show(newTrades);
		scrollTo(scroll);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		super.initGui();
		for (int i = 0; i < VISIBLE_TRADES; i++) {
			buttonList.add(new TradeButton(i));
		}
		scrollTo(scroll);
	}

	private int getMaxScroll() {
		return Math.max(trades.offers.size() - VISIBLE_TRADES, 0);
	}

	private void scrollTo(int row) {
		scroll = MathHelper.clamp_int(row, 0, getMaxScroll());
		for (Object button : buttonList) {
			if (button instanceof TradeButton trade) {
				trade.visible = trade.getOffer() != null;
			}
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button instanceof TradeButton trade) {
			selected = trade.id + scroll;
			container.setCurrentRecipeIndex(selected);
			ByteBuf data = Unpooled.buffer();
			data.writeInt(selected);
			mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|TrSel", data));
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) {
			scrollTo(scroll - Integer.signum(wheel));
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		isDragging = getMaxScroll() > 0 && func_146978_c/*isPointInRegion*/(SCROLLER_X, TRADE_Y, SCROLLER_WIDTH, SCROLL_HEIGHT, mouseX, mouseY);
		super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
		if (isDragging) {
			float part = (mouseY - guiTop - TRADE_Y - SCROLLER_HEIGHT / 2F) / (SCROLL_HEIGHT - SCROLLER_HEIGHT);
			scrollTo(Math.round(part * getMaxScroll()));
		} else {
			super.mouseClickMove(mouseX, mouseY, button, time);
		}
	}

	private Offer getSelected() {
		return selected < trades.offers.size() ? trades.offers.get(selected) : null;
	}

	private String getTitle() {
		if (trades.level == 0) {
			return trades.title.isEmpty() ? I18n.format(getNameKey(VillagerJob.NONE)) : StatCollector.canTranslate(trades.title) ? I18n.format(trades.title) : trades.title;
		}
		String name = trades.title.isEmpty() ? I18n.format(getNameKey(trades.job)) : trades.title;
		return I18n.format("etfuturum.merchant.title", name, I18n.format("etfuturum.merchant.level." + trades.level));
	}

	private static String getNameKey(VillagerJob job) {
		return "etfuturum.villager." + job.getName();
	}

	private void drawCentered(String text, int x, int y) {
		fontRendererObj.drawString(text, x - fontRendererObj.getStringWidth(text) / 2, y, TEXT_COLOR);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		drawCentered(getTitle(), 49 + xSize / 2, 6);
		fontRendererObj.drawString(I18n.format("container.inventory"), 107, ySize - 94, TEXT_COLOR);
		drawCentered(I18n.format("etfuturum.merchant.trades"), 53, 6);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft, guiTop, 0, 0, xSize, ySize, TEXTURE_WIDTH, TEXTURE_HEIGHT);

		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		boolean canScroll = getMaxScroll() > 0;
		int scrollerY = canScroll ? scroll * (SCROLL_HEIGHT - SCROLLER_HEIGHT) / getMaxScroll() : 0;
		draw(canScroll ? SCROLLER : SCROLLER_DISABLED, guiLeft + SCROLLER_X, guiTop + TRADE_Y + scrollerY, SCROLLER_WIDTH, SCROLLER_HEIGHT);

		Offer offer = getSelected();
		if (offer != null && offer.recipe.isRecipeDisabled()) {
			draw(OUT_OF_STOCK, guiLeft + 182, guiTop + 35, 28, 21);
		}
		if (trades.level > 0 && trades.level < VillagerData.MAX_LEVEL) {
			drawExperience(offer);
		}
		GL11.glDisable(GL11.GL_BLEND);
	}

	private void drawExperience(Offer offer) {
		int x = guiLeft + BAR_X;
		int y = guiTop + BAR_Y;
		draw(EXPERIENCE_BACKGROUND, x, y, BAR_WIDTH, BAR_HEIGHT);
		int start = VillagerData.getLevelExperience(trades.level);
		float scale = (float) BAR_WIDTH / (VillagerData.getLevelExperience(trades.level + 1) - start);
		int current = MathHelper.clamp_int(MathHelper.floor_float(scale * (trades.experience - start)), 0, BAR_WIDTH);
		drawPart(EXPERIENCE_CURRENT, x, y, 0, current);
		if (offer != null && inventorySlots.getSlot(RESULT_SLOT).getHasStack()) {
			int gained = Math.min(MathHelper.floor_float(scale * offer.experience), BAR_WIDTH - current);
			drawPart(EXPERIENCE_RESULT, x, y, current, gained);
		}
	}

	private void drawPart(ResourceLocation bar, int x, int y, int start, int width) {
		if (width > 0) {
			mc.getTextureManager().bindTexture(bar);
			func_146110_a/*drawModalRectWithCustomSizedTexture*/(x + start, y, start, 0, width, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
		}
	}

	private void draw(ResourceLocation sprite, int x, int y, int width, int height) {
		mc.getTextureManager().bindTexture(sprite);
		func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, width, height, width, height);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		for (Object button : buttonList) {
			if (button instanceof TradeButton trade && trade.visible) {
				trade.drawTooltip(mouseX, mouseY);
			}
		}
		Offer offer = getSelected();
		if (offer != null && trades.canRestock && offer.recipe.isRecipeDisabled() && func_146978_c/*isPointInRegion*/(186, 35, 22, 21, mouseX, mouseY)) {
			drawHoveringText(ImmutableList.of(I18n.format("etfuturum.merchant.deprecated")), mouseX, mouseY, fontRendererObj);
		}
		GL11.glDisable(GL11.GL_LIGHTING);
	}

	private final class TradeButton extends GuiButton {

		private static final int FIRST_X = 5;
		private static final int SECOND_X = 35;
		private static final int ARROW_X = 55;
		private static final int SOLD_X = 68;
		private static final int ITEM_Y = 1;

		private TradeButton(int row) {
			super(row, guiLeft + TRADE_X, guiTop + TRADE_Y + row * TRADE_HEIGHT, TRADE_WIDTH, TRADE_HEIGHT, "");
		}

		private Offer getOffer() {
			List<Offer> offers = trades.offers;
			return id + scroll < offers.size() ? offers.get(id + scroll) : null;
		}

		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY) {
			super.drawButton(mc, mouseX, mouseY);
			Offer offer = visible ? getOffer() : null;
			if (offer == null) {
				return;
			}
			GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
			GL11.glEnable(GL11.GL_BLEND);
			draw(offer.recipe.isRecipeDisabled() ? ARROW_OUT_OF_STOCK : ARROW, xPosition + ARROW_X, yPosition + 5, 10, 9);

			RenderHelper.enableGUIStandardItemLighting();
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			drawPrice(offer);
			if (offer.recipe.hasSecondItemToBuy()) {
				drawItem(offer.recipe.getSecondItemToBuy(), SECOND_X, null);
			}
			drawItem(offer.recipe.getItemToSell(), SOLD_X, null);
			RenderHelper.disableStandardItemLighting();
			GL11.glPopAttrib();
			GL11.glColor4f(1, 1, 1, 1);
		}

		private void drawPrice(Offer offer) {
			ItemStack price = offer.recipe.getItemToBuy();
			if (price.stackSize == offer.basePrice) {
				drawItem(price, FIRST_X, null);
				return;
			}
			drawItem(price, FIRST_X, String.valueOf(offer.basePrice));
			itemRender.renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), price, xPosition + FIRST_X + 14, yPosition + ITEM_Y, String.valueOf(price.stackSize));
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glColor4f(1, 1, 1, 1);
			draw(STRIKETHROUGH, xPosition + FIRST_X + 7, yPosition + ITEM_Y + 12, 9, 2);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			GL11.glEnable(GL11.GL_LIGHTING);
		}

		/**
		 * @param count null for how many there are
		 */
		private void drawItem(ItemStack stack, int x, String count) {
			itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, xPosition + x, yPosition + ITEM_Y);
			itemRender.renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), stack, xPosition + x, yPosition + ITEM_Y, count);
		}

		private void drawTooltip(int mouseX, int mouseY) {
			Offer offer = getOffer();
			if (offer == null || mouseY < yPosition || mouseY >= yPosition + height) {
				return;
			}
			int x = mouseX - xPosition;
			if (x >= FIRST_X && x < FIRST_X + 20) {
				renderToolTip(offer.recipe.getItemToBuy(), mouseX, mouseY);
			} else if (x >= SECOND_X && x < SECOND_X + 16 && offer.recipe.hasSecondItemToBuy()) {
				renderToolTip(offer.recipe.getSecondItemToBuy(), mouseX, mouseY);
			} else if (x >= SOLD_X - 3 && x < width) {
				renderToolTip(offer.recipe.getItemToSell(), mouseX, mouseY);
			}
		}
	}
}
