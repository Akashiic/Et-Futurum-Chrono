package ganymedes01.etfuturum.mixins.early.bouncybeds;

import ganymedes01.etfuturum.core.utils.LandingSpeeds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;


@Mixin(value = BlockBed.class)
public class MixinBlockBed extends Block {

	@Unique
	private static final LandingSpeeds etfuturum$LANDED = new LandingSpeeds();

	protected MixinBlockBed(Material materialIn) {
		super(materialIn);
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
		if (!entity.isSneaking()) {
			entity.fallDistance /= 2;
			if (entity.motionY < 0) {
				etfuturum$LANDED.put(entity, entity.motionY * -0.66);
			}
		}
		super.onFallenUpon(world, x, y, z, entity, fallDistance);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		Double bounce = etfuturum$LANDED.remove(entity);
		if (bounce != null) {
			entity.motionY = bounce;
		}
		super.onEntityCollidedWithBlock(world, x, y, z, entity);
	}
}
