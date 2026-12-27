package ganymedes01.etfuturum.client.gui.advancements;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds the place of every advancement in its tree, the same way as newer versions: the column is how far it is from the root, and the rows
 * are as close as they can be without crossing lines. The places that achievements have in 1.7.10 are not used.
 */
class AdvancementNode {

	final AdvancementWidget widget;
	private final List<AdvancementNode> children = new ArrayList<>();
	private AdvancementNode parent;
	private AdvancementNode previousSibling;
	private int childIndex = 1;
	private AdvancementNode ancestor = this;
	private AdvancementNode thread;
	private int column;
	private float row;
	private float modifier;
	private float change;
	private float shift;

	AdvancementNode(AdvancementWidget widget) {
		this.widget = widget;
	}

	void addChild(AdvancementNode child) {
		child.parent = this;
		child.previousSibling = children.isEmpty() ? null : children.get(children.size() - 1);
		children.add(child);
		child.childIndex = children.size();
	}

	List<AdvancementNode> getChildren() {
		return children;
	}

	/**
	 * Has to be called once on the root, when it has all its children.
	 *
	 * @return The first row that is free below the tree
	 */
	float place(float firstRow) {
		findRow();
		float min = addModifiers(0, 0, row);
		return finish(firstRow - min);
	}

	private void findRow() {
		if (children.isEmpty()) {
			row = previousSibling == null ? 0 : previousSibling.row + 1;
			return;
		}
		AdvancementNode defaultAncestor = children.get(0);
		for (AdvancementNode child : children) {
			child.findRow();
			defaultAncestor = child.moveAwayFromSiblings(defaultAncestor);
		}
		moveChildren();
		float middle = (children.get(0).row + children.get(children.size() - 1).row) / 2;
		if (previousSibling == null) {
			row = middle;
		} else {
			row = previousSibling.row + 1;
			modifier = row - middle;
		}
	}

	private float addModifiers(float sum, int column, float min) {
		row += sum;
		this.column = column;
		min = Math.min(min, row);
		for (AdvancementNode child : children) {
			min = child.addModifiers(sum + modifier, column + 1, min);
		}
		return min;
	}

	private float finish(float offset) {
		row += offset;
		widget.setPlace(column, row);
		float end = row + 1;
		for (AdvancementNode child : children) {
			end = Math.max(end, child.finish(offset));
		}
		return end;
	}

	private void moveChildren() {
		float totalShift = 0;
		float totalChange = 0;
		for (int i = children.size() - 1; i >= 0; i--) {
			AdvancementNode child = children.get(i);
			child.row += totalShift;
			child.modifier += totalShift;
			totalChange += child.change;
			totalShift += child.shift + totalChange;
		}
	}

	private AdvancementNode getFirst() {
		return thread != null || children.isEmpty() ? thread : children.get(0);
	}

	private AdvancementNode getLast() {
		return thread != null || children.isEmpty() ? thread : children.get(children.size() - 1);
	}

	private AdvancementNode moveAwayFromSiblings(AdvancementNode defaultAncestor) {
		if (previousSibling == null) {
			return defaultAncestor;
		}
		AdvancementNode innerRight = this;
		AdvancementNode outerRight = this;
		AdvancementNode innerLeft = previousSibling;
		AdvancementNode outerLeft = parent.children.get(0);
		float innerRightSum = modifier;
		float outerRightSum = modifier;
		float innerLeftSum = innerLeft.modifier;
		float outerLeftSum = outerLeft.modifier;
		while (innerLeft.getLast() != null && innerRight.getFirst() != null) {
			innerLeft = innerLeft.getLast();
			innerRight = innerRight.getFirst();
			outerLeft = outerLeft.getFirst();
			outerRight = outerRight.getLast();
			outerRight.ancestor = this;
			float distance = innerLeft.row + innerLeftSum - (innerRight.row + innerRightSum) + 1;
			if (distance > 0) {
				AdvancementNode subtree = parent.children.contains(innerLeft.ancestor) ? innerLeft.ancestor : defaultAncestor;
				subtree.moveSubtree(this, distance);
				innerRightSum += distance;
				outerRightSum += distance;
			}
			innerLeftSum += innerLeft.modifier;
			innerRightSum += innerRight.modifier;
			outerLeftSum += outerLeft.modifier;
			outerRightSum += outerRight.modifier;
		}
		if (innerLeft.getLast() != null && outerRight.getLast() == null) {
			outerRight.thread = innerLeft.getLast();
			outerRight.modifier += innerLeftSum - outerRightSum;
			return defaultAncestor;
		}
		if (innerRight.getFirst() != null && outerLeft.getFirst() == null) {
			outerLeft.thread = innerRight.getFirst();
			outerLeft.modifier += innerRightSum - outerLeftSum;
		}
		return this;
	}

	private void moveSubtree(AdvancementNode right, float distance) {
		float subtrees = right.childIndex - childIndex;
		if (subtrees != 0) {
			right.change -= distance / subtrees;
			change += distance / subtrees;
		}
		right.shift += distance;
		right.row += distance;
		right.modifier += distance;
	}
}
