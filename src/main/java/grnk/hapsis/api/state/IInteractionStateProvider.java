package grnk.hapsis.api.state;

/**
 * Implemented by a block entity to supply its per-part storage in place of Hapsis's in-memory fallback.
 */
public interface IInteractionStateProvider {

    /**
     * Returns the stable storage instance for this block entity. Save and load it from the block entity lifecycle.
     */
    InteractionStateStorage getInteractionStorage();
}
