package oripa.gui.presenter.creasepattern;

import oripa.application.main.PaintContextService;
import oripa.domain.paint.deleteline.SelectedLineDeleterCommand;

public class DeleteSelectedLinesActionListener implements Runnable {
    private final PaintContextService paintContextService;
    private final ScreenUpdater screenUpdater;

    public DeleteSelectedLinesActionListener(final PaintContextService paintContextService,
            final ScreenUpdater updater) {
        this.paintContextService = paintContextService;
        screenUpdater = updater;
    }

    @Override
    public void run() {
        var command = new SelectedLineDeleterCommand(paintContextService.getPaintContext());
        command.execute();

        screenUpdater.updateScreen();
    }

}
