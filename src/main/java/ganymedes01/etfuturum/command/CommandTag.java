package ganymedes01.etfuturum.command;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;

import java.util.List;
import java.util.TreeSet;

class CommandTag extends ModernCommand {

	CommandTag() {
		super("tag", null, new String[]{"add", "remove", "list"});
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 2);
		List<Entity> targets = EntityTargets.find(sender, args[0]);
		if (args[1].equals("list")) {
			TreeSet<String> tags = new TreeSet<>();
			for (Entity target : targets) {
				tags.addAll(EntityTags.get(target));
			}
			succeed(sender, "list", describe(targets), tags.size(), String.join(", ", tags));
			return;
		}
		checkLength(args, 3);
		boolean isAdded = args[1].equals("add");
		if (!isAdded && !args[1].equals("remove")) {
			throw wrongUsage();
		}
		int changed = 0;
		for (Entity target : targets) {
			if (isAdded ? EntityTags.add(target, args[2]) : EntityTags.remove(target, args[2])) {
				changed++;
			}
		}
		if (changed == 0) {
			throw new CommandException(getKey(isAdded ? "add.failed" : "remove.failed"));
		}
		succeed(sender, args[1], args[2], describe(targets));
	}
}
