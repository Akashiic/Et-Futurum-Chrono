package ganymedes01.etfuturum.command;

import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import java.util.LinkedHashMap;
import java.util.Map;

class CommandDamage extends ModernCommand {

	private static final Map<String, DamageSource> TYPES = new LinkedHashMap<>();

	static {
		TYPES.put("generic", DamageSource.generic);
		TYPES.put("in_fire", DamageSource.inFire);
		TYPES.put("on_fire", DamageSource.onFire);
		TYPES.put("lava", DamageSource.lava);
		TYPES.put("in_wall", DamageSource.inWall);
		TYPES.put("drown", DamageSource.drown);
		TYPES.put("starve", DamageSource.starve);
		TYPES.put("cactus", DamageSource.cactus);
		TYPES.put("fall", DamageSource.fall);
		TYPES.put("out_of_world", DamageSource.outOfWorld);
		TYPES.put("magic", DamageSource.magic);
		TYPES.put("wither", DamageSource.wither);
		TYPES.put("falling_anvil", DamageSource.anvil);
		TYPES.put("falling_block", DamageSource.fallingBlock);
		TYPES.put("freeze", BlockPowderSnow.FREEZE);
	}

	CommandDamage() {
		super("damage", null, new String[0], TYPES.keySet().toArray(new String[0]), new String[]{"by"}, null);
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 2);
		Entity target = EntityTargets.findOne(sender, args[0]);
		float amount = (float) parseDoubleWithMin(sender, args[1], 0);
		DamageSource source = DamageSource.generic;
		if (args.length > 2) {
			String type = args[2].substring(args[2].indexOf(':') + 1);
			source = TYPES.get(type);
			if (source == null) {
				throw new CommandException(getKey("unknownType"), args[2]);
			}
		}
		if (args.length > 3) {
			checkLength(args, 5);
			if (!args[3].equals("by")) {
				throw wrongUsage();
			}
			Entity attacker = EntityTargets.findOne(sender, args[4]);
			if (attacker instanceof EntityPlayer player) {
				source = DamageSource.causePlayerDamage(player);
			} else if (attacker instanceof EntityLivingBase living) {
				source = DamageSource.causeMobDamage(living);
			}
		}
		if (!target.attackEntityFrom(source, amount)) {
			throw new CommandException(getKey("failed"));
		}
		succeed(sender, "success", amount, target.func_145748_c_/*getDisplayName*/());
	}
}
