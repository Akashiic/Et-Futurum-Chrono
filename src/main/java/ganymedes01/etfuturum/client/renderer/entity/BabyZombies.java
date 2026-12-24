package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBabyDrowned;
import ganymedes01.etfuturum.client.model.ModelBabyZombieVillager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import java.util.function.Predicate;

final class BabyZombies {

	private BabyZombies() {
	}

	static <T extends EntityLiving> BabyZombieRenderer<T> create(String textureName, Predicate<T> isShaking) {
		ResourceLocation texture = new ResourceLocation("textures/entity/" + textureName + ".png");
		return new BabyZombieRenderer<>(new ModelBabyDrowned(0, false), new ModelBabyDrowned(1, true), new ModelBabyDrowned(0.5F, true), zombie -> texture, isShaking);
	}

	static <T extends EntityLiving> BabyZombieRenderer<T> createVillager(Predicate<T> isShaking) {
		VillagerClothes clothes = new VillagerClothes("zombie_villager_baby", false);
		return new BabyZombieRenderer<>(new ModelBabyZombieVillager(0, false), new ModelBabyZombieVillager(1, true), new ModelBabyZombieVillager(0.5F, true), clothes::getTexture, isShaking);
	}
}
