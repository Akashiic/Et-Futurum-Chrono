package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.compat.CompatBackhand;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.entities.EntityCrossbowArrow;
import ganymedes01.etfuturum.entities.EntityCrossbowFirework;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Drawn by holding the use button, keeps the arrow until the next click. The arrow gets in when the button is released: a
 * change of the item while it is in use would stop the use on the client, which would then click again and shoot.
 */
public class ItemCrossbow extends BaseItem {

	private static final int DURABILITY = 465;
	private static final int USE_DURATION = 72000;
	private static final int CHARGE_TICKS = 25;
	private static final int QUICK_CHARGE_TICKS = 5;
	private static final float START_SOUND = 0.2F;
	private static final float MIDDLE_SOUND = 0.5F;
	private static final float HALF_DRAWN = 0.58F;
	private static final float ARROW_SPEED = 3.15F;
	private static final float FIREWORK_SPEED = 1.6F;
	private static final float SPREAD = 10;
	private static final String PROJECTILES = "ChargedProjectiles";
	/** On the arrows that Multishot adds. */
	private static final String EXTRA = "Extra";

	private static final int NO_AMMO = -1;
	private static final int OFFHAND = -2;

	@SideOnly(Side.CLIENT)
	private IIcon[] pulling;
	@SideOnly(Side.CLIENT)
	private IIcon withArrow;
	@SideOnly(Side.CLIENT)
	private IIcon withFirework;

	public ItemCrossbow() {
		super("crossbow");
		setMaxStackSize(1);
		setMaxDamage(DURABILITY);
		setFull3D();
	}

	private static int getLevel(Enchantment enchantment, ItemStack stack) {
		return enchantment == null ? 0 : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
	}

	public static int getChargeTicks(ItemStack stack) {
		return Math.max(1, CHARGE_TICKS - QUICK_CHARGE_TICKS * getLevel(ModEnchantments.quickCharge, stack));
	}

	private static NBTTagList getProjectiles(ItemStack stack) {
		return stack.hasTagCompound() ? stack.getTagCompound().getTagList(PROJECTILES, 10) : new NBTTagList();
	}

	public static boolean isCharged(ItemStack stack) {
		return getProjectiles(stack).tagCount() > 0;
	}

	private static boolean hasFirework(NBTTagList projectiles) {
		for (int i = 0; i < projectiles.tagCount(); i++) {
			ItemStack projectile = ItemStack.loadItemStackFromNBT(projectiles.getCompoundTagAt(i));
			if (projectile != null && projectile.getItem() == Items.fireworks) {
				return true;
			}
		}
		return false;
	}

	/**
	 * For mobs, which do not need any. What is already in it stays there, so they shoot the fireworks of a crossbow that someone else has loaded.
	 */
	public static void loadArrow(ItemStack crossbow) {
		if (!isCharged(crossbow)) {
			load(crossbow, new ItemStack(Items.arrow));
		}
	}

	public static void load(ItemStack crossbow, ItemStack ammo) {
		NBTTagList projectiles = new NBTTagList();
		int count = getLevel(ModEnchantments.multishot, crossbow) > 0 ? 3 : 1;
		for (int i = 0; i < count; i++) {
			ItemStack projectile = ammo.copy();
			projectile.stackSize = 1;
			NBTTagCompound nbt = projectile.writeToNBT(new NBTTagCompound());
			nbt.setBoolean(EXTRA, i > 0);
			projectiles.appendTag(nbt);
		}
		if (!crossbow.hasTagCompound()) {
			crossbow.setTagCompound(new NBTTagCompound());
		}
		crossbow.getTagCompound().setTag(PROJECTILES, projectiles);
	}

	private static boolean isArrow(ItemStack stack) {
		return stack != null && (stack.getItem() == Items.arrow || ModItems.TIPPED_ARROW.isEnabled() && stack.getItem() == ModItems.TIPPED_ARROW.get()
				|| ModItems.SPECTRAL_ARROW.isEnabled() && stack.getItem() == ModItems.SPECTRAL_ARROW.get());
	}

	private static boolean isFirework(ItemStack stack) {
		return stack != null && stack.getItem() == Items.fireworks;
	}

	/**
	 * What is in the offhand, fireworks right beside the crossbow in the hotbar, or the first arrows of the inventory.
	 */
	private static int findAmmo(EntityPlayer player) {
		if (ModsList.BACKHAND.isLoaded()) {
			ItemStack stack = CompatBackhand.getOffhandItem(player);
			if (isArrow(stack) || isFirework(stack)) {
				return OFFHAND;
			}
		}
		InventoryPlayer inventory = player.inventory;
		for (int slot = inventory.currentItem - 1; slot <= inventory.currentItem + 1; slot += 2) {
			if (slot >= 0 && slot < InventoryPlayer.getHotbarSize() && isFirework(inventory.mainInventory[slot])) {
				return slot;
			}
		}
		for (int slot = 0; slot < inventory.mainInventory.length; slot++) {
			if (isArrow(inventory.mainInventory[slot])) {
				return slot;
			}
		}
		return NO_AMMO;
	}

