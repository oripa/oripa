/**
 * ORIPA - Origami Pattern Editor
 * Copyright (C) 2005-2009 Jun Mitani http://mitani.cs.tsukuba.ac.jp/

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

package oripa.persistence.entity.exporter;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.domain.fold.halfedge.OriFace;
import oripa.domain.fold.origeom.OverlapRelation;
import oripa.graph.DirectedGraph;

public class FaceSorter {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final List<OriFace> faces;
    private final OverlapRelation overlapRelation;

    public FaceSorter(final List<OriFace> faces, final OverlapRelation overlapRelation) {
        this.faces = faces;
        this.overlapRelation = overlapRelation;
    }

    public List<OriFace> sortFaces(final boolean faceOrderFlip) {
        int n = overlapRelation.getSize();
        var graph = buildGraph();

        var resultAndRemain = graph.topologicalSort();
        var result = resultAndRemain.v1();
        var remain = resultAndRemain.v2();

        if (!remain.isEmpty()) {
            logger.atDebug().addKeyValue("cycleV rate", (double) remain.size() / n).log();

            logger.atDebug().log("start cycle cut.");
            result = graph.topologicalSortWithCycleCut();
//            result = graph.makeDAGRandomly(100).topologicalSort().v1(); //fast but low quality
            logger.atDebug().log("end cycle cut.");

            if (result.size() < n) {
                throw new IllegalStateException("failed to make acyclic.");
            }
        }

        var sortedFaces = new ArrayList<>(
                result.stream()
                        .map(faces::get).toList());

        if (!faceOrderFlip) {
            Collections.reverse(sortedFaces);
        }

        return sortedFaces;
    }

    private DirectedGraph buildGraph() {
        int n = overlapRelation.getSize();
        var graph = new DirectedGraph(n);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (overlapRelation.isUpper(i, j)) {
                    graph.addEdge(i, j);
                }
            }
        }

        return graph;
    }

}