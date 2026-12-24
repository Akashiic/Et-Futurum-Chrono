package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class EntityStray extends EntityTippedArrowSkeleton {

	private static final int SLOWNESS_TIME = 600;
	private static final int SLOWNESS_ARROW = 8202;

	public EntityStray(World world) {
		super(world);
	}

	@Override
	protected PotionEffect createArrowEffect() {
		return new PotionEffect(Potion.moveSlowdown.id, SLOWNESS_TIME);
	}

	@Override
	protected int getDroppedArrowType() {
		return SLOWNESS_ARROW;
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.stray.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.stray.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.stray.death";
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(Reference.MCAssetVer + ":entity.stray.step", 0.15F, 1);
	}
}
