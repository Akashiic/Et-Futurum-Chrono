package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * A place that commands and other mods can find, with data of any kind:
 * <pre>
 * /summon etfuturum.marker ~ ~ ~ {data:{anything:1}}
 * </pre>
 * Clients never know about it, see {@link ModEntityList#registerServerEntity}.
 */
public class EntityMarker extends Entity {

	private NBTTagCompound data = new NBTTagCompound();

	public EntityMarker(World world) {
		super(world);
		setSize(0, 0);
		noClip = true;
		isImmuneToFire = true;
	}

	@Override
	protected void entityInit() {
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		NbtValues.readPlace(this, nbt);
		motionX = motionY = motionZ = 0;
		data = (NBTTagCompound) NbtValues.getCompound(nbt, "data").copy();
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setTag("data", data.copy());
	}

	/**
	 * @return Can be changed
	 */
	public NBTTagCompound getData() {
		return data;
	}

	@Override
	public void onUpdate() {
	}

	/**
	 * Clients would not know who rides, so nobody does.
	 */
	@Override
	public void mountEntity(Entity vehicle) {
	}

	@Override
	public void moveEntity(double x, double y, double z) {
	}

	@Override
	public void addVelocity(double x, double y, double z) {
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean doesEntityNotTriggerPressurePlate() {
		return true;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}
}
