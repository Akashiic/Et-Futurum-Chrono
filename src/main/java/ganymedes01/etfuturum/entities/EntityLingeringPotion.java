package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import ganymedes01.etfuturum.items.ItemLingeringPotion;
import ganymedes01.etfuturum.potion.SplashWater;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityLingeringPotion extends EntityPotion implements IEntityAdditionalSpawnData {

	private ItemStack stack;

	public EntityLingeringPotion(World world) {
		super(world);
	}

	public EntityLingeringPotion(World world, EntityLivingBase thrower, ItemStack stack) {
		super(world, thrower, stack);
		this.stack = stack;
	}

	public EntityLingeringPotion(World world, double x, double y, double z, ItemStack stack) {
		super(world, x, y, z, stack);
		this.stack = stack;
	}

	public ItemStack getStack() {
		return stack;
	}

	@Override
	protected void onImpact(MovingObjectPosition mop) {
		if (worldObj.isRemote)
			return;

		if (stack == null) { // Other mods can create one without its item
			setDead();
			return;
		}
		if (SplashWater.isWater(stack)) {
			SplashWater.splash(this, mop);
		} else if (!ItemLingeringPotion.getCloudEffects(stack).isEmpty()) {
			Entity hit = mop.entityHit;
			EntityLingeringEffect cloud = new EntityLingeringEffect(worldObj, stack, getThrower());
			cloud.setPosition(hit == null ? posX : hit.posX, hit == null ? posY : hit.boundingBox.minY, hit == null ? posZ : hit.posZ);
			worldObj.spawnEntityInWorld(cloud);
		}
		worldObj.playAuxSFX(2002, MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ), stack.getItemDamage());
		setDead();
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		ByteBufUtils.writeItemStack(buffer, stack);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		stack = ByteBufUtils.readItemStack(buffer);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Potion"));
		if (stack == null)
			setDead();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (stack != null)
			nbt.setTag("Potion", stack.writeToNBT(new NBTTagCompound()));
	}
}