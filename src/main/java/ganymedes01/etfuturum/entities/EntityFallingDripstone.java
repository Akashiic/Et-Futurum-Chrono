package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import ganymedes01.etfuturum.blocks.BaseSpeleothem;
import ganymedes01.etfuturum.combat.ModernArmor;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * One block of a falling stalactite, which can be any kind of {@link BaseSpeleothem}. It always breaks when it lands, only the tip does damage.
 */
public class EntityFallingDripstone extends EntityFallingBlock implements IEntityAdditionalSpawnData {

	private static final int HELMET_SLOT = 4;
	private static final float HELMET_DAMAGE_FACTOR = 0.75F;
	private static final int MAX_DAMAGE = 40;

	private float damagePerBlock;

	public EntityFallingDripstone(World world) {
		super(world);
	}

	public EntityFallingDripstone(World world, double x, double y, double z, BaseSpeleothem block, int meta) {
		super(world, x, y, z, block, meta);
	}

	public void setDamagePerBlock(float damagePerBlock) {
		this.damagePerBlock = damagePerBlock;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		++this.field_145812_b; // fallTime
		this.motionY -= 0.03999999910593033D;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);
		this.motionX *= 0.9800000190734863D;
		this.motionY *= 0.9800000190734863D;
		this.motionZ *= 0.9800000190734863D;

		if (!this.worldObj.isRemote) {
			int y = MathHelper.floor_double(this.posY);
			if (this.onGround) {
				if (this.func_145805_f()/*getBlock*/ instanceof BaseSpeleothem) {
					this.playSound(((BaseSpeleothem) this.func_145805_f()).getLandingSound(), 1.0F, 1.0F);
				}
				dropAndDie();
			} else if ((this.field_145812_b > 100 && (y <= CompatBelowCore.getMinY(this.worldObj) || y > this.worldObj.getHeight())) || this.field_145812_b > 600) {
				dropAndDie();
			}
		}
	}

	private void dropAndDie() {
		Block block = this.func_145805_f()/*getBlock*/;
		if (this.field_145813_c/*shouldDropItem*/ && block != null) { // Other mods can create one without a block
			this.entityDropItem(new ItemStack(block, 1, block.damageDropped(this.field_145814_a/*metadata*/)), 0.0F);
		}
		this.setDead();
	}

	@Override
	protected void fall(float distance) {
		int blocks = MathHelper.ceiling_float_int(distance - 1.0F);
		if (this.worldObj.isRemote || this.damagePerBlock <= 0 || blocks <= 0) {
			return;
		}
		float damage = Math.min(MathHelper.floor_float(blocks * this.damagePerBlock), MAX_DAMAGE);
		List<Entity> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox);
		for (Entity entity : entities) {
			if (entity instanceof EntityLivingBase living) {
				ItemStack helmet = living.getEquipmentInSlot(HELMET_SLOT);
				if (helmet == null) {
					living.attackEntityFrom(BaseSpeleothem.STALACTITE_DAMAGE, damage);
				} else if (living.attackEntityFrom(BaseSpeleothem.STALACTITE_DAMAGE, damage * HELMET_DAMAGE_FACTOR)) {
					helmet.damageItem(ModernArmor.getHelmetLoss(living, damage), living);
				}
			}
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setFloat("DamagePerBlock", this.damagePerBlock);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		this.damagePerBlock = compound.getFloat("DamagePerBlock");
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeInt(Block.getIdFromBlock(this.func_145805_f()/*getBlock*/));
		buffer.writeByte(this.field_145814_a/*metadata*/);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		this.field_145811_e/*block*/ = Block.getBlockById(buffer.readInt());
		this.field_145814_a/*metadata*/ = buffer.readByte();
	}
}
