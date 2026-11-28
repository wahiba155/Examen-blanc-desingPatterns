package org.moussaoui.training;

/** Hyperparamètres de l'apprentissage. */
public class TrainingConfig {

    private int epochs = 1000;
    private double learningRate = 0.5;
    private boolean restoreBestWeights = true;

    public static TrainingConfig defaults() {
        return new TrainingConfig();
    }

    public TrainingConfig epochs(int epochs) {
        if (epochs <= 0) {
            throw new IllegalArgumentException("epochs doit être > 0");
        }
        this.epochs = epochs;
        return this;
    }

    public TrainingConfig learningRate(double learningRate) {
        if (learningRate <= 0) {
            throw new IllegalArgumentException("learningRate doit être > 0");
        }
        this.learningRate = learningRate;
        return this;
    }

    public TrainingConfig restoreBestWeights(boolean restore) {
        this.restoreBestWeights = restore;
        return this;
    }

    public int getEpochs() {
        return epochs;
    }

    public double getLearningRate() {
        return learningRate;
    }

    public boolean isRestoreBestWeights() {
        return restoreBestWeights;
    }

    @Override
    public String toString() {
        return "TrainingConfig{epochs=" + epochs + ", lr=" + learningRate
                + ", restoreBest=" + restoreBestWeights + "}";
    }
}
