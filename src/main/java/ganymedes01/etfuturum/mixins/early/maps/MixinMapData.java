package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.ducks.IExplorationMap;
import ganymedes01.etfuturum.world.map.MapMark;
import ganymedes01.etfuturum.world.map.MapTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps what exploration maps lead to and sends it to the players that have one.
 */
@Mixin(MapData.class)
public abstract class MixinMapData implements IExplorationMap {

	@Unique
	private static final String TARGETS = "etfuturum:targets";
	@Unique
	private static final int UPDATE_INTERVAL = 5;

	@Shadow
	public int xCenter;
	@Shadow
	public int zCenter;
	@Shadow
	public byte scale;
	@Shadow
	public List playersArrayList;
	@Shadow
	private Map playersHashMap;

	@Unique
	private final List<MapTarget> etfuturum$targets = new ArrayList<>();
	/** The x and the z of each target. */
	@Unique
	private final List<int[]> etfuturum$places = new ArrayList<>();
	/** Players that are too far away to be shown by this version, by name. */
	@Unique
	private final Map<String, MapMark> etfuturum$distantPlayers = new HashMap<>();
	/** What each of the MapInfo already got. */
	@Unique
	private final Map<Object, byte[]> etfuturum$sentMarks = new WeakHashMap<>();
	/** Of the client. */
	@Unique
	private List<MapMark> etfuturum$marks = new ArrayList<>();

	@Override
	public void etfuturum$addTarget(MapTarget target, int x, int z) {
		etfuturum$targets.add(target);
		etfuturum$places.add(new int[]{x, z});
	}

	@Override
	public void etfuturum$copyTargets(MapData from) {
		MixinMapData other = (MixinMapData) (Object) from;
		etfuturum$targets.addAll(other.etfuturum$targets);
		etfuturum$places.addAll(other.etfuturum$places);
	}

	@Override
	public List<MapMark> etfuturum$getMarks() {
		return etfuturum$marks;
	}

	@Inject(method = "readFromNBT", at = @At("RETURN"))
	private void readTargets(NBTTagCompound nbt, CallbackInfo ci) {
		etfuturum$targets.clear();
		etfuturum$places.clear();
		NBTTagList list = nbt.getTagList(TARGETS, 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound entry = list.getCompoundTagAt(i);
			MapTarget target = MapTarget.byName(entry.getString("Type"));
			if (target != null) {
				etfuturum$addTarget(target, entry.getInteger("X"), entry.getInteger("Z"));
			}
		}
	}

	@Inject(method = "writeToNBT", at = @At("RETURN"))
	private void writeTargets(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$targets.isEmpty()) {
			return;
		}
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < etfuturum$targets.size(); i++) {
			NBTTagCompound entry = new NBTTagCompound();
			entry.setString("Type", etfuturum$targets.get(i).name);
			entry.setInteger("X", etfuturum$places.get(i)[0]);
			entry.setInteger("Z", etfuturum$places.get(i)[1]);
			list.appendTag(entry);
		}
		nbt.setTag(TARGETS, list);
	}

	@Unique
	private float etfuturum$getOffset(double coordinate, int center) {
		return (float) (coordinate - center) / (1 << scale);
	}

	@Unique
	private MapMark etfuturum$createMark(MapTarget target, double x, double z, byte rotation) {
		return new MapMark(target, MapMark.getCoordinate(etfuturum$getOffset(x, xCenter)), MapMark.getCoordinate(etfuturum$getOffset(z, zCenter)), rotation);
	}

	@Inject(method = "func_82567_a", at = @At("HEAD"))
	private void forgetDistantPlayer(int type, World world, String name, double x, double z, double rotation, CallbackInfo ci) {
		etfuturum$distantPlayers.remove(name);
	}

	@Inject(method = "func_82567_a", at = @At(value = "INVOKE", target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
	private void keepDistantPlayer(int type, World world, String name, double x, double z, double rotation, CallbackInfo ci) {
		if (type == 0 && !etfuturum$targets.isEmpty()) {
			byte steps = (byte) ((rotation + (rotation < 0 ? -8 : 8)) * 16 / 360);
			etfuturum$distantPlayers.put(name, etfuturum$createMark(MapTarget.PLAYER_OFF_LIMITS, x, z, steps));
		}
	}

	@Inject(method = "getUpdatePacketData", at = @At("HEAD"), cancellable = true)
	private void sendMarks(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<byte[]> cir) {
		Object info = playersHashMap.get(player);
		if (info == null || etfuturum$targets.isEmpty()) {
			return;
		}
		byte[] sent = etfuturum$sentMarks.get(info);
		if (sent == null || player.ticksExisted % UPDATE_INTERVAL == 0) {
			byte[] marks = etfuturum$writeMarks();
			if (!Arrays.equals(marks, sent)) {
				etfuturum$sentMarks.put(info, marks);
				cir.setReturnValue(marks);
			}
		}
	}

	@Unique
	private byte[] etfuturum$writeMarks() {
		List<MapMark> marks = new ArrayList<>();
		for (Object info : playersArrayList) {
			MapMark mark = etfuturum$distantPlayers.get(((MapData.MapInfo) info).entityplayerObj.getCommandSenderName());
			if (mark != null) {
				marks.add(mark);
			}
		}
		for (int i = 0; i < etfuturum$targets.size(); i++) {
			marks.add(etfuturum$createMark(etfuturum$targets.get(i), etfuturum$places.get(i)[0], etfuturum$places.get(i)[1], MapMark.NOT_ROTATED));
		}
		byte[] data = new byte[1 + marks.size() * MapMark.BYTES];
		data[0] = MapMark.DATA_KIND;
		int index = 1;
		for (MapMark mark : marks) {
			data[index++] = (byte) mark.target().ordinal();
			data[index++] = mark.x();
			data[index++] = mark.z();
			data[index++] = mark.rotation();
		}
		return data;
	}
}
