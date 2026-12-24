package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelRabbit;
import ganymedes01.etfuturum.entities.EntityRabbit;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class RabbitRenderer extends AnimatedMobRenderer<EntityRabbit> {

	/** By the number of the type. */
	private static final String[] NAMES = {"brown", "white", "black", "white_splotched", "gold", "salt"};
	private static final ResourceLocation[] TEXTURES = new ResourceLocation[NAMES.length];
	private static final ResourceLocation[] BABY_TEXTURES = new ResourceLocation[NAMES.length];
	private static final ResourceLocation KILLER = getTexture("rabbit_caerbannog");
	private static final ResourceLocation BABY_KILLER = getTexture("rabbit_caerbannog_baby");
	private static final ResourceLocation TOAST = getTexture("rabbit_toast");
	private static final ResourceLocation BABY_TOAST = getTexture("rabbit_toast_baby");

	static {
		for (int i = 0; i < NAMES.length; i++) {
			TEXTURES[i] = getTexture("rabbit_" + NAMES[i]);
			BABY_TEXTURES[i] = getTexture("rabbit_" + NAMES[i] + "_baby");
		}
	}

	public RabbitRenderer() {
		super(ModelRabbit.createAdult(), ModelRabbit.createBaby(), 0.3F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityRabbit rabbit) {
		boolean baby = rabbit.isChild();
		if ("Toast".equals(EnumChatFormatting.getTextWithoutFormattingCodes(rabbit.getCommandSenderName()))) {
			return baby ? BABY_TOAST : TOAST;
		}
		if (rabbit.isKiller()) {
			return baby ? BABY_KILLER : KILLER;
		}
		int type = rabbit.getRabbitType();
		return (baby ? BABY_TEXTURES : TEXTURES)[type >= 0 && type < NAMES.length ? type : 0];
	}
}
