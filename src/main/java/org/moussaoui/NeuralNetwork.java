package org.moussaoui;

import org.moussaoui.activation.SoftMax;
import org.moussaoui.memento.ModelCheckpoint;
import org.moussaoui.memento.NetworkMemento;
import org.moussaoui.model.Connection;
import org.moussaoui.model.Layer;
import org.moussaoui.model.LayerType;
import org.moussaoui.model.Neuron;
import org.moussaoui.observer.NetworkEvent;
import org.moussaoui.observer.NetworkObserver;
import org.moussaoui.observer.NetworkSubject;
import org.moussaoui.security.Secured;
import org.moussaoui.state.ConstructionState;
import org.moussaoui.state.NetworkState;
import org.moussaoui.training.TrainingConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.UnaryOperator;

/**
 * Réseau de neurones entièrement connecté.
 *  - Contexte du pattern STATE (CONSTRUCTION / TRAINING / TRAINED)
 *  - Sujet du pattern OBSERVER
 *  - Originator du pattern MEMENTO
 */
public class NeuralNetwork implements NetworkSubject {

    private final String name;
    private final List<Layer> layers = new ArrayList<>();
    private final List<NetworkObserver> observers = new ArrayList<>();
    private final Random random;
    private final ModelCheckpoint checkpoint = new ModelCheckpoint();
    private NetworkState state = new ConstructionState();
    private double lastLoss = Double.NaN;

    public NeuralNetwork(String name) {
        this(name, new Random());
    }

    public NeuralNetwork(String name, Random random) {
        this.name = name;
        this.random = random;
    }

    // ===================== API publique (déléguée à l'état) =====================

    @Secured({"ADMIN"})
    public void addLayer(Layer layer) {
        state.addLayer(this, layer);
    }

    @Secured({"ADMIN"})
    public void train(double[][] inputs, double[][] targets, TrainingConfig config) {
        state.train(this, inputs, targets, config);
    }

    /** fit : lance l'apprentissage avec les hyperparamètres par défaut. */
    @Secured({"ADMIN"})
    public void fit(double[][] inputs, double[][] targets) {
        state.train(this, inputs, targets, TrainingConfig.defaults());
    }

    @Secured({"USER", "ADMIN"})
    public double[] predict(double[] input) {
        return state.predict(this, input);
    }

    /** Ajoute dynamiquement des fonctionnalités à une couche (DECORATOR). */
    @Secured({"ADMIN"})
    public void decorateLayer(int index, UnaryOperator<Layer> decorator) {
        layers.set(index, decorator.apply(layers.get(index)));
    }

    // ===================== Opérations appelées par les états =====================

    public void changeState(NetworkState newState) {
        String old = state.getName();
        this.state = newState;
        notifyObservers(NetworkEvent.stateChanged(name, old, newState.getName()));
    }

    /** Ajoute une couche et la connecte entièrement à la couche précédente. */
    public void doAddLayer(Layer layer) {
        if (layers.isEmpty() && layer.getType() != LayerType.INPUT) {
            throw new IllegalArgumentException("La première couche doit être une couche d'entrée");
        }
        if (!layers.isEmpty() && layer.getType() == LayerType.INPUT) {
            throw new IllegalArgumentException("Il ne peut y avoir qu'une seule couche d'entrée");
        }
        if (!layers.isEmpty() && getLastLayer().getType() == LayerType.OUTPUT) {
            throw new IllegalArgumentException("Impossible d'ajouter une couche après la couche de sortie");
        }
        if (!layers.isEmpty()) {
            Layer previous = getLastLayer();
            double scale = 1.0 / Math.sqrt(previous.size());
            for (Neuron source : previous.getNeurons()) {
                for (Neuron destination : layer.getNeurons()) {
                    source.connectTo(destination, random.nextDouble() * scale);
                }
            }
        }
        layers.add(layer);
    }

    public void validateArchitecture() {
        if (layers.size() < 2 || getLastLayer().getType() != LayerType.OUTPUT) {
            throw new IllegalStateException(
                    "Architecture incomplète : il faut une couche d'entrée et une couche de sortie");
        }
    }

    /** Propagation avant (appelée par TrainedState). */
    public double[] doPredict(double[] input) {
        setTrainingMode(false);
        double[] output = forward(input);
        notifyObservers(NetworkEvent.prediction(name, state.getName()));
        return output;
    }

    /** Apprentissage par descente de gradient stochastique + rétropropagation. */
    public void runTraining(double[][] inputs, double[][] targets, TrainingConfig config) {
        if (inputs.length == 0 || inputs.length != targets.length) {
            throw new IllegalArgumentException("Données d'entraînement invalides");
        }
        checkpoint.clear();
        setTrainingMode(true);
        for (int epoch = 1; epoch <= config.getEpochs(); epoch++) {
            double total = 0;
            for (int s = 0; s < inputs.length; s++) {
                List<double[]> activations = forwardAll(inputs[s]);
                double[] output = activations.get(activations.size() - 1);
                total += loss(output, targets[s]);
                backPropagate(output, targets[s]);
                updateParameters(activations, config.getLearningRate());
            }
            lastLoss = total / inputs.length;
            checkpoint.save(createMemento(lastLoss, epoch));
            notifyObservers(NetworkEvent.epochCompleted(name, state.getName(), epoch, lastLoss));
        }
        setTrainingMode(false);
        if (config.isRestoreBestWeights() && checkpoint.getBest() != null) {
            restore(checkpoint.getBest());
            lastLoss = checkpoint.getBest().getLoss();
        }
    }

