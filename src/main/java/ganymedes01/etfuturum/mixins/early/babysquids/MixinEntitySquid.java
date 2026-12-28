package ganymedes01.etfuturum.mixins.early.babysquids;

import ganymedes01.etfuturum.entities.IGrowingSquid;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Squids of other mods stay as they are.
 */
@Mixin(EntitySquid.class)
public abstract class MixinEntitySquid extends EntityWaterMob implements IGrowingSquid {

	@Unique
	private static final int etfuturum$BABY = 16;
	@Unique
	private static final float etfuturum$SIZE = 0.95F;
	@Unique
	private static final float etfuturum$BABY_SIZE = 0.5F;

	@Unique
	private int etfuturum$age;
	@Unique
	private boolean etfuturum$small;

	public MixinEntitySquid(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$canGrow() {
		return (Class<?>) getClass() == EntitySquid.class;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		if (etfuturum$canGrow()) {
			dataWatcher.addObject(etfuturum$BABY, (byte) 0);
		}
	}

	@Override
	public boolean isChild() {
		return etfuturum$canGrow() ? dataWatcher.getWatchableObjectByte(etfuturum$BABY) != 0 : super.isChild();
	}

	@Override
	public int etfuturum$getAge() {
		return etfuturum$age;
	}

	@Override
	public void etfuturum$setAge(int age) {
		if (etfuturum$canGrow()) {
			etfuturum$age = age;
			dataWatcher.updateObject(etfuturum$BABY, (byte) (age < 0 ? 1 : 0));
			etfuturum$updateSize();
		}
	}

	@Unique
	private void etfuturum$updateSize() {
		if (isChild() != etfuturum$small) {
			etfuturum$small = isChild();
			float size = etfuturum$small ? etfuturum$BABY_SIZE : etfuturum$SIZE;
			setSize(size, size);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (etfuturum$canGrow()) {
			nbt.setInteger("Age", etfuturum$age);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		etfuturum$setAge(nbt.getInteger("Age"));
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		return etfuturum$canGrow() ? GroupData.join(this, rand, data) : data;
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (!etfuturum$canGrow() || stack == null || stack.getItem() != Items.spawn_egg || EntityList.getClassFromID(stack.getItemDamage()) != EntitySquid.class) {
			return super.interact(player);
		}
		if (!worldObj.isRemote) {
			EntitySquid baby = new EntitySquid(worldObj);
			((IGrowingSquid) baby).etfuturum$setAge(BABY_AGE);
			baby.setLocationAndAngles(posX, posY, posZ, 0, 0);
			if (stack.hasDisplayName()) {
				baby.setCustomNameTag(stack.getDisplayName());
			}
			worldObj.spawnEntityInWorld(baby);
			if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			}
		}
		return true;
	}

	@Inject(method = "onLivingUpdate", at = @At("HEAD"))
	private void grow(CallbackInfo ci) {
		if (worldObj.isRemote) {
			etfuturum$updateSize();
		} else if (etfuturum$age < 0) {
			etfuturum$setAge(etfuturum$age + 1);
		}
	}

	/**
	 * The normal check leaves out so much of the upper and lower end that babies are often not in the water.
	 */
	@Inject(method = "isInWater", at = @At("HEAD"), cancellable = true)
	private void isBabyInWater(CallbackInfoReturnable<Boolean> cir) {
		if (isChild()) {
			cir.setReturnValue(AquaticMovement.isTouchingWater(this));
		}
	}

	/**
	 * Servers with Bukkit don't have the check above.
	 */
	@Override
	public boolean handleWaterMovement() {
		boolean isInWater = super.handleWaterMovement();
		if (isChild() && !isInWater) {
			inWater = AquaticMovement.isTouchingWater(this);
		}
		return inWater;
	}
}
