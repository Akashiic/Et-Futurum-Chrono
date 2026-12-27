package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0APacketAnimation;

import java.io.IOException;

/**
 * Has another packet in it, one that the client sends when a hand is used, and says which hand that is.
 */
public class OffhandPacketMessage implements IMessage {

	private static final int PLACE = 0;
	private static final int USE_ENTITY = 1;
	private static final int SWING = 2;
	/** One of a mod. */
	private static final int CUSTOM = 3;
	/** The most that a client can send. */
	private static final int MAX_CUSTOM_SIZE = 32000;

	public boolean offhand;
	public byte click;
	/** How often the other hand has been used with this click before, 0 if this is the first one. */
	public int firstCount;
	private int type;
	private String channel;
	private ByteBuf data;

	public OffhandPacketMessage() {
	}

	private OffhandPacketMessage(boolean offhand, byte click, int firstCount) {
		this.offhand = offhand;
		this.click = click;
		this.firstCount = firstCount;
	}

	/**
	 * @return Null if this packet doesn't depend on the hand
	 */
	public static OffhandPacketMessage wrap(Packet packet, boolean offhand, byte click, int firstCount) {
		OffhandPacketMessage message = new OffhandPacketMessage(offhand, click, firstCount);
		if (packet instanceof FMLProxyPacket proxy) {
			if (proxy.payload().readableBytes() > MAX_CUSTOM_SIZE || !isModChannel(proxy.channel())) {
				return null;
			}
			message.type = CUSTOM;
			message.channel = proxy.channel();
			message.data = proxy.payload().copy();
			return message;
		}
		if (packet instanceof C08PacketPlayerBlockPlacement) {
			message.type = PLACE;
		} else if (packet instanceof C02PacketUseEntity) {
			message.type = USE_ENTITY;
		} else if (packet instanceof C0APacketAnimation) {
			message.type = SWING;
		} else {
			return null;
		}
		message.data = Unpooled.buffer();
		try {
			packet.writePacketData(new PacketBuffer(message.data));
		} catch (IOException e) {
			return null;
		}
		return message;
	}

	private static boolean isModChannel(String channel) {
		return !channel.startsWith("FML") && !channel.equals("FORGE") && NetworkRegistry.INSTANCE.hasChannel(channel, Side.SERVER);
	}

	/**
	 * @return Null if it is broken
	 */
	public Packet getPacket(EntityPlayerMP player) {
		if (type == CUSTOM) {
			if (!isModChannel(channel)) {
				return null;
			}
			FMLProxyPacket packet = new FMLProxyPacket(data, channel);
			packet.setTarget(Side.SERVER);
			packet.setDispatcher(NetworkDispatcher.get(player.playerNetServerHandler.netManager));
			return packet;
		}
		Packet packet = switch (type) {
			case PLACE -> new C08PacketPlayerBlockPlacement();
			case USE_ENTITY -> new C02PacketUseEntity();
			case SWING -> new C0APacketAnimation();
			default -> null;
		};
		if (packet == null) {
			return null;
		}
		try {
			packet.readPacketData(new PacketBuffer(data));
		} catch (IOException | RuntimeException e) {
			return null;
		}
		return packet;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		offhand = buf.readBoolean();
		click = buf.readByte();
		firstCount = buf.readUnsignedByte();
		type = buf.readUnsignedByte();
		if (type == CUSTOM) {
			channel = ByteBufUtils.readUTF8String(buf);
		}
		data = buf.readBytes(buf.readableBytes());
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(offhand);
		buf.writeByte(click);
		buf.writeByte(firstCount);
		buf.writeByte(type);
		if (type == CUSTOM) {
			ByteBufUtils.writeUTF8String(buf, channel);
		}
		buf.writeBytes(data, data.readerIndex(), data.readableBytes());
	}
}
