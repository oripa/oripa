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
package oripa.project;

import jakarta.inject.Inject;
import oripa.domain.paint.PaintContextFactory;
import oripa.domain.projectprop.Property;
import oripa.persistence.doc.Doc;

/**
 * @author OUCHI Koji
 *
 */
public class ProjectFactory {
    private final PaintContextFactory paintContextFactory;

    @Inject
    public ProjectFactory(final PaintContextFactory paintContextFactory) {
        this.paintContextFactory = paintContextFactory;
    }

    public Project create(final Doc doc, final String filePath) {
        var project = create(doc.getProperty(), filePath);
        project.getPaintContext().setCreasePattern(doc.getCreasePattern());
        return project;
    }

    public Project create(final String filePath) {
        return create(new Property(), filePath);
    }

    private Project create(final Property property, final String filePath) {
        var paintContext = paintContextFactory.createContext();

        return new Project(property, filePath, paintContext);
    }
}
