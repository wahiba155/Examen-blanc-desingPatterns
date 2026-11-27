package org.moussaoui.legacy;

import org.moussaoui.activation.ActivationFunction;

/**
 * Pattern ADAPTER (adaptateur objet) : permet à un neurone d'utiliser
 * une ancienne fonction d'activation (OldActivationFunction) à travers
 * l'interface cible ActivationFunction.
 */
public class LegacyActivationAdapter implements ActivationFunction {

    private static final double EPS = 1e-4;
    private final OldActivationFunction adaptee;

    public LegacyActivationAdapter(OldActivationFunction adaptee) {
        this.adaptee = adaptee;
    }

    @Override
    public double activate(double x) {
        return adaptee.compute((float) x);
    }

    @Override
    public double derivative(double x) {
        // l'ancienne API ne fournit pas de dérivée : approximation numérique
        return (activate(x + EPS) - activate(x - EPS)) / (2 * EPS);
    }

    @Override
    public String getName() {
        return "Adapter[" + adaptee.label() + "]";
    }

    public OldActivationFunction getAdaptee() {
        return adaptee;
    }
}
