package org.moussaoui.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Second observateur : mémorise l'historique de la loss. */
public class TrainingStatistics implements NetworkObserver {

    private final List<Double> lossHistory = new ArrayList<>();
    private final List<NetworkEvent> stateEvents = new ArrayList<>();

    @Override
    public void update(NetworkEvent event) {
        if (event.getType() == EventType.EPOCH_COMPLETED) {
            lossHistory.add(event.getLoss());
        } else if (event.getType() == EventType.STATE_CHANGED) {
            stateEvents.add(event);
        }
    }

    public List<Double> getLossHistory() {
        return Collections.unmodifiableList(lossHistory);
    }

    public List<NetworkEvent> getStateEvents() {
        return Collections.unmodifiableList(stateEvents);
    }
}
