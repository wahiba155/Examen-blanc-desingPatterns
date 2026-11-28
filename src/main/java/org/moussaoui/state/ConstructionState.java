package org.moussaoui.state;

import org.moussaoui.NeuralNetwork;
import org.moussaoui.model.Layer;
import org.moussaoui.training.TrainingConfig;

/** État initial : on construit l'architecture (ajout de couches). */
public class ConstructionState extends AbstractNetworkState {

    @Override
    public String getName() {
        return "CONSTRUCTION";
    }

    @Override
    public void addLayer(NeuralNetwork network, Layer layer) {
        network.doAddLayer(layer);
    }

    @Override
    public void train(NeuralNetwork network, double[][] inputs, double[][] targets, TrainingConfig config) {
        network.validateArchitecture();
        runTrainingCycle(network, inputs, targets, config);
    }
}
