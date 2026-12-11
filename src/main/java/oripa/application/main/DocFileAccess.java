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
package oripa.application.main;

import java.lang.invoke.MethodHandles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.application.FileAccessService;
import oripa.persistence.dao.FileDAO;
import oripa.persistence.doc.Doc;
import oripa.persistence.doc.DocFileTypes;
import oripa.persistence.doc.exporter.CreasePatternFOLDConfig;
import oripa.util.file.FileFactory;

/**
 * @author OUCHI Koji
 *
 */
public class DocFileAccess extends FileAccessService<Doc> {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final PaintContextService paintContextService;

    // @Inject
    public DocFileAccess(final FileDAO<Doc> dao, final FileFactory fileFactory,
            final PaintContextService paintContextService) {
        super(dao, fileFactory);
        this.paintContextService = paintContextService;
    }

    public void setupFOLDConfigForSaving() {

        setConfigToSavingAction(DocFileTypes.fold(), () -> createFOLDConfig());
    }

    private CreasePatternFOLDConfig createFOLDConfig() {
        logger.atDebug().log("createFOLDConfig().");

        var config = new CreasePatternFOLDConfig();
        config.setEps(paintContextService.getPaintContext().getPointEps());

        return config;
    }

}
