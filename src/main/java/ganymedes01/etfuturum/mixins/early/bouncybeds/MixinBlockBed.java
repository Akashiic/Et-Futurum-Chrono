package ganymedes01.etfuturum.mixins.early.bouncybeds;

import ganymedes01.etfuturum.blocks.IBouncyBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BlockBed.class)
public class MixinBlockBed extends Block implements IBouncyBlock {

	protected MixinBlockBed(Material materialIn) {
		super(materialIn);
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
		entity.fallDistance /= 2;
		super.onFallenUpon(world, x, y, z, entity, fallDistance);
	}

	@Override
	public double getBounciness() {
		return 0.75D;
	}
}
