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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import oripa.domain.paint.PaintContext;
import oripa.gui.view.main.SolutionTreeView;
import oripa.project.Project;
import oripa.project.ProjectHolder;
import oripa.solution.Solution;
import oripa.util.collection.CollectionUtil;
import oripa.util.file.FileFactory;

/**
 * @author OUCHI Koji
 *
 */
@ExtendWith(MockitoExtension.class)
class SolutionTreePresentationLogicTest {

    @InjectMocks
    SolutionTreePresentationLogic presentationLogic;

    @Mock
    SolutionTreeView<Project> view;

    @Mock
    ProjectHolder projectHolder;
    @Mock
    FileFactory fileFactory;

    @Mock
    Solution solution;

    @Nested
    class AfterSaveFile {
        @Test
        void saveToCurrentPath() {
            try (var projectStatic = mockStatic(Project.class)) {
                try (var utilStatic = mockStatic(CollectionUtil.class)) {

                    Project project = mock();

                    String path = "parent" + File.pathSeparator + "path";
                    String parentPath = "parent";

                    projectStatic.when(() -> Project.projectFileTypeMatch(path)).thenReturn(true);

                    int projectIndex = 0;
                    File file = mock();
                    when(file.getParent()).thenReturn(parentPath);
                    when(fileFactory.create(any())).thenReturn(file);
                    when(solution.getSolutionPath()).thenReturn(parentPath);

                    PaintContext paintContext = mock();
                    when(paintContext.creasePatternUndo()).thenReturn(mock());
                    when(project.getPaintContext()).thenReturn(paintContext);
                    when(solution.getProjects()).thenReturn(List.of(project));

                    utilStatic.when(() -> CollectionUtil.indexWhere(any(), any())).thenReturn(projectIndex);

                    presentationLogic.setSolution(solution);
                    presentationLogic.afterSaveFile(path, (p) -> project);

                    verify(projectHolder, atLeastOnce()).set(any());
                }
            }
        }

        @Test
        void saveToNewFile() {
            try (var projectStatic = mockStatic(Project.class)) {
                try (var utilStatic = mockStatic(CollectionUtil.class)) {

                    Project project = mock();

                    String path = "parent" + File.pathSeparator + "path";
                    String parentPath = "parent";

                    projectStatic.when(() -> Project.projectFileTypeMatch(path)).thenReturn(true);

                    int projectIndex = -1;
                    File file = mock();
                    when(file.getParent()).thenReturn(parentPath);
                    when(fileFactory.create(any())).thenReturn(file);
                    when(solution.getSolutionPath()).thenReturn(parentPath);

                    when(solution.getProjects()).thenReturn(List.of(project));

                    utilStatic.when(() -> CollectionUtil.indexWhere(any(), any())).thenReturn(projectIndex);

                    presentationLogic.setSolution(solution);
                    presentationLogic.afterSaveFile(path, (p) -> project);

                    verify(solution).addProject(project);
                    verify(projectHolder, atLeastOnce()).set(any());
                    verify(view, times(2)).setSolution(any(), any());

                }
            }
        }
    }
}
