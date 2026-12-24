package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelWanderingTrader;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class WanderingTraderRenderer extends AnimatedMobRenderer<EntityWanderingTrader> {

	private static final ResourceLocation TEXTURE = getTexture("wandering_trader");

	private final ModelWanderingTrader model;

	public WanderingTraderRenderer() {
		this(new ModelWanderingTrader());
	}

	private WanderingTraderRenderer(ModelWanderingTrader model) {
		super(model, 0.5F);
		this.model = model;
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		EntityWanderingTrader trader = (EntityWanderingTrader) entity;
		MobEquipmentRenderer.renderOnHead(trader, trader.func_130225_q/*getCurrentArmor*/(3), model.head);
		MobEquipmentRenderer.renderInCrossedArms(trader, trader.getHeldItem(), model.arms);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityWanderingTrader trader) {
		return TEXTURE;
	}
}
