
/*
 * ORIPA - Origami Pattern Editor
 * Copyright (C) 2013-     ORIPA OSS Project  https://github.com/oripa/oripa
 * Copyright (C) 2005-2009 Jun Mitani         http://mitani.cs.tsukuba.ac.jp/
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package oripa.persistence.entity.exporter;

import static oripa.persistence.svg.SVGUtils.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import oripa.domain.fold.halfedge.OriFace;
import oripa.domain.fold.halfedge.OrigamiModel;
import oripa.domain.fold.origeom.OverlapRelation;
import oripa.persistence.entity.FoldedModelEntity;
import oripa.persistence.filetool.Exporter;
import oripa.persistence.svg.FacesToSvgConverter;
import oripa.renderer.estimation.Distortion;
import oripa.renderer.estimation.Face;
import oripa.renderer.estimation.VertexDepthMapFactory;
import oripa.util.Pair;

/**
 * @author OUCHI Koji / BETTINELLI Jean-Noel
 */
public class FoldedModelExporterSVG implements Exporter<FoldedModelEntity> {

    private final FacesToSvgConverter facesToSvgConverter;
    private final boolean faceOrderFlip;

    public FoldedModelExporterSVG(final boolean faceOrderFlip) {
        facesToSvgConverter = new FacesToSvgConverter();
        this.faceOrderFlip = faceOrderFlip;
    }

    @Override
    public boolean export(final FoldedModelEntity foldedModel, final String filepath, final Object configObj)
            throws IOException {

        var config = configObj == null ? new FoldedModelSVGConfig()
                : (FoldedModelSVGConfig) configObj;

        var distorted = distort(foldedModel, config);

        var faces = distorted.v1();
        var interpolatedOverlapRelation = distorted.v2();

        FaceSorter faceSorter = new FaceSorter(faces, interpolatedOverlapRelation);

        List<OriFace> svgFaces = faceSorter.sortFaces(faceOrderFlip);

        facesToSvgConverter.initDomain(svgFaces, foldedModel.getOrigamiModel().getPaperSize() * 1.2);

        configure(config);

        try (var fw = new FileWriter(filepath);
                var bw = new BufferedWriter(fw)) {
            bw.write(SVG_START);
            bw.write(GRADIENTS_DEFINITION);
            bw.write(facesToSvgConverter.getSvgFaces(svgFaces));
            bw.write(SVG_END_TAG);
        }
        return true;
    }

    private Pair<List<OriFace>, OverlapRelation> distort(final FoldedModelEntity foldedModel,
            final FoldedModelSVGConfig config) {
        OrigamiModel origamiModel = foldedModel.getOrigamiModel();
        OverlapRelation overlapRelation = foldedModel.getOverlapRelation();
        double eps = origamiModel.autoEps();

        var vertexDepths = new VertexDepthMapFactory().create(origamiModel, overlapRelation, eps);
        var distortion = new Distortion(origamiModel.createDomainOfFoldedModel(), SVG_SIZE, SVG_SIZE);
        var converter = distortion.createCoordinateConverter(config.getDistortionMethod(),
                config.getDistortionParameter(), config.getDrawingScale(),
                faceOrderFlip);

        var distortionResult = distortion.apply(origamiModel, overlapRelation, converter, vertexDepths, eps);

        var faces = distortionResult.faces().stream().map(Face::getConvertedFace).toList();
        var interpolatedOverlapRelation = distortionResult.interpolatedOverlapRelation();

        return new Pair<>(faces, interpolatedOverlapRelation);
    }

    private void configure(final FoldedModelSVGConfig config) {
        double faceStrokeWidth = config.getFaceStrokeWidth();
        double precreaseStrokeWidth = config.getPrecreaseStrokeWidth();

        String frontFillColorCode = config.getFrontFillColorCode();
        String backFillColorCode = config.getBackFillColorCode();

        if (faceOrderFlip) {
            facesToSvgConverter.setFaceStyles(
                    getBackPathStyle(faceStrokeWidth, backFillColorCode).toString(),
                    getFrontPathStyle(faceStrokeWidth, frontFillColorCode).toString());
        } else {
            facesToSvgConverter.setFaceStyles(
                    getFrontPathStyle(faceStrokeWidth, frontFillColorCode).toString(),
                    getBackPathStyle(faceStrokeWidth, backFillColorCode).toString());
        }
        facesToSvgConverter.setPrecreaseLineStyle(
                getPrecreasePathStyle(precreaseStrokeWidth).toString());
    }
}
