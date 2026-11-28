package org.moussaoui.state;

import org.moussaoui.NeuralNetwork;
import org.moussaoui.model.Layer;
import org.moussaoui.training.TrainingConfig;

/** Comportement par défaut : opération interdite dans l'état courant. */
public abstract class AbstractNetworkState implements NetworkState {

    @Override
    public void addLayer(NeuralNetwork network, Layer layer) {
        throw new IllegalStateException("Impossible d'ajouter une couche dans l'état " + getName());
    }

    @Override
    public void train(NeuralNetwork network, double[][] inputs, double[][] targets, TrainingConfig config) {
        throw new IllegalStateException("Impossible d'entraîner le réseau dans l'état " + getName());
    }

    @Override
    public double[] predict(NeuralNetwork network, double[] input) {
        throw new IllegalStateException("predict() n'est possible que si le réseau est entraîné (état actuel : "
                + getName() + ")");
    }

    /** Cycle commun : passage en TRAINING, apprentissage, passage en TRAINED. */
    protected void runTrainingCycle(NeuralNetwork network, double[][] inputs, double[][] targets,
                                    TrainingConfig config) {
        network.changeState(new TrainingState());
        try {
            network.runTraining(inputs, targets, config);
        } catch (RuntimeException e) {
            network.changeState(this); // retour à l'état précédent en cas d'erreur
            throw e;
        }
        network.changeState(new TrainedState());
    }

    @Override
    public String toString() {
        return getName();
    }
}