	private static ItemStack getAmmo(EntityPlayer player, int slot) {
		if (slot == NO_AMMO) {
			return player.capabilities.isCreativeMode ? new ItemStack(Items.arrow) : null;
		}
		return slot == OFFHAND ? CompatBackhand.getOffhandItem(player) : player.inventory.mainInventory[slot];
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (isCharged(stack)) {
			if (world.isRemote) {
				stack.getTagCompound().removeTag(PROJECTILES);
			} else {
				boolean firework = hasFirework(getProjectiles(stack));
				shoot(player, stack, player.getLook(1), firework ? FIREWORK_SPEED : ARROW_SPEED, 1);
			}
		} else if (getAmmo(player, findAmmo(player)) != null) {
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		}
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
		playChargeSounds(player, stack, USE_DURATION - remaining);
	}

	/**
	 * To be called in each tick of drawing it.
	 */
	public static void playChargeSounds(EntityLivingBase user, ItemStack stack, int ticks) {
		if (user.worldObj.isRemote) {
			return;
		}
		int chargeTicks = getChargeTicks(stack);
		int quickCharge = Math.min(3, getLevel(ModEnchantments.quickCharge, stack));
		if (ticks == MathHelper.ceiling_float_int(chargeTicks * START_SOUND)) {
			playSound(user, quickCharge == 0 ? "loading_start" : "quick_charge_" + quickCharge, 0.5F, 1);
		}
		if (quickCharge == 0 && ticks == MathHelper.ceiling_float_int(chargeTicks * MIDDLE_SOUND)) {
			playSound(user, "loading_middle", 0.5F, 1);
		}
		if (ticks == chargeTicks && !isCharged(stack)) {
			playSound(user, "loading_end", 1, 1 / (user.getRNG().nextFloat() * 0.5F + 1) + 0.2F);
		}
	}

