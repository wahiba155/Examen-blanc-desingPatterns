package org.moussaoui.model;

import org.moussaoui.activation.Identity;

/** Couche d'entrée : recopie le vecteur d'entrée (fonction Identity). */
public class InputLayer extends AbstractLayer {

    public InputLayer(String name, int size) {
        super(name, size, new Identity(), 0.0);
    }

    @Override
    protected void validateInputs(double[] inputs) {
        if (inputs == null || inputs.length != size()) {
            throw new IllegalArgumentException("La couche d'entrée attend " + size() + " valeurs");
        }
    }

    @Override
    protected double[] compute(double[] inputs) {
        double[] out = new double[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            Neuron n = neurons.get(i);
            n.setSum(inputs[i]);
            out[i] = n.getActivationFunction().activate(inputs[i]);
        }
        return out;
    }

    @Override
    public LayerType getType() {
        return LayerType.INPUT;
    }
}
