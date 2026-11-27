package org.moussaoui.activation;

/**
 * SoftMax : f(x_i) = e^(x_i) / somme(e^(x_j)).
 * Fonction vectorielle : elle dépend de toutes les sommes de la couche.
 * Utilisée avec l'entropie croisée, le gradient en sortie vaut (y - t).
 */
public class SoftMax implements ActivationFunction {

    @Override
    public double activate(double x) {
        // valeur non normalisée (utilisée seulement hors contexte vectoriel)
        return Math.exp(x);
    }

    @Override
    public double derivative(double x) {
        // avec l'entropie croisée, la dérivée est déjà intégrée dans (y - t)
        return 1.0;
    }

    @Override
    public boolean isVectorial() {
        return true;
    }

    @Override
    public double[] activate(double[] sums) {
        double max = Double.NEGATIVE_INFINITY;
        for (double s : sums) {
            max = Math.max(max, s);
        }
        double total = 0;
        double[] out = new double[sums.length];
        for (int i = 0; i < sums.length; i++) {
            out[i] = Math.exp(sums[i] - max); // stabilité numérique
            total += out[i];
        }
        for (int i = 0; i < out.length; i++) {
            out[i] /= total;
        }
        return out;
    }

    @Override
    public String getName() {
        return "SoftMax";
    }
}
