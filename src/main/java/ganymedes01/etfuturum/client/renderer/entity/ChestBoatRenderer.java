package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBoatChest;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityNewBoatWithChest;
import net.minecraft.util.ResourceLocation;

public class ChestBoatRenderer extends NewBoatRenderer {

	/** The chest looks the same in the textures of all boats. */
	private static final ResourceLocation CHEST_TEXTURE = new ResourceLocation("textures/entity/new_boat/chest.png");

	private final ModelBoatChest chest = new ModelBoatChest();

	@Override
	protected void renderExtraBoatContents(EntityNewBoat boat, float partialTicks) {
		if (boat instanceof EntityNewBoatWithChest) {
			bindTexture(CHEST_TEXTURE);
			chest.render(boat.isRaft());
		}
	}
}
