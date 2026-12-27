package ganymedes01.etfuturum.world.end.fight;

import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * What happens after four crystals were put on the podium.
 */
enum RespawnStage {

	START("start") {
		@Override
		void tick(WorldServer world, EndDragonFight fight, List<EntityPlacedEndCrystal> crystals, int time) {
			aim(crystals, SKY);
			fight.setStage(world, PREPARING_TO_SUMMON_PILLARS);
		}
	},
	PREPARING_TO_SUMMON_PILLARS("preparing_to_summon_pillars") {
		@Override
		void tick(WorldServer world, EndDragonFight fight, List<EntityPlacedEndCrystal> crystals, int time) {
			if (time >= 100) {
				fight.setStage(world, SUMMONING_PILLARS);
			} else if (time == 0 || time >= 50 && time <= 52 || time >= 95) {
				EndDragonFight.growl(world, SKY);
			}
		}
	},
	SUMMONING_PILLARS("summoning_pillars") {
		@Override
		void tick(WorldServer world, EndDragonFight fight, List<EntityPlacedEndCrystal> crystals, int time) {
			List<EndSpike> spikes = EndSpike.getAll(world);
			int index = time / TIME_PER_PILLAR;
			boolean isStart = time % TIME_PER_PILLAR == 0;
			if (index >= spikes.size()) {
				if (isStart) {
					fight.setStage(world, SUMMONING_DRAGON);
				}
				return;
			}
			EndSpike spike = spikes.get(index);
			if (isStart) {
				aim(crystals, new ChunkCoordinates(spike.x, spike.height + 1, spike.z));
			} else if (time % TIME_PER_PILLAR == TIME_PER_PILLAR - 1) {
				spike.rebuild(world, SKY);
			}
		}
	},
	SUMMONING_DRAGON("summoning_dragon") {
		@Override
		void tick(WorldServer world, EndDragonFight fight, List<EntityPlacedEndCrystal> crystals, int time) {
			if (time >= 100) {
				fight.finishRespawn(world);
				for (EntityPlacedEndCrystal crystal : crystals) {
					crystal.setBeamTarget(null);
					world.newExplosion(crystal, crystal.posX, crystal.posY, crystal.posZ, 6, false, false);
					crystal.setDead();
				}
			} else if (time == 0) {
				aim(crystals, SKY);
			} else if (time < 5 || time >= 80) {
				EndDragonFight.growl(world, SKY);
			}
		}
	};

	private static final ChunkCoordinates SKY = new ChunkCoordinates(0, EndDragonFight.DRAGON_Y, 0);
	private static final int TIME_PER_PILLAR = 40;

	/** The one that newer versions save. */
	final String id;

	RespawnStage(String id) {
		this.id = id;
	}

	abstract void tick(WorldServer world, EndDragonFight fight, List<EntityPlacedEndCrystal> crystals, int time);

	private static void aim(List<EntityPlacedEndCrystal> crystals, ChunkCoordinates target) {
		for (EntityPlacedEndCrystal crystal : crystals) {
			crystal.setBeamTarget(target);
		}
	}

	/**
	 * @return null if there is none with that ID
	 */
	static RespawnStage byId(String id) {
		for (RespawnStage stage : values()) {
			if (stage.id.equals(id)) {
				return stage;
			}
		}
		return null;
	}
}
