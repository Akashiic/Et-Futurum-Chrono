package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelLlama;
import ganymedes01.etfuturum.entities.EntityLlama;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

public class LlamaRenderer extends AnimatedMobRenderer<EntityLlama> {

	private static final Map<EntityLlama.Variant, ResourceLocation> TEXTURES = new EnumMap<>(EntityLlama.Variant.class);
	private static final Map<EntityLlama.Variant, ResourceLocation> BABY_TEXTURES = new EnumMap<>(EntityLlama.Variant.class);
	private static final String[] CARPETS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
	private static final ResourceLocation[] CARPET_TEXTURES = new ResourceLocation[CARPETS.length];
	private static final ResourceLocation TRADER_TEXTURE = getTexture("llama_trader");
	private static final ResourceLocation BABY_TRADER_TEXTURE = getTexture("llama_baby_trader");

	static {
		for (EntityLlama.Variant variant : EntityLlama.Variant.VALUES) {
			TEXTURES.put(variant, getTexture("llama_" + variant.getName()));
			BABY_TEXTURES.put(variant, getTexture("llama_baby_" + variant.getName()));
		}
		for (int color = 0; color < CARPETS.length; color++) {
			CARPET_TEXTURES[color] = getTexture("llama_carpet_" + CARPETS[color]);
		}
	}

	private final ModelBase decorModel = new ModelLlama(false, true);
	private final ModelBase babyDecorModel = new ModelLlama(true, true);

	public LlamaRenderer() {
		super(new ModelLlama(false, false), new ModelLlama(true, false), 0.7F);
	}

	@Override
	public void doRender(EntityLiving llama, double x, double y, double z, float yaw, float partialTicks) {
		setRenderPassModel(llama.isChild() ? babyDecorModel : decorModel);
		super.doRender(llama, x, y, z, yaw, partialTicks);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityLlama llama = (EntityLlama) entity;
		if (pass != 0 || llama.isInvisible()) {
			return -1;
		}
		if (llama.getCarpetColor() != EntityLlama.NO_CARPET && !llama.isChild()) {
			bindTexture(CARPET_TEXTURES[llama.getCarpetColor()]);
		} else if (llama.isTraderLlama()) {
			bindTexture(llama.isChild() ? BABY_TRADER_TEXTURE : TRADER_TEXTURE);
		} else {
			return -1;
		}
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityLlama llama) {
		return (llama.isChild() ? BABY_TEXTURES : TEXTURES).get(llama.getVariant());
	}
}
