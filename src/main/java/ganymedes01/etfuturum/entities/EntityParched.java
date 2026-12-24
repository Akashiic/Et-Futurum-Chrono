package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/**
 * The skeleton of the desert. It doesn't burn in the sun, and its arrows make weak.
 */
public class EntityParched extends EntityTippedArrowSkeleton {

	private static final int WEAKNESS_TIME = 600;
	private static final int WEAKNESS_ARROW = 8200;
	private static final int SHOT_INTERVAL = 70;
	private static final int HARD_SHOT_INTERVAL = 50;

	/** Like in {@link EntityHusk}, it is as if it was dark while the super class looks if it has to burn. */
	private boolean ignoresSunlight;

	public EntityParched(World world) {
		super(world);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(16);
	}

	/**
	 * It only appears on the surface, other skeletons live in the caves of the desert.
	 */
	@Override
	public boolean getCanSpawnHere() {
		return worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ)) && super.getCanSpawnHere();
	}

	@Override
	protected PotionEffect createArrowEffect() {
		return new PotionEffect(Potion.weakness.id, WEAKNESS_TIME);
	}

	@Override
	protected int getDroppedArrowType() {
		return WEAKNESS_ARROW;
	}

	@Override
	protected int getShotInterval() {
		return worldObj.difficultySetting == EnumDifficulty.HARD ? HARD_SHOT_INTERVAL : SHOT_INTERVAL;
	}

	@Override
	public boolean isPotionApplicable(PotionEffect effect) {
		return effect.getPotionID() != Potion.weakness.id && super.isPotionApplicable(effect);
	}

	@Override
	public void onLivingUpdate() {
		ignoresSunlight = true;
		super.onLivingUpdate();
		ignoresSunlight = false;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return ignoresSunlight ? 0 : super.getBrightness(partialTicks);
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.parched." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}
}
