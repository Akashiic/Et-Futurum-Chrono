package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.client.gui.modern.TabBar;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.client.gui.worlds.GuiGameRules;
import ganymedes01.etfuturum.client.gui.worlds.WorldCreator;
import ganymedes01.etfuturum.gamerule.GameRuleInfo;
import ganymedes01.etfuturum.gamerule.NewWorldRules;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.WorldInfo;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Has the tabs of newer versions. The buttons are the ones of 1.7.10, so that what other mods do with them still works.
 */
@Mixin(GuiCreateWorld.class)
public abstract class MixinGuiCreateWorld extends GuiScreen implements WorldCreator {

	@Unique
	private static final int etfuturum$GAME = 0;
	@Unique
	private static final int etfuturum$WORLD = 1;
	@Unique
	private static final int etfuturum$MORE = 2;
	@Unique
	private static final int etfuturum$FOOTER_HEIGHT = 33;
	/** Of what is inside of the first two tabs */
	@Unique
	private static final int etfuturum$CONTENT_HEIGHT = 117;
	/** Of the last one in newer versions, which has two more buttons. */
	@Unique
	private static final int etfuturum$MORE_HEIGHT = 76;
	@Unique
	private static final int etfuturum$DIFFICULTY_ID = 26410;
	@Unique
	private static final int etfuturum$RULES_ID = 26411;

	@Shadow
	private GuiScreen field_146332_f;
	@Shadow
	private GuiTextField field_146333_g;
	@Shadow
	private GuiTextField field_146335_h;
	@Shadow
	private String field_146336_i;
	/** The game mode */
	@Shadow
	private String field_146342_r;
	/** Whether there are structures */
	@Shadow
	private boolean field_146341_s;
	/** Whether commands are allowed */
	@Shadow
	private boolean field_146340_t;
	/** Whether there is a bonus chest */
	@Shadow
	private boolean field_146338_v;
	/** Whether it is hardcore */
	@Shadow
	private boolean field_146337_w;
	/** Whether the options of the world are shown instead of its name */
	@Shadow
	private boolean field_146344_y;
	@Shadow
	private GuiButton field_146343_z;
	@Shadow
	private GuiButton field_146324_A;
	@Shadow
	private GuiButton field_146325_B;
	@Shadow
	private GuiButton field_146326_C;
	@Shadow
	private GuiButton field_146320_D;
	@Shadow
	private GuiButton field_146321_E;
	@Shadow
	private GuiButton field_146322_F;
	@Shadow
	private int field_146331_K;

	@Unique
	private final TabBar etfuturum$tabs = new TabBar("createWorld.tab.game.title", "createWorld.tab.world.title", "createWorld.tab.more.title");
	@Unique
	private final Map<String, String> etfuturum$gameRules = new HashMap<>();
	@Unique
	private GuiButton etfuturum$difficulty;
	@Unique
	private GuiButton etfuturum$rules;

	@Override
	public Map<String, String> etfuturum$getGameRules() {
		return etfuturum$gameRules;
	}

	@Inject(method = "initGui", at = @At("TAIL"))
	@SuppressWarnings("unchecked")
	private void etfuturum$addWidgets(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		int top = etfuturum$getContentTop();
		ModernTextField name = new ModernTextField(fontRendererObj, width / 2 - 104, top + 13, 208, 20);
		name.setText(field_146333_g.getText());
		name.setFocused(true);
		field_146333_g = name;
		ModernTextField seed = new ModernTextField(fontRendererObj, width / 2 - 155, top + 41, 308, 20).setHint(I18n.format("selectWorld.seedInfo"));
		seed.setText(field_146335_h.getText());
		field_146335_h = seed;
		buttonList.add(etfuturum$difficulty = new GuiButton(etfuturum$DIFFICULTY_ID, 0, 0, ""));
		buttonList.add(etfuturum$rules = new GuiButton(etfuturum$RULES_ID, 0, 0, I18n.format("selectWorld.gameRules")));
		etfuturum$select(etfuturum$tabs.getSelected());
	}

	@Unique
	private int etfuturum$getContentTop() {
		int contentHeight = etfuturum$tabs.getSelected() == etfuturum$MORE ? etfuturum$MORE_HEIGHT : etfuturum$CONTENT_HEIGHT;
		return TabBar.HEIGHT + Math.max((height - etfuturum$FOOTER_HEIGHT - TabBar.HEIGHT - contentHeight) / 6, 0);
	}

