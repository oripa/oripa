/**
 * ORIPA - Origami Pattern Editor
 * Copyright (C) 2013-     ORIPA OSS Project  https://github.com/oripa/oripa
 * Copyright (C) 2005-2009 Jun Mitani         http://mitani.cs.tsukuba.ac.jp/

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package oripa.swing.view.main;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.DropMode;
import javax.swing.JComponent;
import javax.swing.JTree;
import javax.swing.TransferHandler;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.swing.view.util.KeyBinding;

/**
 * @author OUCHI Koji
 *
 */
public class SolutionTree<T> extends JTree implements TreeModelListener {

    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final long serialVersionUID = 1L;

    private Consumer<T> itemDoubleClickListener;
    private Consumer<Integer> nodeRemovedListener;
    private BiConsumer<T, Integer> nodeInsertedListener;

    public static class TreeNodeData<T> {
        private String name;
        private String filePath;
        private final T item;

        public TreeNodeData(final String name, final String filePath, final T item) {
            this.name = name;
            this.filePath = filePath;
            this.item = item;
        }

        public String name() {
            return name;
        }

        public void setName(final String name) {
            this.name = name;
        }

        public String filePath() {
            return filePath;
        }

        public void setFilePath(final String filePath) {
            this.filePath = filePath;
        }

        public T item() {
            return item;
        }

        @Override
        public final String toString() {
            return name;
        }
    }

    // from https://stackoverflow.com/a/67962434
    private class TreeTransferHandler extends TransferHandler {

        private static final long serialVersionUID = 1L;

        DataFlavor nodesFlavor;
        DataFlavor[] flavors = new DataFlavor[1];
        DefaultMutableTreeNode[] nodesToRemove;

        public TreeTransferHandler() {
            try {
                String mimeType = DataFlavor.javaJVMLocalObjectMimeType +
                        ";class=\"" +
                        javax.swing.tree.DefaultMutableTreeNode[].class.getName() +
                        "\"";
                nodesFlavor = new DataFlavor(mimeType);
                flavors[0] = nodesFlavor;
            } catch (ClassNotFoundException e) {
                System.out.println("ClassNotFound: " + e.getMessage());
            }
        }

        @Override
        public boolean canImport(final TransferHandler.TransferSupport support) {
            if (!support.isDrop()) {
                return false;
            }
            support.setShowDropLocation(true);
            if (!support.isDataFlavorSupported(nodesFlavor)) {
                return false;
            }
            // Do not allow a drop on the drag source selections.
            JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
            JTree tree = (JTree) support.getComponent();
            int dropRow = tree.getRowForPath(dl.getPath());
            int[] selRows = tree.getSelectionRows();
            for (int i = 0; i < selRows.length; i++) {
                if (selRows[i] == dropRow) {
                    return false;
                }
                DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) tree.getPathForRow(selRows[i])
                        .getLastPathComponent();
                for (TreeNode offspring : Collections.list(treeNode.depthFirstEnumeration())) {
                    if (tree.getRowForPath(new TreePath(((DefaultMutableTreeNode) offspring).getPath())) == dropRow) {
                        return false;
                    }
                }
            }
            return true;
        }

        @Override
        protected Transferable createTransferable(final JComponent c) {
            JTree tree = (JTree) c;
            TreePath[] paths = tree.getSelectionPaths();
            if (paths == null) {
                return null;
            }
            // Make up a node array of copies for transfer and
            // another for/of the nodes that will be removed in
            // exportDone after a successful drop.
            List<DefaultMutableTreeNode> copies = new ArrayList<DefaultMutableTreeNode>();
            List<DefaultMutableTreeNode> toRemove = new ArrayList<DefaultMutableTreeNode>();
            DefaultMutableTreeNode firstNode = (DefaultMutableTreeNode) paths[0].getLastPathComponent();
            HashSet<TreeNode> doneItems = new LinkedHashSet<>(paths.length);
            DefaultMutableTreeNode copy = copy(firstNode, doneItems, tree);
            copies.add(copy);
            toRemove.add(firstNode);
            for (int i = 1; i < paths.length; i++) {
                DefaultMutableTreeNode next = (DefaultMutableTreeNode) paths[i].getLastPathComponent();
                if (doneItems.contains(next)) {
                    continue;
                }
                // Do not allow higher level nodes to be added to list.
                if (next.getLevel() < firstNode.getLevel()) {
                    break;
                } else if (next.getLevel() > firstNode.getLevel()) { // child
                                                                     // node
                    copy.add(copy(next, doneItems, tree));
                    // node already contains child
                } else { // sibling
                    copies.add(copy(next, doneItems, tree));
                    toRemove.add(next);
                }
                doneItems.add(next);
            }
            DefaultMutableTreeNode[] nodes = copies.toArray(new DefaultMutableTreeNode[copies.size()]);
            nodesToRemove = toRemove.toArray(new DefaultMutableTreeNode[toRemove.size()]);
            return new NodesTransferable(nodes);
        }

        private DefaultMutableTreeNode copy(final DefaultMutableTreeNode node, final HashSet<TreeNode> doneItems,
                final JTree tree) {
            // bug fixed
            DefaultMutableTreeNode copy = new DefaultMutableTreeNode(node.getUserObject());
            doneItems.add(node);
            for (int i = 0; i < node.getChildCount(); i++) {
                copy.add(copy((DefaultMutableTreeNode) node.getChildAt(i), doneItems, tree));
            }
            int row = tree.getRowForPath(new TreePath(copy.getPath()));
            tree.expandRow(row);
            return copy;
        }

