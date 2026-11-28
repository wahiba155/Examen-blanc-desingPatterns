package org.moussaoui.observer;

/** Pattern OBSERVER : sujet observable (implémenté par NeuralNetwork). */
public interface NetworkSubject {

    void addObserver(NetworkObserver observer);

    void removeObserver(NetworkObserver observer);

    void notifyObservers(NetworkEvent event);
}
