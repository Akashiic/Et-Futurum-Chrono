package ganymedes01.etfuturum.command;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Runs a command as someone else or somewhere else, with the permissions of who started it.
 */
public class ExecuteSender implements ICommandSender {

	private final ICommandSender source;
	private final Entity entity;
	private final World world;
	private final Vec3 position;

	public ExecuteSender(ICommandSender source, Entity entity, World world, Vec3 position) {
		this.source = source instanceof ExecuteSender other ? other.source : source;
		this.entity = entity;
		this.world = world;
		this.position = position;
	}

	public Entity getEntity() {
		return entity;
	}

	public Vec3 getPosition() {
		return Vec3.createVectorHelper(position.xCoord, position.yCoord, position.zCoord);
	}

	@Override
	public String getCommandSenderName() {
		return entity == null ? source.getCommandSenderName() : entity.getCommandSenderName();
	}

	@Override
	public IChatComponent func_145748_c_/*getDisplayName*/() {
		return entity == null ? source.func_145748_c_() : entity.func_145748_c_();
	}

	@Override
	public void addChatMessage(IChatComponent message) {
		source.addChatMessage(message);
	}

	@Override
	public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
		return source.canCommandSenderUseCommand(permissionLevel, command);
	}

	@Override
	public ChunkCoordinates getPlayerCoordinates() {
		return new ChunkCoordinates(MathHelper.floor_double(position.xCoord), MathHelper.floor_double(position.yCoord + 0.5D), MathHelper.floor_double(position.zCoord));
	}

	@Override
	public World getEntityWorld() {
		return world;
	}
}
