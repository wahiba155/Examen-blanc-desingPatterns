package org.moussaoui.decorator;

import org.moussaoui.model.Layer;

import java.util.Random;

/**
 * Dropout : pendant l'entraînement, met à zéro une proportion "rate" des
 * sorties (régularisation). En prédiction, la couche n'est pas modifiée.
 */
public class DropoutDecorator extends LayerDecorator {

    private final double rate;
    private final Random random;

    public DropoutDecorator(Layer wrapped, double rate) {
        this(wrapped, rate, new Random());
    }

    public DropoutDecorator(Layer wrapped, double rate, Random random) {
        super(wrapped);
        if (rate < 0 || rate >= 1) {
            throw new IllegalArgumentException("Le taux de dropout doit être dans [0, 1[");
        }
        this.rate = rate;
        this.random = random;
    }

    @Override
    public double[] forward(double[] inputs) {
        double[] out = super.forward(inputs);
        if (!isTrainingMode() || rate == 0) {
            return out;
        }
        double[] result = new double[out.length];
        for (int i = 0; i < out.length; i++) {
            // inverted dropout : on compense par 1/(1-rate)
            result[i] = random.nextDouble() < rate ? 0.0 : out[i] / (1 - rate);
        }
        return result;
    }

    public double getRate() {
        return rate;
    }

    @Override
    public String describe() {
        return super.describe() + " + Dropout(" + rate + ")";
    }
}
