package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.storage.AnimalVariant;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.util.ResourceLocation;

/**
 * The models and textures of an animal that looks different in warm and in cold places.
 */
class VariantModels {

	private static final int WARM = 1;
	private static final int COLD = 2;

	private final ModelBase vanillaModel;
	private final ModelBase[] models;
	private final ModelBase babyModel;
	private final ResourceLocation[] textures = new ResourceLocation[3];
	private final ResourceLocation[] babyTextures = new ResourceLocation[3];

	VariantModels(String name, ModelBase vanillaModel, ModelBase normal, ModelBase warm, ModelBase cold, ModelBase baby) {
		this.vanillaModel = vanillaModel;
		models = new ModelBase[]{normal, warm, cold};
		babyModel = baby;
		String[] variants = {"temperate", "warm", "cold"};
		for (int i = 0; i < variants.length; i++) {
			textures[i] = new ResourceLocation("textures/entity/" + name + "_" + variants[i] + ".png");
			babyTextures[i] = new ResourceLocation("textures/entity/" + name + "_" + variants[i] + "_baby.png");
		}
	}

	/** Animals that other mods derive from the ones of Minecraft have none, and keep their own look. */
	static boolean hasVariant(EntityAgeable animal) {
		return AnimalVariant.get(animal) != null;
	}

	private static int getIndex(EntityAgeable animal) {
		String name = AnimalVariant.get(animal).getName();
		return name.equals(AnimalVariant.WARM) ? WARM : name.equals(AnimalVariant.COLD) ? COLD : 0;
	}

	ModelBase getModel(EntityAgeable animal) {
		if (!hasVariant(animal)) {
			return vanillaModel;
		}
		return animal.isChild() ? babyModel : models[getIndex(animal)];
	}

	ResourceLocation getTexture(EntityAgeable animal) {
		return (animal.isChild() ? babyTextures : textures)[getIndex(animal)];
	}
}
