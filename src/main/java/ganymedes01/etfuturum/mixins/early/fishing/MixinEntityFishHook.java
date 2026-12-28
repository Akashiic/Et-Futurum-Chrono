package ganymedes01.etfuturum.mixins.early.fishing;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.entities.FishingRules;
import ganymedes01.etfuturum.entities.FluidPhysics;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * The bobber of 26.4.1: it flies in, floats on the surface and hooks things without hurting them.
 */
@Mixin(EntityFishHook.class)
public abstract class MixinEntityFishHook extends Entity {

	@Unique
	private static final int etfuturum$HOOKED = 20;
	@Unique
	private static final int etfuturum$BITING = 21;
	@Unique
	private static final int etfuturum$FLYING = 0;
	@Unique
	private static final int etfuturum$IN_ENTITY = 1;
	@Unique
	private static final int etfuturum$BOBBING = 2;
	@Unique
	private static final double etfuturum$GRAVITY = 0.03D;
	@Unique
	private static final double etfuturum$DRAG = 0.92D;
	@Unique
	private static final int etfuturum$LIFE_ON_GROUND = 1200;
	@Unique
	private static final double etfuturum$MAX_DISTANCE_SQ = 1024;
	@Unique
	private static final int etfuturum$LURE_TICKS = 100;

	@Shadow
	private int field_146049_av; //Ticks on the ground
	@Shadow
	private int field_146045_ax; //Ticks in which the fish can be caught
	@Shadow
	private int field_146040_ay; //Ticks until a fish comes
	@Shadow
	private int field_146038_az; //Ticks until it bites
	@Shadow
	private float field_146054_aA; //Where the fish comes from
	@Shadow
	private int field_146055_aB; //Steps to the position that the server sent
	@Shadow
	public EntityPlayer field_146042_b; //The one who fishes
	@Shadow
	public Entity field_146043_c; //What it hooked

	@Unique
	private int etfuturum$state;
	@Unique
	private boolean etfuturum$openWater = true;
	@Unique
	private int etfuturum$ticksOutOfWater;
	@Unique
	private boolean etfuturum$wasBiting;
	@Unique
	private boolean etfuturum$leftOwner;

	public MixinEntityFishHook(World world) {
		super(world);
	}

	@Shadow
	private ItemStack func_146033_f() {
		throw new AssertionError();
	}

	@Inject(method = "entityInit", at = @At("TAIL"))
	private void etfuturum$addData(CallbackInfo ci) {
		dataWatcher.addObject(etfuturum$HOOKED, 0);
		dataWatcher.addObject(etfuturum$BITING, (byte) 0);
	}

	@Inject(method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("TAIL"))
	private void etfuturum$cast(World world, EntityPlayer angler, CallbackInfo ci) {
		float yaw = angler.rotationYaw * (float) Math.PI / 180F;
		float pitch = angler.rotationPitch * (float) Math.PI / 180F;
		double aheadX = -MathHelper.sin(yaw);
		double aheadZ = MathHelper.cos(yaw);
		setLocationAndAngles(angler.posX + aheadX * 0.3D, angler.posY + angler.getEyeHeight(), angler.posZ + aheadZ * 0.3D, angler.rotationYaw, angler.rotationPitch);
		double up = MathHelper.clamp_double(-MathHelper.sin(pitch) / MathHelper.cos(pitch), -5, 5);
		double length = Math.sqrt(aheadX * aheadX + up * up + aheadZ * aheadZ);
		motionX = aheadX * (0.6D / length + etfuturum$spread());
		motionY = up * (0.6D / length + etfuturum$spread());
		motionZ = aheadZ * (0.6D / length + etfuturum$spread());
		prevRotationYaw = rotationYaw = (float) (Math.atan2(motionX, motionZ) * 180 / Math.PI);
		prevRotationPitch = rotationPitch = (float) (Math.atan2(motionY, Math.sqrt(motionX * motionX + motionZ * motionZ)) * 180 / Math.PI);
	}

	@Unique
	private double etfuturum$spread() {
		return 0.5D + 0.0103365D * (rand.nextDouble() - rand.nextDouble());
	}

