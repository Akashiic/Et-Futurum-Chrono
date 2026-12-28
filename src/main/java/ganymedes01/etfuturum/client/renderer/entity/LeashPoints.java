package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.entities.EntityAllay;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityCat;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityRabbit;
import ganymedes01.etfuturum.entities.EntitySniffer;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import ganymedes01.etfuturum.pose.PlayerPoses;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Where the ropes of leads are tied to.
 */
public final class LeashPoints {

	private static final float RADIANS = (float) Math.PI / 180;
	private static final float DEFAULT_EYE_HEIGHT = 0.85F;
	/** Of the horses that have a type in 1.7.10 */
	private static final int HORSE = 0;
	private static final int SKELETON_HORSE = 4;

	private LeashPoints() {
	}

	/**
	 * @return Where the feet are
	 */
	public static Vec3 getPosition(Entity entity, float partialTicks) {
		if (entity instanceof EntityLeashKnot knot) {
			return Vec3.createVectorHelper(knot.field_146063_b/*x*/ + 0.5D, knot.field_146064_c/*y*/ + 0.375D, knot.field_146062_d/*z*/ + 0.5D);
		}
		return Vec3.createVectorHelper(entity.prevPosX + (entity.posX - entity.prevPosX) * partialTicks,
				entity.prevPosY + (entity.posY - entity.prevPosY) * partialTicks - entity.yOffset + entity.ySize,
				entity.prevPosZ + (entity.posZ - entity.prevPosZ) * partialTicks);
	}

	public static float getBodyYaw(Entity entity, float partialTicks) {
		float previous = entity.prevRotationYaw;
		float current = entity.rotationYaw;
		if (entity instanceof EntityLivingBase living) {
			previous = living.prevRenderYawOffset;
			current = living.renderYawOffset;
		}
		return (previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks) * RADIANS;
	}

	public static float getEyeHeight(Entity entity) {
		return entity instanceof EntityLivingBase && !(entity instanceof EntityPlayer) ? entity.getEyeHeight() : entity.height * DEFAULT_EYE_HEIGHT;
	}

	/**
	 * @return If there are four short ropes in place of a long one
	 */
	public static boolean hasFour(Entity entity, Entity holder) {
		return (holder instanceof EntityGhast || holder instanceof EntityHappyGhast)
				&& (entity instanceof EntityHorse || entity instanceof EntitySniffer || entity instanceof EntityHappyGhast || entity instanceof EntityNewBoat);
	}

	public static Vec3[] getFour(Entity entity) {
		if (entity instanceof EntityCamel) {
			return getCorners(entity, 0.02D, 0.48D, 0.25D, 0.82D);
		}
		if (entity instanceof EntityHorse horse) {
			boolean isHorse = horse.getHorseType() == HORSE || horse.getHorseType() == SKELETON_HORSE;
			return isHorse ? getCorners(entity, 0.04D, 0.52D, 0.23D, 0.87D) : getCorners(entity, 0.04D, 0.41D, 0.18D, 0.73D);
		}
		if (entity instanceof EntitySniffer) {
			return getCorners(entity, -0.01D, 0.63D, 0.38D, 1.15D);
		}
		return entity instanceof EntityNewBoat ? getCorners(entity, 0, 0.64D, 0.382D, 0.88D) : getCorners(entity, 0, 0.5D, 0.5D, 0.5D);
	}

	public static Vec3[] getFourOfHolder(Entity holder) {
		return holder instanceof EntityHappyGhast ? getCorners(holder, -0.03125D, 0.4375D, 0.46875D, 0.03125D) : getCorners(holder, 0, 0.5D, 0.5D, 0);
	}

	private static Vec3[] getCorners(Entity entity, double front, double length, double side, double height) {
		double x = side * entity.width;
		double y = height * entity.height;
		double z = length * entity.width;
		double middle = front * entity.width;
		return new Vec3[] {
				Vec3.createVectorHelper(-x, y, middle + z),
				Vec3.createVectorHelper(-x, y, middle - z),
				Vec3.createVectorHelper(x, y, middle - z),
				Vec3.createVectorHelper(x, y, middle + z)
		};
	}

	/**
	 * @return Where the lead is tied to an entity that looks to the south
	 */
	public static Vec3 getStart(Entity entity) {
		double eyes = getEyeHeight(entity);
		double width = entity.width;
		if (entity instanceof EntityNewBoat) {
			return point(entity.height * 0.88D, width * 0.64D);
		}
		if (entity instanceof EntityCamel camel) {
			double back = camel.isChild() ? camel.height - 0.09375D + (camel.isSitting() ? 0.12D : 0) - 0.12D : camel.getMountedYOffset() - 0.2D;
			return point(back, width * 0.56D);
		}
		if (entity instanceof EntityHappyGhast) {
			return point(0, 0);
		}
		if (entity instanceof EntitySulfurCube) {
			return point(entity.height / 2, 0);
		}
		if (entity instanceof EntityCopperGolem) {
			return point(eyes * 0.75D, 0);
		}
		if (entity instanceof EntityBee) {
			return point(eyes * 0.5D, width * 0.2D);
		}
		if (entity instanceof EntityAllay) {
			return point(eyes * 0.6D, width * 0.1D);
		}
		if (entity instanceof EntityLlama) {
			return point(eyes * 0.75D, width * 0.5D);
		}
		return point(eyes * getEyeScale(entity), width * 0.4D);
	}

