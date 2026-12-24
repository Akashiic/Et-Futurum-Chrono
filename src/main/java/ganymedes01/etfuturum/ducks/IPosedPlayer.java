package ganymedes01.etfuturum.ducks;

import ganymedes01.etfuturum.pose.PlayerPose;
import ganymedes01.etfuturum.pose.PoseState;

public interface IPosedPlayer {

	PoseState etfuturum$getPoseState();

	/**
	 * Only changes the size of the player, {@link ganymedes01.etfuturum.pose.PlayerPoses} does the rest.
	 */
	void etfuturum$resize(PlayerPose pose);
}
