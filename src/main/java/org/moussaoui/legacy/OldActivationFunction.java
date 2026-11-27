package org.moussaoui.legacy;

/**
 * Ancienne interface (code hérité) : elle travaille en float,
 * et ses méthodes ont des noms différents de ActivationFunction.
 * On ne peut pas la modifier.
 */
public interface OldActivationFunction {

    float compute(float value);

    String label();
}
