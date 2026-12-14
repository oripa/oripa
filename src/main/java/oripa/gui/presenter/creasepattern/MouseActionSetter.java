package oripa.gui.presenter.creasepattern;

import oripa.application.main.PaintContextService;

/**
 * Add this listener to Button object or something for selecting paint action.
 *
 * @author koji
 *
 */
public class MouseActionSetter implements Runnable {

    private final GraphicMouseAction mouseAction;
    private final MouseActionHolder actionHolder;
    private final ScreenUpdater screenUpdater;
    private final PaintContextService paintContextService;

    public MouseActionSetter(final MouseActionHolder anActionHolder,
            final GraphicMouseAction thisMouseAction,
            final ScreenUpdater screenUpdater,
            final PaintContextService paintContextService) {
        actionHolder = anActionHolder;
        mouseAction = thisMouseAction;
        this.screenUpdater = screenUpdater;
        this.paintContextService = paintContextService;
    }

    @Override
    public void run() {
        var paintContext = paintContextService.getPaintContext();

        var currentActionOpt = actionHolder.getMouseAction();
        currentActionOpt.ifPresent(currentAction -> currentAction.destroy(paintContext));

        mouseAction.recover(paintContext);

        actionHolder.setMouseAction(mouseAction);

        screenUpdater.updateScreen();
    }

}
