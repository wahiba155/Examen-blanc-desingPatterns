package org.moussaoui.model;

import org.moussaoui.activation.ActivationFunction;

/** Couche de sortie. */
public class OutputLayer extends AbstractLayer {

    public OutputLayer(String name, int size, ActivationFunction activation) {
        super(name, size, activation, 0.0);
    }

    @Override
    protected void validateInputs(double[] inputs) {
        if (inputs == null) {
            throw new IllegalArgumentException("Entrées nulles pour la couche " + name);
        }
    }

    @Override
    protected double[] compute(double[] inputs) {
        return weightedSumsAndActivate(inputs);
    }

    @Override
    public LayerType getType() {
        return LayerType.OUTPUT;
    }
}
