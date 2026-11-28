package org.moussaoui.model;

import java.util.List;

/**
 * Interface « Component » commune aux couches concrètes et aux décorateurs
 * (pattern DECORATOR).
 */
public interface Layer {

    String getName();

    LayerType getType();

    List<Neuron> getNeurons();

    int size();

    /** Propagation avant : reçoit les sorties de la couche précédente. */
    double[] forward(double[] inputs);

    /** Mode entraînement (utile pour certains décorateurs comme Dropout). */
    void setTrainingMode(boolean training);

    boolean isTrainingMode();

    /** Description (les décorateurs y ajoutent leurs fonctionnalités). */
    String describe();
}
