package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Golems go back to their village if they left it, and otherwise walk to its places and to villagers that feel unsafe once in a while.
 */
public class EntityAIStayInVillage extends EntityAIBase {

	private static final double SPEED = 0.6D;
	/** This version asks only every three ticks. */
	private static final int RETURN_RARITY = 3;
	private static final int STROLL_RARITY = 80;
	private static final int RANGE = 10;
	private static final int HEIGHT = 7;
	private static final int SECTION_RADIUS = 2;
	private static final int VILLAGER_RANGE = 32;
	private static final int SECTION_RANGE = 8;

	private final EntityCreature golem;
	private ChunkCoordinates target;

	public EntityAIStayInVillage(EntityCreature golem) {
		this.golem = golem;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		Random random = golem.getRNG();
		if (golem.riddenByEntity != null || random.nextInt(RETURN_RARITY) != 0) {
			return false;
		}
		ChunkCoordinates pos = Target.blockOf(golem);
		VillagePlaces places = VillagePlaces.get(golem.worldObj);
		target = null;
		if (!places.isVillage(pos.posX, pos.posY, pos.posZ)) {
			ChunkCoordinates section = places.findSectionCloserToVillage(pos.posX >> 4, pos.posY >> 4, pos.posZ >> 4, SECTION_RADIUS);
			target = section == null ? null : RandomPlaces.findTowards(golem, RANGE, HEIGHT, getMiddle(section));
		}
		if (target == null && random.nextInt(STROLL_RARITY / RETURN_RARITY) == 0) {
			ChunkCoordinates place = random.nextFloat() < 0.3F ? null : findPlaceToVisit(places, pos, random);
			target = place == null ? RandomPlaces.findOnLand(golem.worldObj, pos, random, RANGE, HEIGHT) : RandomPlaces.findTowards(golem, RANGE, HEIGHT, place);
		}
		return target != null;
	}

	private static ChunkCoordinates getMiddle(ChunkCoordinates section) {
		return new ChunkCoordinates((section.posX << 4) + 8, (section.posY << 4) + 8, (section.posZ << 4) + 8);
	}

	private ChunkCoordinates findPlaceToVisit(VillagePlaces places, ChunkCoordinates pos, Random random) {
		boolean isVillagerFirst = random.nextFloat() < 0.7F;
		ChunkCoordinates place = isVillagerFirst ? findVillager(random) : findPlace(places, pos, random);
		return place != null ? place : isVillagerFirst ? findPlace(places, pos, random) : findVillager(random);
	}

	private ChunkCoordinates findVillager(Random random) {
		World world = golem.worldObj;
		List<EntityVillager> villagers = new ArrayList<>();
		for (Object entity : world.getEntitiesWithinAABB(EntityVillager.class, golem.boundingBox.expand(VILLAGER_RANGE, VILLAGER_RANGE, VILLAGER_RANGE))) {
			VillagerMind mind = VillagerMind.get((EntityVillager) entity);
			if (mind != null && mind.wantsGolem(world.getTotalWorldTime())) {
				villagers.add((EntityVillager) entity);
			}
		}
		return villagers.isEmpty() ? null : Target.blockOf(villagers.get(random.nextInt(villagers.size())));
	}

	private static ChunkCoordinates findPlace(VillagePlaces places, ChunkCoordinates pos, Random random) {
		List<ChunkCoordinates> sections = new ArrayList<>();
		for (int x = -SECTION_RADIUS; x <= SECTION_RADIUS; x++) {
			for (int y = -SECTION_RADIUS; y <= SECTION_RADIUS; y++) {
				for (int z = -SECTION_RADIUS; z <= SECTION_RADIUS; z++) {
					if (places.getDistanceToVillage((pos.posX >> 4) + x, (pos.posY >> 4) + y, (pos.posZ >> 4) + z) == 0) {
						sections.add(new ChunkCoordinates((pos.posX >> 4) + x, (pos.posY >> 4) + y, (pos.posZ >> 4) + z));
					}
				}
			}
		}
		if (sections.isEmpty()) {
			return null;
		}
		ChunkCoordinates middle = getMiddle(sections.get(random.nextInt(sections.size())));
		List<ChunkCoordinates> used = places.getUsed(middle.posX, middle.posY, middle.posZ, SECTION_RANGE);
		return used.isEmpty() ? null : used.get(random.nextInt(used.size()));
	}

	@Override
	public void startExecuting() {
		golem.getNavigator().tryMoveToXYZ(target.posX + 0.5D, target.posY, target.posZ + 0.5D, SPEED);
	}

	@Override
	public boolean continueExecuting() {
		return !golem.getNavigator().noPath();
	}
}
