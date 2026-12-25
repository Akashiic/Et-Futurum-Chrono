package ganymedes01.etfuturum.command;

import net.minecraft.command.CommandKill;
import net.minecraft.command.CommandNotFoundException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import java.util.List;

/**
 * The kill command also takes targets, for which more permission is needed than to kill oneself.
 */
class CommandKillTargets extends CommandKill {

	private static final int OPERATOR = 2;

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "commands.etfuturum.kill.usage";
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		if (args.length == 0) {
			super.processCommand(sender, args);
			return;
		}
		if (!sender.canCommandSenderUseCommand(OPERATOR, getCommandName())) {
			throw new CommandNotFoundException();
		}
		List<Entity> targets = EntityTargets.find(sender, args[0]);
		for (Entity target : targets) {
			if (!(target instanceof EntityLivingBase) || !target.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE) && !(target instanceof EntityPlayer)) {
				target.setDead();
			}
		}
		func_152373_a/*notifyOperators*/(sender, this, "commands.etfuturum.kill.success", ModernCommand.describe(targets));
	}
}