        @Override
        protected void exportDone(final JComponent source, final Transferable data, final int action) {
            if ((action & MOVE) == MOVE) {
                JTree tree = (JTree) source;
                DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
                // Remove nodes saved in nodesToRemove in createTransferable.
                for (int i = 0; i < nodesToRemove.length; i++) {
                    model.removeNodeFromParent(nodesToRemove[i]);
                }
            }
        }

        @Override
        public int getSourceActions(final JComponent c) {
            return COPY_OR_MOVE;
        }

        @Override
        public boolean importData(final TransferHandler.TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            // Extract transfer data.
            DefaultMutableTreeNode[] nodes = null;
            try {
                Transferable t = support.getTransferable();
                nodes = (DefaultMutableTreeNode[]) t.getTransferData(nodesFlavor);
            } catch (UnsupportedFlavorException ufe) {
                System.out.println("UnsupportedFlavor: " + ufe.getMessage());
            } catch (java.io.IOException ioe) {
                System.out.println("I/O error: " + ioe.getMessage());
            }
            // Get drop location info.
            JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
            int childIndex = dl.getChildIndex();
            TreePath dest = dl.getPath();
            DefaultMutableTreeNode parent = (DefaultMutableTreeNode) dest.getLastPathComponent();
            JTree tree = (JTree) support.getComponent();
            DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
            // Configure for drop mode.
            int index = childIndex; // DropMode.INSERT
            if (childIndex == -1) { // DropMode.ON
                index = parent.getChildCount();
            }
            // Add data to model.
            for (int i = 0; i < nodes.length; i++) {
                model.insertNodeInto(nodes[i], parent, index++);
            }
            return true;
        }

        @Override
        public String toString() {
            return getClass().getName();
        }

        public class NodesTransferable implements Transferable {
            DefaultMutableTreeNode[] nodes;

            public NodesTransferable(final DefaultMutableTreeNode[] nodes) {
                this.nodes = nodes;
            }

            @Override
            public Object getTransferData(final DataFlavor flavor)
                    throws UnsupportedFlavorException {
                if (!isDataFlavorSupported(flavor)) {
                    throw new UnsupportedFlavorException(flavor);
                }
                return nodes;
            }

            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return flavors;
            }

            @Override
            public boolean isDataFlavorSupported(final DataFlavor flavor) {
                return nodesFlavor.equals(flavor);
            }
        }
    }

    public SolutionTree() {
        super();

        // clear model.
        setModel(null);

        setDragEnabled(true);
        setDropMode(DropMode.INSERT);

        var transferHandler = new TreeTransferHandler();

        setTransferHandler(transferHandler);

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(final MouseEvent e) {
                TreePath path = getPathForLocation(e.getX(), e.getY());
                if (path == null) {
                    return;
                }
                if (e.getClickCount() == 2) {
                    logger.atDebug().log("double click on tree.");
                    var node = (DefaultMutableTreeNode) path.getLastPathComponent();

                    @SuppressWarnings("unchecked")
                    var data = (TreeNodeData<T>) node.getUserObject();
                    var item = data.item();
                    if (item != null) {
                        logger.atDebug().log("firing double click event.");
                        itemDoubleClickListener.accept(item);
                    }
                }
            }
        });
    }

    public void removeConflictingKeyBindings(final KeyBinding keyBinding) {
        var usedStrokes = keyBinding.getUsedStrokes();
        for (var stroke : usedStrokes) {
            getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).remove(stroke);
        }
    }

    @Override
    public void treeStructureChanged(final TreeModelEvent e) {
    }

    @Override
    public void treeNodesRemoved(final TreeModelEvent e) {

        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) (e.getTreePath().getLastPathComponent());
        if (parentNode.isRoot()) {
            for (int index : e.getChildIndices()) {

                logger.atDebug().log("remove child index:{}", index);

                nodeRemovedListener.accept(index);
            }
        }
    }

    @Override
    public void treeNodesInserted(final TreeModelEvent e) {
        var parentNode = (DefaultMutableTreeNode) (e.getTreePath().getLastPathComponent());

        if (parentNode.isRoot()) {
            logger.atTrace().log("parent is root.");

            for (int index : e.getChildIndices()) {
                logger.atTrace().log("child index:{}", index);
                var node = (DefaultMutableTreeNode) (parentNode.getChildAt(index));

                if (node.getUserObject() instanceof TreeNodeData data) {
                    logger.atTrace().log("insert:{}", data);
                    @SuppressWarnings("unchecked")
                    var item = (T) data.item();
                    nodeInsertedListener.accept(item, index);
                }
            }
        }
    }

    @Override
    public void treeNodesChanged(final TreeModelEvent e) {

    }

    public void setSolution(final TreeNodeData<T> root, final List<TreeNodeData<T>> items) {
        var solutionNode = new DefaultMutableTreeNode(root);

        for (var item : items) {
            solutionNode.add(new DefaultMutableTreeNode(item));
        }

        setModel(new DefaultTreeModel(solutionNode));
        getModel().addTreeModelListener(this);
    }

    public void setItemDoubleClickListener(final Consumer<T> listener) {
        itemDoubleClickListener = listener;
    }

    public void setNodeRemovedListener(final Consumer<Integer> listener) {
        nodeRemovedListener = listener;
    }

    public void setNodeInsertedListener(final BiConsumer<T, Integer> listener) {
        nodeInsertedListener = listener;
    }
}
