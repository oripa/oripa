package oripa.domain.paint.core;

import java.lang.invoke.MethodHandles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import oripa.domain.paint.PaintContext;
import oripa.vecmath.Vector2d;

/**
 * abstract class specified for picking vertex.
 *
 * @author koji
 *
 */
public abstract class PickingVertex extends AbstractActionState {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public PickingVertex() {
        super();
    }

    /**
     * Picks the nearest vertex and push it into context.
     *
     */

    @Override
    protected boolean onAct(final PaintContext context, final boolean freeSelection) {
        var pickedOpt = context.getCandidateVertexToPick();
        logger.atTrace()
                .addKeyValue("working context", context)
                .addKeyValue("picked", pickedOpt.orElse(new Vector2d(999, 999)))
                .log();

        pickedOpt.ifPresent(context::pushVertex);

        logger.atTrace()
                .addKeyValue("working context (after)", context)
                .log();

        return pickedOpt.isPresent();
    }

    /**
     * delete from context the latest picked vertex.
     *
     * @return Previous state
     */
    @Override
    protected void undoAction(final PaintContext context) {
        context.popVertex();
    }

}
