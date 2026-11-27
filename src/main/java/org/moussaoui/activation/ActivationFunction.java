package org.moussaoui.activation;

/**
 * Pattern STRATEGY : interface commune à toutes les fonctions d'activation.
 * Chaque fonction est encapsulée dans sa propre classe et les neurones
 * peuvent en changer dynamiquement (setActivationFunction).
 */
public interface ActivationFunction {

    /** Calcule la sortie f(S) pour une somme pondérée S. */
    double activate(double x);

    /** Dérivée f'(S), utilisée par la rétropropagation. */
    double derivative(double x);

    /** Nom lisible de la fonction. */
    String getName();

    /**
     * Indique si la fonction doit être appliquée sur le vecteur complet
     * des sommes de la couche (cas de SoftMax).
     */
    default boolean isVectorial() {
        return false;
    }

    /** Application sur un vecteur : par défaut élément par élément. */
    default double[] activate(double[] sums) {
        double[] out = new double[sums.length];
        for (int i = 0; i < sums.length; i++) {
            out[i] = activate(sums[i]);
        }
        return out;
    }
}
