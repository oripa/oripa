package oripa.gui.presenter.creasepattern;

import java.lang.invoke.MethodHandles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.domain.paint.PaintContext;
import oripa.domain.paint.segment.SelectingFirstVertexForSegment;
import oripa.gui.view.creasepattern.ObjectGraphicDrawer;

public class TwoPointSegmentAction extends AbstractGraphicMouseAction {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public TwoPointSegmentAction() {
        setActionState(new SelectingFirstVertexForSegment());
    }

    @Override
    public void destroy(final PaintContext context) {
        super.destroy(context);
    }

    @Override
    protected void recoverImpl(final PaintContext context) {
        context.clear(true);
        setActionState(new SelectingFirstVertexForSegment());
    }

    @Override
    public void onDraw(final ObjectGraphicDrawer drawer, final CreasePatternViewContext viewContext,
            final PaintContext paintContext) {

        drawPickCandidateVertex(drawer, viewContext, paintContext);

        super.onDraw(drawer, viewContext, paintContext);

        drawTemporaryLine(drawer, viewContext, paintContext);

    }
}
