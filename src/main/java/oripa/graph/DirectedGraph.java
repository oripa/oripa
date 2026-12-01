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

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.util.Pair;

/**
 * @author OUCHI Koji
 *
 */
public class DirectedGraph {
    private static Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private class Vertex {
        private final Integer index;
        private final List<Integer> outNeighbors = new LinkedList<>();

        public Vertex(final int index) {
            this.index = index;
        }

        public void addOutNeighbor(final Integer to) {
            outNeighbors.add(to);
        }

        public void removeOutNeighbor(final Integer to) {
            outNeighbors.remove(to);
        }

        public boolean hasOutNeighbor(final Integer to) {
            return outNeighbors.contains(to);
        }

        public Integer index() {
            return index;
        }

        @Override
        public String toString() {
            return "(" + index + "," + outNeighbors + ")";
        }
    }

    private final List<Vertex> vertices;
    private final List<Integer> incomingCounts;

    public DirectedGraph(final int vertexCount) {
        vertices = new ArrayList<>();
        incomingCounts = new ArrayList<>();
        for (int i = 0; i < vertexCount; i++) {
            vertices.add(new Vertex(i));
            incomingCounts.add(0);
        }
    }

    private Vertex getVertex(final int index) {
        return vertices.get(index);
    }

    public void addEdge(final int from, final int to) {
        vertices.get(from).addOutNeighbor(to);
        incomingCounts.set(to, incomingCounts.get(to) + 1);
    }

    public void removeEdge(final int from, final int to) {
        vertices.get(from).removeOutNeighbor(to);
        incomingCounts.set(to, incomingCounts.get(to) - 1);
    }

    public boolean hasEdge(final int from, final int to) {
        return vertices.get(from).hasOutNeighbor(to);
    }

    public int countIncomingEdges(final int v) {
        return incomingCounts.get(v);
    }

    private int countIncomingEdges(final Vertex v) {
        return incomingCounts.get(v.index());
    }

    @Override
    public DirectedGraph clone() {
        var c = new DirectedGraph(vertices.size());

        for (var v : vertices) {
            for (var o : v.outNeighbors) {
                c.addEdge(v.index(), o);
            }
        }

        return c;
    }

    /**
     * Kahn's algorithm.
     *
     * @return < list of sorted vertices, list of vertices of cycles >
     */
    public Pair<List<Integer>, List<Integer>> topologicalSort() {
        var g = clone();

        var result = new LinkedList<Integer>();

        // vertices with no incoming edges.
        var sources = new LinkedList<Vertex>(g.vertices);

        sources.removeIf(v -> g.countIncomingEdges(v) > 0);

        while (!sources.isEmpty()) {
            // logger.atDebug().addKeyValue("sources", sources).log();

            var v = sources.removeLast();

            result.add(v.index());

            var iter = v.outNeighbors.iterator();
            while (iter.hasNext()) {
                var out = iter.next();
                iter.remove();
                g.removeEdge(v.index(), out);
                if (g.countIncomingEdges(out) == 0) {
                    sources.add(g.getVertex(out));
                }
            }
        }

        return new Pair<>(
                result.stream().toList(),
                g.vertices.stream().filter(v -> g.countIncomingEdges(v) > 0).map(Vertex::index).toList());
    }

    public DirectedGraph findSpanningTree() {
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            var spanning = findSpanningTree(i);
            if (spanning != null) {
                return spanning;
            }
        }
        return null;
    }

    public DirectedGraph findSpanningTree(final int root) {
        int n = vertices.size();
        var spanning = new DirectedGraph(n);

        var visitted = new boolean[n];
        var visitting = new LinkedList<Integer>();

        visitting.add(root);
        visitted[root] = true;
        int count = 0;

        while (!visitting.isEmpty()) {
            var v = visitting.removeLast();
            count++;

            for (var u : vertices.get(v).outNeighbors) {
                if (!visitted[u] && hasEdge(v, u)) {
                    visitted[u] = true;
                    visitting.add(u);
                    spanning.addEdge(v, u);
                }
            }
        }

        if (count < n) {
            return null;
        }

        return spanning;
    }

    @Override
    public String toString() {
        var builder = new StringBuilder();

        for (var v : vertices) {
            builder.append("[");
            builder.append(v.index());
            builder.append(":");
            builder.append(v.outNeighbors);
            builder.append("]");
        }

        return builder.toString();
    }
}
