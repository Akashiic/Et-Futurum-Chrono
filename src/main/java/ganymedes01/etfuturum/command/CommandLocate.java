package ganymedes01.etfuturum.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandLocate extends CommandBase {

    // Max search radius in chunks (~3200 blocks)
    private static final int MAX_SEARCH_RADIUS = 200;

    private static final String LANG_PREFIX = "commands.etfuturum.locate.";

    private static final Map<String, LocateTarget> TARGETS = new LinkedHashMap<String, LocateTarget>();

    /** Makes /locate accept the target's id as an argument. */
    public static void register(LocateTarget target) {
        TARGETS.put(target.getId(), target);
    }

    /** Returns true if at least one target is registered, so the command is worth adding. */
    public static boolean hasTargets() {
        return !TARGETS.isEmpty();
    }

    /**
     * @param id What was registered with {@link #register}
     * @return The x and z of the nearest one, or null if there is none or if the world has none
     */
    public static int[] findNearest(String id, World world, int x, int z) {
        LocateTarget target = TARGETS.get(id);
        return target != null && target.isEnabled() && target.isValidWorld(world) ? findNearest(target, world, x, z) : null;
    }

    /** Searches one ring of chunks after the other. */
    private static int[] findNearest(LocateTarget target, World world, int x, int z) {
        for (int radius = 0; radius <= MAX_SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int step = Math.abs(dx) == radius ? 1 : 2 * radius;
                for (int dz = -radius; dz <= radius; dz += step) {
                    int[] place = target.findInChunk(world, (x >> 4) + dx, (z >> 4) + dz);
                    if (place != null) {
                        return place;
                    }
                }
            }
        }
        return null;
    }

    private static IChatComponent message(EnumChatFormatting color, String key, Object... args) {
        IChatComponent component = new ChatComponentTranslation(LANG_PREFIX + key, args);
        component.getChatStyle().setColor(color);
        return component;
    }

    @Override
    public String getCommandName() {
        return "locate";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return LANG_PREFIX + "usage";
    }

    @Override
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, TARGETS.keySet().toArray(new String[0]));
        }
        return null;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        LocateTarget target = TARGETS.get(args[0].toLowerCase());
        if (target == null) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        String id = target.getId();

        if (!target.isEnabled()) {
            sender.addChatMessage(message(EnumChatFormatting.RED, id + ".disabled"));
            return;
        }

        World world = sender.getEntityWorld();
        if (!target.isValidWorld(world)) {
            sender.addChatMessage(message(EnumChatFormatting.RED, id + ".overworldOnly"));
            return;
        }

        int playerX = (int) sender.getPlayerCoordinates().posX;
        int playerZ = (int) sender.getPlayerCoordinates().posZ;

        sender.addChatMessage(message(EnumChatFormatting.YELLOW, id + ".searching"));

        int[] place = findNearest(target, world, playerX, playerZ);
        if (place == null) {
            sender.addChatMessage(message(EnumChatFormatting.RED, id + ".notFound", MAX_SEARCH_RADIUS * 16));
        } else {
            int foundX = place[0];
            int foundZ = place[1];
            double distanceX = foundX - playerX;
            double distanceZ = foundZ - playerZ;
            int distance = (int) Math.sqrt(distanceX * distanceX + distanceZ * distanceZ);
            String teleport = "/tp " + foundX + " ~ " + foundZ;
            IChatComponent coords = new ChatComponentText(foundX + ", ~, " + foundZ);
            coords.getChatStyle()
                .setColor(EnumChatFormatting.WHITE)
                .setUnderlined(true)
                .setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, teleport))
                .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentTranslation(LANG_PREFIX + "click")));
            IChatComponent found = message(EnumChatFormatting.GREEN, id + ".found", coords);
            found.appendSibling(message(EnumChatFormatting.GRAY, "distance", distance));
            sender.addChatMessage(found);
            if (sender instanceof EntityPlayer) {
                IChatComponent command = new ChatComponentText(teleport);
                command.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                sender.addChatMessage(message(EnumChatFormatting.GRAY, "tip", command));
            }
        }
    }
}
