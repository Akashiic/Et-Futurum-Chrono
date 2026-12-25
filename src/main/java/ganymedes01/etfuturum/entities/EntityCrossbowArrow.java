package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import io.netty.buffer.ByteBuf;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Any arrow shot from a crossbow. {@link #getArrow()} is the arrow that was loaded, which is not always a tipped one.
 */
public class EntityCrossbowArrow extends EntityTippedArrow {

	private int piercing;
	private final Set<Integer> pierced = new HashSet<>();

	public EntityCrossbowArrow(World world) {
		super(world);
		setArrow(new ItemStack(Items.arrow));
	}

	public EntityCrossbowArrow(World world, EntityLivingBase shooter) {
		super(world, shooter, 1);
	}

	/**
	 * It goes through this many entities.
	 */
	public boolean isPiercing() {
		return piercing > 0;
	}

	public void setPiercing(int level) {
		piercing = level;
	}

	/**
	 * Vanilla arrows stop at the first entity they find around their bounding box. Those that pierce hit entities here, and
	 * hide the box for the rest of the tick, at the end of which it is put back.
	 */
	@Override
	public void onEntityUpdate() {
		super.onEntityUpdate();
		if (piercing > 0 && !inGround) {
			if (!worldObj.isRemote) {
				pierceEntities();
			}
			boundingBox.offset(0, -4096, 0);
		}
	}

	private void pierceEntities() {
		List<Entity> targets = Utils.getEntitiesInPath(this, 0.3D, entity -> entity != shootingEntity && !pierced.contains(entity.getEntityId()) && canHit(entity));
		for (Entity target : targets) {
			if (!pierce(target)) {
				return;
			}
			if (pierced.size() > piercing) {
				setDead();
				return;
			}
		}
	}

	private boolean canHit(Entity entity) {
		return !(entity instanceof EntityPlayer player) || !player.capabilities.disableDamage && !(shootingEntity instanceof EntityPlayer shooter && !shooter.canAttackPlayer(player));
	}

	private boolean pierce(Entity target) {
		int damage = MathHelper.ceiling_double_int(MathHelper.sqrt_double(motionX * motionX + motionY * motionY + motionZ * motionZ) * getDamage());
		if (getIsCritical()) {
			damage += rand.nextInt(damage / 2 + 2);
		}
		if (isBurning()) {
			target.setFire(5);
		}
		pierced.add(target.getEntityId());
		if (!target.attackEntityFrom(DamageSource.causeArrowDamage(this, shootingEntity == null ? this : shootingEntity), damage)) {
			motionX *= -0.1D;
			motionY *= -0.1D;
			motionZ *= -0.1D;
			velocityChanged = true;
			return false;
		}
		if (target instanceof EntityLivingBase living && shootingEntity instanceof EntityLivingBase shooter) {
			EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, shooter);
			EnchantmentHelper.func_151385_b/*applyArthropodEnchantments*/(shooter, living);
		}
		playSound("random.bowhit", 1, 1.2F / (rand.nextFloat() * 0.2F + 0.9F));
		return true;
	}

	@Override
	public void playSound(String name, float volume, float pitch) {
		super.playSound(name.equals("random.bowhit") ? Reference.MCAssetVer + ":item.crossbow.hit" : name, volume, pitch);
	}

	@Override
	public boolean hasPotion() {
		return super.hasPotion() && getArrow().getItem() == ModItems.TIPPED_ARROW.get();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setByte("PierceLevel", (byte) piercing);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		piercing = nbt.getByte("PierceLevel");
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		super.writeSpawnData(buffer);
		buffer.writeByte(piercing);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		super.readSpawnData(buffer);
		piercing = buffer.readByte();
	}
}
