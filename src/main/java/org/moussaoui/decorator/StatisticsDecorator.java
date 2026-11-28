package org.moussaoui.decorator;

import org.moussaoui.model.Layer;

/**
 * Ajoute des statistiques à la couche (nombre d'appels, moyenne,
 * min et max des activations) sans modifier ses sorties.
 */
public class StatisticsDecorator extends LayerDecorator {

    private long calls;
    private double sum;
    private long count;
    private double min = Double.POSITIVE_INFINITY;
    private double max = Double.NEGATIVE_INFINITY;

    public StatisticsDecorator(Layer wrapped) {
        super(wrapped);
    }

    @Override
    public double[] forward(double[] inputs) {
        double[] out = super.forward(inputs);
        calls++;
        for (double v : out) {
            sum += v;
            count++;
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return out;
    }

    public long getCalls() {
        return calls;
    }

    public double getMean() {
        return count == 0 ? 0 : sum / count;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public String report() {
        return String.format("Stats couche '%s' : appels=%d, moyenne=%.4f, min=%.4f, max=%.4f",
                getName(), calls, getMean(), count == 0 ? 0 : min, count == 0 ? 0 : max);
    }

    @Override
    public String describe() {
        return super.describe() + " + Statistics";
    }
}