    // ===================== Calculs internes =====================

    private double[] forward(double[] input) {
        List<double[]> all = forwardAll(input);
        return all.get(all.size() - 1);
    }

    private List<double[]> forwardAll(double[] input) {
        List<double[]> activations = new ArrayList<>();
        double[] current = input;
        for (Layer layer : layers) {
            current = layer.forward(current);
            activations.add(current);
        }
        return activations;
    }

    private boolean outputIsSoftMax() {
        return getLastLayer().getNeurons().get(0).getActivationFunction() instanceof SoftMax;
    }

    private double loss(double[] output, double[] target) {
        double l = 0;
        if (outputIsSoftMax()) { // entropie croisée
            for (int i = 0; i < output.length; i++) {
                l -= target[i] * Math.log(Math.max(output[i], 1e-12));
            }
        } else { // erreur quadratique moyenne
            for (int i = 0; i < output.length; i++) {
                double e = output[i] - target[i];
                l += e * e;
            }
            l /= output.length;
        }
        return l;
    }

    private void backPropagate(double[] output, double[] target) {
        Layer out = getLastLayer();
        boolean softmax = outputIsSoftMax();
        for (int j = 0; j < out.size(); j++) {
            Neuron n = out.getNeurons().get(j);
            double error = output[j] - target[j];
            n.setDelta(softmax ? error : error * n.getActivationFunction().derivative(n.getSum()));
        }
        for (int l = layers.size() - 2; l >= 1; l--) {
            for (Neuron n : layers.get(l).getNeurons()) {
                double sum = 0;
                for (Connection c : n.getOutgoing()) {
                    sum += c.getWeight() * c.getDestination().getDelta();
                }
                n.setDelta(sum * n.getActivationFunction().derivative(n.getSum()));
            }
        }
    }

    private void updateParameters(List<double[]> activations, double lr) {
        for (int l = 1; l < layers.size(); l++) {
            double[] previous = activations.get(l - 1);
            for (Neuron n : layers.get(l).getNeurons()) {
                for (Connection c : n.getIncoming()) {
                    c.adjustWeight(-lr * n.getDelta() * previous[c.getSource().getIndex()]);
                }
                n.setBias(n.getBias() - lr * n.getDelta());
            }
        }
    }

    private void setTrainingMode(boolean training) {
        for (Layer layer : layers) {
            layer.setTrainingMode(training);
        }
    }

    // ===================== MEMENTO =====================

    public NetworkMemento createMemento(double loss, int epoch) {
        List<Double> w = new ArrayList<>();
        List<Double> b = new ArrayList<>();
        for (int l = 1; l < layers.size(); l++) {
            for (Neuron n : layers.get(l).getNeurons()) {
                b.add(n.getBias());
                for (Connection c : n.getIncoming()) {
                    w.add(c.getWeight());
                }
            }
        }
        return new NetworkMemento(toArray(w), toArray(b), loss, epoch);
    }

    public NetworkMemento save() {
        return createMemento(lastLoss, -1);
    }

    public void restore(NetworkMemento memento) {
        double[] w = memento.getWeights();
        double[] b = memento.getBiases();
        int wi = 0;
        int bi = 0;
        for (int l = 1; l < layers.size(); l++) {
            for (Neuron n : layers.get(l).getNeurons()) {
                n.setBias(b[bi++]);
                for (Connection c : n.getIncoming()) {
                    c.setWeight(w[wi++]);
                }
            }
        }
    }

    private static double[] toArray(List<Double> values) {
        double[] a = new double[values.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = values.get(i);
        }
        return a;
    }

    // ===================== OBSERVER =====================

    @Override
    public void addObserver(NetworkObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(NetworkObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(NetworkEvent event) {
        for (NetworkObserver o : new ArrayList<>(observers)) {
            o.update(event);
        }
    }

    // ===================== Accesseurs =====================

    public String getName() {
        return name;
    }

    public NetworkState getState() {
        return state;
    }

    public String getStateName() {
        return state.getName();
    }

    public List<Layer> getLayers() {
        return Collections.unmodifiableList(layers);
    }

    public Layer getLastLayer() {
        return layers.get(layers.size() - 1);
    }

    public double getLastLoss() {
        return lastLoss;
    }

    public ModelCheckpoint getCheckpoint() {
        return checkpoint;
    }

    public int countConnections() {
        int count = 0;
        for (Layer layer : layers) {
            for (Neuron n : layer.getNeurons()) {
                count += n.getOutgoing().size();
            }
        }
        return count;
    }

    public String summary() {
        StringBuilder sb = new StringBuilder("Réseau '" + name + "' [" + state.getName() + "]\n");
        for (Layer layer : layers) {
            sb.append("  - ").append(layer.describe()).append('\n');
        }
        sb.append("  Connexions : ").append(countConnections());
        return sb.toString();
    }
}
