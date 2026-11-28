package org.moussaoui;

import org.moussaoui.activation.ActivationFunctionFactory;
import org.moussaoui.activation.Tanh;
import org.moussaoui.builder.NeuralNetworkBuilder;
import org.moussaoui.decorator.ClippingDecorator;
import org.moussaoui.decorator.StatisticsDecorator;
import org.moussaoui.legacy.LegacyActivationAdapter;
import org.moussaoui.legacy.OldStepFunction;
import org.moussaoui.memento.NetworkMemento;
import org.moussaoui.model.HiddenLayer;
import org.moussaoui.model.InputLayer;
import org.moussaoui.model.Layer;
import org.moussaoui.model.OutputLayer;
import org.moussaoui.observer.Dashboard;
import org.moussaoui.observer.TrainingStatistics;
import org.moussaoui.security.AccessDeniedException;
import org.moussaoui.security.AuthenticationException;
import org.moussaoui.security.SecurityContext;
import org.moussaoui.training.TrainingConfig;

import java.util.Arrays;
import java.util.Random;

/** Démonstration de l'ensemble des design patterns. */
public class Main {

    public static void main(String[] args) {
        SecurityContext security = SecurityContext.getInstance();

        title("1. Sécurité : appel sans authentification");
        try {
            new NeuralNetwork("anonyme").addLayer(new InputLayer("in", 3));
        } catch (AuthenticationException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        security.login("admin", "admin123");
        System.out.println("Connecté : " + security.getCurrentUser());

        title("2. Construction du réseau 3-5-2 (Builder + Factory + Decorator + Observer)");
        Dashboard dashboard = new Dashboard(System.out, 1000);
        TrainingStatistics stats = new TrainingStatistics();
        NeuralNetwork network = NeuralNetworkBuilder.create("NN-3-5-2")
                .seed(42)
                .inputLayer(3)
                .hiddenLayer(5, "sigmoid")
                .outputLayer(2, "softmax")
                .decorate(1, StatisticsDecorator::new)
                .observer(dashboard)
                .observer(stats)
                .build();
        System.out.println(network.summary());

        title("3. State : predict() avant l'entraînement");
        try {
            network.predict(new double[]{1, 0, 1});
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        // Donnée : vote majoritaire sur 3 bits -> classe [1,0] si au moins deux 1, sinon [0,1]
        double[][] x = new double[8][];
        double[][] y = new double[8][];
        for (int i = 0; i < 8; i++) {
            double a = (i >> 2) & 1;
            double b = (i >> 1) & 1;
            double c = i & 1;
            x[i] = new double[]{a, b, c};
            y[i] = (a + b + c >= 2) ? new double[]{1, 0} : new double[]{0, 1};
        }

        title("4. Entraînement (State + Observer + Memento)");
        network.train(x, y, TrainingConfig.defaults().epochs(5000).learningRate(0.1));
        System.out.println("État après entraînement : " + network.getStateName());

        title("5. Prédictions");
        int correct = 0;
        for (int i = 0; i < x.length; i++) {
            double[] p = network.predict(x[i]);
            int predicted = p[0] > p[1] ? 0 : 1;
            int expected = y[i][0] == 1 ? 0 : 1;
            if (predicted == expected) {
                correct++;
            }
            System.out.printf("x=%s -> sortie=[%.4f, %.4f] classe=%d attendue=%d%n",
                    Arrays.toString(x[i]), p[0], p[1], predicted, expected);
        }
        System.out.printf("Précision : %d/%d%n", correct, x.length);
        Layer hidden = network.getLayers().get(1);
        if (hidden instanceof StatisticsDecorator) {
            System.out.println(((StatisticsDecorator) hidden).report());
        }

        title("6. State : ajout d'une couche après l'entraînement");
        try {
            network.addLayer(new HiddenLayer("extra", 2, ActivationFunctionFactory.create("relu")));
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        title("7. Decorator dynamique : Clipping ajouté sur la couche de sortie à l'exécution");
        double[] before = network.predict(new double[]{1, 1, 1});
        network.decorateLayer(2, l -> new ClippingDecorator(l, 0.25, 0.75));
        double[] after = network.predict(new double[]{1, 1, 1});
        System.out.println("Avant : " + Arrays.toString(before));
        System.out.println("Après : " + Arrays.toString(after));
        System.out.println(network.getLayers().get(2).describe());

        title("8. Memento : sauvegarde / restauration des poids");
        NetworkMemento snapshot = network.save();
        double[] ref = network.predict(new double[]{0, 0, 1});
        network.train(x, y, TrainingConfig.defaults().epochs(50).learningRate(5.0).restoreBestWeights(false));
        double[] modified = network.predict(new double[]{0, 0, 1});
        network.restore(snapshot);
        double[] restored = network.predict(new double[]{0, 0, 1});
        System.out.println("Référence : " + Arrays.toString(ref));
        System.out.println("Modifié   : " + Arrays.toString(modified));
        System.out.println("Restauré  : " + Arrays.toString(restored));

        title("9. Strategy + Adapter : sortie sigmoïde remplacée par l'ancienne fonction échelon");
        NeuralNetwork orNet = new NeuralNetwork("NN-OR", new Random(7));
        orNet.addLayer(new InputLayer("input", 2));
        orNet.addLayer(new HiddenLayer("hidden", 3, new Tanh()));
        OutputLayer out = new OutputLayer("output", 1, ActivationFunctionFactory.create("sigmoid"));
        orNet.addLayer(out);
        double[][] xo = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[][] yo = {{0}, {1}, {1}, {1}};
        orNet.train(xo, yo, TrainingConfig.defaults().epochs(1500).learningRate(0.5));
        for (double[] v : xo) {
            System.out.printf("Sigmoid  OR%s = %.4f%n", Arrays.toString(v), orNet.predict(v)[0]);
        }
        out.setActivationFunction(new LegacyActivationAdapter(new OldStepFunction(0.5f)));
        System.out.println("Nouvelle fonction de sortie : " + out.describe());
        for (double[] v : xo) {
            System.out.printf("Adapter  OR%s = %.1f%n", Arrays.toString(v), orNet.predict(v)[0]);
        }

        title("10. Sécurité : un simple USER ne peut pas entraîner le réseau");
        security.login("user", "user123");
        System.out.println("Connecté : " + security.getCurrentUser());
        System.out.println("predict autorisé : " + Arrays.toString(network.predict(new double[]{1, 1, 1})));
        try {
            network.train(x, y, TrainingConfig.defaults());
        } catch (AccessDeniedException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        try {
            security.login("user", "mauvais");
        } catch (AuthenticationException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
        security.logout();
        System.out.println();
        System.out.println("Journal complet : logs/application.log");
    }

    private static void title(String t) {
        System.out.println();
        System.out.println("=== " + t + " ===");
    }
}
