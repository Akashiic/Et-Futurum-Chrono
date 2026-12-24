package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;

/**
 * Shoots slower than other skeletons, but its arrows are poisonous.
 */
public class EntityBogged extends EntityTippedArrowSkeleton implements IShearable {

	private static final int SHEARED = 16;
	private static final int POISON_TIME = 100;
	private static final int POISON_ARROW = 8196;
	private static final int SHOT_INTERVAL = 90;
	private static final int HARD_SHOT_INTERVAL = 70;
	private static final int MUSHROOMS = 2;

	public EntityBogged(World world) {
		super(world);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(16);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(SHEARED, (byte) 0);
	}

	public boolean isSheared() {
		return dataWatcher.getWatchableObjectByte(SHEARED) != 0;
	}

	public void setSheared(boolean sheared) {
		dataWatcher.updateObject(SHEARED, (byte) (sheared ? 1 : 0));
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("Sheared", isSheared());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setSheared(nbt.getBoolean("Sheared"));
	}

	@Override
	protected PotionEffect createArrowEffect() {
		return new PotionEffect(Potion.poison.id, POISON_TIME);
	}

	@Override
	protected int getDroppedArrowType() {
		return POISON_ARROW;
	}

	@Override
	protected int getShotInterval() {
		return worldObj.difficultySetting == EnumDifficulty.HARD ? HARD_SHOT_INTERVAL : SHOT_INTERVAL;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return !isSheared() && isEntityAlive();
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		setSheared(true);
		playSound(getSound("shear"), 1, 1);
		ArrayList<ItemStack> drops = new ArrayList<>();
		for (int i = 0; i < MUSHROOMS; i++) {
			drops.add(new ItemStack(rand.nextBoolean() ? Blocks.brown_mushroom : Blocks.red_mushroom));
		}
		return drops;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.bogged." + name;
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
