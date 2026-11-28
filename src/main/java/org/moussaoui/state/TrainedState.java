package org.moussaoui.state;

import org.moussaoui.NeuralNetwork;
import org.moussaoui.training.TrainingConfig;

/** État final : le réseau peut prédire, ou être ré-entraîné. */
public class TrainedState extends AbstractNetworkState {

    @Override
    public String getName() {
        return "TRAINED";
    }

    @Override
    public void train(NeuralNetwork network, double[][] inputs, double[][] targets, TrainingConfig config) {
        runTrainingCycle(network, inputs, targets, config);
    }

    @Override
    public double[] predict(NeuralNetwork network, double[] input) {
        return network.doPredict(input);
    }
}
