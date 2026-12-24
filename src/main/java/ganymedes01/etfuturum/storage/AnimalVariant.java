package ganymedes01.etfuturum.storage;

import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

import java.util.Set;

/**
 * Which of its looks an animal of this version has. A look this version of the mod doesn't know is kept, and drawn like the normal one.
 */
public final class AnimalVariant implements IExtendedEntityProperties {

	/** The look that animals have which were in the world before there were others. */
	public static final String DEFAULT = "";
	public static final String WARM = "warm";
	public static final String COLD = "cold";

	public static final String ASHEN = "ashen";
	public static final String BLACK = "black";
	public static final String CHESTNUT = "chestnut";
	public static final String RUSTY = "rusty";
	public static final String SNOWY = "snowy";
	public static final String SPOTTED = "spotted";
	public static final String STRIPED = "striped";
	public static final String WOODS = "woods";
	/** The looks of wolves, except the normal one. */
	public static final Set<String> WOLVES = ImmutableSet.of(ASHEN, BLACK, CHESTNUT, RUSTY, SNOWY, SPOTTED, STRIPED, WOODS);

	private static final String PROPERTIES_NAME = Reference.MOD_ID + ":animal_variant";
	/** The same as in newer versions. */
	private static final String TAG_VARIANT = "variant";
	private static final String TAG_UUID = "UUIDMost";
	private static final String NAMESPACE = "minecraft:";

	private String name;

	private AnimalVariant() {
	}

	/** Only while the animal is constructed. */
	public static void register(Entity animal) {
		animal.registerExtendedProperties(PROPERTIES_NAME, new AnimalVariant());
	}

	/** @return null if the animal can't have one */
	public static AnimalVariant get(Entity animal) {
		return (AnimalVariant) animal.getExtendedProperties(PROPERTIES_NAME);
	}

	public String getName() {
		return name == null ? DEFAULT : name;
	}

	public void setName(String name) {
		this.name = name;
	}

	/** @return false for an animal that is new in the world */
	public boolean isChosen() {
		return name != null;
	}

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		if (!getName().equals(DEFAULT)) {
			compound.setString(TAG_VARIANT, name.indexOf(':') < 0 ? NAMESPACE + name : name);
		}
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		String saved = compound.getString(TAG_VARIANT);
		if (!saved.isEmpty()) {
			name = saved.startsWith(NAMESPACE) ? saved.substring(NAMESPACE.length()) : saved;
		} else if (compound.hasKey(TAG_UUID)) {
			//Not one that a command or a spawner makes
			name = DEFAULT;
		}
	}

	@Override
	public void init(Entity entity, World world) {
		// NO-OP
	}
}
