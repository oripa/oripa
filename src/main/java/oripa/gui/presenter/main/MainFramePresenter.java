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
package oripa.gui.presenter.main;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import oripa.application.main.PaintContextService;
import oripa.geom.RectangleDomain;
import oripa.gui.presenter.main.logic.MainFramePaintMenuListenerFactory;
import oripa.gui.presenter.main.logic.MainFramePresentationLogic;
import oripa.gui.presenter.plugin.GraphicMouseActionPlugin;
import oripa.gui.view.main.MainFrameView;
import oripa.persistence.dao.FileType;
import oripa.persistence.doc.Doc;
import oripa.persistence.doc.DocFileTypes;
import oripa.project.Project;
import oripa.project.ProjectHolder;
import oripa.solution.Solution;
import oripa.util.collection.CollectionUtil;
import oripa.util.file.FileFactory;

/**
 * @author OUCHI Koji
 *
 */
public class MainFramePresenter {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final MainFrameView view;

    private final MainFramePresentationLogic presentationLogic;
    private final MainDialogPresenterFactory dialogPresenterFactory;

    private final ProjectHolder projectHolder;

    private final PaintContextService paintContextService;
    private final MainFramePaintMenuListenerFactory paintMenuListenerFactory;

    private Solution solution;

    private final FileFactory fileFactory;

    @Inject
    public MainFramePresenter(
            final MainFrameView view,
            final MainFramePresentationLogic presentationLogic,
            final MainDialogPresenterFactory dialogPresenterFactory,
            final MainFramePaintMenuListenerFactory paintMenuListenerFactory,
            final ProjectHolder projectHolder,
            final PaintContextService paintContextService,
            final FileFactory fileFactory,
            final List<GraphicMouseActionPlugin> plugins) {

        this.view = view;

        this.presentationLogic = presentationLogic;
        this.dialogPresenterFactory = dialogPresenterFactory;

        this.projectHolder = projectHolder;
        this.paintContextService = paintContextService;

        this.paintMenuListenerFactory = paintMenuListenerFactory;

        this.fileFactory = fileFactory;

        presentationLogic.loadIniFile();

        addListeners();

        presentationLogic.addPlugins(plugins);

        view.buildFileMenu();
        presentationLogic.updateTitleText();
    }

    public void setViewVisible(final boolean visible) {
        view.setVisible(visible);
    }

    private void addListeners() {
        view.addOpenButtonListener(this::loadFileUsingGUI);
        view.addOpenDirectoryButtonListener(this::loadDirectoryUsingGUI);

        addImportActionListener();

        view.addSaveButtonListener(() -> {
            var project = projectHolder.get();
            project.getProjectFileType()
                    .ifPresentOrElse(
                            type -> saveFileToCurrentPath(type),
                            () -> saveFileUsingGUI());

        });

        view.addSaveAsButtonListener(this::saveFileUsingGUI);

        view.addExportFOLDButtonListener(() -> {
            exportFileUsingGUI(DocFileTypes.fold());
        });

        view.addSaveAsImageButtonListener(() -> {
            exportFileUsingGUI(DocFileTypes.pictutre());
        });

        view.addExitButtonListener(this::exit);

        view.addUndoButtonListener(() -> {
            try {
                presentationLogic.undo();
            } catch (Exception ex) {
                logger.error("Wrong implementation.", ex);
            }
        });

        view.addRedoButtonListener(() -> {
            try {
                presentationLogic.redo();
            } catch (Exception ex) {
                logger.error("Wrong implementation.", ex);
            }
        });

        view.addNewButtonListener(presentationLogic::clearAll);
        view.addClearButtonListener(presentationLogic::clearCreasePattern);

        view.addAboutButtonListener(view::showAboutAppMessage);

        // I wonder if the model check is really needed...
        view.addExportDXFButtonListener(() -> exportFileUsingGUIWithModelCheck(DocFileTypes.dxf()));
        view.addExportCPButtonListener(() -> exportFileUsingGUIWithModelCheck(DocFileTypes.cp()));
        view.addExportSVGButtonListener(() -> exportFileUsingGUIWithModelCheck(DocFileTypes.svg()));

        view.addPropertyButtonListener(this::showPropertyDialog);
        view.addRepeatCopyButtonListener(this::showArrayCopyDialog);
        view.addCircleCopyButtonListener(this::showCircleCopyDialog);

        addPaintMenuItemsListener();

        view.setSolutionTreeItemDoubleClickListener(nodeData -> {
            logger.atDebug().log("open project from tree.");

            if (!nodeData.item().isLoaded()) {
                logger.atDebug().log("lazy load.");
                var project = loadProject(nodeData.filePath());
                project.setLoaded(true);

                var index = CollectionUtil.indexWhere(solution.getProjects(),
                        p -> p.getDataFilePath().equals(project.getDataFilePath()));
                if (index == -1) {
                    solution.addProject(project);
                } else {
                    solution.setProject(project, index);
                }

                nodeData.setItem(project);
            }

            projectHolder.set(nodeData.item());

            afterLoadFile();
        });
        view.setSolutionTreeNodeInsertedListener((p, i) -> solution.insertProject(p, i));
        view.setSolutionTreeNodeRemovedListener(i -> solution.removeProject(i));

        view.addMRUFileButtonListener(this::loadFile);
        view.addMRUFilesMenuItemUpdateListener(presentationLogic::updateMRUFilesMenuItem);

        view.setEstimationResultSaveColorsListener(presentationLogic::setEstimationResultSaveColors);

        view.addWindowClosingListener(this::windowClosing);

    }