	private static void playSound(Entity entity, String sound, float volume, float pitch) {
		entity.worldObj.playSoundAtEntity(entity, Reference.MCAssetVer + ":item.crossbow." + sound, volume, pitch);
	}

	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
		if (USE_DURATION - remaining < getChargeTicks(stack) || isCharged(stack)) {
			return;
		}
		int slot = findAmmo(player);
		ItemStack ammo = getAmmo(player, slot);
		if (ammo == null) {
			return;
		}
		load(stack, ammo);
		if (slot == NO_AMMO || player.capabilities.isCreativeMode) {
			return;
		}
		ammo.stackSize--;
		if (ammo.stackSize <= 0) {
			if (slot == OFFHAND) {
				CompatBackhand.setOffhandItem(player, null);
			} else {
				player.inventory.mainInventory[slot] = null;
			}
		}
	}

	/**
	 * Shoots what is loaded at a mob, a bit upwards to make up for the fall. Less precise on lower difficulties.
	 */
	public static void shootAt(EntityLiving shooter, ItemStack crossbow, EntityLivingBase target, float speed) {
		double x = target.posX - shooter.posX;
		double z = target.posZ - shooter.posZ;
		double start = shooter.posY + shooter.getEyeHeight() - (hasFirework(getProjectiles(crossbow)) ? 0.15D : 0.1D);
		double y = target.boundingBox.minY + target.height / 3 - start + MathHelper.sqrt_double(x * x + z * z) * 0.2D;
		shoot(shooter, crossbow, Vec3.createVectorHelper(x, y, z).normalize(), speed, 14 - shooter.worldObj.difficultySetting.getDifficultyId() * 4);
		if (crossbow.stackSize <= 0 && shooter.getHeldItem() == crossbow) {
			shooter.setCurrentItemOrArmor(0, null);
		}
	}

	private static void shoot(EntityLivingBase shooter, ItemStack crossbow, Vec3 direction, float speed, float inaccuracy) {
		NBTTagList projectiles = getProjectiles(crossbow);
		if (projectiles.tagCount() == 0) {
			return;
		}
		crossbow.getTagCompound().removeTag(PROJECTILES);
		Vec3 up = getUp(direction);
		for (int i = 0; i < projectiles.tagCount(); i++) {
			NBTTagCompound nbt = projectiles.getCompoundTagAt(i);
			ItemStack ammo = ItemStack.loadItemStackFromNBT(nbt);
			if (ammo == null) {
				continue;
			}
			float angle = (i + 1) / 2 * SPREAD * (i % 2 == 0 ? 1 : -1);
			shootProjectile(shooter, crossbow, ammo, nbt.getBoolean(EXTRA), rotate(direction, up, angle), speed, inaccuracy);
			float pitch = i == 0 ? 1 : 1 / (shooter.getRNG().nextFloat() * 0.5F + 1.8F) + (i % 2 == 1 ? 0.63F : 0.43F);
			playSound(shooter, "shoot", 1, pitch);
			crossbow.damageItem(isFirework(ammo) ? 3 : 1, shooter);
			if (crossbow.stackSize <= 0) {
				break;
			}
		}
	}

	private static void shootProjectile(EntityLivingBase shooter, ItemStack crossbow, ItemStack ammo, boolean extra, Vec3 direction, float speed, float inaccuracy) {
		World world = shooter.worldObj;
		if (isFirework(ammo)) {
			EntityCrossbowFirework firework = new EntityCrossbowFirework(world, ammo, shooter);
			firework.setHeading(direction, speed, inaccuracy);
			world.spawnEntityInWorld(firework);
			return;
		}
		EntityCrossbowArrow arrow = new EntityCrossbowArrow(world, shooter);
		arrow.setArrow(ammo);
		arrow.setThrowableHeading(direction.xCoord, direction.yCoord, direction.zCoord, speed, inaccuracy);
		arrow.setPiercing(getLevel(ModEnchantments.piercing, crossbow));
		if (shooter instanceof EntityPlayer player) {
			arrow.setIsCritical(true);
			if (extra || player.capabilities.isCreativeMode) {
				arrow.canBePickedUp = 2;
			}
		}
		world.spawnEntityInWorld(arrow);
	}

	/**
	 * The upwards direction of someone who looks along the given one.
	 */
	private static Vec3 getUp(Vec3 look) {
		double horizontal = Math.sqrt(look.xCoord * look.xCoord + look.zCoord * look.zCoord);
		if (horizontal < 1.0E-4D) {
			return Vec3.createVectorHelper(1, 0, 0);
		}
		return Vec3.createVectorHelper(-look.xCoord * look.yCoord / horizontal, horizontal, -look.zCoord * look.yCoord / horizontal);
	}

	/**
	 * Both must be of length 1 and at a right angle.
	 */
	private static Vec3 rotate(Vec3 vector, Vec3 axis, float degrees) {
		double cos = Math.cos(Math.toRadians(degrees));
		double sin = Math.sin(Math.toRadians(degrees));
		Vec3 side = axis.crossProduct(vector);
		return Vec3.createVectorHelper(vector.xCoord * cos + side.xCoord * sin, vector.yCoord * cos + side.yCoord * sin, vector.zCoord * cos + side.zCoord * sin);
	}

	@Override
	public int getItemEnchantability() {
		return 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		super.addInformation(stack, player, tooltip, advanced);
		NBTTagList projectiles = getProjectiles(stack);
		ItemStack projectile = projectiles.tagCount() == 0 ? null : ItemStack.loadItemStackFromNBT(projectiles.getCompoundTagAt(0));
		if (projectile == null) {
			return;
		}
		String count = projectiles.tagCount() > 1 ? projectiles.tagCount() + " x " : "";
		tooltip.add(StatCollector.translateToLocal("item.etfuturum.crossbow.projectile") + " " + count + "[" + projectile.getDisplayName() + "]");
		List<String> details = new ArrayList<>();
		projectile.getItem().addInformation(projectile, player, details, advanced);
		for (String detail : details) {
			tooltip.add("  " + EnumChatFormatting.GRAY + detail);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		itemIcon = register.registerIcon("crossbow_standby");
		pulling = new IIcon[3];
		for (int i = 0; i < pulling.length; i++) {
			pulling[i] = register.registerIcon("crossbow_pulling_" + i);
		}
		withArrow = register.registerIcon("crossbow_arrow");
		withFirework = register.registerIcon("crossbow_firework");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconIndex(ItemStack stack) {
		NBTTagList projectiles = getProjectiles(stack);
		if (projectiles.tagCount() == 0) {
			return itemIcon;
		}
		return hasFirework(projectiles) ? withFirework : withArrow;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass) {
		return getIconIndex(stack);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack using, int remaining) {
		if (using != stack || isCharged(stack)) {
			return getIconIndex(stack);
		}
		float charge = (float) (USE_DURATION - remaining) / getChargeTicks(stack);
		if (charge < 1) {
			return getPullingIcon(charge);
		}
		return isFirework(getAmmo(player, findAmmo(player))) ? withFirework : withArrow;
	}

	@SideOnly(Side.CLIENT)
	public IIcon getPullingIcon(float charge) {
		return pulling[charge >= 1 ? 2 : charge >= HALF_DRAWN ? 1 : 0];
	}
}
