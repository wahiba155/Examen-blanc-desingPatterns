package org.moussaoui.model;

import org.moussaoui.activation.ActivationFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Neurone : possède un biais b, une fonction d'activation (Strategy)
 * et des connexions entrantes / sortantes.
 * S = somme(Xi * Wi) + b, puis sortie = f(S).
 */
public class Neuron {

    private final String id;
    private final int index;
    private double bias;
    private ActivationFunction activationFunction;
    private final List<Connection> incoming = new ArrayList<>();
    private final List<Connection> outgoing = new ArrayList<>();

    private double sum;
    private double output;
    private double delta; // erreur locale (rétropropagation)

    public Neuron(String id, int index, ActivationFunction activationFunction, double bias) {
        this.id = id;
        this.index = index;
        this.activationFunction = activationFunction;
        this.bias = bias;
    }

    /** Somme pondérée des sorties de la couche précédente + biais. */
    public double computeSum(double[] previousOutputs) {
        double s = bias;
        for (Connection c : incoming) {
            s += previousOutputs[c.getSource().getIndex()] * c.getWeight();
        }
        this.sum = s;
        return s;
    }

    /** Applique la fonction d'activation sur la somme. */
    public double activate() {
        this.output = activationFunction.activate(sum);
        return output;
    }

    public void connectTo(Neuron destination, double weight) {
        Connection c = new Connection(this, destination, weight);
        this.outgoing.add(c);
        destination.incoming.add(c);
    }

    // --- Strategy : la fonction d'activation est interchangeable ---
    public void setActivationFunction(ActivationFunction activationFunction) {
        this.activationFunction = activationFunction;
    }

    public ActivationFunction getActivationFunction() {
        return activationFunction;
    }

    public String getId() {
        return id;
    }

    public int getIndex() {
        return index;
    }

    public double getBias() {
        return bias;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public double getSum() {
        return sum;
    }

    public void setSum(double sum) {
        this.sum = sum;
    }

    public double getOutput() {
        return output;
    }

    public void setOutput(double output) {
        this.output = output;
    }

    public double getDelta() {
        return delta;
    }

    public void setDelta(double delta) {
        this.delta = delta;
    }

    public List<Connection> getIncoming() {
        return Collections.unmodifiableList(incoming);
    }

    public List<Connection> getOutgoing() {
        return Collections.unmodifiableList(outgoing);
    }

    @Override
    public String toString() {
        return id + "[" + activationFunction.getName() + ", b=" + String.format("%.3f", bias) + "]";
    }
}
