package ganymedes01.etfuturum.mixins.early.scoreboard;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.HealthScoresMessage;
import net.minecraft.network.Packet;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ServerScoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ServerScoreboard.class)
public class MixinServerScoreboard {

	/**
	 * What is sent when an objective begins to be shown, or when someone joins.
	 */
	@ModifyReturnValue(method = "func_96550_d", at = @At("RETURN"))
	private List<Packet> sendKind(List<Packet> packets, ScoreObjective objective) {
		packets.add(EtFuturum.networkWrapper.getPacketFrom(new HealthScoresMessage(objective.getName(), objective.getCriteria() == IScoreObjectiveCriteria.health)));
		return packets;
	}
}
