package org.moussaoui.decorator;

import org.moussaoui.model.Layer;

/** Écrêtage : borne chaque sortie de la couche dans [min, max]. */
public class ClippingDecorator extends LayerDecorator {

    private final double min;
    private final double max;

    public ClippingDecorator(Layer wrapped, double min, double max) {
        super(wrapped);
        if (min > max) {
            throw new IllegalArgumentException("min doit être <= max");
        }
        this.min = min;
        this.max = max;
    }

    @Override
    public double[] forward(double[] inputs) {
        double[] out = super.forward(inputs);
        double[] result = new double[out.length];
        for (int i = 0; i < out.length; i++) {
            result[i] = Math.max(min, Math.min(max, out[i]));
        }
        return result;
    }

    @Override
    public String describe() {
        return super.describe() + " + Clipping[" + min + ", " + max + "]";
    }
}