	@Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
	private void etfuturum$tick(CallbackInfo ci) {
		if (worldObj.isRemote) {
			int hooked = dataWatcher.getWatchableObjectInt(etfuturum$HOOKED);
			field_146043_c = hooked > 0 ? worldObj.getEntityByID(hooked - 1) : null;
			if (field_146043_c == null && field_146055_aB > 0) {
				return; //On the way to where the server said that it is
			}
		}
		ci.cancel();
		onEntityUpdate();
		if (!worldObj.isRemote && etfuturum$stopFishing()) {
			return;
		}
		field_146049_av = onGround ? field_146049_av + 1 : 0;
		if (field_146049_av >= etfuturum$LIFE_ON_GROUND) {
			etfuturum$remove();
			return;
		}
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		double water = FluidPhysics.getHeight(worldObj, x, y, z, Material.water);
		if (etfuturum$state == etfuturum$FLYING) {
			if (field_146043_c != null) {
				motionX = motionY = motionZ = 0;
				etfuturum$state = etfuturum$IN_ENTITY;
				return;
			}
			if (water > 0) {
				motionX *= 0.3D;
				motionY *= 0.2D;
				motionZ *= 0.3D;
				etfuturum$state = etfuturum$BOBBING;
				return;
			}
			etfuturum$hit();
		} else if (etfuturum$state == etfuturum$IN_ENTITY) {
			etfuturum$followHooked();
			return;
		} else {
			etfuturum$bob(x, y, z, water);
		}
		if (water <= 0 && !onGround && field_146043_c == null) {
			motionY -= etfuturum$GRAVITY;
		}
		moveEntity(motionX, motionY, motionZ);
		etfuturum$turn();
		if (etfuturum$state == etfuturum$FLYING && (onGround || isCollidedHorizontally)) {
			motionX = motionY = motionZ = 0;
		}
		motionX *= etfuturum$DRAG;
		motionY *= etfuturum$DRAG;
		motionZ *= etfuturum$DRAG;
	}

	@Unique
	private void etfuturum$remove() {
		setDead();
		if (field_146042_b != null && field_146042_b.fishEntity == (Object) this) {
			field_146042_b.fishEntity = null;
		}
	}

	@Unique
	private boolean etfuturum$stopFishing() {
		if (field_146042_b != null && field_146042_b.isEntityAlive() && field_146042_b.worldObj == worldObj && FishingRules.holdsRod(field_146042_b) && getDistanceSqToEntity(field_146042_b) <= etfuturum$MAX_DISTANCE_SQ) {
			return false;
		}
		etfuturum$remove();
		return true;
	}

	@Unique
	private void etfuturum$setHooked(Entity entity) {
		field_146043_c = entity;
		dataWatcher.updateObject(etfuturum$HOOKED, entity == null ? 0 : entity.getEntityId() + 1);
	}

	@Unique
	private void etfuturum$followHooked() {
		Entity hooked = field_146043_c;
		if (hooked != null && !hooked.isDead && hooked.worldObj == worldObj) {
			setPosition(hooked.posX, hooked.boundingBox.minY + hooked.height * 0.8D, hooked.posZ);
			return;
		}
		if (!worldObj.isRemote) {
			etfuturum$setHooked(null);
		}
		etfuturum$state = etfuturum$FLYING;
	}

