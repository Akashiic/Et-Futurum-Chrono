package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * What it hits glows, see {@link #isSpectral()}.
 */
public class EntitySpectralArrow extends EntityTippedArrow {

	private int glowTicks = GLOW_TICKS;

	public EntitySpectralArrow(World world) {
		super(world);
		setArrow(ModItems.SPECTRAL_ARROW.newItemStack());
	}

	public EntitySpectralArrow(World world, EntityLivingBase shooter, float speed) {
		super(world, shooter, speed);
		setArrow(ModItems.SPECTRAL_ARROW.newItemStack());
	}

	public EntitySpectralArrow(World world, double x, double y, double z) {
		super(world, x, y, z);
		setArrow(ModItems.SPECTRAL_ARROW.newItemStack());
	}

	@Override
	public int getGlowTicks() {
		return glowTicks;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Duration", glowTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (!isSpectral()) { //Summoned without NBT
			setArrow(ModItems.SPECTRAL_ARROW.newItemStack());
			isDead = false;
		}
		glowTicks = nbt.hasKey("Duration", 99) ? nbt.getInteger("Duration") : GLOW_TICKS;
	}
}
