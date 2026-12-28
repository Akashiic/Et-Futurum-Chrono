package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.List;

/**
 * What is in it is always bright, see {@link ganymedes01.etfuturum.client.renderer.entity.GlowItemFrameRenderer}.
 */
public class EntityGlowItemFrame extends EntityItemFrame implements IEntityAdditionalSpawnData {

	private static final int FRAME_LIGHT = 5;
	private static final double BORDER = 0.05D;

	public EntityGlowItemFrame(World world) {
		super(world);
	}

	public EntityGlowItemFrame(World world, int x, int y, int z, int direction) {
		super(world, x, y, z, direction);
	}

	/**
	 * The box of item frames is inside out in vanilla, so they do not find each other.
	 */
	@Override
	@SuppressWarnings("unchecked")
	public boolean onValidSurface() {
		return super.onValidSurface() && (ConfigFunctions.enableModernItemFrames || ((List<Entity>) worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(BORDER, BORDER, BORDER)))
				.stream().noneMatch(other -> other instanceof EntityHanging && !other.isDead));
	}

	/**
	 * Drops the item in it, and the frame as well if it was broken.
	 */
	@Override
	public void func_146065_b(Entity breaker, boolean broken) {
		if (broken && !(breaker instanceof EntityPlayer player && player.capabilities.isCreativeMode)) {
			ItemFrames.drop(this, ModItems.GLOW_ITEM_FRAME.newItemStack());
		}
		super.func_146065_b(breaker, false);
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return getDisplayedItem() == null ? ModItems.GLOW_ITEM_FRAME.newItemStack() : super.getPickedResult(target);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks) {
		int light = super.getBrightnessForRender(partialTicks);
		return light & ~0xFFFF | Math.max(light & 0xFFFF, FRAME_LIGHT << 4);
	}

	/**
	 * It never moves, and this would make its box too large.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeInt(field_146063_b);
		buffer.writeInt(field_146064_c);
		buffer.writeInt(field_146062_d);
		buffer.writeByte(hangingDirection);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		field_146063_b = buffer.readInt();
		field_146064_c = buffer.readInt();
		field_146062_d = buffer.readInt();
		setDirection(buffer.readByte());
	}
}
