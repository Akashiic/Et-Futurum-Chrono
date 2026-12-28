package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBabyArmor;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the model and the texture for the armor of babies. Armor of other mods has none, so the one for adults is made smaller.
 */
final class BabyArmorRenderer {

	private static final Pattern ADULT_TEXTURE = Pattern.compile("textures/models/armor/(\\w+)_layer_[12]\\.png");
	private static final int LEGGINGS = 2;
	private static final int WHITE = 0xFFFFFF;

	/** Null for the ones that don't exist. */
	private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

	private final ModelBiped[] adultModels;
	private final ModelBabyArmor[] models = new ModelBabyArmor[4];

	private BabyArmorRenderer(ModelBiped armor, ModelBiped leggings, float[] grow, float[] leggingsGrow, float armX, float armY) {
		adultModels = new ModelBiped[]{armor, armor, leggings, armor};
		for (int i = 0; i < models.length; i++) {
			models[i] = new ModelBabyArmor(adultModels[i], i, i == LEGGINGS ? leggingsGrow : grow, armX, armY);
		}
	}

	/**
	 * @param armor The model that is used for the armor of other mods, which also has the pose for the one of Minecraft
	 */
	static BabyArmorRenderer createZombie(ModelBiped armor, ModelBiped leggings) {
		return new BabyArmorRenderer(armor, leggings, new float[]{-0.1F, 0.5F, 0.3F}, new float[]{-0.1F, 0.3F, 0.3F}, 0, 0);
	}

	static BabyArmorRenderer createPiglin(ModelBiped armor, ModelBiped leggings) {
		float[] grow = {0.7F, 0.7F, 0.7F};
		return new BabyArmorRenderer(armor, leggings, grow, grow, 0.5F, -0.5F);
	}

	/**
	 * Binds the texture of a piece.
	 *
	 * @param model The model that would be used
	 * @return The one to use
	 */
	ModelBase bind(EntityLiving entity, int pass, ModelBase model) {
		if (pass >= models.length || model != adultModels[pass]) {
			return model;
		}
		ItemStack stack = entity.func_130225_q/*getCurrentArmor*/(3 - pass);
		ResourceLocation texture = getTexture(entity, stack, pass, "");
		if (texture == null) {
			return model;
		}
		int color = ((ItemArmor) stack.getItem()).getColor(stack);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		TintedTextures.dye(color == -1 ? WHITE : color);
		return models[pass];
	}

	/**
	 * Binds the part of leather armor that is not dyed.
	 */
	void bindOverlay(EntityLiving entity, int pass, ModelBase model) {
		if (pass < models.length && model == models[pass]) {
			ResourceLocation texture = getTexture(entity, entity.func_130225_q/*getCurrentArmor*/(3 - pass), pass, "_overlay");
			if (texture != null) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
			}
		}
	}

	private static ResourceLocation getTexture(EntityLiving entity, ItemStack stack, int pass, String suffix) {
		if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
			return null;
		}
		ResourceLocation adult = RenderBiped.getArmorResource(entity, stack, pass, null);
		if (!adult.getResourceDomain().equals("minecraft") && !adult.getResourceDomain().equals(Reference.MOD_ID)) {
			return null;
		}
		String key = adult.getResourcePath() + suffix;
		if (!TEXTURES.containsKey(key)) {
			TEXTURES.put(key, findTexture(adult.getResourcePath(), suffix));
		}
		return TEXTURES.get(key);
	}

	private static ResourceLocation findTexture(String adult, String suffix) {
		Matcher matcher = ADULT_TEXTURE.matcher(adult);
		if (!matcher.matches()) {
			return null;
		}
		ResourceLocation texture = new ResourceLocation("textures/models/armor/" + matcher.group(1) + "_baby" + suffix + ".png");
		try {
			Minecraft.getMinecraft().getResourceManager().getResource(texture).getInputStream().close();
			return texture;
		} catch (IOException e) {
			return null;
		}
	}
}