	@Unique
	private void etfuturum$select(int tab) {
		//Where 1.7.10 decides what is written and pressed
		field_146344_y = tab == etfuturum$WORLD;
		field_146333_g.setFocused(tab == etfuturum$GAME);
		field_146335_h.setFocused(false);
		etfuturum$arrange();
	}

	@Inject(method = {"func_146319_h", "func_146316_a"}, at = @At("TAIL"))
	private void etfuturum$update(CallbackInfo ci) {
		if (ModernGuis.areActive() && etfuturum$rules != null) {
			etfuturum$arrange();
		}
	}

	@Unique
	private void etfuturum$arrange() {
		int tab = etfuturum$tabs.getSelected();
		int top = etfuturum$getContentTop();
		int left = width / 2 - 105;
		boolean isGame = tab == etfuturum$GAME;
		field_146324_A.visible = false;
		etfuturum$place(field_146343_z, isGame, left, top + 41, 210);
		etfuturum$place(etfuturum$difficulty, isGame, left, top + 69, 210);
		etfuturum$place(field_146321_E, isGame, left, top + 97, 210);
		boolean isWorld = tab == etfuturum$WORLD;
		WorldType type = WorldType.worldTypes[field_146331_K];
		etfuturum$place(field_146320_D, isWorld, width / 2 - 155, top, 150);
		etfuturum$place(field_146322_F, isWorld, width / 2 + 5, top, 150);
		field_146322_F.enabled = type.isCustomizable();
		etfuturum$place(field_146325_B, isWorld, width / 2 + 111, top + 73, 44);
		etfuturum$place(field_146326_C, isWorld, width / 2 + 111, top + 97, 44);
		etfuturum$place(etfuturum$rules, tab == etfuturum$MORE, left, top, 210);

		EnumDifficulty difficulty = field_146337_w ? EnumDifficulty.HARD : mc.gameSettings.difficulty;
		etfuturum$difficulty.enabled = !field_146337_w;
		etfuturum$difficulty.displayString = I18n.format("options.difficulty") + ": " + I18n.format(difficulty.getDifficultyResourceKey());
		field_146343_z.displayString = etfuturum$getLabel("selectWorld.gameMode") + ": " + I18n.format("selectWorld.gameMode." + field_146342_r);
		field_146320_D.displayString = etfuturum$getLabel("selectWorld.mapType") + ": " + I18n.format(type.getTranslateName());
		field_146321_E.displayString = I18n.format("selectWorld.allowCommands.new") + ": " + etfuturum$getState(field_146340_t && !field_146337_w);
		field_146325_B.displayString = etfuturum$getState(field_146341_s);
		field_146326_C.displayString = etfuturum$getState(field_146338_v && !field_146337_w);
		for (Object button : buttonList) {
			int id = ((GuiButton) button).id;
			if (id == 0 || id == 1) {
				etfuturum$place((GuiButton) button, true, width / 2 + (id == 0 ? -154 : 4), height - 26, 150);
			}
		}
	}

	@Unique
	private static String etfuturum$getState(boolean isOn) {
		return I18n.format(isOn ? "options.on" : "options.off");
	}

	@Unique
	private static void etfuturum$place(GuiButton button, boolean isVisible, int x, int y, int width) {
		button.visible = isVisible;
		button.xPosition = x;
		button.yPosition = y;
		button.width = width;
	}

	@Unique
	private void etfuturum$setGameRules(Map<String, String> rules) {
		etfuturum$gameRules.clear();
		etfuturum$gameRules.putAll(rules);
		etfuturum$gameRules.entrySet().removeAll(GameRuleInfo.getDefaults().entrySet());
	}

