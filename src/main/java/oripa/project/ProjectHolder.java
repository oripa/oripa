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

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import oripa.domain.projectprop.Property;

/**
 * @author OUCHI Koji
 *
 */
@Singleton
public class ProjectHolder {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private Project project;

    public final String PROJECT = "project";

    @Inject
    public ProjectHolder(final ProjectFactory projectFactory) {
        project = projectFactory.create(new Property(), "");
    }

    public Project get() {
        return project;
    }

    public void set(final Project project) {
        var old = this.project;
        this.project = project;

        support.firePropertyChange(PROJECT, old, project);
    }

    public void addListener(final PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
