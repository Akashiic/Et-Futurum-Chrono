package ganymedes01.etfuturum.command;

import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the targets of a command: a player name, the UUID of an entity, or a selector. In addition to the ones of 1.7.10 there are @e and @s, and the
 * arguments type, tag, name, distance, limit and sort.
 */
public class EntityTargets {

	private static final Pattern SELECTOR = Pattern.compile("^@([aepsr])(?:\\[([^\\[\\]]*)])?$");
	/** The arguments this class knows, the ones for players that it doesn't know are left to the game. */
	private static final Set<String> ARGUMENTS = new HashSet<>(Arrays.asList("type", "tag", "name", "distance", "r", "rm", "limit", "c", "sort", "x", "y", "z"));

	private final ICommandSender sender;
	private final char kind;
	private final List<String[]> arguments = new ArrayList<>();
	private Vec3 center;
	private double minDistance;
	private double maxDistance = Double.MAX_VALUE;
	private int limit = Integer.MAX_VALUE;
	private String sort = "arbitrary";

	private EntityTargets(ICommandSender sender, char kind) {
		this.sender = sender;
		this.kind = kind;
		center = getPosition(sender);
	}

	/**
	 * @throws CommandException If there is nothing
	 */
	public static List<Entity> find(ICommandSender sender, String text) {
		List<Entity> targets = findAny(sender, text);
		if (targets.isEmpty()) {
			throw new CommandException("commands.etfuturum.noTarget");
		}
		return targets;
	}

	public static Entity findOne(ICommandSender sender, String text) {
		List<Entity> targets = find(sender, text);
		if (targets.size() > 1) {
			throw new CommandException("commands.etfuturum.tooManyTargets");
		}
		return targets.get(0);
	}

	public static List<EntityPlayerMP> findPlayers(ICommandSender sender, String text) {
		List<EntityPlayerMP> players = new ArrayList<>();
		for (Entity target : find(sender, text)) {
			if (target instanceof EntityPlayerMP) {
				players.add((EntityPlayerMP) target);
			}
		}
		if (players.isEmpty()) {
			throw new PlayerNotFoundException();
		}
		return players;
	}

	/**
	 * @return An empty list if a selector finds nothing
	 */
	public static List<Entity> findAny(ICommandSender sender, String text) {
		Matcher matcher = SELECTOR.matcher(text);
		if (matcher.matches()) {
			return new EntityTargets(sender, matcher.group(1).charAt(0)).select(text, matcher.group(2));
		}
		EntityPlayerMP player = MinecraftServer.getServer().getConfigurationManager().func_152612_a/*getPlayerByName*/(text);
		if (player != null) {
			return Collections.singletonList(player);
		}
		for (World world : MinecraftServer.getServer().worldServers) {
			for (Object entity : world.loadedEntityList) {
				if (((Entity) entity).getUniqueID().toString().equalsIgnoreCase(text)) {
					return Collections.singletonList((Entity) entity);
				}
			}
		}
		throw new PlayerNotFoundException();
	}

	public static Vec3 getPosition(ICommandSender sender) {
		if (sender instanceof Entity entity) {
			return Vec3.createVectorHelper(entity.posX, entity.boundingBox.minY, entity.posZ);
		}
		if (sender instanceof ExecuteSender source) {
			return source.getPosition();
		}
		ChunkCoordinates position = sender.getPlayerCoordinates();
		return Vec3.createVectorHelper(position.posX + 0.5D, position.posY, position.posZ + 0.5D);
	}

	/**
	 * @return Who runs the command, null if it is a block or the console
	 */
	public static Entity getEntity(ICommandSender sender) {
		return sender instanceof ExecuteSender source ? source.getEntity() : sender instanceof Entity entity ? entity : null;
	}

	private List<Entity> select(String text, String argumentText) {
		if (argumentText != null && !argumentText.isEmpty() && !parse(argumentText)) {
			if (kind == 'e' || kind == 's') {
				throw new CommandException("commands.etfuturum.unknownArgument", text);
			}
			EntityPlayerMP[] players = PlayerSelector.matchPlayers(sender, text);
			return players == null ? Collections.<Entity>emptyList() : Arrays.<Entity>asList(players);
		}
		List<Entity> found = new ArrayList<>();
		for (Entity candidate : getCandidates()) {
			if (matches(candidate)) {
				found.add(candidate);
			}
		}
		if (kind == 'r' || "random".equals(sort)) {
			Collections.shuffle(found);
		} else if (kind == 'p' || "nearest".equals(sort) || "furthest".equals(sort)) {
			found.sort(Comparator.comparingDouble(this::getDistanceSq));
			if ("furthest".equals(sort)) {
				Collections.reverse(found);
			}
		}
		int count = limit == Integer.MAX_VALUE && (kind == 'p' || kind == 'r') ? 1 : limit;
		return found.size() > count ? new ArrayList<>(found.subList(0, count)) : found;
	}

