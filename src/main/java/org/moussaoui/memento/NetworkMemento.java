package org.moussaoui.memento;

/**
 * Amélioration - pattern MEMENTO : instantané immuable des paramètres
 * (poids et biais) du réseau, sans exposer sa structure interne.
 */
public final class NetworkMemento {

    private final double[] weights;
    private final double[] biases;
    private final double loss;
    private final int epoch;

    public NetworkMemento(double[] weights, double[] biases, double loss, int epoch) {
        this.weights = weights.clone();
        this.biases = biases.clone();
        this.loss = loss;
        this.epoch = epoch;
    }

    public double[] getWeights() {
        return weights.clone();
    }

    public double[] getBiases() {
        return biases.clone();
    }

    public double getLoss() {
        return loss;
    }

    public int getEpoch() {
        return epoch;
    }
}
