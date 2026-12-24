package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import ganymedes01.etfuturum.core.utils.helpers.SyncedItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Shows an item, in the way it is held, worn, lies on the ground and so on:
 * <pre>
 * /summon etfuturum.item_display ~ ~ ~ {item:{id:"minecraft:diamond_sword",Damage:0,tag:{ench:[{id:16,lvl:1}]}},item_display:"ground"}
 * </pre>
 * The id can also be a number, Damage and tag can be left out. {@link EntityDisplay} has the other options.
 */
public class EntityItemDisplay extends EntityDisplay {

	public enum Context {
		NONE, THIRDPERSON_LEFTHAND, THIRDPERSON_RIGHTHAND, FIRSTPERSON_LEFTHAND, FIRSTPERSON_RIGHTHAND, HEAD, GUI, GROUND, FIXED, ON_SHELF;

		private static final Context[] VALUES = values();
	}

	private ItemStack item;
	private Context context = Context.NONE;

	public EntityItemDisplay(World world) {
		super(world);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObjectByDataType(WATCHER_CONTENT, 5);
		dataWatcher.addObject(WATCHER_CONTENT_OPTIONS, (byte) 0);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setItem(nbt.hasKey("item", 10) ? NbtValues.getItem(nbt.getCompoundTag("item")) : null);
		context = readEnum(nbt, "item_display", Context.VALUES, Context.NONE);
		dataWatcher.updateObject(WATCHER_CONTENT_OPTIONS, (byte) context.ordinal());
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (item != null) {
			nbt.setTag("item", item.writeToNBT(new NBTTagCompound()));
		}
		nbt.setString("item_display", getName(context));
	}

	public void setItem(@Nullable ItemStack item) {
		this.item = item;
		dataWatcher.updateObject(WATCHER_CONTENT, SyncedItem.forClients(item));
	}

	@Override
	protected void receiveContent(Object content, Object options) {
		item = (ItemStack) content;
		context = Context.VALUES[MathHelper.clamp_int((Byte) options, 0, Context.VALUES.length - 1)];
	}

	@Nullable
	public ItemStack getItem() {
		return item;
	}

	public Context getContext() {
		return context;
	}
}
