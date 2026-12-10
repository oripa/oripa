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

import jakarta.inject.Inject;
import oripa.application.main.PaintContextService;
import oripa.domain.paint.PaintContext;
import oripa.gui.presenter.creasepattern.MouseActionHolder;
import oripa.gui.view.ViewScreenUpdater;

/**
 * @author OUCHI Koji
 *
 */
public class UndoRedoPresentationLogic {
    private final ViewScreenUpdater screenUpdater;
    private final MouseActionHolder mouseActionHolder;
    private final PaintContextService paintContextService;

    @Inject
    public UndoRedoPresentationLogic(
            final ViewScreenUpdater screenUpdater,
            final MouseActionHolder mouseActionHolder,
            final PaintContextService paintContextService) {

        this.screenUpdater = screenUpdater;
        this.mouseActionHolder = mouseActionHolder;
        this.paintContextService = paintContextService;
    }

    private PaintContext getPaintContext() {
        return paintContextService.getPaintContext();
    }

    public void undo() {
        mouseActionHolder.getMouseAction().orElseThrow().undo(getPaintContext());
        screenUpdater.updateScreen();
    }

    public void redo() {
        mouseActionHolder.getMouseAction().orElseThrow().redo(getPaintContext());
        screenUpdater.updateScreen();
    }

}
