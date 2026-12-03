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
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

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
        private final Set<Integer> outNeighbors = new HashSet<>();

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
    private int edgeCount = 0;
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
        edgeCount++;
        incomingCounts.set(to, incomingCounts.get(to) + 1);
    }

    public void removeEdge(final int from, final int to) {
        vertices.get(from).removeOutNeighbor(to);
        edgeCount--;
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

    public int countEdges() {
        return edgeCount;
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

    public List<Integer> findSources() {
        return vertices.stream().filter(v -> countIncomingEdges(v) == 0).map(Vertex::index).toList();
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

    /**
     * Tries to find a directed acyclic graph with fewer removals of edges of
     * cycles. Note that minimization of the number of edge removals is NP-Hard.
     *
     * @param trialCount
     * @return
     */
    public DirectedGraph makeDAGRandomly(final int trialCount) {
        DirectedGraph graph = new DirectedGraph(vertices.size());

        for (int i = 0; i < trialCount; i++) {
            var dag = makeDAG(true);
            if (dag.countEdges() > graph.countEdges()) {
                graph = dag;
            }
        }

        logger.atDebug().addKeyValue("#edge", graph.countEdges()).log();
        return graph;
    }

    public DirectedGraph makeDAG() {
        var graph = makeDAG(false);

        logger.atDebug().addKeyValue("#edge", graph.countEdges()).log();
        return graph;
    }

    private DirectedGraph makeDAG(final boolean randomized) {
        var n = vertices.size();

        // 0 = unvisited, 1 = visiting (in active recursion stack), 2 = visited
        byte[] state = new byte[n];

        // vertices with no incoming edges.
        var sources = new ArrayList<Integer>(
                IntStream.range(0, n)
                        .filter(i -> countIncomingEdges(i) == 0).boxed().toList());

        if (sources.isEmpty()) {
            sources.add(randomized ? (int) (Math.random() * n) : 0);
        }

        var dag = new DirectedGraph(n);
        for (var i : sources) {
            makeDAG(i, state, dag, randomized);
        }
        return dag;
    }

    private void makeDAG(final int u, final byte[] state, final DirectedGraph dag, final boolean randomized) {
        state[u] = 1; // Mark as currently visiting

        var outNeighbors = new ArrayList<>(getVertex(u).outNeighbors);
        if (randomized) {
            Collections.shuffle(outNeighbors);
        }

        for (int v : outNeighbors) {
            if (state[v] == 1) {
                // Back edge detected: points to an ancestor in the current DFS
                // path
            } else {
                dag.addEdge(u, v);
                if (state[v] == 0) {
                    makeDAG(v, state, dag, randomized);
                }
            }
        }

        state[u] = 2; // Mark as completely visited
    }

    /**
     * Slow as O((V+E)^2) time but might result in better SVG output layering
     * than {@link #makeDAGRandomly(int)}. Need more quality evaluations.
     *
     * @return
     */
    public List<Integer> topologicalSortWithCycleCut() {
        return topologicalSortWithCycleCut(false);
    }

    public List<Integer> topologicalSortWithRandomCycleCut() {
        return topologicalSortWithCycleCut(true);
    }

    private List<Integer> topologicalSortWithCycleCut(final boolean randomized) {

        var resultAndRemain = topologicalSort();
        List<Integer> cycleVertices = resultAndRemain.v2();

        if (cycleVertices.isEmpty()) {
            return resultAndRemain.v1();
        }

        int n = vertices.size();
        var graph = new DirectedGraph(n);
        var onCycle = new boolean[n];
        cycleVertices.forEach(v -> onCycle[v] = true);

        var indices = new ArrayList<>(IntStream.range(0, n).boxed().toList());
        if (randomized) {
            Collections.shuffle(indices);
        } else {
            // heuristics to reduce edge removal
            indices.sort(Comparator.comparing((final Integer i) -> getVertex(i).outNeighbors.size()).reversed());
        }

        for (var i : indices) {
            var outNeighbors = new ArrayList<>(getVertex(i).outNeighbors);
            if (randomized) {
                Collections.shuffle(outNeighbors);
            }
            for (int j : outNeighbors) {
                graph.addEdge(i, j);

                if (onCycle[i] && onCycle[j]) {
                    var partialResultAndRemain = graph.topologicalSort();

                    if (!partialResultAndRemain.v2().isEmpty()) {
                        graph.removeEdge(i, j);
                    }
                }
            }
        }

        logger.atDebug().addKeyValue("#edge", graph.countEdges()).log();
        var result = graph.topologicalSort().v1();

        return result;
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
