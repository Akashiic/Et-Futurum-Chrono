package ganymedes01.etfuturum.tileentities;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.api.mappings.RegistryMapping;
import ganymedes01.etfuturum.blocks.BlockBeeHive;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.compat.ExternalContent;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class TileEntityBeeHive extends TileEntity {
	private static final int MAX_HONEY = 5;
	private static final double ANGER_RANGE = 4;
	private static final int SMOKED_COOLDOWN = 400;
	private static final String[] FORGOTTEN_TAGS = {"Air", "DropChances", "Equipment", "CanPickUpLoot", "DeathTime", "FallDistance", "Fire", "HurtTime", "Motion", "OnGround", "PortalCooldown", "Pos",
			"Rotation", "CannotEnterHiveTicks", "TicksSincePollination", "CropsGrownSincePollination", "HivePos", "Riding", "Leash", "Leashed", "UUIDMost", "UUIDLeast"};

	private final List<TileEntityBeeHive.Bee> bees = Lists.newArrayList();
	private BlockPos flowerPos = null;
	private int honeyLevel = 0;

	public TileEntityBeeHive() {
		addSmokeBlock(ExternalContent.Blocks.CFB_CAMPFIRE.get());
		addSmokeBlock(ExternalContent.Blocks.CFB_SOUL_CAMPFIRE.get());
		addSmokeBlock(ExternalContent.Blocks.CFB_FOXFIRE_CAMPFIRE.get());
		addSmokeBlock(ExternalContent.Blocks.CFB_SHADOW_CAMPFIRE.get());

		addSmokeBlock(ExternalContent.Blocks.BAMBOO_CAMPFIRE.get());
		addSmokeBlock(ExternalContent.Blocks.ECRU_LEAVES_FIRE.get());
		addSmokeBlock(ExternalContent.Blocks.THAUMCRAFT_AIRY.get());
	}

	@Override
	public void markDirty() {
		if (getWorldObj() != null && !getWorldObj().isRemote && !hasNoBees() && isNearFire()) {
			angerBees(null, State.EMERGENCY);
		}
		super.markDirty();
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}

	public boolean isNearFire() {
		if (this.getWorldObj() != null) {
			for (BlockPos blockpos : BlockPos.iterate(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 1, yCoord + 1, zCoord + 1)) {
				if (blockpos.getBlock(getWorldObj()).getMaterial() == Material.fire) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Should be greater than 1.
	 */
	public int maxHiveSize() {
		return 3;
	}

	public boolean hasNoBees() {
		return this.bees.isEmpty();
	}

	public boolean isFullOfBees() {
		return getBeeCount() == maxHiveSize();
	}

	/**
	 * Lets the bees out. The ones that come out near the player attack them, or stay out for a while if there is smoke below the hive.
	 */
	public void angerBees(EntityPlayer player, State state) {
		List<EntityBee> released = tryReleaseBees(state);
		if (player == null || released.isEmpty()) {
			return;
		}
		boolean smoked = isSmoked();
		for (EntityBee bee : released) {
			if (bee.getDistanceSq(player.posX, player.boundingBox.minY, player.posZ) <= ANGER_RANGE * ANGER_RANGE) {
				if (smoked) {
					bee.setStayOutOfHiveCountdown(SMOKED_COOLDOWN);
				} else {
					bee.setAttackTarget(player);
				}
			}
		}
	}

	private List<EntityBee> tryReleaseBees(State state) {
		List<EntityBee> released = Lists.newArrayList();
		if (getWorldObj().isRemote) {
			return released;
		}
		bees.removeIf(bee -> releaseBee(bee, released, state));
		if (!released.isEmpty()) {
			super.markDirty();
		}
		return released;
	}

	public void tryEnterHive(Entity p_226961_1_, boolean p_226961_2_) {
		this.tryEnterHive(p_226961_1_, p_226961_2_, 0);
	}

	public int getBeeCount() {
		return bees.size();
	}

	public int getHoneyLevel() {
		return honeyLevel;
	}

	public boolean isSmoked() {
		return isLitCampfireBelow(getWorldObj(), xCoord, yCoord, zCoord, 5);
	}

	public static boolean isLitCampfireBelow(World world, int x, int y, int z, int spacing) {
		if (BlockCampfire.isSmokeyPos(world, x, y, z)) {
			return true;
		}
		boolean isAnyFireEnough = TEMPORARY_FIRES_LIST.isEmpty() && !ModBlocks.CAMPFIRE.isEnabled();
		for (int i = 1; i <= spacing; i++) {
			Block block = world.getBlock(x, y - i, z);
			if (block.isOpaqueCube()) break;
			int meta = world.getBlockMetadata(x, y - i, z);
			if (isAnyFireEnough && block.getMaterial() == Material.fire || TEMPORARY_FIRES_LIST.contains(RegistryMapping.getKeyFor(block, meta))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Will be replaced when HogUtils exists and has tags. Has an adder func so people can add fires, will redirect to using the tag when HogUtils gets them.
	 * Don't reflect into this directly, please use the adder. This set will be removed in a future version.
	 */
	private static final Set<RegistryMapping<Block>> TEMPORARY_FIRES_LIST = Sets.newHashSet();

	public static void addSmokeBlock(Block block) {
		addSmokeBlock(block, OreDictionary.WILDCARD_VALUE);
	}

	public static void addSmokeBlock(Block block, int meta) {
		if(ModRecipes.validateItems(block)) {
			TEMPORARY_FIRES_LIST.add(new RegistryMapping<>(block, meta));
		}
	}

	public void tryEnterHive(Entity p_226962_1_, boolean p_226962_2_, int p_226962_3_) {
		if (getBeeCount() < maxHiveSize() && p_226962_1_ instanceof EntityBee) {
			p_226962_1_.mountEntity(null);
			if (p_226962_1_.riddenByEntity != null) {
				p_226962_1_.riddenByEntity.mountEntity(null);
			}
			((EntityBee) p_226962_1_).clearLeashed(true, true);
			NBTTagCompound compoundnbt = new NBTTagCompound();
			p_226962_1_.writeToNBT(compoundnbt);
			for (String tag : FORGOTTEN_TAGS) {
				compoundnbt.removeTag(tag);
			}
			//writeToNBT doesn't save the entity ID in its own NBT, it's probably saved somewhere else. So we manually add it to the tags for the beehive
			compoundnbt.setString("id", (String) EntityList.classToStringMapping.get(p_226962_1_.getClass()));
			this.bees.add(new TileEntityBeeHive.Bee(compoundnbt, p_226962_3_, p_226962_2_ ? 2400 : 600));
			if (this.getWorldObj() != null) {
				EntityBee beeentity = (EntityBee) p_226962_1_;
				if (beeentity.hasFlower() && (!this.hasFlowerPos() || this.getWorldObj().rand.nextBoolean())) {
					this.flowerPos = beeentity.getFlowerPos();
				}
				beeentity.ticksExisted = 0;
				//We want to make sure the entity is spawned, before playing the noise. This is because hives can generate naturally or with saplings.
				//Natural generation uses a dummy entity to generate bee data for the hive and then calls this function to add them, but doesn't actually spawn them.
				//We don't want trees to make a loud bee pop, and since "fake" bees never spawn addedToChunk will be false for them, so that's why we do this.
				if (beeentity.addedToChunk) {
					this.getWorldObj().playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5,
							Reference.MCAssetVer + ":block.beehive.enter", 1.0F, 1.0F);
				}
			}

			p_226962_1_.setDead();
			if (getWorldObj() != null) {
				super.markDirty();
			}
		}
	}

	private boolean releaseBee(Bee data, List<EntityBee> released, State state) {
		World world = getWorldObj();
		if (state != State.EMERGENCY && (!world.isDaytime() || world.isRaining())) {
			return false;
		}
		EnumFacing direction = EnumFacing.getFront(world.getBlockMetadata(xCoord, yCoord, zCoord) % 6);
		int frontX = xCoord + direction.getFrontOffsetX();
		int frontZ = zCoord + direction.getFrontOffsetZ();
		boolean blocked = world.getBlock(frontX, yCoord, frontZ).getCollisionBoundingBoxFromPool(world, frontX, yCoord, frontZ) != null;
		if (blocked && state != State.EMERGENCY) {
			return false;
		}
		if (!(EntityList.createEntityFromNBT(data.getReleaseData(), world) instanceof EntityBee bee)) {
			return true;
		}
		double distance = blocked ? 0 : 0.55D + bee.width / 2;
		bee.setLocationAndAngles(xCoord + 0.5D + distance * direction.getFrontOffsetX(), yCoord + 0.5D - bee.height / 2, zCoord + 0.5D + distance * direction.getFrontOffsetZ(), bee.rotationYaw, bee.rotationPitch);
		bee.setHivePos(new BlockPos(xCoord, yCoord, zCoord));
		if (hasFlowerPos() && !bee.hasFlower() && world.rand.nextFloat() < 0.9F) {
			bee.setFlowerPos(flowerPos);
		}
		if (state == State.HONEY_DELIVERED) {
			bee.onHoneyDelivered();
			if (getHoneyLevel() < MAX_HONEY && world.getBlock(xCoord, yCoord, zCoord) instanceof BlockBeeHive) {
				setHoneyLevel(getHoneyLevel() + (world.rand.nextInt(100) == 0 ? 2 : 1));
				BlockBeeHive.updateHiveState(world, xCoord, yCoord, zCoord, getHoneyLevel() == MAX_HONEY);
			}
		}
		if (released != null) {
			released.add(bee);
		}
		world.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.beehive.exit", 1, 1);
		world.spawnEntityInWorld(bee);
		return true;
	}

	private boolean hasFlowerPos() {
		return this.flowerPos != null;
	}

	private void tickBees() {
		boolean changed = false;
		for (Iterator<Bee> iterator = bees.iterator(); iterator.hasNext(); ) {
			Bee bee = iterator.next();
			if (bee.ticksInHive++ > bee.minOccupationTicks && releaseBee(bee, null, bee.entityData.getBoolean("HasNectar") ? State.HONEY_DELIVERED : State.BEE_RELEASED)) {
				iterator.remove();
				changed = true;
			}
		}
		if (changed) {
			markDirty();
		}
	}

	@Override
	public void updateEntity() {
		if (!this.getWorldObj().isRemote) {
			this.tickBees();
			if (getBeeCount() > 0 && this.getWorldObj().rand.nextDouble() < 0.005D) {
				this.getWorldObj().playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5,
						Reference.MCAssetVer + ":block.beehive.work", 1.0F, 1.0F);
			}
		}
		super.updateEntity();
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		this.bees.clear();
		NBTTagList listnbt = compound.getTagList("Bees", 10);

		for (int i = 0; i < listnbt.tagCount(); ++i) {
			NBTTagCompound compoundnbt = listnbt.getCompoundTagAt(i);
			TileEntityBeeHive.Bee beehivetileentity$bee = new TileEntityBeeHive.Bee(compoundnbt.getCompoundTag("EntityData"), compoundnbt.getInteger("TicksInHive"), compoundnbt.getInteger("MinOccupationTicks"));
			this.bees.add(beehivetileentity$bee);
		}

		this.flowerPos = null;
		if (compound.hasKey("FlowerPos")) {
			this.flowerPos = BlockPos.readFromNBT(compound.getCompoundTag("FlowerPos"));
		}
		if (compound.hasKey("honeyLevel")) {
			setHoneyLevel(MathHelper.clamp_int(compound.getInteger("honeyLevel"), 0, 5));
		}
		super.readFromNBT(compound);
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setTag("Bees", this.getBees());
		if (this.hasFlowerPos()) {
			compound.setTag("FlowerPos", BlockPos.writeToNBT(this.flowerPos));
		}
		if (getHoneyLevel() > 0) {
			compound.setInteger("honeyLevel", honeyLevel);
		}
		super.writeToNBT(compound);
	}

	public void destroyAllBees() {
		bees.clear();
	}

	public NBTTagList getBees() {
		NBTTagList listnbt = new NBTTagList();

		for (TileEntityBeeHive.Bee beehivetileentity$bee : this.bees) {
			removeUniqueId(beehivetileentity$bee.entityData, "UUID");
			NBTTagCompound compoundnbt = new NBTTagCompound();
			compoundnbt.setTag("EntityData", beehivetileentity$bee.entityData);
			compoundnbt.setInteger("TicksInHive", beehivetileentity$bee.ticksInHive);
			compoundnbt.setInteger("MinOccupationTicks", beehivetileentity$bee.minOccupationTicks);
			listnbt.appendTag(compoundnbt);
		}

		return listnbt;
	}

	private static void removeUniqueId(NBTTagCompound nbt, String key) {
		nbt.removeTag(key + "Most");
		nbt.removeTag(key + "Least");
	}

	public void setHoneyLevel(int level) {
		honeyLevel = MathHelper.clamp_int(level, 0, 5);
	}

	static class Bee {
		private final NBTTagCompound entityData;
		private int ticksInHive;
		private final int minOccupationTicks;

		private Bee(NBTTagCompound nbt, int ticksinhive, int minoccupationticks) {
			removeUniqueId(nbt, "UUID");
			this.entityData = nbt;
			this.ticksInHive = ticksinhive;
			this.minOccupationTicks = minoccupationticks;
		}

		/**
		 * Time goes on for a bee in the hive.
		 */
		private NBTTagCompound getReleaseData() {
			NBTTagCompound nbt = (NBTTagCompound) entityData.copy();
			for (String tag : FORGOTTEN_TAGS) {
				nbt.removeTag(tag);
			}
			int age = nbt.getInteger("Age");
			nbt.setInteger("Age", age < 0 ? Math.min(0, age + ticksInHive) : Math.max(0, age - ticksInHive));
			nbt.setInteger("InLove", Math.max(0, nbt.getInteger("InLove") - ticksInHive));
			return nbt;
		}
	}

	public enum State {
		HONEY_DELIVERED,
		BEE_RELEASED,
		EMERGENCY
	}
}
