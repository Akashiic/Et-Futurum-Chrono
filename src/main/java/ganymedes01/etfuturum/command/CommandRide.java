package ganymedes01.etfuturum.command;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

class CommandRide extends ModernCommand {

	CommandRide() {
		super("ride", null, new String[]{"mount", "dismount"}, null);
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 2);
		Entity rider = EntityTargets.findOne(sender, args[0]);
		if (args[1].equals("dismount")) {
			Entity vehicle = rider.ridingEntity;
			if (vehicle == null) {
				throw new CommandException(getKey("notRiding"));
			}
			rider.mountEntity(null);
			succeed(sender, "dismount", rider.func_145748_c_/*getDisplayName*/(), vehicle.func_145748_c_/*getDisplayName*/());
			return;
		}
		if (!args[1].equals("mount")) {
			throw wrongUsage();
		}
		checkLength(args, 3);
		Entity vehicle = EntityTargets.findOne(sender, args[2]);
		if (vehicle instanceof EntityPlayer) {
			throw new CommandException(getKey("player"));
		}
		if (rider.ridingEntity != null) {
			throw new CommandException(getKey("alreadyRiding"));
		}
		if (vehicle.riddenByEntity != null || vehicle.worldObj != rider.worldObj || isCarriedBy(vehicle, rider)) {
			throw new CommandException(getKey("failed"));
		}
		rider.mountEntity(vehicle);
		succeed(sender, "mount", rider.func_145748_c_/*getDisplayName*/(), vehicle.func_145748_c_/*getDisplayName*/());
	}

	private static boolean isCarriedBy(Entity vehicle, Entity rider) {
		for (Entity entity = vehicle; entity != null; entity = entity.ridingEntity) {
			if (entity == rider) {
				return true;
			}
		}
		return false;
	}
}
