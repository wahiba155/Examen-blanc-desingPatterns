package org.moussaoui.decorator;

import org.moussaoui.model.Layer;
import org.moussaoui.model.LayerType;
import org.moussaoui.model.Neuron;

import java.util.List;

/**
 * Pattern DECORATOR : décorateur abstrait. Il implémente Layer et délègue
 * à la couche enveloppée ; les sous-classes ajoutent un comportement
 * avant / après la propagation. Les décorateurs peuvent être empilés
 * et ajoutés à l'exécution.
 */
public abstract class LayerDecorator implements Layer {

    protected final Layer wrapped;

    protected LayerDecorator(Layer wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public double[] forward(double[] inputs) {
        return wrapped.forward(inputs);
    }

    @Override
    public String getName() {
        return wrapped.getName();
    }

    @Override
    public LayerType getType() {
        return wrapped.getType();
    }

    @Override
    public List<Neuron> getNeurons() {
        return wrapped.getNeurons();
    }

    @Override
    public int size() {
        return wrapped.size();
    }

    @Override
    public void setTrainingMode(boolean training) {
        wrapped.setTrainingMode(training);
    }

    @Override
    public boolean isTrainingMode() {
        return wrapped.isTrainingMode();
    }

    @Override
    public String describe() {
        return wrapped.describe();
    }

    public Layer getWrapped() {
        return wrapped;
    }

    @Override
    public String toString() {
        return describe();
    }
}
