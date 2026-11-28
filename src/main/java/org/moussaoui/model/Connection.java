package org.moussaoui.model;

/**
 * Connexion orientée entre un neurone source et un neurone destination,
 * caractérisée par un poids W compris entre 0 et 1.
 */
public class Connection {

    public static final double MIN_WEIGHT = 0.0;
    public static final double MAX_WEIGHT = 1.0;

    private final Neuron source;
    private final Neuron destination;
    private double weight;

    public Connection(Neuron source, Neuron destination, double weight) {
        this.source = source;
        this.destination = destination;
        setWeight(weight);
    }

    public double getWeight() {
        return weight;
    }

    /** Affecte un poids ; refuse toute valeur hors de [0, 1]. */
    public void setWeight(double weight) {
        if (Double.isNaN(weight) || weight < MIN_WEIGHT || weight > MAX_WEIGHT) {
            throw new IllegalArgumentException("Le poids doit être compris entre 0 et 1 : " + weight);
        }
        this.weight = weight;
    }

    /** Ajuste le poids (apprentissage) en le maintenant dans [0, 1]. */
    public void adjustWeight(double delta) {
        this.weight = Math.max(MIN_WEIGHT, Math.min(MAX_WEIGHT, weight + delta));
    }

    public Neuron getSource() {
        return source;
    }

    public Neuron getDestination() {
        return destination;
    }

    @Override
    public String toString() {
        return source.getId() + " -(" + String.format("%.3f", weight) + ")-> " + destination.getId();
    }
}