    private void addImportActionListener() {
        var listener = paintMenuListenerFactory.createImportButtonListener(presentationLogic::importFileUsingGUI);
        view.addImportButtonListener(listener);
    }

    private void addPaintMenuItemsListener() {
        /*
         * For changing outline
         */
        var changeOutlineListener = paintMenuListenerFactory.createChangeOutlineButtonListener();
        view.addChangeOutlineButtonListener(changeOutlineListener);

        /*
         * For selecting all lines
         */
        var selectAllListener = paintMenuListenerFactory.createSelectAllLineActionListener();
        view.addSelectAllButtonListener(selectAllListener);

        /*
         * For starting copy-and-paste
         */
        var copyPasteListener = paintMenuListenerFactory
                .createCopyAndPasteButtonListener(view::showCopyPasteErrorMessage);
        view.addCopyAndPasteButtonListener(copyPasteListener);

        /*
         * For starting cut-and-paste
         */
        var cutPasteListener = paintMenuListenerFactory
                .createCutAndPasteButtonListener(view::showCopyPasteErrorMessage);
        view.addCutAndPasteButtonListener(cutPasteListener);

        var unselectListener = paintMenuListenerFactory
                .createUnselectAllItemsActionListener(presentationLogic::updateScreen);
        view.addUnselectAllButtonListener(unselectListener);

        var deleteLinesListener = paintMenuListenerFactory
                .createDeleteSelectedLinesActionListener(presentationLogic::updateScreen);
        view.addDeleteSelectedLinesButtonListener(deleteLinesListener);

    }

    private void exit() {
        presentationLogic.exit(() -> System.exit(0));
    }

    private void showPropertyDialog() {
        var project = projectHolder.get();

        var presenter = dialogPresenterFactory.createPropertyDialogPresenter(view, project);

        presenter.setViewVisible(true);
    }

    private void showArrayCopyDialog() {
        if (!paintContextService.linesSelected()) {
            view.showNoSelectionMessageForArrayCopy();
            return;
        }

        var presenter = dialogPresenterFactory.createArrayCopyDialogPresenter(view);

        presenter.setViewVisible(true);
    }

    private void showCircleCopyDialog() {
        if (!paintContextService.linesSelected()) {
            view.showNoSelectionMessageForCircleCopy();
            return;
        }

        var presenter = dialogPresenterFactory.createCircleCopyDialogPresenter(view);

        presenter.setViewVisible(true);
    }

    /**
     * saves project without opening a dialog
     */
    private void saveFileToCurrentPath(final FileType<Doc> type) {
        try {
            beforeSave();
            var filePath = presentationLogic.saveFileToCurrentPath(type);
            afterSaveFile(filePath);
        } catch (Exception e) {
            view.showSaveFailureErrorMessage(e);
        }
    }

    /**
     * save file without origami model check
     */
    @SafeVarargs
    private void saveFileUsingGUI(final FileType<Doc>... types) {
        try {
            beforeSave();
            var filePath = presentationLogic.saveFileUsingGUI(types);
            afterSaveFile(filePath);
        } catch (Exception e) {
            view.showSaveFailureErrorMessage(e);
        }
    }

    /**
     * export file without origami model check. This does not update UI and
     * CP-edit history.
     */
    @SafeVarargs
    private void exportFileUsingGUI(final FileType<Doc>... types) {
        try {
            beforeSave();
            presentationLogic.saveFileUsingGUI(types);
        } catch (Exception e) {
            view.showSaveFailureErrorMessage(e);
        }
    }

