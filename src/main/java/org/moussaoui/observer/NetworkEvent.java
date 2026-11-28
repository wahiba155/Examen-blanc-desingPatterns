package org.moussaoui.observer;

import java.time.LocalDateTime;

/** Événement envoyé aux observateurs du réseau. */
public class NetworkEvent {

    private final EventType type;
    private final String networkName;
    private final String oldState;
    private final String newState;
    private final int epoch;
    private final double loss;
    private final LocalDateTime timestamp = LocalDateTime.now();

    private NetworkEvent(EventType type, String networkName, String oldState, String newState,
                         int epoch, double loss) {
        this.type = type;
        this.networkName = networkName;
        this.oldState = oldState;
        this.newState = newState;
        this.epoch = epoch;
        this.loss = loss;
    }

    public static NetworkEvent stateChanged(String network, String oldState, String newState) {
        return new NetworkEvent(EventType.STATE_CHANGED, network, oldState, newState, -1, Double.NaN);
    }

    public static NetworkEvent epochCompleted(String network, String state, int epoch, double loss) {
        return new NetworkEvent(EventType.EPOCH_COMPLETED, network, state, state, epoch, loss);
    }

    public static NetworkEvent prediction(String network, String state) {
        return new NetworkEvent(EventType.PREDICTION, network, state, state, -1, Double.NaN);
    }

    public EventType getType() {
        return type;
    }

    public String getNetworkName() {
        return networkName;
    }

    public String getOldState() {
        return oldState;
    }

    public String getNewState() {
        return newState;
    }

    public int getEpoch() {
        return epoch;
    }

    public double getLoss() {
        return loss;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return type + " " + oldState + " -> " + newState
                + (epoch >= 0 ? " epoch=" + epoch + " loss=" + loss : "");
    }
}
