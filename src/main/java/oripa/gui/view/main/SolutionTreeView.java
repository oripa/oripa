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
package oripa.gui.view.main;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * @author OUCHI Koji
 *
 * @param <T>
 */
public interface SolutionTreeView<T> {

    void setSolution(TreeNodeData<T> root, List<TreeNodeData<T>> items);

    void setItemDoubleClickListener(Consumer<TreeNodeData<T>> listener);

    void setNodeRemovedListener(Consumer<Integer> listener);

    void setNodeInsertedListener(BiConsumer<T, Integer> listener);

}