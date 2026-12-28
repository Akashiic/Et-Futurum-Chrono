package ganymedes01.etfuturum.mixins.early.hud.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.hud.AirBar;
import ganymedes01.etfuturum.client.hud.HeartBlinking;
import ganymedes01.etfuturum.client.hud.PlayerList;
import ganymedes01.etfuturum.client.hud.Sidebar;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Other mods replace whole bars, so nothing here is required.
 */
@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge extends GuiIngame {

	@Unique
	private static final int ETFUTURUM$HEART_SIZE = 9;
	/** Where the red hearts are in the texture: the ones that blink and the normal ones, first full and then half. */
	@Unique
	private static final int ETFUTURUM$FULL_HEART = 52;
	@Unique
	private static final int ETFUTURUM$HALF_BLINKING_HEART = 79;
	@Unique
	private static final int ETFUTURUM$LEVEL_COLOR = 0x80FF20;

	@Shadow
	public static int right_height;

	@Shadow
	private FontRenderer fontrenderer;

	private MixinGuiIngameForge(Minecraft mc) {
		super(mc);
	}

	/* Riding */

	@ModifyExpressionValue(method = "renderGameOverlay", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;ridingEntity:Lnet/minecraft/entity/Entity;", ordinal = 1, remap = true), require = 0, remap = true)
	private Entity etfuturum$showFoodInBoats(Entity ridden) {
		return ridden instanceof EntityLivingBase ? ridden : null;
	}

	@Inject(method = "renderJumpBar", at = @At("TAIL"), require = 0)
	private void etfuturum$showLevelWhileRiding(int width, int height, CallbackInfo ci) {
		if (!mc.playerController.gameIsSurvivalOrAdventure() || mc.thePlayer.experienceLevel <= 0) {
			return;
		}
		String level = String.valueOf(mc.thePlayer.experienceLevel);
		int x = (width - fontrenderer.getStringWidth(level)) / 2;
		int y = height - 35;
		fontrenderer.drawString(level, x + 1, y, 0);
		fontrenderer.drawString(level, x - 1, y, 0);
		fontrenderer.drawString(level, x, y + 1, 0);
		fontrenderer.drawString(level, x, y - 1, 0);
		fontrenderer.drawString(level, x, y, ETFUTURUM$LEVEL_COLOR);
	}

	/* Air */

	@WrapOperation(method = "renderAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isInsideOfMaterial(Lnet/minecraft/block/material/Material;)Z", remap = true), require = 0)
	private boolean etfuturum$drawAir(EntityClientPlayerMP player, Material material, Operation<Boolean> original, int width, int height) {
		if (AirBar.draw(player, original.call(player, material), width / 2 + 91, height - right_height, updateCounter, rand)) {
			right_height += 10;
		}
		return false;
	}

	/* Hearts */

	@ModifyExpressionValue(method = "renderHealth", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;hurtResistantTime:I", remap = true), require = 0)
	private int etfuturum$blink(int time) {
		//The bar blinks if this divided by 3 is odd and if it isn't below 10
		return HeartBlinking.areWhite() ? 15 : 0;
	}

	@ModifyExpressionValue(method = "renderHealth", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;prevHealth:F", remap = true), require = 0)
	private float etfuturum$showOldHealth(float health) {
		return HeartBlinking.getShownHealth();
	}

	/** The wave of the regeneration takes longer with more hearts. */
	@ModifyConstant(method = "renderHealth", constant = @Constant(intValue = 25, ordinal = 0), require = 0)
	private int etfuturum$getWaveTime(int time) {
		return MathHelper.ceiling_float_int(mc.thePlayer.getMaxHealth() + 5);
	}

	/** Hearts of absorption count too for how close to death someone is. */
	@ModifyConstant(method = "renderHealth", constant = @Constant(intValue = 4), require = 0)
	private int etfuturum$getShakingHealth(int health) {
		return health - MathHelper.ceiling_float_int(mc.thePlayer.getAbsorptionAmount());
	}

	@WrapOperation(method = "renderHealth", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/GuiIngameForge;drawTexturedModalRect(IIIIII)V", remap = true), require = 0)
	private void etfuturum$drawFrozenHeart(GuiIngameForge gui, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (u < ETFUTURUM$FULL_HEART || u > ETFUTURUM$HALF_BLINKING_HEART || mc.thePlayer.isPotionActive(Potion.poison) || mc.thePlayer.isPotionActive(Potion.wither)
				|| BlockPowderSnow.getFrozenTicks(mc.thePlayer) < BlockPowderSnow.TICKS_TO_FREEZE) {
			original.call(gui, x, y, u, v, width, height);
			return;
		}
		int kind = (u - ETFUTURUM$FULL_HEART) / ETFUTURUM$HEART_SIZE;
		String name = "frozen_" + (v > 0 ? "hardcore_" : "") + (kind % 2 == 0 ? "full" : "half") + (kind > 1 ? "_blinking" : "");
		mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/sprites/hud/heart/" + name + ".png"));
		func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, width, height, ETFUTURUM$HEART_SIZE, ETFUTURUM$HEART_SIZE);
		mc.getTextureManager().bindTexture(Gui.icons);
	}

	/* Messages */

	@ModifyConstant(method = "renderRecordOverlay", constant = @Constant(intValue = 48), require = 0)
	private int etfuturum$raiseMessage(int distance) {
		return 68;
	}

	@WrapOperation(method = "renderRecordOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I", remap = true), require = 0)
	private int etfuturum$addShadow(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		TextBackground.draw(font, text, x, y, color >>> 24);
		return font.drawStringWithShadow(text, x, y, color);
	}

	/* Crosshair */

	@Inject(method = "renderCrosshairs", at = @At("HEAD"), cancellable = true, require = 0)
	private void etfuturum$hideCrosshair(int width, int height, CallbackInfo ci) {
		if (mc.gameSettings.thirdPersonView != 0) {
			ci.cancel();
		}
	}

	/* Scores and players */

	@Shadow
	private boolean pre(ElementType type) {
		return false;
	}

	@Shadow
	private void post(ElementType type) {
	}

	@Override
	protected void func_96136_a/*renderScoreboard*/(ScoreObjective objective, int height, int width, FontRenderer font) {
		if (ModernGuis.areActive()) {
			Sidebar.draw(objective, width, height, font);
		} else {
			super.func_96136_a(objective, height, width, font);
		}
	}

	@Inject(method = "renderPlayerList", at = @At("HEAD"), cancellable = true, require = 0)
	private void etfuturum$drawPlayerList(int width, int height, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		ci.cancel();
		ScoreObjective objective = mc.theWorld.getScoreboard().func_96539_a/*getObjectiveInDisplaySlot*/(0);
		if (!mc.gameSettings.keyBindPlayerList.getIsKeyPressed() || mc.isIntegratedServerRunning() && mc.thePlayer.sendQueue.playerInfoList.size() <= 1 && objective == null) {
			PlayerList.hide();
		} else if (!pre(ElementType.PLAYER_LIST)) {
			PlayerList.draw(mc, width, objective, updateCounter);
			post(ElementType.PLAYER_LIST);
		}
	}
}
