package ganymedes01.etfuturum.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

class CommandRotate extends ModernCommand {

	CommandRotate() {
		super("rotate", null, new String[]{"facing"}, new String[]{"entity"}, null);
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 3);
		Entity target = EntityTargets.findOne(sender, args[0]);
		float yaw;
		float pitch;
		if (args[1].equals("facing")) {
			checkLength(args, 4);
			Vec3 point;
			if (args[2].equals("entity")) {
				Entity other = EntityTargets.findOne(sender, args[3]);
				point = EntityTargets.getPosition(other instanceof ICommandSender otherSender ? otherSender : new ExecuteSender(sender, other, other.worldObj,
						Vec3.createVectorHelper(other.posX, other.boundingBox.minY, other.posZ)));
				if (args.length > 4 && args[4].equals("eyes")) {
					point.yCoord += other.getEyeHeight();
				}
			} else {
				checkLength(args, 5);
				point = parsePosition(sender, args, 2);
			}
			double x = point.xCoord - target.posX;
			double y = point.yCoord - target.boundingBox.minY - (target instanceof EntityLivingBase ? target.getEyeHeight() : 0);
			double z = point.zCoord - target.posZ;
			yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90;
			pitch = (float) -Math.toDegrees(Math.atan2(y, Math.sqrt(x * x + z * z)));
		} else {
			yaw = parseAngle(sender, target.rotationYaw, args[1]);
			pitch = parseAngle(sender, target.rotationPitch, args[2]);
		}
		yaw = MathHelper.wrapAngleTo180_float(yaw);
		pitch = MathHelper.clamp_float(pitch, -90, 90);
		if (target instanceof EntityPlayerMP player) {
			player.playerNetServerHandler.setPlayerLocation(player.posX, player.posY, player.posZ, yaw, pitch);
		} else {
			target.rotationYaw = yaw;
			target.rotationPitch = pitch;
			if (target instanceof EntityLivingBase living) {
				//setRotationYawHead does not exist on dedicated servers
				living.rotationYawHead = yaw;
				living.renderYawOffset = yaw;
			}
		}
		succeed(sender, "success", target.func_145748_c_/*getDisplayName*/());
	}

	private static float parseAngle(ICommandSender sender, float angle, String text) {
		if (!text.startsWith("~")) {
			return (float) parseDouble(sender, text);
		}
		return text.length() == 1 ? angle : angle + (float) parseDouble(sender, text.substring(1));
	}
}
