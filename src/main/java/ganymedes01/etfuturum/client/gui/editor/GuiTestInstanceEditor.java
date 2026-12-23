package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import net.minecraft.client.resources.I18n;

public class GuiTestInstanceEditor extends GuiBlockEditor {

	private static final int NUMBER_LENGTH = 7;
	private static final int THIRD = 98;

	public GuiTestInstanceEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.test_instance_block.name");
	}

	@Override
	protected void addContent() {
		int left = getLeft();
		int right = left + HALF_WIDTH + 2;
		addTextField("test", left, 36, HALF_WIDTH * 2, StructureStorage.MAX_NAME_LENGTH, "test_instance_block.test_id");
		TileEntityTestInstance.Status status = TileEntityTestInstance.Status.VALUES[data.getByte("status") & 3];
		String error = data.getString("error_message");
		addLabel(left, 60, status == TileEntityTestInstance.Status.FAILED ? I18n.format("test_instance.description.failed", error) : I18n.format("test_instance_block.status." + status.name().toLowerCase()));
		addLabel(left, 78, I18n.format("test_instance_block.size"));
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			addTextField("size" + axes[i], left + i * 49, 88, 48, NUMBER_LENGTH, null);
		}
		addTextField("timeout", right, 88, HALF_WIDTH - 2, NUMBER_LENGTH, "test_instance_block.time_limit");
		addRotationButton(left, 118, HALF_WIDTH - 2, "test_instance_block.rotation");
		addOptionButton("ignore_entities", right, 118, HALF_WIDTH - 2, "test_instance_block.entities", "options.on", "options.off");
		addActionButton(left, 150, THIRD, "test_instance.action.reset", TileEntityTestInstance.RESET);
		addActionButton(left + THIRD + 3, 150, THIRD, "test_instance.action.run", TileEntityTestInstance.RUN);
		addActionButton(left + (THIRD + 3) * 2, 150, THIRD, "test_instance.action.save", TileEntityTestInstance.SAVE);
	}
}