	/** Things that are hooked aren't hurt and not pushed, and lying items can be hooked too. */
	@Unique
	private void etfuturum$hit() {
		Vec3 from = Vec3.createVectorHelper(posX, posY, posZ);
		Vec3 to = Vec3.createVectorHelper(posX + motionX, posY + motionY, posZ + motionZ);
		MovingObjectPosition block = worldObj.func_147447_a(from, to, false, true, false);
		if (block != null) {
			to = Vec3.createVectorHelper(block.hitVec.xCoord, block.hitVec.yCoord, block.hitVec.zCoord);
		}
		if (!etfuturum$leftOwner) {
			etfuturum$leftOwner = field_146042_b == null || !boundingBox.addCoord(motionX, motionY, motionZ).expand(1, 1, 1).intersectsWith(field_146042_b.boundingBox);
		}
		from = Vec3.createVectorHelper(posX, posY, posZ);
		Entity hit = null;
		double closest = Double.MAX_VALUE;
		double margin = MathHelper.clamp_double((ticksExisted - 2) / 20D, 0, 0.3D);
		for (Entity entity : (List<Entity>) worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.addCoord(motionX, motionY, motionZ).expand(1, 1, 1))) {
			if (entity.isDead || !entity.canBeCollidedWith() && !(entity instanceof EntityItem) || !etfuturum$leftOwner && etfuturum$isWithOwner(entity)) {
				continue;
			}
			AxisAlignedBB box = entity.boundingBox.expand(margin, margin, margin);
			MovingObjectPosition where = box.calculateIntercept(from, to);
			if (where != null && from.squareDistanceTo(where.hitVec) < closest) {
				closest = from.squareDistanceTo(where.hitVec);
				hit = entity;
			}
		}
		if (hit != null) {
			if (!worldObj.isRemote) {
				etfuturum$setHooked(hit);
			}
		} else if (block != null) {
			double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
			if (speed > 1.0E-5D) {
				double slowed = block.hitVec.squareDistanceTo(posX, posY, posZ) / speed;
				motionX *= slowed;
				motionY *= slowed;
				motionZ *= slowed;
			}
		}
	}

	@Unique
	private boolean etfuturum$isWithOwner(Entity entity) {
		return entity == field_146042_b || field_146042_b != null && (entity == field_146042_b.ridingEntity || entity == field_146042_b.riddenByEntity);
	}

	@Unique
	private void etfuturum$bob(int x, int y, int z, double water) {
		boolean biting = dataWatcher.getWatchableObjectByte(etfuturum$BITING) != 0;
		if (biting && !etfuturum$wasBiting) {
			etfuturum$pullDown();
		}
		etfuturum$wasBiting = biting;
		double force = posY + motionY - y - water;
		if (Math.abs(force) < 0.01D) {
			force += Math.signum(force) * 0.1D;
		}
		motionX *= 0.9D;
		motionY -= force * rand.nextFloat() * 0.2D;
		motionZ *= 0.9D;
		if (field_146045_ax <= 0 && field_146038_az <= 0) {
			etfuturum$openWater = true;
		} else {
			etfuturum$openWater = etfuturum$openWater && etfuturum$ticksOutOfWater < 10 && FishingRules.isOpenWater(worldObj, x, y, z);
		}
		if (water <= 0) {
			etfuturum$ticksOutOfWater = Math.min(10, etfuturum$ticksOutOfWater + 1);
			return;
		}
		etfuturum$ticksOutOfWater = Math.max(0, etfuturum$ticksOutOfWater - 1);
		if (biting) {
			motionY -= 0.1D * rand.nextFloat() * rand.nextFloat();
		}
		if (!worldObj.isRemote) {
			etfuturum$waitForFish((WorldServer) worldObj, x, y + 1, z);
		}
	}

	@Unique
	private void etfuturum$pullDown() {
		motionY = -0.4D * MathHelper.randomFloatClamp(rand, 0.6F, 1);
	}

	@Unique
	private void etfuturum$waitForFish(WorldServer world, int x, int above, int z) {
		int speed = 1;
		if (rand.nextFloat() < 0.25F && world.canLightningStrikeAt(x, above, z)) {
			speed++;
		}
		if (rand.nextFloat() < 0.5F && !world.canBlockSeeTheSky(x, above, z)) {
			speed--;
		}
		double surface = MathHelper.floor_double(posY) + 1;
		if (field_146045_ax > 0) {
			if (--field_146045_ax <= 0) {
				field_146040_ay = 0;
				field_146038_az = 0;
				dataWatcher.updateObject(etfuturum$BITING, (byte) 0);
			}
		} else if (field_146038_az > 0) {
			field_146038_az -= speed;
			if (field_146038_az > 0) {
				field_146054_aA += (rand.nextFloat() - rand.nextFloat()) * 9.188F;
				float angle = field_146054_aA * (float) Math.PI / 180F;
				float sin = MathHelper.sin(angle);
				float cos = MathHelper.cos(angle);
				double fishX = posX + sin * field_146038_az * 0.1F;
				double fishZ = posZ + cos * field_146038_az * 0.1F;
				if (etfuturum$isWater(fishX, surface - 1, fishZ)) {
					if (rand.nextFloat() < 0.15F) {
						world.func_147487_a("bubble", fishX, surface - 0.1D, fishZ, 1, sin, 0.1D, cos, 0);
					}
					world.func_147487_a("wake", fishX, surface, fishZ, 0, cos * 0.04D, 0.01D, -sin * 0.04D, 1);
					world.func_147487_a("wake", fishX, surface, fishZ, 0, -cos * 0.04D, 0.01D, sin * 0.04D, 1);
				}
			} else {
				playSound(Reference.MCAssetVer + ":entity.fishing_bobber.splash", 0.25F, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.4F);
				int count = (int) (1 + width * 20);
				world.func_147487_a("bubble", posX, posY + 0.5D, posZ, count, width, 0, width, 0.2D);
				world.func_147487_a("wake", posX, posY + 0.5D, posZ, count, width, 0, width, 0.2D);
				field_146045_ax = MathHelper.getRandomIntegerInRange(rand, 20, 40);
				dataWatcher.updateObject(etfuturum$BITING, (byte) 1);
				etfuturum$pullDown();
				etfuturum$wasBiting = true;
			}
		} else if (field_146040_ay > 0) {
			field_146040_ay -= speed;
			float chance = 0.15F;
			if (field_146040_ay < 20) {
				chance += (20 - field_146040_ay) * 0.05F;
			} else if (field_146040_ay < 40) {
				chance += (40 - field_146040_ay) * 0.02F;
			} else if (field_146040_ay < 60) {
				chance += (60 - field_146040_ay) * 0.01F;
			}
			if (rand.nextFloat() < chance) {
				float angle = MathHelper.randomFloatClamp(rand, 0, 360) * (float) Math.PI / 180F;
				float distance = MathHelper.randomFloatClamp(rand, 25, 60) * 0.1F;
				double splashX = posX + MathHelper.sin(angle) * distance;
				double splashZ = posZ + MathHelper.cos(angle) * distance;
				if (etfuturum$isWater(splashX, surface - 1, splashZ)) {
					world.func_147487_a("splash", splashX, surface, splashZ, 2 + rand.nextInt(2), 0.1D, 0, 0.1D, 0);
				}
			}
			if (field_146040_ay <= 0) {
				field_146054_aA = MathHelper.randomFloatClamp(rand, 0, 360);
				field_146038_az = MathHelper.getRandomIntegerInRange(rand, 20, 80);
			}
		} else {
			field_146040_ay = MathHelper.getRandomIntegerInRange(rand, 100, 600) - EnchantmentHelper.func_151387_h(field_146042_b) * etfuturum$LURE_TICKS;
		}
	}

	@Unique
	private boolean etfuturum$isWater(double x, double y, double z) {
		return FluidPhysics.getHeight(worldObj, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), Material.water) > 0;
	}

	@Unique
	private void etfuturum$turn() {
		float yaw = (float) (Math.atan2(motionX, motionZ) * 180 / Math.PI);
		float pitch = (float) (Math.atan2(motionY, Math.sqrt(motionX * motionX + motionZ * motionZ)) * 180 / Math.PI);
		rotationYaw = prevRotationYaw + MathHelper.wrapAngleTo180_float(yaw - prevRotationYaw) * 0.2F;
		rotationPitch = prevRotationPitch + MathHelper.wrapAngleTo180_float(pitch - prevRotationPitch) * 0.2F;
	}

	/** What the rod gets back, and how much that damages it. */
	@Inject(method = "func_146034_e", at = @At("HEAD"), cancellable = true)
	private void etfuturum$retrieve(CallbackInfoReturnable<Integer> cir) {
		if (worldObj.isRemote || field_146042_b == null) {
			return;
		}
		int damage = 0;
		double x = field_146042_b.posX - posX;
		double y = field_146042_b.posY - posY;
		double z = field_146042_b.posZ - posZ;
		if (field_146043_c != null) {
			field_146043_c.motionX += x * 0.1D;
			field_146043_c.motionY += y * 0.1D;
			field_146043_c.motionZ += z * 0.1D;
			field_146043_c.velocityChanged = true;
			damage = field_146043_c instanceof EntityItem ? 3 : 5;
		} else if (field_146045_ax > 0) {
			EntityItem caught = new EntityItem(worldObj, posX, posY, posZ, func_146033_f());
			caught.motionX = x * 0.1D;
			caught.motionY = y * 0.1D + Math.sqrt(Math.sqrt(x * x + y * y + z * z)) * 0.08D;
			caught.motionZ = z * 0.1D;
			worldObj.spawnEntityInWorld(caught);
			worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, field_146042_b.posX, field_146042_b.posY + 0.5D, field_146042_b.posZ + 0.5D, rand.nextInt(6) + 1));
			damage = 1;
		}
		if (onGround) {
			damage = 2;
		}
		etfuturum$remove();
		cir.setReturnValue(damage);
	}

	@ModifyExpressionValue(method = "func_146033_f", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 0))
	private float etfuturum$chooseKind(float roll, @Share("roll") LocalFloatRef chosen) {
		chosen.set(FishingRules.roll(rand, FishingRules.getLuck(field_146042_b), etfuturum$openWater));
		return chosen.get();
	}

	/** Already part of the chances above. */
	@ModifyExpressionValue(method = "func_146033_f", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;func_151386_g(Lnet/minecraft/entity/EntityLivingBase;)I"),
			@At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;func_151387_h(Lnet/minecraft/entity/EntityLivingBase;)I")})
	private int etfuturum$ignoreEnchantment(int level) {
		return 0;
	}

	@ModifyExpressionValue(method = "func_146033_f", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/FishingHooks;getRandomFishable(Ljava/util/Random;FII)Lnet/minecraft/item/ItemStack;", remap = false))
	private ItemStack etfuturum$addBamboo(ItemStack caught, @Share("roll") LocalFloatRef chosen) {
		return FishingRules.replaceJunk(caught, chosen.get(), worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ), rand);
	}
}
