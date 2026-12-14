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

import oripa.application.main.PaintContextService;
import oripa.domain.paint.CircleCopyParameter;
import oripa.domain.paint.PaintContext;
import oripa.domain.paint.circlecopy.CircleCopyCommand;
import oripa.gui.view.ViewScreenUpdater;
import oripa.gui.view.main.CircleCopyDialogView;
import oripa.util.Command;

/**
 * @author OUCHI Koji
 *
 */
public class CircleCopyDialogPresenter {

    private final CircleCopyDialogView view;
    private final PaintContextService paintContextService;
    private final ViewScreenUpdater screenUpdater;

    public CircleCopyDialogPresenter(
            final CircleCopyDialogView view,
            final PaintContextService paintContextService,
            final ViewScreenUpdater screenUpdater) {

        this.view = view;
        this.paintContextService = paintContextService;
        this.screenUpdater = screenUpdater;

        setParameterToView();

        view.setOKButtonListener(this::doCircleCopy);
    }

    private PaintContext getPaintContext() {
        return paintContextService.getPaintContext();
    }

    private void setParameterToView() {
        var parameter = getPaintContext().getCircleCopyParameter();

        if (parameter == null) {
            return;
        }

        view.setCenterX(parameter.centerX());
        view.setCenterY(parameter.centerY());
        view.setAngleDegree(parameter.angleDegree());
        view.setCopyCount(parameter.copyCount());

    }

    private boolean doCircleCopy() {
        var parameter = new CircleCopyParameter(
                view.getCenterX(), view.getCenterY(), view.getAngleDegree(), view.getCopyCount());

        if (parameter.copyCount() <= 0) {
            view.showWrongCopyCountMessage();
            return false;
        }

        var paintContext = getPaintContext();

        paintContext.setCircleCopyParameter(parameter);

        Command command = new CircleCopyCommand(paintContext);
        command.execute();

        screenUpdater.updateScreen();

        return true;
    }

    public void setViewVisible(final boolean visible) {
        view.setVisible(visible);
    }
}
