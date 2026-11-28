package org.moussaoui.state;

import org.moussaoui.NeuralNetwork;
import org.moussaoui.model.Layer;
import org.moussaoui.training.TrainingConfig;

/**
 * Pattern STATE : chaque état décide si une opération est permise
 * et effectue les transitions.
 *   CONSTRUCTION --train()/fit()--> TRAINING --(fin)--> TRAINED
 *   TRAINED --train()/fit()--> TRAINING (ré-entraînement)
 */
public interface NetworkState {

    String getName();

    void addLayer(NeuralNetwork network, Layer layer);

    void train(NeuralNetwork network, double[][] inputs, double[][] targets, TrainingConfig config);

    double[] predict(NeuralNetwork network, double[] input);
}
