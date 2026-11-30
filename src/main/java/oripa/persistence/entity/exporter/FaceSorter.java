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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import oripa.domain.fold.halfedge.OriFace;
import oripa.domain.fold.origeom.OverlapRelation;
import oripa.graph.DirectedGraph;

public class FaceSorter {

    private final List<OriFace> faces;
    private final OverlapRelation overlapRelation;

    public FaceSorter(final List<OriFace> faces, final OverlapRelation overlapRelation) {
        this.faces = faces;
        this.overlapRelation = overlapRelation;
    }

    public List<OriFace> sortFaces(final boolean faceOrderFlip) {
        int n = overlapRelation.getSize();
        var graph = new DirectedGraph(n);

        // build a graph
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (overlapRelation.isUpper(i, j)) {
                    graph.addEdge(i, j);
                }
            }
        }

        var resultAndRemain = graph.topologicalSort();
        var result = resultAndRemain.v1();
        var remain = resultAndRemain.v2();

        List<OriFace> sortedFaces;

        if (!remain.isEmpty()) {
            // TODO: cut cycles, reconstruct graph and run topological sort
            // again (very difficult).
            sortedFaces = List.of();
        } else {
            sortedFaces = new ArrayList<>(
                    result.stream()
                            .map(faces::get).toList());
        }

        if (!faceOrderFlip) {
            Collections.reverse(sortedFaces);
        }

        return sortedFaces;
    }
}