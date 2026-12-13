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
package oripa.gui.presenter.main.logic;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import oripa.gui.view.main.SolutionTreeView;
import oripa.gui.view.main.TreeNodeData;
import oripa.project.Project;
import oripa.project.ProjectHolder;
import oripa.solution.Solution;
import oripa.util.collection.CollectionUtil;
import oripa.util.file.FileFactory;

/**
 * @author OUCHI Koji
 *
 */
public class SolutionTreePresentationLogic {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final SolutionTreeView<Project> view;
    private Solution solution;
    private final ProjectHolder projectHolder;
    private final FileFactory fileFactory;

    @Inject
    public SolutionTreePresentationLogic(final SolutionTreeView<Project> view,
            final ProjectHolder projectHolder,
            final FileFactory fileFactory) {
        this.view = view;

        this.projectHolder = projectHolder;
        this.fileFactory = fileFactory;
    }

    public void setSolution(final Solution solution) {
        this.solution = solution;
        view.setSolution(
                new TreeNodeData<Project>(solution.getSolutionName(), solution.getSolutionPath(), null),
                solution.getProjects().stream()
                        .map(p -> new TreeNodeData<Project>(p.getDataFileName().orElse(""), p.getDataFilePath(), p))
                        .toList());
    }

    public void lazyLoad(final TreeNodeData<Project> nodeData,
            final Function<String, Project> loadProject) {
        logger.atDebug().log("open project from tree.");

        if (!nodeData.item().isLoaded()) {
            logger.atDebug().log("lazy load.");
            var project = loadProject.apply(nodeData.filePath());

            var index = CollectionUtil.indexByProperty(solution.getProjects(),
                    project, Project::getDataFilePath);
            if (index == -1) {
                solution.addProject(project);
            } else {
                solution.setProject(project, index);
            }

            nodeData.setItem(project);
        }

        projectHolder.set(nodeData.item());
    }

    public List<Project> getProjectsToSave() {
        logger.atDebug().log("solution exists.");
        var projectsToSave = solution.getProjects().stream()
                .filter(Project::isProjectFile)
                .filter(project -> project.getPaintContext().creasePatternChangeExists())
                .toList();
        logger.atDebug().addKeyValue("projects to save", projectsToSave).log();

        return projectsToSave;
    }

    public boolean hasSolution() {
        return solution != null;
    }

    public boolean isCurrentProjectInSolution() {
        return solution != null && CollectionUtil.containsByProperty(solution.getProjects(),
                projectHolder.get(), Project::getDataFilePath);

    }

    public void insertProject(final Project project, final int index) {
        solution.insertProject(project, index);
    }

    public void removeProject(final int index) {
        solution.removeProject(index);
    }

    public void afterSaveFile(final String path, final Function<String, Project> loadProject) {

        if (solution == null) {
            return;
        }

        if (Project.projectFileTypeMatch(path)) {
            if (fileFactory.create(path).getParent().equals(solution.getSolutionPath())) {
                var index = CollectionUtil.indexWhere(solution.getProjects(),
                        p -> p.getDataFilePath().equals(path));
                if (index != -1) {
                    logger.atTrace().log("get existing project");

                    var existing = solution.getProjects().get(index);
                    existing.setLoaded(true);
                    existing.getPaintContext().clearCreasePatternChanged();
                    // not necessary but to keep consistent with the case of
                    // adding.
                    existing.getPaintContext().creasePatternUndo().clear();
                    projectHolder.set(existing);

                } else {

                    logger.atTrace().log("add project to tree");
                    // refresh by reloading. cloning is better, though.
                    var project = loadProject.apply(path);

                    solution.addProject(project);
                    projectHolder.set(project);

                    setSolution(solution);
                }
            }
        }
    }

}
