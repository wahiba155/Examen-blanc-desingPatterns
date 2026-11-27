package org.moussaoui.activation;

import org.moussaoui.legacy.LegacyActivationAdapter;
import org.moussaoui.legacy.OldStepFunction;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Amélioration - pattern FACTORY : création des fonctions d'activation
 * à partir de leur nom. De nouvelles fonctions peuvent être enregistrées
 * sans modifier le code existant (principe Open/Closed).
 */
public final class ActivationFunctionFactory {

    private static final Map<String, Supplier<ActivationFunction>> REGISTRY = new LinkedHashMap<>();

    static {
        register("sigmoid", Sigmoid::new);
        register("identity", Identity::new);
        register("softmax", SoftMax::new);
        register("relu", ReLU::new);
        register("tanh", Tanh::new);
        // ancienne fonction (interface différente) rendue compatible par l'Adapter
        register("step", () -> new LegacyActivationAdapter(new OldStepFunction()));
    }

    private ActivationFunctionFactory() {
    }

    public static void register(String name, Supplier<ActivationFunction> supplier) {
        REGISTRY.put(name.toLowerCase(), supplier);
    }

    public static ActivationFunction create(String name) {
        Supplier<ActivationFunction> supplier = REGISTRY.get(name.toLowerCase());
        if (supplier == null) {
            throw new IllegalArgumentException("Fonction d'activation inconnue : " + name
                    + " (disponibles : " + REGISTRY.keySet() + ")");
        }
        return supplier.get();
    }

    public static Set<String> availableFunctions() {
        return REGISTRY.keySet();
    }
}
