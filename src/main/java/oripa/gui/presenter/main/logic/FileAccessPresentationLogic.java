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

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import oripa.application.main.DocFileAccess;
import oripa.application.main.PaintContextService;
import oripa.domain.projectprop.Property;
import oripa.gui.presenter.main.PainterScreenPresenter;
import oripa.gui.view.main.MainFrameView;
import oripa.gui.view.main.PainterScreenSetting;
import oripa.gui.view.util.ChildFrameManager;
import oripa.gui.view.util.ColorUtil;
import oripa.persistence.dao.DataAccessException;
import oripa.persistence.dao.FileType;
import oripa.persistence.doc.Doc;
import oripa.project.Project;
import oripa.project.ProjectFactory;
import oripa.project.ProjectHolder;
import oripa.solution.Solution;

/**
 * @author OUCHI Koji
 *
 */
public class FileAccessPresentationLogic {
    private static Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final MainFrameView view;

    private final PainterScreenPresenter screenPresenter;

    private final PainterScreenSetting screenSetting;

    private final ChildFrameManager childFrameManager;

    private final PaintContextService paintContextService;

    private final ProjectHolder projectHolder;

    private final DocFileAccess dataFileAccess;

    private final ProjectFactory projectFactory;

    @Inject
    public FileAccessPresentationLogic(
            final MainFrameView view,
            final ChildFrameManager childFrameManager,
            final PainterScreenPresenter screenPresenter,
            final PainterScreenSetting screenSetting,
            final PaintContextService paintContextService,
            final ProjectHolder projectHolder,
            final ProjectFactory projectFactory,
            final DocFileAccess dataFileAccess) {
        this.view = view;
        this.childFrameManager = childFrameManager;

        this.screenPresenter = screenPresenter;
        this.screenSetting = screenSetting;

        this.paintContextService = paintContextService;

        this.projectHolder = projectHolder;
        this.projectFactory = projectFactory;

        this.dataFileAccess = dataFileAccess;

    }

    /**
     * Saves file. Shows dialog when error.
     *
     * @param path
     * @param type
     * @return
     * @throws DataAccessException
     * @throws IllegalArgumentException
     */
    public String saveFile(final String path, final FileType<Doc> type)
            throws DataAccessException, IllegalArgumentException {
        try {
            var doc = Doc.forSaving(paintContextService.getCreasePattern(), projectHolder.get().getProperty());
            dataFileAccess.saveFile(doc, path, type);

        } catch (DataAccessException | IllegalArgumentException e) {
            logger.error("Failed to save", e);
            view.showSaveFailureErrorMessage(e);
            throw e;
        }

        return path;

    }

    /**
     * Saves file. Shows dialog when error.
     *
     * @param path
     * @param type
     * @return
     * @throws DataAccessException
     * @throws IllegalArgumentException
     */
    public String saveProject(final Project project, final FileType<Doc> type)
            throws DataAccessException, IllegalArgumentException {
        var paintContext = project.getPaintContext();
        var path = project.getDataFilePath();

        try {
            var doc = Doc.forSaving(paintContext.getCreasePattern(), project.getProperty());
            dataFileAccess.saveFile(doc, path, type);

        } catch (DataAccessException | IllegalArgumentException e) {
            logger.error("Failed to save", e);
            view.showSaveFailureErrorMessage(e);
            throw e;
        }

        return path;

    }

    /**
     * This method tries to read data from the path.
     *
     * @param filePath
     * @return file path for loaded file. {@code null} if loading is not done.
     */
    public String loadFile(final String filePath) {

        childFrameManager.closeAll(view);

        try {

            var docOpt = dataFileAccess.loadFile(filePath);
            return docOpt
                    .map(doc -> {
                        var project = projectFactory.create(doc.getProperty(), filePath);
                        var context = project.getPaintContext();
                        projectHolder.set(project);

                        var property = project.getProperty();
                        view.setEstimationResultColors(
                                ColorUtil.convertCodeToColor(property.extractFrontColorCode()),
                                ColorUtil.convertCodeToColor(property.extractBackColorCode()));

                        screenSetting.setGridVisible(false);

                        paintContextService.setPaintContext(context);
                        paintContextService
                                .setCreasePatternToPaintContext(
                                        doc.getCreasePattern());

                        screenPresenter.updateCameraCenter();
                        screenPresenter.clearPaperDomainOfModel();

                        screenPresenter.resetActionState();
                        return filePath;
                    }).orElse(null);
        } catch (DataAccessException | IllegalArgumentException e) {
            logger.error("failed to load", e);
            view.showLoadFailureErrorMessage(e);
            return projectHolder.get().getDataFilePath();
        }
    }

    public Optional<Project> loadProject(final String path) {
        try {
            var docOpt = dataFileAccess.loadFile(path);
            return docOpt.map(doc -> {
                var project = projectFactory.create(doc, path);
                project.setLoaded(true);

                return project;
            });
        } catch (DataAccessException | IllegalArgumentException e) {
            logger.error("failed to load", e);
            view.showLoadFailureErrorMessage(e);
            return Optional.empty();
        }
    }

    public void importFile(final String path) {

        var docOpt = dataFileAccess.loadFile(path);
        docOpt.ifPresent(
                doc -> paintContextService.setToImportedLines(doc.getCreasePattern()));

    }

    public Optional<Solution> loadDirectory(final String directoryPath, final Supplier<Boolean> cancel) {
        try {

            var paths = dataFileAccess.loadPathsFromDirectory(
                    directoryPath, Project::projectFileTypeMatch);

            var projects = paths.stream()
                    .map(path -> projectFactory.create(new Property(), path))
                    .sorted(Comparator.comparing(Project::getDataFilePath))
                    .toList();

            var solution = new Solution(directoryPath);
            projects.stream().forEach(solution::addProject);

            return Optional.of(solution);
        } catch (IOException | DataAccessException | IllegalArgumentException e) {
            logger.error("failed to load", e);
            view.showLoadFailureErrorMessage(e);
            return Optional.empty();
        }

    }
}