    private void beforeSave() {
        logger.atDebug().log("start action before save");
        presentationLogic.modifySavingActions();
        logger.atDebug().log("end action before save");
    }

    /**
     * Call this method when save is done.
     *
     * @param data
     * @param path
     */
    private void afterSaveFile(final String path) {

        if (Project.projectFileTypeMatch(path)) {
            logger.atDebug().log("type matched.");
            if (fileFactory.create(path).getParent().equals(solution.getSolutionPath())) {
                logger.atDebug().log("directory includes the file.");
                var index = CollectionUtil.indexWhere(solution.getProjects(),
                        p -> p.getDataFilePath().equals(path));
                if (index != -1) {
                    logger.atTrace().log("get existing project");

                    var existing = solution.getProjects().get(index);
                    existing.setLoaded(true);
                    existing.getPaintContext().clearCreasePatternChanged();
                    existing.getPaintContext().creasePatternUndo();
                    projectHolder.set(existing);
                } else {

                    logger.atTrace().log("add project to tree");
                    // refresh by reloading
                    var project = loadProject(path);

                    solution.addProject(project);
                    project.setLoaded(true);
                    projectHolder.set(project);

                    view.setSolution(solution);
                }
            }
        }

        presentationLogic.updateMenu();
        presentationLogic.updateTitleText();
    }

    /**
     * Open Save File As Dialogue for specific file types {@code type}. Runs a
     * model check before saving.
     */
    private void exportFileUsingGUIWithModelCheck(final FileType<Doc> type) {
        presentationLogic.exportFileUsingGUIWithModelCheck(type);
    }

    /**
     * This method tries to read data from the path.
     *
     * @param filePath
     */
    private void loadFile(final String filePath) {
        try {
            presentationLogic.loadFile(filePath);
            afterLoadFile();
        } catch (Exception e) {
            view.showLoadFailureErrorMessage(e);
        }
    }

    /**
     * This method opens the file dialog and load the selected file.
     */
    private void loadFileUsingGUI() {
        try {
            presentationLogic.loadFileUsingGUI();
            afterLoadFile();
        } catch (Exception e) {
            view.showLoadFailureErrorMessage(e);
        }
    }

    private void loadDirectoryUsingGUI(final Supplier<Boolean> cancel) {
        try {
            if (solution != null) {
                saveChangedSolution();
            }

            presentationLogic.loadDirectoryUsingGUI(cancel).ifPresent(solution -> {
                this.solution = solution;
                view.setSolution(solution);
                // startPollingSolution();
            });
        } catch (Exception e) {
            view.showLoadFailureErrorMessage(e);
        }

    }

    private Project loadProject(final String path) {
        try {
            return presentationLogic.loadProject(path).orElseThrow();
        } catch (Exception e) {
            view.showLoadFailureErrorMessage(e);
            return null;
        }
    }

    /**
     * Update UI.
     *
     * @param filePath
     */
    private void afterLoadFile() {
        presentationLogic.updateScreen();
        presentationLogic.updateMenu();
        presentationLogic.updateTitleText();
        presentationLogic.updateValuePanelFractionDigits();

        presentationLogic.resetMouseActionState();
    }

    public void setPaperDomainOfModel(final RectangleDomain domain) {
        presentationLogic.setPaperDomainOfModel(domain);
    }

    private void saveProject(final Project project) {
        presentationLogic.saveProject(project);
    }

    private void saveChangedSolution() {
        logger.atDebug().log("solution exists.");
        var projectsToSave = solution.getProjects().stream()
                .filter(Project::isProjectFile)
                .filter(project -> project.getPaintContext().creasePatternChangeExists())
                .toList();
        logger.atDebug().addKeyValue("projects to save", projectsToSave).log();

        if (!projectsToSave.isEmpty() && view.showSaveFilesOnCloseDialog()) {
            projectsToSave.parallelStream().forEach(this::saveProject);
        }

    }

    private void windowClosing() {
        // stopPollingSolution();

        if (solution != null) {
            saveChangedSolution();
        }

        var isCurrentProjectInSolution = solution != null && CollectionUtil.indexWhere(solution.getProjects(),
                p -> p.getDataFilePath().equals(projectHolder.get().getDataFilePath())) != -1;

        if (!isCurrentProjectInSolution && paintContextService.creasePatternChangeExists()) {
            // confirm saving edited opx
            if (view.showSaveOnCloseDialog()) {

                saveFileUsingGUI();
            }
        }

        presentationLogic.saveIniFile();
    }

}