	@SuppressWarnings("unchecked")
	private List<Entity> getCandidates() {
		if (kind == 's') {
			Entity self = getEntity(sender);
			return self == null ? Collections.<Entity>emptyList() : Collections.singletonList(self);
		}
		List<Entity> candidates = new ArrayList<>();
		if (kind != 'e') {
			candidates.addAll(MinecraftServer.getServer().getConfigurationManager().playerEntityList);
			return candidates;
		}
		for (World world : MinecraftServer.getServer().worldServers) {
			candidates.addAll(world.loadedEntityList);
		}
		return candidates;
	}

	private boolean parse(String text) {
		for (String argument : text.split(",")) {
			String[] pair = argument.trim().split("=", 2);
			if (pair.length != 2 || !ARGUMENTS.contains(pair[0])) {
				return false;
			}
			String value = pair[1];
			switch (pair[0]) {
				case "x" -> center.xCoord = parseNumber(value);
				case "y" -> center.yCoord = parseNumber(value);
				case "z" -> center.zCoord = parseNumber(value);
				case "r" -> maxDistance = parseNumber(value);
				case "rm" -> minDistance = parseNumber(value);
				case "distance" -> parseDistance(value);
				case "limit", "c" -> limit = Math.max(1, (int) parseNumber(value));
				case "sort" -> sort = value;
				default -> arguments.add(new String[]{pair[0], value});
			}
		}
		return true;
	}

	private void parseDistance(String range) {
		int dots = range.indexOf("..");
		if (dots < 0) {
			minDistance = maxDistance = parseNumber(range);
			return;
		}
		if (dots > 0) {
			minDistance = parseNumber(range.substring(0, dots));
		}
		if (dots + 2 < range.length()) {
			maxDistance = parseNumber(range.substring(dots + 2));
		}
	}

	private static double parseNumber(String text) {
		try {
			return Double.parseDouble(text);
		} catch (NumberFormatException e) {
			throw new NumberInvalidException("commands.generic.num.invalid", text);
		}
	}

	private double getDistanceSq(Entity entity) {
		return entity.worldObj == sender.getEntityWorld() ? entity.getDistanceSq(center.xCoord, center.yCoord, center.zCoord) : Double.MAX_VALUE;
	}

	private boolean matches(Entity entity) {
		if (entity.isDead && !(entity instanceof EntityPlayer)) {
			return false;
		}
		if (minDistance > 0 || maxDistance < Double.MAX_VALUE) {
			double distanceSq = getDistanceSq(entity);
			if (distanceSq == Double.MAX_VALUE || distanceSq < minDistance * minDistance || distanceSq > maxDistance * maxDistance) {
				return false;
			}
		}
		for (String[] argument : arguments) {
			boolean isInverted = argument[1].startsWith("!");
			String value = isInverted ? argument[1].substring(1) : argument[1];
			boolean isMatch = switch (argument[0]) {
				case "type" -> isType(entity, value);
				case "tag" -> value.isEmpty() ? EntityTags.get(entity).isEmpty() : EntityTags.get(entity).contains(value);
				default -> getName(entity).equals(value);
			};
			if (isMatch == isInverted) {
				return false;
			}
		}
		return true;
	}

	private static String getName(Entity entity) {
		return entity instanceof EntityLiving living && living.hasCustomNameTag() ? living.getCustomNameTag() : entity.getCommandSenderName();
	}

	/**
	 * Accepts the names of 1.7.10 like EntityHorse, and those of mods with or without the name of the mod. Upper case and underscores don't matter.
	 */
	private static boolean isType(Entity entity, String type) {
		String wanted = normalize(type);
		if (entity instanceof EntityPlayer) {
			return wanted.equals("player");
		}
		String name = EntityList.getEntityString(entity);
		if (name == null) {
			EntityRegistry.EntityRegistration registration = EntityRegistry.instance().lookupModSpawn(entity.getClass(), false);
			name = registration == null ? entity.getClass().getSimpleName() : registration.getEntityName();
		}
		return normalize(name).equals(wanted) || normalize(name.substring(name.lastIndexOf('.') + 1)).equals(wanted);
	}

	private static String normalize(String name) {
		return name.substring(name.indexOf(':') + 1).toLowerCase(Locale.ROOT).replace("_", "");
	}
}
