package org.moussaoui.model;

import org.moussaoui.activation.ActivationFunction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite des couches.
 * Amélioration - pattern TEMPLATE METHOD : forward() fixe l'algorithme
 * (validation, calcul, mémorisation des sorties) et laisse les sous-classes
 * définir l'étape compute().
 */
public abstract class AbstractLayer implements Layer {

    protected final String name;
    protected final List<Neuron> neurons = new ArrayList<>();
    private boolean trainingMode;

    protected AbstractLayer(String name, int size, ActivationFunction activation, double initialBias) {
        if (size <= 0) {
            throw new IllegalArgumentException("Une couche doit contenir au moins un neurone");
        }
        this.name = name;
        for (int i = 0; i < size; i++) {
            neurons.add(new Neuron(name + "_n" + i, i, activation, initialBias));
        }
    }

    /** Template method. */
    @Override
    public final double[] forward(double[] inputs) {
        validateInputs(inputs);
        double[] outputs = compute(inputs);
        for (int i = 0; i < outputs.length; i++) {
            neurons.get(i).setOutput(outputs[i]);
        }
        return outputs;
    }

    /** Étape variable de l'algorithme. */
    protected abstract double[] compute(double[] inputs);

    protected abstract void validateInputs(double[] inputs);

    /** Calcul standard : sommes pondérées puis activation (scalaire ou vectorielle). */
    protected double[] weightedSumsAndActivate(double[] inputs) {
        double[] sums = new double[neurons.size()];
        for (int i = 0; i < sums.length; i++) {
            sums[i] = neurons.get(i).computeSum(inputs);
        }
        ActivationFunction f = neurons.get(0).getActivationFunction();
        if (f.isVectorial()) {
            return f.activate(sums);
        }
        double[] out = new double[sums.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = neurons.get(i).activate();
        }
        return out;
    }

    /** Change la fonction d'activation de tous les neurones (Strategy). */
    public void setActivationFunction(ActivationFunction f) {
        for (Neuron n : neurons) {
            n.setActivationFunction(f);
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<Neuron> getNeurons() {
        return Collections.unmodifiableList(neurons);
    }

    @Override
    public int size() {
        return neurons.size();
    }

    @Override
    public void setTrainingMode(boolean training) {
        this.trainingMode = training;
    }

    @Override
    public boolean isTrainingMode() {
        return trainingMode;
    }

    @Override
    public String describe() {
        return getType() + " '" + name + "' (" + size() + " neurones, "
                + neurons.get(0).getActivationFunction().getName() + ")";
    }

    @Override
    public String toString() {
        return describe();
    }
}
