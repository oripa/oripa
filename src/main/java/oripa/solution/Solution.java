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
package oripa.solution;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import oripa.project.Project;

/**
 * @author OUCHI Koji
 *
 */
public class Solution {
    private final String solutionPath;
    private final List<Project> projects = new ArrayList<>();

    public Solution(final String solutionPath) {
        this.solutionPath = solutionPath;
    }

    public void setProject(final Project project, final int index) {
        projects.set(index, project);
    }

    public void addProject(final Project project) {
        if (projects.stream().anyMatch(p -> p.getDataFilePath().equals(project.getDataFilePath()))) {
            throw new IllegalArgumentException(project.getDataFilePath() + " is already added.");
        }
        projects.add(project);
    }

    public void removeProject(final Project project) {
        projects.remove(project);
    }

    public void removeProject(final int index) {
        projects.remove(index);
    }

    public void removeProjectIf(final Predicate<? super Project> predicate) {
        projects.removeIf(predicate);
    }

    public void insertProject(final Project project, final int index) {
        projects.add(index, project);
    }

    public void move(final int from, final int to) {
        projects.add(to, projects.remove(from));
    }

    /**
     * @return unmodifiable list.
     */
    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public int countProjects() {
        return projects.size();
    }

    public String getSolutionPath() {
        return solutionPath;
    }

    public String getSolutionName() {
        return Path.of(solutionPath).getFileName().toString();
    }

    @Override
    public String toString() {
        return solutionPath + ": " + projects;
    }
}
