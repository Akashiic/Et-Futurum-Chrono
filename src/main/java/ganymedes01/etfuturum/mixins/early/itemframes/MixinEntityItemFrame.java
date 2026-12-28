package ganymedes01.etfuturum.mixins.early.itemframes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.blocks.BlockSculkVein;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.core.handlers.ServerEventHandler;
import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Item frames are also on floors and ceilings, turn in eighths, and tell comparators about it.
 */
@Mixin(EntityItemFrame.class)
public abstract class MixinEntityItemFrame extends EntityHanging implements ItemFrames.Rendered {

	/** ItemRotation is still what the game without this knows. */
	@Unique
	private static final String ETFUTURUM$ROTATION = "EtFuturumRotation";
	@Unique
	private static final double ETFUTURUM$THICKNESS = 0.0625D;
	@Unique
	private static final double ETFUTURUM$BORDER = 0.05D;

	@Unique
	private boolean etfuturum$isLoading;
	@Unique
	private boolean etfuturum$hadMap;
	@Unique
	private int etfuturum$renderedRotation = -1;
	@Unique
	private int etfuturum$renderedDirection = -1;

	private MixinEntityItemFrame(World world) {
		super(world);
	}

	@Shadow
	public abstract ItemStack getDisplayedItem();

	@Override
	public void etfuturum$setRendered(int rotation, int direction) {
		etfuturum$renderedRotation = rotation;
		etfuturum$renderedDirection = direction;
	}

	@Override
	public int etfuturum$getRenderedDirection() {
		return etfuturum$renderedDirection;
	}

	@Inject(method = "getRotation", at = @At("HEAD"), cancellable = true)
	private void getRenderedRotation(CallbackInfoReturnable<Integer> cir) {
		if (etfuturum$renderedRotation >= 0) {
			cir.setReturnValue(etfuturum$renderedRotation);
		}
	}

	@Override
	public void setDirection(int direction) {
		super.setDirection(direction);
		if (ItemFrames.isVertical(this)) {
			rotationYaw = prevRotationYaw = 0;
			rotationPitch = prevRotationPitch = -90 * ItemFrames.getOffsetY(this);
			setPosition(field_146063_b + 0.5D, field_146064_c + 0.5D + ItemFrames.getOffsetY(this) * (0.5D + ETFUTURUM$THICKNESS / 2), field_146062_d + 0.5D);
		}
		etfuturum$hadMap = ItemFrames.isMap(getDisplayedItem());
		boundingBox.setBB(etfuturum$getBox(etfuturum$hadMap));
	}

	/**
	 * Those with a map in them cover the whole side of the block.
	 */
	@Unique
	private AxisAlignedBB etfuturum$getBox(boolean hasMap) {
		double size = hasMap ? 0.5D : 0.375D;
		int offsetX = ItemFrames.getOffsetX(this);
		int offsetY = ItemFrames.getOffsetY(this);
		int offsetZ = ItemFrames.getOffsetZ(this);
		double distance = 0.5D + ETFUTURUM$THICKNESS / 2;
		double x = field_146063_b + 0.5D + offsetX * distance;
		double y = field_146064_c + 0.5D + offsetY * distance;
		double z = field_146062_d + 0.5D + offsetZ * distance;
		return AxisAlignedBB.getBoundingBox(x, y, z, x, y, z).expand(offsetX == 0 ? size : ETFUTURUM$THICKNESS / 2, offsetY == 0 ? size : ETFUTURUM$THICKNESS / 2, offsetZ == 0 ? size : ETFUTURUM$THICKNESS / 2);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (etfuturum$hadMap != ItemFrames.isMap(getDisplayedItem())) {
			etfuturum$hadMap = !etfuturum$hadMap;
			boundingBox.setBB(etfuturum$getBox(etfuturum$hadMap));
		}
	}

	/**
	 * It never moves, and this would make its box as large as those of other entities.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean onValidSurface() {
		AxisAlignedBB box = etfuturum$getBox(false);
		if (!worldObj.func_147461_a(box).isEmpty()) {
			return false;
		}
		Block block = worldObj.getBlock(field_146063_b, field_146064_c, field_146062_d);
		if (!block.getMaterial().isSolid() && !(block instanceof BlockSculkVein) && (ItemFrames.isVertical(this) || !(block instanceof BlockRedstoneDiode))) {
			return false;
		}
		// The boxes of paintings are inside out, so they need some space to be found
		AxisAlignedBB search = box.expand(Math.abs(ItemFrames.getOffsetX(this)) * ETFUTURUM$BORDER, Math.abs(ItemFrames.getOffsetY(this)) * ETFUTURUM$BORDER, Math.abs(ItemFrames.getOffsetZ(this)) * ETFUTURUM$BORDER);
		for (EntityHanging other : (List<EntityHanging>) worldObj.getEntitiesWithinAABB(EntityHanging.class, search)) {
			if (other != this && !other.isDead && other.hangingDirection == hangingDirection) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Explosions break it at once, everything else only takes the item out first.
	 */
	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void breakByExplosion(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (source.isExplosion() && getDisplayedItem() != null) {
			cir.setReturnValue(super.attackEntityFrom(source, amount));
		}
	}