	@Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
	private void etfuturum$press(GuiButton button, CallbackInfo ci) {
		if (!ModernGuis.areActive() || !button.enabled) {
			return;
		}
		if (button.id == 0) {
			NewWorldRules.set(etfuturum$gameRules);
		} else if (button == etfuturum$difficulty) {
			mc.gameSettings.difficulty = EnumDifficulty.getDifficultyEnum(mc.gameSettings.difficulty.getDifficultyId() + 1);
			mc.gameSettings.saveOptions();
			etfuturum$arrange();
			ci.cancel();
		} else if (button == etfuturum$rules) {
			mc.displayGuiScreen(new GuiGameRules(this, etfuturum$gameRules, this::etfuturum$setGameRules));
			ci.cancel();
		}
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void etfuturum$type(char character, int key, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(field_146332_f);
			ci.cancel();
		} else if (etfuturum$tabs.pressKey(key)) {
			etfuturum$select(etfuturum$tabs.getSelected());
			ci.cancel();
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void etfuturum$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		if (button == 0 && etfuturum$tabs.press(mouseX, mouseY, width)) {
			etfuturum$select(etfuturum$tabs.getSelected());
			ci.cancel();
		} else if (etfuturum$tabs.getSelected() == etfuturum$MORE) {
			//The name can't be written here
			super.mouseClicked(mouseX, mouseY, button);
			ci.cancel();
		}
	}

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void etfuturum$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		ci.cancel();
		MenuBackground.drawWithTabs(width, height);
		etfuturum$tabs.draw(mouseX, mouseY, width);
		MenuBackground.drawTabFooter(width, height - etfuturum$FOOTER_HEIGHT);
		int tab = etfuturum$tabs.getSelected();
		int top = etfuturum$getContentTop();
		if (tab == etfuturum$GAME) {
			fontRendererObj.drawStringWithShadow(I18n.format("selectWorld.enterName"), width / 2 - 104, top, 0xFFFFFF);
			field_146333_g.drawTextBox();
		} else if (tab == etfuturum$WORLD) {
			fontRendererObj.drawStringWithShadow(I18n.format("selectWorld.enterSeed"), width / 2 - 155, top + 28, 0xFFFFFF);
			field_146335_h.drawTextBox();
			etfuturum$drawLabel("selectWorld.mapFeatures", top + 73);
			etfuturum$drawLabel("selectWorld.bonusItems", top + 97);
		}
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (tab == etfuturum$GAME) {
			((ModernTextField) field_146333_g).drawTooltip(this, I18n.format("selectWorld.targetFolder", EnumChatFormatting.ITALIC + field_146336_i), mouseX, mouseY);
			etfuturum$drawTooltip(field_146343_z, "selectWorld.gameMode." + field_146342_r + ".info", mouseX, mouseY);
			if (!field_146337_w) {
				etfuturum$drawTooltip(etfuturum$difficulty, mc.gameSettings.difficulty.getDifficultyResourceKey() + ".info", mouseX, mouseY);
			}
			etfuturum$drawTooltip(field_146321_E, "selectWorld.allowCommands.info", mouseX, mouseY);
		} else if (tab == etfuturum$WORLD) {
			WorldType type = WorldType.worldTypes[field_146331_K];
			if (type.showWorldInfoNotice()) {
				etfuturum$drawTooltip(field_146320_D, type.func_151359_c(), mouseX, mouseY);
			}
			etfuturum$drawTooltip(field_146325_B, "selectWorld.mapFeatures.info", mouseX, mouseY);
		}
	}

	/**
	 * Some texts of 1.7.10 end with a colon.
	 */
	@Unique
	private static String etfuturum$getLabel(String key) {
		return I18n.format(key).replaceAll("[\\s:：]+$", "");
	}

	@Unique
	private void etfuturum$drawLabel(String key, int y) {
		fontRendererObj.drawStringWithShadow(etfuturum$getLabel(key), width / 2 - 155, y + 6, 0xFFFFFF);
	}

	@Unique
	private void etfuturum$drawTooltip(GuiButton button, String key, int mouseX, int mouseY) {
		if (button.func_146115_a()) {
			WidgetTooltip.draw(this, I18n.format(key), button.yPosition, button.height, mouseX, mouseY);
		}
	}

	/**
	 * The copy of a world has its game rules too.
	 */
	@Inject(method = "func_146318_a", at = @At("TAIL"))
	private void etfuturum$copyRules(WorldInfo info, CallbackInfo ci) {
		GameRules rules = info.getGameRulesInstance();
		for (Map.Entry<String, String> rule : GameRuleInfo.getDefaults().entrySet()) {
			if (rules.hasRule(rule.getKey()) && !rules.getGameRuleStringValue(rule.getKey()).equals(rule.getValue())) {
				etfuturum$gameRules.put(rule.getKey(), rules.getGameRuleStringValue(rule.getKey()));
			}
		}
	}
}
