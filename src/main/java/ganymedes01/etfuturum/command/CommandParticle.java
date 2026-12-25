package ganymedes01.etfuturum.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Vec3;

import java.util.ArrayList;
import java.util.List;

class CommandParticle extends ModernCommand {

	private static final double NORMAL_RANGE = 32;
	private static final double FORCED_RANGE = 512;

	CommandParticle() {
		super("particle", new String[]{"angryVillager", "bubble", "cloud", "crit", "dripLava", "dripWater", "enchantmenttable", "explode", "fireworksSpark", "flame",
				"happyVillager", "heart", "hugeexplosion", "instantSpell", "largeexplode", "largesmoke", "lava", "magicCrit", "mobSpell", "note", "portal", "reddust",
				"slime", "smoke", "snowballpoof", "snowshovel", "spell", "splash", "townaura", "witchMagic"});
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 4);
		Vec3 position = parsePosition(sender, args, 1);
		float[] spread = new float[4];
		int count = 0;
		if (args.length > 4) {
			checkLength(args, 9);
			for (int i = 0; i < spread.length; i++) {
				spread[i] = (float) parseDouble(sender, args[4 + i]);
			}
			count = parseIntWithMin(sender, args[8], 0);
		}
		boolean isForced = args.length > 9 && args[9].equals("force");
		if (args.length > 9 && !isForced && !args[9].equals("normal")) {
			throw wrongUsage();
		}
		List<EntityPlayerMP> viewers = new ArrayList<>();
		if (args.length > 10) {
			viewers = EntityTargets.findPlayers(sender, args[10]);
		} else {
			for (Object player : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
				viewers.add((EntityPlayerMP) player);
			}
		}
		double range = isForced ? FORCED_RANGE : NORMAL_RANGE;
		S2APacketParticles packet = new S2APacketParticles(args[0], (float) position.xCoord, (float) position.yCoord, (float) position.zCoord, spread[0], spread[1], spread[2], spread[3], count);
		for (EntityPlayerMP viewer : viewers) {
			if (viewer.worldObj == sender.getEntityWorld() && viewer.getDistanceSq(position.xCoord, position.yCoord, position.zCoord) <= range * range) {
				viewer.playerNetServerHandler.sendPacket(packet);
			}
		}
		succeed(sender, "success", args[0]);
	}
}
