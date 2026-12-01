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
package oripa.graph;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * @author OUCHI Koji
 *
 */
class DirectedGraphTest {

    @Test
    void testTopologicalSort_ok() {
        var graph = new DirectedGraph(4);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(0, 3);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);

        var resultAndRemain = graph.topologicalSort();
        var result = resultAndRemain.v1();
        var remain = resultAndRemain.v2();

        assertEquals(4, result.size());
        assertEquals(0, remain.size());

        assertEquals(0, result.get(0));
        assertEquals(1, result.get(1));
        assertEquals(2, result.get(2));
        assertEquals(3, result.get(3));
    }

    @Test
    void testTopologicalSort_cycleExists() {
        var graph = new DirectedGraph(4);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(0, 3);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);

        graph.addEdge(3, 0);

        var resultAndRemain = graph.topologicalSort();
        var remain = resultAndRemain.v2();

        assertFalse(remain.isEmpty());
    }

    @Test
    void testFindSpanningTree() {
        var graph = new DirectedGraph(4);
        graph.addEdge(0, 1);
        graph.addEdge(0, 3);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 0);

        var spanning = graph.findSpanningTree(0);

        assertTrue(spanning.hasEdge(0, 3));
        assertTrue(spanning.hasEdge(0, 1));
        assertTrue(spanning.hasEdge(1, 2));

        assertFalse(spanning.hasEdge(2, 3));
        assertFalse(spanning.hasEdge(3, 0));

    }
}