	@Inject(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItemFrame;func_146065_b(Lnet/minecraft/entity/Entity;Z)V"))
	private void playRemoveSound(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		etfuturum$playSound("remove_item");
	}

	@Inject(method = "onBroken", at = @At("HEAD"))
	private void playBreakSound(Entity breaker, CallbackInfo ci) {
		etfuturum$playSound("break");
	}

	@Inject(method = "onBroken", at = @At("TAIL"))
	private void updateBroken(Entity breaker, CallbackInfo ci) {
		etfuturum$updateComparators();
	}

	@Unique
	private void etfuturum$playSound(String sound) {
		if (ConfigSounds.paintingItemFramePlacing) {
			playSound(ServerEventHandler.getFrameSound((EntityItemFrame) (Object) this, sound), 1, 1);
		}
	}

	@WrapOperation(method = "func_146065_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItemFrame;entityDropItem(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/item/EntityItem;"), require = 0)
	private EntityItem dropInFront(EntityItemFrame frame, ItemStack stack, float offset, Operation<EntityItem> original) {
		EntityItem item = original.call(frame, stack, hangingDirection == ItemFrames.DOWN ? -0.25F : offset);
		ItemFrames.moveInFront(frame, item);
		return item;
	}

	@ModifyConstant(method = "setItemRotation", constant = @Constant(intValue = 4))
	private int turnInEighths(int rotations) {
		return ItemFrames.ROTATIONS;
	}

	@Inject(method = "setItemRotation", at = @At("TAIL"))
	private void updateRotated(int rotation, CallbackInfo ci) {
		etfuturum$updateComparators();
	}

	@Inject(method = "setDisplayedItem", at = @At("TAIL"))
	private void updateDisplayed(ItemStack stack, CallbackInfo ci) {
		etfuturum$updateComparators();
	}

	@Unique
	private void etfuturum$updateComparators() {
		if (!worldObj.isRemote && !etfuturum$isLoading && worldObj.blockExists(field_146063_b, field_146064_c, field_146062_d)) {
			worldObj.func_147453_f(field_146063_b + ItemFrames.getOffsetX(this), field_146064_c + ItemFrames.getOffsetY(this), field_146062_d + ItemFrames.getOffsetZ(this), Blocks.air);
		}
	}

	@Inject(method = "writeEntityToNBT", at = @At("TAIL"))
	private void writeRotation(NBTTagCompound nbt, CallbackInfo ci) {
		if (getDisplayedItem() != null) {
			int rotation = ItemFrames.getRotation((EntityItemFrame) (Object) this);
			nbt.setByte(ETFUTURUM$ROTATION, (byte) rotation);
			nbt.setByte("ItemRotation", etfuturum$getOldRotation(rotation));
		}
	}

	@Unique
	private byte etfuturum$getOldRotation(int rotation) {
		return (byte) (ItemFrames.isMap(getDisplayedItem()) ? rotation % 4 : rotation / 2);
	}

	@WrapMethod(method = "readEntityFromNBT")
	private void readRotation(NBTTagCompound nbt, Operation<Void> original) {
		etfuturum$isLoading = true;
		original.call(nbt);
		if (getDisplayedItem() != null) {
			int old = nbt.getByte("ItemRotation");
			int rotation = nbt.getByte(ETFUTURUM$ROTATION);
			// It was turned without this since then, or never had it
			if (!nbt.hasKey(ETFUTURUM$ROTATION) || etfuturum$getOldRotation(rotation) != old) {
				rotation = ItemFrames.isMap(getDisplayedItem()) ? old : old * 2;
			}
			((EntityItemFrame) (Object) this).setItemRotation(rotation);
		}
		etfuturum$isLoading = false;
	}

	/**
	 * The other hand has its turn if this one does nothing.
	 */
	@Inject(method = "interactFirst", at = @At("HEAD"), cancellable = true)
	private void passEmptyHand(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (isDead || getDisplayedItem() == null && player.getHeldItem() == null) {
			cir.setReturnValue(false);
		}
	}
}
