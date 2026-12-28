package ganymedes01.etfuturum.mixins.early.sleeping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.blocks.BlockStrawBed;
import ganymedes01.etfuturum.core.handlers.RespawnEventHandler;
import ganymedes01.etfuturum.entities.ZombifiedPiglinMind;
import ganymedes01.etfuturum.shapes.Suffocation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PlayerAPI moves the method to another one whose name begins with local.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase {

	@Shadow
	public PlayerCapabilities capabilities;

	private MixinEntityPlayer(World world) {
		super(world);
	}

	@Shadow
	public abstract void addChatComponentMessage(IChatComponent message);

	@Inject(method = {"sleepInBedAt", "localSleepInBedAt"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isDaytime()Z"), cancellable = true)
	private void etfuturum$useBed(int x, int y, int z, CallbackInfoReturnable<EntityPlayer.EnumStatus> cir) {
		Block block = worldObj.getBlock(x, y, z);
		boolean isBed = block instanceof BlockBed;
		int footX = x;
		int footZ = z;
		if (isBed) {
			int[] toHead = BlockBed.field_149981_a[block.getBedDirection(worldObj, x, y, z)];
			footX -= toHead[0];
			footZ -= toHead[1];
		}
		if (!etfuturum$isInReach(x, y, z) && !etfuturum$isInReach(footX, y, footZ)) {
			addChatComponentMessage(new ChatComponentTranslation("message.etfuturum.bed_too_far"));
			cir.setReturnValue(EntityPlayer.EnumStatus.TOO_FAR_AWAY);
			return;
		}
		if (!isBed) {
			return;
		}
		if (etfuturum$isObstructed(x, y + 1, z) || etfuturum$isObstructed(footX, y + 1, footZ)) {
			addChatComponentMessage(new ChatComponentTranslation("message.etfuturum.bed_obstructed"));
			cir.setReturnValue(EntityPlayer.EnumStatus.OTHER_PROBLEM);
		} else if (!(block instanceof BlockStrawBed)) {
			RespawnEventHandler.INSTANCE.setBed((EntityPlayer) (Object) this, x, y, z);
		}
	}

	@Unique
	private boolean etfuturum$isInReach(int x, int y, int z) {
		return Math.abs(posX - (x + 0.5)) <= 3 && Math.abs(posY - y) <= 2 && Math.abs(posZ - (z + 0.5)) <= 3;
	}

	@Unique
	private boolean etfuturum$isObstructed(int x, int y, int z) {
		Block block = worldObj.getBlock(x, y, z);
		return Suffocation.isSuffocating(block, worldObj, x, y, z, block.isNormalCube());
	}

	/**
	 * That was checked above.
	 */
	@ModifyConstant(method = {"sleepInBedAt", "localSleepInBedAt"}, constant = {@Constant(doubleValue = 3), @Constant(doubleValue = 2)})
	private double etfuturum$skipOldReach(double reach) {
		return Double.MAX_VALUE;
	}

	@WrapOperation(method = {"sleepInBedAt", "localSleepInBedAt"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
	private List<?> etfuturum$findMonsters(World world, Class<?> type, AxisAlignedBB box, Operation<List<?>> original) {
		if (capabilities.isCreativeMode) {
			return Collections.emptyList();
		}
		List<Object> monsters = new ArrayList<>(original.call(world, type, box.getOffsetBoundingBox(0.5, 0, 0.5)));
		monsters.removeIf(monster -> monster instanceof EntityPigZombie && !etfuturum$isAngry((EntityPigZombie) monster));
		return monsters;
	}

	@Unique
	private boolean etfuturum$isAngry(EntityPigZombie mob) {
		ZombifiedPiglinMind mind = ZombifiedPiglinMind.get(mob);
		return mind == null ? mob.getEntityToAttack() == (Object) this : mind.isAngryAt(this);
	}
}
