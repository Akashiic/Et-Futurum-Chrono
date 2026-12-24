package ganymedes01.etfuturum.entities;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Whose skin a mannequin has. All parts can be missing.
 */
public final class MannequinProfile {

	public static final MannequinProfile NONE = new MannequinProfile();

	private static final Gson GSON = new Gson();
	private static final int COMPOUND = 10;
	private static final int MAX_NAME_LENGTH = 16;
	private static final int MAX_TEXTURES_LENGTH = 8192;
	private static final int MAX_PATH_LENGTH = 128;
	private static final Pattern PATH = Pattern.compile("([a-z0-9_.-]+:)?[a-z0-9/_.-]+");

	private String name;
	private String id;
	private String textures;
	private String signature;
	private String body;
	private String cape;
	private String elytra;
	private String model;

	private MannequinProfile() {
	}

	/**
	 * @param tag The name of a player, or a compound with the format of newer versions or the one that this version has for skulls
	 */
	public static MannequinProfile read(@Nullable NBTBase tag) {
		MannequinProfile profile = new MannequinProfile();
		if (tag instanceof NBTTagString string) {
			profile.name = checkName(string.func_150285_a_());
		} else if (tag instanceof NBTTagCompound nbt) {
			profile.name = checkName(nbt.getString(nbt.hasKey("name") ? "name" : "Name"));
			UUID uuid = NbtValues.getUuid(nbt.getTag(nbt.hasKey("id") ? "id" : "Id"));
			profile.id = uuid == null ? null : uuid.toString();
			profile.readTextures(nbt);
			profile.body = checkPath(nbt.getString("texture"));
			profile.cape = checkPath(nbt.getString("cape"));
			profile.elytra = checkPath(nbt.getString("elytra"));
			String model = nbt.getString("model");
			profile.model = model.equals("slim") || model.equals("wide") ? model : null;
		}
		return profile;
	}

	private void readTextures(NBTTagCompound nbt) {
		if (nbt.getTag("properties") instanceof NBTTagList properties && properties.func_150303_d() == COMPOUND) {
			for (int i = 0; i < properties.tagCount(); i++) {
				NBTTagCompound property = properties.getCompoundTagAt(i);
				if (property.getString("name").equals("textures")) {
					setTextures(property.getString("value"), property.getString("signature"));
				}
			}
		} else if (NbtValues.getCompound(nbt, "Properties").getTag("textures") instanceof NBTTagList list && list.func_150303_d() == COMPOUND) {
			NBTTagCompound property = list.getCompoundTagAt(0);
			setTextures(property.getString("Value"), property.getString("Signature"));
		}
	}

	private void setTextures(String value, String signature) {
		if (!value.isEmpty() && value.length() + signature.length() <= MAX_TEXTURES_LENGTH) {
			textures = value;
			this.signature = signature.isEmpty() ? null : signature;
		}
	}

	@Nullable
	private static String checkName(String name) {
		return name.isEmpty() || name.length() > MAX_NAME_LENGTH || name.chars().anyMatch(c -> c <= ' ' || c >= 127) ? null : name;
	}

	@Nullable
	private static String checkPath(String path) {
		return path.length() > MAX_PATH_LENGTH || path.contains("..") || !PATH.matcher(path).matches() ? null : path;
	}

	public NBTTagCompound write() {
		NBTTagCompound nbt = new NBTTagCompound();
		write(nbt, "name", name);
		if (id != null) {
			nbt.setTag("id", NbtValues.toTag(UUID.fromString(id)));
		}
		if (textures != null) {
			NBTTagCompound property = new NBTTagCompound();
			property.setString("name", "textures");
			property.setString("value", textures);
			write(property, "signature", signature);
			NBTTagList properties = new NBTTagList();
			properties.appendTag(property);
			nbt.setTag("properties", properties);
		}
		write(nbt, "texture", body);
		write(nbt, "cape", cape);
		write(nbt, "elytra", elytra);
		write(nbt, "model", model);
		return nbt;
	}

	private static void write(NBTTagCompound nbt, String key, @Nullable String value) {
		if (value != null) {
			nbt.setString(key, value);
		}
	}

	public String toJson() {
		return GSON.toJson(this);
	}

	public static MannequinProfile fromJson(String json) {
		try {
			MannequinProfile profile = GSON.fromJson(json, MannequinProfile.class);
			if (profile == null) {
				return NONE;
			}
			profile.getId();
			return profile;
		} catch (JsonParseException | IllegalArgumentException e) { //The second one is for the UUID
			return NONE;
		}
	}

	@Nullable
	public String getName() {
		return name;
	}

	@Nullable
	public UUID getId() {
		return id == null ? null : UUID.fromString(id);
	}

	/**
	 * @return Base64, what the session server sends
	 */
	@Nullable
	public String getTextures() {
		return textures;
	}

	/**
	 * @return A name like entity/player/wide/steve, below the folder of the textures
	 */
	@Nullable
	public String getBody() {
		return body;
	}

	@Nullable
	public String getCape() {
		return cape;
	}

	@Nullable
	public String getElytra() {
		return elytra;
	}

	@Nullable
	public Boolean isSlim() {
		return model == null ? null : model.equals("slim");
	}
}