	private static double getEyeScale(Entity entity) {
		if (entity instanceof EntityIronGolem) {
			return 0.875D;
		}
		if (entity instanceof EntitySnowman) {
			return 0.75D;
		}
		if (entity instanceof EntityWolf || entity instanceof EntityPig || entity instanceof EntityRabbit || entity instanceof EntityStrider) {
			return 0.6D;
		}
		if (entity instanceof EntityFox) {
			return 0.55D;
		}
		return entity instanceof EntityOcelot && !(entity instanceof EntityCat) || entity instanceof EntityParrot ? 0.5D : 1;
	}

	private static Vec3 point(double height, double forward) {
		return Vec3.createVectorHelper(0, height, forward);
	}

	/**
	 * @return Where the lead ends in the world
	 */
	public static Vec3 getHeldEnd(Entity holder, float partialTicks) {
		Vec3 position = getPosition(holder, partialTicks);
		Vec3 offset;
		if (holder instanceof EntityLeashKnot) {
			offset = point(0.2D, 0);
		} else if (holder instanceof EntityPlayer player) {
			offset = getHand(player, partialTicks);
		} else if (holder instanceof EntityVillager || holder instanceof EntityWanderingTrader) {
			offset = point(holder.height - 1, 0.2D);
			offset.rotateAroundY(-getBodyYaw(holder, partialTicks));
		} else {
			offset = point(getEyeHeight(holder) * 0.7D, 0);
		}
		return position.addVector(offset.xCoord, offset.yCoord, offset.zCoord);
	}

	private static Vec3 getHand(EntityPlayer player, float partialTicks) {
		double hand = ClientSkinOptions.isLeftHanded(player) ? 1 : -1;
		float halfTicks = partialTicks * 0.5F;
		float pitch = (player.rotationPitch + (player.prevRotationPitch - player.rotationPitch) * halfTicks) * RADIANS;
		Minecraft mc = Minecraft.getMinecraft();
		boolean hasPoses = ConfigFunctions.arePlayerPosesEnabled();
		if (player == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) {
			float yaw = (player.rotationYaw + (player.prevRotationYaw - player.rotationYaw) * halfTicks) * RADIANS;
			Vec3 offset = Vec3.createVectorHelper(0.39D * hand, -0.6D, 0.3D);
			offset.rotateAroundX(-pitch);
			offset.rotateAroundY(-yaw);
			// The position of the own player is where its eyes are
			double eyes = player.yOffset - player.ySize + player.eyeHeight - player.getDefaultEyeHeight();
			return offset.addVector(0, hasPoses ? eyes - PlayerPoses.getState(player).getCameraDrop(partialTicks) : eyes, 0);
		}

		Vec3 offset;
		if (player instanceof IElytraPlayer glider && glider.etfu$isElytraFlying() || EtFuturumPlayer.get(player).isSpinAttacking()) {
			offset = Vec3.createVectorHelper(0.22D * hand, -0.11D, 0.85D);
			offset.rotateAroundZ(-getRoll(player, partialTicks));
			offset.rotateAroundX(-pitch);
		} else if (hasPoses && PlayerPoses.isLying(player)) {
			offset = Vec3.createVectorHelper(0.22D * hand, 0.2D, -0.15D);
			offset.rotateAroundX(-pitch);
		} else {
			offset = Vec3.createVectorHelper(0.22D * hand, player.height - 1, player.isSneaking() ? -0.2D : 0.07D);
		}
		offset.rotateAroundY(-getBodyYaw(player, partialTicks));
		return offset;
	}

	/**
	 * @return How far a player that glides leans to the side
	 */
	private static float getRoll(EntityPlayer player, float partialTicks) {
		Vec3 look = player.getLook(partialTicks);
		double speed = player.motionX * player.motionX + player.motionZ * player.motionZ;
		double length = look.xCoord * look.xCoord + look.zCoord * look.zCoord;
		if (speed <= 0 || length <= 0) {
			return 0;
		}
		double dot = Math.min(1, (player.motionX * look.xCoord + player.motionZ * look.zCoord) / Math.sqrt(speed * length));
		return (float) (Math.signum(player.motionX * look.zCoord - player.motionZ * look.xCoord) * Math.acos(Math.max(-1, dot)));
	}
}
